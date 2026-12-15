import type { ReactNode } from 'react';
import { useSearchParams } from 'react-router';
import { useTranslation } from 'react-i18next';
import type { LucideIcon } from 'lucide-react';
import { cn } from '@/lib/utils';
import type { Permission } from '@/features/auth/lib/permissions.ts';

export type Section = {
	id: string;
	labelKey: string;
	icon: LucideIcon;
	permission?: Permission;
};

interface SectionsLayoutProps {
	sections: Section[];
	renderSection: (id: string) => ReactNode;
}

export default function SectionsLayout({ sections, renderSection }: SectionsLayoutProps) {
	const { t } = useTranslation();
	const [searchParams, setSearchParams] = useSearchParams();
	const requested = searchParams.get('tab');
	const active = sections.find((section) => section.id === requested)?.id ?? sections[0]?.id;

	return (
		<div className="flex flex-col gap-8 md:flex-row md:gap-10">
			<aside className="md:w-52 md:shrink-0">
				<nav className="-mx-1 flex gap-1 overflow-x-auto px-1 pb-1 md:mx-0 md:flex-col md:overflow-visible md:px-0 md:pb-0">
					{sections.map(({ id, labelKey, icon: Icon }) => {
						const isActive = active === id;

						return (
							<button
								key={id}
								type="button"
								aria-current={isActive ? 'page' : undefined}
								onClick={() => setSearchParams({ tab: id }, { replace: true })}
								className={cn(
									'flex shrink-0 items-center gap-2.5 rounded-md px-3 py-2 text-sm transition-colors',
									'focus-visible:ring-ring focus-visible:ring-2 focus-visible:outline-none',
									'text-left md:w-full md:justify-start',
									isActive
										? 'bg-muted text-foreground font-medium'
										: 'text-muted-foreground hover:bg-muted/60 hover:text-foreground'
								)}
							>
								<Icon className="size-4 shrink-0" />
								{t(labelKey)}
							</button>
						);
					})}
				</nav>
			</aside>

			<div className="min-w-0 flex-1">{active && renderSection(active)}</div>
		</div>
	);
}
