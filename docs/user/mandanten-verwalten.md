# Mandanten verwalten

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/spezifikation.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Plattformbetreiber einer Installation, der Mandanten einrichtet und entfernt, und für den
Entwickler/Integrator, der die Verwaltung in seine Komposition einbindet
([Eine Anwendung zusammensetzen](komposition.md)).

## Die Verwaltungsrechte vergeben

**Wann:** vor dem ersten Anlegen.

**Voraussetzungen:** `INSTALLATION_ID` ist gesetzt
([Betreiber-Eingaben](betrieb-restore.md#die-eingaben-des-betreibers-festlegen)).

1. Teilen Sie `tenant.manage` zu. Mit der ausgelieferten Policy entscheidet allein das **Berechtigungsmodell der
   Installation** bzw. Ihre eigene Policy
   ([Das erste Modell](autorisierung-einrichten.md#das-erste-berechtigungsmodell-erstellen)).
2. Soll ein Principal eines Mandanten **seinen eigenen** Mandanten sperren dürfen, teilt die Policy dieses Mandanten
   `tenant.suspend-own` zu. Sprechen Sie vorher den Rückweg ab: Aufheben kann er ihn nicht.

**Erfolg:** Verwaltungsaufrufe werden angenommen.

**Wenn es scheitert:** Ohne aktives Modell der Installation ist die Verwaltung verweigert.

**Folgen:** Die beiden Rechte sind von allen Rechten auf Daten getrennt: Wer Mandanten verwaltet, liest und ändert
dadurch keine Daten; wer Daten bearbeitet, verwaltet keine Mandanten. Wer beides braucht, bekommt
beide Rechte getrennt. Ohne Zuteilung hat sie niemand (Deny-by-default). `tenant.suspend-own` erlaubt nur diesen einen
Übergang im eigenen Mandanten.

## Einen Mandanten anlegen

**Wer:** der Installationsverwalter (`tenant.manage`), ohne Mandantenkontext. Ein neuer Mandant braucht keine
Änderung am Schema, kein Release und keinen Neustart.

1. Rufen Sie das Anlegen am `TenantAdministrationPort` auf und nennen Sie die Kennung, die Sie vergeben: 1 bis 64
   Zeichen `[A-Za-z0-9_-]`, etwa `tenant-a`. Mehr nimmt das Anlegen nicht entgegen.
2. Richten Sie die Konfiguration ein: Freigabeschlüssel, Berechtigungsmodell, Regelpakete, Zielsysteme und Quellen. Er
   verwendet den Typbestand der Installation; ein eigener je Mandant ist nicht möglich.
3. Richten Sie in Ihrem Driving Adapter ein, wie der Mandant eines Aufrufs bestimmt wird
   ([Mandant eines Aufrufs](komposition.md#den-mandanten-eines-aufrufs-bestimmen)).
4. Aktivieren Sie das erste Berechtigungsmodell (oder richten Sie Ihre eigene Policy ein) und teilen Sie darin
   gegebenenfalls `tenant.suspend-own` zu.
5. Legen Sie die ersten Identitäten an und ordnen Sie Principals zu
   ([Mandanten in Betrieb nehmen](autorisierung-einrichten.md#einen-neuen-mandanten-in-betrieb-nehmen)). Für die
   Governance brauchen Sie mindestens drei Personen ([Rollen](zugriffe-verwalten.md#eine-rolle-anlegen-oder-ändern)).

**Erfolg:** Der Mandant ist `ACTIVE`; das Audit trägt `TENANT_CHANGE`. Es beginnen eine eigene Audit-Kette mit eigener
Absicherung und eigenem Signaturschlüssel und ein eigener Schlüsselsatz der Pseudonymisierung mit Tresor.

**Wenn es scheitert:** `TENANT_ALREADY_EXISTS` (die Kennung gibt es oder gab es je, auch gelöscht),
`TENANT_ID_INVALID`; der Mandant bleibt unverändert.

**Folge:** Das Framework vergibt beim Anlegen keine Berechtigung an einen Principal des Mandanten.

## Einen Mandanten sperren

**Wann:** wenn sein Betrieb ruhen soll, etwa bei Sicherheitsvorfall oder Vertragspause.

> **Restrisiko vor dem Sperren:** Aufträge und zeitgesteuerte Übergänge des Mandanten ruhen, **auch Entzüge**: Konten
> Ausgetretener bleiben während der Sperre in den Zielen aktiv. Das gilt auch beim Sperren des eigenen Mandanten und
> während einer Löschvormerkung. Entfernen Sie dringende Zugriffe vorher oder direkt im Ziel. Nach dem Aufheben wird
> das Ruhende verarbeitet.

**Wer:** der Installationsverwalter (`tenant.manage`), ohne Mandantenkontext, für jeden Mandanten.

1. Rufen Sie das Sperren auf.

**Erfolg:** Zustand `SUSPENDED`. Jeder Aufruf in den Mandanten wird ab dann vor jedem Zugriff mit `TENANT_SUSPENDED`
abgewiesen und ändert nichts. Die Daten bleiben, die übrigen Mandanten laufen weiter. Das Audit nennt den auslösenden
Principal.

**Wenn es scheitert:** `TENANT_TRANSITION_INVALID` (schon gesperrt oder anderer Zustand).

## Den eigenen Mandanten sperren

**Wer:** ein Principal des Mandanten mit `tenant.suspend-own`.

1. Rufen Sie `suspendOwn` **im Kontext Ihres Mandanten** auf. Einen anderen Mandanten können Sie damit nicht sperren.

**Erfolg:** wie oben; das Audit des Mandanten trägt Sie.

**Wenn es scheitert:** Zugriff verweigert (keine Berechtigung); `TENANT_SUSPENDED` bei schon gesperrtem Mandanten.

**Folge:** **Aufheben können Sie nicht.** Der gesperrte Mandant weist alle Aufrufe ab, auch Ihre. Nur der
Installationsverwalter öffnet ihn wieder.

## Eine Sperre aufheben

**Wer:** der Installationsverwalter (`tenant.manage`).

1. Rufen Sie das Aufheben auf.

**Erfolg:** Zustand `ACTIVE`, die Daten stehen wieder zur Verfügung; die Hintergrundverarbeitung läuft weiter.
Auditiert.

**Wenn es scheitert:** `TENANT_TRANSITION_INVALID`, etwa bei einem aktiven Mandanten.

## Einen Mandanten löschen

**Wer:** der Installationsverwalter. Das Löschen ist ein Vormerken mit Frist, kein sofortiges Entfernen.

1. Legen Sie die Frist fest (`TENANT_DELETION_PERIOD`, ganze Tage, mindestens 1, Voreinstellung 30). Ein kürzerer oder
   ungültiger Wert wird abgewiesen, der bisherige bleibt. Eine spätere Änderung wirkt nur auf spätere Vormerkungen.
2. Rufen Sie das Löschen auf. Der Mandant ist `DELETION_PENDING`, also gesperrt (mit dem
   [Restrisiko des Sperrens](#einen-mandanten-sperren)); die Frist beginnt.
3. Nach Ablauf löscht das Framework ihn und seine Daten, zeitgesteuert, idempotent und auditiert (Auslöser „System“);
   ein während eines Ausfalls fälliger Übergang wird nachgeholt.

**Erfolg:** Zustand `DELETED`; die Daten sind nicht mehr vorhanden, Aufrufe werden abgewiesen. Er bleibt als gelöschter
Eintrag bestehen, die Kennung wird nie wieder vergeben. Audit-Ereignisse und ihre Absicherung bleiben bis zum Ablauf der
Aufbewahrung.

**Ablage:** Beim Löschen schreibt das Framework einen Eintrag in das Löschprotokoll der
[Ablage](betrieb-restore.md#ablage-außerhalb-der-datenhaltung-einrichten) und entfernt dort die Vermerke des Mandanten.
Scheitert das, setzt der nächste Lauf fort, und der Mandant ist noch nicht `DELETED`; die Einträge des Löschprotokolls
bleiben. Bei abgeschalteter Ablage entfällt dieser Schritt.

**Warnung:** Löschen Sie nie Zeilen eines Mandanten direkt in der Datenbank. Das umgeht Frist, Audit und
Löschprotokoll und kann die Audit-Kette brechen. Das Löschen einzelner Objekte oder Identitäten ist ein anderer
Vorgang innerhalb des Mandanten.

## Eine Löschvormerkung zurücknehmen

1. Rufen Sie **vor Ablauf der Frist** das Zurücknehmen auf.

**Erfolg:** Die Frist bricht ab, der Mandant ist wieder `ACTIVE`, die Daten sind vollständig.

## Schlüssel nach dem Löschen vernichten

**Wer:** der Betreiber. Die Schlüssel enden nicht alle zugleich.

1. Vernichten Sie nach dem Löschen die Schlüssel der Pseudonymisierung, des Tresors und des `LookupKeyProvider`.
2. Bewahren Sie die Schlüssel der Audit-Absicherung **bis zum Ablauf der Aufbewahrung** auf
   ([Schlüssel und Zeitpunkte](#nachschlagen-schlüssel-eines-gelöschten-mandanten)).
3. Verwahren Sie den Absicherungsschlüssel getrennt von der Datenhaltung des Audits und nehmen Sie ihn in Ihre
   Sicherung auf; der Schlüssel eines anderen Mandanten ersetzt ihn nicht.

**Folgen:** Ist keine Frist der Aufbewahrung benannt, läuft sie nicht ab, und der Schlüssel bleibt dauerhaft. Ist er
früher vernichtet, bleibt die Kette lesbar, ist aber nicht mehr prüfbar.

## Fehler beheben

Suchen Sie Code oder Verhalten in [Fehlerbilder](#nachschlagen-fehlerbilder) und folgen Sie der Abhilfe.

## Nachschlagen: Schlüssel eines gelöschten Mandanten

| Schlüssel | Was Sie tun |
|---|---|
| Schlüsselsatz der Pseudonymisierung und Schlüssel des Tresors | nach dem Löschen vernichten; die Pseudonyme sind dann nicht mehr zuzuordnen |
| Schlüssel des `LookupKeyProvider` (Principal-Zuordnung, Quellen, Ausnehmungen) | nach dem Löschen vernichten |
| Schlüssel zum Signieren und Prüfen der Audit-Absicherung | **erst nach Ablauf der Aufbewahrung** der Audit-Ereignisse, nie früher |

## Nachschlagen: Fehlerbilder

| Fehlerbild | Ursache | Abhilfe |
|---|---|---|
| `TENANT_CONTEXT_MISSING` | Kein Mandant gesetzt | Quelle des Kontexts im Driving Adapter prüfen (etwa Claim) |
| `TENANT_CONTEXT_AMBIGUOUS` | Zwei Quellen nennen verschiedene Mandanten | Eine Quelle festlegen oder angleichen |
| `TENANT_SUSPENDED` | Gesperrt oder zur Löschung vorgemerkt | Sperre aufheben bzw. Vormerkung vor Fristende zurücknehmen |
| Ein vorhandenes Objekt wird als nicht vorhanden gemeldet | Es gehört einem anderen Mandanten | Mandantenkontext prüfen |
| Verwaltungsaufruf mit Zugriff verweigert abgewiesen | `tenant.manage` fehlt, oder der Aufruf trägt einen Mandantenkontext (außer `suspendOwn`) | Berechtigung vergeben, Kontext weglassen |
| Der Mandanten-Admin kann den eigenen Mandanten nicht sperren | `tenant.suspend-own` fehlt | Policy des Mandanten ergänzen |
| Jede Verwaltung wird verweigert | Kein Modell der Installation aktiv | Freigegebenes Modell aktivieren |
| Der Mandanten-Admin kann nach dem Sperren nicht aufheben | Der gesperrte Mandant weist alles ab | Installationsverwalter hebt auf |
| `TENANT_TRANSITION_INVALID` | Übergang passt nicht zum Zustand | Zustand prüfen, passenden Übergang rufen |
| `TENANT_UNKNOWN` | Mandant nicht vorhanden | Kennung prüfen |
| Audit-Kette eines gelöschten Mandanten nicht prüfbar | Absicherungsschlüssel zu früh vernichtet | Aus der Sicherung zurückspielen; sonst nicht prüfbar |

## Nachschlagen: Zustände eines Mandanten

| Zustand | Bedeutung | Übergänge |
|---|---|---|
| `ACTIVE` | aktiv | sperren, zur Löschung vormerken |
| `SUSPENDED` | gesperrt | aufheben, zur Löschung vormerken |
| `DELETION_PENDING` | gesperrt und vorgemerkt | Vormerkung vor Fristende zurücknehmen; nach Fristende löscht das Framework |
| `DELETED` | gelöscht | keine |

## Hintergrund

Eine Installation bedient mehrere Mandanten in einer gemeinsamen Datenhaltung. Ein Mandant ist ein Datenraum: Objekte,
Relationen, Ereignisse, Aufträge, Audit, Schlüssel und Regelpakete gehören nur ihm. Er ist selbst ein Datensatz der
Installation, und die Verwaltung ist ein berechtigter, auditierter Anwendungsfall, kein Eingriff in die Datenbank. Ein
neuer Mandant ist eine neue Zeile der gemeinsamen Datenhaltung, kein Datenraum im Sinn einer Datenbank.

Alles, was Sie lesen, ändern oder auslösen, geschieht im Mandanten Ihres Kontexts. Wie er in den Aufruf kommt, hängt
vom Driving Adapter ab; fragen Sie den Entwickler/Integrator, welche Quelle Ihre Installation verwendet.

**Das geht nicht** (planen Sie es nicht ein; dafür braucht es eine eigene Installation oder es gehört nicht in dieses
Framework): ein Objekt in einen anderen Mandanten verschieben; mandantenübergreifende Abfragen, Auswertungen oder
Relationen; ein Benutzer mit Datenzugriff über alle Mandanten; ein eigener Typbestand oder ein eigenes Schema je
Mandant; einen einzelnen Mandanten getrennt [wiederherstellen](betrieb-restore.md#datenhaltung-wiederherstellen).

Weiterlesen: [Eigene Adapter und
Mandantentrennung](eigenen-adapter-schreiben.md#den-mandanten-im-adapter-getrennt-halten).
