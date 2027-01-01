package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SizeDefinition
import java.net.URL
import java.nio.file.Files
import java.nio.file.Path
import java.util.Collections
import java.util.Enumeration

/**
 * Quellen der DDL-Fixtures unter `src/integration/fixtures/ddl/` (SPEC-542 Anm. 10 Nr. 8 a)): je Verzeichnisname die
 * Ableitung seines neutralen Schemas mit dem Adapter, allein aus `blf-api` und `blf-model`. Ein weiteres DDL ist ein
 * weiterer Eintrag in [ableitungen] und ein Verzeichnis mit `schema.yaml` und `schema.sql`; ein Migrationspaar ist
 * ein Eintrag in [migrationen] und ein Verzeichnis mit `before.yaml`, `after.yaml`, `up.sql` und `down.sql`.
 * Schemaressourcen von Modulen liest eine Ableitung allein als Kopie unter `ddl/<Verzeichnis>/module/` ([modulKopien]).
 *
 * Kopplung: [registryStoreTypes], [policyDataTypes], [schemaAbleitungTypes] und [listenobjektTypes] gleichen außer in
 * `version` den Snapshots der Typregistratur für `RegistryStoreTestTypes`, `PolicyDatenTestTypes`,
 * `SchemaAbleitungTestTypes` und `ListenobjektTestTypes` unter `src/test/` der Referenzanwendung. Deren
 * `DdlFixtureCoreTest` hält die vier Snapshots, die vier `schema.yaml` und die Kopien unter
 * `ddl/referenzschema/module/` gegen den Core, dazu `berechnungsstand/schema.yaml` gegen die Ableitung des
 * Berechnungsstands der Referenzanwendung; `DurchstichAltformTest` hält die Kopien unter
 * `ddl/schemaableitung/module/` und `ddl/auftrag-historisch/quelle/` gegen die Ressourcen des Durchstichs.
 * `satztabellen` trägt die Tabellen des Vertrags `record-store` ([RECORD_MODUL]); sie gehören keinem Modul des Core.
 * `upgrade-vorher` trägt die früheren Tabellen der Module aus [UPGRADE_MODULE], die kein Paar als Ziel nennt
 * ([upgradeAusgaenge]); die Ressourcen aller früheren Module liegen allein dort. Die Migrationspaare führen je eines
 * davon in die Tabellen des Moduls unter `ddl/referenzschema/module/` über, oder in das Ausgangsmodul des nächsten
 * Paars. `formtabellen-vorher` trägt die Typen [valueFormTypes] und das Prozessmodul ohne die Formtabellen der Werte;
 * je Formtabelle führt ein Migrationspaar `formtabelle-*` von der Tabelle ihres Fremdschlüssels allein zu beiden.
 */
object DdlFixtureQuellen {
    const val UNKNOWN_SUBJECTS = JdbcUnknownStands.PAGE

    /** Die Module, deren Schemaressource `Referenzschema` bindet, als Artefaktnamen. */
    val REFERENZ_MODULE = listOf(
        "blf-catalog", "blf-engine", "blf-process", "blf-security", "open-iam-access", "open-iam-identity", "open-iam-provisioning",
    )

    /** Artefakt der Modulressource mit den Tabellen des Vertrags `record-store` unter `ddl/satztabellen/module/`. */
    const val RECORD_MODUL = "record-contract"

    /** Artefakt der Modulressource mit den Satztabellen der Systemfälle unter `ddl/schemaableitung/module/`. */
    const val SYSTEM_RECORD_MODUL = "durchstich-record"

    /** Artefakt der Modulressource mit den Mandantentabellen der Satzwerte unter `ddl/schemaableitung/module/`. */
    const val WERTE_RECORD_MODUL = "durchstich-record-values"

    /**
     * Je früherem Modul unter `ddl/upgrade-vorher/module/` das Modul, in das sein Migrationspaar überführt: ein Modul
     * unter `ddl/referenzschema/module/` oder ein anderes früheres Modul, das selbst ein Schlüssel ist.
     */
    val UPGRADE_MODULE = mapOf(
        "archive-state-upgrade-before" to "blf-engine",
        "access-read-upgrade-before" to "open-iam-access",
        "account-creation-upgrade-before" to "order-suspension-upgrade-before",
        "order-suspension-upgrade-before" to "open-iam-provisioning",
        "identity-revision-upgrade-before" to "open-iam-identity",
        "pseudonym-state-upgrade-before" to "pseudonymization-run-upgrade-before",
        "pseudonymization-run-upgrade-before" to "reidentification-grant-upgrade-before",
        "reidentification-grant-upgrade-before" to "issuer-rejection-upgrade-before",
        "issuer-rejection-upgrade-before" to "rekey-count-upgrade-before",
        "rekey-count-upgrade-before" to "blf-security",
        "process-step-deferrals-upgrade-before" to "blf-process",
        "process-original-state-upgrade-before" to "process-step-deferrals-upgrade-before",
        "process-start-key-upgrade-before" to "process-original-state-upgrade-before",
        "process-waiting-upgrade-before" to "process-start-key-upgrade-before",
    )

    /** Je DDL-Verzeichnis die Ableitung seines neutralen Schemas. */
    val ableitungen: Map<String, () -> ByteArray> = mapOf(
        "auftrag-aktuell" to { auftragAktuell() },
        "auftrag-historisch" to { auftragHistorisch() },
        "berechnungsstand" to {
            PostgresSchema.deriveExtension(ADAPTER, emptyList(), setOf(BERECHNUNGSSTAND)).toByteArray()
        },
        "berechnungsstand-vorher" to { ohneTabelle(referenzschema(), BERECHNUNGSSTAND) },
        "urheberstaende" to { PostgresSchema.deriveExtension(ADAPTER, emptyList(), URHEBER_TABELLEN).toByteArray() },
        "urheberstaende-vorher" to { URHEBER_TABELLEN.fold(referenzschema()) { result, name -> ohneTabelle(result, name) } },
        "urhebervertrag" to { PostgresSchema.derive(standCauseTypes, ADAPTER, emptyList()).toByteArray() },
        "urhebervertrag-vorher" to {
            URHEBER_TABELLEN.fold(PostgresSchema.derive(standCauseTypes, ADAPTER, emptyList()).toByteArray()) { result, name ->
                ohneTabelle(result, name)
            }
        },
        "prozessaktivierung" to {
            PostgresSchema.deriveModuleExtension(
                modulKopien("referenzschema"), "blf-process", PROZESSAKTIVIERUNG_TABELLEN,
            ).toByteArray()
        },
        "prozessaktivierung-vorher" to { ohneProzessaktivierung(referenzschema()) },
        "formtabellen-vorher" to {
            FORMTABELLEN.values.fold(formtabellenschema()) { result, name -> ohneTabelle(result, name) }
        },
        "grundschema" to { PostgresSchema.derive(emptyList(), modulKopien("grundschema"), emptyList()).toByteArray() },
        "listenobjekt" to {
            PostgresSchema.derive(listenobjektTypes, modulKopien("listenobjekt"), emptyList()).toByteArray()
        },
        "modulherkunft" to {
            PostgresSchema.deriveExtension(ADAPTER, emptyList(), setOf(MODULHERKUNFT)).toByteArray()
        },
        "modulherkunft-vorher" to { ohneTabelle(referenzschema(), MODULHERKUNFT) },
        "policydaten" to {
            PostgresSchema.derive(policyDataTypes, modulKopien("policydaten"), emptyList()).toByteArray()
        },
        "referenzschema" to { referenzschema() },
        "satztabellen" to {
            PostgresSchema.derive(emptyList(), modulKopien("satztabellen"), listOf(RECORD_MODUL)).toByteArray()
        },
        "schemaableitung" to {
            PostgresSchema.derive(schemaAbleitungTypes, modulKopien("schemaableitung"), listOf(SYSTEM_RECORD_MODUL))
                .toByteArray()
        },
        "upgrade-vorher" to {
            PostgresSchema.derive(registryStoreTypes, modulKopien("upgrade-vorher"), upgradeAusgaenge).toByteArray()
        },
    )

    /** Die früheren Module, die kein Migrationspaar als Ziel nennt; sie bilden zusammen `upgrade-vorher`. */
    val upgradeAusgaenge: List<String> get() = (UPGRADE_MODULE.keys - UPGRADE_MODULE.values.toSet()).toList()

    /** Ausgangs- und Zielschema eines Migrationspaars (`before.yaml`, `after.yaml`). */
    class Migration(val vorher: () -> ByteArray, val nachher: () -> ByteArray)

    /**
     * Je Migrationspaar die Ableitung beider Schemas: Ausgang sind die Tabellen des früheren Moduls, Ziel die des
     * Moduls; Verzeichnis ist der Name des früheren Moduls ohne `-before`. `auftrag-upgrade` führt die Tabelle [AUFTRAG]
     * aus der Kopie von `registry-text-v2.yaml` in die Ableitung des Adapters über, `auftrag-praezision` dieselbe Kopie
     * ohne die Restspalten in die Kopie. `vermerk-upgrade` ergänzt an der Tabelle [VERMERK] die Spalte der
     * beitragenden Aufträge. Schemas der Prozessmodule mit den Tabellen der Prozessaktivierung stehen ohne diese
     * ([ohneProzessaktivierung]). Die Paare aus [FORMTABELLEN] ergänzen je eine Formtabelle der Werte.
     */
    val migrationen: Map<String, Migration> = UPGRADE_MODULE.entries.associate { (vorher, modul) ->
        vorher.removeSuffix("-before") to Migration(
            { modulschema("upgrade-vorher", vorher) },
            { modulschema(if (modul in UPGRADE_MODULE) "upgrade-vorher" else "referenzschema", modul) },
        )
    } + mapOf(
        "auftrag-praezision" to Migration({ ohneRestspalten(auftragHistorisch()) }, { auftragHistorisch() }),
        "auftrag-upgrade" to Migration({ auftragHistorisch() }, { auftragAktuell() }),
        "urheberbestaetigung" to Migration({ ohneBestaetigung(traeger()) }, { traeger() }),
        "vermerk-upgrade" to Migration({ ohneAuftraege(vermerke()) }, { vermerke() }),
    ) + FORMTABELLEN.mapValues { (paar, tabelle) ->
        val objekte = "obj_" + if (paar == "formtabelle-code") "contract_other_object" else "contract_object"
        Migration(
            { nurTabellen(formtabellenschema(), objekte) },
            { nurTabellen(formtabellenschema(), objekte, tabelle) },
        )
    }

    /** Adaptertabelle der Berechnungsstände; `berechnungsstand-vorher` ist das Referenzschema ohne sie. */
    const val BERECHNUNGSSTAND = "blf_recalculation_stand"

    /** Adaptertabelle der Neuberechnungsaufträge der Paare und Migrationspaare `auftrag-*`. */
    const val AUFTRAG = "blf_recalculation_job"

    /** Adaptertabelle der Vermerke des Migrationspaars `vermerk-upgrade`. */
    const val VERMERK = "blf_recalculation_block"

    /** Adaptertabelle des Nachweises der Modultabellen; `modulherkunft-vorher` ist das Referenzschema ohne sie. */
    const val MODULHERKUNFT = "blf_installation_module_origin"

    private val URHEBER_TABELLEN = setOf("blf_stand_cause", "blf_stand_cause_setup", "blf_installation_stand_cause_upgrade")

    /** Die Prozessmodule, die [PROZESSAKTIVIERUNG_TABELLEN] führen. */
    private val MIT_PROZESSAKTIVIERUNG =
        setOf("blf-process", "process-step-deferrals-upgrade-before", "process-original-state-upgrade-before")

    /** Das neutrale Schema von [modul] aus [verzeichnis] für ein Migrationspaar. */
    private fun modulschema(verzeichnis: String, modul: String): ByteArray {
        val schema = PostgresSchema.deriveExtension(modulKopien(verzeichnis), listOf(modul), emptySet()).toByteArray()
        return if (modul in MIT_PROZESSAKTIVIERUNG) ohneProzessaktivierung(schema) else schema
    }

    private val PROZESSAKTIVIERUNG_TABELLEN = setOf("blf_process_abort", "blf_process_effective")

    /** Der frühere Prozessschema-Übergang endet vor dem externen Installationsweg der Aktivierungstabellen. */
    private fun ohneProzessaktivierung(schema: ByteArray): ByteArray =
        PROZESSAKTIVIERUNG_TABELLEN.fold(schema) { result, name -> ohneTabelle(result, name) }

    private val ADAPTER: ClassLoader = DdlFixtureQuellen::class.java.classLoader

    private fun referenzschema(): ByteArray =
        PostgresSchema.derive(registryStoreTypes, modulKopien("referenzschema"), REFERENZ_MODULE).toByteArray()

    private fun auftragAktuell(): ByteArray =
        PostgresSchema.deriveExtension(ADAPTER, emptyList(), setOf(AUFTRAG)).toByteArray()

    private fun traeger(): ByteArray =
        PostgresSchema.deriveExtension(ADAPTER, emptyList(), setOf("blf_stand_cause")).toByteArray()

    private fun ohneBestaetigung(schema: ByteArray): ByteArray = schema.decodeToString().lineSequence()
        .filterNot { it.trimStart().startsWith("confirmed_") }.joinToString("\n").encodeToByteArray()

    private fun vermerke(): ByteArray =
        PostgresSchema.deriveExtension(ADAPTER, emptyList(), setOf(VERMERK)).toByteArray()

    /** [schema] der Vermerke ohne die Spalte `jobs`. */
    private fun ohneAuftraege(schema: ByteArray): ByteArray = schema.decodeToString().lineSequence()
        .filterNot { it.trimStart().startsWith("jobs:") }.joinToString("\n").encodeToByteArray()

    /** Die Tabelle [AUFTRAG] aus der Kopie `ddl/auftrag-historisch/quelle/registry-text-v2.yaml`. */
    private fun auftragHistorisch(): ByteArray {
        val quelle = checkNotNull(ADAPTER.getResourceAsStream("ddl/auftrag-historisch/quelle/registry-text-v2.yaml")) {
            "Kopie von registry-text-v2.yaml fehlt"
        }.use { it.readBytes() }.decodeToString()
        val block = TABELLE.findAll(quelle).single { it.groupValues[1] == AUFTRAG }.value
        val version = quelle.lineSequence().single { it.startsWith("version:") }
        return (quelle.substringBefore("tables:\n") + "tables:\n" + block + "$version\n").encodeToByteArray()
    }

    /** [schema] ohne die Spalten der Reste unter einer Mikrosekunde von `next_run_at` und `lease_until`. */
    private fun ohneRestspalten(schema: ByteArray): ByteArray = schema.decodeToString().lineSequence()
        .filterNot { zeile -> RESTSPALTEN.any { zeile.trimStart().startsWith("$it:") } }
        .joinToString("\n").encodeToByteArray()

    /** [schema] ohne den Block der Tabelle [name]. */
    private fun ohneTabelle(schema: ByteArray, name: String): ByteArray {
        val text = schema.decodeToString()
        val ohne = text.replace(Regex("(?m)^  ${Regex.escape(name)}:\n(?:    [^\n]*\n)+"), "")
        check(ohne != text) { "Tabelle $name fehlt im neutralen Schema" }
        return ohne.encodeToByteArray()
    }

    /** Typen, deren stabile Attribute eine Formtabelle der Werte führen, mit dem Prozessmodul. */
    private fun formtabellenschema(): ByteArray =
        PostgresSchema.derive(valueFormTypes, modulKopien("referenzschema"), listOf("blf-process")).toByteArray()

    /** [schema] mit den Blöcken der Tabellen [namen] allein. */
    private fun nurTabellen(schema: ByteArray, vararg namen: String): ByteArray {
        val text = schema.decodeToString()
        val bloecke = TABELLE.findAll(text).filter { it.groupValues[1] in namen }.map { it.value }.toList()
        check(bloecke.size == namen.size) { "Tabellen fehlen im neutralen Schema: ${namen.joinToString()}" }
        return TABELLEN_BLOCK.replace(text) { "tables:\n" + bloecke.joinToString("") }.encodeToByteArray()
    }

    private val TABELLEN_BLOCK get() = Regex("(?m)^tables:\n(?:  [^\n]*\n)+")

    private val RESTSPALTEN = listOf("next_run_at_submicro", "lease_until_submicro")

    private val TABELLE = Regex("(?m)^  ([a-z0-9_]+):\n(?:    [^\n]*\n)+")

    /** Snapshot der Typen `contract_object` und `contract_node` des Vertrags `policy-data-source`. */
    val policyDataTypes: List<SchemaSnapshot> = listOf(
        SchemaSnapshot(
            "contract_node", "", emptyList(),
            listOf(
                RelationDefinition("contract_link", "contract_node", 0, null),
                RelationDefinition("contract_other_link", "contract_node", 0, null),
            ),
        ),
        SchemaSnapshot(
            "contract_object", "",
            listOf(
                PropertyDefinition("calculated", DataType.TEXT, calculated = true),
                PropertyDefinition("name", DataType.TEXT, required = true),
                PropertyDefinition("pseudonym", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
                PropertyDefinition("token", DataType.TEXT, pseudonymization = Pseudonymization.TOKENIZED),
            ),
            emptyList(),
        ),
    )

    /**
     * Typen des Übergangs zu den Formtabellen der Werte: an `contract_object` ein klein und ein mit Großbuchstaben
     * geschriebenes stabiles Attribut, an `contract_other_object` eines.
     */
    val valueFormTypes: List<SchemaSnapshot> = listOf(
        SchemaSnapshot(
            "contract_object", "",
            listOf(
                PropertyDefinition(
                    "email", DataType.TEXT, unique = true, pseudonymization = Pseudonymization.DETERMINISTIC,
                ),
                PropertyDefinition("mobilePhone", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
                PropertyDefinition("name", DataType.TEXT, required = true),
                PropertyDefinition("token", DataType.TEXT, pseudonymization = Pseudonymization.TOKENIZED),
            ),
            emptyList(),
        ),
        SchemaSnapshot(
            "contract_other_object", "",
            listOf(PropertyDefinition("code", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC)),
            emptyList(),
        ),
    )

    /** Je Migrationspaar `formtabelle-*` die Formtabelle der Werte, die es ergänzt. */
    val FORMTABELLEN: Map<String, String> get() = mapOf(
        "formtabelle-code" to RegisteredTableNames.valueForms("contract_other_object", "code"),
        "formtabelle-email" to RegisteredTableNames.valueForms("contract_object", "email"),
        "formtabelle-mobilephone" to RegisteredTableNames.valueForms("contract_object", "mobilePhone"),
    )

    /** Snapshot des Typs `listenobjekt` des Systemfalls der Dezimallisten, ohne Version. */
    val listenobjektTypes: List<SchemaSnapshot> = listOf(
        SchemaSnapshot(
            "listenobjekt", "",
            listOf(
                PropertyDefinition("amount", DataType.DECIMAL, decimal = DecimalDefinition(45, 4)),
                PropertyDefinition(
                    "amounts", DataType.LIST, elementType = DataType.DECIMAL, decimal = DecimalDefinition(45, 4),
                    calculated = true,
                ),
                PropertyDefinition("eligible", DataType.BOOLEAN, calculated = true),
                PropertyDefinition("integer_input", DataType.INTEGER),
                PropertyDefinition("number", DataType.INTEGER),
                PropertyDefinition("numbers", DataType.LIST, elementType = DataType.INTEGER, calculated = true),
                PropertyDefinition("promoted", DataType.DECIMAL, decimal = DecimalDefinition(16, 2), calculated = true),
                PropertyDefinition("refresh", DataType.BOOLEAN),
                PropertyDefinition("text", DataType.TEXT),
                PropertyDefinition("texts", DataType.LIST, elementType = DataType.TEXT, calculated = true),
            ),
            listOf(
                RelationDefinition("listen_auswahl", "listenobjekt", 0, null),
                RelationDefinition("listen_ziel", "listenobjekt", 0, 1),
            ),
        ),
    )

    /** Snapshot der Typen `schema_device` und `schema_target` des Systemfalls der Schemaableitung, ohne Version. */
    val schemaAbleitungTypes: List<SchemaSnapshot> = listOf(
        SchemaSnapshot(
            "schema_device", "",
            listOf(
                PropertyDefinition("code", DataType.TEXT, required = true, unique = true),
                PropertyDefinition("state", DataType.ENUM, required = true, enumValues = listOf("LOCKED", "ACTIVE")),
            ),
            listOf(RelationDefinition("schema_device_target", "schema_target", 0, null)),
        ),
        SchemaSnapshot("schema_target", "", emptyList(), emptyList()),
    )

    /** Typen des Urhebervertrags einschließlich Identität und Rolle als Objektbezüge einer Zuweisungslage. */
    val standCauseTypes: List<SchemaSnapshot> get() = registryStoreTypes + listOf(
        SchemaSnapshot("identity", "", emptyList(), emptyList()), SchemaSnapshot("role", "", emptyList(), emptyList()),
    )

    /** Snapshot der Typen `contract_object` und `contract_other_object` wie in der Typregistratur, ohne Version. */
    val registryStoreTypes: List<SchemaSnapshot> = listOf(
        SchemaSnapshot(
            "contract_object", "",
            listOf(
                PropertyDefinition("active", DataType.BOOLEAN),
                PropertyDefinition("amount", DataType.DECIMAL, decimal = DecimalDefinition(4, 2), indexed = true),
                PropertyDefinition("category", DataType.ENUM, enumValues = listOf("FIXED", "OPEN")),
                PropertyDefinition("code", DataType.TEXT, unique = true),
                PropertyDefinition("count", DataType.INTEGER),
                PropertyDefinition("dueDate", DataType.DATE, indexed = true),
                PropertyDefinition(
                    "email", DataType.TEXT, unique = true, pseudonymization = Pseudonymization.DETERMINISTIC,
                ),
                PropertyDefinition("glyph", DataType.TEXT, size = SizeDefinition(null, 1)),
                PropertyDefinition("labels", DataType.LIST, elementType = DataType.TEXT),
                PropertyDefinition("name", DataType.TEXT, required = true),
                PropertyDefinition("numbers", DataType.LIST, elementType = DataType.INTEGER),
                PropertyDefinition("phone", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
                PropertyDefinition("scheduledAt", DataType.DATETIME, indexed = true),
                PropertyDefinition("summary", DataType.TEXT, calculated = true),
                PropertyDefinition("tag", DataType.UUID),
                PropertyDefinition("token", DataType.TEXT, pseudonymization = Pseudonymization.TOKENIZED),
            ),
            listOf(
                RelationDefinition("contract_relation", "contract_object", 0, null),
                RelationDefinition("contract_relation_single", "contract_object", 0, 1),
            ),
        ),
        SchemaSnapshot("contract_other_object", "", emptyList(), emptyList()),
    )

    /**
     * Ein Klassenlader, der `META-INF/open-iam/schema/<Artefakt>.yaml` allein aus den Kopien unter
     * `ddl/<verzeichnis>/module/` des Testklassenpfads liefert und sonst nichts.
     */
    fun modulKopien(verzeichnis: String): ClassLoader =
        ModulKopien(DdlFixtureQuellen::class.java.classLoader, "ddl/$verzeichnis/module/")

    /**
     * Schreibt je DDL `<ausgabe>/<Verzeichnis>/schema.yaml` und je Migrationspaar `<ausgabe>/<Verzeichnis>/before.yaml`
     * und `after.yaml`; Aufrufer ist der Task `ddlAbleitung`.
     */
    @JvmStatic
    fun main(args: Array<String>) {
        require(args.size == 1) { "Aufruf: DdlFixtureQuellen <ausgabe>" }
        val dateien = ableitungen.map { (name, ableitung) -> Path.of(args[0], name, "schema.yaml") to ableitung } +
            migrationen.flatMap { (name, migration) ->
                listOf(
                    Path.of(args[0], name, "before.yaml") to migration.vorher,
                    Path.of(args[0], name, "after.yaml") to migration.nachher,
                )
            }
        for ((ziel, ableitung) in dateien) {
            Files.createDirectories(ziel.parent)
            Files.write(ziel, ableitung())
        }
    }

    private class ModulKopien(private val quelle: ClassLoader, private val kopien: String) : ClassLoader(null) {
        override fun findResources(name: String): Enumeration<URL> {
            val url = if (name.startsWith(PRAEFIX)) quelle.getResource(kopien + name.removePrefix(PRAEFIX)) else null
            return Collections.enumeration(listOfNotNull(url))
        }

        override fun findResource(name: String): URL? = findResources(name).toList().firstOrNull()
    }

    private const val PRAEFIX = "META-INF/open-iam/schema/"
}
