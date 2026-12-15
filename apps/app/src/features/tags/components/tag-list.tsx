import TagBadge from '@/features/tags/components/tag-badge.tsx';
import useTags from '@/features/tags/hooks/useTags.ts';

export default function TagList({ tagIds }: { tagIds: string[] }) {
	const { data: tags } = useTags();
	const visible = (tags ?? []).filter((tag) => tagIds.includes(tag.id));

	if (visible.length === 0) return null;

	return (
		<div className="flex flex-wrap gap-1.5">
			{visible.map((tag) => (
				<TagBadge key={tag.id} tag={tag} />
			))}
		</div>
	);
}
