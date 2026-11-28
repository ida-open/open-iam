# Betreiber-Eingaben, Ablage und Restore

**Art dieses Dokuments:** Betriebsanleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/spezifikation.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Plattformbetreiber einer Installation und für den Entwickler/Integrator, der die Eingänge des
Betreibers anbindet.

## Die Eingaben des Betreibers festlegen

**Wann:** vor dem ersten Betrieb und bei den genannten Anlässen.

1. Gehen Sie die [Eingaben des Betreibers](#nachschlagen-eingaben-des-betreibers) durch.
2. Setzen Sie `INSTALLATION_ID`, je Installation verschieden; sie ändert sich nicht.
3. [Sichern Sie die Auslöser ab](#auslöser-des-betreibers-absichern) und [verwahren Sie die
   Schlüssel](#schlüssel-verwahren).

**Wenn es scheitert:** Eine ungültige oder abweichende `INSTALLATION_ID` ist `INSTALLATION_CONFIGURATION_INVALID`.

## Auslöser des Betreibers absichern

**Pflicht.** `PrincipalBootstrapPort` und `OperatorBindingPort` nehmen keinen Sicherheitskontext.

1. Sichern Sie ihre Auslöser so ab, dass nur Sie sie erreichen, kein Principal und keine Mandantenkonfiguration.
2. Bieten Sie sie in keiner Schnittstelle für Principals an.
3. Wiederholen Sie Aufrufe zum Öffnen des Startzustands nie selbsttätig.

## Schlüssel verwahren

Sie verantworten: die Signaturschlüssel des Audits je Mandant und für die Installation, die Schlüssel der
Pseudonymisierung, die Schlüssel für Principal-Zuordnung, Quellen und Ausnehmungen (`LookupKeyProvider`) und die
Schlüssel der Cursor (`CursorKeyProvider`).

- Vernichten Sie keinen Schlüssel des `LookupKeyProvider`, den noch ein Eintrag, die Ablage oder eine aufbewahrte
  Sicherung nennt.
- Beim Löschen eines Mandanten gelten [eigene Zeitpunkte](mandanten-verwalten.md#schlüssel-nach-dem-löschen-vernichten).

## Ablage außerhalb der Datenhaltung

### Ablage außerhalb der Datenhaltung einrichten

**Wann:** vor der ersten Initialisierung. Ein Restore setzt die Datenhaltung zurück; damit Gelöschtes und Gesperrtes
nicht zurückkehrt, schreibt das Framework an einen Ablageort **außerhalb** von ihr: über `DeletionLogArchive`
(Löschungen von Objekten und Mandanten) und `DurableMarkArchive` (Sperren und Sperrvermerke führender Quellen,
zurückgehaltene Angaben, Ausnehmungen, mit ihrem Ende). Die Einträge tragen Kennungen, Suchwerte und Fristen, keine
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
- **Restrisiko:** Wird die Datenhaltung zurückgesetzt oder geht sie verloren, bevor ein Eintrag in der Ablage steht,
  wird er nach dem Restore nicht angewendet.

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
   Entscheidung, 1 bis 128 Zeichen aus `[A-Za-z0-9._:/-]`.
2. Binden Sie keinen Ablage-Port und keine `ArchiveDatabaseConfiguration`, und setzen Sie `INSTALLATION_ID`.
3. Initialisieren Sie.

**Erfolg:** Der Bericht nennt `archive = DISABLED` mit Begründung; jede Initialisierung meldet außerdem einen
Logeintrag `WARN` und das Ereignis `ARCHIVE_DISABLED` im Audit der Installation.

**Wenn es scheitert:** Abschaltung ohne gültige Begründung, Begründung ohne Abschaltung, abgeschaltet bei angebundener
Ablage oder widersprüchliche Angaben sind `ARCHIVE_CONFIGURATION_INVALID`.

**Folgen:** Nichts wird nach einem Restore erneut angewendet. **Ein Restore kann Löschungen, auch von Mandanten,
Sperren, Sperrvermerke, Zurückhaltungen und Ausnehmungen rückgängig machen. Den Datenschutz stellen dann Sie sicher.**
Löschungen und Vermerke wirken sonst wie gewohnt; ihre ausstehenden Einträge wachsen in der Datenhaltung. Stellen Sie
alle Instanzen gleich ein, sonst ist die Ablage lückenhaft.

### Die Ablage wieder einschalten

1. [Richten Sie die Ablage ein](#ablage-außerhalb-der-datenhaltung-einrichten) und entfernen Sie die
   Abschalt-Angaben.
2. Initialisieren Sie.

**Erfolg:** Der Bericht nennt die Ablage als eingeschaltet mit `reenabled`, dazu ein Logeintrag `WARN`; die
ausstehenden Einträge stehen danach in der Ablage.

**Grenzen:** Was ein Restore inzwischen entfernt hat, erreicht die Ablage nie. Vermerke aus der Zeit davor zu einem
währenddessen gelöschten Mandanten bleiben in der Ablage; entfernen Sie sie selbst.

### Nachschlagen: Fehlerkennungen der Ablage

| Fehlerkennung | Ursache |
|---|---|
| `PORT_NOT_CONFIGURED` | Weder Ablage angebunden noch ausdrücklich abgeschaltet |
| `ARCHIVE_CONFIGURATION_INVALID` | Angabe fehlt oder ist ungültig, Tabelle fehlt oder ist nicht lesbar, oder die Datenbank ist die Datenhaltung |
| `ARCHIVE_UNAVAILABLE` | Datenbank nicht erreichbar oder beim Anwenden nicht lesbar |
| `TRANSPORT_NOT_SECURED` | Verbindung nicht absicherbar |

## Datenhaltung wiederherstellen

**Wer:** der Betreiber. Eine Wiederherstellung betrifft die ganze Installation; einzelne Mandanten lassen sich nicht
getrennt zurückholen.

**Vor dem Wiederanlauf:**

1. Stellen Sie die Datenhaltung aus der Sicherung wieder her, **nicht** die Ablage.
2. Stellen Sie sicher, dass die Ablage lesbar ist. Ohne sie bedient das Framework nichts.
3. Halten Sie je Mandant und für die Installation die letzte bekannte Nummer des Audit-Prüfpunkts bereit (Metrik
   `blf.audit.checkpoint`); damit wird die Lücke vollständig ausgewiesen.
4. Halten Sie die [Schlüssel](#schlüssel-verwahren) verfügbar.
5. Bereiten Sie die **Restore-Angabe** vor: `restoreId` (1 bis 64 Zeichen `[A-Za-z0-9_-]`), `restoredAt`,
   `lastKnownSequences`, wahlweise `installationSequence`.

**Wiederanlauf:**

6. Reichen Sie die Angabe an `initialize` weiter, bei den Integrationen als `restore.*`. **Alle Instanzen erhalten
   dieselbe Angabe.**

Die Initialisierung führt vor jeder Annahme von Anfragen aus:

- Sie erfasst den Restore je Mandant im Audit mit der Lücke und sichert neu ab.
- Offene Anforderungen zur Principal-Zuordnung entfallen, Öffnungen des Startzustands werden geschlossen; laufende und
  angehaltene Quellenläufe, Bestandsaufnahmen, offene Zuordnungen, Zieländerungen und die Bindungen werden verworfen,
  die automatische Erstübernahme ist ausgeschaltet.
- Sie wendet aus der Ablage Löschungen, Sperren, Vermerke und Ausnehmungen an (bei jeder Initialisierung, außer bei
  abgeschalteter Ablage); ein nach der Sicherung gelöschter Mandant wird erneut gelöscht.
- Sie prüft die Audit-Kette je Mandant und erfasst und prüft die der Installation.

**Erfolg:** Der Zustand ist `READY`, und der Bericht nennt die `restoreId`.

**Wenn es scheitert:** `ARCHIVE_UNAVAILABLE` (Ablage nicht lesbar); `INITIALIZATION_STATE_INVALID` (ungültige
`restoreId`).

**Ohne die Angabe:** Das Framework erkennt einen Restore nicht selbst. Es wendet die Ablage dennoch an, weist aber
keine Lücke im Audit aus und verwirft weder Öffnungen noch Anforderungen, Läufe und Bindungen; eine Instanz ohne Angabe
kann bedienen, bevor eine andere diese Schritte beendet hat.

## Nach der Wiederherstellung nacharbeiten

Alles übrige gilt im Stand der Sicherung. Arbeiten Sie ab:

- [ ] Betreiberbindungen erneut übergeben; vorher ruhen Quellenläufe und Zielaufrufe.
- [ ] **Innerhalb von 24 Stunden** verlorene Änderungen am Lebenszyklus wiederholen. Rückkehr, Eintritt,
  Wiedereintritt und Löschen warten diese Frist ab; Austritte laufen sofort, ebenso fällige Beginne und Enden von
  Zuweisungen und Zugriffen.
- [ ] Verlorene Entzüge und Entscheidungen wiederholen: Zuweisungen, Zugriffe, Berechtigungen, Zuordnungen von
  Principals.
- [ ] Beendete Vertretungen erneut beenden: Eine im Verlustfenster beendete wirkt wieder.
- [ ] Den aktiven Stand der Regelpakete und Berechtigungsmodelle prüfen. Ein abgelöster Stand kann wieder aktiv oder
  aktivierbar sein, auch mit einem entzogenen Recht. Ging der Abbruch von Prozessinstanzen verloren, laufen sie
  weiter, bis der Stand erneut aktiviert ist.
- [ ] Quellenkonfigurationen und die Liste der Freigabeschlüssel prüfen.
- [ ] Erstübernahme und Zieländerungen bei Bedarf neu vorlegen und freigeben.
- [ ] Unbestimmte Werte, deren Bestätigung verloren ist, erneut bestätigen.
- [ ] Im Ziel prüfen, was nach der Sicherung angelegt wurde: Ein Konto ohne gespeicherte Übernahme gilt als fremd.
- [ ] Den Startzustand prüfen: Ein Stand vor seinem Ende stellt ihn wieder her. Wiederholen Sie keine Öffnung
  selbsttätig.
- [ ] Mit Messaging-Adapter: Ereignisse aus dem Verlustfenster werden abgewiesen
  ([Aufbewahrung](betrieb-messaging.md#rückstände-und-aufbewahrung-versandter-ereignisse-überwachen)).

## Nachschlagen: Eingaben des Betreibers

| Eingabe | Wann | Worauf Sie achten |
|---|---|---|
| `INSTALLATION_ID` | vor der ersten Übergabe von Freigabeschlüsseln oder Regelpaketen, für die Mandantenverwaltung, bei abgeschalteter Ablage und mit jedem Messaging-Adapter | je Installation verschieden; sie ändert sich nicht |
| Betreiberbindungen (`OperatorBindingPort`) | nach jeder Initialisierung und bei jeder Änderung, auch nach einem Restore | ausdrücklich Entferntes mitgeben ([Ziele und Quellen](ziele-und-quellen.md#betreiberbindungen-übergeben)) |
| Übrige Connector-Konfiguration | mit Ihrer Konfiguration | kein Principal darf sie ändern |
| Datenbank der Ablage oder ihre Abschaltung | vor der Initialisierung | [Ablage](#ablage-außerhalb-der-datenhaltung-einrichten) |
| Messaging-Broker oder die Abweichung | vor der Initialisierung | [Messaging-Broker](betrieb-messaging.md) |
| Rechte der Connectoren im Ziel | vor der Freigabe der Abbildung | [Rechte im Ziel begrenzen](betrieb-rechte-im-ziel.md) |
| TLS-Abweichungen | nur bei Bedarf | [TLS-Verbindungen](betrieb-transportabsicherung.md) |
| Öffnen und Schließen des Startzustands (`PrincipalBootstrapPort`) | nur im Notfall | [Startzustand wieder öffnen](autorisierung-einrichten.md#den-startzustand-wieder-öffnen) |
| Restore-Angabe | nach einem Restore | [Wiederherstellen](#datenhaltung-wiederherstellen) |
| Schlüssel | je Mandant und Installation | [Schlüssel](#schlüssel-verwahren) |

## Hintergrund

Das Framework schreibt nach dem Commit in die Ablage; ein Eintrag bleibt ausstehend, bis die Ablage ihn bestätigt, und
der Anlass wartet nicht darauf. Die Ablage ist nur anhängend; Zeilen entfernt allein das Löschen eines Mandanten. Ohne
Ablage gelten alle Zusagen nicht, dass etwas nach einem Restore erneut angewendet wird oder bestehen bleibt.
