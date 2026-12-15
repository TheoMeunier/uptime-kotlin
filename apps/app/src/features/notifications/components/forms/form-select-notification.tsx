import useNotifications from '@/features/notifications/hooks/useNotifications.ts';
import { Controller, type FieldValues, type Path, type UseFormReturn } from 'react-hook-form';
import { Switch } from '@/components/atoms/switch.tsx';
import { Label } from '@/components/atoms/label';
import { Badge } from '@/components/atoms/badge.tsx';
import { useTranslation } from 'react-i18next';
import { Skeleton } from '@/components/atoms/skeleton.tsx';

interface FormSelectNotificationProps<TFieldValues extends FieldValues> {
	form: UseFormReturn<TFieldValues>;
	name: Path<TFieldValues>;
	tagIds?: string[];
}

export default function FormSelectNotification<TFieldValues extends FieldValues>({
	form,
	name = 'notifications' as Path<TFieldValues>,
	tagIds = [],
}: FormSelectNotificationProps<TFieldValues>) {
	const { t } = useTranslation();
	const { data, isLoading } = useNotifications();

	if (isLoading) return <FormSelectNotificationSkeleton />;

	return (
		<div className="space-y-4">
			{data?.map((notification) => (
				<Controller
					key={notification.id}
					control={form.control}
					name={name}
					render={({ field }) => {
						const isTagged = notification.tag_ids.some((id) => tagIds.includes(id));
						const isForced = notification.is_default || isTagged;
						const isChecked = isForced || field.value?.includes(notification.id) || false;

						return (
							<div className="flex items-center gap-4">
								<Switch
									id={notification.id}
									checked={isChecked}
									disabled={isForced}
									onCheckedChange={(checked) => {
										const currentValue = field.value || [];
										if (checked) {
											field.onChange([...currentValue, notification.id]);
										} else {
											field.onChange(currentValue.filter((id: string) => id !== notification.id));
										}
									}}
								/>
								<Label htmlFor={notification.id} className="cursor-pointer">
									{notification.name}
								</Label>
								{isTagged && (
									<Badge variant="secondary" className="font-normal">
										{t('tags.via_tag')}
									</Badge>
								)}
							</div>
						);
					}}
				/>
			))}
		</div>
	);
}

function FormSelectNotificationSkeleton() {
	return (
		<div className="space-y-4">
			{[...Array(5)].map((_, index) => (
				<div key={index} className="flex items-center gap-4">
					<Skeleton className="h-6 w-11 rounded-full" />
					<Skeleton className="h-4 w-[200px]" />
				</div>
			))}
		</div>
	);
}
