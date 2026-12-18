import { useTranslation } from 'react-i18next';
import { cn } from '@/lib/utils.ts';
import type { AnnouncementState } from '@/features/announcements/schemas/announcement.schema.ts';

const STATE_STYLE = {
	ACTIVE: 'bg-status-up-bg text-status-up-fg',
	SCHEDULED: 'bg-status-maintenance-bg text-status-maintenance-fg',
	ENDED: 'bg-muted text-muted-foreground',
} as const;

export default function AnnouncementStateBadge({ state }: { state: AnnouncementState }) {
	const { t } = useTranslation();

	return (
		<span className={cn('rounded-full px-2.5 py-0.5 text-xs font-medium', STATE_STYLE[state])}>
			{t(`announcements.state.${state}`)}
		</span>
	);
}
