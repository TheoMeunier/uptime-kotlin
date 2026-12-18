import { useTranslation } from 'react-i18next';
import { Globe } from 'lucide-react';
import { Switch } from '@/components/atoms/switch.tsx';
import { usePermissions } from '@/features/auth/lib/role.ts';
import {
	useDefaultStatusPageSettings,
	useUpdateDefaultStatusPage,
} from '@/features/settings/hooks/useDefaultStatusPage.ts';
import StatusPageAccessLabel from '@/features/status-pages/components/listing/status-page-access-label.tsx';
import StatusPageLinkRow from '@/features/status-pages/components/listing/status-page-link-row.tsx';

export default function GlobalStatusPageRow() {
	const { t } = useTranslation();
	const { can } = usePermissions();
	const { data } = useDefaultStatusPageSettings();
	const { update, isLoading } = useUpdateDefaultStatusPage();
	const isPrivate = data?.is_private ?? false;

	return (
		<StatusPageLinkRow
			icon={Globe}
			title={t('status_pages.global.title')}
			hint={t('status_pages.global.description')}
			href="/status"
			groups="—"
			probes={t('status_pages.table.all_probes')}
			access={data && <StatusPageAccessLabel isPrivate={isPrivate} />}
			actions={
				can('status_pages.manage') &&
				data && (
					<Switch
						checked={isPrivate}
						disabled={isLoading}
						onCheckedChange={(checked) => update(checked)}
						aria-label={t('status_pages.private')}
						title={`${t('status_pages.private')} — ${t('status_pages.global.private_description')}`}
					/>
				)
			}
		/>
	);
}
