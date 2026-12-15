export type Crumb = {
	key: string | null;
	label?: string;
	to?: string;
	pending?: boolean;
};

const HOME: Crumb = { key: 'layout.sidebar.dashboard', to: '/dashboard' };

export function buildCrumbs(pathname: string, resolveProbe: (id: string) => Partial<Crumb>): Crumb[] {
	const segments = pathname.split('/').filter(Boolean);
	const [first, second, third] = segments;

	if (first === 'dashboard') return [{ key: 'layout.sidebar.dashboard' }];
	if (first === 'incidents') return [HOME, { key: 'layout.sidebar.incidents' }];
	if (first === 'maintenances') return [HOME, { key: 'layout.sidebar.maintenances' }];
	if (first === 'announcements') return [HOME, { key: 'layout.sidebar.announcements' }];
	if (first === 'status-pages') {
		const index: Crumb = { key: 'layout.sidebar.status_page', to: '/status-pages' };

		if (!second) return [HOME, { ...index, to: undefined }];
		if (second === 'new') return [HOME, index, { key: 'status_pages.title.create' }];

		return [HOME, index, { key: 'status_pages.title.update' }];
	}
	if (first === 'notifications') return [HOME, { key: 'layout.sidebar.notifications' }];
	if (first === 'tags') return [HOME, { key: 'layout.sidebar.tags' }];
	if (first === 'admin') return [HOME, { key: 'layout.sidebar.administration' }];
	if (first === 'profile') return [HOME, { key: 'layout.sidebar.settings' }];

	if (first === 'monitors') {
		if (second === 'new') return [HOME, { key: 'monitors.title.create' }];
		if (!second) return [HOME];

		const probe: Crumb = { key: null, ...resolveProbe(second), to: `/monitors/${second}` };

		if (third === 'edit') return [HOME, probe, { key: 'monitors.title.update' }];

		return [HOME, { ...probe, to: undefined }];
	}

	return [];
}

export function currentPageLabel(crumbs: Crumb[], t: (key: string) => string): string | undefined {
	const last = crumbs.at(-1);
	if (!last || last.pending) return undefined;

	return last.key ? t(last.key) : last.label;
}
