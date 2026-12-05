package fr.tmenier.platform.http

import jakarta.enterprise.context.ApplicationScoped
import java.net.http.HttpClient
import java.time.Duration

fun interface HttpClientFactory {
    fun create(
        followRedirects: Boolean,
        ignoreCertificateErrors: Boolean,
        connectTimeout: Duration,
    ): HttpClient
}

@ApplicationScoped
class DefaultHttpClientFactory : HttpClientFactory {
    override fun create(
        followRedirects: Boolean,
        ignoreCertificateErrors: Boolean,
        connectTimeout: Duration,
    ): HttpClient {
        val builder =
            HttpClient
                .newBuilder()
                .connectTimeout(connectTimeout)
                .followRedirects(if (followRedirects) HttpClient.Redirect.NORMAL else HttpClient.Redirect.NEVER)
        if (ignoreCertificateErrors) {
            builder.sslContext(InsecureTls.sslContext())
        }
        return builder.build()
    }
}
