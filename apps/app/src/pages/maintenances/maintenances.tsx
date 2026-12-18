import { useTranslation } from 'react-i18next';
import { Wrench } from 'lucide-react';
import { Card, CardContent } from '@/components/atoms/card.tsx';
import EmptyState from '@/components/molecules/empty-state.tsx';
import ErrorState from '@/components/molecules/error-state.tsx';
import TableSkeleton from '@/components/molecules/table-skeleton.tsx';
import useMaintenances from '@/features/maintenances/hooks/useMaintenances.ts';
import ListingMaintenance from '@/features/maintenances/components/listing-maintenance.tsx';
import MaintenanceDialogue from '@/features/maintenances/components/actions/maintenance-dialogue.tsx';
import Can from '@/features/auth/components/can.tsx';

export default function Maintenances() {
	const { t } = useTranslation();
	const { data, isLoading, isError, refetch } = useMaintenances();

	if (isError) return <ErrorState onRetry={() => refetch()} />;

	return (
		<div className="space-y-4">
			<section className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
				<div className="min-w-0">
					<h1 className="truncate text-2xl font-semibold tracking-tight">{t('maintenances.title.index')}</h1>
					<p className="text-muted-foreground mt-1 text-sm">{t('maintenances.description.index')}</p>
				</div>

				<Can permission="maintenances.manage">
					<div className="shrink-0">
						<MaintenanceDialogue />
					</div>
				</Can>
			</section>

			<Card>
				<CardContent>
					{isLoading ? (
						<TableSkeleton rows={4} />
					) : data && data.length > 0 ? (
						<ListingMaintenance maintenances={data} />
					) : (
						<EmptyState
							icon={Wrench}
							title={t('maintenances.empty.title')}
							description={t('maintenances.empty.description')}
						/>
					)}
				</CardContent>
			</Card>
		</div>
	);
}
