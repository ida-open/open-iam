package io.github.pt9912.openiam.blf.api

import java.util.UUID

/**
 * Textform eines `CauseSet` in den Datensätzen der Speicher: ein JSON-Objekt mit den Schlüsseln `origins`, `actors`
 * und, wenn gesetzt, `unknown` (SPEC-402 Nr. 1). Schlüssel stehen aufsteigend, Mengen aufsteigend nach ihrer Textform,
 * ohne Leerraum; `read(write(x))` gleicht `x`. Ein Text, der kein gültiges `CauseSet` ergibt, ist `CAUSES_MISSING`:
 * auch einer mit fremdem Schlüssel, mit doppeltem Eintrag in `origins` oder `actors` und einer, der tiefer als
 * [MAX_DEPTH] schachtelt.
 */
object CauseSetCodec {
    /** Tiefste Schachtelung, die `write` bildet: Objekt, `actors`, Handelnder, `exemptAt`. */
    const val MAX_DEPTH = 4

    fun write(causes: CauseSet): String {
        val fields = mutableMapOf<String, Any>(
            "origins" to causes.origins.map { it.name }.sorted(),
            "actors" to causes.actors.map { json(actor(it)) }.sorted().map(::Raw),
        )
        if (causes.unknown) fields["unknown"] = true
        return json(fields)
    }

    fun read(text: String): CauseSet = try {
        val top = known(Reader(text).document() as Map<*, *>, "origins", "actors", "unknown")
        CauseSet.of(
            distinct((top["origins"] as List<*>).map { CauseOrigin.valueOf(it as String) }),
            distinct((top["actors"] as List<*>).map { actor(it as Map<*, *>) }),
            top["unknown"] as Boolean? ?: false,
        )
    } catch (failure: BlfException) {
        throw failure
    } catch (failure: RuntimeException) {
        throw BlfException(ErrorCode.CAUSES_MISSING, "kein gültiges CauseSet")
    }

    private fun known(fields: Map<*, *>, vararg keys: String): Map<*, *> = fields.also {
        require(it.keys.all { key -> key in keys }) { "fremder Schlüssel" }
    }

    private fun <T> distinct(items: List<T>): Set<T> =
        items.toSet().also { require(it.size == items.size) { "doppelt" } }

    private class Raw(val text: String)

    private fun actor(record: ActorRecord): Map<String, Any> {
        val fields = mutableMapOf<String, Any>("issuer" to record.issuer, "principalId" to record.principalId)
        record.identityId?.let { fields["identityId"] = it.toString() }
        record.personId?.let { fields["personId"] = it.toString() }
        if (record.checked) fields["checked"] = true
        record.onlyBy?.let { fields["onlyBy"] = onlyBy(it) }
        record.exemptAt?.let {
            fields["exemptAt"] = mapOf(
                "identityId" to it.identityId.toString(),
                "sourceId" to it.sourceId.toString(),
                "relationTypeId" to it.relationTypeId,
                "targetId" to it.targetId.toString(),
            )
        }
        return fields
    }

    private fun onlyBy(value: OnlyBy): Map<String, String> = when (value) {
        is OnlyBy.OwnAssignment -> mapOf("kind" to "OWN_ASSIGNMENT", "requestId" to value.requestId)
        is OnlyBy.Activation -> mapOf("kind" to "ACTIVATION", "packageId" to value.packageId)
        is OnlyBy.TargetChange -> mapOf("kind" to "TARGET_CHANGE", "changeId" to value.changeId)
    }

    private fun actor(fields: Map<*, *>): ActorRecord {
        known(fields, "issuer", "principalId", "identityId", "personId", "onlyBy", "checked", "exemptAt")
        val only = (fields["onlyBy"] as Map<*, *>?)?.let { known(it, "kind", "requestId", "packageId", "changeId") }
        val exempt = (fields["exemptAt"] as Map<*, *>?)?.let {
            known(it, "identityId", "sourceId", "relationTypeId", "targetId")
        }
        return ActorRecord(
            issuer = fields["issuer"] as String,
            principalId = fields["principalId"] as String,
            identityId = (fields["identityId"] as String?)?.let(UUID::fromString),
            personId = (fields["personId"] as String?)?.let(UUID::fromString),
            onlyBy = only?.let {
                when (it["kind"]) {
                    "OWN_ASSIGNMENT" -> OnlyBy.OwnAssignment(it["requestId"] as String)
                    "ACTIVATION" -> OnlyBy.Activation(it["packageId"] as String)
                    "TARGET_CHANGE" -> OnlyBy.TargetChange(it["changeId"] as String)
                    else -> throw IllegalArgumentException("onlyBy")
                }
            },
            checked = fields["checked"] as Boolean? ?: false,
            exemptAt = exempt?.let {
                ExemptAt(
                    UUID.fromString(it["identityId"] as String),
                    UUID.fromString(it["sourceId"] as String),
                    it["relationTypeId"] as String,
                    UUID.fromString(it["targetId"] as String),
                )
            },
        )
    }

    private fun json(value: Any?): String = when (value) {
        is String -> "\"" + value.flatMap { quoted(it) }.joinToString("") + "\""
        is Boolean -> value.toString()
        is Raw -> value.text
        is List<*> -> value.joinToString(",", "[", "]") { json(it) }
        is Map<*, *> -> value.entries.sortedBy { it.key as String }
            .joinToString(",", "{", "}") { json(it.key) + ":" + json(it.value) }
        else -> throw IllegalArgumentException("kein Wert des CauseSet: $value")
    }

    private fun quoted(char: Char): List<String> = when {
        char == '"' -> listOf("\\\"")
        char == '\\' -> listOf("\\\\")
        char < ' ' -> listOf("\\u%04x".format(char.code))
        else -> listOf(char.toString())
    }

    /** Liest allein, was [write] schreibt: Objekte, Listen, Texte und Wahrheitswerte. */
    private class Reader(private val text: String) {
        private var at = 0
        private var depth = 0

        fun document(): Any {
            val value = value()
            require(at == text.length) { "Rest nach dem Wert" }
            return value
        }

        private fun value(): Any = when (text[at]) {
            '{' -> nested { obj() }
            '[' -> nested { list() }
            '"' -> string()
            't' -> literal("true", true)
            'f' -> literal("false", false)
            else -> throw IllegalArgumentException("unerwartetes Zeichen")
        }

        private fun <T> nested(read: () -> T): T {
            require(++depth <= MAX_DEPTH) { "zu tief" }
            return read().also { depth-- }
        }

        private fun literal(word: String, result: Boolean): Boolean {
            require(text.startsWith(word, at)) { "kein Wert" }
            at += word.length
            return result
        }

        private fun obj(): Map<String, Any> {
            at++
            val fields = linkedMapOf<String, Any>()
            if (text[at] == '}') return fields.also { at++ }
            while (true) {
                val key = string()
                require(text[at++] == ':') { "Doppelpunkt fehlt" }
                require(fields.put(key, value()) == null) { "doppelter Schlüssel" }
                if (text[at++] == '}') return fields
                require(text[at - 1] == ',') { "Komma fehlt" }
            }
        }

        private fun list(): List<Any> {
            at++
            val items = mutableListOf<Any>()
            if (text[at] == ']') return items.also { at++ }
            while (true) {
                items += value()
                if (text[at++] == ']') return items
                require(text[at - 1] == ',') { "Komma fehlt" }
            }
        }

        private fun hex4(): Int {
            val digits = text.substring(at, at + 4)
            require(digits.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) { "Maskierung" }
            return digits.toInt(16)
        }

        private fun string(): String {
            require(text[at++] == '"') { "Text erwartet" }
            val out = StringBuilder()
            while (text[at] != '"') {
                val char = text[at++]
                if (char != '\\') {
                    out.append(char)
                } else {
                    when (val escape = text[at++]) {
                        '"', '\\' -> out.append(escape)
                        'u' -> out.append(hex4().toChar()).also { at += 4 }
                        else -> throw IllegalArgumentException("Maskierung")
                    }
                }
            }
            at++
            return out.toString()
        }
    }
}
