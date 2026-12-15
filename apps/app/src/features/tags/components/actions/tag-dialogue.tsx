import { type ReactNode, useId, useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { Check } from 'lucide-react';
import FormDialogue from '@/components/molecules/form-dialogue.tsx';
import { Field, FieldDescription, FieldLabel } from '@/components/atoms/field.tsx';
import { Input } from '@/components/atoms/input.tsx';
import { MultiSelect } from '@/components/atoms/multi-select';
import probeService from '@/features/probes/services/probeService.ts';
import { useSaveTag } from '@/features/tags/hooks/useTagActions.ts';
import { TAG_DOT_CLASSES } from '@/features/tags/lib/tag-colors.ts';
import { type SaveTag, type Tag, TAG_COLORS } from '@/features/tags/schemas/tag.schema.ts';
import { cn } from '@/lib/utils';

interface TagDialogueProps {
	trigger: ReactNode;
	tag?: Tag;
}

function initialValues(tag?: Tag): SaveTag {
	return { name: tag?.name ?? '', color: tag?.color ?? 'GRAY', probe_ids: tag?.probe_ids ?? [] };
}

export default function TagDialogue({ trigger, tag }: TagDialogueProps) {
	const { t } = useTranslation();
	const nameId = useId();
	const [open, setOpen] = useState(false);
	const [values, setValues] = useState(() => initialValues(tag));
	const save = useSaveTag(tag?.id);

	const { data: probes } = useQuery({
		queryKey: ['probes'],
		queryFn: async () => probeService.getProbes(),
	});

	const change = (next: Partial<SaveTag>) => setValues((current) => ({ ...current, ...next }));

	return (
		<FormDialogue
			trigger={trigger}
			title={t(tag ? 'tags.title.update' : 'tags.title.create')}
			description={t('tags.description.form')}
			submitLabel={t(tag ? 'tags.actions.save' : 'tags.actions.create')}
			open={open}
			onOpenChange={(next) => {
				if (next) setValues(initialValues(tag));
				setOpen(next);
			}}
			isPending={save.isPending}
			canSubmit={values.name.trim().length > 0}
			onSubmit={() => save.mutate({ ...values, name: values.name.trim() }, { onSuccess: () => setOpen(false) })}
		>
			<Field>
				<FieldLabel htmlFor={nameId}>{t('tags.form.name')}</FieldLabel>
				<Input
					id={nameId}
					value={values.name}
					maxLength={50}
					placeholder="prod"
					autoComplete="off"
					onChange={(event) => change({ name: event.target.value })}
				/>
			</Field>

			<Field>
				<FieldLabel>{t('tags.form.color')}</FieldLabel>
				<div role="group" aria-label={t('tags.form.color')} className="flex flex-wrap gap-2">
					{TAG_COLORS.map((color) => (
						<button
							key={color}
							type="button"
							aria-pressed={values.color === color}
							aria-label={t(`tags.color.${color}`)}
							title={t(`tags.color.${color}`)}
							onClick={() => change({ color })}
							className={cn(
								'focus-visible:ring-ring flex size-7 items-center justify-center rounded-full focus-visible:ring-2 focus-visible:ring-offset-2 focus-visible:outline-none',
								TAG_DOT_CLASSES[color]
							)}
						>
							{values.color === color && <Check className="size-4 text-black" />}
						</button>
					))}
				</div>
			</Field>

			<Field>
				<FieldLabel>{t('tags.form.probes')}</FieldLabel>
				<MultiSelect
					options={(probes ?? []).map((probe) => ({ label: probe.name, value: probe.id }))}
					defaultValue={values.probe_ids}
					onValueChange={(probeIds) => change({ probe_ids: probeIds })}
					placeholder={t('select.placeholder')}
					emptyIndicator={t('select.empty')}
					singleLine
					maxCount={2}
				/>
				<FieldDescription>{t('tags.form.probes_description')}</FieldDescription>
			</Field>
		</FormDialogue>
	);
}
