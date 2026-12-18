import { useTranslation } from 'react-i18next';
import { Trash2 } from 'lucide-react';
import RowActionButton from '@/components/molecules/row-action-button.tsx';
import ConfirmDialogue from '@/components/molecules/confirm-dialogue.tsx';
import { useRemoveUser } from '@/features/users/hooks/useUserActions.ts';
import type { User } from '@/features/users/schemas/user.schema.ts';

export default function RemoveUserDialogue({ user, disabled }: { user: User; disabled: boolean }) {
	const { t } = useTranslation();
	const { remove, isLoading } = useRemoveUser();

	return (
		<ConfirmDialogue
			trigger={<RowActionButton icon={Trash2} label={t('button.actions.remove')} destructive disabled={disabled} />}
			icon={Trash2}
			title={t('users.title.remove')}
			description={t('users.description.remove', { name: user.name })}
			confirmLabel={t('button.actions.remove')}
			onConfirm={() => remove(user.id)}
			isPending={isLoading}
		/>
	);
}
