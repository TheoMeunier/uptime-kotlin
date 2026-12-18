import { Skeleton } from '@/components/atoms/skeleton.tsx';

export default function TableSkeleton({ rows = 4 }: { rows?: number }) {
	return (
		<div className="divide-border divide-y">
			{Array.from({ length: rows }).map((_, index) => (
				<div key={index} className="flex items-center gap-4 px-3 py-2.5">
					<Skeleton className="h-4 flex-1" />
					<Skeleton className="h-4 w-32" />
					<Skeleton className="h-4 w-20" />
					<Skeleton className="h-8 w-18" />
				</div>
			))}
		</div>
	);
}
