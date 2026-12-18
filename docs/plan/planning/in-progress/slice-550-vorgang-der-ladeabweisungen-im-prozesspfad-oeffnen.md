# Slice slice-550: Vorgang der Ladeabweisungen im Prozesspfad öffnen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse).

**Berührte Spec-Stellen:** `SPEC-041` i) · `SPEC-401` Nr. 3 e) (1) und (3) · `SPEC-441` Nr. 2 a) und b) ·
`SPEC-386` Nr. 5.

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-550`

**Autor:** Claude (Planner). **Datum:** 2026-12-18.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Im Prozesspfad vergibt allein die eigene Prüfung beim Laden Stand und Ereignis eines Ladevorgangs, wie an den
Fangstellen, die
[slice-531](../done/slice-531-stand-und-code-fremder-ausnahmen-an-den-fangstellen-ausserhalb-des-ladens.md)
geschlossen hat. Zwei Lücken bleiben dort benannt:

- a) **Markierungen ohne Vorgang.** `ProcessKernel` ruft die Befehle eines Prozesses außerhalb eines Vorgangs von
  `LoadRejections.within`. Die Markierungen in `ObjectProcessRelationCommands` (`guard.open` und die Quellen in
  `prepareRelation`) vermerken deshalb nichts; ohne sie bleiben `blf-engine`, `blf-process` und `blf-testing` grün
  (slice-531 §3, letzte Zeile der Mutationen und „Grenzen des Wegs“). `ProcessKernel` öffnet den Vorgang um die
  Befehle und Auswertungen eines Schritts, und ein Fall wird rot, wenn die Markierung an `guard.open` fehlt.
- b) **Fremde Ladeabweisung aus einem Befehl (P2).** Eine `RejectedRulePackageLoad` aus einem anderen Vertrag im
  Befehl, etwa `ObjectStore.typeOf`, verlässt den Befehl heute mit ihrem Stand, und `ProcessKernel` auditiert sie als
  Ladeabweisung (Verifikation von slice-531, V-3). Mit dem Vorgang aus a) gibt `ProcessKernel` allein einer vermerkten
  Abweisung Stand und Ereignis; eine fremde folgt `SPEC-401` Nr. 3 e) (3) als gescheiterter Versuch nach `retryPolicy`
  ohne Stand.
- c) **Bindung des Vermerks an den Faden.** Der Vermerk gilt im Faden des Vorgangs. `SPEC-441` Nr. 2 b) lässt
  Transaktionen auch in einer Coroutine zu; wechselt ein Ladevertrag den Faden, verliert eine eigene Abweisung ihren
  Vermerk und damit ihr Ladeaudit, und das Negative von
  [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) bricht
  (Entscheidung des Architects in slice-531 §3, „Ort von `LoadRejections`“). Heute ruft keine Hauptquelle unter `blf/`
  eine `suspend`-Funktion oder eine Coroutine. Der Slice macht den Eintritt dieser Bedingung beobachtbar, statt ihn
  dem Review eines späteren Slice zu überlassen.

Herkunft: Closure von
[slice-531](../done/slice-531-stand-und-code-fremder-ausnahmen-an-den-fangstellen-ausserhalb-des-ladens.md),
Nachschau der Verifikation N-1 (a) und b)) und Entscheidung des Architects in §3 (c)).

**Zustandsraum:** Je Pfad im Kern (Befehl in `executeCommand`, Auswertung in `evaluate`) die Quelle der Ausnahme mit
zwei Ständen, eigener Ladevertrag im Befehl (`catalog.activeModel`, `guard.open`, Quellen in `prepareRelation`) oder
anderer Vertrag im Befehl (`ObjectStore`, `ObjectStoreReads`). Dazu je Quelle die Typen `RejectedRulePackageLoad`,
`RejectedModelLoad`, `BlfException` mit `RULE_PACKAGE_INTEGRITY_FAILED` und `IllegalArgumentException`. Für c) der
Faden des Ladevertrags mit zwei Ständen, gleich dem Faden des Vorgangs oder ein anderer.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `FINAL_CODES` und eine `BlfException(OWN_ADVANTAGE_REJECTED)` aus einem Handler (`SPEC-401` Nr. 3 e) (3)): Das trägt
  [slice-530](../open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md) als Punkt c). Beide Slices
  ändern
  `ProcessKernel.kt`; der Start-Trigger in §4 hält sie nacheinander.
- Die Fangstellen außerhalb des Prozesspfads: Sie hat slice-531 mit Fall und Mutation geschlossen.
- Ein Vermerk, der eine Coroutine überdauert (etwa als Kontext-Element): Heute läuft keine; c) macht den Eintritt
  sichtbar. Ein solcher Vermerk ist eine Entscheidung des Slice, der die erste Coroutine einführt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Vorgang im Prozesspfad (a)).** `ProcessKernel` öffnet `LoadRejections.within` um Befehl und Auswertung eines
      Schritts. Fall zu
      [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete): Eine
      eigene Abweisung aus `guard.open` in `ObjectProcessRelationCommands` steht mit Stand und Ereignis `LOADED` im
      Audit (`SPEC-041` i)). Die Mutation „`guard.open` ohne `LoadRejections.model`“ ist rot, ebenso je eine Mutation
      der Quellen in `prepareRelation`.
- [ ] **Fremde Ausnahme aus einem Befehl (b)).** Fälle je Zelle der Matrix in §3: Eine fremde Ausnahme aus einem
      Befehl trägt keinen Stand, erzeugt kein Ereignis eines Ladevorgangs und folgt `SPEC-401` Nr. 3 e) (3); die eigene
      Abweisung bleibt mit Stand und Ereignis die Kontrolle. Nennt die Spezifikation den Ausgang einer Zelle nicht,
      entscheidet der Architect vor dem Code.
- [ ] **Faden (c)).** Eine Prüfung wird rot, sobald eine Hauptquelle unter `blf/` eine `suspend`-Funktion oder
      `kotlinx.coroutines` nutzt, solange `LoadRejections` an den Faden gebunden ist; die Probe mit einer eingefügten
      `suspend`-Funktion ist rot und steht mit Commit in §3. Die Form (Regel von a-check mit Beispiel nach
      [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) oder Fall) entscheidet der
      Architect vor dem Code.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 trägt vor dem ersten Fall die Matrix aus §1 mit Erwartung und Spec-Stelle und jeden
      Satz von `SPEC-041` i), `SPEC-401` Nr. 3 e) (1) und (3) und `SPEC-441` Nr. 2 a) und b) mit Fall, Probe mit
      Träger oder Ausnahme mit Grund.
- [ ] Mutationen auf committetem Stand in einer Wegwerfkopie (`AGENTS.md` §6), je Zelle und Markierung, mit dem Fall,
      der rot wird, in §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt seine Kennungen als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Reihenfolge: erst die Entscheidungen des Architects zu b), wo die Spezifikation schweigt, und zur Form von c), dann
Matrix und Satztabelle hier, dann Code. Die Entscheidung zu c) kann Zeilen streichen oder ergänzen; das ist eine
Planänderung vor dem Code.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-process/src/main/` (`ProcessKernel`) | update | Vorgang um Befehl und Auswertung; Stand und Ereignis allein für eine vermerkte Abweisung (a), b)) |
| `blf/core/blf-engine/src/main/` (`ObjectProcessRelationCommands`) | unverändert | Die Markierungen werden mit dem Vorgang wirksam; geprüft, nicht geändert |
| `blf/domain/blf-model/src/main/` (`LoadRejections`) | update, allein KDoc | Faden des Vermerks und die Prüfung aus c) |
| `.a-check.yml`, `tools/repo/architecture/beispiele/` | update, falls der Architect die Regel wählt | Prüfung aus c) mit Beispiel nach [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) |
| `blf/core/blf-process/src/test/` (`ProcessKernelTest`), `blf/core/blf-engine/src/test/` (`ObjectProcessRelationCommandsTest`), `blf/testing/blf-testing/src/test/` | update | Fälle der Matrix nach dem Negative von [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) |
| `spec/specification.md` | update, nur nach Entscheidung des Architects | Ausgang einer Zelle aus b), wo `SPEC-401` Nr. 3 e) (3) ihn nicht nennt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`) |
| `stempel/` | update | Stempel, die `make gates` und `make integration-test` schreiben (`AGENTS.md` §3.8) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-531 liegt in `done/`, und
[slice-530](../open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md) liegt nicht in
`in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Architect muss für mehr als zwei Zellen aus b) den
  Ausgang erst festlegen. Dann trägt ein eigener Slice c), und dieser behält a) und b).
- `in-progress` → `open` (blockiert): slice-530 geht nach `in-progress/`; dieser Slice wartet auf dessen Closure.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz verankert Review
und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Vorgang um den ganzen Schritt schließt die Auswertung und die Befehle ein; eine Ladeabweisung aus
  `stepSource { definition(...) }` (Laden des Prozessstands) muss vermerkt bleiben, sonst verliert sie ihr Ladeaudit.
  Die Matrix in §3 führt diese Quelle als Kontrolle.
- Wählt der Architect für c) eine Regel von a-check, ändert der Diff `.a-check.yml` und Beispiele unter `tools/repo/`;
  das kann ein Auslöser nach `SPEC-542` Anm. 10 Nr. 7 sein, und die Closure fährt dann die E2E-Targets.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt `blf-process`,
`blf-engine`, `blf-model` und gegebenenfalls die Konfiguration von a-check.

**Vorgelagert — offene Beobachtungen sichten:** Register beim Anlegen am 2026-12-18 gesichtet. Treffer:
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` (3× mit slice-531), dieselbe Klasse im Prozesspfad;
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — die Mutationen der Markierungen in §2. Beim Start erneut zu
sichten.

Alle berührten Sub-Areas GF.
