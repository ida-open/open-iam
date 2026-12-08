package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RecordKind
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.util.UUID

/** JSON der gespeicherten Fragen und betroffenen Objekte nach SPEC-443 Nr. 8. */
internal object CommandRecordJson {
    fun questions(questions: List<Question>): String = CanonicalJson.write(
        questions.map { question -> mapOf("action" to question.action, "resource" to resource(question.resource)) },
    )

    fun readQuestions(text: String): List<Question> = (JsonReader.read(text) as List<*>).map { value ->
        val question = value as Map<*, *>
        Question(question["action"] as String, readResource(question["resource"] as Map<*, *>))
    }

    fun subjects(subjects: List<UUID>): String = CanonicalJson.write(subjects.map(UUID::toString))

    fun readSubjects(text: String): List<UUID> = (JsonReader.read(text) as List<*>).map { UUID.fromString(it as String) }

    private fun resource(resource: Resource): Map<String, Any> = with(resource) {
        require(
            proposed == null && proposedProtected == null && proposedRelations == null && fields == null && links == null,
        ) { "gespeicherte Fragen tragen Ressourcenkennungen" }
        buildMap {
            put("kind", kind.name)
            typeId?.let { put("typeId", it) }
            objectId?.let { put("objectId", it.toString()) }
            attributeId?.let { put("attributeId", it) }
            if (explicit) put("explicit", true)
            relationTypeId?.let { put("relationTypeId", it) }
            targetId?.let { put("targetId", it.toString()) }
            recordKind?.let { put("recordKind", it.name) }
            recordId?.let { put("recordId", it) }
        }
    }

    private fun readResource(fields: Map<*, *>) = Resource(
        kind = ResourceKind.valueOf(fields["kind"] as String),
        typeId = fields["typeId"] as String?,
        objectId = (fields["objectId"] as String?)?.let(UUID::fromString),
        attributeId = fields["attributeId"] as String?,
        explicit = fields["explicit"] == true,
        relationTypeId = fields["relationTypeId"] as String?,
        targetId = (fields["targetId"] as String?)?.let(UUID::fromString),
        recordKind = (fields["recordKind"] as String?)?.let(RecordKind::valueOf),
        recordId = fields["recordId"] as String?,
    )
}
