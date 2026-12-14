package fr.tmenier.api.auth.security

import jakarta.interceptor.InterceptorBinding

@InterceptorBinding
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class RequiresRecentPassword
