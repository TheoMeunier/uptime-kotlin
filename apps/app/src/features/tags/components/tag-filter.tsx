import { useTranslation } from 'react-i18next';
import { Check, Tags, X } from 'lucide-react';
import { Button } from '@/components/atoms/button.tsx';
import {
	Command,
	CommandEmpty,
	CommandGroup,
	CommandInput,
	CommandItem,
	CommandList,
} from '@/components/atoms/command.tsx';
import { Popover, PopoverContent, PopoverTrigger } from '@/components/atoms/popover.tsx';
import type { Tag } from '@/features/tags/schemas/tag.schema.ts';
import { TAG_DOT_CLASSES } from '@/features/tags/lib/tag-colors.ts';
import { cn } from '@/lib/utils';

interface TagFilterProps {
	tags: Tag[];
	selected: string[];
	onChange: (selected: string[]) => void;
}

export default function TagFilter({ tags, selected, onChange }: TagFilterProps) {
	const { t } = useTranslation();
	const toggle = (id: string) =>
		onChange(selected.includes(id) ? selected.filter((item) => item !== id) : [...selected, id]);

	return (
		<Popover>
			<PopoverTrigger asChild>
				<Button
					type="button"
					variant="outline"
					size="icon"
					aria-label={t('tags.filter.label')}
					title={t('tags.filter.label')}
					className={cn('relative size-8 shrink-0', selected.length > 0 && 'border-primary')}
				>
					<Tags className="size-4" />
					{selected.length > 0 && (
						<span className="bg-primary text-primary-foreground absolute -top-1.5 -right-1.5 flex size-4 items-center justify-center rounded-full text-[10px] font-semibold tabular-nums">
							{selected.length}
						</span>
					)}
				</Button>
			</PopoverTrigger>

			<PopoverContent className="w-64 p-0" align="start">
				<Command>
					<CommandInput placeholder={t('tags.title.index')} />
					<CommandList>
						<CommandEmpty>{t('select.empty')}</CommandEmpty>
						<CommandGroup>
							{tags.map((tag) => (
								<CommandItem key={tag.id} value={`${tag.name} ${tag.id}`} onSelect={() => toggle(tag.id)}>
									<span className={cn('size-2 shrink-0 rounded-full', TAG_DOT_CLASSES[tag.color])} />
									<span className="truncate">{tag.name}</span>
									<Check className={cn('ml-auto size-4', !selected.includes(tag.id) && 'invisible')} />
								</CommandItem>
							))}
						</CommandGroup>
					</CommandList>
				</Command>
			</PopoverContent>
		</Popover>
	);
}

/** The tags being filtered on, on one line: the list below never moves by more than that. */
export function ActiveTags({ tags, selected, onChange }: TagFilterProps) {
	const { t } = useTranslation();
	const active = tags.filter((tag) => selected.includes(tag.id));

	if (active.length === 0) return null;

	return (
		<div className="text-muted-foreground flex items-center gap-2 px-2 pb-2 text-xs">
			<span className="truncate">{active.map((tag) => tag.name).join(' + ')}</span>
			<button
				type="button"
				onClick={() => onChange([])}
				aria-label={t('layout.sidebar.search.clear')}
				title={t('layout.sidebar.search.clear')}
				className="hover:text-foreground ml-auto shrink-0 rounded-sm"
			>
				<X className="size-3.5" />
			</button>
		</div>
	);
}
