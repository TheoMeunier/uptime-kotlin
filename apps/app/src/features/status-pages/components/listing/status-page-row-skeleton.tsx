import { Skeleton } from '@/components/atoms/skeleton.tsx';
import { TableCell, TableRow } from '@/components/atoms/table.tsx';

const COLUMN_COUNT = 5;

export default function StatusPageRowSkeleton() {
	return (
		<TableRow className="h-13">
			{Array.from({ length: COLUMN_COUNT }).map((_, index) => (
				<TableCell key={index}>
					<Skeleton className="h-4 w-full max-w-32" />
				</TableCell>
			))}
		</TableRow>
	);
}
