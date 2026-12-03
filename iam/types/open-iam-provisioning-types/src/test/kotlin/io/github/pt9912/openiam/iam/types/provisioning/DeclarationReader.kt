package io.github.pt9912.openiam.iam.types.provisioning

import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.Extensible
import io.github.pt9912.openiam.blf.api.Indexed
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.Size
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.Unique
import java.lang.reflect.InvocationTargetException
import java.util.ServiceLoader

/** Lesbare Zeilen der Deklaration eines Typs, wie die Typregistratur sie per Reflection liest (SPEC-253 Nr. 4 b)). */
internal object DeclarationReader {
    fun header(type: Class<*>): String = "${type.getAnnotation(ObjectType::class.java).id}" +
        if (type.isAnnotationPresent(Extensible::class.java)) " extensible" else ""

    fun relations(type: Class<*>): List<String> = type.getAnnotationsByType(Relation::class.java)
        .map { "${it.id} -> ${it.target} ${it.min}..${if (it.max == Int.MAX_VALUE) "*" else it.max}" }

    /** Je Konstruktorfeld `name:Typ`, `!` für Pflicht (ein null im Konstruktor scheitert) und die Ergänzungen. */
    fun attributes(type: Class<*>, valid: List<Any?>): List<String> {
        val constructor = type.declaredConstructors.single()
        val names = type.declaredFields.filterNot { java.lang.reflect.Modifier.isStatic(it.modifiers) }.map { it.name }
        return constructor.parameterTypes.indices.map { index ->
            val marks = constructor.parameterAnnotations[index].mapNotNull(::mark)
            val required = rejectsNull(type, valid, index)
            "${names[index]}:${constructor.parameterTypes[index].simpleName}${if (required) "!" else ""}" +
                marks.joinToString("") { " @$it" }
        }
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
