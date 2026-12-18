import { useTranslation } from 'react-i18next';
import { TableCell, TableRow } from '@/components/atoms/table.tsx';
import RowActions from '@/components/molecules/row-actions.tsx';
import RowTitleCell from '@/components/molecules/row-title-cell.tsx';
import AnnouncementSeverityLabel from '@/features/announcements/components/listing/announcement-severity-label.tsx';
import AnnouncementStateBadge from '@/features/announcements/components/listing/announcement-state-badge.tsx';
import AnnouncementTargets from '@/features/announcements/components/listing/announcement-targets.tsx';
import DeleteAnnouncementDialogue from '@/features/announcements/components/actions/delete-announcement-dialogue.tsx';
import EndAnnouncementButton from '@/features/announcements/components/actions/end-announcement-button.tsx';
import UpdateAnnouncementDialogue from '@/features/announcements/components/actions/update-announcement-dialogue.tsx';
import Can from '@/features/auth/components/can.tsx';
import { SEVERITY_STYLE } from '@/features/announcements/lib/severity.ts';
import { formatDateTime, formatShortDateTime } from '@/lib/datetime.ts';
import type { Announcement } from '@/features/announcements/schemas/announcement.schema.ts';

export default function AnnouncementRow({ announcement }: { announcement: Announcement }) {
	const { t, i18n } = useTranslation();
	const style = SEVERITY_STYLE[announcement.severity];

	return (
		<TableRow>
			<RowTitleCell icon={style.icon} title={announcement.title} iconClassName={style.panel} />
			<TableCell label={t('announcements.table.severity')}>
				<AnnouncementSeverityLabel severity={announcement.severity} />
			</TableCell>

			<TableCell label={t('announcements.table.state')}>
				<AnnouncementStateBadge state={announcement.state} />
			</TableCell>
			<TableCell
				label={t('announcements.table.starts')}
				className="text-muted-foreground tabular"
				title={formatDateTime(announcement.starts_at, i18n.language)}
			>
				{formatShortDateTime(announcement.starts_at, i18n.language)}
			</TableCell>
			<TableCell
				label={t('announcements.table.ends')}
				className="text-muted-foreground tabular"
				title={
					announcement.ends_at ? formatDateTime(announcement.ends_at, i18n.language) : t('announcements.table.no_end')
				}
			>
				{announcement.ends_at ? formatShortDateTime(announcement.ends_at, i18n.language) : '—'}
			</TableCell>

			<TableCell label={t('announcements.table.pages')}>
				<AnnouncementTargets announcement={announcement} />
			</TableCell>

			<Can permission="announcements.manage">
				<TableCell>
					<RowActions>
						{announcement.state === 'ACTIVE' && <EndAnnouncementButton announcementId={announcement.id} />}
						<UpdateAnnouncementDialogue announcementId={announcement.id} />
						<DeleteAnnouncementDialogue announcementId={announcement.id} title={announcement.title} />
					</RowActions>
				</TableCell>
			</Can>
		</TableRow>
	);
}
