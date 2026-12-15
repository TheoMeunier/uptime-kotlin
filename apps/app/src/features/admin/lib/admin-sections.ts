import { ArchiveRestore, Database, Users } from 'lucide-react';
import type { Section } from '@/components/molecules/sections-layout.tsx';
import type { Permission } from '@/features/auth/lib/permissions.ts';

export const ADMIN_SECTIONS: Section[] = [
	{ id: 'users', labelKey: 'users.tab', icon: Users, permission: 'users.manage' },
	{ id: 'retention', labelKey: 'retention.tab', icon: Database, permission: 'retention.manage' },
	{ id: 'backup', labelKey: 'backup.tab', icon: ArchiveRestore, permission: 'backup.manage' },
];

export function allowedAdminSections(can: (permission: Permission) => boolean): Section[] {
	return ADMIN_SECTIONS.filter((section) => !section.permission || can(section.permission));
}
