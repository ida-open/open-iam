package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.MatchKeyResult
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.TargetRef
import java.text.Normalizer
import java.util.Locale

/**
 * Vergleichsform des Benutzernamens (SPEC-220 Nr. 3, SPEC-450 Nr. 1): NFC, danach Kleinschreibung ohne Sprache, wie
 * Keycloak Benutzernamen führt. Belegt ist allein das Abgleichsmerkmal `username`; ein anderes ist
 * `OPERATION_UNSUPPORTED`. Eine Abbildung, die das Ziel nicht führt, ein Wert ohne Text, ein leerer und einer ohne
 * UTF-8-Form sind `MAPPING_VIOLATION`.
 * Kopplung: Jede Änderung von [canonical] erhöht [RULE_VERSION]; gespeicherte Vergleichskennungen nennen die Regel
 * dauerhaft (SPEC-450 Nr. 1 a)).
 */
internal object UsernameComparison {
    private const val FIELD = "username"
    private const val RULE = "nfc-lowercase-root"
    private const val RULE_VERSION = 1L

    fun matchKey(targetType: String, target: TargetRef, mapping: ObjectMapping, value: TypedValue?): MatchKeyResult {
        if (mapping !in target.mapping.objects) return unavailable("MAPPING_VIOLATION")
        if (mapping.correlation.target != FIELD) return unavailable("OPERATION_UNSUPPORTED")
        val comparisonId = Sha256.hex(CanonicalJson.write(mapOf(
            "targetType" to targetType, "objectClass" to mapping.objectClass, "field" to FIELD,
            "rule" to RULE, "ruleVersion" to RULE_VERSION, "form" to "text", "parameters" to emptyMap<String, String>(),
        )))
        if (value == null) return MatchKeyResult.Known(comparisonId, null)
        val name = (value as? TypedValue.Text)?.value ?: return unavailable("MAPPING_VIOLATION")
        if (name.isEmpty() || !Charsets.UTF_8.newEncoder().canEncode(name)) return unavailable("MAPPING_VIOLATION")
        return MatchKeyResult.Known(comparisonId, TypedValue.Text(canonical(name)))
    }

    private fun canonical(name: String): String =
        Normalizer.normalize(name, Normalizer.Form.NFC).lowercase(Locale.ROOT)

    private fun unavailable(reasonCode: String) =
        MatchKeyResult.Unavailable(ConnectorFailure(ErrorClass.PERMANENT, reasonCode))
}
