import './lib/zod-jitless.ts';
import { StrictMode, Suspense } from 'react';
import { createRoot } from 'react-dom/client';
import './assets/index.css';
import { createBrowserRouter, createRoutesFromElements, Navigate, Route, RouterProvider } from 'react-router';
import { ProtectedRouteProvider } from '@/features/auth/contexts/protected-route-provider.tsx';
import { RequirePermission } from '@/features/auth/contexts/require-permission.tsx';
import { MutationCache, QueryCache, QueryClient, QueryClientProvider } from '@tanstack/react-query';
import Layout from '@/components/layouts/layout.tsx';
import './lang/i18n.ts';
import { SetupProvider } from '@/features/setup/contexts/setup-context.tsx';
import { SetupAppProvider } from '@/features/setup/contexts/setup-app-provider.tsx';
import LoaderPage from '@/features/setup/components/loader-page.tsx';
import StatusBoardFallback from '@/features/status-pages/components/board/status-board-fallback.tsx';
import { toast } from 'sonner';
import { getApiErrorMessage } from '@/api/api-error.ts';
import { PasswordConfirmationCancelledError } from '@/features/auth/lib/password-confirmation.ts';
import PasswordConfirmationDialogue from '@/features/auth/components/password-confirmation-dialogue.tsx';
import { Toaster } from '@/components/atoms/sonner.tsx';
import { ThemeProvider } from 'next-themes';
import AppErrorBoundary from '@/components/molecules/app-error-boundary.tsx';
import RouteErrorBoundary from '@/components/molecules/route-error-boundary.tsx';
import NotFoundPage from '@/pages/errors/not-found-page.tsx';
import { reloadOnce } from '@/lib/chunk-error.ts';
import CustomDomainApp from '@/features/status-pages/components/custom-domain-app.tsx';
import { resolveCustomDomainSlug } from '@/features/status-pages/lib/custom-domain.ts';
import {
	Admin,
	Announcements,
	ChangePassword,
	CreateProbe,
	Dashboard,
	EditProbe,
	Incidents,
	Login,
	Maintenances,
	Notifications,
	ProbesStatus,
	Profile,
	PublicStatusPage,
	SetupPage,
	ShowProbe,
	StatusPageEditor,
	StatusPages,
	Tags,
} from '@/pages/lazy-pages.ts';

window.addEventListener('vite:preloadError', (event) => {
	if (reloadOnce()) event.preventDefault();
});

const DEFAULT_STALE_TIME_MS = 10_000;

const queryClient = new QueryClient({
	defaultOptions: {
		queries: {
			staleTime: DEFAULT_STALE_TIME_MS,
		},
	},
	queryCache: new QueryCache({
		onError: (error, query) => {
			if (query.meta?.silentError === true || error instanceof PasswordConfirmationCancelledError) return;
			toast.error(getApiErrorMessage(error));
		},
	}),
	mutationCache: new MutationCache({
		onError: (error) => {
			if (error instanceof PasswordConfirmationCancelledError) return;
			toast.error(getApiErrorMessage(error));
		},
	}),
});

const router = createBrowserRouter(
	createRoutesFromElements(
		<>
			<Route path="/" element={<SetupAppProvider />} errorElement={<RouteErrorBoundary fullscreen />}>
				<Route path="/" element={<ProtectedRouteProvider />}>
					<Route path="/change-password" element={<ChangePassword />} />

					<Route path="/" element={<Layout />}>
						<Route errorElement={<RouteErrorBoundary />}>
							<Route index element={<Navigate to="/dashboard" replace />} />
							<Route path="/dashboard" element={<Dashboard />} />

							<Route element={<RequirePermission permission="probes.create" />}>
								<Route path="monitors/new" element={<CreateProbe />} />
							</Route>

							<Route element={<RequirePermission permission="probes.update" />}>
								<Route path="monitors/:probeId/edit" element={<EditProbe />} />
							</Route>

							<Route element={<RequirePermission permission="status_pages.manage" />}>
								<Route path="status-pages/new" element={<StatusPageEditor />} />
								<Route path="status-pages/:statusPageId" element={<StatusPageEditor />} />
							</Route>

							<Route path="monitors/:probeId" element={<ShowProbe />} />

							<Route path="incidents" element={<Incidents />} />

							<Route path="maintenances" element={<Maintenances />} />

							<Route path="status-pages" element={<StatusPages />} />

							<Route path="announcements" element={<Announcements />} />

							<Route element={<RequirePermission permission="notifications.manage" />}>
								<Route path="notifications" element={<Notifications />} />
							</Route>

							<Route element={<RequirePermission permission="tags.manage" />}>
								<Route path="tags" element={<Tags />} />
							</Route>

							<Route path="admin" element={<Admin />} />

							<Route path="profile" element={<Profile />} />
						</Route>
					</Route>
				</Route>

				<Route
					path="/status"
					element={
						<Suspense fallback={<StatusBoardFallback />}>
							<ProbesStatus />
						</Suspense>
					}
				/>
				<Route
					path="/status/:slug"
					element={
						<Suspense fallback={<StatusBoardFallback />}>
							<PublicStatusPage />
						</Suspense>
					}
				/>
				<Route path="/login" element={<Login />} />

				<Route path="*" element={<NotFoundPage />} />
			</Route>

			<Route path="/setup" element={<SetupPage />} errorElement={<RouteErrorBoundary fullscreen />} />
		</>
	)
);

const root = createRoot(document.getElementById('root')!);

void resolveCustomDomainSlug().then((customDomainSlug) => {
	root.render(
		<StrictMode>
			<ThemeProvider attribute="class" defaultTheme="dark" enableSystem disableTransitionOnChange>
				<AppErrorBoundary>
					<QueryClientProvider client={queryClient}>
						{customDomainSlug ? (
							<CustomDomainApp slug={customDomainSlug} />
						) : (
							<SetupProvider>
								<Suspense fallback={<LoaderPage />}>
									<RouterProvider router={router} />
								</Suspense>
								<PasswordConfirmationDialogue />
								<Toaster />
							</SetupProvider>
						)}
					</QueryClientProvider>
				</AppErrorBoundary>
			</ThemeProvider>
		</StrictMode>
	);
});
