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
		<div className="flex flex-col gap-8 md:flex-row md:gap-8">
			<aside className="md:w-60 md:shrink-0">
				<nav className="flex overflow-x-auto border-b md:flex-col md:overflow-visible md:border-b-0 md:border-l">
					{sections.map(({ id, labelKey, icon: Icon }) => {
						const isActive = active === id;

						return (
							<button
								key={id}
								type="button"
								aria-current={isActive ? 'page' : undefined}
								onClick={() => setSearchParams({ tab: id }, { replace: true })}
								className={cn(
									'flex shrink-0 cursor-pointer items-center gap-2.5 border-b-2 px-3 py-2.5 text-sm font-medium whitespace-nowrap transition-colors',
									'focus-visible:ring-ring focus-visible:ring-2 focus-visible:outline-none focus-visible:ring-inset',
									'text-left md:-ml-px md:rounded-r-md md:border-b-0 md:border-l-2 md:px-4',
									isActive
										? 'border-primary text-foreground dark:border-status-up md:bg-primary/8 dark:md:bg-status-up/10'
										: 'text-muted-foreground hover:text-foreground md:hover:bg-foreground/5 border-transparent'
								)}
							>
								<Icon className={cn('size-4 shrink-0', isActive && 'text-primary dark:text-status-up')} />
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
