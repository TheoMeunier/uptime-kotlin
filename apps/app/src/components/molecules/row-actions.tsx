/** Right-aligned group of actions at the end of a table or list row. */
export default function RowActions({ children }: { children: React.ReactNode }) {
	return <div className="flex shrink-0 items-center justify-end gap-2">{children}</div>;
}
