import { z } from 'zod';

export const TAG_COLORS = ['GRAY', 'RED', 'ORANGE', 'YELLOW', 'GREEN', 'TEAL', 'BLUE', 'PURPLE', 'PINK'] as const;

export type TagColor = (typeof TAG_COLORS)[number];

const TagSchema = z.object({
	id: z.uuid(),
	name: z.string(),
	color: z.enum(TAG_COLORS),
	probe_ids: z.array(z.uuid()),
	maintenances: z.array(z.string()),
	notifications: z.array(z.string()),
});

export type Tag = z.infer<typeof TagSchema>;

export const TagListSchema = z.array(TagSchema);

export const CreatedTagSchema = z.object({ id: z.uuid() });

export interface SaveTag {
	name: string;
	color: TagColor;
	probe_ids: string[];
}
