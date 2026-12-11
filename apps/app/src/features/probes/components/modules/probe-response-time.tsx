import { Card, CardContent, CardDescription, CardTitle } from '@/components/atoms/card.tsx';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/atoms/select.tsx';
import { useTranslation } from 'react-i18next';
import type { Monitor } from '@/features/probes/schemas/probe-monitor.schema.ts';
import type { MaintenanceOccurrence } from '@/features/maintenances/schemas/maintenance.schema.ts';
import type { IncidentSpan } from '@/features/incidents/schemas/incident.schema.ts';
import type { ProbeResponseTimes } from '@/features/probes/schemas/probe-response.schema.ts';
import ResponseTimeStats from '@/features/probes/components/modules/probe-response-time-status.tsx';
import { lazy, Suspense } from 'react';

const ProbeChart = lazy(() => import('@/features/probes/components/modules/probe-chart.tsx'));

interface ProbeResponseTimeProps {
	monitors: Monitor[];
	responseTimes?: ProbeResponseTimes | null;
	lastHour: number;
	setLastHour: (value: number) => void;
	maintenancePeriods?: MaintenanceOccurrence[];
	incidentPeriods?: IncidentSpan[];
}

export default function ProbeResponseTime({
	monitors,
	responseTimes,
	lastHour,
	setLastHour,
	maintenancePeriods,
	incidentPeriods,
}: ProbeResponseTimeProps) {
	const { t } = useTranslation();

	const getTimeRangeLabel = () => {
		switch (lastHour) {
			case 1:
				return t('timeRanger.last_1_hour');
			case 3:
				return t('timeRanger.last_3_hours');
			case 6:
				return t('timeRanger.last_6_hours');
			case 24:
				return t('timeRanger.last_24_hours');
			case 168:
				return t('timeRanger.last_7_days');
			default:
				return '';
		}
	};

	return (
		<Card>
			<CardContent>
				<div className="flex items-center gap-2 space-y-0 sm:flex-row">
					<div className="grid flex-1 gap-1">
						<CardTitle>{t('monitors.chart.title')}</CardTitle>
						<CardDescription>{t('monitors.chart.description', { range: getTimeRangeLabel() })}</CardDescription>
					</div>
					<Select value={lastHour.toString()} onValueChange={(value) => setLastHour(Number(value))}>
						<SelectTrigger
							className="hidden w-[160px] rounded-lg sm:ml-auto sm:flex"
							aria-label={t('monitors.chart.select_range')}
						>
							<SelectValue placeholder={t('monitors.chart.select_range')} />
						</SelectTrigger>
						<SelectContent className="rounded-xl">
							<SelectItem value="1" className="rounded-lg">
								{t('timeRanger.last_1_hour')}
							</SelectItem>
							<SelectItem value="3" className="rounded-lg">
								{t('timeRanger.last_3_hours')}
							</SelectItem>
							<SelectItem value="6" className="rounded-lg">
								{t('timeRanger.last_6_hours')}
							</SelectItem>
							<SelectItem value="24" className="rounded-lg">
								{t('timeRanger.last_24_hours')}
							</SelectItem>
							<SelectItem value="168" className="rounded-lg">
								{t('timeRanger.last_7_days')}
							</SelectItem>
						</SelectContent>
					</Select>
				</div>
				<div className="space-y-8">
					<ResponseTimeStats monitors={monitors} responseTimes={responseTimes} />
					<Suspense
						fallback={
							<div className="text-muted-foreground flex h-[250px] w-full items-center justify-center">
								{t('monitors.chart.loading')}
							</div>
						}
					>
						<ProbeChart
							monitors={monitors}
							responseTimes={responseTimes}
							lastHour={lastHour}
							maintenancePeriods={maintenancePeriods}
							incidentPeriods={incidentPeriods}
						/>
					</Suspense>
				</div>
			</CardContent>
		</Card>
	);
}
