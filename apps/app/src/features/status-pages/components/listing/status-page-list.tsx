import { useTranslation } from 'react-i18next';
import { Card, CardContent } from '@/components/atoms/card.tsx';
import { Table, TableBody, TableHead, TableHeader, TableRow } from '@/components/atoms/table.tsx';
import Can from '@/features/auth/components/can.tsx';
import GlobalStatusPageRow from '@/features/status-pages/components/listing/global-status-page-row.tsx';
import StatusPageRow from '@/features/status-pages/components/listing/status-page-row.tsx';
import StatusPageRowSkeleton from '@/features/status-pages/components/listing/status-page-row-skeleton.tsx';
import type { StatusPageListItem } from '@/features/status-pages/schemas/status-page.schema.ts';

const SKELETON_ROWS = 3;

interface StatusPageListProps {
	pages?: StatusPageListItem[];
	isLoading: boolean;
}

export default function StatusPageList({ pages, isLoading }: StatusPageListProps) {
	const { t } = useTranslation();

	return (
		<Card>
			<CardContent>
				<Table centered>
					<TableHeader>
						<TableRow>
							<TableHead>{t('status_pages.table.page')}</TableHead>
							<TableHead>{t('status_pages.table.address')}</TableHead>
							<TableHead>{t('status_pages.table.groups')}</TableHead>
							<TableHead>{t('status_pages.table.probes')}</TableHead>
							<TableHead>{t('status_pages.table.access')}</TableHead>
							<Can permission="status_pages.manage">
								<TableHead className="w-px text-right">{t('status_pages.table.actions')}</TableHead>
							</Can>
						</TableRow>
					</TableHeader>

					<TableBody>
						<GlobalStatusPageRow />

						{isLoading
							? Array.from({ length: SKELETON_ROWS }).map((_, index) => <StatusPageRowSkeleton key={index} />)
							: pages?.map((page) => <StatusPageRow key={page.id} page={page} />)}
					</TableBody>
				</Table>
			</CardContent>
		</Card>
	);
}
