import { useTheme } from 'next-themes';
import { useTranslation } from 'react-i18next';
import { Languages, Monitor, Moon, Sun } from 'lucide-react';
import type { ComponentType } from 'react';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/atoms/card.tsx';
import { Field, FieldDescription, FieldGroup, FieldLabel, FieldTitle } from '@/components/atoms/field.tsx';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/atoms/select.tsx';
import { ToggleGroup, ToggleGroupItem } from '@/components/atoms/toggle-group.tsx';
import { SUPPORTED_LANGUAGES } from '@/lang/i18n.ts';

const THEMES: { value: string; icon: ComponentType<{ className?: string }> }[] = [
	{ value: 'system', icon: Monitor },
	{ value: 'light', icon: Sun },
	{ value: 'dark', icon: Moon },
];

export default function PreferencesForm() {
	const { t, i18n } = useTranslation();
	const { theme, setTheme } = useTheme();
	const language = i18n.resolvedLanguage ?? 'en';

	return (
		<Card>
			<CardHeader>
				<CardTitle>{t('profile.title.preferences')}</CardTitle>
				<CardDescription>{t('profile.description.preferences')}</CardDescription>
			</CardHeader>

			<CardContent>
				<FieldGroup>
					<Field>
						<FieldLabel htmlFor="language">{t('profile.label.language')}</FieldLabel>

						<Select value={language} onValueChange={(value) => void i18n.changeLanguage(value)}>
							<SelectTrigger id="language" className="w-full">
								<span className="flex min-w-0 items-center gap-2.5">
									<Languages className="text-muted-foreground size-4" />
									<SelectValue>{t(`layout.language.${language}`)}</SelectValue>
								</span>
							</SelectTrigger>

							<SelectContent>
								{SUPPORTED_LANGUAGES.map((code) => (
									<SelectItem key={code} value={code}>
										<span className="text-muted-foreground w-6 shrink-0 font-mono text-[11px] tracking-wider uppercase">
											{code}
										</span>
										{t(`layout.language.${code}`)}
									</SelectItem>
								))}
							</SelectContent>
						</Select>

						<FieldDescription>{t('profile.description.language')}</FieldDescription>
					</Field>

					<Field>
						<FieldTitle id="theme-label">{t('profile.label.theme')}</FieldTitle>

						<ToggleGroup
							type="single"
							spacing={3}
							value={theme ?? 'system'}
							onValueChange={(value) => value && setTheme(value)}
							aria-labelledby="theme-label"
							className="grid w-full grid-cols-3 gap-2 sm:gap-3"
						>
							{THEMES.map(({ value, icon: Icon }) => (
								<ToggleGroupItem
									key={value}
									value={value}
									className="group border-border text-muted-foreground hover:bg-muted/40 hover:text-foreground data-[state=on]:border-primary data-[state=on]:bg-primary/5 data-[state=on]:text-foreground dark:data-[state=on]:border-status-up h-auto w-full cursor-pointer flex-col gap-1.5 rounded-lg border px-1 py-2.5 sm:h-11 sm:flex-row sm:gap-2 sm:py-0"
								>
									<Icon className="group-data-[state=on]:text-primary dark:group-data-[state=on]:text-status-up size-4" />
									<span className="truncate text-xs sm:text-sm">{t(`layout.theme.${value}`)}</span>
								</ToggleGroupItem>
							))}
						</ToggleGroup>

						<FieldDescription>{t('profile.description.theme')}</FieldDescription>
					</Field>
				</FieldGroup>
			</CardContent>
		</Card>
	);
}
