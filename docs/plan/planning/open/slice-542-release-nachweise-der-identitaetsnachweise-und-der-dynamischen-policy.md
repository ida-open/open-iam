# Slice slice-542: Release-Nachweise der Identitätsnachweise und der dynamischen Policy

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-008-release](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-QA-42](../../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) (Anforderung,
Messmethode a) bis f), Gegenprobe) ·
[LH-QA-43](../../../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) (Anforderung, Messmethode,
Gegenprobe) · [LH-RB-18](../../../../spec/lastenheft.md#lh-rb-18--normen-der-nachweisprofile) (Nachweis) ·
[LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) (Lastprofil) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0042](../../adr/0042-lizenzpruefung-der-images-und-keine-image-veroeffentlichung.md)

**Berührte Spec-Stellen:** `SPEC-088` (Release-Stufe und Pflichtchecks) · `SPEC-065` · `SPEC-203` (Messung) · `SPEC-660`
(Gate, Messung und Gegenproben der dynamischen Policy) · neue Stellen der Identitätsnachweise, angelegt in Liefer-Punkt
1 durch den Architect.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — Schnitt nach Lieferwert,
nicht nach Schichten; jeder Slice ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin des
Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des Ausschlusses stehen in **eben diesem Abschnitt** des
Baseline-Regelwerks, zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** In jedem Release sind die Funktionen nach
[LH-FA-56](../../../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) und
[LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) sowie
[LH-FA-58](../../../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung) bis
[LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) in jeder Komposition
mit reproduzierbaren Testaufbauten nachgewiesen, Latenz und Fehlerrate je Profil bzw. je Entscheidung gemessen und im
Release-Nachweis ausgewiesen; ein fehlender oder gescheiterter Nachweis und eine fehlende Messung blockieren die
Veröffentlichung, der gemessene Wert nach der vorläufigen Regel nicht; Gate und Messung der dynamischen Policy stehen in
`SPEC-660`, die der Identitätsnachweise legt der Architect vorher fest.

**Herkunft:** Lastenheft 0.103.0, 0.104.0 und 0.105.1, angenommene Anträge [CR — Providerneutrale kryptografische
Identitätsnachweise](../../cr/CR-kryptografische-identitaetsnachweise.md) und [CR — Fachdomänenunabhängige dynamische
Policy-Entscheidungen](../../cr/CR-dynamische-blf-policy.md). Beide Anforderungen tragen dieselbe vorläufige Regel
(Zielwerte „noch nicht festgelegt“, Info I2 des Annahme-Reviews); ein Slice für beide, weil Gate und Messung dieselbe
Release-Stufe nutzen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Funktionen selbst —
  [slice-536](slice-536-verifizierte-nachweismerkmale-in-sicherheitskontext-und-policy-fuehren.md) bis
  [slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md); dieser Slice bindet ihre Fälle
  an das Release-Gate.
- Zielwerte, Fehlerratengrenzen, Statusalter, Uhrtoleranzen und Rotationsfenster — setzt der Auftraggeber mit einer
  Änderung des Lastenhefts; bis dahin blockiert der gemessene Wert nicht.
- Die übrigen Release-Gates der Welle (`SPEC-088`, `SPEC-065`) — andere Slices von `wave-008-release`.

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als einer mit vier erfundenen; die vier
Klassen sind ein Suchraster, keine Ausfüll-Liste. Suchreihenfolge: Was übernimmt ein **Folge-Slice** (mit Kennung — und
die Kennung muss den Punkt auch annehmen)? Was bleibt als **Bestand** bewusst stehen (mit Begründung)? Was wäre ein
**anderer Vorgang**? Welche **Schicht** rührt der Slice nicht an?

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt: Wer später etwas mitnimmt, das hier
ausgeschlossen war, hat den Plan **geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr
heißt: der Slice ist zu groß und gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Festlegungen des Architects vor dem Code** zu
      [LH-QA-42](../../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise), als eigener Commit mit
      Historie-Zeile: Gate je Komposition, Runner, Ablage der Testaufbauten, Messung nach d) im Lastprofil von
      [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance), Ausweis im Release-Nachweis, die vorläufige
      Regel (Messung Pflicht, Wert nicht blockierend), Payload-Scanner nach f), Gegenproben. Für
      [LH-QA-43](../../../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) stehen sie schon: Szenarien
      `DPOL-E2E-001` bis `DPOL-E2E-022`, Targets, Messung `dynamicPolicyDuration`, vorläufige Regel und Gegenproben in
      `SPEC-660`; die Zielwerte bleiben bis zum Change Request offen (`SPEC-660` e)).
- [ ] **Gate der Identitätsnachweise:** Nachweise nach
      [LH-QA-42](../../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) a) bis c), e) und f) je
      Komposition und die Messung nach d), mit Gegenprobe „entfernter Test bzw. Runner und entfernte Messung lassen das
      Gate fehlschlagen“.
- [ ] **Gate der dynamischen Policy:** Nachweise nach
      [LH-QA-43](../../../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) nach `SPEC-660` a) bis d) mit
      simulierten Quellen und Enforcement Points je Komposition und die Messung von Entscheidungslatenz und
      Invalidierung, mit den Gegenproben nach `SPEC-660` c). Dieselben Szenarien und die Vertragsfälle `DEC-CT`,
      `SIG-CT` und `PEP-CT` belegen `SEC-221` bis `SEC-226` und `SEC-228` (`SPEC-057`).

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt nach dem Commit der Festlegungen und vor dem ersten Code-Commit die Matrix und
      jeden Satz der zitierten Kriterien und der neuen Stellen der Spezifikation mit Fall, Probe mit Träger oder
      Ausnahme mit Grund.
- [ ] Mutationen auf committetem Stand in einer Wegwerfkopie: Runner entfernt, Messung entfernt, gescheiterter Fall als
      bestanden gezählt, Scanner-Treffer ignoriert; je mit dem Fall, der rot wird, in §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5); `make
      spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main`
      in den Zweig.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); die Festlegungen aus
      Liefer-Punkt 1 bekommen ein Spec-Review nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) vor
      dem Code; unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area? — diese Liste liefert die
**Pfad-Kandidaten** für §8, nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine Aussagen-Berührung steht
hier gar nicht.

Reihenfolge: erst die Festlegungen (Liefer-Punkt 1) mit Spec-Review, dann Matrix und Satztabelle hier, dann Code.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | `SPEC-088`, `SPEC-203`, neue Stellen, Historie-Zeile |
| `repo.mk` | update | Targets der Identitätsnachweise nach Liefer-Punkt 1 und der dynamischen Policy nach `SPEC-660` a) |
| `harness/README.md` §Sensors und `harness/sensors/` | update | Zeile und Beschreibung je neuem Target im selben Commit |
| `tools/repo/` (Runner, Payload-Scanner, Ausweis im Release-Nachweis) | neu | Gate und Messung |
| `referenzanwendung/` (Messaufbau je Komposition) | update | Läufe je Komposition |
| Testaufbauten der Profile und der simulierten Quellen | neu / update | reproduzierbar ohne externes Produkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Nachweis | bestanden · fehlgeschlagen · nicht ausgeführt · fehlend |
| Messung | ausgewiesen · fehlend · gescheitert |
| Wert | unter dem Zielwert · darüber · Zielwert nicht festgelegt |
| Komposition | Basiskomposition · weitere Komposition |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Welle `wave-008-release` ist eröffnet (`ls docs/plan/planning/wave-008-*.md` hat
einen Treffer auf `main`), und [slice-537](slice-537-nachweisprofile-x509-mtls-und-spiffe-bauen.md),
[slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md),
[slice-539](slice-539-fachdomaenenunabhaengige-zugriffsentscheidung-mit-sicherheitsinformationen-und-auflagen.md) und
[slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md) liegen in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Messung braucht je Komposition einen eigenen Messaufbau
  mit eigener Testumgebung; dann trägt ein eigener Slice die Messung, und dieser behält die Gates.
- `in-progress` → `open` (blockiert): Eine Änderung des Lastenhefts setzt Zielwerte, die der Messaufbau nicht erreicht,
  und das Gate wäre rot; dann entscheidet der Mensch über Carveout oder Umbau.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln — zwei
beobachtbare Kriterien **und** ein Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz verankert
Spec-Review, Code-Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst —
**jedes** Risiko bekommt genau **einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang dasteht.

- Bis zur Änderung des Lastenhefts misst das Gate nur; ein schlechter Wert bleibt ohne Folge. Der Release-Nachweis weist
  ihn aus, die verbindliche Abnahme setzt die Werte voraus
  ([LH-QA-42](../../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise),
  [LH-QA-43](../../../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy)).
- Messungen unter Fremdlast sind nicht vergleichbar; der Messaufbau läuft allein.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register (vorhandene
`BEO-<KUERZEL>/<slug>` **zitieren** statt neu formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das Feld `liegt in` steht **nur**, wenn mit
diesem Slice wirklich etwas verkörpert wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt diese Sektion die Zeile `Gegenstand:` mit
Kennung oder Grund und jedes Risiko aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer übernimmt).

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Sub-Area-Modus-Begründung — dort
die **zwei vorgelagerten Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und Slice-Typ) und die **vier
Pflichtkriterien** (Konventionen-Dichte · Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen in **jedem** Slice-Plan — sie hängen
weder am Modus noch am Slice-Typ. Bedingt ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice berührt die
Spezifikation, `repo.mk`, `tools/repo/`, die Sensor-Beschreibungen und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am 2026-12-17
gesichtet. Treffer: `BEO-ALL/pflichtgate-ohne-stufe` (offen, ein Beleg) — Festlegung in Liefer-Punkt 1 nennt die Stufe;
`BEO-ALL/messung-unter-fremdlast` — Risiko in §6; `BEO-ALL/messaufbau-legt-offene-entscheidung-fest` (offen, ein Beleg)
— der Messaufbau setzt keinen Zielwert. Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.
