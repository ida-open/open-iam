# Slice slice-567: Fehlerbehandlung der Worker nach `java.lang.Error`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) (Scope).

**Berührte Spec-Stellen:** `SPEC-486` Nr. 5 a) bis d) · `SPEC-531` Nr. 5 · `SPEC-382` Nr. 1 b) · `SPEC-128` ·
`SPEC-992` · `SPEC-993` · `ARC-008`

**Verantwortlich:** —

**Autor:** Claude (Planner, Schnitt aus
[slice-290](slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md)). **Datum:** 2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Zeile F03 von [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §6
(festgelegt nach der Antwort des Betreibers) und das Risiko in §6 von
[slice-290](slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md), das den Schnitt dem Planner
zuweist; geschnitten bei der Einsortierung am 2026-12-19
([Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md), Zeile slice-290).

**Ziel:** Die drei Worker im Hauptquelltext — `RecalculationWorker` (`RULE_ACTIVATION`, `RECALCULATION`,
`RECALCULATION_CATCHUP`, nach
[slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md)
auch `EVENT_PROCESSING`, eine Arbeit ohne Zählung), `ProcessWorker` (`PROCESS_STEP`, `PROCESS_WAKE`, `PROCESS_CLEANUP`)
und `ProvisioningWorker` (`PROVISIONING_ORDER`) — behandeln einen `java.lang.Error` aus `runDue` nach `SPEC-486` Nr. 5
und `SPEC-531` Nr. 5: `VirtualMachineError` beendet alle Fäden des Workers und ruft `onFatal` der Komposition, die
Referenzanwendung hält die JVM mit `Runtime.halt(1)`; jeder andere `Error` setzt eine Arbeit mit gezählter Einheit in
neuem Faden fort und hält jede andere Arbeit im Replikat an, mit `blf.work.halted` bzw. `iam.work.halted`; die Logzeile
nennt `operation` und `error`, weder Typ noch Nachricht noch Stapel.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Limits, Fehlerdaten und `SEC-05` am Laufzeiteinstieg —
  [slice-290](slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md); dieser Slice ist sein vierter
  Liefer-Punkt, als eigener Slice geschnitten.
- Arbeiten ohne Worker im Hauptquelltext (`EVENT_DELIVERY`, Abgleich des Schlüsselbestands, `PSEUDONYMIZATION_RUN`,
  Quellenlauf, Neuableitung): Ihre Fälle aus F03 trägt der Slice, der ihren Worker baut — für `EVENT_DELIVERY`
  [slice-711](slice-711-zustellung-im-prozess-ohne-messaging-adapter-bauen.md), für den Quellenlauf
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md), für den Schlüsselabgleich
  [slice-280](../in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md), für den
  Pseudonymisierungslauf [slice-739](slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md).
  Messbefehl des Bestands: `git grep -ln 'runDue(' -- '*/adapter/driving/*.kt'` nennt allein die drei Worker oben. Ohne
  Worker gibt es keinen Ort, an dem der Fall den Fehler beobachtet; die Regel steht für sie in `SPEC-486` Nr. 5.
- Eine Zählung für Arbeiten ohne Zählung — in F03 verworfen (neue Felder in mehreren Speichern, der Defekt bliebe).

Abweichung von der Fall-Liste in F03: Der Fall „`EVENT_DELIVERY` angehalten, `RECALCULATION` läuft weiter“ läuft hier
mit `RULE_ACTIVATION` im selben Worker; die Fälle zum Abgleich des Schlüsselbestands und zum Beginn eines Quellenlaufs
gehen an die Slices im Ausschluss oben.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `VirtualMachineError`: Ein `OutOfMemoryError` aus `runDue` in jedem der drei Worker ruft `onFatal` genau einmal,
      danach läuft kein Faden des Workers und er nimmt keine Einheit mehr an; ohne Rückruf endet allein der Worker. Die
      Basiskomposition der Referenzanwendung reicht einen Rückruf, der `Runtime.halt(1)` ruft, hinter einer
      austauschbaren Stelle, die der Fall beobachtet. Zu
      [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- [ ] Anderer `Error`: `LinkageError` bei `RECALCULATION` und bei `PROVISIONING_ORDER`: neuer Faden, der Auftrag endet
      nach seiner Zählung (`MAX_RECALC_ATTEMPTS` bzw. Zählung des Auftrags); bei `RULE_ACTIVATION`, `EVENT_PROCESSING`,
      einem `BRANCH`-Schritt und bei `PROCESS_WAKE`: Arbeit im Replikat angehalten, kein zweiter Aufruf der Einheit,
      `blf.work.halted` nennt die Arbeit mit 1, die übrigen Arbeiten desselben Workers laufen weiter. Logzeile mit
      `operation` und `error` (`ERROR`, `VIRTUAL_MACHINE_ERROR`) ohne Typ, Nachricht und Stapel. Rot unter „Faden ohne
      Zählung neu starten“, „Einheit ohne Zählung fortsetzen“ und „Typ des Fehlers im Log“, je in einem eigenen
      Arbeitsbaum (`AGENTS.md` §6).
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach
      dem letzten Merge von `main` in den Zweig.
- [ ] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); der Diff ändert die Basiskomposition
      unter `referenzanwendung/`, ein Auslöser nach `SPEC-542` Anm. 10 Nr. 7, und die Closure fährt die E2E-Targets
      nach Nr. 1 dort.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update: Die Betreiberanleitung nennt `blf.work.halted`, `iam.work.halted` und den Neustart des Replikats
      durch die Überwachung des Betreibers.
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
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; `SPEC-486` Nr. 5 und `SPEC-531` Nr. 5 stehen |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/adapter/driving/RecalculationWorker.kt` | update | Behandlung je Fehlerart und Arbeit, Rückruf, Anhalten je Arbeit |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/adapter/driving/ProcessWorker.kt` | update | dasselbe; `PROCESS_STEP` mit Zählung, `BRANCH` und `PROCESS_WAKE` ohne |
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/adapter/driving/ProvisioningWorker.kt` | update | dasselbe; `iam.work.halted` |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | Rückruf `onFatal` mit `Runtime.halt(1)` |
| `blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationWorkerTest.kt` | update | Fälle aus §2 zu `RULE_ACTIVATION`, `RECALCULATION` und `EVENT_PROCESSING` |
| `blf/core/blf-process/src/test/kotlin/io/github/pt9912/openiam/blf/process/adapter/driving/ProcessWorkerTest.kt` | update | Fälle aus §2 zu `BRANCH` und `PROCESS_WAKE` |
| Testquelle des `ProvisioningWorker` in `open-iam-provisioning` | neu | Fälle aus §2 zu `PROVISIONING_ORDER` |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/BasiskompositionTest.kt` | update | Rückruf der Komposition |
| Betreiberanleitung unter `docs/user/`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Metriken und Neustart; Matrix; Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Zustandsraum der Fälle: Fehlerart (`VirtualMachineError` · anderer `Error`) × Einheit (mit Zählung · ohne Zählung) ×
  Worker (drei) × Rückruf (gereicht · fehlt, nur bei `VirtualMachineError`). Vor dem Code nennt §3 die Matrix mit
  Erwartung und Mutation je Zelle und die Satztabelle zu `SPEC-486` Nr. 5 a) bis d).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-777](slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md)
und [slice-745](slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md) liegen in `done/`: slice-777 ändert mit
[slice-775](../in-progress/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) dieselben drei Worker und
legt die Wartezeit nach einem gescheiterten Aufruf fest, slice-745 bringt einen weiteren Worker. slice-735 liegt in
`done/` (erfüllt), weil er `EVENT_PROCESSING` in denselben Worker bringt.
[slice-290](slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md) ist kein Vorgänger: Er ändert keinen
Worker. Kein Slice in `in-progress/` ändert einen der Worker oder die Basiskomposition (Ort: die Pläne in
`in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Rückruf verlangt eine Änderung an einem Port in `blf-api`
  oder `open-iam-api`; F03 legt ihn als Parameter des Workers fest, eine Port-Änderung geht in einen eigenen Slice
  davor.
- `in-progress` → `open` (blockiert): Eine Arbeit eines der drei Worker hat weder eine Zählung nach `SPEC-486` Nr. 5 b)
  noch eine Nennung in c); dann folgt eine Festlegung vor dem Bau.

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

- Für den Abgleich des Schlüsselbestands plant heute kein Slice einen Worker; seine Fälle aus F03 haben damit keinen
  Träger. — **Ausgang:** bei Closure; bis dahin steht es im Bericht der Einsortierung.
- Ein Fall mit `OutOfMemoryError` stört die JVM des Testlaufs, wenn er den Fehler wirklich auslöst statt ihn zu werfen.
  — **Ausgang:** bei Closure.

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
`BEO-ALL/tragende-stelle-ohne-fall` — jede Zelle der Matrix in §3 trägt eine Mutation.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
