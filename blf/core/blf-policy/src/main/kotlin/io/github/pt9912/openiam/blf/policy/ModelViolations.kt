package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.model.PackageFormatException

/**
 * Verstöße einer Modellprüfung mit Code und Feldpfad (SPEC-387 Nr. 9 b) (4)). Jede Prüfung läuft in einem eigenen
 * Versuch; ein Verstoß darin zählt, und die übrigen Prüfungen laufen weiter. Ein Feld, an dem oder unter dem ein
 * Verstoß liegt, hat keinen Wert.
 */
internal class ModelViolations {
    private val found = mutableListOf<ModelViolation>()

    val all: List<ModelViolation> get() = found

    fun isEmpty(): Boolean = found.isEmpty()

    fun add(code: ErrorCode, path: String, operation: Boolean = false) {
        found += ModelViolation(code, path, operation)
    }

    /** Ergebnis von [check]; ein Verstoß darin zählt, und das Ergebnis ist `null`. */
    fun <T> attempt(check: () -> T): T? = try {
        check()
    } catch (failure: PackageFormatException) {
        add(ErrorCode.RULE_PACKAGE_REJECTED, failure.path, failure.operation)
        null
    } catch (failure: MissingRelationTarget) {
        add(ErrorCode.POLICY_RELATION_TARGET_MISSING, failure.path)
        null
    }

    /** Ergebnis von [check], wenn danach an oder unter [path] kein Verstoß liegt, sonst `null`. */
    fun <T> value(path: String, check: () -> T): T? = attempt(check)?.takeIf { clean(path) }

    /** Kein Verstoß liegt an oder unter [path]. */
    fun clean(path: String): Boolean =
        found.none { it.path == path || it.path.startsWith("$path.") || it.path.startsWith("$path[") }
}

/** `operation` ist wahr für eine nicht zugelassene Operation eines Ausdrucks (`PackageFormatException.operation`). */
internal data class ModelViolation(val code: ErrorCode, val path: String, val operation: Boolean = false)

/** Wert eines Wahlfelds: [value] ist `null`, wenn das Feld fehlt. Ein Feld ohne Wert hat keinen [Held]. */
internal class Held<out T>(val value: T)
