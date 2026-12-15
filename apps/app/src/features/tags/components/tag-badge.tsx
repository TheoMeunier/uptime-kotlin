import { Badge } from '@/components/atoms/badge.tsx';
import type { Tag } from '@/features/tags/schemas/tag.schema.ts';
import { TAG_DOT_CLASSES } from '@/features/tags/lib/tag-colors.ts';
import { cn } from '@/lib/utils';

export default function TagBadge({ tag }: { tag: Pick<Tag, 'name' | 'color'> }) {
	return (
		<Badge variant="outline" className="max-w-40 shrink font-normal">
			<span className={cn('size-2 shrink-0 rounded-full', TAG_DOT_CLASSES[tag.color])} />
			<span className="truncate">{tag.name}</span>
		</Badge>
	);
}
