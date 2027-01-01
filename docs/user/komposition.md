# Eine Anwendung aus dem Framework zusammensetzen

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/specification.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Entwickler/Integrator, der eine Anwendung mit dem Framework baut. Die Komposition, also die
Verdrahtung von Kern, Ports und Adaptern zu einer lauffähigen Anwendung, bilden Sie. Das Framework liefert die
Bausteine und diese Anleitung, aber keine fertige Komposition.

**Die Beispiele** sind Ausschnitte ohne Importe; der Link davor führt zur ganzen Datei. `Basiskomposition` darin ist die
[Komposition der Referenzanwendung](../../referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt):
eine Vorlage für Ihre eigene, kein Baustein des Frameworks.

**So hängen die Teile zusammen:** Die Pfeile zeigen, wer wen aufruft. Der Kern kennt allein die Ports; welcher
Adapter dahinter steht, bestimmen Sie. Gezeigt sind die häufigsten Adapter. Ohne `role` können Sie eine eigene Policy am
Driven Port anbinden.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX["Ihre Komposition verdrahtet alle Teile"]
    direction LR
    subgraph EIN["Driving Adapter: rufen auf"]
      API["Ihre Oberfläche,<br/>API oder Verbraucher"]
      OIDC["Annahme von<br/>Access Tokens"]
      ITG["Integration für ein<br/>Anwendungsframework"]
    end
    DRV["Driving<br/>Ports"]
    KERN["Kern und Module<br/>des Frameworks"]
    DVN["Driven<br/>Ports"]
    subgraph AUS["Driven Adapter: setzen um"]
      DH["Datenhaltung"]
      ABL["Ablage"]
      KEY["Schlüssel und Zugangsdaten"]
      MSG["Messaging"]
      PRO["Prozessausführung"]
      TEL["Telemetrie"]
      QUE["Führende Quellen"]
      ZIE["Zielsysteme"]
    end

    API --> DRV
    OIDC --> DRV
    ITG --> DRV
    DRV --> KERN
    KERN --> DVN
    DVN --> DH
    DVN --> ABL
    DVN --> KEY
    DVN --> MSG
    DVN --> PRO
    DVN --> TEL
    DVN --> QUE
    DVN --> ZIE
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

## Eine erste IAM-Anwendung vom leeren Projekt aufbauen

**Anlass:** Sie beginnen neu und wollen Identitäten, Rollen und Zugriffe verwalten. Die Anwendung läuft in einem
JVM-Prozess; Broker und Workflow-Server brauchen Sie nicht.

**Voraussetzungen:** eine [unterstützte Java-Version](#nachschlagen-java--und-kotlin-versionen), eine
PostgreSQL-Datenhaltung, eine Schlüsselverwaltung und ein Identity Provider mit OIDC. Für dieses Beispiel mit
aktiver Ablage brauchen Sie außerdem eine **zweite, getrennte** Datenbank. Die Betriebsanleitung erklärt, wann
Sie die [Ablage ausdrücklich abschalten](betrieb-restore.md#ohne-ablage-betreiben) können.

**Schritte:**

1. Legen Sie ein Projekt für die Anwendung an, für eigene Typen oder Erweiterungen zusätzlich ein **Typmodul**: eine
   eigene Bibliothek, die nur Typdeklarationen enthält und nur von den Annotationen in `blf-api` abhängt.
   Ein eigener Typ mit seinem Provider, aus
   [`EigenerTyp.kt`](../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/EigenerTyp.kt):

   ```kotlin
   /** Beispiel: ein eigener Objekttyp mit einer Relation auf die Person, die das Gerät nutzt. */
   @ObjectType("device")
   @Relation(id = "device_user", target = "identity", max = 1)
   data class Geraet(
       @Unique @Size(min = 1, max = 64) val serial_number: String,
       @Indexed val location: String?,
   )

   /** Nennt die Typen des Typmoduls. */
   class GeraeteTypen : TypeModuleProvider {
       override val types: List<Class<*>> = listOf(Geraet::class.java)
   }
   ```

   Der `ServiceLoader` findet den Provider über die Datei
   `META-INF/services/io.github.pt9912.openiam.blf.api.TypeModuleProvider` im Typmodul; sie enthält den vollen Namen der
   Klasse.
2. Binden Sie die [Bausteine](#nachschlagen-bausteine) ein, auch die
   [verlangten Typartefakte](#nachschlagen-verlangte-typartefakte) der IAM-Module. Fehlt ein verlangter Typ, etwa
   `identity` oder `role`, scheitert die Initialisierung:

   ```kotlin
   dependencies {
       implementation(platform("io.github.pt9912.openiam:blf-bom:1.0.0"))        // Versionen sind Platzhalter
       implementation(platform("io.github.pt9912.openiam:open-iam-bom:1.0.0"))

       implementation("io.github.pt9912.openiam:blf-engine")
       implementation("io.github.pt9912.openiam:blf-catalog")
       implementation("io.github.pt9912.openiam:blf-security")
       implementation("io.github.pt9912.openiam:blf-process")
       implementation("io.github.pt9912.openiam:blf-policy")
       implementation("io.github.pt9912.openiam:blf-persistence-postgresql")
       implementation("io.github.pt9912.openiam:blf-archive-postgresql")
       implementation("io.github.pt9912.openiam:blf-security-oidc")

       implementation("io.github.pt9912.openiam:open-iam-api")
       implementation("io.github.pt9912.openiam:open-iam-identity")
       implementation("io.github.pt9912.openiam:open-iam-access")
       implementation("io.github.pt9912.openiam:open-iam-governance")
       implementation("io.github.pt9912.openiam:open-iam-identity-types")
       implementation("io.github.pt9912.openiam:open-iam-access-types")

       testImplementation("io.github.pt9912.openiam:blf-testing")
   }
   ```

   Wollen Sie Zielsysteme versorgen, kommen `open-iam-provisioning`, `open-iam-provisioning-types` und je Ziel ein
   Connector dazu.
3. [Verdrahten Sie die Ports](#ports-verdrahten). `SecretProvider` liefert auch die Zugangsdaten der Ablage.
4. Binden Sie [OIDC an](#access-tokens-eines-identity-providers-annehmen) und
   [bestimmen Sie den Mandanten](#den-mandanten-eines-aufrufs-bestimmen). Der Eintrag des Ausstellers nennt die
   Mandanten, für die er gilt, also auch den, den Sie in Schritt 8 anlegen.
5. [Legen Sie die Schemata an](#das-datenbankschema-aktuell-halten) (Datenhaltung und Ablage). Die abgeleitete
   Schemadatei führt in diesem Aufbau die Tabellen `obj_identity`, `obj_org_unit`, `obj_role` und `obj_access_offer`.
   Fehlt eine, ist das Typartefakt nicht auf dem Classpath; die Initialisierung scheitert dann mit
   `TYPE_REGISTRATION_INVALID` und nennt die `typeId` in `parameter`.
6. Setzen Sie `INSTALLATION_ID` und [initialisieren](#das-framework-initialisieren) Sie.
7. Übergeben Sie die
   [Liste der Freigabeschlüssel](autorisierung-einrichten.md#die-liste-der-freigabeschlüssel-übergeben)
   der Installation und aktivieren Sie das
   [Modell der Installation](autorisierung-einrichten.md#das-erste-berechtigungsmodell-erstellen).
8. [Legen Sie den ersten Mandanten an](mandanten-verwalten.md#einen-mandanten-anlegen), samt seinen Schlüsseln, und
   [nehmen Sie ihn in Betrieb](autorisierung-einrichten.md#einen-neuen-mandanten-in-betrieb-nehmen).
9. [Legen Sie die erste Rolle an](zugriffe-verwalten.md#eine-rolle-anlegen-oder-ändern).

**Erfolg:** `initialize` meldet `READY`, der Mandant ist `ACTIVE`, und eine Zugriffsanfrage auf die erste Rolle lässt
sich stellen, genehmigen und wird ausgeführt.

**Wenn es scheitert:** [Fehlerkennungen der Initialisierung](#nachschlagen-fehlerkennungen-der-initialisierung). Wird
nach der Initialisierung jede Aktion verweigert, prüfen Sie zuerst, ob ein Berechtigungsmodell aktiv ist, und ob der
Aussteller des Tokens für den Mandanten gilt.

**Grenzen:** Dieser Aufbau versorgt keine Zielsysteme, liest keine führende Quelle und bindet keinen Broker; die
Aufgaben dazu stehen unten. Das [Aufbewahrungsverfahren](betrieb-audit.md#das-aufbewahrungsverfahren-ausführen) des
Audits plant das Framework nicht.

## Bausteine auswählen und einbinden

**Wann:** zu Beginn und bei jedem Wechsel des Release.

**Voraussetzungen:** Java und Kotlin in einer [unterstützten Version](#nachschlagen-java--und-kotlin-versionen).

**Schritte:**

1. Wählen Sie die [Bausteine](#nachschlagen-bausteine).
2. Binden Sie sie über die BOMs ein, wie in der
   [ersten IAM-Anwendung](#eine-erste-iam-anwendung-vom-leeren-projekt-aufbauen): `blf-bom` für `blf-*`, `open-iam-bom`
   für `open-iam-*`. Beide Familien werden getrennt versioniert; `open-iam-bom` nennt die passende Spanne der
   `blf`-Versionen. Das Maven-Repository nennt die Release-Dokumentation.
3. Packen Sie Bausteine um, etwa in ein gemeinsames JAR, übernehmen Sie die Dateien unter `META-INF/open-iam/modules/`.
   Ein Baustein ohne diese Versionsangabe wird nicht geprüft.

**Erfolg:** Alle Artefakte je Familie stammen aus demselben Release, und die Initialisierung gelingt.

**Wenn es scheitert:**

| Fehlerbild | Ursache |
|---|---|
| `PORT_NOT_CONFIGURED` mit dem Artefakt, vor jedem Zugriff auf die Datenhaltung | verschiedene Versionen innerhalb einer Familie, dasselbe Artefakt in zwei Versionen, eine `blf`-Version außerhalb der Spanne oder `blf-engine` ohne Versionsangabe |
| Fehler der Java-Laufzeit beim Verdrahten | unverträgliche Klassen |

**Grenzen:** Jedes Release enthält alle Bausteine seiner Familie; welche Sie nutzen, entscheiden Sie. Kein Adapter und
keine Integration ist Pflicht, und keiner ist bevorzugt. Für ein anderes Produkt oder einen eigenen Transport
[schreiben Sie den Adapter selbst](eigenen-adapter-schreiben.md).

**Ohne Provisionierung:** Lassen Sie `open-iam-provisioning` und die Ziele in Ihrer Komposition weg; in der Vorlage
`Basiskomposition` ist das `provisioningEnabled = false` ohne Ziele. Braucht ein Eintrag der Löschablage ein
installiertes Modul, das jetzt fehlt, scheitert der Start mit `PORT_NOT_CONFIGURED` und dem Artefaktnamen.

## Ports verdrahten

**Wann:** beim Aufbau Ihrer Komposition. Betriebsform und Adapter bestimmen Sie.

**Schritte:**

1. Binden Sie die [Ports je Modul](#nachschlagen-ports-je-modul). Für `SecretProvider`, `AuditKeyProvider`,
   `LookupKeyProvider`, `CursorKeyProvider` und `SystemRoleProvider` liefert das Framework keinen Adapter; setzen Sie
   [ihre Verträge](eigenen-adapter-schreiben.md#nachschlagen-besonderheiten-je-port) selbst um.
2. Ergänzen Sie die [Zielkonfiguration](#zielsysteme-in-die-komposition-aufnehmen) und, bei Prozessen, deren
   [Ereignistypen und Activities](#prozesse-ausführen).
3. [Richten Sie die Ablage ein](betrieb-restore.md#ablage-außerhalb-der-datenhaltung-einrichten) oder
   [schalten Sie sie ausdrücklich ab](betrieb-restore.md#ohne-ablage-betreiben). Binden Sie einen Messaging-Adapter,
   richten Sie auch [den Broker](betrieb-messaging.md#dauerhaftigkeit-im-messaging-broker) ein.
4. [Sichern Sie die Auslöser des Betreibers ab](betrieb-restore.md#auslöser-des-betreibers-absichern) und planen Sie
   den regelmäßigen Aufruf des
   [Aufbewahrungsverfahrens](betrieb-audit.md#das-aufbewahrungsverfahren-ausführen) ein; das Framework plant keinen
   Lauf.
5. Bestimmen Sie an Ihren Driving Adaptern
   [den Mandanten jedes Aufrufs](#den-mandanten-eines-aufrufs-bestimmen).

**Beispiel:** Eine Funktion gibt der Vorlage `Basiskomposition` ihre Ports, aus
[`Verdrahtung.kt`](../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/Verdrahtung.kt):

```kotlin
fun verdrahten(
    installationId: String,
    datenhaltung: () -> Connection,
    ablage: PostgresArchive,
    typen: TypeRegistry,
    rechte: Collection<Grant>,
    zugangsdaten: SecretProvider,
    suchschluessel: LookupKeyProvider,
    auditschluessel: AuditKeyProvider,
    ziele: List<ZielKonfiguration> = emptyList(),
    restore: RestoreNotice? = null,
): Basiskomposition = Basiskomposition(
    installationId = installationId,
    connections = datenhaltung,
    registry = typen,
    grants = rechte,
    identityDeletionArchive = ablage,
    identityMarkArchive = ablage,
    secrets = zugangsdaten,
    identityLookupKeys = suchschluessel,
    auditKeys = auditschluessel,
    targets = ziele,
    correlationIdTokenMaxLength = "64",
    restore = restore,
)
```

Der Aufruf baut die Vorlage und initialisiert sie zugleich; `restore` ist die Restore-Angabe. In Ihrer Komposition
[rufen Sie `initialize` selbst](#das-framework-initialisieren). Was das Beispiel nicht nennt, füllt die Vorlage still
mit Werten der Referenzanwendung; nennen Sie deshalb immer:

| Angabe | Im Beispiel | In Ihrer Anwendung |
|---|---|---|
| Policy | Mit `role` gilt das [Berechtigungsmodell](autorisierung-einrichten.md#das-erste-berechtigungsmodell-erstellen) des Mandanten. Ohne aktives Modell verweigert die Policy Fachaktionen. | Ohne `role` gelten die festen Zuteilungen aus `grants` oder Ihre eigene Policy. Bei der festen Zuteilung folgen Attribute dem Recht am Objekt; wer ändert, braucht dazu `object.read`. Eine eigene Zuteilung von `attribute.read` oder `attribute.write` wirkt nicht. Ein einzelnes Attribut sperren Sie mit dem Berechtigungsmodell oder einer eigenen Policy. |
| Kennung der Installation | `installationId` | Ihre [`INSTALLATION_ID`](betrieb-restore.md#die-eingaben-des-betreibers-festlegen), je Installation eine andere |

**Beispiel für Zugangsdaten und Suchschlüssel:** Beide Ports fragen Ihre eigene Verwaltung, aus
[`Schluesselverwaltung.kt`](../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/Schluesselverwaltung.kt):

```kotlin
class TresorSecretProvider(private val tresor: (SecretRef) -> SecretValue?) : SecretProvider {
    override fun resolve(ref: SecretRef): SecretValue =
        tresor(ref) ?: throw NoSuchElementException("Kein Secret zu ${ref.scope}/${ref.name}")
}
```

```kotlin
class BestandLookupKeyProvider(private val bestand: () -> List<Suchschluessel>) : LookupKeyProvider {
    override fun activeKeyId(tenantId: TenantId, purpose: LookupPurpose): String =
        readableKeyIds(tenantId, purpose).last()

    override fun readableKeyIds(tenantId: TenantId, purpose: LookupPurpose): List<String> =
        bestand().filter { it.tenantId == tenantId && it.purpose == purpose }.map { it.keyId }

    override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray {
        val schluessel = bestand().first { it.tenantId == tenantId && it.keyId == keyId }
        return Mac.getInstance("HmacSHA256").run {
            init(SecretKeySpec(schluessel.wert, algorithm))
            doFinal(input)
        }
    }
}
```

`SuchschluesselImSpeicher` in derselben Datei hält zufällige Schlüssel im Speicher und dient allein dem Beispiel. Lesen
Sie den Bestand aus Ihrer Schlüsselverwaltung; rechnet sie HMAC-SHA-256 selbst, rufen Sie das in `mac` auf, und der
Schlüssel verlässt sie nicht.

**Erfolg:** [Die Initialisierung](#das-framework-initialisieren) gelingt.

**Wenn es scheitert:** `TRANSACTION_ADAPTER_NOT_CONFIGURED` (kein `UnitOfWork`; die Datenhaltung bleibt unverändert)
oder `PORT_NOT_CONFIGURED` mit dem Namen des fehlenden Ports.

Welche Identität ein Principal ist, verdrahten Sie nicht: Das führt das Framework selbst
([Principals zuordnen](autorisierung-einrichten.md#principals-identitäten-zuordnen)).

## Lange lesende Aufrufe begrenzen

Ein lesender Aufruf an Objekten, Beziehungen, Regeln und der Suche nach Werten entscheidet und liest auf einem Stand.
Bis zu seinem Ende wartet jede Änderung an Rechten und jeder Übergang des Mandanten, etwa eine Sperre. Solange
eine solche Änderung wartet, warten auch alle später beginnenden Aufrufe des Mandanten. Halten Sie lesende Aufrufe
deshalb kurz:

- Begrenzen Sie Seiten von `list`, `listRelations` und der Suche mit `limit`.
- Lassen Sie eine eigene Policy schnell antworten; rufen Sie darin keinen entfernten Dienst.
- Rufen Sie keinen lesenden Port aus einer offenen Transaktion. Das ist ein Programmfehler und endet sofort.

**Rechte technischer Dienste:** Ein Dienst, der Objekte ändert, löscht oder verknüpft, braucht `object.read` am Objekt,
`attribute.read` an den geänderten Attributen und `object.read` am Ziel einer entfernten Beziehung. Kennungen von Typen,
Attributen und Beziehungsarten stehen in Fehlermeldungen und Audit; legen Sie darin keine vertraulichen Angaben ab.

## Das Datenbankschema aktuell halten

**Wann:** vor dem ersten Betrieb und bei jedem Release, das die Typen ändert. Das Framework migriert die Datenbank
nicht und führt auch bei der Initialisierung kein DDL aus.

**Voraussetzungen:** eine Datenbankrolle, die DDL darf, und eine Betriebsrolle ohne DDL-Rechte.

**Schritte** (Vorschlag, die Verwendung ist kein Zwang):

1. Bauen Sie die Typmodule in der neuen Version.
2. Leiten Sie im Build die Schemadatei ab. Der Persistenzadapter erzeugt sie aus den registrierten Typen in einem
   neutralen Format; jede mandantengebundene Tabelle trägt `tenant_id`. Vorlage:
   [`Referenzschema.kt`](../../referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/Referenzschema.kt).
   Erzeugen Sie daraus die Skripte Ihres Datenbankprodukts.
3. Wenden Sie die Skripte mit der DDL-Rolle an.
4. Starten und initialisieren Sie die neue Version mit der Betriebsrolle.

Die [Ablage](betrieb-restore.md#ablage-außerhalb-der-datenhaltung-einrichten) hat ein eigenes Schema in einer eigenen
Datenbank, das Sie ebenfalls selbst anlegen.

**Erfolg und Grenzen:** Das Framework prüft **nicht**, ob das Schema zu den Typen passt; prüfen Sie das selbst. Es
bietet einen Vergleich zweier Snapshots an; was Sie mit dem Ergebnis tun, etwa migrieren oder ablehnen, entscheiden
Sie. Es gibt ein Schema für alle Mandanten und einen Typbestand je Installation. Eine Änderung der Typen ist ein neues
Release Ihrer Anwendung und gilt ab der Initialisierung mit ihm für alle Mandanten; das Framework lädt Typen nicht nach.

## Das Framework initialisieren

**Wann und wer:** Ihre Komposition, **je Prozess genau einmal und ausdrücklich**. Das Framework startet nicht selbst;
weder Konstruktion noch Verdrahtung initialisieren. Mit einer
[Integration](#mit-spring-boot-oder-micronaut-verdrahten) übernimmt diese den Aufruf.

**Voraussetzungen:** Ports und Konfiguration sind verdrahtet, die Schemata angelegt.

**Schritte:**

1. Rufen Sie `initialize` des Ports `FrameworkLifecycle` auf; nach einem Restore
   [mit der Restore-Angabe](betrieb-restore.md#datenhaltung-wiederherstellen).
2. Übergeben Sie danach die
   [Liste der Freigabeschlüssel](autorisierung-einrichten.md#die-liste-der-freigabeschlüssel-übergeben) und die
   [Betreiberbindungen](ziele-und-quellen.md#betreiberbindungen-übergeben).
3. Bedienen Sie Anfragen.

**Beispiel:** Die Funktion hält diese Reihenfolge ein und meldet Fehler, nicht erreichbare Ports und Abweichungen der
Transportabsicherung an Ihre Überwachung. Die übrigen Felder des Berichts werten Sie ebenso aus. Der Ausschnitt steht in
[`Initialisierung.kt`](../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/Initialisierung.kt):

```kotlin
fun initialisieren(
    framework: FrameworkLifecycle,
    angaben: InitializationRequest,
    melden: (String) -> Unit,
    uebergaben: () -> Unit,
    anfragenAnnehmen: () -> Unit,
) {
    val bericht = try {
        framework.initialize(angaben)
    } catch (fehler: InitializationFailed) {
        val gegenstand = listOfNotNull(fehler.port, fehler.parameter, fehler.target, fehler.tenantId?.value)
        melden("Initialisierung gescheitert: ${fehler.code} $gegenstand")
        throw fehler
    }
    bericht.unreachable.forEach { melden("Nicht erreichbar: $it") }
    bericht.tlsDeviations.forEach { melden("Abweichung der Transportabsicherung: ${it.parameter}, ${it.scope}") }
    uebergaben()
    anfragenAnnehmen()
}
```

**Erfolg:** Der Zustand ist `READY`. Der Bericht nennt den Zustand der Ablage, ausstehende Einträge, die Dauerhaftigkeit
im Broker und:

| Feld | Inhalt |
|---|---|
| `unreachable` | nicht erreichbare Ports |
| `tlsDeviations` | wirksame Abweichungen der Transportabsicherung |
| `pendingTenantDeletions` | Mandanten, deren Löschung nach einem Restore noch aussteht |
| `auditVerification` | allein nach einem Restore mit Restore-Angabe: das Ergebnis der Prüfung der Audit-Ketten ([auswerten](betrieb-restore.md#die-befunde-der-audit-prüfung-nach-einem-restore-auswerten)) |

`initialize` startet die Worker, die Ihre Komposition angemeldet hat, und kehrt danach zurück, ohne auf die offene
Arbeit zu warten.

**Wie es sich verhält:**

| Lage | Verhalten |
|---|---|
| Ein Schritt scheitert | Der erste Fehler beendet die Initialisierung und nennt [Code](#nachschlagen-fehlerkennungen-der-initialisierung) und Gegenstand. Der Zustand ist wieder `CREATED`, nichts wird bedient, kein Worker läuft. Das Framework wiederholt nicht selbst und beendet den Prozess nicht; dieselbe Komposition darf `initialize` erneut aufrufen, und alle Schritte laufen erneut |
| Aufruf vor `READY` | Jede Operation jedes Driving Ports ist `NOT_INITIALIZED`, auch Auswertung, Validierung und die Übergaben des Betreibers; nichts ändert sich |
| Broker oder Workflow-Engine nicht erreichbar | Kein Fehler: Der Bericht nennt es, Verbindung und Prüfung werden wiederholt, die Outbox puffert, Prozessinstanzen warten. Bis die Prüfung des Brokers gelingt, wird nichts versandt oder empfangen |
| Zielsystem, führende Quelle, Aussteller oder Telemetrie fällt aus | Nicht geprüft; der Fehler zeigt sich am Auftrag oder Aufruf |
| Datenbankschema passt nicht zu den Typen | Nicht geprüft |
| Befund der Audit-Prüfung nach einem Restore | Kein Fehler; werten Sie ihn selbst aus |
| Ablage nicht erreichbar | Bei aktiver Ablage scheitert die Initialisierung. Eine ausdrücklich abgeschaltete Ablage wendet die Instanz beim Start nicht an |
| Erneuter Aufruf nach `READY` | Liefert den ersten Bericht ohne Wirkung |
| Mehrere Instanzen | Dürfen gleichzeitig initialisieren; jede nimmt offene Aufträge wieder auf |

## Die Form der Korrelationskennung festlegen

**Wann:** vor `initialize`, wenn Ihre Umgebung Korrelationskennungen vergibt, die keine UUID sind. Ohne Festlegung
nimmt das Framework allein UUIDs an, in Klein- oder Großschreibung; dann ist nichts zu tun.

**Voraussetzungen:** Sie stellen sicher, dass Ihre Kennungen **keine Personendaten** tragen, etwa keine Namen oder
Benutzerkennungen. Das Framework prüft das nicht: Die Kennung steht in Ereignissen, im unveränderlichen Audit und im
Protokoll und bleibt dort auch, wenn Sie eine Identität löschen.

**Schritte:**

1. Setzen Sie `CORRELATION_ID_TOKEN_MAX_LENGTH` auf die Höchstlänge Ihrer Kennungen, eine ganze Zahl von 36 bis 128;
   im [Beispiel](#ports-verdrahten) ist es `correlationIdTokenMaxLength`.
2. Setzen Sie in allen Instanzen der Installation denselben Wert; das Framework vergleicht ihn nicht.
3. Initialisieren Sie.

**Erfolg:** Angenommen werden 1 bis so viele Zeichen aus `A` bis `Z`, `a` bis `z`, `0` bis `9`, `.`, `_`, `:` und `-`,
auch weiterhin jede UUID. Das Framework wandelt keine Kennung um: Groß- und Kleinschreibung unterscheiden zwei
Kennungen, auch bei derselben UUID; eine Instanz, die auf eine wartet, erfüllt die andere nicht. Das Framework selbst
vergibt UUIDs.

**Wenn es scheitert:** Ein Wert außerhalb der Grenzen ist `INSTALLATION_CONFIGURATION_INVALID`; ein Aufruf mit einem
anderen Zeichen oder einer längeren Kennung ist `SCHEMA_VALIDATION_FAILED` ohne Wirkung.

**Folge eines Wechsels:** Gespeicherte Ereignisse und Prozessinstanzen behalten ihre Kennung und laufen weiter. Nehmen
Sie die Festlegung zurück, weist das Framework neue Aufrufe mit einer solchen Kennung ab.

## Das Framework abschalten

**Wann:** beim Anhalten der Anwendung.

1. Rufen Sie `shutdown(timeout)` auf. Ohne Angabe gilt `FRAMEWORK_SHUTDOWN_TIMEOUT` (30 Sekunden).
2. Neue Aufrufe und neue Arbeit werden nicht mehr angenommen; laufende Aufrufe und Transaktionen enden bis zur Frist.

**Erfolg:** Der Zustand ist `CLOSED`. Der Bericht zählt, was offen blieb (`unfinished`); es wird später wieder
aufgenommen. Ein weiterer Aufruf hat keine Wirkung.

**Grenzen:** Erneut initialisieren Sie nur mit einer neuen Komposition. `shutdown` während der Initialisierung bricht
sie nach dem laufenden Schritt ab.

## Mit Spring Boot oder Micronaut verdrahten

**Wann:** wenn Ihre Anwendung eines dieser Frameworks nutzt; beide Integrationen sind optional.

**Voraussetzungen:** je Integration eine unterstützte Hauptversion des Anwendungsframeworks; für `blf-micronaut`
Java 25 oder neuer.

**Schritte:**

1. Binden Sie `blf-spring-boot-starter` oder `blf-micronaut` ein.
2. Stellen Sie die Implementierungen der Ports als Beans bereit. Die Integration bindet **keinen Adapter von sich
   aus**.
3. Setzen Sie die Konfigurationsschlüssel des Frameworks unverändert in der Konfiguration Ihres Anwendungsframeworks,
   für einen Restore `restore.id`, `restore.restoredAt`, `restore.lastKnownSequences` und
   `restore.installationSequence`.
4. Starten Sie den Container. Die Integration ruft `initialize` **selbst** genau einmal auf, bevor der Container die
   Anwendung als bereit meldet; abschalten lässt sich das nicht. Beim Anhalten ruft sie `shutdown`.

**Erfolg:** Der Container meldet die Anwendung als bereit.

**Wenn es scheitert:** Der Start bricht mit Code und Gegenstand der Ursache ab
([Fehlerkennungen](#nachschlagen-fehlerkennungen-der-initialisierung)). Ein nicht erreichbarer
Broker oder eine nicht erreichbare Workflow-Engine ist kein Fehler.

**Ohne Integration:** Schreiben Sie eine Klasse, die der Container als Bean führt. Sie erhält das `FrameworkLifecycle`,
das Ihre Komposition aus den Ports bildet, aus
[`Behaelter.kt`](../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/Behaelter.kt):

```kotlin
class FrameworkBean(
    private val framework: FrameworkLifecycle,
    private val angaben: InitializationRequest,
) : AutoCloseable {
    /** Für die Bereitschaftsprüfung des Containers. */
    val bereit: Boolean get() = framework.state() == LifecycleState.READY

    /** Ein Fehler bricht den Start des Containers ab. */
    fun starten() {
        framework.initialize(angaben)
    }

    override fun close() {
        framework.shutdown()
    }
}
```

Den Bericht werten Sie auch hier aus, und die [Übergaben nach der Initialisierung](#das-framework-initialisieren)
gehören in `starten`. Gibt es Übergaben, melden Sie die Anwendung erst danach als bereit.

Mit `blf-spring-boot-starter` oder `blf-micronaut` entfällt diese Klasse, weil die Integration beide Aufrufe selbst
macht.

**Grenzen:** Spring Boot verdrahtet per Auto-Konfiguration, Micronaut zur Übersetzungszeit ohne Reflexion und ohne
Durchsuchen des Classpath zur Laufzeit. Verlassen Sie sich bei `blf-micronaut` nicht darauf, dass der HTTP-Server erst
nach der Initialisierung startet; prüfen Sie es. Vor `READY` weist jeder Driving Port mit `NOT_INITIALIZED` ab.

## Alles in einem JVM-Prozess betreiben

**Wann:** wenn Sie keinen verteilten Betrieb brauchen. Es braucht keinen IAM-Server, kein HTTP, kein Kubernetes, keinen
Message Broker und keinen Workflow-Server. Diese Form ist produktiv nutzbar und kein reiner Testmodus. Ohne Netzwerk
nutzbar ist allein der Kern: Dauerhaft gespeichert wird über eine Umsetzung der Persistenz-Ports, und der mitgelieferte
Persistenzadapter braucht eine Datenbank.

So unterscheidet sich der eine Prozess vom [Betrieb mit mehreren Services](#auf-mehrere-services-verteilen):

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TB
  subgraph BGBOX[" "]
    direction TB
    subgraph MEHRERE["Mehrere Services"]
      direction TB
      BR["Messaging-Broker"]
      S1["Service<br/>mit Framework"]
      S2["Service<br/>mit Framework"]
      D2[("Eine Datenhaltung")]
      BR <-->|"Ereignisse"| S1
      BR <-->|"Ereignisse"| S2
      S1 --> D2
      S2 --> D2
    end
    subgraph EINER["Ein JVM-Prozess"]
      direction TB
      A["Ihre Anwendung mit<br/>Framework und Workern"]
      D1[("Eine Datenhaltung")]
      A --> D1
    end
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

1. Binden Sie keinen Messaging-Adapter und keinen Prozess-Adapter.
2. Wollen Sie auf Ereignisse reagieren, melden Sie je Verbraucher vor `initialize` einen `LocalEventConsumer` an, mit
   `consumerId` (höchstens 64 Zeichen aus `[a-z0-9-]`) und den Ereignistypen.
3. Verdrahten Sie alle Ports lokal und initialisieren Sie.

**Erfolg:** Objekt- und Relationsänderung, Audit, Ausgangsnachricht (Outbox) und die Anlage der Neuberechnungsaufträge
liegen in **einer** lokalen Transaktion.

**Hintergrundarbeit:** Lokale Worker holen die Arbeit aus einer persistenten Warteschlange; nach einem Neustart setzen
sie fort, ohne doppelte fachliche Wirkung.

| Worker | Arbeit | Betrieb |
|---|---|---|
| `RecalculationWorker` (`blf-engine`) | Neuberechnungen, Aktivierungen, Fortsetzen wartender Prozessinstanzen nach einem Ereignis | eigene Fäden: `start`, `close` |
| `ProcessWorker` (`blf-process`) | Schritte der Prozesse | eigene Fäden: `start`, `close` |
| `PseudonymizationRunWorker` (`blf-security`) | Abgleich des Schlüsselbestands und Läufe der Pseudonymisierung; nur mit Schlüsselverwaltung | eigener Faden: `start`, `close` |
| `IssuerRejectionWorker` (`blf-security`) | Abweisungen am Aussteller zusammenfassen | eigener Faden mit `start` und `close` |
| `ProvisioningWorker` (`open-iam-provisioning`) | Aufträge an Zielsysteme | keine eigene Zeitsteuerung: Rufen Sie `runOnce` regelmäßig auf, etwa mit einem `ScheduledExecutorService`; eine Ausnahme nennen Protokoll und `lastFailure`, einen `Error` allein das Protokoll |

Die Vorlage `Basiskomposition` meldet ihre Worker nicht zur Initialisierung an. Starten Sie sie dort selbst, sobald die
Komposition bereit ist. Beenden Sie Neuberechnung, Schlüsselabgleich, Sammelarbeit und Ihren Zeitplan der
Provisionierung vor der Komposition. Die
Prozesse beendet sie selbst. Das Beispiel stammt aus
[`Hintergrundarbeit.kt`](../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/Hintergrundarbeit.kt):

```kotlin
class Hintergrundarbeit(anwendung: Basiskomposition) : AutoCloseable {
    private val neuberechnung = anwendung.worker()
    private val prozesse = anwendung.processWorker()
    private val abweisungen = anwendung.issuerRejectionWorker()

    /** Gleicht den Schlüsselbestand ab; ohne Schlüsselverwaltung gibt es ihn nicht. */
    private val schluessel = anwendung.pseudonymizationWorker()

    fun starten() {
        neuberechnung.start()
        prozesse.start()
        schluessel?.start()
        abweisungen.start()
    }

    /**
     * Die letzten Ausnahmen der Worker, für Ihre Überwachung. Nach einer Ausnahme arbeitet der Worker weiter.
     * Ein `Error` steht hier nicht. Ihn nennt das Protokoll, eine angehaltene Arbeit die Metrik `blf.work.halted`.
     */
    fun letzteFehler(): List<Throwable> = listOfNotNull(
        neuberechnung.lastFailure.get(), prozesse.lastFailure.get(), schluessel?.lastFailure?.get(),
        abweisungen.lastFailure,
    )

    /**
     * Beendet Neuberechnung, Schlüsselabgleich und Sammelarbeit. Die Prozesse beendet danach
     * `close` der Komposition, mit einer Frist von 30 Sekunden.
     */
    override fun close() {
        abweisungen.close()
        schluessel?.close()
        neuberechnung.close()
    }
}
```

**Wenn ein Worker auf einen Fehler trifft**, hängt die Folge von der Art des Fehlers ab:

| Fehler | Folge | Was Sie tun |
|---|---|---|
| Ausnahme | Der Worker versucht die Arbeit nach einer Wartezeit erneut, die Provisionierung beim nächsten `runOnce`. | `lastFailure` und Protokoll überwachen |
| `VirtualMachineError`, etwa zu wenig Speicher | Der Worker endet und ruft `endJvm` der Komposition mit Status 1. Ohne Ihre Angabe endet die JVM sofort mit `Runtime.halt(1)`, **ohne Shutdown-Hooks**. | Den Prozess von Ihrer Plattform neu starten lassen |
| Anderer `Error` bei einem Auftrag, dessen Versuche zählen | Die Arbeit läuft nach einer Wartezeit weiter. Der Auftrag kommt nach Ablauf seiner Übernahme wieder, bis seine Versuche erschöpft sind. | Den Auftrag und seine Eingaben prüfen; das Protokoll nennt nur Arbeit und Fehlerart, nicht die Ursache |
| Anderer `Error` bei sonstiger Arbeit | Diese Instanz der Anwendung hält die Arbeit an, die übrigen Arbeiten laufen weiter. Auch ein neu erzeugter Worker derselben Komposition nimmt sie nicht auf. | Ursache beheben und die Instanz neu starten |

Welche Arbeit steht, nennen `blf.work.halted` und für die Provisionierung `iam.work.halted`, siehe
[Wenn eine Arbeit insgesamt steht](auftraege-und-warteschlangen.md#wenn-eine-arbeit-insgesamt-steht). Übergeben Sie der
Komposition dafür `engineObservability`. Ein eigenes `endJvm` muss die JVM ebenfalls beenden: Der Worker läuft danach
nicht weiter. Verlassen Sie sich nicht auf Shutdown-Hooks: Bei einem `VirtualMachineError` laufen sie nicht.

**Fäden der Prozesse:** Ohne Prozess-Adapter führt der `ProcessWorker` `PROCESS_WORKER_THREADS` Fäden je Replikat,
ohne Angabe 2; ein einzelner lange laufender Schritt hält so die Prozesse der übrigen Mandanten nicht auf. Bei der
`Basiskomposition` setzen Sie die Zahl mit `processWorkerThreads`. Ein Wert unter 2 ist
`INSTALLATION_CONFIGURATION_INVALID`. Mit Prozess-Adapter bleibt es bei einem Faden.

**Prozesse anhalten:** Nach `close(timeout)` beginnt der `ProcessWorker` keinen neuen Aufruf mehr. Er wartet höchstens
`timeout` auf die laufenden und nennt, wie viele danach noch laufen; ohne Angabe gilt `FRAMEWORK_SHUTDOWN_TIMEOUT`
(30 Sekunden). `close(timeout)` der `Basiskomposition` hält auch die Worker an, die ihr `processWorker` erzeugt hat,
alle zusammen mit einer Frist. Sie nimmt ab dem Aufruf keine Nachricht des Brokers mehr an. Rufen Sie `close` der
`Basiskomposition` einmal auf: Ein weiterer Aufruf wirkt nicht, wartet nicht und liefert 0, auch wenn noch Schritte
laufen.

Ein Schritt, der erst nach dem Ende der Komposition fertig wird, hat keine Wirkung. Seine Übernahme läuft ab und
zählt als Versuch. Sind Versuche übrig, führt ein anderes Replikat ihn danach aus. Schritte, die hinter einem
anderen warteten, verlieren dabei höchstens diesen Versuch, nie den letzten. War es für den laufenden Schritt der
letzte erlaubte Versuch, endet die Instanz `FAILED`, und ein Entzug bleibt aus. Erlauben Sie deshalb mehr als einen
Versuch und wählen Sie die Frist länger als den längsten Schritt; so lange muss auch Ihre Plattform warten.

**Gesperrter Mandant:** Beginnt eine Sperre des Mandanten, während ein Schritt übernommen ist, und endet der Schritt
nicht, zählt das nicht als Versuch. Er läuft nach dem Aufheben der Sperre erneut, auch beim letzten erlaubten Versuch.

**Ereignisse im Prozess:** Nach dem Commit erhält jeder angemeldete Verbraucher die Ereignisse seines Typs, mit
derselben Hülle wie über einen Broker.

| Frage | Antwort |
|---|---|
| Wie oft? | Mindestens einmal, ohne zugesagte Reihenfolge, und erneut, solange er `RETRY` liefert oder scheitert, auch nach einem Neustart. Machen Sie ihn idempotent |
| Welche Mandanten? | **Alle**, ohne Sicherheitskontext. Jede Nachricht trägt `tenantId`, keine Attributwerte und keine Urheber. Trennen Sie nach Mandant in Ihrem Code |
| Ein neuer Verbraucher? | Er erhält bereits zugestellte Ereignisse nicht. **Alle Instanzen führen dieselben Verbraucher**; solange das nicht so ist, etwa bei einem rollierenden Update, ist ihm keine Zustellung zugesagt. Nutzen Sie Prozesse, binden alle Instanzen den Prozesskern ein |
| Er nimmt dauerhaft nicht an? | Prozessinstanzen laufen weiter. Die Ereignisse bleiben **ohne Obergrenze** offen, und andere Verbraucher können sie erneut erhalten. Alarmieren Sie auf `blf.events.delivery.failed` und beachten Sie die Warnungen im Protokoll |
| Was bleibt gespeichert? | Je verarbeitetem Ereignis ein Eintrag ohne Inhalt, mit den auslösenden Personen, für `EVENT_CAUSES_RETENTION` (Voreinstellung 30 Tage). Bemessen Sie Datenhaltung und Frist danach |

**Nutzt die Installation einen Broker**, stellt kein Prozess im Prozess zu, auch keiner ohne Adapter; er warnt im
Protokoll, und die Ereignisse bleiben für den Broker liegen. Das gilt, sobald `initialize` eines Prozesses mit
Messaging-Adapter erfolgreich war, auch bei noch nicht erreichbarem Broker, bis der Betreiber
[ausdrücklich zurückkehrt](betrieb-messaging.md#zur-zustellung-im-prozess-zurückkehren). Ein gescheitertes `initialize`
ändert daran nichts, außer Prozess oder Datenhaltung brechen gerade beim Abschluss ab. Mit Restore-Angabe nimmt ein
gescheiterter Versuch das schon angelegte Merkmal zurück; gelingt das nicht, ist es `PERSISTENCE_UNAVAILABLE`, und der
nächste Versuch beginnt wie beim ersten Mal.

## Auf mehrere Services verteilen

**Wann:** nur wenn Ihr Betriebsmodell mehrere Services verlangt. Die Verteilung ersetzt keine fachliche Regel; sie
verteilt dieselbe Engine auf mehrere Prozesse. Dieselben Typmodule und Regelpakete laufen ohne fachliche Anpassung;
unterschiedlich sind nur Zustellung und Latenz der Ereignisse.

**Voraussetzungen:** genau **eine** transaktionale Datenhaltung für Objekte, Aufträge, Outbox und Audit, die alle
Services und Mandanten teilen (nur so bleibt der Audit-Eintrag in der Transaktion der Mutation); ein Messaging-Broker.

**Schritte:**

1. Binden Sie einen Messaging-Adapter (`blf-messaging-kafka`, `blf-messaging-nats` oder Ihren eigenen). Ein Prozess
   bindet höchstens einen, und alle Prozesse verwenden denselben Broker. Melden Sie dabei keinen `LocalEventConsumer`
   an, außer Sie erklären ihn ausdrücklich
   ([Verbraucher neben dem Broker](#verbraucher-neben-dem-broker-ausdrücklich-erklären)): Die Initialisierung scheitert
   sonst mit `EVENT_CONFIGURATION_INVALID`.
2. Setzen Sie `INSTALLATION_ID` und
   [richten Sie den Broker ein](betrieb-messaging.md#dauerhaftigkeit-im-messaging-broker). Jeder Service authentisiert
   sich mit einer eigenen Identität (mTLS oder gleichwertig), deren Rechte allein seine Ziele und Abonnements umfassen.
3. Machen Sie Ihre Verbraucher idempotent. Eine Reihenfolge ist nicht zugesagt, und eine Nachricht kann mehrfach
   ankommen. Jedes Ereignis trägt `tenantId`: Ihr Verbraucher arbeitet im Mandantenkontext der Nachricht und weist ein
   Ereignis ohne `tenantId` ab. Ereignisse tragen
   [keine Werte](betrieb-messaging.md#nachschlagen-inhalt-eines-ereignisses); wer den Zustand braucht, liest ihn
   über die Ports.
4. Binden Sie den Calculation-Verbraucher des Frameworks ein. Mit einem Messaging-Adapter entstehen
   Neuberechnungsaufträge nicht im Commit der Änderung: Er legt sie aus den Ereignissen an und dedupliziert sie.
   Läuft die [Aufbewahrungsfrist](betrieb-messaging.md#rückstände-und-aufbewahrung-versandter-ereignisse-überwachen)
   eines Ereignisses ab, bevor er das getan hat, legt das Framework die Aufträge selbst an.
5. Deklarieren Sie eigene Ereignistypen vor der Initialisierung (Form `<Name>.v<Zahl>`), wenn Ihre Prozesse welche
   erzeugen oder erwarten; in allen Prozessen, die Instanzen ausführen oder Regelpakete aktivieren, dieselben. Das
   Framework vergleicht sie nicht.
6. Soll eine externe Workflow-Engine Prozessinstanzen wecken, binden Sie deren
   [Adapter samt Worker](#prozesse-ausführen).
7. Je Release: erst [das Schema aktualisieren](#das-datenbankschema-aktuell-halten), dann alle Services starten. Alle
   laufen mit denselben Typmodulen desselben Release; das Framework vergleicht sie nicht über Prozesse hinweg. Alle
   Instanzen mit `open-iam-provisioning` führen dieselbe [Zielliste](#zielsysteme-in-die-komposition-aufnehmen).
8. Stellen Sie Abweichungen (abgeschaltete Ablage, Abweichung beim Broker, TLS) auf allen Instanzen gleich ein.

**Erfolg:** Jeder Prozess initialisiert seine Komposition selbst mit Zustand `READY`.

**Grenzen:** Ein Prozess wartet nicht darauf, was ein anderer mit weiteren Modulen anwendet. Wie Sie die Services
bereitstellen (Container, Orchestrierung), entscheidet Ihre Plattform; das Framework schreibt sie nicht vor.

## Verbraucher neben dem Broker ausdrücklich erklären

**Anlass:** Ihr Prozess hat einen Messaging-Adapter und soll trotzdem in der eigenen Anwendung auf Ereignisse reagieren.
Ohne Erklärung scheitert die Initialisierung mit `EVENT_CONFIGURATION_INVALID`, sobald ein `LocalEventConsumer`
angemeldet ist.

**Voraussetzungen:** ein gebundener Messaging-Adapter und `INSTALLATION_ID`; Sie dürfen im Broker die Rechte für das
Abonnement der Rolle `consumer` vergeben
([Rollen](betrieb-messaging.md#nachschlagen-verbraucherrollen)).

**Schritte:**

1. Melden Sie jeden Verbraucher wie sonst vor `initialize` an (`consumerId`, Ereignistypen).
2. Nennen Sie bei `initialize` alle angemeldeten Verbraucher in `InitializationRequest.brokerConsumers { consumerIds }`.
   Die Liste ist nicht leer und stimmt genau mit den angemeldeten Verbrauchern überein: Fehlt einer, oder nennt sie eine
   Kennung ohne Verbraucher, scheitert `initialize` mit `EVENT_CONFIGURATION_INVALID`, und nichts wird angelegt.
3. Erklären Sie in jedem Prozess dieselben Verbraucher. Das Framework vergleicht es nicht über Prozesse hinweg.
4. Machen Sie die Verbraucher idempotent.

**Erfolg:** Der Bericht nennt die Verbraucher in `brokerConsumers`; der Broker führt das Abonnement
`blf_<INSTALLATION_ID>_consumer`. Jedes Ereignis erreicht Ihre Verbraucher, nachdem der Broker den Versand bestätigt
hat: mindestens einmal, ohne zugesagte Reihenfolge, auf **einem** Prozess, der die Erklärung abgegeben hat, nicht auf
allen. Der Versand der Zeile hängt nicht von Ihren Verbrauchern ab.

**Nicht zugesagt und zu beachten:**

| Lage | Folge |
|---|---|
| Broker nicht erreichbar | Kein Ereignis, bis er es wieder ist |
| Ereignis vor Ihrer Erklärung versandt | Legt erst diese Initialisierung das Abonnement an, liest es ab der ältesten bewahrten Nachricht; später hinzugefügte Verbraucher erhalten Früheres nicht |
| Ein Verbraucher nimmt dauerhaft nicht an | Er hält spätere Nachrichten **auch für die übrigen Verbraucher** auf, nicht für Prozesse und Neuberechnung. Überwachen Sie `blf.events.delivery.failed` und die Warnungen im Protokoll |
| Prozess ohne Messaging-Adapter | Die Erklärung wirkt dort nicht. Ohne Broker gilt der [Betrieb in einem JVM-Prozess](#alles-in-einem-jvm-prozess-betreiben); nutzt die Installation einen Broker, ruft er keinen Verbraucher |
| Mehrere Mandanten | Die Verbraucher erhalten die Ereignisse **aller Mandanten**, auch gesperrter, ohne Sicherheitskontext; die Nachricht trägt `tenantId`, keine Werte und keine Urheber. Trennen Sie in Ihrem Code. Ein Aufruf eines Driving Ports für einen gesperrten Mandanten ist `TENANT_SUSPENDED` |

**Wenn es scheitert:** `EVENT_CONFIGURATION_INVALID` (Verbraucher und Erklärung stimmen nicht überein),
`INSTALLATION_CONFIGURATION_INVALID` (`INSTALLATION_ID` fehlt). Ein Ereignis mit verändertem Inhalt oder nach Ablauf
der Aufbewahrungsfrist erreicht keinen Verbraucher; es zählt in `blf.events.rejected`.

**Rückzug:** Nennt eine spätere Initialisierung keine Erklärung, nimmt der Prozess das Abonnement nicht mehr; es bleibt
beim Broker, bis Sie es entfernen.

## Den Mandanten eines Aufrufs bestimmen

**Wann:** für jeden Driving Adapter. Jeder Aufruf eines Ports trägt einen **Mandantenkontext**; er steht in den
Eingaben und im Sicherheitskontext, und die Driven Ports bekommen ihn mit. Er ist Pflicht. Welche Felder
ein Sicherheitskontext hat, zeigt die [Tabelle](#nachschlagen-sicherheitskontext-aus-dem-token). Principal, Aussteller
und Berechtigungen stammen aus der geprüften Anmeldung.

**Voraussetzungen:** Sie kennen jeden Aussteller, dessen Principals der Adapter annimmt, und die Mandanten, für die
er gelten soll.

**Schritte:**

1. Wählen Sie die Quelle: ein Claim des Tokens (der OIDC-Adapter liest einen Claim, den die Konfiguration benennt), der
   Pfad, ein Header oder eine eigene Quelle. Ein Consumer oder Worker nimmt den Mandanten aus Nachricht oder Auftrag.
2. **Binden Sie den Mandanten an die Authentisierung.** Stammt er nicht aus einem verifizierten Claim, sondern etwa aus
   Pfad, Header oder Parameter, **setzen Sie ihn nur für einen Principal, den verifizierte Angaben der Authentisierung
   für diesen Mandanten ausweisen**, etwa ein Claim mit seinen Mandanten. Sonst weisen Sie mit `ACCESS_DENIED` ab, vor
   jedem Zugriff auf Daten. Berechtigungen und Policy weisen keinen Mandanten aus.
3. **Binden Sie jeden Aussteller an seine Mandanten:** Legen Sie je Aussteller genau eines fest, eine nicht leere Liste
   oder alle Mandanten mit Begründung; eine Voreinstellung gibt es nicht. Für einen anderen Mandanten weisen Sie mit
   `ACCESS_DENIED` ab, vor jedem Zugriff auf Daten, auch bei einer Aktion der
   [Mandantenverwaltung](mandanten-verwalten.md) an ihm. War der Aufruf gültig authentisiert, erfassen Sie die Abweisung
   mit `IssuerRejectionPort.record`. Der OIDC-Adapter führt die Angabe in seiner
   [Konfiguration](#nachschlagen-konfiguration-des-oidc-adapters); ein
   [eigener Driving Adapter](eigenen-adapter-schreiben.md#einen-driving-adapter-schreiben) setzt sie selbst um.

   Beide Bindungen gelten auch, wenn Ihre Anwendung den Sicherheitskontext selbst bildet. Das Framework sieht nicht,
   woher Sie den Mandanten nehmen; belegen Sie sie mit dem
   [Vertragsfall zur Mandantenbindung](eigenen-adapter-schreiben.md#einen-driving-adapter-schreiben).
4. Rufen Sie den Port nicht auf, wenn der Kontext fehlt oder zwei Quellen verschiedene Mandanten nennen.
5. Tragen Sie den Kontext auch beim Sperren des eigenen Mandanten mit ([Mandanten
   verwalten](mandanten-verwalten.md#den-eigenen-mandanten-sperren)).

**Beispiel:** Beide Bindungen in einem eigenen Driving Adapter, aus
[`Mandantenbindung.kt`](../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/Mandantenbindung.kt):

```kotlin
class Mandantenbindung(
    private val aussteller: Map<String, Geltung>,
    private val abweisungen: IssuerRejectionPort,
) {
    fun pruefen(wer: Angemeldet, mandant: String, correlationId: String) {
        if (mandant !in wer.mandanten) throw BlfException(ErrorCode.ACCESS_DENIED)
        if (!gilt(wer.issuer, mandant)) {
            val kennung = mandant.takeIf(TenantId::isValid)?.let(::TenantId)
            abweisungen.record(wer.issuer, wer.principalId, kennung, correlationId)
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
    }

    private fun gilt(issuer: String, mandant: String): Boolean = when (val geltung = aussteller[issuer]) {
        null -> false
        is Geltung.AlleMandanten -> true
        is Geltung.Mandanten -> geltung.kennungen.any { it.value == mandant }
    }
}
```

Rufen Sie `pruefen` vor jedem Aufruf eines Ports auf. `wer` enthält allein geprüfte Angaben der Anmeldung: Aussteller,
Principal und die Mandanten, für die sie ihn ausweist. `Geltung` in derselben Datei ist die Angabe je Aussteller und
weist eine leere Liste und eine leere Begründung ab.

**Erfolg:** Ein Aufruf für einen Mandanten, für den Aussteller und Principal gelten, wird nach den Berechtigungen
entschieden; derselbe Aufruf für einen anderen wird mit `ACCESS_DENIED` abgewiesen.

**Wenn es scheitert:** Das Framework weist vor jedem Zugriff ab: `TENANT_CONTEXT_MISSING`, `TENANT_CONTEXT_AMBIGUOUS`,
`TENANT_UNKNOWN` oder `TENANT_SUSPENDED`. Ein gesperrter Mandant weist jeden Aufruf ab und ändert nichts.

**Abweisungen im Audit der Installation:** Je Aussteller und Fenster steht jede Abweisung bis zur Höchstzahl einzeln
(`ISSUER_TENANT_REJECTED`), die weiteren nach dem Ende des Fensters in einem Sammelereignis
(`ISSUER_REJECTION_SUMMARY`) mit Anzahl und Zeitbereich.

| Einstellung | Wert | Voreinstellung |
|---|---|---|
| `ISSUER_REJECTION_LIMIT` | ganze Zahl ab 1 | 100 |
| `ISSUER_REJECTION_WINDOW` | Dauer über 0 | 1 Stunde |

Ein anderer Wert ist `INSTALLATION_CONFIGURATION_INVALID`.

Geben Sie Ihrem Adapter `anwendung.issuerRejections` als `IssuerRejectionPort`. Starten Sie wie im
[Beispiel zur Hintergrundarbeit](../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/Hintergrundarbeit.kt)
den `IssuerRejectionWorker` nach dem Aufbau der `Basiskomposition`. Er sucht beim Start und alle 60 Sekunden nach
fälligen Sammelereignissen. Beenden Sie ihn vor der Komposition mit `close`.

Das Fenster beginnt mit der ersten Abweisung. Der Zähler in der Datenbank hält das Ende und die Höchstzahl
auch über einen Neustart hinweg fest. Änderungen an beiden Einstellungen gelten ab dem nächsten Fenster.
Nach dem Ende schreibt die nächste Abweisung zuerst ein noch ausstehendes Sammelereignis. Ist es bereits
geschrieben, bleibt das Fenster auch bei nachgehender Uhr geschlossen. Das nächste Fenster beginnt frühestens
am bisherigen Ende. Der Zeitbereich im Sammelereignis reicht vom frühesten bis zum spätesten gemessenen
Zeitpunkt der Abweisungen oberhalb der Höchstzahl.

Die Metrik `blf.issuer.rejections` beginnt im Prozess neu. Mit `engineObservability` zählt sie
jede festgeschriebene Abweisung mit `issuer` und `path` (`ISSUER`), auch oberhalb der Höchstzahl.

Setzen Sie `issuerRejectionLimits` beim Bau der Komposition auf ein `RejectionLimits` mit `limit` (positive ganze
Zahl vom Typ `Long`) und `window` (`Duration`). Fehlt die Installationskennung, meldet der Port
`INSTALLATION_CONFIGURATION_INVALID`. Lassen sich
Zähler oder Ereignis nicht festschreiben, geben Sie `PERSISTENCE_UNAVAILABLE` weiter. Schlägt die Sammelarbeit
fehl, bleibt die betroffene Zeile fällig. Für bestehende Datenbanken gilt die
[Nachrüstung](../referenzanwendung/registry-text-upgrade.md#zähler-der-abweisungen-am-aussteller-nachrüsten).

**Grenze:** Ein Aufruf ohne Mandanten unterliegt der Bindung der Aussteller nicht, außer der Liste der Mandanten: Ihr
Adapter übergibt ihr die Mandanten des Ausstellers (beim OIDC-Adapter `permittedTenants(issuer)`), und sie nennt allein
diese.

## Access Tokens eines Identity Providers annehmen

**Anlass:** Ihre Anwendung nimmt Aufrufe mit Tokens eines Identity Providers (OIDC) an. Anmeldung, Mehr-Faktor-Anmeldung
und Single Sign-on liefert der Provider, nicht das Framework.

**Voraussetzungen:** ein Issuer mit Discovery und JWKS; der Abruf läuft über TLS nach dem
[TLS-Profil](betrieb-transportabsicherung.md).

**Schritte:**

1. Binden Sie `blf-security-oidc` ein.
2. Konfigurieren Sie `oidc.issuers`, eine nicht leere Liste mit je einem
   [Eintrag je Issuer](#nachschlagen-konfiguration-des-oidc-adapters). Pflicht sind `issuer`, `audience` und genau eine
   Angabe der Mandanten: `tenants` oder `allTenants` mit `allTenantsJustification`. Kein Issuer kommt aus dem Token.
   Nennen Sie in `tenants` jeden Mandanten, für den der Aussteller gelten soll, auch einen, den erst jemand mit
   einem Token dieses Ausstellers anlegt. Wählen Sie `allTenants` nur, wenn wer beim Aussteller Claims setzt, jeden
   Mandanten der Installation erreichen darf.
3. Legen Sie den **Token-Typ** fest: Es zählt nur ein Access Token, ausgewiesen über den `typ`-Header `at+jwt`; setzt
   der Provider ihn nicht, konfigurieren Sie `accessTokenClaim` und `accessTokenValue`. Ein ID-Token gilt nie.
4. Prüfen Sie die **Signaturverfahren**: allein `RS256`, `PS256`, `ES256`, `EdDSA`; mit `algorithms` je Issuer weiter
   einschränkbar. **RSA-Schlüssel brauchen in der Voreinstellung mindestens 3000 Bit**, auch für `RS256`; ES256 nutzt
   P-256, EdDSA Ed25519. Richten Sie beim Provider einen passenden Signaturschlüssel ein. Signiert er nur mit kürzeren
   Schlüsseln, [senken Sie die Mindestlänge für diesen Aussteller ab](#die-mindestlänge-der-signaturschlüssel-ändern).
5. Nennen Sie in `tenantClaim` den Mandantenclaim und nur bei Bedarf in `identityClaim` einen Identitätsclaim. Welche
   Identität ein Principal ist, bestimmt allein die
   [Zuordnung](autorisierung-einrichten.md#principals-identitäten-zuordnen). Kommt der Mandant nicht aus `tenantClaim`
   oder nennt ihn ein Aufruf der Mandantenverwaltung als Gegenstand,
   [binden Sie ihn an die Authentisierung](#den-mandanten-eines-aufrufs-bestimmen) und fragen den Adapter in dieser
   Reihenfolge:

   | Frage | Antwort | Was tun |
   |---|---|---|
   | `permitsTenant(issuer, tenantId)` | `false`, auch für einen nicht konfigurierten Aussteller | mit `IssuerRejectionPort.record` erfassen, mit `ACCESS_DENIED` abweisen |
   | `acceptsTenant(issuer, tenantId)` | `false`: Die Kette des Mandanten trägt die [abweichende Mindestlänge](#die-mindestlänge-der-signaturschlüssel-ändern) des Ausstellers nicht | mit `TOKEN_REJECTED` abweisen, ohne Erfassung |
   | `acceptsTenant(issuer, tenantId)` | `PERSISTENCE_UNAVAILABLE`: Die Kette ist nicht lesbar | Token nicht annehmen |
6. Braucht Ihre Policy Berechtigungen aus dem Token, nennen Sie den Claim in `permissionsClaim`. **Es gibt keine
   Voreinstellung:** Ohne den Schlüssel oder ohne den Claim ist die Menge `permissions` leer, auch wenn das Token
   `scope`, Rollen oder Gruppen trägt. Die Berechtigungen sind allein Eingabe der Policy.
7. Übergeben Sie dem Adapter bei der Konstruktion den `IssuerRejectionPort` und den `IssuerKeyRecordPort` und melden Sie
   den Adapter als Teilnehmer der Initialisierung an. Gilt ein Aussteller nicht für alle Mandanten oder weicht seine
   Mindestlänge von 3000 ab, setzen Sie `INSTALLATION_ID`.
8. [Initialisieren](#das-framework-initialisieren) Sie und rufen Sie den Adapter je Aufruf mit Ihrer `correlationId`
   auf; sie kommt nie aus dem Token. Sie hat die
   [Form Ihrer Installation](#die-form-der-korrelationskennung-festlegen), ohne Festlegung eine UUID in
   Klein- oder Großschreibung; eine andere wird mit `SCHEMA_VALIDATION_FAILED` abgewiesen, wie an jedem Driving Port.

**Beispiel für einen eigenen Adapter:** Der OIDC-Adapter prüft das Token und bildet den Sicherheitskontext selbst.
Ohne ihn **muss Ihre Anwendung das Token vorher prüfen**: Signatur, Aussteller, Audience, Typ und Laufzeit, dazu ein
nicht leeres `sub`. Das Beispiel prüft nichts davon und ersetzt die Prüfung nicht. Es beginnt danach und nimmt ein
`GeprueftesToken`, aus
[`Anmeldung.kt`](../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/Anmeldung.kt):

```kotlin
fun kontext(token: GeprueftesToken, correlationId: String): SecurityContext {
    val mandant = mandant(token.claims[mandantClaim])
    val rechte = berechtigungen(berechtigungClaim?.let(token.claims::get))
    bindung.pruefen(Angemeldet(token.issuer, token.principalId, setOf(mandant)), mandant, correlationId)
    return SecurityContext(
        principalId = token.principalId,
        principalType = "unknown",
        issuer = token.issuer,
        tenantId = mandant,
        identityId = null,
        permissions = rechte,
        authenticatedAt = token.angemeldetUm ?: token.ausgestelltUm,
        correlationId = correlationId,
    )
}
```

`bindung` ist das Beispiel zum [Mandanten eines Aufrufs](#den-mandanten-eines-aufrufs-bestimmen). Nennt der
Mandantenclaim keinen oder mehrere Mandanten, weist `mandant` den Aufruf ab. Hat der Berechtigungsclaim einen anderen
Typ als Text oder Array aus Texten, weist das Beispiel mit `ACCESS_DENIED` ab, ohne Eintrag im Audit; der OIDC-Adapter
meldet dafür `TOKEN_REJECTED`.

**Erfolg:** Ein gültiges Access Token ergibt einen
[Sicherheitskontext](#nachschlagen-sicherheitskontext-aus-dem-token); ein Token mit falscher Audience wird abgewiesen,
ebenso eines, dessen Mandantenclaim einen Mandanten nennt, für den der Aussteller nicht gilt.

**Wenn es scheitert:**

| Fehlerbild | Ursache | Abhilfe |
|---|---|---|
| `OIDC_CONFIGURATION_INVALID` bei der Initialisierung | Ungültige [Konfiguration](#nachschlagen-konfiguration-des-oidc-adapters) | Eintrag korrigieren; bis dahin wird kein Token angenommen |
| `TOKEN_REJECTED` für jedes Token | RSA-Signaturschlüssel unter der Mindestlänge des Ausstellers, abweichende Mindestlänge nicht erfasst (Adapter nicht als Teilnehmer der Initialisierung angemeldet), Verfahren nicht zugelassen, falsche Audience oder Issuer, Typ nicht bestimmbar | Schlüssel bzw. Konfiguration beim Provider oder Adapter ändern, ggf. [Mindestlänge ändern](#die-mindestlänge-der-signaturschlüssel-ändern). Eine TLS-Lockerung hilft hier nicht |
| `TOKEN_REJECTED` für alle Tokens eines Ausstellers mit abweichender Mindestlänge, aber nur für einen Mandanten | Die Kette dieses Mandanten trägt das Ereignis nicht, etwa weil ein Prozess ohne die Abweichung ihn angelegt hat | Einen Prozess mit der Abweichung [neu initialisieren](#die-mindestlänge-der-signaturschlüssel-ändern) |
| `TOKEN_REJECTED` trotz gültiger Signatur | `sub` fehlt oder ist leer, weder `auth_time` noch `iat`, der Claim aus `principalTypeClaim` fehlt oder ist kein nicht leerer Text, der Claim aus `permissionsClaim` hat einen anderen Typ als Text oder Array aus Texten | Claims beim Provider einrichten |
| `TOKEN_REJECTED` und TLS-Fehler beim Abruf | Endzertifikat des Issuers mit RSA 2048 | [OIDC-Issuer mit RSA 2048](betrieb-transportabsicherung.md#oidc-issuer-mit-rsa-2048-endzertifikat) |
| `TOKEN_REJECTED` nach Schlüsselwechsel | unbekanntes `kid`, JWKS nicht erreichbar | Endpunkt prüfen |
| `TOKEN_REJECTED` an den Zeitgrenzen | Uhr abweichend (Toleranz `TOKEN_CLOCK_SKEW`, 60 s) | Uhren abgleichen |
| `TENANT_CONTEXT_MISSING`, `TENANT_CONTEXT_AMBIGUOUS` | Mandantenclaim fehlt bzw. hat mehrere Werte | Claim beim Provider einrichten |
| `IDENTITY_CONTEXT_MISMATCH` | Identitätsclaim hat mehrere Werte oder weicht von der Zuordnung ab | Claim entfernen oder Zuordnung prüfen |
| `ACCESS_DENIED`, ohne dass ein Sicherheitskontext entsteht | Der Aussteller gilt nicht für den Mandanten des Claims; die Abweisung steht im Audit der Installation, je Aussteller und Stunde bis zu 100 einzeln, danach im Sammelereignis (Zahl und Fenster: [Mandant eines Aufrufs](#den-mandanten-eines-aufrufs-bestimmen)) | Claim beim Provider bzw. `tenants` korrigieren |
| `PERSISTENCE_UNAVAILABLE`, ohne dass ein Sicherheitskontext entsteht | Die Abweisung am Aussteller ließ sich nicht erfassen, oder die Kette des Mandanten ließ sich nicht lesen (Prüfung der abweichenden Mindestlänge, für diesen Mandanten wird kein Token angenommen) | Datenhaltung prüfen |
| Jede Regel mit Berechtigung des Sicherheitskontexts greift nicht | `permissionsClaim` fehlt oder nennt den falschen Claim | Schlüssel setzen bzw. korrigieren |

**Grenzen:** Wer beim Provider die genannten Claims setzt, bestimmt diese Eingaben, den Mandanten unter denen, für die
der Aussteller gilt. Ob ein in `tenants` genannter Mandant besteht, prüft der Adapter nicht. Schlüssel werden alle
`JWKS_REFRESH_INTERVAL` (1 h) neu geladen und gelten höchstens `JWKS_CACHE_TTL` (24 h); ein widerrufener Schlüssel wirkt
spätestens beim nächsten erfolgreichen Abruf nicht mehr. Diese Werte und die Toleranz der Uhr haben keinen Schlüssel
des Adapters. Welchen OAuth-Flow Ihre Clients nutzen, legt das Framework nicht fest. Eingehende Tokens nimmt Ihr
Driving Adapter nur über TLS an.

### Die Mindestlänge der Signaturschlüssel ändern

**Wann:** wenn Ihr Aussteller mit RSA-Schlüsseln unter 3000 Bit signiert, etwa Microsoft Entra ID oder Google mit
2048 Bit (absenken), oder wenn Sie von ihm längere Schlüssel verlangen (anheben). Prüfen Sie die Länge an den
veröffentlichten Schlüsseln Ihres Ausstellers.

1. Setzen Sie im Eintrag **dieses** Ausstellers `rsaMinBits` (2048 bis 4096) und `rsaMinBitsJustification` mit dem
   Verweis auf Ihre Entscheidung (Form wie `allTenantsJustification`). Andere Aussteller bleiben bei 3000. Heben Sie nur
   an, wenn alle seine Schlüssel lang genug sind: Kürzer signierte Tokens werden abgewiesen.
2. Legen Sie `INSTALLATION_ID` fest, falls noch nicht geschehen.
3. Initialisieren Sie.

**Erfolg:** Der Bericht der Initialisierung nennt die Abweichung in `tokenKeyDeviations`, und je betroffenem Mandanten
sowie im Audit der Installation steht `SECURITY_POLICY_RELAXED` mit altem und neuem Wert, auch bei einer Anhebung. Auch
ein später angelegter Mandant, für den der Aussteller gilt, erhält das Ereignis, wenn die Abweichung bei seiner Anlage
in der Installation steht; legt ihn ein Prozess ohne die Abweichung an, gilt die Grenze unten.

**Wenn es scheitert:** `OIDC_CONFIGURATION_INVALID` (Wert außerhalb, Begründung fehlt oder steht ohne abweichenden
Wert), `INSTALLATION_CONFIGURATION_INVALID` (`INSTALLATION_ID` fehlt).

**Wann die Abweichung wirkt:** erst, wenn die Initialisierung sie erfasst hat, und je Mandant erst, wenn dessen Kette
`SECURITY_POLICY_RELAXED` mit dem Wert des Adapters trägt. Der Adapter legt das Ereignis nie selbst an.

| Lage | Folge |
|---|---|
| Adapter nicht als Teilnehmer der Initialisierung angemeldet | `TOKEN_REJECTED` für jedes Token dieses Ausstellers, auch mit 3000 Bit und mehr; Aussteller ohne Abweichung sind nicht betroffen |
| Prozesse mit verschiedenen Werten, etwa bei schrittweiser Umstellung; einer ohne die Abweichung legt einen Mandanten an | Der abweichende Prozess weist dessen Tokens ab, auch mit 3000 Bit und mehr, bis ein Prozess mit der Abweichung initialisiert |
| Token ohne genannten Mandanten, auch wenn Sie ihn danach setzen | Es gilt der größere Wert aus 3000 Bit und dem des Ausstellers: Eine Absenkung entfällt, eine Anhebung gilt |
| Aussteller mit Abweichung entfällt | Initialisieren Sie zuerst ohne `rsaMinBits`, sonst nennt das Audit neu angelegter Mandanten die Abweichung weiter |

**Grenzen:** 2048 Bit unterschreitet keine Einstellung. Eine Absenkung liegt unter der Länge der technischen Richtlinie;
dafür wird keine Konformität behauptet. Scheitert schon der Abruf der Schlüssel am TLS-Zertifikat, brauchen Sie
zusätzlich die [TLS-Abweichung](betrieb-transportabsicherung.md#oidc-issuer-mit-rsa-2048-endzertifikat).

## Zielsysteme in die Komposition aufnehmen

**Anlass:** für jedes Ziel der Provisionierung, vor der ersten
[Abbildung](ziele-und-quellen.md#ein-ziel-einrichten-und-ändern).

**Voraussetzungen:** `open-iam-provisioning`, mit Identitätsverwaltung auch `open-iam-provisioning-types`; die
Betreiberbindung des Ziels.

**Schritte:**

1. Übergeben Sie **vor** `initialize` je `targetType` höchstens eine Umsetzung von `ProvisioningTarget` (Connector).
2. Übergeben Sie die Liste der Zielkonfigurationen `TargetConfiguration { tenantId, targetId, targetType, bindingId,
   addresses[], settings }`. `targetId` ist je Installation eindeutig. Zugangsdaten stehen nie darin, und kein Driving
   Port nimmt die Liste an.
3. `settings` liest allein der Connector: `referralServers` (LDAP, Active Directory) und `clusterWideBindings`
   (Kubernetes); weitere nennt seine Betreiberanleitung.
4. Übergeben Sie nach der Initialisierung die [Betreiberbindungen](ziele-und-quellen.md#betreiberbindungen-übergeben).

**Beispiel** mit der Vorlage `Basiskomposition` und einem Ziel Keycloak; für jedes andere Ziel gelten dieselben zwei
Schritte mit seinem Connector. Aus
[`KeycloakAnbindung.kt`](../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/KeycloakAnbindung.kt):

```kotlin
class KeycloakAnbindung(private val mandant: TenantId, private val adresse: Endpoint) {
    /** Zielkonfiguration für den Bau der Komposition; sie nennt kein Secret. */
    fun ziel(): ZielKonfiguration = Basiskomposition.keycloak(mandant, adresse, targetId = ZIEL)

    /** Übergibt nach der Initialisierung den vollständigen Stand des Mandanten; [betreiber] ist, wer handelt. */
    fun uebergeben(anwendung: Basiskomposition, betreiber: Actor) {
        val bindung = Basiskomposition.keycloakOperatorBinding(
            mandant, adresse, secret = SecretRef("standort-west", "idm-client"), targetId = ZIEL,
        )
        anwendung.operatorBindings.apply(mandant, listOf(bindung), emptyList(), changedBy = betreiber)
    }

    private companion object {
        const val ZIEL = "idm-west"
    }
}
```

- `Basiskomposition.keycloak` trägt Realm (`openiam-ziel`), Rollen und Abbildung der Referenzanwendung. Für Ihr Ziel
  schreiben Sie die Zielkonfiguration selbst.
- `ziel()` geben Sie der Komposition unter `targets`, dazu einen `SecretProvider`, der die Referenz
  `SecretRef("standort-west", "idm-client")` kennt.
- `uebergeben` rufen Sie auf, wenn Schema und Mandant initialisiert sind. Die Liste ist der **vollständige** Stand des
  Mandanten; [wer handelt](ziele-und-quellen.md#betreiberbindungen-übergeben), nennt `changedBy`. Erst nach angenommener
  Übergabe wirkt das Ziel.
- Für mehrere Mandanten wählen Sie je Ziel eine eigene `targetId` und eine eigene Referenz. Ohne Angabe gilt eine
  Voreinstellung, die Sie genau einem Mandanten zuordnen können.

Nach einem Restore übergeben Sie den Stand erneut. Scheitert die Übernahme technisch, wartet die Instanz mit
Zielaufrufen des Mandanten bis zur nächsten erfolgreichen Übergabe.

**Die Liste nennt jedes Ziel, für das ein Mandant eine wirksame Abbildung hat.** Wollen Sie ein Ziel streichen,
[entfernen Sie es zuvor](ziele-und-quellen.md#ein-ziel-entfernen). Alle Instanzen mit `open-iam-provisioning` führen
dieselbe Liste.

**Erfolg:** Die Initialisierung gelingt, und die Abbildung lässt sich vorlegen. Ein Ziel, das die Liste nicht nennt, ist
unbekannt.

**Wenn es scheitert:** `PORT_NOT_CONFIGURED` (`targetType` ohne Umsetzung), `CONNECTOR_CONFIGURATION_INVALID`
(doppelte `targetId`, zweite Umsetzung eines `targetType`, ungültige Angabe, unbekannter Schlüssel in `settings`; oder
die Liste nennt ein Ziel mit wirksamer Abbildung nicht, dann mit `target` und `tenantId`: Nehmen Sie das Ziel wieder
auf).

## Prozesse ausführen

**Anlass:** Ihre Regelpakete enthalten [Prozesse](regelpakete.md#nachschlagen-prozesse).

**Voraussetzungen:** keine externe Engine nötig.

**Schritte:**

1. **Vor `initialize`:** Deklarieren Sie eigene Ereignistypen (Tabelle unten) und registrieren Sie jede Activity
   (`ProcessActivity` mit `activityId` und Parametern).
2. Ohne Prozess-Adapter führt ein Worker des Frameworks die Instanzen aus. Mit Adapter (`blf-process-temporal` oder
   eigener) bindet ein Prozess dessen `ProcessExecution` **und den Worker aus demselben Artefakt**, der
   `ProcessStepPort` aufruft. Alle Prozesse, die Instanzen anlegen oder ausführen, binden denselben Adapter oder
   keinen; das Framework vergleicht das nicht.
3. Rechnen Sie damit, dass **Activities in dem Prozess laufen, der den Worker bindet**. Nutzen Sie `commandId` aus dem
   Kontext der Activity: Sie ist bei jeder Wiederholung gleich. Eine Ausnahme oder eine überschrittene Frist zählt als
   gescheiterter Versuch.
4. **Bieten Sie `ProcessStepPort` nicht über das Netz an.** Er nimmt keinen Sicherheitskontext.

**Eigene Ereignistypen:**

| Frage | Antwort |
|---|---|
| Welche Form? | `<Name>.v<Zahl>`: ASCII-Buchstaben und Ziffern, danach `.v` und eine Zahl ohne führende Null |
| Welche Namen sind vergeben? | Alle unter [Ereignistypen](betrieb-messaging.md#nachschlagen-ereignistypen), auch die nicht eingebundener Module. Prüfen Sie das vor jedem Versionswechsel: Vergibt das Framework einen Ihrer Namen neu, startet die Anwendung mit `EVENT_CONFIGURATION_INVALID` nicht |
| Wo angeben? | In Ihrer Komposition: Sie prüft Form, Doppel und vergebene Namen und gibt die Typen dann an den Prozesskern. Die Vorlage `Basiskomposition` nimmt sie als `declaredEventTypes` und prüft dasselbe |
| Was braucht der Prozesskern dafür? | `EventWriter` und die Objektlesung; fehlt eines, scheitert sein Bau mit `PORT_NOT_CONFIGURED` |
| Wann entfernen? | Erst, wenn kein aktiver Stand den Typ nennt und keine laufende Instanz ihn braucht |
| Zu früh entfernt? | Im selben Mandanten scheitern Änderungen an Objekten, auch solche, die mit dem Prozess nichts zu tun haben. Eine Instanz, deren Stand sie nennt, wartet, bis die Deklaration wieder besteht; andere hält sie nicht auf, siehe [Prozessinstanzen](auftraege-und-warteschlangen.md#prozessinstanzen) |

**Erfolg:** Instanzen erreichen `COMPLETED`.

**Stand verfolgen:** Sie brauchen
[`process.read`](autorisierung-einrichten.md#nachschlagen-aktionen-für-audit-aufträge-und-pseudonymisierung);
das betroffene Objekt nennt die Antwort nur, wenn Sie es lesen dürfen. Filtern können Sie nach Status, Definition
(`definitionId`) und Korrelationskennung, aus
[`Prozessstand.kt`](../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/Prozessstand.kt):

```kotlin
fun prozessinstanzen(
    instanzen: ProcessInstanceQueryPort,
    kontext: SecurityContext,
    status: ProcessStatus,
    korrelationskennung: String? = null,
    jeSeite: Int = 50,
): List<ProcessInstanceView> {
    val filter = ProcessInstanceFilter(status = status, correlationId = korrelationskennung)
    val gefunden = mutableListOf<ProcessInstanceView>()
    var cursor: String? = null
    do {
        val seite = instanzen.list(kontext, filter, cursor, jeSeite)
        gefunden += seite.items
        cursor = seite.nextCursor
    } while (cursor != null)
    return gefunden
}
```

**Die Korrelationskennung ist keine Berechtigung:** Eine Instanz wartet auf Ereignisse mit ihrer Kennung. Wer im
Mandanten ein Ereignis des erwarteten Typs auslösen darf und die Kennung kennt, erfüllt den Warteschritt; die Kennung
steht in der Sicht auf die Instanz, im Audit und im Protokoll. Ein Ereignis eines anderen Mandanten zählt nie. Die
auslösende Person geht in die Urheber der Instanz ein.

**Wenn es scheitert:** `ACTIVITY_CONFIGURATION_INVALID`, `EVENT_CONFIGURATION_INVALID`, bei der Aktivierung eines Pakets
`PROCESS_DEFINITION_INVALID`; eine Instanz endet in `FAILED`. Bleibt sie bei einem Ausfall der
Schlüsselverwaltung oder der Policy `RUNNING`, siehe
[Prozessinstanzen](auftraege-und-warteschlangen.md#prozessinstanzen).

**Grenzen:** Status, Versuche, Fristen und Fortsetzung führt das Framework; die Engine sorgt nur dafür, dass es wieder
aufgerufen wird, und erhält allein Mandant, Instanz- und Korrelationskennung. Ist sie nicht erreichbar, warten die
Instanzen. **Gegen Code im selben Prozess ist die Fortsetzung nicht geschützt:** Er kann sie auslösen.

## Gescheiterte Neuberechnungen wiederaufnehmen oder verwerfen

**Anlass:** Ein Neuberechnungsauftrag hat seine Versuche erschöpft und steht in `QUARANTINED`; die Metrik
`blf.recalculation.quarantined` zählt solche Aufträge.

**Voraussetzungen:** Sie dürfen `recalculation.resume` am Objekt des Auftrags, für die Wiederaufnahme und das
Verwerfen, und das Objekt lesen (`object.read`)
([Aktionen](autorisierung-einrichten.md#nachschlagen-aktionen-für-audit-aufträge-und-pseudonymisierung)); ohne
Leserecht fehlt der Auftrag in `list`, und `resume` und `discard` sind `ACCESS_DENIED`.

**Schritte (`RecalculationJobPort`):**

1. Listen Sie die Aufträge mit `list`, etwa gefiltert nach `QUARANTINED`.
2. Beheben Sie die Ursache.
3. Nehmen Sie den Auftrag mit `resume` und einer `commandId` wieder auf.
4. Lässt sich die Ursache nicht beheben, verwerfen Sie den Auftrag mit `discard` und einer `commandId`. Verwerfen Sie
   nur, wenn Sie den Wert danach selbst bestimmen oder bestimmen lassen können: Ein verworfener Auftrag rechnet nie.

**Erfolg:** Nach `resume` steht der Auftrag wieder an, mit zurückgesetztem Versuchszähler. Nach `discard` steht er in
`DISCARDED`, und kein Aufruf nimmt ihn wieder auf. Beides steht im Audit als `RECALCULATION_DECISION` (`RESUMED`
bzw. `DISCARDED`).

**Grenze:** Den Wert bestimmt die Neuberechnung nach dem aktiven Stand, nicht Sie. Folgt aus ihm für einen der Urheber
oder der Entscheidenden, auch für Sie, eine Erlaubnis, setzt das Framework das Attribut auf `UndeterminedValue`. Eine
Absprache zu Gunsten einer anderen Person erkennt es nicht; die Wiederaufnahme steht im Audit.

**Was ein Verwerfen mit dem Wert tut:**

| Frage | Antwort |
|---|---|
| Welche Werte trifft es? | Jedes berechnete Attribut, das der Auftrag geschrieben hätte, soweit der Wert noch aus dem verworfenen Stand stammt: Es trägt `UndeterminedValue`. Hat ein Auftrag desselben Objekts mit gleicher Ursache und nicht älterer Version ihn schon geschrieben, bleibt er |
| Was gilt dann? | Kein Recht, kein Konto und keine Zuordnung beruht darauf, und ein Verbot, das ihn liest, trifft zu |
| Wie endet es? | Mit der nächsten gelungenen Berechnung, etwa nach der Änderung einer Eingabe; ohne Änderung rechnet nichts. Mit eingebundener Identitätsverwaltung auch, wenn eine berechtigte Person den Wert bestätigt, die nicht zu den Urhebern gehört; sind die Urheber unbekannt, geht das nicht |

**Wenn es scheitert:** `ACCESS_DENIED` (fehlende Berechtigung oder unbekannter Auftrag; bei einem vorhandenen Auftrag
erfasst das Audit die Ablehnung), `RECALCULATION_JOB_STATE_INVALID` (der Auftrag steht nicht in `QUARANTINED`, auch
ein verworfener nicht), `PERSISTENCE_UNAVAILABLE` (nichts ist geändert, der Auftrag bleibt in `QUARANTINED`; wiederholen
Sie mit derselben `commandId`). Das Framework verwirft nie von selbst, auch nach keiner Frist.

**Datum, Datum/Uhrzeit, Dezimalwerte und Listen in Vermerken:** Dafür braucht der Persistenzadapter
`PortableRecalculationBlocks`; der PostgreSQL-Adapter hat es, ohne Schemaänderung, und liest vorhandene Vermerke weiter.
Geben Sie Schreiber dieser Werte erst frei, wenn alle Anwendungen und Worker sie lesen können. Ein skalarer Lesezugang
weist solche Vermerke ab.

## Telemetrie und Protokoll anbinden

**Anlass:** Sie wollen Metriken überwachen und alarmieren.

**Schritte:** Binden Sie `blf-observability-otel` (Export per OTLP zu Ihrem Collector) oder eine eigene Umsetzung von
`ObservabilityPort`.

**Beispiel:** Der Puffer einer eigenen Umsetzung; kein Aufrufer wartet auf den Empfänger, aus
[`Telemetrie.kt`](../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/Telemetrie.kt):

```kotlin
class Signalpuffer(plaetze: Int, private val empfaenger: (Signal) -> Unit) {
    private val wartend = ArrayBlockingQueue<Signal>(plaetze)

    /** Kehrt sofort zurück. Ist der Puffer voll, entfällt das Signal. */
    fun annehmen(signal: Signal) {
        wartend.offer(signal)
    }

    /** Sendet, was wartet; scheitert der Empfänger, bleibt der Rest für den nächsten Aufruf. */
    @Synchronized
    fun senden() {
        repeat(wartend.size) {
            if (runCatching { empfaenger(wartend.peek()) }.isFailure) return
            wartend.poll()
        }
    }
}
```

`GepufferteTelemetrie` in derselben Datei setzt damit den ganzen Port um. Rufen Sie ihr `exportieren` regelmäßig in
einem eigenen Faden auf; sonst sendet sie nichts. Prüfen Sie Ihre Umsetzung mit `ObservabilityContract` aus
`blf-testing`.

**Erfolg:** Metriken wie `blf.audit.checkpoint.age` erscheinen am Empfänger.

**Wenn es scheitert:** Die Initialisierung prüft den Empfänger nicht; ein Ausfall bleibt dort unbemerkt, wo Sie nicht
selbst darauf alarmieren. Eine nicht absicherbare Verbindung behandeln Sie nach den
[TLS-Verbindungen](betrieb-transportabsicherung.md#eine-gescheiterte-verbindung-beheben).

**Ohne Adapter** ist der Port nicht verlangt: Logeinträge gehen an `System.Logger` des JDK, **Metriken und Spans
entfallen**, ein mitgeführter Trace-Kontext wird weitergegeben. Alle Alarme dieser Anleitungen auf Metriken wirken dann
nicht. Die Prüfpunkte der Audit-Kette stehen dann als Logeintrag
([Prüfpunkte überwachen](betrieb-audit.md#die-prüfpunkte-überwachen)).

**Grenzen:** Telemetrie verändert kein fachliches Ergebnis; ein nicht erreichbarer Empfänger blockiert nichts, und bei
Überlauf wird verworfen. Audit-Ereignisse laufen nie über diesen Port.

## Wiederholungen sicher machen

**Anlass:** für jeden ändernden Aufruf, den ein Client wiederholen könnte.

**Schritte:**

1. Geben Sie jedem ändernden Aufruf eine `commandId` (1 bis 128 Zeichen `[A-Za-z0-9_.:-]`), die der Client bei einer
   Wiederholung unverändert sendet.
2. Nach `PERSISTENCE_UNAVAILABLE` oder einem Abbruch wiederholen Sie mit **derselben** `commandId`. Das klärt, ob der
   Aufruf gewirkt hat.

**Beispiel:** eine Person anlegen und ändern, aus
[`Personen.kt`](../../referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/beispiele/Personen.kt):

```kotlin
class Personen(private val befehle: ObjectCommandPort) {
    fun anlegen(kontext: SecurityContext, commandId: String, vorname: String, nachname: String): ObjectWriteResult =
        befehle.create(kontext, ObjectCreation(commandId, "identity", mapOf(
            "x_given_name" to TypedValue.Text(vorname),
            "x_family_name" to TypedValue.Text(nachname),
        )))

    fun umbenennen(
        kontext: SecurityContext, commandId: String, person: ObjectWriteResult, nachname: String,
    ): ObjectWriteResult = befehle.update(kontext, ObjectUpdate(
        commandId, "identity", person.objectId, expectedVersion = person.version,
        properties = mapOf("x_family_name" to TypedValue.Text(nachname)),
    ))
}
```

Bricht `umbenennen` ab, rufen Sie es mit derselben `commandId`, derselben `person` und demselben Namen erneut auf. Eine
neue `commandId` scheitert nach einer gelungenen Änderung an der erwarteten Version.

**Erfolg:** Dieselbe Kennung mit denselben Eingaben desselben Principals für dieselbe Operation liefert das erste
Ergebnis ohne zweite Wirkung. Die Berechtigung wird dabei erneut geprüft.

**Wenn es scheitert:**

| Code | Ursache | Abhilfe |
|---|---|---|
| `COMMAND_ID_CONFLICT` | dieselbe Kennung mit anderen Eingaben, auch nach dem Löschen eines Objekts, dessen Werte in den Inhalt eingingen | neue Kennung |
| `PERSISTENCE_UNAVAILABLE` | Datenhaltung nicht erreichbar, Konflikte nach `TRANSACTION_MAX_ATTEMPTS` Versuchen (Voreinstellung 5) oder Ausgang des Commits unbekannt | mit derselben Kennung wiederholen |
| `PERSISTENCE_UNAVAILABLE` | **das Audit einer Abweisung ließ sich nicht schreiben**; der Code ersetzt die fachliche Fehlerkennung, und nichts ist geändert | mit derselben Kennung wiederholen |
| `SCHEMA_VALIDATION_FAILED` | ungültige Form der Kennung | Form korrigieren |

Nach einer Abweisung darf der Client dieselbe Kennung erneut verwenden; der Aufruf wird neu geprüft.

**Grenzen:** Die Aufzeichnung gilt `COMMAND_ID_RETENTION` (Voreinstellung 7 Tage, ganze Tage, mindestens 1). Danach oder
nach einem Restore, der sie verloren hat, wirkt eine Wiederholung erneut, soweit keine Versions- oder Zustandsprüfung
sie abweist. Ein ungültiger Wert von `COMMAND_ID_RETENTION` oder `TRANSACTION_MAX_ATTEMPTS` ist
`INSTALLATION_CONFIGURATION_INVALID`.

## Die Komposition prüfen

**Wann:** bevor Sie produktiv gehen und nach jeder Änderung der Komposition. Verteilte Infrastruktur brauchen Sie für
die Grundprüfung nicht.

1. Initialisieren Sie auf einem Schema, das Sie für dieses Release aktualisiert haben.
2. Führen Sie die fachlichen Konformitätsfälle des Frameworks aus. Dasselbe Szenario muss in jeder Ihrer Kompositionen
   dieselben normalisierten Ergebnisse liefern.
3. Beenden Sie die Anwendung zwischen Commit und Verarbeitung eines Berechnungsauftrags. **Erfolg:** Nach der nächsten
   Initialisierung wird der Auftrag aufgenommen.
4. Legen Sie zwei Mandanten A und B an und greifen Sie mit dem Kontext von A auf ein Objekt von B zu. **Erfolg:** Es
   wird nichts geliefert, geändert oder verraten, und dasselbe Szenario liefert für beide Mandanten dieselben
   Ergebnisse. Die Vertragsfälle des Testkits enthalten diese Fälle für jeden Port; Ihr eigener Adapter
   [besteht sie](eigenen-adapter-schreiben.md#den-mandanten-im-adapter-getrennt-halten), wie im
   [Beispiel für einen Secret-Speicher](eigenen-adapter-schreiben.md#beispiel-für-einen-secret-speicher).

## Nachschlagen: Java- und Kotlin-Versionen

| Baustein | Java |
|---|---|
| alle Bausteine außer `blf-micronaut` | die zwei jüngsten JDK-LTS-Versionen; übersetzt für die ältere |
| `blf-micronaut` | **Java 25 oder neuer**, weil Micronaut 5 es verlangt |

Bei Kotlin sind die aktuelle und die vorherige Minor-Version unterstützt. Die übrigen Versionsnummern nennt die
Release-Dokumentation. Wer `blf-micronaut` nicht einbindet, braucht dessen höhere Version nicht.

## Nachschlagen: Bausteine

| Baustein | Wofür |
|---|---|
| `blf-api`, `blf-model`, `blf-rules`, `blf-engine`, `blf-catalog`, `blf-security`, `blf-process` | Kern: Ports und Annotationen, Typen, Regeln, Auswertung und Objektkomponente, Regelkatalog, Sicherheit, Prozesse |
| `blf-policy` | ausgelieferte Policy mit Berechtigungsmodell und Berechtigungsabfragen (optional) |
| `blf-persistence-postgresql`, `blf-archive-postgresql` | Datenhaltung bzw. Ablage außerhalb der Datenhaltung in PostgreSQL |
| `blf-messaging-kafka`, `blf-messaging-nats` | Messaging für Apache Kafka bzw. NATS |
| `blf-process-temporal` | Prozessausführung mit Temporal |
| `blf-security-oidc`, `blf-observability-otel` | OIDC bzw. Telemetrie-Export |
| `blf-spring-boot-starter`, `blf-micronaut` | Integrationen |
| `blf-testing` | Testkit, nur als Testabhängigkeit |
| `open-iam-api` | öffentliche IAM-Ports |
| `open-iam-identity` | Identitäten, Organisation, Principal-Zuordnung, Mandantenverwaltung, führende Quellen |
| `open-iam-access` | Rollenkatalog, Zuweisungen, Zugriffsangebote und Zugriffe |
| `open-iam-governance` | Zugriffsanfragen, Vertretungen, Funktionstrennung, Rezertifizierung, Berichte; ohne es sind Rollen mit Genehmigung nicht zuweisbar |
| `open-iam-provisioning` | Sollzustand, Aufträge, Abbildungen, Bestandsaufnahme |
| `open-iam-identity-types`, `open-iam-access-types`, `open-iam-provisioning-types` | [Typartefakte](#nachschlagen-verlangte-typartefakte): `identity` und `org_unit`; `role` und `access_offer`; `account` |
| `open-iam-source-csv`, `open-iam-source-successfactors` | führende Quellen aus CSV und SAP SuccessFactors |
| `open-iam-connector-keycloak`, `-scim`, `-ldap`, `-active-directory`, `-jdbc` | Connectoren |
| `open-iam-connector-aws-iam`, `-aws-identity-center`, `-kubernetes`, `-vault`, `-azure`, `-google` | Connectoren der Cloud- und Infrastruktur-Ziele |
| `open-iam-connector-successfactors` | Connector für SAP SuccessFactors |
| `blf-bom`, `open-iam-bom` | Versionskataloge der beiden Familien |

## Nachschlagen: Verlangte Typartefakte

Jedes eingebundene IAM-Modul, das an der Initialisierung teilnimmt, verlangt seine Typen.

| Eingebundenes Modul | Verlangte Typen (Artefakt) |
|---|---|
| `open-iam-identity` | `identity`, `org_unit` (`open-iam-identity-types`) |
| `open-iam-access` | `identity`, `role`, `access_offer` (dazu `open-iam-access-types`) |
| `open-iam-governance` | wie `open-iam-access`, von dem es abhängt |
| `open-iam-provisioning`, wenn `identity` registriert ist | `account` (`open-iam-provisioning-types`) |
| `open-iam-provisioning` ohne `identity` | keine |

Der kleinste Satz einer Anwendung mit Identitätsverwaltung sind `open-iam-api`, `open-iam-identity` und
`open-iam-identity-types` mit den Bausteinen `blf-*`, die sie verlangen.

## Nachschlagen: Konfiguration des OIDC-Adapters

Jeder Eintrag der Liste `oidc.issuers` führt:

| Schlüssel | Pflicht | Wert |
|---|---|---|
| `issuer` | ja | `https`-URL, je Liste eindeutig; gleicht `iss` und dem `issuer` des Discovery-Dokuments Zeichen für Zeichen |
| `audience` | ja | Wert, den `aud` enthalten muss |
| `tenants` | genau eines von `tenants` und `allTenants` | nicht leere Liste von Mandantenkennungen ohne Doppelte, für die der Aussteller gilt |
| `allTenants` | genau eines von `tenants` und `allTenants` | allein `true`: Der Aussteller gilt für alle Mandanten |
| `allTenantsJustification` | genau mit `allTenants` | Verweis auf Ihre Entscheidung, 1 bis 128 Zeichen aus `[A-Za-z0-9._:/-]`, kein Freitext |
| `algorithms` | nein | nicht leere Teilmenge der zugelassenen Verfahren; ohne Angabe alle |
| `accessTokenClaim`, `accessTokenValue` | nur zusammen | Typregel für ein Token ohne `typ` `at+jwt`: Der Claim ist ein Text mit genau diesem Wert |
| `tenantClaim` | nein | Mandantenclaim |
| `identityClaim` | nein, allein mit `tenantClaim` | Angabe zur Identität |
| `rsaMinBits` | nein | 2048 bis 4096: [Mindestlänge der RSA-Signaturschlüssel](#die-mindestlänge-der-signaturschlüssel-ändern) dieses Ausstellers; ohne Angabe 3000 |
| `rsaMinBitsJustification` | genau mit `rsaMinBits` ungleich 3000 | Verweis auf Ihre Entscheidung in der Form von `allTenantsJustification` |
| `permissionsClaim` | nein, ohne Voreinstellung | Claim, dessen Werte `permissions` werden |
| `principalTypeClaim` | nein | Claim für `principalType` |

Ein Claimname nennt einen Claim auf der obersten Ebene des Tokens; Pfade in verschachtelte Objekte gibt es nicht. Jeder
Verstoß gegen die Spalten „Pflicht“ und „Wert“ ist `OIDC_CONFIGURATION_INVALID`, ebenso eine leere Liste `oidc.issuers`,
ein unbekannter Schlüssel und `system` als `issuer`.

## Nachschlagen: Sicherheitskontext aus dem Token

| Feld | Quelle |
|---|---|
| `issuer` | `iss` |
| `principalId` | `sub` |
| `principalType` | Text des Claims aus `principalTypeClaim`; ohne den Schlüssel `unknown` |
| `authenticatedAt` | `auth_time`, sonst `iat` |
| `tenantId` | Claim aus `tenantClaim` |
| `identityId` | Claim aus `identityClaim`, sonst leer |
| `permissions` | Claim aus `permissionsClaim` |
| `correlationId` | vom Aufrufer des Adapters, in der [Form Ihrer Installation](#die-form-der-korrelationskennung-festlegen) |

Für `permissions` ergibt ein JSON-Array aus Texten je Element eine Berechtigung, ein Text wird am Leerzeichen getrennt
(so lässt sich auch `scope` nennen). Leere Teile entfallen, doppelte stehen einmal; Schreibweise und Präfix bleiben
unverändert.

## Nachschlagen: Ports je Modul

| Wenn Sie nutzen | binden Sie an |
|---|---|
| immer | `UnitOfWork` und die übrigen Ports der Persistenz, `PolicyPort`, `AuditKeyProvider`, `DeletionLogArchive` (außer bei abgeschalteter Ablage) |
| `blf-policy` | `PolicyDataSource`, `CursorKeyProvider`, für den Security Officer `SystemRoleProvider` |
| die Identitätsverwaltung (Typ `identity`) | `LookupKeyProvider`, `DurableMarkArchive` (außer bei abgeschalteter Ablage) |
| pseudonymisierte Attribute | `PseudonymKeyProvider`, `PseudonymVault`; bei `DETERMINISTIC` auch ohne `blf-policy` `PolicyDataSource` ([Pseudonymisierung](pseudonymisierung.md)) |
| führende Quellen | `IdentitySource`, etwa `open-iam-source-csv` oder `open-iam-source-successfactors` |
| Zielsysteme | je `targetType` `ProvisioningTarget` und die [Zielkonfiguration](#zielsysteme-in-die-komposition-aufnehmen) |
| eine Konfiguration mit Verweisen auf Secrets (auch die der mitgelieferten Ablage) | `SecretProvider` |
| einen Broker | `MessagePublisher` (höchstens einer) |
| eine Workflow-Engine | `ProcessExecution` samt Worker |
| Telemetrie (wahlweise) | `ObservabilityPort` |

## Nachschlagen: Fehlerkennungen der Initialisierung

In der Reihenfolge der Prüfungen, danach die Aufruffehler.

| Fehlerkennung | Ursache | Abhilfe |
|---|---|---|
| `TRANSACTION_ADAPTER_NOT_CONFIGURED` | Kein Transaktionsadapter | `UnitOfWork` anbinden |
| `PORT_NOT_CONFIGURED` | Ein verlangter Port oder Vertrag fehlt (etwa `AuditKeyProvider`); unverträgliche Modulversionen | Port anbinden; Versionen angleichen |
| `…_CONFIGURATION_INVALID` | Ein ungültiger oder widersprüchlicher Konfigurationswert | Den genannten Parameter korrigieren |
| `TYPE_REGISTRATION_INVALID` | Eine ungültige Typdeklaration oder ein [verlangter Typ](#nachschlagen-verlangte-typartefakte) fehlt (`typeId` in `parameter`) | Typmodul korrigieren bzw. Typartefakt einbinden, neu bauen |
| `INSTALLATION_CONFIGURATION_INVALID` | `INSTALLATION_ID` ungültig oder abweichend, oder sie fehlt bei eingebundener Mandantenverwaltung, abgeschalteter Ablage, gebundenem Messaging-Adapter, einem Aussteller, der nicht für alle Mandanten gilt, einer globalen bzw. verbindungsbezogenen TLS-Abweichung oder einer abweichenden Mindestlänge von Signaturschlüsseln; `COMMAND_ID_RETENTION`, `TRANSACTION_MAX_ATTEMPTS`, `CORRELATION_ID_TOKEN_MAX_LENGTH`, `ISSUER_REJECTION_LIMIT` (keine ganze Zahl ab 1) oder `ISSUER_REJECTION_WINDOW` (keine Dauer über 0) ungültig | Wert setzen bzw. wiederherstellen |
| `PORT_UNAVAILABLE`, `ARCHIVE_UNAVAILABLE` | Datenhaltung bzw. Ablage nicht erreichbar oder die Ablage nicht lesbar | Verbindung herstellen |
| `TRANSPORT_NOT_SECURED` | Eine Verbindung lässt sich nicht absichern | [TLS-Fehler beheben](betrieb-transportabsicherung.md#eine-gescheiterte-verbindung-beheben) |
| `CONNECTOR_CONFIGURATION_INVALID` | Ungültige [Zielkonfiguration](#zielsysteme-in-die-komposition-aufnehmen), oder die Liste nennt ein Ziel mit wirksamer Abbildung nicht (`target`, `tenantId`) | Liste korrigieren |
| `EVENT_CONFIGURATION_INVALID` | Ein ungültig angemeldeter Verbraucher; mit Messaging-Adapter ein angemeldeter Verbraucher, den die [Erklärung](#verbraucher-neben-dem-broker-ausdrücklich-erklären) nicht nennt, oder eine Erklärung ohne ihn | Verbraucher und Erklärung angleichen |
| `MESSAGING_CONFIGURATION_INVALID` | Ein erreichbarer Broker verletzt eine Anforderung (nennt Ziel und Einstellung) | [Broker korrigieren](betrieb-messaging.md#eine-gescheiterte-prüfung-des-brokers-beheben) |
| `NOT_INITIALIZED` | Ein Aufruf eines Driving Ports, bevor der Zustand `READY` ist | Erst initialisieren |
| `INITIALIZATION_STATE_INVALID` | Aufruf während der Initialisierung, nach dem Abschalten oder nach `READY` mit anderer Anfrage | Nur einmal je Komposition mit gleicher Anfrage rufen |

## Hintergrund

**Mandanten.** Eine Installation, die Einheit aus Datenhaltung und Prozessen, bedient mehrere Mandanten. Was ein Mandant
ist und was über ihn hinaus nicht geht, steht in [Mandanten verwalten](mandanten-verwalten.md#hintergrund). Er ist kein
Realm, keine Domäne, kein Konto und kein Namespace eines Zielsystems, kann aber mehrere davon verwenden.

| Gleich für alle Mandanten | Je Mandant verschieden |
|---|---|
| Datenbank und Schema, Typbestand und Release | Objekte, Relationen, Ereignisse und Aufträge |
| Prozesse und Services der Komposition | Regelpakete, Konfiguration und Policies |
| Adapter und TLS-Profil | Zielsysteme der Provisionierung und führende Quellen |
| | Audit-Kette mit Absicherung und Signaturschlüssel, Schlüssel der Pseudonymisierung und Tresor |

**Über Mandantengrenzen.** Eindeutigkeit gilt je Mandant: Zwei dürfen denselben Wert eines eindeutigen Felds tragen.
Objektkennungen sind über die Installation eindeutig. Dasselbe Klartext-Pseudonym unterscheidet sich zwischen Mandanten.
Ein Objekt eines anderen Mandanten verhält sich wie ein nicht vorhandenes: derselbe Fehler, kein Hinweis.
Auch wer Mandanten verwaltet, erhält damit keinen Zugriff auf ihre Daten.

**Aufbau.** Kern und Anwendungsschicht sprechen nach außen nur über Ports, und beide Betriebsformen verwenden dieselbe
fachliche Engine. Bootstrap, Konfiguration, Lifecycle und Dependency Injection gibt das Framework nicht vor.
