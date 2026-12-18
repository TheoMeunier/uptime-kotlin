import { useTranslation } from 'react-i18next';
import { Plus, Tags as TagsIcon } from 'lucide-react';
import { Button } from '@/components/atoms/button.tsx';
import { Card, CardContent } from '@/components/atoms/card.tsx';
import EmptyState from '@/components/molecules/empty-state.tsx';
import ErrorState from '@/components/molecules/error-state.tsx';
import TableSkeleton from '@/components/molecules/table-skeleton.tsx';
import TagDialogue from '@/features/tags/components/actions/tag-dialogue.tsx';
import ListingTags from '@/features/tags/components/listing-tags.tsx';
import useTags from '@/features/tags/hooks/useTags.ts';

export default function Tags() {
	const { t } = useTranslation();
	const { data, isLoading, isError, refetch } = useTags();

	if (isError) return <ErrorState onRetry={() => refetch()} />;

	return (
		<div className="space-y-4">
			<section className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
				<div className="min-w-0">
					<h1 className="truncate text-2xl font-semibold tracking-tight">{t('tags.title.index')}</h1>
					<p className="text-muted-foreground mt-1 text-sm">{t('tags.description.index')}</p>
				</div>

				<div className="shrink-0">
					<TagDialogue
						trigger={
							<Button>
								<Plus className="size-4" /> {t('tags.title.create')}
							</Button>
						}
					/>
				</div>
			</section>

			<Card>
				<CardContent>
					{isLoading ? (
						<TableSkeleton rows={3} />
					) : data && data.length > 0 ? (
						<ListingTags tags={data} />
					) : (
						<EmptyState icon={TagsIcon} title={t('tags.empty.title')} description={t('tags.empty.description')} />
					)}
				</CardContent>
			</Card>
		</div>
	);
}
