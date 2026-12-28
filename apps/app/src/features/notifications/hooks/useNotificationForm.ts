import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import i18n from '@/lang/i18n.ts';
import { isValidHostnameOrIp } from '@/lib/hostname.ts';
import { isValidEmailList } from '@/lib/email-list.ts';
import { areValidWebhookHeaders, WEBHOOK_METHODS } from '@/features/notifications/lib/webhook-template.ts';

const baseStoreNotificationSchema = z.object({
	name: z.string().min(3).max(255),
	is_default: z.boolean().optional(),
	tag_ids: z.array(z.uuid()).optional(),
});

function chatWebhookSchema<T extends 'DISCORD' | 'TEAMS' | 'SLACK'>(type: T) {
	return baseStoreNotificationSchema.extend({
		notification_type: z.literal(type),
		webhook_url: z.url(),
		username: z.string().trim().max(255).nullish(),
	});
}

const mattermostNotificationSchema = baseStoreNotificationSchema.extend({
	notification_type: z.literal('MATTERMOST'),
	webhook_url: z.url(),
	username: z.string().trim().max(255).nullish(),
	channel: z
		.string()
		.trim()
		.regex(/^([@#]?[A-Za-z0-9._-]{1,64})?$/, { error: () => i18n.t('validation.mattermost_channel') })
		.nullish(),
});

const webhookNotificationSchema = baseStoreNotificationSchema.extend({
	notification_type: z.literal('WEBHOOK'),
	url: z.url(),
	method: z.enum(WEBHOOK_METHODS),
	headers: z
		.record(z.string(), z.string())
		.refine(areValidWebhookHeaders, { error: () => i18n.t('validation.webhook_headers') })
		.optional(),
	body: z.string().max(20_000).nullish(),
});

const telegramNotificationSchema = baseStoreNotificationSchema.extend({
	notification_type: z.literal('TELEGRAM'),
	bot_token: z
		.string()
		.trim()
		.regex(/^(\d+:[A-Za-z0-9_-]+)?$/, i18n.t('validation.telegram_bot_token'))
		.nullable()
		.optional(),
	chat_id: z
		.string()
		.trim()
		.regex(/^(-?\d+|@[A-Za-z][A-Za-z0-9_]{3,})$/, i18n.t('validation.telegram_chat_id')),
	message_thread_id: z.number().int().min(1).optional().nullable(),
});

const ntfyNotificationSchema = baseStoreNotificationSchema.extend({
	notification_type: z.literal('NTFY'),
	server_url: z.url(),
	topic: z
		.string()
		.trim()
		.regex(/^[-_A-Za-z0-9]{1,64}$/, i18n.t('validation.ntfy_topic')),
	access_token: z.string().trim().optional().nullable(),
	remove_access_token: z.boolean().optional(),
});

const gotifyNotificationSchema = baseStoreNotificationSchema.extend({
	notification_type: z.literal('GOTIFY'),
	server_url: z.url(),
	app_token: z.string().trim().optional().nullable(),
});

const pagerDutyNotificationSchema = baseStoreNotificationSchema.extend({
	notification_type: z.literal('PAGERDUTY'),
	routing_key: z.string().trim().max(255).optional().nullable(),
	severity: z.enum(['critical', 'error', 'warning', 'info']).optional().nullable(),
});

const matrixNotificationSchema = baseStoreNotificationSchema.extend({
	notification_type: z.literal('MATRIX'),
	homeserver_url: z.url(),
	access_token: z.string().trim().max(1024).optional().nullable(),
	room_id: z
		.string()
		.trim()
		.regex(/^![^\s:]+(:\S+)?$/, i18n.t('validation.matrix_room_id')),
});

const pushoverKey = z
	.string()
	.trim()
	.regex(/^([A-Za-z0-9]{30})?$/, { error: () => i18n.t('validation.pushover_key') })
	.nullish();

const pushoverNotificationSchema = baseStoreNotificationSchema.extend({
	notification_type: z.literal('PUSHOVER'),
	app_token: pushoverKey,
	user_key: pushoverKey,
	priority: z.enum(['normal', 'high', 'emergency']).nullish(),
	retry_seconds: z.number().int().min(30).max(10_800).nullish(),
	expire_seconds: z.number().int().min(30).max(10_800).nullish(),
});

const webPushSubscriptionSchema = z.object({
	endpoint: z.string(),
	p256dh: z.string().optional().nullable(),
	auth: z.string().optional().nullable(),
	label: z.string().trim().max(100).optional().nullable(),
});

export type WebPushSubscriptionValue = z.infer<typeof webPushSubscriptionSchema>;

const webPushNotificationSchema = baseStoreNotificationSchema.extend({
	notification_type: z.literal('WEB_PUSH'),
	subscriptions: z.array(webPushSubscriptionSchema).optional(),
});

const MailNotificationSchema = baseStoreNotificationSchema.extend({
	notification_type: z.literal('MAIL'),
	hostname: z.string().trim().refine(isValidHostnameOrIp, i18n.t('validation.hostname')),
	port: z.number().min(1).max(65535),
	username: z.string().trim().max(255).nullish(),
	password: z.string().max(255).nullish(),
	starttls: z.boolean().optional(),
	security: z.enum(['SMTPS', 'STARTTLS', 'IGNORE_TLS']).optional(),
	to: z.string().trim().min(3).max(1000).refine(isValidEmailList, i18n.t('validation.email_list')),
	from: z.email().min(3).max(255),
});

export const storeNotificationSchema = z.discriminatedUnion('notification_type', [
	chatWebhookSchema('DISCORD'),
	MailNotificationSchema,
	chatWebhookSchema('TEAMS'),
	chatWebhookSchema('SLACK'),
	webhookNotificationSchema,
	telegramNotificationSchema,
	ntfyNotificationSchema,
	gotifyNotificationSchema,
	webPushNotificationSchema,
	pagerDutyNotificationSchema,
	matrixNotificationSchema,
	pushoverNotificationSchema,
	mattermostNotificationSchema,
]);

export type NotificationFormMode = 'create' | 'update';

export function withEmptyFieldsAsNull<T extends Record<string, unknown>>(values: T): T {
	const cleaned: Record<string, unknown> = { ...values };
	for (const field of ['password', 'username']) {
		if (cleaned.notification_type !== 'MAIL' || field === 'password') {
			if (cleaned[field] === '') cleaned[field] = null;
		}
	}
	return cleaned as T;
}
export type StoreNotificationSchema = z.infer<typeof storeNotificationSchema>;

export default function useNotificationForm(
	{ defaultValues, mode }: { defaultValues: Partial<StoreNotificationSchema>; mode: NotificationFormMode } = {
		defaultValues: {},
		mode: 'create',
	}
) {
	const form = useForm<StoreNotificationSchema>({
		resolver: zodResolver(createNotificationSchema(mode)),
		defaultValues: withMailSecurity(defaultValues),
	});

	return {
		form,
		errors: form.formState.errors,
	};
}

function createNotificationSchema(mode: NotificationFormMode) {
	return storeNotificationSchema.superRefine((data, ctx) => {
		if (mode === 'create' && data.notification_type === 'TELEGRAM' && !data.bot_token) {
			ctx.addIssue({
				code: z.ZodIssueCode.custom,
				message: i18n.t('validation.telegram_bot_token'),
				path: ['bot_token'],
			});
		}

		if (mode === 'create' && data.notification_type === 'GOTIFY' && !data.app_token) {
			ctx.addIssue({
				code: z.ZodIssueCode.custom,
				message: i18n.t('validation.gotify_app_token'),
				path: ['app_token'],
			});
		}

		if (mode === 'create' && data.notification_type === 'PAGERDUTY' && !data.routing_key) {
			ctx.addIssue({
				code: z.ZodIssueCode.custom,
				message: i18n.t('validation.pagerduty_routing_key'),
				path: ['routing_key'],
			});
		}

		if (mode === 'create' && data.notification_type === 'MATRIX' && !data.access_token) {
			ctx.addIssue({
				code: z.ZodIssueCode.custom,
				message: i18n.t('validation.matrix_access_token'),
				path: ['access_token'],
			});
		}

		if (mode === 'create' && data.notification_type === 'PUSHOVER') {
			for (const field of ['app_token', 'user_key'] as const) {
				if (data[field]) continue;
				ctx.addIssue({
					code: z.ZodIssueCode.custom,
					message: i18n.t('validation.pushover_key'),
					path: [field],
				});
			}
		}

		if (data.notification_type === 'WEB_PUSH' && !data.subscriptions?.length) {
			ctx.addIssue({
				code: z.ZodIssueCode.custom,
				message: i18n.t('validation.web_push_subscription'),
				path: ['subscriptions'],
			});
		}

		if (mode === 'create' && data.notification_type === 'MAIL' && data.username && !data.password) {
			ctx.addIssue({
				code: z.ZodIssueCode.custom,
				message: i18n.t('validation.password_required'),
				path: ['password'],
			});
		}

		if (data.notification_type === 'MAIL' && data.password && !data.username) {
			ctx.addIssue({
				code: z.ZodIssueCode.custom,
				message: i18n.t('validation.smtp_username_required'),
				path: ['username'],
			});
		}
	});
}

function withMailSecurity(values: Partial<StoreNotificationSchema>): Partial<StoreNotificationSchema> {
	if (values.notification_type !== 'MAIL' || values.security) return { ...values };
	return { ...values, security: values.starttls ? 'STARTTLS' : 'IGNORE_TLS' };
}
