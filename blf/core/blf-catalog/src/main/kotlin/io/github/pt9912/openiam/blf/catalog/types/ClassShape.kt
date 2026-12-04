package io.github.pt9912.openiam.blf.catalog.types

import io.github.pt9912.openiam.blf.api.Required
import java.lang.reflect.Constructor
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Modifier
import java.lang.reflect.Type

/** Ein Konstruktorfeld: Name, Typ und die Annotationen von Parameter, Feld und Recordkomponente. */
internal class Member(val name: String, val rawType: Class<*>, val type: Type, val annotations: List<Annotation>) {
    inline fun <reified A : Annotation> find(): A? = annotations.filterIsInstance<A>().firstOrNull()
}

/**
 * Die Form einer Typklasse nach SPEC-253 Nr. 2 und Nr. 4 g), gelesen mit Java-Reflection: der Konstruktor mit den
 * meisten Parametern und je Parameter das Feld gleicher Stelle und gleichen Typs (ein Record: die Komponente); Namen
 * tragen Feld und Komponente, weil die Namen der Parameter nicht in der Klasse stehen. Eine Java-Klasse, die kein
 * Record ist und zwei Felder gleichen Typs hat, ist nicht lesbar (Zuordnung nicht eindeutig).
 */
internal class ClassShape private constructor(val constructor: Constructor<*>, val members: List<Member>) {
    /**
     * Je Feld, ob es Pflicht ist: ein Feld eines primitiven Typs, mit `@Required` oder ein Kotlin-Typ, der nicht
     * nullbar ist (Kotlin prüft ihn im Konstruktor, und ein `NullPointerException` des Konstruktors ist die Abweisung).
     * [dummies] sind gültige Werte aller Felder; `null`, wenn die Klasse sich damit nicht bauen lässt.
     */
    fun requiredFlags(dummies: List<Any?>): List<Boolean>? {
        if (build(dummies) != Build.BUILT) return null
        return members.indices.map { index ->
            val member = members[index]
            member.rawType.isPrimitive || member.find<Required>() != null ||
                build(dummies.toMutableList().also { it[index] = null }) == Build.NULL_REJECTED
        }
    }

    private enum class Build { BUILT, NULL_REJECTED, FAILED }

    private fun build(arguments: List<Any?>): Build = try {
        constructor.newInstance(*arguments.toTypedArray())
        Build.BUILT
    } catch (failure: InvocationTargetException) {
        if (failure.cause is NullPointerException) Build.NULL_REJECTED else Build.FAILED
    } catch (failure: ReflectiveOperationException) {
        Build.FAILED
    } catch (failure: IllegalArgumentException) {
        Build.FAILED
    }

    companion object {
        /** Die Form, sonst der Grund, aus dem die Klasse keine hat. */
        fun of(type: Class<*>): Pair<ClassShape?, String?> {
            val constructor = canonical(type) ?: return null to "kein eindeutiger Konstruktor"
            runCatching { constructor.isAccessible = true }
            val members = if (type.isRecord) recordMembers(type, constructor) else fieldMembers(type, constructor)
            if (members == null) return null to "Konstruktorfelder nicht lesbar"
            if (!type.isRecord && ambiguous(type, members)) {
                return null to "Zuordnung der Konstruktorparameter zu den Feldern nicht eindeutig"
            }
            return ClassShape(constructor, members) to null
        }

        private fun canonical(type: Class<*>): Constructor<*>? {
            val candidates = type.declaredConstructors.filterNot { it.isSynthetic }
            val widest = candidates.maxOfOrNull { it.parameterCount } ?: return null
            return candidates.filter { it.parameterCount == widest }.singleOrNull()
        }

        /**
         * Eine Klasse, die kein Kotlin und kein Record ist, ordnet Parameter und Feld allein nach Stelle und Typ zu:
         * Teilen zwei Felder einen Typ, bleibt offen, welcher Parameter zu welchem gehört.
         */
        private fun ambiguous(type: Class<*>, members: List<Member>): Boolean =
            !type.isAnnotationPresent(Metadata::class.java) && members.map { it.rawType }.toSet().size < members.size

        private fun recordMembers(type: Class<*>, constructor: Constructor<*>): List<Member>? {
            val components = type.recordComponents
            if (!components.map { it.type }.toTypedArray().contentEquals(constructor.parameterTypes)) return null
            return components.mapIndexed { index, component ->
                val field = type.getDeclaredField(component.name)
                val annotations = component.annotations + constructor.parameterAnnotations[index] + field.annotations
                Member(component.name, component.type, component.genericType, annotations.toList())
            }
        }

        private fun fieldMembers(type: Class<*>, constructor: Constructor<*>): List<Member>? {
            val fields = type.declaredFields.filterNot { Modifier.isStatic(it.modifiers) || it.isSynthetic }
            if (fields.size != constructor.parameterCount) return null
            if (fields.indices.any { fields[it].type != constructor.parameterTypes[it] }) return null
            val generic = constructor.genericParameterTypes.takeIf { it.size == fields.size }
            return fields.mapIndexed { index, field ->
                val annotations = constructor.parameterAnnotations[index] + field.annotations
                Member(field.name, field.type, generic?.get(index) ?: field.genericType, annotations.toList())
            }
        }
    }
}
