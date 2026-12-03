# Slice slice-146: Architektur-Fixtures und -Prüfungen für Ports und Typen: Worker-Bindung, Portliste, `slice-016` M-3

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung);
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung);
[LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln);
[LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) (Scope);
[ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md),
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md).

**Berührte Spec-Stellen:** `SPEC-279` · `SPEC-076` · `SPEC-082` · `SPEC-080` · `SPEC-486` · `SPEC-531`

**Verantwortlich:** Claude Code (Maschine w1, Zweig `slice-146`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Architekturprüfung deckt, was Ports und Typen brauchen, mit je einem Beispiel nach
[ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md): (1) die Worker in `blf-engine`,
`blf-process` und `blf-security` und die der vier IAM-Fachmodule nennen keinen Driven Port (`SPEC-279` Nr. 2 d) und
Nr. 4, `HEX-03`); ein Beispiel je Schicht, sieben; (2) die Port-Namen unter `constructs` in `.a-check.yml` sind die
geschlossene Liste aus `SPEC-279` Nr. 1; (3) die Verbote aus
[slice-016](../done/wave-009-spec-review/slice-016-review-lieferung-nachweis.md) M-3, die noch kein Beispiel haben:
Kubernetes im Kern und die Abhängigkeit auf `blf-policy` (`SPEC-076` a) und f)); die Architektur-Ausnahme nach
`SPEC-080` ist durch die Schlüsselprobe und `ARCH-NEG-06` an `solid-check` belegt und wird gegen den Bestand nur
gelesen.

Bestand bei der Planung: Der Port-Namen-Ausdruck führt sieben Namen der geschlossenen Liste nicht (`CounterStore`,
`ObjectStore`, `RelationStore`, `OutboxStore`, `RecalculationStore`, `CommandStore`, `IssuerKeyRecordPort`).
`RecalculationWorker` und `ProcessWorker` importieren allein `BackgroundWorkPort` aus `blf-api`;
`ProvisioningWorker` bindet `slice-072`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Zonenregeln für Audit, Pseudonym-Schlüssel und `ProcessStepPort` (`ARCH-NEG-11`, `ARCH-NEG-20`) — `slice-078` (ohne
  Welle; Zuordnung ist Entscheidung der Roadmap).
- Der Test für Logik im Typmodul — `slice-075`; a-check drückt ihn nicht aus.
- Die Lesart von `SPEC-279` Nr. 2 d) Satz 1 („allein über `BackgroundWorkPort`“):
  [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
  verlangt sie nicht, die Spezifikation führt sie als Lesart, und `architecture-check` kennt keine Ausnahme; das Review
  hält sie.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Regel zur Worker-Bindung steht als Zeile in `.a-check.yml` mit einem Beispiel in `erwartet.txt`, das genau
      diese Zeile trifft; der Bestand ist gemessen und grün oder die Entscheidung des Menschen über roten Bestand liegt
      vor (§4).
- [ ] Der Port-Namen-Ausdruck führt die geschlossene Liste aus `SPEC-279` Nr. 1 vollständig, und `ARCH-NEG-17` ist je
      neuem Namen gegen den Bestand geprüft (kein roter Fund durch Test-Quellen oder Komposition).
- [ ] Je ein Beispiel für Kubernetes im Kern und die Kante auf `blf-policy` in der Build-Datei eines Moduls; `make
      architecture-fixtures` und `make architecture-check` grün, Beispiele rot unter Mutation der Zeile.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `.a-check.yml` | update | Schlüssel `forbidden_constructs` mit sieben Einträgen (Worker-Schichten, je Driven Port `api.<Name>`), sieben Namen mehr im Port-Namen-Ausdruck |
| `tools/repo/architecture/beispiele/baum/` | update | Beispiele (sieben Worker-Schichten, Kubernetes im Kern, Kante auf `blf-policy`) |
| `tools/repo/architecture/beispiele/erwartet.txt` | update | neun Kennungen, je eine erwartete Zeile |
| `tools/repo/architecture-fixtures.sh` | update | die Zahl der Beispiele (`beispiele_soll`) |
| `repo.mk` | update | die Hilfezeile von `architecture-fixtures` nennt keine Zahl |
| `harness/sensors/architecture-check.md`, `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Beschreibung ohne Zahl aus dem Bestand (`AGENTS.md` §4); `SPEC-279` Nr. 2 d) ist nicht mehr „nicht geprüft“ |
| `harness/sensors/architecture-check.md` (Tabelle der Beispiele) | update | Spalte „Fall“ der Nr. 27 und 28: `ARCH-NEG-25`, `ARCH-NEG-26` |
| `.harness/skills/reviewer.md` | update | Zeile der Regeln ohne Gate (LOW): Ränder der Worker-Regel, `SPEC-279` Nr. 4 e) und f) |
| `wave-002-ports.md` | update | §2 trägt die Abweichung von [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4, die allein [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) deckt |
| `stempel/fixtures-architecture-check`, `stempel/test-*` | Lauf | schreibt allein der Lauf; zwei Anlässe: (a) `repo.mk` ist Eingang des Rahmens, die Hilfezeile ändert jeden Test-Stempel; (b) der Rebase auf `slice-071` ändert Quellen, die ein Teil der Test-Einheiten als Eingang hat |

- Messung vor dem Code: `make architecture-check` am gepinnten Stand (a-check v0.26.0) über den Bestand, im Worktree:
  0 Befunde. Port-Namen: Der Ausdruck führt `IamBackgroundWorkPort` schon; es fehlen sieben: `CounterStore`,
  `ObjectStore`, `RelationStore`, `OutboxStore`, `RecalculationStore`, `CommandStore`, `IssuerKeyRecordPort`. Die
  sieben Listen von `forbidden_constructs` sind dieselbe Menge, je Driven Port aus `SPEC-279` Nr. 1 ein Eintrag
  `api.<Name>`; mit ihr 0 Befunde auf dem Bestand.
- Beispiele: je Schicht eines, sieben (`B20` bis `B26`; Import von `UnitOfWork` in Zeile 3, Gegenprobe in Zeile 4, in
  `blf-engine` `java.time.Clock` in Zeile 5), `B27` (Import eines Kubernetes-Clients in `blf-rules`), `B28` (Build-Datei
  von `blf-catalog` mit Kante auf `blf-policy`). `B27` trifft die Zeile `io.kubernetes` unter `tech`, `B28` die
  Allowlist der Zeile von `blf-catalog` unter `shapes`.
- Mutationen (Wegwerfkopie des committeten Stands, nie der Arbeitsbaum): je Zeile die Zeile entfernen bzw. den Namen
  in die Allowlist nehmen; je Schicht der Worker-Regel eine Quelldatei mit einem verbotenen Namen; je neuem Namen eine
  Schnittstelle in einem Adaptermodul; `api.Clock` ohne Präfix `api.`.
- Spec-Lücken: `SPEC-082` führt `ARCH-NEG-25` (Kubernetes im Kern, `SPEC-076` a)) und `ARCH-NEG-26` (Kante auf
  `blf-policy`, `SPEC-076` f)) mit Tabellenzeile, Aufbau und Gegenprobe; die Beispiele `B27` und `B28` tragen sie als
  Fall. Offen ist keine.
- Gelesen wurden: `SPEC-279`, `SPEC-082`, `SPEC-076`, `SPEC-441` (Namen der Speicher), `SPEC-486`, `SPEC-531`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-072` liegt in `done/` (Bindung der IAM-Worker), die Messung des Bestands
steht im Plan, und die Spec-Lücke zu `SPEC-279` Nr. 2 d) ist beantwortet: `SPEC-279` Nr. 4 (Zeile `HEX-03` mit Absatz)
legt die Regel fest, `SPEC-082` die Fälle `ARCH-NEG-23` (Kern-Worker) und `ARCH-NEG-24` (IAM-Worker) mit je einem
Beispiel je Schicht (`blf-engine`, `blf-process`, `blf-security`; `open-iam-identity`, `-access`, `-governance`,
`-provisioning`), Aufbau und Gegenprobe in derselben Datei. Der Architect hat die Regel (Eintrag `api.<Name>` je Driven
Port) mit a-check v0.26.0 über eine Kopie des Arbeitsbaums durchgerechnet: Der Bestand (`RecalculationWorker`,
`ProcessWorker`, `ProvisioningWorker`) trägt 0 Funde; je Beispiel genau ein Fund in Zeile 3 (`forbidden-construct`),
`java.time.Clock` und der Driving Port des Moduls treffen nicht, und ohne den Eintrag der Schicht entfällt der Fund. Die
Regel ist ein Eintrag je Schicht unter `forbidden_constructs`, ein Schlüssel, den `.a-check.yml` noch nicht führt; ist
der Bestand dennoch rot, liegt die Entscheidung des Menschen vor:
Umbau im Slice, befristete Ausnahme mit Folge-Slice oder Carveout.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Regel zur Worker-Bindung lässt sich mit a-check nicht
  ausdrücken; sie wandert in einen Slice mit einem anderen Prüfer.
- `in-progress` → `open` (blockiert — Carveout?):
  [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) wird anders angenommen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Worker-Regel verbietet über die Klasse hinaus (`BEO-ALL/waechter-verbietet-ueber-die-klasse-hinaus`, 2×); sie
  verbietet nach `SPEC-279` Nr. 4 allein den Driven Port, jeder Driving Port bleibt zulässig; ein dritter Fall in dieser
  Welle macht den Eintrag zur Lücke — **Ausgang:** bei Closure.
- Eine Mutation der neuen Zeile bleibt wirkungslos (`BEO-ALL/fitness-mutation-wirkungslos`); der Nachweis im Slice zeigt
  den roten Fall unter Mutation — **Ausgang:** bei Closure.
- `forbidden_constructs` prüft einen Teilstring je Schicht: Der Eintrag ist `api.<Name>`, damit `java.time.Clock` nicht
  trifft; ein Typ des Port-Pakets, dessen Name mit einem Driven-Port-Namen beginnt, ist ein Fehlbefund ohne Ausnahmeweg,
  ein Sternimport des Port-Pakets bleibt unentdeckt (`SPEC-279` Nr. 4 c) und e)) — **Ausgang:** bei Closure.
- Die Verbotslisten der sieben Schichten führen die Driven Ports aus `SPEC-279` Nr. 1 mit den dort benannten Speichern;
  der Ausdruck der Port-Namen unter `constructs` und die Liste aus Nr. 1 (§1 Punkt 2) sind dieselbe Menge plus die
  Driving Ports: Wächst Nr. 1 um einen Driven Port, wächst jede Liste mit, sonst bleibt ein Name ungeprüft —
  **Ausgang:** bei Closure.
- [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) steht auf `Proposed`; ohne Annahme
  ist ein weiteres Beispiel eine Änderung von [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4
  (`BEO-ALL/abweichung-gedeckt-von-proposed-adr`) — **Ausgang:** weiter offen; Träger: `wave-002-ports` §2 (die
  Abweichung ist dort genannt, die ADR gehört nicht zu den achtzehn der Roadmap-Zeile); Trigger:
  [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) wird angenommen, bei anderer
  Annahme Nacharbeit der Beispiele B20 bis B28. Die DoD hängt nicht an der Annahme.
- Review F-1: B27 und B28 liefen ohne Fall-Kennung in `SPEC-082` — **Ausgang:** entfallen; `SPEC-082` führt
  `ARCH-NEG-25` und `ARCH-NEG-26` mit Tabellenzeile, Aufbau und Gegenprobe, die Tabelle des Sensors nennt sie.
- Review F-4: Je Schicht trägt allein `api.UnitOfWork` einen Fall, und vom Port-Namen-Ausdruck belegt allein `B10` einen
  Namen; kein Lauf gleicht die Listen gegen `SPEC-279` Nr. 1 ab — **Ausgang:** weiter offen, akzeptiert als benannte
  Grenze (Sensor-Beschreibung, Grenze 8 und Nr. 5); das Review liest die Listen (Zeile im Reviewer-Skill); Trigger: ein
  Driven Port fehlt in einer Liste, die ein Review oder ein Befund findet.
- Review F-5: Sternimport des Port-Pakets, Port ohne Namen, Port-Name im Unterpaket und weiterer Driving Port
  (`SPEC-279` Nr. 4 e) und f)) hält das Review — **Ausgang:** weiter offen, akzeptiert; Träger: Zeile im Reviewer-Skill
  (LOW, `seit slice-146`); Trigger:
  [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) wird angenommen und benennt einen
  Träger für Nr. 4 e) und f).
- Review F-3, F-6, F-7: Abweichung gedeckt von `Proposed` (oben), Plan nach der Neunummerierung bereinigt, Anlass des
  Stempel-Wechsels in §3 in zwei Teilen — **Ausgang:** entfallen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (1×, offen):
Start-Bedingung in §4; `BEO-ALL/fitness-mutation-wirkungslos` (1×, offen) und
`BEO-ALL/waechter-verbietet-ueber-die-klasse-hinaus` (2×, offen): Risiken in §6;
`BEO-ALL/abschliessende-liste-unvollstaendig` (1×, offen): die Portliste ist die geschlossene Liste (§3);
`BEO-ALL/abweichung-gedeckt-von-proposed-adr` (10×, verkörpert) für die `Proposed`-ADR.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
