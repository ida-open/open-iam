package io.github.pt9912.openiam.blf.model

import java.time.Instant
import java.time.LocalDate
import java.util.UUID

internal fun auditFields(vararg fields: Pair<String, Any?>): Map<String, Any> = buildMap {
    fields.forEach { (key, value) -> if (value != null) put(key, value) }
}

internal fun auditTime(at: Instant, forStorage: Boolean): String =
    if (forStorage) at.toString() else AuditJson.timestamp(at)

internal fun <T> auditOptionalList(values: List<T>?, forStorage: Boolean): List<T>? =
    if (forStorage) values else values?.takeIf { it.isNotEmpty() }

internal class AuditFieldReader(value: Any?) {
    private val fields = auditObject(value).toMutableMap()

    fun <T> read(name: String, decode: (Any) -> T): T =
        requireNotNull(optional(name, decode)) { "Pflichtfeld im Audit-JSON fehlt" }

    fun <T> optional(name: String, decode: (Any) -> T): T? =
        if (fields.containsKey(name)) decode(requireNotNull(fields.remove(name))) else null

    fun text(name: String): String = read(name) { it as String }
    fun optionalText(name: String): String? = optional(name) { it as String }
    fun number(name: String): Long = read(name) { it as Long }
    fun optionalNumber(name: String): Long? = optional(name) { it as Long }
    fun flag(name: String): Boolean = read(name) { it as Boolean }
    fun optionalFlag(name: String): Boolean? = optional(name) { it as Boolean }
    fun time(name: String): Instant = Instant.parse(text(name))
    fun optionalTime(name: String): Instant? = optionalText(name)?.let(Instant::parse)
    fun optionalDate(name: String): LocalDate? = optionalText(name)?.let(LocalDate::parse)
    fun uuid(name: String): UUID = read(name, ::auditUuid)
    fun optionalUuid(name: String): UUID? = optional(name, ::auditUuid)
    inline fun <reified E : Enum<E>> code(name: String): E = enumValueOf(text(name))
    inline fun <reified E : Enum<E>> optionalCode(name: String): E? = optionalText(name)?.let { enumValueOf<E>(it) }

    fun texts(name: String): List<String> = list(name) { it as String }
    fun optionalTexts(name: String): List<String>? = optionalList(name) { it as String }
    fun <T> list(name: String, decode: (Any) -> T): List<T> = read(name) { auditList(it, decode) }
    fun <T> optionalList(name: String, decode: (Any) -> T): List<T>? = optional(name) { auditList(it, decode) }

    fun complete() { require(fields.isEmpty()) { "Unbekannter Schlüssel im Audit-JSON" } }
}

internal fun <T> readAuditFields(value: Any?, decode: AuditFieldReader.() -> T): T {
    val fields = AuditFieldReader(value)
    return fields.decode().also { fields.complete() }
}

internal fun auditObject(value: Any?): Map<String, Any?> {
    require(value is Map<*, *>) { "JSON-Objekt erwartet" }
    return value.entries.associate { (key, item) -> (key as String) to item }
}

private fun auditUuid(value: Any): UUID {
    val text = value as String
    val parsed = UUID.fromString(text)
    require(parsed.toString() == text) { "Audit-UUID hat keine kanonische Form" }
    return parsed
}

private fun <T> auditList(value: Any, decode: (Any) -> T): List<T> {
    require(value is List<*>) { "JSON-Liste erwartet" }
    return value.map { decode(requireNotNull(it)) }
}
