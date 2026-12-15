import { useTranslation } from 'react-i18next';
import { DialogFooter, DialogHeader, DialogTitle } from '@/components/atoms/dialog.tsx';
import { Field, FieldError, FieldGroup, FieldLabel } from '@/components/atoms/field.tsx';
import { Input } from '@/components/atoms/input.tsx';
import { Textarea } from '@/components/atoms/textarea.tsx';
import { Button } from '@/components/atoms/button.tsx';
import FormSelect from '@/components/molecules/forms/form-select.tsx';
import FormSwitch from '@/components/molecules/forms/form-switch.tsx';
import FormDateTimePicker from '@/components/molecules/forms/form-datetime-picker.tsx';
import FieldHint from '@/components/molecules/forms/field-hint.tsx';
import TargetSelect from '@/features/tags/components/target-select.tsx';
import useMaintenanceForm, { type StoreMaintenanceSchema } from '@/features/maintenances/hooks/useMaintenanceForm.ts';
import { MaintenanceRecurrenceEnum } from '@/features/maintenances/schemas/maintenance.schema.ts';
import { timezoneOptions } from '@/lib/datetime.ts';

interface MaintenanceFormProps {
	mode: 'create' | 'update';
	defaultValues?: Partial<StoreMaintenanceSchema>;
	onSubmit: (values: StoreMaintenanceSchema) => void;
	isLoading?: boolean;
}

export default function MaintenanceForm({ mode, defaultValues = {}, isLoading, onSubmit }: MaintenanceFormProps) {
	const { t } = useTranslation();
	const { form, errors } = useMaintenanceForm(defaultValues);

	const recurrence = form.watch('recurrence');

	const handleSubmit = (event: React.FormEvent) => {
		event.preventDefault();
		event.stopPropagation();
		form.handleSubmit(onSubmit)(event);
	};

	return (
		<form onSubmit={handleSubmit} className="flex min-h-0 flex-1 flex-col">
			<DialogHeader className="shrink-0">
				<DialogTitle>
					{t(mode === 'create' ? 'button.create' : 'button.update', { entity: t('entity.maintenance') })}
				</DialogTitle>
			</DialogHeader>

			<FieldGroup className="-mx-1 mt-4 min-h-0 w-auto flex-1 gap-4 overflow-y-auto px-1 pb-1">
				<Field>
					<FieldLabel htmlFor="title">{t('form.label.name', { entity: '' }).trim()}</FieldLabel>
					<Input id="title" {...form.register('title')} placeholder={t('maintenances.form.title_placeholder')} />
					<FieldError>{errors.title?.message}</FieldError>
				</Field>

				<Field>
					<FieldLabel htmlFor="description">{t('form.label.description')}</FieldLabel>
					<Textarea id="description" rows={1} className="min-h-9" {...form.register('description')} />
					<FieldError>{errors.description?.message}</FieldError>
				</Field>

				<TargetSelect
					label={t('maintenances.form.probes')}
					hint={t('tags.form.maintenance_description')}
					tagIds={form.watch('tag_ids')}
					probeIds={form.watch('probe_ids')}
					onChange={(tagIds, probeIds) => {
						form.setValue('tag_ids', tagIds, { shouldDirty: true });
						form.setValue('probe_ids', probeIds, { shouldDirty: true });
					}}
					showCount
				/>

				<div className="grid gap-4 sm:grid-cols-2">
					<Field>
						<FieldLabel htmlFor="starts_at">{t('maintenances.form.starts_at')}</FieldLabel>
						<FormDateTimePicker form={form} name="starts_at" id="starts_at" />
						<FieldError>{errors.starts_at?.message}</FieldError>
					</Field>

					<Field>
						<div className="flex items-center gap-1.5">
							<FieldLabel htmlFor="duration_minutes">{t('maintenances.form.duration')}</FieldLabel>
							<FieldHint>{t('maintenances.form.duration_description')}</FieldHint>
						</div>
						<Input
							id="duration_minutes"
							type="number"
							min={1}
							{...form.register('duration_minutes', { valueAsNumber: true })}
						/>
						<FieldError>{errors.duration_minutes?.message}</FieldError>
					</Field>

					<Field>
						<div className="flex items-center gap-1.5">
							<FieldLabel htmlFor="timezone">{t('maintenances.form.timezone')}</FieldLabel>
							<FieldHint>{t('maintenances.form.timezone_description')}</FieldHint>
						</div>
						<FormSelect form={form} name="timezone" options={timezoneOptions()} />
						<FieldError>{errors.timezone?.message}</FieldError>
					</Field>

					<Field>
						<FieldLabel htmlFor="recurrence">{t('maintenances.form.recurrence')}</FieldLabel>
						<FormSelect
							form={form}
							name="recurrence"
							options={MaintenanceRecurrenceEnum.map((value) => ({
								value,
								label: t(`maintenances.recurrence.${value}`),
							}))}
						/>
						<FieldError>{errors.recurrence?.message}</FieldError>
					</Field>

					{recurrence !== 'ONCE' && (
						<Field className="sm:col-start-2">
							<div className="flex items-center gap-1.5">
								<FieldLabel htmlFor="recurrence_until">{t('maintenances.form.recurrence_until')}</FieldLabel>
								<FieldHint>{t('maintenances.form.recurrence_until_description')}</FieldHint>
							</div>
							<FormDateTimePicker
								form={form}
								name="recurrence_until"
								id="recurrence_until"
								min={form.watch('starts_at')}
							/>
							<FieldError>{errors.recurrence_until?.message}</FieldError>
						</Field>
					)}

					<div className="flex items-center gap-1.5 sm:col-start-1">
						<div>
							<FormSwitch form={form} name="active" label={t('maintenances.form.active')} defaultValue />
						</div>
						<FieldHint>{t('maintenances.form.active_description')}</FieldHint>
					</div>

					<div className="flex items-center gap-1.5">
						<div>
							<FormSwitch form={form} name="is_public" label={t('maintenances.form.is_public')} defaultValue />
						</div>
						<FieldHint>{t('maintenances.form.is_public_description')}</FieldHint>
					</div>
				</div>
			</FieldGroup>

			<DialogFooter className="mt-4 shrink-0 border-t pt-4">
				<Button type="submit" disabled={isLoading}>
					{t(mode === 'create' ? 'button.create' : 'button.update', { entity: t('entity.maintenance') })}
				</Button>
			</DialogFooter>
		</form>
	);
}
