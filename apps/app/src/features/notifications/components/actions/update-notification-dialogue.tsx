import { Dialog, DialogContent, DialogTrigger } from '@/components/atoms/dialog.tsx';
import RowActionButton from '@/components/molecules/row-action-button.tsx';
import { Pencil } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import useUpdateNotification from '@/features/notifications/hooks/useUpdateNotification.ts';
import FormNotification from '@/features/notifications/components/forms/form-notification.tsx';
import type { NotificationDetail } from '@/features/notifications/schemas/notifications-reponse.schema.ts';

export default function UpdateNotificationDialogue({ notification }: { notification: NotificationDetail }) {
	const { t } = useTranslation();
	const { openDialogue, setOpenDialogue, onSubmit, isLoading } = useUpdateNotification(notification.id);

	return (
		<Dialog open={openDialogue} onOpenChange={setOpenDialogue}>
			<DialogTrigger asChild>
				<RowActionButton icon={Pencil} label={t('button.actions.edit')} />
			</DialogTrigger>

			<DialogContent
				className="flex max-h-[calc(100dvh-3rem)] flex-col sm:max-w-2xl"
				onInteractOutside={(event) => event.preventDefault()}
			>
				<FormNotification
					mode="update"
					onSubmit={onSubmit}
					isLoading={isLoading}
					defaultValues={notification}
					notificationId={notification.id}
				/>
			</DialogContent>
		</Dialog>
	);
}
