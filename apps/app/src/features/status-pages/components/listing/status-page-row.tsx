import { useTranslation } from 'react-i18next';
import { LayoutGrid, LayoutList, Lock, Pencil } from 'lucide-react';
import { Badge } from '@/components/atoms/badge.tsx';
import RowActionButton from '@/components/molecules/row-action-button.tsx';
import DeleteStatusPageDialogue from '@/features/status-pages/components/actions/delete-status-page-dialogue.tsx';
import Can from '@/features/auth/components/can.tsx';
import StatusPageLinkRow from '@/features/status-pages/components/listing/status-page-link-row.tsx';
import type { StatusPageListItem } from '@/features/status-pages/schemas/status-page.schema.ts';

export default function StatusPageRow({ page }: { page: StatusPageListItem }) {
	const { t } = useTranslation();
	const LayoutIcon = page.default_layout === 'LIST' ? LayoutList : LayoutGrid;

	return (
		<StatusPageLinkRow
			icon={<LayoutIcon className="size-4" />}
			title={page.title}
			badge={
				page.is_private && (
					<Badge variant="secondary" className="shrink-0 gap-1">
						<Lock className="size-3" />
						{t('status_pages.private')}
					</Badge>
				)
			}
			href={page.custom_domain ? `https://${page.custom_domain}` : `/status/${page.slug}`}
			meta={[
				t('status_pages.count.groups', { count: page.group_count }),
				t('status_pages.count.probes', { count: page.probe_count }),
			].join(' · ')}
			actions={
				<Can permission="status_pages.manage">
					<RowActionButton icon={Pencil} label={t('button.actions.edit')} to={`/status-pages/${page.id}`} />
					<DeleteStatusPageDialogue page={page} />
				</Can>
			}
		/>
	);
}
