package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AttributeQuery
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BusinessLogicRuntime
import io.github.pt9912.openiam.blf.api.DependencyRequest
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EvaluationRequest
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.ValidationRequest
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/**
 * Ein lokaler Laufzeitport für einen Start der [Basiskomposition]. Der Aufrufer kann die Bindung vor dem Start
 * anlegen und weitergeben. Vor der Freigabe und nach dem Schließen antwortet der Port mit NOT_INITIALIZED.
 */
class RuntimeBinding : BusinessLogicRuntime {
    private val claimed = AtomicBoolean()
    private val implementation = AtomicReference<BusinessLogicRuntime>()

    /** Die Komposition reserviert den Port vor dem ersten Zugriff auf die Datenhaltung. */
    internal fun reserve(): (BusinessLogicRuntime) -> Unit {
        check(claimed.compareAndSet(false, true)) { "Der Laufzeitport ist bereits gebunden" }
        return { runtime -> check(implementation.compareAndSet(null, runtime)) }
    }

    private fun port() = implementation.get() ?: throw BlfException(ErrorCode.NOT_INITIALIZED)

    override fun validate(context: SecurityContext, request: ValidationRequest) = port().validate(context, request)

    override fun evaluate(context: SecurityContext, request: EvaluationRequest) = port().evaluate(context, request)

    override fun analyzeDependencies(context: SecurityContext, request: DependencyRequest) =
        port().analyzeDependencies(context, request)

    override fun findByAttribute(context: SecurityContext, query: AttributeQuery) =
        port().findByAttribute(context, query)
}
