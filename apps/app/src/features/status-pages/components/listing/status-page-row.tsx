import { useTranslation } from 'react-i18next';
import { LayoutGrid, LayoutList, Pencil } from 'lucide-react';
import RowActionButton from '@/components/molecules/row-action-button.tsx';
import DeleteStatusPageDialogue from '@/features/status-pages/components/actions/delete-status-page-dialogue.tsx';
import StatusPageAccessLabel from '@/features/status-pages/components/listing/status-page-access-label.tsx';
import StatusPageLinkRow from '@/features/status-pages/components/listing/status-page-link-row.tsx';
import type { StatusPageListItem } from '@/features/status-pages/schemas/status-page.schema.ts';

export default function StatusPageRow({ page }: { page: StatusPageListItem }) {
	const { t } = useTranslation();

	return (
		<StatusPageLinkRow
			icon={page.default_layout === 'LIST' ? LayoutList : LayoutGrid}
			title={page.title}
			href={page.custom_domain ? `https://${page.custom_domain}` : `/status/${page.slug}`}
			groups={page.group_count}
			probes={page.probe_count}
			access={<StatusPageAccessLabel isPrivate={page.is_private} />}
			actions={
				<>
					<RowActionButton icon={Pencil} label={t('button.actions.edit')} to={`/status-pages/${page.id}`} />
					<DeleteStatusPageDialogue page={page} />
				</>
			}
		/>
	);
}
