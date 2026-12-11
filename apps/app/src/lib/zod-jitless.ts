import { z } from 'zod';

// Zod 4 probes `new Function` on first parse to compile faster validators. The probe is caught, but
// under our Content-Security-Policy (no 'unsafe-eval') the browser still reports a violation.
// Validation works the same without the JIT; z.config merges, so the locale set by i18n keeps this.
z.config({ jitless: true });
