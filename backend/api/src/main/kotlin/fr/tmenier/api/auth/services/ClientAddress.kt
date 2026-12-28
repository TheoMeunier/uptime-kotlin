package fr.tmenier.api.auth.services

import java.net.Inet6Address
import java.net.InetAddress

object ClientAddress {
    fun resolve(
        peer: String?,
        forwardedFor: String?,
        realIp: String?,
    ): String? {
        val peerAddress = peer?.let(::parse) ?: return null
        if (!isPrivate(peerAddress)) return peer

        val forwarded = candidates(forwardedFor).ifEmpty { candidates(realIp) }
        return forwarded.lastOrNull { !isPrivate(it.second) }?.first
            ?: forwarded.lastOrNull()?.first
            ?: peer
    }

    private fun candidates(header: String?): List<Pair<String, InetAddress>> =
        header
            .orEmpty()
            .split(',')
            .map { it.trim() }
            .mapNotNull { value -> parse(value)?.let { value to it } }

    private fun parse(value: String): InetAddress? = runCatching { InetAddress.ofLiteral(value) }.getOrNull()

    private fun isPrivate(address: InetAddress): Boolean =
        address.isLoopbackAddress || address.isSiteLocalAddress || address.isLinkLocalAddress || isUniqueLocal(address)

    private fun isUniqueLocal(address: InetAddress): Boolean =
        address is Inet6Address && (address.address[0].toInt() and UNIQUE_LOCAL_MASK) == UNIQUE_LOCAL_PREFIX

    private const val UNIQUE_LOCAL_MASK = 0xFE
    private const val UNIQUE_LOCAL_PREFIX = 0xFC
}
