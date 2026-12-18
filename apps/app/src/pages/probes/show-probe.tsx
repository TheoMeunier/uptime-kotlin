import { useQuery } from '@tanstack/react-query';
import { Link, useParams, useSearchParams } from 'react-router';
import probeService from '@/features/probes/services/probeService.ts';
import { Button } from '@/components/atoms/button.tsx';
import { Pencil } from 'lucide-react';
import Can from '@/features/auth/components/can.tsx';
import { ButtonGroup } from '@/components/atoms/button-group.tsx';
import { Card, CardContent, CardDescription, CardTitle } from '@/components/atoms/card.tsx';
import ProbeMonitorChartBar from '@/features/probes/components/modules/probe-monitor-chart-bar.tsx';
import ProbeMonitorLog from '@/features/probes/components/modules/probe-monitor-log.tsx';
import ProbeStatus from '@/features/probes/components/modules/probe-status.tsx';
import ProbeTlsBadge from '@/features/probes/components/modules/probe-tls-badge.tsx';
import { useTranslation } from 'react-i18next';
import { Skeleton } from '@/components/atoms/skeleton.tsx';
import { useState } from 'react';
import { type ProbeShow, ProbeShowSchema } from '@/features/probes/schemas/probe-response.schema.ts';
import ProbeUptime from '@/features/probes/components/modules/probe-uptime.tsx';
import ProbeResponseTime from '@/features/probes/components/modules/probe-response-time.tsx';
import ErrorState from '@/components/molecules/error-state.tsx';
import CheckProbeNowButton from '@/features/probes/components/actions/check-probe-now-button.tsx';
import ProbeActionsMenu from '@/features/probes/components/actions/probe-actions-menu.tsx';
import MaintenanceBanner from '@/features/maintenances/components/maintenance-banner.tsx';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/atoms/tabs.tsx';
import ProbeIncidents from '@/features/incidents/components/probe-incidents.tsx';
import ProbePushUrl from '@/features/probes/components/modules/probe-push-url.tsx';
import ProbeTags from '@/features/tags/components/probe-tags.tsx';
import ProbeProtocol from '@/features/probes/enums/probe-enum.ts';

const POLL_MIN_MS = 15_000;
const POLL_MAX_MS = 120_000;

function pollIntervalFor(probeIntervalSeconds: number | undefined): number {
	if (!probeIntervalSeconds || !Number.isFinite(probeIntervalSeconds)) return POLL_MAX_MS;

	return Math.min(Math.max(probeIntervalSeconds * 1000, POLL_MIN_MS), POLL_MAX_MS);
}

type ProbeTab = 'logs' | 'incidents';

function useProbeTab(): [ProbeTab, (tab: string) => void] {
	const [searchParams, setSearchParams] = useSearchParams();
	const tab: ProbeTab = searchParams.get('tab') === 'incidents' ? 'incidents' : 'logs';

	const select = (next: string) => {
		const params = new URLSearchParams(searchParams);
		if (next === 'incidents') params.set('tab', next);
		else params.delete('tab');
		setSearchParams(params, { replace: true });
	};

	return [tab, select];
}

export function ShowProbe() {
	const { t } = useTranslation();
	const params = useParams();
	const [hours, setHours] = useState(1);
	const [tab, selectTab] = useProbeTab();

	const { data, isLoading, isFetching, isError, refetch } = useQuery({
		queryKey: ['probe', params.probeId!, hours],
		queryFn: async () => {
			return probeService.getProbe<ProbeShow>(params.probeId!, hours, ProbeShowSchema);
		},
		placeholderData: (previousData) => previousData,
		refetchInterval: (query) => pollIntervalFor(query.state.data?.probe.interval),
	});

	if (isLoading) return <ShowProbeSkeleton />;
	if (isError || !data) return <ErrorState onRetry={() => refetch()} />;

	const isRefetching = isFetching && !isLoading;
	const hasOngoingIncident = data.incident_periods.some((period) => !period.ended_at);

	return (
		<div className="space-y-4">
			<section className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
				<div className="min-w-0">
					<h1 className="truncate text-2xl font-semibold tracking-tight">{data.probe.name}</h1>
					<p className="text-muted-foreground mt-1 truncate text-sm">{data.probe.url}</p>
					<ProbeTags probeId={data.probe.id} />
				</div>

				<div className="shrink-0">
					<ButtonGroup>
						<Can permission="probes.check">
							<CheckProbeNowButton probeId={data.probe.id} enabled={data.probe.enabled} />
						</Can>
						<Can permission="probes.update">
							<Button variant="outline" asChild>
								<Link to={`/monitors/${data.probe.id}/edit`}>
									<Pencil /> {t('button.actions.edit')}
								</Link>
							</Button>
						</Can>
						<ProbeActionsMenu probeId={data.probe.id} probeName={data.probe.name} enabled={data.probe.enabled} />
					</ButtonGroup>
				</div>
			</section>

			<MaintenanceBanner probeId={data.probe.id} current={data.maintenance} next={data.next_maintenance} />

			<section>
				<Card>
					<CardContent>
						<div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
							<div>
								<CardTitle className="text-xl">{t('monitors.title.final_hour')}</CardTitle>
								<CardDescription className="mt-1">
									{data.probe.protocol === ProbeProtocol.PUSH
										? t('monitors.push.check_description')
										: t('monitors.description.check_interval', {
												interval: data.probe.interval,
											})}
								</CardDescription>
							</div>
							<div className="flex flex-wrap items-center gap-2 sm:shrink-0">
								<ProbeTlsBadge
									expiresAt={data.probe.tls_expires_at}
									checkedAt={data.probe.tls_checked_at}
									warningDays={data.probe.content?.tls_expiry_warning_days}
								/>
								<ProbeStatus status={data.probe.status} />
							</div>
						</div>
						<ProbeUptime uptimes={data.uptimes} />
						<ProbeMonitorChartBar monitors={data.monitors} probeStatus={data.probe.status} barCount={60} />
						<div className="flex justify-between text-xs text-muted-foreground mt-1">
							<span>{t('monitors.description.one_hour_ago')}</span>
							<span>{t('monitors.description.now')}</span>
						</div>
					</CardContent>
				</Card>
			</section>

			{data.push && (
				<section>
					<ProbePushUrl
						probeId={data.probe.id}
						push={data.push}
						periodSeconds={data.probe.content?.period_seconds}
						graceSeconds={data.probe.content?.grace_seconds}
					/>
				</section>
			)}

			<section
				className={isRefetching ? 'opacity-60 transition-opacity' : 'transition-opacity'}
				aria-busy={isRefetching}
			>
				<ProbeResponseTime
					monitors={data.monitors}
					responseTimes={data.response_times}
					lastHour={hours}
					setLastHour={setHours}
					maintenancePeriods={data.maintenance_periods}
					incidentPeriods={data.incident_periods}
				/>
			</section>

			<Tabs value={tab} onValueChange={selectTab} className="gap-3">
				<TabsList>
					<TabsTrigger value="logs">{t('monitors.tabs.logs')}</TabsTrigger>
					<TabsTrigger value="incidents">
						{t('monitors.tabs.incidents')}
						{hasOngoingIncident && (
							<>
								<span className="bg-status-down h-1.5 w-1.5 animate-pulse rounded-full" />
								<span className="sr-only">{t('incidents.ongoing.title')}</span>
							</>
						)}
					</TabsTrigger>
				</TabsList>

				<TabsContent value="logs">
					<section
						className={isRefetching ? 'opacity-60 transition-opacity' : 'transition-opacity'}
						aria-busy={isRefetching}
					>
						<ProbeMonitorLog probeId={data.probe.id} monitors={data.monitors} />
					</section>
				</TabsContent>

				<TabsContent value="incidents">
					<ProbeIncidents key={data.probe.id} probeId={data.probe.id} />
				</TabsContent>
			</Tabs>
		</div>
	);
}

function ShowProbeSkeleton() {
	return (
		<div className="space-y-4">
			<section className="flex items-center justify-between">
				<div className="flex flex-col gap-2.5">
					<Skeleton className="h-8 w-64 rounded-lg" />
					<Skeleton className="h-4 w-80" />
				</div>
				<div className="flex">
					<Skeleton className="h-9 w-32 rounded-l-lg rounded-r-none" />
					<Skeleton className="h-9 w-20 rounded-none ml-px" />
					<Skeleton className="h-9 w-10 rounded-r-lg rounded-l-none ml-px" />
				</div>
			</section>

			<section>
				<Card>
					<CardContent>
						<div className="flex items-center justify-between mb-5">
							<div className="flex flex-col gap-2">
								<Skeleton className="h-5 w-44" />
								<Skeleton className="h-3.5 w-60" />
							</div>
							<Skeleton className="h-7 w-24 rounded-full" />
						</div>

						<div className="flex gap-1 mb-3.5">
							<Skeleton className="flex-1 h-7 rounded" />
							<Skeleton className="flex-1 h-7 rounded" />
							<Skeleton className="flex-1 h-7 rounded" />
						</div>

						<div className="flex items-end gap-0.5 h-16">
							{[
								30, 75, 55, 90, 40, 65, 85, 50, 70, 35, 60, 95, 45, 80, 25, 70, 55, 88, 42, 67, 33, 78, 52, 92, 48, 63,
								38, 82, 58, 100,
							].map((h, i) => (
								<Skeleton key={i} className="flex-1 rounded-t-sm rounded-b-none" style={{ height: `${h}%` }} />
							))}
						</div>

						<div className="flex justify-between mt-1.5">
							<Skeleton className="h-2.5 w-20" />
							<Skeleton className="h-2.5 w-14" />
						</div>
					</CardContent>
				</Card>
			</section>

			<section>
				<Card>
					<CardContent>
						<div className="flex items-center justify-between mb-4">
							<Skeleton className="h-5 w-48" />
							<div className="flex">
								<Skeleton className="h-8 w-11 rounded-l-md rounded-r-none" />
								<Skeleton className="h-8 w-11 rounded-none ml-px" />
								<Skeleton className="h-8 w-11 rounded-r-md rounded-l-none ml-px" />
							</div>
						</div>
						<Skeleton className="h-[300px] w-full rounded-lg" />
					</CardContent>
				</Card>
			</section>

			<section>
				<Card>
					<CardContent>
						<Skeleton className="h-5 w-40 mb-4" />
						<div className="space-y-2.5">
							{[130, 110, 145, 120, 100, 135, 115, 125].map((w, i) => (
								<div key={i} className="flex items-center gap-3 p-3 border rounded-lg">
									<Skeleton className="h-4 w-4 rounded-full shrink-0" />
									<Skeleton className={`h-3.5 w-[${w}px]`} />
									<Skeleton className="h-3.5 w-20" />
									<Skeleton className="h-3.5 flex-1" />
								</div>
							))}
						</div>
					</CardContent>
				</Card>
			</section>
		</div>
	);
}
