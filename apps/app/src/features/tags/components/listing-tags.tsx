import { useTranslation } from 'react-i18next';
import { Pencil, Trash2 } from 'lucide-react';
import { Button } from '@/components/atoms/button.tsx';
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/atoms/table.tsx';
import ConfirmDialogue from '@/components/molecules/confirm-dialogue.tsx';
import TagBadge from '@/features/tags/components/tag-badge.tsx';
import TagDialogue from '@/features/tags/components/actions/tag-dialogue.tsx';
import { useDeleteTag } from '@/features/tags/hooks/useTagActions.ts';
import type { Tag } from '@/features/tags/schemas/tag.schema.ts';

export default function ListingTags({ tags }: { tags: Tag[] }) {
	const { t } = useTranslation();

	return (
		<Table>
			<TableHeader>
				<TableRow>
					<TableHead>{t('tags.table.name')}</TableHead>
					<TableHead>{t('tags.table.probes')}</TableHead>
					<TableHead>{t('tags.table.maintenances')}</TableHead>
					<TableHead>{t('tags.table.notifications')}</TableHead>
					<TableHead className="text-right">{t('tags.table.actions')}</TableHead>
				</TableRow>
			</TableHeader>

			<TableBody>
				{tags.map((tag) => (
					<TableRow key={tag.id}>
						<TableCell>
							<TagBadge tag={tag} />
						</TableCell>
						<TableCell className="tabular">{tag.probe_ids.length}</TableCell>
						<TableCell className="whitespace-normal">
							<Names names={tag.maintenances} />
						</TableCell>
						<TableCell className="whitespace-normal">
							<Names names={tag.notifications} />
						</TableCell>
						<TableCell>
							<div className="flex justify-end gap-2">
								<TagDialogue
									tag={tag}
									trigger={
										<Button variant="outline" size="icon" aria-label={t('button.actions.edit')}>
											<Pencil />
										</Button>
									}
								/>
								<DeleteTag tag={tag} />
							</div>
						</TableCell>
					</TableRow>
				))}
			</TableBody>
		</Table>
	);
}

function Names({ names }: { names: string[] }) {
	return <span className="text-muted-foreground text-sm">{names.length > 0 ? names.join(', ') : '—'}</span>;
}

function DeleteTag({ tag }: { tag: Tag }) {
	const { t } = useTranslation();
	const remove = useDeleteTag();
	const isTargeted = tag.maintenances.length > 0 || tag.notifications.length > 0;

	return (
		<ConfirmDialogue
			icon={Trash2}
			title={t('tags.title.remove')}
			description={
				isTargeted
					? t('tags.description.in_use', { names: [...tag.maintenances, ...tag.notifications].join(', ') })
					: t('tags.description.remove', { name: tag.name, count: tag.probe_ids.length })
			}
			confirmLabel={t('tags.actions.remove')}
			isPending={remove.isPending || isTargeted}
			onConfirm={() => remove.mutate(tag.id)}
			trigger={
				<Button
					variant="outline"
					size="icon"
					aria-label={t('tags.actions.remove')}
					className="text-status-down-fg hover:bg-status-down-bg hover:text-status-down-fg"
				>
					<Trash2 />
				</Button>
			}
		/>
	);
}
