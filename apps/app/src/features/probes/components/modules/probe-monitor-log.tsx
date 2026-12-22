import { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Card, CardDescription, CardTitle } from '@/components/atoms/card.tsx';
import type { Monitor } from '@/features/probes/schemas/probe-monitor.schema.ts';
import ProbeStatusEnum from '@/features/probes/enums/probe-status.enum.ts';
import LogFilterButton from '@/features/probes/components/modules/log-filter-button.tsx';
import PurgeProbeLogsDialogue from '@/features/probes/components/actions/purge-probe-logs-dialogue.tsx';
import ExportProbeLogsButton from '@/features/probes/components/actions/export-probe-logs-button.tsx';
import Can from '@/features/auth/components/can.tsx';
import { cn } from '@/lib/utils.ts';
import { getStatusTokens } from '@/lib/status.ts';
import { formatShortDateTime } from '@/lib/datetime.ts';

const filters = [
	{ key: 'all', labelKey: 'monitors.logs.filter_all' },
	{ key: ProbeStatusEnum.SUCCESS, labelKey: 'monitors.logs.filter_success' },
	{ key: ProbeStatusEnum.DEGRADED, labelKey: 'monitors.logs.filter_degraded' },
	{ key: ProbeStatusEnum.FAILURE, labelKey: 'monitors.logs.filter_errors' },
] as const;

type FilterKey = 'all' | ProbeStatusEnum;

const SLOW_RESPONSE_MS = 300;

const PAGE_SIZE = 30;

export default function ProbeMonitorLog({ probeId, monitors }: { probeId: string; monitors: Monitor[] }) {
	const { t, i18n } = useTranslation();
	const [activeFilter, setActiveFilter] = useState<FilterKey>('all');
	const [visibleCount, setVisibleCount] = useState(PAGE_SIZE);
	const sentinelRef = useRef<HTMLDivElement>(null);

	const sorted = monitors?.slice().reverse() ?? [];
	const filtered = activeFilter === 'all' ? sorted : sorted.filter((m) => m.status === activeFilter);
	const countByStatus = (status: ProbeStatusEnum) => sorted.filter((m) => m.status === status).length;

	const visible = filtered.slice(0, visibleCount);
	const hasMore = visibleCount < filtered.length;

	useEffect(() => setVisibleCount(PAGE_SIZE), [activeFilter]);

	useEffect(() => {
		const node = sentinelRef.current;
		if (!node || !hasMore) return;

		const observer = new IntersectionObserver(
			(entries) => {
				if (entries[0]?.isIntersecting) {
					setVisibleCount((count) => count + PAGE_SIZE);
				}
			},
			{ rootMargin: '300px' }
		);

		observer.observe(node);
		return () => observer.disconnect();
	}, [hasMore]);

	return (
		<Card className="space-y-0">
			<div className="px-6">
				<div className="flex flex-wrap items-center justify-between gap-3">
					<div>
						<CardTitle>{t('monitors.logs.title')}</CardTitle>
						<CardDescription className="mt-1">{t('monitors.logs.description')}</CardDescription>
					</div>
					<div className="flex flex-wrap items-center gap-2">
						<ExportProbeLogsButton probeId={probeId} />
						<Can permission="probes.purge_logs">
							<PurgeProbeLogsDialogue probeId={probeId} disabled={sorted.length === 0} />
						</Can>
					</div>
				</div>
			</div>

			<div className="flex flex-wrap items-center gap-1 px-6">
				{filters.map(({ key, labelKey }) => {
					const count = key === 'all' ? sorted.length : countByStatus(key);
					return (
						<LogFilterButton
							key={key}
							label={t(labelKey)}
							count={count}
							isActive={activeFilter === key}
							dotClassName={key === 'all' ? undefined : getStatusTokens(key).solid}
							onClick={() => setActiveFilter(key)}
						/>
					);
				})}
			</div>

			<div className="-mt-2 -mb-6 max-h-[32rem] overflow-y-auto rounded-b-lg border-t font-mono text-xs [scrollbar-width:thin]">
				<div className="bg-card text-muted-foreground sticky top-0 z-10 hidden gap-x-4 sm:gap-x-6 border-b py-2 px-6 font-sans font-medium sm:grid sm:grid-cols-[7.5rem_8rem_7.5rem_minmax(0,1fr)]">
					<span>{t('monitors.logs.column.date')}</span>
					<span>{t('monitors.logs.column.status')}</span>
					<span>{t('monitors.logs.column.response_time')}</span>
					<span>{t('monitors.logs.column.message')}</span>
				</div>

				{visible.map((monitor) => {
					const tokens = getStatusTokens(monitor.status);
					const isSlow = monitor.response_time >= SLOW_RESPONSE_MS;
					const isHealthy = monitor.status === ProbeStatusEnum.SUCCESS;
					const isFailure = monitor.status === ProbeStatusEnum.FAILURE;

					return (
						<div
							key={monitor.id}
							className={cn(
								'grid grid-cols-[auto_1fr_auto] items-center gap-x-4 sm:gap-x-6 border-b border-l-2 border-b-border/60 border-l-transparent py-1.5 pr-6 pl-[1.375rem] last:border-b-0 sm:grid-cols-[7.5rem_8rem_7.5rem_minmax(0,1fr)]',
								isFailure && 'border-l-status-down bg-status-down-bg'
							)}
						>
							<span className="text-muted-foreground tabular whitespace-nowrap">
								{formatShortDateTime(monitor.run_at, i18n.language)}
							</span>

							<span
								className={cn(
									'flex items-center gap-2',
									isHealthy ? 'text-muted-foreground' : cn('font-medium', tokens.fg)
								)}
							>
								<span className={cn('size-1.5 shrink-0 rounded-full', tokens.solid)} aria-hidden />
								{t(tokens.labelKey)}
							</span>

							<span className={cn('tabular text-right sm:text-left', isSlow && 'text-status-degraded-fg')}>
								{monitor.response_time} ms
							</span>

							<p
								className={cn(
									'col-span-full min-w-0 break-words sm:col-span-1 sm:truncate',
									isFailure ? 'text-status-down-fg' : 'text-muted-foreground'
								)}
								title={monitor.message}
							>
								{monitor.message || t('monitors.logs.no_message')}
							</p>
						</div>
					);
				})}

				{filtered.length === 0 && (
					<div className="text-muted-foreground px-4 py-10 text-center">{t('monitors.logs.empty_filter')}</div>
				)}

				{hasMore && (
					<div ref={sentinelRef} className="text-muted-foreground px-4 py-3 text-center">
						{t('monitors.logs.showing', { count: visible.length, total: filtered.length })}
					</div>
				)}
			</div>
		</Card>
	);
}
