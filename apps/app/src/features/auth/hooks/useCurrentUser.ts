import { type QueryClient, useQuery } from '@tanstack/react-query';
import authService from '@/features/auth/services/authServices.ts';

export const CURRENT_USER_QUERY_KEY = ['current-user'] as const;

export async function invalidateCurrentUser(client: QueryClient): Promise<void> {
	await client.invalidateQueries({ queryKey: CURRENT_USER_QUERY_KEY });
}

/**
 * The signed-in user as stored in the browser session. Backed by React Query so
 * any screen that changes it (profile update, session refresh) can invalidate
 * the key and have every consumer, such as the sidebar, re-render.
 */
export default function useCurrentUser() {
	const { data } = useQuery({
		queryKey: CURRENT_USER_QUERY_KEY,
		queryFn: () => authService.getUser(),
		initialData: () => authService.getUser(),
		staleTime: Infinity,
	});

	return data;
}
