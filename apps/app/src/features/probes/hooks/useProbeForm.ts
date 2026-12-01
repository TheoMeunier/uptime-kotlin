import { z } from 'zod';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import HttpStatusCode from '@/features/probes/enums/http-status-code.ts';
import i18n from '@/lang/i18n.ts';
import { isValidHostnameOrIp } from '@/lib/hostname.ts';
import { isValidRetentionDays, LOG_RETENTION_KEEP_FOREVER } from '@/features/settings/schemas/log-retention.schema.ts';

const baseStoreProbeSchema = z.object({
	name: z.string().min(3).max(255),
	interval: z.number().min(10).max(3600),
	timeout: z.number().int().min(1).max(120),
	retry: z.number().min(1).max(10).optional(),
	interval_retry: z.number().min(1).max(3600),
	enabled: z.boolean().optional(),
	alert_repeat_seconds: z
		.number()
		.min(0)
		.max(86400)
		.refine((value) => value === 0 || value >= 60, {
			error: () => i18n.t('validation.alert_repeat_seconds'),
		})
		.optional(),
	log_retention_days: z
		.number()
		.int()
		.refine((value) => value === LOG_RETENTION_KEEP_FOREVER || isValidRetentionDays(value), {
			error: () => i18n.t('retention.validation'),
		})
		.nullable()
		.optional(),
	description: z
		.string()
		.transform((val) => (val === '' ? null : val))
		.nullish(),
	notifications: z.array(z.uuid()).optional(),
});

const httpProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('HTTP'),
	notification_certificate: z.boolean(),
	ignore_certificate_errors: z.boolean(),
	http_code_allowed: z.enum(HttpStatusCode).array(),
	url: z.url(),
	method: z.enum(['GET', 'HEAD', 'POST', 'PUT', 'PATCH', 'DELETE', 'OPTIONS']).optional(),
	headers: z.record(z.string(), z.string()).optional(),
	body: z.string().nullable().optional(),
	authentication: z
		.object({
			type: z.enum(['BASIC', 'BEARER']),
			username: z.string().optional(),
			password: z.string().optional(),
			token: z.string().optional(),
		})
		.nullable()
		.optional(),
	assertions: z
		.array(
			z.object({
				type: z.enum(['TEXT_CONTAINS', 'JSON_EQUALS', 'RESPONSE_HEADER_EQUALS']),
				expected: z.string(),
				path: z.string().optional(),
				header: z.string().optional(),
			})
		)
		.optional(),
	follow_redirects: z.boolean().optional(),
	max_latency_ms: z.number().int().min(1).max(5000).optional(),
	tls_expiry_warning_days: z.union([z.literal(7), z.literal(15), z.literal(30)]).optional(),
	steps: z.array(z.record(z.string(), z.unknown())).optional(),
});

const webSocketProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('WEBSOCKET UPGRADE'),
	url: z.string().regex(/^\s*wss?:\/\/[^\s/?#]+\S*\s*$/),
	ignore_certificate_errors: z.boolean().optional(),
	subprotocol: z
		.string()
		.regex(/^\s*[!#$%&'*+.^_`|~0-9A-Za-z-]*\s*$/)
		.max(255)
		.nullish(),
});

const tcpProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('TCP'),
	url: z.string().trim().refine(isValidHostnameOrIp, i18n.t('validation.hostname')),
	tcp_port: z.number().int().min(1).max(65535),
});

const pingProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('PING'),
	ip: z.string().trim().refine(isValidHostnameOrIp, i18n.t('validation.hostname')),
	ping_heartbeat_interval: z.number().min(1).max(60),
	ping_max_packet: z.number().min(1).max(10),
	ping_size: z.number().min(32).max(65500),
	ping_delay: z.number().min(1).max(60),
	ping_numeric_output: z.boolean().optional(),
});

const dnsProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('DNS'),
	hostname: z.url(),
	dns_server: z.ipv4(),
	dns_port: z.number().min(1).max(65535).optional(),
	record_type: z.enum(['A', 'AAAA', 'CNAME', 'MX', 'TXT']).optional(),
});

const postgreSqlProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('POSTGRESQL'),
	connection_string: z.string().regex(/^postgres(?:ql)?:\/\/\S+$/),
	query: z.string().min(1),
});

const sqlServerProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('MICROSOFT SQL SERVER'),
	connection_string: z.string().regex(/^(?:sqlserver|mssql):\/\/\S+$/),
	query: z.string().min(1),
});

const oracleProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('ORACLE'),
	connection_string: z.string().regex(/^oracle:\/\/\S+$/),
	query: z.string().min(1),
});

const mySqlProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('MYSQL / MARIADB'),
	connection_string: z.string().regex(/^(?:mysql|mariadb):\/\/\S+$/),
	query: z.string().min(1),
});

const redisProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('REDIS'),
	connection_string: z.string().regex(/^rediss?:\/\/\S+$/),
	command: z.string().min(1),
});

const mongoDbProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('MONGODB'),
	connection_string: z.string().regex(/^mongodb(?:\+srv)?:\/\/\S+$/),
	command: z.string().regex(/^\s*\{[\s\S]*\}\s*$/),
});

const dockerProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('DOCKER CONTAINER'),
	container_name: z.string().regex(/^\s*\/?[a-zA-Z0-9][a-zA-Z0-9_.-]*\s*$/),
	docker_host: z.string().regex(/^\s*(?:unix:\/\/\/\S+|(?:tcp|https?):\/\/[^\s/?#]+\/?)\s*$/),
});

const dockerServiceProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('DOCKER SERVICE'),
	service_name: z.string().regex(/^\s*[a-zA-Z0-9][a-zA-Z0-9_.-]*\s*$/),
	docker_host: z.string().regex(/^\s*(?:unix:\/\/\/\S+|(?:tcp|https?):\/\/[^\s/?#]+\/?)\s*$/),
	min_available_percent: z.number().int().min(1).max(100),
});

const smtpProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('SMTP'),
	hostname: z.string().min(1),
	port: z.number().min(1).max(65535),
	security: z.enum(['SMTPS', 'STARTTLS', 'IGNORE_TLS']),
});

const kafkaProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('KAFKA PRODUCER'),
	brokers: z.string().min(1),
	topic: z.string().min(1),
	message: z.string().min(1),
	ssl: z.boolean().optional(),
	allow_auto_topic_creation: z.boolean().optional(),
});

const rabbitMqProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('RABBITMQ'),
	management_nodes: z.string().min(1),
	username: z.string().min(1),
	password: z.string().min(1),
});

const mqttProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('MQTT'),
	hostname: z.string().trim().refine(isValidHostnameOrIp, i18n.t('validation.hostname')),
	port: z.number().int().min(1).max(65535),
	tls: z.boolean().optional(),
	ignore_certificate_errors: z.boolean().optional(),
	username: z.string().max(255).nullish(),
	password: z.string().max(1024).nullish(),
	client_id: z
		.string()
		.regex(/^\s*[\x21-\x7E]*\s*$/)
		.max(128)
		.nullish(),
	topic: z
		.string()
		.regex(/^\s*(?:[^\s+#$][^+#]*)?$/, i18n.t('validation.mqtt_topic'))
		.max(255)
		.nullish(),
});

export const PUSH_FIXED_SCHEDULE = { interval: 60, timeout: 5, retry: 1, interval_retry: 60 } as const;
export const PUSH_DEFAULTS = { period_seconds: 86_400, grace_seconds: 3_600 } as const;

const pushProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('PUSH'),
	retry: z.number().min(0).max(10).optional(),
	period_seconds: z.number().int().min(60).max(2_592_000),
	grace_seconds: z.number().int().min(0).max(604_800),
});

export const storeProbeSchema = z
	.discriminatedUnion('protocol', [
		httpProbeSchema,
		webSocketProbeSchema,
		tcpProbeSchema,
		pingProbeSchema,
		dnsProbeSchema,
		postgreSqlProbeSchema,
		sqlServerProbeSchema,
		mySqlProbeSchema,
		redisProbeSchema,
		mongoDbProbeSchema,
		oracleProbeSchema,
		dockerProbeSchema,
		dockerServiceProbeSchema,
		smtpProbeSchema,
		kafkaProbeSchema,
		rabbitMqProbeSchema,
		mqttProbeSchema,
		pushProbeSchema,
	])
	.refine((probe) => probe.timeout < probe.interval, {
		path: ['timeout'],
		error: () => i18n.t('validation.timeout_interval'),
	});

export type StoreProbeSchema = z.infer<typeof storeProbeSchema>;

export function useProbeForm({ defaultValues }: { defaultValues: Partial<StoreProbeSchema> } = { defaultValues: {} }) {
	const form = useForm<StoreProbeSchema>({
		resolver: zodResolver(storeProbeSchema),
		defaultValues: {
			...defaultValues,
		},
	});

	return {
		form,
		errors: form.formState.errors,
	};
}
