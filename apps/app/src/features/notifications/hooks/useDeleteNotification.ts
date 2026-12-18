import { useMutation, useQueryClient } from '@tanstack/react-query';
import notificationService from '@/features/notifications/services/notification-service.ts';
import { toast } from 'sonner';
import { useTranslation } from 'react-i18next';

export default function useDeleteNotification(notificationId: string) {
	const client = useQueryClient();
	const { t } = useTranslation();

	const mutation = useMutation({
		mutationFn: async () => notificationService.deleteNotification(notificationId),
		onSuccess: async () => {
			await client.invalidateQueries({ queryKey: ['notifications'] });
			toast.success(t('notifications.alerts.remove'));
		},
	});

	return { remove: () => mutation.mutate(), isLoading: mutation.isPending };
}
