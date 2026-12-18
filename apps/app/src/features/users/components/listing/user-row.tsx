import { useTranslation } from 'react-i18next';
import { KeyRound, ShieldCheck, UserCog, UserRound } from 'lucide-react';
import { Badge } from '@/components/atoms/badge.tsx';
import { TableCell, TableRow } from '@/components/atoms/table.tsx';
import RowActions from '@/components/molecules/row-actions.tsx';
import RowTitleCell from '@/components/molecules/row-title-cell.tsx';
import RemoveUserDialogue from '@/features/users/components/actions/remove-user-dialogue.tsx';
import ResetPasswordDialogue from '@/features/users/components/actions/reset-password-dialogue.tsx';
import DisableTwoFactorUserDialogue from '@/features/users/components/actions/disable-two-factor-dialogue.tsx';
import UserRoleBadge from '@/features/users/components/listing/user-role-badge.tsx';
import type { User } from '@/features/users/schemas/user.schema.ts';

export default function UserRow({ user, isLastAdmin }: { user: User; isLastAdmin: boolean }) {
	const { t } = useTranslation();

	return (
		<TableRow>
			<RowTitleCell icon={user.role === 'ADMIN' ? UserCog : UserRound} title={user.name} className="w-[30%]">
				{user.current && (
					<Badge variant="outline" className="shrink-0 font-normal">
						{t('users.you')}
					</Badge>
				)}
				{user.two_factor_enabled && (
					<span
						role="img"
						className="shrink-0"
						aria-label={t('two_factor.admin.badge_hint')}
						title={t('two_factor.admin.badge_hint')}
					>
						<ShieldCheck className="text-status-up-fg size-4" />
					</span>
				)}
				{user.must_change_password && (
					<span
						role="img"
						className="shrink-0"
						aria-label={t('users.reset_pending')}
						title={t('users.reset_pending_hint')}
					>
						<KeyRound className="text-status-degraded-fg size-4" />
					</span>
				)}
			</RowTitleCell>

			<TableCell
				label={t('users.table.email')}
				className="text-muted-foreground w-[30%] max-w-0 min-w-44 truncate text-left!"
				title={user.email}
			>
				{user.email}
			</TableCell>

			<TableCell label={t('users.table.role')}>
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
