import { useTranslation } from 'react-i18next';
import { Trash2 } from 'lucide-react';
import RowActionButton from '@/components/molecules/row-action-button.tsx';
import ConfirmDialogue from '@/components/molecules/confirm-dialogue.tsx';
import { useDeleteMaintenance } from '@/features/maintenances/hooks/useMaintenanceActions.ts';

export default function DeleteMaintenanceDialogue({ maintenanceId, title }: { maintenanceId: string; title: string }) {
	const { t } = useTranslation();
	const { remove, isLoading } = useDeleteMaintenance();

	return (
		<ConfirmDialogue
			trigger={<RowActionButton icon={Trash2} label={t('button.actions.remove')} destructive />}
			icon={Trash2}
			title={t('maintenances.title.remove')}
			description={t('maintenances.description.remove', { title })}
			confirmLabel={t('button.actions.remove')}
			onConfirm={() => remove(maintenanceId)}
			isPending={isLoading}
		/>
	);
}
