import { useTranslation } from 'react-i18next';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/atoms/card.tsx';
import { Table, TableBody, TableHead, TableHeader, TableRow } from '@/components/atoms/table.tsx';
import TableSkeleton from '@/components/molecules/table-skeleton.tsx';
import CreateUserDialogue from '@/features/users/components/actions/create-user-dialogue.tsx';
import UserRow from '@/features/users/components/listing/user-row.tsx';
import useUsers from '@/features/users/hooks/useUsers.ts';

export default function ListingUsers() {
	const { t } = useTranslation();
	const { data, isLoading } = useUsers();
	const adminCount = data?.filter((user) => user.role === 'ADMIN').length ?? 0;

	return (
		<Card>
			<CardHeader className="flex flex-row items-start justify-between gap-4 space-y-0">
				<div>
					<CardTitle>{t('users.title.index')}</CardTitle>
					<CardDescription className="mt-1.5">{t('users.description.index')}</CardDescription>
				</div>
				<CreateUserDialogue />
			</CardHeader>

			<CardContent>
				{isLoading || !data ? (
					<TableSkeleton rows={2} />
				) : (
					<Table centered>
						<TableHeader>
							<TableRow>
								<TableHead>{t('users.table.user')}</TableHead>
								<TableHead className="text-left!">{t('users.table.email')}</TableHead>
								<TableHead>{t('users.table.role')}</TableHead>
								<TableHead className="w-px text-right">{t('users.table.actions')}</TableHead>
							</TableRow>
						</TableHeader>
						<TableBody>
							{data.map((user) => (
								<UserRow key={user.id} user={user} isLastAdmin={user.role === 'ADMIN' && adminCount <= 1} />
							))}
						</TableBody>
					</Table>
				)}
			</CardContent>
		</Card>
	);
}
