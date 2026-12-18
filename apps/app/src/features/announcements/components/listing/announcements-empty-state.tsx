import { useTranslation } from 'react-i18next';
import { Megaphone } from 'lucide-react';
import EmptyState from '@/components/molecules/empty-state.tsx';

export default function AnnouncementsEmptyState() {
	const { t } = useTranslation();

	return (
		<EmptyState
			icon={Megaphone}
			title={t('announcements.empty.title')}
			description={t('announcements.empty.description')}
		/>
	);
}
