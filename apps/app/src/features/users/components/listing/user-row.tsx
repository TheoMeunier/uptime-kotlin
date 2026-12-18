import { useTranslation } from 'react-i18next';
import { Avatar, AvatarFallback } from '@/components/atoms/avatar.tsx';
import { Badge } from '@/components/atoms/badge.tsx';
import { TableCell, TableRow } from '@/components/atoms/table.tsx';
import RowActions from '@/components/molecules/row-actions.tsx';
import { getInitials } from '@/lib/utils.ts';
import RemoveUserDialogue from '@/features/users/components/actions/remove-user-dialogue.tsx';
import ResetPasswordDialogue from '@/features/users/components/actions/reset-password-dialogue.tsx';
import DisableTwoFactorUserDialogue from '@/features/users/components/actions/disable-two-factor-dialogue.tsx';
import UserRoleBadge from '@/features/users/components/listing/user-role-badge.tsx';
import type { User } from '@/features/users/schemas/user.schema.ts';

export default function UserRow({ user, isLastAdmin }: { user: User; isLastAdmin: boolean }) {
	const { t } = useTranslation();

	return (
		<TableRow>
			<TableCell>
				<div className="flex items-center gap-3">
					<Avatar className="size-8 rounded-lg">
						<AvatarFallback className="rounded-lg text-xs">{getInitials(user.name)}</AvatarFallback>
					</Avatar>
					<div>
						<div className="flex items-center gap-2 font-medium">
							<span className="max-w-60 truncate" title={user.name}>
								{user.name}
							</span>
							{user.current && (
								<Badge variant="outline" className="font-normal">
									{t('users.you')}
								</Badge>
							)}
							{user.two_factor_enabled && (
								<Badge variant="outline" className="font-normal" title={t('two_factor.admin.badge_hint')}>
									{t('two_factor.admin.badge')}
								</Badge>
							)}
							{user.must_change_password && (
								<Badge variant="outline" className="font-normal" title={t('users.reset_pending_hint')}>
									{t('users.reset_pending')}
								</Badge>
							)}
						</div>
						<div className="text-muted-foreground max-w-72 truncate text-xs" title={user.email}>
							{user.email}
						</div>
					</div>
				</div>
			</TableCell>

			<TableCell>
				<UserRoleBadge role={user.role} />
			</TableCell>

			<TableCell>
				<RowActions>
					{user.two_factor_enabled && !user.current && <DisableTwoFactorUserDialogue user={user} />}
					<ResetPasswordDialogue user={user} disabled={user.current} />
					<RemoveUserDialogue user={user} disabled={user.current || isLastAdmin} />
				</RowActions>
			</TableCell>
		</TableRow>
	);
}
