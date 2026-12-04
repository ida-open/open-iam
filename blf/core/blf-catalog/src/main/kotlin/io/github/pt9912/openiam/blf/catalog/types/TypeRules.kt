package io.github.pt9912.openiam.blf.catalog.types

/** Formen und geschlossene Mengen der Typdeklaration (SPEC-253, SPEC-254, SPEC-262). */
internal object TypeRules {
    /** `typeId` und `relationId` mit `IDENTIFIER_MAX_LENGTH` = 40 (SPEC-253 Nr. 2, SPEC-262). */
    val IDENTIFIER = Regex("[a-z][a-z0-9_]{0,39}")

    /**
     * `attributeId` mit `IDENTIFIER_MAX_LENGTH` = 40. SPEC-253 Nr. 2 nennt `[a-z][a-z0-9_]*`, Nr. 10 deklariert
     * Attribute wie `approvalRequired`; die Registratur nimmt beide Formen.
     */
    val ATTRIBUTE_ID = Regex("[a-z][A-Za-z0-9_]{0,39}")

    /** Namen der Konstanten eines `ENUM` (SPEC-253 Nr. 2). */
    val CONSTANT_NAME = Regex("[A-Za-z][A-Za-z0-9_]*")

    /** Grenze von `@Range` als Dezimaltext (SPEC-253 Nr. 12 b)). */
    val DECIMAL_TEXT = Regex("-?[0-9]+(\\.[0-9]+)?")

    /** Beginn der `attributeId` einer Erweiterung (SPEC-253 Nr. 8 c) (a)). */
    const val EXTENSION_PREFIX = "x_"

    /** Die freigegebenen Typen (SPEC-253 Nr. 8). */
    val EXTENSIBLE = setOf("identity", "role", "account", "access_offer")

    /** Die Typen mit `@Managed` und `@ParticipantRequired` (SPEC-253 Nr. 12 d)). */
    val MANAGED_TYPES = setOf("role", "account", "org_unit", "access_offer")
    val PARTICIPANT_REQUIRED_TYPES = setOf("identity")

    /** Je Kennzeichnung der Relationen die Paare `typeId` und `relationId`, an denen sie stehen darf. */
    val MANAGED_RELATIONS = setOf(
        "role" to "role_assignment",
        "account" to "account_of",
        "org_unit" to "org_unit_parent",
        "identity" to "identity_unit",
        "identity" to "identity_manager",
        "identity" to "identity_responsible",
    )
    val REMOVED_WITH_TARGET_RELATIONS = setOf("identity" to "identity_manager", "identity" to "identity_responsible")
    val HIDDEN_RELATIONS = setOf(
        "org_unit" to "org_unit_parent",
        "identity" to "identity_unit",
        "identity" to "identity_manager",
        "identity" to "identity_responsible",
        "role" to "role_assignment",
    )
}
