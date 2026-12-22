# ADR-0163: Gleichheit pseudonymisierter Werte in Regeln über die Gleichheitsformen der Lesesicht

**Status:** Proposed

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
sagt den Wiederanlauf persistenter Prozesse zu; endet die Instanz nach einigen Versuchen mit `FAILED`, bleibt der Entzug
aus.

[`SPEC-238`](../../../spec/specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen)
Nr. 1 legt das Ergebnis des Vergleichs fest, nicht den Weg, auf dem die Engine die Formen liest. Die Ports
der Objekte liefern den Objektzustand ohne Gleichheitsformen. Für die Policy hat
[ADR-0123](0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) den Weg festgelegt: `equalityForms` der
Lesesicht, umschlossen von einem Dekorator der Pseudonymisierung, der vernichtete Schlüssel ausfiltert. Diese
Entscheidung ergänzt sie für Regeln und löst sie nicht ab.

## Entscheidung

1. **Leseweg.** Jede Auswertung der Engine (Validierung, berechnetes Attribut, Entscheidung, Prozessschritt, `validate`,
   `evaluate`) liest gespeicherte Gleichheitsformen über `PolicyReadView.versionEqualityForms` mit demselben Dekorator
   aus [`ARC-061`](../../../spec/architecture.md#arc-061). Die Operation ist neu und nennt die
   Version, aus der der Wert stammt. Den Vergleich führt die Engine.
2. **Mandant und Berechtigung.** Die Sicht gilt für den Mandanten der Auswertung. Die Engine ruft an ihr für Regeln
   allein `versionEqualityForms`, und nur zu Werten, die die Regel ohnehin nennt. Die Regel erhält nur das Ergebnis.
3. **Formen je Version.** Jede gespeicherte Objektversion führt die Gleichheitsformen ihrer stabilen Werte, in einer
   eigenen Tabelle je Attribut, geschrieben mit der Version. Setzt eine Mutation den Wert nicht, übernimmt die neue
   Version die noch gespeicherten Formen. Die Engine nimmt für jeden Wert die Formen der Version, aus der sie ihn liest;
   das Ergebnis hängt nicht vom Zeitpunkt des Workers ab. Eine Aufbewahrung über die Historie hinaus entsteht nicht:
   - Löschen des Objekts und des Mandanten entfernt sie mit der Historie, auch beim erneuten Anwenden nach einem
     Restore.
   - Ein vernichteter Schlüssel zählt sofort nicht mehr; `PURGE_KEY_FORMS` entfernt seine Formen am geltenden Stand und
     an jeder Version, nach einem Restore erneut.
   - Auswahl und Eindeutigkeit lesen sie nicht.
4. **Gesetzte Werte.** Für einen Wert, den die laufende Mutation setzt, gelten die von ihr gebildeten Formen.
5. **Nicht entscheidbar.** Verschiedene Arten von Formen, ein Wert ohne Form und zwei Werte ohne gemeinsamen lesbaren
   Schlüssel ergeben `EVALUATION_ERROR`, nie ungleich.
6. **Ausfall.** Ist der Schlüsselbestand nicht lesbar oder die Frist abgelaufen, endet die Auswertung mit
   `PSEUDONYMIZATION_UNAVAILABLE` ohne Wirkung. Die Frist ist `POLICY_MAX_DURATION` ab dem Aufruf von `keys`. Ein
   Prozessschritt wird bei diesem Code, aus Auswertung oder Befehl, ohne Versuch und ohne Höchstzahl mit Backoff
   wiederholt, wie bei `POLICY_UNAVAILABLE`; die Instanz bleibt `RUNNING`. Der Zähler `blf.process.step.deferred` und
   ein Logeintrag je Durchlauf machen das sichtbar. Die Neuberechnung behält ihre Höchstzahl: Ihr Auftrag endet in
   `QUARANTINED`, und das ist sichtbar und wiederaufnehmbar; `FAILED` einer Instanz ist endgültig.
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
| A: Lesesicht mit dem Dekorator (gewählt) | Ein Leseport und ein Filter für vernichtete Schlüssel; die Version kommt als eine Operation hinzu | Der Name des Vertrags nennt die Policy; er wird auch ohne `blf-policy` Pflicht, sobald ein stabiles Attribut registriert ist |
| B: neue Operation für Gleichheitsformen am `ObjectStore` | Der Leseweg liegt bei den übrigen Eingaben der Auswertung | Zweite Leseoperation für dieselben Daten mit eigenem Vertragsfall je Adapter; der Filter für vernichtete Schlüssel entsteht ein zweites Mal |
| C: eigener Port in der Pseudonymisierung | Enger Vertrag nur für diesen Zweck | Neuer Port, neue Umsetzung je Adapter und neue Bindung bei gleichem Inhalt |
| D: Gleichheitsformen mit jedem gelesenen Objekt liefern | Wert und Formen stammen sicher aus demselben Stand | Jeder Leser des Objekts erhält die Formen, auch wo sie nicht hingehören; jede Lesung kostet mehr; vernichtete Schlüssel sind nicht gefiltert |
| E: nichts tun, allein die Form im Objektzustand vergleichen | Kein Aufwand | Nach einem Schlüsselwechsel gelten gleiche Werte als ungleich; das verletzt [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) |

Für den Vergleich früherer Werte:

| Option | Pro | Contra |
|---|---|---|
| F: Formen je gespeicherter Version (gewählt) | Gleicher Lebenszyklus wie die Historie, damit kein neuer Löschort; Ergebnis unabhängig vom Zeitpunkt; kein Abgleich von Wert und Formen | Zweite Tabelle je stabilem Attribut; je Version so viele Zeilen wie lesbare Schlüssel, auch wenn sich der Wert nicht ändert |
| G: Formen am Stand der Prozessinstanz | Nur Formen, die ein Prozess braucht | Die Instanz hält heute keine Werte; Löschen, Vernichtung und Restore müssten sie zusätzlich erreichen; bei Anlage der Instanz steht nicht fest, welche Pfade sie noch liest |
| H: Formen nur bei der Version, die den Wert setzt | Weniger Zeilen | Nach dem Entfernen der Formen eines vernichteten Schlüssels fände die Suche einen älteren, fremden Wert; dagegen hilft nur ein weiterer Vermerk je Version |
| I: Vergleich schon beim Ereignis ausrechnen | Keine Formen früherer Werte | Regel, Vergleichspartner und frühere Ergebnisse des Prozesses stehen noch nicht fest |
| J: frühere Werte allein mit eigener Form vergleichen | Kein Aufwand | Nach einem Schlüsselwechsel nicht entscheidbar und vom Zeitpunkt abhängig; verletzt [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) |

Für den Ausfall im Prozessschritt:

| Option | Pro | Contra |
|---|---|---|
| K: ohne Versuch wiederholen (gewählt) | Der Entzug wird nach der Rückkehr nachgeholt; gleich wie bei der Prüfung auf Vorteile | Eine Instanz kann lange in `RUNNING` stehen; der Betrieb muss den Zähler beachten |
| L: als Versuch zählen, danach `FAILED` | Der Prozess endet sicher | Der Entzug bleibt dauerhaft aus |
| M: Quarantäne für Prozessinstanzen | Wiederaufnahme durch eine Person | Neuer Zustand und neue Operation für einen Fall, der sich nach der Rückkehr selbst löst |

## Konsequenzen

- Positiv: Regeln und Policy beurteilen denselben Datenstand gleich, auch zwischen der Vernichtung eines Schlüssels und
  dem Löschen seiner Formen.
- Positiv: Ein Ausfall der Schlüsselverwaltung führt nie zu einem falschen „ungleich“.
- Negativ: Eine Regel mit einem solchen Vergleich hängt an der Erreichbarkeit der Schlüsselverwaltung, auch beim Anlegen
  einer Relation und in einem Prozessschritt.
- Positiv: Der Vergleich mit einem früheren Wert ist entscheidbar, solange beide Werte einen gemeinsamen lesbaren
  Schlüssel haben, und das Ergebnis ist vor und nach einer Zwischenänderung dasselbe.
- Negativ: Mehr Speicher je Version; mehr gleiche Kennzeichen in einem Datenbankabzug, aber keine, die nicht auch der
  geltende Stand der jeweiligen Version trug.
- Negativ: Ein Bestand mit stabilen Attributen braucht beim Einrichten der neuen Tabelle einen Zeitpunkt ohne laufende
  Prozessinstanz und ohne offenes `ObjectChanged.v2`; frühere Versionen erhalten nur ihre eigene Form.
- Folgepflicht: Schema und Objektspeicher mit Formen je Version; neue Operation der Lesesicht samt
  Signaturstand; Komposition der Engine mit der Quelle im Dekorator; Wiederholung im Prozesskern; Regel und Beispiel in
  der Architekturprüfung; Fälle der Tabelle unten.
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
| Engine-Tests, Sicht | Eine aufzeichnende Quelle sieht allein `versionEqualityForms`, den Mandanten der Auswertung und deren Transaktion, höchstens eine Sicht je Ausführung | `find` an der Sicht rufen; eigene Transaktion öffnen | `make test` |
| Engine-Tests, frühere Version | O unter S1 und S2, M nur unter S1: Der Schritt ergibt für die Ereignisversion „gleich“, vor und nach einer Zwischenänderung von O; ist S1 vernichtet, beide Male `EVALUATION_ERROR` | Formen der geltenden statt der gelesenen Version nehmen; nur die Form im Zustand nehmen | `make test` |
| Prozesskern-Tests, Ausfall | `keys` fällt über mehr als die Höchstzahl der Versuche aus, danach Rückkehr: Instanz bleibt `RUNNING`, Zähler steigt, `END_ASSIGNMENT` und `DELETE_RELATION` wirken genau einmal | Durchlauf als Versuch zählen; Zähler nicht erhöhen | `make test` |
| Vertragsfälle des Speichers | `PERS-CT-21`: Nach `removeForms` bis 0 bleibt keine Form des Schlüssels, auch neben einem gleichzeitigen `update` | Formen der Versionen vor denen des geltenden Stands entfernen | `make contract-test`, `make integration-test-blf-persistence-postgresql` |
| Engine-Tests, Ausfall | Fehler und Fristablauf von `keys` ergeben `PSEUDONYMIZATION_UNAVAILABLE` ohne Wirkung, nur wenn die Auswertung den Vergleich erreicht | Fehler als leere Liste behandeln | `make test` |
| Port-Contract-Fixtures | `PDS-CT-07`: Formen je Version, übernommen, entfernt, im fremden Mandanten `null`, nach dem Löschen keine | Übernahme bei nicht genanntem Attribut weglassen; Mandantenbedingung entfernen; aus eigener Verbindung lesen; Formen der Versionen beim Löschen stehen lassen | `make contract-test` |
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

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
