# Slice slice-566: Urheber über Relationspfade im Prozessschritt lesen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) (Scope);
[ADR-0072](../../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md),
[ADR-0021](../../adr/0021-workflow-engine.md),
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md).

**Berührte Spec-Stellen:** `SPEC-402` Nr. 7 d) bis i) · `SPEC-057` (`SEC-53`) · `SPEC-124` · `SPEC-401` Nr. 2 bis 4 ·
`SPEC-462` Nr. 2 b) und c) · `SPEC-465` Nr. 4 · `ARC-004` · `ARC-087`

**Verantwortlich:** —

**Autor:** Claude (Planner, Schnitt aus
[slice-061](../in-progress/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md)). **Datum:** 2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Liefer-Punkt „Schritt“ von
[slice-061](../in-progress/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md),
geschnitten bei der Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md), Zeile slice-061, Teil 061b).
slice-061 behält Träger und Einrichtung; dieser Slice liest sie im Schritt.

**Bedrohung, im Wortlaut** (Grenze `ARC-004` mit `ARC-087`; Eigenschaft, die sie verletzt: die Urheber nach
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und die Prüfung auf Vorteile, Fall `SEC-53`
zu `THR-046`): Eine Prozessinstanz liest beim Schritt auch Objekte, die eine Regel oder ein Befehlsfeld über Relationen
erreicht, und Instanzen entstehen auch aus anderen Ereignissen als `ObjectChanged.v2` (`RelationChanged.v2`,
deklarierte Ereignisse). Ändert eine Person ein so gelesenes Objekt oder eine Beziehung zu ihren Gunsten, nachdem die
Instanz entstanden ist, prüft die Instanz ihre Wirkung allein gegen die Urheber ihres Ereignisses und des auslösenden
Objekts. Beispiel: Die Regel liest die Abteilung über die Relation `x_abteilung`; P2 hängt sich an eine andere
Abteilung, während die Instanz von P1 läuft, und die Instanz weist P2 mit den Urhebern {P1} eine Rolle zu.

**Ziel:** Jede Lesung eines Schritts bringt die Urhebermenge aus dem neuesten Stand ihres Trägers mit, für O und N
gleich; Regelresultate tragen `results[].causes`; die Urheber einer Wirkung umfassen die Stände, die der Befehl nach
`SPEC-402` Nr. 7 f) Einleitung und Antrag prüft; ein fehlender Träger liefert die Ersatzmenge. Das gilt ausdrücklich
auch für die Objektbefehle in `blf-engine`: `UPDATE_OBJECT` vereinigt die Menge der Position `$id` des Zielobjekts,
gelesen aus ihrem Träger unter der Objektsperre nach dem Wert (`SPEC-402` Nr. 7 d) und f)), mit den Urhebern der
Wirkung, die der Schritt übergibt; Objektereignis und Audit tragen diese Vereinigung statt allein der `causes` der
Instanz. `CREATE_OBJECT` hat kein Zielobjekt und trägt die Urheber der Wirkung. Beim Auslöser
`RelationChanged.v2` liest `EventTrigger` die Quelle der Relation als auslösendes Objekt, mit dem Typ aus
`relationTypeId`, im Stand beim Schritt (`SPEC-465` Nr. 4, `SPEC-462` Nr. 2 b) und c)). So legt es
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) fest; die Sätze stehen in
`SPEC-402` Nr. 7.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Träger `StandCauseStore`, Pflichtangabe `causes` an `ObjectStore` und `RelationStore`, die Schreibwege, die die
  Mengen vereinigen, und das Upgrade der Einrichtung —
  [slice-061](../in-progress/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md); dieser Slice liest
  sie und setzt ihn
  voraus (§4).
- Das auslösende Objekt selbst und die Standwahl —
  [slice-545](../done/slice-545-eigenaenderungen-mit-positionsbelegen.md) und
  die Slices davor; ihre Standwahl ist die Grundlage der Lesungen hier.
- Bedingungen außerhalb der Stände nach
  [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) (Einzelschreiber, `Offers`,
  `Link`, Policy-Bedingung) — [slice-561](slice-561-einzelschreiber-angebotslage-und-verknuepfungslage-bauen.md);
  Schutzlage und Bestätigung —
  [slice-563](slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md) und
  [slice-562](slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md). Sie setzen diesen Slice voraus.
- Prüfung auf Vorteile über den Weg hinaus, den die Instanz geht (`SPEC-386`, `SPEC-404`) — `wave-005-iam`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Lesungen: Jede Lesung eines Schritts bringt die Menge aus dem neuesten Stand ihres Trägers mit, für O und N
      gleich; Regelresultate tragen `results[].causes`; die Urheber einer Wirkung umfassen die Stände, die der Befehl
      nach `SPEC-402` Nr. 7 f) Einleitung und Antrag prüft; Ersatz bei fehlendem Träger; `EventTrigger` liest bei
      `RelationChanged.v2` die Quelle (`SPEC-402` Nr. 7 d) bis i), `SPEC-124`, `SPEC-465` Nr. 4). Je Glied ein Fall
      in `blf-process` zu [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) mit
      roter Mutation in einem eigenen Arbeitsbaum (`AGENTS.md` §6). Objektbefehle: Objektereignis und Audit von
      `UPDATE_OBJECT` tragen die Vereinigung der Menge von `$id` des Zielobjekts mit den Urhebern der Wirkung, die von
      `CREATE_OBJECT` die Urheber der Wirkung; je ein Fall in `ObjectProcessObjectCommandsTest` mit einem Urheber, der
      allein in der Menge von `$id` steht, rot unter der Mutation „Handler übernimmt allein die übergebenen Urheber“.
- [ ] Durchstich: Die Fälle `SEC-53` (`SPEC-057`), darunter das Beispiel aus §1 und ein Fall mit `RelationChanged.v2`,
      mit erzwungener Reihenfolge, je rot unter den Mutationen der Fitness Function von
      [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) und unter denen von
      `SEC-53` (a) bis (g), zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g).
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
- [ ] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); der Diff ändert Durchstich-Tests unter
      `referenzanwendung/`, ein Auslöser nach `SPEC-542` Anm. 10 Nr. 7, und die Closure fährt die E2E-Targets nach
      Nr. 1 dort.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; die Sätze nach [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) stehen |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` | update | Mengen je Lesung aus dem neuesten Stand, `results[].causes`, Urheber der Wirkung, Ersatz bei fehlendem Träger |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessCommandStep.kt` | update | Urheber der Wirkung umfassen die nach `SPEC-402` Nr. 7 f) geprüften Stände |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/EventTrigger.kt` | update | `RelationChanged.v2` liest die Quelle der Relation als auslösendes Objekt |
| `blf/core/blf-process/src/test/` | update | Fälle zum Liefer-Punkt „Lesungen“ |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectProcessObjectCommands.kt` | update | `UPDATE_OBJECT` liest die Menge von `$id` des Zielobjekts unter der Objektsperre und vereinigt sie mit den Urhebern der Wirkung für Objektereignis und Audit |
| `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/ObjectProcessObjectCommandsTest.kt` | update | Fälle der Objektbefehle zum Liefer-Punkt „Lesungen“ |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` | neu | `SEC-53` mit erzwungener Reihenfolge, Beispiel aus §1, `RelationChanged.v2` |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code nennt §3 die Testklassen in `blf-process` und `blf-engine` und die Matrix der Lesungen (Objekt, Kante,
  Zuweisungslage · Träger vorhanden oder fehlend · O und N; Objektbefehl `CREATE_OBJECT` oder `UPDATE_OBJECT`) mit
  Erwartung und Mutation je Zelle.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-061](../in-progress/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md) liegt
in `done/`; ebenso [slice-315](slice-315-archivwiederanwendung-vor-freigabe-anbinden.md). Mit 061 stehen
`StandCauseStore`, die Pflichtangabe `causes` und die Ersatzmenge auf `main`, und
slice-545 liegt davor schon in `done/` (Start von slice-061). Kein Slice in `in-progress/` ändert
`ProcessKernel.kt`, `ProcessCommandStep.kt` oder `ObjectProcessObjectCommands.kt` (Ort: die Pläne in `in-progress/`).
Der Plan 302 hält die Schreibpfade `ObjectProcessObjectCommands.kt` und alle übrigen geteilten Prozessdateien
bis zur Integration von 566 verbindlich frei. 302 kann währenddessen seine disjunkten Fachkern-Dateien und
eigenen Fallträger bearbeiten. Der tatsächliche Prozesspfad bleibt ausschließlich bei 566, die Übergabe folgt
seinem integrierten und unabhängig nachgewiesenen Stand. Bei einer erforderlichen Ausnahme gilt der normale
Rückführungs-/Planabgleich; der Starttrigger bleibt verbindlich.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Lesungen verlangen eine Änderung am Port
  `StandCauseStore` in `blf-api`, die slice-061 nicht gebaut hat; dann geht sie in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert): Eine Lesung des Schritts hat keinen Träger nach `SPEC-402` Nr. 7 b) und keine
  Ersatzmenge nach h); dann folgt eine Festlegung vor dem Bau.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, die E2E-Targets sind an der Closure gefahren, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Urheber über Relationspfade wachsen mit jedem gelesenen Objekt, und die Prüfung auf Vorteile weist mehr ab als
  nötig (aus slice-061 §6). — **Ausgang:** bei Closure.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`). —
  **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6; `BEO-ALL/urheberregeln-oeffnen-ketten` (verkörpert seit
slice-558) gilt dem Gegenstand und ist mit
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) beantwortet.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
