import { type ReactNode, useEffect, useId, useState } from 'react';
import { ChevronDown, type LucideIcon } from 'lucide-react';
import { Card, CardContent } from '@/components/atoms/card.tsx';
import { cn } from '@/lib/utils.ts';

interface CollapsibleSectionProps {
	title: string;
	description: string;
	icon: LucideIcon;
	defaultOpen?: boolean;
	hasError?: boolean;
	children: ReactNode;
}

export default function CollapsibleSection({
	title,
	description,
	icon: Icon,
	defaultOpen = false,
	hasError = false,
	children,
}: CollapsibleSectionProps) {
	const contentId = useId();
	const [isExpanded, setIsExpanded] = useState(defaultOpen);
	const open = isExpanded || hasError;

	useEffect(() => {
		if (hasError) setIsExpanded(true);
	}, [hasError]);

	return (
		<Card className="gap-0 py-0" onInvalidCapture={() => setIsExpanded(true)}>
			<h2>
				<button
					type="button"
					aria-expanded={open}
					aria-controls={contentId}
					onClick={() => setIsExpanded(!open)}
					className="focus-visible:ring-ring/50 flex w-full cursor-pointer items-center gap-3 rounded-lg px-6 py-5 text-left focus-visible:ring-[3px] focus-visible:outline-none"
				>
					<Icon className="text-muted-foreground size-4 shrink-0" />
					<span className="flex min-w-0 flex-1 flex-col gap-1">
						<span className="text-base leading-none font-semibold">{title}</span>
						<span className="text-muted-foreground text-sm">{description}</span>
					</span>
					<ChevronDown
						className={cn('text-muted-foreground size-5 shrink-0 transition-transform', open && 'rotate-180')}
					/>
				</button>
			</h2>

			<CardContent id={contentId} hidden={!open} className="border-t py-6">
				{children}
			</CardContent>
		</Card>
	);
}
