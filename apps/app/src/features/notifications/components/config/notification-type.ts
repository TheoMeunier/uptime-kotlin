import NotificationTypeEnum from '@/features/notifications/enums/notification-type-enum.ts';
import {
	WEBHOOK_METHODS,
	WEBHOOK_SECTIONS_TEXT,
	WEBHOOK_VARIABLES_TEXT,
} from '@/features/notifications/lib/webhook-template.ts';
import { EMAIL_NOTIFICATION_DOCS_URL } from '@/lib/links.ts';
import type { TFunction } from 'i18next';

export function buildNotificationFieldsConfig(t: TFunction) {
	const chatWebhookFields = (placeholder: string) => [
		{
			name: 'webhook_url',
			label: t('form.label.webhook_url'),
			input_type: 'text',
			placeholder,
		},
		{
			name: 'username',
			label: t('form.label.bot_name'),
			input_type: 'text',
			placeholder: t('form.placeholder.bot_name'),
		},
	];

	return {
		[NotificationTypeEnum.DISCORD]: chatWebhookFields('https://discord.com/api/webhooks/...'),
		[NotificationTypeEnum.TEAMS]: chatWebhookFields('https://microsoft-teams.com/api/webhooks/...'),
		[NotificationTypeEnum.SLACK]: chatWebhookFields('https://hooks.slack.com/services/...'),
		[NotificationTypeEnum.MATTERMOST]: [
			{
				name: 'webhook_url',
				label: t('form.label.webhook_url'),
				input_type: 'text',
				placeholder: 'https://mattermost.example.com/hooks/...',
				description: t('form.description.mattermost_webhook_url'),
			},
			{
				name: 'channel',
				label: t('form.label.mattermost_channel'),
				input_type: 'text',
				placeholder: 'town-square',
				description: t('form.description.mattermost_channel'),
			},
			{
				name: 'username',
				label: t('form.label.bot_name'),
				input_type: 'text',
				placeholder: t('form.placeholder.bot_name'),
				description: t('form.description.mattermost_username'),
			},
		],
		[NotificationTypeEnum.WEBHOOK]: [
			{
				name: 'url',
				label: t('form.label.url'),
				input_type: 'text',
				placeholder: 'https://example.com/webhook',
				description: t('form.description.webhook_url'),
			},
			{
				name: 'method',
				label: t('form.label.method'),
				input_type: 'select',
				options: WEBHOOK_METHODS,
				default_value: 'POST',
			},
			{
				name: 'headers',
				label: t('form.label.webhook_headers'),
				input_type: 'webhook_headers',
				description: t('form.description.webhook_headers'),
			},
			{
				name: 'body',
				label: t('form.label.webhook_body'),
				input_type: 'textarea',
				placeholder: '{"text": "{{name}}: {{message}}"}',
				description: `${t('form.description.webhook_body')} ${WEBHOOK_VARIABLES_TEXT}. ${t('form.description.webhook_sections')} ${WEBHOOK_SECTIONS_TEXT}.`,
			},
		],
		[NotificationTypeEnum.TELEGRAM]: [
			{
				name: 'bot_token',
				label: t('form.label.bot_token'),
				input_type: 'password',
				placeholder: '123456789:AAH...',
				description: t('form.description.bot_token'),
			},
			{
				name: 'chat_id',
				label: t('form.label.chat_id'),
				input_type: 'text',
				placeholder: '-1001234567890',
				description: t('form.description.chat_id'),
			},
			{
				name: 'message_thread_id',
				label: t('form.label.message_thread_id'),
				input_type: 'number',
				description: t('form.description.message_thread_id'),
			},
		],
		[NotificationTypeEnum.MATRIX]: [
			{
				name: 'homeserver_url',
				label: t('form.label.homeserver_url'),
				input_type: 'text',
				placeholder: 'https://matrix.example.org',
				default_value: 'https://matrix.org',
				description: t('form.description.homeserver_url'),
			},
			{
				name: 'access_token',
				label: t('form.label.matrix_access_token'),
				input_type: 'password',
				placeholder: 'syt_...',
				description: t('form.description.matrix_access_token'),
			},
			{
				name: 'room_id',
				label: t('form.label.room_id'),
				input_type: 'text',
				placeholder: '!abcdefghijkl:example.org',
				description: t('form.description.room_id'),
			},
		],
		[NotificationTypeEnum.NTFY]: [
			{
				name: 'server_url',
				label: t('form.label.server_url'),
				input_type: 'text',
				placeholder: 'https://ntfy.sh',
				default_value: 'https://ntfy.sh',
				description: t('form.description.server_url'),
			},
			{
				name: 'topic',
				label: t('form.label.topic'),
				input_type: 'text',
				placeholder: 'uptime-kotlin-alerts',
				description: t('form.description.topic'),
			},
			{
				name: 'access_token',
				label: t('form.label.access_token'),
				input_type: 'password',
				placeholder: 'tk_...',
				description: t('form.description.access_token'),
			},
			{
				name: 'remove_access_token',
				label: t('form.label.remove_access_token'),
				input_type: 'switch',
				update_only: true,
			},
		],
		[NotificationTypeEnum.GOTIFY]: [
			{
				name: 'server_url',
				label: t('form.label.server_url'),
				input_type: 'text',
				placeholder: 'https://gotify.example.com',
				description: t('form.description.gotify_server_url'),
			},
			{
				name: 'app_token',
				label: t('form.label.app_token'),
				input_type: 'password',
				placeholder: 'AbCdEf...',
				description: t('form.description.app_token'),
			},
		],
		[NotificationTypeEnum.PUSHOVER]: [
			{
				name: 'app_token',
				label: t('form.label.app_token'),
				input_type: 'password',
				description: t('form.description.pushover_app_token'),
			},
			{
				name: 'user_key',
				label: t('form.label.pushover_user_key'),
				input_type: 'password',
				description: t('form.description.pushover_user_key'),
			},
			{
				name: 'priority',
				label: t('form.label.pushover_priority'),
				input_type: 'select',
				default_value: 'emergency',
				options: [
					{ value: 'normal', label: t('form.option.pushover_normal') },
					{ value: 'high', label: t('form.option.pushover_high') },
					{ value: 'emergency', label: t('form.option.pushover_emergency') },
				],
				description: t('form.description.pushover_priority'),
			},
			{
				name: 'retry_seconds',
				label: t('form.label.pushover_retry_seconds'),
				input_type: 'number',
				default_value: 60,
				min: 30,
				max: 10_800,
				visible_when: { field: 'priority', values: ['emergency'] },
			},
			{
				name: 'expire_seconds',
				label: t('form.label.pushover_expire_seconds'),
				input_type: 'number',
				default_value: 3600,
				min: 30,
				max: 10_800,
				description: t('form.description.pushover_expire_seconds'),
				visible_when: { field: 'priority', values: ['emergency'] },
			},
		],
		[NotificationTypeEnum.PAGERDUTY]: [
			{
				name: 'routing_key',
				label: t('form.label.routing_key'),
				input_type: 'password',
				placeholder: 'R0ABCDEF...',
				description: t('form.description.routing_key'),
			},
			{
				name: 'severity',
				label: t('form.label.severity'),
				input_type: 'select',
				options: ['critical', 'error', 'warning', 'info'],
				description: t('form.description.severity'),
			},
		],
		[NotificationTypeEnum.WEB_PUSH]: [
			{
				name: 'subscriptions',
				label: t('form.label.web_push'),
				input_type: 'web_push',
				description: t('form.description.web_push'),
			},
		],
		[NotificationTypeEnum.MAIL]: [
			{
				name: 'hostname',
				section: t('form.label.section_smtp_server'),
				span: 'wide' as const,
				label: t('form.label.hostname'),
				input_type: 'text',
				placeholder: t('form.placeholder.mailer_url'),
			},
			{
				name: 'port',
				section: t('form.label.section_smtp_server'),
				span: 'narrow' as const,
				label: t('form.label.port'),
				input_type: 'number',
				default_value: 587,
				placeholder: '587',
			},
			{
				name: 'security',
				section: t('form.label.section_smtp_server'),
				label: t('monitors.label.smtp_security'),
				input_type: 'select',
				default_value: 'STARTTLS',
				options: [
					{ value: 'STARTTLS', label: 'STARTTLS' },
					{ value: 'SMTPS', label: 'SMTPS (SSL/TLS)' },
					{ value: 'IGNORE_TLS', label: t('monitors.option.smtp_ignore_tls') },
				],
				description: t('form.description.smtp_security'),
				docs_url: EMAIL_NOTIFICATION_DOCS_URL,
			},
			{
				name: 'username',
				section: t('form.label.section_authentication'),
				span: 'half' as const,
				label: t('form.label.username'),
				input_type: 'text',
				placeholder: 'apikey',
				description: t('form.description.smtp_username'),
			},
			{
				name: 'password',
				section: t('form.label.section_authentication'),
				span: 'half' as const,
				label: t('form.label.password'),
				input_type: 'password',
				placeholder: '********',
			},
			{
				name: 'from',
				section: t('form.label.section_addresses'),
				label: t('form.label.address_from'),
				span: 'half' as const,
				input_type: 'email',
				placeholder: 'uptime-kotlin@exemple.com',
			},
			{
				name: 'to',
				section: t('form.label.section_addresses'),
				label: t('form.label.address_to'),
				span: 'half' as const,
				input_type: 'text',
				placeholder: 'uptime-kotlin@exemple.com, uptime-kotlin2@exemple.com',
			},
		],
	};
}

export type NotificationFieldsConfig = ReturnType<typeof buildNotificationFieldsConfig>;
