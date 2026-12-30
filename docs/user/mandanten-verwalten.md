# Mandanten verwalten

**Art dieses Dokuments:** Anleitung. Sie enthält keine Anforderungen und keine Festlegungen; verbindlich ist
die [Spezifikation](../../spec/specification.md) des Frameworks. Weicht diese Anleitung von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Plattformbetreiber einer Installation, der Mandanten einrichtet und entfernt, und für den
Entwickler/Integrator, der die Verwaltung in seine Komposition einbindet
([Eine Anwendung zusammensetzen](komposition.md)).

## Die Verwaltungsrechte vergeben

**Wann:** vor dem ersten Anlegen.

**Voraussetzungen:** `INSTALLATION_ID` ist gesetzt
([Betreiber-Eingaben](betrieb-restore.md#die-eingaben-des-betreibers-festlegen)); ist die Mandantenverwaltung
eingebunden und fehlt sie, scheitert die Initialisierung (`INSTALLATION_CONFIGURATION_INVALID`). Der Aussteller der
Principals, die verwalten, [gilt für die Mandanten](komposition.md#den-mandanten-eines-aufrufs-bestimmen), an denen
sie handeln: Jede Aktion an einem Mandanten, auch das Anlegen, zählt als Aufruf für ihn. Nennt der Aussteller seine
Mandanten als Liste, ergänzen Sie eine neue Kennung in der Konfiguration und initialisieren damit, bevor jemand den
Mandanten anlegt. Die Liste der Mandanten nennt ebenso allein die, für die der Aussteller gilt. Eine Abweisung, weil der
Aussteller nicht für den Mandanten gilt, steht im Audit der Installation (`ISSUER_TENANT_REJECTED`), ebenso eine
abgewiesene Aktion gegen einen nicht vorhandenen Mandanten, den der Aussteller nennt; nennt er ihn nicht, weist der
Aufruf schon am Aussteller ab. Beides zählt je Aussteller gemeinsam: Bis zur Zahl `ISSUER_REJECTION_LIMIT`
(voreingestellt 100) je Fenster `ISSUER_REJECTION_WINDOW` (voreingestellt 1 Stunde) stehen einzeln dort, jede weitere
im Fenster geht in ein Sammelereignis mit Anzahl und Zeitbereich ein; Principal und Mandant dieser weiteren stehen
darin nicht. Die zwei Werte und ihre Fehler:
[Mandant eines Aufrufs](komposition.md#den-mandanten-eines-aufrufs-bestimmen). Die Metrik
`blf.issuer.rejections` zählt jede.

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

**Wann:** für jeden neuen Datenraum. Ein neuer Mandant braucht keine Änderung am Schema und kein Release. Einen
Neustart braucht er nicht, wenn der Aussteller schon für seine Kennung gilt (`allTenants`, oder die Liste nennt sie);
sonst ergänzen Sie zuvor die Konfiguration und initialisieren neu.

**Wer:** der Installationsverwalter (`tenant.manage`), ohne Mandantenkontext; die Schlüssel legt der **Betreiber** an.

**Voraussetzungen:** Der Betreiber kann in seiner Schlüsselverwaltung hinter `AuditKeyProvider`, `LookupKeyProvider`
und, bei [Pseudonymisierung](pseudonymisierung.md), `PseudonymKeyProvider` Schlüssel für den neuen Mandanten anlegen.
Der Aussteller Ihres Principals gilt für die neue Kennung (`tenants` nennt sie, oder `allTenants`).

**Schritte:**

1. Rufen Sie das Anlegen am `TenantAdministrationPort` auf und nennen Sie die Kennung, die Sie vergeben: 1 bis 64
   Zeichen `[A-Za-z0-9_-]`, etwa `tenant-a`. Mehr nimmt das Anlegen nicht entgegen.
2. **Pflicht, mit dem Anlegen:** Der Betreiber legt den
   [ersten Signaturschlüssel des Audits](betrieb-audit.md#die-signaturschlüssel-anlegen-und-wechseln) dieses Mandanten
   an. **Das Framework erzeugt keinen Schlüssel.** Solange er fehlt, laufen die Audit-Einträge weiter, aber **kein
   Prüfpunkt wird signiert**, und die Ereignisse sind gegen Veränderung nicht geschützt.
3. Der Betreiber legt außerdem die Schlüssel der Principal-Zuordnung, der Quellen und der Ausnehmungen an
   (`LookupKeyProvider`) und, bei Pseudonymisierung, den Schlüsselsatz des Mandanten
   ([Pseudonymisierung einrichten](pseudonymisierung.md#die-pseudonymisierung-einrichten)).
4. Richten Sie die Konfiguration ein: Freigabeschlüssel, Berechtigungsmodell, Regelpakete, Zielsysteme und Quellen. Er
   verwendet den Typbestand der Installation; ein eigener je Mandant ist nicht möglich.
5. Richten Sie in Ihrem Driving Adapter ein, wie der Mandant eines Aufrufs bestimmt wird
   ([Mandant eines Aufrufs](komposition.md#den-mandanten-eines-aufrufs-bestimmen)).
6. Aktivieren Sie das erste Berechtigungsmodell (oder richten Sie Ihre eigene Policy ein) und teilen Sie darin
   gegebenenfalls `tenant.suspend-own` zu.
7. Legen Sie die ersten Identitäten an und ordnen Sie Principals zu
   ([Mandanten in Betrieb nehmen](autorisierung-einrichten.md#einen-neuen-mandanten-in-betrieb-nehmen)). Für die
   Governance brauchen Sie mindestens drei Personen ([Rollen](zugriffe-verwalten.md#eine-rolle-anlegen-oder-ändern)).

**Erfolg:** Der Mandant ist `ACTIVE`; das Audit trägt `TENANT_CHANGE`; er hat eine eigene Audit-Kette. Spätestens nach
dem Prüfpunkt-Intervall (höchstens 24 h) meldet die Metrik `blf.audit.checkpoint` einen Prüfpunkt mit seiner
`tenant_id`. Bleibt er aus oder steigt `blf.audit.checkpoint.age` über das Intervall, fehlt der Schlüssel oder er ist
nicht erreichbar ([Prüfpunkte überwachen](betrieb-audit.md#die-prüfpunkte-überwachen)).

**Wenn es scheitert:** `TENANT_ALREADY_EXISTS` (die Kennung gibt es oder gab es je, auch gelöscht),
`TENANT_ID_INVALID`, `ACCESS_DENIED` (auch wenn der Aussteller nicht für die Kennung gilt); der Mandant bleibt
unverändert. Ohne Schlüssel scheitern Zuordnungen von Principals mit
`PRINCIPAL_KEY_UNAVAILABLE` und Mutationen pseudonymisierter Attribute mit `PSEUDONYMIZATION_UNAVAILABLE`.

**Folge:** Das Framework vergibt beim Anlegen keine Berechtigung an einen Principal des Mandanten.

## Einen Mandanten sperren

**Wann:** wenn sein Betrieb ruhen soll, etwa bei Sicherheitsvorfall oder Vertragspause.

> **Vor dem Sperren:** Aufträge und zeitgesteuerte Übergänge des Mandanten ruhen, **auch Entzüge**: Konten
> Ausgetretener bleiben während der Sperre in den Zielen aktiv. Das gilt auch beim Sperren des eigenen Mandanten und
> während einer Löschvormerkung. Entziehen Sie dringende Zugriffe **vorher im Framework** und warten Sie, bis die
> [Aufträge](ziele-und-quellen.md#provisionierungsaufträge-überwachen-und-entscheiden) erledigt sind.
>
> **Laufende Provisionierungsaufträge** bleiben unverändert. Ab dem Festschreiben der Sperre gibt der Worker
> keinen weiteren Aufruf am Ziel frei. Ein bereits freigegebener Aufruf kann noch gesendet werden und wirken. So
> kann etwa die erste von zwei Rollen schon entzogen sein, während die zweite bis zum Aufheben bestehen bleibt.
> [Wie der Auftrag weiterläuft](auftraege-und-warteschlangen.md#provisionierung).
>
> **Rezertifizierungskampagnen, deren Frist in der Sperre abläuft,** entziehen danach dauerhaft nicht automatisch;
> jemand muss [von Hand entscheiden](zugriffe-verwalten.md#wenn-der-automatische-entzug-entfällt).
>
> **Wer während der Sperre direkt im Ziel etwas entfernt, muss mit der Rückkehr rechnen:** Verlangt der Sollzustand im
> Framework es weiterhin, setzt die [Drift-Prüfung](ziele-und-quellen.md#abweichungen-im-ziel-drift-behandeln) es in
> der Voreinstellung nach dem Aufheben wieder. Entziehen Sie es nach dem Aufheben sofort auch im Framework.

**Wer:** der Installationsverwalter (`tenant.manage`), ohne Mandantenkontext, für jeden Mandanten, für den der
Aussteller seines Principals gilt.

**Voraussetzungen:** Der Mandant ist `ACTIVE`.

1. Rufen Sie das Sperren auf.

**Erfolg:** Zustand `SUSPENDED`. Jeder Aufruf in den Mandanten wird ab dann vor jedem Zugriff mit `TENANT_SUSPENDED`
abgewiesen und ändert nichts. Die Daten bleiben, die übrigen Mandanten laufen weiter. Das Audit nennt den auslösenden
Principal.

**Wenn es scheitert:** `TENANT_TRANSITION_INVALID` (schon gesperrt oder anderer Zustand).

## Den eigenen Mandanten sperren

**Anlass:** Der eigene Mandant soll sofort ruhen, etwa bei Verdacht auf Missbrauch.

**Wer:** ein Principal des Mandanten mit `tenant.suspend-own`.

**Voraussetzungen:** Der Aussteller Ihres Principals gilt für Ihren Mandanten.

1. Rufen Sie `suspendOwn` **im Kontext Ihres Mandanten** auf. Einen anderen Mandanten können Sie damit nicht sperren.

**Erfolg:** wie oben; das Audit des Mandanten trägt Sie.

**Wenn es scheitert:** Zugriff verweigert (keine Berechtigung); `TENANT_SUSPENDED` bei schon gesperrtem Mandanten.

**Folge:** **Aufheben können Sie nicht.** Der gesperrte Mandant weist alle Aufrufe ab, auch Ihre. Nur der
Installationsverwalter öffnet ihn wieder.

## Eine Sperre aufheben

**Anlass:** Der Grund der Sperre ist entfallen.

**Wer:** der Installationsverwalter (`tenant.manage`).

**Voraussetzungen:** Der Mandant ist `SUSPENDED`; der Aussteller Ihres Principals gilt für ihn.

1. Rufen Sie das Aufheben auf.

**Erfolg:** Zustand `ACTIVE`, die Daten stehen wieder zur Verfügung; die Hintergrundverarbeitung läuft weiter.
Auditiert. Prüfen Sie, was Sie während der Sperre direkt in Zielen geändert haben.

**Wenn es scheitert:** `TENANT_TRANSITION_INVALID`, etwa bei einem aktiven Mandanten.

## Einen Mandanten löschen

**Anlass:** Der Mandant und seine Daten sollen entfernt werden.

**Wer:** der Installationsverwalter. Das Löschen ist ein Vormerken mit Frist, kein sofortiges Entfernen.

**Voraussetzungen:** `tenant.manage`; der Aussteller Ihres Principals gilt für den Mandanten.

1. Legen Sie die Frist fest (`TENANT_DELETION_PERIOD`, ganze Tage, mindestens 1, Voreinstellung 30). Ein kürzerer oder
   ungültiger Wert wird abgewiesen, der bisherige bleibt. Eine spätere Änderung wirkt nur auf spätere Vormerkungen.
2. Beachten Sie, [was während der Sperre nicht wirkt](#einen-mandanten-sperren): Der vorgemerkte Mandant ist gesperrt.
3. Rufen Sie das Löschen auf. Der Mandant ist `DELETION_PENDING`; die Frist beginnt.
4. Nach Ablauf löscht das Framework ihn und seine Daten, zeitgesteuert, idempotent und auditiert (Auslöser „System“);
   ein während eines Ausfalls fälliger Übergang wird nachgeholt. Hat das Löschen begonnen, lässt es sich nicht mehr
   zurücknehmen. Bei Pseudonymisierung lässt das Framework danach die Schlüssel des Mandanten
   [über den Port vernichten](#schlüssel-nach-dem-löschen-vernichten); bis dahin bleibt er `DELETION_PENDING`.

**Wenn es scheitert:** `TENANT_TRANSITION_INVALID`, `TENANT_CONFIGURATION_INVALID` (ungültige Frist), Zugriff
verweigert.

**Erfolg:** Zustand `DELETED`; die Daten sind nicht mehr vorhanden, Aufrufe werden abgewiesen. Er bleibt als gelöschter
Eintrag bestehen, die Kennung wird nie wieder vergeben. Audit-Ereignisse und ihre Absicherung bleiben bis zum Ablauf der
Aufbewahrung; entfernt werden sie nur, wenn der Betreiber das
[Aufbewahrungsverfahren](betrieb-audit.md#das-aufbewahrungsverfahren-ausführen) auch für den gelöschten Mandanten
aufruft.

**Ablage:** Mit dem Beginn des Löschens schreibt das Framework einen Eintrag in das Löschprotokoll der
[Ablage](betrieb-restore.md#ablage-außerhalb-der-datenhaltung-einrichten) und entfernt dort die Vermerke des Mandanten.
Scheitert das, setzt der nächste Lauf fort, und der Mandant ist noch nicht `DELETED`; die Einträge des Löschprotokolls
bleiben. Bei abgeschalteter Ablage entfällt dieser Schritt.

**Warnung:** Löschen Sie nie Zeilen eines Mandanten direkt in der Datenbank. Das umgeht Frist, Audit und
Löschprotokoll und kann die Audit-Kette brechen. Das Löschen einzelner Objekte oder Identitäten ist ein anderer
Vorgang innerhalb des Mandanten.

## Eine Löschvormerkung zurücknehmen

**Wann:** wenn der Mandant bestehen bleiben soll. **Wer:** der Installationsverwalter (`tenant.manage`).

> **War der Mandant vor der Vormerkung gesperrt, hebt das Zurücknehmen auch diese Sperre auf:** Er ist danach
> `ACTIVE`, nicht wieder gesperrt.

**Voraussetzungen:** Der Mandant ist `DELETION_PENDING`; der Aussteller Ihres Principals gilt für ihn.

1. Rufen Sie **vor Ablauf der Frist** das Zurücknehmen auf.
2. Soll die frühere Sperre gelten, [sperren Sie den Mandanten](#einen-mandanten-sperren) sofort erneut.

**Erfolg:** Die Frist bricht ab, der Mandant ist `ACTIVE` bzw. nach Schritt 2 `SUSPENDED`, die Daten sind vollständig.

**Wenn es scheitert:** `TENANT_TRANSITION_INVALID` (nicht vorgemerkt, Frist abgelaufen oder Löschen begonnen, auch ein
nach einem Restore erneut gelöschter Mandant).

## Schlüssel nach dem Löschen vernichten

**Wann:** beim und nach dem Löschen eines Mandanten. **Wer:** der Betreiber. Die Schlüssel enden nicht alle zugleich.

**Voraussetzungen:** Der Mandant ist im Löschen oder `DELETED`.

**Schritte:**

1. Die Schlüssel der Pseudonymisierung und des Tresors lässt das Framework während des Löschens über
   `PseudonymKeyProvider` vernichten. Vernichtet Ihr Adapter nicht selbst, vernichten Sie die Schlüssel und bestätigen
   Sie es ihm. Bis dahin bleibt der Mandant `DELETION_PENDING`; das zeigen die Metrik `iam.tenant.erasure.pending`
   (Sekunden seit Beginn) und ein Logeintrag `WARN`. Die Schlüssel des `LookupKeyProvider` vernichten Sie nach
   `DELETED`.
2. Bewahren Sie die Schlüssel der Audit-Absicherung **bis zum Ablauf der Aufbewahrung** auf
   ([Schlüssel und Zeitpunkte](#nachschlagen-schlüssel-eines-gelöschten-mandanten)).
3. Verwahren Sie den Absicherungsschlüssel getrennt von der Datenhaltung des Audits und nehmen Sie ihn in Ihre
   Sicherung auf; der Schlüssel eines anderen Mandanten ersetzt ihn nicht.
4. Rufen Sie das [Aufbewahrungsverfahren](betrieb-audit.md#das-aufbewahrungsverfahren-ausführen) auch für den
   gelöschten Mandanten regelmäßig auf. Vernichten Sie die Audit-Schlüssel erst nach dem Lauf, der die letzten
   Ereignisse seiner Kette entfernt hat.

**Erfolg:** Die [Prüfung der Kette](betrieb-audit.md#die-audit-kette-prüfen) des gelöschten Mandanten gelingt weiterhin
ohne Befund `MANIPULATION`.

**Wenn es scheitert:** Der Befund `CHECKPOINT_KEY_UNKNOWN` heißt, dass dem Bestand ein Schlüssel eines Prüfpunkts
fehlt; der Lauf des Aufbewahrungsverfahrens meldet bei nicht erreichbarem Schlüssel
`CHECKPOINT_SIGNING_UNAVAILABLE` und entfernt nichts.

**Folgen:** Ist keine Frist der Aufbewahrung benannt (`AUDIT_ARCHIVE_RETENTION`), läuft sie nicht ab, und der Schlüssel
bleibt dauerhaft. Ist er früher vernichtet, bleibt die Kette lesbar, ist aber nicht mehr prüfbar.

## Fehler beheben

Suchen Sie Code oder Verhalten in [Fehlerbilder](#nachschlagen-fehlerbilder) und folgen Sie der Abhilfe.

## Nachschlagen: Schlüssel eines gelöschten Mandanten

| Schlüssel | Was Sie tun |
|---|---|
| Schlüsselsatz der Pseudonymisierung und Schlüssel des Tresors | während des Löschens, vor `DELETED`; verlangt über den Port; die Pseudonyme sind dann nicht mehr zuzuordnen |
| Schlüssel des `LookupKeyProvider` (Principal-Zuordnung, Quellen, Ausnehmungen) | nach dem Löschen vernichten |
| Schlüssel zum Signieren und Prüfen der Audit-Absicherung | **erst nach Ablauf der Aufbewahrung** der Audit-Ereignisse, nie früher |

## Nachschlagen: Fehlerbilder

| Fehlerbild | Ursache | Abhilfe |
|---|---|---|
| `TENANT_CONTEXT_MISSING` | Kein Mandant gesetzt | Quelle des Kontexts im Driving Adapter prüfen (etwa Claim) |
| `TENANT_CONTEXT_AMBIGUOUS` | Zwei Quellen nennen verschiedene Mandanten | Eine Quelle festlegen oder angleichen |
| `TENANT_SUSPENDED` | Gesperrt oder zur Löschung vorgemerkt | Sperre aufheben bzw. Vormerkung vor Fristende zurücknehmen |
| Mandant bleibt nach Fristende `DELETION_PENDING` | Vernichtung der Pseudonymisierungsschlüssel nicht bestätigt, Ablage nicht erreichbar oder Löschlauf gescheitert | Logeintrag lesen, Ursache beheben bzw. Vernichtung bestätigen; der nächste Lauf setzt fort |
| Ein vorhandenes Objekt wird als nicht vorhanden gemeldet | Es gehört einem anderen Mandanten | Mandantenkontext prüfen |
| Verwaltungsaufruf mit Zugriff verweigert abgewiesen | `tenant.manage` fehlt, der Aufruf trägt einen Mandantenkontext (außer `suspendOwn`), oder der Aussteller gilt nicht für den Mandanten | Berechtigung vergeben, Kontext weglassen, [Mandanten des Ausstellers](komposition.md#den-mandanten-eines-aufrufs-bestimmen) ergänzen |
| Der Mandanten-Admin kann den eigenen Mandanten nicht sperren | `tenant.suspend-own` fehlt | Policy des Mandanten ergänzen |
| Jede Verwaltung wird verweigert | Kein Modell der Installation aktiv | Freigegebenes Modell aktivieren |
| Der Mandanten-Admin kann nach dem Sperren nicht aufheben | Der gesperrte Mandant weist alles ab | Installationsverwalter hebt auf |
| `TENANT_TRANSITION_INVALID` | Übergang passt nicht zum Zustand | Zustand prüfen, passenden Übergang rufen |
| `TENANT_UNKNOWN` | Mandant nicht vorhanden | Kennung prüfen |
| `CHECKPOINT_OVERDUE` oder kein Prüfpunkt eines neuen Mandanten | Signaturschlüssel fehlt oder ist nicht erreichbar | [Schlüssel anlegen](betrieb-audit.md#die-signaturschlüssel-anlegen-und-wechseln) |
| `PRINCIPAL_KEY_UNAVAILABLE` | Schlüssel des `LookupKeyProvider` fehlt | Schlüssel des Mandanten anlegen bzw. erreichbar machen |
| Audit-Kette eines gelöschten Mandanten nicht prüfbar | Absicherungsschlüssel zu früh vernichtet | Aus der Sicherung zurückspielen; sonst nicht prüfbar |

## Nachschlagen: Zustände eines Mandanten

| Zustand | Bedeutung | Übergänge |
|---|---|---|
| `ACTIVE` | aktiv | sperren, zur Löschung vormerken |
| `SUSPENDED` | gesperrt | aufheben, zur Löschung vormerken |
| `DELETION_PENDING` | gesperrt und vorgemerkt | Vormerkung vor Fristende zurücknehmen, solange das Löschen nicht begonnen hat; nach Fristende löscht das Framework |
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
