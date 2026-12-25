package io.github.pt9912.openiam.blf.rules

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.model.RulePackageReader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Die Suche nach einer Anlage hinter einem `BRANCH` folgt auch `EMIT_EVENT`. */
class EmitEventCreationPathTest {
    private val rule = """{"stepId":"pruefen","type":"EVALUATE_RULE","ruleId":"r"}"""

    private fun branch(then: String) =
        """{"stepId":"weg","type":"BRANCH","on":"pruefen","then":"$then","otherwise":"END"}"""

    private fun emit(next: String? = null) =
        """{"stepId":"melden","type":"EMIT_EVENT","eventType":"Gemeldet.v1"""" +
            next?.let { ""","next":"$it"""" }.orEmpty() + "}"

    private val create = """{"stepId":"anlage","type":"APPLY_COMMAND","commandType":"CREATE_OBJECT","fields":{
        "typeId":{"op":"literal","type":"TEXT","value":"identity"},
        "properties":{"title":{"op":"literal","type":"TEXT","value":"a"}}}}"""
    private val timer = """{"stepId":"warten","type":"WAIT_FOR_TIMER","durationSeconds":"60","next":"END"}"""

    private fun check(vararg steps: String) = RuleChecker.checkCreationPaths(RulePackageReader.read(
        """{"formatVersion":"1","packageId":"p","version":"1","schemaRefs":["identity"],
        "rules":[{"ruleId":"r","typeId":"identity","effect":{"kind":"DECIDE","decision":"D","explanation":"e"}}],
        "processes":[{"id":"ablauf","trigger":{"eventType":"ObjectChanged.v2","typeId":"identity"},
        "steps":[${steps.joinToString()}]}]}""".toByteArray(), null,
    ).content)

    /** @spec SPEC-462 Nr. 1 a) */
    @Test
    fun `eine Anlage hinter dem Ereignis am Ziel eines BRANCH ist abgewiesen`() {
        val cases = listOf(
            arrayOf(rule, branch("melden"), emit(), create) to 3,
            arrayOf(rule, branch("melden"), emit("anlage"), timer, create) to 4,
        )
        for ((steps, index) in cases) {
            val failure = assertThrows<BlfException> { check(*steps) }
            assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, failure.code)
            assertTrue(failure.message.orEmpty().contains("steps[$index].commandType"), failure.message)
        }
    }

    /** @spec SPEC-462 Nr. 1 a) */
    @Test
    fun `eine Anlage vor dem BRANCH bleibt zulässig`() = check(create, rule, branch("melden"), emit())
}
