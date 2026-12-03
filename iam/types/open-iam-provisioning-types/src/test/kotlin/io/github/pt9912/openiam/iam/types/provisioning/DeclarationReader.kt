package io.github.pt9912.openiam.iam.types.provisioning

import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.Extensible
import io.github.pt9912.openiam.blf.api.Indexed
import io.github.pt9912.openiam.blf.api.Managed
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ParticipantRequired
import io.github.pt9912.openiam.blf.api.RELATION_UNBOUNDED
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.Size
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.Unique
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.ParameterizedType
import java.util.ServiceLoader

/** Lesbare Zeilen der Deklaration eines Typs mit Java-Reflection: Kopf, Relationen und Konstruktorfelder. */
internal object DeclarationReader {
    /** `typeId` mit den Kennzeichnungen der Klasse in der Reihenfolge erweiterbar, verwaltet, teilnehmerpflichtig. */
    fun header(type: Class<*>): String = type.getAnnotation(ObjectType::class.java).id +
        (if (type.isAnnotationPresent(Extensible::class.java)) " extensible" else "") +
        (if (type.isAnnotationPresent(Managed::class.java)) " managed" else "") +
        (if (type.isAnnotationPresent(ParticipantRequired::class.java)) " participantRequired" else "")

    /** Je Relation `id -> ziel min..max` und die Kennzeichnungen; `hidden` ist `readableViaObjectPorts = false`. */
    fun relations(type: Class<*>): List<String> = type.getAnnotationsByType(Relation::class.java).map {
        "${it.id} -> ${it.target} ${it.min}..${if (it.max == RELATION_UNBOUNDED) "*" else it.max}" +
            (if (it.managed) " managed" else "") +
            (if (it.removedWithTarget) " removedWithTarget" else "") +
            (if (it.readableViaObjectPorts) "" else " hidden")
    }

    /**
     * Je Konstruktorfeld `name:Typ` (bei einer Liste `List<Element>`), `!` für Pflicht (ein null im Konstruktor
     * scheitert) und die Ergänzungen.
     */
    fun attributes(type: Class<*>, valid: List<Any?>): List<String> {
        val constructor = type.declaredConstructors.single()
        val names = type.declaredFields.filterNot { java.lang.reflect.Modifier.isStatic(it.modifiers) }.map { it.name }
        return constructor.parameterTypes.indices.map { index ->
            val marks = constructor.parameterAnnotations[index].mapNotNull(::mark)
            val required = rejectsNull(type, valid, index)
            "${names[index]}:${typeName(constructor.genericParameterTypes[index])}${if (required) "!" else ""}" +
                marks.joinToString("") { " @$it" }
        }
    }

    private fun typeName(type: java.lang.reflect.Type): String = when (type) {
        is Class<*> -> type.simpleName
        is ParameterizedType -> (type.rawType as Class<*>).simpleName +
            type.actualTypeArguments.joinToString(prefix = "<", postfix = ">") { typeName(it) }
        else -> type.typeName.removePrefix("? extends ").substringAfterLast('.')
    }

    private fun rejectsNull(type: Class<*>, valid: List<Any?>, index: Int): Boolean {
        val constructor = type.declaredConstructors.single()
        if (constructor.parameterTypes[index].isPrimitive) return true
        val arguments = valid.toMutableList().also { it[index] = null }
        return try {
            constructor.newInstance(*arguments.toTypedArray())
            false
        } catch (failure: InvocationTargetException) {
            failure.cause is NullPointerException
        }
    }

    private fun mark(annotation: Annotation): String? = when (annotation) {
        is Size -> "Size(${annotation.min},${annotation.max})"
        is Unique -> "Unique"
        is Indexed -> "Indexed"
        is Calculated -> "Calculated"
        else -> annotation.annotationClass.simpleName
    }

    fun providers(): List<List<Class<*>>> = ServiceLoader.load(TypeModuleProvider::class.java).map { it.types }
}
