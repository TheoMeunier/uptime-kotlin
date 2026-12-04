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

private fun Throwable.typeName(): String = javaClass.simpleName.ifBlank { javaClass.name }
