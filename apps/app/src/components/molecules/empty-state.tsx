import type { LucideIcon } from 'lucide-react';

interface EmptyStateProps {
	icon: LucideIcon;
	title: string;
	description: string;
}

export default function EmptyState({ icon: Icon, title, description }: EmptyStateProps) {
	return (
		<div className="flex flex-col items-center py-10 text-center">
			<span className="bg-muted text-muted-foreground mb-3 flex size-11 items-center justify-center rounded-full">
				<Icon className="size-5" />
			</span>
			<h3 className="text-sm font-medium">{title}</h3>
			<p className="text-muted-foreground mt-1 max-w-md text-sm">{description}</p>
		</div>
	);
}
