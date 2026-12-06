<div align="center">
<a href="https://uptime-kotlin.com">
<img src="docs/images/logo-ui.png" alt="Uptime Kotlin logo" width="150" height="150">
</a>

<h1 align="center">Uptime Kotlin</h1>

<p align="center">
  Self-hosted uptime monitoring and public status pages, built for teams.<br>
  An open-source alternative to Uptime Kuma and UptimeRobot. One Docker image, <b>~50 MB of RAM</b>, amd64 and ARM64.
</p>

<p align="center">
  <a href="https://github.com/TheoMeunier/uptime-kotlin/releases">
    <img src="https://img.shields.io/github/v/release/TheoMeunier/uptime-kotlin" alt="Release">
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/github/license/TheoMeunier/uptime-kotlin" alt="License">
  </a>
  <a href="https://www.bestpractices.dev/projects/16619">
    <img src="https://www.bestpractices.dev/projects/16619/badge" alt="OpenSSF Best Practices">
  </a>
  <a href="https://github.com/TheoMeunier/uptime-kotlin/actions/workflows/back-ci.yml">
    <img src="https://img.shields.io/github/actions/workflow/status/TheoMeunier/uptime-kotlin/back-ci.yml?branch=main&label=backend" alt="Backend CI">
  </a>
  <a href="https://github.com/TheoMeunier/uptime-kotlin/actions/workflows/app-ci.yml">
    <img src="https://img.shields.io/github/actions/workflow/status/TheoMeunier/uptime-kotlin/app-ci.yml?branch=main&label=frontend" alt="Frontend CI">
  </a>
  <a href="https://github.com/TheoMeunier/uptime-kotlin/stargazers">
    <img src="https://img.shields.io/github/stars/TheoMeunier/uptime-kotlin?style=flat" alt="Stars">
  </a>
</p>

<p align="center">
  <a href="https://uptime-kotlin.com"><b>Website</b></a>
  ·
  <a href="https://uptime-kotlin.com/docs">Documentation</a>
  ·
  <a href="https://demo.uptime-kotlin.com"><b>Live demo</b></a>
  ·
  <a href="https://demo.uptime-kotlin.com/status/demo">Demo status page</a>
  ·
  <a href="#quick-start">Quick start</a>
  ·
  <a href="https://github.com/TheoMeunier/uptime-kotlin/issues/new?labels=bug&template=bug-report---.md">Report Bug</a>
  ·
  <a href="https://github.com/TheoMeunier/uptime-kotlin/issues/new?labels=enhancement&template=feature-request---.md">Request Feature</a>
</p>

<a href="https://demo.uptime-kotlin.com">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/images/demo-dark.gif">
    <img src="docs/images/demo.gif" alt="Uptime Kotlin demo: dashboard, creating a monitor with its notifications, monitor details, incidents, announcements and a public status page" width="900">
  </picture>
</a>
</div>

## Try it

The **[live demo](https://demo.uptime-kotlin.com)** is read-only: the login form is filled in for you, you can open
every
page and form, and nothing is saved. It monitors well-known public services, with a few failures on purpose (a 404, a
flaky API, an expired certificate) so you can see incidents and alerts.

Prefer the public side? Open the **[demo status page](https://demo.uptime-kotlin.com/status/demo)**.

## Features

### Monitoring

- **HTTP and HTTPS**, with multi-step checks, assertions on the body, a JSON value or a header, and **TLS certificate
  expiry** tracking
- **Network**: WebSocket, TCP, DNS, ping (ICMP), SMTP
- **Databases**: PostgreSQL, MySQL/MariaDB, Microsoft SQL Server, Oracle Database, Redis, MongoDB
- **Messaging and containers**: Kafka, RabbitMQ, Docker containers
- **Coming in the next release**: MQTT, SNMP (v1, v2c, v3), SFTP and Docker Swarm services
- **Cron jobs** through heartbeat (push) URLs
- **Real-time dashboard** with response times, uptime history and log export

### Alerts and incidents

- **Notifications**: Email, Slack, Discord, Teams, Telegram, Matrix, ntfy, Gotify, PagerDuty, Webhook and native browser
  notifications (Web Push), with optional reminders while a monitor stays down
- **Incidents** opened and closed automatically, with acknowledgement, notes, the downtime duration and a CSV export for
  monthly reports
- **Maintenance windows**, one-off or recurring, that mute alerts

### Status pages

- **Public status pages**, several per instance, in grid or list layout, with custom domains

### Teams and security

- **Users and roles**: Admin and Read-only, so support or a client can follow without changing anything
- **Secrets encrypted at rest** with your own key, rotated with a restart
- **Two-factor authentication** (TOTP, works with Bitwarden and authenticator apps) and JWT authentication
- **Backup and restore** of the configuration from the interface

### Operations

- **Lightweight**: a GraalVM native image that runs in **~50 MB of RAM**, on amd64 and ARM64 (Raspberry Pi included)
- **Cluster mode**: add workers to spread the checks, with no extra service (the job queue lives in PostgreSQL)
- **Prometheus metrics** and a ready-made Grafana dashboard to watch the monitor itself
- Interface in **English, French, German and Spanish**

<table>
  <tr>
    <td><img src="docs/images/status-page.webp" alt="Public status page of Uptime Kotlin" width="440"></td>
    <td><img src="docs/images/monitor-page.webp" alt="Monitor details with response times and uptime history" width="440"></td>
  </tr>
  <tr>
    <td align="center">Public status page</td>
    <td align="center">Monitor details</td>
  </tr>
</table>

## Uptime Kotlin vs Uptime Kuma

[Uptime Kuma](https://github.com/louislam/uptime-kuma) is the most popular self-hosted uptime monitor, and a great
project. Uptime Kotlin is built for monitoring shared by a team and run next to the rest of your infrastructure:

- several users, with **Admin and Read-only roles**;
- **workers** to spread the checks over several machines or networks;
- **incidents** with acknowledgement, recovery figures and CSV export;
- **secrets encrypted at rest** and everything stored in **PostgreSQL**.

Uptime Kuma still has more monitor types and notification channels, and runs as a single container with SQLite. Read
the **[full comparison](https://uptime-kotlin.com/docs/uptime-kotlin-vs-uptime-kuma)**, checked against the source code
of both projects.

## Quick start

One image runs the web interface, the API and the checks. You only need it and PostgreSQL.

1. Create a `compose.yaml` file:

```yml
services:
  uptime-kotlin:
    image: ghcr.io/theomeunier/uptime-kotlin:latest
    container_name: uptime_kotlin
    restart: unless-stopped
    mem_limit: 512m
    ports:
      - "8080:8080"
    environment:
      TZ: Europe/Paris
      QUARKUS_DATASOURCE_USERNAME: uptime-kotlin
      QUARKUS_DATASOURCE_PASSWORD: change-me
      QUARKUS_DATASOURCE_JDBC_URL: jdbc:postgresql://postgres:5432/uptime-kotlin
      ENCRYPTION_MASTER_KEY: GENERATE_WITH_openssl_rand
      MP_JWT_VERIFY_ISSUER: https://issuer.uptime-kotlin.com
    depends_on:
      - postgres

  postgres:
    image: postgres:17.4-alpine
    container_name: uptime_kotlin_database
    restart: unless-stopped
    environment:
      POSTGRES_DB: uptime-kotlin
      POSTGRES_USER: uptime-kotlin
      POSTGRES_PASSWORD: change-me
      PGDATA: /var/lib/postgresql/data/pgdata
    volumes:
      - ./storage-db:/var/lib/postgresql/data
```

2. Replace `ENCRYPTION_MASTER_KEY` with the output of `openssl rand -base64 32` (the application refuses to start until
   you do), and both `change-me` passwords.
3. Run `docker compose up -d`.
4. Open `http://localhost:8080` and create your account.

> [!TIP]
> Keep the memory limit: the native heap is sized from the memory the container sees, ~50 MB with a limit, several
> hundred MB without.
>
> Behind a reverse proxy, forward every path to port `8080` and allow a 300 s read timeout for exports. Keep the
> `Host` header, or list the proxy in `QUARKUS_HTTP_PROXY_TRUSTED_PROXIES` (see [Configuration](#configuration)).

Already using [Coolify](https://uptime-kotlin.com/docs/coolify) or [Dokploy](https://uptime-kotlin.com/docs/dokploy)?
Follow their guides. The full [installation guide](https://uptime-kotlin.com/docs/installation) covers every option.

### Rather not run a server?

[Uptime Kotlin Cloud](https://uptime-kotlin.com/cloud) hosts the same open-source code for you in Switzerland.
Self-hosting
stays free, with every feature.

## Configuration

| Variable                                                                                        | Default                    | Description                                                                                                                                                                                                                                                                                                                                                                              |
|-------------------------------------------------------------------------------------------------|----------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `ENCRYPTION_MASTER_KEY`                                                                         | (required)                 | At least 32 bytes. Encrypts the stored secrets and the JWT signing key. To change it, see [Rotate the master key](#rotate-the-master-key).                                                                                                                                                                                                                                               |
| `QUARKUS_DATASOURCE_USERNAME`<br>`QUARKUS_DATASOURCE_PASSWORD`<br>`QUARKUS_DATASOURCE_JDBC_URL` |                            | PostgreSQL access.                                                                                                                                                                                                                                                                                                                                                                       |
| `MP_JWT_VERIFY_ISSUER`                                                                          |                            | Issuer of the JWT tokens.                                                                                                                                                                                                                                                                                                                                                                |
| `SCHEDULER_STRATEGY`                                                                            | `database`                 | `none` when workers run the checks (see [Cluster mode](#cluster-mode)).                                                                                                                                                                                                                                                                                                                  |
| `SCHEDULER_WORKER_CONCURRENCY`                                                                  | `16`                       | Checks run in parallel.                                                                                                                                                                                                                                                                                                                                                                  |
| `QUARKUS_HTTP_PROXY_PROXY_ADDRESS_FORWARDING`<br>`QUARKUS_HTTP_PROXY_TRUSTED_PROXIES`           | `false`<br>`127.0.0.1,::1` | Only behind a proxy that changes the `Host` header: `true` reads `X-Forwarded-Host` and `X-Forwarded-For`, but only from the listed proxy addresses (IPs or CIDR). They choose the custom domain of a status page, so never list addresses that clients can use.                                                                                                                         |
| `MAINTENANCE_HORIZON_DAYS`<br>`MAINTENANCE_MAX_DURATION_HOURS`                                  | `90`, `24`                 | Maintenance windows. Same values on the application and the workers.                                                                                                                                                                                                                                                                                                                     |
| `NOTIFICATIONS_DISPLAY_TIMEZONE`                                                                | `UTC`                      | Zone of the dates in Slack, Teams, Telegram, Matrix, ntfy, Gotify, Web Push and e-mail notifications (IANA name, e.g. `Europe/Paris`). Same value on the application and the workers. Webhook payloads stay in UTC (ISO-8601).                                                                                                                                                           |
| `NOTIFICATIONS_DATE_FORMAT`                                                                     | see right                  | Format of those dates, as a [Java `DateTimeFormatter` pattern](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/format/DateTimeFormatter.html#patterns) (English words). Default `dd/MM/yyyy HH:mm:ss VV`. Examples in [Dates in the messages](https://uptime-kotlin.com/docs/notifications#dates-in-the-messages). Same value on the application and the workers. |
| `NOTIFICATIONS_WEB_PUSH_SUBJECT`                                                                | repo URL                   | Contact given to the browser push services with each Web Push notification (`mailto:you@example.com` or an `https://` URL). Same value on the application and the workers. Browser notifications need the interface served over HTTPS (or `localhost`).                                                                                                                                  |
| `NOTIFICATIONS_PAGERDUTY_EVENTS_URL`                                                            | PagerDuty                  | PagerDuty Events API v2 endpoint (`https://events.pagerduty.com/v2/enqueue`). Accounts in the EU service region use `https://events.eu.pagerduty.com/v2/enqueue`. Same value on the application and the workers.                                                                                                                                                                         |
| `RESET_ADMIN_PASSWORD`                                                                          |                            | E-mail of an admin locked out: on startup, its password is replaced by a temporary one printed in the logs, to change at the next sign-in. Its two-factor authentication is turned off too. Remove it once done.                                                                                                                                                                         |
| `TWO_FACTOR_ISSUER`                                                                             | see right                  | Name of the entry created in Bitwarden or the authenticator app when a user turns on two-factor authentication (`Uptime Kotlin`).                                                                                                                                                                                                                                                        |

<details>
<summary>Use your own JWT keys</summary>

Set both variables and mount the files: `MP_JWT_VERIFY_PUBLICKEY_LOCATION` (public key) and
`SMALLRYE_JWT_SIGN_KEY_LOCATION` (private key, PKCS#8).

</details>

### Cluster mode

Run the `uptime-kotlin` image with `SCHEDULER_STRATEGY: none` (it can be replicated behind a load balancer) and add
workers from the `ghcr.io/theomeunier/uptime-kotlin/worker` image. The workers share a job queue stored in PostgreSQL,
no extra service is needed, and checks left by a stopped worker are picked up by the others after 30 seconds.

The worker configuration is in the [cluster mode guide](https://uptime-kotlin.com/docs/cluster-mode).

### Rotate the master key

Put the new key in `ENCRYPTION_MASTER_KEY` and the old one in `ENCRYPTION_PREVIOUS_MASTER_KEYS` on the application and
every worker, then restart: every stored secret is re-encrypted on startup. A lost key cannot be recovered. Every step
is in the [master key guide](https://uptime-kotlin.com/docs/master-key-rotation).

## Images

| Image                                      | Role                                     |
|--------------------------------------------|------------------------------------------|
| `ghcr.io/theomeunier/uptime-kotlin`        | Web interface, API and monitoring checks |
| `ghcr.io/theomeunier/uptime-kotlin/worker` | Monitoring checks only (cluster mode)    |

Both run on `linux/amd64` and `linux/arm64` (64-bit OS only).

### Build the images yourself

Native compilation needs about 8 GB of RAM for Docker.

```bash
docker build -f docker/all-in-one/Dockerfile.native -t uptime-kotlin:local .
docker build -f docker/worker/Dockerfile.native -t uptime-kotlin-worker:local .
```

## Built With

[Kotlin](https://kotlinlang.org/) · [Quarkus](https://quarkus.io/) (GraalVM native image) ·
[React](https://react.dev/) · [PostgreSQL](https://www.postgresql.org/) · [Docker](https://www.docker.com/)

## Contributing

Contributions are welcome! Read [CONTRIBUTING.md](CONTRIBUTING.md), then:

1. Fork the project
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a pull request

Missing a monitor type or a notification
channel? [Request it](https://github.com/TheoMeunier/uptime-kotlin/issues/new?labels=enhancement&template=feature-request---.md):
it helps decide what comes next. If you like the project, a ⭐ helps a lot!

## Security

To report a vulnerability, please **do not open a public issue**: see [SECURITY.md](SECURITY.md).

## License

Distributed under the MIT License. See [LICENSE](LICENSE) for more information.