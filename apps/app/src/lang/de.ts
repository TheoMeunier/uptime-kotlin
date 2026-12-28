import type en from '@/lang/en.ts';

// Typisiert auf `en`: ein fehlender oder überzähliger Schlüssel ist ein Compile-Fehler.
const de: typeof en = {
	clipboard: {
		copy: 'Kopieren',
		copied: 'Kopiert',
		failed: 'Kopieren in die Zwischenablage fehlgeschlagen',
	},
	datetime_picker: {
		pick_date: 'Datum wählen',
		time: 'Uhrzeit',
		hours: 'Stunden',
		minutes: 'Minuten',
		period: 'Vormittag oder Nachmittag',
	},
	errors: {
		chunk: {
			title: 'Eine neue Version ist verfügbar',
			reloading: 'Uptime Kotlin wurde aktualisiert, seit dieser Tab geöffnet wurde. Seite wird neu geladen…',
			stalled: 'Die neue Version konnte nicht geladen werden. Prüfen Sie Ihre Verbindung und laden Sie die Seite neu.',
		},
		crash: {
			title: 'Etwas ist schiefgelaufen',
			description:
				'Auf dieser Seite ist ein unerwarteter Fehler aufgetreten. Neu laden hilft meistens; andernfalls kehren Sie zum Dashboard zurück.',
			details: 'Technische Details',
		},
		actions: {
			reload: 'Neu laden',
			dashboard: 'Zurück zum Dashboard',
			report: 'Fehler melden',
			status: 'Globaler Status',
		},
		not_found: {
			title: 'Seite nicht gefunden',
			description: 'Diese Adresse entspricht keiner Seite. Prüfen Sie den Link oder kehren Sie zum Dashboard zurück.',
		},
		load: {
			title: 'Diese Daten konnten nicht geladen werden',
			description:
				'Die API hat nicht geantwortet. Sie startet möglicherweise neu oder ist vom Browser aus nicht erreichbar.',
		},
	},

	unsaved_changes: {
		title: 'Ohne Speichern verlassen?',
		description:
			'Ihre Änderungen an diesem Formular wurden nicht gespeichert. Sie gehen verloren, wenn Sie diese Seite verlassen.',
		stay: 'Weiter bearbeiten',
		leave: 'Ohne Speichern verlassen',
	},

	app: {
		loading: 'Uptime Kotlin wird geladen',
		loading_short: 'Wird geladen…',
	},

	status: {
		healthy: 'In Betrieb',
		degraded: 'Beeinträchtigt',
		retrying: 'Erneuter Versuch',
		unhealthy: 'Ausgefallen',
		paused: 'Pausiert',
	},

	form: {
		label: {
			help: 'Hilfe',
			full_name: 'Vollständiger Name',
			email: 'E-Mail-Adresse',
			password: 'Passwort',
			confirmation_password: 'Passwort bestätigen',
			starttls: 'StartTLS',
			webhook_url: 'Webhook-URL',
			name: 'Name {{ entity }}',
			description: 'Beschreibung',
			hostname: 'Hostname',
			port: 'Port',
			username: 'Benutzername',
			address_from: 'Absender',
			address_to: 'Empfänger',
			section_smtp_server: 'SMTP-Server',
			section_authentication: 'Authentifizierung',
			section_addresses: 'Absender und Empfänger',
			see_documentation: 'Zur Dokumentation',
			host: 'Host',
			url: 'URL',
			enabled: 'Aktiviert',
			method: 'Methode',
			bot_name: 'Bot-Name',
			bot_token: 'Bot-Token',
			chat_id: 'Chat-ID',
			message_thread_id: 'Themen-ID (optional)',
			server_url: 'Server-URL',
			topic: 'Thema (Topic)',
			access_token: 'Zugriffstoken (optional)',
			remove_access_token: 'Zugriffstoken entfernen',
			app_token: 'Anwendungstoken',
			routing_key: 'Integrationsschlüssel',
			homeserver_url: 'Homeserver-URL',
			matrix_access_token: 'Zugriffstoken',
			room_id: 'Raum-ID',
			severity: 'Schweregrad',
			mattermost_channel: 'Kanal (optional)',
			pushover_user_key: 'Benutzer- oder Gruppenschlüssel',
			pushover_priority: 'Priorität des Alarms',
			pushover_retry_seconds: 'Wiederholen alle (Sekunden)',
			pushover_expire_seconds: 'Wiederholen für (Sekunden)',
			web_push: 'Browser-Benachrichtigungen',
			webhook_headers: 'Header (optional)',
			webhook_body: 'Body (optional)',
		},
		option: {
			pushover_normal: 'Normal',
			pushover_high: 'Hoch (ignoriert Ruhezeiten)',
			pushover_emergency: 'Notfall (wiederholt bis zur Bestätigung)',
		},
		placeholder: {
			email: 'max.mustermann@beispiel.de',
			password: '********',
			mailer_url: 'smtp.beispiel.de',
			full_name: 'Max Mustermann',
			admin_email: 'admin@uptime-kotlin.com',
			bot_name: 'Uptime Kotlin',
		},
		description: {
			smtp_security: 'Welches Protokoll wählen?',
			smtp_username: 'Leer lassen für einen Server ohne Authentifizierung, z. B. ein internes Relay.',
			bot_token:
				'Wird von @BotFather beim Erstellen des Bots ausgegeben. Beim Bearbeiten leer lassen, um das aktuelle Token zu behalten.',
			chat_id: 'Numerische ID (negativ für Gruppen und Kanäle) oder @kanalname. Der Bot muss Mitglied des Chats sein.',
			message_thread_id: 'Um in einem bestimmten Thema einer Forengruppe zu posten.',
			server_url: 'https://ntfy.sh oder die Adresse Ihres selbst gehosteten ntfy-Servers.',
			topic:
				'Buchstaben, Ziffern, - und _. Auf ntfy.sh sind Themen öffentlich: wählen Sie einen schwer zu erratenden Namen.',
			access_token:
				'Nur für ein geschütztes Thema (tk_…-Token). Beim Bearbeiten leer lassen, um das aktuelle Token zu behalten.',
			gotify_server_url:
				'Die Serveradresse, ohne /message. Hinter einem Reverse-Proxy dessen Pfad angeben (z. B. https://example.com/gotify).',
			app_token: 'Wird in Gotify unter Apps erstellt. Beim Bearbeiten leer lassen, um das aktuelle Token zu behalten.',
			homeserver_url:
				'Adresse des Homeservers, der das Bot-Konto hostet (z. B. https://matrix.org). Hinter einem Reverse Proxy dessen Pfad angeben.',
			matrix_access_token:
				'Zugriffstoken des Bot-Kontos (Einstellungen → Hilfe und Info in Element oder über die Login-API). Beim Bearbeiten leer lassen, um das aktuelle Token zu behalten.',
			room_id:
				'Interne Raum-ID (!…:server, in Element unter Einstellungen → Erweitert), kein Alias. Der Bot muss dem Raum beigetreten sein. Ende-zu-Ende-verschlüsselte Räume werden nicht unterstützt: verwenden Sie einen unverschlüsselten Raum.',
			routing_key:
				'Events-API-v2-Integrationsschlüssel eines PagerDuty-Dienstes (Reiter Integrations). Beim Bearbeiten leer lassen, um den aktuellen Schlüssel zu behalten.',
			severity:
				'Schweregrad des Alarms, der beim Ausfall eines Monitors geöffnet wird (standardmäßig critical). Der Test öffnet einen info-Alarm und löst ihn sofort auf.',
			mattermost_webhook_url: 'Wird in Mattermost unter Integrationen → Eingehende Webhooks erstellt.',
			mattermost_channel:
				'Kanalname wie in seiner URL oder @benutzername. Leer lassen, um den Kanal des Webhooks zu verwenden.',
			mattermost_username:
				'Wird nur angezeigt, wenn Mattermost Integrationen erlaubt, Benutzernamen zu überschreiben. Für das Logo gilt dasselbe bei Profilbildern (Systemkonsole → Integrationsverwaltung).',
			pushover_app_token:
				'Wird unter „Your Applications“ auf pushover.net erstellt. Beim Bearbeiten leer lassen, um das aktuelle Token zu behalten.',
			pushover_user_key:
				'Steht auf Ihrem Dashboard auf pushover.net. Beim Bearbeiten leer lassen, um den aktuellen Schlüssel zu behalten.',
			pushover_priority:
				'Gilt, wenn ein Monitor ausfällt. Ein Notfall endet, sobald der Monitor wieder erreichbar ist. Andere Nachrichten und der Test haben normale Priorität.',
			pushover_expire_seconds:
				'Höchstens 10800 (3 Stunden). Pushover stoppt außerdem nach 50 Wiederholungen: etwa 50 Minuten bei einer alle 60 Sekunden.',
			web_push:
				'Native Benachrichtigungen in den unten aufgeführten Browsern, auch bei geschlossenem Tab. Fügen Sie jeden Browser oder jedes Gerät hinzu, das benachrichtigt werden soll.',
			webhook_url: 'Die unter dem Body aufgeführten Variablen funktionieren auch hier; ihre Werte werden URL-kodiert.',
			webhook_headers:
				'Die Werte werden in der Datenbank verschlüsselt: Tragen Sie Tokens hier statt im Body ein. Content-Type ist application/json, sofern nicht anders angegeben.',
			webhook_body:
				'Leer lassen, um das Standard-JSON zu senden (bei GET nichts). Die Werte werden passend zum Content-Type maskiert. Variablen:',
			webhook_sections:
				'Text, der nur bei einem Problem oder nur bei einer Wiederherstellung (und beim Test) gesendet wird:',
			password: 'Mindestens 8 Zeichen',
		},
		webhook_headers: {
			name: 'Header-Name',
			value: 'Header-Wert',
			add: 'Header hinzufügen',
			remove: 'Header entfernen',
		},
		web_push: {
			subscribe: 'Diesen Browser hinzufügen',
			subscribing: 'Warte auf Ihre Erlaubnis…',
			this_browser: 'Dieser Browser',
			empty: 'Noch kein Browser.',
			remove: 'Diesen Browser entfernen',
			label_placeholder: 'Name dieses Browsers',
			insecure: 'Browser-Benachrichtigungen erfordern eine über HTTPS (oder localhost) ausgelieferte Oberfläche.',
			unsupported: 'Dieser Browser unterstützt keine Push-Benachrichtigungen.',
			denied:
				'Benachrichtigungen sind für diese Seite blockiert: Erlauben Sie sie in den Browsereinstellungen und laden Sie die Seite neu.',
			failed:
				'Dieser Browser konnte nicht abonniert werden. Versuchen Sie es erneut oder prüfen Sie, ob der Server erreichbar ist.',
			os_hint:
				'Es erscheint nichts? Prüfen Sie, ob das System Benachrichtigungen für diesen Browser erlaubt (unter macOS: Systemeinstellungen › Mitteilungen) und ob der Fokus-Modus aus ist. Der Test geht nur an diesen Browser.',
		},
	},

	button: {
		login: 'Anmelden',
		retry: 'Erneut versuchen',
		close: 'Schließen',
		cancel: 'Abbrechen',
		download: 'Herunterladen',
		loading: 'Anmeldung…',
		exporting: 'Export läuft…',
		create: '{{entity}} erstellen',
		update: '{{entity}} bearbeiten',
		remove: '{{entity}} löschen',
		purge: 'Bereinigen',
		removing: 'Wird gelöscht…',
		purging: 'Wird bereinigt…',
		saving: 'Wird gespeichert…',
		save: '{{entity}} speichern',
		test: '{{entity}} testen',

		actions: {
			pause: 'Pausieren',
			resume: 'Fortsetzen',
			remove: 'Löschen',
			edit: 'Bearbeiten',
			export_csv: 'CSV exportieren',
			more: 'Weitere Aktionen',
			check_now: 'Jetzt prüfen',
			purge_logs: 'Protokolle bereinigen',
			duplicate: 'Duplizieren',
		},
	},

	entity: {
		monitor: 'Monitor',
		notification: 'Benachrichtigung',
		profile: 'Profil',
		maintenance: 'Wartungsfenster',
		first_account: 'Erstkonto',
	},

	validation: {
		summary: 'Bitte vor dem Speichern korrigieren:',
		passwords_mismatch: 'Die Passwörter stimmen nicht überein',
		password_must_differ: 'Das neue Passwort muss sich vom aktuellen unterscheiden',
		password_required: 'Passwort ist erforderlich',
		smtp_username_required: 'Ein Passwort erfordert einen Benutzernamen',
		alert_repeat_seconds: '0 zum Deaktivieren, sonst mindestens 60 Sekunden',
		timeout_interval: 'Das Timeout muss kürzer als das Intervall sein',
		recurrence_until_after_start: 'Die Wiederholung muss nach ihrem ersten Auftreten enden',
		telegram_bot_token: 'Ungültiges Token (erwartetes Format: 123456789:AAH…)',
		telegram_chat_id: 'Ungültige Chat-ID (Zahl oder @kanalname)',
		ntfy_topic: 'Ungültiges Thema (Buchstaben, Ziffern, - und _, max. 64 Zeichen)',
		gotify_app_token: 'Anwendungstoken erforderlich',
		pagerduty_routing_key: 'Integrationsschlüssel erforderlich',
		matrix_room_id: 'Ungültige Raum-ID (erwartet: !abcdef:example.org)',
		matrix_access_token: 'Zugriffstoken erforderlich',
		mattermost_channel: 'Ungültiger Kanal (Name aus der URL, z. B. town-square, oder @benutzername)',
		pushover_key: '30 Buchstaben und Ziffern erwartet',
		web_push_subscription: 'Fügen Sie mindestens einen Browser hinzu',
		webhook_headers:
			'Ungültiger Header: Prüfen Sie die Namen (Host und Content-Length sind nicht erlaubt) und verwenden Sie keine Umlaute',
		hostname: 'Ungültiger Hostname oder ungültige IP-Adresse (z. B. smtp.gmail.com)',
		mqtt_topic: 'Platzhalter (+, #) und Topics, die mit $ beginnen, sind nicht erlaubt',
		mqtt_url: 'Verwenden Sie das Format [mqtt,mqtts,ws,wss]://hostname',
		udp_hex: 'Geben Sie vollständige Hexadezimalbytes ein, z. B. 1b 00 ff',
		snmp_oid: 'Geben Sie eine numerische OID ein, z. B. 1.3.6.1.2.1.1.3.0',
		snmp_expected_value: 'Für diese Bedingung ist ein erwarteter Wert erforderlich',
		snmp_expected_number: 'Diese Bedingung erfordert eine Zahl',
		snmp_community: 'Community erforderlich',
		snmp_username: 'SNMPv3-Benutzer erforderlich',
		snmp_password: 'Mindestens 8 Zeichen',
		snmp_privacy_requires_auth: 'Verschlüsselung erfordert ein Authentifizierungsprotokoll',
		sftp_password_required: 'Passwort ist erforderlich',
		sftp_private_key_required: 'Privater Schlüssel ist erforderlich',
		email_list: 'Ungültige E-Mail-Liste (Adressen durch Kommas trennen)',
	},

	select: {
		placeholder: 'Auswählen',
		empty: 'Keine Treffer.',
	},

	pages: {
		status_page: {
			powered_by: 'Bereitgestellt von',
			uptime: {
				state: {
					up: 'Betriebsbereit',
					degraded: 'Eingeschränkt',
					down: 'Ausfall',
					maintenance: 'Wartung',
					nodata: 'Keine Daten',
				},
				checks_one: 'bei {{count}} Prüfung',
				checks_other: 'bei {{count}} Prüfungen',
				failures_one: '{{count}} fehlgeschlagene Prüfung',
				failures_other: '{{count}} fehlgeschlagene Prüfungen',
				degraded_checks_one: '{{count}} beeinträchtigte Prüfung',
				degraded_checks_other: '{{count}} beeinträchtigte Prüfungen',
				maintenance_one: '{{count}} Prüfung während einer Wartung',
				maintenance_other: '{{count}} Prüfungen während einer Wartung',
				ago_hours_one: 'Vor {{count}} Stunde',
				ago_hours_other: 'Vor {{count}} Stunden',
				ago_days_one: 'Vor {{count}} Tag',
				ago_days_other: 'Vor {{count}} Tagen',
				today: 'Heute',
				no_data: 'Keine Daten',
				label: 'Verfügbarkeit',
			},
			title: 'Statusübersicht',
			subtitle: 'Infrastrukturüberwachung in Echtzeit',
			description: {
				last_update: 'Zuletzt aktualisiert: ',
				automatic_refresh: 'Automatische Aktualisierung',
			},
			uptime_30d: 'Verfügbarkeit über 30 Tage',
			down_for: 'Ausgefallen seit {{duration}}',
			planned_downtime: '{{duration}} geplant',
			verdict: {
				operational_one: 'Alle Systeme in Betrieb',
				operational_other: 'Alle {{count}} Dienste sind in Betrieb',
				degraded_one: '1 von {{total}} Diensten ist beeinträchtigt',
				degraded_other: '{{count}} von {{total}} Diensten sind beeinträchtigt',
				down_one: '1 von {{total}} Diensten hat eine Störung',
				down_other: '{{count}} von {{total}} Diensten haben eine Störung',
				maintenance_one: '1 Dienst in Wartung',
				maintenance_other: '{{count}} Dienste in Wartung',
			},
			layout: {
				label: 'Ansicht',
				grid: 'Raster',
				list: 'Liste',
				columns: {
					service: 'Dienst',
				},
			},
			not_found: {
				title: 'Statusseite nicht gefunden',
				description: 'Unter /status/{{slug}} ist keine Statusseite veröffentlicht.',
				description_global: 'Unter dieser Adresse ist keine öffentliche Statusseite verfügbar.',
			},
			empty: {
				title: 'Noch kein Monitor',
				description: 'Legen Sie einen Monitor an, um Ihre Infrastruktur zu überwachen.',
			},
		},
		login: {
			title: 'Bei Ihrem Konto anmelden',
			description: 'Bitte geben Sie Ihre Zugangsdaten ein.',
			forgot: 'Passwort vergessen? Bitten Sie einen Admin, es zurückzusetzen.',
		},
		change_password: {
			title: 'Neues Passwort wählen',
			description: 'Ihr Passwort wurde zurückgesetzt. Wählen Sie ein eigenes, um fortzufahren.',
			temporary: 'Temporäres Passwort',
			submit: 'Speichern und fortfahren',
			sign_out: 'Abmelden',
			required: 'Ändern Sie Ihr Passwort, um fortzufahren.',
		},
	},

	notifications: {
		table: {
			name: 'Name',
			type: 'Typ',
			created_at: 'Erstellt am',
			actions: 'Aktionen',
		},
		title: {
			create: 'Benachrichtigung erstellen',
			update: 'Benachrichtigung bearbeiten',
			remove: 'Benachrichtigung löschen',
			notifications: 'Benachrichtigungen',
		},
		description: {
			settings: 'Verwalten Sie Ihre Benachrichtigungen',
			remove: 'Dieser Vorgang ist unwiderruflich. Alle zugehörigen Daten werden endgültig gelöscht',
		},
		empty: {
			title: 'Noch kein Benachrichtigungskanal',
			description: 'Legen Sie einen an, um bei einem Ausfall benachrichtigt zu werden.',
		},
		type_group: {
			chat: 'Team-Chat',
			push: 'Push-Benachrichtigungen',
			other: 'E-Mail & Webhook',
		},
		label: {
			is_default: 'Standard',
			set_as_default: 'Diese Benachrichtigung als Standard verwenden',
			type_notification: 'Art der Benachrichtigung',
			notification_name: 'Name der Benachrichtigung',
		},
		placeholder: {
			notification_name: '{{ type }}-Benachrichtigungen',
		},
		alerts: {
			invalid: 'Einige Felder sind ungültig: Bitte prüfen Sie das Formular.',
			create: 'Benachrichtigung {{ data }} erstellt',
			update: 'Benachrichtigung {{ data }} aktualisiert',
			remove: 'Benachrichtigung gelöscht',
			testing: {
				success: 'Benachrichtigung erfolgreich getestet',
				error: 'Fehler beim Test der Benachrichtigung',
			},
		},
	},

	monitors: {
		protocol_group: {
			network: 'Web und Netzwerk',
			database: 'Datenbanken',
			messaging: 'Messaging und E-Mail',
			containers: 'Container',
			jobs: 'Jobs & Crons',
		},

		push: {
			title: 'Push-URL',
			description:
				'Rufen Sie diese URL am Ende Ihres Jobs auf. Kommt kein Aufruf rechtzeitig, gilt der Monitor als ausgefallen.',
			token_hidden:
				'Nur Administratoren sehen die Push-URL: Sie genügt, um den Monitor als erreichbar oder ausgefallen zu melden.',
			schedule_description:
				'Ihr Job ruft die URL des Monitors auf; von hier aus wird nichts kontaktiert. Ohne Aufruf innerhalb von {{ deadline }} gilt der Monitor als ausgefallen. Die Frist wird jede Minute geprüft.',
			equals: '≈ {{ duration }}',
			check_description: 'Frist wird jede Minute geprüft',
			never: 'Noch kein Aufruf empfangen.',
			example_cron: 'Cronjob',
			example_failure: 'Fehler melden',
			regenerate: 'Neue URL',
			regenerate_title: 'Neue URL erzeugen?',
			regenerate_description:
				'Die aktuelle URL funktioniert sofort nicht mehr. Alle Jobs, die sie aufrufen, müssen angepasst werden, sonst fällt der Monitor aus.',
			regenerated: 'Neue Push-URL erzeugt',
			last_call: 'Letzter Aufruf',
			expected_every: 'Erwartet alle',
			grace: '+ {{ grace }} Toleranz',
			calls_received: 'Empfangene Aufrufe',
			just_now: 'Gerade eben',
			ago: 'Vor {{ duration }}',
			never_short: 'Nie',
			failure_reported: 'Fehler gemeldet',
			examples: 'Integrationsbeispiele',
		},

		section: {
			target: 'Was überwacht wird',
			advanced: 'Erweiterte Optionen',
			advanced_description:
				'Die Standardwerte passen für die meisten Monitore. Öffnen Sie den Bereich, um die Prüfung anzupassen.',
			schedule: 'Zeitplan',
			schedule_description:
				'Wie oft die Prüfung läuft und wie oft sie wiederholt wird, bevor ein Alarm ausgelöst wird.',
			schedule_check: 'Prüfung',
			schedule_check_description:
				'Eine Prüfung pro Intervall, abgebrochen, wenn innerhalb des Timeouts keine Antwort kommt.',
			schedule_retry: 'Bei Fehlschlag',
			schedule_retry_description:
				'Wie viele Wiederholungen und wie lange dazwischen, bevor der Dienst als ausgefallen gilt und benachrichtigt wird.',
			unit_seconds: 's',
			unit_times: 'mal',
			settings: 'Einstellungen',
			notifications_description: 'Kanäle, die bei einem Ausfall dieses Monitors benachrichtigt werden.',
		},

		duplicate: {
			copy_name: '{{name}} (Kopie)',
			description: 'Kopie von {{name}}. Passen Sie das Ziel vor dem Speichern an – erst dann wird etwas angelegt.',
		},

		title: {
			create: 'Monitor erstellen',
			update: 'Monitor bearbeiten',
			remove: 'Monitor löschen',
			purge_logs: 'Monitor-Protokolle bereinigen',
			pause: 'Diesen Monitor pausieren?',
			resume: 'Diesen Monitor fortsetzen?',
			final_hour: 'Letzte Stunde',
			http_request_assertions: 'HTTP-Anfrage und Prüfungen',
			duplicate: 'Monitor duplizieren',
		},
		label: {
			period_seconds: 'Erwartet alle',
			grace_seconds: 'Toleranz',
			http_method: 'HTTP-Methode',
			follow_redirects: 'Weiterleitungen folgen',
			max_latency_ms: 'Maximale Latenz (ms)',
			tls_expiry_warning_days: 'Warnschwelle für TLS-Ablauf (Tage)',
			request_body: 'Anfrage-Body',
			request_headers_json: 'Anfrage-Header (JSON-Objekt)',
			authentication: 'Authentifizierung',
			assertions_json: 'Prüfungen (JSON-Array)',
			scenario_steps_json: 'Szenario-Schritte (JSON-Array, optional)',
			tcp_host: 'TCP-Host',
			tcp_port: 'TCP-Port',
			udp_hostname: 'Host / IP-Adresse',
			udp_port: 'UDP-Port',
			udp_format: 'Datenformat',
			udp_payload: 'Zu sendende Daten (optional)',
			udp_require_response: 'Antwort erforderlich',
			udp_expected_response: 'Erwartete Antwort (optional)',
			dns_server: 'DNS-Server',
			dns_port: 'DNS-Port',
			notification_certificate: 'Benachrichtigung bei Zertifikatsablauf',
			ignore_certificate_errors: 'TLS-/SSL-Fehler bei HTTPS-Seiten ignorieren',
			websocket_url: 'WebSocket-URL',
			websocket_subprotocol: 'Subprotokoll (optional)',
			websocket_ignore_certificate_errors: 'TLS-/SSL-Fehler bei wss://-URLs ignorieren',
			docker_container_name: 'Container-Name oder -ID',
			docker_host: 'Docker-Host',
			docker_service_name: 'Service-Name oder -ID',
			docker_min_available_percent: 'Minimal verfügbare Replikas (%)',
			http_code_allowed: 'Akzeptierte Statuscodes',
			dns_record: 'DNS-Eintrag',
			ping_ip: 'Hostname / IP-Adresse',
			ping_heartbeat_interval: 'Heartbeat-Intervall',
			ping_max_packet: 'Maximaler Paketverlust',
			ping_size: 'Paketgröße',
			ping_delay: 'Abstand zwischen zwei Pings (ms)',
			postgresql_connection_string: 'PostgreSQL-Verbindungszeichenfolge',
			postgresql_query: 'Abfrage',
			sqlserver_connection_string: 'Microsoft-SQL-Server-Verbindungszeichenfolge',
			sqlserver_query: 'Abfrage',
			mysql_connection_string: 'MySQL-/MariaDB-Verbindungszeichenfolge',
			mysql_query: 'Abfrage',
			redis_connection_string: 'Redis-Verbindungszeichenfolge',
			redis_command: 'Befehl',
			mongodb_connection_string: 'MongoDB-Verbindungszeichenfolge',
			mongodb_command: 'Befehl (JSON-Dokument)',
			oracle_connection_string: 'Oracle-Verbindungszeichenfolge',
			oracle_query: 'Abfrage',
			smtp_hostname: 'Hostname / IP-Adresse',
			smtp_port: 'Port',
			smtp_security: 'SMTP-Sicherheit',
			kafka_brokers: 'Kafka-Broker',
			kafka_topic: 'Name des Kafka-Topics',
			kafka_message: 'Nachricht des Kafka-Producers',
			kafka_ssl: 'SSL für Kafka aktivieren',
			kafka_auto_topic_creation: 'Automatische Topic-Erstellung in Kafka aktivieren',
			rabbitmq_management_nodes: 'RabbitMQ-Management-Knoten',
			rabbitmq_username: 'RabbitMQ-Benutzername',
			rabbitmq_password: 'RabbitMQ-Passwort',
			mqtt_url: 'Broker-URL',
			mqtt_username: 'Benutzername (optional)',
			mqtt_password: 'Passwort (optional)',
			mqtt_topic: 'Test-Topic (optional)',
			mqtt_client_id: 'Client-ID (optional)',
			mqtt_ignore_certificate_errors: 'TLS-/SSL-Zertifikatsfehler ignorieren (mqtts://, wss://)',
			snmp_host: 'Host / IP-Adresse',
			snmp_port: 'Port',
			snmp_version: 'SNMP-Version',
			snmp_community: 'Community',
			snmp_username: 'SNMPv3-Benutzer',
			snmp_auth_protocol: 'Authentifizierungsprotokoll',
			snmp_auth_password: 'Authentifizierungspasswort',
			snmp_priv_protocol: 'Verschlüsselungsprotokoll',
			snmp_priv_password: 'Verschlüsselungspasswort',
			sftp_hostname: 'Hostname / IP-Adresse',
			sftp_port: 'Port',
			sftp_username: 'Benutzername',
			sftp_auth_method: 'Authentifizierung',
			sftp_password: 'Passwort',
			sftp_private_key: 'Privater Schlüssel',
			sftp_private_key_passphrase: 'Passphrase des Schlüssels (optional)',
			sftp_host_key_fingerprint: 'Fingerabdruck des Host-Schlüssels (optional)',
			sftp_path: 'Zu prüfende Datei oder Verzeichnis (optional)',
			snmp_oid: 'OID',
			snmp_condition: 'Bedingung',
			snmp_expected_value: 'Erwarteter Wert',
			protocol: 'Protokoll des Monitors',
			interval: 'Intervall',
			timeout: 'Timeout',
			name_monitor: 'Name des Monitors',
			retry: 'Wiederholungen',
			interval_retry: 'Abstand',
			alert_repeat_seconds: 'Alarm erneut senden alle (s)',
			notifications: 'Benachrichtigungen',
			remove_confirmation: 'Namen des Monitors bestätigen',
		},
		tls: {
			expired: 'Zertifikat vor {{days}} T abgelaufen',
			expires_in: 'Zertifikat läuft in {{days}} T ab',
			expires_today: 'Zertifikat läuft heute ab',
			valid_for: 'Zertifikat noch {{days}} T gültig',
			expires_on: 'Läuft ab am {{date}}',
			checked_at: 'Zuletzt gelesen {{date}}',
		},
		uptime: {
			h24: 'Verfügbarkeit 24 Std.',
			d7: 'Verfügbarkeit 7 T',
			d30: 'Verfügbarkeit 30 T',
		},
		latency: {
			current: 'Aktuell',
			average: 'Durchschnitt',
			max_peak: 'Höchstwert',
			min: 'Minimum',
		},
		tabs: {
			logs: 'Protokoll',
			incidents: 'Störungen',
		},

		chart: {
			title: 'Antwortzeit',
			response_time: 'Antwortzeit (ms)',
			average_reference: 'Ø {{value}} ms',
			select_range: 'Zeitraum wählen',
			loading: 'Diagramm wird geladen…',
			empty: 'Keine Daten im gewählten Zeitraum',
		},
		logs: {
			column: {
				date: 'Datum',
				status: 'Status',
				response_time: 'Antwortzeit',
				message: 'Meldung',
			},
			title: 'Überwachungsprotokolle',
			description: 'Jüngste Aktivität des Monitors',
			filter_all: 'Alle',
			filter_success: 'Erfolge',
			filter_degraded: 'Beeinträchtigt',
			filter_errors: 'Fehler',
			no_message: 'Keine Meldung',
			empty_filter: 'Keine Protokolle für diesen Filter',
			showing: '{{count}} von {{total}} angezeigt — weiter scrollen',
		},
		description: {
			authentication_optional: 'Optional. Basic oder Bearer nur wählen, wenn es erforderlich ist.',
			remove_confirmation: 'Geben Sie genau diesen Wert ein, um das Löschen freizugeben:',
			max_latency_ms:
				'Die Prüfung schlägt fehl, wenn die Antwort langsamer ist. Zwischen 1 und 5000 ms, da der HTTP-Client nach 5 s abbricht. Leer lassen, um die Schwelle zu deaktivieren.',
			remove: 'Dieser Vorgang ist unwiderruflich. Alle zugehörigen Daten werden endgültig gelöscht',
			check_now_disabled: 'Setzen Sie diesen Monitor fort, um eine Prüfung zu starten.',
			purge_logs:
				'Dies löscht die einzelnen Prüfergebnisse dieses Monitors endgültig. Die Uptime-Historie bleibt erhalten.',
			dns_server: 'Cloudflare ist der Standardserver. Sie können den Resolver jederzeit wechseln.',
			websocket_subprotocol:
				'Wird in Sec-WebSocket-Protocol gesendet. Der Server muss es akzeptieren, sonst schlägt der Monitor fehl.',
			docker_host:
				'unix:///var/run/docker.sock für die lokale Engine oder tcp://host:2375 (z. B. ein schreibgeschützter docker-socket-proxy). Der Worker braucht Zugriff darauf.',
			docker_service_host:
				'Muss auf einen Swarm-Manager-Knoten zeigen: unix:///var/run/docker.sock auf einem Manager oder tcp://host:2375 (z. B. docker-socket-proxy mit SERVICES=1 und TASKS=1).',
			docker_min_available_percent:
				'Anteil der gewünschten Replikas, die laufen müssen, damit der Service als verfügbar gilt. 100 = alle Replikas (der Monitor ist UP oder DOWN). Darunter wird ein teilweise laufender Service als beeinträchtigt angezeigt: orange, mit Benachrichtigung, aber in der Verfügbarkeit weiter als verfügbar gezählt.',
			dns_port: 'Port des DNS-Servers. Standard ist 53. Jederzeit änderbar.',
			smtp_security:
				'„SMTPS“ prüft implizites SMTP/TLS; „TLS ignorieren“ verbindet im Klartext; „STARTTLS“ verbindet, sendet STARTTLS und prüft das Serverzertifikat. Keine dieser Prüfungen versendet eine E-Mail.',
			rabbitmq_management_nodes:
				'Geben Sie die URLs der RabbitMQ-Management-Knoten samt Protokoll und Port an, durch Kommas getrennt. Beispiel: https://node1.rabbitmq.com:15672',
			mqtt_url:
				'Format: [mqtt,mqtts,ws,wss]://hostname[:port][/pfad]. Standardports: 1883 (mqtt), 8883 (mqtts), 80 (ws), 443 (wss). Bei WebSocket den Pfad angeben, falls der Broker einen erwartet, z. B. wss://broker.example.com:8084/mqtt.',
			mqtt_username: 'Für anonymen Zugriff leer lassen. Das Passwort wird nur mit einem Benutzernamen gesendet.',
			mqtt_topic:
				'Wenn gesetzt, abonniert der Monitor dieses Topic, veröffentlicht eine Testnachricht (QoS 0, nicht retained) und wartet, bis sie zurückkommt. Keine Platzhalter (+, #).',
			mqtt_client_id:
				'Leer lassen, um bei jeder Prüfung eine zufällige ID zu verwenden. Eine feste ID trennt jeden anderen Client, der sie nutzt.',
			snmp_password: 'Mindestens 8 Zeichen, wie von SNMPv3 verlangt.',
			snmp_priv_protocol: 'Verschlüsselung erfordert ein Authentifizierungsprotokoll.',
			udp_format:
				'Gilt für die gesendeten Daten und die erwartete Antwort. Hexadezimalbytes dürfen durch Leerzeichen oder Doppelpunkte getrennt sein.',
			udp_payload:
				'Wird in einem einzigen Datagramm gesendet. Die meisten Dienste antworten nur auf eine gültige Anfrage ihres eigenen Protokolls. Leer lassen, um ein einzelnes Nullbyte zu senden.',
			udp_require_response:
				'Empfohlen. Wenn deaktiviert, gilt eine ausbleibende Antwort als Erfolg: Der Monitor schlägt nur fehl, wenn der Host den Port als geschlossen meldet. Ein nicht erreichbarer Host oder eine Firewall kann daher unbemerkt bleiben.',
			udp_expected_response:
				'Der Monitor schlägt fehl, wenn die Antwort diesen Wert nicht enthält (bei Text wird Groß-/Kleinschreibung beachtet).',
			snmp_oid:
				'Numerische OID des zu lesenden Werts, z. B. 1.3.6.1.2.1.1.3.0 (sysUpTime). Einfache Werte enden auf .0.',
			snmp_expected_value:
				'Zahlen werden als Zahlen verglichen, alles andere als Text (Groß-/Kleinschreibung beachten).',
			sftp_private_key:
				'Den ganzen Schlüssel einfügen (OpenSSH, PEM oder PuTTY). Am besten ein eigener Schlüssel, der auf dem Server auf SFTP beschränkt ist.',
			sftp_host_key_fingerprint:
				'SHA256:… wie von ssh-keygen -lf für den Server-Schlüssel ausgegeben. Ohne Fingerabdruck wird jeder Schlüssel akzeptiert: Die Prüfergebnisse zeigen den vorgelegten Schlüssel, damit Sie ihn hier einfügen können.',
			sftp_path:
				'Absolut oder relativ zum Home-Verzeichnis. Der Monitor schlägt fehl, wenn der Pfad nicht existiert. Größe und Änderungsdatum erscheinen in den Prüfergebnissen.',
			alert_repeat_seconds:
				'Solange der Monitor ausgefallen bleibt, wird der Alarm in diesem Abstand erneut über dieselben Kanäle gesendet. 0 sendet wie bisher nur eine einzige Benachrichtigung. Minimum 60 s.',
			check_interval: 'Prüfung alle {{ interval }} Sekunden',
			enabled: 'Ein pausierter Monitor behält seine Historie, führt aber keine Prüfung aus.',
			now: 'Jetzt',
			one_hour_ago: 'Vor 1 Stunde',
			paused_slot: 'Der Monitor war pausiert, es wurde keine Prüfung ausgeführt.',
			pause: 'Die Prüfungen ruhen bis zur Fortsetzung. Die Historie bleibt erhalten, es wird kein Alarm gesendet.',
			resume: 'Die Prüfungen starten sofort wieder, im konfigurierten Intervall.',
		},
		option: {
			smtp_ignore_tls: 'TLS ignorieren',
			snmp_none: 'Keins',
			udp_text: 'Text',
			udp_hex: 'Hexadezimal',
			snmp_any: 'Beliebiger Wert (der Agent antwortet)',
			snmp_contains: 'Enthält',
			sftp_auth_password: 'Passwort',
			sftp_auth_private_key: 'Privater Schlüssel',
			no_authentication: 'Keine Authentifizierung',
			basic_authentication: 'Basic-Authentifizierung',
			bearer_token: 'Bearer-Token',
		},
		placeholder: {
			search_protocol: 'Protokoll suchen…',
			name_monitor: 'Produktions-API',
			alert_repeat_seconds: '0 — deaktiviert',
			username: 'Benutzername',
			password: 'Passwort',
			bearer_token: 'Bearer-Token',
		},
		error: {
			invalid_json: 'Ungültiges JSON',
		},
		alerts: {
			create: 'Monitor {{ data }} erstellt',
			update: 'Monitor {{ data }} aktualisiert',
			remove: 'Monitor gelöscht',
			purge_logs: 'Monitor-Protokolle bereinigt',
			check_now: 'Prüfung angefordert, das Ergebnis erscheint in Kürze',
			check_now_already_running: 'Für diesen Monitor läuft bereits eine Prüfung',
			paused: 'Monitor pausiert',
			resumed: 'Monitor fortgesetzt',
		},
	},

	incidents: {
		title: 'Störungen',
		description:
			'Jeder Ausfall, der eine Benachrichtigung ausgelöst hat, von der ersten fehlgeschlagenen Prüfung bis zur Wiederherstellung.',
		ongoing: {
			title: 'Laufend',
			description: 'Derzeit ausgefallene Monitore. Die Dauer zählt ab der ersten fehlgeschlagenen Prüfung.',
			empty: 'Keine laufende Störung: Alle gemeldeten Monitore sind wiederhergestellt.',
			since: 'seit {{time}}',
		},
		history: {
			title: 'Verlauf',
			closed: 'Behobene Störungen',
			hint: 'Dauern werden zwischen zwei Prüfungen gemessen: Ein Monitor, der alle 5 Minuten prüft, erkennt keinen kürzeren Ausfall.',
		},
		summary: {
			count: 'Störungen',
			ongoing: '{{count}} laufend',
			downtime: 'Gesamte Ausfallzeit',
			mttr: 'Mittlere Wiederherstellungszeit',
			mttr_empty: 'Noch keine Störung behoben',
			longest: 'Längste Störung',
		},
		filters: {
			probe: 'Monitor',
			all_probes: 'Alle Monitore',
			period: 'Zeitraum',
			periods: {
				'24h': 'Letzte 24 Stunden',
				'7d': 'Letzte 7 Tage',
				'30d': 'Letzte 30 Tage',
				'90d': 'Letzte 90 Tage',
				'365d': 'Letzte 12 Monate',
			},
			months: 'Kalendermonate',
			this_month: 'Dieser Monat',
		},
		table: {
			probe: 'Monitor',
			started: 'Beginn',
			ended: 'Behoben',
			duration: 'Dauer',
			cause: 'Ursache',
			actions: 'Aktionen',
		},
		acknowledge: {
			action: 'Bestätigen',
			hint: 'Stoppt die Erinnerungen für diesen Ausfall. Die Wiederherstellung wird trotzdem gemeldet.',
			done: 'Bestätigt um {{time}}',
			success: 'Störung bestätigt: keine weiteren Erinnerungen für diesen Ausfall.',
			closed: 'Diese Störung ist bereits behoben und kann nicht mehr bestätigt werden.',
		},
		note: {
			add: 'Notiz hinzufügen',
			edit: 'Notiz bearbeiten',
			title: 'Notiz zur Störung',
			description: '{{probe}}, seit {{time}}. Im Verlauf sichtbar: Ursache und Maßnahmen.',
			placeholder: 'Z. B. Zertifikat abgelaufen, um 09:40 erneuert',
			length: '{{length}} / {{max}}',
			save: 'Speichern',
			saved: 'Notiz gespeichert',
		},
		probe: {
			see_all: 'Gesamter Verlauf',
		},
		export: {
			hint: 'Lädt die Störungen dieses Zeitraums, laufende eingeschlossen, als CSV-Datei herunter.',
			too_large: 'Zu viele Störungen in diesem Zeitraum für einen Export: Wählen Sie einen kürzeren Zeitraum.',
		},
		closed_reason: {
			RECOVERY: 'Wiederhergestellt',
			PROBE_DISABLED: 'Monitor pausiert',
		},
		empty: {
			title: 'Keine Störung in diesem Zeitraum',
			description: 'Eine Störung erscheint hier, sobald ein Monitor eine Benachrichtigung auslöst.',
		},
		pagination: {
			range: '{{from}}–{{to}} von {{total}}',
			previous: 'Zurück',
			next: 'Weiter',
		},
	},

	maintenances: {
		title: {
			index: 'Wartungsfenster',
			start: 'Wartungsfenster starten',
			remove: 'Dieses Wartungsfenster löschen?',
		},
		description: {
			index: 'Geplante Ausfallzeit: Alarme bleiben stumm und die Verfügbarkeit wird nicht belastet.',
			start:
				'Alarme werden unterdrückt und die Verfügbarkeit wird nicht belastet. Die Prüfungen laufen weiter, Sie sehen den Dienst also zurückkommen.',
			start_hint: 'Sie können jederzeit vorzeitig beenden. Dass es keine unbefristete Option gibt, ist Absicht.',
			remove: 'Mit „{{title}}“ werden auch die geplanten Wiederholungen gelöscht. Alarme laufen sofort wieder.',
		},
		actions: {
			schedule: 'Fenster planen',
			start: 'Wartung',
			end: 'Beenden',
		},
		badge: {
			in_progress: 'Wartung, noch {{duration}}',
			scheduled: 'Wartung in {{duration}}',
		},
		recurrence: {
			ONCE: 'Einmalig',
			DAILY: 'Täglich',
			WEEKLY: 'Wöchentlich',
			MONTHLY: 'Monatlich',
		},
		table: {
			title: 'Fenster',
			state: 'Nächster Termin',
			recurrence: 'Wiederholung',
			duration: 'Dauer',
			monitors: 'Monitore',
			actions: 'Aktionen',
			in_progress: 'Läuft, noch {{duration}}',
			no_occurrence: 'Nichts geplant',
			inactive: 'Deaktiviert',
		},
		form: {
			title_placeholder: 'Datenbankmigration',
			probes: 'Abgedeckte Monitore',
			starts_at: 'Beginn',
			duration: 'Dauer (Minuten)',
			duration_description: 'Ein Fenster, das niemand schließt, ist eine stillschweigend abgeschaltete Überwachung.',
			recurrence: 'Wiederholung',
			timezone: 'Zeitzone',
			timezone_description: 'Hält ein 02:00-Fenster auch über eine Zeitumstellung hinweg bei 02:00.',
			recurrence_until: 'Wiederholen bis',
			recurrence_until_description: 'Leer lassen, um unbegrenzt zu wiederholen.',
			active: 'Aktiviert',
			active_description: 'Deaktivieren Sie es, um das Fenster zu behalten, ohne dass es etwas unterdrückt.',
			is_public: 'Auf der Statusseite anzeigen',
			is_public_description:
				'Wer den Zeitplan einer internen Umgebung veröffentlicht, veröffentlicht auch, wann ihre Abwehr unten ist.',
		},
		alerts: {
			created: 'Wartungsfenster „{{title}}“ geplant',
			updated: 'Wartungsfenster „{{title}}“ aktualisiert',
			removed: 'Wartungsfenster gelöscht',
			started: 'Wartung gestartet',
			ended: 'Wartung beendet',
			occurrence_cancelled: 'Termin abgesagt',
		},
		empty: {
			title: 'Noch kein Wartungsfenster',
			description: 'Planen Sie eines vor Ihrem nächsten Deployment, dann bleiben die Alarme stumm.',
		},
	},

	tags: {
		title: {
			index: 'Tags',
			create: 'Neuer Tag',
			update: 'Tag bearbeiten',
			remove: 'Diesen Tag löschen?',
		},
		description: {
			index:
				'Gruppieren Sie Ihre Monitore, filtern Sie die Liste oder wählen Sie sie für ein Wartungsfenster oder einen Benachrichtigungskanal auf einmal aus.',
			form: 'Alles, was auf diesen Tag verweist, folgt ihm: Ein hier hinzugefügter Monitor ist sofort abgedeckt.',
			remove_one: '„{{name}}“ wird von {{count}} Monitor entfernt. Der Monitor selbst bleibt erhalten.',
			remove_other: '„{{name}}“ wird von {{count}} Monitoren entfernt. Die Monitore selbst bleiben erhalten.',
			in_use:
				'Dieser Tag wird noch verwendet von: {{names}}. Entfernen Sie ihn zuerst dort, sonst würden dessen Monitore unbemerkt nicht mehr abgedeckt.',
		},
		actions: {
			create: 'Erstellen',
			save: 'Speichern',
			remove: 'Löschen',
		},
		table: {
			name: 'Tag',
			probes: 'Monitore',
			maintenances: 'Wartungsfenster',
			notifications: 'Benachrichtigungskanäle',
			actions: 'Aktionen',
		},
		form: {
			name: 'Name',
			color: 'Farbe',
			probes: 'Monitore',
			probes_description: 'Monitore mit diesem Tag.',
			none: 'Noch keine Tags. Erstellen Sie sie auf der Seite „Tags“.',
			probe_tags_description:
				'Wartungsfenster und Kanäle, die auf einen dieser Tags verweisen, decken auch diesen Monitor ab.',
			targets: 'Tags oder Monitore',
			maintenance_description:
				'Ein Tag deckt alle Monitore ab, die ihn tragen, auch später hinzugefügte. Ein Fenster ohne Monitor bringt nichts zum Schweigen.',
			notification_description:
				'Dieser Kanal wird auch für alle Monitore mit mindestens einem dieser Tags benachrichtigt.',
		},
		color: {
			GRAY: 'Grau',
			RED: 'Rot',
			ORANGE: 'Orange',
			YELLOW: 'Gelb',
			GREEN: 'Grün',
			TEAL: 'Türkis',
			BLUE: 'Blau',
			PURPLE: 'Violett',
			PINK: 'Rosa',
		},
		filter: {
			label: 'Monitore nach Tag filtern',
			empty: 'Kein Monitor entspricht diesem Filter.',
		},
		preview_one: '{{count}} Monitor betroffen',
		preview_other: '{{count}} Monitore betroffen',
		via_tag: 'über einen Tag',
		alerts: {
			created: 'Tag „{{name}}“ erstellt',
			updated: 'Tag „{{name}}“ aktualisiert',
			removed: 'Tag gelöscht',
		},
		errors: {
			name_already_used: 'Ein Tag mit diesem Namen existiert bereits.',
			in_use: 'Dieser Tag wird noch von einem Wartungsfenster oder einem Benachrichtigungskanal verwendet.',
		},
		empty: {
			title: 'Noch keine Tags',
			description: 'Erstellen Sie einen, zum Beispiel „prod“, und wählen Sie seine Monitore aus.',
		},
	},

	profile: {
		title: {
			update_profile: 'Profil bearbeiten',
			update_password: 'Passwort ändern',
			create_first_user: 'Konto anlegen',
			preferences: 'Anzeigeeinstellungen',
		},
		tabs: {
			account: 'Konto',
			password: 'Passwort',
			notifications: 'Benachrichtigungen',
			preferences: 'Darstellung',
		},
		description: {
			current_password: 'Bestätigen Sie aus Sicherheitsgründen Ihr aktuelles Passwort.',
			update_password: 'Eine Passwortänderung meldet Ihre anderen Sitzungen ab.',
			update_profile: 'Pflegen Sie Ihre persönlichen Daten, damit Ihr Konto korrekt und sicher bleibt.',
			create_first_user:
				'Geben Sie Ihre E-Mail-Adresse ein, um den ersten Benutzer anzulegen und die Anwendung einzurichten.',
			preferences: 'In diesem Browser gespeichert, nicht im Konto: ein anderer Browser behält seine eigene Wahl.',
			language: 'Wirkt sofort. Datum, Uhrzeit und Zahlen folgen derselben Wahl.',
			theme: '„System“ folgt der Einstellung Ihres Betriebssystems.',
		},
		label: {
			current_password: 'Aktuelles Passwort',
			password: 'Neues Passwort',
			password_confirm: 'Passwort bestätigen',
			language: 'Sprache',
			theme: 'Erscheinungsbild',
		},
		alerts: {
			update_profile: 'Profil aktualisiert',
			update_password: 'Passwort aktualisiert',
			create_first_user: 'Erster Benutzer angelegt',
		},
	},

	dashboard: {
		title: {
			monitors: 'Monitore',
			monitors_up: 'Monitore UP',
			monitors_down: 'Monitore DOWN',
			uptime: 'Durchschnittliche Verfügbarkeit',
			notifications: 'Benachrichtigungen',
			last_24_hours: 'Letzte 24 Stunden',
			response_time_average: 'Durchschnittliche Antwortzeit',
			incidents: 'Fehlgeschlagene Prüfungen',
			checks_executed: 'Ausgeführte Prüfungen',
		},

		description: {
			monitors: 'Monitore insgesamt',
			monitors_up: 'In Betrieb',
			monitors_down: 'Ausgefallen',
			uptime: 'Über alle Dienste',
			avg_response_time: 'Durchschnittliche Latenz',
			on_24_hours: 'Über 24 Stunden',
			latency_average: 'Durchschnittliche Latenz',
			executing: 'Ausgeführt',
			currently_incidents: 'Aktuell laufende Störungen',
		},

		events: {
			title: 'Jüngste Ereignisse',
			description: 'Eröffnete und behobene Störungen',
			empty: 'Noch keine Störung',
			see_all: 'Alle Störungen',
			opened: 'Ausfall',
			ongoing: 'Laufend',
			lasted: 'nach {{duration}} Ausfall',
		},

		legend: {
			up: 'In Betrieb',
			down: 'Ausgefallen',
		},

		table: {
			services: 'Dienste',
			times: 'Zeiten',
			status: 'Status',
			empty: 'Keine Daten in der Tabelle',
		},
	},

	timeRanger: {
		last_1_hour: 'Letzte Stunde',
		last_3_hours: 'Letzte 3 Stunden',
		last_6_hours: 'Letzte 6 Stunden',
		last_24_hours: 'Letzte 24 Stunden',
		last_7_days: 'Letzte 7 Tage',
	},

	onboarding: {
		progress: 'Schritt {{current}} von {{total}}',
		actions: {
			start: 'Los geht’s',
			next: 'Weiter',
			previous: 'Zurück',
			skip: 'Tour überspringen',
			finish: 'Fertig',
			create_monitor: 'Ersten Monitor erstellen',
		},
		steps: {
			welcome: {
				title: 'Willkommen bei Uptime Kotlin',
				description:
					'Ein kurzer Rundgang durch die Oberfläche – etwa eine Minute. Sie können diese Anleitung jederzeit über Ihr Profilmenü erneut starten.',
			},
			new_monitor: {
				title: 'Monitor erstellen',
				description:
					'Ein Monitor prüft regelmäßig, ob ein Dienst antwortet: Website (HTTP), WebSocket, TCP-Port, Ping, DNS, Datenbanken (PostgreSQL, MySQL, SQL Server, Oracle, Redis, MongoDB), SMTP, Kafka, RabbitMQ oder Docker-Container. Beginnen Sie hier.',
			},
			dashboard: {
				title: 'Dashboard',
				description:
					'Der Überblick: verfügbare und ausgefallene Monitore, durchschnittliche Verfügbarkeit, Antwortzeiten und die letzten Ereignisse.',
			},
			monitors: {
				title: 'Ihre Monitore',
				description:
					'Alle Monitore werden hier mit ihrem Live-Status aufgelistet. Öffnen Sie einen, um Verlauf und Antwortzeiten zu sehen oder sofort eine Prüfung auszulösen. Der Filter hilft, wenn die Liste wächst.',
			},
			incidents: {
				title: 'Störungen',
				description:
					'Jeder Ausfall, der eine Benachrichtigung ausgelöst hat, von der ersten fehlgeschlagenen Prüfung bis zur Wiederherstellung: was gerade ausgefallen ist, der Verlauf, die gesamte Ausfallzeit und die mittlere Wiederherstellungszeit.',
			},
			maintenances: {
				title: 'Wartung',
				description:
					'Planen Sie vor Arbeiten ein Wartungsfenster: Alarme bleiben stumm und die Verfügbarkeit wird nicht angerechnet, die Prüfungen laufen aber weiter.',
			},
			status_page: {
				title: 'Statusseiten',
				description:
					'Öffentliche Seiten ohne Anmeldung. /status zeigt alle Monitore; erstellen Sie beliebig viele eigene Seiten unter /status/<name>, mit eigenen Gruppen und eigener Reihenfolge.',
			},
			notifications: {
				title: 'Benachrichtigungen',
				description:
					'Discord, Slack, Teams, Telegram, Mattermost, Matrix, ntfy, Gotify, Pushover, PagerDuty, Browser, E-Mail oder Webhook: Legen Sie hier die Kanäle an, die Sie sofort über einen Ausfall informieren.',
			},
			header: {
				title: 'Aktualität und Design',
				description:
					'Die Daten werden jede Minute automatisch aktualisiert; diese Anzeige zeigt die letzte Aktualisierung. Daneben wechseln Sie zwischen hellem und dunklem Design.',
			},
			settings: {
				title: 'Einstellungen',
				description:
					'Ihr Konto, Ihr Passwort, die Zwei-Faktor-Authentifizierung und die Sprache. Administratoren finden in diesem Menü auch die Administration (Benutzer, Aufbewahrung, Sicherung) sowie diese Anleitung.',
			},
			done: {
				title: 'Alles bereit',
				description:
					'Der nützlichste nächste Schritt: Erstellen Sie Ihren ersten Monitor und verknüpfen Sie ihn mit einer Benachrichtigung.',
			},
		},
	},

	status_pages: {
		table: {
			page: 'Seite',
			address: 'Adresse',
			groups: 'Gruppen',
			probes: 'Monitore',
			access: 'Zugriff',
			actions: 'Aktionen',
			all_probes: 'Alle',
			public: 'Öffentlich',
		},
		private: 'Privat',
		uptime_period: {
			H1: 'Letzte Stunde, Prüfung für Prüfung',
			D1: '24 Stunden',
			D7: '7 Tage',
			D30: '30 Tage',
			D60: '60 Tage',
			D90: '90 Tage',
		},
		title: {
			index: 'Statusseiten',
			create: 'Neue Statusseite',
			update: 'Statusseite bearbeiten',
			remove: 'Diese Statusseite löschen?',
		},
		description: {
			index:
				'Öffentliche Seiten für Ihre Nutzer. Jede zeigt die Monitore Ihrer Wahl, gruppiert und in Ihrer Reihenfolge.',
			editor: 'Wählen Sie die Monitore aus, gruppieren Sie sie und ziehen Sie sie an ihren Platz.',
			remove: '„{{title}}“ ist dann nicht mehr unter /status/{{slug}} erreichbar. Die Monitore bleiben unverändert.',
		},
		actions: {
			back: 'Alle Statusseiten',
			create: 'Neue Seite',
			view: 'Seite ansehen',
		},
		global: {
			title: 'Alle Monitore',
			description: 'Integrierte Seite, alle aktiven Monitore',
			private_description: 'Nur bei dieser Instanz angemeldete Benutzer können /status sehen.',
			alerts: {
				private: 'Die Seite „Alle Monitore“ ist jetzt privat.',
				public: 'Die Seite „Alle Monitore“ ist jetzt öffentlich.',
			},
		},
		empty: {
			title: 'Noch keine eigene Statusseite',
			description:
				'Erstellen Sie eine, um eine Auswahl von Monitoren unter einer eigenen Adresse zu veröffentlichen, z. B. /status/meine-firma.',
		},
		form: {
			settings: 'Einstellungen',
			title: 'Titel',
			title_placeholder: 'Meine Firma – Dienststatus',
			slug: 'Adresse',
			slug_description: 'Kleinbuchstaben, Ziffern und Bindestriche. Das ist die öffentliche Adresse der Seite.',
			description: 'Beschreibung',
			description_placeholder: 'Wird unter dem Titel angezeigt',
			default_layout: 'Standardansicht',
			default_layout_description: 'Besucher können weiterhin wechseln; ihre Wahl wird gespeichert.',
			uptime_period: 'Angezeigte Verfügbarkeit',
			uptime_period_description: 'Wie weit der Balken jedes Monitors zurückreicht.',
			private: 'Private Seite',
			private_description:
				'Nur bei dieser Instanz angemeldete Benutzer können sie sehen. Ihre Monitore werden Besuchern auch auf /status nicht angezeigt.',
			custom_domain: 'Eigene Domain',
			custom_domain_description:
				'Optional. Legen Sie einen CNAME auf {{host}} an und tragen Sie die Domain in Ihrem Reverse Proxy ein, der HTTPS übernimmt. Die Seite erscheint dann im Stammverzeichnis dieser Domain.',
			save: 'Speichern',
			unsaved: 'Ungespeicherte Änderungen',
			layout_title: 'Gruppen und Monitore',
			layout_description:
				'Ziehen Sie die Griffe, um Gruppen neu anzuordnen oder einen Monitor innerhalb seiner Gruppe oder in eine andere zu verschieben.',
			add_group: 'Gruppe hinzufügen',
			group_name: 'Gruppenname',
			group_name_placeholder: 'Gruppe ohne Titel',
			remove_group: 'Gruppe entfernen',
			move_group: 'Gruppe verschieben',
			move_probe: '{{name}} verschieben',
			remove_probe: '{{name}} entfernen',
			add_probe: 'Monitor hinzufügen',
			search_probe: 'Monitor suchen…',
			no_probe_left: 'Kein Monitor mehr verfügbar.',
			empty_group: 'Monitor hierher ziehen oder unten hinzufügen.',
			unknown_probe: 'Gelöschter Monitor',
		},
		validation: {
			title: 'Der Titel ist erforderlich.',
			slug: 'Nur Kleinbuchstaben, Ziffern und einfache Bindestriche verwenden.',
			custom_domain: 'Geben Sie einen Domainnamen ein, z. B. status.example.com.',
			custom_domain_private: 'Eine private Seite kann keine eigene Domain haben.',
		},
		alerts: {
			created: 'Statusseite „{{title}}“ erstellt',
			updated: 'Statusseite „{{title}}“ gespeichert',
			removed: 'Statusseite gelöscht',
		},
	},

	announcements: {
		title: {
			index: 'Ankündigungen',
			create: 'Neue Ankündigung',
			update: 'Ankündigung bearbeiten',
			remove: 'Diese Ankündigung löschen?',
		},
		description: {
			index:
				'Meldungen oben auf Ihren öffentlichen Statusseiten: ein laufendes Problem, geplante Arbeiten, eine Information.',
			remove: '„{{title}}“ verschwindet von den Statusseiten. Das kann nicht rückgängig gemacht werden.',
		},
		severity: {
			INFO: 'Information',
			DEGRADED: 'Eingeschränkt',
			OUTAGE: 'Ausfall',
			MAINTENANCE: 'Wartung',
		},
		state: {
			SCHEDULED: 'Geplant',
			ACTIVE: 'Angezeigt',
			ENDED: 'Beendet',
		},
		actions: {
			create: 'Neue Ankündigung',
			publish: 'Veröffentlichen',
			save: 'Speichern',
			end: 'Beenden',
		},
		form: {
			title: 'Titel',
			title_placeholder: 'Langsame Antworten der API',
			severity: 'Schweregrad',
			body: 'Nachricht',
			body_placeholder: 'Was passiert, wer betroffen ist, was Sie unternehmen.',
			body_description: 'Reiner Text; Zeilenumbrüche bleiben erhalten.',
			starts_at: 'Angezeigt ab',
			starts_at_description: 'In Ihrer Zeitzone. Ein späteres Datum plant sie ein.',
			ends_at: 'Angezeigt bis',
			ends_at_description: 'In Ihrer Zeitzone.',
			has_ends_at: 'Enddatum festlegen',
			has_ends_at_on: 'Die Ankündigung verschwindet an diesem Datum von selbst.',
			has_ends_at_off: 'Kein Enddatum: Die Ankündigung bleibt, bis Sie sie beenden.',
			pages: 'Statusseiten',
			pages_description: 'Die Seiten, auf denen die Ankündigung erscheint.',
			show_on_global: 'Auch auf /status anzeigen',
			show_on_global_description: 'Die eingebaute Seite mit allen Monitoren.',
		},
		validation: {
			title: 'Der Titel ist erforderlich.',
			starts_at: 'Geben Sie an, wann die Ankündigung erscheint.',
			ends_after_start: 'Das Ende muss nach dem Beginn liegen.',
			ends_at_required: 'Wählen Sie, wann die Ankündigung verschwindet, oder deaktivieren Sie das Enddatum.',
			target: 'Wählen Sie mindestens eine Seite oder /status.',
		},
		table: {
			title: 'Ankündigung',
			state: 'Status',
			pages: 'Seiten',
			actions: 'Aktionen',
			severity: 'Schweregrad',
			starts: 'Beginn',
			ends: 'Ende',
			no_end: 'Bis Sie sie beenden',
			no_target: 'Keine Seite mehr',
		},
		empty: {
			title: 'Noch keine Ankündigung',
			description:
				'Veröffentlichen Sie eine, um Ihre Nutzer direkt auf Ihren Statusseiten über ein Problem oder Arbeiten zu informieren.',
		},
		alerts: {
			created: 'Ankündigung „{{title}}“ veröffentlicht',
			updated: 'Ankündigung „{{title}}“ gespeichert',
			ended: 'Ankündigung beendet, sie erscheint nicht mehr auf den Statusseiten',
			removed: 'Ankündigung gelöscht',
			not_started: 'Diese Ankündigung hat noch nicht begonnen: Bearbeiten oder löschen Sie sie.',
		},
		public: {
			current: 'Aktuelle Ankündigungen',
			posted: 'Veröffentlicht am {{date}}',
			until: 'bis {{date}}',
		},
	},

	layout: {
		breadcrumb: {
			monitor: 'Monitor',
		},
		theme: {
			switch_to_light: 'Zum hellen Erscheinungsbild wechseln',
			switch_to_dark: 'Zum dunklen Erscheinungsbild wechseln',
			system: 'System',
			light: 'Hell',
			dark: 'Dunkel',
		},
		language: {
			label: 'Sprache',
			en: 'English',
			fr: 'Français',
			de: 'Deutsch',
			es: 'Español',
		},
		updated: {
			seconds_one: 'Vor {{count}} s aktualisiert',
			seconds_other: 'Vor {{count}} s aktualisiert',
			minutes_one: 'Vor {{count}} Min. aktualisiert',
			minutes_other: 'Vor {{count}} Min. aktualisiert',
		},
		sidebar: {
			groups: {
				monitoring: 'Überwachung',
				configuration: 'Konfiguration',
			},
			ongoing_incidents_one: '{{count}} laufender Vorfall',
			ongoing_incidents_other: '{{count}} laufende Vorfälle',
			monitors: 'Monitore',
			search: {
				placeholder: 'Monitore filtern',
				label: 'Monitore nach Name oder Beschreibung filtern',
				clear: 'Filter zurücksetzen',
				count: '{{visible}} von {{total}}',
				empty: 'Kein Monitor passt zu „{{query}}“.',
			},
			settings: 'Einstellungen',
			logout: 'Abmelden',
			guide: 'Benutzerhandbuch',
			report_issue: 'Problem melden',
			documentation: 'Dokumentation',
			new_tab: '(öffnet in neuem Tab)',
			release_notes: 'Versionshinweise',
			dashboard: 'Übersicht',
			status_page: 'Statusseiten',
			announcements: 'Ankündigungen',
			notifications: 'Benachrichtigungen',
			tags: 'Tags',
			administration: 'Administration',
			incidents: 'Störungen',
			maintenances: 'Wartung',
			new_monitor: 'Neuer Monitor',
		},
	},
	file_dropzone: {
		prompt: 'Datei hierher ziehen oder',
		browse: 'durchsuchen',
		replace: 'Ersetzen',
		remove: 'Datei entfernen',
	},
	backup: {
		tab: 'Sicherung',
		download: {
			title: 'Sicherung herunterladen',
			description:
				'Tags, Monitore, Benachrichtigungskanäle, Wartungen, Statusseiten und Ankündigungen als JSON-Datei. Prüfverlauf, Vorfälle, Benutzer und Einstellungen sind nicht enthalten.',
			plain_label: 'Geheimnisse im Klartext',
			secrets: {
				encrypted:
					'Passwörter, Tokens und Verbindungszeichenfolgen bleiben mit dem Hauptschlüssel verschlüsselt: Die Datei lässt sich nur auf einer Instanz mit demselben ENCRYPTION_MASTER_KEY wiederherstellen. Das gilt auch für Header und Zugangsdaten (Passwort, Token) von HTTP-Monitoren sowie für die Header von Webhooks. Webhook-URLs und -Bodys, HTTP-Anfragekörper und der Basic-Benutzername bleiben im Klartext.',
				plain:
					'Geheimnisse werden im Klartext geschrieben: Die Datei funktioniert auf jeder Instanz, aber wer sie liest, erhält alle Passwörter und Tokens. Bewahren Sie sie wie ein Passwort auf.',
			},
			button: 'Herunterladen',
		},
		restore: {
			title: 'Sicherung wiederherstellen',
			description:
				'Die Datei wird zuerst geprüft: Nichts wird geschrieben, bevor Sie bestätigen. Gültige Elemente werden in einem Schritt wiederhergestellt, ungültige ausgelassen.',
			file: 'Sicherungsdatei',
			file_hint: '.json-Datei, erstellt mit „Sicherung herunterladen“',
			conflict: 'Wenn ein Element bereits existiert',
			conflict_description:
				'Ein Element existiert bereits, wenn es denselben Namen hat (denselben Slug bei einer Statusseite).',
			conflict_strategy: {
				skip: {
					title: 'Vorhandenes behalten',
					description: 'Bereits vorhandene Elemente bleiben unverändert; Links in der Datei verweisen auf sie.',
				},
				rename: {
					title: 'Umbenannte Kopie wiederherstellen',
					description: 'Eine Kopie wird unter neuem Namen angelegt, z. B. „API (2)“ oder „status-2“.',
				},
			},
			analyze: 'Prüfen',
			confirm: '{{count}} Element(e) wiederherstellen',
			restoring: 'Wird wiederhergestellt…',
			invalid_json: 'Diese Datei ist kein gültiges JSON',
			nothing: 'Die Datei enthält nichts wiederherzustellen',
			done: '{{count}} Element(e) wiederhergestellt',
			summary: {
				preview: '{{create}} zu erstellen · {{skip}} übersprungen · {{error}} mit Fehlern',
				done: '{{create}} erstellt · {{skip}} übersprungen · {{error}} mit Fehlern',
			},
			renamed_from: 'Umbenannt von „{{name}}“',
		},
		column: {
			kind: 'Typ',
			name: 'Name',
			result: 'Ergebnis',
		},
		kind: {
			TAG: 'Tag',
			NOTIFICATION: 'Benachrichtigungskanal',
			PROBE: 'Monitor',
			MAINTENANCE: 'Wartung',
			STATUS_PAGE: 'Statusseite',
			ANNOUNCEMENT: 'Ankündigung',
		},
		outcome: {
			preview: {
				CREATE: 'Zu erstellen',
				RENAME: 'Umzubenennen',
				SKIP: 'Übersprungen',
				ERROR: 'Fehler',
			},
			done: {
				CREATE: 'Erstellt',
				RENAME: 'Umbenannt',
				SKIP: 'Übersprungen',
				ERROR: 'Nicht wiederhergestellt',
			},
		},
		issue: {
			MISSING_KEY: 'Name fehlt',
			SECRET_UNREADABLE:
				'Ein Geheimnis wurde mit einem anderen Hauptschlüssel verschlüsselt: Erstellen Sie die Sicherung erneut mit Geheimnissen im Klartext',
			INVALID: '{{detail}}',
			ALREADY_EXISTS: 'Existiert bereits: Das vorhandene wird behalten',
			DUPLICATE_IN_FILE: 'Gleicher Name weiter oben in der Datei: Nur das erste wird wiederhergestellt',
			UNKNOWN_REFERENCE: 'Link ignoriert: {{target}} {{detail}} ist weder in der Datei noch wiederhergestellt',
			PUSH_URL_REGENERATED: 'Eine neue Push-URL wird erzeugt: Aktualisieren Sie die Jobs, die sie aufrufen',
		},
	},
	retention: {
		tab: 'Datenaufbewahrung',
		title: 'Aufbewahrung des Monitor-Verlaufs',
		description:
			'Wie lange Prüfergebnisse aufbewahrt werden. Ältere Ergebnisse werden jede Nacht um 03:30 gelöscht. Jeder Monitor kann diesen Wert überschreiben.',
		label: {
			default: 'Verlauf aufbewahren',
			probe: 'Verlauf aufbewahren',
			custom_days: 'Anzahl der Tage',
		},
		option: {
			inherit: 'Standard ({{value}})',
			forever: 'Unbegrenzt',
			days: '{{count}} Tage',
			custom: 'Benutzerdefiniert…',
		},
		description_probe:
			'Ältere Prüfergebnisse werden jede Nacht gelöscht. Die Uptime-Historie bleibt als stündliche Zusammenfassung erhalten.',
		description_default:
			'Gilt für alle Monitore ohne eigene Aufbewahrung. Gelöscht werden nur die einzelnen Prüfergebnisse: Die Uptime behält ihre gesamte Historie. Mindestens 7 Tage.',
		validation: 'Die Aufbewahrung muss zwischen 7 und 3650 Tagen liegen',
		alerts: {
			updated: 'Aufbewahrung aktualisiert',
		},
		confirm: {
			title: 'Verlauf verkürzen?',
			description:
				'{{count}} Prüfergebnis(se) älter als {{days}} Tage werden bei der nächsten nächtlichen Bereinigung endgültig gelöscht.',
			oldest: 'Ältestes heute aufbewahrtes Ergebnis: {{date}}',
			confirm: 'Verkürzen',
		},
	},
	users: {
		table: {
			user: 'Name',
			email: 'E-Mail',
			role: 'Rolle',
			actions: 'Aktionen',
		},
		tab: 'Benutzer',
		title: {
			reset_password: 'Dieses Passwort zurücksetzen?',
			reset_password_done: 'Temporäres Passwort',
			index: 'Benutzer',
			create: 'Benutzer hinzufügen',
			remove: 'Diesen Benutzer entfernen?',
		},
		description: {
			reset_password: '{{name}} wird überall abgemeldet und muss bei der nächsten Anmeldung ein neues Passwort wählen.',
			reset_password_done:
				'Geben Sie dieses Passwort an {{name}} weiter. Es wird nur einmal angezeigt; bei der Anmeldung wird ein neues verlangt.',
			index:
				'Alle, die sich anmelden können. Admins ändern alles; Benutzer mit Lesezugriff verfolgen die Überwachung, ohne sie zu ändern.',
			create: 'Wählen Sie das Anfangspasswort und geben Sie es selbst weiter. Es kann im Profil geändert werden.',
			remove: '{{name}} wird überall abgemeldet und kann sich nicht mehr anmelden.',
		},
		actions: {
			reset_password: 'Passwort zurücksetzen',
			resetting: 'Wird zurückgesetzt…',
			create: 'Benutzer hinzufügen',
		},
		form: {
			password: 'Anfangspasswort',
			password_description: 'Mindestens 8 Zeichen.',
			role: 'Rolle',
		},
		role: {
			ADMIN: 'Admin',
			VIEWER: 'Nur Lesen',
		},
		role_description: {
			ADMIN: 'Voller Zugriff, einschließlich Benutzerverwaltung.',
			VIEWER: 'Sieht Monitore, Vorfälle und Statusseiten; ändert nur das eigene Profil.',
		},
		you: 'Sie',
		reset_pending: 'Zurücksetzung ausstehend',
		reset_pending_hint: 'Hat noch kein neues Passwort gewählt',
		alerts: {
			created: '{{name}} hinzugefügt',
			removed: 'Benutzer entfernt',
		},
		errors: {
			own_password: 'Ändern Sie Ihr eigenes Passwort in Ihrem Profil.',
			last_admin: 'Die Instanz braucht mindestens einen Admin.',
			own_account: 'Sie können sich nicht selbst entfernen.',
			email_already_used: 'Diese E-Mail-Adresse wird bereits von einem Konto verwendet.',
			read_only: 'Ihr Konto hat nur Lesezugriff: Bitten Sie einen Admin um diese Änderung.',
		},
		read_only: {
			title: 'Nur Lesezugriff',
			description: 'Sie sehen alles; für Änderungen wenden Sie sich an einen Admin.',
		},
	},
	password_confirmation: {
		title: 'Passwort bestätigen',
		description:
			'Dies ist eine sensible Aktion: Geben Sie Ihr Passwort ein, um fortzufahren. Auf diesem Gerät wird es 15 Minuten lang nicht erneut abgefragt.',
		confirm: 'Bestätigen',
		confirming: 'Wird geprüft…',
		required: 'Bestätigen Sie Ihr Passwort, um fortzufahren.',
	},
	two_factor: {
		tab: '2FA',
		title: 'Zwei-Faktor-Authentifizierung',
		description:
			'Bei jeder Anmeldung einen Code aus einer Authenticator-App abfragen (Bitwarden, Aegis, 1Password, Google Authenticator…).',
		status: {
			on: 'Aktiv',
			off: 'Inaktiv',
			enabled_since: 'Aktiv seit {{date}}.',
			codes_remaining_one: '{{count}} Wiederherstellungscode übrig.',
			codes_remaining_other: '{{count}} Wiederherstellungscodes übrig.',
		},
		setup: {
			intro: 'Selbst mit Ihrem Passwort kann sich niemand ohne den 6-stelligen Code Ihrer App anmelden.',
			start: 'Aktivieren',
			starting: 'Wird vorbereitet…',
			qr_alt: 'QR-Code, um das Konto zu einer Authenticator-App hinzuzufügen',
			scan: 'Scannen Sie diesen QR-Code mit Ihrer Authenticator-App.',
			bitwarden_hint:
				'Mit Bitwarden: Bearbeiten Sie den Zugangsdaten-Eintrag dieser Seite und scannen Sie den QR-Code oder fügen Sie den Schlüssel unten in das Feld „Authentifizierungsschlüssel (TOTP)“ ein. Bitwarden füllt den Code dann bei der Anmeldung aus.',
			manual_key: 'Schlüssel für die manuelle Eingabe',
			code_label: 'Code aus der App',
			code_hint: 'Geben Sie zur Bestätigung den 6-stelligen Code aus der App ein.',
			confirm: 'Bestätigen und aktivieren',
			confirming: 'Wird geprüft…',
		},
		recovery: {
			title: 'Ihre Wiederherstellungscodes',
			description:
				'Jeder Code funktioniert einmal, falls Sie keinen Zugriff mehr auf Ihre App haben. Bewahren Sie sie sicher auf: Sie werden nicht erneut angezeigt.',
			copy_all: 'Alle kopieren',
			done: 'Ich habe meine Codes gespeichert',
			file_header: 'Uptime-Kotlin-Wiederherstellungscodes ({{host}}). Jeder Code funktioniert einmal.',
			regenerate: 'Neue Wiederherstellungscodes',
			regenerate_title: 'Neue Wiederherstellungscodes',
			regenerate_description:
				'Die aktuellen Codes funktionieren dann nicht mehr. Geben Sie einen Code aus Ihrer App ein.',
			regenerating: 'Wird erzeugt…',
		},
		disable: {
			button: 'Deaktivieren',
			title: 'Zwei-Faktor-Authentifizierung deaktivieren',
			description: 'Zur Anmeldung genügt dann wieder Ihr Passwort.',
			code_label: 'Code aus der App oder Wiederherstellungscode',
			confirm: 'Deaktivieren',
			disabling: 'Wird deaktiviert…',
		},
		login: {
			title: 'Zwei-Faktor-Authentifizierung',
			description: 'Geben Sie den 6-stelligen Code aus Ihrer Authenticator-App ein.',
			recovery_description: 'Geben Sie einen Ihrer Wiederherstellungscodes ein. Er funktioniert danach nicht mehr.',
			code_label: 'Code',
			code_hint: 'Bitwarden kann ihn für Sie ausfüllen.',
			recovery_label: 'Wiederherstellungscode',
			use_recovery: 'Wiederherstellungscode verwenden',
			use_app: 'Code aus der App verwenden',
			verify: 'Prüfen',
			verifying: 'Wird geprüft…',
			back: 'Zurück zur Anmeldung',
		},
		alerts: {
			disabled: 'Zwei-Faktor-Authentifizierung deaktiviert.',
		},
		errors: {
			challenge_invalid: 'Diese Anmeldung ist abgelaufen. Geben Sie Ihr Passwort erneut ein.',
			invalid_code: 'Ungültiger Code. Wenn Sie ihn gerade verwendet haben, warten Sie auf den nächsten.',
			code_already_used: 'Dieser Code wurde gerade verwendet. Warten Sie auf den nächsten in Ihrer App.',
			too_many_attempts: 'Zu viele ungültige Codes. Warten Sie 15 Minuten und melden Sie sich erneut an.',
			already_enabled: 'Die Zwei-Faktor-Authentifizierung ist bereits aktiv.',
			setup_required: 'Starten Sie die Einrichtung erneut.',
			not_enabled: 'Die Zwei-Faktor-Authentifizierung ist nicht aktiv.',
			own: 'Deaktivieren Sie Ihre eigene Zwei-Faktor-Authentifizierung in Ihrem Profil.',
			invalid_current_password: 'Das aktuelle Passwort ist falsch.',
		},
		admin: {
			badge: '2FA',
			badge_hint: 'Zwei-Faktor-Authentifizierung aktiv',
			disable: 'Zwei-Faktor-Authentifizierung deaktivieren',
			disable_confirm: 'Deaktivieren',
			disable_title: 'Zwei-Faktor-Authentifizierung deaktivieren?',
			disable_description:
				'{{name}} meldet sich dann nur mit dem Passwort an und kann sie im Profil wieder aktivieren. Für den Fall, dass App und Wiederherstellungscodes verloren sind.',
			disabled: 'Zwei-Faktor-Authentifizierung deaktiviert.',
		},
	},
};

export default de;
