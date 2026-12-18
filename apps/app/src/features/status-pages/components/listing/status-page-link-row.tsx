import { useTranslation } from 'react-i18next';
import { ExternalLink, type LucideIcon } from 'lucide-react';
import { TableCell, TableRow } from '@/components/atoms/table.tsx';
import RowActions from '@/components/molecules/row-actions.tsx';
import RowTitleCell from '@/components/molecules/row-title-cell.tsx';
import Can from '@/features/auth/components/can.tsx';

interface StatusPageLinkRowProps {
	icon: LucideIcon;
	title: string;
	hint?: string;
	href: string;
	groups: React.ReactNode;
	probes: React.ReactNode;
	access: React.ReactNode;
	actions?: React.ReactNode;
}

export default function StatusPageLinkRow({
	icon,
	title,
	hint,
	href,
	groups,
	probes,
	access,
	actions,
}: StatusPageLinkRowProps) {
	const { t } = useTranslation();

	return (
		<TableRow className="h-13">
			<RowTitleCell icon={icon} title={title} hint={hint} iconClassName="bg-primary/10 text-primary" />

			<TableCell label={t('status_pages.table.address')}>
				<a
					href={href}
					target="_blank"
					rel="noreferrer"
					title={href}
					className="text-muted-foreground hover:text-foreground inline-flex max-w-64 items-center gap-1.5 underline-offset-4 hover:underline"
				>
					<span className="truncate">{href}</span>
					<ExternalLink className="size-3 shrink-0" />
				</a>
			</TableCell>

			<TableCell label={t('status_pages.table.groups')} className="tabular">
				{groups}
			</TableCell>
			<TableCell label={t('status_pages.table.probes')} className="tabular">
				{probes}
			</TableCell>
			<TableCell label={t('status_pages.table.access')}>{access}</TableCell>

			<Can permission="status_pages.manage">
				<TableCell>
					<RowActions>{actions}</RowActions>
				</TableCell>
			</Can>
		</TableRow>
	);
}
