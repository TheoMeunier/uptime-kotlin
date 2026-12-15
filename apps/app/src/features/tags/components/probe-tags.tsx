import TagBadge from '@/features/tags/components/tag-badge.tsx';
import useTags from '@/features/tags/hooks/useTags.ts';

export default function ProbeTags({ probeId }: { probeId: string }) {
	const { data: tags } = useTags();
	const visible = (tags ?? []).filter((tag) => tag.probe_ids.includes(probeId));

	if (visible.length === 0) return null;

	return (
		<div className="mt-2 flex flex-wrap gap-1.5">
			{visible.map((tag) => (
				<TagBadge key={tag.id} tag={tag} />
			))}
		</div>
	);
}
