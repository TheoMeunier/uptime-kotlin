import { z } from 'zod';
import ProbeStatusEnum from '@/features/probes/enums/probe-status.enum.ts';
import ProbeMonitorsSchema from '@/features/probes/schemas/probe-monitor.schema.ts';
import ProbeProtocol from '@/features/probes/enums/probe-enum.ts';
import {
	MaintenanceOccurrenceSchema,
	ProbeMaintenanceSchema,
} from '@/features/maintenances/schemas/maintenance.schema.ts';
import { IncidentSpanSchema } from '@/features/incidents/schemas/incident.schema.ts';

const ProbeListSidebarSchema = z.array(
	z.object({
		id: z.uuid(),
		name: z.string().min(3).max(255),
		status: z.enum(ProbeStatusEnum),
		description: z.string().nullable(),
		log_retention_days: z.number().nullable().optional(),
		tag_ids: z.array(z.uuid()).optional().default([]),
	})
);

export type ProbeListItem = z.infer<typeof ProbeListSidebarSchema>[number];

export default ProbeListSidebarSchema;

export const ProbeResponseSchema = z.object({
	id: z.uuid(),
	name: z.string().min(3).max(255),
	interval: z.number(),
	timeout: z.number(),
	retry: z.number(),
	interval_retry: z.number(),
	alert_repeat_seconds: z.number().optional().default(0),
	log_retention_days: z.number().nullable().optional().default(null),
	enabled: z.boolean(),
	protocol: z.enum(ProbeProtocol),
	description: z.string().nullable(),
	last_run: z.string().nullable(),
	status: z.enum(ProbeStatusEnum),
	content: z.any().nullable(),
	url: z.string().nullable(),
	tls_expires_at: z.string().nullable().optional(),
	tls_checked_at: z.string().nullable().optional(),
	created_at: z.string(),
	updated_at: z.string(),
});

type ProbeResponse = z.infer<typeof ProbeResponseSchema>;

export const ProbeUptimeSchema = z.object({
	h24: z.number(),
	d7: z.number(),
	d30: z.number(),
});

export const ProbePushSchema = z.object({
	token: z.string().nullable(),
	armed_at: z.string(),
	last_push_at: z.string().nullable(),
	last_push_signal: z.enum(['UP', 'DOWN']).nullable(),
	last_push_message: z.string().nullable(),
	push_count: z.number(),
});

export type ProbePush = z.infer<typeof ProbePushSchema>;

export const RegeneratePushTokenResponseSchema = z.object({ token: z.string() });

export const ProbeResponseTimesSchema = z.object({
	bucket_seconds: z.number(),
	points: z.array(
		z.object({
			at: z.string(),
			average: z.number(),
			min: z.number(),
			max: z.number(),
		})
	),
	current: z.number().nullable().optional(),
	average: z.number().nullable().optional(),
	min: z.number().nullable().optional(),
	max: z.number().nullable().optional(),
});

export type ProbeResponseTimes = z.infer<typeof ProbeResponseTimesSchema>;

export const ProbeShowSchema = z.object({
	probe: ProbeResponseSchema,
	monitors: ProbeMonitorsSchema,
	uptimes: ProbeUptimeSchema,
	maintenance: ProbeMaintenanceSchema.nullable().optional(),
	next_maintenance: ProbeMaintenanceSchema.nullable().optional(),
	maintenance_periods: z.array(MaintenanceOccurrenceSchema).optional().default([]),
	incident_periods: z.array(IncidentSpanSchema).optional().default([]),
	push: ProbePushSchema.nullable().optional(),
	response_times: ProbeResponseTimesSchema.nullable().optional(),
});

export type ProbeShow = z.infer<typeof ProbeShowSchema>;

const ProbeForStatusPageSchema = z.object({
	id: z.uuid(),
	name: z.string(),
	description: z.string().nullable(),
	url: z.string(),
	status: z.enum(ProbeStatusEnum),
});

export const ProbeStatusShowSchema = z.array(
	z.object({
		probe: ProbeForStatusPageSchema,
		monitors: ProbeMonitorsSchema,
		uptimes: ProbeUptimeSchema.nullable().optional(),
		down_since: z.string().nullable().optional(),
		down_duration: z.string().nullable().optional(),
		maintenance: ProbeMaintenanceSchema.nullable().optional(),
		next_maintenance: ProbeMaintenanceSchema.nullable().optional(),
		maintenance_duration: z.string().nullable().optional(),
	})
);

export type ProbeStatusShowResponse = z.infer<typeof ProbeStatusShowSchema>;

function withoutNulls(value: unknown): unknown {
	if (Array.isArray(value)) return value.map(withoutNulls);
	if (value === null || typeof value !== 'object') return value;

	return Object.fromEntries(
		Object.entries(value)
			.filter(([, child]) => child !== null)
			.map(([key, child]) => [key, withoutNulls(child)])
	);
}

function toFormContent(content: ProbeResponse['content']) {
	if (content?.notification_certified === undefined) return content;

	const { notification_certified, ...rest } = content;
	return {
		...rest,
		notification_certificate: notification_certified,
		authentication: withoutNulls(rest.authentication),
		assertions: withoutNulls(rest.assertions),
		steps: withoutNulls(rest.steps),
	};
}

export const GetProbeUpdateResponseSchema = z.object({
	probe: ProbeResponseSchema.transform((probe) => ({ ...probe, content: toFormContent(probe.content) })),
	notifications: z.array(z.uuid()),
	tag_ids: z.array(z.uuid()).optional().default([]),
});

export type ProbeGetUpdateResponse = z.infer<typeof GetProbeUpdateResponseSchema>;

export const CheckProbeNowResponseSchema = z.object({
	status: z.enum(['triggered', 'already_running']),
});

export type CheckProbeNowResponse = z.infer<typeof CheckProbeNowResponseSchema>;
