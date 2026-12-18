import { useTranslation } from 'react-i18next';
import { Activity } from 'lucide-react';
import { Card, CardContent } from '@/components/atoms/card.tsx';
import EmptyState from '@/components/molecules/empty-state.tsx';

export default function StatusPagesEmptyState() {
	const { t } = useTranslation();

	return (
		<Card>
			<CardContent>
				<EmptyState
					icon={Activity}
					title={t('status_pages.empty.title')}
					description={t('status_pages.empty.description')}
				/>
			</CardContent>
		</Card>
	);
}
