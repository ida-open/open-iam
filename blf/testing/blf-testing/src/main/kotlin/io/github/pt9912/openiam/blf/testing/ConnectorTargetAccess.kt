package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.provisioning.api.TargetConnector
import io.github.pt9912.openiam.blf.provisioning.api.TargetSession

/**
 * Mittel des Aufrufers am Ziel, an dem [TargetConnector] geprüft wird. Sie wirken am Connector vorbei, ihre eigenen
 * Zielaufrufe zählt [calls] nicht.
 */
interface ConnectorTargetAccess {
    /** Zugang zur geprüften Bindung; sie deklariert jede Klasse des Deskriptors. */
    fun session(): TargetSession

    /** Ein `externalKey`, unter dem das Ziel kein Objekt der Klasse führt. */
    fun newKey(resourceClass: String): String

    /**
     * Setzt das Objekt auf genau [content], auch wenn es schon besteht. [snapshot] zeigt danach diesen Inhalt, sonst
     * ist die Zeile `ERROR`.
     */
    fun put(resourceClass: String, externalKey: String, content: ConnectorTargetObject)

    /**
     * Der wirksame Inhalt am Ziel, auch der, den der Connector nicht nennt; leer, wenn das Objekt fehlt. Ein Entwurf
     * oder eine vorgemerkte Änderung gehört nicht dazu. Gelesen wird am Connector vorbei, nicht aus seinen Antworten.
     */
    fun snapshot(resourceClass: String, externalKey: String): ConnectorTargetObject?

    /** Die Zielaufrufe des Connectors seit dem Aufbau. */
    fun calls(): ConnectorTargetCalls

    /**
     * Führt [action] einmal aus, nachdem der Connector zuletzt gelesen hat und bevor sein nächster schreibender
     * Zielaufruf wirkt. Das Schließen hebt eine nicht ausgelöste Vormerkung auf.
     */
    fun beforeNextWrite(action: () -> Unit): AutoCloseable

    /** Stellt [fault] für das Objekt her, ohne [externalKey] für den Bestand der Klasse; das Schließen hebt es auf. */
    fun impose(fault: ConnectorFault, resourceClass: String, externalKey: String?): AutoCloseable

    /**
     * Ob das Objekt, dessen [field] bzw. ohne Angabe dessen Mitgliedermenge jetzt leer ist, am Ziel etwas zulässt, das
     * es mit einem Eintrag nicht zuließ.
     */
    fun opensWhenEmpty(resourceClass: String, externalKey: String, field: String?): Boolean

    /** Alles, was der Connector seit dem Aufbau in Log, Trace und Metrik ausgab. */
    fun log(): String
}

/**
 * Gezählte Zielaufrufe des Connectors, lesend und schreibend. [withCredential] zählt die Antworten und Fehlertexte des
 * Ziels an den Connector, die [ConnectorContractSetup.credential] enthielten.
 */
data class ConnectorTargetCalls(val reading: Int, val writing: Int, val withCredential: Int)

/** Störungen, die der Aufrufer am Ziel herstellt. */
enum class ConnectorFault {
    /** Das Ziel liefert nur einen Teil des Bestands und sagt das. */
    INVENTORY_INCOMPLETE,

    /** Das Ziel liefert den Bestand nicht. */
    INVENTORY_UNREADABLE,

    /** Die zweite Seite der Einträge eines Felds fällt aus. */
    ENTRY_PAGE_LOST,

    /**
     * Das Ziel beantwortet den schreibenden Aufruf zum Objekt nicht und führt ihn erst mit dem Ende der Störung aus.
     */
    WRITE_DELAYED,

    /** Jede Antwort zum Objekt und zum Bestand seiner Klasse enthält [ConnectorContractSetup.credential]. */
    CREDENTIAL_IN_ANSWER,

    /**
     * Das Ziel lehnt jeden Aufruf zum Objekt und zum Bestand seiner Klasse ab; sein Fehlertext enthält
     * [ConnectorContractSetup.credential].
     */
    CREDENTIAL_IN_ERROR,

    /** Das Ziel nennt nicht, ob das Objekt aktiv ist; das Konto darf es lesen. */
    STATE_NOT_SHOWN,
}

/**
 * Ein Objekt am Ziel. [fields] führt die Einträge, wie das Ziel sie führt, auch doppelte; [unlisted] die Felder, die
 * der Deskriptor nicht nennt.
 */
data class ConnectorTargetObject(
    val fields: Map<String, List<TypedValue>>,
    val members: Set<String>,
    val active: Boolean,
    val unlisted: Map<String, TypedValue> = emptyMap(),
) {
    override fun toString(): String = "ConnectorTargetObject(fields=${fields.keys}, members=${members.size})"
}

/** Aufbau eines Falls: der Connector und die Mittel an seinem Ziel. */
class ConnectorSubject(
    val connector: TargetConnector,
    val target: ConnectorTargetAccess,
    private val environment: ContractEnvironment = ContractEnvironment { true },
    private val onClose: () -> Unit = {},
) : AutoCloseable, ContractEnvironment by environment {
    override fun close() = onClose()
}

/**
 * Angaben des Aufrufers zu Ziel und Bindung. [targetKind] ist die Zielart der Komposition, [credential] der Wert, den
 * die Störungen mit Zugangsdaten in Antworten des Ziels legen. [classes] nennt jede Klasse des Deskriptors.
 * [notApplicable] nennt die Prüfungen, deren Gegenstand es am Ziel nicht gibt; dass der Connector oder sein Client sie
 * nicht erfüllen kann, ist kein Grund.
 */
class ConnectorContractSetup(
    val targetKind: String,
    val targetProduct: String,
    val targetProductVersion: String,
    val configurationDigest: String?,
    val credential: String,
    val classes: List<ConnectorClassSample>,
    val notApplicable: List<ConnectorNotApplicable> = emptyList(),
) {
    init {
        requireProduct(targetProduct, targetProductVersion)
        require(credential.isNotBlank()) { "Der Prüfaufbau nennt keinen Wert für Zugangsdaten" }
        require(notApplicable.all { it.check.mayLackSubject }) {
            "Nicht anwendbar kann nicht sein: " +
                notApplicable.filterNot { it.check.mayLackSubject }.joinToString { it.check.name }
        }
    }
}

/**
 * Den Gegenstand von [check] gibt es am Ziel nicht, ohne [resourceClass] für keine Klasse. [reason] steht im Nachweis
 * und im Bericht und nennt keinen Wert des Ziels; ohne Grund ist die Zeile `FAIL`.
 */
data class ConnectorNotApplicable(val check: ConnectorCheck, val resourceClass: String?, val reason: String?)

/**
 * Beispielwerte einer Klasse. [fields] nennt jedes Feld, das der Deskriptor für sie führt; [documentedFields] die
 * Angaben zu Kennung, Eigentum und Teilen, die die Dokumentation des Connectors darüber hinaus nennt.
 */
class ConnectorClassSample(
    val resourceClass: String,
    val fields: List<ConnectorFieldSample>,
    /** Mindestens vier Mitglieder bei einer Klasse mit `ADD_MEMBER` oder `REMOVE_MEMBER`. */
    val members: List<String> = emptyList(),
    /** Ob das Ziel das Entfernen des letzten Mitglieds zulässt. */
    val lastMemberRemovable: Boolean = true,
    /** Ein Feld des Ziels mit Wert, das der Deskriptor nicht nennt. */
    val unlisted: Pair<String, TypedValue>? = null,
    val documentedFields: Set<String> = emptySet(),
    /** Zahl der Objekte, die `list` auf mindestens zwei Seiten nennt. */
    val inventoryObjects: Int = 5,
)

/** Beispielwerte eines Felds und was das Ziel an ihm zulässt. */
class ConnectorFieldSample(
    val name: String,
    /** Zwei verschiedene Einträge. */
    val first: TypedValue,
    val second: TypedValue,
    /** Ob das Feld am Ziel mehrere Einträge zugleich führt. */
    val multiple: Boolean = false,
    /** Ob das Ziel das Feld nach der Anlage ändern lässt. */
    val changeable: Boolean = true,
    /** Ob das Ziel den Wert ohne Nachfolger entfernt. */
    val clearable: Boolean = true,
    /** Ob das Ziel denselben Eintrag mehrfach führen kann. */
    val duplicable: Boolean = false,
    /** Eine Menge über der Höchstzahl des Ziels; leer ohne Höchstzahl. */
    val aboveLimit: Set<TypedValue> = emptySet(),
    /** Eine Menge, die das Ziel auf mindestens zwei Seiten liefert; leer, wenn es nicht seitenweise liefert. */
    val acrossPages: Set<TypedValue> = emptySet(),
    /** Der Wert für „alle“, den das Ziel in ein leeres Feld einsetzt. */
    val insertedForAll: TypedValue? = null,
    /** Der Wert für „keine“, den das Ziel in ein leeres Feld einsetzt; das Lesen nennt ihn nicht. */
    val insertedForNone: TypedValue? = null,
) {
    init {
        require(first != second) { "Der Prüfaufbau nennt für ein Feld zweimal denselben Eintrag" }
        require(insertedForAll == null || insertedForNone == null) {
            "Ein leeres Feld trägt am Ziel einen Wert für alle oder für keine, nicht beide"
        }
    }
}
