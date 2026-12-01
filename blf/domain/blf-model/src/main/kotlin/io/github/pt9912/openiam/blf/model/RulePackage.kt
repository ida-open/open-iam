package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.TypedValue

/** Ausdruck (SPEC-460 Nr. 2) in der Teilmenge, die [RulePackageReader] liest. */
sealed interface Expr {
    data class Literal(val type: AttributeType, val value: TypedValue) : Expr

    /** `attr` mit `source = resource` ohne `path`: ein Attribut des ausgewerteten Objekts. */
    data class Attr(val name: String) : Expr

    data class Call(val op: String, val args: List<Expr>) : Expr
}

/** Wirkung einer Regel (SPEC-461); gelesen wird allein `SET_CALCULATED_ATTRIBUTE`. */
sealed interface Effect {
    data class SetCalculated(val attributeId: String, val value: Expr) : Effect
}

data class Rule(val ruleId: String, val typeId: String, val effect: Effect)

/** Inhalt der Paketdatei (SPEC-463 Nr. 1); Mandant, Digest und Status stehen nicht darin. */
data class RulePackage(
    val packageId: String,
    val version: String,
    val metadata: Map<String, String>,
    val schemaRefs: List<String>,
    val rules: List<Rule>,
)

/** Gelesenes Paket mit seiner kanonischen Form und deren Digest (SPEC-463 Nr. 3 und 4). */
class ReadPackage(val content: RulePackage, val canonical: String, val digest: String)

/**
 * Liest eine Paketdatei (SPEC-463 Nr. 1 und 2, Ausdrücke nach SPEC-460 Nr. 2 und 4, Regeln nach SPEC-461 Nr. 1 und 2).
 * Ein Verstoß ist eine [PackageFormatException] mit Feldpfad. Die Typen gegen die Snapshots prüft `blf-rules`.
 *
 * Grenze: `processes`, `processAborts`, `segregationRules` und `policyModel`, die Wirkungen `REJECT`, `DECIDE` und
 * `REQUEST_ACTION`, `when`, `attr` mit `path` oder `$id`, die Literaltypen außer `TEXT`, `BOOLEAN` und `INTEGER` und die
 * Funktionen außer [OPERATIONS] weisen das Lesen ab.
 */
object RulePackageReader {
    /** `MAX_EXPRESSION_DEPTH` (SPEC-006). */
    const val MAX_EXPRESSION_DEPTH = 32

    /** Gelesene Funktionen mit Mindest- und Höchstzahl der Argumente. */
    val OPERATIONS: Map<String, IntRange> = mapOf(
        "concat" to 2..Int.MAX_VALUE,
        "coalesce" to 2..Int.MAX_VALUE,
        "and" to 2..Int.MAX_VALUE,
        "or" to 2..Int.MAX_VALUE,
        "trim" to 1..1,
        "lower" to 1..1,
        "upper" to 1..1,
        "not" to 1..1,
        "isNull" to 1..1,
        "exists" to 1..1,
        "if" to 3..3,
        "eq" to 2..2,
        "ne" to 2..2,
    )

    /** Die übrigen Operatoren und Funktionen der geschlossenen Menge (SPEC-186 Nr. 2 und 3). */
    private val NOT_SUPPORTED = setOf(
        "substring", "length", "contains", "startsWith", "endsWith", "replaceLiteral", "abs", "min", "max", "round",
        "floor", "ceil", "size", "isEmpty", "containsItem", "distinct", "dateAdd", "dateDiff", "toText", "toNumber",
        "lt", "le", "gt", "ge", "in", "add", "sub", "mul", "div", "result",
    )

    private val TOP_LEVEL = setOf("formatVersion", "packageId", "version", "metadata", "schemaRefs", "rules")
    private val NOT_SUPPORTED_TOP_LEVEL = setOf("processes", "processAborts", "segregationRules", "policyModel")
    private val PACKAGE_ID = Regex("[A-Za-z0-9._-]{1,64}")
    private val RULE_ID = Regex("[a-z][a-z0-9_]{0,63}")

    /** `typeId` und `attributeId` nach SPEC-253 Nr. 2 mit `IDENTIFIER_MAX_LENGTH` (SPEC-262). */
    val IDENTIFIER = Regex("[a-z][a-z0-9_]{0,39}")
    private val INTEGER = Regex("-?(0|[1-9][0-9]*)")

    fun read(bytes: ByteArray): ReadPackage {
        val json = PackageJson.parse(bytes)
        val content = content(json)
        return ReadPackage(content, Jcs.write(json), Jcs.digest(json))
    }

    /** `packageId` der Datei, wenn sie sich als JSON lesen lässt und die Kennung die Form hat, sonst `null`. */
    fun packageIdOf(bytes: ByteArray): String? = runCatching {
        ((PackageJson.parse(bytes) as? JsonValue.Obj)?.fields?.get("packageId") as? JsonValue.Str)?.value
    }.getOrNull()?.takeIf { PACKAGE_ID.matches(it) }

    fun isPackageId(value: String): Boolean = PACKAGE_ID.matches(value)

    private fun content(json: JsonValue): RulePackage {
        val top = obj(json, "$")
        top.keys.firstOrNull { it in NOT_SUPPORTED_TOP_LEVEL }?.let {
            throw PackageFormatException("$.$it", "auf diesem Weg nicht unterstützt")
        }
        known(top, TOP_LEVEL, "$")
        if (str(top, "formatVersion", "$") != "1") throw PackageFormatException("$.formatVersion", "nicht \"1\"")
        val packageId = str(top, "packageId", "$").also { matches(it, PACKAGE_ID, "$.packageId") }
        val version = str(top, "version", "$").also { matches(it, PACKAGE_ID, "$.version") }
        val metadata = top["metadata"]?.let { value ->
            obj(value, "$.metadata").mapValues { (key, item) ->
                (item as? JsonValue.Str)?.value ?: throw PackageFormatException("$.metadata.$key", "keine Zeichenkette")
            }
        }.orEmpty()
        val schemaRefs = top["schemaRefs"]?.let { value ->
            arr(value, "$.schemaRefs").mapIndexed { index, item ->
                val path = "$.schemaRefs[$index]"
                ((item as? JsonValue.Str)?.value ?: throw PackageFormatException(path, "keine Zeichenkette"))
                    .also { matches(it, IDENTIFIER, path) }
            }
        }.orEmpty()
        if (schemaRefs.toSet().size != schemaRefs.size) throw PackageFormatException("$.schemaRefs", "doppelte typeId")
        val rules = top["rules"]?.let { value ->
            arr(value, "$.rules").mapIndexed { index, item -> rule(item, "$.rules[$index]") }
        }.orEmpty()
        rules.groupBy { it.ruleId }.filterValues { it.size > 1 }.keys.firstOrNull()?.let {
            throw PackageFormatException("$.rules", "ruleId $it ist doppelt")
        }
        return RulePackage(packageId, version, metadata, schemaRefs, rules)
    }

    private fun rule(json: JsonValue, path: String): Rule {
        val fields = obj(json, path)
        if ("when" in fields) throw PackageFormatException("$path.when", "auf diesem Weg nicht unterstützt")
        known(fields, setOf("ruleId", "typeId", "effect"), path)
        val ruleId = str(fields, "ruleId", path).also { matches(it, RULE_ID, "$path.ruleId") }
        val typeId = str(fields, "typeId", path).also { matches(it, IDENTIFIER, "$path.typeId") }
        val effectPath = "$path.effect"
        val effect = obj(fields["effect"] ?: throw PackageFormatException(effectPath, "fehlt"), effectPath)
        val kind = str(effect, "kind", effectPath)
        if (kind != "SET_CALCULATED_ATTRIBUTE") {
            if (kind in setOf("REJECT", "DECIDE", "REQUEST_ACTION")) {
                throw PackageFormatException("$effectPath.kind", "$kind ist auf diesem Weg nicht unterstützt")
            }
            throw PackageFormatException("$effectPath.kind", "unbekannte Wirkung")
        }
        known(effect, setOf("kind", "attributeId", "value"), effectPath)
        val attributeId = str(effect, "attributeId", effectPath).also { matches(it, IDENTIFIER, "$effectPath.attributeId") }
        val value = expr(effect["value"] ?: throw PackageFormatException("$effectPath.value", "fehlt"), "$effectPath.value")
        if (depth(value) > MAX_EXPRESSION_DEPTH) {
            throw PackageFormatException("$effectPath.value", "tiefer als MAX_EXPRESSION_DEPTH")
        }
        return Rule(ruleId, typeId, Effect.SetCalculated(attributeId, value))
    }

    private fun expr(json: JsonValue, path: String): Expr {
        val fields = obj(json, path)
        return when (val op = str(fields, "op", path)) {
            "literal" -> {
                known(fields, setOf("op", "type", "value"), path)
                literal(str(fields, "type", path), fields["value"] ?: throw PackageFormatException("$path.value", "fehlt"), path)
            }
            "attr" -> {
                if ("path" in fields) throw PackageFormatException("$path.path", "auf diesem Weg nicht unterstützt")
                known(fields, setOf("op", "source", "name"), path)
                if (str(fields, "source", path) != "resource") throw PackageFormatException("$path.source", "nicht resource")
                val name = str(fields, "name", path)
                if (name == "\$id") throw PackageFormatException("$path.name", "\$id ist auf diesem Weg nicht unterstützt")
                matches(name, IDENTIFIER, "$path.name")
                Expr.Attr(name)
            }
            in OPERATIONS -> {
                known(fields, setOf("op", "args"), path)
                val args = arr(fields["args"] ?: throw PackageFormatException("$path.args", "fehlt"), "$path.args")
                if (args.size !in OPERATIONS.getValue(op)) throw PackageFormatException("$path.args", "falsche Zahl")
                Expr.Call(op, args.mapIndexed { index, arg -> expr(arg, "$path.args[$index]") })
            }
            in NOT_SUPPORTED -> throw PackageFormatException("$path.op", "$op ist auf diesem Weg nicht unterstützt")
            else -> throw PackageFormatException("$path.op", "unbekannte Operation")
        }
    }

    private fun literal(type: String, value: JsonValue, path: String): Expr.Literal = when (type) {
        "TEXT" -> Expr.Literal(AttributeType.TEXT, TypedValue.Text(strValue(value, "$path.value")))
        "BOOLEAN" -> Expr.Literal(
            AttributeType.BOOLEAN,
            TypedValue.Bool((value as? JsonValue.Bool)?.value ?: throw PackageFormatException("$path.value", "kein Wahrheitswert")),
        )
        "INTEGER" -> {
            val text = strValue(value, "$path.value")
            val number = text.takeIf { INTEGER.matches(it) }?.toLongOrNull()
                ?: throw PackageFormatException("$path.value", "keine Ganzzahl im Bereich von 64 Bit")
            Expr.Literal(AttributeType.INTEGER, TypedValue.Integer(number))
        }
        "DECIMAL", "DATE", "DATETIME", "UUID", "ENUM" ->
            throw PackageFormatException("$path.type", "$type ist auf diesem Weg nicht unterstützt")
        else -> if (type.startsWith("LIST<")) {
            throw PackageFormatException("$path.type", "LIST ist auf diesem Weg nicht unterstützt")
        } else {
            throw PackageFormatException("$path.type", "unbekannter Typ")
        }
    }

    /** Tiefe nach SPEC-460 Nr. 11: 1 plus die des tiefsten Arguments, bei `attr` ohne `path` 1. */
    fun depth(expr: Expr): Int = when (expr) {
        is Expr.Literal, is Expr.Attr -> 1
        is Expr.Call -> 1 + expr.args.maxOf(::depth)
    }

    private fun obj(json: JsonValue, path: String): Map<String, JsonValue> =
        (json as? JsonValue.Obj)?.fields ?: throw PackageFormatException(path, "kein Objekt")

    private fun arr(json: JsonValue, path: String): List<JsonValue> =
        (json as? JsonValue.Arr)?.items ?: throw PackageFormatException(path, "keine Liste")

    private fun str(fields: Map<String, JsonValue>, key: String, path: String): String =
        strValue(fields[key] ?: throw PackageFormatException("$path.$key", "fehlt"), "$path.$key")

    private fun strValue(json: JsonValue, path: String): String =
        (json as? JsonValue.Str)?.value ?: throw PackageFormatException(path, "keine Zeichenkette")

    private fun known(fields: Map<String, JsonValue>, allowed: Set<String>, path: String) {
        fields.keys.firstOrNull { it !in allowed }?.let { throw PackageFormatException("$path.$it", "unbekanntes Feld") }
    }

    private fun matches(value: String, form: Regex, path: String) {
        if (!form.matches(value)) throw PackageFormatException(path, "hat nicht die verlangte Form")
    }
}
