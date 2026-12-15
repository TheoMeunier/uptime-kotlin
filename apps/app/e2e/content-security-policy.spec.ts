import { expect, type Page, test } from '@playwright/test';

const ADMIN = {
	name: process.env.E2E_NAME ?? 'E2E Admin',
	email: process.env.E2E_EMAIL ?? 'e2e@uptime-kotlin.test',
	password: process.env.E2E_PASSWORD ?? 'e2e-password-123',
};

const ONBOARDING_KEY = `uptime-kotlin.onboarding.completed.${ADMIN.email}`;

const SIGNED_IN_PAGES = [
	'/dashboard',
	'/incidents',
	'/maintenances',
	'/status-pages',
	'/announcements',
	'/notifications',
	'/admin',
	'/profile',
];

async function collectViolations(page: Page): Promise<string[]> {
	const violations: string[] = [];
	await page.exposeFunction('reportCspViolation', (violation: string) => violations.push(violation));
	await page.addInitScript((key) => {
		window.localStorage.setItem(key, 'true');
		document.addEventListener('securitypolicyviolation', (event) => {
			const source = event.sourceFile ? ` (${event.sourceFile}:${event.lineNumber})` : '';
			(window as unknown as { reportCspViolation: (v: string) => void }).reportCspViolation(
				`${location.pathname}: ${event.violatedDirective} blocked ${event.blockedURI || 'inline'}${source}`
			);
		});
	}, ONBOARDING_KEY);
	return violations;
}

async function completeSetupIfNeeded(page: Page) {
	await page.waitForURL(/\/(setup|login|dashboard)/);

	if (!page.url().includes('/setup')) return;

	await page.getByLabel('Full Name').fill(ADMIN.name);
	await page.getByLabel('Email').fill(ADMIN.email);
	await page.getByLabel('Password', { exact: true }).fill(ADMIN.password);
	await page.getByLabel('Confirmation Password').fill(ADMIN.password);
	await page.getByRole('button', { name: 'Create first account' }).click();

	await page.waitForURL(/\/login/);
}

async function login(page: Page) {
	if (!page.url().includes('/login')) {
		await page.goto('/login');
	}

	await page.getByLabel('Email').fill(ADMIN.email);
	await page.getByLabel('Password', { exact: true }).fill(ADMIN.password);
	await page.getByRole('button', { name: 'Login', exact: true }).click();

	await page.waitForURL(/\/dashboard/);
}

test('the production build runs without any Content-Security-Policy violation', async ({ page }) => {
	const violations = await collectViolations(page);

	const response = await page.goto('/');
	const policy = response?.headers()['content-security-policy'];
	test.skip(!policy, 'No Content-Security-Policy header: run against a production build (see e2e/README.md).');
	expect(policy).toContain("script-src 'self'");

	await completeSetupIfNeeded(page);
	await login(page);

	for (const path of SIGNED_IN_PAGES) {
		await page.goto(path);
		await page.waitForLoadState('networkidle');
	}

	const firstMonitor = page.locator('a[href^="/monitors/"]:not([href$="/new"])').first();
	if (await firstMonitor.count()) {
		await firstMonitor.click();
		await page.waitForURL(/\/monitors\/[0-9a-f-]+$/);
		await page.waitForLoadState('networkidle');
	}

	await page.goto('/status');
	await page.waitForLoadState('networkidle');

	expect(violations).toEqual([]);
});
