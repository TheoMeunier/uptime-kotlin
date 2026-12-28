import { BellRing, type LucideIcon, Mail, MessageSquare, Siren, Webhook } from 'lucide-react';
import NotificationTypeEnum from '@/features/notifications/enums/notification-type-enum.ts';

export const NOTIFICATION_TYPE_ICONS: Record<NotificationTypeEnum, LucideIcon> = {
	[NotificationTypeEnum.DISCORD]: MessageSquare,
	[NotificationTypeEnum.SLACK]: MessageSquare,
	[NotificationTypeEnum.TEAMS]: MessageSquare,
	[NotificationTypeEnum.TELEGRAM]: MessageSquare,
	[NotificationTypeEnum.MATTERMOST]: MessageSquare,
	[NotificationTypeEnum.MATRIX]: MessageSquare,
	[NotificationTypeEnum.WEB_PUSH]: BellRing,
	[NotificationTypeEnum.NTFY]: BellRing,
	[NotificationTypeEnum.GOTIFY]: BellRing,
	[NotificationTypeEnum.PUSHOVER]: BellRing,
	[NotificationTypeEnum.MAIL]: Mail,
	[NotificationTypeEnum.PAGERDUTY]: Siren,
	[NotificationTypeEnum.WEBHOOK]: Webhook,
};
