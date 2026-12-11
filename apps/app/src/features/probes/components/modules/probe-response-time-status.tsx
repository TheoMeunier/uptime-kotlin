import { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import Metric, { MetricRow } from '@/components/molecules/metric.tsx';
import type { Monitor } from '@/features/probes/schemas/probe-monitor.schema.ts';
import type { ProbeResponseTimes } from '@/features/probes/schemas/probe-response.schema.ts';

const statsItems = [
	{ labelKey: 'monitors.latency.current', key: 'current' as const },
	{ labelKey: 'monitors.latency.average', key: 'average' as const },
	{ labelKey: 'monitors.latency.max_peak', key: 'max' as const },
	{ labelKey: 'monitors.latency.min', key: 'min' as const },
];

export default function ResponseTimeStats({
	monitors,
	responseTimes,
}: {
	monitors: Monitor[];
	responseTimes?: ProbeResponseTimes | null;
}) {
	const { t } = useTranslation();

	const stats = useMemo(() => {
		if (responseTimes) {
			return {
				current: responseTimes.current ?? 0,
				average: responseTimes.average ?? 0,
				max: responseTimes.max ?? 0,
				min: responseTimes.min ?? 0,
			};
		}

		const times = monitors.map((m) => m.response_time);
		if (times.length === 0) return { current: 0, average: 0, max: 0, min: 0 };

		return {
			current: times.at(-1) ?? 0,
			average: Math.round(times.reduce((a, b) => a + b, 0) / times.length),
			max: Math.max(...times),
			min: Math.min(...times),
		};
	}, [monitors, responseTimes]);

	return (
		<div className="mt-5">
			<MetricRow>
				{statsItems.map(({ labelKey, key }) => (
					<Metric key={key} variant="inline" label={t(labelKey)} value={stats[key]} unit="ms" />
				))}
			</MetricRow>
		</div>
	);
}
