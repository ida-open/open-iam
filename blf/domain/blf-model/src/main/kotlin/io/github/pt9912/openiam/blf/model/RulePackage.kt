package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeParseException

/** Ausdruck (SPEC-460 Nr. 2) in der Teilmenge, die [RulePackageReader] liest. */
sealed interface Expr {
    data class Literal(val type: AttributeType, val value: TypedValue) : Expr

    data class DecimalLiteral(val value: ObjectValue.Decimal) : Expr

    data class DateTimeLiteral(val value: ObjectValue.DateTime) : Expr
    data class DateLiteral(val value: ObjectValue.Date) : Expr
    data class EnumLiteral(val value: TypedValue.Text) : Expr
    data class ListLiteral(val value: ExpressionCollection) : Expr

    /** `attr` liest am ausgewerteten Objekt oder am Ende des [path]; [ID] bezeichnet die Objektkennung. */
    data class Attr @JvmOverloads constructor(val name: String, val path: List<String> = emptyList()) : Expr {
        companion object {
            const val ID = "\$id"
        }
    }

    data class Result(val stepId: String) : Expr

    data class Call(val op: String, val args: List<Expr>) : Expr
}

/** Wirkung einer Regel (SPEC-461). */
sealed interface Effect {
    data class SetCalculated(val attributeId: String, val value: Expr) : Effect

    data class Reject(val code: String) : Effect

    /** Die in einem Regelschritt zulässigen Wirkungen (SPEC-462 Nr. 3). */
    sealed interface Decision : Effect

    data class Decide(val decision: String, val explanation: String) : Decision

    data class RequestAction(val action: String) : Decision
}

/** Regel; `condition` ist `when` (SPEC-461 Nr. 1), bei `DECIDE`, `REQUEST_ACTION` und `REJECT`. */
data class Rule(val ruleId: String, val typeId: String, val effect: Effect, val condition: Expr? = null)

/**
 * Auslöser einer Definition mit dem aus Angabe oder Ereignistyp ermittelten Objekttyp (SPEC-462 Nr. 2). [typeId] fehlt
 * bei `RelationChanged.v2`; dort ist der Objekttyp der Quelltyp von [relationTypeId], ohne diese Angabe steht er nicht
 * fest. [implicitType] ist wahr, wenn allein der feste Typ des Ereignisses [typeId] bestimmt.
 */
data class Trigger @JvmOverloads constructor(
    val eventType: String, val typeId: String?, val change: String?, val relationTypeId: String? = null,
    val implicitType: Boolean = false,
)

/** Schritt einer Definition (SPEC-462); `next` fehlt, wenn der nächste der Liste folgt. */
sealed interface Step {
    val stepId: String

    data class EvaluateRule(override val stepId: String, val next: String?, val ruleId: String) : Step

    data class Branch(override val stepId: String, val on: String, val then: String, val otherwise: String) : Step

    data class WaitForEvent(
        override val stepId: String,
        val next: String?,
        val eventType: String,
        val change: String?,
        val timeoutSeconds: Long,
    ) : Step

    data class WaitForTimer(override val stepId: String, val next: String?, val durationSeconds: Long) : Step

    /** Erzeugt ein Ereignis des deklarierten Typs [eventType] (SPEC-465 Nr. 4). */
    data class EmitEvent(override val stepId: String, val next: String?, val eventType: String) : Step

    /** [fields] nennt je Attribut aus `properties` ein Feld `properties.<attributeId>` (SPEC-401 Nr. 1 e) (4)). */
    data class ApplyCommand(
        override val stepId: String,
        val next: String?,
        val commandType: String,
        val fields: Map<String, Expr>,
    ) : Step
}

/** Prozessdefinition (SPEC-005, SPEC-462); `maxAttempts` und `stepTimeoutSeconds` fehlen ohne Policy. */
data class ProcessDefinition(
    val id: String,
    val trigger: Trigger,
    val steps: List<Step>,
    val maxAttempts: Int?,
    val stepTimeoutSeconds: Long?,
) {
    /** Schritt nach [step] ohne Sprung: der nächste der Liste, nach dem letzten [END]. */
    fun following(step: Step): String = steps.getOrNull(steps.indexOf(step) + 1)?.stepId ?: END

    fun step(stepId: String): Step = steps.first { it.stepId == stepId }

    companion object {
        const val END = "END"
    }
}

/** Inhalt der Paketdatei (SPEC-463 Nr. 1); Mandant, Digest und Status stehen nicht darin. */
data class RulePackage(
    val packageId: String,
    val version: String,
    val metadata: Map<String, String>,
    val schemaRefs: List<String>,
    val rules: List<Rule>,
    val processes: List<ProcessDefinition> = emptyList(),
    val processAborts: List<String> = emptyList(),
)

/** Gelesenes Paket mit seiner kanonischen Form und deren Digest (SPEC-463 Nr. 3 und 4). */
class ReadPackage(val content: RulePackage, val canonical: String, val digest: String)

/**
 * Liest eine Paketdatei (SPEC-463 Nr. 1 und 2, Ausdrücke nach SPEC-460 Nr. 2 und 4, Regeln nach SPEC-461 Nr. 1 bis 4).
 * Ein Verstoß ist eine [PackageFormatException] mit Feldpfad. Die Typen gegen die Snapshots prüft `blf-rules`.
 *
 * Prozessdefinitionen liest er nach SPEC-462 Nr. 1 bis 4 und 7 mit der Struktur nach Nr. 8; ein Verstoß darin trägt
 * `processDefinition`. Der gebundene Prozesskern liefert Ereignistypen und Befehlsfelder zur Prüfung (SPEC-457).
 *
 * Grenze: `segregationRules` und `policyModel`, `when` bei `SET_CALCULATED_ATTRIBUTE`,
 * Literaltypen außerhalb der geschlossenen Menge, die Funktionen außer [OPERATIONS], der Schritt `INVOKE_ACTIVITY`
 * sowie Befehle außerhalb der Deklarationen oder mit `validFrom` oder `validTo` weisen das Lesen ab,
 * unter einem Auslöser `ObjectChanged.v2` auch ein Befehl, dessen Deklaration nicht `candidate` ist (SPEC-401 Nr. 3
 * b)).
 */
object RulePackageReader {
    const val OBJECT_CHANGED = "ObjectChanged.v2"
    const val RELATION_CHANGED = "RelationChanged.v2"
    const val ROLE_ASSIGNMENT_CHANGED = "RoleAssignmentChanged.v1"
    const val ROLE_ASSIGNMENT_SUBJECT_TYPE = "identity"

    /** Feld der Attribute eines Objektbefehls; gelesen je Attribut `properties.<attributeId>` (SPEC-401 Nr. 1 e)). */
    const val PROPERTIES = "properties"

    /** Die Befehle mit `properties` (SPEC-401 Nr. 1). */
    val OBJECT_COMMANDS: Set<String> = setOf("CREATE_OBJECT", "UPDATE_OBJECT")

    /** `MAX_EXPRESSION_DEPTH` (SPEC-006). */
    const val MAX_EXPRESSION_DEPTH = 32

    /** Gelesene Funktionen mit Mindest- und Höchstzahl der Argumente. */
    val OPERATIONS: Map<String, IntRange> = mapOf(
        "coalesce" to 2..Int.MAX_VALUE,
        "and" to 2..Int.MAX_VALUE,
        "or" to 2..Int.MAX_VALUE,
        "not" to 1..1,
        "isNull" to 1..1,
        "exists" to 1..1,
        "if" to 3..3,
        "eq" to 2..2,
        "ne" to 2..2,
    ) + NumericExpressions.arithmetic + NumericExpressions.ordering + TextExpressions.operations +
        CollectionExpressions.operations + DateExpressions.operations

    private val POLICY_OPERATIONS = OPERATIONS

    private val TOP_LEVEL =
        setOf("formatVersion", "packageId", "version", "metadata", "schemaRefs", "rules", "processes", "processAborts")
    private val NOT_SUPPORTED_TOP_LEVEL = setOf("segregationRules", "policyModel")
    private val CHANGES = setOf("CREATED", "UPDATED", "DELETED")
    private val RELATION_CHANGES = CHANGES - "UPDATED"
    private val POLICY_DATETIME = Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}([.][0-9]{1,6})?Z")
    private val UUID_FORM = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
    private val CONSTANT = Regex("[A-Za-z][A-Za-z0-9_]{0,63}")
    private val COUNT = Regex("[1-9][0-9]{0,8}")
    private val PACKAGE_ID = Regex("[A-Za-z0-9._-]{1,64}")
    private val RULE_ID = Regex("[a-z][a-z0-9_]{0,63}")
    private val ATTRIBUTE_ID = Regex("[a-z][A-Za-z0-9_]{0,39}")
    private val SOURCE_NAME = Regex("[a-z][A-Za-z0-9_]*(\\.[a-z][A-Za-z0-9_]*)*")

    /** `typeId` und Relationskennung nach SPEC-253 Nr. 2 mit `IDENTIFIER_MAX_LENGTH` (SPEC-262). */
    val IDENTIFIER = Regex("[a-z][a-z0-9_]{0,39}")

    /** Liest [bytes]. Bei vorhandenem [declarations] gelten Ereignistypen und Befehlsfelder der Komposition. */
    fun read(bytes: ByteArray, declarations: ProcessDeclarations?): ReadPackage =
        read(PackageEnvelope.read(bytes), declarations)

    fun read(envelope: PackageEnvelope, declarations: ProcessDeclarations?): ReadPackage =
        ReadPackage(content(envelope.root, declarations), envelope.canonical, envelope.digest)

    /** `packageId` der Datei, wenn sie sich als JSON lesen lässt und die Kennung die Form hat, sonst `null`. */
    fun packageIdOf(bytes: ByteArray): String? = runCatching {
        ((PackageJson.parse(bytes) as? JsonValue.Obj)?.fields?.get("packageId") as? JsonValue.Str)?.value
    }.getOrNull()?.takeIf { PACKAGE_ID.matches(it) }

    fun isPackageId(value: String): Boolean = PACKAGE_ID.matches(value)

    private fun content(json: JsonValue, declarations: ProcessDeclarations?): RulePackage {
        val top = obj(json, "$")
        top.keys.firstOrNull { it in NOT_SUPPORTED_TOP_LEVEL }?.let {
            throw PackageFormatException("$.$it", "auf diesem Weg nicht unterstützt")
        }
        known(top, TOP_LEVEL, "$")
        if (str(top, "formatVersion", "$") != "1") throw PackageFormatException("$.formatVersion", "nicht \"1\"")
        val packageId = str(top, "packageId", "$").also { matches(it, PACKAGE_ID, "$.packageId") }
        val version = str(top, "version", "$").also { matches(it, PACKAGE_ID, "$.version") }
        val metadata = readMetadata(top)
        val schemaRefs = readSchemaRefs(top)
        val rules = top["rules"]?.let { value ->
            arr(value, "$.rules").mapIndexed { index, item -> rule(item, "$.rules[$index]") }
        }.orEmpty()
        rules.groupBy { it.ruleId }.filterValues { it.size > 1 }.keys.firstOrNull()?.let {
            throw PackageFormatException("$.rules", "ruleId $it ist doppelt")
        }
        val processes = top["processes"]?.let { value ->
            invalidProcess { arr(value, "$.processes") }
                .mapIndexed { index, item -> invalidProcess { process(item, "$.processes[$index]", declarations) } }
        }.orEmpty()
        processes.groupBy { it.id }.filterValues { it.size > 1 }.keys.firstOrNull()?.let {
            throw PackageFormatException("$.processes", "id $it ist doppelt", processDefinition = true)
        }
        val processAborts = when (val parsed = ProcessStateFacts.abortList(top["processAborts"])) {
            is ProcessStateFacts.Aborts -> parsed.definitions()
            is ProcessStateFacts.InvalidAbortList -> throw PackageFormatException(
                parsed.path(), parsed.reason(), processDefinition = true,
            )
        }
        return RulePackage(packageId, version, metadata, schemaRefs, rules, processes, processAborts)
    }

    private fun readMetadata(top: Map<String, JsonValue>): Map<String, String> {
        return top["metadata"]?.let { value ->
            obj(value, "$.metadata").mapValues { (key, item) ->
                (item as? JsonValue.Str)?.value ?: throw PackageFormatException("$.metadata.$key", "keine Zeichenkette")
            }
        }.orEmpty()
    }

    private fun readSchemaRefs(top: Map<String, JsonValue>): List<String> {
        val schemaRefs = top["schemaRefs"]?.let { value ->
            arr(value, "$.schemaRefs").mapIndexed { index, item ->
                val path = "$.schemaRefs[$index]"
                ((item as? JsonValue.Str)?.value ?: throw PackageFormatException(path, "keine Zeichenkette"))
                    .also { matches(it, IDENTIFIER, path) }
            }
        }.orEmpty()
        if (schemaRefs.toSet().size != schemaRefs.size) throw PackageFormatException("$.schemaRefs", "doppelte typeId")
        return schemaRefs
    }

    private fun rule(json: JsonValue, path: String): Rule {
        val fields = obj(json, path)
        known(fields, setOf("ruleId", "typeId", "when", "effect"), path)
        val ruleId = str(fields, "ruleId", path).also { matches(it, RULE_ID, "$path.ruleId") }
        val typeId = str(fields, "typeId", path).also { matches(it, IDENTIFIER, "$path.typeId") }
        val effectPath = "$path.effect"
        val effect = obj(fields["effect"] ?: throw PackageFormatException(effectPath, "fehlt"), effectPath)
        val kind = str(effect, "kind", effectPath)
        if (kind == "DECIDE") return decideRule(fields, effect, ruleId, typeId, path)
        if (kind == "REJECT") return rejectRule(fields, effect, ruleId, typeId, path)
        if (kind == "REQUEST_ACTION") return namedRule(ruleId) {
            known(effect, setOf("kind", "action"), effectPath)
            val action = str(effect, "action", effectPath).also { matches(it, CONSTANT, "$effectPath.action") }
            Rule(ruleId, typeId, Effect.RequestAction(action), condition(fields, path))
        }
        if (kind != "SET_CALCULATED_ATTRIBUTE") throw PackageFormatException("$effectPath.kind", "unbekannte Wirkung")
        if ("when" in fields) throw PackageFormatException("$path.when", "bei SET_CALCULATED_ATTRIBUTE")
        return setCalculatedRule(effect, ruleId, typeId, effectPath)
    }

    private fun decideRule(
        fields: Map<String, JsonValue>,
        effect: Map<String, JsonValue>,
        ruleId: String,
        typeId: String,
        path: String,
    ): Rule {
        val effectPath = "$path.effect"
        known(effect, setOf("kind", "decision", "explanation"), effectPath)
        val decision = str(effect, "decision", effectPath).also { matches(it, CONSTANT, "$effectPath.decision") }
        val explanation = str(effect, "explanation", effectPath)
        if (explanation.length !in 1..2000)
            throw PackageFormatException("$effectPath.explanation", "nicht 1 bis 2000 Zeichen")
        return Rule(ruleId, typeId, Effect.Decide(decision, explanation), condition(fields, path))
    }

    private fun rejectRule(
        fields: Map<String, JsonValue>,
        effect: Map<String, JsonValue>,
        ruleId: String,
        typeId: String,
        path: String,
    ): Rule {
        val effectPath = "$path.effect"
        known(effect, setOf("kind", "code"), effectPath)
        val code = str(effect, "code", effectPath).also { matches(it, CONSTANT, "$effectPath.code") }
        return Rule(ruleId, typeId, Effect.Reject(code), condition(fields, path))
    }

    private fun condition(fields: Map<String, JsonValue>, path: String): Expr? =
        fields["when"]?.let { boundedRelationExpression(it, "$path.when") }

    private fun setCalculatedRule(
        effect: Map<String, JsonValue>,
        ruleId: String,
        typeId: String,
        effectPath: String,
    ): Rule {
        known(effect, setOf("kind", "attributeId", "value"), effectPath)
        val attributeId = str(effect, "attributeId", effectPath)
            .also { matches(it, ATTRIBUTE_ID, "$effectPath.attributeId") }
        val value = expr(
            effect["value"] ?: throw PackageFormatException("$effectPath.value", "fehlt"), "$effectPath.value",
        )
        if (depth(value) > MAX_EXPRESSION_DEPTH) {
            throw PackageFormatException("$effectPath.value", "tiefer als MAX_EXPRESSION_DEPTH")
        }
        return Rule(ruleId, typeId, Effect.SetCalculated(attributeId, value))
    }

    /**
     * Wahr, wenn unter `rules` oder `processes` von [root] ein Knoten eine Operation (`op`) außer `literal`, `attr` und
     * [OPERATIONS] nennt. In Prozessen ist außerdem `result` erlaubt. Die Prüfung umfasst auch beim Lesen nicht
     * erreichte Knoten, ausgenommen den Inhalt von Literalen (SPEC-041 d)).
     */
    fun containsForeignOperation(root: JsonValue.Obj): Boolean =
        root.fields["rules"]?.let { foreign(it, OPERATIONS.keys) } == true ||
            root.fields["processes"]?.let { foreign(it, OPERATIONS.keys + "result") } == true

    /** Wie [containsForeignOperation] für die Regeln eines Modells unter [rules], mit den Operationen der Policy. */
    fun containsForeignPolicyOperation(rules: JsonValue): Boolean = foreign(rules, POLICY_OPERATIONS.keys)

    private fun foreign(json: JsonValue, operations: Set<String>): Boolean = when (json) {
        is JsonValue.Obj -> {
            val op = (json.fields["op"] as? JsonValue.Str)?.value
            when {
                op == "literal" -> false
                op != null && op != "attr" && op !in operations -> true
                else -> json.fields.values.any { foreign(it, operations) }
            }
        }
        is JsonValue.Arr -> json.items.any { foreign(it, operations) }
        else -> false
    }

    /** Gleiches Ausdrucksformat, mit den Quellen und Funktionen des BLF-Modellprofils. */
    fun readPolicyExpression(json: JsonValue, path: String): Expr = expr(json, path, POLICY_OPERATIONS)

    /**
     * Wie [readPolicyExpression], aber jeder Verstoß geht an [report], und die Prüfung läuft weiter: je Feld eines
     * Knotens und je Argument. Unter einem Knoten mit unbekannter oder unzulässiger Funktion, jenseits der Tiefe und
     * unter einem Feld, das fehlt oder nicht die verlangte Art hat, wird nichts geprüft. Mit einem Verstoß ist das
     * Ergebnis `null`.
     */
    fun readPolicyExpression(json: JsonValue, path: String, report: (PackageFormatException) -> Unit): Expr? {
        val sink = ExpressionSink(report)
        return sink.attempt { expr(json, path, POLICY_OPERATIONS, sink = sink) }
    }

    /** Ein Teilbaum eines Ausdrucks ohne Verstoß der Form mit seinem Feldpfad. */
    class ExpressionPart(val path: String, val expr: Expr)

    /**
     * Wie [readPolicyExpression], aber mit einem Verstoß der Form liefert es jeden größten Teilbaum ohne Verstoß mit
     * seinem Feldpfad, damit die Prüfung der Typen in den Teilbäumen weiterläuft, die keinen Verstoß tragen. Jeden
     * Verstoß der Form meldet es einmal an [report]. Unter einem Knoten mit unbekannter oder unzulässiger Funktion
     * und jenseits der Tiefe liefert es nichts; ohne Verstoß der Form ist der Ausdruck selbst der einzige Teil.
     */
    fun readPolicyExpressionParts(
        json: JsonValue, path: String, report: (PackageFormatException) -> Unit,
    ): List<ExpressionPart> {
        readPolicyExpression(json, path, report)?.let { return listOf(ExpressionPart(path, it)) }
        return partsBelow(json, path, 1)
    }

    private fun partsBelow(json: JsonValue, path: String, level: Int): List<ExpressionPart> {
        val fields = (json as? JsonValue.Obj)?.fields ?: return emptyList()
        val items = (fields["args"] as? JsonValue.Arr)?.items
        if ((fields["op"] as? JsonValue.Str)?.value !in POLICY_OPERATIONS || items == null) return emptyList()
        return items.flatMapIndexed { index, arg ->
            val argPath = "$path.args[$index]"
            val sink = ExpressionSink {}
            val part = sink.attempt { expr(arg, argPath, POLICY_OPERATIONS, level + 1, sink = sink) }
            if (part != null) listOf(ExpressionPart(argPath, part)) else partsBelow(arg, argPath, level + 1)
        }
    }

    /** Sammelt Verstöße eines Ausdrucks; ohne Sammler endet das Lesen am ersten. */
    private class ExpressionSink(private val report: (PackageFormatException) -> Unit) {
        var count = 0
            private set

        fun <T> attempt(check: () -> T): T? = try {
            check()
        } catch (failure: PackageFormatException) {
            count++
            report(failure)
            null
        } catch (_: ReportedExpression) {
            null
        }
    }

    /** Ein Knoten mit gemeldetem Verstoß darunter; der Verstoß selbst ist schon beim Sammler. */
    private class ReportedExpression : RuntimeException()

    private fun <T> ExpressionSink?.check(block: () -> T): T? = if (this == null) block() else attempt(block)

    /** Mit Sammler endet ein Knoten ohne Ergebnis, sobald seit [before] ein Verstoß gemeldet ist. */
    private fun ExpressionSink?.settle(before: Int) {
        if (this != null && count > before) throw ReportedExpression()
    }

    private fun ExpressionSink?.knownFields(fields: Map<String, JsonValue>, allowed: Set<String>, path: String) {
        if (this == null) return known(fields, allowed, path)
        fields.keys.filter { it !in allowed }
            .forEach { key -> attempt { throw PackageFormatException("$path.$key", "unbekanntes Feld") } }
    }

    private fun expr(
        json: JsonValue, path: String, policyOperations: Map<String, IntRange>? = null, level: Int = 1,
        priorRules: Set<String>? = null, sink: ExpressionSink? = null,
    ): Expr {
        if (policyOperations != null && level > MAX_EXPRESSION_DEPTH) {
            throw PackageFormatException(path, "tiefer als MAX_EXPRESSION_DEPTH")
        }
        val operations = policyOperations ?: OPERATIONS
        val fields = obj(json, path)
        val before = sink?.count ?: 0
        val result = when (val op = str(fields, "op", path)) {
            "literal" -> literalExpression(fields, path, sink)
            "attr" -> attributeExpression(fields, path, policyOperations != null, sink)
            "result" -> {
                if (priorRules == null) {
                    throw PackageFormatException("$path.op", "result nur im Prozess", operation = true)
                }
                known(fields, setOf("op", "stepId"), path)
                val stepId = str(fields, "stepId", path)
                if (stepId !in priorRules) throw PackageFormatException("$path.stepId", "kein früheres EVALUATE_RULE")
                Expr.Result(stepId)
            }
            in operations -> {
                sink.knownFields(fields, setOf("op", "args"), path)
                val args = sink.check {
                    arr(fields["args"] ?: throw PackageFormatException("$path.args", "fehlt"), "$path.args")
                }
                args?.let { items ->
                    sink.check {
                        if (items.size !in operations.getValue(op)) {
                            throw PackageFormatException("$path.args", "falsche Zahl")
                        }
                    }
                    Expr.Call(op, arguments(items, path, policyOperations, level, priorRules, sink))
                }
            }
            else -> throw PackageFormatException("$path.op", "unbekannte Operation", operation = true)
        }
        sink.settle(before)
        return checkNotNull(result)
    }

    private fun arguments(
        items: List<JsonValue>, path: String, policyOperations: Map<String, IntRange>?, level: Int,
        priorRules: Set<String>?, sink: ExpressionSink?,
    ): List<Expr> = items.mapIndexedNotNull { index, arg ->
        sink.check { expr(arg, "$path.args[$index]", policyOperations, level + 1, priorRules, sink) }
    }

    private fun literalExpression(
        fields: Map<String, JsonValue>, path: String, sink: ExpressionSink?,
    ): Expr? {
        sink.knownFields(fields, setOf("op", "type", "value"), path)
        val type = sink.check { str(fields, "type", path) }
        val value = sink.check { fields["value"] ?: throw PackageFormatException("$path.value", "fehlt") }
        if (type == null || value == null) return null
        return sink.check { literal(type, value, path) }
    }

    private fun attributeExpression(
        fields: Map<String, JsonValue>, path: String, policy: Boolean,
        sink: ExpressionSink?,
    ): Expr.Attr? {
        sink.check {
            if ("path" in fields && policy) {
                throw PackageFormatException("$path.path", "auf diesem Weg nicht unterstützt")
            }
        }
        sink.knownFields(fields, setOf("op", "source", "name", "path"), path)
        val source = sink.check {
            str(fields, "source", path).also { source ->
                if (source != "resource" && (!policy || source !in setOf("call", "subject", "target", "principal"))) {
                    throw PackageFormatException("$path.source", "unbekannte Quelle im Ausdruckskontext")
                }
            }
        }
        val name = sink.check {
            attributeName(fields, path, source, policy)
        }
        val relations = sink.check {
            fields["path"]?.takeUnless { policy }?.let { relationPath(it, "$path.path") }.orEmpty()
        }
        if (source == null || name == null || relations == null) return null
        return Expr.Attr(if (source == "resource") name else "$source.$name", relations)
    }

    private fun attributeName(fields: Map<String, JsonValue>, path: String, source: String?, policy: Boolean): String =
        str(fields, "name", path).also { name ->
            if (!(name == Expr.Attr.ID && source == "resource" && !policy)) {
                val pattern = if (source == "principal" || source == "call") SOURCE_NAME else ATTRIBUTE_ID
                matches(name, pattern, "$path.name")
            }
        }

    private fun relationPath(json: JsonValue, path: String): List<String> {
        val relations = arr(json, path)
        if (relations.isEmpty()) throw PackageFormatException(path, "der Relationspfad ist leer")
        return relations.mapIndexed { index, relation ->
            val step = "$path[$index]"
            strValue(relation, step).also { matches(it, IDENTIFIER, step) }
        }
    }

    private fun literal(type: String, value: JsonValue, path: String): Expr =
        if (type.startsWith("LIST<")) listLiteral(type, value, path)
        else scalarLiteral(type, value, "$path.value", "$path.type")

    private fun scalarLiteral(type: String, value: JsonValue, valuePath: String, typePath: String): Expr =
        when (type) {
            "TEXT" -> Expr.Literal(AttributeType.TEXT, TypedValue.Text(strValue(value, valuePath)))
            "BOOLEAN" -> Expr.Literal(
                AttributeType.BOOLEAN,
                TypedValue.Bool(
                    (value as? JsonValue.Bool)?.value
                        ?: throw PackageFormatException(valuePath, "kein Wahrheitswert"),
                ),
            )
            "INTEGER" -> Expr.Literal(AttributeType.INTEGER, NumericExpressions.integerLiteral(
                strValue(value, valuePath), valuePath,
            ))
            "UUID" -> {
                val text = strValue(value, valuePath)
                if (!UUID_FORM.matches(text)) {
                    throw PackageFormatException(valuePath, "keine UUID in Kleinschreibung")
                }
                Expr.Literal(AttributeType.UUID, TypedValue.Text(text))
            }
            "DECIMAL" -> Expr.DecimalLiteral(NumericExpressions.decimalLiteral(
                strValue(value, valuePath), valuePath,
            ))
            "DATETIME" -> Expr.DateTimeLiteral(policyDateTime(strValue(value, valuePath), valuePath))
            "DATE" -> Expr.DateLiteral(DateExpressions.dateLiteral(strValue(value, valuePath), valuePath))
            "ENUM" -> Expr.EnumLiteral(TypedValue.Text(strValue(value, valuePath)))
            else -> throw PackageFormatException(typePath, "unbekannter Typ")
        }

    private fun listLiteral(type: String, value: JsonValue, path: String): Expr.ListLiteral {
        val elementType = CollectionExpressions.scalarTypes.firstOrNull { type == "LIST<$it>" }
            ?: throw PackageFormatException("$path.type", "unbekannter Typ")
        val items = arr(value, "$path.value").mapIndexed { index, element ->
            literalValue(scalarLiteral(elementType.name, element, "$path.value[$index]", "$path.type"))
        }
        return Expr.ListLiteral(ExpressionCollection(elementType, items))
    }

    private fun literalValue(expression: Expr): ObjectValue = when (expression) {
        is Expr.Literal -> expression.value
        is Expr.DecimalLiteral -> expression.value
        is Expr.DateTimeLiteral -> expression.value
        is Expr.DateLiteral -> expression.value
        is Expr.EnumLiteral -> expression.value
        else -> error("kein Skalarliteral")
    }

    fun policyDateTime(text: String, path: String): ObjectValue.DateTime {
        if (!POLICY_DATETIME.matches(text) || text.startsWith("0000")) {
            throw PackageFormatException(path, "kein UTC-Zeitpunkt mit höchstens sechs Nachkommastellen")
        }
        val instant = try {
            LocalDateTime.parse(text.removeSuffix("Z")).toInstant(ZoneOffset.UTC)
        } catch (_: DateTimeParseException) {
            throw PackageFormatException(path, "ungültiger UTC-Zeitpunkt")
        }
        return ObjectValue.DateTime(instant)
    }

    /** Prozessdefinition nach SPEC-462 in der Teilmenge des Wegs; Sprünge nennen einen späteren Schritt oder `END`. */
    private fun process(json: JsonValue, path: String, declarations: ProcessDeclarations?): ProcessDefinition {
        val fields = obj(json, path)
        known(fields, setOf("id", "trigger", "steps", "retryPolicy", "timeoutPolicy"), path)
        val id = str(fields, "id", path).also { matches(it, RULE_ID, "$path.id") }
        val trigger = trigger(fields, path, declarations)
        val priorRules = mutableSetOf<String>()
        val steps = arr(fields["steps"] ?: throw PackageFormatException("$path.steps", "fehlt"), "$path.steps")
            .mapIndexed { index, item ->
                val current = step(item, "$path.steps[$index]", declarations, priorRules)
                if (current is Step.EvaluateRule) priorRules.add(current.stepId)
                current
            }
        if (steps.isEmpty()) throw PackageFormatException("$path.steps", "leer")
        steps.groupBy { it.stepId }.filterValues { it.size > 1 }.keys.firstOrNull()?.let {
            throw PackageFormatException("$path.steps", "stepId $it ist doppelt")
        }
        steps.forEachIndexed { index, step -> checkJumps(steps, index, step, path) }
        if (declarations != null && trigger.eventType == OBJECT_CHANGED) {
            steps.forEachIndexed { index, step ->
                if (step is Step.ApplyCommand && declarations.command(step.commandType)?.candidate != true) {
                    throw PackageFormatException("$path.steps[$index].commandType", "kein Kandidaten-Handler gebunden")
                }
            }
        }
        val maxAttempts = fields["retryPolicy"]?.let { policy ->
            val policyPath = "$path.retryPolicy"
            known(obj(policy, policyPath), setOf("maxAttempts"), policyPath)
            bounded(str(obj(policy, policyPath), "maxAttempts", policyPath), 1L..100L, "$policyPath.maxAttempts")
                .toInt()
        }
        val stepTimeout = fields["timeoutPolicy"]?.let { policy ->
            val policyPath = "$path.timeoutPolicy"
            known(obj(policy, policyPath), setOf("stepTimeoutSeconds"), policyPath)
            bounded(
                str(obj(policy, policyPath), "stepTimeoutSeconds", policyPath),
                1L..86_400L,
                "$policyPath.stepTimeoutSeconds",
            )
        }
        return ProcessDefinition(id, trigger, steps, maxAttempts, stepTimeout)
    }

    private fun trigger(fields: Map<String, JsonValue>, path: String, declarations: ProcessDeclarations?): Trigger {
        val triggerPath = "$path.trigger"
        val trigger = obj(fields["trigger"] ?: throw PackageFormatException(triggerPath, "fehlt"), triggerPath)
        return when (val type = str(trigger, "eventType", triggerPath)) {
            OBJECT_CHANGED -> objectChangedTrigger(trigger, triggerPath)
            RELATION_CHANGED -> relationChangedTrigger(trigger, triggerPath)
            else -> FrameworkEvent.of(type)?.let { frameworkTrigger(trigger, triggerPath, it, declarations) }
                ?: declaredTrigger(trigger, triggerPath, type, declarations,
                    trigger["typeId"]?.let { strValue(it, "$triggerPath.typeId") })
        }
    }

    private fun objectChangedTrigger(fields: Map<String, JsonValue>, path: String): Trigger {
        known(fields, setOf("eventType", "typeId", "change"), path)
        val typeId = str(fields, "typeId", path).also { matches(it, IDENTIFIER, "$path.typeId") }
        val change = fields["change"]?.let { strValue(it, "$path.change") }
        if (change != null && change !in CHANGES)
            throw PackageFormatException("$path.change", "unbekannte Änderung")
        return Trigger(OBJECT_CHANGED, typeId, change)
    }

    private fun relationChangedTrigger(fields: Map<String, JsonValue>, path: String): Trigger {
        known(fields, setOf("eventType", "relationTypeId", "change"), path)
        val relationTypeId = fields["relationTypeId"]?.let { strValue(it, "$path.relationTypeId") }
            ?.also { matches(it, IDENTIFIER, "$path.relationTypeId") }
        val change = fields["change"]?.let { strValue(it, "$path.change") }
        if (change != null && change !in RELATION_CHANGES)
            throw PackageFormatException("$path.change", "unbekannte Änderung")
        return Trigger(RELATION_CHANGED, null, change, relationTypeId)
    }

    private fun frameworkTrigger(
        fields: Map<String, JsonValue>, path: String, event: FrameworkEvent, declarations: ProcessDeclarations?,
    ): Trigger {
        known(fields, setOf("eventType", "typeId"), path)
        if (declarations != null && !declarations.emitsFrameworkEvent(event.type)) {
            throw PackageFormatException("$path.eventType", "Erzeugermodul ist nicht eingebunden")
        }
        val filter = fields["typeId"]?.let { strValue(it, "$path.typeId") }
        if (filter != null && filter != event.subjectType) {
            throw PackageFormatException("$path.typeId", "kein passender Objekttyp")
        }
        return Trigger(event.type, event.subjectType, null, implicitType = filter == null && event.subjectType != null)
    }

    /** Jeder Sprung des Schritts [step] an Stelle [index] nennt einen späteren Schritt oder `END`. */
    private fun checkJumps(steps: List<Step>, index: Int, step: Step, path: String) {
        val later = steps.drop(index + 1).map { it.stepId }.toSet() + ProcessDefinition.END
        val targets = when (step) {
            is Step.EvaluateRule -> listOfNotNull(step.next)
            is Step.ApplyCommand -> listOfNotNull(step.next)
            is Step.WaitForEvent -> listOfNotNull(step.next)
            is Step.WaitForTimer -> listOfNotNull(step.next)
            is Step.EmitEvent -> listOfNotNull(step.next)
            is Step.Branch -> {
                val on = steps.take(index).firstOrNull { it.stepId == step.on }
                if (on !is Step.EvaluateRule)
                    throw PackageFormatException("$path.steps[$index].on", "kein früheres EVALUATE_RULE")
                listOf(step.then, step.otherwise)
            }
        }
        targets.firstOrNull { it !in later }?.let {
            throw PackageFormatException("$path.steps[$index]", "Sprung auf $it ist kein späterer Schritt")
        }
    }

    private fun step(
        json: JsonValue, path: String, declarations: ProcessDeclarations?, priorRules: Set<String>,
    ): Step {
        val fields = obj(json, path)
        val stepId = str(fields, "stepId", path).also { matches(it, RULE_ID, "$path.stepId") }
        val next = fields["next"]?.let { strValue(it, "$path.next") }
        return when (val type = str(fields, "type", path)) {
            "EVALUATE_RULE" -> {
                known(fields, setOf("stepId", "type", "next", "ruleId"), path)
                Step.EvaluateRule(
                    stepId,
                    next,
                    str(fields, "ruleId", path).also { matches(it, RULE_ID, "$path.ruleId") },
                )
            }
            "BRANCH" -> {
                known(fields, setOf("stepId", "type", "on", "then", "otherwise"), path)
                Step.Branch(stepId, str(fields, "on", path), str(fields, "then", path), str(fields, "otherwise", path))
            }
            "APPLY_COMMAND" -> commandStep(fields, path, stepId, next, declarations, priorRules)
            "WAIT_FOR_EVENT" -> waitForEvent(fields, path, stepId, next, declarations)
            "WAIT_FOR_TIMER" -> {
                known(fields, setOf("stepId", "type", "next", "durationSeconds"), path)
                Step.WaitForTimer(stepId, next, waitSeconds(fields, "durationSeconds", path))
            }

            "EMIT_EVENT" -> emitEvent(fields, path, stepId, next, declarations)
            "INVOKE_ACTIVITY" ->
                throw PackageFormatException("$path.type", "$type ist auf diesem Weg nicht unterstützt")
            else -> throw PackageFormatException("$path.type", "unbekannter Step-Typ")
        }
    }

    private fun waitForEvent(
        fields: Map<String, JsonValue>, path: String, stepId: String, next: String?, declarations: ProcessDeclarations?,
    ): Step.WaitForEvent {
        known(fields, setOf("stepId", "type", "next", "eventType", "change", "timeoutSeconds"), path)
        val type = str(fields, "eventType", path)
        val change = fields["change"]?.let { strValue(it, "$path.change") }
        val hasChange = type == OBJECT_CHANGED || type == RELATION_CHANGED
        if (type.isBlank() || (!hasChange && declarations?.acceptsWait(type) == false)) {
            throw PackageFormatException("$path.eventType", "unbekannter Ereignistyp")
        }
        if (change != null && (!hasChange || change !in CHANGES || (type != OBJECT_CHANGED && change == "UPDATED"))) {
            throw PackageFormatException("$path.change", "unbekannte Änderung des Ereignistyps")
        }
        return Step.WaitForEvent(stepId, next, type, change, waitSeconds(fields, "timeoutSeconds", path))
    }

    /** `EMIT_EVENT` nennt allein einen deklarierten Typ (SPEC-005 Nr. 5 b)); ohne [declarations] gilt die Struktur. */
    private fun emitEvent(
        fields: Map<String, JsonValue>, path: String, stepId: String, next: String?, declarations: ProcessDeclarations?,
    ): Step.EmitEvent {
        known(fields, setOf("stepId", "type", "next", "eventType"), path)
        val type = str(fields, "eventType", path)
        if (type.isBlank() || declarations?.eventTypes?.none { it.type == type && it.declared } == true) {
            throw PackageFormatException("$path.eventType", "kein deklarierter Ereignistyp")
        }
        return Step.EmitEvent(stepId, next, type)
    }

    private fun waitSeconds(fields: Map<String, JsonValue>, name: String, path: String): Long =
        bounded(str(fields, name, path), 1L..315_360_000L, "$path.$name")

    private fun commandStep(
        fields: Map<String, JsonValue>, path: String, stepId: String, next: String?, declarations: ProcessDeclarations?,
        priorRules: Set<String>,
    ): Step.ApplyCommand {
        known(fields, setOf("stepId", "type", "next", "commandType", "fields"), path)
        val commandType = str(fields, "commandType", path)
        val all = obj(fields["fields"] ?: throw PackageFormatException("$path.fields", "fehlt"), "$path.fields")
        val properties = properties(all, commandType, "$path.fields")
        val values = all - PROPERTIES
        if (declarations != null) {
            val command = declarations.command(commandType)
                ?: throw PackageFormatException("$path.commandType", "kein Befehl dieses Wegs")
            values.keys.firstOrNull { name -> command.fields.none { it.name == name } }?.let {
                throw PackageFormatException("$path.fields.$it", "kein Feld von $commandType")
            }
            command.fields.firstOrNull { it.required && it.name !in values.keys }?.let {
                throw PackageFormatException("$path.fields.${it.name}", "fehlt")
            }
        }
        fun field(name: String, value: JsonValue) = boundedRelationExpression(value, "$path.fields.$name", priorRules)
        val read = values.mapValues { (name, value) -> field(name, value) } +
            properties.entries.associate { (attributeId, value) ->
                matches(attributeId, ATTRIBUTE_ID, "$path.fields.$PROPERTIES.$attributeId")
                "$PROPERTIES.$attributeId" to field("$PROPERTIES.$attributeId", value)
            }
        return Step.ApplyCommand(stepId, next, commandType, read)
    }

    /** Ein Regelausdruck oder Befehlsfeld mit Pfad unter der gemeinsamen Ausdruckstiefengrenze (SPEC-460 Nr. 11). */
    private fun boundedRelationExpression(json: JsonValue, path: String, priorRules: Set<String>? = null): Expr {
        val expression = expr(json, path, priorRules = priorRules)
        if (depth(expression) > MAX_EXPRESSION_DEPTH) {
            throw PackageFormatException(path, "tiefer als MAX_EXPRESSION_DEPTH")
        }
        return expression
    }

    /**
     * `properties` eines Objektbefehls (SPEC-401 Nr. 1 e), SPEC-462 Nr. 4): bei [OBJECT_COMMANDS] Pflicht und mit
     * mindestens einem Attribut, bei jedem anderen Befehl kein Feld.
     */
    private fun properties(
        values: Map<String, JsonValue>, commandType: String, path: String,
    ): Map<String, JsonValue> {
        val json = values[PROPERTIES]
        if (commandType !in OBJECT_COMMANDS) {
            if (json != null) throw PackageFormatException("$path.$PROPERTIES", "kein Feld von $commandType")
            return emptyMap()
        }
        val properties = obj(json ?: throw PackageFormatException("$path.$PROPERTIES", "fehlt"), "$path.$PROPERTIES")
        if (properties.isEmpty()) throw PackageFormatException("$path.$PROPERTIES", "nennt kein Attribut")
        return properties
    }

    private fun bounded(text: String, range: LongRange, path: String): Long =
        text.takeIf { COUNT.matches(it) }?.toLong()?.takeIf { it in range }
            ?: throw PackageFormatException(path, "nicht zwischen ${range.first} und ${range.last}")

    /** Tiefe nach SPEC-460 Nr. 11: 1 plus Argumenttiefe oder die Zahl der Relationsschritte bei `attr`. */
    fun depth(expr: Expr): Int = when (expr) {
        is Expr.Literal, is Expr.DecimalLiteral, is Expr.DateTimeLiteral, is Expr.DateLiteral,
        is Expr.EnumLiteral, is Expr.ListLiteral, is Expr.Result -> 1
        is Expr.Attr -> 1 + expr.path.size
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

    private fun matches(value: String, form: Regex, path: String) {
        if (!form.matches(value)) throw PackageFormatException(path, "hat nicht die verlangte Form")
    }
}

/** Eine abgewiesene Regel nennt neben dem Feldpfad auch ihre Kennung. */
private inline fun namedRule(ruleId: String, read: () -> Rule): Rule = try {
    read()
} catch (failure: PackageFormatException) {
    throw PackageFormatException(failure.path, "$ruleId: ${failure.reason}", operation = failure.operation)
}

/** Ein Verstoß in [block] liegt in einer Prozessdefinition. */
private fun <T> invalidProcess(block: () -> T): T = try {
    block()
} catch (failure: PackageFormatException) {
    if (failure.processDefinition) throw failure
    throw PackageFormatException(
        failure.path, failure.reason, processDefinition = true, operation = failure.operation,
    )
}


private fun known(fields: Map<String, JsonValue>, allowed: Set<String>, path: String) {
    fields.keys.firstOrNull { it !in allowed }
        ?.let { throw PackageFormatException("$path.$it", "unbekanntes Feld") }
}

private fun declaredTrigger(
    fields: Map<String, JsonValue>, path: String, type: String, declarations: ProcessDeclarations?,
    filter: String?,
): Trigger {
    known(fields, setOf("eventType", "typeId"), path)
    if (type.isBlank() || declarations?.eventTypes?.none { it.type == type && it.declared } == true) {
        throw PackageFormatException("$path.eventType", "kein deklarierter Ereignistyp")
    }
    if (filter != null && !RulePackageReader.IDENTIFIER.matches(filter)) {
        throw PackageFormatException("$path.typeId", "hat nicht die verlangte Form")
    }
    return Trigger(type, filter, change = null)
}
