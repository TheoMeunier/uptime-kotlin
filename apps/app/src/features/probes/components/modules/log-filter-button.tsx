import { Button } from '@/components/atoms/button.tsx';
import { cn } from '@/lib/utils.ts';

interface LogFilterButtonProps {
	label: string;
	count: number;
	isActive: boolean;
	dotClassName?: string;
	onClick: () => void;
}

export default function LogFilterButton({ label, count, isActive, dotClassName, onClick }: LogFilterButtonProps) {
	return (
		<Button
			variant="ghost"
			size="sm"
			aria-pressed={isActive}
			onClick={onClick}
			className={cn(
				'cursor-pointer gap-2 px-2.5',
				isActive
					? 'bg-primary/10 text-primary hover:bg-primary/10 hover:text-primary dark:bg-status-up/10 dark:text-status-up dark:hover:bg-status-up/10 dark:hover:text-status-up'
					: 'text-muted-foreground'
			)}
		>
			{dotClassName && <span className={cn('size-2 shrink-0 rounded-full', dotClassName)} aria-hidden />}
			{label}
			<span className="tabular text-xs opacity-70">{count}</span>
		</Button>
	);
}
