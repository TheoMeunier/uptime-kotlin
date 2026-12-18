import { useTranslation } from 'react-i18next';
import { CalendarClock, Wrench } from 'lucide-react';
import { Badge } from '@/components/atoms/badge.tsx';
import { Button } from '@/components/atoms/button.tsx';
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/atoms/table.tsx';
import RowActions from '@/components/molecules/row-actions.tsx';
import RowTitleCell from '@/components/molecules/row-title-cell.tsx';
import type { MaintenanceListItem } from '@/features/maintenances/schemas/maintenance.schema.ts';
import DeleteMaintenanceDialogue from '@/features/maintenances/components/actions/delete-maintenance-dialogue.tsx';
import UpdateMaintenanceDialogue from '@/features/maintenances/components/actions/update-maintenance-dialogue.tsx';
import TagList from '@/features/tags/components/tag-list.tsx';
import Can from '@/features/auth/components/can.tsx';
import { useEndMaintenance } from '@/features/maintenances/hooks/useMaintenanceActions.ts';
import { formatDateTime, formatDuration, formatRelativeDuration } from '@/lib/datetime.ts';

const BROWSER_TIMEZONE = Intl.DateTimeFormat().resolvedOptions().timeZone;

/** `America/New_York` → `New York`: the full name stays in the tooltip. */
function cityOf(timezone: string): string {
	return (timezone.split('/').pop() ?? timezone).replaceAll('_', ' ');
}

export default function ListingMaintenance({ maintenances }: { maintenances: MaintenanceListItem[] }) {
	const { t, i18n } = useTranslation();
	const { end, isLoading } = useEndMaintenance();

	return (
		<Table centered>
			<TableHeader>
				<TableRow>
					<TableHead>{t('maintenances.table.title')}</TableHead>
					<TableHead>{t('maintenances.table.state')}</TableHead>
					<TableHead>{t('maintenances.table.recurrence')}</TableHead>
					<TableHead>{t('maintenances.table.duration')}</TableHead>
					<TableHead>{t('maintenances.table.monitors')}</TableHead>
					<TableHead>{t('tags.title.index')}</TableHead>
					<Can permission="maintenances.manage">
						<TableHead className="w-px text-right">{t('maintenances.table.actions')}</TableHead>
					</Can>
				</TableRow>
			</TableHeader>

			<TableBody>
				{maintenances.map((maintenance) => (
					<TableRow key={maintenance.id}>
						<RowTitleCell
							icon={maintenance.current_occurrence ? Wrench : CalendarClock}
							title={maintenance.title}
							iconClassName={
								maintenance.current_occurrence ? 'bg-status-maintenance-bg text-status-maintenance-fg' : undefined
							}
						/>

						<TableCell label={t('maintenances.table.state')}>
							{maintenance.current_occurrence ? (
								<span className="bg-status-maintenance-bg text-status-maintenance-fg rounded-full px-2.5 py-1 text-xs font-medium">
									{t('maintenances.table.in_progress', {
										duration: formatRelativeDuration(maintenance.current_occurrence.ends_at),
									})}
								</span>
							) : !maintenance.active ? (
								<Badge variant="outline">{t('maintenances.table.inactive')}</Badge>
							) : maintenance.next_occurrence ? (
								<span className="text-muted-foreground tabular" title={maintenance.timezone}>
									{formatDateTime(maintenance.next_occurrence.starts_at, i18n.language, maintenance.timezone)}
									{maintenance.timezone !== BROWSER_TIMEZONE && ` (${cityOf(maintenance.timezone)})`}
								</span>
							) : (
								<span className="text-muted-foreground">{t('maintenances.table.no_occurrence')}</span>
							)}
						</TableCell>

						<TableCell label={t('maintenances.table.recurrence')}>
							<Badge variant="outline">{t(`maintenances.recurrence.${maintenance.recurrence}`)}</Badge>
						</TableCell>

						<TableCell label={t('maintenances.table.duration')} className="tabular">
							{formatDuration(maintenance.duration_seconds)}
						</TableCell>

						<TableCell label={t('maintenances.table.monitors')} className="tabular">
							{maintenance.probe_count}
						</TableCell>
						<TableCell label={t('tags.title.index')}>
							{maintenance.tag_ids.length > 0 ? (
								<TagList tagIds={maintenance.tag_ids} />
							) : (
								<span className="text-muted-foreground">—</span>
							)}
						</TableCell>

						<Can permission="maintenances.manage">
							<TableCell>
								<RowActions>
									{maintenance.current_occurrence && (
										<Button
											variant="secondary"
											size="sm"
											className="mr-1 h-7 cursor-pointer text-xs"
											disabled={isLoading}
											onClick={() => end(maintenance.id)}
										>
											{t('maintenances.actions.end')}
										</Button>
									)}
									<UpdateMaintenanceDialogue maintenanceId={maintenance.id} />
									<DeleteMaintenanceDialogue maintenanceId={maintenance.id} title={maintenance.title} />
								</RowActions>
							</TableCell>
						</Can>
					</TableRow>
				))}
			</TableBody>
		</Table>
	);
}
