# Betreiber-Eingaben, Ablage und Restore

**Art dieses Dokuments:** Betriebsanleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/specification.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Plattformbetreiber einer Installation und für den Entwickler/Integrator, der die Eingänge des
Betreibers anbindet.

## Die Eingaben des Betreibers festlegen

**Wann:** vor dem ersten Betrieb und bei den genannten Anlässen.

**Voraussetzungen:** eine geklärte Zuständigkeit für Betreiber-Eingänge und Schlüssel.

**Schritte:**

1. Gehen Sie die [Eingaben des Betreibers](#nachschlagen-eingaben-des-betreibers) durch.
2. Setzen Sie `INSTALLATION_ID`, je Installation verschieden; sie ändert sich nicht.
3. [Sichern Sie die Auslöser ab](#auslöser-des-betreibers-absichern) und [verwahren Sie die
   Schlüssel](#schlüssel-verwahren).

**Erfolg:** Die Initialisierung gelingt.

**Wenn es scheitert:** Eine ungültige oder abweichende `INSTALLATION_ID` ist `INSTALLATION_CONFIGURATION_INVALID`,
ebenso eine fehlende, wo die Mandantenverwaltung eingebunden, die Ablage abgeschaltet oder ein Messaging-Adapter
gebunden ist.

**Grenzen:** Was das Framework nicht prüft, etwa wer einen Auslöser erreicht, prüfen Sie selbst.

## Auslöser des Betreibers absichern

**Anlass:** **Pflicht** vor dem ersten Betrieb. `PrincipalBootstrapPort`, `OperatorBindingPort`, `AllowlistPort`,
`BackgroundWorkPort`, `AuditVerifier` und `AuditRetention` nehmen keinen Sicherheitskontext und fragen keine Policy.
**Wer sie aufruft, prüft das Framework nicht.**

**Voraussetzungen:** Sie bestimmen, wie die Komposition diese Ports aufruft.

**Schritte:**

1. Sichern Sie ihre Auslöser so ab, dass nur Sie sie erreichen, kein Principal und keine Mandantenkonfiguration.
2. Bieten Sie sie in keiner Schnittstelle für Principals an.
3. Wiederholen Sie Aufrufe zum Öffnen des Startzustands nie selbsttätig.
4. Rufen Sie das [Aufbewahrungsverfahren](betrieb-audit.md#das-aufbewahrungsverfahren-ausführen) über Ihren
   abgesicherten Auslöser regelmäßig auf.

**Erfolg:** Kein Principal und keine Mandantenkonfiguration erreicht die Ports. Ob das so ist, prüft das System nicht.

**Wenn es scheitert:** Erreicht ein Principal einen Port, entfernen Sie die Schnittstelle und prüfen Sie Audit,
Bindungen, Zuordnungen und die Liste der Freigabeschlüssel.

**Grenzen:** Die Arbeit hinter `BackgroundWorkPort` führen die Worker des Frameworks aus; wer ihn außerdem aufruft,
löst allein ohnehin Fälliges früher aus.

## Schlüssel verwahren

Sie verantworten: die Signaturschlüssel des Audits je Mandant und für die Installation (`AuditKeyProvider`), die
Schlüssel der Pseudonymisierung (`PseudonymKeyProvider`), die Schlüssel für Principal-Zuordnung, Quellen und
Ausnehmungen (`LookupKeyProvider`) und die Schlüssel der Cursor (`CursorKeyProvider`). **Das Framework erzeugt keine
Schlüssel.**

- Legen Sie je Mandant den
  [Signaturschlüssel mit dessen Anlage](betrieb-audit.md#die-signaturschlüssel-anlegen-und-wechseln) an, dazu die
  übrigen Schlüssel des Mandanten ([Mandant anlegen](mandanten-verwalten.md#einen-mandanten-anlegen)).
- Vernichten Sie keinen Schlüssel des `LookupKeyProvider`, den noch ein Eintrag, die Ablage oder eine aufbewahrte
  Sicherung nennt.
- Beim Löschen eines Mandanten gelten [eigene Zeitpunkte](mandanten-verwalten.md#schlüssel-nach-dem-löschen-vernichten).

## Ablage außerhalb der Datenhaltung

Die Referenzanwendung liest beim Start in beiden Betriebsarten `blf_installation_archive_state` in der Datenhaltung.
Fehlt sie im Bestand, halten Sie alle Schreiber an und sichern Sie die Datenbank. Das
[Vorwärtsskript](../../blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/archive-state-upgrade/up.sql)
legt die Tabelle für `blf-engine` an. Führen Sie es mit `make module-origin-migrate` nach der
[Anleitung zum Nachweis der Modultabellen](../referenzanwendung/registry-text-upgrade.md#nachweis-der-modultabellen)
aus. Die neue Tabelle ist anfangs leer.

### Ablage außerhalb der Datenhaltung einrichten

**Wann:** vor der ersten Initialisierung. Ein Restore setzt die Datenhaltung zurück; damit Gelöschtes und bestimmte
Vermerke nicht verloren gehen, schreibt das Framework an einen Ablageort **außerhalb** von ihr: über
`DeletionLogArchive` (Löschungen von Objekten und Mandanten) und `DurableMarkArchive` (Sperren und Sperrvermerke
führender Quellen, zurückgehaltene Angaben, Ausnehmungen, mit ihrem Ende). **Sicherheitssperren von Identitäten und
Sperren von Mandanten stehen dort nicht.** Die Einträge tragen Kennungen, Suchwerte und Fristen, keine
Attributwerte. Mitgeliefert ist `blf-archive-postgresql`; statt dessen können Sie
[eigene Adapter](eigenen-adapter-schreiben.md#nachschlagen-besonderheiten-je-port) schreiben, die nur angefügt werden
und vom Backup der Datenhaltung unabhängig sind.

**Schritte:**

1. **Datenbank:** Legen Sie eine eigene PostgreSQL-Datenbank an, getrennt von der Datenhaltung.
2. **Schema:** Legen Sie die Tabellen `blf_archive_deletion` und `blf_archive_mark` an. Der Adapter gibt sie als
   Schemadatei in neutralem Format über eine öffentliche Funktion aus; er führt kein DDL aus.
3. **Rollen:** Legen Sie zwei Rollen ohne Eigentum an den Tabellen an: eine **schreibende** mit allein `SELECT` und
   `INSERT` auf beiden Tabellen und eine **löschende** mit allein `SELECT` und `DELETE` auf `blf_archive_mark` (nur beim
   Löschen eines Mandanten).
4. **Konfiguration:** Übergeben Sie vor der Initialisierung `ArchiveDatabaseConfiguration`: `server`, `port`,
   `database`, `schema`, die Verweise `writer` und `purger` auf die Zugangsdaten (über den `SecretProvider`), wahlweise
   `connectTimeout` (Voreinstellung 5 s) und `statementTimeout` (30 s). TLS-Verbindungsname ist `archive`.
5. **Sicherung:** **Sichern Sie diese Datenbank getrennt und setzen Sie sie nie zusammen mit der Datenhaltung
   zurück.** Eine Sicherung derselben Datenbank oder desselben Verbunds genügt nicht. **Das System prüft weder Server
   noch Sicherung.**
6. Initialisieren Sie.

**Erfolg:** Die Initialisierung gelingt, und der Bericht nennt `archive` als eingeschaltet.

**Wenn es scheitert:** siehe [Fehlerkennungen der Ablage](#nachschlagen-fehlerkennungen-der-ablage).

### Den Ausfall der Ablage erkennen und überstehen

1. Alarmieren Sie auf `blf.archive.pending.age`, auf `pendingArchiveEntries` im Bericht der Initialisierung und auf den
   Logeintrag, der erscheint, wenn der älteste ausstehende Eintrag über 300 s alt ist.
2. Stellen Sie die Ablage wieder her. Ausstehende Einträge werden nachgeholt.
3. **Erfolg:** Der Rückstand verschwindet.

**Folgen während des Ausfalls:**

- Im laufenden Betrieb gelingen Löschungen und Sperren weiter; Anfragen laufen.
- Eine **neu gestartete Instanz bedient nichts**: Die Initialisierung scheitert mit `ARCHIVE_UNAVAILABLE`, bis die
  Ablage für jeden Mandanten lesbar ist.
- Wird die Datenhaltung zurückgesetzt oder geht sie verloren, bevor ein Eintrag in der Ablage steht, wird er nach dem
  Restore **nicht angewendet**.

### Ohne Ablage betreiben

**Wann:** nur wenn Sie bewusst auf den Schutz nach einem Restore verzichten. Nur ausdrücklich, mit Begründung und für
die ganze Installation.

1. Setzen Sie:

   ```text
   # Beispiel (Wert der Begründung als Platzhalter)
   archive.disabled              = true
   archive.disabledJustification = change:CHG-0000-0000
   ```

   Im Code dasselbe mit `ArchivePolicy` (`disabled`, `justification`). Die Begründung ist ein Verweis auf Ihre
   Entscheidung, 1 bis 128 Zeichen aus `[A-Za-z0-9._:/-]`. In der Referenzanwendung nimmt `Basiskomposition`
   die Schlüssel als Textwerte in `archiveConfiguration` oder die Richtlinie in `archivePolicy` entgegen.
   Geben Sie beides an, müssen Schalter und Verweis übereinstimmen.
2. Binden Sie keinen Ablage-Port und keine `ArchiveDatabaseConfiguration`. Übergeben Sie Ihre `INSTALLATION_ID`
   ausdrücklich als `installationId`. Der Vorgabewert der Referenzanwendung für den aktiven Betrieb greift bei
   Abschaltung nicht. Verwenden Sie beim Wiederanschluss und bei jedem weiteren Start dieselbe
   Kennung.
3. Initialisieren Sie.

**Erfolg:** Der Bericht nennt `archive = DISABLED` mit Begründung; jede Initialisierung meldet außerdem einen
Logeintrag `WARN` und das Ereignis `ARCHIVE_DISABLED` im Audit der Installation.

**Wenn es scheitert:** Abschaltung ohne gültige Begründung, Begründung ohne Abschaltung, abgeschaltet bei angebundener
Ablage oder widersprüchliche Angaben sind `ARCHIVE_CONFIGURATION_INVALID`.

**Folgen:** Die Initialisierung wendet die Ablage nicht an. Mit Restore-Angabe erfasst und prüft sie
die Wiederherstellung weiterhin im Audit. **Ein Restore kann Löschungen, auch von Mandanten,
Sperren und Sperrvermerke führender Quellen, Zurückhaltungen und Ausnehmungen rückgängig machen. Den Datenschutz
stellen dann Sie sicher.**
Löschungen und Vermerke bleiben als ausstehende Einträge in der Datenhaltung. Prüfen Sie beim Start
`pendingArchiveEntries`. Bei abgeschalteter Ablage fehlen die Altersmetrik `blf.archive.pending.age` und der
Logeintrag zum Rückstand. Stellen Sie alle Instanzen gleich ein, sonst ist die Ablage lückenhaft.

### Die Ablage wieder einschalten

1. [Richten Sie die Ablage ein](#ablage-außerhalb-der-datenhaltung-einrichten) und entfernen Sie die
   Abschalt-Angaben.
2. Initialisieren Sie.

Beim ersten Wiederanschluss entfernt der Start den Abschaltzustand und warnt mit `WARN`. Bei Erfolg meldet
`archive` dann `Enabled(reenabled = true)`. Der Start wendet zuerst den Archivbestand an. Nach der Freigabe
überträgt der Hintergrunddienst den Rückstand. Prüfen Sie den Fortschritt über `blf.archive.pending.age`.

Scheitert das Lesen beim Anwenden, bleibt der Rückstand erhalten. Beheben Sie die Ursache und starten Sie
erneut. Der Bericht nennt dann `Enabled(reenabled = false)`, weil der vorherige Start den Abschaltzustand
bereits entfernt hat.

**Grenzen:** Was ein Restore inzwischen entfernt hat, erreicht die Ablage nie. Vermerke aus der Zeit davor zu einem
währenddessen gelöschten Mandanten bleiben in der Ablage; entfernen Sie sie selbst.

### Nachschlagen: Fehlerkennungen der Ablage

| Fehlerkennung | Ursache |
|---|---|
| `PORT_NOT_CONFIGURED` | Im aktiven Profil fehlt ein erforderlicher Ablage-Port |
| `INSTALLATION_CONFIGURATION_INVALID` | Die Kennung ist ungültig, weicht von der vorhandenen Kette ab oder fehlt bei der Abschaltung |
| `ARCHIVE_CONFIGURATION_INVALID` | Angabe fehlt oder ist ungültig, Tabelle fehlt oder ist nicht lesbar, oder die Datenbank ist die Datenhaltung. Mit `tenantId` und einer Kategorie in `parameter`: Ein Vermerk der Ablage ist ungültig oder widerspricht dem Bestand |
| `ARCHIVE_UNAVAILABLE` | Datenbank nicht erreichbar oder beim Anwenden nicht lesbar |
| `TRANSPORT_NOT_SECURED` | Verbindung nicht absicherbar |

## Datenhaltung wiederherstellen

**Wer:** der Betreiber. Eine Wiederherstellung betrifft die ganze Installation; einzelne Mandanten lassen sich nicht
getrennt zurückholen.

**Vor dem Wiederanlauf:**

1. Stellen Sie die Datenhaltung aus der Sicherung wieder her, **nicht** die Ablage. Enthält die Sicherung noch
   keinen Bestandsnachweis der Tabellen,
   [übernehmen Sie ihn](#installierte-objekt--und-relationstabellen-übernehmen), bevor Sie eine Instanz starten.
2. Bei aktiver Ablage muss die Instanz sie vor dem ersten Zugriff lesen können. Haben Sie die Ablage
   [ausdrücklich abgeschaltet](#ohne-ablage-betreiben), prüfen Sie selbst, welche Löschungen und Sperren
   Sie nach dem Restore erneut durchsetzen müssen.
3. Halten Sie je Mandant und für die Installation die letzte bekannte Nummer des Audit-Prüfpunkts bereit (Metrik
   `blf.audit.checkpoint` oder Logeintrag); damit wird die Lücke genau ausgewiesen. Ohne sie wählt das Framework die
   neue Nummer aus `restoredAt` so hoch, dass die Lücke alle verlorenen Nummern umfasst; nennen Sie dann bei jeder
   späteren Prüfung die jüngste Nummer aus der Metrik oder dem Logeintrag.
4. Halten Sie die [Schlüssel](#schlüssel-verwahren) verfügbar.
5. Bereiten Sie die **Restore-Angabe** vor: `restoreId` (1 bis 64 Zeichen `[A-Za-z0-9_-]`), `restoredAt`,
   `lastKnownSequences`, wahlweise `installationSequence`. Vergeben Sie für jeden Restore eine neue `restoreId`; allein
   ein erneuter Start zum selben Restore verwendet dieselbe. `restoredAt` liegt in den Jahren 1970 bis 9999 (UTC), jede
   Nummer von 0 bis 10^15. Nennen Sie 0 allein, wenn es für diese Kette nie einen Prüfpunkt gab; kennen Sie die Nummer
   nicht, lassen Sie den Eintrag weg. Lassen Sie die Restore-Angabe nicht weg, ohne gelesen zu haben, was dann
   [unterbleibt](#ohne-die-restore-angabe): Manches lässt sich danach nicht zurücknehmen.
6. Nutzt Ihre Installation einen Broker, legen Sie fest, dass die Prozesse **mit** Messaging-Adapter vor denen ohne
   starten. Das Framework prüft die Reihenfolge nicht.

**Wiederanlauf:**

7. Reichen Sie die Angabe an `initialize` weiter, bei den Integrationen als `restore.*`. **Alle Instanzen erhalten
   dieselbe Angabe.**

Die Initialisierung führt vor jeder Annahme von Anfragen aus:

- Ein Prozess mit gebundenem Messaging-Adapter legt zuerst das Merkmal an, dass die Installation einen Broker nutzt,
  falls der wiederhergestellte Stand es nicht trägt (nur mit Restore-Angabe). Ab da stellt kein Prozess ohne Adapter im
  Prozess zu, auch nicht die Zeilen, die das erneute Anwenden der Ablage erzeugt; sie gehen an den Broker.
- Sie erfasst den Restore je Mandant im Audit mit der Lücke und sichert neu ab (nur mit Restore-Angabe).
- Offene Anforderungen zur Principal-Zuordnung entfallen, Öffnungen des Startzustands werden geschlossen; laufende und
  angehaltene Quellenläufe, Bestandsaufnahmen, offene Zuordnungen, Zieländerungen und die Bindungen werden verworfen,
  die automatische Erstübernahme ist ausgeschaltet (nur mit Restore-Angabe).
- Vorgelegte, nicht zugestimmte Starts von Rezertifizierungskampagnen verfallen, und alle nicht abgeschlossenen
  Kampagnen mit automatischem Entzug aus dem Stand der Sicherung verlieren ihn dauerhaft (nur mit Restore-Angabe).
- Sie wendet aus der Ablage **allein** Löschungen und die Vermerke zu führenden Quellen und Ausnehmungen an (bei jeder
  Initialisierung, außer bei abgeschalteter Ablage); ein nach der Sicherung gelöschter Mandant wird erneut gelöscht.
  Er ist vor der ersten Anfrage gesperrt und bleibt es, bis er gelöscht ist, auch wenn das Löschen scheitert oder auf
  die Vernichtung seiner Schlüssel wartet; die übrigen Mandanten werden bedient. Der Bericht nennt ihn in
  `pendingTenantDeletions`, dazu Logeintrag `WARN` und Metrik `iam.tenant.erasure.pending`.
  **Beim erneuten Anwenden gewinnt die Löschung:** Beziehungen, Zuweisungen und Zugriffe, die der wiederhergestellte
  Stand noch auf das Objekt oder von ihm führt, werden entfernt bzw. beendet und auditiert, auch wo sie sonst das
  Löschen hindern; offene Zugriffsanfragen, die das Objekt nennen, scheitern. Andere Objekte löscht das nicht.
- Sie prüft die Audit-Ketten (mit Restore-Angabe).

**Erfolg:** Der Zustand ist `READY`, und der Bericht nennt die `restoreId`.
[Werten Sie danach die Befunde aus](#die-befunde-der-audit-prüfung-nach-einem-restore-auswerten).

**Wenn es scheitert:** `ARCHIVE_UNAVAILABLE` (Ablage nicht lesbar); `ARCHIVE_CONFIGURATION_INVALID` mit `tenantId`
und einer Kategorie in `parameter`: Ein Vermerk zu einer führenden Quelle (`SOURCE_BLOCK`, `SOURCE_HOLDBACK`) oder eine
Ausnehmung (`ACCOUNT_EXEMPTION`) ist ungültig oder widerspricht dem Bestand. Der Vermerk bleibt ohne Wirkung, und die
Instanz bedient nichts, auch keinen anderen Mandanten;
`PERSISTENCE_UNAVAILABLE` (die Rücknahme des Merkmals gelang nicht). Scheitert ein Prozess mit Messaging-
Adapter nach dem Anlegen des Merkmals, nimmt er es zurück; ein schon vorhandenes bleibt. Das Merkmal besteht erst nach
gelungener Initialisierung dauerhaft. Gelang die Rücknahme nicht oder stürzte der Prozess ab, besteht es: Dann stellen
Prozesse ohne Adapter nicht im Prozess zu, auch nachdem ein Prozess mit Adapter die Initialisierung abgeschlossen hat,
bis Sie [zur Zustellung im Prozess zurückkehren](betrieb-messaging.md#zur-zustellung-im-prozess-zurückkehren). Die
Wiederholung mit derselben `restoreId` wiederholt die Schritte des Restores nicht. Einen Wert außerhalb der
zulässigen weist schon der Konstruktor der Restore-Angabe mit `IllegalArgumentException` ab; der Text nennt das Feld.

**Beschädigte Prüfpunktnummer:** Endet der Start mit `PERSISTENCE_UNAVAILABLE` und `sequence`, ist die gespeicherte
Nummer eines Prüfpunkts beschädigt; der Fehler nennt den Mandanten, ohne Mandant ist es die Kette der Installation. Ein
erneuter Start hilft nicht. Stellen Sie eine andere Sicherung wieder her.

**Signaturschlüssel nicht erreichbar:** Der Start gelingt trotzdem. Der Prüfpunkt fehlt dann, und ein Logeintrag `WARN`
nennt den Mandanten mit `tenant_id`, die Installation mit `scope`. Ist der Schlüssel wieder erreichbar, starten Sie mit
derselben, unveränderten Angabe neu; das holt den Prüfpunkt nach, ohne den Restore erneut zu erfassen. Bis dahin meldet
eine Prüfung mit einer verlorenen Nummer `CHECKPOINT_NEWEST_MISSING`. Passt die Angabe nicht zum Stand der Kette,
entsteht der Prüfpunkt nicht; ein `WARN` nennt das und dazu den Mandanten oder `scope`. Haben Sie die Angabe geändert,
etwa eine Nummer in `lastKnownSequences` ergänzt, starten Sie mit der ursprünglichen neu. War sie unverändert, hat sich
die Kette geändert: [Prüfen Sie sie](betrieb-audit.md#die-audit-kette-prüfen).

**Angabe entfernen:** Entfernen Sie die Restore-Angabe, sobald alle Instanzen `READY` sind und kein Prüfpunkt aussteht.
Solange sie übergeben wird, signiert ein Neustart einen gelöschten Prüfpunkt des Restores erneut.

**Unbekannter Mandant:** Nennt `lastKnownSequences` einen Mandanten, den die Sicherung nicht enthält, startet das System
und schreibt je Eintrag ein `WARN`. Prüfen Sie dann die Schreibweise.

**Zielbindungen einer eigenen Fachdomäne der Provisionierung:** Nach einem Restore mit Angabe kann eine Bindung warten,
wenn nach der Sicherung eine andere Umsetzung oder Konfiguration ihres Connectors freigegeben war. Der Bericht nennt sie
mit `CAPABILITY_MISSING`, und ein Logeintrag `WARN` nennt die festgehaltenen Stände. Erweiterungen und Bestandsläufe
ruhen dann; Entzüge laufen sofort, gelten aber erst nach dem Warten als bestätigt. Halten Sie die Nachweise über die
Nachfolge der Umsetzungen bei jeder Instanz vor. Vergleichen Sie die Stände im Logeintrag mit Ihrer Aufzeichnung der
seit der Sicherung freigegebenen, **bevor** Sie die Betreiberbindungen erneut übergeben. Der Bericht genügt dafür nicht:
Einen unbekannten Stand nennt er nicht. Fehlt einer, liefern Sie den Nachweis nach und starten die Instanzen mit
derselben, unveränderten Restore-Angabe neu, auch wenn Sie sie schon entfernt hatten. Prüfen Sie vorher die
[Audit-Kette](betrieb-audit.md#die-audit-kette-prüfen) mit der letzten bekannten Nummer: Ein Start mit der Angabe
signiert einen gelöschten Prüfpunkt des Restores erneut. Entfernen Sie die Angabe danach wieder. Nach der Übergabe kann
ein Entzug schon fälschlich als bestätigt gelten; das Nachliefern öffnet ihn nicht wieder. Prüfen Sie solche Entzüge im
Ziel. Nach der Freigabe der Restore-Sperre erkennt die Bibliothek weitere frühere Stände nicht mehr. In Mandanten, die
Sie nach dem Restore angelegt haben, setzt der nächste Start mit der Angabe einmal die Sperren nach einem Restore; geben
Sie sie dort frei. Ohne Nachweis endet das Warten, wenn die Verantwortlichen der Fachdomäne den nach der Sicherung
geltenden Stand wieder freigeben oder die geltende Fassung unverändert neu vorlegen und freigeben. Mit dieser Vorlage
bestätigen sie, dass im Ziel kein Objekt aus einem anderen Stand besteht, das der geltende nicht findet.

**Grenzen:** Nach dem erneuten Anwenden einer Löschung kann ein verbundenes Objekt eine Mindestkardinalität oder eine
Validierung verletzen; prüfen Sie die im Audit entfernten Beziehungen.

### Ohne die Restore-Angabe

**Ohne die Restore-Angabe** erkennt das Framework einen Restore nicht. Eine aktive Ablage wendet es dennoch an.
Bei [abgeschalteter Ablage](#ohne-ablage-betreiben) entfällt dieser Schutz. Die fehlende Restore-Angabe wirkt sich
in beiden Betriebsarten auf Audit und offene Vorgänge aus.

- Das Framework weist keine Lücke im Audit aus,
- offene Öffnungen des Startzustands wirken bis zu ihrem Ende, auch inzwischen geschlossene,
- offene Anforderungen, Läufe, Zuordnungen und Bindungen des Sicherungsstands bleiben bestehen,
- vorgelegte Starts von Rezertifizierungskampagnen bleiben offen, und **Kampagnen mit automatischem Entzug und
  erreichter Frist entziehen beim ersten Lauf sofort**, auch wo eine Bestätigung nach der Sicherung verloren ging:
  Verlorene Bestätigungen können Sie nicht mehr rechtzeitig wiederholen,
- **aktivierende und löschende Übergänge laufen sofort** (Rückkehr, Eintritt, Wiedereintritt, Löschen von Konten):
  Verlorene Änderungen können Sie nicht mehr rechtzeitig wiederholen,
- eine Instanz ohne Angabe kann bedienen und fällige Kampagnen entziehen, bevor eine andere die Schritte beendet hat,
- das Merkmal, dass die Installation einen Broker nutzt, entsteht erst nach dem Anwenden der Ablage: Stellt ein Prozess
  ohne Messaging-Adapter bis dahin im Prozess zu, **erhält der Broker diese Zeilen nie.** Dasselbe gilt für einen
  Prozess ohne Adapter, der nach einem Restore vor dem Prozess mit Adapter startet, wenn die Sicherung das Merkmal nicht
  trägt.

Eine Anwendung mit einer eigenen Fachdomäne der Provisionierung kann ihre Zielbindungen beim Start prüfen und
erweiternde Aufträge zurückhalten, bis sie die Bindung freigibt; Entzüge laufen weiter. Das gilt nur für diese
Fachdomäne und nur, wenn die Anwendung die Abfrage bindet. Es ersetzt die Restore-Angabe nicht: Übergeben Sie sie bei
jedem Restore. Starten Sie nach einem Restore auch keine ältere Fassung der Anwendung ohne diese Abfrage; sie prüft
nichts und führt erweiternde Aufträge aus, die noch nicht zurückgehalten sind.

### Die Befunde der Audit-Prüfung nach einem Restore auswerten

**Wann:** nach jeder Initialisierung mit Restore-Angabe. **Ein Befund lässt die Initialisierung nicht scheitern**, und
eine manipulierte Kette hält den Betrieb nicht an.

1. Lesen Sie `auditVerification` im Bericht der Initialisierung: je Mandant ein Ergebnis mit `tenantId`, `result` und
   `findings`, für die Kette der Installation eines ohne `tenantId`.
2. Alarmieren Sie zusätzlich auf Logeinträge der Stufe `ERROR`: Zu jedem Befund `MANIPULATION` und jedem Ergebnis
   `NOT_EXECUTED` entsteht einer mit Code und `tenant_id`.
3. Prüfen Sie bei Bedarf [erneut](betrieb-audit.md#die-audit-kette-prüfen), mit der letzten bekannten Nummer.

**Erfolg:** Kein Befund `MANIPULATION` und kein `NOT_EXECUTED`. Die ausgewiesene Lücke erscheint als `RESTORE_GAP`.

**Wenn es scheitert:** Ein Befund `MANIPULATION` verlangt Klärung; `NOT_EXECUTED` heißt, dass für die Kette nichts
geprüft ist ([Prüfung wiederholen](betrieb-audit.md#die-audit-kette-prüfen)).

**Grenzen:** Wer weder Bericht noch Log auswertet, bemerkt den Befund erst bei der nächsten Prüfung.

## Nach der Wiederherstellung nacharbeiten

**Anlass:** nach jedem Restore. **Alles übrige gilt im Stand der Sicherung**, auch jede Sperre. Das System erkennt
nicht, was verloren ging.

**Voraussetzungen:** Die Initialisierung ist mit `READY` abgeschlossen; Sie haben eine eigene Aufzeichnung dessen, was
nach der Sicherung geschah, und die Berechtigungen für die genannten Aufgaben.

**Schritte:**

**Sofort, ohne Schonfrist.** Die 24-Stunden-Frist unten gilt für diese Punkte nicht:

- [ ] **Mandantensperren und Löschvormerkungen** erneut setzen: Ein im Verlustfenster gesperrter oder vorgemerkter
  Mandant ist wieder aktiv ([sperren](mandanten-verwalten.md#einen-mandanten-sperren)).
- [ ] **Sicherheitssperren von Identitäten** erneut setzen
  ([sperren](identitaeten-verwalten.md#eine-identität-sofort-sperren)): Eine im Verlustfenster gesetzte gilt nicht.
- [ ] Verlorene Austritte, Entzüge und Entscheidungen wiederholen: Zuweisungen, Zugriffe, Berechtigungen, Zuordnungen
  von Principals.
- [ ] Beendete Vertretungen erneut beenden: Eine im Verlustfenster beendete wirkt wieder.
- [ ] Den aktiven Stand der Regelpakete und Berechtigungsmodelle prüfen. Ein abgelöster Stand kann wieder aktiv oder
  aktivierbar sein, auch mit einem entzogenen Recht. Ging der Abbruch von Prozessinstanzen verloren, laufen sie
  weiter, bis der Stand erneut aktiviert ist.

**Danach:**

- [ ] Betreiberbindungen erneut übergeben; vorher ruhen Quellenläufe und Zielaufrufe.
- [ ] Wurde nach der Sicherung ein Ziel [entfernt](ziele-und-quellen.md#ein-ziel-entfernen), hat es wieder seine
  Abbildung: Führen Sie es **schon bei der Initialisierung** in der Zielkonfiguration, sonst scheitert sie mit
  `CONNECTOR_CONFIGURATION_INVALID`. Geben Sie dort die zuletzt gültige Kennung seiner Bindung an und
  [entfernen Sie es erneut](ziele-und-quellen.md#ein-ziel-entfernen), ohne es vorher neu zu binden. Nennen Sie in
  `changedBy`, wer handelt; sonst wird die ganze Übergabe mit `OPERATOR_BINDING_ACTOR_MISSING` abgewiesen, auch die
  übrigen Bindungen des Mandanten.
- [ ] **Innerhalb von 24 Stunden** verlorene Änderungen am Lebenszyklus wiederholen. Mit Restore-Angabe warten Rückkehr,
  Eintritt, Wiedereintritt und Löschen diese Frist ab; Austritte laufen sofort, ebenso fällige Beginne und Enden von
  Zuweisungen und Zugriffen.
- [ ] Mandanten, die die Sicherung nicht enthält, sind mit ihren Daten verloren; stellen Sie fest, welche es waren.
- [ ] Quellenkonfigurationen und die Liste der Freigabeschlüssel prüfen.
- [ ] Erstübernahme und Zieländerungen bei Bedarf neu vorlegen und freigeben.
- [ ] Starts von Rezertifizierungskampagnen mit automatischem Entzug bei Bedarf [neu vorlegen und zustimmen
  lassen](zugriffe-verwalten.md#dem-start-einer-kampagne-mit-automatischem-entzug-zustimmen): Offene Vorlagen verfallen,
  und eine Zustimmung aus dem Verlustfenster ist verloren.
- [ ] Kampagnen mit automatischem Entzug aus der Sicherung [von Hand zu Ende
  führen](zugriffe-verwalten.md#wenn-der-automatische-entzug-entfällt): Mit Restore-Angabe entziehen sie nicht mehr
  automatisch, auch die noch nicht gestarteten; überfällige Positionen entscheidet der Security Officer. Wollen Sie
  wieder einen automatischen Entzug, legen Sie neue Kampagnen an. **Ohne Restore-Angabe** wird bei erreichter Frist
  sofort entzogen, auch wo eine Bestätigung verloren ging.
- [ ] Unbestimmte Werte, deren Bestätigung verloren ist, erneut bestätigen.
- [ ] Im Ziel prüfen, was nach der Sicherung angelegt wurde: Ein Konto ohne gespeicherte Übernahme gilt als fremd.
  Tun Sie das, bevor jemand [ein Löschen ohne bestätigtes Konto
  freigibt](identitaeten-verwalten.md#das-löschen-ohne-bestätigtes-konto-freigeben): Ein solches Konto kann als nie
  verwaltet gelten und beim Löschen aktiv bleiben.
- [ ] Den Startzustand prüfen: Ein Stand vor seinem Ende stellt ihn wieder her. Wiederholen Sie keine Öffnung
  selbsttätig.
- [ ] Mit Messaging-Adapter: Ereignisse aus dem Verlustfenster werden abgewiesen
  ([Aufbewahrung](betrieb-messaging.md#rückstände-und-aufbewahrung-versandter-ereignisse-überwachen)).
- [ ] Wiederholungen von Clients: Hat der Restore die Aufzeichnung einer `commandId` verloren, wirkt sie erneut.

**Erfolg:** Jeder Punkt der Liste ist geprüft und, wo nötig, wiederholt.

**Wenn es scheitert:** Eine Wiederholung scheitert mit der Fehlerkennung ihrer Aufgabe; folgen Sie dort der Abhilfe.

**Grenzen:** Was Ihre eigene Aufzeichnung nicht führt, erfahren Sie vom System nicht.

## Nachschlagen: Eingaben des Betreibers

| Eingabe | Wann | Worauf Sie achten |
|---|---|---|
| `INSTALLATION_ID` | vor der ersten Übergabe von Freigabeschlüsseln oder Regelpaketen; vor der Initialisierung, wo die Mandantenverwaltung eingebunden, die Ablage abgeschaltet oder ein Messaging-Adapter gebunden ist | je Installation verschieden; sie ändert sich nicht |
| Liste der Freigabeschlüssel (`AllowlistPort`) | nach jeder Initialisierung und bei jeder Änderung | je Mandant und für die Installation ([übergeben](autorisierung-einrichten.md#die-liste-der-freigabeschlüssel-übergeben)) |
| Betreiberbindungen (`OperatorBindingPort`) | nach jeder Initialisierung und bei jeder Änderung, auch nach einem Restore | ausdrücklich Entferntes mitgeben, beim Entfernen eines Ziels auch `changedBy` ([Ziele und Quellen](ziele-und-quellen.md#betreiberbindungen-übergeben)); eine [Erklärung zur Eindeutigkeit](ziele-und-quellen.md#eindeutige-benutzer-und-entities-erklären) steht in der Bindung und gilt erst wieder mit der Übergabe |
| Übrige Connector-Konfiguration | mit Ihrer Konfiguration | kein Principal darf sie ändern |
| Datenbank der Ablage oder ihre Abschaltung | vor der Initialisierung | [Ablage](#ablage-außerhalb-der-datenhaltung-einrichten) |
| Messaging-Broker oder die Abweichung | vor der Initialisierung | [Messaging-Broker](betrieb-messaging.md) |
| Rechte der Connectoren im Ziel | vor der Freigabe der Abbildung | [Rechte im Ziel begrenzen](betrieb-rechte-im-ziel.md) |
| TLS-Abweichungen | nur bei Bedarf | [TLS-Verbindungen](betrieb-transportabsicherung.md) |
| Öffnen und Schließen des Startzustands (`PrincipalBootstrapPort`) | nur im Notfall | [Startzustand wieder öffnen](autorisierung-einrichten.md#den-startzustand-wieder-öffnen) |
| Aufbewahrungsverfahren (`AuditRetention`) | regelmäßig | [Aufbewahrungsverfahren](betrieb-audit.md#das-aufbewahrungsverfahren-ausführen) |
| Prüfung der Audit-Ketten (`AuditVerifier`) | nach Ihrem Plan, nach jedem Restore, bei Verdacht | [Kette prüfen](betrieb-audit.md#die-audit-kette-prüfen) |
| Restore-Angabe | nach einem Restore | [Wiederherstellen](#datenhaltung-wiederherstellen) |
| Schlüssel | je Mandant (Signaturschlüssel mit dessen Anlage) und Installation | [Schlüssel](#schlüssel-verwahren) |
| `AUDIT_ARCHIVE_RETENTION` | vor dem produktiven Betrieb | [Aufbewahrung](betrieb-audit.md#die-aufbewahrungsfrist-benennen) |
| `DRIFT_POLICY` | vor dem ersten Ziel | [Drift](ziele-und-quellen.md#abweichungen-im-ziel-drift-behandeln) |

## Hintergrund

Das Framework schreibt nach dem Commit in die Ablage; ein Eintrag bleibt ausstehend, bis die Ablage ihn bestätigt, und
der Anlass wartet nicht darauf. Die Ablage ist nur anhängend; Zeilen entfernt allein das Löschen eines Mandanten. Ohne
Ablage gelten alle Zusagen nicht, dass etwas nach einem Restore erneut angewendet wird oder bestehen bleibt.

## Stillgelegtes Modul austragen

Beenden Sie vor dem ersten Einsatz des Werkzeugs sämtliche Schreiber mit altem Stand. Verhindern Sie
ihren Neustart. Danach beenden Sie für ein Austragen alle Replikate, die das betreffende Modul binden.
Rechnen Sie für jede laufende Komposition mit Modulen zusätzlich zum konfigurierten Verbindungsvorrat
eine eigene PostgreSQL-Sitzung ein. Bei zehn Arbeitsverbindungen und zwei Replikaten sind das 22
Verbindungen zuzüglich Werkzeug, Verwaltung und anderer Dienste. Die Bindung braucht eine frische
physische Verbindung derselben Installation außerhalb des Vorrats. Schalten Sie weder eine automatische
Wiederverbindung noch einen Pool zwischen diese Sitzung und PostgreSQL.

Bei Verlust der Bindung starten Sie die Komposition neu. Bereits geschützte Arbeit kann bis zum
Transaktionsende laufen. Warten Sie auch darauf, dass der Server ein getrenntes Sitzungsende erkannt hat.

Welche Tabellen zu einem Modul gehören, sagt der Nachweis in `blf_installation_module_origin`: je Modul alle Tabellen
mit ihrer Historie, auch die einer früheren Fassung. Die Bereitstellung schreibt ihn; ein Start ändert ihn nicht. Wie
Sie ihn einrichten, steht unter [Nachweis der Modultabellen](#nachweis-der-modultabellen-einrichten-und-fortschreiben).

Verwenden Sie eine Werkzeugkomposition mit der Moduldeklaration und dem `PostgresModuleUseStore` derselben
Installation. Starten Sie darin keine Laufzeit und rufen Sie `ModuleRegistry.deregister(artifactName)` auf.
Das Werkzeug versucht zuerst den Ausschluss des Namens, auch bei fehlendem Eintrag. Unter diesem
Ausschluss und der Sperre des Verzeichnisses prüft es die nachgewiesenen Tabellen über alle Mandanten.

| Ergebnis | Bedeutung |
|---|---|
| `DEREGISTERED` | Der Nachweis ist vollständig und jede Tabelle leer. Der Eintrag fehlt nach bestätigtem Commit. Der Nachweis bleibt. Erst dann erscheint die INFO-Meldung mit dem Artefaktnamen. |
| `IN_USE` | Die Deklaration fehlt, der Name ist durch Bindung, laufende Arbeit oder Werkzeug belegt, eine Tabelle führt Zeilen oder ist nicht lesbar, oder der Nachweis fehlt, nennt das Modul oder eine seiner Tabellen nicht, ist verändert oder gehört zu einem anderen Stand. Der Eintrag bleibt. |

Prüfen Sie bei `IN_USE` zuerst Deklaration, Sitzungen und offene Transaktionen. Richten Sie einen fehlenden
Nachweis anhand der vollständigen Installationsunterlagen ein. Wiederholen Sie den Aufruf erst nach
Klärung der Ursache. Prüfen Sie bei einem technischen Fehler den Verzeichnisstand, insbesondere
bei unbekanntem Commitausgang. Eine fehlende Erfolgsmeldung belegt keinen Rollback. Das Löschen eines
Mandanten erreicht die Tabellen eines ausgetragenen Moduls nicht; tragen Sie den Eintrag deshalb nie von Hand aus.

Wollen Sie die leeren Tabellen danach entfernen, übergeben Sie das DDL zusammen mit der neuen Zuordnung an die
Fortschreibung des Nachweises. Ein erneuter Start mit dem Modul trägt es wieder ein.

## Installierte Objekt- und Relationstabellen übernehmen

Die Schemabereitstellung führt den Bestandsnachweis in `blf_installation_replay_catalog`. Das
Sicherungsinventar enthält ausschließlich fachliche Typ- und Relationskennungen und ihre physischen Tabellen.
Schemamigrationen übergeben ihren bekannten Ausgangs- und Zielstand mit dem DDL an
`PostgresReplayCatalogSetup.migrate`. Die Bereitstellung prüft den gesicherten Katalog und hält die Tabellensperren
bis zum gemeinsamen Commit des neuen DDL- und Inventarstands.
Für eine neue Installation liefert `PostgresReplayCatalogSetup.newInstallation` die Anweisungen des Nachweises.
Übergeben Sie ihr das Inventar aus der Schemaableitung (`replayInventory`). Führen Sie zuerst die Anweisungen aus
`PostgresReplayCatalogSetup.beforeInstallation(modules)` aus, danach das erzeugte DDL und zuletzt den Nachweis.
Alle drei Schritte gehören in dieselbe Transaktion und verwenden denselben Stand der Modulzuordnung.
Archivieren Sie `manifest` dieses Inventars mit der eindeutigen
Versions- und Sicherungszuordnung in den Installationsunterlagen.
Ein regelmäßig erstellter Datenbankdump enthält den eingerichteten Nachweis gemeinsam mit den Fachtabellen.

Für eine ältere Sicherung ohne Katalog bestimmen Sie das vollständige Layout der damaligen Installation anhand ihrer
Migrationsunterlagen. Verwenden Sie für die Übernahme eine eigene, vollständig belegte Migrationsunterlage und
zusätzlich das unabhängig dem Sicherungsstand zugeordnete Inventar. Beide Dateien verwenden das kanonische Format
von `PostgresReplayInventory.manifest`. Bei fehlender unabhängiger Zuordnung bleibt die Installation gesperrt.
Beenden Sie alle Schreiber und verhindern Sie Neustarts bis zum Abschluss der Bereitstellung.
Übergeben Sie `PostgresReplayCatalogSetup.adopt` eine eigene Verbindung mit eingeschaltetem Auto-Commit, den Inhalt des
Sicherungsinventars, den Inhalt der Migrationsunterlage und das DDL allein der Tabelle
`blf_installation_replay_catalog`, ohne eigene Transaktionsanweisungen. Das Schema dieser Tabelle liefert
`PostgresSchema.deriveExtension`. Der Aufruf vergleicht beide Inhalte, sperrt die benannten Tabellen und installiert
und befüllt den Katalog in einer Transaktion. Bei einer Abweichung bleibt der alte Bestand erhalten.
Ein Beispiel gibt die Referenzanwendung:
[Bestandskatalog](../referenzanwendung/registry-text-upgrade.md#bestandskatalog-der-installierten-tabellen).

Ein fehlender oder ungültiger Nachweis in der lesbaren Tabelle meldet `INSTALLATION_CONFIGURATION_INVALID` mit
`parameter=replaySubjectCatalog`. Eine technisch unlesbare Tabelle führt beim Start zu `PERSISTENCE_UNAVAILABLE`.
Ein im Bestand gefundenes Objekt oder eine seiner eingehenden oder ausgehenden Relationsarten ohne Registrierung
führt zu `PORT_NOT_CONFIGURED` mit der tatsächlichen Kennung. Stellen Sie das fehlende Modul bzw. seine Registrierung
bereit und starten Sie die Initialisierung erneut.

Eigene Persistenzadapter implementieren `ObjectStoreDeletions.lockReplaySubject` mit der Objektzeilensperre und
lesen auch bei eingeschränkter Registrierung alle beteiligten Relationsarten des Mandanten. `ObjectStore.typeOf`
ermittelt ausschließlich den tatsächlich gespeicherten Typ. Im Testkit übernimmt `ObjectStoreSubject.openReader`
zwei Mengen registrierter Typen und Arten und öffnet einen getrennten Leser auf denselben festgeschriebenen Daten.

## Nachweis der Modultabellen einrichten und fortschreiben

Die Zuordnung bilden Sie mit `PostgresModuleInventory.fromLayouts` aus den `CurrentModuleLayout` Ihrer Komposition: je
Modul seine Schemaressource und seine registrierten Typen. Bestehen Tabellen einer früheren Fassung fort, übergeben Sie
deren Layout zusätzlich unter demselben Modulnamen. Ein Modul ohne Tabellen gehört ebenfalls hinein. Archivieren Sie
`manifest` dieser Zuordnung bei den Installationsunterlagen des Stands.

Das gilt für Tabellen von Typen und Relationen. Eine Tabelle, die in der heutigen Schemaressource eines Moduls fehlt,
übernehmen Sie aus dem archivierten `manifest` des früheren Stands oder tragen sie von Hand ein. Ihre Zeile lautet
`table <modul> resource <tabelle> <tabelle>` und steht unter der Zeile `artifact <modul>`. Die Tabellenzeilen eines
Moduls stehen in der Reihenfolge `object`, `relation`, `resource`, darin nach Kennung und Tabelle. Lesen Sie das
Ergebnis mit `PostgresModuleInventory.parse`; der Aufruf weist jede andere Form ab.

| Vorgang | Aufruf |
|---|---|
| Neue Installation | `PostgresReplayCatalogSetup.beforeInstallation(modules)`, DDL und `PostgresReplayCatalogSetup.newInstallation(inventory, modules)` in einer Transaktion |
| Bestand ohne gültigen Nachweis, auch nach einem Restore | `PostgresReplayCatalogSetup.adoptModules` |
| Migration mit Wechsel der Typen oder Relationen | `PostgresReplayCatalogSetup.migrate` mit `PostgresModuleMigration` |
| Migration allein an anderen Tabellen von Modulen | `PostgresReplayCatalogSetup.migrateModules` |

Beenden Sie davor alle Schreiber, verhindern Sie Neustarts bis zum Abschluss und sichern Sie die Datenbank.

`adoptModules` verlangt einen eingerichteten Bestandskatalog, das Inventar des gesicherten Stands und getrennt davon die
zu übernehmende Zuordnung. Beide müssen gleich sein; die Zuordnung der heutigen Anwendung allein genügt nicht. Übergeben
Sie dazu das DDL der Tabelle `blf_installation_module_origin`; es läuft allein, wenn sie fehlt.

Die Bereitstellung bricht ohne Wirkung ab, wenn eine dieser Bedingungen fehlt. Die Meldung nennt die Tabelle:

- Jede Tabelle mit einem Präfix des Frameworks (`obj_`, `rel_`, `pfm_`, `pfv_`, `blf_`, `iam_`, `ext_`) gehört zum
  Grundschema oder steht in der Zuordnung, und jede genannte Tabelle besteht.
- Eine bestehende Tabelle behält gegenüber einem gültigen Nachweis ihre Module. Entfernen Sie erst die Tabelle.
- Eine belegte Tabelle kommt nur zu einem Modul hinzu, das im Modulverzeichnis steht; ohne gültigen Nachweis gilt das
  für jede. Steht das Modul nicht dort, starten Sie die Anwendung einmal mit ihm und wiederholen Sie die Übernahme.

Besteht ein Nachweis, verlangt jede Migration seine Zuordnung als Ausgangsstand. Fehlt er, läuft sie ohne ihn und legt
keinen an. Spielen Sie DDL an Modultabellen nicht von Hand ein: Eine so entstandene Tabelle fehlt im Nachweis, und das
Austragen prüft sie nur, solange die eingesetzte Fassung des Moduls sie noch anlegt.

Ein übergebenes DDL enthält kein `BEGIN`, `COMMIT` oder `ROLLBACK`; ein `SAVEPOINT` darf es enthalten. Beendet es die
Transaktion trotzdem, bricht der Lauf mit einer Meldung darüber ab. Was das Skript bis dahin festgeschrieben hat, bleibt
aber bestehen, und der Nachweis nennt die neuen Tabellen nicht. Halten Sie die Anwendung dann angehalten und tragen Sie
kein Modul aus. Stellen Sie die Sicherung von vor dem Lauf wieder her, entfernen Sie die Transaktionsanweisungen und
wiederholen Sie den Lauf. Das gilt ebenso für das DDL des Bestandskatalogs.

Ein Dump enthält den Nachweis gemeinsam mit den Tabellen desselben Stands. Ein Beispiel gibt die Referenzanwendung:
[Nachweis der Modultabellen](../referenzanwendung/registry-text-upgrade.md#nachweis-der-modultabellen).

## Urhebermengen bei automatisierten Wirkungen

Bei der Einrichtung werden bestehende Positionen und Beziehungen ohne belegbare Urheber mit `unknown`
gekennzeichnet. Bei der späteren Änderung bleibt diese Herkunft erhalten. Eine gelesene unbekannte
Urhebermenge beschränkt die Wirkung eines Prozesses auf die zulässigen Entzüge. Wer einen gelesenen Stand
selbst geschrieben hat, zählt auch bei gleichem Wert dauerhaft zu seinen Urhebern. Die Prüfung auf eigene
Vorteile weist die entsprechende Begünstigung ab, auch wenn andere den Wert später überschrieben haben.
Dies gilt ebenso für die Zuweisungslage einer Rolle nach deren Beendigung oder Verkürzung.

Bei einem solchen gewünschten Zugriff steht weiterhin die Zugriffsanfrage mit Genehmigung durch andere Personen
zur Verfügung. Für eingezeichnete Altbestände gilt die Herkunft der jeweils gelesenen Verknüpfungs- und Angebotslage;
bei unbekannter Herkunft sind die entsprechenden automatisierten Wirkungen auf Entzüge beschränkt. Ein eigener
Policy-Adapter liefert für diese Prüfung die unbekannte Herkunft geschützter Merkmale. Ein entziehendes Schreiben
vereinigt diese Herkunft in den geschriebenen Stand. Wer den Schutz eines Merkmals selbst beendet hat, kann sich
dieses Merkmal durch einen Prozess auch bei erneutem Schutz nicht gewähren lassen. Ein vor der Einrichtung beendeter
Schutz liefert keine solche bekannte Urhebermenge.
