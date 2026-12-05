package fr.tmenier.api.statuspages.resources

import fr.tmenier.api.statuspages.domains.CustomDomainRegistry
import fr.tmenier.api.statuspages.domains.RequestHost
import jakarta.annotation.security.PermitAll
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.QueryParam
import jakarta.ws.rs.core.Response

@Path("/api/status-domains/allowed")
class AllowedStatusDomainResource(
    private val registry: CustomDomainRegistry,
) {
    @GET
    @PermitAll
    fun allowed(
        @QueryParam("domain") domain: String?,
    ): Response =
        if (registry.isCustomDomain(RequestHost.normalize(domain))) {
            Response.ok().build()
        } else {
            Response.status(Response.Status.NOT_FOUND).build()
        }
}
