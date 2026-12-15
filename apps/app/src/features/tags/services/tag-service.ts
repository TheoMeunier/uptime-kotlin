import api from '@/api/kyClient.ts';
import { registerErrorMessage } from '@/api/api-error.ts';
import i18n from '@/lang/i18n.ts';
import { CreatedTagSchema, type SaveTag, type Tag, TagListSchema } from '@/features/tags/schemas/tag.schema.ts';

registerErrorMessage('TAG_NAME_ALREADY_USED', () => i18n.t('tags.errors.name_already_used'));
registerErrorMessage('TAG_IN_USE', () => i18n.t('tags.errors.in_use'));

const tagService = {
	async getTags(): Promise<Tag[]> {
		return TagListSchema.parse(await api.get('tags').json());
	},

	async storeTag(data: SaveTag): Promise<string> {
		const response = await api.post('tags/new', { body: JSON.stringify(data) }).json();
		return CreatedTagSchema.parse(response).id;
	},

	async updateTag(tagId: string, data: SaveTag): Promise<string> {
		const response = await api.post(`tags/${tagId}/update`, { body: JSON.stringify(data) }).json();
		return CreatedTagSchema.parse(response).id;
	},

	async deleteTag(tagId: string) {
		await api.post(`tags/${tagId}/remove`);
	},
};

export default tagService;
