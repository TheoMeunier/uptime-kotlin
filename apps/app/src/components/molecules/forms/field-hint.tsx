import { Info } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { Popover, PopoverContent, PopoverTrigger } from '@/components/atoms/popover.tsx';

export default function FieldHint({ children }: { children: string }) {
	const { t } = useTranslation();

	return (
		<Popover>
			<PopoverTrigger asChild>
				<button
					type="button"
					aria-label={t('form.label.help')}
					className="text-muted-foreground hover:text-foreground focus-visible:ring-ring shrink-0 rounded-full focus-visible:ring-2 focus-visible:outline-none"
				>
					<Info className="size-3.5" />
				</button>
			</PopoverTrigger>
			<PopoverContent side="top" className="w-72 p-3 text-sm">
				{children}
			</PopoverContent>
		</Popover>
	);
}
