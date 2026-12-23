# Slice slice-617: Wirkung einer Eigenschreibung auf O beim Festschreiben im Beleg festhalten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 1, 2 und 7 ·
[ADR-0135](../../adr/0135-positionsnachweis-je-objektversion.md) · die Beleg-ADR (Nummer 0164, Entwurf auf dem Zweig
`spec-beleg`, noch nicht angenommen; Link und Nummer trägt der Planner nach der Annahme nach)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 a), g), h) und i) · `SPEC-441` Nr. 4 f) · `SPEC-994` Nr. 3 — gelesen, nicht
geändert; ihre neue Fassung kommt mit der Beleg-ADR.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozessschritt hält beim Schreiben je Feld fest, ob die Schreibung auch auf der Ereignisgrundlage O gilt.
Spätere Schritte derselben Instanz lesen diese Angabe und werten den früheren Schritt nicht erneut aus.

**Herkunft:** zwei Reste aus §6 von
[slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md):

- Zelle H9: Wirkte eine Eigenschreibung nach einer Fremdänderung auf N und liest derselbe Ausdruck einen Pfad und die
  geänderte Position, nennt der Beleg die Wirkung auf O nicht. Die Instanz endet mit `PROVENANCE_MISSING`, sobald sie
  die Position liest; auch ein Entzug unterbleibt dann.
- Grenze (b): Ein Feld ohne Pfad, dessen direkte Lesung sich vorher fremd geändert hat, bleibt ungeklärt, wenn ein
  anderes Feld desselben Schritts heute keinen Wert ergibt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Ergänzung bestehender Belege — nach dem Entwurf der Beleg-ADR bleibt ein Beleg ohne Angabe, wie er ist, und die
  Regeln aus [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) gelten für
  ihn weiter.
- Keine Pfadlesungen und keine Kopien von Werten im Beleg — der Entwurf verwirft beides.
- Keine Historie für Relationen — eigene Entscheidung, hier nicht nötig.
- Keine Vorschau beim Bestätigen — sie baut
  [slice-562](slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md); dieser Slice hält allein, dass
  keine bestehende Ausgabe die Angabe nennt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Festhalten:** Jeder Feldbeleg eines neuen `apply` nach der Standwahl trägt die Angabe; sie übersteht Speichern
      und Lesen unverändert, und ein Beleg ohne Angabe bleibt ohne.
- [ ] **Verwenden:** Spätere Schritte bilden O nach der Angabe. Die Fälle H9 und Grenze (b) enden für neue Belege nicht
      mehr mit `PROVENANCE_MISSING`; die Urheber der damaligen Lesungen zählen weiter.
- [ ] **Nachweis:** Ein Entzug nach geändertem Pfad läuft in `make e2e-embedded` zu Ende, mit roter Mutation.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert Start oder Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/ObjectVersionProvenance.kt` | update | optionale Angabe an `ProcessFieldProvenance`; Textstand aus `make port-signaturen-schreiben` |
| `blf/core/blf-process/src/main/` (`ProcessStandwahl.kt`, `ProcessFieldEvidence.kt`, `ProcessHistoricalWrite.kt`, `ProcessPathWrite.kt`) | update | Angabe aus beiden Kandidaten bilden; O danach bilden; `ProcessHistoricalWrite` und `ProcessPathWrite` verlangen heute gleiche Entscheidungen, nach dem Entwurf genügen zusammenlaufende Zweige |
| `blf/core/blf-process/src/test/` | update | Zellen W, V und B |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresObjectVersionProvenance.kt` | update | Angabe im gespeicherten Dokument schreiben und lesen |
| `blf/testing/blf-testing/src/testFixtures/`, `blf/adapters/driven/blf-persistence-postgresql/src/integration/` | update | Double, Vertragsfall und Integrationsfall, Zelle P |
| `referenzanwendung/src/durchstich/` (`ProzessUrheberDurchstichTest.kt`) | update | Zelle D |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Prozessklassen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (nach dem Entwurf in der Fassung `687f0bf5e` auf `spec-beleg`, die Nachschau steht aus; der
Planner gleicht sie nach der Annahme ab. Stufe U ist
`make test`, C `make contract-test`, I `make integration-test`, D `make e2e-embedded`):

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| W1 | O erreicht denselben Schritt und ergibt dasselbe Objekt und denselben typisierten Wert: auf demselben Weg; über einen anderen Zweig, der wieder zusammenläuft | gilt auf O | Angabe wird nicht gespeichert; verschiedene Entscheidungen gelten als „gilt nicht“ | U |
| W2 | Wert verschieden; Objekt verschieden; Literal aus einem Schritt, den allein N erreicht | gilt nicht auf O | allein der Wert wird verglichen | U |
| W3 | Auf dem Weg von O liegt davor ein Befehl, ein Warten, ein Ereignis oder eine Activity, die nicht auf dem gelaufenen Weg liegt, je eine | gilt nicht auf O | Zwischenschritt wird übergangen, je Art eine | U |
| W4 | O wirkt, auch nach dem Rückgriff von N auf O und bei verschiedenem `ruleState` | jedes Feld gilt auf O | Angabe von N wird übernommen | U |
| W5 | Gleicher Wert bei verschiedener Entscheidung, N wirkt: wegen eines zweiten Felds; wegen eines anderen Wegs | das gleiche Feld gilt auf O, das andere nicht | eine Angabe für den ganzen Schritt | U |
| W6 | Zwei Felder, eines ändert auf N nichts, auf O hätte es etwas geändert | kein Eintrag für dieses Feld, O bleibt dort unverändert | Eintrag für jedes Feld | U |
| W7 | Pseudonymisiertes Zielfeld: gleiche und verschiedene berechnete Werte, auch nach einem Schlüsselwechsel | gilt; gilt nicht; verglichen wird vor der Pseudonymisierung | gespeicherte Formen werden verglichen | U |
| V1 | H9: Pfad und fremd geänderte Position im selben Ausdruck, danach Pfadwert geändert, Kante beendet oder Ziel gelöscht | O nach der Angabe, kein `PROVENANCE_MISSING` | späterer Schritt wertet neu aus | U |
| V2 | Grenze (b): zwei Felder, eines gilt, eines nicht; danach ergibt eines keinen Wert | O übernimmt genau das geltende | eine Angabe für alle Felder | U |
| V3 | Dieselbe Position zweimal geschrieben, in beiden Reihenfolgen | jede Schreibung zählt für sich, in Commit-Reihenfolge | allein die letzte zählt | U |
| V4 | Urheber einer Pfadlesung, Schreibung gilt auf O | Urheber zählt auf O | Urhebermenge der Position übergangen | U |
| B1 | Beleg ohne Angabe: gleiche und abweichende direkte Lesung neben einem Pfad | wie H8 und H9 in slice-566 | fehlende Angabe gilt als „gilt auf O“ | U |
| B2 | Beleg ohne Angabe, Feld mit Pfad und `result`: gleiche direkte Lesungen, verschiedenes Regelresultat | `PROVENANCE_MISSING` | Regelresultat wird nicht verglichen | U |
| B3 | Beleg ohne Angabe, zusammenlaufende Zweige, Feld ohne Pfad | gilt auf O | gleiche Entscheidungen werden verlangt | U |
| P1 | Speichern und Lesen: gilt, gilt nicht, ohne Angabe | unverändert | Lesen ergänzt die fehlende Angabe | C, I |
| P3 | Älterer Programmstand liest während eines Versionswechsels einen Beleg mit der Angabe | Lesen gelingt; verträgt es kein unbekanntes Feld, ist das vor dem Bau zu entscheiden (§6) | unbekanntes Feld wird abgewiesen | U |
| P2 | Wiederholung eines Befehls; Rollback und neuer Versuch | kein neuer Beleg; Angabe neu gebildet | Wiederholung schreibt einen Beleg | U |
| K1 | Konstruktiver Nachweis: Die Angabe entsteht allein im Kern, ein Handler ändert sie nicht | `make process-proof-check` grün | Handler setzt die Angabe | `make process-proof-check` |
| S1 | Audit, Ereignis, Trace, Abfragen und die Vorschau nach `SPEC-994` Nr. 3, soweit gebaut | nennen die Angabe nicht | ganzer Beleg wird ausgegeben | U |
| D1 | `END_ASSIGNMENT` nach geändertem Pfad | Zuweisung endet, Instanz läuft zu Ende | Angabe beim Lesen verworfen | D |

Die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein, aus dem angenommenen Wortlaut der Spezifikation.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Beleg-ADR steht auf `main` auf `Accepted`, ihre Fassung der Spezifikation liegt
auf `main`, [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) liegt in
`done/`, und kein Slice in `in-progress/` nennt in §3 eine der Dateien aus `blf-process` oben.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Angabe verlangt eine Schemaänderung oder ein Upgrade des Bestands; der
  Speicherteil geht dann in einen eigenen Slice voraus.
- `in-progress` → `open` (blockiert): Ein Schritt erreicht `apply`, ohne dass beide Kandidaten ausgewertet vorliegen;
  der Architect entscheidet, was die Angabe dann sagt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Annahme ändert den Entwurf, und Matrix oder Dateien passen nicht mehr — **Ausgang:** bei der Closure.
- Ein älterer Programmstand verträgt beim Lesen das neue Feld nicht (P3). Der Entwurf regelt allein die Gegenrichtung;
  das Ergebnis der Prüfung geht vor dem Bau an den Architect — **Ausgang:** bei der Closure.
- Laufende Instanzen mit Belegen ohne Angabe können weiter mit `PROVENANCE_MISSING` enden — **Ausgang:** bei der
  Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-process`,
die Persistenz, das Testkit und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/double-und-adapter-weichen-an-randform-ab` (Zelle P1).

Alle berührten Sub-Areas GF.
