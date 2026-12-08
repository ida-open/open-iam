package io.github.pt9912.openiam.blf.model

/** Gemeinsame kanonische Form und Paketart für Katalog, Modellprüfung und Freigabe. */
class PackageEnvelope private constructor(
    val root: JsonValue.Obj,
    val packageId: String,
    val version: String,
) {
    val isModel: Boolean get() = "policyModel" in root.fields
    val canonical: String by lazy { Jcs.write(root) }
    val digest: String by lazy { "sha256:" + Sha256.hex(canonical) }

    companion object {
        fun read(bytes: ByteArray): PackageEnvelope {
            val root = PackageJson.parse(bytes) as? JsonValue.Obj
                ?: throw PackageFormatException("$", "kein Objekt")
            if (root.fields["formatVersion"] != JsonValue.Str("1")) {
                throw PackageFormatException("$.formatVersion", "nicht \"1\"")
            }
            return PackageEnvelope(root, id(root, "packageId"), id(root, "version"))
        }

        private fun id(root: JsonValue.Obj, field: String): String =
            (root.fields[field] as? JsonValue.Str)?.value?.takeIf(RulePackageReader::isPackageId)
                ?: throw PackageFormatException("$.$field", "ungültige Kennung")
    }
}
