import {
	Sidebar,
	SidebarContent,
	SidebarFooter,
	SidebarGroup,
	SidebarGroupLabel,
	SidebarHeader,
	SidebarInset,
	SidebarMenu,
	SidebarMenuButton,
	SidebarMenuItem,
	SidebarProvider,
	SidebarTrigger,
} from '@/components/atoms/sidebar.tsx';
import { Activity, Bell, BookOpen, Home, Megaphone, Plus, Siren, Tags, Wrench } from 'lucide-react';
import { Button } from '@/components/atoms/button.tsx';
import { Link, Outlet, useLocation } from 'react-router';
import { Suspense, useMemo } from 'react';
import { useQuery } from '@tanstack/react-query';
import useCurrentUser from '@/features/auth/hooks/useCurrentUser.ts';
import probeService from '@/features/probes/services/probeService.ts';
import type { ProbeListItem } from '@/features/probes/schemas/probe-response.schema.ts';
import { Separator } from '@/components/atoms/separator.tsx';
import { useTranslation } from 'react-i18next';
import { summarizeAttention } from '@/lib/status.ts';
import { buildCrumbs, currentPageLabel } from '@/lib/breadcrumb.ts';
import useTabStatus from '@/hooks/use-tab-status.ts';
import ThemeToggle from '@/components/molecules/theme-toggle.tsx';
import LastUpdated from '@/components/molecules/last-updated.tsx';
import SidebarMonitors from '@/components/molecules/sidebar-monitors.tsx';
import SidebarCollapsibleGroup from '@/components/molecules/sidebar-collapsible-group.tsx';
import SidebarVersion from '@/components/molecules/sidebar-version.tsx';
import UserMenu from '@/components/molecules/user-menu.tsx';
import PageBreadcrumb from '@/components/molecules/page-breadcrumb.tsx';
import GuidedTour from '@/features/onboarding/components/guided-tour.tsx';
import useOnboardingTour from '@/features/onboarding/hooks/useOnboardingTour.ts';
import { DemoBanner } from '@/features/demo/slots.ts';
import { usePermissions } from '@/features/auth/lib/role.ts';
import { DOCUMENTATION_URL } from '@/lib/links.ts';
import ReadOnlyBanner from '@/features/users/components/read-only-banner.tsx';
import { useOngoingIncidents } from '@/features/incidents/hooks/useIncidents.ts';

export default function Layout() {
	const { t } = useTranslation();
	const user = useCurrentUser();
	const { pathname } = useLocation();
	const tour = useOnboardingTour(user.email);
	const { role, can } = usePermissions();

	const { data, isLoading, dataUpdatedAt } = useQuery({
		queryKey: ['probes'],
		queryFn: async () => {
			return probeService.getProbes();
		},
		staleTime: 5 * 1000,
		refetchInterval: 60 * 1000,
		refetchOnWindowFocus: true,
		refetchIntervalInBackground: true,
	});

	const ongoingIncidents = useOngoingIncidents().data?.total ?? 0;

	const attention = useMemo(() => summarizeAttention(data?.map((probe: ProbeListItem) => probe.status)), [data]);
	const page = currentPageLabel(
		buildCrumbs(pathname, (id) => {
			const probe = data?.find((item: ProbeListItem) => item.id === id);
			return probe ? { label: probe.name } : { pending: true };
		}),
		t
	);

	useTabStatus({ ...attention, page });

	return (
		<SidebarProvider>
			<Sidebar>
				<SidebarHeader>
					<Link to="/dashboard" className="mb-2 flex items-center gap-2 px-2 py-1.5">
						<img src="/img/logo-ui.png" alt="" className="size-7 shrink-0" />
						<span className="text-lg leading-none font-semibold tracking-tight">Uptime Kotlin</span>
					</Link>
				</SidebarHeader>

				<SidebarContent className="flex min-h-0 flex-col gap-2 overflow-x-hidden overflow-y-auto p-2">
					{can('probes.create') && (
						<Button asChild className="flex w-full items-center gap-2 p-3 font-medium" data-tour="new-monitor">
							<Link to={'/monitors/new'}>
								<Plus size={18} /> {t('layout.sidebar.new_monitor')}
							</Link>
						</Button>
					)}
					<SidebarGroup className="shrink-0 p-0">
						<SidebarGroupLabel className="text-muted-foreground px-2 py-1 text-xs font-semibold">
							{t('layout.sidebar.groups.monitoring')}
						</SidebarGroupLabel>
						<SidebarMenu>
							<SidebarMenuItem>
								<SidebarMenuButton asChild isActive={pathname.startsWith('/dashboard')} data-tour="dashboard">
									<Link to={'/dashboard'}>
										<Home size={18} /> {t('layout.sidebar.dashboard')}
									</Link>
								</SidebarMenuButton>
							</SidebarMenuItem>
							<SidebarMenuItem>
								<SidebarMenuButton asChild isActive={pathname.startsWith('/incidents')} data-tour="incidents">
									<Link to={'/incidents'}>
										<Siren size={18} /> {t('layout.sidebar.incidents')}
										{ongoingIncidents > 0 && (
											<span className="bg-status-down ml-auto flex h-5 min-w-5 items-center justify-center rounded-full px-1.5 text-[11px] font-semibold text-white tabular-nums">
												{ongoingIncidents}
												<span className="sr-only">
													{' '}
													{t('layout.sidebar.ongoing_incidents', { count: ongoingIncidents })}
												</span>
											</span>
										)}
									</Link>
								</SidebarMenuButton>
							</SidebarMenuItem>
						</SidebarMenu>
					</SidebarGroup>

					<SidebarCollapsibleGroup
						label={t('layout.sidebar.groups.configuration')}
						storageKey="sidebar-configuration-collapsed"
						forceOpen={tour.open}
					>
						<SidebarMenu>
							<SidebarMenuItem>
								<SidebarMenuButton asChild isActive={pathname.startsWith('/maintenances')} data-tour="maintenances">
									<Link to={'/maintenances'}>
										<Wrench size={18} /> {t('layout.sidebar.maintenances')}
									</Link>
								</SidebarMenuButton>
							</SidebarMenuItem>
							<SidebarMenuItem>
								<SidebarMenuButton asChild isActive={pathname.startsWith('/status-pages')} data-tour="status-page">
									<Link to={'/status-pages'}>
										<Activity size={18} /> {t('layout.sidebar.status_page')}
									</Link>
								</SidebarMenuButton>
							</SidebarMenuItem>
							<SidebarMenuItem>
								<SidebarMenuButton asChild isActive={pathname.startsWith('/announcements')} data-tour="announcements">
									<Link to={'/announcements'}>
										<Megaphone size={18} /> {t('layout.sidebar.announcements')}
									</Link>
								</SidebarMenuButton>
							</SidebarMenuItem>
							{can('notifications.manage') && (
								<SidebarMenuItem>
									<SidebarMenuButton asChild isActive={pathname.startsWith('/notifications')} data-tour="notifications">
										<Link to={'/notifications'}>
											<Bell size={18} /> {t('layout.sidebar.notifications')}
										</Link>
									</SidebarMenuButton>
								</SidebarMenuItem>
							)}
							{can('tags.manage') && (
								<SidebarMenuItem>
									<SidebarMenuButton asChild isActive={pathname.startsWith('/tags')}>
										<Link to={'/tags'}>
											<Tags size={18} /> {t('layout.sidebar.tags')}
										</Link>
									</SidebarMenuButton>
								</SidebarMenuItem>
							)}
						</SidebarMenu>
					</SidebarCollapsibleGroup>

					<SidebarMonitors probes={data} isLoading={isLoading} />
				</SidebarContent>

				<SidebarFooter>
					<SidebarMenu>
						<SidebarMenuItem>
							<SidebarMenuButton asChild className="pr-20">
								<a href={DOCUMENTATION_URL} target="_blank" rel="noopener noreferrer">
									<BookOpen />
									{t('layout.sidebar.documentation')}
									<span className="sr-only">{t('layout.sidebar.new_tab')}</span>
								</a>
							</SidebarMenuButton>
							<SidebarVersion />
						</SidebarMenuItem>
					</SidebarMenu>
				</SidebarFooter>
			</Sidebar>

			<SidebarInset className="min-w-0">
				{DemoBanner && (
					<Suspense fallback={null}>
						<DemoBanner />
					</Suspense>
				)}
				{role === 'viewer' && <ReadOnlyBanner />}
				<header className="bg-background/95 sticky top-0 z-20 flex h-14 shrink-0 items-center gap-2 border-b px-4 backdrop-blur">
					<SidebarTrigger className="-ml-1" />
					<Separator orientation="vertical" className="mr-1 data-[orientation=vertical]:h-4" />
					<PageBreadcrumb />

					<div className="ml-auto flex shrink-0 items-center gap-2" data-tour="header-tools">
						<LastUpdated at={dataUpdatedAt} />
						<ThemeToggle />
						<UserMenu onStartTour={tour.start} />
					</div>
				</header>
				<main className="mx-auto w-full max-w-7xl min-w-0 flex-1 px-4 py-8">
					<Outlet />
				</main>
			</SidebarInset>

			{tour.open && <GuidedTour onClose={tour.close} />}
		</SidebarProvider>
	);
}
