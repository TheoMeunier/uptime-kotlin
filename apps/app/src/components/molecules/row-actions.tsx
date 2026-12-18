export default function RowActions({ children }: { children: React.ReactNode }) {
	return (
		<div
			data-slot="row-actions"
			className="flex shrink-0 items-center has-[>[data-size=icon-sm]:last-child]:-mr-2 justify-end gap-0.5"
		>
			{children}
		</div>
	);
}
