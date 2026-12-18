import { useTranslation } from 'react-i18next';
import { cn } from '@/lib/utils.ts';
import { SEVERITY_STYLE } from '@/features/announcements/lib/severity.ts';
import type { AnnouncementSeverity } from '@/features/announcements/schemas/announcement.schema.ts';

export default function AnnouncementSeverityLabel({ severity }: { severity: AnnouncementSeverity }) {
	const { t } = useTranslation();
	return (
		<span className={cn('text-xs font-medium', SEVERITY_STYLE[severity].tone)}>
			{t(`announcements.severity.${severity}`)}
		</span>
	);
}
