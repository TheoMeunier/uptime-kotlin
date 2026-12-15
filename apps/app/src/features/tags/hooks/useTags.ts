import { useQuery } from '@tanstack/react-query';
import tagService from '@/features/tags/services/tag-service.ts';

export default function useTags() {
	return useQuery({
		queryKey: ['tags'],
		queryFn: async () => tagService.getTags(),
		refetchOnMount: 'always',
	});
}
