package tmenier.fr.schedulers.templates

import fr.tmenier.platform.logging.describe
import jakarta.enterprise.context.ApplicationScoped
import tmenier.fr.common.dtos.ProbeContent
import tmenier.fr.common.dtos.ProbeResult
import tmenier.fr.common.enums.monitors.ProbeMonitorLogStatus
import tmenier.fr.common.enums.monitors.ProbeProtocol
import tmenier.fr.databases.dtos.ProbeDTO
import tmenier.fr.schedulers.services.DockerServiceInspector
import tmenier.fr.schedulers.services.DockerServiceState

@ApplicationScoped
class ProbeProtocolDockerService(
    private val inspector: DockerServiceInspector,
) : ProbeProtocolAbstract<ProbeContent.DockerService>() {
    override fun execute(
        probe: ProbeDTO,
        content: ProbeContent.DockerService,
        isLastAttempt: Boolean,
    ): ProbeResult {
        val start = now()

        return try {
            val state = inspector.inspect(content, timeoutOf(probe))
            val responseTime = getResponseTime(start)
            val evaluation = evaluate(state, content.minAvailablePercent)
            ProbeResult(
                status =
                    when (evaluation.health) {
                        Health.UP -> ProbeMonitorLogStatus.SUCCESS
                        Health.DEGRADED -> ProbeMonitorLogStatus.DEGRADED
                        Health.DOWN -> failureStatus(isLastAttempt, probe)
                    },
                responseTime = responseTime,
                message = evaluation.message,
                runAt = start,
            )
        } catch (error: Exception) {
            ProbeResult(
                status = failureStatus(isLastAttempt, probe),
                responseTime = getResponseTime(start),
                message = "Docker service check failed: ${error.describe()}",
                runAt = start,
            )
        }
    }

    override val protocol = ProbeProtocol.DOCKER_SERVICE

    internal enum class Health { UP, DEGRADED, DOWN }

    internal data class Evaluation(
        val health: Health,
        val message: String,
    ) {
        val available: Boolean get() = health != Health.DOWN
    }

    internal fun evaluate(
        state: DockerServiceState,
        minAvailablePercent: Int,
    ): Evaluation {
        val unit = if (state.global) "tasks" else "replicas"
        val ratio = "${state.running}/${state.desired} $unit running"
        val details = details(state)

        if (state.desired == 0) {
            return Evaluation(Health.DOWN, "Service ${state.name} is down: scaled to 0 $unit$details")
        }

        val percent = minAvailablePercent.coerceIn(1, 100)
        val required = requiredReplicas(state.desired, percent)
        return when {
            state.running >= state.desired -> {
                Evaluation(Health.UP, "Service ${state.name} is up: $ratio")
            }

            state.running == 0 -> {
                Evaluation(Health.DOWN, "Service ${state.name} is down: $ratio$details")
            }

            state.running >= required -> {
                Evaluation(Health.DEGRADED, "Service ${state.name} is degraded: $ratio (threshold $percent%, $required required)$details")
            }

            else -> {
                Evaluation(Health.DOWN, "Service ${state.name} is down: $ratio, below the $percent% threshold ($required required)$details")
            }
        }
    }

    private fun details(state: DockerServiceState): String {
        val parts =
            listOfNotNull(
                state.pendingStates
                    .takeIf { it.isNotEmpty() }
                    ?.entries
                    ?.joinToString(", ") { (taskState, count) -> "$count $taskState" },
                state.updateState?.let { "update $it" },
                state.lastTaskError?.let { "last task error: $it" },
            )
        return if (parts.isEmpty()) "" else " - ${parts.joinToString("; ")}"
    }

    private fun failureStatus(
        isLastAttempt: Boolean,
        probe: ProbeDTO,
    ): ProbeMonitorLogStatus =
        if (isLastAttempt || probe.status == ProbeMonitorLogStatus.FAILURE) {
            ProbeMonitorLogStatus.FAILURE
        } else {
            ProbeMonitorLogStatus.WARNING
        }

    internal companion object {
        fun requiredReplicas(
            desired: Int,
            percent: Int,
        ): Int = maxOf(1, (desired * percent + 99) / 100)
    }
}
