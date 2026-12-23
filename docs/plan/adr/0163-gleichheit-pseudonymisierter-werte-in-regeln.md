# ADR-0163: Gleichheit pseudonymisierter Werte in Regeln über die Gleichheitsformen der Lesesicht

**Status:** Accepted

**Datum:** 2026-12-22

**Autor:** Claude (Architect)

**Bezug:** [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-03`](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[ADR-0027](0027-pseudonymisierung-im-framework.md), [ADR-0044](0044-vertrag-des-policy-ports.md),
[ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
[ADR-0123](0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md).

**Schärft:**
[`ARC-061`](../../../spec/architecture.md#arc-061),
[`SPEC-238`](../../../spec/specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen),
[`SPEC-235`](../../../spec/specification.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge),
[`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz),
[`SPEC-393`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports),
[`SPEC-457`](../../../spec/specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung),
[`SPEC-461`](../../../spec/specification.md#spec-461--regeln-und-wirkungen),
[`SPEC-120`](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-242`](../../../spec/specification.md#spec-242--pseudonymisierungs-e2e-szenarien-und-gates),
[`SPEC-240`](../../../spec/specification.md#spec-240--löschen-vernichten-und-restore),
[`SPEC-241`](../../../spec/specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung),
[`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei),
[`SPEC-441`](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler),
[`SPEC-128`](../../../spec/specification.md#spec-128--logfelder),
[`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt),
[`SPEC-124`](../../../spec/specification.md#spec-124--prozessinstanz),
[`SPEC-401`](../../../spec/specification.md#spec-401--befehle-eines-prozesses),
[`SPEC-454`](../../../spec/specification.md#spec-454--prozess-port),
[`SPEC-684`](../../../spec/specification.md#5-metriken-und-tracing-felder).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
lässt in Regeln die Gleichheit zweier Werte desselben pseudonymisierten Attributs zu und sagt in c) zu, dass sie über
einen Schlüsselwechsel entscheidbar bleibt, solange der frühere Schlüssel lesbar ist. Nach einem Wechsel tragen zwei
gleiche stabile Werte im Objektzustand verschiedene Formen. Die Entscheidung über gleich oder ungleich braucht deshalb
die Gleichheitsformen unter allen lesbaren Schlüsseln, und eine Form unter einem vernichteten Schlüssel darf ab der
Vernichtung nicht mehr zählen. Die Zusage kennt keine Ausnahme für frühere Werte: Ein Prozessschritt wertet auch den
Wert der Ereignisversion aus, wenn das Objekt inzwischen einen anderen trägt. Gelten Formen nur für den geltenden Stand,
hängt das Ergebnis davon ab, wann der Worker den Schritt ausführt.

Ein Ausfall der Schlüsselverwaltung trifft auch Schritte, die etwas entziehen (`END_ASSIGNMENT`, `DELETE_RELATION`).
[`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
sagt den Wiederanlauf persistenter Prozesse zu, legt aber nicht fest, wie oft ein Schritt bei einem Ausfall wiederholt
wird. Endet die Instanz nach einigen Versuchen mit `FAILED`, bleibt der Entzug aus. Für die nicht erreichbare Policy
gilt bereits eine Wiederholung ohne Höchstzahl.

[`SPEC-238`](../../../spec/specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen)
Nr. 1 legt das Ergebnis des Vergleichs fest, nicht den Weg, auf dem die Engine die Formen liest. Die Ports
der Objekte liefern den Objektzustand ohne Gleichheitsformen. Für die Policy hat
[ADR-0123](0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) den Weg festgelegt: `equalityForms` der
Lesesicht, umschlossen von einem Dekorator der Pseudonymisierung, der vernichtete Schlüssel ausfiltert. Diese
Entscheidung ergänzt sie für Regeln und löst sie nicht ab.

## Entscheidung

1. **Leseweg.** Jede Auswertung der Engine (Validierung, berechnetes Attribut, Entscheidung, Prozessschritt, `validate`,
   `evaluate`) liest gespeicherte Gleichheitsformen über `PolicyReadView.valueEqualityForms` mit demselben Dekorator
   aus [`ARC-061`](../../../spec/architecture.md#arc-061). Die Operation ist neu und nimmt
   die gelesene Form des Werts. Den Vergleich führt die Engine.
2. **Mandant und Berechtigung.** Die Sicht gilt für den Mandanten der Auswertung. Die Engine ruft an ihr für Regeln
   allein `valueEqualityForms`, und nur zu Werten, die die Regel ohnehin nennt. Die Regel erhält nur das Ergebnis.
3. **Formen je Wert.** Jede gespeicherte Version führt in ihrem Zustand die eigene Form ihres Werts. Unter dieser Form
   liegen je Objekt und Attribut die Gleichheitsformen, in einer zweiten Tabelle. Eine Mutation, die den Wert setzt,
   ergänzt sie; eine andere schreibt nichts. Der Vergleich ist damit auch für frühere Werte entscheidbar, und eine
   spätere Änderung des Objekts nimmt ihm nichts.
   - Löschen des Objekts und des Mandanten entfernt sie, auch beim erneuten Anwenden nach einem Restore. Einzelne
     Versionen löscht das Framework nie; bis zum Löschen des Objekts braucht also mindestens eine Version jede Form.
   - Ein vernichteter Schlüssel zählt sofort nicht mehr; `PURGE_KEY_FORMS` entfernt seine Formen aus beiden Tabellen,
     nach einem Restore erneut. Formen unter anderen Schlüsseln bleiben auffindbar, auch wenn die eigene Form des Werts
     unter dem vernichteten liegt.
   - Die Tabelle des geltenden Stands bleibt daneben bestehen. Auf ihr beruhen Auswahl und eindeutiger Index, an denen
     frühere Werte nicht teilnehmen dürfen.
4. **Gesetzte Werte.** Für einen Wert, den die laufende Mutation setzt, gelten die von ihr gebildeten Formen.
5. **Nicht entscheidbar.** Verschiedene Arten von Formen, ein Wert ohne Form und zwei Werte ohne gemeinsamen lesbaren
   Schlüssel ergeben `EVALUATION_ERROR`, nie ungleich.
6. **Ausfall.** Ist der Schlüsselbestand nicht lesbar oder die Frist abgelaufen, endet die Auswertung mit
   `PSEUDONYMIZATION_UNAVAILABLE` ohne Wirkung. Die Frist ist `POLICY_MAX_DURATION` ab dem Aufruf von `keys`. Ein
   Prozessschritt wird bei diesem Code, aus Auswertung oder Befehl, ohne Versuch und ohne Höchstzahl wiederholt; die
   Instanz bleibt `RUNNING`. Diese Regel folgt nicht aus
   [`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), sie ist eine technische
   Festlegung und gleicht der für `POLICY_UNAVAILABLE`.
   - Sie gilt für jede Ursache des Codes, auch für eine beschädigte gespeicherte Form. Warten behebt diese nicht, aber
     auch hier behebt sie allein der Betrieb, und danach soll der Entzug nachgeholt werden; `FAILED` wäre endgültig.
   - Die Instanz zählt die aufeinanderfolgenden Durchläufe in `stepDeferrals`. Daraus wächst die Wartezeit von 2 s bis
     300 s, auch bei nicht erreichbarer Policy.
   - Der Zähler `blf.process.step.deferred` und ein Logeintrag je Durchlauf machen das Warten sichtbar.
   - Die Neuberechnung behält ihre Höchstzahl: Ihr Auftrag endet in `QUARANTINED`, sichtbar und wiederaufnehmbar.
7. **Bindung ohne `blf-policy`.** Führt ein registrierter Typ ein stabil pseudonymisiertes Attribut, ist
   `PolicyDataSource` Pflicht, und die Komposition übergibt sie im Dekorator an die Engine. Ohne sie endet der Start mit
   `PORT_NOT_CONFIGURED`.
8. **Durchsetzung.** Der Aufruf von `keys` außerhalb von `blf-security` und Testkit ist ein Befund der
   Architekturprüfung, mit Punkt, mit implizitem Empfänger, als Verweis und über einen Zeilenumbruch hinweg. Eine
   Funktion von `blf-security`, die den Bestand unter anderem Namen herausgibt, sieht die Prüfung nicht; das hält das
   Review.

Die Einzelheiten stehen in
[`SPEC-238`](../../../spec/specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen)
Nr. 1 a) bis f) und
[`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz)
Nr. 7.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A: Lesesicht mit dem Dekorator (gewählt) | Ein Leseport und ein Filter für vernichtete Schlüssel; eine Operation für die Formen eines genannten Werts kommt hinzu | Der Name des Vertrags nennt die Policy; er wird auch ohne `blf-policy` Pflicht, sobald ein stabiles Attribut registriert ist |
| B: neue Operation für Gleichheitsformen am `ObjectStore` | Der Leseweg liegt bei den übrigen Eingaben der Auswertung | Zweite Leseoperation für dieselben Daten mit eigenem Vertragsfall je Adapter; der Filter für vernichtete Schlüssel entsteht ein zweites Mal |
| C: eigener Port in der Pseudonymisierung | Enger Vertrag nur für diesen Zweck | Neuer Port, neue Umsetzung je Adapter und neue Bindung bei gleichem Inhalt |
| D: Gleichheitsformen mit jedem gelesenen Objekt liefern | Wert und Formen stammen sicher aus demselben Stand | Jeder Leser des Objekts erhält die Formen, auch wo sie nicht hingehören; jede Lesung kostet mehr; vernichtete Schlüssel sind nicht gefiltert |
| E: nichts tun, allein die Form im Objektzustand vergleichen | Kein Aufwand | Nach einem Schlüsselwechsel gelten gleiche Werte als ungleich; das verletzt [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) |

Für den Vergleich früherer Werte:

| Option | Pro | Contra |
|---|---|---|
| F: Formen je gespeicherter Version | Löschen mit der Historie; jede Version trägt ihre Formen selbst | Jede Änderung irgendeines Attributs schreibt je stabilem Attribut und Schlüssel eine Zeile; das Übernehmen in die neue Version muss gegen das gleichzeitige Entfernen eines vernichteten Schlüssels gesichert werden |
| G: Formen am Stand der Prozessinstanz | Nur Formen, die ein Prozess braucht | Die Instanz hält heute keine Werte; Löschen, Vernichtung und Restore müssten sie zusätzlich erreichen; bei Anlage der Instanz steht nicht fest, welche Pfade sie noch liest |
| H: Formen je Wert, abgelegt unter seiner eigenen Form (gewählt) | Schreibt nur, wenn ein Wert gesetzt wird; nichts wird übernommen, also kein Wettlauf mit dem Entfernen; jede Version findet ihre Formen über ihren Zustand, ohne weiteren Vermerk | Zweite Tabelle je stabilem Attribut; der geltende Wert steht in beiden Tabellen |
| H2: wie H, aber eine Tabelle für geltende und frühere Werte | Keine doppelten Zeilen | Der eindeutige Index dürfte nur geltende Werte erfassen; das verlangt einen Teilindex, den das Schemaformat nicht ausdrückt, oder eine Spalte, deren Eindeutigkeit von der Behandlung leerer Werte in der Datenbank abhängt |
| I: Vergleich schon beim Ereignis ausrechnen | Keine Formen früherer Werte | Regel, Vergleichspartner und frühere Ergebnisse des Prozesses stehen noch nicht fest |
| J: frühere Werte allein mit eigener Form vergleichen | Kein Aufwand | Nach einem Schlüsselwechsel nicht entscheidbar und vom Zeitpunkt abhängig; verletzt [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) |

Für den Ausfall im Prozessschritt:

| Option | Pro | Contra |
|---|---|---|
| K: ohne Versuch wiederholen, bei jeder Ursache (gewählt) | Der Entzug wird nachgeholt, sobald die Ursache behoben ist; gleich wie bei nicht erreichbarer Policy | Eine Instanz kann lange in `RUNNING` stehen, bei einer beschädigten Form bis zur Berichtigung oder zum Abbruch; der Betrieb muss den Zähler beachten |
| K2: wie K, aber eine beschädigte Form zählt als Versuch | Die Instanz endet, wo Warten nichts hilft | Der Entzug bleibt auch nach der Berichtigung aus; der Code müsste seine Ursache an jeder Grenze mitführen |
| L: als Versuch zählen, danach `FAILED` | Der Prozess endet sicher | Der Entzug bleibt dauerhaft aus |
| M: Quarantäne für Prozessinstanzen | Wiederaufnahme durch eine Person | Neuer Zustand und neue Operation für einen Fall, der sich nach der Rückkehr selbst löst |

## Konsequenzen

- Positiv: Regeln und Policy beurteilen denselben Datenstand gleich, auch zwischen der Vernichtung eines Schlüssels und
  dem Löschen seiner Formen.
- Positiv: Ein Ausfall der Schlüsselverwaltung führt nie zu einem falschen „ungleich“.
- Negativ: Eine Regel mit einem solchen Vergleich hängt an der Erreichbarkeit der Schlüsselverwaltung, auch beim Anlegen
  einer Relation und in einem Prozessschritt.
- Positiv: Der Vergleich mit einem früheren Wert ist entscheidbar, solange beide Werte einen gemeinsamen lesbaren
  Schlüssel haben. Eine Zwischenänderung kehrt ein Ergebnis nie um; sie kann einen unentscheidbaren Vergleich nur
  entscheidbar machen, wenn sie denselben Wert erneut setzt.
- Negativ: Je gesetztem Wert und lesbarem Schlüssel eine weitere Zeile. In einem Datenbankabzug ist länger erkennbar,
  dass ein früherer Wert unter altem und neuem Schlüssel derselbe ist, bis der alte Schlüssel vernichtet ist.
- Negativ: Ein Bestand mit stabilen Attributen braucht beim Einrichten der neuen Tabelle einen Zeitpunkt ohne laufende
  Prozessinstanz und ohne offenes `ObjectChanged.v2`; frühere Versionen erhalten nur ihre eigene Form.
- Folgepflicht: Schema und Objektspeicher mit Formen je Wert; Feld `stepDeferrals` der Prozessinstanz; neue Operation
  der Lesesicht samt Signaturstand; Komposition der Engine mit der Quelle im Dekorator; Wiederholung im Prozesskern;
  Regel und Beispiel in der Architekturprüfung; Fälle der Tabelle unten.
- Folgepflicht: Eine zweite Änderung am Absatz zu `ARCH-NEG-11` und `-20` ist parallel in Arbeit. Wer als Zweiter auf
  den Hauptzweig geht, gleicht Absatz und Beispielzeile ab.

## Fitness Function

Jede Zeile hat eine Mutation, die sie rot macht.

| Tooling | Regel | Rote Mutation | Make-Target |
|---|---|---|---|
| a-check mit Beispiel | Aufruf von oder Verweis auf `keys` außerhalb von `blf-security` und Testkit ist ein Befund ([`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) | Regel auf `.keys(` verengen: Die Fundstellen mit implizitem Empfänger und Verweis bleiben ohne Befund | `make architecture-check`, `make architecture-fixtures` |
| Test an der gebauten Komposition, ohne und mit `blf-policy` | Schlüssel vernichtet, Formen noch gespeichert: `eq` ist `EVALUATION_ERROR` | Quelle ohne Dekorator an die Engine übergeben | `make test` |
| Test des Starts | Stabiles Attribut ohne `PolicyDataSource` und ohne `blf-policy`: `PORT_NOT_CONFIGURED`; ohne solches Attribut startet die Komposition | Pflicht nur an `blf-policy` binden | `make test` |
| Engine-Tests, Werte | Gleicher Wert unter zwei Schlüsseln ist gleich; gesetzter Wert zählt mit den Formen der Mutation; `D1` neben `T1` und Wert ohne Form sind `EVALUATION_ERROR` | Nur die Form im Objektzustand vergleichen; gespeicherte Formen für den gesetzten Wert nehmen; „ungleich“ statt Fehler | `make test` |
| Engine-Tests, Sicht | Eine aufzeichnende Quelle sieht allein `valueEqualityForms`, den Mandanten der Auswertung und deren Transaktion, höchstens eine Sicht je Ausführung | `find` an der Sicht rufen; eigene Transaktion öffnen | `make test` |
| Engine-Tests, frühere Version | O unter S1 und S2, M nur unter S1: Der Schritt ergibt für die Ereignisversion „gleich“, vor und nach einer Zwischenänderung von O; ist S1 vernichtet, beide Male `EVALUATION_ERROR` | Formen des geltenden statt des gelesenen Werts nehmen; nur die Form im Zustand nehmen | `make test` |
| Prozesskern-Tests, Ausfall | `keys` fällt über mehr als die Höchstzahl der Versuche aus, ebenso eine beschädigte Form, danach behoben: Instanz bleibt `RUNNING`, Zähler steigt, Wartezeit wächst bis 300 s und beginnt beim nächsten Schritt neu, `END_ASSIGNMENT` und `DELETE_RELATION` wirken genau einmal | Durchlauf als Versuch zählen; Zähler nicht erhöhen; `stepDeferrals` nicht erhöhen oder nicht zurücksetzen | `make test` |
| Port-Contract-Fixtures | `PDS-CT-07`: Formen je Wert für frühere und geltende Versionen, erneut gesetzter und zurückgekehrter Wert, fremder Mandant `null`, nach dem Entfernen keine Form des Schlüssels, nach dem Löschen keine Zeile | Beim Setzen die früheren Zeilen entfernen; Formen eines anderen Werts liefern; Mandantenbedingung entfernen; aus eigener Verbindung lesen; `removeForms` nur am geltenden Stand; Zeilen beim Löschen stehen lassen | `make contract-test`, `make integration-test-blf-persistence-postgresql` |
| Engine-Tests, Ausfall | Fehler und Fristablauf von `keys` ergeben `PSEUDONYMIZATION_UNAVAILABLE` ohne Wirkung, nur wenn die Auswertung den Vergleich erreicht | Fehler als leere Liste behandeln | `make test` |
| E2E | `PSEUDO-E2E-011`, `PSEUDO-E2E-014` und `PSEUDO-E2E-023` ([`SPEC-242`](../../../spec/specification.md#spec-242--pseudonymisierungs-e2e-szenarien-und-gates)) | wie oben | E2E-Target nach [`SPEC-242`](../../../spec/specification.md#spec-242--pseudonymisierungs-e2e-szenarien-und-gates) |

Grenze: Die Architekturprüfung kennt den Typ des Empfängers nicht und meldet auch gleichnamige Funktionen. Ob die
Komposition den Dekorator benutzt, belegt allein der Test an der gebauten Komposition.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Persistenzadapter `PDS-CT-06` oder `PDS-CT-07` nicht bestehen kann (Messgröße: roter Fall in
  `make contract-test`);
- ein Change Request zu
  [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
  die Gleichheit in Regeln oder die Aufbewahrung früherer Versionen ändert;
- Regeln in einem E2E-Lauf ohne eingespielten Ausfall mit `PSEUDONYMIZATION_UNAVAILABLE` enden (Messgröße: roter Fall im
  Bericht von `make e2e-report`).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-22 | Proposed | — |
| 2026-12-23 | Accepted durch den Menschen nach gemeinsamer Prüfung von ADR und Spezifikation mit zwei Nachschauen | [Review](../../reviews/2026-12-22-adr-0163-gleichheitsformen-in-regeln-review.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
