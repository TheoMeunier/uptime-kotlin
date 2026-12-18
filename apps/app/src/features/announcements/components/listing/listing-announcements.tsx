import { useTranslation } from 'react-i18next';
import { Table, TableBody, TableHead, TableHeader, TableRow } from '@/components/atoms/table.tsx';
import AnnouncementRow from '@/features/announcements/components/listing/announcement-row.tsx';
import Can from '@/features/auth/components/can.tsx';
import type { Announcement } from '@/features/announcements/schemas/announcement.schema.ts';

export default function ListingAnnouncements({ announcements }: { announcements: Announcement[] }) {
	const { t } = useTranslation();

	return (
		<Table centered>
			<TableHeader>
				<TableRow>
					<TableHead>{t('announcements.table.title')}</TableHead>
					<TableHead>{t('announcements.table.severity')}</TableHead>
					<TableHead>{t('announcements.table.state')}</TableHead>
					<TableHead>{t('announcements.table.starts')}</TableHead>
					<TableHead>{t('announcements.table.ends')}</TableHead>
					<TableHead>{t('announcements.table.pages')}</TableHead>
					<Can permission="announcements.manage">
						<TableHead className="w-px text-right">{t('announcements.table.actions')}</TableHead>
					</Can>
				</TableRow>
			</TableHeader>

			<TableBody>
				{announcements.map((announcement) => (
					<AnnouncementRow key={announcement.id} announcement={announcement} />
				))}
			</TableBody>
		</Table>
	);
}
