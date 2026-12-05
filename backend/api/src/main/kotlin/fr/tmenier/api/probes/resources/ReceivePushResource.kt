package fr.tmenier.api.probes.resources

import fr.tmenier.api.probes.actions.ReceivePushAction
import fr.tmenier.databases.probes.model.PushReceiveOutcome
import fr.tmenier.databases.probes.model.PushSignal
import jakarta.annotation.security.PermitAll
import jakarta.ws.rs.GET
import jakarta.ws.rs.POST
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

@Path("/api/push/{token}")
@Produces(MediaType.APPLICATION_JSON)
class ReceivePushResource(
    private val receivePushAction: ReceivePushAction,
) {
    @GET
    @PermitAll
    fun receiveGet(
        @PathParam("token") token: String,
        @QueryParam("status") status: String?,
        @QueryParam("msg") message: String?,
    ): Response = receive(token, status, message)

    @POST
    @PermitAll
    fun receivePost(
        @PathParam("token") token: String,
        @QueryParam("status") status: String?,
        @QueryParam("msg") message: String?,
    ): Response = receive(token, status, message)

    private fun receive(
        token: String,
        status: String?,
        message: String?,
    ): Response {
        val signal =
            PushSignal.parse(status)
                ?: return Response
                    .status(Response.Status.BAD_REQUEST)
                    .entity(mapOf("ok" to false, "error" to "status must be up or down"))
                    .build()

        return when (receivePushAction.execute(token, signal, message)) {
            PushReceiveOutcome.ACCEPTED ->
                Response.ok(mapOf("ok" to true)).build()

            PushReceiveOutcome.PAUSED ->
                Response.ok(mapOf("ok" to true, "ignored" to "monitor paused")).build()

            PushReceiveOutcome.NOT_FOUND ->
                Response
                    .status(Response.Status.NOT_FOUND)
                    .entity(mapOf("ok" to false, "error" to "unknown push token"))
                    .build()
        }
    }
}
