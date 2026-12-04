package io.github.pt9912.openiam.blf.api

/**
 * Deklaration eines Objekttyps (SPEC-253 Nr. 2): Kotlin-`data class` mit `typeId` aus `[a-z][a-z0-9_]*`; jedes
 * Konstruktorfeld ist ein Attribut. Die Typregistratur liest die Annotationen dieses Abschnitts per Reflection
 * (SPEC-253 Nr. 4 b)), darum haben alle die Laufzeit-Retention.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS)
annotation class ObjectType(val id: String)

/** `attributeId` eines Konstruktorfelds, wenn sie vom Feldnamen abweicht (SPEC-253 Nr. 2). */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FIELD)
annotation class Attribute(val id: String)

/** Obergrenze der Kardinalität `max` einer Relation, die keine hat. */
const val RELATION_UNBOUNDED: Int = Int.MAX_VALUE

/**
 * Relation am Typ (SPEC-253 Nr. 2), wiederholbar: `id` ist die `relationId`, `target` die `typeId` des Zieltyps,
 * `min` und `max` die Kardinalität. Die Kennzeichnungen nach SPEC-253 Nr. 12 d) tragen allein die IAM-Typartefakte:
 * `managed` (nur über die Anwendungsfälle des Frameworks schreibbar), `removedWithTarget` (beim Löschen des Ziels
 * entfernt statt verhindert) und `readableViaObjectPorts` (`false` schließt `getRelation` und `listRelations` aus).
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS)
@Repeatable
annotation class Relation(
    val id: String,
    val target: String,
    val min: Int = 0,
    val max: Int = RELATION_UNBOUNDED,
    val managed: Boolean = false,
    val removedWithTarget: Boolean = false,
    val readableViaObjectPorts: Boolean = true,
)

/** Der Typ ist verwaltet: Schreiben nur über die Anwendungsfälle des Frameworks (SPEC-253 Nr. 12 d)). */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS)
annotation class Managed

/** Der Typ ist teilnehmerpflichtig (SPEC-253 Nr. 12 d)). */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS)
annotation class ParticipantRequired

/** Pflichtattribut eines Java-Typs; ein Kotlin-Typ ist Pflicht, wenn er nicht nullbar ist (SPEC-253 Nr. 2). */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FIELD)
annotation class Required

/** Wertebereich einer Zahl, Grenzen eingeschlossen, als Dezimaltext (SPEC-253 Nr. 12 b), SPEC-254 Nr. 1). */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FIELD)
annotation class Range(val min: String, val max: String)

/** Länge eines Textes in Zeichen bzw. Anzahl der Elemente einer Liste, Grenzen eingeschlossen (SPEC-253 Nr. 3). */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FIELD)
annotation class Size(val min: Int = 0, val max: Int = Int.MAX_VALUE)

/** Genauigkeit und Nachkommastellen eines `BigDecimal`, dort Pflicht (SPEC-253 Nr. 3). */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FIELD)
annotation class Decimal(val precision: Int, val scale: Int)

/** Eindeutigkeit je Typ und Attribut in einem Mandanten (SPEC-253 Nr. 6). */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FIELD)
annotation class Unique

/** Index am Attribut (SPEC-253 Nr. 3). */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FIELD)
annotation class Indexed

/** Das Attribut setzt allein ein Regelpaket mit `SET_CALCULATED_ATTRIBUTE`, nie ein Command (SPEC-253 Nr. 3). */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FIELD)
annotation class Calculated

/** Pseudonymisierung eines Textattributs (SPEC-235 Nr. 1). */
enum class PseudonymizationMode { DETERMINISTIC, TOKENIZED }

/** Pseudonymisierung des Attributs nach [PseudonymizationMode] (SPEC-253 Nr. 3). */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FIELD)
annotation class Pseudonymized(val value: PseudonymizationMode)

/** Gibt einen Framework-Typ zur Erweiterung frei (SPEC-253 Nr. 8). */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS)
annotation class Extensible

/**
 * Erweitert den freigegebenen Framework-Typ [typeId] um die Konstruktorfelder der Klasse (SPEC-253 Nr. 8 b)); sie
 * trägt weder `@ObjectType` noch eine Kennzeichnung.
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS)
annotation class ExtendsType(val typeId: String)

/**
 * Registrierung eines Typmoduls über `ServiceLoader` (SPEC-253 Nr. 4). Die einzige Klasse eines Typmoduls mit Inhalt
 * jenseits der Datenklassen: Sie nennt die Typklassen in einer Property mit Initialisierer, ohne Methode mit Rumpf.
 */
interface TypeModuleProvider {
    val types: List<Class<*>>
}
