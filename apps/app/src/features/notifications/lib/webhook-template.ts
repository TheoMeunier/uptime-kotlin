/** Kept in step with `WebhookNotificationService.variables` on the server. */
const WEBHOOK_VARIABLES = [
	'name',
	'url',
	'status',
	'event',
	'message',
	'date',
	'runAt',
	'downtime',
	'downtimeSeconds',
	'reminderIndex',
];

export const WEBHOOK_VARIABLES_TEXT = WEBHOOK_VARIABLES.map((name) => `{{${name}}}`).join(', ');

export const WEBHOOK_SECTIONS_TEXT = '{{#problem}}…{{/problem}}, {{#recovery}}…{{/recovery}}';

export const WEBHOOK_METHODS = ['POST', 'GET', 'PUT', 'PATCH', 'DELETE'] as const;

const HEADER_NAME = /^[!#$%&'*+.^_`|~0-9A-Za-z-]+$/;
const HEADER_VALUE = /^[\t\x20-\x7e]*$/;
const RESTRICTED_HEADERS = ['connection', 'content-length', 'expect', 'host', 'upgrade'];

export function areValidWebhookHeaders(headers: Record<string, string>): boolean {
	return Object.entries(headers).every(
		([name, value]) =>
			HEADER_NAME.test(name) && !RESTRICTED_HEADERS.includes(name.toLowerCase()) && HEADER_VALUE.test(value)
	);
}
