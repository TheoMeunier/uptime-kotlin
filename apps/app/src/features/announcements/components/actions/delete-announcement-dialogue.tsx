import { useTranslation } from 'react-i18next';
import { Trash2 } from 'lucide-react';
import RowActionButton from '@/components/molecules/row-action-button.tsx';
import ConfirmDialogue from '@/components/molecules/confirm-dialogue.tsx';
import { useDeleteAnnouncement } from '@/features/announcements/hooks/useAnnouncementActions.ts';

export default function DeleteAnnouncementDialogue({
	announcementId,
	title,
}: {
	announcementId: string;
	title: string;
}) {
	const { t } = useTranslation();
	const { remove, isLoading } = useDeleteAnnouncement();

	return (
		<ConfirmDialogue
			trigger={<RowActionButton icon={Trash2} label={t('button.actions.remove')} destructive />}
			icon={Trash2}
			title={t('announcements.title.remove')}
			description={t('announcements.description.remove', { title })}
			confirmLabel={t('button.actions.remove')}
			onConfirm={() => remove(announcementId)}
			isPending={isLoading}
		/>
	);
}
