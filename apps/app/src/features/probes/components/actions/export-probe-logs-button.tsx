import { Button } from '@/components/atoms/button.tsx';
import probeService from '@/features/probes/services/probeService.ts';
import { downloadBlob } from '@/lib/http.ts';
import { Download } from 'lucide-react';
import { useState } from 'react';
import { useTranslation } from 'react-i18next';

export default function ExportProbeLogsButton({ probeId }: { probeId: string }) {
	const { t } = useTranslation();
	const [isExporting, setIsExporting] = useState(false);

	const exportLogs = async () => {
		setIsExporting(true);
		try {
			const { blob, fileName } = await probeService.exportProbeLogs(probeId);
			downloadBlob(blob, fileName);
		} finally {
			setIsExporting(false);
		}
	};

	return (
		<Button
			variant="outline"
			size="sm"
			className="bg-card cursor-pointer shadow-none"
			disabled={isExporting}
			onClick={exportLogs}
		>
			<Download />
			{isExporting ? t('button.exporting') : t('button.actions.export_csv')}
		</Button>
	);
}
