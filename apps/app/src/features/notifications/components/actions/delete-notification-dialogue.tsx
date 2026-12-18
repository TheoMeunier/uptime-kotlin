import { useTranslation } from 'react-i18next';
import { Trash2 } from 'lucide-react';
import ConfirmDialogue from '@/components/molecules/confirm-dialogue.tsx';
import RowActionButton from '@/components/molecules/row-action-button.tsx';
import useDeleteNotification from '@/features/notifications/hooks/useDeleteNotification.ts';

export default function DeleteNotificationDialogue({ notificationId }: { notificationId: string }) {
	const { t } = useTranslation();
	const { remove, isLoading } = useDeleteNotification(notificationId);

	return (
		<ConfirmDialogue
			trigger={<RowActionButton icon={Trash2} label={t('button.actions.remove')} destructive />}
			icon={Trash2}
			title={`${t('notifications.title.remove')} ?`}
			description={t('notifications.description.remove')}
			confirmLabel={t('button.actions.remove')}
			onConfirm={remove}
			isPending={isLoading}
		/>
	);
}
