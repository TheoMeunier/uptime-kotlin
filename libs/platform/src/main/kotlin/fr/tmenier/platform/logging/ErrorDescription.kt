package fr.tmenier.platform.logging

fun Throwable.describe(): String {
    message?.takeIf { it.isNotBlank() }?.let { return it }

    val type = typeName()
    val seen = mutableSetOf<Throwable>(this)
    var cause = cause
    while (cause != null && seen.add(cause)) {
        cause.message?.takeIf { it.isNotBlank() }?.let { return "$type ($it)" }
        cause = cause.cause
    }

    val rootType = this.cause?.typeName()?.takeIf { it != type }
    return if (rootType != null) "$type ($rootType)" else type
}

/**
 * Like [describe], followed by the deepest cause when the top message hides it, for example
 * "Failed to create new KafkaAdminClient (ConfigException: No resolvable bootstrap urls given in bootstrap.servers)".
 */
fun Throwable.describeWithRootCause(): String {
    val description = describe()
    val root = rootCause()
    if (root === this) return description

    val rootMessage = root.message?.takeIf { it.isNotBlank() }
    if (rootMessage != null && description.contains(rootMessage)) return description
    val rootText = if (rootMessage != null) "${root.typeName()}: $rootMessage" else root.typeName()
    return "$description ($rootText)"
}

private fun Throwable.rootCause(): Throwable {
    val seen = mutableSetOf<Throwable>(this)
    var current = this
    while (true) {
        val next = current.cause ?: return current
        if (!seen.add(next)) return current
        current = next
    }
}

private fun Throwable.typeName(): String = javaClass.simpleName.ifBlank { javaClass.name }
