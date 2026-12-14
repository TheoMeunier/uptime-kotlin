import { type FormEvent, useState, useSyncExternalStore } from 'react';
import { useTranslation } from 'react-i18next';
import { useMutation } from '@tanstack/react-query';
import { Button } from '@/components/atoms/button.tsx';
import {
	Dialog,
	DialogContent,
	DialogDescription,
	DialogFooter,
	DialogHeader,
	DialogTitle,
} from '@/components/atoms/dialog.tsx';
import { Field, FieldGroup, FieldLabel } from '@/components/atoms/field.tsx';
import { Input } from '@/components/atoms/input.tsx';
import passwordConfirmationService from '@/features/auth/services/passwordConfirmationService.ts';
import {
	isPasswordConfirmationPending,
	settlePasswordConfirmation,
	subscribeToPasswordConfirmation,
} from '@/features/auth/lib/password-confirmation.ts';
import '@/features/two-factor/lib/two-factor-errors.ts';

export default function PasswordConfirmationDialogue() {
	const { t } = useTranslation();
	const open = useSyncExternalStore(subscribeToPasswordConfirmation, isPasswordConfirmationPending);
	const [password, setPassword] = useState('');

	const mutation = useMutation({
		mutationFn: (value: string) => passwordConfirmationService.confirm(value),
		onSuccess: () => {
			setPassword('');
			settlePasswordConfirmation(true);
		},
	});

	const cancel = () => {
		if (mutation.isPending) return;
		setPassword('');
		settlePasswordConfirmation(false);
	};

	const submit = (event: FormEvent) => {
		event.preventDefault();
		if (password !== '' && !mutation.isPending) mutation.mutate(password);
	};

	return (
		<Dialog open={open} onOpenChange={(next) => !next && cancel()}>
			<DialogContent className="sm:max-w-md">
				<DialogHeader>
					<DialogTitle>{t('password_confirmation.title')}</DialogTitle>
					<DialogDescription>{t('password_confirmation.description')}</DialogDescription>
				</DialogHeader>
				<form onSubmit={submit}>
					<FieldGroup className="my-4">
						<Field>
							<FieldLabel htmlFor="password_confirmation">{t('profile.label.current_password')}</FieldLabel>
							<Input
								id="password_confirmation"
								type="password"
								autoComplete="current-password"
								autoFocus
								value={password}
								onChange={(event) => setPassword(event.target.value)}
								required
							/>
						</Field>
					</FieldGroup>
					<DialogFooter className="grid grid-cols-2 gap-2">
						<Button type="button" variant="outline" disabled={mutation.isPending} onClick={cancel}>
							{t('button.cancel')}
						</Button>
						<Button type="submit" disabled={mutation.isPending || password === ''}>
							{t(mutation.isPending ? 'password_confirmation.confirming' : 'password_confirmation.confirm')}
						</Button>
					</DialogFooter>
				</form>
			</DialogContent>
		</Dialog>
	);
}
