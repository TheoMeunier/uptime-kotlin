import { useTranslation } from 'react-i18next';
import { Link } from 'react-router';
import { CheckCheck, ShieldCheck } from 'lucide-react';
import { Badge } from '@/components/atoms/badge.tsx';
import { Button } from '@/components/atoms/button.tsx';
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/atoms/table.tsx';
import EmptyState from '@/components/molecules/empty-state.tsx';
import RowActions from '@/components/molecules/row-actions.tsx';
import TableSkeleton from '@/components/molecules/table-skeleton.tsx';
import type { IncidentPage } from '@/features/incidents/schemas/incident.schema.ts';
import IncidentNoteDialog from '@/features/incidents/components/incident-note-dialog.tsx';
import Can from '@/features/auth/components/can.tsx';
import { formatDateTime, formatOutageDuration } from '@/lib/datetime.ts';

export default function IncidentHistory({
	data,
	isLoading,
	isFetching,
	onPageChange,
	showProbe = true,
}: {
	data?: IncidentPage;
	isLoading: boolean;
	isFetching: boolean;
	onPageChange: (page: number) => void;
	showProbe?: boolean;
}) {
	const { t, i18n } = useTranslation();

	if (isLoading) {
		return <TableSkeleton rows={5} />;
	}

	if (!data || data.total === 0) {
		return (
			<EmptyState
				icon={ShieldCheck}
				title={t('incidents.empty.title')}
				description={t('incidents.empty.description')}
			/>
		);
	}

	const first = data.page * data.size + 1;
	const last = Math.min(data.total, first + data.items.length - 1);
	const hasNext = last < data.total;

	return (
		<div className={isFetching ? 'opacity-70 transition-opacity' : 'transition-opacity'}>
			<Table stacked>
				<TableHeader>
					<TableRow>
						{showProbe && <TableHead>{t('incidents.table.probe')}</TableHead>}
						<TableHead>{t('incidents.table.started')}</TableHead>
						<TableHead>{t('incidents.table.ended')}</TableHead>
						<TableHead>{t('incidents.table.duration')}</TableHead>
						<TableHead>{t('incidents.table.cause')}</TableHead>
						<Can permission="incidents.annotate">
							<TableHead className="w-px text-right">{t('incidents.table.actions')}</TableHead>
						</Can>
					</TableRow>
				</TableHeader>
				<TableBody>
					{data.items.map((incident) => (
						<TableRow key={incident.id}>
							{showProbe && (
								<TableCell className="font-medium">
									<Link to={`/monitors/${incident.probe_id}?tab=incidents`} className="hover:underline">
										{incident.probe_name}
									</Link>
								</TableCell>
							)}
							<TableCell
								label={t('incidents.table.started')}
								className="tabular text-muted-foreground whitespace-nowrap"
							>
								{formatDateTime(incident.started_at, i18n.language)}
							</TableCell>
							<TableCell label={t('incidents.table.ended')} className="tabular text-muted-foreground whitespace-nowrap">
								{incident.ended_at ? formatDateTime(incident.ended_at, i18n.language) : '—'}
								{incident.closed_reason === 'PROBE_DISABLED' && (
									<Badge variant="outline" className="ml-2">
										{t('incidents.closed_reason.PROBE_DISABLED')}
									</Badge>
								)}
							</TableCell>
							<TableCell label={t('incidents.table.duration')} className="tabular font-medium whitespace-nowrap">
								{formatOutageDuration(incident.duration_seconds ?? 0)}
								{incident.acknowledged_at && (
									<span
										className="text-muted-foreground ml-1.5 inline-flex align-middle"
										title={t('incidents.acknowledge.done', {
											time: formatDateTime(incident.acknowledged_at, i18n.language),
										})}
									>
										<CheckCheck className="size-3.5" />
									</span>
								)}
							</TableCell>
							<TableCell
								label={t('incidents.table.cause')}
								className="text-muted-foreground w-full max-w-0 min-w-48 text-xs"
							>
								<div className="min-w-0">
									<p className="truncate" title={incident.opening_message}>
										{incident.opening_message || '—'}
									</p>
									{incident.note && (
										<p
											className="text-foreground/80 mt-1 line-clamp-2 break-words whitespace-pre-line"
											title={incident.note}
										>
											{incident.note}
										</p>
									)}
								</div>
							</TableCell>
							<Can permission="incidents.annotate">
								<TableCell>
									<RowActions>
										<IncidentNoteDialog incident={incident} />
									</RowActions>
								</TableCell>
							</Can>
						</TableRow>
					))}
				</TableBody>
			</Table>

			<div className="mt-4 flex items-center justify-between gap-4">
				<p className="text-muted-foreground tabular text-xs">
					{t('incidents.pagination.range', { from: first, to: last, total: data.total })}
				</p>
				<div className="flex gap-2">
					<Button variant="outline" size="sm" disabled={data.page === 0} onClick={() => onPageChange(data.page - 1)}>
						{t('incidents.pagination.previous')}
					</Button>
					<Button variant="outline" size="sm" disabled={!hasNext} onClick={() => onPageChange(data.page + 1)}>
						{t('incidents.pagination.next')}
					</Button>
				</div>
			</div>
		</div>
	);
}
