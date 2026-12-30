# Slice slice-789: Stände der Vorschau und des Modells im Audit nennen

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
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)

**Berührte Spec-Stellen:** `SPEC-123` („Ausgewertete Regeln“) · `SPEC-309` Nr. 3 h) · `SPEC-386` Nr. 4 f) ·
`SPEC-388` Nr. 1 a) und d) · `SPEC-404` Nr. 7 · `SPEC-304` Nr. 1 · `SPEC-386` Nr. 9 a) · `SPEC-542` Anm. 10 Nr. 7
— gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-789)

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Das Audit einer Änderung nennt jede Regel und jedes Berechtigungsmodell, nach denen das Framework auf eigene
Vorteile geprüft hat, auch wenn es die Änderung abweist.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-303-plan-review.md), F-2): aus
[slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md).
Dafür ändern sich zwei Port-Verträge.

**Weg:** Die Vorschau sammelt je Attribut über die Bilder eines Aufrufs. Der Wächter ergänzt das angewandte Modell.
Die Aufrufer übernehmen die Angaben der Antwort in die Ereignisse.

**Entscheidung des Architects** (`SPEC-388` Nr. 1 a) und d), `SPEC-404` Nr. 7, `SPEC-123` a)): `evaluations[]` steht an
jeder Form von `PreviewResult` und an beiden Formen von `RightsCheck`, dort samt Modell. Je Änderung und berechnetem
Attribut entsteht ein Eintrag, nicht je Objekt. Bei `ASSIGN_ROLE` entsteht keiner: Die Schranke vergleicht dort die
Person selbst ([Planreview](../../../reviews/2026-12-25-slice-789-plan-review.md), F-1).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine `EVALUATE_RULE` der Instanz in `evaluations` —
  [slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md).
- Keine Funktionstrennungsregeln in `evaluations` —
  [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md).
- Kein Eintrag bei `ASSIGN_ROLE`: Dort entscheidet kein Modell (`SPEC-309` Nr. 3 h)).
- Keine Stände von `DerivedEffectGuard` —
  [slice-523](../open/slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md) baut ihn.
- Keine `effects` und kein Decision Trace nach außen —
  [slice-304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Prüfung:** Vorschau und Wächter nennen ihre ausgewerteten Stände, auch bei Abweisung und Abbruch (V1 bis V3,
      V7).
- [ ] **Ereignis:** Objektbefehl, `END_ASSIGNMENT` und Neuberechnung nehmen sie auf (V1, V3, V5, V6).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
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
| `CalculatedValuePreview.kt`, `RightsChangeGuard.kt` (`blf-api`), `tools/repo/ports/signaturstand.txt` | update | `evaluations` ohne Vorgabewert, auch an `MissingInput`, `LimitExceeded` und `TimedOut` |
| `RuleGraphCalculationPreview.kt` (`blf-engine`) | update | `PreviewRule` nennt seinen Stand; Sammlung über alle Bilder |
| `ModelRightsChangeGuard.kt` (`blf-policy`) | update | Sammlung außerhalb von `outcome`, damit eine Ausnahme sie nicht verliert |
| `EvaluatedStands.kt`, `ObjectMutationRights.kt` (`blf-engine`) | update | Einträge der Antwort statt Ableitung aus Code und Handelnden; Einträge der Vorschau als Liste |
| `RecalculationPreparation.kt`, `RecalculationRightCheck.kt`, `RecalculationRunner.kt`, `ObjectWriteBack.kt` (`blf-engine`) | update | V6 |
| `AssignmentGate.kt` (`open-iam-access`) | update | V5 |
| `CalculatedValuePreviewContract.kt`, `RightsChangeGuardContract.kt`, `RightsChangeGuardUnknownCases.kt`, `MemoryPreview.kt`, `MemoryRightsGuard.kt`, `MemoryPolicySystem.kt`, `PolicyViolationTest.kt`, `ModelRightsGuardContractTest.kt`, `ModelRightsGuardWorld.kt` (`blf-testing`) | update | V7, Doubles |
| `ProcessValidationTest.kt`, `ProcessValidationFixture.kt` | update | V1 Einträge im Ereignis des Prozesses |
| `RuleGraphPreviewContractTest.kt` | neu | V7 Vertrag der Engine an gebundenen Speicherdoubles |
| `ObjectMutationRightsOrderTest.kt` | update | Antworten vor und nach dem Anwenden des Modells (V3) |
| `RuleGraphCalculationPreviewTest.kt`, `GuardPreviewTest.kt`, `PendingValueRightsTest.kt` | update | V3 prüft die bis zum Zeitablauf oder Lesefehler ausgewerteten Stände und die Abweisung |
| `ValidierungDurchstichTest.kt` in der Referenzanwendung | update | V1 an den beiden Befehlswegen |
| `BlockBaselineWorld.kt`, `RecalculationBlockJobsTest.kt`, `RecalculationRunnerClaimTest.kt`, `AssignmentGateTest.kt`, `RightsChangeGuardTest.kt` | update | V5 und V6, auch beim unveränderten Vermerk |
| `ObjectWriteBackTest.kt` und Testdateien, die `RightsCheck` oder `PreviewResult` bilden | update | dieselbe Ursache: neues Feld |
| `docs/user/betrieb-audit.md`, `docs/user/regelpakete.md`, `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Anleitung, Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Abgleich vor dem Bau am 30.12.2026.** Beide Lieferpunkte betreffen die Herkunft im Audit. Die in §1
ausgenommenen Prüfungen bleiben außerhalb beider Punkte. Der Kontext aus slice-303 trägt die Regelschritte
bereits an `AssignmentGate.event`. Das Beenden fügt die Stände der Prüfung dazu. Eine unbekannte Antwort ist
auch ein `Reject` mit fremdem Code. Die drei Aufrufer behandeln ihn als `POLICY_UNAVAILABLE`. Bei der
Neuberechnung wird dann die Transaktion abgebrochen (`SPEC-386` Nr. 9 a) (3)). Eine Abweisung beim unveränderten
Vermerk nach bloßem Öffnen nennt die Berechnung, kein Modell. Gelesen wurden auch `ARC-085`, `SPEC-401` Nr. 3 a)
und die Übergaben von slice-303 und slice-434.

**Ergänzung nach dem Review.** Die Ausnahme `PreviewUnavailable` übergibt dem Wächter beim Lesefehler
nach Beginn der Auswertung die bis dahin erfassten Stände. Die vier Antworten der Vorschau bleiben gleich.
`TransactionFailed`, `ScopeViolation` und `Error` erreichen weiterhin den Aufrufer.

**Benannt statt gebaut** (Grenzen und Gegenfälle aus dem Bezug, keine Zusagen der Lieferpunkte).

- Governance und Audit. Außerhalb liegen Ausblenden, Verweigern und fehlende Lese- oder Schreibfestlegungen,
  fehlendes Schreibrecht, Archiv, Aufbewahrung und beide Fristen samt fehlender Angabe, Append-only, Restore,
  Mandantentrennung, Audit gelöschter Mandanten, fremde und erhaltene Schlüssel, entscheidende Handlungen und
  deren Ausnahmen, dieselbe Person, Aufträge ohne Identitätsverwaltung, Selbstbenennung, gesperrte Vorlegende,
  nicht schreibbares Audit und andere Schreibwege.
- Framework. Versionskompatibilität, verbotene Abhängigkeiten, Initialisierung und Restore bleiben außerhalb.
  Die beiden Portänderungen vor dem ersten Release erfordern neue Konstruktorargumente.
- Katalog. Paketwechsel während der Auswertung, Entzug und Zurückschreiben trotz Validierung, Verbot berechneter
  Validierungseingaben, Kundencode und Adapterlogik bleiben wie in §3 von slice-303 außerhalb.
- V7 prüft die Angaben der Stände. Die abweichende Entscheidung über `onlyBy` in `RCG-CT-01` (f) trägt
  [slice-530](../open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md).
  Den Vertrag `RCG-CT-02` für unbekannte Urheber von Prozessbefehlen trägt
  [slice-354](../open/slice-354-entziehende-prozessbefehle-mit-unbekannten-urhebern-begrenzen.md).

**Matrix nach Klassen** (V4 trägt
[slice-523](../open/slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md)):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| V1 | Änderung einer Eingabe eines berechneten Attributs bei aktivem Modell, das es liest; drei betroffene Objekte, davon eines mit ruhender Beziehung; je Objektbefehl eines Principals und eines Prozesses | im Ereignis der Änderung genau ein Eintrag mit Stand und rechnender Regel und einer mit dem Modell; geordnet nach Paket und Version, neben den Validierungen | Unit, E2E | `evaluations` nennt allein Validierungen und Modell; ein Eintrag je Objekt oder Sicht |
| V2 | Vorschau mit Attributen aus zwei Paketen: eine Regel scheitert für ein Objekt, zwei desselben Pakets für jedes, eine rechnet mit fehlendem Wert; ein nicht ausgewähltes geht als Zwischenwert ein; ein ausgewähltes hat kein betroffenes Objekt; eines wird allein aus `baseline` gelesen | je ausgewertetem Attribut ein Eintrag; die überall gescheiterten zwei gleiche mit leeren `matchedRuleIds`; der Zwischenwert steht; die beiden letzten fehlen | Unit | gescheiterte Regel fehlt; gleiche Einträge zusammengelegt; ausgewähltes ohne Auswertung genannt; Zwischenwert fehlt |
| V3 | Lesefehler hinter einer erreichten Beziehung vor und nach der ersten Rechnung; fehlende Referenz im Nachherbild; Abweisung mit `OWN_ADVANTAGE_REJECTED`; Vorschau endet nach der ersten Auswertung mit `LimitExceeded`, `MissingInput` oder `TimedOut`; Lesefehler nach und vor dem Anwenden des Modells (`POLICY_UNAVAILABLE`) | Bei `TimedOut` weist die Prüfung mit `POLICY_UNAVAILABLE` ab. Das Ereignis `REJECTED` nennt die bis dahin ausgewerteten Stände; vor dem Anwenden kein Modell | Unit | Einträge allein bei `Allow`; je Abbruch ohne Einträge; Zeitablauf als bisheriger Wert; Modell bei jedem `POLICY_UNAVAILABLE` |
| V5 | `END_ASSIGNMENT` bei aktivem Modell, ausgeführt und abgewiesen; ohne aktives Modell; auslösende Person ohne Identität und kein `unknown`; Gegenprobe `ASSIGN_ROLE` bei aktivem Modell | die ersten zwei nennen das Modell; die übrigen drei nennen keines | Unit | Modell fehlt; genannt ohne Anwendung |
| V6 | Neuberechnung bei aktivem Modell mit Kennung vor dem Regelpaket: geschrieben; teilweise gehalten; ganz abgewiesen; mehrere Prüfungen in einem Auftrag; unveränderter Vermerk | jedes Ereignis nennt Regel und angewandtes Modell, das Modell einmal; auch das der Abweisung; unveränderter Vermerk ohne Prüfung allein die Regeln | Unit | Modell fehlt; ein Eintrag je Prüfung; Abweisung ohne Einträge; unsortierte Folge |
| V7 | Die ausgelieferte Umsetzung und das Double nennen die ausgewerteten Stände, auch bei `TimedOut` nach einer Auswertung der Vorschau. Ein eigener Wächter ohne Angabe zum Modell liefert eine leere Liste | Alle drei bestehen. Fehlt bei Zeitablauf ein ausgewerteter Stand oder nennt die Antwort einen nicht aktiven Stand, scheitert der Fall | Vertrag | Vergleich der ganzen Antwort; bei Zeitablauf nur die Antwortart prüfen; Feld ungeprüft |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-123` a): Bestimmung vor dem Schreiben, einmal je Änderung und Attribut | V1, V2 |
| ebenda: Modell der Prüfung auf eigene Vorteile, einmal je Änderung | V1, V5, V6 |
| ebenda: „in wie vielen Prüfungen“ | Ausnahme: [slice-523](../open/slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md) (V4) |
| ebenda: `EVALUATE_RULE`; Funktionstrennungsregeln | Ausnahme: [slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md); [slice-509](../open/slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) |
| `SPEC-123` c): abgewiesene Änderung | V3, V5, V6 |
| `SPEC-388` Nr. 1 a): `evaluations` an `Allow` und `Reject`; Übernahme; leere Liste zulässig | V1, V3; V5, V6; V7 |
| ebenda: unbekannte Antwort abgewiesen | V3, V5 und V6 mit fremdem Fehlercode |
| `SPEC-388` Nr. 1 d): je Attribut; Zwischenwert; gescheitert; Abbruch einschließlich `TimedOut` | V2; V3, V7 |
| `SPEC-404` Nr. 7 | Ausnahme: [slice-523](../open/slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md) |
| DoD Prüfung / Ereignis | V1 bis V3, V7 / V1, V3, V5, V6 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) liegt auf
`main`. Kein Slice in `in-progress/` nennt in §3 `RuleGraphCalculationPreview.kt`, `ModelRightsChangeGuard.kt`,
`ObjectMutationRights.kt`, `RecalculationRunner.kt` oder `AssignmentGate.kt` (Ort: die Pläne in `in-progress/`). Das
[Planreview](../../../reviews/2026-12-25-slice-789-plan-review.md) ist eingearbeitet, und der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-434.

**Berührung:** [slice-303](../done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md)
ist kein Vorgänger. Wer
als Zweiter auf `main` geht, führt in `AssignmentGate.kt` die Einträge des Kontexts und des Wächters zusammen, geordnet
nach `SPEC-123`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor `wave-004-kern` schließt, damit vor dem ersten Release.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Neuberechnung (V6) geht als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Eine Auswertung der Vorschau lässt sich keinem Stand zuordnen; der Architect
  entscheidet.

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

- Die Einträge vergrößern jedes Ereignis einer Änderung mit vielen berechneten Attributen — **Ausgang:** bei der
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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-engine`,
`blf-policy`, `open-iam-access`, das Testkit und die Durchstiche der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Am 30.12.2026 beim Start erneut im
[Register](../observations/README.md) geprüft wurden `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.
