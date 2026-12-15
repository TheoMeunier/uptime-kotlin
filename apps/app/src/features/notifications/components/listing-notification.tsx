import { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import { BellOff } from 'lucide-react';
import { Card, CardContent } from '@/components/atoms/card.tsx';
import { Badge } from '@/components/atoms/badge.tsx';
import { Skeleton } from '@/components/atoms/skeleton.tsx';
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/atoms/table.tsx';
import { formatShortDateTime } from '@/lib/datetime.ts';
import TagList from '@/features/tags/components/tag-list.tsx';
import UpdateNotificationDialogue from '@/features/notifications/components/actions/update-notification-dialogue.tsx';
import DeleteNotificationDialogue from '@/features/notifications/components/actions/delete-notification-dialogue.tsx';
import useNotificationsSetting from '@/features/notifications/hooks/useNotificationsSetting.ts';
import type { NotificationDetail } from '@/features/notifications/schemas/notifications-reponse.schema.ts';
import { NOTIFICATION_TYPE_LABELS } from '@/features/notifications/enums/notification-type-enum.ts';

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
					<ListingSkeleton />
				) : notifications.length === 0 ? (
					<EmptyState />
				) : (
					<Table>
						<TableHeader>
							<TableRow>
								<TableHead>{t('notifications.table.name')}</TableHead>
								<TableHead>{t('notifications.table.type')}</TableHead>
								<TableHead>{t('tags.title.index')}</TableHead>
								<TableHead>{t('notifications.table.created_at')}</TableHead>
								<TableHead className="text-right">{t('notifications.table.actions')}</TableHead>
							</TableRow>
						</TableHeader>

						<TableBody>
							{notifications.map((notification) => (
								<TableRow key={notification.id}>
									<TableCell>
										<div className="flex min-w-0 items-center gap-2">
											<span className="truncate font-medium">{notification.name}</span>
											{notification.is_default && (
												<Badge variant="secondary" className="shrink-0 font-normal">
													{t('notifications.label.is_default')}
												</Badge>
											)}
										</div>
									</TableCell>

									<TableCell>
										<Badge variant="outline" className="font-normal">
											{NOTIFICATION_TYPE_LABELS[notification.notification_type]}
										</Badge>
									</TableCell>

									<TableCell className="whitespace-normal">
										<TagList tagIds={notification.tag_ids} />
									</TableCell>

									<TableCell className="text-muted-foreground tabular text-xs">
										{formatShortDateTime(notification.created_at, i18n.language)}
									</TableCell>

									<TableCell>
										<div className="flex justify-end">
											<ActionNotification notification={notification} />
										</div>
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

function ActionNotification({ notification }: { notification: NotificationDetail }) {
	const flattenedData = { ...notification, ...notification?.content };

	return (
		<div className="flex shrink-0 gap-2">
			<UpdateNotificationDialogue notification={flattenedData} />
			<DeleteNotificationDialogue notificationId={notification.id} />
		</div>
	);
}

function EmptyState() {
	const { t } = useTranslation();

	return (
		<div className="flex flex-col items-center py-10 text-center">
			<span className="bg-muted text-muted-foreground mb-3 flex size-11 items-center justify-center rounded-full">
				<BellOff className="size-5" />
			</span>
			<p className="text-sm font-medium">{t('notifications.empty.title')}</p>
			<p className="text-muted-foreground mt-1 text-sm">{t('notifications.empty.description')}</p>
		</div>
	);
}

function ListingSkeleton() {
	return (
		<div className="space-y-3">
			{Array.from({ length: 4 }).map((_, index) => (
				<div key={index} className="flex items-center gap-4">
					<Skeleton className="h-4 flex-1" />
					<Skeleton className="h-5 w-20 rounded-full" />
					<Skeleton className="h-4 w-28" />
					<Skeleton className="h-8 w-[4.5rem] rounded-md" />
				</div>
			))}
		</div>
	);
}
