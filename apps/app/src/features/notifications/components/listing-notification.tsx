import { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import { BellOff } from 'lucide-react';
import { Card, CardContent } from '@/components/atoms/card.tsx';
import { Badge } from '@/components/atoms/badge.tsx';
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/atoms/table.tsx';
import EmptyState from '@/components/molecules/empty-state.tsx';
import RowActions from '@/components/molecules/row-actions.tsx';
import RowTitleCell from '@/components/molecules/row-title-cell.tsx';
import TableSkeleton from '@/components/molecules/table-skeleton.tsx';
import { formatShortDateTime } from '@/lib/datetime.ts';
import TagList from '@/features/tags/components/tag-list.tsx';
import UpdateNotificationDialogue from '@/features/notifications/components/actions/update-notification-dialogue.tsx';
import DeleteNotificationDialogue from '@/features/notifications/components/actions/delete-notification-dialogue.tsx';
import useNotificationsSetting from '@/features/notifications/hooks/useNotificationsSetting.ts';
import { NOTIFICATION_TYPE_LABELS } from '@/features/notifications/enums/notification-type-enum.ts';
import { NOTIFICATION_TYPE_ICONS } from '@/features/notifications/lib/notification-type-icons.ts';

export default function ListingNotification() {
	const { t, i18n } = useTranslation();
	const { data, isLoading } = useNotificationsSetting();

	const notifications = useMemo(
		() =>
			[...(data ?? [])].sort(
				(a, b) => Number(b.is_default) - Number(a.is_default) || a.name.localeCompare(b.name, i18n.language)
			),
		[data, i18n.language]
	);

	return (
		<Card>
			<CardContent>
				{isLoading ? (
					<TableSkeleton />
				) : notifications.length === 0 ? (
					<EmptyState
						icon={BellOff}
						title={t('notifications.empty.title')}
						description={t('notifications.empty.description')}
					/>
				) : (
					<Table centered>
						<TableHeader>
							<TableRow>
								<TableHead>{t('notifications.table.name')}</TableHead>
								<TableHead>{t('notifications.table.type')}</TableHead>
								<TableHead>{t('tags.title.index')}</TableHead>
								<TableHead>{t('notifications.table.created_at')}</TableHead>
								<TableHead className="w-px text-right">{t('notifications.table.actions')}</TableHead>
							</TableRow>
						</TableHeader>

						<TableBody>
							{notifications.map((notification) => (
								<TableRow key={notification.id}>
									<RowTitleCell
										icon={NOTIFICATION_TYPE_ICONS[notification.notification_type]}
										title={notification.name}
									>
										{notification.is_default && (
											<Badge variant="secondary" className="shrink-0 font-normal">
												{t('notifications.label.is_default')}
											</Badge>
										)}
									</RowTitleCell>

									<TableCell label={t('notifications.table.type')}>
										<Badge variant="outline" className="font-normal">
											{NOTIFICATION_TYPE_LABELS[notification.notification_type]}
										</Badge>
									</TableCell>

									<TableCell label={t('tags.title.index')} className="whitespace-normal">
										{notification.tag_ids.length > 0 ? (
											<TagList tagIds={notification.tag_ids} />
										) : (
											<span className="text-muted-foreground">—</span>
										)}
									</TableCell>

									<TableCell label={t('notifications.table.created_at')} className="text-muted-foreground tabular">
										{formatShortDateTime(notification.created_at, i18n.language)}
									</TableCell>

									<TableCell>
										<RowActions>
											<UpdateNotificationDialogue notification={{ ...notification, ...notification.content }} />
											<DeleteNotificationDialogue notificationId={notification.id} />
										</RowActions>
									</TableCell>
								</TableRow>
							))}
						</TableBody>
					</Table>
				)}
			</CardContent>
		</Card>
	);
}
