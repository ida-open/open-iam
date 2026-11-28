# Betreiber-Eingaben und Restore: was nur der Betreiber festlegt und wie Sie wiederherstellen

**Art dieses Dokuments:** Betriebsanleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/spezifikation.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Plattformbetreiber einer Installation und für den Entwickler/Integrator, der die Eingänge des
Betreibers anbindet.

## 1. Was Sie als Betreiber festlegen

| Eingabe | Wann | Worauf Sie achten |
|---|---|---|
| `INSTALLATION_ID` | vor der ersten Übergabe von Freigabeschlüsseln oder Regelpaketen und für die Mandantenverwaltung | je Installation verschieden; sie ändert sich nicht ([Regelpakete](autorisierung-einrichten.md#8-regelpakete-freigeben-und-aktivieren)) |
| Betreiberbindungen (`OperatorBindingPort`) | Start, jede Änderung, nach einem Restore | ausdrücklich Entferntes mitgeben ([Ziele und Quellen](ziele-und-quellen.md#2-betreiberbindungen-und-übrige-connector-konfiguration)) |
| Übrige Connector-Konfiguration | mit Ihrer Konfiguration | kein Principal darf sie ändern |
| Öffnen und Schließen des Startzustands (`PrincipalBootstrapPort`) | nur im Notfall | nicht selbsttätig wiederholen ([Autorisierung](autorisierung-einrichten.md#23-startzustand-wieder-öffnen-betreiber)) |
| Schlüssel | je Mandant und Installation | siehe unten |

**Pflicht:** `PrincipalBootstrapPort` und `OperatorBindingPort` nehmen keinen Sicherheitskontext. Sichern Sie ihre
Auslöser so ab, dass nur Sie sie erreichen. Bieten Sie sie in keiner Schnittstelle für Principals an.

**Schlüssel**, die Sie verantworten: Signaturschlüssel des Audits je Mandant und für die Installation,
Schlüssel der Pseudonymisierung, Schlüssel für Principal-Zuordnung, Quellen und Ausnehmungen (`LookupKeyProvider`) und
Schlüssel der Cursor (`CursorKeyProvider`). Vernichten Sie keinen Schlüssel des `LookupKeyProvider`, den noch ein
Eintrag, die Ablage nach Abschnitt 2 oder eine aufbewahrte Sicherung nennt. Zum Löschen eines Mandanten siehe
[Mandanten verwalten](mandanten-verwalten.md#51-was-mit-den-schlüsseln-geschieht).

## 2. Ablage außerhalb der Datenhaltung

Ein Restore setzt die Datenhaltung zurück. Damit Gelöschtes und Gesperrtes nicht zurückkehrt, schreibt das Framework an
einen Ablageort **außerhalb** der wiederherzustellenden Datenhaltung:

| Port | Inhalt |
|---|---|
| `DeletionLogArchive` | Löschungen von Objekten und Mandanten |
| `DurableMarkArchive` | Sperren und Sperrvermerke führender Quellen, zurückgehaltene Angaben und Ausnehmungen, mit ihrem Ende |

Binden Sie beide an einen Ablageort, der nur angefügt wird und **vom Backup der Datenhaltung unabhängig** ist; eine
Sicherung derselben Datenbank genügt nicht. Die Einträge tragen Kennungen, Suchwerte und Fristen, keine Attributwerte.

**Restrisiko:** Das Framework schreibt nach dem Commit. Geht die Datenhaltung vorher verloren, fehlt der Eintrag.

## 3. Wiederherstellen

### 3.1 Vor dem Wiederanlauf

1. Stellen Sie die Datenhaltung aus der Sicherung wieder her.
2. Stellen Sie sicher, dass die Ablage lesbar ist. Ohne sie bedient das Framework nichts.
3. Halten Sie je Mandant und für die Installation die letzte bekannte Nummer des Audit-Prüfpunkts bereit (Metrik
   `blf.audit.checkpoint`). Damit wird die Lücke vollständig ausgewiesen.
4. Halten Sie die genannten Schlüssel verfügbar.

### 3.2 Reihenfolge des Frameworks

Bevor es Anfragen und Schreibzugriffe annimmt:

1. Es erfasst den Restore je Mandant im Audit mit der Lücke und sichert neu ab.
2. Es wendet das Löschprotokoll an. Ein nach der Sicherung gelöschter Mandant wird erneut gelöscht.
3. Offene Anforderungen zur Principal-Zuordnung entfallen, Öffnungen des Startzustands werden geschlossen.
4. Es wendet Sperren, Vermerke und Ausnehmungen aus der Ablage an.
5. Es verwirft laufende und angehaltene Quellenläufe, laufende Bestandsaufnahmen, offene Zuordnungen von Konten,
   offene Zieländerungen und die Bindungen und schaltet die automatische Erstübernahme aus.
6. Es prüft die Audit-Kette je Mandant und erfasst und prüft die der Installation.

### 3.3 Danach: Ihre Aufgaben

Alles übrige gilt im Stand der Sicherung. Arbeiten Sie ab:

- [ ] Betreiberbindungen erneut übergeben; vorher ruhen Quellenläufe und Zielaufrufe.
- [ ] **Innerhalb von 24 Stunden** verlorene Änderungen am Lebenszyklus wiederholen. Rückkehr, Eintritt,
  Wiedereintritt und Löschen warten diese Frist ab; Austritte laufen sofort, ebenso fällige Beginne und Enden von
  Zuweisungen.
- [ ] Verlorene Entzüge und Entscheidungen wiederholen: Zuweisungen, Berechtigungen, Zuordnungen von Principals.
- [ ] Den aktiven Stand der Regelpakete und Berechtigungsmodelle prüfen. Ein abgelöster Stand kann wieder aktiv oder
  aktivierbar sein, auch mit einem entzogenen Recht. Ging der Abbruch von Prozessinstanzen verloren, laufen sie
  weiter, bis der Stand erneut aktiviert ist.
- [ ] Quellenkonfigurationen und die Liste der Freigabeschlüssel prüfen.
- [ ] Erstübernahme und Zieländerungen bei Bedarf neu vorlegen und freigeben.
- [ ] Unbestimmte Werte, deren Bestätigung verloren ist, erneut bestätigen.
- [ ] Im Ziel prüfen, was nach der Sicherung angelegt wurde: Ein Konto ohne gespeicherte Übernahme gilt als fremd.
- [ ] Den Startzustand prüfen: Ein Stand vor seinem Ende stellt ihn wieder her. Wiederholen Sie keine Öffnung
  selbsttätig.

## 4. Weiterlesen

- [Autorisierung einrichten](autorisierung-einrichten.md), [Ziele und Quellen](ziele-und-quellen.md),
  [Mandanten verwalten](mandanten-verwalten.md).
- [Eine Anwendung aus dem Framework zusammensetzen](komposition.md): die Ports anbinden.
