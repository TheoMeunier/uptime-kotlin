import type en from '@/lang/en.ts';

// Tipado sobre `en`: una clave que falte o que sobre es un error de compilación.
const es: typeof en = {
	clipboard: {
		copy: 'Copiar',
		copied: 'Copiado',
		failed: 'No se pudo copiar al portapapeles',
	},
	datetime_picker: {
		pick_date: 'Elegir una fecha',
		time: 'Hora',
		hours: 'Horas',
		minutes: 'Minutos',
		period: 'a. m. o p. m.',
	},
	errors: {
		chunk: {
			title: 'Hay una nueva versión disponible',
			reloading: 'Uptime Kotlin se ha actualizado desde que se abrió esta pestaña. Recargando la página…',
			stalled: 'No se pudo cargar la nueva versión. Compruebe su conexión y vuelva a cargar la página.',
		},
		crash: {
			title: 'Algo ha salido mal',
			description:
				'Esta página ha encontrado un error inesperado. Recargar suele solucionarlo; si no, vuelva al panel.',
			details: 'Detalles técnicos',
		},
		actions: {
			reload: 'Recargar',
			dashboard: 'Volver al panel',
			report: 'Informar del error',
			status: 'Estado global',
		},
		not_found: {
			title: 'Página no encontrada',
			description: 'Esta dirección no corresponde a ninguna página. Revise el enlace o vuelva al panel.',
		},
		load: {
			title: 'No se han podido cargar estos datos',
			description: 'La API no ha respondido. Puede que se esté reiniciando o que no sea accesible desde su navegador.',
		},
	},

	unsaved_changes: {
		title: '¿Salir sin guardar?',
		description: 'Los cambios de este formulario no se han guardado. Se perderán si sales de esta página.',
		stay: 'Seguir editando',
		leave: 'Salir sin guardar',
	},

	app: {
		loading: 'Cargando Uptime Kotlin',
		loading_short: 'Cargando…',
	},

	status: {
		healthy: 'Operativo',
		degraded: 'Degradado',
		retrying: 'Reintentando',
		unhealthy: 'Caído',
		paused: 'En pausa',
	},

	form: {
		label: {
			help: 'Ayuda',
			full_name: 'Nombre completo',
			email: 'Correo electrónico',
			password: 'Contraseña',
			confirmation_password: 'Confirmar contraseña',
			starttls: 'StartTLS',
			webhook_url: 'URL del webhook',
			name: 'Nombre {{ entity }}',
			description: 'Descripción',
			hostname: 'Nombre de host',
			port: 'Puerto',
			username: 'Nombre de usuario',
			address_from: 'Remitente',
			address_to: 'Destinatario',
			section_smtp_server: 'Servidor SMTP',
			section_authentication: 'Autenticación',
			section_addresses: 'Remitente y destinatarios',
			see_documentation: 'Ver la documentación',
			host: 'Host',
			url: 'URL',
			enabled: 'Activado',
			method: 'Método',
			bot_name: 'Nombre del bot',
			bot_token: 'Token del bot',
			chat_id: 'ID del chat',
			message_thread_id: 'ID del tema (opcional)',
			server_url: 'URL del servidor',
			topic: 'Tema (topic)',
			access_token: 'Token de acceso (opcional)',
			remove_access_token: 'Eliminar el token de acceso',
			app_token: 'Token de aplicación',
			routing_key: 'Clave de integración',
			homeserver_url: 'URL del homeserver',
			matrix_access_token: 'Token de acceso',
			room_id: 'ID de la sala',
			severity: 'Gravedad',
			mattermost_channel: 'Canal (opcional)',
			pushover_user_key: 'Clave de usuario o de grupo',
			pushover_priority: 'Prioridad de la alerta',
			pushover_retry_seconds: 'Repetir cada (segundos)',
			pushover_expire_seconds: 'Repetir durante (segundos)',
			web_push: 'Notificaciones del navegador',
			webhook_headers: 'Cabeceras (opcional)',
			webhook_body: 'Cuerpo (opcional)',
		},
		option: {
			pushover_normal: 'Normal',
			pushover_high: 'Alta (ignora las horas de silencio)',
			pushover_emergency: 'Emergencia (se repite hasta confirmarla)',
		},
		placeholder: {
			email: 'juan.perez@ejemplo.com',
			password: '********',
			mailer_url: 'smtp.ejemplo.com',
			full_name: 'Juan Pérez',
			admin_email: 'admin@uptime-kotlin.com',
			bot_name: 'Uptime Kotlin',
		},
		description: {
			smtp_security: '¿Qué protocolo elegir?',
			smtp_username: 'Déjelo vacío para un servidor sin autenticación, como un relay interno.',
			bot_token: 'Lo proporciona @BotFather al crear el bot. Al editar, déjelo vacío para conservar el token actual.',
			chat_id: 'ID numérico (negativo para grupos y canales) o @nombredelcanal. El bot debe ser miembro del chat.',
			message_thread_id: 'Para publicar en un tema concreto de un grupo con temas.',
			server_url: 'https://ntfy.sh, o la dirección de su servidor ntfy autoalojado.',
			topic: 'Letras, dígitos, - y _. En ntfy.sh los temas son públicos: elija un nombre difícil de adivinar.',
			access_token: 'Solo para un tema protegido (token tk_…). Al editar, déjelo vacío para conservar el token actual.',
			gotify_server_url:
				'La dirección del servidor, sin /message. Detrás de un proxy inverso, incluya su ruta (p. ej. https://example.com/gotify).',
			app_token: 'Se crea en la pestaña Apps de Gotify. Al editar, déjelo vacío para conservar el token actual.',
			homeserver_url:
				'Dirección del homeserver que aloja la cuenta del bot (p. ej. https://matrix.org). Detrás de un proxy inverso, incluya su ruta.',
			matrix_access_token:
				'Token de acceso de la cuenta del bot (Ajustes → Ayuda y acerca de en Element, o la API de inicio de sesión). Al editar, déjelo vacío para conservar el token actual.',
			room_id:
				'ID interno de la sala (!…:servidor, en Ajustes → Avanzado de Element), no un alias. El bot debe haberse unido a la sala. Las salas con cifrado de extremo a extremo no son compatibles: use una sala sin cifrar.',
			routing_key:
				'Clave de integración Events API v2 de un servicio de PagerDuty (pestaña Integrations). Al editar, déjela vacía para conservar la clave actual.',
			severity:
				'Gravedad de la alerta abierta cuando un monitor cae (critical por defecto). La prueba abre una alerta info y la resuelve al instante.',
			mattermost_webhook_url: 'Se crea en Mattermost, en Integraciones → Webhooks entrantes.',
			mattermost_channel:
				'Nombre del canal tal como aparece en su URL, o @usuario. Déjelo vacío para usar el canal del webhook.',
			mattermost_username:
				'Solo se muestra si Mattermost permite que las integraciones cambien los nombres de usuario. Para el logotipo, permita también las fotos de perfil (Consola del sistema → Gestión de integraciones).',
			pushover_app_token:
				'Se crea en «Your Applications» en pushover.net. Al editar, déjelo vacío para conservar el token actual.',
			pushover_user_key: 'Aparece en su panel de pushover.net. Al editar, déjela vacía para conservar la clave actual.',
			pushover_priority:
				'Se usa cuando un monitor cae. Una emergencia se detiene en cuanto el monitor se recupera. Los demás mensajes y la prueba usan la prioridad normal.',
			pushover_expire_seconds:
				'10800 (3 horas) como máximo. Pushover también se detiene tras 50 repeticiones: unos 50 minutos con una cada 60 segundos.',
			web_push:
				'Notificaciones nativas en los navegadores de abajo, incluso con la pestaña cerrada. Añada cada navegador o dispositivo que deba recibir alertas.',
			webhook_url:
				'Las variables indicadas bajo el cuerpo también funcionan aquí; sus valores se codifican para una URL.',
			webhook_headers:
				'Los valores se cifran en la base de datos: ponga los tokens aquí y no en el cuerpo. Content-Type es application/json si no lo indica.',
			webhook_body:
				'Déjelo vacío para enviar el JSON por defecto (nada con GET). Los valores se escapan según el Content-Type. Variables:',
			webhook_sections: 'Texto enviado solo para un problema, o solo para una recuperación (y para la prueba):',
			password: 'Al menos 8 caracteres',
		},
		webhook_headers: {
			name: 'Nombre de la cabecera',
			value: 'Valor de la cabecera',
			add: 'Añadir una cabecera',
			remove: 'Quitar la cabecera',
		},
		web_push: {
			subscribe: 'Añadir este navegador',
			subscribing: 'Esperando su permiso…',
			this_browser: 'Este navegador',
			empty: 'Todavía no hay ningún navegador.',
			remove: 'Quitar este navegador',
			label_placeholder: 'Nombre de este navegador',
			insecure: 'Las notificaciones del navegador requieren que la interfaz se sirva por HTTPS (o en localhost).',
			unsupported: 'Este navegador no admite notificaciones push.',
			denied:
				'Las notificaciones están bloqueadas para este sitio: permítalas en los ajustes del navegador y recargue la página.',
			failed: 'No se pudo suscribir este navegador. Inténtelo de nuevo o compruebe que el servidor es accesible.',
			os_hint:
				'¿No aparece nada? Compruebe que el sistema permite las notificaciones de este navegador (en macOS: Ajustes del Sistema › Notificaciones) y que el modo Concentración está desactivado. La prueba solo se envía a este navegador.',
		},
	},

	button: {
		login: 'Iniciar sesión',
		retry: 'Reintentar',
		close: 'Cerrar',
		cancel: 'Cancelar',
		download: 'Descargar',
		loading: 'Iniciando sesión…',
		exporting: 'Exportando…',
		create: 'Crear {{entity}}',
		update: 'Editar {{entity}}',
		remove: 'Eliminar {{entity}}',
		purge: 'Purgar',
		removing: 'Eliminando…',
		purging: 'Purgando…',
		saving: 'Guardando…',
		save: 'Guardar {{entity}}',
		test: 'Probar {{entity}}',

		actions: {
			pause: 'Pausar',
			resume: 'Reanudar',
			remove: 'Eliminar',
			edit: 'Editar',
			export_csv: 'Exportar CSV',
			more: 'Más acciones',
			check_now: 'Comprobar ahora',
			purge_logs: 'Purgar registros',
			duplicate: 'Duplicar',
		},
	},

	entity: {
		monitor: 'monitor',
		notification: 'notificación',
		profile: 'perfil',
		maintenance: 'ventana de mantenimiento',
		first_account: 'primera cuenta',
	},

	validation: {
		summary: 'Corrija lo siguiente antes de guardar:',
		passwords_mismatch: 'Las contraseñas no coinciden',
		password_must_differ: 'La nueva contraseña debe ser distinta de la actual',
		password_required: 'La contraseña es obligatoria',
		smtp_username_required: 'Una contraseña necesita un usuario',
		alert_repeat_seconds: 'Use 0 para desactivar, o al menos 60 segundos',
		timeout_interval: 'El tiempo de espera debe ser menor que el intervalo',
		recurrence_until_after_start: 'La recurrencia debe terminar después de su primera repetición',
		telegram_bot_token: 'Token no válido (formato esperado: 123456789:AAH…)',
		telegram_chat_id: 'ID de chat no válido (un número o @nombredelcanal)',
		ntfy_topic: 'Tema no válido (letras, dígitos, - y _, máx. 64 caracteres)',
		gotify_app_token: 'Token de aplicación obligatorio',
		pagerduty_routing_key: 'Clave de integración obligatoria',
		matrix_room_id: 'ID de sala no válido (se espera !abcdef:example.org)',
		matrix_access_token: 'Token de acceso obligatorio',
		mattermost_channel: 'Canal no válido (su nombre en la URL, como town-square, o @usuario)',
		pushover_key: 'Se esperan 30 letras y dígitos',
		web_push_subscription: 'Añada al menos un navegador',
		webhook_headers:
			'Cabecera no válida: revise los nombres (Host y Content-Length no están permitidos) y no use acentos',
		hostname: 'Nombre de host o dirección IP no válidos (p. ej. smtp.gmail.com)',
		mqtt_topic: 'No se permiten comodines (+, #) ni topics que empiecen por $',
		mqtt_url: 'Use el formato [mqtt,mqtts,ws,wss]://host',
		udp_hex: 'Introduzca bytes hexadecimales completos, p. ej. 1b 00 ff',
		snmp_oid: 'Introduzca un OID numérico, p. ej. 1.3.6.1.2.1.1.3.0',
		snmp_expected_value: 'Se requiere un valor esperado para esta condición',
		snmp_expected_number: 'Esta condición requiere un número',
		snmp_community: 'Comunidad requerida',
		snmp_username: 'Usuario SNMPv3 requerido',
		snmp_password: 'Al menos 8 caracteres',
		snmp_privacy_requires_auth: 'El cifrado requiere un protocolo de autenticación',
		sftp_password_required: 'La contraseña es obligatoria',
		sftp_private_key_required: 'La clave privada es obligatoria',
		email_list: 'Lista de correos no válida (separe las direcciones con comas)',
	},

	select: {
		placeholder: 'Seleccionar',
		empty: 'Sin resultados.',
	},

	pages: {
		status_page: {
			powered_by: 'Funciona con',
			uptime: {
				state: {
					up: 'Operativo',
					degraded: 'Degradado',
					down: 'Caída',
					maintenance: 'Mantenimiento',
					nodata: 'Sin datos',
				},
				checks_one: 'en {{count}} comprobación',
				checks_other: 'en {{count}} comprobaciones',
				failures_one: '{{count}} comprobación fallida',
				failures_other: '{{count}} comprobaciones fallidas',
				degraded_checks_one: '{{count}} comprobación degradada',
				degraded_checks_other: '{{count}} comprobaciones degradadas',
				maintenance_one: '{{count}} comprobación durante un mantenimiento',
				maintenance_other: '{{count}} comprobaciones durante un mantenimiento',
				ago_hours_one: 'Hace {{count}} hora',
				ago_hours_other: 'Hace {{count}} horas',
				ago_days_one: 'Hace {{count}} día',
				ago_days_other: 'Hace {{count}} días',
				today: 'Hoy',
				no_data: 'Sin datos',
				label: 'de disponibilidad',
			},
			title: 'Panel de estado',
			subtitle: 'Supervisión de la infraestructura en tiempo real',
			description: {
				last_update: 'Última actualización: ',
				automatic_refresh: 'Actualización automática',
			},
			uptime_30d: 'Disponibilidad a 30 días',
			down_for: 'Caído desde hace {{duration}}',
			planned_downtime: '{{duration}} planificadas',
			verdict: {
				operational_one: 'Todos los sistemas operativos',
				operational_other: 'Los {{count}} servicios están operativos',
				degraded_one: '1 de {{total}} servicios está degradado',
				degraded_other: '{{count}} de {{total}} servicios están degradados',
				down_one: '1 de {{total}} servicios tiene una incidencia',
				down_other: '{{count}} de {{total}} servicios tienen una incidencia',
				maintenance_one: '1 servicio en mantenimiento',
				maintenance_other: '{{count}} servicios en mantenimiento',
			},
			layout: {
				label: 'Vista',
				grid: 'Cuadrícula',
				list: 'Lista',
				columns: {
					service: 'Servicio',
				},
			},
			not_found: {
				title: 'Página de estado no encontrada',
				description: 'No hay ninguna página de estado publicada en /status/{{slug}}.',
				description_global: 'No hay ninguna página de estado pública disponible en esta dirección.',
			},
			empty: {
				title: 'Todavía no hay ningún monitor',
				description: 'Añada un monitor para empezar a vigilar su infraestructura.',
			},
		},
		login: {
			title: 'Acceda a su cuenta',
			description: 'Introduzca sus credenciales para iniciar sesión.',
			forgot: '¿Ha olvidado su contraseña? Pida a un admin que la restablezca.',
		},
		change_password: {
			title: 'Elija una nueva contraseña',
			description: 'Su contraseña se ha restablecido. Elija la suya para continuar.',
			temporary: 'Contraseña temporal',
			submit: 'Guardar y continuar',
			sign_out: 'Cerrar sesión',
			required: 'Cambie su contraseña para continuar.',
		},
	},

	notifications: {
		table: {
			name: 'Nombre',
			type: 'Tipo',
			created_at: 'Creada el',
			actions: 'Acciones',
		},
		title: {
			create: 'Crear notificación',
			update: 'Editar notificación',
			remove: 'Eliminar notificación',
			notifications: 'Notificaciones',
		},
		description: {
			settings: 'Gestione sus notificaciones',
			remove: 'Esta acción es irreversible. Todos los datos asociados se eliminarán definitivamente',
		},
		empty: {
			title: 'Todavía no hay ningún canal de notificación',
			description: 'Cree uno para recibir avisos cuando un monitor caiga.',
		},
		type_group: {
			chat: 'Chat de equipo',
			push: 'Notificaciones push',
			other: 'Correo y webhook',
		},
		label: {
			is_default: 'Predeterminada',
			set_as_default: 'Usar esta notificación de forma predeterminada',
			type_notification: 'Tipo de notificación',
			notification_name: 'Nombre de la notificación',
		},
		placeholder: {
			notification_name: 'Alertas de {{ type }}',
		},
		alerts: {
			invalid: 'Algunos campos no son válidos: revise el formulario.',
			create: 'Notificación {{ data }} creada',
			update: 'Notificación {{ data }} actualizada',
			remove: 'Notificación eliminada',
			testing: {
				success: 'Notificación probada correctamente',
				error: 'Error al probar la notificación',
			},
		},
	},

	monitors: {
		protocol_group: {
			network: 'Web y red',
			database: 'Bases de datos',
			messaging: 'Mensajería y correo',
			containers: 'Contenedores',
			jobs: 'Jobs y crons',
		},

		push: {
			title: 'URL de push',
			description: 'Llame a esta URL al final de su job. Si no llega ninguna llamada a tiempo, la sonda pasa a caída.',
			token_hidden:
				'Solo los administradores ven la URL de push: basta para notificar la sonda como disponible o caída.',
			schedule_description:
				'Su job llama a la URL de la sonda; desde aquí no se contacta nada. Sin llamada durante {{ deadline }}, la sonda pasa a caída. El plazo se comprueba cada minuto.',
			equals: '≈ {{ duration }}',
			check_description: 'Plazo comprobado cada minuto',
			never: 'Aún no se ha recibido ninguna llamada.',
			example_cron: 'Tarea cron',
			example_failure: 'Notificar un fallo',
			regenerate: 'Nueva URL',
			regenerate_title: '¿Generar una nueva URL?',
			regenerate_description:
				'La URL actual deja de funcionar de inmediato. Todos los jobs que la llaman deben actualizarse, o la sonda pasará a caída.',
			regenerated: 'Nueva URL de push generada',
			last_call: 'Última llamada',
			expected_every: 'Esperada cada',
			grace: '+ {{ grace }} de margen',
			calls_received: 'Llamadas recibidas',
			just_now: 'Ahora mismo',
			ago: 'Hace {{ duration }}',
			never_short: 'Nunca',
			failure_reported: 'fallo notificado',
			examples: 'Ejemplos de integración',
		},

		section: {
			target: 'Qué supervisar',
			advanced: 'Opciones avanzadas',
			advanced_description:
				'Los valores predeterminados sirven para la mayoría de los monitores. Abra para ajustar la comprobación.',
			schedule: 'Planificación',
			schedule_description:
				'Con qué frecuencia se ejecuta la comprobación y cómo reintenta antes de lanzar una alerta.',
			schedule_check: 'Comprobación',
			schedule_check_description:
				'Una comprobación por intervalo, abandonada si no llega respuesta dentro del tiempo de espera.',
			schedule_retry: 'En caso de fallo',
			schedule_retry_description:
				'Cuántos reintentos, y cuánto esperar entre ellos, antes de marcar el servicio como caído y notificar.',
			unit_seconds: 's',
			unit_times: 'veces',
			settings: 'Ajustes',
			notifications_description: 'Canales avisados cuando este monitor cae.',
		},

		duplicate: {
			copy_name: '{{name}} (copia)',
			description: 'Copia de {{name}}. Ajuste el destino antes de guardar: no se crea nada hasta entonces.',
		},

		title: {
			create: 'Crear monitor',
			update: 'Editar monitor',
			remove: 'Eliminar monitor',
			purge_logs: 'Purgar los registros del monitor',
			pause: '¿Pausar este monitor?',
			resume: '¿Reanudar este monitor?',
			final_hour: 'Última hora',
			http_request_assertions: 'Petición HTTP y aserciones',
			duplicate: 'Duplicar monitor',
		},
		label: {
			period_seconds: 'Frecuencia esperada',
			grace_seconds: 'Margen de tolerancia',
			http_method: 'Método HTTP',
			follow_redirects: 'Seguir redirecciones',
			max_latency_ms: 'Latencia máxima (ms)',
			tls_expiry_warning_days: 'Umbral de aviso de caducidad TLS (días)',
			request_body: 'Cuerpo de la petición',
			request_headers_json: 'Cabeceras de la petición (objeto JSON)',
			authentication: 'Autenticación',
			assertions_json: 'Aserciones (array JSON)',
			scenario_steps_json: 'Pasos del escenario (array JSON, opcional)',
			tcp_host: 'Host TCP',
			tcp_port: 'Puerto TCP',
			udp_hostname: 'Host / dirección IP',
			udp_port: 'Puerto UDP',
			udp_format: 'Formato de los datos',
			udp_payload: 'Datos a enviar (opcional)',
			udp_require_response: 'Exigir una respuesta',
			udp_expected_response: 'Respuesta esperada (opcional)',
			dns_server: 'Servidor DNS',
			dns_port: 'Puerto DNS',
			notification_certificate: 'Aviso de caducidad del certificado',
			ignore_certificate_errors: 'Ignorar los errores TLS / SSL en sitios HTTPS',
			websocket_url: 'URL de WebSocket',
			websocket_subprotocol: 'Subprotocolo (opcional)',
			websocket_ignore_certificate_errors: 'Ignorar errores TLS / SSL en URL wss://',
			docker_container_name: 'Nombre o ID del contenedor',
			docker_host: 'Host de Docker',
			docker_service_name: 'Nombre o ID del servicio',
			docker_min_available_percent: 'Réplicas disponibles mínimas (%)',
			http_code_allowed: 'Códigos de estado aceptados',
			dns_record: 'Registro DNS',
			ping_ip: 'Nombre de host / dirección IP',
			ping_heartbeat_interval: 'Intervalo de latido',
			ping_max_packet: 'Pérdida máxima de paquetes',
			ping_size: 'Tamaño de los paquetes',
			ping_delay: 'Intervalo entre pings (ms)',
			postgresql_connection_string: 'Cadena de conexión de PostgreSQL',
			postgresql_query: 'Consulta',
			sqlserver_connection_string: 'Cadena de conexión de Microsoft SQL Server',
			sqlserver_query: 'Consulta',
			mysql_connection_string: 'Cadena de conexión de MySQL/MariaDB',
			mysql_query: 'Consulta',
			redis_connection_string: 'Cadena de conexión de Redis',
			redis_command: 'Comando',
			mongodb_connection_string: 'Cadena de conexión de MongoDB',
			mongodb_command: 'Comando (documento JSON)',
			oracle_connection_string: 'Cadena de conexión de Oracle',
			oracle_query: 'Consulta',
			smtp_hostname: 'Nombre de host / dirección IP',
			smtp_port: 'Puerto',
			smtp_security: 'Seguridad SMTP',
			kafka_brokers: 'Brokers de Kafka',
			kafka_topic: 'Nombre del topic de Kafka',
			kafka_message: 'Mensaje del productor de Kafka',
			kafka_ssl: 'Activar SSL en Kafka',
			kafka_auto_topic_creation: 'Activar la creación automática de topics en Kafka',
			rabbitmq_management_nodes: 'Nodos de gestión de RabbitMQ',
			rabbitmq_username: 'Nombre de usuario de RabbitMQ',
			rabbitmq_password: 'Contraseña de RabbitMQ',
			mqtt_url: 'URL del broker',
			mqtt_username: 'Nombre de usuario (opcional)',
			mqtt_password: 'Contraseña (opcional)',
			mqtt_topic: 'Topic de prueba (opcional)',
			mqtt_client_id: 'ID de cliente (opcional)',
			mqtt_ignore_certificate_errors: 'Ignorar errores de certificado TLS / SSL (mqtts://, wss://)',
			snmp_host: 'Host / dirección IP',
			snmp_port: 'Puerto',
			snmp_version: 'Versión de SNMP',
			snmp_community: 'Comunidad',
			snmp_username: 'Usuario SNMPv3',
			snmp_auth_protocol: 'Protocolo de autenticación',
			snmp_auth_password: 'Contraseña de autenticación',
			snmp_priv_protocol: 'Protocolo de cifrado',
			snmp_priv_password: 'Contraseña de cifrado',
			sftp_hostname: 'Nombre de host / dirección IP',
			sftp_port: 'Puerto',
			sftp_username: 'Usuario',
			sftp_auth_method: 'Autenticación',
			sftp_password: 'Contraseña',
			sftp_private_key: 'Clave privada',
			sftp_private_key_passphrase: 'Frase de contraseña de la clave (opcional)',
			sftp_host_key_fingerprint: 'Huella de la clave del host (opcional)',
			sftp_path: 'Archivo o directorio a comprobar (opcional)',
			snmp_oid: 'OID',
			snmp_condition: 'Condición',
			snmp_expected_value: 'Valor esperado',
			protocol: 'Protocolo del monitor',
			interval: 'Intervalo',
			timeout: 'Tiempo de espera',
			name_monitor: 'Nombre del monitor',
			retry: 'Reintentos',
			interval_retry: 'Espaciado',
			alert_repeat_seconds: 'Reenviar la alerta cada (s)',
			notifications: 'Notificaciones',
			remove_confirmation: 'Confirme el nombre del monitor',
		},
		tls: {
			expired: 'Certificado caducado hace {{days}} d',
			expires_in: 'El certificado caduca en {{days}} d',
			expires_today: 'El certificado caduca hoy',
			valid_for: 'Certificado válido {{days}} d',
			expires_on: 'Caduca el {{date}}',
			checked_at: 'Última lectura {{date}}',
		},
		uptime: {
			h24: 'Disponibilidad 24 h',
			d7: 'Disponibilidad 7 d',
			d30: 'Disponibilidad 30 d',
		},
		latency: {
			current: 'Actual',
			average: 'Media',
			max_peak: 'Pico máximo',
			min: 'Mínima',
		},
		tabs: {
			logs: 'Registro',
			incidents: 'Incidencias',
		},

		chart: {
			title: 'Tiempo de respuesta',
			response_time: 'Tiempo de respuesta (ms)',
			average_reference: 'media {{value}} ms',
			select_range: 'Elegir el periodo',
			loading: 'Cargando el gráfico…',
			empty: 'No hay datos en el periodo seleccionado',
		},
		logs: {
			column: {
				date: 'Fecha',
				status: 'Estado',
				response_time: 'Tiempo de respuesta',
				message: 'Mensaje',
			},
			title: 'Registros de supervisión',
			description: 'Actividad reciente del monitor',
			filter_all: 'Todos',
			filter_success: 'Correctos',
			filter_degraded: 'Degradados',
			filter_errors: 'Errores',
			no_message: 'Sin mensaje',
			empty_filter: 'No hay registros para este filtro',
			showing: '{{count}} de {{total}} mostrados — siga desplazándose',
		},
		description: {
			authentication_optional: 'Opcional. Elija Basic o Bearer solo si es necesario.',
			remove_confirmation: 'Escriba exactamente este valor para habilitar la eliminación:',
			max_latency_ms:
				'La comprobación falla si la respuesta es más lenta. Entre 1 y 5000 ms, ya que el cliente HTTP expira a los 5 s. Déjelo vacío para desactivar el umbral.',
			remove: 'Esta acción es irreversible. Todos los datos asociados se eliminarán definitivamente',
			check_now_disabled: 'Reanude este monitor para lanzar una comprobación.',
			purge_logs:
				'Esto eliminará definitivamente los resultados detallados de este monitor. Su historial de disponibilidad se conserva.',
			dns_server: 'Cloudflare es el servidor predeterminado. Puede cambiar de resolutor en cualquier momento.',
			websocket_subprotocol: 'Se envía en Sec-WebSocket-Protocol. El servidor debe aceptarlo; si no, el monitor falla.',
			docker_host:
				'unix:///var/run/docker.sock para el motor local, o tcp://host:2375 (por ejemplo un docker-socket-proxy de solo lectura). El worker necesita acceso.',
			docker_service_host:
				'Debe apuntar a un nodo manager del Swarm: unix:///var/run/docker.sock en un manager, o tcp://host:2375 (por ejemplo docker-socket-proxy con SERVICES=1 y TASKS=1).',
			docker_min_available_percent:
				'Proporción de réplicas deseadas que deben estar en ejecución para considerar el servicio disponible. 100 = todas las réplicas (el monitor está UP o DOWN). Por debajo de 100, un servicio parcialmente en ejecución pasa a degradado: en naranja y notificado, pero se sigue contando como disponible en el uptime.',
			dns_port: 'Puerto del servidor DNS. 53 de forma predeterminada. Puede cambiarlo en cualquier momento.',
			smtp_security:
				'«SMTPS» prueba SMTP/TLS implícito; «Ignorar TLS» conecta en texto plano; «STARTTLS» conecta, envía STARTTLS y verifica el certificado del servidor. Ninguna de estas comprobaciones envía un correo.',
			rabbitmq_management_nodes:
				'Introduzca las URL de los nodos de gestión de RabbitMQ, con protocolo y puerto, separadas por comas. Ejemplo: https://node1.rabbitmq.com:15672',
			mqtt_url:
				'Formato: [mqtt,mqtts,ws,wss]://host[:puerto][/ruta]. Puertos por defecto: 1883 (mqtt), 8883 (mqtts), 80 (ws), 443 (wss). Con WebSocket, añada la ruta si el broker la necesita, p. ej. wss://broker.example.com:8084/mqtt.',
			mqtt_username: 'Déjelo vacío para un acceso anónimo. La contraseña solo se envía con un nombre de usuario.',
			mqtt_topic:
				'Si se indica, el monitor se suscribe a este topic, publica un mensaje de prueba (QoS 0, no retenido) y espera recibirlo. Sin comodines (+, #).',
			mqtt_client_id:
				'Déjelo vacío para usar un ID aleatorio en cada comprobación. Un ID fijo desconecta a cualquier otro cliente que lo use.',
			snmp_password: 'Al menos 8 caracteres, como exige SNMPv3.',
			snmp_priv_protocol: 'El cifrado requiere un protocolo de autenticación.',
			udp_format:
				'Se aplica a los datos enviados y a la respuesta esperada. Los bytes hexadecimales pueden separarse con espacios o dos puntos.',
			udp_payload:
				'Se envían en un solo datagrama. La mayoría de los servicios solo responden a una solicitud válida de su propio protocolo. Déjelo vacío para enviar un solo byte nulo.',
			udp_require_response:
				'Recomendado. Si se desactiva, la ausencia de respuesta cuenta como éxito: el monitor solo falla si el host indica que el puerto está cerrado, por lo que un host inaccesible o un cortafuegos puede pasar desapercibido.',
			udp_expected_response: 'El monitor falla si la respuesta no contiene este valor (distingue mayúsculas en texto).',
			snmp_oid:
				'OID numérico del valor a leer, p. ej. 1.3.6.1.2.1.1.3.0 (sysUpTime). Los valores simples terminan en .0.',
			snmp_expected_value: 'Los números se comparan como números; el resto, como texto (distingue mayúsculas).',
			sftp_private_key:
				'Pegue la clave completa (OpenSSH, PEM o PuTTY). Mejor una clave dedicada, limitada a SFTP en el servidor.',
			sftp_host_key_fingerprint:
				'SHA256:… tal como lo muestra ssh-keygen -lf para la clave del servidor. Sin huella se acepta cualquier clave: los resultados de las comprobaciones muestran la clave presentada para que pueda copiarla aquí.',
			sftp_path:
				'Absoluta o relativa al directorio personal. El monitor falla si no existe. Su tamaño y fecha de modificación aparecen en los resultados de las comprobaciones.',
			alert_repeat_seconds:
				'Mientras el monitor siga caído, la alerta se reenvía por los mismos canales con este intervalo. 0 envía una sola notificación, como antes. Mínimo 60 s.',
			check_interval: 'Comprobación cada {{ interval }} segundos',
			enabled: 'Un monitor en pausa conserva su historial pero no ejecuta ninguna comprobación.',
			now: 'Ahora',
			one_hour_ago: 'Hace 1 hora',
			paused_slot: 'El monitor estaba en pausa, no se ejecutó ninguna comprobación.',
			pause:
				'Las comprobaciones se detienen hasta que lo reanude. El historial se conserva y no se enviará ninguna alerta.',
			resume: 'Las comprobaciones se reanudan de inmediato, con el intervalo configurado.',
		},
		option: {
			smtp_ignore_tls: 'Ignorar TLS',
			snmp_none: 'Ninguno',
			udp_text: 'Texto',
			udp_hex: 'Hexadecimal',
			snmp_any: 'Cualquier valor (el agente responde)',
			snmp_contains: 'Contiene',
			sftp_auth_password: 'Contraseña',
			sftp_auth_private_key: 'Clave privada',
			no_authentication: 'Sin autenticación',
			basic_authentication: 'Autenticación Basic',
			bearer_token: 'Token Bearer',
		},
		placeholder: {
			search_protocol: 'Buscar un protocolo…',
			name_monitor: 'API de producción',
			alert_repeat_seconds: '0 — desactivado',
			username: 'Nombre de usuario',
			password: 'Contraseña',
			bearer_token: 'Token Bearer',
		},
		error: {
			invalid_json: 'JSON no válido',
		},
		alerts: {
			create: 'Monitor {{ data }} creado',
			update: 'Monitor {{ data }} actualizado',
			remove: 'Monitor eliminado',
			purge_logs: 'Registros del monitor purgados',
			check_now: 'Comprobación solicitada, el resultado aparecerá en unos segundos',
			check_now_already_running: 'Ya hay una comprobación en curso para este monitor',
			paused: 'Monitor en pausa',
			resumed: 'Monitor reanudado',
		},
	},

	incidents: {
		title: 'Incidencias',
		description: 'Cada caída que generó una alerta, desde la primera comprobación fallida hasta la recuperación.',
		ongoing: {
			title: 'En curso',
			description: 'Monitores caídos ahora mismo. La duración cuenta desde la primera comprobación fallida.',
			empty: 'Ninguna incidencia en curso: todos los monitores alertados se han recuperado.',
			since: 'desde {{time}}',
		},
		history: {
			title: 'Historial',
			closed: 'Incidencias resueltas',
			hint: 'Las duraciones se miden entre dos comprobaciones: un monitor comprobado cada 5 minutos no ve una caída más corta.',
		},
		summary: {
			count: 'Incidencias',
			ongoing: '{{count}} en curso',
			downtime: 'Tiempo total de caída',
			mttr: 'Tiempo medio de recuperación',
			mttr_empty: 'Ninguna incidencia resuelta todavía',
			longest: 'Incidencia más larga',
		},
		filters: {
			probe: 'Monitor',
			all_probes: 'Todos los monitores',
			period: 'Periodo',
			periods: {
				'24h': 'Últimas 24 horas',
				'7d': 'Últimos 7 días',
				'30d': 'Últimos 30 días',
				'90d': 'Últimos 90 días',
				'365d': 'Últimos 12 meses',
			},
			months: 'Meses naturales',
			this_month: 'Este mes',
		},
		table: {
			probe: 'Monitor',
			started: 'Inicio',
			ended: 'Resuelto',
			duration: 'Duración',
			cause: 'Causa',
			actions: 'Acciones',
		},
		acknowledge: {
			action: 'Reconocer',
			hint: 'Detiene los recordatorios de esta caída. La recuperación se seguirá notificando.',
			done: 'Reconocida a las {{time}}',
			success: 'Incidencia reconocida: no habrá más recordatorios para esta caída.',
			closed: 'Esta incidencia ya está resuelta: ya no se puede reconocer.',
		},
		note: {
			add: 'Añadir una nota',
			edit: 'Editar la nota',
			title: 'Nota de la incidencia',
			description: '{{probe}}, desde {{time}}. Visible en el historial: la causa y lo que se hizo.',
			placeholder: 'P. ej.: certificado caducado, renovado a las 09:40',
			length: '{{length}} / {{max}}',
			save: 'Guardar',
			saved: 'Nota guardada',
		},
		probe: {
			see_all: 'Historial completo',
		},
		export: {
			hint: 'Descarga las incidencias del periodo, incluidas las que siguen en curso, en formato CSV.',
			too_large: 'Demasiadas incidencias en este periodo para exportarlas: elija uno más corto.',
		},
		closed_reason: {
			RECOVERY: 'Recuperado',
			PROBE_DISABLED: 'Monitor pausado',
		},
		empty: {
			title: 'Ninguna incidencia en este periodo',
			description: 'Una incidencia aparece aquí en cuanto un monitor genera una alerta.',
		},
		pagination: {
			range: '{{from}}–{{to}} de {{total}}',
			previous: 'Anterior',
			next: 'Siguiente',
		},
	},

	maintenances: {
		title: {
			index: 'Ventanas de mantenimiento',
			start: 'Iniciar una ventana de mantenimiento',
			remove: '¿Eliminar esta ventana de mantenimiento?',
		},
		description: {
			index: 'Inactividad planificada: las alertas permanecen en silencio y no se descuenta disponibilidad.',
			start:
				'Las alertas se suprimen y no se descuenta disponibilidad. Las comprobaciones siguen ejecutándose, así que podrá ver el servicio volver.',
			start_hint: 'Siempre puede terminarla antes. La ausencia de una opción sin límite es deliberada.',
			remove:
				'Eliminar «{{title}}» elimina también sus repeticiones programadas. Las alertas se reanudan de inmediato.',
		},
		actions: {
			schedule: 'Programar una ventana',
			start: 'Mantenimiento',
			end: 'Finalizar',
		},
		badge: {
			in_progress: 'Mantenimiento, quedan {{duration}}',
			scheduled: 'Mantenimiento en {{duration}}',
		},
		recurrence: {
			ONCE: 'Puntual',
			DAILY: 'Diaria',
			WEEKLY: 'Semanal',
			MONTHLY: 'Mensual',
		},
		table: {
			title: 'Ventana',
			state: 'Próxima repetición',
			recurrence: 'Repetición',
			duration: 'Duración',
			monitors: 'Monitores',
			actions: 'Acciones',
			in_progress: 'En curso, quedan {{duration}}',
			no_occurrence: 'Nada programado',
			inactive: 'Desactivada',
		},
		form: {
			title_placeholder: 'Migración de base de datos',
			probes: 'Monitores cubiertos',
			starts_at: 'Inicio',
			duration: 'Duración (minutos)',
			duration_description: 'Una ventana que nadie cierra es una supervisión desarmada en silencio.',
			recurrence: 'Repetición',
			timezone: 'Zona horaria',
			timezone_description: 'Mantiene una ventana de las 02:00 a las 02:00 a ambos lados de un cambio de hora.',
			recurrence_until: 'Repetir hasta',
			recurrence_until_description: 'Déjelo vacío para repetir indefinidamente.',
			active: 'Activada',
			active_description: 'Desactívela para conservar la ventana sin que suprima nada.',
			is_public: 'Mostrar en la página de estado',
			is_public_description:
				'Publicar el calendario de un parque interno es publicar también cuándo están bajadas sus defensas.',
		},
		alerts: {
			created: 'Ventana de mantenimiento «{{title}}» programada',
			updated: 'Ventana de mantenimiento «{{title}}» actualizada',
			removed: 'Ventana de mantenimiento eliminada',
			started: 'Mantenimiento iniciado',
			ended: 'Mantenimiento terminado',
			occurrence_cancelled: 'Repetición cancelada',
		},
		empty: {
			title: 'Todavía no hay ninguna ventana de mantenimiento',
			description: 'Programe una antes de su próximo despliegue y las alertas permanecerán en silencio.',
		},
	},

	tags: {
		title: {
			index: 'Etiquetas',
			create: 'Nueva etiqueta',
			update: 'Editar la etiqueta',
			remove: '¿Eliminar esta etiqueta?',
		},
		description: {
			index:
				'Agrupe sus monitores y luego filtre la lista o asigne un mantenimiento o un canal de notificación de una sola vez.',
			form: 'Todo lo que apunta a esta etiqueta la sigue: un monitor añadido aquí queda cubierto de inmediato.',
			remove_one: '«{{name}}» se quitará de {{count}} monitor. El monitor se conserva.',
			remove_other: '«{{name}}» se quitará de {{count}} monitores. Los monitores se conservan.',
			in_use:
				'Esta etiqueta todavía se usa en: {{names}}. Quítela primero de ahí; de lo contrario, dejarían de cubrir sus monitores sin avisar.',
		},
		actions: {
			create: 'Crear',
			save: 'Guardar',
			remove: 'Eliminar',
		},
		table: {
			name: 'Etiqueta',
			probes: 'Monitores',
			maintenances: 'Mantenimientos',
			notifications: 'Canales de notificación',
			actions: 'Acciones',
		},
		form: {
			name: 'Nombre',
			color: 'Color',
			probes: 'Monitores',
			probes_description: 'Monitores que llevan esta etiqueta.',
			none: 'Aún no hay etiquetas. Créelas en la página Etiquetas.',
			probe_tags_description:
				'Los mantenimientos y canales que apuntan a una de estas etiquetas también cubren este monitor.',
			targets: 'Etiquetas o monitores',
			maintenance_description:
				'Una etiqueta cubre todos los monitores que la llevan, incluidos los que se etiqueten más adelante. Una ventana sin monitores no silencia nada.',
			notification_description:
				'Este canal también recibe alertas de todos los monitores con al menos una de estas etiquetas.',
		},
		color: {
			GRAY: 'Gris',
			RED: 'Rojo',
			ORANGE: 'Naranja',
			YELLOW: 'Amarillo',
			GREEN: 'Verde',
			TEAL: 'Turquesa',
			BLUE: 'Azul',
			PURPLE: 'Morado',
			PINK: 'Rosa',
		},
		filter: {
			label: 'Filtrar los monitores por etiqueta',
			empty: 'Ningún monitor coincide con este filtro.',
		},
		preview_one: '{{count}} monitor afectado',
		preview_other: '{{count}} monitores afectados',
		via_tag: 'por una etiqueta',
		alerts: {
			created: 'Etiqueta «{{name}}» creada',
			updated: 'Etiqueta «{{name}}» actualizada',
			removed: 'Etiqueta eliminada',
		},
		errors: {
			name_already_used: 'Ya existe una etiqueta con este nombre.',
			in_use: 'Esta etiqueta todavía se usa en un mantenimiento o un canal de notificación.',
		},
		empty: {
			title: 'Aún no hay etiquetas',
			description: 'Cree una, por ejemplo «prod», y elija sus monitores.',
		},
	},

	profile: {
		title: {
			update_profile: 'Editar perfil',
			update_password: 'Cambiar la contraseña',
			create_first_user: 'Cree su cuenta',
			preferences: 'Preferencias de visualización',
		},
		tabs: {
			account: 'Cuenta',
			password: 'Contraseña',
			notifications: 'Notificaciones',
			preferences: 'Preferencias',
		},
		description: {
			current_password: 'Por seguridad, confirme la contraseña que usa actualmente.',
			update_password: 'Cambiar la contraseña cierra sus otras sesiones.',
			update_profile: 'Gestione sus datos personales para mantener su cuenta exacta y segura.',
			create_first_user: 'Introduzca su correo electrónico para crear el primer usuario e inicializar la aplicación.',
			preferences: 'Se guardan en este navegador, no en su cuenta: otro navegador conserva su propia elección.',
			language: 'Se aplica de inmediato. Las fechas, horas y cifras siguen la misma elección.',
			theme: '«Sistema» sigue la configuración de su sistema operativo.',
		},
		label: {
			current_password: 'Contraseña actual',
			password: 'Nueva contraseña',
			password_confirm: 'Confirmar contraseña',
			language: 'Idioma',
			theme: 'Tema',
		},
		alerts: {
			update_profile: 'Perfil actualizado',
			update_password: 'Contraseña actualizada',
			create_first_user: 'Primer usuario creado',
		},
	},

	dashboard: {
		title: {
			monitors: 'Monitores',
			monitors_up: 'Monitores UP',
			monitors_down: 'Monitores DOWN',
			uptime: 'Disponibilidad media',
			notifications: 'Notificaciones',
			last_24_hours: 'Últimas 24 horas',
			response_time_average: 'Tiempo de respuesta medio',
			incidents: 'Comprobaciones fallidas',
			checks_executed: 'Comprobaciones ejecutadas',
		},

		description: {
			monitors: 'Total de monitores',
			monitors_up: 'Operativos',
			monitors_down: 'Caídos',
			uptime: 'Todos los servicios',
			avg_response_time: 'Latencia media',
			on_24_hours: 'En 24 horas',
			latency_average: 'Latencia media',
			executing: 'Ejecutadas',
			currently_incidents: 'Incidencias actualmente activas',
		},

		events: {
			title: 'Eventos recientes',
			description: 'Incidencias abiertas y resueltas',
			empty: 'Ninguna incidencia por ahora',
			see_all: 'Todas las incidencias',
			opened: 'Caída',
			ongoing: 'En curso',
			lasted: 'tras {{duration}} de caída',
		},

		legend: {
			up: 'Operativo',
			down: 'Caído',
		},

		table: {
			services: 'Servicios',
			times: 'Tiempos',
			status: 'Estado',
			empty: 'No hay datos en la tabla',
		},
	},

	timeRanger: {
		last_1_hour: 'Última hora',
		last_3_hours: 'Últimas 3 horas',
		last_6_hours: 'Últimas 6 horas',
		last_24_hours: 'Últimas 24 horas',
		last_7_days: 'Últimos 7 días',
	},

	onboarding: {
		progress: 'Paso {{current}} de {{total}}',
		actions: {
			start: 'Empezar',
			next: 'Siguiente',
			previous: 'Atrás',
			skip: 'Omitir la guía',
			finish: 'Terminar',
			create_monitor: 'Crear mi primer monitor',
		},
		steps: {
			welcome: {
				title: 'Bienvenido a Uptime Kotlin',
				description:
					'Un recorrido rápido por la interfaz, alrededor de un minuto. Puede volver a abrir esta guía en cualquier momento desde el menú de su perfil.',
			},
			new_monitor: {
				title: 'Crear un monitor',
				description:
					'Un monitor comprueba periódicamente que un servicio responde: sitio web (HTTP), WebSocket, puerto TCP, ping, DNS, bases de datos (PostgreSQL, MySQL, SQL Server, Oracle, Redis, MongoDB), SMTP, Kafka, RabbitMQ o contenedores Docker. Empiece por aquí.',
			},
			dashboard: {
				title: 'Panel',
				description:
					'La vista general: monitores operativos y caídos, disponibilidad media, tiempos de respuesta y últimos eventos.',
			},
			monitors: {
				title: 'Sus monitores',
				description:
					'Todos sus monitores aparecen aquí con su estado en tiempo real. Abra uno para ver su historial y tiempos de respuesta, o lanzar una comprobación inmediata. El filtro ayuda cuando la lista crece.',
			},
			incidents: {
				title: 'Incidencias',
				description:
					'Cada caída que generó una alerta, desde la primera comprobación fallida hasta la recuperación: lo que está caído ahora, el historial, el tiempo total de caída y el tiempo medio de recuperación.',
			},
			maintenances: {
				title: 'Mantenimiento',
				description:
					'Programe una ventana de mantenimiento antes de una intervención: las alertas quedan en silencio y la disponibilidad no se descuenta, pero las comprobaciones continúan.',
			},
			status_page: {
				title: 'Páginas de estado',
				description:
					'Páginas públicas, sin inicio de sesión. /status muestra todos los monitores; cree tantas páginas como quiera en /status/<nombre>, con sus propios grupos y orden.',
			},
			notifications: {
				title: 'Notificaciones',
				description:
					'Discord, Slack, Teams, Telegram, Mattermost, Matrix, ntfy, Gotify, Pushover, PagerDuty, navegador, correo o webhook: cree aquí los canales que le avisan de una caída al momento.',
			},
			header: {
				title: 'Actualización y tema',
				description:
					'Los datos se actualizan solos cada minuto; este indicador muestra la última actualización. Al lado, cambie entre tema claro y oscuro.',
			},
			settings: {
				title: 'Ajustes',
				description:
					'Su cuenta, su contraseña, la autenticación en dos pasos y el idioma. Los administradores también encuentran aquí la administración (usuarios, retención, copia de seguridad), así como esta guía.',
			},
			done: {
				title: 'Todo listo',
				description: 'Lo más útil ahora: crear su primer monitor y asociarle una notificación para recibir alertas.',
			},
		},
	},

	status_pages: {
		table: {
			page: 'Página',
			address: 'Dirección',
			groups: 'Grupos',
			probes: 'Monitores',
			access: 'Acceso',
			actions: 'Acciones',
			all_probes: 'Todos',
			public: 'Pública',
		},
		private: 'Privada',
		uptime_period: {
			H1: 'Última hora, comprobación a comprobación',
			D1: '24 horas',
			D7: '7 días',
			D30: '30 días',
			D60: '60 días',
			D90: '90 días',
		},
		title: {
			index: 'Páginas de estado',
			create: 'Nueva página de estado',
			update: 'Editar página de estado',
			remove: '¿Eliminar esta página de estado?',
		},
		description: {
			index:
				'Páginas públicas para compartir con sus usuarios. Cada una muestra los monitores que elija, agrupados y en el orden que quiera.',
			editor: 'Elija los monitores, agrúpelos y arrástrelos a su lugar.',
			remove: '«{{title}}» dejará de estar disponible en /status/{{slug}}. Los monitores no se modifican.',
		},
		actions: {
			back: 'Todas las páginas de estado',
			create: 'Nueva página',
			view: 'Ver la página',
		},
		global: {
			title: 'Todos los monitores',
			description: 'Página integrada, todos los monitores activos',
			private_description: 'Solo los usuarios con sesión iniciada en esta instancia pueden ver /status.',
			alerts: {
				private: 'La página «Todos los monitores» ahora es privada.',
				public: 'La página «Todos los monitores» ahora es pública.',
			},
		},
		empty: {
			title: 'Todavía no hay páginas personalizadas',
			description:
				'Cree una para publicar una selección de monitores en su propia dirección, por ejemplo /status/mi-empresa.',
		},
		form: {
			settings: 'Ajustes',
			title: 'Título',
			title_placeholder: 'Mi empresa — estado de los servicios',
			slug: 'Dirección',
			slug_description: 'Minúsculas, cifras y guiones. Es la dirección pública de la página.',
			description: 'Descripción',
			description_placeholder: 'Se muestra bajo el título',
			default_layout: 'Vista por defecto',
			default_layout_description: 'Los visitantes pueden cambiarla; su elección se recuerda.',
			uptime_period: 'Disponibilidad mostrada',
			uptime_period_description: 'Hasta dónde llega la barra de cada monitor.',
			private: 'Página privada',
			private_description:
				'Solo los usuarios con sesión iniciada en esta instancia pueden verla. Sus monitores también se ocultan a los visitantes en /status.',
			custom_domain: 'Dominio personalizado',
			custom_domain_description:
				'Opcional. Cree un CNAME hacia {{host}} y declare el dominio en su proxy inverso, que gestiona el HTTPS. La página se mostrará en la raíz de ese dominio.',
			save: 'Guardar',
			unsaved: 'Cambios sin guardar',
			layout_title: 'Grupos y monitores',
			layout_description:
				'Arrastre las asas para reordenar los grupos, o para mover un monitor dentro de su grupo o a otro.',
			add_group: 'Añadir un grupo',
			group_name: 'Nombre del grupo',
			group_name_placeholder: 'Grupo sin título',
			remove_group: 'Eliminar el grupo',
			move_group: 'Mover el grupo',
			move_probe: 'Mover {{name}}',
			remove_probe: 'Quitar {{name}}',
			add_probe: 'Añadir un monitor',
			search_probe: 'Buscar un monitor…',
			no_probe_left: 'No quedan monitores por añadir.',
			empty_group: 'Suelte un monitor aquí o añada uno abajo.',
			unknown_probe: 'Monitor eliminado',
		},
		validation: {
			title: 'El título es obligatorio.',
			slug: 'Use solo minúsculas, cifras y guiones simples.',
			custom_domain: 'Introduzca un nombre de dominio, por ejemplo status.example.com.',
			custom_domain_private: 'Una página privada no puede tener dominio personalizado.',
		},
		alerts: {
			created: 'Página de estado «{{title}}» creada',
			updated: 'Página de estado «{{title}}» guardada',
			removed: 'Página de estado eliminada',
		},
	},

	announcements: {
		title: {
			index: 'Anuncios',
			create: 'Nuevo anuncio',
			update: 'Editar anuncio',
			remove: '¿Eliminar este anuncio?',
		},
		description: {
			index:
				'Mensajes que aparecen en la parte superior de sus páginas de estado públicas: un problema en curso, trabajos previstos, una información.',
			remove: '«{{title}}» desaparecerá de las páginas de estado. Esta acción es irreversible.',
		},
		severity: {
			INFO: 'Información',
			DEGRADED: 'Servicio degradado',
			OUTAGE: 'Caída',
			MAINTENANCE: 'Mantenimiento',
		},
		state: {
			SCHEDULED: 'Programado',
			ACTIVE: 'Visible',
			ENDED: 'Finalizado',
		},
		actions: {
			create: 'Nuevo anuncio',
			publish: 'Publicar',
			save: 'Guardar',
			end: 'Finalizar',
		},
		form: {
			title: 'Título',
			title_placeholder: 'Lentitud en la API',
			severity: 'Gravedad',
			body: 'Mensaje',
			body_placeholder: 'Qué ocurre, a quién afecta, qué están haciendo.',
			body_description: 'Texto sin formato; se conservan los saltos de línea.',
			starts_at: 'Visible a partir del',
			starts_at_description: 'En su zona horaria. Una fecha futura lo programa.',
			ends_at: 'Visible hasta el',
			ends_at_description: 'En su zona horaria.',
			has_ends_at: 'Definir una fecha de fin',
			has_ends_at_on: 'El anuncio desaparece solo en esta fecha.',
			has_ends_at_off: 'Sin fecha de fin: el anuncio permanece hasta que lo finalice.',
			pages: 'Páginas de estado',
			pages_description: 'Las páginas en las que aparece el anuncio.',
			show_on_global: 'Mostrar también en /status',
			show_on_global_description: 'La página integrada, con todos los monitores.',
		},
		validation: {
			title: 'El título es obligatorio.',
			starts_at: 'Indique cuándo aparece el anuncio.',
			ends_after_start: 'El fin debe ser posterior al inicio.',
			ends_at_required: 'Elija cuándo desaparece el anuncio, o desactive la fecha de fin.',
			target: 'Elija al menos una página, o /status.',
		},
		table: {
			title: 'Anuncio',
			state: 'Estado',
			pages: 'Páginas',
			actions: 'Acciones',
			severity: 'Gravedad',
			starts: 'Inicio',
			ends: 'Fin',
			no_end: 'Hasta que lo finalice',
			no_target: 'Ya no tiene páginas',
		},
		empty: {
			title: 'Todavía no hay anuncios',
			description:
				'Publique uno para avisar a sus usuarios de un problema o de trabajos, directamente en sus páginas de estado.',
		},
		alerts: {
			created: 'Anuncio «{{title}}» publicado',
			updated: 'Anuncio «{{title}}» guardado',
			ended: 'Anuncio finalizado: ya no aparece en las páginas de estado',
			removed: 'Anuncio eliminado',
			not_started: 'Este anuncio aún no ha empezado: edítelo o elimínelo.',
		},
		public: {
			current: 'Anuncios en curso',
			posted: 'Publicado el {{date}}',
			until: 'hasta el {{date}}',
		},
	},

	layout: {
		breadcrumb: {
			monitor: 'Monitor',
		},
		theme: {
			switch_to_light: 'Cambiar al tema claro',
			switch_to_dark: 'Cambiar al tema oscuro',
			system: 'Sistema',
			light: 'Claro',
			dark: 'Oscuro',
		},
		language: {
			label: 'Idioma',
			en: 'English',
			fr: 'Français',
			de: 'Deutsch',
			es: 'Español',
		},
		updated: {
			seconds_one: 'Actualizado hace {{count}} s',
			seconds_other: 'Actualizado hace {{count}} s',
			minutes_one: 'Actualizado hace {{count}} min',
			minutes_other: 'Actualizado hace {{count}} min',
		},
		sidebar: {
			groups: {
				monitoring: 'Supervisión',
				configuration: 'Configuración',
			},
			ongoing_incidents_one: '{{count}} incidente en curso',
			ongoing_incidents_other: '{{count}} incidentes en curso',
			monitors: 'Monitores',
			search: {
				placeholder: 'Filtrar monitores',
				label: 'Filtrar monitores por nombre o descripción',
				clear: 'Borrar el filtro',
				count: '{{visible}} de {{total}}',
				empty: 'Ningún monitor coincide con «{{query}}».',
			},
			settings: 'Ajustes',
			logout: 'Cerrar sesión',
			guide: 'Guía de uso',
			report_issue: 'Informar de un problema',
			documentation: 'Documentación',
			new_tab: '(se abre en una pestaña nueva)',
			release_notes: 'Notas de la versión',
			dashboard: 'Panel',
			status_page: 'Páginas de estado',
			announcements: 'Anuncios',
			notifications: 'Notificaciones',
			tags: 'Etiquetas',
			administration: 'Administración',
			incidents: 'Incidencias',
			maintenances: 'Mantenimiento',
			new_monitor: 'Nuevo monitor',
		},
	},
	file_dropzone: {
		prompt: 'Suelte su archivo aquí o',
		browse: 'examine',
		replace: 'Reemplazar',
		remove: 'Quitar el archivo',
	},
	backup: {
		tab: 'Copia de seguridad',
		download: {
			title: 'Descargar una copia de seguridad',
			description:
				'Etiquetas, monitores, canales de notificación, mantenimientos, páginas de estado y anuncios, en un archivo JSON. No se incluyen el historial de comprobaciones, los incidentes, los usuarios ni los ajustes.',
			plain_label: 'Secretos en texto plano',
			secrets: {
				encrypted:
					'Las contraseñas, tokens y cadenas de conexión siguen cifrados con la clave maestra: el archivo solo se puede restaurar en una instancia con la misma ENCRYPTION_MASTER_KEY. Lo mismo ocurre con las cabeceras y credenciales (contraseña, token) de los monitores HTTP, y con las cabeceras de los webhooks. Las URLs y los cuerpos de los webhooks, los cuerpos de petición HTTP y el usuario Basic quedan en texto plano.',
				plain:
					'Los secretos se escriben en claro: el archivo funciona en cualquier instancia, pero quien lo lea obtiene todas las contraseñas y tokens. Guárdelo como una contraseña.',
			},
			button: 'Descargar',
		},
		restore: {
			title: 'Restaurar una copia de seguridad',
			description:
				'Primero se analiza el archivo: no se escribe nada hasta que lo confirme. Los elementos válidos se restauran de una vez, los demás se omiten.',
			file: 'Archivo de copia de seguridad',
			file_hint: 'Archivo .json creado con «Descargar una copia de seguridad»',
			conflict: 'Si un elemento ya existe',
			conflict_description: 'Un elemento ya existe si tiene el mismo nombre (el mismo slug para una página de estado).',
			conflict_strategy: {
				skip: {
					title: 'Conservar el existente',
					description: 'Los elementos ya presentes no se modifican; los enlaces del archivo apuntan a ellos.',
				},
				rename: {
					title: 'Restaurar una copia renombrada',
					description: 'Se crea una copia con un nombre nuevo, por ejemplo «API (2)» o «status-2».',
				},
			},
			analyze: 'Analizar',
			confirm: 'Restaurar {{count}} elemento(s)',
			restoring: 'Restaurando…',
			invalid_json: 'Este archivo no es un JSON válido',
			nothing: 'El archivo no contiene nada que restaurar',
			done: '{{count}} elemento(s) restaurado(s)',
			summary: {
				preview: '{{create}} por crear · {{skip}} omitido(s) · {{error}} con errores',
				done: '{{create}} creado(s) · {{skip}} omitido(s) · {{error}} con errores',
			},
			renamed_from: 'Renombrado desde «{{name}}»',
		},
		column: {
			kind: 'Tipo',
			name: 'Nombre',
			result: 'Resultado',
		},
		kind: {
			TAG: 'Etiqueta',
			NOTIFICATION: 'Canal de notificación',
			PROBE: 'Monitor',
			MAINTENANCE: 'Mantenimiento',
			STATUS_PAGE: 'Página de estado',
			ANNOUNCEMENT: 'Anuncio',
		},
		outcome: {
			preview: {
				CREATE: 'Por crear',
				RENAME: 'Por renombrar',
				SKIP: 'Omitido',
				ERROR: 'Error',
			},
			done: {
				CREATE: 'Creado',
				RENAME: 'Renombrado',
				SKIP: 'Omitido',
				ERROR: 'No restaurado',
			},
		},
		issue: {
			MISSING_KEY: 'Falta el nombre',
			SECRET_UNREADABLE:
				'Un secreto se cifró con otra clave maestra: vuelva a hacer la copia de seguridad con los secretos en texto plano',
			INVALID: '{{detail}}',
			ALREADY_EXISTS: 'Ya existe: se conserva el existente',
			DUPLICATE_IN_FILE: 'Mismo nombre antes en el archivo: solo se restaura el primero',
			UNKNOWN_REFERENCE: 'Enlace ignorado: {{target}} {{detail}} no está en el archivo o no se restauró',
			PUSH_URL_REGENERATED: 'Se genera una nueva URL de push: actualice las tareas que la llaman',
		},
	},
	retention: {
		tab: 'Retención de datos',
		title: 'Retención del historial de monitores',
		description:
			'Durante cuánto tiempo se conservan los resultados de las comprobaciones. Los más antiguos se eliminan cada noche a las 03:30. Cada monitor puede sustituir este valor.',
		label: {
			default: 'Conservar el historial',
			probe: 'Conservar el historial',
			custom_days: 'Número de días',
		},
		option: {
			inherit: 'Por defecto ({{value}})',
			forever: 'Sin límite',
			days: '{{count}} días',
			custom: 'Personalizado…',
		},
		description_probe:
			'Los resultados detallados más antiguos se eliminan cada noche. El historial de disponibilidad se conserva en resúmenes por hora.',
		description_default:
			'Se aplica a todos los monitores sin retención propia. Solo se eliminan los resultados detallados: la disponibilidad conserva todo su historial. Mínimo 7 días.',
		validation: 'La retención debe estar entre 7 y 3650 días',
		alerts: {
			updated: 'Retención actualizada',
		},
		confirm: {
			title: '¿Acortar el historial?',
			description:
				'{{count}} resultado(s) con más de {{days}} días se eliminarán definitivamente en la próxima purga nocturna.',
			oldest: 'Resultado más antiguo conservado hoy: {{date}}',
			confirm: 'Acortar',
		},
	},
	users: {
		table: {
			user: 'Nombre',
			email: 'Correo',
			role: 'Rol',
			actions: 'Acciones',
		},
		tab: 'Usuarios',
		title: {
			reset_password: '¿Restablecer esta contraseña?',
			reset_password_done: 'Contraseña temporal',
			index: 'Usuarios',
			create: 'Añadir usuario',
			remove: '¿Quitar a este usuario?',
		},
		description: {
			reset_password:
				'{{name}} se desconectará en todas partes y tendrá que elegir una nueva contraseña al iniciar sesión.',
			reset_password_done:
				'Entregue esta contraseña a {{name}}. Solo se muestra una vez; se le pedirá una nueva al iniciar sesión.',
			index:
				'Todas las personas que pueden iniciar sesión. Los admins lo cambian todo; los usuarios de solo lectura siguen la supervisión sin modificarla.',
			create: 'Elige la contraseña inicial y envíasela tú mismo. Podrá cambiarla desde su perfil.',
			remove: '{{name}} cerrará sesión en todas partes y ya no podrá iniciar sesión.',
		},
		actions: {
			reset_password: 'Restablecer contraseña',
			resetting: 'Restableciendo…',
			create: 'Añadir usuario',
		},
		form: {
			password: 'Contraseña inicial',
			password_description: 'Al menos 8 caracteres.',
			role: 'Rol',
		},
		role: {
			ADMIN: 'Admin',
			VIEWER: 'Solo lectura',
		},
		role_description: {
			ADMIN: 'Acceso completo, incluida la gestión de usuarios.',
			VIEWER: 'Ve monitores, incidentes y páginas de estado; solo cambia su propio perfil.',
		},
		you: 'Tú',
		reset_pending: 'Restablecimiento pendiente',
		reset_pending_hint: 'Aún no ha elegido una nueva contraseña',
		alerts: {
			created: '{{name}} añadido',
			removed: 'Usuario quitado',
		},
		errors: {
			own_password: 'Cambie su propia contraseña desde su perfil.',
			last_admin: 'La instancia necesita al menos un admin.',
			own_account: 'No puedes quitarte a ti mismo.',
			email_already_used: 'Ya hay una cuenta con esta dirección de correo.',
			read_only: 'Tu cuenta es de solo lectura: pide este cambio a un admin.',
		},
		read_only: {
			title: 'Acceso de solo lectura',
			description: 'Lo ves todo; para cualquier cambio, pídeselo a un admin.',
		},
	},
	password_confirmation: {
		title: 'Confirme su contraseña',
		description:
			'Esta es una acción sensible: introduzca su contraseña para continuar. No se le volverá a pedir durante 15 minutos en este dispositivo.',
		confirm: 'Confirmar',
		confirming: 'Comprobando…',
		required: 'Confirme su contraseña para continuar.',
	},
	two_factor: {
		tab: 'Autenticación 2FA',
		title: 'Autenticación en dos pasos',
		description:
			'Pide un código de una app de autenticación (Bitwarden, Aegis, 1Password, Google Authenticator…) en cada inicio de sesión.',
		status: {
			on: 'Activada',
			off: 'Desactivada',
			enabled_since: 'Activada desde el {{date}}.',
			codes_remaining_one: 'Queda {{count}} código de recuperación.',
			codes_remaining_other: 'Quedan {{count}} códigos de recuperación.',
		},
		setup: {
			intro: 'Incluso con tu contraseña, nadie podrá iniciar sesión sin el código de 6 dígitos generado por tu app.',
			start: 'Activar',
			starting: 'Preparando…',
			qr_alt: 'Código QR para añadir la cuenta a una app de autenticación',
			scan: 'Escanea este código QR con tu app de autenticación.',
			bitwarden_hint:
				'Con Bitwarden: edita el elemento de inicio de sesión de este sitio y escanea el código QR o pega la clave de abajo en el campo «Clave de autenticación (TOTP)». Bitwarden rellenará después el código al iniciar sesión.',
			manual_key: 'Clave para introducirla a mano',
			code_label: 'Código de la app',
			code_hint: 'Introduce el código de 6 dígitos que muestra la app para confirmar.',
			confirm: 'Confirmar y activar',
			confirming: 'Comprobando…',
		},
		recovery: {
			title: 'Tus códigos de recuperación',
			description:
				'Cada código sirve una sola vez, si pierdes el acceso a tu app. Guárdalos en un lugar seguro: no se volverán a mostrar.',
			copy_all: 'Copiar todo',
			done: 'He guardado mis códigos',
			file_header: 'Códigos de recuperación de Uptime Kotlin ({{host}}). Cada código sirve una sola vez.',
			regenerate: 'Nuevos códigos de recuperación',
			regenerate_title: 'Nuevos códigos de recuperación',
			regenerate_description:
				'Los códigos actuales dejarán de funcionar. Introduce un código de tu app para continuar.',
			regenerating: 'Generando…',
		},
		disable: {
			button: 'Desactivar',
			title: 'Desactivar la autenticación en dos pasos',
			description: 'Tu contraseña volverá a bastar para iniciar sesión.',
			code_label: 'Código de la app o código de recuperación',
			confirm: 'Desactivar',
			disabling: 'Desactivando…',
		},
		login: {
			title: 'Autenticación en dos pasos',
			description: 'Introduce el código de 6 dígitos de tu app de autenticación.',
			recovery_description: 'Introduce uno de tus códigos de recuperación. Después dejará de funcionar.',
			code_label: 'Código',
			code_hint: 'Bitwarden puede rellenarlo por ti.',
			recovery_label: 'Código de recuperación',
			use_recovery: 'Usar un código de recuperación',
			use_app: 'Usar el código de la app',
			verify: 'Verificar',
			verifying: 'Verificando…',
			back: 'Volver al inicio de sesión',
		},
		alerts: {
			disabled: 'Autenticación en dos pasos desactivada.',
		},
		errors: {
			challenge_invalid: 'Este inicio de sesión ha caducado. Vuelve a introducir tu contraseña.',
			invalid_code: 'Código no válido. Si acabas de usarlo, espera al siguiente.',
			code_already_used: 'Este código ya se ha usado. Espera al siguiente en tu aplicación.',
			too_many_attempts: 'Demasiados códigos no válidos. Espera 15 minutos y vuelve a iniciar sesión.',
			already_enabled: 'La autenticación en dos pasos ya está activada.',
			setup_required: 'Vuelve a empezar la activación.',
			not_enabled: 'La autenticación en dos pasos no está activada.',
			own: 'Desactiva tu propia autenticación en dos pasos desde tu perfil.',
			invalid_current_password: 'La contraseña actual es incorrecta.',
		},
		admin: {
			badge: '2FA',
			badge_hint: 'Autenticación en dos pasos activada',
			disable: 'Desactivar la autenticación en dos pasos',
			disable_confirm: 'Desactivar',
			disable_title: '¿Desactivar la autenticación en dos pasos?',
			disable_description:
				'{{name}} iniciará sesión solo con su contraseña y podrá volver a activarla desde su perfil. Úsalo cuando se hayan perdido la app y los códigos de recuperación.',
			disabled: 'Autenticación en dos pasos desactivada.',
		},
	},
};

export default es;
