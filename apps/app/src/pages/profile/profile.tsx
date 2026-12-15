import { Navigate, useSearchParams } from 'react-router';
import { Lock, ShieldCheck, SlidersHorizontal, User } from 'lucide-react';
import UpdateProfileForm from '@/features/profile/components/forms/update-profile-form.tsx';
import UpdatePasswordProfileForm from '@/features/profile/components/forms/update-password-profile-form.tsx';
import PreferencesForm from '@/features/profile/components/forms/preferences-form.tsx';
import TwoFactorSettings from '@/features/two-factor/components/two-factor-settings.tsx';
import SectionsLayout, { type Section } from '@/components/molecules/sections-layout.tsx';

const SECTIONS: Section[] = [
	{ id: 'account', labelKey: 'profile.tabs.account', icon: User },
	{ id: 'password', labelKey: 'profile.tabs.password', icon: Lock },
	{ id: 'two-factor', labelKey: 'two_factor.tab', icon: ShieldCheck },
	{ id: 'preferences', labelKey: 'profile.tabs.preferences', icon: SlidersHorizontal },
];

const MOVED_SECTIONS: Record<string, string> = {
	notifications: '/notifications',
	retention: '/admin?tab=retention',
	backup: '/admin?tab=backup',
	users: '/admin?tab=users',
};

export default function Profile() {
	const [searchParams] = useSearchParams();
	const movedTo = MOVED_SECTIONS[searchParams.get('tab') ?? ''];

	if (movedTo) return <Navigate replace to={movedTo} />;

	return (
		<SectionsLayout
			sections={SECTIONS}
			renderSection={(id) => (
				<>
					{id === 'account' && <UpdateProfileForm />}
					{id === 'password' && <UpdatePasswordProfileForm />}
					{id === 'two-factor' && <TwoFactorSettings />}
					{id === 'preferences' && <PreferencesForm />}
				</>
			)}
		/>
	);
}
