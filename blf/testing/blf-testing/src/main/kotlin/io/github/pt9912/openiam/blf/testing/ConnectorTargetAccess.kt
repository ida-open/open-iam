package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.provisioning.api.TargetConnector
import io.github.pt9912.openiam.blf.provisioning.api.TargetSession

/** Eingriffe und Störungen, die der Aufrufer am Ziel herstellt, während der Connector arbeitet. */
interface ConnectorTargetDisturbance {
    /**
     * Führt [action] einmal aus, nachdem der Connector zuletzt gelesen hat und bevor sein nächster schreibender
     * Zielaufruf wirkt, auch wenn er dann eine Sperre hält. Das Schließen hebt eine nicht ausgelöste Vormerkung auf.
     */
    fun beforeNextWrite(action: () -> Unit): AutoCloseable

    /**
     * Führt [action] einmal aus, unmittelbar bevor der Connector die nächste Sperre nimmt, die andere Schreiber
     * ausschließt. Nimmt er keine, läuft [action] nicht, und die Zeilen zum Eingriff vor der Sperre sind `OMITTED`. Ob
     * der Connector wirklich keine nimmt, prüft allein der Aufrufer. Das Schließen hebt eine nicht ausgelöste
     * Vormerkung auf.
     */
    fun beforeNextLock(action: () -> Unit): AutoCloseable

    /** Stellt [fault] für das Objekt her, ohne [externalKey] für den Bestand der Klasse; das Schließen hebt es auf. */
    fun impose(fault: ConnectorFault, resourceClass: String, externalKey: String?): AutoCloseable

    /**
     * Ab jetzt enthält jede Antwort des Ziels an den Connector [ConnectorContractSetup.credential]. Die Zielaufrufe des
     * Connectors, deren Nummer seit Beginn in [refused] liegt (der erste hat die Nummer 1), weist das Ziel ab; sie
     * ändern nichts, und ihr Fehlertext enthält den Wert ebenso. Gezählt wird jeder Aufruf, den
     * [ConnectorTargetAccess.calls] zählt, gleich welcher Art und zu welchem Objekt. Das Schließen hebt die Störung
     * auf.
     */
    fun exposeCredential(refused: IntRange): AutoCloseable
}

/**
 * Mittel des Aufrufers am Ziel, an dem [TargetConnector] geprüft wird. Sie wirken am Connector vorbei, ihre eigenen
 * Zielaufrufe zählt [calls] nicht.
 */
interface ConnectorTargetAccess : ConnectorTargetDisturbance {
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
     * Setzt das Objekt wie [put] auf dem Weg eines anderen Schreibers, während der Connector arbeitet. Weist das Ziel
     * das allein wegen einer Sperre des Connectors ab, ist das Ergebnis [ConnectorIntervention.LOCKED_OUT]; jede andere
     * Abweisung ist eine Ausnahme.
     */
    fun intervene(
        resourceClass: String,
        externalKey: String,
        content: ConnectorTargetObject,
    ): ConnectorIntervention {
        put(resourceClass, externalKey, content)
        return ConnectorIntervention.EFFECTIVE
    }

    /**
     * Ob das Objekt, dessen [field] bzw. ohne Angabe dessen Mitgliedermenge jetzt leer ist, am Ziel etwas zulässt, das
     * es mit einem Eintrag nicht zuließ.
     */
    fun opensWhenEmpty(resourceClass: String, externalKey: String, field: String?): Boolean

    /** Alles, was der Connector seit dem Aufbau in Log, Trace und Metrik ausgab. */
    fun log(): String
}

/** Ergebnis eines Eingriffs am Ziel, während der Connector arbeitet. */
enum class ConnectorIntervention {
    /** Der Inhalt steht am Ziel. */
    EFFECTIVE,

    /** Das Ziel wies den Eingriff wegen einer Sperre des Connectors ab; der Inhalt ist unverändert. */
    LOCKED_OUT,
}

/**
 * Gezählte Zielaufrufe des Connectors. [writing] zählt nur den Aufruf, der den wirksamen Zustand ändern kann, bei einem
 * Entwurf die Übernahme, auch eine abgewiesene oder unbeantwortete. [reading] zählt jeden anderen Aufruf, auch Sperren,
 * Füllen, Prüfen, Verwerfen und Freigeben. Das gilt allein für die Zählung; den Ausgang eines stehen gebliebenen
 * Entwurfs regelt SPEC-678 Nr. 1. [withCredential] zählt die Antworten und Fehlertexte des Ziels an den Connector, die
 * [ConnectorContractSetup.credential] enthielten.
 */
data class ConnectorTargetCalls(val reading: Int, val writing: Int, val withCredential: Int)

/** Störungen, die [ConnectorTargetDisturbance.impose] am Ziel herstellt. */
enum class ConnectorFault {
    /** Das Ziel liefert nur einen Teil des Bestands und sagt das. */
    INVENTORY_INCOMPLETE,

    /** Das Ziel liefert den Bestand nicht. */
    INVENTORY_UNREADABLE,

    /** Die zweite Seite der Einträge eines Felds fällt aus. */
    ENTRY_PAGE_LOST,

    /**
     * Das Ziel beantwortet den schreibenden Aufruf zum Objekt nicht und führt ihn erst mit dem Ende der Störung aus,
     * bei einem Entwurf die Übernahme.
     */
    WRITE_DELAYED,

    /** Das Ziel nennt nicht, ob das Objekt aktiv ist; das Konto darf es lesen. */
    STATE_NOT_SHOWN,
}

/**
 * Ein Objekt am Ziel. [fields] führt die Einträge, wie das Ziel sie führt, auch doppelte; [unlisted] die Felder, die
 * der Deskriptor nicht nennt. Kennt das Ziel kein Aktivsein, ist [active] wahr.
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
