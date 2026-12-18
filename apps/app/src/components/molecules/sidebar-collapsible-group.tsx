import { type ReactNode, useId, useState } from 'react';
import { ChevronDown } from 'lucide-react';
import { SidebarGroup, SidebarGroupLabel } from '@/components/atoms/sidebar.tsx';
import { cn } from '@/lib/utils.ts';

interface SidebarCollapsibleGroupProps {
	label: string;
	storageKey: string;
	forceOpen?: boolean;
	children: ReactNode;
}

function readCollapsed(storageKey: string): boolean {
	try {
		return localStorage.getItem(storageKey) === 'true';
	} catch {
		return false;
	}
}

export default function SidebarCollapsibleGroup({
	label,
	storageKey,
	forceOpen = false,
	children,
}: SidebarCollapsibleGroupProps) {
	const contentId = useId();
	const [collapsed, setCollapsed] = useState(() => readCollapsed(storageKey));
	const open = forceOpen || !collapsed;

	const toggle = () => {
		setCollapsed(open);
		try {
			localStorage.setItem(storageKey, String(open));
		} catch {
			// Storage unavailable: the choice only lasts for this page.
		}
	};

	return (
		<SidebarGroup className="shrink-0 p-0">
			<SidebarGroupLabel asChild className="text-muted-foreground px-2 py-1 text-xs font-semibold">
				<button
					type="button"
					aria-expanded={open}
					aria-controls={contentId}
					onClick={toggle}
					className="hover:text-foreground w-full cursor-pointer justify-between"
				>
					{label}
					<ChevronDown className={cn('transition-transform', !open && '-rotate-90')} />
				</button>
			</SidebarGroupLabel>
			<div id={contentId} hidden={!open}>
				{children}
			</div>
		</SidebarGroup>
	);
}
