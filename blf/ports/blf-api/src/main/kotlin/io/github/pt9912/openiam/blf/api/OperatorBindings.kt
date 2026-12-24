package io.github.pt9912.openiam.blf.api

/** Art der Bindung (SPEC-357 Nr. 1). */
enum class BindingKind { SOURCE, TARGET }

/** Adresse, die eine Bindung zulässt: Schema, Name der Gegenstelle und Port (SPEC-357 Nr. 5). */
data class Endpoint(val scheme: String, val host: String, val port: Int)

/** Erklärung zur Eindeutigkeit einer Zielbindung (SPEC-357 Nr. 7). */
data class SingleHolder(val objectClass: String, val justification: String)

/**
 * Bindung einer Quelle oder eines Ziels, die der Betreiber festlegt (SPEC-357 Nr. 1). Der Typ trägt auch ungültige
 * Angaben; sie weist [OperatorBindingPort.apply] mit `OPERATOR_BINDING_INVALID` ab (SPEC-357 Nr. 2).
 */
data class OperatorBinding(
    val tenantId: TenantId,
    val bindingId: String,
    val kind: BindingKind,
    val adapterType: String,
    val targetId: String? = null,
    val location: String? = null,
    val endpoints: List<Endpoint> = emptyList(),
    val secretRefs: List<SecretRef> = emptyList(),
    val workloadIdentity: String? = null,
    val technicalAccounts: List<String> = emptyList(),
    val referenceSecretRefs: List<SecretRef>? = null,
    val singleHolder: SingleHolder? = null,
    val settings: Map<String, List<String>>? = null,
)

/**
 * Driving Port der Bindungen des Betreibers (SPEC-357; Umsetzung `blf-security`): ohne Sicherheitskontext (SPEC-300
 * Nr. 3 f)). [apply] übergibt die vollständige Liste eines Mandanten und die Kennungen ausdrücklich entfernter
 * Bindungen; wer übergeben darf, prüft das Framework nicht (SPEC-357 Nr. 1). Weicht die `tenantId` einer Bindung
 * ab, bleibt der Stand erhalten. Die [BlfException] mit `OPERATOR_BINDING_INVALID` und das Abweisungsereignis
 * nennen die andere Kennung nicht (SPEC-357 Nr. 2).
 *
 * Entfernt eine sonst gültige Übergabe ein Ziel, nennt `changedBy` den handelnden Principal; fehlt er, endet sie mit
 * `OPERATOR_BINDING_ACTOR_MISSING`, und nichts wird übernommen. Keinen nennt auch eine Angabe mit dem Aussteller
 * `system`. Jede andere Übergabe braucht `changedBy` nicht (SPEC-357 Nr. 2).
 */
interface OperatorBindingPort {
    fun apply(
        tenantId: TenantId,
        bindings: List<OperatorBinding>,
        removedBindingIds: List<String>,
        changedBy: Actor? = null,
    )
}

/** Zielentfernung in der Transaktion der Betreiberübergabe (SPEC-357 Nr. 2 und 4, SPEC-440 Nr. 6). */
interface TargetRemovalParticipant {
    fun targetsNaming(tx: Transaction, tenantId: TenantId, bindingId: String): List<String>

    fun removed(tx: Transaction, tenantId: TenantId, targetId: String, causes: CauseSet)
}
