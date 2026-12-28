package fr.tmenier.api.auth

import io.vertx.core.http.HttpServerRequest
import io.vertx.core.net.SocketAddress
import java.lang.reflect.Proxy

fun fakeServerRequest(remoteIp: String): HttpServerRequest =
    Proxy.newProxyInstance(HttpServerRequest::class.java.classLoader, arrayOf(HttpServerRequest::class.java)) { _, method, _ ->
        if (method.name == "remoteAddress") SocketAddress.inetSocketAddress(54321, remoteIp) else null
    } as HttpServerRequest
