import type { LucideIcon } from 'lucide-react';
import { Link } from 'react-router';
import { Button } from '@/components/atoms/button.tsx';
import { cn } from '@/lib/utils.ts';

interface RowActionButtonProps extends Omit<
	React.ComponentProps<typeof Button>,
	'children' | 'size' | 'variant' | 'asChild'
> {
	icon: LucideIcon;
	label: string;
	destructive?: boolean;
	to?: string;
}

/** The only icon button used in table and list rows: same size, same style, always labelled. */
export default function RowActionButton({
	icon: Icon,
	label,
	destructive = false,
	to,
	className,
	...props
}: RowActionButtonProps) {
	return (
		<Button
			variant="ghost"
			size="icon-sm"
			aria-label={label}
			title={label}
			asChild={to !== undefined}
			className={cn(
				'text-muted-foreground cursor-pointer',
				destructive && 'hover:bg-status-down-bg hover:text-status-down-fg dark:hover:bg-status-down-bg',
				className
			)}
			{...props}
		>
			{to !== undefined ? (
				<Link to={to}>
					<Icon />
				</Link>
			) : (
				<Icon />
			)}
		</Button>
	);
}
