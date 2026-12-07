import { type SubmitHandler, useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { invalidateCurrentUser } from '@/features/auth/hooks/useCurrentUser.ts';
import { invalidateUsers } from '@/features/users/hooks/useUsers.ts';
import profileService from '@/features/profile/services/profileService.tsx';
import { toast } from 'sonner';
import authService from '@/features/auth/services/authServices.ts';
import authServices from '@/features/auth/services/authServices.ts';
import { useTranslation } from 'react-i18next';

const storeUpdateProfileSchema = z.object({
	name: z.string().min(3),
	email: z.email(),
});

export type StoreUpdateProfileSchemaType = z.infer<typeof storeUpdateProfileSchema>;

export default function useUpdateProfile() {
	const { t } = useTranslation();
	const queryClient = useQueryClient();
	const user = authService.getUser();

	const form = useForm<StoreUpdateProfileSchemaType>({
		resolver: zodResolver(storeUpdateProfileSchema),
		defaultValues: {
			name: user.username,
			email: user.email,
		},
	});

	const mutation = useMutation({
		mutationFn: async (data: StoreUpdateProfileSchemaType) => {
			return profileService.updateProfile(data);
		},
		onSuccess: (_, data) => {
			authServices.saveUser(data.email, data.name);
			void invalidateCurrentUser(queryClient);
			void invalidateUsers(queryClient);
			toast.success(t('profile.alerts.update_profile'));
		},
	});

	const onSubmit: SubmitHandler<StoreUpdateProfileSchemaType> = async (data: StoreUpdateProfileSchemaType) => {
		mutation.mutate(data);
	};

	return {
		form,
		onSubmit,
		isLoading: mutation.isPending,
		errors: form.formState.errors,
	};
}
