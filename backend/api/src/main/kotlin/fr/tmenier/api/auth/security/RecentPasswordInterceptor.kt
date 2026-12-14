package fr.tmenier.api.auth.security

import fr.tmenier.api.auth.exceptions.PasswordConfirmationRequiredException
import fr.tmenier.api.auth.extensions.sessionId
import fr.tmenier.api.auth.extensions.userId
import fr.tmenier.api.auth.services.PasswordConfirmationService
import jakarta.annotation.Priority
import jakarta.inject.Inject
import jakarta.interceptor.AroundInvoke
import jakarta.interceptor.Interceptor
import jakarta.interceptor.InvocationContext
import org.eclipse.microprofile.jwt.JsonWebToken

@RequiresRecentPassword
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
class RecentPasswordInterceptor {
    @Inject
    lateinit var jwt: JsonWebToken

    @Inject
    lateinit var passwordConfirmationService: PasswordConfirmationService

    @AroundInvoke
    fun requireRecentPassword(context: InvocationContext): Any? {
        if (!passwordConfirmationService.isRecent(jwt.userId(), jwt.sessionId())) {
            throw PasswordConfirmationRequiredException()
        }

        return context.proceed()
    }
}
