import { Link, useNavigate } from 'react-router';
import { useTranslation } from 'react-i18next';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { Bug, Compass, LogOut, Settings, Shield } from 'lucide-react';
import { Button } from '@/components/atoms/button.tsx';
import { Avatar, AvatarFallback } from '@/components/atoms/avatar.tsx';
import {
	DropdownMenu,
	DropdownMenuContent,
	DropdownMenuGroup,
	DropdownMenuItem,
	DropdownMenuLabel,
	DropdownMenuSeparator,
	DropdownMenuTrigger,
} from '@/components/atoms/dropdown-menu.tsx';
import useCurrentUser from '@/features/auth/hooks/useCurrentUser.ts';
import authServices from '@/features/auth/services/authServices.ts';
import { usePermissions } from '@/features/auth/lib/role.ts';
import { allowedAdminSections } from '@/features/admin/lib/admin-sections.ts';
import UserRoleBadge from '@/features/users/components/listing/user-role-badge.tsx';
import versionService from '@/features/version/services/versionService.ts';
import { newIssueUrl } from '@/lib/links.ts';
import { getInitials } from '@/lib/utils.ts';

export default function UserMenu({ onStartTour }: { onStartTour: () => void }) {
	const { t } = useTranslation();
	const user = useCurrentUser();
	const navigate = useNavigate();
	const queryClient = useQueryClient();
	const { role, can } = usePermissions();

	const { data: version } = useQuery({
		queryKey: ['version'],
		queryFn: () => versionService.getVersion(),
		staleTime: Infinity,
		retry: false,
	});

	const logout = async () => {
		await authServices.logout();
		navigate('/login');
		queryClient.clear();
	};

	return (
		<DropdownMenu>
			<DropdownMenuTrigger asChild>
				<Button
					variant="ghost"
					size="icon"
					className="rounded-full"
					data-tour="user-menu"
					aria-label={`${user.username} (${user.email})`}
				>
					<Avatar className="size-8">
						<AvatarFallback className="bg-foreground text-background text-xs font-semibold">
							{getInitials(user.username)}
						</AvatarFallback>
					</Avatar>
				</Button>
			</DropdownMenuTrigger>
			<DropdownMenuContent className="w-64 rounded-lg" align="end" sideOffset={6}>
				<DropdownMenuLabel className="p-0 font-normal">
					<div className="flex items-center gap-2 px-1 py-1.5 text-left text-sm">
						<Avatar className="size-8">
							<AvatarFallback className="bg-foreground text-background text-xs font-semibold">
								{getInitials(user.username)}
							</AvatarFallback>
						</Avatar>
						<div className="grid flex-1 text-left text-sm leading-tight">
							<span className="truncate font-medium">{user.username}</span>
							<span className="text-muted-foreground truncate text-xs">{user.email}</span>
						</div>
					</div>
					<div className="px-1 pb-1.5">{role && <UserRoleBadge role={role === 'admin' ? 'ADMIN' : 'VIEWER'} />}</div>
				</DropdownMenuLabel>

				<DropdownMenuSeparator />
				<DropdownMenuGroup>
					<DropdownMenuItem asChild>
						<Link to="/profile">
							<Settings />
							{t('layout.sidebar.settings')}
						</Link>
					</DropdownMenuItem>

					{allowedAdminSections(can).length > 0 && (
						<DropdownMenuItem asChild>
							<Link to="/admin">
								<Shield />
								{t('layout.sidebar.administration')}
							</Link>
						</DropdownMenuItem>
					)}
				</DropdownMenuGroup>

				<DropdownMenuSeparator />
				<DropdownMenuGroup>
					<DropdownMenuItem onSelect={onStartTour}>
						<Compass />
						{t('layout.sidebar.guide')}
					</DropdownMenuItem>

					<DropdownMenuItem asChild>
						<a href={newIssueUrl({ version: version?.version })} target="_blank" rel="noopener noreferrer">
							<Bug />
							{t('layout.sidebar.report_issue')}
							<span className="sr-only">{t('layout.sidebar.new_tab')}</span>
						</a>
					</DropdownMenuItem>
				</DropdownMenuGroup>

				<DropdownMenuSeparator />
				<DropdownMenuItem onClick={logout}>
					<LogOut />
					{t('layout.sidebar.logout')}
				</DropdownMenuItem>
			</DropdownMenuContent>
		</DropdownMenu>
	);
}
