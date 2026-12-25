# Slice slice-303: Entscheidungswirkungen an die produktive Laufzeit anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
· [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[LH-QA-11](../../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) · [ADR-0021](../../adr/0021-workflow-engine.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** SPEC-029 · SPEC-041 · SPEC-123 · SPEC-440 · SPEC-456 · SPEC-457 ·
SPEC-460 · SPEC-461 · SPEC-462.

Die öffentlichen Runtime-Abdeckungspositionen trägt [Slice 304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md)
.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der produktive `EVALUATE_RULE`-Prozessschritt trägt die angeforderten
`DECIDE`- und `REQUEST_ACTION`-Wirkungen aus dem gebundenen Paketstand. Der gemeinsame Regelkern
liefert die Entscheidungswirkungssemantik für den späteren Runtime-Einstieg.

**Abgrenzung**

- Die Wirkung `REQUEST_ACTION` ist eine Entscheidungsausgabe. Der Aufrufer verwendet den Effekt nach
  seinem Anwendungsfall. Die Auswertung selbst erzeugt weder Mutation noch Auftrag.
- [Slice 302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) liefert die gemeinsame
  Regelvalidierung.
  [Slice 304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) bindet alle vier öffentlichen
  Runtime-Operationen. Die ursprünglichen Pflichten
  des `evaluate`-Aufrufs einschließlich Simulation, E2E-039, Zugriffs- und Ladeaudit sowie seiner
  Lastenheft-/Spec-Abdeckungsbelege gehören zu 304 §2; der Prozessschritt und seine Fachsemantik
  werden vollständig hier belegt.
- Dieser Slice belegt die Entscheidungswirkungen mit den hier benötigten Ausdrücken. Weitere Typen, Funktionen
  und Operatoren folgen den Verträgen aus SPEC-186 und SPEC-460.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Gültige `DECIDE`- und `REQUEST_ACTION`-Regeln sind im signierten Paket und Prozessschritt
      verwendbar. Die Typprüfung weist ungültige Effekte mit Regelkennung und Feldpfad ab, auch eine
      Ausgabe, die den Wert eines pseudonymisierten Attributs verwendet, und ein `when`, das ihn unzulässig verwendet
      (SPEC-238 Nr. 1, mit der Prüfung aus
      [slice-614](../done/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md)).
      Eine fehlende
      oder falsche Bedingung trifft nicht zu.
- [ ] Der produktive `EVALUATE_RULE`-Schritt verwendet den gewählten freigegebenen Paketstand und
      die getypten Eingaben. PostgreSQL belegt gültige Bedingungen, beide Regelwirkungen und das
      tatsächliche Regelergebnis samt Decision-ID und Instanzbindung nach SPEC-462. Die vorgesehene
      BRANCH-Fortsetzung und der gemeinsame wertfreie, geordnete Wirkungsbeleg sind nachgewiesen.
- [ ] PostgreSQL belegt die reguläre Schrittfortsetzung und die geforderte schreibfreie Fachwirkung
      der Entscheidungsauswertung. Der gemeinsame Kern liefert die normierte `REQUEST_ACTION`-Wirkung;
      die Instanz hält den Regelbefund und seine Decision-ID nach SPEC-462 Nr. 3.
      Ein gescheiterter Paketladeversuch am Prozessschritt erreicht den vorgesehenen Auditpfad.
      REG-E2E-013 (Prozessteil) belegt in PostgreSQL das Audit eines regulären Befehls nach `EVALUATE_RULE`;
      `evaluations` hält alle für die Änderung ausgewerteten Stände, auch die der Vorschau (V1), auch die ohne Treffer,
      mit Version und normierten Treffern, das ausgewertete Berechtigungsmodell und für frühere Prozessregel-
      auswertungen die zugehörigen Decision-IDs nach SPEC-123 und SPEC-456 Nr. 5. Nach Aktivierung
      eines neuen Paketstands nennt das frühere Auditereignis weiterhin den früheren Stand und keine
      Attributwerte. Der Nachweis vervollständigt den von 302 getragenen Objektteil einschließlich
      der dort bestätigten zulässigen und abgewiesenen Mutation (SPEC-440 Nr. 2 h)).
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-model`: `RulePackage.kt`; `blf-rules`: `RuleChecker.kt`, Reader-/Checker-Fälle | update | Beide Effekte, Regeltyp und Paketprüfung. |
| `blf-engine`: `ProcessStepEvaluation.kt`, `RuleStands.kt`, `Evaluator.kt`, gemeinsamer Entscheidungswirkungs-Kern | update / neu | Getypter gebundener Stand, Regelwirkung und strukturierter Ergebnisbeleg für Prozess und 304. |
| `blf-process`: `ProcessKernel.kt`, Schritt-/Katalogzulassungsprüfung, vorhandene Prozessfallträger | update / Abgleich | Regulärer `EVALUATE_RULE`, Ergebnis-/Instanz-/Decision-ID-Wirkung und BRANCH. |
| `referenzanwendung`: produktive Prozessbindung, eigener PG-Entscheidungsdurchstich; bestehende `ProzessAktivierungDurchstichTest.kt`, `ProzessLadeauditDurchstichTest.kt` | update / neu | Tatsächliche Paketannahme, beide Entscheidungseffekte, Fortsetzung, Fachwirkung, Ladeaudit und REG-E2E-013 Prozessteil mit historischem Audit und Decision-ID. |
| `tools/repo/process-proof/`, `tools/repo/ports/signaturstand.txt`, `harness/README.md`, betroffene `harness/sensors/`, `docs/developer/spec-abdeckung.md` | update / Abgleich | Betroffene Prozessformen unabhängig abgleichen, tatsächliche Signaturen, Sensoren und Matrix nach main-Abgleich. |

**Zelle zu den Ständen der Vorschau** (2026-12-25, aus dem [Planreview zu
slice-645](../../../reviews/2026-12-25-slice-645-plan-review.md)):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| V1 | Änderung einer Eingabe eines berechneten Attributs bei aktivem Berechtigungsmodell, das es liest | `evaluations` nennt Stand und Regel (`SPEC-123` „Ausgewertete Regeln“ a), `SPEC-386` Nr. 4 f)) | Unit, E2E | `evaluations` nennt allein Validierungen und das Berechtigungsmodell |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

**Planpräzisierung 2026-12-21 (Planner):** Der eigenständige Prozesslieferwert folgt 302; der öffentliche
`evaluate`-Aufruf wird vollständig von 304 abgenommen. Die Produktarbeit bleibt im normalen Prozesspfad.
Der nach 303 freigegebene gemeinsame Regelkern trägt die weitere produktive Prozessausdrucksanbindung in 312.
Die Prozessschnittstellen und `ProcessKernel`-/Reader-/Auswertungsdateien werden mit 566 und anderen
laufenden Änderungen nach Wellenplan §5 abgestimmt, gemeinsame Kompositionen erst nach Übergabe.
Die bestehende Semantik der Prozess-/Standwahl aus 289/545/308 bleibt am tatsächlichen integrierten Stand belegt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der produktive Schrittpfad aus Slice 278 und der signierte Paketkatalog
sind auf PostgreSQL bindbar. Slice 302 liegt in `done/` auf `main` und der gemeinsame Regelkern ist verfügbar.
Die produktiven Lesungs-/Ergebnisursprünge aus 566 liegen integriert auf `main`; die betroffenen gemeinsamen
Prozess-/Auswertungsdateien stehen für diesen Anschluss bereit.
[slice-615](slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) und
[slice-635](slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) liegen in `done/`: Sie ändern dieselben
Auswertungsdateien, und die Wirkungen benutzen ihre Prüfung und ihren Vergleich.

**Rückführungen**

- `in-progress` → `next`: Der tatsächliche Prozess-Regelergebnispfad benötigt einen eigenen vorgelagerten Lieferwert.
- `in-progress` → `open`: Prozessschritt, Paketlesung oder Objektleseentscheidung sind nicht produktiv bindbar.

## 5. Closure-Trigger

Der produktive Prozesspfad samt PostgreSQL-Nachweis und gemeinsamen Regelwirkungsformen liegt auf `main`.
`make gates` und die nach SPEC-542 Anm. 10 Nr. 7 geschuldeten seriellen `make e2e-embedded` und
`make keycloak-e2e-embedded` bestehen. Unabhängiger Review und Verifikation sind verankert.
§7 enthält den Lerneintrag und die tatsächliche Übergabe des Regelkerns an 304/312.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein angeforderter Ergebniseffekt könnte neben der Antwort eine Fachwirkung auslösen.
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
- **Beobachtungs-Register:** offen bis zur Closure.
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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
