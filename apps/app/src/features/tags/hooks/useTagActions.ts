import { type QueryClient, useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { toast } from 'sonner';
import tagService from '@/features/tags/services/tag-service.ts';
import type { SaveTag } from '@/features/tags/schemas/tag.schema.ts';

const DEPENDENT_QUERIES = [
	'tags',
	'probes',
	'probe',
	'probe-update',
	'probes-status',
	'maintenances',
	'maintenance',
	'probe-maintenances',
	'notifications',
];

async function invalidateTagged(client: QueryClient) {
	await Promise.all(DEPENDENT_QUERIES.map((key) => client.invalidateQueries({ queryKey: [key] })));
}

export function useSaveTag(tagId?: string) {
	const { t } = useTranslation();
	const client = useQueryClient();

	return useMutation({
		mutationFn: async (data: SaveTag) => (tagId ? tagService.updateTag(tagId, data) : tagService.storeTag(data)),
		onSuccess: async (_, { name }) => {
			await invalidateTagged(client);
			toast.success(t(tagId ? 'tags.alerts.updated' : 'tags.alerts.created', { name }));
		},
	});
}

export function useDeleteTag() {
	const { t } = useTranslation();
	const client = useQueryClient();

	return useMutation({
		mutationFn: async (tagId: string) => tagService.deleteTag(tagId),
		onSuccess: async () => {
			await invalidateTagged(client);
			toast.success(t('tags.alerts.removed'));
		},
	});
}
