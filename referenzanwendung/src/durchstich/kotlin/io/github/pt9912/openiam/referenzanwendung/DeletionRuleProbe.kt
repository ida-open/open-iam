package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope

/** Aktiviert die gepinnte Berechnung von `summary` aus `name` für die Löschproben. */
internal fun activateDeletionRule(
    app: Basiskomposition,
    tenant: TenantId,
    caller: SecurityContext,
    typeId: String,
): RuleVersion {
    val keys = Freigabe()
    app.allowlistPort.apply(TransactionScope.Tenant(tenant), keys.eintraege)
    val file = """
        {"formatVersion":"1","packageId":"cause_probe","version":"1","schemaRefs":["$typeId"],
         "rules":[{"ruleId":"summary","typeId":"$typeId","effect":{
            "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"summary",
            "value":{"op":"attr","source":"resource","name":"name"}}}]}
    """.trimIndent().encodeToByteArray()
    val submitted = app.rules.submit(caller, file, keys.nachweis(tenant, file)).stand
    val active = app.rules.activate(caller, submitted.packageId, submitted.version, submitted.digest)
    return RuleVersion(active.packageId, active.version)
}
