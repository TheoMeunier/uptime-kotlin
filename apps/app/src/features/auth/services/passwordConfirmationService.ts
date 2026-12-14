import api from '@/api/kyClient.ts';

const passwordConfirmationService = {
	async confirm(password: string) {
		await api.post('auth/confirm-password', { json: { password } });
	},
};

export default passwordConfirmationService;
