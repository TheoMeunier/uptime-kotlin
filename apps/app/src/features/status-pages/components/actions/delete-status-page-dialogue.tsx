import { useTranslation } from 'react-i18next';
import { Trash2 } from 'lucide-react';
import RowActionButton from '@/components/molecules/row-action-button.tsx';
import ConfirmDialogue from '@/components/molecules/confirm-dialogue.tsx';
import { useDeleteStatusPage } from '@/features/status-pages/hooks/useStatusPages.ts';
import type { StatusPageListItem } from '@/features/status-pages/schemas/status-page.schema.ts';

export default function DeleteStatusPageDialogue({ page }: { page: StatusPageListItem }) {
	const { t } = useTranslation();
	const remove = useDeleteStatusPage();

	return (
		<ConfirmDialogue
			icon={Trash2}
			title={t('status_pages.title.remove')}
			description={t('status_pages.description.remove', { title: page.title, slug: page.slug })}
			confirmLabel={t('button.actions.remove')}
			isPending={remove.isPending}
			onConfirm={() => remove.mutate(page.id)}
			trigger={<RowActionButton icon={Trash2} label={t('button.actions.remove')} destructive />}
		/>
	);
}
