package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.PropertyDefinition

/** Ein Typ mit seinen Attributen und allen Erweiterungen; [base] ist die Klasse des Typs. */
internal class AssembledType(val typeId: String, val properties: List<PropertyDefinition>, val base: DeclaredType)

/**
 * Prüft, was mehrere Typklassen betrifft, und führt die Erweiterungen mit ihrem Typ zusammen (SPEC-253 Nr. 2,
 * Nr. 8 c) und Nr. 9): eindeutige `typeId` und `relationId` über alle geladenen Typmodule, Ziele der Relationen, Ziel
 * und Freigabe einer Erweiterung, eindeutige `attributeId` je Typ einschließlich der Erweiterungen und ohne Unterschied
 * der Schreibweise (SPEC-253 Nr. 2); gemeldet wird der Name, der nach der Bytefolge zweiter ist.
 */
internal object TypeAssembly {
    /** [failed]: Typen, deren Klasse einen Fehler trägt; er steht in [findings], ein Verweis darauf meldet keinen. */
    fun assemble(declared: List<DeclaredType>, failed: Set<String>, findings: Findings): List<AssembledType> {
        val bases = declared.filter { it.origin == Origin.OBJECT }.groupBy { it.typeId }
        bases.filterValues { it.size > 1 }.keys.forEach { findings.add(it, "typeId mehrfach deklariert") }
        checkRelations(bases, failed, findings)
        val extensions = declared.filter { it.origin == Origin.EXTENSION }.groupBy { it.typeId }
        extensions.keys.forEach { typeId ->
            val targets = bases[typeId]
            when {
                targets == null -> if (typeId !in failed) findings.add(typeId, "Erweiterung eines unbekannten Typs")
                targets.none { it.extensible } -> findings.add(typeId, "Erweiterung eines Typs ohne @Extensible")
            }
        }
        return bases.map { (typeId, classes) ->
            val base = classes.first()
            val extended = if (base.extensible) extensions[typeId].orEmpty() else emptyList()
            val properties = base.properties + extended.flatMap { it.properties }
            properties.map { it.attributeId }.groupBy { it.lowercase() }.filterValues { it.size > 1 }.values.forEach {
                findings.add("$typeId.${it.sorted()[1]}", "attributeId mehrfach vergeben")
            }
            AssembledType(typeId, properties, base)
        }
    }

    private fun checkRelations(bases: Map<String, List<DeclaredType>>, failed: Set<String>, findings: Findings) {
        val relations = bases.values.flatten().flatMap { type -> type.relations.map { type.typeId to it } }
        relations.groupBy { it.second.id }.filterValues { it.size > 1 }.values.flatten().forEach { (typeId, relation) ->
            findings.add("$typeId.${relation.id}", "relationId mehrfach vergeben")
        }
        relations.filter { it.second.target !in bases && it.second.target !in failed }.forEach { (typeId, relation) ->
            findings.add("$typeId.${relation.id}", "Ziel der Relation ist kein registrierter Typ")
        }
    }
}
