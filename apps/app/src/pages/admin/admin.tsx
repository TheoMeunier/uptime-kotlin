import { Navigate } from 'react-router';
import LogRetentionForm from '@/features/settings/components/forms/log-retention-form.tsx';
import BackupSettings from '@/features/backup/components/backup-settings.tsx';
import ListingUsers from '@/features/users/components/listing/listing-users.tsx';
import SectionsLayout from '@/components/molecules/sections-layout.tsx';
import { usePermissions } from '@/features/auth/lib/role.ts';
import { allowedAdminSections } from '@/features/admin/lib/admin-sections.ts';

export default function Admin() {
	const { can } = usePermissions();
	const sections = allowedAdminSections(can);

	if (sections.length === 0) return <Navigate replace to="/dashboard" />;

	return (
		<SectionsLayout
			sections={sections}
			renderSection={(id) => (
				<>
					{id === 'users' && <ListingUsers />}
					{id === 'retention' && <LogRetentionForm />}
					{id === 'backup' && <BackupSettings />}
				</>
			)}
		/>
	);
}
