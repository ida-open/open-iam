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

- [ ] Die Regel zur Worker-Bindung steht je Schicht als Liste unter `forbidden_constructs` in `.a-check.yml`, je Liste
      mit einem Beispiel in `erwartet.txt`, das genau diese Liste trifft; der Bestand ist gemessen und grün oder die
      Entscheidung des Menschen über roten Bestand liegt vor (§4).
      **Offen:** Der Inhalt steht und ist bestätigt (Verifikation); die Zeile hängt an der Annahme von
      [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) (`Proposed`), die die
      Beispiele über die neunzehn aus [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4 hinaus
      deckt (§6, §7).
- [x] Der Port-Namen-Ausdruck führt die geschlossene Liste aus `SPEC-279` Nr. 1 vollständig, und `ARCH-NEG-17` ist je
      neuem Namen gegen den Bestand geprüft (kein roter Fund durch Test-Quellen oder Komposition).
- [ ] Je ein Beispiel für Kubernetes im Kern und die Kante auf `blf-policy` in der Build-Datei eines Moduls; `make
      architecture-fixtures` und `make architecture-check` grün, Beispiele rot unter Mutation der Zeile.
      **Offen:** Der Inhalt steht und ist bestätigt (Verifikation); wie die Zeile oben hängt sie an der Annahme von
      [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) (§6, §7).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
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
  Welle macht den Eintrag zur Lücke — **Ausgang:** weiter offen, kein drittes Auftreten: Der Bestand führt keinen Typ
  des Port-Pakets, dessen Name mit einem Eintrag beginnt, und die Proben von Review und Verifikation ließen jeden
  Driving Port zu; die Form ist als Grenze benannt (`SPEC-279` Nr. 4 c), Sensor-Beschreibung Grenze 8). Träger:
  Register `BEO-ALL/waechter-verbietet-ueber-die-klasse-hinaus`; Trigger: ein Befund `forbidden-construct` der
  Worker-Regel auf einen Typ, der kein Driven Port ist.
- Eine Mutation der neuen Zeile bleibt wirkungslos (`BEO-ALL/fitness-mutation-wirkungslos`); der Nachweis im Slice zeigt
  den roten Fall unter Mutation — **Ausgang:** entfallen. Das Review fuhr 16, die Verifikation 17 Mutationen in einem
  Klon: Der Eintrag je Schicht, `api.Clock` ohne Präfix, die Zeile `io.kubernetes`, die Allowlist von `blf-catalog` und
  die sieben ergänzten Namen des Ausdrucks färben je genau das Beispiel rot, das sie trifft. Wirkungslos bleiben allein
  die Namen darüber hinaus; sie tragen die Risiken zu F-4 unten.
- `forbidden_constructs` prüft einen Teilstring je Schicht: Der Eintrag ist `api.<Name>`, damit `java.time.Clock` nicht
  trifft; ein Typ des Port-Pakets, dessen Name mit einem Driven-Port-Namen beginnt, ist ein Fehlbefund ohne Ausnahmeweg,
  ein Sternimport des Port-Pakets bleibt unentdeckt (`SPEC-279` Nr. 4 c) und e)) — **Ausgang:** weiter offen,
  akzeptiert; `java.time.Clock` und ein Driving Port treffen nicht (Probe der Verifikation), der Fehlbefund tritt im
  Bestand nicht auf. Träger: Register `BEO-ALL/waechter-verbietet-ueber-die-klasse-hinaus` (Fehlbefund) und die Zeile im
  Reviewer-Skill (Sternimport, F-5 unten); Trigger wie im ersten Risiko.
- Die Verbotslisten der sieben Schichten führen die Driven Ports aus `SPEC-279` Nr. 1 mit den dort benannten Speichern;
  der Ausdruck der Port-Namen unter `constructs` und die Liste aus Nr. 1 (§1 Punkt 2) sind dieselbe Menge plus die
  Driving Ports: Wächst Nr. 1 um einen Driven Port, wächst jede Liste mit, sonst bleibt ein Name ungeprüft —
  **Ausgang:** weiter offen, akzeptiert; gelesen ist die Gleichheit der Mengen in Review und Verifikation (je
  skriptgestützt, Differenz leer), ein Lauf gleicht sie nicht ab (siehe F-4).
- [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) steht auf `Proposed`; ohne Annahme
  ist ein weiteres Beispiel eine Änderung von [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4
  (`BEO-ALL/abweichung-gedeckt-von-proposed-adr`) — **Ausgang:** weiter offen, **hingenommen, gilt erst mit der
  Annahme**; Träger: `wave-002-ports` §2 (die Abweichung ist dort genannt, die ADR gehört nicht zu den achtzehn der
  Roadmap-Zeile); Trigger: [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) wird
  angenommen, bei anderer Annahme Nacharbeit der Beispiele B20 bis B28. Die Hinnahme gilt für die Closure nicht als
  bestätigt: Die beiden Zeilen der DoD, die die Beispiele über die neunzehn hinaus liefern (Punkt 1 und 3), bleiben
  offen, bis der Operator über die ADR entschieden hat (Command `implement-slice`, Schritt 24).
- Review F-1: B27 und B28 liefen ohne Fall-Kennung in `SPEC-082` — **Ausgang:** entfallen; `SPEC-082` führt
  `ARCH-NEG-25` und `ARCH-NEG-26` mit Tabellenzeile, Aufbau und Gegenprobe, die Tabelle des Sensors nennt sie.
  Verifikation V-2 und V-3 (Zeile der Kante, Rückverfolgbarkeit zu
  [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) und
  [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)):
  **entfallen**, nachgezogen vom Architect in `4ddb904a` auf `main`.
- Review F-4 und Verifikation V-6: Je Schicht trägt allein `api.UnitOfWork` einen Fall, und vom Port-Namen-Ausdruck
  belegt allein `B10` einen Namen; kein Lauf gleicht die Listen gegen `SPEC-279` Nr. 1 ab — **Ausgang:** weiter offen,
  akzeptiert als benannte Grenze (Sensor-Beschreibung, Grenze 8 und Nr. 5); das Review liest die Listen (Zeile im
  Reviewer-Skill); Register `BEO-ALL/tragende-stelle-ohne-fall` (Datei `slice-146`); Trigger: ein Driven Port fehlt in
  einer Liste, die ein Review oder ein Befund findet.
- Review F-5: Sternimport des Port-Pakets, Port ohne Namen, Port-Name im Unterpaket und weiterer Driving Port
  (`SPEC-279` Nr. 4 e) und f)) hält das Review — **Ausgang:** weiter offen, akzeptiert; Träger: Zeile im Reviewer-Skill
  (LOW, `seit slice-146`); Trigger:
  [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) wird angenommen und benennt einen
  Träger für Nr. 4 e) und f).
- Review F-2, F-3, F-6, F-7: Kommentar nennt die Zahlenquelle der Beispiele, Abweichung gedeckt von `Proposed` (oben),
  Plan nach der Neunummerierung bereinigt, Anlass des Stempel-Wechsels in §3 in zwei Teilen — **Ausgang:** entfallen.
- Verifikation V-1 (Belegstand der Durchstiche): **entfallen**, gefahren in der Closure (§7).
- Verifikation V-4, V-5, V-7: DoD-Wortlaut, Zahl „sieben Listen“ in Sensor-Beschreibung und Reviewer-Skill, Reihenfolge
  in `erwartet.txt` und Versionsangabe im Kommentar des Skripts — **Ausgang:** entfallen, geändert in dieser Closure
  (§7).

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

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr; ein anderer Kontext hat sie nicht
gelesen. Bau, Review und Verifikation sind „gleiche Maschine, anderer Kontext“ (`modul-08-agentenrollen.md`): Bauer,
Reviewer, Verifier und Planner sind Subagenten desselben Kontexts der Maschine `open-iam-w1`, kein zweiter Mensch und
keine zweite Maschine.

- **Ergebnis:** Die Worker-Bindung (`SPEC-279` Nr. 2 d), `HEX-03`) steht als Liste je Schicht unter
  `forbidden_constructs` in `.a-check.yml` (sieben Schichten, je Driven Port ein Eintrag `api.<Name>`) mit je einem
  Beispiel (`B20` bis `B26`); der Ausdruck der Port-Namen führt die geschlossene Liste aus `SPEC-279` Nr. 1
  vollständig; Kubernetes im Kern (`B27`, `ARCH-NEG-25`) und die Kante auf `blf-policy` (`B28`, `ARCH-NEG-26`) haben je
  ein Beispiel. Bau `4e23ee35`, `171f69e9`, `55208eb3`; Einarbeitung des Reviews `d6ec7f54`; Spec-Nachzug `f6cb0be1`,
  `4ddb904a`. Review [`docs/reviews/2026-12-03-slice-146.md`](../../../reviews/2026-12-03-slice-146.md) (`2f93445b`):
  0 HIGH, 2 MEDIUM, 5 INFO. Verifikation
  [`docs/reviews/2026-12-03-slice-146-verifikation.md`](../../../reviews/2026-12-03-slice-146-verifikation.md)
  (`bdaabee7`): 0 HIGH, 1 MEDIUM, 4 LOW, 2 INFO; Zeilen 1 bis 6 der DoD bestätigt, 7 bis 10 offen bis zu dieser Closure.
- **DoD, Stand der Closure:**
  - Zeile 1 und Zeile 3 (Beispiele): **offen gelassen**, Inhalt bestätigt. Die Beispiele `B20` bis `B28` gehen über die
    neunzehn aus [`ADR-0069`](../../adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4 hinaus und stehen allein
    auf [`ADR-0073`](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) (`Proposed`); nach Schritt
    24 des Commands `implement-slice` bleibt die Zeile offen, bis der Operator entschieden hat. Der Plan (§6) sagte „die
    DoD hängt nicht an der Annahme“; Review F-3 liest den Command anders, und die Closure folgt dem Command. Träger:
    `wave-002-ports` §2.
  - Zeile 2 (Port-Namen-Ausdruck), 4 (`make gates`), 5 (Review), 6 (Doku-Update) und 7 bis 10: gesetzt, belegt durch
    Review, Verifikation, den Beleg unten und diese Notiz. Zeile 2 trägt keine Abweichung von
    [`ADR-0069`](../../adr/0069-a-check-allein-als-architektur-pruefer.md): sie ändert einen Ausdruck, kein Beispiel
    (Probe je Name: Schnittstelle in einem Adaptermodul, mit Name `construct-leak`, ohne Name 0 Befunde).
  - Zeile 1 sagte „als Zeile“ und „ein Beispiel“; sie sagt jetzt „je Schicht eine Liste“ und „je Liste ein Beispiel“
    (Verifikation V-4), ohne dass der Inhalt der Zusage wächst: §1 nennt sieben Schichten seit der Planung.
  - Klasse `dod-sagt-ungebautes-zu`: kein Auftreten (V-4 ist das Gegenstück: die DoD trug weniger als das Ziel).
- **Beleg der Pflichtläufe nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 (Verifikation V-1):**
  - Gefahren in dieser Closure im Arbeitsbaum außerhalb des Repos (`git worktree` von `origin/main`), Commit
    `bdaabee7` auf dem Hauptzweig (Vorfahr von `origin/main`, `git merge-base --is-ancestor`), Arbeitsbaum sauber vor
    und nach den Läufen, nacheinander: `make gates` (18:59 bis 19:01), `make durchstich`, `make durchstich-keycloak`,
    `make durchstich-ganzer-weg` (19:01 bis 19:03), je Exit 0; `docker ps` vor dem Lauf, zwischen den Durchstichen und
    danach ohne Container. Die sechs Kotlin-Dateien der Liste von V-1 (`ObjectComponent.kt`, `OutboxEventWriter.kt`,
    `OutboxEventWriterTest.kt`, `Events.kt`, `ProcessKernelTest.kt`, `Process.kt` aus `slice-071`) liegen in diesem
    Stand; `tools/repo/architecture-fixtures.sh` und `erwartet.txt` ebenfalls (vor ihrer Änderung in dieser Closure).
  - Änderungen auf dem Hauptzweig seit dem Beleg bis zur Übernahme (`git diff --name-only bdaabee7 origin/main`): allein
    Markdown (Spec-Nachzug `4ddb904a`, Closure und Verweise von `slice-071`); dazu in dieser Closure
    `tools/repo/architecture-fixtures.sh` (ein Kommentar), `tools/repo/architecture/beispiele/erwartet.txt`
    (Reihenfolge der Zeilen) und `stempel/fixtures-architecture-check` (vom Lauf geschrieben); keine dieser drei Dateien
    ist Eingang eines Durchstichs. `make gates` lief auf dem Stand der Closure vor der Übernahme erneut, Exit 0.
  - Der Beleg gilt, solange sich `blf/`, `iam/` und `referenzanwendung/` auf dem Hauptzweig bis zur Übernahme nicht
    weiter ändern.
- **Was hat funktioniert:** Die Mutationstabellen von Review (16) und Verifikation (17) fuhren in Wegwerfkopien statt
  der Zusage „rot unter Mutation“ zu glauben: Jede neue Zeile färbt genau ihr Beispiel rot, und das Review fand, was
  die Zusage nicht trägt (ein Name je Liste ohne Fall, F-4). Die Messung des Bestands vor dem Code (sieben fehlende
  Namen, 0 Befunde der neuen Regel) hielt: Es gab keinen roten Bestand und keine Entscheidung des Menschen dazu.
- **Was ging anders als geplant:**
  - **Review F-1:** B27 und B28 liefen ohne Fall in `SPEC-082`; der Architect führte `ARCH-NEG-25` und `ARCH-NEG-26`
    nach (`f6cb0be1`), die Verifikation fand zwei Reste im Nachzug (V-2, V-3), nachgezogen in `4ddb904a`.
  - **Review F-2, F-6, F-7:** Kommentare nannten die abgelöste Quelle der Zahl, der Plan führte nach der
    Neunummerierung zwei veraltete Stellen, der Anlass des Stempel-Wechsels stand einteilig. Alle behoben (`d6ec7f54`).
  - **Review F-3, F-4, F-5 (INFO):** weiter offen mit Träger, siehe §6 und Register.
  - **Verifikation V-1 bis V-5, V-7:** Beleg gefahren (oben); Wortlaut von DoD Punkt 1, die Zahl „sieben Listen“ in
    Sensor-Beschreibung und Reviewer-Skill (gestrichen: kein Lauf hält sie), die Reihenfolge der Zeilen in
    `erwartet.txt` (nach Kennung) und der Kommentar der Schlüsselprobe (nennt jetzt „der gepinnte a-check
    (`a-check.mk`)“ statt einer Versionszahl) in dieser Closure geändert. **V-6 (INFO):** F-4.
  - **Spec-Commits:** `f6cb0be1` (nach dem Review; die Verifikation las ihn) und `4ddb904a` (nach der Verifikation;
    nur der Architect las ihn, die Closure prüfte allein, dass er V-2 und V-3 abbildet). Ein zweiter Leser einer anderen
    Maschine liegt für keinen der drei Commits des Slice (`1940019b`, `f6cb0be1`, `4ddb904a`) vor; die Frage geht an
    den Operator, bis dahin zählt die Closure sie nicht als zweitgelesen (`BEO-ALL/spec-commit-nach-dem-review`).
- **Steering-Loop-Eintrag:** **Neuer Sensor:** die Worker-Bindung (`HEX-03`, `SPEC-279` Nr. 2 d) und Nr. 4) als Liste je
  Schicht, liegt in `.a-check.yml`, Schlüssel `forbidden_constructs`, mit den Beispielen `B20` bis `B26` in
  `make architecture-fixtures`. **Geschärfte Regel:** die Ränder der Worker-Regel, die kein Gate hält, liegen in
  `.harness/skills/reviewer.md`, Zeile „Worker-Regel ohne Wächter an ihren Rändern“ · seit slice-146. **Gelernt:** Ein
  Wächter über eine geschlossene Liste, dessen Fälle einen Vertreter je Liste tragen, lässt die übrigen Namen blind
  (F-4, V-6); wo kein Lauf die Liste gegen ihre Quelle hält, trägt die Beschreibung die Grenze und das Review liest die
  Gleichheit, und der Slice nennt sie in §6 mit Trigger, statt „rot unter Mutation“ für die ganze Liste zuzusagen. Das
  Register zählt die Klasse `abschliessende-liste-unvollstaendig` mit dieser Closure zum dritten Mal (der Ausdruck der
  Port-Namen führte sieben Namen der geschlossenen Liste nicht); sie ist `offen` und kommt in den Lese-Schritt der
  Closure von `wave-002-ports`. **Benannte Spec-Lücken:** keine neu; die Lücke zu `ARCH-NEG-25` und `ARCH-NEG-26` ist
  geschlossen (Review F-1). **Gezählt, nicht verkörpert:** `BEO-ALL/bestandszahl-ohne-pruefung` (V-5) trat trotz der
  Regel in `AGENTS.md` §4 im Bau auf; Review und Verifikation fanden sie, nicht der Bauer.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-146.md`, kein Zähler gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-4, V-6)
  - `BEO-ALL/abweichung-gedeckt-von-proposed-adr` (F-3)
  - `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-2, V-7)
  - `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (V-1)
  - `BEO-ALL/bestandszahl-ohne-pruefung` (V-5)
  - `BEO-ALL/folgepflicht-einer-adr-ohne-traeger` (F-5)
  - `BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge` (F-6)
  - `BEO-ALL/abschliessende-liste-unvollstaendig` (sieben Namen im Ausdruck der Port-Namen; **3×, `offen`**)
  - `BEO-ALL/spec-commit-nach-dem-review` (`f6cb0be1`, `4ddb904a`, dazu `1940019b`)
  - neu `BEO-ALL/beispiel-ohne-fall-in-der-spezifikation` (F-1, V-3)
  - neu `BEO-ALL/zeilenangabe-nennt-befund-statt-anweisung` (V-2)
  - neu `BEO-ALL/dod-wortlaut-hinter-dem-ziel` (V-4)
  - Keine Klasse trifft: `waechter-verbietet-ueber-die-klasse-hinaus` (kein dritter Fall: der Fehlbefund auf einen Typ
    mit dem Namensanfang eines Eintrags tritt im Bestand nicht auf, §6), `fitness-mutation-wirkungslos` (jede neue Zeile
    färbt rot; die blinden Namen sind F-4), `gate-ueber-rotem-bestand-ohne-entscheidung` (Bestand 0 Befunde, keine
    Entscheidung nötig). Review F-7 (Anlass des Stempel-Wechsels uneinheitlich) hat keine Klasse im Register und
    trat einmal auf.
  - Schwelle 3: Eine Klasse mit Stand `offen` erreicht mit dieser Closure 3 Dateien
    (`abschliessende-liste-unvollstaendig`); `wave-002-ports` läuft, der Lese-Schritt gehört in ihre Closure
    (`/close-welle`), nicht in diese. Die übrigen Klassen tragen `verkörpert` oder liegen darunter.
- **Folge-Slices:** keiner neu. Träger der offenen Punkte: `wave-002-ports` §2 (Annahme von
  [`ADR-0073`](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md), Zeilen 1 und 3 der DoD), das
  Register (`waechter-verbietet-ueber-die-klasse-hinaus`, `tragende-stelle-ohne-fall`,
  `abschliessende-liste-unvollstaendig`) und die Zeile im Reviewer-Skill (Nr. 4 e) und f)).
- **Risiken aus §6:** alle mit Ausgang: entfallen die Mutation der neuen Zeile, F-1 mit V-2 und V-3, F-2, F-6,
  F-7, V-1, V-4, V-5, V-7; weiter offen mit Träger und Trigger die Worker-Regel über
  die Klasse hinaus, die Teilstring-Form, die Kopplung der Listen und F-4 (V-6), F-5, und hingenommen, **gilt erst mit
  der Annahme**, die Abweichung von [`ADR-0069`](../../adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4
  (Träger `wave-002-ports` §2; DoD Zeile 1 und 3 bleiben offen).
- **Drei Paarungen:** Anker: die Zeile im Reviewer-Skill trägt `seit slice-146`; der Sensor in `.a-check.yml` ist
  keine Regel mit Anker, er hängt an `SPEC-279` Nr. 4. Folge-Slice: keiner angelegt; Träger sind Welle, Register und
  [`ADR-0073`](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) (oben). Register: die zwölf
  Dateien oben; jedes Verzeichnis trägt ein nicht leeres `evidence/`.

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
