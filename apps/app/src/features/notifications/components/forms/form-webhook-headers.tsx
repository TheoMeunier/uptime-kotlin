import { useState } from 'react';
import type { FieldValues, UseFormReturn } from 'react-hook-form';
import { Plus, X } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { Button } from '@/components/atoms/button.tsx';
import { Field, FieldDescription, FieldError, FieldLabel } from '@/components/atoms/field.tsx';
import { Input } from '@/components/atoms/input.tsx';
import type { FieldConfig } from '@/features/notifications/types/notification.type.ts';

type HeaderRow = { id: number; name: string; value: string };

interface FormWebhookHeadersProps {
	field: FieldConfig;
	form: UseFormReturn<FieldValues>;
}

export default function FormWebhookHeaders({ field, form }: FormWebhookHeadersProps) {
	const { t } = useTranslation();
	const [rows, setRows] = useState<HeaderRow[]>(() =>
		Object.entries((form.getValues(field.name) ?? {}) as Record<string, string>).map(([name, value], id) => ({
			id,
			name,
			value,
		}))
	);

	const update = (next: HeaderRow[]) => {
		setRows(next);
		const filled = next.filter((row) => row.name.trim() || row.value.trim());
		form.setValue(field.name, Object.fromEntries(filled.map((row) => [row.name.trim(), row.value.trim()])), {
			shouldDirty: true,
			shouldValidate: form.formState.isSubmitted,
		});
	};

	const edit = (id: number, change: Partial<HeaderRow>) =>
		update(rows.map((row) => (row.id === id ? { ...row, ...change } : row)));

	return (
		<Field>
			<FieldLabel className="block text-sm font-medium text-foreground">{field.label}</FieldLabel>
			{rows.map((row) => (
				<div key={row.id} className="flex items-center gap-2">
					<Input
						value={row.name}
						onChange={(event) => edit(row.id, { name: event.target.value })}
						placeholder="X-Api-Key"
						aria-label={t('form.webhook_headers.name')}
						className="flex-1"
					/>
					<Input
						value={row.value}
						onChange={(event) => edit(row.id, { value: event.target.value })}
						aria-label={t('form.webhook_headers.value')}
						autoComplete="off"
						className="flex-2"
					/>
					<Button
						type="button"
						variant="ghost"
						size="icon"
						aria-label={t('form.webhook_headers.remove')}
						onClick={() => update(rows.filter(({ id }) => id !== row.id))}
					>
						<X />
					</Button>
				</div>
			))}
			<Button
				type="button"
				variant="outline"
				size="sm"
				className="w-fit"
				onClick={() => setRows([...rows, { id: Math.max(-1, ...rows.map(({ id }) => id)) + 1, name: '', value: '' }])}
			>
				<Plus />
				{t('form.webhook_headers.add')}
			</Button>
			<FieldDescription>{field.description}</FieldDescription>
			<FieldError>{form.formState.errors[field.name]?.message as string | undefined}</FieldError>
		</Field>
	);
}
