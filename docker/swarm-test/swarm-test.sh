#!/usr/bin/env bash
set -euo pipefail

STACK=uptime-test
PROXY=uptime-test-socket-proxy
DIR="$(cd "$(dirname "$0")" && pwd)"

swarm_active() { [ "$(docker info --format '{{.Swarm.LocalNodeState}}')" = "active" ]; }

case "${1:-}" in
  up)
    if ! swarm_active; then
      echo "→ docker swarm init (nœud unique)"
      docker swarm init >/dev/null 2>&1 || docker swarm init --advertise-addr 127.0.0.1 >/dev/null
    fi
    if ! docker ps --format '{{.Names}}' | grep -qx "$PROXY"; then
      echo "→ proxy du socket Docker en lecture seule sur 127.0.0.1:2375"
      docker run -d --name "$PROXY" --restart unless-stopped \
        -p 127.0.0.1:2375:2375 \
        -v /var/run/docker.sock:/var/run/docker.sock:ro \
        -e SERVICES=1 -e TASKS=1 -e CONTAINERS=1 \
        tecnativa/docker-socket-proxy >/dev/null
    fi
    echo "→ docker stack deploy $STACK"
    docker stack deploy -c "$DIR/stack.yml" "$STACK" >/dev/null
    echo
    echo "Créer dans Uptime Kotlin des moniteurs « Docker Swarm service » avec l'hôte tcp://127.0.0.1:2375 :"
    echo "  ${STACK}_ok         → Up (2/2)"
    echo "  ${STACK}_partial    → Down à 100 %, Degraded avec un seuil de 30 % (1/3)"
    echo "  ${STACK}_unhealthy  → Down (healthcheck en échec)"
    echo "  ${STACK}_agent      → Up (service global, 1/1 tasks)"
    echo "  ${STACK}_ghost      → erreur « service not found »"
    echo
    echo "Laisser ~30 s aux tâches pour démarrer, puis : $0 status"
    ;;

  status)
    docker service ls --filter "label=com.docker.stack.namespace=$STACK"
    echo
    for s in ok partial unhealthy; do
      echo "== ${STACK}_$s"
      docker service ps "${STACK}_$s" --format '{{.Name}}\t{{.DesiredState}}\t{{.CurrentState}}\t{{.Error}}' | head -6
    done
    echo
    echo "Ce que lit la sonde (via le proxy) :"
    curl -s 'http://127.0.0.1:2375/services?status=true' |
      python3 -c 'import json, sys
for s in json.load(sys.stdin):
    st = s.get("ServiceStatus", {})
    print("  %s: %s/%s tasks running" % (s["Spec"]["Name"], st.get("RunningTasks"), st.get("DesiredTasks")))'
    ;;

  degrade)
    docker service update --detach=true --replicas-max-per-node 1 "${STACK}_ok" >/dev/null
    echo "${STACK}_ok limité à 1 réplica par nœud → 1/2"
    ;;

  recover)
    docker service update --detach=true --replicas-max-per-node 0 --replicas 2 "${STACK}_ok" >/dev/null
    echo "${STACK}_ok revient à 2/2"
    ;;

  stop)
    docker service scale --detach=true "${STACK}_ok=0" >/dev/null
    echo "${STACK}_ok à 0 réplica → Down (« scaled to 0 replicas »)"
    ;;

  down)
    docker stack rm "$STACK" >/dev/null 2>&1 || true
    docker rm -f "$PROXY" >/dev/null 2>&1 || true
    echo "Stack et proxy supprimés."
    read -r -p "Quitter aussi le Swarm (docker swarm leave --force) ? [o/N] " answer
    if [ "${answer:-N}" = "o" ] || [ "${answer:-N}" = "O" ]; then docker swarm leave --force; fi
    ;;

  *)
    echo "Usage: $0 {up|status|degrade|recover|stop|down}"
    exit 1
    ;;
esac
