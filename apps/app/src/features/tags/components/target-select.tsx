import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { MultiSelect } from '@/components/atoms/multi-select';
import { Field, FieldTitle } from '@/components/atoms/field.tsx';
import FieldHint from '@/components/molecules/forms/field-hint.tsx';
import probeService from '@/features/probes/services/probeService.ts';
import useTags from '@/features/tags/hooks/useTags.ts';
import { countTargets } from '@/features/tags/lib/targets.ts';

interface TargetSelectProps {
	label: string;
	hint: string;
	tagIds: string[];
	probeIds?: string[];
	onChange: (tagIds: string[], probeIds: string[]) => void;
	showCount?: boolean;
}

export default function TargetSelect({
	label,
	hint,
	tagIds,
	probeIds,
	onChange,
	showCount = false,
}: TargetSelectProps) {
	const { t } = useTranslation();
	const { data: tags = [] } = useTags();
	const { data: probes = [] } = useQuery({
		queryKey: ['probes'],
		queryFn: async () => probeService.getProbes(),
	});

	const tagOptions = tags.map((tag) => ({ label: probeIds ? `#${tag.name}` : tag.name, value: tag.id }));
	const probeOptions = probes.map((probe) => ({ label: probe.name, value: probe.id }));
	const isTag = (id: string) => tagIds.includes(id) || tags.some((tag) => tag.id === id);

	return (
		<Field>
			<div className="flex items-center gap-1.5">
				<FieldTitle>{label}</FieldTitle>
				<FieldHint>{hint}</FieldHint>
				{showCount && (
					<span className="text-muted-foreground ml-auto text-xs" aria-live="polite">
						{t('tags.preview', { count: countTargets(probes, probeIds ?? [], tagIds) })}
					</span>
				)}
			</div>
			<MultiSelect
				options={
					probeIds
						? [
								{ heading: t('tags.title.index'), options: tagOptions },
								{ heading: t('layout.sidebar.monitors'), options: probeOptions },
							]
						: tagOptions
				}
				defaultValue={[...tagIds, ...(probeIds ?? [])]}
				onValueChange={(ids) =>
					onChange(
						ids.filter(isTag),
						ids.filter((id) => !isTag(id))
					)
				}
				placeholder={t(probeIds ? 'tags.form.targets' : 'select.placeholder')}
				emptyIndicator={t(tags.length === 0 && !probeIds ? 'tags.form.none' : 'select.empty')}
				hideSelectAll
				singleLine
				maxCount={2}
			/>
		</Field>
	);
}
