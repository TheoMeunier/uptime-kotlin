import type en from '@/lang/en.ts';

// Typé sur `en` : une clé manquante ou en trop est une erreur de compilation.
const fr: typeof en = {
	clipboard: {
		copy: 'Copier',
		copied: 'Copié',
		failed: 'Impossible de copier dans le presse-papiers',
	},
	datetime_picker: {
		pick_date: 'Choisir une date',
		time: 'Heure',
		hours: 'Heures',
		minutes: 'Minutes',
		period: 'Matin ou après-midi',
	},
	errors: {
		chunk: {
			title: 'Une nouvelle version est disponible',
			reloading: 'Uptime Kotlin a été mis à jour depuis l’ouverture de cet onglet. Rechargement de la page…',
			stalled: 'Impossible de charger la nouvelle version. Vérifiez votre connexion, puis rechargez la page.',
		},
		crash: {
			title: 'Une erreur est survenue',
			description:
				'Cette page a rencontré une erreur inattendue. Un rechargement suffit en général ; sinon, revenez au tableau de bord.',
			details: 'Détails techniques',
		},
		actions: {
			reload: 'Recharger',
			dashboard: 'Retour au tableau de bord',
			report: 'Signaler ce bug',
			status: 'Voir le statut global',
		},
		not_found: {
			title: 'Page introuvable',
			description: 'Cette adresse ne correspond à aucune page. Vérifiez le lien, ou revenez au tableau de bord.',
		},
		load: {
			title: 'Impossible de charger ces données',
			description: 'L’API n’a pas répondu. Elle redémarre peut-être, ou elle est injoignable depuis votre navigateur.',
		},
	},

	unsaved_changes: {
		title: 'Quitter sans enregistrer ?',
		description:
			'Vos modifications de ce formulaire n’ont pas été enregistrées. Elles seront perdues si vous quittez cette page.',
		stay: 'Continuer l’édition',
		leave: 'Quitter sans enregistrer',
	},

	app: {
		loading: 'Chargement d’Uptime Kotlin',
		loading_short: 'Chargement…',
	},

	status: {
		healthy: 'Opérationnel',
		degraded: 'Dégradé',
		retrying: 'Nouvelle tentative',
		unhealthy: 'En échec',
		paused: 'En pause',
	},

	form: {
		label: {
			help: 'Aide',
			full_name: 'Nom complet',
			email: 'Adresse e-mail',
			password: 'Mot de passe',
			confirmation_password: 'Confirmation du mot de passe',
			starttls: 'StartTLS',
			webhook_url: 'URL du webhook',
			name: 'Nom {{ entity }}',
			description: 'Description',
			hostname: 'Nom d’hôte',
			port: 'Port',
			username: 'Nom d’utilisateur',
			address_from: 'Expéditeur',
			address_to: 'Destinataire',
			section_smtp_server: 'Serveur SMTP',
			section_authentication: 'Authentification',
			section_addresses: 'Expéditeur et destinataires',
			see_documentation: 'Voir la documentation',
			host: 'Hôte',
			url: 'URL',
			enabled: 'Activé',
			method: 'Méthode',
			bot_name: 'Nom du bot',
			bot_token: 'Jeton du bot',
			chat_id: 'ID du chat',
			message_thread_id: 'ID du sujet (facultatif)',
			server_url: 'URL du serveur',
			topic: 'Sujet (topic)',
			access_token: 'Jeton d’accès (facultatif)',
			remove_access_token: 'Supprimer le jeton d’accès',
			app_token: 'Jeton d’application',
			routing_key: 'Clé d’intégration',
			homeserver_url: 'URL du homeserver',
			matrix_access_token: 'Jeton d’accès',
			room_id: 'Identifiant du salon',
			severity: 'Gravité',
			mattermost_channel: 'Canal (facultatif)',
			pushover_user_key: 'Clé utilisateur ou de groupe',
			pushover_priority: 'Priorité de l’alerte',
			pushover_retry_seconds: 'Répéter toutes les (secondes)',
			pushover_expire_seconds: 'Répéter pendant (secondes)',
			web_push: 'Notifications du navigateur',
			webhook_headers: 'En-têtes (facultatif)',
			webhook_body: 'Corps (facultatif)',
		},
		option: {
			pushover_normal: 'Normale',
			pushover_high: 'Haute (ignore les heures calmes)',
			pushover_emergency: 'Urgence (répétée jusqu’à l’acquittement)',
		},
		placeholder: {
			email: 'jean.dupont@exemple.com',
			password: '********',
			mailer_url: 'smtp.exemple.com',
			full_name: 'Jean Dupont',
			admin_email: 'admin@uptime-kotlin.com',
			bot_name: 'Uptime Kotlin',
		},
		description: {
			smtp_security: 'Quel protocole choisir ?',
			smtp_username: 'Laissez vide pour un serveur sans authentification, comme un relais interne.',
			bot_token:
				'Fourni par @BotFather lors de la création du bot. En modification, laissez vide pour garder le jeton actuel.',
			chat_id: 'ID numérique (négatif pour un groupe ou un canal) ou @nomducanal. Le bot doit être membre du chat.',
			message_thread_id: 'Pour poster dans un sujet précis d’un groupe à sujets.',
			server_url: 'https://ntfy.sh, ou l’adresse de votre serveur ntfy auto-hébergé.',
			topic: 'Lettres, chiffres, - et _. Sur ntfy.sh, un sujet est public : choisissez un nom difficile à deviner.',
			access_token:
				'Uniquement pour un sujet protégé (jeton tk_…). En modification, laissez vide pour garder le jeton actuel.',
			gotify_server_url:
				'L’adresse du serveur, sans /message. Derrière un reverse proxy, incluez son chemin (ex. https://exemple.com/gotify).',
			app_token: 'Créé dans l’onglet Apps de Gotify. En modification, laissez vide pour garder le jeton actuel.',
			homeserver_url:
				'Adresse du homeserver qui héberge le compte bot (ex. https://matrix.org). Derrière un reverse proxy, incluez son chemin.',
			matrix_access_token:
				'Jeton d’accès du compte bot (Paramètres → Aide et à propos dans Element, ou l’API de connexion). En modification, laissez vide pour garder le jeton actuel.',
			room_id:
				'Identifiant interne du salon (!…:serveur, dans Paramètres → Avancé sous Element), pas un alias. Le bot doit avoir rejoint le salon. Les salons chiffrés de bout en bout ne sont pas pris en charge : utilisez un salon non chiffré.',
			routing_key:
				'Clé d’intégration Events API v2 d’un service PagerDuty (onglet Integrations). En modification, laissez vide pour garder la clé actuelle.',
			severity:
				'Gravité de l’alerte ouverte quand une sonde tombe (critical par défaut). Le test ouvre une alerte info et la résout aussitôt.',
			mattermost_webhook_url: 'Créé dans Mattermost, sous Intégrations → Webhooks entrants.',
			mattermost_channel:
				'Nom du canal tel qu’il apparaît dans son URL, ou @utilisateur. Laissez vide pour utiliser le canal du webhook.',
			mattermost_username:
				'Affiché seulement si Mattermost autorise les intégrations à remplacer les noms d’utilisateur. Pour le logo, autorisez aussi les photos de profil (Console système → Gestion des intégrations).',
			pushover_app_token:
				'Créé dans « Your Applications » sur pushover.net. En modification, laissez vide pour garder le jeton actuel.',
			pushover_user_key:
				'Affichée sur votre tableau de bord pushover.net. En modification, laissez vide pour garder la clé actuelle.',
			pushover_priority:
				'Utilisée quand une sonde tombe. Une urgence s’arrête dès que la sonde est rétablie. Les autres messages et le test partent en priorité normale.',
			pushover_expire_seconds:
				'10800 (3 heures) au maximum. Pushover s’arrête aussi après 50 rappels, soit environ 50 minutes à raison d’un toutes les 60 secondes.',
			web_push:
				'Des notifications natives dans les navigateurs ci-dessous, même onglet fermé. Ajoutez chaque navigateur ou appareil à prévenir.',
			webhook_url: 'Les variables listées sous le corps marchent aussi ici ; leurs valeurs sont encodées pour une URL.',
			webhook_headers:
				'Les valeurs sont chiffrées en base : mettez les jetons ici plutôt que dans le corps. Content-Type vaut application/json si vous ne le précisez pas.',
			webhook_body:
				'Laissez vide pour envoyer le JSON par défaut (rien avec GET). Les valeurs sont échappées selon le Content-Type. Variables :',
			webhook_sections:
				'Texte envoyé seulement pour un problème, ou seulement pour un rétablissement (et pour le test) :',
			password: 'Au moins 8 caractères',
		},
		webhook_headers: {
			name: 'Nom de l’en-tête',
			value: 'Valeur de l’en-tête',
			add: 'Ajouter un en-tête',
			remove: 'Retirer l’en-tête',
		},
		web_push: {
			subscribe: 'Ajouter ce navigateur',
			subscribing: 'En attente de votre autorisation…',
			this_browser: 'Ce navigateur',
			empty: 'Aucun navigateur pour l’instant.',
			remove: 'Retirer ce navigateur',
			label_placeholder: 'Nom de ce navigateur',
			insecure: 'Les notifications du navigateur exigent une interface servie en HTTPS (ou sur localhost).',
			unsupported: 'Ce navigateur ne prend pas en charge les notifications push.',
			denied:
				'Les notifications sont bloquées pour ce site : autorisez-les dans les réglages du navigateur, puis rechargez la page.',
			failed: 'Impossible d’abonner ce navigateur. Réessayez, ou vérifiez que le serveur est joignable.',
			os_hint:
				'Rien ne s’affiche ? Vérifiez que le système autorise les notifications de ce navigateur (sur macOS : Réglages Système › Notifications) et que le mode Concentration est coupé. Le test est envoyé à ce navigateur uniquement.',
		},
	},

	button: {
		login: 'Se connecter',
		retry: 'Réessayer',
		close: 'Fermer',
		cancel: 'Annuler',
		download: 'Télécharger',
		loading: 'Connexion…',
		exporting: 'Export en cours…',
		create: 'Créer {{entity}}',
		update: 'Modifier {{entity}}',
		remove: 'Supprimer {{entity}}',
		purge: 'Purger',
		removing: 'Suppression…',
		purging: 'Purge…',
		saving: 'Enregistrement…',
		save: 'Enregistrer {{entity}}',
		test: 'Tester {{entity}}',

		actions: {
			pause: 'Mettre en pause',
			resume: 'Reprendre',
			remove: 'Supprimer',
			edit: 'Modifier',
			export_csv: 'Exporter en CSV',
			more: 'Plus d’actions',
			check_now: 'Vérifier maintenant',
			purge_logs: 'Purger les journaux',
			duplicate: 'Dupliquer',
		},
	},

	entity: {
		monitor: 'la sonde',
		notification: 'la notification',
		profile: 'le profil',
		maintenance: 'la fenêtre de maintenance',
		first_account: 'le premier compte',
	},

	validation: {
		summary: 'Corrigez ces points avant d’enregistrer :',
		passwords_mismatch: 'Les mots de passe ne correspondent pas',
		password_must_differ: 'Le nouveau mot de passe doit être différent de l’actuel',
		password_required: 'Le mot de passe est obligatoire',
		smtp_username_required: 'Un mot de passe demande un identifiant',
		alert_repeat_seconds: 'Utilisez 0 pour désactiver, ou au moins 60 secondes',
		timeout_interval: 'Le délai d’expiration doit être inférieur à l’intervalle',
		recurrence_until_after_start: 'La récurrence doit se terminer après sa première occurrence',
		telegram_bot_token: 'Jeton invalide (format attendu : 123456789:AAH…)',
		telegram_chat_id: 'ID de chat invalide (nombre ou @nomducanal)',
		ntfy_topic: 'Sujet invalide (lettres, chiffres, - et _, 64 caractères max.)',
		gotify_app_token: 'Jeton d’application requis',
		pagerduty_routing_key: 'Clé d’intégration requise',
		matrix_room_id: 'Identifiant de salon invalide (attendu : !abcdef:example.org)',
		matrix_access_token: 'Jeton d’accès requis',
		mattermost_channel: 'Canal invalide (son nom dans l’URL, comme town-square, ou @utilisateur)',
		pushover_key: '30 lettres et chiffres attendus',
		web_push_subscription: 'Ajoutez au moins un navigateur',
		webhook_headers:
			'En-tête invalide : vérifiez les noms (Host et Content-Length sont interdits) et n’utilisez pas d’accents',
		hostname: 'Nom d’hôte ou adresse IP invalide (ex. smtp.gmail.com)',
		mqtt_topic: 'Les jokers (+, #) et les topics commençant par $ ne sont pas autorisés',
		mqtt_url: 'Utilisez le format [mqtt,mqtts,ws,wss]://hôte',
		udp_hex: 'Saisissez des octets hexadécimaux complets, par exemple 1b 00 ff',
		snmp_oid: 'Saisissez un OID numérique, par exemple 1.3.6.1.2.1.1.3.0',
		snmp_expected_value: 'Valeur attendue requise pour cette condition',
		snmp_expected_number: 'Cette condition nécessite un nombre',
		snmp_community: 'Communauté requise',
		snmp_username: 'Utilisateur SNMPv3 requis',
		snmp_password: 'Au moins 8 caractères',
		snmp_privacy_requires_auth: 'Le chiffrement nécessite un protocole d’authentification',
		sftp_password_required: 'Le mot de passe est obligatoire',
		sftp_private_key_required: 'La clé privée est obligatoire',
		email_list: 'Liste d’adresses e-mail invalide (séparez les adresses par des virgules)',
	},

	select: {
		placeholder: 'Sélectionner',
		empty: 'Aucun résultat.',
	},

	pages: {
		status_page: {
			powered_by: 'Propulsé par',
			uptime: {
				state: {
					up: 'Opérationnel',
					degraded: 'Dégradé',
					down: 'Panne',
					maintenance: 'Maintenance',
					nodata: 'Pas de données',
				},
				checks_one: 'sur {{count}} check',
				checks_other: 'sur {{count}} checks',
				failures_one: '{{count}} check en échec',
				failures_other: '{{count}} checks en échec',
				degraded_checks_one: '{{count}} check dégradé',
				degraded_checks_other: '{{count}} checks dégradés',
				maintenance_one: '{{count}} check pendant une maintenance',
				maintenance_other: '{{count}} checks pendant une maintenance',
				ago_hours_one: 'Il y a {{count}} heure',
				ago_hours_other: 'Il y a {{count}} heures',
				ago_days_one: 'Il y a {{count}} jour',
				ago_days_other: 'Il y a {{count}} jours',
				today: 'Aujourd’hui',
				no_data: 'Pas de données',
				label: 'de disponibilité',
			},
			title: 'Tableau de santé',
			subtitle: 'Supervision de l’infrastructure en temps réel',
			description: {
				last_update: 'Dernière mise à jour : ',
				automatic_refresh: 'Rafraîchissement auto',
			},
			uptime_30d: 'Disponibilité sur 30 jours',
			down_for: 'Hors service depuis {{duration}}',
			planned_downtime: '{{duration}} planifiées',
			verdict: {
				operational_one: 'Tous les systèmes sont opérationnels',
				operational_other: 'Les {{count}} services sont opérationnels',
				degraded_one: '1 service sur {{total}} est dégradé',
				degraded_other: '{{count}} services sur {{total}} sont dégradés',
				down_one: '1 service sur {{total}} rencontre un incident',
				down_other: '{{count}} services sur {{total}} rencontrent un incident',
				maintenance_one: '1 service en maintenance',
				maintenance_other: '{{count}} services en maintenance',
			},
			layout: {
				label: 'Affichage',
				grid: 'Grille',
				list: 'Liste',
				columns: {
					service: 'Service',
				},
			},
			not_found: {
				title: 'Page de statut introuvable',
				description: 'Aucune page de statut n’est publiée à l’adresse /status/{{slug}}.',
				description_global: 'Aucune page de status publique n’est disponible à cette adresse.',
			},
			empty: {
				title: 'Aucune sonde pour l’instant',
				description: 'Ajoutez une sonde pour commencer à surveiller votre infrastructure.',
			},
		},
		login: {
			title: 'Connexion à votre compte',
			description: 'Saisissez vos identifiants pour vous connecter.',
			forgot: 'Mot de passe oublié ? Demandez à un admin de le réinitialiser.',
		},
		change_password: {
			title: 'Choisissez un nouveau mot de passe',
			description: 'Votre mot de passe a été réinitialisé. Choisissez le vôtre pour continuer.',
			temporary: 'Mot de passe temporaire',
			submit: 'Enregistrer et continuer',
			sign_out: 'Se déconnecter',
			required: 'Changez votre mot de passe pour continuer.',
		},
	},

	notifications: {
		table: {
			name: 'Nom',
			type: 'Type',
			created_at: 'Créée le',
			actions: 'Actions',
		},
		title: {
			create: 'Créer une notification',
			update: 'Modifier la notification',
			remove: 'Supprimer la notification',
			notifications: 'Notifications',
		},
		description: {
			settings: 'Gérez vos notifications',
			remove: 'Cette action est irréversible. Toutes les données associées seront définitivement supprimées',
		},
		empty: {
			title: 'Aucun canal de notification pour l’instant',
			description: 'Créez-en un pour être alerté quand une sonde tombe.',
		},
		type_group: {
			chat: 'Messageries d’équipe',
			push: 'Notifications push',
			other: 'E-mail & webhook',
		},
		label: {
			is_default: 'Par défaut',
			set_as_default: 'Utiliser cette notification par défaut',
			type_notification: 'Type de notification',
			notification_name: 'Nom de la notification',
		},
		placeholder: {
			notification_name: 'Alertes {{ type }}',
		},
		alerts: {
			invalid: 'Certains champs sont invalides : vérifiez le formulaire.',
			create: 'Notification {{ data }} créée',
			update: 'Notification {{ data }} mise à jour',
			remove: 'Notification supprimée',
			testing: {
				success: 'Notification testée avec succès',
				error: 'Erreur lors du test de la notification',
			},
		},
	},

	monitors: {
		protocol_group: {
			network: 'Web et réseau',
			database: 'Bases de données',
			messaging: 'Messagerie et courriel',
			containers: 'Conteneurs',
			jobs: 'Jobs et crons',
		},

		push: {
			title: 'URL de push',
			description: 'Appelez cette URL à la fin de votre job. Sans appel dans les temps, la sonde passe en panne.',
			token_hidden:
				'Seuls les administrateurs voient l’URL de push : elle suffit pour déclarer la sonde en ligne ou en panne.',
			schedule_description:
				'Votre job appelle l’URL de la sonde ; rien n’est contacté d’ici. Sans appel pendant {{ deadline }}, la sonde passe en panne. L’échéance est vérifiée chaque minute.',
			equals: '≈ {{ duration }}',
			check_description: 'Échéance vérifiée chaque minute',
			never: 'Aucun appel reçu pour l’instant.',
			example_cron: 'Tâche cron',
			example_failure: 'Signaler un échec',
			regenerate: 'Nouvelle URL',
			regenerate_title: 'Générer une nouvelle URL ?',
			regenerate_description:
				'L’URL actuelle cesse immédiatement de fonctionner. Tous les jobs qui l’appellent doivent être mis à jour, sinon la sonde passera en panne.',
			regenerated: 'Nouvelle URL de push générée',
			last_call: 'Dernier appel',
			expected_every: 'Attendu toutes les',
			grace: '+ {{ grace }} de marge',
			calls_received: 'Appels reçus',
			just_now: 'À l’instant',
			ago: 'Il y a {{ duration }}',
			never_short: 'Jamais',
			failure_reported: 'échec signalé',
			examples: 'Exemples d’intégration',
		},

		section: {
			target: 'Quoi surveiller',
			advanced: 'Options avancées',
			advanced_description:
				'Les valeurs par défaut conviennent à la plupart des sondes. Ouvrez pour affiner la vérification.',
			schedule: 'Planification',
			schedule_description:
				'À quelle fréquence la sonde s’exécute, et comment elle réessaie avant de lever une alerte.',
			schedule_check: 'Vérification',
			schedule_check_description:
				'Une vérification à chaque intervalle, abandonnée si aucune réponse n’arrive dans le délai.',
			schedule_retry: 'En cas d’échec',
			schedule_retry_description:
				'Nouvelles tentatives, et temps entre chacune, avant de marquer le service hors service et de notifier.',
			unit_seconds: 's',
			unit_times: 'fois',
			settings: 'Paramètres',
			notifications_description: 'Canaux alertés quand cette sonde tombe.',
		},

		duplicate: {
			copy_name: '{{name}} (copie)',
			description:
				'Copie de {{name}}. Ajustez la cible avant d’enregistrer : rien n’est créé tant que vous ne l’avez pas fait.',
		},

		title: {
			create: 'Créer une sonde',
			update: 'Modifier la sonde',
			remove: 'Supprimer la sonde',
			purge_logs: 'Purger les journaux de la sonde',
			pause: 'Mettre cette sonde en pause ?',
			resume: 'Reprendre cette sonde ?',
			final_hour: 'Dernière heure',
			http_request_assertions: 'Requête HTTP et assertions',
			duplicate: 'Dupliquer la sonde',
		},
		label: {
			period_seconds: 'Fréquence attendue',
			grace_seconds: 'Marge de tolérance',
			http_method: 'Méthode HTTP',
			follow_redirects: 'Suivre les redirections',
			max_latency_ms: 'Latence maximale (ms)',
			tls_expiry_warning_days: 'Seuil d’alerte d’expiration TLS (jours)',
			request_body: 'Corps de la requête',
			request_headers_json: 'En-têtes de la requête (objet JSON)',
			authentication: 'Authentification',
			assertions_json: 'Assertions (tableau JSON)',
			scenario_steps_json: 'Étapes du scénario (tableau JSON, facultatif)',
			tcp_host: 'Hôte TCP',
			tcp_port: 'Port TCP',
			udp_hostname: 'Hôte / adresse IP',
			udp_port: 'Port UDP',
			udp_format: 'Format des données',
			udp_payload: 'Données à envoyer (facultatif)',
			udp_require_response: 'Exiger une réponse',
			udp_expected_response: 'Réponse attendue (facultatif)',
			dns_server: 'Serveur DNS',
			dns_port: 'Port DNS',
			notification_certificate: 'Notification d’expiration du certificat',
			ignore_certificate_errors: 'Ignorer les erreurs TLS / SSL pour les sites HTTPS',
			websocket_url: 'URL WebSocket',
			websocket_subprotocol: 'Sous-protocole (facultatif)',
			websocket_ignore_certificate_errors: 'Ignorer les erreurs TLS / SSL des URL wss://',
			docker_container_name: 'Nom ou ID du conteneur',
			docker_host: 'Hôte Docker',
			docker_service_name: 'Nom ou ID du service',
			docker_min_available_percent: 'Réplicas disponibles minimum (%)',
			http_code_allowed: 'Codes de statut acceptés',
			dns_record: 'Enregistrement DNS',
			ping_ip: 'Nom d’hôte / adresse IP',
			ping_heartbeat_interval: 'Intervalle de battement',
			ping_max_packet: 'Perte de paquets maximale',
			ping_size: 'Taille des paquets',
			ping_delay: 'Délai entre deux pings (ms)',
			postgresql_connection_string: 'Chaîne de connexion PostgreSQL',
			postgresql_query: 'Requête',
			sqlserver_connection_string: 'Chaîne de connexion Microsoft SQL Server',
			sqlserver_query: 'Requête',
			mysql_connection_string: 'Chaîne de connexion MySQL/MariaDB',
			mysql_query: 'Requête',
			redis_connection_string: 'Chaîne de connexion Redis',
			redis_command: 'Commande',
			mongodb_connection_string: 'Chaîne de connexion MongoDB',
			mongodb_command: 'Commande (document JSON)',
			oracle_connection_string: 'Chaîne de connexion Oracle',
			oracle_query: 'Requête',
			smtp_hostname: 'Nom d’hôte / adresse IP',
			smtp_port: 'Port',
			smtp_security: 'Sécurité SMTP',
			kafka_brokers: 'Brokers Kafka',
			kafka_topic: 'Nom du topic Kafka',
			kafka_message: 'Message du producteur Kafka',
			kafka_ssl: 'Activer SSL pour Kafka',
			kafka_auto_topic_creation: 'Activer la création automatique de topic Kafka',
			rabbitmq_management_nodes: 'Nœuds de management RabbitMQ',
			rabbitmq_username: 'Nom d’utilisateur RabbitMQ',
			rabbitmq_password: 'Mot de passe RabbitMQ',
			mqtt_url: 'URL du broker',
			mqtt_username: 'Nom d’utilisateur (facultatif)',
			mqtt_password: 'Mot de passe (facultatif)',
			mqtt_topic: 'Topic de test (facultatif)',
			mqtt_client_id: 'Identifiant client (facultatif)',
			mqtt_ignore_certificate_errors: 'Ignorer les erreurs de certificat TLS / SSL (mqtts://, wss://)',
			snmp_host: 'Hôte / adresse IP',
			snmp_port: 'Port',
			snmp_version: 'Version SNMP',
			snmp_community: 'Communauté',
			snmp_username: 'Utilisateur SNMPv3',
			snmp_auth_protocol: 'Protocole d’authentification',
			snmp_auth_password: 'Mot de passe d’authentification',
			snmp_priv_protocol: 'Protocole de chiffrement',
			snmp_priv_password: 'Mot de passe de chiffrement',
			sftp_hostname: 'Nom d’hôte / adresse IP',
			sftp_port: 'Port',
			sftp_username: 'Utilisateur',
			sftp_auth_method: 'Authentification',
			sftp_password: 'Mot de passe',
			sftp_private_key: 'Clé privée',
			sftp_private_key_passphrase: 'Phrase de passe de la clé (facultatif)',
			sftp_host_key_fingerprint: 'Empreinte de la clé d’hôte (facultatif)',
			sftp_path: 'Fichier ou dossier à vérifier (facultatif)',
			snmp_oid: 'OID',
			snmp_condition: 'Condition',
			snmp_expected_value: 'Valeur attendue',
			protocol: 'Protocole de la sonde',
			interval: 'Intervalle',
			timeout: 'Délai d’expiration',
			name_monitor: 'Nom de la sonde',
			retry: 'Tentatives',
			interval_retry: 'Espacement',
			alert_repeat_seconds: 'Renvoyer l’alerte toutes les (s)',
			notifications: 'Notifications',
			remove_confirmation: 'Confirmez le nom de la sonde',
		},
		tls: {
			expired: 'Certificat expiré depuis {{days}} j',
			expires_in: 'Certificat expirant dans {{days}} j',
			expires_today: 'Certificat expirant aujourd’hui',
			valid_for: 'Certificat valide {{days}} j',
			expires_on: 'Expire le {{date}}',
			checked_at: 'Dernière lecture {{date}}',
		},
		uptime: {
			h24: 'Disponibilité 24 h',
			d7: 'Disponibilité 7 j',
			d30: 'Disponibilité 30 j',
		},
		latency: {
			current: 'Actuelle',
			average: 'Moyenne',
			max_peak: 'Pic maximal',
			min: 'Minimale',
		},
		tabs: {
			logs: 'Journal',
			incidents: 'Incidents',
		},

		chart: {
			title: 'Temps de réponse',
			response_time: 'Temps de réponse (ms)',
			average_reference: 'moy. {{value}} ms',
			select_range: 'Choisir la période',
			loading: 'Chargement du graphique…',
			empty: 'Aucune donnée sur la période sélectionnée',
		},
		logs: {
			column: {
				date: 'Date',
				status: 'Statut',
				response_time: 'Temps de réponse',
				message: 'Message',
			},
			title: 'Journaux de supervision',
			description: 'Activité récente de la sonde',
			filter_all: 'Tous',
			filter_success: 'Succès',
			filter_degraded: 'Dégradés',
			filter_errors: 'Erreurs',
			no_message: 'Aucun message',
			empty_filter: 'Aucun journal pour ce filtre',
			showing: '{{count}} sur {{total}} affichés — faites défiler pour la suite',
		},
		description: {
			authentication_optional: 'Facultatif. Choisissez Basic ou Bearer uniquement si c’est nécessaire.',
			remove_confirmation: 'Saisissez exactement cette valeur pour autoriser la suppression :',
			max_latency_ms:
				'La vérification échoue si la réponse est plus lente. Entre 1 et 5000 ms, le client HTTP expirant au bout de 5 s. Laissez vide pour désactiver le seuil.',
			remove: 'Cette action est irréversible. Toutes les données associées seront définitivement supprimées',
			check_now_disabled: 'Reprenez cette sonde pour lancer une vérification.',
			purge_logs:
				'Cela supprimera définitivement le détail des checks de cette sonde. Son historique d’uptime est conservé.',
			dns_server: 'Cloudflare est le serveur par défaut. Vous pouvez changer de résolveur à tout moment.',
			websocket_subprotocol: 'Envoyé dans Sec-WebSocket-Protocol. Le serveur doit l’accepter, sinon la sonde échoue.',
			docker_host:
				'unix:///var/run/docker.sock pour le moteur local, ou tcp://hôte:2375 (par exemple un docker-socket-proxy en lecture seule). Le worker doit y avoir accès.',
			docker_service_host:
				'Doit viser un nœud manager du Swarm : unix:///var/run/docker.sock sur un manager, ou tcp://hôte:2375 (par exemple docker-socket-proxy avec SERVICES=1 et TASKS=1).',
			docker_min_available_percent:
				"Part des réplicas désirées qui doivent tourner pour que le service soit considéré disponible. 100 = toutes les réplicas (le moniteur est UP ou DOWN). En dessous de 100, un service partiellement lancé passe en dégradé : affiché en orange et notifié, mais toujours compté comme disponible dans l'uptime.",
			dns_port: 'Port du serveur DNS. 53 par défaut. Vous pouvez le changer à tout moment.',
			smtp_security:
				'« SMTPS » teste le SMTP/TLS implicite ; « Ignorer TLS » se connecte en clair ; « STARTTLS » se connecte, envoie STARTTLS et vérifie le certificat du serveur. Aucune de ces vérifications n’envoie de courriel.',
			rabbitmq_management_nodes:
				'Saisissez les URL des nœuds de management RabbitMQ, protocole et port compris, séparées par des virgules. Exemple : https://node1.rabbitmq.com:15672',
			mqtt_url:
				'Format : [mqtt,mqtts,ws,wss]://hôte[:port][/chemin]. Ports par défaut : 1883 (mqtt), 8883 (mqtts), 80 (ws), 443 (wss). En WebSocket, ajoutez le chemin si le broker en attend un, par exemple wss://broker.example.com:8084/mqtt.',
			mqtt_username: 'Laissez vide pour un accès anonyme. Le mot de passe n’est envoyé qu’avec un nom d’utilisateur.',
			mqtt_topic:
				'Si renseigné, la sonde s’abonne à ce topic, y publie un message de test (QoS 0, non retenu) et attend de le recevoir. Pas de jokers (+, #).',
			mqtt_client_id:
				'Laissez vide pour un identifiant aléatoire à chaque vérification. Un identifiant fixe déconnecte tout autre client qui l’utilise.',
			snmp_password: 'Au moins 8 caractères, comme l’exige SNMPv3.',
			snmp_priv_protocol: 'Le chiffrement nécessite un protocole d’authentification.',
			udp_format:
				'S’applique aux données envoyées et à la réponse attendue. Les octets hexadécimaux peuvent être séparés par des espaces ou des deux-points.',
			udp_payload:
				'Envoyées en un seul datagramme. La plupart des services ne répondent qu’à une requête valide de leur propre protocole. Laissez vide pour envoyer un seul octet nul.',
			udp_require_response:
				'Recommandé. Si désactivé, l’absence de réponse compte comme un succès : la sonde n’échoue que si l’hôte signale le port comme fermé, donc un hôte injoignable ou un pare-feu peut passer inaperçu.',
			udp_expected_response:
				'La sonde échoue si la réponse ne contient pas cette valeur (sensible à la casse en texte).',
			snmp_oid:
				'OID numérique de la valeur à lire, par exemple 1.3.6.1.2.1.1.3.0 (sysUpTime). Les valeurs simples se terminent par .0.',
			snmp_expected_value:
				'Les nombres sont comparés comme des nombres, le reste comme du texte (sensible à la casse).',
			sftp_private_key:
				'Collez la clé entière (OpenSSH, PEM ou PuTTY). Préférez une clé dédiée, limitée à SFTP sur le serveur.',
			sftp_host_key_fingerprint:
				'SHA256:… tel qu’affiché par ssh-keygen -lf pour la clé du serveur. Sans empreinte, toute clé est acceptée : le résultat des checks affiche la clé présentée pour que vous la copiiez ici.',
			sftp_path:
				'Chemin absolu, ou relatif au dossier personnel. La sonde échoue s’il n’existe pas. Sa taille et sa date de modification apparaissent dans le résultat des checks.',
			alert_repeat_seconds:
				'Tant que la sonde reste hors service, l’alerte est rejouée sur les mêmes canaux à cet intervalle. 0 n’envoie qu’une seule notification, comme auparavant. Minimum 60 s.',
			check_interval: 'Vérification toutes les {{ interval }} secondes',
			enabled: 'Une sonde en pause conserve son historique mais n’exécute aucune vérification.',
			now: 'Maintenant',
			one_hour_ago: 'Il y a 1 heure',
			paused_slot: 'La sonde était en pause, aucune vérification n’a été exécutée.',
			pause: 'Les vérifications s’arrêtent jusqu’à la reprise. L’historique est conservé et aucune alerte ne partira.',
			resume: 'Les vérifications reprennent immédiatement, à l’intervalle configuré.',
		},
		option: {
			smtp_ignore_tls: 'Ignorer TLS',
			snmp_none: 'Aucun',
			udp_text: 'Texte',
			udp_hex: 'Hexadécimal',
			snmp_any: 'N’importe quelle valeur (l’agent répond)',
			snmp_contains: 'Contient',
			sftp_auth_password: 'Mot de passe',
			sftp_auth_private_key: 'Clé privée',
			no_authentication: 'Aucune authentification',
			basic_authentication: 'Authentification Basic',
			bearer_token: 'Jeton Bearer',
		},
		placeholder: {
			search_protocol: 'Rechercher un protocole…',
			name_monitor: 'API de production',
			alert_repeat_seconds: '0 — désactivé',
			username: 'Nom d’utilisateur',
			password: 'Mot de passe',
			bearer_token: 'Jeton Bearer',
		},
		error: {
			invalid_json: 'JSON invalide',
		},
		alerts: {
			create: 'Sonde {{ data }} créée',
			update: 'Sonde {{ data }} mise à jour',
			remove: 'Sonde supprimée',
			purge_logs: 'Journaux de la sonde purgés',
			check_now: 'Vérification demandée, le résultat arrive dans quelques secondes',
			check_now_already_running: 'Une vérification est déjà en cours pour cette sonde',
			paused: 'Sonde mise en pause',
			resumed: 'Sonde reprise',
		},
	},

	incidents: {
		title: 'Incidents',
		description: 'Chaque panne qui a déclenché une alerte, du premier check en échec jusqu’au rétablissement.',
		ongoing: {
			title: 'En cours',
			description: 'Sondes actuellement en panne. La durée court depuis le premier check en échec.',
			empty: 'Aucun incident en cours : toutes les sondes en alerte sont rétablies.',
			since: 'depuis le {{time}}',
		},
		history: {
			title: 'Historique',
			closed: 'Incidents résolus',
			hint: 'Les durées sont mesurées entre deux checks : une sonde vérifiée toutes les 5 minutes ne voit pas une panne plus courte.',
		},
		summary: {
			count: 'Incidents',
			ongoing: '{{count}} en cours',
			downtime: 'Indisponibilité cumulée',
			mttr: 'Temps moyen de rétablissement',
			mttr_empty: 'Aucun incident résolu pour l’instant',
			longest: 'Incident le plus long',
		},
		filters: {
			probe: 'Sonde',
			all_probes: 'Toutes les sondes',
			period: 'Période',
			periods: {
				'24h': 'Dernières 24 heures',
				'7d': '7 derniers jours',
				'30d': '30 derniers jours',
				'90d': '90 derniers jours',
				'365d': '12 derniers mois',
			},
			months: 'Mois calendaires',
			this_month: 'Ce mois-ci',
		},
		table: {
			probe: 'Sonde',
			started: 'Début',
			ended: 'Rétablissement',
			duration: 'Durée',
			cause: 'Cause',
			actions: 'Actions',
		},
		acknowledge: {
			action: 'Acquitter',
			hint: 'Coupe les rappels de cette panne. Le rétablissement sera quand même annoncé.',
			done: 'Acquitté à {{time}}',
			success: 'Incident acquitté : plus de rappel pour cette panne.',
			closed: 'Cet incident est déjà résolu : il ne peut plus être acquitté.',
		},
		note: {
			add: 'Ajouter une note',
			edit: 'Modifier la note',
			title: 'Note de l’incident',
			description: '{{probe}}, depuis le {{time}}. Visible dans l’historique : la cause, ce qui a été fait.',
			placeholder: 'Ex. : certificat expiré, renouvelé à 09:40',
			length: '{{length}} / {{max}}',
			save: 'Enregistrer',
			saved: 'Note enregistrée',
		},
		probe: {
			see_all: 'Tout l’historique',
		},
		export: {
			hint: 'Télécharge les incidents de la période, en cours compris, au format CSV.',
			too_large: 'Trop d’incidents sur cette période pour les exporter : choisissez une période plus courte.',
		},
		closed_reason: {
			RECOVERY: 'Rétablie',
			PROBE_DISABLED: 'Sonde mise en pause',
		},
		empty: {
			title: 'Aucun incident sur cette période',
			description: 'Un incident apparaît ici dès qu’une sonde déclenche une alerte.',
		},
		pagination: {
			range: '{{from}}–{{to}} sur {{total}}',
			previous: 'Précédent',
			next: 'Suivant',
		},
	},

	maintenances: {
		title: {
			index: 'Fenêtres de maintenance',
			start: 'Démarrer une fenêtre de maintenance',
			remove: 'Supprimer cette fenêtre de maintenance ?',
		},
		description: {
			index: 'Indisponibilité planifiée : les alertes restent silencieuses et la disponibilité n’est pas décomptée.',
			start:
				'Les alertes sont supprimées et la disponibilité n’est pas décomptée. Les vérifications continuent, vous pouvez donc voir le service revenir.',
			start_hint: 'Vous pouvez toujours y mettre fin plus tôt. L’absence d’option sans limite est volontaire.',
			remove:
				'Supprimer « {{title}} » supprime aussi ses occurrences planifiées. Les alertes reprennent immédiatement.',
		},
		actions: {
			schedule: 'Planifier une fenêtre',
			start: 'Maintenance',
			end: 'Terminer',
		},
		badge: {
			in_progress: 'Maintenance, {{duration}} restantes',
			scheduled: 'Maintenance dans {{duration}}',
		},
		recurrence: {
			ONCE: 'Ponctuelle',
			DAILY: 'Quotidienne',
			WEEKLY: 'Hebdomadaire',
			MONTHLY: 'Mensuelle',
		},
		table: {
			title: 'Fenêtre',
			state: 'Prochaine occurrence',
			recurrence: 'Répétition',
			duration: 'Durée',
			monitors: 'Sondes',
			actions: 'Actions',
			in_progress: 'En cours, {{duration}} restantes',
			no_occurrence: 'Rien de planifié',
			inactive: 'Désactivée',
		},
		form: {
			title_placeholder: 'Migration de base de données',
			probes: 'Sondes couvertes',
			starts_at: 'Début',
			duration: 'Durée (minutes)',
			duration_description: 'Une fenêtre que personne ne referme est une supervision silencieusement désarmée.',
			recurrence: 'Répétition',
			timezone: 'Fuseau horaire',
			timezone_description: 'Maintient une fenêtre de 02:00 à 02:00 des deux côtés d’un changement d’heure.',
			recurrence_until: 'Répéter jusqu’au',
			recurrence_until_description: 'Laissez vide pour répéter indéfiniment.',
			active: 'Activée',
			active_description: 'Désactivez pour conserver la fenêtre sans qu’elle ne supprime quoi que ce soit.',
			is_public: 'Afficher sur la page de statut',
			is_public_description:
				'Publier le calendrier d’un parc interne, c’est aussi publier les moments où ses défenses sont baissées.',
		},
		alerts: {
			created: 'Fenêtre de maintenance « {{title}} » planifiée',
			updated: 'Fenêtre de maintenance « {{title}} » mise à jour',
			removed: 'Fenêtre de maintenance supprimée',
			started: 'Maintenance démarrée',
			ended: 'Maintenance terminée',
			occurrence_cancelled: 'Occurrence annulée',
		},
		empty: {
			title: 'Aucune fenêtre de maintenance pour l’instant',
			description: 'Planifiez-en une avant votre prochain déploiement, et les alertes resteront silencieuses.',
		},
	},

	tags: {
		title: {
			index: 'Étiquettes',
			create: 'Nouvelle étiquette',
			update: 'Modifier l’étiquette',
			remove: 'Supprimer cette étiquette ?',
		},
		description: {
			index:
				'Regroupez vos sondes, puis filtrez la liste ou ciblez une maintenance ou un canal de notification en une fois.',
			form: 'Tout ce qui cible cette étiquette la suit : une sonde ajoutée ici est couverte aussitôt.',
			remove_one: '« {{name}} » sera retirée de {{count}} sonde. La sonde elle-même est conservée.',
			remove_other: '« {{name}} » sera retirée de {{count}} sondes. Les sondes elles-mêmes sont conservées.',
			in_use:
				'Cette étiquette est encore ciblée par : {{names}}. Retirez-la d’abord de ces éléments, sinon ils cesseraient de couvrir ses sondes sans prévenir.',
		},
		actions: {
			create: 'Créer',
			save: 'Enregistrer',
			remove: 'Supprimer',
		},
		table: {
			name: 'Étiquette',
			probes: 'Sondes',
			maintenances: 'Maintenances',
			notifications: 'Canaux de notification',
			actions: 'Actions',
		},
		form: {
			name: 'Nom',
			color: 'Couleur',
			probes: 'Sondes',
			probes_description: 'Les sondes qui portent cette étiquette.',
			none: 'Aucune étiquette. Créez-les depuis la page Étiquettes.',
			probe_tags_description:
				'Les maintenances et les canaux qui ciblent une de ces étiquettes couvrent aussi cette sonde.',
			targets: 'Étiquettes ou sondes',
			maintenance_description:
				'Une étiquette couvre toutes les sondes qui la portent, y compris celles étiquetées plus tard. Une fenêtre sans sonde ne fait taire personne.',
			notification_description:
				'Ce canal est aussi alerté pour toutes les sondes qui portent au moins une de ces étiquettes.',
		},
		color: {
			GRAY: 'Gris',
			RED: 'Rouge',
			ORANGE: 'Orange',
			YELLOW: 'Jaune',
			GREEN: 'Vert',
			TEAL: 'Turquoise',
			BLUE: 'Bleu',
			PURPLE: 'Violet',
			PINK: 'Rose',
		},
		filter: {
			label: 'Filtrer les sondes par étiquette',
			empty: 'Aucune sonde ne correspond à ce filtre.',
		},
		preview_one: '{{count}} sonde concernée',
		preview_other: '{{count}} sondes concernées',
		via_tag: 'via une étiquette',
		alerts: {
			created: 'Étiquette « {{name}} » créée',
			updated: 'Étiquette « {{name}} » mise à jour',
			removed: 'Étiquette supprimée',
		},
		errors: {
			name_already_used: 'Une étiquette porte déjà ce nom.',
			in_use: 'Cette étiquette est encore ciblée par une maintenance ou un canal de notification.',
		},
		empty: {
			title: 'Aucune étiquette pour l’instant',
			description: 'Créez-en une, par exemple « prod », et choisissez ses sondes.',
		},
	},

	profile: {
		title: {
			update_profile: 'Modifier le profil',
			update_password: 'Modifier le mot de passe',
			create_first_user: 'Créez votre compte',
			preferences: 'Préférences d’affichage',
		},
		tabs: {
			account: 'Compte',
			password: 'Mot de passe',
			notifications: 'Notifications',
			preferences: 'Préférences',
		},
		description: {
			current_password: 'Par sécurité, confirmez le mot de passe que vous utilisez aujourd’hui.',
			update_password: 'Changer votre mot de passe déconnecte vos autres sessions.',
			update_profile: 'Gérez vos informations personnelles pour garder votre compte exact et sûr.',
			create_first_user:
				'Saisissez votre adresse e-mail pour créer le premier utilisateur et initialiser l’application.',
			preferences:
				'Enregistrées dans ce navigateur, pas sur votre compte : un autre navigateur garde son propre choix.',
			language: 'Prise en compte immédiatement. Les dates, heures et nombres suivent le même choix.',
			theme: '« Système » suit le réglage de votre système d’exploitation.',
		},
		label: {
			current_password: 'Mot de passe actuel',
			password: 'Nouveau mot de passe',
			password_confirm: 'Confirmation du mot de passe',
			language: 'Langue',
			theme: 'Thème',
		},
		alerts: {
			update_profile: 'Profil mis à jour',
			update_password: 'Mot de passe mis à jour',
			create_first_user: 'Premier utilisateur créé',
		},
	},

	dashboard: {
		title: {
			monitors: 'Sondes',
			monitors_up: 'Sondes UP',
			monitors_down: 'Sondes DOWN',
			uptime: 'Disponibilité moyenne',
			notifications: 'Notifications',
			last_24_hours: 'Dernières 24 heures',
			response_time_average: 'Temps de réponse moyen',
			incidents: 'Checks en échec',
			checks_executed: 'Vérifications exécutées',
		},

		description: {
			monitors: 'Total des sondes',
			monitors_up: 'Fonctionnelles',
			monitors_down: 'Hors service',
			uptime: 'Tous services confondus',
			avg_response_time: 'Latence moyenne',
			on_24_hours: 'Sur 24 heures',
			latency_average: 'Latence moyenne',
			executing: 'Exécutées',
			currently_incidents: 'Incidents actuellement en cours',
		},

		events: {
			title: 'Événements récents',
			description: 'Incidents ouverts et résolus',
			empty: 'Aucun incident pour l’instant',
			see_all: 'Tous les incidents',
			opened: 'Panne',
			ongoing: 'En cours',
			lasted: 'après {{duration}} de panne',
		},

		legend: {
			up: 'En service',
			down: 'Hors service',
		},

		table: {
			services: 'Services',
			times: 'Temps',
			status: 'Statut',
			empty: 'Aucune donnée dans le tableau',
		},
	},

	timeRanger: {
		last_1_hour: 'Dernière heure',
		last_3_hours: 'Dernières 3 heures',
		last_6_hours: 'Dernières 6 heures',
		last_24_hours: 'Dernières 24 heures',
		last_7_days: 'Derniers 7 jours',
	},

	onboarding: {
		progress: 'Étape {{current}} sur {{total}}',
		actions: {
			start: 'C’est parti',
			next: 'Suivant',
			previous: 'Précédent',
			skip: 'Passer le guide',
			finish: 'Terminer',
			create_monitor: 'Créer ma première sonde',
		},
		steps: {
			welcome: {
				title: 'Bienvenue sur Uptime Kotlin',
				description:
					'Un rapide tour de l’interface, environ une minute. Vous pourrez relancer ce guide à tout moment depuis le menu de votre profil.',
			},
			new_monitor: {
				title: 'Créer une sonde',
				description:
					'Une sonde vérifie régulièrement qu’un service répond : site web (HTTP), WebSocket, port TCP, ping, DNS, bases de données (PostgreSQL, MySQL, SQL Server, Oracle, Redis, MongoDB), SMTP, Kafka, RabbitMQ ou conteneurs Docker. Commencez par là.',
			},
			dashboard: {
				title: 'Tableau de bord',
				description:
					'La vue d’ensemble : sondes opérationnelles et en échec, disponibilité moyenne, temps de réponse et derniers événements.',
			},
			monitors: {
				title: 'Vos sondes',
				description:
					'Toutes vos sondes sont listées ici avec leur état en temps réel. Ouvrez-en une pour voir son historique et ses temps de réponse, ou lancer une vérification immédiate. Le filtre aide quand la liste s’allonge.',
			},
			incidents: {
				title: 'Incidents',
				description:
					'Chaque panne qui a déclenché une alerte, du premier check en échec jusqu’au rétablissement : ce qui est en panne maintenant, l’historique, l’indisponibilité cumulée et le temps moyen de rétablissement.',
			},
			maintenances: {
				title: 'Maintenance',
				description:
					'Planifiez une fenêtre de maintenance avant une intervention : les alertes restent silencieuses et la disponibilité n’est pas décomptée, mais les vérifications continuent.',
			},
			status_page: {
				title: 'Pages de statut',
				description:
					'Des pages publiques, sans connexion. /status montre toutes les sondes ; créez autant de pages que vous voulez sur /status/<nom>, avec vos propres groupes et votre ordre.',
			},
			notifications: {
				title: 'Notifications',
				description:
					'Discord, Slack, Teams, Telegram, Mattermost, Matrix, ntfy, Gotify, Pushover, PagerDuty, navigateur, e-mail ou webhook : créez ici les canaux qui vous préviennent dès qu’un service tombe.',
			},
			header: {
				title: 'Fraîcheur et thème',
				description:
					'Les données se rafraîchissent seules chaque minute ; cet indicateur montre la dernière mise à jour. À côté, basculez entre thème clair et sombre.',
			},
			settings: {
				title: 'Paramètres',
				description:
					'Votre compte, votre mot de passe, la double authentification et la langue. Si vous êtes administrateur, l’administration (utilisateurs, rétention, sauvegarde) se trouve aussi dans ce menu, tout comme ce guide.',
			},
			done: {
				title: 'Vous êtes prêt',
				description:
					'Le plus utile maintenant : créer votre première sonde, puis lui associer une notification pour être alerté.',
			},
		},
	},

	status_pages: {
		table: {
			page: 'Page',
			address: 'Adresse',
			groups: 'Groupes',
			probes: 'Sondes',
			access: 'Accès',
			actions: 'Actions',
			all_probes: 'Toutes',
			public: 'Publique',
		},
		private: 'Privée',
		uptime_period: {
			H1: 'Dernière heure, check par check',
			D1: '24 heures',
			D7: '7 jours',
			D30: '30 jours',
			D60: '60 jours',
			D90: '90 jours',
		},
		title: {
			index: 'Pages de statut',
			create: 'Nouvelle page de statut',
			update: 'Modifier la page de statut',
			remove: 'Supprimer cette page de statut ?',
		},
		description: {
			index:
				'Des pages publiques à partager avec vos utilisateurs. Chacune affiche les sondes que vous choisissez, regroupées et dans l’ordre que vous voulez.',
			editor: 'Choisissez les sondes à afficher, regroupez-les et faites-les glisser à leur place.',
			remove: '« {{title}} » ne sera plus accessible à l’adresse /status/{{slug}}. Les sondes ne sont pas modifiées.',
		},
		actions: {
			back: 'Toutes les pages de statut',
			create: 'Nouvelle page',
			view: 'Voir la page',
		},
		global: {
			title: 'Toutes les sondes',
			description: 'Page intégrée, toutes les sondes actives',
			private_description: 'Seuls les utilisateurs connectés à cette instance peuvent voir /status.',
			alerts: {
				private: 'La page « Toutes les sondes » est maintenant privée.',
				public: 'La page « Toutes les sondes » est maintenant publique.',
			},
		},
		empty: {
			title: 'Aucune page personnalisée',
			description:
				'Créez-en une pour publier une sélection de sondes à sa propre adresse, par exemple /status/mon-entreprise.',
		},
		form: {
			settings: 'Réglages',
			title: 'Titre',
			title_placeholder: 'Mon entreprise — état des services',
			slug: 'Adresse',
			slug_description: 'Lettres minuscules, chiffres et tirets. C’est l’adresse publique de la page.',
			description: 'Description',
			description_placeholder: 'Affichée sous le titre',
			default_layout: 'Disposition par défaut',
			default_layout_description: 'Les visiteurs peuvent toujours changer ; leur choix est mémorisé.',
			uptime_period: 'Disponibilité affichée',
			uptime_period_description: 'Jusqu’où remonte la barre de chaque sonde.',
			private: 'Page privée',
			private_description:
				'Seuls les utilisateurs connectés à cette instance peuvent la voir. Ses sondes disparaissent aussi de /status pour les visiteurs.',
			custom_domain: 'Domaine personnalisé',
			custom_domain_description:
				'Facultatif. Créez un CNAME vers {{host}} et déclarez le domaine dans votre reverse proxy, qui gère le HTTPS. La page s’affiche alors à la racine de ce domaine.',
			save: 'Enregistrer',
			unsaved: 'Modifications non enregistrées',
			layout_title: 'Groupes et sondes',
			layout_description:
				'Faites glisser les poignées pour réordonner les groupes, ou pour déplacer une sonde dans son groupe ou vers un autre.',
			add_group: 'Ajouter un groupe',
			group_name: 'Nom du groupe',
			group_name_placeholder: 'Groupe sans titre',
			remove_group: 'Supprimer le groupe',
			move_group: 'Déplacer le groupe',
			move_probe: 'Déplacer {{name}}',
			remove_probe: 'Retirer {{name}}',
			add_probe: 'Ajouter une sonde',
			search_probe: 'Rechercher une sonde…',
			no_probe_left: 'Plus aucune sonde à ajouter.',
			empty_group: 'Déposez une sonde ici, ou ajoutez-en une ci-dessous.',
			unknown_probe: 'Sonde supprimée',
		},
		validation: {
			title: 'Le titre est obligatoire.',
			slug: 'Utilisez uniquement des minuscules, des chiffres et des tirets simples.',
			custom_domain: 'Saisissez un nom de domaine, par exemple status.example.com.',
			custom_domain_private: 'Une page privée ne peut pas avoir de domaine personnalisé.',
		},
		alerts: {
			created: 'Page de statut « {{title}} » créée',
			updated: 'Page de statut « {{title}} » enregistrée',
			removed: 'Page de statut supprimée',
		},
	},

	announcements: {
		title: {
			index: 'Annonces',
			create: 'Nouvelle annonce',
			update: 'Modifier l’annonce',
			remove: 'Supprimer cette annonce ?',
		},
		description: {
			index:
				'Des messages affichés en haut de vos pages de statut publiques : un problème en cours, des travaux prévus, une information.',
			remove: '« {{title}} » disparaîtra des pages de statut. Cette action est irréversible.',
		},
		severity: {
			INFO: 'Information',
			DEGRADED: 'Service dégradé',
			OUTAGE: 'Panne',
			MAINTENANCE: 'Maintenance',
		},
		state: {
			SCHEDULED: 'Programmée',
			ACTIVE: 'Affichée',
			ENDED: 'Terminée',
		},
		actions: {
			create: 'Nouvelle annonce',
			publish: 'Publier',
			save: 'Enregistrer',
			end: 'Terminer',
		},
		form: {
			title: 'Titre',
			title_placeholder: 'Lenteurs sur l’API',
			severity: 'Gravité',
			body: 'Message',
			body_placeholder: 'Ce qui se passe, qui est concerné, ce que vous faites.',
			body_description: 'Texte brut ; les retours à la ligne sont conservés.',
			starts_at: 'Affichée à partir du',
			starts_at_description: 'Dans votre fuseau horaire. Une date future la programme.',
			ends_at: 'Affichée jusqu’au',
			ends_at_description: 'Dans votre fuseau horaire.',
			has_ends_at: 'Définir une date de fin',
			has_ends_at_on: 'L’annonce disparaît d’elle-même à cette date.',
			has_ends_at_off: 'Sans date de fin : l’annonce reste jusqu’à ce que vous la terminiez.',
			pages: 'Pages de statut',
			pages_description: 'Les pages sur lesquelles l’annonce apparaît.',
			show_on_global: 'Afficher aussi sur /status',
			show_on_global_description: 'La page intégrée, avec toutes les sondes.',
		},
		validation: {
			title: 'Le titre est obligatoire.',
			starts_at: 'Indiquez quand l’annonce apparaît.',
			ends_after_start: 'La fin doit venir après le début.',
			ends_at_required: 'Indiquez quand l’annonce disparaît, ou désactivez la date de fin.',
			target: 'Choisissez au moins une page, ou /status.',
		},
		table: {
			title: 'Annonce',
			state: 'État',
			pages: 'Pages',
			actions: 'Actions',
			severity: 'Gravité',
			starts: 'Début',
			ends: 'Fin',
			no_end: 'Jusqu’à ce que vous la terminiez',
			no_target: 'Plus aucune page',
		},
		empty: {
			title: 'Aucune annonce pour l’instant',
			description:
				'Publiez-en une pour prévenir vos utilisateurs d’un problème ou de travaux, directement sur vos pages de statut.',
		},
		alerts: {
			created: 'Annonce « {{title}} » publiée',
			updated: 'Annonce « {{title}} » enregistrée',
			ended: 'Annonce terminée : elle n’apparaît plus sur les pages de statut',
			removed: 'Annonce supprimée',
			not_started: 'Cette annonce n’a pas encore commencé : modifiez-la ou supprimez-la.',
		},
		public: {
			current: 'Annonces en cours',
			posted: 'Publiée le {{date}}',
			until: 'jusqu’au {{date}}',
		},
	},

	layout: {
		breadcrumb: {
			monitor: 'Sonde',
		},
		theme: {
			switch_to_light: 'Passer au thème clair',
			switch_to_dark: 'Passer au thème sombre',
			system: 'Système',
			light: 'Clair',
			dark: 'Sombre',
		},
		language: {
			label: 'Langue',
			en: 'English',
			fr: 'Français',
			de: 'Deutsch',
			es: 'Español',
		},
		updated: {
			seconds_one: 'Mis à jour il y a {{count}} s',
			seconds_other: 'Mis à jour il y a {{count}} s',
			minutes_one: 'Mis à jour il y a {{count}} min',
			minutes_other: 'Mis à jour il y a {{count}} min',
		},
		sidebar: {
			groups: {
				monitoring: 'Supervision',
				configuration: 'Configuration',
			},
			ongoing_incidents_one: '{{count}} incident en cours',
			ongoing_incidents_other: '{{count}} incidents en cours',
			monitors: 'Sondes',
			search: {
				placeholder: 'Filtrer les sondes',
				label: 'Filtrer les sondes par nom ou description',
				clear: 'Effacer le filtre',
				count: '{{visible}} sur {{total}}',
				empty: 'Aucune sonde ne correspond à « {{query}} ».',
			},
			settings: 'Paramètres',
			logout: 'Se déconnecter',
			guide: 'Guide d’utilisation',
			report_issue: 'Signaler un problème',
			documentation: 'Documentation',
			new_tab: '(s’ouvre dans un nouvel onglet)',
			release_notes: 'Notes de version',
			dashboard: 'Tableau de bord',
			status_page: 'Pages de statut',
			announcements: 'Annonces',
			notifications: 'Notifications',
			tags: 'Étiquettes',
			administration: 'Administration',
			incidents: 'Incidents',
			maintenances: 'Maintenance',
			new_monitor: 'Nouvelle sonde',
		},
	},
	file_dropzone: {
		prompt: 'Glissez votre fichier ici ou',
		browse: 'parcourez',
		replace: 'Remplacer',
		remove: 'Retirer le fichier',
	},
	backup: {
		tab: 'Sauvegarde',
		download: {
			title: 'Télécharger une sauvegarde',
			description:
				'Étiquettes, sondes, canaux de notification, maintenances, status pages et annonces, dans un fichier JSON. L’historique des checks, les incidents, les utilisateurs et les réglages ne sont pas inclus.',
			plain_label: 'Secrets en clair',
			secrets: {
				encrypted:
					'Mots de passe, jetons et chaînes de connexion restent chiffrés avec la clé maître : le fichier ne se restaure que sur une instance qui a la même ENCRYPTION_MASTER_KEY. Cela vaut aussi pour les en-têtes et les identifiants (mot de passe, jeton) des sondes HTTP, et pour les en-têtes des webhooks. Les URLs et le corps des webhooks, le corps des requêtes HTTP et le nom d’utilisateur Basic restent en clair.',
				plain:
					'Les secrets sont écrits en clair : le fichier fonctionne sur n’importe quelle instance, mais quiconque le lit obtient tous les mots de passe et jetons. Conservez-le comme un mot de passe.',
			},
			button: 'Télécharger',
		},
		restore: {
			title: 'Restaurer une sauvegarde',
			description:
				'Le fichier est d’abord analysé : rien n’est écrit avant votre confirmation. Les éléments valides sont restaurés en une fois, les autres sont laissés de côté.',
			file: 'Fichier de sauvegarde',
			file_hint: 'Fichier .json créé avec « Télécharger une sauvegarde »',
			conflict: 'Si un élément existe déjà',
			conflict_description: 'Un élément existe déjà s’il a le même nom (le même slug pour une status page).',
			conflict_strategy: {
				skip: {
					title: 'Garder l’existant',
					description: 'Les éléments déjà présents ne sont pas modifiés ; les liens du fichier pointent vers eux.',
				},
				rename: {
					title: 'Restaurer une copie renommée',
					description: 'Une copie est créée sous un nouveau nom, par exemple « API (2) » ou « status-2 ».',
				},
			},
			analyze: 'Analyser',
			confirm: 'Restaurer {{count}} élément(s)',
			restoring: 'Restauration…',
			invalid_json: 'Ce fichier n’est pas un JSON valide',
			nothing: 'Le fichier ne contient rien à restaurer',
			done: '{{count}} élément(s) restauré(s)',
			summary: {
				preview: '{{create}} à créer · {{skip}} ignoré(s) · {{error}} en erreur',
				done: '{{create}} créé(s) · {{skip}} ignoré(s) · {{error}} en erreur',
			},
			renamed_from: 'Renommé depuis « {{name}} »',
		},
		column: {
			kind: 'Type',
			name: 'Nom',
			result: 'Résultat',
		},
		kind: {
			TAG: 'Étiquette',
			NOTIFICATION: 'Canal de notification',
			PROBE: 'Sonde',
			MAINTENANCE: 'Maintenance',
			STATUS_PAGE: 'Status page',
			ANNOUNCEMENT: 'Annonce',
		},
		outcome: {
			preview: {
				CREATE: 'À créer',
				RENAME: 'À renommer',
				SKIP: 'Ignoré',
				ERROR: 'Erreur',
			},
			done: {
				CREATE: 'Créé',
				RENAME: 'Renommé',
				SKIP: 'Ignoré',
				ERROR: 'Non restauré',
			},
		},
		issue: {
			MISSING_KEY: 'Nom manquant',
			SECRET_UNREADABLE:
				'Un secret a été chiffré avec une autre clé maître : refaites la sauvegarde avec les secrets en clair',
			INVALID: '{{detail}}',
			ALREADY_EXISTS: 'Existe déjà : l’élément existant est conservé',
			DUPLICATE_IN_FILE: 'Même nom plus haut dans le fichier : seul le premier est restauré',
			UNKNOWN_REFERENCE: 'Lien ignoré : {{target}} {{detail}} absent du fichier ou non restauré',
			PUSH_URL_REGENERATED: 'Une nouvelle URL de push est générée : mettez à jour les tâches qui l’appellent',
		},
	},
	retention: {
		tab: 'Rétention des données',
		title: 'Rétention de l’historique des sondes',
		description:
			'Durée de conservation des résultats de vérification. Les résultats plus anciens sont supprimés chaque nuit à 03:30. Chaque sonde peut remplacer cette valeur.',
		label: {
			default: 'Conserver l’historique',
			probe: 'Conserver l’historique',
			custom_days: 'Nombre de jours',
		},
		option: {
			inherit: 'Par défaut ({{value}})',
			forever: 'Sans limite',
			days: '{{count}} jours',
			custom: 'Personnalisé…',
		},
		description_probe:
			'Le détail des checks plus anciens est supprimé chaque nuit. L’historique d’uptime, résumé heure par heure, est conservé.',
		description_default:
			'S’applique à toutes les sondes sans durée propre. Seul le détail des checks est supprimé : les uptimes gardent tout leur historique. Minimum 7 jours.',
		validation: 'La rétention doit être comprise entre 7 et 3650 jours',
		alerts: {
			updated: 'Rétention mise à jour',
		},
		confirm: {
			title: 'Raccourcir l’historique ?',
			description:
				'{{count}} résultat(s) de plus de {{days}} jours seront définitivement supprimés lors de la prochaine purge nocturne.',
			oldest: 'Plus ancien résultat conservé aujourd’hui : {{date}}',
			confirm: 'Raccourcir',
		},
	},
	users: {
		table: {
			user: 'Nom',
			email: 'E-mail',
			role: 'Rôle',
			actions: 'Actions',
		},
		tab: 'Utilisateurs',
		title: {
			reset_password: 'Réinitialiser ce mot de passe ?',
			reset_password_done: 'Mot de passe temporaire',
			index: 'Utilisateurs',
			create: 'Ajouter un utilisateur',
			remove: 'Retirer cet utilisateur ?',
		},
		description: {
			reset_password:
				'{{name}} sera déconnecté partout et devra choisir un nouveau mot de passe à sa prochaine connexion.',
			reset_password_done:
				'Transmettez ce mot de passe à {{name}}. Il n’est affiché qu’une fois ; un nouveau sera demandé à la connexion.',
			index:
				'Toutes les personnes qui peuvent se connecter. Les admins modifient tout ; les utilisateurs en lecture seule suivent la supervision sans la changer.',
			create: 'Choisissez le mot de passe initial et transmettez-le vous-même. Il pourra le changer depuis son profil.',
			remove: '{{name}} sera déconnecté partout et ne pourra plus se connecter.',
		},
		actions: {
			reset_password: 'Réinitialiser le mot de passe',
			resetting: 'Réinitialisation…',
			create: 'Ajouter un utilisateur',
		},
		form: {
			password: 'Mot de passe initial',
			password_description: 'Au moins 8 caractères.',
			role: 'Rôle',
		},
		role: {
			ADMIN: 'Admin',
			VIEWER: 'Lecture seule',
		},
		role_description: {
			ADMIN: 'Accès complet, gestion des utilisateurs comprise.',
			VIEWER: 'Voit les sondes, incidents et status pages ; ne modifie que son propre profil.',
		},
		you: 'Vous',
		reset_pending: 'Réinitialisation en attente',
		reset_pending_hint: 'N’a pas encore choisi de nouveau mot de passe',
		alerts: {
			created: '{{name}} ajouté',
			removed: 'Utilisateur retiré',
		},
		errors: {
			own_password: 'Changez votre propre mot de passe depuis votre profil.',
			last_admin: 'L’instance doit garder au moins un admin.',
			own_account: 'Vous ne pouvez pas vous retirer vous-même.',
			email_already_used: 'Un compte utilise déjà cette adresse e-mail.',
			read_only: 'Votre compte est en lecture seule : demandez cette modification à un admin.',
		},
		read_only: {
			title: 'Accès en lecture seule',
			description: 'Vous voyez tout ; demandez à un admin pour toute modification.',
		},
	},
	password_confirmation: {
		title: 'Confirmer votre mot de passe',
		description:
			'Cette action est sensible : saisissez votre mot de passe pour continuer. Il ne sera plus demandé pendant 15 minutes sur cet appareil.',
		confirm: 'Confirmer',
		confirming: 'Vérification…',
		required: 'Confirmez votre mot de passe pour continuer.',
	},
	two_factor: {
		tab: 'Authentification 2FA',
		title: 'Double authentification',
		description:
			"Demande un code d'une application d'authentification (Bitwarden, Aegis, 1Password, Google Authenticator…) à chaque connexion.",
		status: {
			on: 'Activée',
			off: 'Désactivée',
			enabled_since: 'Activée depuis le {{date}}.',
			codes_remaining_one: '{{count}} code de secours restant.',
			codes_remaining_other: '{{count}} codes de secours restants.',
		},
		setup: {
			intro:
				'Même avec votre mot de passe, personne ne pourra se connecter sans le code à 6 chiffres généré par votre application.',
			start: 'Activer',
			starting: 'Préparation…',
			qr_alt: "QR code pour ajouter le compte à une application d'authentification",
			scan: "Scannez ce QR code avec votre application d'authentification.",
			bitwarden_hint:
				"Avec Bitwarden : modifiez l'élément de connexion de ce site, puis scannez le QR code ou collez la clé ci-dessous dans le champ « Clé d'authentification (TOTP) ». Bitwarden remplira ensuite le code à la connexion.",
			manual_key: 'Clé pour une saisie manuelle',
			code_label: "Code de l'application",
			code_hint: "Saisissez le code à 6 chiffres affiché par l'application pour confirmer.",
			confirm: 'Confirmer et activer',
			confirming: 'Vérification…',
		},
		recovery: {
			title: 'Vos codes de secours',
			description:
				"Chaque code ne sert qu'une fois, si vous perdez l'accès à votre application. Gardez-les en lieu sûr : ils ne seront plus affichés.",
			copy_all: 'Tout copier',
			done: "J'ai enregistré mes codes",
			file_header: "Codes de secours Uptime Kotlin ({{host}}). Chaque code ne sert qu'une fois.",
			regenerate: 'Nouveaux codes de secours',
			regenerate_title: 'Nouveaux codes de secours',
			regenerate_description:
				'Les codes actuels ne fonctionneront plus. Saisissez un code de votre application pour continuer.',
			regenerating: 'Génération…',
		},
		disable: {
			button: 'Désactiver',
			title: 'Désactiver la double authentification',
			description: 'Votre mot de passe suffira de nouveau pour vous connecter.',
			code_label: "Code de l'application ou code de secours",
			confirm: 'Désactiver',
			disabling: 'Désactivation…',
		},
		login: {
			title: 'Double authentification',
			description: "Saisissez le code à 6 chiffres de votre application d'authentification.",
			recovery_description: "Saisissez l'un de vos codes de secours. Il ne fonctionnera plus ensuite.",
			code_label: 'Code',
			code_hint: 'Bitwarden peut le remplir pour vous.',
			recovery_label: 'Code de secours',
			use_recovery: 'Utiliser un code de secours',
			use_app: "Utiliser le code de l'application",
			verify: 'Vérifier',
			verifying: 'Vérification…',
			back: 'Retour à la connexion',
		},
		alerts: {
			disabled: 'Double authentification désactivée.',
		},
		errors: {
			challenge_invalid: 'Cette connexion a expiré. Saisissez de nouveau votre mot de passe.',
			invalid_code: 'Code invalide. Si vous venez de l’utiliser, attendez le suivant.',
			code_already_used: 'Ce code vient d’être utilisé. Attendez le suivant dans votre application.',
			too_many_attempts: 'Trop de codes invalides. Patientez 15 minutes, puis reconnectez-vous.',
			already_enabled: 'La double authentification est déjà activée.',
			setup_required: "Recommencez l'activation.",
			not_enabled: "La double authentification n'est pas activée.",
			own: 'Désactivez votre propre double authentification depuis votre profil.',
			invalid_current_password: 'Le mot de passe actuel est incorrect.',
		},
		admin: {
			badge: '2FA',
			badge_hint: 'Double authentification activée',
			disable: 'Désactiver la double authentification',
			disable_confirm: 'Désactiver',
			disable_title: 'Désactiver la double authentification ?',
			disable_description:
				"{{name}} se connectera avec son seul mot de passe, puis pourra la réactiver depuis son profil. À utiliser quand l'application et les codes de secours sont perdus.",
			disabled: 'Double authentification désactivée.',
		},
	},
};

export default fr;
