import { useTranslation } from 'react-i18next';
import ListingNotification from '@/features/notifications/components/listing-notification.tsx';
import CreateNotificationDialogue from '@/features/notifications/components/actions/create-notification-dialogue.tsx';

export default function Notifications() {
	const { t } = useTranslation();

	return (
		<div className="space-y-4">
			<section className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
				<div className="min-w-0">
					<h1 className="truncate text-2xl font-semibold tracking-tight">{t('notifications.title.notifications')}</h1>
					<p className="text-muted-foreground mt-1 text-sm">{t('notifications.description.settings')}</p>
				</div>

				<div className="shrink-0">
					<CreateNotificationDialogue />
				</div>
			</section>

			<ListingNotification />
		</div>
	);
}
