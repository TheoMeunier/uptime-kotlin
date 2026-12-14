import { registerErrorMessage } from '@/api/api-error.ts';
import i18n from '@/lang/i18n.ts';

export const PASSWORD_CONFIRMATION_REQUIRED = 'PASSWORD_CONFIRMATION_REQUIRED';

export const PASSWORD_CONFIRMED_HEADER = 'X-Password-Confirmed';

registerErrorMessage(PASSWORD_CONFIRMATION_REQUIRED, () => i18n.t('password_confirmation.required'));

export class PasswordConfirmationCancelledError extends Error {
	constructor() {
		super('Password confirmation cancelled.');
		this.name = 'PasswordConfirmationCancelledError';
	}
}

type Pending = { promise: Promise<boolean>; resolve: (confirmed: boolean) => void };

let pending: Pending | null = null;
const listeners = new Set<() => void>();

function notify() {
	listeners.forEach((listener) => listener());
}

export function requestPasswordConfirmation(): Promise<boolean> {
	if (!pending) {
		let resolve!: (confirmed: boolean) => void;
		const promise = new Promise<boolean>((done) => {
			resolve = done;
		});
		pending = { promise, resolve };
		notify();
	}

	return pending.promise;
}

export function settlePasswordConfirmation(confirmed: boolean) {
	const current = pending;
	pending = null;
	notify();
	current?.resolve(confirmed);
}

export function subscribeToPasswordConfirmation(listener: () => void) {
	listeners.add(listener);
	return () => {
		listeners.delete(listener);
	};
}

export function isPasswordConfirmationPending() {
	return pending !== null;
}
