import {
	PUSH_DEFAULTS,
	PUSH_FIXED_SCHEDULE,
	type StoreProbeSchema,
	useProbeForm,
} from '@/features/probes/hooks/useProbeForm.ts';
import {
	Field,
	FieldDescription,
	FieldError,
	FieldGroup,
	FieldLabel,
	FieldSeparator,
} from '@/components/atoms/field.tsx';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/atoms/card.tsx';
import { useTranslation } from 'react-i18next';
import ProtocolSelect from '@/features/probes/components/forms/protocol-select.tsx';
import ProbeProtocol from '@/features/probes/enums/probe-enum.ts';
import { Input } from '@/components/atoms/input.tsx';
import FormFieldNotification from '@/features/notifications/components/forms/form-field-notification.tsx';
import FormSwitch from '@/components/molecules/forms/form-switch.tsx';
import { Textarea } from '@/components/atoms/textarea.tsx';
import { Activity, Bell, Clock, Settings2, SlidersHorizontal } from 'lucide-react';
import TargetSelect from '@/features/tags/components/target-select.tsx';
import FormSelectNotification from '@/features/notifications/components/forms/form-select-notification.tsx';
import CreateNotificationDialogue from '@/features/notifications/components/actions/create-notification-dialogue.tsx';
import { Button } from '@/components/atoms/button.tsx';
import { buildProbeFieldsConfig } from '@/features/probes/components/config/probe-type.ts';
import { Link } from 'react-router';
import HttpAdvancedFieldsForm from '@/features/probes/components/forms/http-advanced-fields-form.tsx';
import CollapsibleSection from '@/components/molecules/forms/collapsible-section.tsx';
import { advancedFieldNames, hasCustomAdvancedOptions } from '@/features/probes/lib/advanced-options.ts';
import UnsavedChangesGuard from '@/components/molecules/forms/unsaved-changes-guard.tsx';
import { type ComponentProps, type ComponentType, type ReactNode, useEffect, useMemo, useState } from 'react';
import { cn } from '@/lib/utils';
import { Controller, type FieldPath, type FieldPathValue } from 'react-hook-form';
import LogRetentionSelect from '@/features/settings/components/log-retention-select.tsx';
import RetentionReductionDialog from '@/features/settings/components/retention-reduction-dialog.tsx';
import useLogRetentionSettings from '@/features/settings/hooks/useLogRetentionSettings.ts';
import type { LogRetentionPreview } from '@/features/settings/schemas/log-retention.schema.ts';
import { usePreviewProbeLogRetention } from '@/features/settings/hooks/useLogRetentionPreview.ts';
import FormErrorSummary from '@/components/molecules/forms/form-error-summary.tsx';
import { applyServerViolations } from '@/lib/apply-server-violations.ts';
import { formatDuration } from '@/lib/datetime.ts';

type ProbeFormMode = 'create' | 'edit';

interface ProbeFormProps {
	mode: ProbeFormMode;
	defaultValues: Partial<StoreProbeSchema>;
	cancelLink: string;
	onSubmit: (values: StoreProbeSchema) => void;
	isLoading?: boolean;
	probeId?: string;
	serverError?: unknown;
}

function ScheduleGroup({ title, description, children }: { title: string; description: string; children: ReactNode }) {
	return (
		<div className="flex flex-col gap-4 py-5 first:pt-0 last:pb-0">
			<div className="flex flex-col gap-1">
				<p className="text-sm font-medium">{title}</p>
				<p className="text-muted-foreground text-xs leading-relaxed">{description}</p>
			</div>
			<div className="grid grid-cols-2 items-start gap-3">{children}</div>
		</div>
	);
}

function InputWithUnit({ unit, className, ...props }: ComponentProps<typeof Input> & { unit: string }) {
	return (
		<div className="relative">
			<Input
				type="number"
				inputMode="numeric"
				className={cn(
					'pr-12 tabular-nums [appearance:textfield] [&::-webkit-inner-spin-button]:appearance-none [&::-webkit-outer-spin-button]:appearance-none',
					className
				)}
				{...props}
			/>
			<span
				aria-hidden="true"
				className="text-muted-foreground pointer-events-none absolute inset-y-0 right-3 flex items-center text-xs"
			>
				{unit}
			</span>
		</div>
	);
}

function FormSection({
	title,
	description,
	icon: Icon,
	children,
}: {
	title: string;
	description?: string;
	icon: ComponentType<{ className?: string }>;
	children: ReactNode;
}) {
	return (
		<Card>
			<CardHeader>
				<CardTitle className="flex items-center gap-2 text-base">
					<Icon className="text-muted-foreground size-4" />
					{title}
				</CardTitle>
				{description && <CardDescription>{description}</CardDescription>}
			</CardHeader>
			<CardContent>
				<FieldGroup>{children}</FieldGroup>
			</CardContent>
		</Card>
	);
}

function PushScheduleFields({ form }: { form: ReturnType<typeof useProbeForm>['form'] }) {
	const { t } = useTranslation();
	const errors = form.formState.errors as Partial<Record<'period_seconds' | 'grace_seconds', { message?: string }>>;
	const period = Number(form.watch('period_seconds' as FieldPath<StoreProbeSchema>)) || 0;
	const grace = Number(form.watch('grace_seconds' as FieldPath<StoreProbeSchema>)) || 0;

	return (
		<div className="flex flex-col gap-4">
			<p className="text-muted-foreground text-xs leading-relaxed">
				{t('monitors.push.schedule_description', {
					deadline: formatDuration(period + grace),
				})}
			</p>
			<div className="grid grid-cols-2 items-start gap-3">
				<Field>
					<FieldLabel htmlFor="period_seconds">{t('monitors.label.period_seconds')}</FieldLabel>
					<InputWithUnit
						{...form.register('period_seconds' as FieldPath<StoreProbeSchema>, { valueAsNumber: true })}
						id="period_seconds"
						unit={t('monitors.section.unit_seconds')}
						min={60}
						max={2_592_000}
						required
					/>
					<FieldDescription>{t('monitors.push.equals', { duration: formatDuration(period) })}</FieldDescription>
					<FieldError>{errors.period_seconds?.message}</FieldError>
				</Field>

				<Field>
					<FieldLabel htmlFor="grace_seconds">{t('monitors.label.grace_seconds')}</FieldLabel>
					<InputWithUnit
						{...form.register('grace_seconds' as FieldPath<StoreProbeSchema>, { valueAsNumber: true })}
						id="grace_seconds"
						unit={t('monitors.section.unit_seconds')}
						min={0}
						max={604_800}
						required
					/>
					<FieldDescription>{t('monitors.push.equals', { duration: formatDuration(grace) })}</FieldDescription>
					<FieldError>{errors.grace_seconds?.message}</FieldError>
				</Field>
			</div>
		</div>
	);
}

export default function ProbeForm({
	mode,
	defaultValues,
	cancelLink,
	isLoading,
	onSubmit,
	probeId,
	serverError,
}: ProbeFormProps) {
	const { t } = useTranslation();
	const { form, errors } = useProbeForm({ defaultValues });
	const protocol = form.watch('protocol');

	useEffect(() => {
		applyServerViolations(form, serverError);
	}, [form, serverError]);
	const { data: retentionSettings } = useLogRetentionSettings();
	const { preview: previewRetention } = usePreviewProbeLogRetention(probeId);
	const [retentionConfirmation, setRetentionConfirmation] = useState<{
		preview: LogRetentionPreview;
		values: StoreProbeSchema;
	} | null>(null);

	const submit = async (submitted: StoreProbeSchema) => {
		const values = submitted.protocol === ProbeProtocol.PUSH ? { ...submitted, ...PUSH_FIXED_SCHEDULE } : submitted;
		const retention = values.log_retention_days ?? null;
		const initialRetention = defaultValues.log_retention_days ?? null;

		if (mode === 'edit' && probeId && retention !== initialRetention) {
			try {
				const preview = await previewRetention(retention);
				if (preview.logs_to_delete > 0) {
					setRetentionConfirmation({ preview, values });
					return;
				}
			} catch {
				// Preview unavailable: the backend still validates the value, and
				// nothing is deleted before the nightly purge.
			}
		}

		onSubmit(values);
	};

	const PROBE_FIELDS_CONFIG = useMemo(() => buildProbeFieldsConfig(t), [t]);
	const dynamicFields = protocol ? PROBE_FIELDS_CONFIG[protocol] : PROBE_FIELDS_CONFIG[ProbeProtocol.HTTP];
	const isHttp = protocol === ProbeProtocol.HTTP;
	const advancedFields = dynamicFields?.advanced_fields ?? [];
	const hasAdvancedFields = advancedFields.length > 0;
	const [startsWithAdvancedOptions] = useState(() => hasCustomAdvancedOptions(defaultValues, advancedFields, isHttp));
	const hasAdvancedError = advancedFieldNames(advancedFields, isHttp).some((name) => name in errors);

	const isFieldVisible = (field: object) => {
		if (!('visible_when' in field)) return true;
		const rule = field.visible_when as { field: string; values: readonly string[] };
		const current = form.watch(rule.field as FieldPath<StoreProbeSchema>);
		return rule.values.includes(String(current ?? ''));
	};

	const handleProtocolChange = (nextProtocol: ProbeProtocol) => {
		const config = PROBE_FIELDS_CONFIG[nextProtocol];
		const fields = [...config.fields, ...config.advanced_fields];

		fields.forEach((field) => {
			const fieldName = field.name as FieldPath<StoreProbeSchema>;
			const defaultValue = 'default_value' in field ? field.default_value : undefined;

			form.setValue(fieldName, defaultValue as FieldPathValue<StoreProbeSchema, typeof fieldName>, {
				shouldDirty: true,
				shouldValidate: false,
			});
		});

		if (nextProtocol === ProbeProtocol.PUSH) {
			Object.entries({ ...PUSH_FIXED_SCHEDULE, ...PUSH_DEFAULTS }).forEach(([name, value]) => {
				form.setValue(name as FieldPath<StoreProbeSchema>, value as never, {
					shouldDirty: true,
					shouldValidate: false,
				});
			});
		}
	};

	return (
		<form onSubmit={form.handleSubmit(submit)}>
			<UnsavedChangesGuard when={form.formState.isDirty && !isLoading} />

			<div className="grid gap-6 lg:grid-cols-3">
				<div className="flex min-w-0 flex-col gap-6 lg:col-span-2">
					<FormSection title={t('monitors.section.target')} icon={Activity}>
						<Field>
							<FieldLabel htmlFor="protocol">{t('monitors.label.protocol')}</FieldLabel>
							<Controller
								control={form.control}
								name="protocol"
								render={({ field }) => (
									<ProtocolSelect
										id="protocol"
										value={field.value as ProbeProtocol | undefined}
										onChange={(next) => {
											field.onChange(next);
											handleProtocolChange(next);
										}}
									/>
								)}
							/>
							<FieldError>{errors.protocol?.message}</FieldError>
						</Field>

						<Field>
							<FieldLabel htmlFor="name">{t('monitors.label.name_monitor')}</FieldLabel>
							<Input
								{...form.register('name')}
								id="name"
								placeholder={t('monitors.placeholder.name_monitor')}
								required
							/>
							<FieldError>{errors.name?.message}</FieldError>
						</Field>

						{protocol &&
							dynamicFields?.fields
								.filter(isFieldVisible)
								.map((field) => <FormFieldNotification key={field.name} field={field} form={form} />)}
					</FormSection>

					<FormSection
						title={t('monitors.section.schedule')}
						description={t('monitors.section.schedule_description')}
						icon={Clock}
					>
						{protocol === ProbeProtocol.PUSH ? (
							<PushScheduleFields form={form} />
						) : (
							<div className="flex flex-col divide-y">
								<ScheduleGroup
									title={t('monitors.section.schedule_check')}
									description={t('monitors.section.schedule_check_description')}
								>
									<Field>
										<FieldLabel htmlFor="interval">{t('monitors.label.interval')}</FieldLabel>
										<InputWithUnit
											{...form.register('interval', { valueAsNumber: true })}
											id="interval"
											unit={t('monitors.section.unit_seconds')}
											min={10}
											max={3600}
											required
										/>
										<FieldError>{errors.interval?.message}</FieldError>
									</Field>

									<Field>
										<FieldLabel htmlFor="timeout">{t('monitors.label.timeout')}</FieldLabel>
										<InputWithUnit
											{...form.register('timeout', { valueAsNumber: true })}
											id="timeout"
											unit={t('monitors.section.unit_seconds')}
											min={1}
											max={120}
											required
										/>
										<FieldError>{errors.timeout?.message}</FieldError>
									</Field>
								</ScheduleGroup>

								<ScheduleGroup
									title={t('monitors.section.schedule_retry')}
									description={t('monitors.section.schedule_retry_description')}
								>
									<Field>
										<FieldLabel htmlFor="retry">{t('monitors.label.retry')}</FieldLabel>
										<InputWithUnit
											{...form.register('retry', { valueAsNumber: true })}
											id="retry"
											unit={t('monitors.section.unit_times')}
											min={1}
											max={10}
											required
										/>
										<FieldError>{errors.retry?.message}</FieldError>
									</Field>

									<Field>
										<FieldLabel htmlFor="interval_retry">{t('monitors.label.interval_retry')}</FieldLabel>
										<InputWithUnit
											{...form.register('interval_retry', { valueAsNumber: true })}
											id="interval_retry"
											unit={t('monitors.section.unit_seconds')}
											min={1}
											max={3600}
											required
										/>
										<FieldError>{errors.interval_retry?.message}</FieldError>
									</Field>
								</ScheduleGroup>
							</div>
						)}
					</FormSection>

					<CollapsibleSection
						title={t('monitors.section.advanced')}
						description={t('monitors.section.advanced_description')}
						icon={SlidersHorizontal}
						defaultOpen={startsWithAdvancedOptions}
						hasError={hasAdvancedError}
					>
						<FieldGroup>
							{protocol &&
								hasAdvancedFields &&
								dynamicFields.advanced_fields
									.filter(isFieldVisible)
									.map((field) => <FormFieldNotification key={field.name} field={field} form={form} />)}

							<Field>
								<FieldLabel htmlFor="log_retention_days">{t('retention.label.probe')}</FieldLabel>
								<Controller
									control={form.control}
									name="log_retention_days"
									render={({ field }) => (
										<LogRetentionSelect
											id="log_retention_days"
											value={field.value}
											onChange={field.onChange}
											allowInherit
											inheritedDays={retentionSettings?.log_retention_days ?? null}
										/>
									)}
								/>
								<FieldDescription>{t('retention.description_probe')}</FieldDescription>
								<FieldError>{errors.log_retention_days?.message}</FieldError>
							</Field>

							{isHttp && (
								<>
									<FieldSeparator />
									<HttpAdvancedFieldsForm form={form} />
								</>
							)}
						</FieldGroup>
					</CollapsibleSection>
				</div>

				<div className="flex min-w-0 flex-col gap-6">
					<FormSection
						title={t('notifications.title.notifications')}
						description={t('monitors.section.notifications_description')}
						icon={Bell}
					>
						<FormSelectNotification form={form} name="notifications" tagIds={form.watch('tag_ids')} />
						<FieldError>{errors.notifications?.message}</FieldError>
						<CreateNotificationDialogue
							onCreated={(notificationId) => {
								const current = form.getValues('notifications') ?? [];
								if (!current.includes(notificationId)) {
									form.setValue('notifications', [...current, notificationId], { shouldDirty: true });
								}
							}}
						/>

						<Field>
							<FieldLabel htmlFor="alert_repeat_seconds">{t('monitors.label.alert_repeat_seconds')}</FieldLabel>
							{/* 0 = resend disabled: shown as an empty field so the placeholder says it. */}
							<Controller
								control={form.control}
								name="alert_repeat_seconds"
								render={({ field }) => (
									<Input
										id="alert_repeat_seconds"
										type="number"
										min={0}
										step={60}
										name={field.name}
										ref={field.ref}
										onBlur={field.onBlur}
										placeholder={t('monitors.placeholder.alert_repeat_seconds')}
										value={field.value ? field.value : ''}
										onChange={(e) => field.onChange(e.target.value === '' ? 0 : e.target.valueAsNumber)}
									/>
								)}
							/>
							<FieldDescription>{t('monitors.description.alert_repeat_seconds')}</FieldDescription>
							<FieldError>{errors.alert_repeat_seconds?.message}</FieldError>
						</Field>
					</FormSection>

					<FormSection title={t('monitors.section.settings')} icon={Settings2}>
						<Field>
							<FormSwitch form={form} name="enabled" label={t('form.label.enabled')} />
							<FieldDescription>{t('monitors.description.enabled')}</FieldDescription>
							<FieldError>{errors.enabled?.message}</FieldError>
						</Field>

						<TargetSelect
							label={t('tags.title.index')}
							hint={t('tags.form.probe_tags_description')}
							tagIds={form.watch('tag_ids') ?? []}
							onChange={(tagIds) => form.setValue('tag_ids', tagIds, { shouldDirty: true })}
						/>

						<Field>
							<FieldLabel htmlFor="description">{t('form.label.description')}</FieldLabel>
							<Textarea {...form.register('description')} id="description" rows={4} />
							<FieldError>{errors.description?.message}</FieldError>
						</Field>
					</FormSection>
				</div>
			</div>

			{form.formState.submitCount > 0 && (
				<FormErrorSummary errors={errors} labelPrefixes={['monitors.label.', 'form.label.']} />
			)}

			<div className="bg-background/95 border-border sticky bottom-0 mt-6 flex items-center justify-end gap-3 border-t py-4 backdrop-blur">
				<Button variant="outline" asChild>
					<Link to={cancelLink}>{t('button.cancel')}</Link>
				</Button>
				<Button type="submit" disabled={isLoading}>
					{t(isLoading ? 'button.loading' : mode === 'create' ? 'button.create' : 'button.update', {
						entity: t('entity.monitor'),
					})}
				</Button>
			</div>

			<RetentionReductionDialog
				preview={retentionConfirmation?.preview ?? null}
				isPending={isLoading}
				onCancel={() => setRetentionConfirmation(null)}
				onConfirm={() => {
					const values = retentionConfirmation?.values;
					setRetentionConfirmation(null);
					if (values) onSubmit(values);
				}}
			/>
		</form>
	);
}
