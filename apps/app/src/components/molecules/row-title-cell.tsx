import type { LucideIcon } from 'lucide-react';
import { TableCell } from '@/components/atoms/table.tsx';
import { cn } from '@/lib/utils.ts';

interface RowTitleCellProps {
	icon: LucideIcon;
	title: string;
	hint?: string;
	iconClassName?: string;
	className?: string;
	/** Badges or small icons shown right after the name. */
	children?: React.ReactNode;
}

/** First cell of a table row: an icon that tells the kind or state at a glance, then the name. */
export default function RowTitleCell({
	icon: Icon,
	title,
	hint,
	iconClassName,
	className,
	children,
}: RowTitleCellProps) {
	return (
		<TableCell className={cn('w-1/4 max-w-0 min-w-28 font-medium', className)} title={hint ?? title}>
			<div className="flex items-center gap-3">
				<span
					className={cn(
						'bg-muted text-muted-foreground flex size-8 shrink-0 items-center justify-center rounded-md md:hidden min-[1400px]:flex',
						iconClassName
					)}
				>
					<Icon className="size-4" aria-hidden />
				</span>
				<div className="flex min-w-0 items-center gap-2">
					<span className="truncate">{title}</span>
					{children}
				</div>
			</div>
		</TableCell>
	);
}
