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
	tag_ids: z.array(z.uuid()).optional(),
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

const isHexBytes = (value: string) => /^(?:[0-9a-f]{2})*$/i.test(value.replace(/[\s:]+/g, ''));

const udpProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('UDP'),
	hostname: z.string().trim().refine(isValidHostnameOrIp, i18n.t('validation.hostname')),
	port: z.number().int().min(1).max(65535),
	format: z.enum(['TEXT', 'HEX']),
	payload: z.string().max(4096).nullish(),
	require_response: z.boolean(),
	expected_response: z.string().max(1024).nullish(),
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
	url: z
		.string()
		.regex(/^\s*(mqtts?|wss?):\/\/[^\s/?#]+\S*\s*$/i, i18n.t('validation.mqtt_url'))
		.max(2048),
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

const sftpProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('SFTP'),
	hostname: z.string().regex(/^\s*(?:[^\s/@[\]]+|\[[0-9A-Fa-f:.]+\])\s*$/, i18n.t('validation.hostname')),
	port: z.number().int().min(1).max(65535),
	username: z.string().regex(/\S/).max(255),
	auth_method: z.enum(['PASSWORD', 'PRIVATE_KEY']),
	password: z.string().max(1024).optional(),
	private_key: z
		.string()
		.max(16384)
		.regex(/^\s*$|-----BEGIN [A-Z0-9 ]*PRIVATE KEY-----|PuTTY-User-Key-File-/)
		.optional(),
	private_key_passphrase: z.string().max(1024).optional(),
	path: z
		.string()
		.max(1024)
		.regex(/^[^\r\n]*$/)
		.nullish(),
	host_key_fingerprint: z
		.string()
		.regex(/^\s*(?:(?:SHA256:)?[A-Za-z0-9+/]{43}=?)?\s*$/)
		.nullish(),
});

const SNMP_NUMERIC_CONDITIONS = ['GREATER_THAN', 'GREATER_OR_EQUAL', 'LESS_THAN', 'LESS_OR_EQUAL'];

const snmpProbeSchema = baseStoreProbeSchema.extend({
	protocol: z.literal('SNMP'),
	host: z.string().trim().refine(isValidHostnameOrIp, i18n.t('validation.hostname')),
	port: z.number().int().min(1).max(65535),
	version: z.enum(['V1', 'V2C', 'V3']),
	community: z.string().max(255).nullish(),
	oid: z.string().regex(/^\s*\.?[0-2](\.\d{1,10}){1,127}\s*$/, i18n.t('validation.snmp_oid')),
	condition: z.enum([
		'ANY',
		'EQUALS',
		'NOT_EQUALS',
		'GREATER_THAN',
		'GREATER_OR_EQUAL',
		'LESS_THAN',
		'LESS_OR_EQUAL',
		'CONTAINS',
	]),
	expected_value: z.string().max(255).nullish(),
	username: z.string().max(32).nullish(),
	auth_protocol: z.enum(['NONE', 'SHA256', 'SHA384', 'SHA512']).optional(),
	auth_password: z.string().max(255).nullish(),
	priv_protocol: z.enum(['NONE', 'AES128']).optional(),
	priv_password: z.string().max(255).nullish(),
});

type SnmpProbeValues = z.infer<typeof snmpProbeSchema>;

function validateSnmp(probe: SnmpProbeValues, context: z.RefinementCtx) {
	const issue = (path: string, key: string) => context.addIssue({ code: 'custom', path: [path], message: i18n.t(key) });
	const expected = probe.expected_value?.trim() ?? '';

	if (probe.condition !== 'ANY' && expected === '') issue('expected_value', 'validation.snmp_expected_value');
	if (SNMP_NUMERIC_CONDITIONS.includes(probe.condition) && expected !== '' && Number.isNaN(Number(expected))) {
		issue('expected_value', 'validation.snmp_expected_number');
	}
	if (probe.version !== 'V3') {
		if (!probe.community?.trim()) issue('community', 'validation.snmp_community');
		return;
	}
	if (!probe.username?.trim()) issue('username', 'validation.snmp_username');
	const auth = probe.auth_protocol ?? 'NONE';
	const priv = probe.priv_protocol ?? 'NONE';
	if (auth !== 'NONE' && (probe.auth_password ?? '').length < 8) issue('auth_password', 'validation.snmp_password');
	if (priv !== 'NONE' && auth === 'NONE') issue('priv_protocol', 'validation.snmp_privacy_requires_auth');
	if (priv !== 'NONE' && auth !== 'NONE' && (probe.priv_password ?? '').length < 8) {
		issue('priv_password', 'validation.snmp_password');
	}
}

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
		udpProbeSchema,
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
		snmpProbeSchema,
		sftpProbeSchema,
		pushProbeSchema,
	])
	.refine((probe) => probe.timeout < probe.interval, {
		path: ['timeout'],
		error: () => i18n.t('validation.timeout_interval'),
	})
	.superRefine((probe, context) => {
		if (probe.protocol === 'SNMP') validateSnmp(probe, context);
		if (probe.protocol === 'UDP' && probe.format === 'HEX') {
			const fields = probe.require_response ? (['payload', 'expected_response'] as const) : (['payload'] as const);
			fields
				.filter((field) => !isHexBytes(probe[field] ?? ''))
				.forEach((field) => context.addIssue({ code: 'custom', path: [field], message: i18n.t('validation.udp_hex') }));
		}
		if (probe.protocol === 'SFTP') {
			if (probe.auth_method === 'PASSWORD' && !probe.password) {
				context.addIssue({ code: 'custom', path: ['password'], message: i18n.t('validation.sftp_password_required') });
			}
			if (probe.auth_method === 'PRIVATE_KEY' && !probe.private_key?.trim()) {
				context.addIssue({
					code: 'custom',
					path: ['private_key'],
					message: i18n.t('validation.sftp_private_key_required'),
				});
			}
		}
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
