package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Relation

/** `OBJECT` ist eine Klasse mit `@ObjectType`, `EXTENSION` eine mit `@ExtendsType` (SPEC-253 Nr. 8). */
internal enum class Origin { OBJECT, EXTENSION }

/**
 * Eine geprüfte Typklasse; [typeId] ist bei einer Erweiterung die des erweiterten Typs. [properties] sind die
 * Konstruktorfelder, [relations] die Annotationen `@Relation` der Klasse.
 */
internal class DeclaredType(
    val source: Class<*>,
    val origin: Origin,
    val typeId: String,
    val properties: List<PropertyDefinition>,
    val relations: List<Relation>,
    val extensible: Boolean,
    val managed: Boolean,
    val participantRequired: Boolean,
)
