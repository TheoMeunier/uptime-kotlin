import { useEffect, useMemo, useRef, useState } from 'react';
import { Link, useLocation } from 'react-router';
import { useTranslation } from 'react-i18next';
import { Search, X } from 'lucide-react';

import {
	SidebarGroup,
	SidebarGroupLabel,
	SidebarInput,
	SidebarMenu,
	SidebarMenuItem,
} from '@/components/atoms/sidebar.tsx';
import { ScrollArea } from '@/components/atoms/scroll-area.tsx';
import { Skeleton } from '@/components/atoms/skeleton.tsx';
import type { ProbeListItem } from '@/features/probes/schemas/probe-response.schema.ts';
import ProbeStatusEnum from '@/features/probes/enums/probe-status.enum.ts';
import { getStatusTokens } from '@/lib/status.ts';
import { cn } from '@/lib/utils.ts';
import { createSearchMatcher } from '@/lib/search.ts';
import TagFilter, { ActiveTags } from '@/features/tags/components/tag-filter.tsx';
import useTags from '@/features/tags/hooks/useTags.ts';
import { hasEveryTag } from '@/features/tags/lib/targets.ts';

const FILTER_THRESHOLD = 8;
const LIST_ID = 'sidebar-monitor-list';

function attentionRank(status: ProbeStatusEnum): number {
	if (status === ProbeStatusEnum.FAILURE) return 0;
	return status === ProbeStatusEnum.WARNING || status === ProbeStatusEnum.DEGRADED ? 1 : 2;
}

function isTypingTarget(target: EventTarget | null): boolean {
	if (!(target instanceof HTMLElement)) return false;

	return target.isContentEditable || ['INPUT', 'TEXTAREA', 'SELECT'].includes(target.tagName);
}

interface SidebarMonitorsProps {
	probes: ProbeListItem[] | undefined;
	isLoading: boolean;
}

export default function SidebarMonitors({ probes, isLoading }: SidebarMonitorsProps) {
	const { t } = useTranslation();
	const [query, setQuery] = useState('');
	const [selectedTags, setSelectedTags] = useState<string[]>([]);
	const { data: tags } = useTags();
	const inputRef = useRef<HTMLInputElement>(null);
	const currentRef = useRef<HTMLAnchorElement>(null);
	const currentId = useLocation().pathname.match(/^\/monitors\/([^/]+)/)?.[1];

	const total = probes?.length ?? 0;
	const showFilter = total >= FILTER_THRESHOLD;

	const usedTags = useMemo(
		() => (tags ?? []).filter((tag) => probes?.some((probe) => probe.tag_ids.includes(tag.id))),
		[tags, probes]
	);

	const activeTags = useMemo(
		() => selectedTags.filter((id) => usedTags.some((tag) => tag.id === id)),
		[selectedTags, usedTags]
	);

	const matches = useMemo(() => createSearchMatcher(query), [query]);
	const visible = useMemo(
		() =>
			(probes ?? [])
				.filter((probe) => matches(probe.name, probe.description) && hasEveryTag(probe, activeTags))
				.sort((a, b) => attentionRank(a.status) - attentionRank(b.status)),
		[probes, matches, activeTags]
	);

	useEffect(() => {
		if (showFilter) return;
		setQuery('');
		setSelectedTags([]);
	}, [showFilter]);

	useEffect(() => {
		if (!showFilter) return;

		const onKeyDown = (event: KeyboardEvent) => {
			if (event.key !== '/' || event.metaKey || event.ctrlKey || event.altKey) return;
			if (isTypingTarget(event.target)) return;

			event.preventDefault();
			inputRef.current?.focus();
		};

		window.addEventListener('keydown', onKeyDown);
		return () => window.removeEventListener('keydown', onKeyDown);
	}, [showFilter]);

	useEffect(() => {
		currentRef.current?.scrollIntoView({ block: 'nearest' });
	}, [currentId, isLoading]);

	const isSearching = query.trim().length > 0;
	const isFiltering = isSearching || activeTags.length > 0;

	return (
		<SidebarGroup className="flex min-h-56 flex-1 flex-col p-0" data-tour="monitors">
			<SidebarGroupLabel className="text-muted-foreground flex items-center justify-between px-2 py-1 text-xs font-semibold">
				<span>{t('layout.sidebar.monitors')}</span>
				{!isLoading && total > 0 && (
					<span className="tabular font-normal" aria-live="polite">
						{isFiltering ? t('layout.sidebar.search.count', { visible: visible.length, total }) : String(total)}
					</span>
				)}
			</SidebarGroupLabel>

			{showFilter && (
				<div role="search" className="flex items-center gap-1.5 px-1 pb-2">
					<div className="relative flex-1">
						<Search className="text-muted-foreground pointer-events-none absolute top-1/2 left-2.5 size-3.5 -translate-y-1/2" />
						<SidebarInput
							ref={inputRef}
							type="text"
							value={query}
							onChange={(event) => setQuery(event.target.value)}
							onKeyDown={(event) => {
								if (event.key !== 'Escape') return;

								event.stopPropagation();
								if (query) setQuery('');
								else inputRef.current?.blur();
							}}
							placeholder={t('layout.sidebar.search.placeholder')}
							aria-label={t('layout.sidebar.search.label')}
							aria-controls={LIST_ID}
							className={isSearching ? 'h-8 pr-8 pl-8' : 'h-8 pr-1 pl-8'}
						/>
						{isSearching && (
							<button
								type="button"
								onClick={() => {
									setQuery('');
									inputRef.current?.focus();
								}}
								aria-label={t('layout.sidebar.search.clear')}
								className="text-muted-foreground hover:text-foreground absolute top-1/2 right-2.5 -translate-y-1/2 rounded-sm"
							>
								<X className="size-3.5" />
							</button>
						)}
					</div>
					{usedTags.length > 0 && <TagFilter tags={usedTags} selected={activeTags} onChange={setSelectedTags} />}
				</div>
			)}

			<ActiveTags tags={usedTags} selected={activeTags} onChange={setSelectedTags} />

			<ScrollArea type="auto" className="min-h-0 flex-1">
				<SidebarMenu id={LIST_ID} className="gap-0.5">
					{isLoading
						? Array.from({ length: 3 }).map((_, index) => (
								<SidebarMenuItem key={index} className="flex items-center gap-3 p-3">
									<Skeleton className="h-4 w-4 rounded" />
									<Skeleton className="h-4 flex-1" />
								</SidebarMenuItem>
							))
						: visible.map((monitor) => {
								const tokens = getStatusTokens(monitor.status);
								const isDown = monitor.status !== ProbeStatusEnum.SUCCESS;
								const isCurrent = monitor.id === currentId;

								return (
									<SidebarMenuItem key={monitor.id}>
										<Link
											to={`/monitors/${monitor.id}`}
											ref={isCurrent ? currentRef : undefined}
											aria-current={isCurrent ? 'page' : undefined}
											title={monitor.name}
											className={cn(
												'hover:bg-sidebar-accent group flex w-full items-center gap-3 rounded-md px-3 py-2 text-left transition',
												isCurrent && 'bg-sidebar-accent'
											)}
										>
											<span className="relative flex size-2.5 shrink-0">
												{isDown && (
													<span
														className={`absolute inline-flex h-full w-full rounded-full opacity-75 motion-safe:animate-ping ${tokens.solid}`}
													/>
												)}
												<span className={`relative inline-flex size-2.5 rounded-full ${tokens.solid}`} />
											</span>

											<span className="truncate text-sm font-medium">{monitor.name}</span>
										</Link>
									</SidebarMenuItem>
								);
							})}
				</SidebarMenu>

				{!isLoading && isFiltering && visible.length === 0 && (
					<p className="text-muted-foreground px-3 py-4 text-xs">
						{activeTags.length > 0 ? t('tags.filter.empty') : t('layout.sidebar.search.empty', { query: query.trim() })}
					</p>
				)}
			</ScrollArea>
		</SidebarGroup>
	);
}
