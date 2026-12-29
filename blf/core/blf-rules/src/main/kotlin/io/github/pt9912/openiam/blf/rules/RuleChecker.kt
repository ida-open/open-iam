package io.github.pt9912.openiam.blf.rules

import io.github.pt9912.openiam.blf.api.AttributeRead
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.model.CollectionExpressions
import io.github.pt9912.openiam.blf.model.ExpressionCollection
import io.github.pt9912.openiam.blf.model.DateExpressions
import io.github.pt9912.openiam.blf.model.EnumExpressionType
import io.github.pt9912.openiam.blf.model.DecimalChoices
import io.github.pt9912.openiam.blf.model.Effect
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ManagedTypeIds
import io.github.pt9912.openiam.blf.model.NumericExpressions
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.FrameworkEvent
import io.github.pt9912.openiam.blf.model.Rule
import io.github.pt9912.openiam.blf.model.RulePackage
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.model.RulePackageReader.OBJECT_CHANGED
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.TextExpressions
import io.github.pt9912.openiam.blf.model.Trigger

/** Ein Attribut an einem Typ. */
data class AttributeRef(val typeId: String, val attributeId: String)

/** Eintrag des `dependencyGraph` (SPEC-027); gelesene Attribute tragen den Endtyp und den Pfad je Zugriff. */
data class RuleDependency(
    val packageId: String,
    val ruleId: String,
    val reads: Set<AttributeRef>,
    val writes: AttributeRef,
    val readPaths: Set<AttributeRead> = reads.map { AttributeRead(it.typeId, it.attributeId, emptyList()) }.toSet(),
)

/** Berechnungsgraph, geprüfte Lesewege von `REJECT` und `DECIDE` und die dezimalen Aufrufe nach [DecimalChoices]. */
class CheckedPackage(
    val graph: List<RuleDependency>,
    val decimalChoices: Set<Expr>,
    val validationReads: Map<String, Set<AttributeRead>> = emptyMap(),
    val decisionReads: Map<String, Set<AttributeRead>> = emptyMap(),
)

/**
 * Typprüfung eines Pakets gegen die Snapshots (SPEC-460 Nr. 5, SPEC-461 Nr. 2, SPEC-463 Nr. 1 b) und Nr. 5) und
 * Prüfung der Abhängigkeiten (SPEC-461 Nr. 2 a) und b)). Ein Verstoß ist [BlfException] mit `RULE_PACKAGE_REJECTED`
 * bzw. `RULE_CYCLE_DETECTED`; die Meldung nennt Paket, Regel und Ausdruckspfad, keinen Wert. Eine Regel `DECIDE` führt
 * ein `when` vom Typ `BOOLEAN` und steht nicht im Berechnungsgraphen (SPEC-461 Nr. 4). Eine Regel `REJECT`
 * hat einen nicht verwalteten Typ und liest keine berechneten Attribute (SPEC-461 Nr. 3 und Nr. 3 f)).
 *
 * Der Wert eines Attributs mit `pseudonymization` ungleich `NONE` steht in jedem Ausdruck allein in `exists`, `isNull`
 * und in `eq` bzw. `ne` mit demselben Attribut (SPEC-238 Nr. 1, SPEC-186 Nr. 5); über einen einfachen Relationspfad
 * allein im Wert eines berechneten Attributs.
 *
 * Prozessdefinitionen (SPEC-462 Nr. 2 bis 4, SPEC-005 Nr. 2): Ein am Auslöser genannter Typ gehört zu
 * `schemaRefs`. Bei `RelationChanged.v2` gilt der Quelltyp der Relationsart. Steht der Typ nicht fest, führt die
 * Definition kein `EVALUATE_RULE`, und kein Feld liest `resource` (Nr. 2 b)). Die Komposition nennt die
 * Ereignistypen der eingebundenen Module. `EVALUATE_RULE` nennt eine Regel `DECIDE`
 * desselben Pakets zu diesem Typ, und jedes Feld eines Befehls
 * hat über das auslösende Objekt den Typ, den die `ProcessDeclarations` nennen. Bei `CREATE_OBJECT` und `UPDATE_OBJECT`
 * nennt `properties` allein nicht berechnete Attribute des Typs `typeId` mit passendem Typ (SPEC-401 Nr. 1 e)). Ein
 * Verstoß ist `PROCESS_DEFINITION_INVALID`.
 */
object RuleChecker {
    /** Typ eines Ausdrucks; [protectedAttribute] ist das pseudonymisierte Attribut, dessen Wert er weitergibt. */
    private data class ValueType(
        val type: DataType, val elementType: DataType? = null, val enumeration: EnumExpressionType? = null,
        val protectedAttribute: AttributeRef? = null,
    )

    private val boolean = ValueType(DataType.BOOLEAN)
    private val decimal = ValueType(DataType.DECIMAL)
    private val listElements = CollectionExpressions.scalarTypes
    private const val TYPE_ID = "typeId"
    private const val PROTECTED_USE = "unzulässige Verwendung eines pseudonymisierten Attributs"
    private const val PROPERTY_PREFIX = "${RulePackageReader.PROPERTIES}."

    /** Prüft Typen und Zyklen innerhalb des Pakets und liefert seinen `dependencyGraph`. */
    fun check(
        pkg: RulePackage,
        snapshots: (String) -> SchemaSnapshot?,
        declarations: ProcessDeclarations?,
    ): List<RuleDependency> = checkTyped(pkg, snapshots, declarations).graph

    /** Prüft wie [check] und liefert dazu die Aufrufe `if` und `coalesce` vom Typ `DECIMAL`. */
    fun checkTyped(
        pkg: RulePackage,
        snapshots: (String) -> SchemaSnapshot?,
        declarations: ProcessDeclarations?,
    ): CheckedPackage {
        val choices = DecimalChoices.set()
        val decisionReads = linkedMapOf<String, Set<AttributeRead>>()
        val validationReads = linkedMapOf<String, Set<AttributeRead>>()
        val graph = pkg.rules.mapIndexedNotNull { index, rule ->
            val path = "$.rules[$index]"
            if (rule.typeId !in pkg.schemaRefs) reject(pkg, rule.ruleId, "$path.typeId", "fehlt in schemaRefs")
            val snapshot = snapshots(rule.typeId) ?: reject(pkg, rule.ruleId, "$path.typeId", "kein registrierter Typ")
            when (val effect = rule.effect) {
                is Effect.Decide -> {
                    rule.condition?.let { condition ->
                        val reads = linkedSetOf<AttributeRead>()
                        decisionReads[rule.ruleId] = reads
                        val type = resultType(condition, snapshot, snapshots, reads, choices) { at, reason ->
                            reject(pkg, rule.ruleId, "$path.when$at", reason)
                        }
                        if (type != boolean) reject(pkg, rule.ruleId, "$path.when", "nicht BOOLEAN")
                    }
                    null
                }
                is Effect.Reject -> {
                    validationReads[rule.ruleId] = validationCondition(pkg, rule, path, snapshot, snapshots, choices)
                    null
                }
                is Effect.SetCalculated -> {
                    val target = snapshot.propertyDefinitions.firstOrNull { it.attributeId == effect.attributeId }
                    if (target == null || !target.calculated) {
                        reject(pkg, rule.ruleId, "$path.effect.attributeId", "kein @Calculated-Attribut des Typs")
                    }
                    val reads = mutableSetOf<AttributeRead>()
                    val type = resultType(
                        effect.value, snapshot, snapshots, reads, choices,
                    ) { at, why ->
                        reject(pkg, rule.ruleId, "$path.effect.value$at", why)
                    }
                    if (!assignable(type, propertyType(snapshot.typeId, target))) {
                        reject(pkg, rule.ruleId, "$path.effect.value", "Typ passt nicht zum Attribut")
                    }
                    RuleDependency(
                        pkg.packageId, rule.ruleId, reads.map { AttributeRef(it.typeId, it.attributeId) }.toSet(),
                        AttributeRef(rule.typeId, effect.attributeId), reads,
                    )
                }
            }
        }
        pkg.schemaRefs.firstOrNull { snapshots(it) == null }
            ?.let { reject(pkg, null, "$.schemaRefs", "kein registrierter Typ $it") }
        if (declarations != null) {
            pkg.processes.forEachIndexed { index, process ->
                checkProcess(pkg, process, "$.processes[$index]", snapshots, declarations, choices)
            }
        }
        checkTogether(graph)
        DeclaredEventCycles.check(pkg, emptyList())
        return CheckedPackage(graph, choices, validationReads.toMap(), decisionReads.toMap())
    }

    private fun validationCondition(
        pkg: RulePackage, rule: Rule, path: String, snapshot: SchemaSnapshot,
        snapshots: (String) -> SchemaSnapshot?, choices: MutableSet<Expr>,
    ): Set<AttributeRead> {
        if (rule.typeId in ManagedTypeIds.all) {
            reject(pkg, rule.ruleId, "$path.typeId", "verwalteter Typ")
        }
        val reads = linkedSetOf<AttributeRead>()
        rule.condition?.let { condition ->
            val type = resultType(condition, snapshot, snapshots, reads, choices, use = Use.VALIDATION) { at, reason ->
                reject(pkg, rule.ruleId, "$path.when$at", reason)
            }
            if (type != boolean) reject(pkg, rule.ruleId, "$path.when", "nicht BOOLEAN")
        }
        return reads.toSet()
    }

    /** Sobald ein erreichbarer Branch zurückkehren kann, bleibt seine Fortsetzung frei von CREATE_OBJECT. */
    fun checkCreationPaths(pkg: RulePackage) {
        pkg.processes.forEachIndexed { index, definition ->
            if (definition.trigger.eventType == OBJECT_CHANGED) {
                val step = firstCreateAfterBranch(definition.steps)
                if (step != null) {
                    throw BlfException(
                        ErrorCode.PROCESS_DEFINITION_INVALID,
                        "${pkg.packageId}/${definition.id} $.processes[$index].steps[$step].commandType: " +
                            "CREATE_OBJECT ist von einem Branch-Ziel erreichbar",
                    )
                }
            }
        }
    }

    /** Das ausdrückliche Ziel eines Schritts ohne Verzweigung und ohne Befehl. */
    private fun explicitNext(step: Step): String? = when (step) {
        is Step.EvaluateRule -> step.next
        is Step.WaitForEvent -> step.next
        is Step.WaitForTimer -> step.next
        is Step.EmitEvent -> step.next
        is Step.Branch, is Step.ApplyCommand -> null
    }

    private fun firstCreateAfterBranch(steps: List<Step>): Int? {
        val reachable = mutableMapOf(steps.first().stepId to false)
        for ((index, step) in steps.withIndex()) {
            val afterBranch = reachable[step.stepId] ?: continue
            val explicitNext = when (step) {
                is Step.Branch -> {
                    reachable[step.then] = true
                    reachable[step.otherwise] = true
                    continue
                }
                is Step.ApplyCommand -> {
                    if (afterBranch && step.commandType == "CREATE_OBJECT") return index
                    step.next
                }
                is Step.EvaluateRule, is Step.WaitForEvent, is Step.WaitForTimer, is Step.EmitEvent ->
                    explicitNext(step)
            }
            val next = explicitNext ?: steps.getOrNull(index + 1)?.stepId ?: ProcessDefinition.END
            reachable[next] = afterBranch || reachable[next] == true
        }
        return null
    }

    private fun assignable(actual: ValueType, target: ValueType): Boolean =
        actual == target || actual.type == DataType.INTEGER && target.type == DataType.DECIMAL ||
            target.type == DataType.ENUM && compatibleEnum(actual, target)

    private fun compatibleEnum(left: ValueType, right: ValueType): Boolean {
        if (left.type != DataType.ENUM || right.type != DataType.ENUM) return false
        val domain = right.enumeration ?: return false
        return left.enumeration?.common(domain)?.attribute != null
    }

    private fun propertyType(typeId: String, declaration: PropertyDefinition): ValueType = ValueType(
        declaration.dataType, declaration.elementType,
        if (declaration.dataType == DataType.ENUM) EnumExpressionType(
            typeId to declaration.attributeId, declaration.enumValues.orEmpty().toSet(),
        ) else null,
    )

    private fun checkProcess(
        pkg: RulePackage,
        process: ProcessDefinition,
        path: String,
        snapshots: (String) -> SchemaSnapshot?,
        declarations: ProcessDeclarations,
        choices: MutableSet<Expr>,
    ) {
        fun invalid(at: String, reason: String): Nothing =
            throw BlfException(ErrorCode.PROCESS_DEFINITION_INVALID, "${pkg.packageId}/${process.id} $at: $reason")
        val trigger = process.trigger
        FrameworkEvent.of(trigger.eventType)?.let { event ->
            checkFrameworkTrigger(trigger, event, declarations) { field, reason ->
                invalid("$path.trigger.$field", reason)
            }
        }
        val snapshot = subjectType(pkg, trigger, snapshots) { field, reason -> invalid("$path.trigger.$field", reason) }
        process.steps.forEachIndexed { index, step ->
            val stepPath = "$path.steps[$index]"
            when (step) {
                is Step.EvaluateRule -> {
                    val rule: Rule? = pkg.rules.firstOrNull { it.ruleId == step.ruleId }
                    if (rule == null || rule.effect !is Effect.Decide || rule.typeId != snapshot?.typeId) {
                        invalid("$stepPath.ruleId", "keine Regel DECIDE des Pakets zum Typ des Auslösers")
                    }
                }
                is Step.ApplyCommand -> {
                    val (props, fields) = step.fields.entries.partition { it.key.startsWith(PROPERTY_PREFIX) }
                    fields.forEach { (name, expr) ->
                        val type = resultType(expr, snapshot, snapshots, mutableSetOf(), choices) { exprPath, reason ->
                            invalid("$stepPath.fields.$name$exprPath", reason)
                        }
                        checkField(step, name, expr, type, declarations) { invalid("$stepPath.fields.$name", it) }
                    }
                    if (step.commandType in RulePackageReader.OBJECT_COMMANDS) {
                        val at = "$stepPath.fields."
                        checkProperties(pkg, step, props, snapshot, snapshots, choices) { f, w -> invalid(at + f, w) }
                    }
                }
                is Step.Branch, is Step.WaitForEvent, is Step.WaitForTimer, is Step.EmitEvent -> Unit
            }
        }
    }

    /** Ein Feld hat den deklarierten Typ; die Relationsart ist ein Literal `TEXT` (SPEC-462 Nr. 4). */
    private fun checkField(
        step: Step.ApplyCommand, name: String, expr: Expr, type: ValueType, declarations: ProcessDeclarations,
        invalid: (String) -> Nothing,
    ) {
        val declared = declarations.command(step.commandType)?.fields?.firstOrNull { it.name == name }?.type
            ?: invalid("kein Feld von ${step.commandType}")
        if (type != ValueType(DataType.valueOf(declared.name))) invalid("nicht $declared")
        if (name == "relationTypeId" && (expr !is Expr.Literal || type.type != DataType.TEXT)) {
            invalid("kein Literal TEXT")
        }
    }

    /**
     * Snapshot des Objekttyps, den der Auslöser festlegt (SPEC-462 Nr. 2 b)): `typeId` oder der Quelltyp von
     * `relationTypeId`. Ein fester Typ ohne explizites `typeId` braucht keinen eigenen Eintrag in `schemaRefs`.
     */
    private fun subjectType(
        pkg: RulePackage, trigger: Trigger, snapshots: (String) -> SchemaSnapshot?,
        invalid: (String, String) -> Nothing,
    ): SchemaSnapshot? {
        val typeId = trigger.typeId
        if (typeId != null) {
            if (trigger.implicitType) return snapshots(typeId)
            if (typeId !in pkg.schemaRefs) invalid("typeId", "fehlt in schemaRefs")
            return snapshots(typeId) ?: invalid("typeId", "kein registrierter Typ")
        }
        val relationTypeId = trigger.relationTypeId ?: return null
        return pkg.schemaRefs.firstNotNullOfOrNull { ref ->
            snapshots(ref)?.takeIf { type -> type.relationDefinitions.any { it.relationId == relationTypeId } }
        } ?: invalid("relationTypeId", "keine Relationsart eines Typs aus schemaRefs")
    }

    /** Wirft den ersten Fehler aus [propertyError] über [invalid]. */
    private fun checkProperties(
        pkg: RulePackage, step: Step.ApplyCommand, props: List<Map.Entry<String, Expr>>, subject: SchemaSnapshot?,
        snapshots: (String) -> SchemaSnapshot?, choices: MutableSet<Expr>, invalid: (String, String) -> Nothing,
    ) {
        propertyError(pkg, step, props, subject, snapshots, choices, invalid)?.let { (at, why) -> invalid(at, why) }
    }

    /**
     * Der erste Fehler der Attribute aus `properties` eines Objektbefehls als Feld und Grund, sonst `null`
     * (SPEC-401 Nr. 1 e)). `typeId` ist ein Literal `TEXT` (SPEC-462 Nr. 4) eines Typs aus `schemaRefs` (SPEC-463
     * Nr. 1 b)); registriert ist jeder Typ aus `schemaRefs`, das prüft das Paket vor den Prozessen. Jedes Attribut ist
     * ein nicht berechnetes Attribut dieses Typs, und der Typ des Ausdrucks über das auslösende Objekt ist der des
     * Attributs, `INTEGER` auch für `DECIMAL` (SPEC-461 Nr. 2). Einen Fehler im Ausdruck selbst meldet [invalid].
     */
    private fun propertyError(
        pkg: RulePackage, step: Step.ApplyCommand, properties: List<Map.Entry<String, Expr>>, subject: SchemaSnapshot?,
        snapshots: (String) -> SchemaSnapshot?, choices: MutableSet<Expr>, invalid: (String, String) -> Nothing,
    ): Pair<String, String>? {
        val typeId = ((step.fields[TYPE_ID] as? Expr.Literal)?.value as? TypedValue.Text)?.value
            ?: return TYPE_ID to "kein Literal TEXT"
        if (typeId !in pkg.schemaRefs) return TYPE_ID to "fehlt in schemaRefs"
        val target = checkNotNull(snapshots(typeId))
        for ((name, expr) in properties) {
            val attributeId = name.removePrefix(PROPERTY_PREFIX)
            val declaration = target.propertyDefinitions.firstOrNull { it.attributeId == attributeId }
                ?: return name to "kein Attribut des Typs ${target.typeId}"
            if (declaration.calculated) return name to "berechnetes Attribut"
            val type = resultType(expr, subject, snapshots, mutableSetOf(), choices) { at, why ->
                invalid("$name$at", why)
            }
            if (!assignable(type, propertyType(typeId, declaration))) {
                return name to "Typ passt nicht zum Attribut"
            }
        }
        return null
    }

    private fun checkFrameworkTrigger(
        trigger: Trigger, event: FrameworkEvent, declarations: ProcessDeclarations,
        invalid: (String, String) -> Nothing,
    ) {
        if (!declarations.emitsFrameworkEvent(trigger.eventType)) {
            invalid("eventType", "Erzeugermodul ist nicht eingebunden")
        }
        if (trigger.typeId != event.subjectType) invalid("typeId", "kein passender Objekttyp")
        if (trigger.relationTypeId != null) invalid("relationTypeId", "keine Relationsart für dieses Ereignis")
        if (trigger.change != null) invalid("change", "kein Änderungsfilter für dieses Ereignis")
    }

    /**
     * Prüft die Regeln aller aktiven Stände eines Mandanten zusammen (SPEC-461 Nr. 2 a)): höchstens eine Regel je
     * berechnetem Attribut und ein zyklenfreier Graph.
     */
    fun checkTogether(graph: List<RuleDependency>) {
        graph.groupBy { it.writes }.values.firstOrNull { it.size > 1 }?.let { writers ->
            val second = writers[1]
            throw BlfException(
                ErrorCode.RULE_PACKAGE_REJECTED,
                "${second.packageId}/${second.ruleId}: ${second.writes.typeId}.${second.writes.attributeId} hat " +
                    "schon eine Regel",
            )
        }
        val byWrite = graph.associateBy { it.writes }
        val state = mutableMapOf<AttributeRef, Boolean>()
        fun visit(node: RuleDependency) {
            when (state[node.writes]) {
                true -> return
                false -> throw BlfException(
                    ErrorCode.RULE_CYCLE_DETECTED,
                    "${node.packageId}/${node.ruleId}: zyklische Abhängigkeit",
                )
                null -> Unit
            }
            state[node.writes] = false
            node.reads.mapNotNull(byWrite::get).forEach(::visit)
            state[node.writes] = true
        }
        graph.sortedWith(compareBy({ it.packageId }, { it.ruleId })).forEach(::visit)
    }

    private enum class Use { GENERAL, VALIDATION }

    /** Typ eines ganzen Ausdrucks wie [typeOf]; sein Ergebnis ist nie der Wert eines pseudonymisierten Attributs. */
    private fun resultType(
        expr: Expr,
        snapshot: SchemaSnapshot?,
        snapshots: (String) -> SchemaSnapshot?,
        reads: MutableSet<AttributeRead>,
        choices: MutableSet<Expr>,
        use: Use = Use.GENERAL,
        fail: (String, String) -> Nothing,
    ): ValueType {
        val type = typeOf(expr, snapshot, snapshots, reads, choices, use, fail)
        if (type.protectedAttribute != null) fail("", PROTECTED_USE)
        return type
    }

    /**
     * Typ eines Ausdrucks nach SPEC-460 Nr. 5 und 6 in der gelesenen Teilmenge; [reads] sammelt die gelesenen
     * Attribute, [choices] die Aufrufe `if` und `coalesce` vom Typ `DECIMAL`. Ohne [snapshot] steht der Typ von
     * `resource` nicht fest, und jeder `attr`-Knoten ist ein Verstoß. Bei einer Validierung ist es auch jeder, der ein
     * berechnetes Attribut nennt (SPEC-461 Nr. 3 f)).
     */
    private fun typeOf(
        expr: Expr,
        snapshot: SchemaSnapshot?,
        snapshots: (String) -> SchemaSnapshot?,
        reads: MutableSet<AttributeRead>,
        choices: MutableSet<Expr>,
        use: Use = Use.GENERAL,
        fail: (String, String) -> Nothing,
    ): ValueType {
        fun args(call: Expr.Call): List<ValueType> {
            val types = call.args.mapIndexed { index, arg ->
                typeOf(arg, snapshot, snapshots, reads, choices, use) { p, r -> fail(".args[$index]$p", r) }
            }
            validateProtectedArguments(call.op, types, fail)
            return types
        }

        return when (expr) {
            is Expr.Literal -> ValueType(DataType.valueOf(expr.type.name))
            is Expr.DecimalLiteral -> ValueType(DataType.DECIMAL)
            is Expr.DateTimeLiteral -> ValueType(DataType.DATETIME)
            is Expr.DateLiteral -> ValueType(DataType.DATE)
            is Expr.EnumLiteral -> ValueType(DataType.ENUM, enumeration = EnumExpressionType(null,
                literals = setOf(expr.value.value)))
            is Expr.ListLiteral -> listType(expr.value)
            is Expr.Attr -> {
                val start = snapshot ?: fail("", "der Auslöser legt keinen Objekttyp fest")
                attrType(expr, start, snapshots, reads, use, fail)
            }
            is Expr.Call -> callType(expr, { args(expr) }, fail).also { type ->
                if (expr.op in DecimalChoices.OPERATIONS && type == decimal) choices.add(expr)
            }
        }
    }

    /** Geschützte Werte stehen allein in `exists`, `isNull` und in `eq` bzw. `ne` mit demselben Attribut. */
    private fun validateProtectedArguments(op: String, types: List<ValueType>, fail: (String, String) -> Nothing) {
        if (op == "exists" || op == "isNull") return
        types.forEachIndexed { index, type ->
            val attribute = type.protectedAttribute ?: return@forEachIndexed
            if (op != "eq" && op != "ne" || types[1 - index].protectedAttribute != attribute) {
                fail(".args[$index]", PROTECTED_USE)
            }
        }
    }

    private fun attrType(
        expr: Expr.Attr,
        snapshot: SchemaSnapshot,
        snapshots: (String) -> SchemaSnapshot?,
        reads: MutableSet<AttributeRead>,
        use: Use,
        fail: (String, String) -> Nothing,
    ): ValueType {
        var multiple = false
        val end = expr.path.foldIndexed(snapshot) { index, owner, relationId ->
            val at = ".path[$index]"
            val relation = owner.relationDefinitions.firstOrNull { it.relationId == relationId }
                ?: fail(at, "keine deklarierte Relation des Typs ${owner.typeId}")
            multiple = multiple || relation.max != 1
            snapshots(relation.targetTypeId) ?: fail(at, "kein registrierter Zieltyp")
        }
        if (expr.name == Expr.Attr.ID && expr.path.isEmpty()) return ValueType(DataType.UUID)
        val type = attributeValueType(expr, end, use, fail)
        reads += AttributeRead(end.typeId, expr.name, expr.path)
        if (!multiple) return type
        if (type.protectedAttribute != null) fail(".name", PROTECTED_USE)
        if (type.type !in listElements) fail(".name", "Sammlung aus Listen ist kein Ausdruckstyp")
        return ValueType(DataType.LIST, type.type, type.enumeration)
    }

    /** Typ des Attributs [expr] am erreichten Typ [end]. */
    private fun attributeValueType(
        expr: Expr.Attr, end: SchemaSnapshot, use: Use, fail: (String, String) -> Nothing,
    ): ValueType {
        if (expr.name == Expr.Attr.ID) return ValueType(DataType.UUID)
        val declaration = end.propertyDefinitions.firstOrNull { it.attributeId == expr.name }
            ?: fail("", "kein Attribut des Typs")
        if (use == Use.VALIDATION && declaration.calculated) fail(".name", "berechnetes Attribut in einer Validierung")
        val protectedPath = expr.path.isNotEmpty() && declaration.pseudonymization != Pseudonymization.NONE
        if (protectedPath && use == Use.VALIDATION) {
            fail(".name", "pseudonymisiertes Relationsattribut benötigt eine geschützte Auswertung")
        }
        val plain = propertyType(end.typeId, declaration)
        return if (declaration.pseudonymization == Pseudonymization.NONE) plain
        else plain.copy(protectedAttribute = AttributeRef(end.typeId, declaration.attributeId))
    }

    /** Typ eines Aufrufs; [args] wertet die Argumente erst aus, wenn die Operation bekannt ist. */
    private fun callType(
        call: Expr.Call,
        args: () -> List<ValueType>,
        fail: (String, String) -> Nothing,
    ): ValueType = when (call.op) {
        "and", "or", "not" -> allOf(args(), boolean, fail)
        "isNull" -> args().let { boolean }
        "exists" -> existsType(call, args, fail)
        "eq", "ne" -> comparisonType(args(), fail)
        "coalesce" -> coalesceType(args(), fail)
        "if" -> ifType(args(), fail)
        else -> functionType(call, args, fail)
    }

    private fun functionType(
        call: Expr.Call, args: () -> List<ValueType>, fail: (String, String) -> Nothing,
    ): ValueType = when (call.op) {
        in NumericExpressions.ordering -> {
            val types = args()
            val ordered = setOf(DataType.TEXT, DataType.DATE, DataType.DATETIME)
            if (!types.all { NumericExpressions.isNumber(it.type) } &&
                (types[0] != types[1] || types[0].type !in ordered)) {
                fail("", "Vergleich verlangt passende Zahlen, Texte oder Datumswerte")
            }
            boolean
        }
        in CollectionExpressions.operations -> collectionType(call.op, args(), fail)
        in DateExpressions.operations -> ValueType(DateExpressions.resultType(call, args().map { it.type }, fail))
        in TextExpressions.operations -> ValueType(TextExpressions.resultType(call.op, args().map { it.type }, fail))
        in NumericExpressions.arithmetic -> {
            val types = args()
            val elementType = types.singleOrNull()?.elementType
            ValueType(NumericExpressions.resultType(call, types.map { it.type }, elementType, fail))
        }
        else -> fail("", "unbekannte Operation")
    }

    private fun allOf(types: List<ValueType>, expected: ValueType, fail: (String, String) -> Nothing) =
        if (types.all { it == expected }) expected else fail("", "Argument ist nicht ${expected.type}")

    private fun existsType(
        call: Expr.Call,
        args: () -> List<ValueType>,
        fail: (String, String) -> Nothing,
    ): ValueType {
        if (call.args.single() !is Expr.Attr) fail(".args[0]", "exists verlangt einen attr-Knoten")
        args()
        return boolean
    }

    private fun comparisonType(types: List<ValueType>, fail: (String, String) -> Nothing): ValueType {
        val (left, right) = types
        if (left.type == DataType.ENUM || right.type == DataType.ENUM) {
            if (!compatibleEnum(left, right)) fail("", "verschiedene ENUM-Domänen oder fremde Konstante")
        } else if (left != right && !types.all { NumericExpressions.isNumber(it.type) }) {
            fail("", "Argumente verschiedenen Typs")
        }
        if (left.type == DataType.LIST) fail("", "Vergleich verlangt zwei Einzelwerte")
        return boolean
    }

    private fun listType(list: ExpressionCollection): ValueType = ValueType(
        DataType.LIST, list.elementType, if (list.elementType == DataType.ENUM) EnumExpressionType(null,
            literals = list.elements.map { (it as TypedValue.Text).value }.toSet()) else null,
    )

    private fun collectionType(op: String, args: List<ValueType>, fail: (String, String) -> Nothing): ValueType {
        val list = args[if (op == "in") 1 else 0]
        if (list.type != DataType.LIST) fail("", "Sammlung erwartet")
        return when (op) {
            "size" -> ValueType(DataType.INTEGER)
            "isEmpty" -> boolean
            "distinct" -> list
            else -> {
                val item = args[if (op == "in") 0 else 1]
                val element = ValueType(checkNotNull(list.elementType), enumeration = list.enumeration)
                comparisonType(listOf(element, item), fail)
            }
        }
    }

    private fun coalesceType(types: List<ValueType>, fail: (String, String) -> Nothing): ValueType =
        branchType(types) ?: fail("", "Argumente verschiedenen Typs")

    private fun ifType(types: List<ValueType>, fail: (String, String) -> Nothing): ValueType {
        if (types[0] != boolean) fail(".args[0]", "Bedingung ist nicht BOOLEAN")
        return branchType(types.drop(1)) ?: fail("", "Zweige verschiedenen Typs")
    }

    /** Typ gleicher Argumente, bei Zahlen beider Typen der nach [DecimalChoices.numberType]; sonst `null`. */
    private fun branchType(types: List<ValueType>): ValueType? {
        if (types.all { it.enumeration != null && it.type == types.first().type }) {
            val merged = types.map { checkNotNull(it.enumeration) }.reduce { left, right ->
                left.common(right) ?: return null
            }
            return types.first().copy(enumeration = merged)
        }
        return types.toSet().singleOrNull() ?: DecimalChoices.numberType(types.map { it.type })?.let { ValueType(it) }
    }

    private fun reject(pkg: RulePackage, ruleId: String?, path: String, reason: String): Nothing =
        throw BlfException(ErrorCode.RULE_PACKAGE_REJECTED, "${pkg.packageId}/${ruleId ?: "-"} $path: $reason")
}

/**
 * SPEC-005 Nr. 5 d): Eine Kette behält ihr Objekt. Die Suche trägt den ersten festen Typ auch über
 * Definitionen ohne Filter hinweg. An einem gültigen Bestand nimmt jeder neue Kreis eine Kante des Kandidaten.
 */
object DeclaredEventCycles {
    fun check(candidate: RulePackage, others: List<RulePackage>) {
        val listeners = (others.flatMap { it.processes } + candidate.processes).groupBy { it.trigger.eventType }
        candidate.processes.forEachIndexed { index, definition ->
            definition.steps.forEachIndexed { position, step ->
                if (step is Step.EmitEvent && closes(definition.trigger, step.eventType, listeners)) {
                    throw BlfException(
                        ErrorCode.PROCESS_DEFINITION_INVALID,
                        "${candidate.packageId}/${definition.id} $.processes[$index].steps[$position].eventType: " +
                            "Kreis über deklarierte Ereignisse",
                    )
                }
            }
        }
    }

    private fun closes(source: Trigger, start: String, listeners: Map<String, List<ProcessDefinition>>): Boolean {
        val pending = ArrayDeque<Pair<String, String?>>()
        val seen = mutableSetOf<Pair<String, String?>>()
        pending.add(start to source.typeId)
        while (pending.isNotEmpty()) {
            val state = pending.removeFirst()
            if (!seen.add(state)) continue
            val (event, fixed) = state
            if (event == source.eventType) return true
            for (target in listeners[event].orEmpty()) {
                val filter = target.trigger.typeId
                if (fixed != null && filter != null && fixed != filter) continue
                for (step in target.steps) {
                    if (step is Step.EmitEvent) pending.add(step.eventType to (fixed ?: filter))
                }
            }
        }
        return false
    }
}
