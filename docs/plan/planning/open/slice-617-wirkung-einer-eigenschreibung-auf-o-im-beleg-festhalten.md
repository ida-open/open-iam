# Slice slice-617: Ergebnis eigener Schreibungen auf O an der Instanz festhalten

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
[ADR-0135](../../adr/0135-positionsnachweis-je-objektversion.md) ·
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)

**Berührte Spec-Stellen:** `SPEC-124` (`originalState`) · `SPEC-401` Nr. 4 a), c), g), h) und j) · `SPEC-402` Nr. 7 ·
`SPEC-457` Nr. 5 a) · `SPEC-057` (`SEC-53` (n) bis (p)) — gelesen, nicht geändert.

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

**Ziel:** Die Instanz hält je eigener Schreibung in `originalState` fest, woraus sich der Wert auf der
Ereignisgrundlage O ergab und wessen Angaben O dafür las. Spätere Schritte bilden O daraus. O und N lesen Relationen,
Zielobjekte und Urheber in einem Schritt nur einmal. So legt es
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) fest.

**Herkunft:**

- Zwei Reste aus §6 von [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md):
  Zelle H9 (Pfad und fremd geänderte Position im selben Ausdruck) und Grenze (b) (ein Feld ohne Pfad neben einem Feld,
  das heute keinen Wert ergibt). Beide enden heute mit `PROVENANCE_MISSING`; auch ein Entzug unterbleibt dann.
- Die Ausnahmen aus §1 desselben Slice: `SPEC-401` Nr. 4 a) (1) bis (5) mit den Fällen dazu in Nr. 4 h), `SEC-53` (n)
  bis (p) und der gemeinsame Lesestand nach `SPEC-457` Nr. 5 a).

**Umfang:** Dieser Plan trägt den ganzen Gegenstand, damit keiner der Punkte ohne Träger ist. Für einen Slice ist er zu
groß. Vor `next` teilt der Planner ihn nach den vier Bauschritten der ADR: gemeinsamer Lesestand; Feld, Spalte und
Upgrade; Einträge, offene Position und Entzug im Zweifel; berechnete Attribute und Warten.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Einträge für Instanzen, die ohne `originalState` begannen — für sie gilt `SPEC-401` Nr. 4 a) (6) bis zu ihrem
  Ende; gebaut und belegt ist das mit
  [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md).
- Kein Attributwert an der Instanz und keine Änderung am Feldbeleg der Versionshistorie — die ADR verwirft beides.
- Keine Historie für Relationen — eigene Entscheidung, hier nicht nötig.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Festhalten und Lesestand:** Jeder Commit eines `APPLY_COMMAND` mit `UPDATE_OBJECT` schreibt die Einträge nach
      `SPEC-401` Nr. 4 a) (1) bis (3), auch bei `NO_EFFECT`; Speichern, Lesen und Upgrade halten Einträge, leere Liste
      und fehlende Liste auseinander. O und N verwenden denselben Lesestand (`SPEC-457` Nr. 5 a)).
- [ ] **Verwenden:** Spätere Schritte bilden O nach `SPEC-401` Nr. 4 a) (1) bis (5), mit berechneten Attributen,
      Warten, offener Position und Entzug im Zweifel. Die sieben Fälle zu a) in Nr. 4 h) sind belegt; H9 und Grenze
      (b) enden für neue Instanzen nicht mehr mit `PROVENANCE_MISSING`.
- [ ] **Nachweis:** Jede Zeile der Fitness Function der ADR ist auf jeder dort genannten Stufe belegt, dazu `SEC-53`
      (n) bis (p) in `make e2e-embedded`, je mit Gegenprobe und roter Mutation.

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
| `blf/ports/blf-api/src/main/` | update | optionales Feld `originalState` an der Prozessinstanz; Textstand aus `make port-signaturen-schreiben` |
| `blf/core/blf-process/src/main/` (`ProcessStandwahl.kt`, `ProcessFieldEvidence.kt`, `ProcessHistoricalWrite.kt`, `ProcessPathWrite.kt`, `ProcessInstances.kt`) | update | Einträge bilden und O daraus lesen; offene Position, Entzug im Zweifel, Warten |
| `blf/core/blf-engine/src/main/` | update | gemeinsamer Lesestand beider Kandidaten; Auswertung auf den Eingaben eines Eintrags |
| `blf/core/blf-process/src/test/` | update | Zellen der Stufe U; fünf Teststellen zitieren den früheren Wortlaut von `SPEC-401` Nr. 4 a) und werden nachgezogen |
| `blf/adapters/driven/blf-persistence-postgresql/`, `tools/repo/` | update | Spalte `original_state`, Upgrade, Integrationsfälle |
| `blf/testing/blf-testing/src/testFixtures/` | update | Double und Vertragsfall |
| `referenzanwendung/src/durchstich/` | update | Zellen der Stufe D |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Prozessklassen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, C `make contract-test`, I `make integration-test`, D
`make e2e-embedded`). Stelle ist, wo nichts anderes steht, `SPEC-401` Nr. 4 a); U in den Fällen ist die betroffene
Person, X eine unbeteiligte:

| Zelle | Stelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|---|
| L1 | `SPEC-457` Nr. 5 a) | Kante, Zielobjekt oder Urhebermenge wird zwischen den Auswertungen von O und N geändert, je eine | beide verwenden denselben Stand | die zweite Auswertung liest neu | U, I |
| E1 | (1) | N ändert nichts (`NO_EFFECT`), weil derselbe Wert schon steht | Eintrag entsteht; O trägt den neuen Wert | `NO_EFFECT` schreibt keinen Eintrag | U |
| E2 | (1) | O erreicht den Schritt nicht oder nennt ein anderes Objekt | O unverändert, die Urheber seines Wegs zählen | Wert von N wird übernommen | U |
| E3 | (1) | Wegwechsel; gescheiterter Schritt; Rollback und neuer Versuch; Wiederholung des Befehls | kein Eintrag; nach dem Rollback entsteht er neu | Eintrag in jedem Fall | U |
| E4 | (2) | gleicher Wert auf gleichem und auf anderem Weg | Eintrag nennt die Version; O vergibt nichts aus dem alten Wert | der gleiche Weg wird verlangt | U, D |
| E5 | (2) | Kopie, Literal, `max` und Pfadwert, auf O und N verschieden; danach geänderter Pfad (H9, Grenze (b)) | O trägt den eigenen Wert, die Zuweisung endet | O trägt den alten Wert, den von N oder den heutigen Pfadwert | U, D |
| E6 | (2) | pseudonymisiertes Attribut mit abweichendem Wert | weder Wert noch Form im Eintrag | eines davon steht darin | U |
| E7 | (2) | zweiter Schritt kopiert die Position | Kopie trägt Wert und Urheber von O | Kopie trägt den Wert von N | U |
| E8 | (3) | allein O liest die Angabe von U; später liest O die Position oder ein daraus berechnetes Attribut, ein- und zweistufig | U erhält keine Rolle | Eintrag ohne Urheber; nur die Urheber des berechneten Attributs zählen | U, D |
| R1 | (4) | Position auf O wie beim Ereignis; geändert ohne fremde Änderung; geändert mit fremder Änderung; nicht feststellbar | Ereignisversion; gesperrte Version; offen; Ereignisversion | je Ausgang ein anderer | U, D |
| R2 | (4) | Neuberechnung aus eigener Schreibung oder Aktivierung offen; in Quarantäne; letzter Durchlauf `POLICY_LIMIT_EXCEEDED` | wartet ohne Versuch; wartet nicht, ihre `causes` zählen | Wahl vor der Neuberechnung; Warten in jedem Fall; `causes` fehlen | U, D |
| F1 | (5) | jeder Beleg einer fremden Änderung und jeder Grund für „nicht feststellbar“, je einer | wie im Wortlaut | je Beleg: er wird nicht gelesen | U, I |
| F2 | (5) | `adoptedCauses`: übernommene fremde Angabe, mit Wirkung und bei `NO_EFFECT` | U zählt als hinzugekommen, die Rolle endet | Feld fehlt bei `NO_EFFECT` | U, D |
| F3 | (5) | Eingabe gelöscht, getilgt, pseudonymisiert; Auswertung scheitert; Activity mit fremd geänderter Eingabe | Position ist offen | O behält den alten Wert | U, D |
| F4 | (5) | Auswertung auf O scheitert mit `PSEUDONYMIZATION_UNAVAILABLE` | keine Wahl, Wiederholung ohne Versuch | Position gilt als offen | U |
| F5 | (5) | offene Position: N entzieht; niemand Hinzugekommenes betroffen; möglicher Entzug von O, auch hinter einem Warteschritt; keiner davon | N wirkt; N wirkt; `REVOKED_IN_DOUBT` mit Folgeinstanz; `FAILED` mit `PROVENANCE_MISSING` | je Ausgang ein anderer | U, D |
| F6 | (5) | keine fremde Änderung nach dem Ereignis, U setzte eine gelesene Angabe davor | O und N gleich, bestehende Rolle bleibt, kein `REVOKED_IN_DOUBT` | Attribut ist auch ohne fremde Änderung offen | U, D |
| B1 | (6) | Instanz ohne Liste; neue Instanz | bisherige Regel (H0 bis H13); leere Liste | fehlende Liste gilt als leer | U |
| P1 | `SPEC-124` | Einträge, leere Liste und fehlende Liste speichern, lesen und durch das Upgrade führen | unverändert | Fehlen und Leere fallen zusammen | C, I |
| S1 | `SPEC-124` | Instanzabfrage, Audit, Ereignis, Log, Trace, Metrik | nennen `originalState` nicht | ganze Instanz wird ausgegeben | U |
| K1 | j) | Einträge entstehen allein im Kern | `make process-proof-check` grün | weiterer Ort bildet sie | `make process-proof-check` |
| N1 | `SEC-53` (n) | Regelresultat des ersten Schritts wird nicht verwendet | U trägt die Rolle; Gegenproben mit `BRANCH` und mit Feld: `OWN_ADVANTAGE_REJECTED` | jedes Regelresultat zählt; Gegenproben: Resultat ohne Urheber | D |
| N2 | `SEC-53` (o) | geprüfte Kantenmenge eines früheren Schritts | U trägt die Rolle; Gegenprobe mit Pfadlesung: `OWN_ADVANTAGE_REJECTED` | Kantenmenge zählt weiter; Gegenprobe: Pfadlesung ohne Kantenmenge | D |
| N3 | `SEC-53` (p) | U führt das erwartete Ereignis herbei | `OWN_ADVANTAGE_REJECTED`; mit X trägt U die Rolle | Urheber des konsumierten Ereignisses nicht vereinigt | D |

Zelle D5a in [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) prüft die
Mutation „Menge zur verwendeten Version lesen“. Mit `originalState` läuft sie erneut und muss rot bleiben.

Die Satztabelle trägt der Planner beim Teilen je Slice ein, aus dem Wortlaut der Spezifikation und mit jeder Zeile der
Fitness Function der ADR.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Gegenstand ist nach §1 geteilt,
[slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) liegt auf `main`, und
kein Slice in `in-progress/` nennt in §3 eine der Dateien aus `blf-process` oben.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Einer der vier Bauschritte ist allein nicht lieferbar; der Schnitt wird neu
  gefasst.
- `in-progress` → `open` (blockiert): Ein Schritt erreicht `APPLY_COMMAND`, ohne dass beide Kandidaten ausgewertet
  vorliegen; der Architect entscheidet, was der Eintrag dann nennt.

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

- Ein älterer Programmstand liest während eines Versionswechsels eine Instanz mit `originalState` und verträgt das Feld
  nicht. Das Ergebnis der Prüfung geht vor dem Bau an den Architect — **Ausgang:** bei der Closure.
- Bis zum letzten Bauschritt liest O berechnete Attribute wie bisher; die Entscheidung ist erst mit ihm zugesagt —
  **Ausgang:** bei der Closure.
- Instanzen ohne Liste können bis zu ihrem Ende weiter mit `PROVENANCE_MISSING` enden — **Ausgang:** bei der Closure.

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
`blf-engine`, die Persistenz, das Testkit und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/double-und-adapter-weichen-an-randform-ab` (Zelle P1).

Alle berührten Sub-Areas GF.
