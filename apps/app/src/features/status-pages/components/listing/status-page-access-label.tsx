import { useTranslation } from 'react-i18next';
import { Globe, Lock } from 'lucide-react';
import { Badge } from '@/components/atoms/badge.tsx';

export default function StatusPageAccessLabel({ isPrivate }: { isPrivate: boolean }) {
	const { t } = useTranslation();
	const Icon = isPrivate ? Lock : Globe;

	return (
		<Badge variant={isPrivate ? 'secondary' : 'outline'} className="font-normal">
			<Icon />
			{t(isPrivate ? 'status_pages.private' : 'status_pages.table.public')}
		</Badge>
	);
}
