import type { StoreProbeSchema } from '@/features/probes/hooks/useProbeForm.ts';

type Values = Record<string, unknown>;

const HTTP_REQUEST_FIELDS = ['body', 'headers', 'authentication', 'assertions', 'steps'];

function isEmpty(value: unknown): boolean {
	if (value === undefined || value === null || value === '') return true;
	return typeof value === 'object' && Object.keys(value).length === 0;
}

export function advancedFieldNames(advancedFields: readonly { name: string }[], isHttp: boolean): string[] {
	return [...advancedFields.map((field) => field.name), ...(isHttp ? HTTP_REQUEST_FIELDS : []), 'log_retention_days'];
}

export function hasCustomAdvancedOptions(
	values: Partial<StoreProbeSchema>,
	advancedFields: readonly { name: string }[],
	isHttp: boolean
): boolean {
	const current = values as Values;
	const defaults = new Map(
		advancedFields.map((field) => [field.name, 'default_value' in field ? field.default_value : undefined])
	);

	return advancedFieldNames(advancedFields, isHttp).some((name) => {
		const value = current[name];
		if (isEmpty(value)) return false;

		const defaultValue = defaults.get(name);
		return isEmpty(defaultValue) ? value !== false : JSON.stringify(value) !== JSON.stringify(defaultValue);
	});
}
