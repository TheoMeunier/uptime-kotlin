interface TaggedProbe {
	id: string;
	tag_ids: string[];
}

export function countTargets(probes: TaggedProbe[], probeIds: string[], tagIds: string[]): number {
	return probes.filter((probe) => probeIds.includes(probe.id) || probe.tag_ids.some((id) => tagIds.includes(id)))
		.length;
}

export function hasEveryTag(probe: TaggedProbe, tagIds: string[]): boolean {
	return tagIds.every((id) => probe.tag_ids.includes(id));
}
