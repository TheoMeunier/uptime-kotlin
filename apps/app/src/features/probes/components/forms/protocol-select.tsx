import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Check, ChevronDown } from 'lucide-react';
import { Button } from '@/components/atoms/button.tsx';
import {
	Command,
	CommandEmpty,
	CommandGroup,
	CommandInput,
	CommandItem,
	CommandList,
} from '@/components/atoms/command.tsx';
import { Popover, PopoverContent, PopoverTrigger } from '@/components/atoms/popover.tsx';
import type ProbeProtocol from '@/features/probes/enums/probe-enum.ts';
import { PROTOCOL_GROUPS, PROTOCOL_LABELS } from '@/features/probes/enums/probe-enum.ts';
import { createSearchMatcher } from '@/lib/search.ts';
import { cn } from '@/lib/utils.ts';

interface ProtocolSelectProps {
	id: string;
	value?: ProbeProtocol;
	/** Only called when the protocol really changes: the form then resets the fields that depend on it. */
	onChange: (protocol: ProbeProtocol) => void;
}

/** Plain word search on the protocol and its group, instead of the default fuzzy match. */
function matchesSearch(_value: string, search: string, keywords: string[] = []): number {
	return createSearchMatcher(search)(...keywords) ? 1 : 0;
}

export default function ProtocolSelect({ id, value, onChange }: ProtocolSelectProps) {
	const { t } = useTranslation();
	const [open, setOpen] = useState(false);

	const select = (protocol: ProbeProtocol) => {
		setOpen(false);
		if (protocol !== value) onChange(protocol);
	};

	return (
		<Popover open={open} onOpenChange={setOpen}>
			<PopoverTrigger asChild>
				<Button
					id={id}
					type="button"
					variant="outline"
					role="combobox"
					aria-expanded={open}
					className="w-full cursor-pointer justify-between bg-transparent px-3 font-normal"
				>
					{value ? PROTOCOL_LABELS[value] : t('select.placeholder')}
					<ChevronDown className="opacity-50" />
				</Button>
			</PopoverTrigger>

			<PopoverContent align="start" className="w-(--radix-popover-trigger-width) p-0">
				<Command defaultValue={value} filter={matchesSearch}>
					<CommandInput placeholder={t('monitors.placeholder.search_protocol')} />
					<CommandList className="max-h-[min(31rem,calc(var(--radix-popover-content-available-height)-3rem))] p-1">
						<CommandEmpty>{t('select.empty')}</CommandEmpty>
						{PROTOCOL_GROUPS.map((group) => (
							<CommandGroup
								key={group.labelKey}
								heading={t(group.labelKey)}
								className="[&_[cmdk-group-items]]:grid [&_[cmdk-group-items]]:grid-cols-2 [&_[cmdk-group-items]]:gap-0.5 sm:[&_[cmdk-group-items]]:grid-cols-3"
							>
								{group.protocols.map((protocol) => (
									<CommandItem
										key={protocol}
										value={protocol}
										keywords={[PROTOCOL_LABELS[protocol], t(group.labelKey)]}
										onSelect={() => select(protocol)}
										className={cn(
											'cursor-pointer',
											protocol === value &&
												'bg-primary/8 text-primary data-[selected=true]:bg-primary/15 data-[selected=true]:text-primary dark:bg-status-up/10 dark:text-status-up dark:data-[selected=true]:bg-status-up/20 dark:data-[selected=true]:text-status-up font-medium'
										)}
									>
										<span className="min-w-0">{PROTOCOL_LABELS[protocol]}</span>
										{protocol === value && <Check className="text-primary dark:text-status-up" />}
									</CommandItem>
								))}
							</CommandGroup>
						))}
					</CommandList>
				</Command>
			</PopoverContent>
		</Popover>
	);
}
