enum ProbeProtocol {
	HTTP = 'HTTP',
	TCP = 'TCP',
	UDP = 'UDP',
	WEBSOCKET = 'WEBSOCKET UPGRADE',
	PING = 'PING',
	DNS = 'DNS',
	POSTGRESQL = 'POSTGRESQL',
	SQLSERVER = 'MICROSOFT SQL SERVER',
	MYSQL = 'MYSQL / MARIADB',
	REDIS = 'REDIS',
	MONGODB = 'MONGODB',
	ORACLE = 'ORACLE',
	SMTP = 'SMTP',
	KAFKA = 'KAFKA PRODUCER',
	RABBITMQ = 'RABBITMQ',
	MQTT = 'MQTT',
	SNMP = 'SNMP',
	SFTP = 'SFTP',
	DOCKER = 'DOCKER CONTAINER',
	DOCKER_SERVICE = 'DOCKER SERVICE',
	PUSH = 'PUSH',
}

export const PROTOCOL_LABELS: Record<ProbeProtocol, string> = {
	[ProbeProtocol.HTTP]: 'HTTP',
	[ProbeProtocol.TCP]: 'TCP',
	[ProbeProtocol.UDP]: 'UDP',
	[ProbeProtocol.WEBSOCKET]: 'WebSocket Upgrade',
	[ProbeProtocol.PING]: 'Ping',
	[ProbeProtocol.DNS]: 'DNS',
	[ProbeProtocol.POSTGRESQL]: 'PostgreSQL',
	[ProbeProtocol.SQLSERVER]: 'Microsoft SQL Server',
	[ProbeProtocol.MYSQL]: 'MySQL / MariaDB',
	[ProbeProtocol.REDIS]: 'Redis',
	[ProbeProtocol.MONGODB]: 'MongoDB',
	[ProbeProtocol.ORACLE]: 'Oracle Database',
	[ProbeProtocol.SMTP]: 'SMTP',
	[ProbeProtocol.KAFKA]: 'Kafka producer',
	[ProbeProtocol.RABBITMQ]: 'RabbitMQ',
	[ProbeProtocol.MQTT]: 'MQTT',
	[ProbeProtocol.SNMP]: 'SNMP',
	[ProbeProtocol.SFTP]: 'SFTP',
	[ProbeProtocol.DOCKER]: 'Docker container',
	[ProbeProtocol.DOCKER_SERVICE]: 'Docker Swarm service',
	[ProbeProtocol.PUSH]: 'Push (heartbeat)',
};

export const PROTOCOL_GROUPS: { labelKey: string; protocols: ProbeProtocol[] }[] = [
	{
		labelKey: 'monitors.protocol_group.network',
		protocols: [
			ProbeProtocol.HTTP,
			ProbeProtocol.WEBSOCKET,
			ProbeProtocol.TCP,
			ProbeProtocol.UDP,
			ProbeProtocol.PING,
			ProbeProtocol.DNS,
			ProbeProtocol.SNMP,
			ProbeProtocol.SFTP,
		],
	},
	{
		labelKey: 'monitors.protocol_group.database',
		protocols: [
			ProbeProtocol.POSTGRESQL,
			ProbeProtocol.MYSQL,
			ProbeProtocol.SQLSERVER,
			ProbeProtocol.ORACLE,
			ProbeProtocol.REDIS,
			ProbeProtocol.MONGODB,
		],
	},
	{
		labelKey: 'monitors.protocol_group.messaging',
		protocols: [ProbeProtocol.SMTP, ProbeProtocol.KAFKA, ProbeProtocol.RABBITMQ, ProbeProtocol.MQTT],
	},
	{
		labelKey: 'monitors.protocol_group.containers',
		protocols: [ProbeProtocol.DOCKER, ProbeProtocol.DOCKER_SERVICE],
	},
	{
		labelKey: 'monitors.protocol_group.jobs',
		protocols: [ProbeProtocol.PUSH],
	},
];

export default ProbeProtocol;
