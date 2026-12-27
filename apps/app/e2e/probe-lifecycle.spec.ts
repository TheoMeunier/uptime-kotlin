import { expect, type Page, test } from '@playwright/test';

const ADMIN = {
	name: process.env.E2E_NAME ?? 'E2E Admin',
	email: process.env.E2E_EMAIL ?? 'e2e@uptime-kotlin.test',
	password: process.env.E2E_PASSWORD ?? 'e2e-password-123',
};

const ONBOARDING_KEY = `uptime-kotlin.onboarding.completed.${ADMIN.email}`;

/** Ces parcours ne testent pas la visite guidée : elle est marquée comme vue avant le chargement. */
async function skipOnboarding(page: Page) {
	await page.addInitScript((key) => window.localStorage.setItem(key, 'true'), ONBOARDING_KEY);
}

async function completeSetupIfNeeded(page: Page) {
	await skipOnboarding(page);
	await page.goto('/');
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

test('setup, login, create a monitor and find it in the sidebar', async ({ page }) => {
	const probeName = `E2E monitor ${Date.now()}`;

	await completeSetupIfNeeded(page);
	await login(page);

	await page.getByRole('link', { name: 'New monitor' }).click();
	await page.waitForURL(/\/monitors\/new/);

	await page.getByLabel('Monitor name').fill(probeName);
	await page.getByPlaceholder('https://').fill('https://example.com');
	await page.getByLabel('Check interval (s)').fill('60');

	await page.getByRole('button', { name: 'Create monitor' }).click();

	await page.waitForURL(/\/dashboard/);

	const sidebarLink = page.getByRole('link', { name: probeName });
	await expect(sidebarLink).toBeVisible();

	await sidebarLink.click();
	await page.waitForURL(/\/monitors\/[0-9a-f-]+$/);
	await expect(page.getByRole('heading', { name: probeName })).toBeVisible();
	await expect(page.getByText('Check every 60 seconds')).toBeVisible();
});

test('duplicate a monitor, adjust the target and create the copy', async ({ page }) => {
	const sourceName = `E2E source ${Date.now()}`;
	const copyName = `${sourceName} (copy)`;

	await completeSetupIfNeeded(page);
	await login(page);

	await page.getByRole('link', { name: 'New monitor' }).click();
	await page.getByLabel('Monitor name').fill(sourceName);
	await page.getByPlaceholder('https://').fill('https://example.com/health');
	await page.getByLabel('Check interval (s)').fill('120');
	await page.getByRole('button', { name: 'Create monitor' }).click();
	await page.waitForURL(/\/dashboard/);

	await page.getByRole('link', { name: sourceName }).click();
	await page.waitForURL(/\/monitors\/[0-9a-f-]+$/);

	await page.getByRole('button', { name: 'More actions' }).click();
	await page.getByRole('menuitem', { name: 'Duplicate' }).click();
	await page.waitForURL(/\/monitors\/new\?from=[0-9a-f-]+$/);

	await expect(page.getByRole('heading', { name: 'Duplicate monitor' })).toBeVisible();
	await expect(page.getByLabel('Monitor name')).toHaveValue(copyName);
	await expect(page.getByLabel('Check interval (s)')).toHaveValue('120');

	await page.getByPlaceholder('https://').fill('https://example.com/status');
	await page.getByRole('button', { name: 'Create monitor' }).click();
	await page.waitForURL(/\/dashboard/);

	// La source et sa copie : le nom de la source est un préfixe de celui de la copie.
	await expect(page.getByRole('link', { name: sourceName })).toHaveCount(2);
	await expect(page.getByRole('link', { name: copyName })).toBeVisible();
});

test('editing or duplicating an HTTP monitor keeps its certificate expiry notification', async ({ page }) => {
	const probeName = `E2E certificate ${Date.now()}`;
	const certificateSwitch = page.getByRole('switch', { name: 'Certificate expiry notification' });

	await completeSetupIfNeeded(page);
	await login(page);

	await page.getByRole('link', { name: 'New monitor' }).click();
	await page.getByLabel('Monitor name').fill(probeName);
	await page.getByPlaceholder('https://').fill('https://example.com');
	await page.getByRole('button', { name: 'Advanced options' }).click();
	await certificateSwitch.click();
	await expect(certificateSwitch).toBeChecked();
	await page.getByRole('button', { name: 'Create monitor' }).click();
	await page.waitForURL(/\/dashboard/);

	await page.getByRole('link', { name: probeName }).click();
	await page.waitForURL(/\/monitors\/[0-9a-f-]+$/);
	const monitorUrl = page.url();
	const probeId = monitorUrl.split('/').pop();

	await page.goto(`/monitors/new?from=${probeId}`);
	await expect(page.getByLabel('Monitor name')).toHaveValue(`${probeName} (copy)`);
	await expect(certificateSwitch).toBeChecked();

	await page.goto(`${monitorUrl}/edit`);
	await expect(certificateSwitch).toBeChecked();

	await page.getByLabel('Check interval (s)').fill('120');
	const updateRequest = page.waitForRequest(/\/probes\/[0-9a-f-]+\/update$/);
	await page.getByRole('button', { name: 'Update monitor' }).click();
	expect((await updateRequest).postDataJSON()).toMatchObject({ interval: 120, notification_certificate: true });
	await page.waitForURL(monitorUrl);
});

test('an HTTP monitor with assertions can be edited again after being saved', async ({ page }) => {
	const probeName = `E2E assertions ${Date.now()}`;
	const assertion = { type: 'JSON_EQUALS', path: 'status', expected: 'ok' };
	const assertionsField = page.getByPlaceholder('"type":"JSON_EQUALS"');

	await completeSetupIfNeeded(page);
	await login(page);

	await page.getByRole('link', { name: 'New monitor' }).click();
	await page.getByLabel('Monitor name').fill(probeName);
	await page.getByPlaceholder('https://').first().fill('https://example.com');
	await page.getByRole('button', { name: 'Advanced options' }).click();
	await assertionsField.fill(JSON.stringify([assertion]));
	await page.getByRole('button', { name: 'Create monitor' }).click();
	await page.waitForURL(/\/dashboard/);

	await page.getByRole('link', { name: probeName }).click();
	await page.waitForURL(/\/monitors\/[0-9a-f-]+$/);
	const monitorUrl = page.url();

	await page.goto(`${monitorUrl}/edit`);
	await expect(assertionsField).toHaveValue(/JSON_EQUALS/);
	expect(JSON.parse(await assertionsField.inputValue())).toEqual([assertion]);

	const updated = { ...assertion, expected: 'up' };
	await assertionsField.fill(JSON.stringify([updated]));
	const updateRequest = page.waitForRequest(/\/probes\/[0-9a-f-]+\/update$/);
	await page.getByRole('button', { name: 'Update monitor' }).click();
	expect((await updateRequest).postDataJSON().assertions).toEqual([updated]);
	await page.waitForURL(monitorUrl);
});

test('leaving a monitor form with unsaved changes asks for confirmation', async ({ page }) => {
	await completeSetupIfNeeded(page);
	await login(page);

	await page.getByRole('link', { name: 'New monitor' }).click();
	await page.waitForURL(/\/monitors\/new/);

	// Untouched form: leaving is not blocked.
	await page.getByRole('link', { name: 'Cancel' }).click();
	await page.waitForURL(/\/dashboard/);

	await page.getByRole('link', { name: 'New monitor' }).click();
	await page.waitForURL(/\/monitors\/new/);
	await page.getByLabel('Monitor name').fill(`E2E unsaved ${Date.now()}`);

	const dialog = page.getByRole('dialog', { name: 'Leave without saving?' });

	await page.getByRole('link', { name: 'Cancel' }).click();
	await expect(dialog).toBeVisible();
	await dialog.getByRole('button', { name: 'Keep editing' }).click();
	await expect(dialog).toBeHidden();
	await expect(page).toHaveURL(/\/monitors\/new/);

	await page.getByRole('link', { name: 'Cancel' }).click();
	await dialog.getByRole('button', { name: 'Leave without saving' }).click();
	await page.waitForURL(/\/dashboard/);
});

test('the guided tour can be replayed from the profile menu', async ({ page }) => {
	await completeSetupIfNeeded(page);
	await login(page);

	await page.getByRole('button', { name: ADMIN.email }).click();
	await page.getByRole('menuitem', { name: 'User guide' }).click();

	const tour = page.getByRole('dialog', { name: 'Welcome to Uptime Kotlin' });
	await expect(tour).toBeVisible();
	await expect(tour.getByText('Step 1 of 11')).toBeVisible();

	await tour.getByRole('button', { name: "Let's go" }).click();
	await expect(page.getByRole('dialog', { name: 'Create a monitor' })).toBeVisible();

	await page.keyboard.press('ArrowRight');
	await expect(page.getByRole('dialog', { name: 'Dashboard' })).toBeVisible();

	await page.keyboard.press('Escape');
	await expect(page.getByRole('dialog', { name: 'Dashboard' })).toBeHidden();

	// Passée une fois, la visite ne revient pas d'elle-même au rechargement.
	await page.reload();
	await expect(page.getByText(/^Step \d+ of 11$/)).toHaveCount(0);
});
