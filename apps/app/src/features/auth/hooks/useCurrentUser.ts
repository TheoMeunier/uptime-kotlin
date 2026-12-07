import { type QueryClient, useQuery } from '@tanstack/react-query';
import authService from '@/features/auth/services/authServices.ts';

export const CURRENT_USER_QUERY_KEY = ['current-user'] as const;

export async function invalidateCurrentUser(client: QueryClient): Promise<void> {
	await client.invalidateQueries({ queryKey: CURRENT_USER_QUERY_KEY });
}

export default function useCurrentUser() {
	const { data } = useQuery({
		queryKey: CURRENT_USER_QUERY_KEY,
		queryFn: () => authService.getUser(),
		initialData: () => authService.getUser(),
		staleTime: Infinity,
	});

	return data;
}
