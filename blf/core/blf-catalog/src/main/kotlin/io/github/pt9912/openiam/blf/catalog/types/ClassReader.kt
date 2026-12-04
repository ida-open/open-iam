package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.ExtendsType
import io.github.pt9912.openiam.blf.api.Extensible
import io.github.pt9912.openiam.blf.api.Managed
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ParticipantRequired
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RELATION_UNBOUNDED
import io.github.pt9912.openiam.blf.api.Relation

/**
 * Liest eine Typklasse mit Reflection und prüft sie für sich (SPEC-253 Nr. 2, Nr. 3, Nr. 8 und Nr. 12 d)); was
 * mehrere Klassen betrifft, prüft [TypeAssembly]. Jeder Fehler steht in [findings]; der Pfad ist `typeId`, sonst der
 * Klassenname, wenn die Klasse keine gültige `typeId` hat.
 */
internal class ClassReader(private val findings: Findings) {
    /** Die `typeId` der Klassen mit `@ObjectType` und einem Fehler; ein Verweis auf sie meldet keinen Folgefehler. */
    val failedTypes = mutableSetOf<String>()

    fun read(type: Class<*>): DeclaredType? {
        val declared = declare(type)
        val objectType = type.getAnnotation(ObjectType::class.java)
        if (declared == null && objectType != null) failedTypes += objectType.id
        return declared
    }

    private fun declare(type: Class<*>): DeclaredType? {
        val objectType = type.getAnnotation(ObjectType::class.java)
        val extends = type.getAnnotation(ExtendsType::class.java)
        val rawId = objectType?.id ?: extends?.typeId
        if (rawId == null) {
            findings.add(type.name, "weder @ObjectType noch @ExtendsType")
            return null
        }
        if (!TypeRules.IDENTIFIER.matches(rawId)) {
            findings.add(type.name, "typeId nicht [a-z][a-z0-9_]* mit höchstens 40 Zeichen")
            return null
        }
        if (objectType != null && extends != null) {
            findings.add(rawId, "@ObjectType und @ExtendsType an derselben Klasse")
            return null
        }
        val origin = if (objectType != null) Origin.OBJECT else Origin.EXTENSION
        val before = findings.count
        val relations = type.getAnnotationsByType(Relation::class.java).toList()
        val declared = DeclaredType(
            type, origin, rawId, attributes(type, rawId, origin), relations,
            extensible = type.isAnnotationPresent(Extensible::class.java),
            managed = type.isAnnotationPresent(Managed::class.java),
            participantRequired = type.isAnnotationPresent(ParticipantRequired::class.java),
        )
        checkMarks(declared)
        relations.forEach { checkRelation(declared, it) }
        return declared.takeIf { findings.count == before }
    }

    private fun attributes(type: Class<*>, typeId: String, origin: Origin): List<PropertyDefinition> {
        val (shape, reason) = ClassShape.of(type)
        if (shape == null) {
            findings.add(typeId, reason!!)
            return emptyList()
        }
        val required = requiredFlags(shape, typeId)
        val reader = AttributeReader(findings, typeId, origin)
        return shape.members.mapIndexedNotNull { index, member -> reader.read(member, required?.get(index) ?: false) }
    }

    /**
     * Pflicht je Feld; `null`, wenn ein Feld keinen Datentyp oder ein ENUM ohne Konstante hat (der Fehler steht beim
     * Feld) oder die Klasse sich nicht bauen lässt.
     */
    private fun requiredFlags(shape: ClassShape, typeId: String): List<Boolean>? {
        val mapped = shape.members.map { TypeMapping.of(it.type) ?: return null }
        if (mapped.any { it.enumClass?.enumConstants?.isEmpty() == true }) return null
        val dummies = shape.members.indices.map { AttributeReader.dummy(shape.members[it], mapped[it]) }
        val flags = shape.requiredFlags(dummies)
        if (flags == null) findings.add(typeId, "die Klasse lässt sich nicht mit gültigen Werten bauen")
        return flags
    }

    /** Kennzeichnungen der Klasse (SPEC-253 Nr. 8, Nr. 12 d)): allein an den Typen, die die Spezifikation nennt. */
    private fun checkMarks(type: DeclaredType) {
        val extension = type.origin == Origin.EXTENSION
        if (type.extensible && (extension || type.typeId !in TypeRules.EXTENSIBLE)) {
            findings.add(type.typeId, "@Extensible an einem Typ, den das Framework nicht freigibt")
        }
        if (type.managed && (extension || type.typeId !in TypeRules.MANAGED_TYPES)) {
            findings.add(type.typeId, "@Managed an einem Typ ohne diese Kennzeichnung")
        }
        if (type.participantRequired && (extension || type.typeId !in TypeRules.PARTICIPANT_REQUIRED_TYPES)) {
            findings.add(type.typeId, "@ParticipantRequired an einem Typ ohne diese Kennzeichnung")
        }
        if (extension && type.relations.isNotEmpty()) findings.add(type.typeId, "@Relation an einer Erweiterung")
    }

    private fun checkRelation(type: DeclaredType, relation: Relation) {
        val path = "${type.typeId}.${relation.id}"
        val pair = type.typeId to relation.id
        if (!TypeRules.IDENTIFIER.matches(relation.id)) {
            findings.add(path, "relationId nicht [a-z][a-z0-9_]* mit höchstens 40 Zeichen")
        }
        if (relation.min < 0 || (relation.max != RELATION_UNBOUNDED && relation.max < relation.min)) {
            findings.add(path, "Kardinalität mit min unter 0 oder max unter min")
        }
        if (relation.managed && pair !in TypeRules.MANAGED_RELATIONS) {
            findings.add(path, "managed an einer Relation ohne diese Kennzeichnung")
        }
        if (relation.removedWithTarget && pair !in TypeRules.REMOVED_WITH_TARGET_RELATIONS) {
            findings.add(path, "removedWithTarget an einer Relation ohne diese Kennzeichnung")
        }
        if (!relation.readableViaObjectPorts && pair !in TypeRules.HIDDEN_RELATIONS) {
            findings.add(path, "readableViaObjectPorts = false an einer Relation ohne diese Kennzeichnung")
        }
    }
}
