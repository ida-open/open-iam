# Slice slice-762: Fremde Zeilen in der Policy verwerfen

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
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)

**Berührte Spec-Stellen:** `SPEC-300` Nr. 5 und Nr. 6 · `SPEC-388` Nr. 1 · `SPEC-385` Nr. 4 a), Nr. 5 und Nr. 6 ·
`SPEC-441` Nr. 1 a) und b) — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-762.

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Liefert die Lesesicht der Policy eine Zeile eines anderen Mandanten oder eine vertragswidrige Seite, entsteht
daraus kein Recht.

**Herkunft:** Befund F-3 des [Planreviews zu slice-434](../../../reviews/2026-12-25-slice-434-plan-review.md).
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) verwirft solche
Zeilen auf den Objektpfaden; hier folgt die Policy.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-762-plan-review.md), F-1): Die
Neuberechnung trägt [slice-783](../open/slice-783-fremde-zeilen-in-der-neuberechnung-verwerfen.md).

**Ist, gelesen am 2026-12-25:** `ModelPath` und `ModelEvaluation` in `blf-policy` lesen Objekte und Beziehungen der
Lesesicht, ohne ihren Mandanten zu prüfen; ebenso die Anwesenheitsprüfung in `ModelRightsChangeGuard`. `ModelPath` liest
keine Zwischenobjekte. Den Vergleich danach schützt
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) in
`MutationReadView`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Objektpfade und keine Änderung an `MutationReadView` —
  [slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md).
- Keine Anzahl, die der Adapter bildet (`count` der Lesesicht) und keine Gleichheitsformen (`equalityForms`) — sie
  tragen keinen Mandanten, Grenze in `SPEC-300` Nr. 5; die Isolationsfälle halten sie.
- Keine Leser von `RecalculationStore` — [slice-783](../open/slice-783-fremde-zeilen-in-der-neuberechnung-verwerfen.md);
  er wartet auf [slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md).
- Kein `restrictedToReadable` und keine Prüfwerte — die Slices, die diese Ports bauen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Mandant:** Die Entscheidung und die Prüfung auf Vorteile folgen keiner fremden Beziehung und verwenden kein
      fremdes Objekt (P1 bis P7, Q4).
- [ ] **Vertrag der Sicht:** Eine vertragswidrige Seite ergibt `POLICY_UNAVAILABLE`; Zeitgrenze und Prüffall wirken wie
      zuvor (P8, P9).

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
| `blf/core/blf-policy/src/main/` (neu `CheckedPolicyView.kt`; `TenantModelPolicy.kt`, `ModelRightsChangeGuard.kt`, `MutationModelComparison.kt`) | neu / update | Eine Hülle vor der Lesesicht verwirft fremde Objekte und Beziehungen, liest die Seite weiter und prüft jede Seite; `MutationModelComparison` meldet ein erreichtes Objekt, dessen Attribut es braucht und das in beiden Bildern fehlt |
| `blf/core/blf-policy/src/test/` | update / neu | Fälle zur Matrix mit einem Double, das die fremde Zeile einstreut |
| `harness/sensors/test.md` | update | Sensor-Beschreibung der neuen Fälle |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix; Stempel aus den Läufen |

**Zustandsraum:** Weg (Kennung, Seite) × Zeile (eigene, fremde, vertragswidrige) × Stelle in der Seite (allein,
gemischt, volle Seite fremder Zeilen).

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P1 | die einzige Beziehung eines Wegs ist fremd; daneben ein Weg mit eigener | der erste Weg gibt kein Recht, der zweite schon | Unit | fremde Beziehung verfolgt |
| P2 | Entscheidung über einen Weg aus zwei eigenen Beziehungen; das Zwischenobjekt ist a) fremd, b) nicht vorhanden; je mit einer Erlaubnis und einem Verbot über den Weg | wie mit vorhandenem Zwischenobjekt: Das Verbot trifft zu, die Erlaubnis auch; das Zwischenobjekt wird nicht gelesen | Unit | Weg endet am fehlenden Zwischenobjekt: Das Verbot läuft leer |
| P3 | Lesesicht liefert zur Kennung von Subjekt, Ressource bzw. Ziel ein fremdes Objekt | Entscheidung wie bei einer unbenutzten Kennung, nie `ALLOW` | Unit | je Lesung: Objekt verwendet |
| P4 | volle erste Seite allein aus fremden Beziehungen, danach eine eigene, die ein Verbot trägt | das Verbot trifft zu | Unit | gekürzte Seite gilt als Ende; fremde Zeile zählt gegen den Aufwand |
| P5 | Prüfung auf Vorteile mit fremder Beziehung; Bestand aus slice-434, sobald er auf `main` liegt | gleicher Ausgang wie ohne sie | Unit | fremde Beziehung zählt als Vorteil |
| P6 | Prüfung auf Vorteile: Eine geänderte Beziehung erreicht über einen Weg ein Objekt, dessen Attribut die Bedingung der Regel als `resource.*` oder `target.*` liest; es ist a) fremd, b) weder vorher noch nachher vorhanden; Gegenprobe: in derselben Änderung angelegt bzw. gelöscht | a) und b) `POLICY_UNAVAILABLE`, auditiert, nichts geschrieben, bei a) ein Logeintrag nach Q4; Gegenprobe: Ausgang nach `SPEC-386` Nr. 4, kein Ausfall | Unit | Attribut gilt als fehlender Wert: Der Befehl gelingt; angelegtes Objekt gilt als Verstoß |
| P7 | Prüfung auf Vorteile: Die Sicht liefert zu einem Objekt mit Vorherbild bzw. zu einem Ende einer geplanten Beziehung ein fremdes Objekt; Gegenprobe: unbenutzte Kennung; im Delta angelegtes Ende | `POLICY_UNAVAILABLE`, bei der unbenutzten Kennung ebenso; angelegtes Ende: Ausgang des Vergleichs | Unit | fremdes Objekt zählt als vorhanden |
| P8 | a) `BudgetedPolicyReadView`, deren Lesung die Zeitgrenze überschreitet, bei der Entscheidung; b) Prüffall, der zwei Pseudonyme gleicher und verschiedener Textform vergleicht | a) `POLICY_UNAVAILABLE` nach der Zeitgrenze; b) wahr und falsch wie zuvor | Unit | Hülle ohne Zeitgrenze; Hülle verbirgt den Prüffall: Ergebnis unbestimmt |
| P9 | Entscheidung über einen Weg: Seite mit doppelter Kennung; mehr als `limit` Zeilen; falsche Ordnung; Beziehung anderer Art oder an anderem Knoten; Objekt mit anderer Kennung | je `POLICY_UNAVAILABLE`; ein Logeintrag ohne Werte und Kennungen | Unit | Seite wird verwendet; je Verstoß nicht geprüft |
| P10 | Entscheidung über eine `BudgetedPolicyReadView` innerhalb der Frist: a) die einzige Beziehung des Wegs ist fremd; b) die Seite nennt eine Kennung doppelt | a) kein Recht, ein Logeintrag; b) `POLICY_UNAVAILABLE`, ein Logeintrag | Unit | Hülle fehlt allein im Zweig mit Zeitgrenze |
| Q4 | Log zu P1, P3, P6 a), P7, P9 und P10 | je Verstoß ein Eintrag ohne Kennung, Wert und Mandant | Unit | Eintrag fehlt; Kennung im Text |

**Eine Stelle:** Eine Hülle in `blf-policy` steht vor jeder Sicht, die `TenantModelPolicy` und
`ModelRightsChangeGuard` erhalten. Sie verwirft fremde Objekte und Beziehungen, liest die Seite hinter ihnen weiter
und prüft jede Seite nach `SPEC-441` Nr. 1 a). Die Zeitgrenze einer `BudgetedPolicyReadView` umschließt sie; eine
`CaseFormView` bleibt als solche erkennbar. Verworfene Zeilen zählen nicht gegen den Aufwand.

**Bauform der Hülle** (Start, 2026-12-25): `MutationReadView` aus `blf-engine` mit leerem Delta. Sie verwirft, liest
weiter, prüft jede Seite und meldet `POLICY_UNAVAILABLE` samt Logeintrag schon nach den Regeln von
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md); `blf-policy` nutzt sie
bereits, und die Regeln stehen so an einer Stelle. Die Policy setzt sie an zwei Stellen:
`TenantModelPolicy.decideForAuthorization` und `ModelRightsChangeGuard.open`. Die Zeitgrenze setzt weiter die gelieferte
Sicht. Eine `CaseFormView` geht unverändert durch, und `checkCandidate` wertet den Prüffall ohne die Hülle aus: Er liest
allein Angaben des Pakets. `TenantModelPolicy.evaluate` und `ModelEvaluation.kt` ändern sich nicht; ihre gebaute Form
hält `make process-proof-check`.

**Beim Start gemessen:** Die Aufrufertabelle unten stimmt mit dem Stand `246869a59` überein. In der Prüfung auf Vorteile
liegen nun zwei Prüfungen hintereinander; die Mutation zu P5 hebt deshalb das Verwerfen in `StoreAnswers.own` auf. Zu P6
hält `blf-policy` das Ergebnis `POLICY_UNAVAILABLE`; dass die Engine ein solches Ergebnis der Prüfung abweist,
auditiert und nichts schreibt, hält `ObjectMutationRightsOrderTest` in `blf-engine`. Ein berechnetes Attribut eines
fehlenden Objekts weist schon die Vorschau ab (`MissingInput`); P6 schließt die gespeicherten Attribute.
`BEO-ALL/benannt-statt-gebaut-ohne-traeger`: gesichtet, keine Zelle ohne Fall.

**Nach der Verifikation** ([Bericht](../../../reviews/2026-12-25-slice-762-verifikation.md), V-1): P10 hält den Zweig
mit Zeitgrenze in `decideForAuthorization`. `ModelRightsChangeGuard` hat keinen zweiten Zweig: `open` umhüllt jede Sicht
unbedingt, und jede Lesung der Prüfung geht von dort aus; P7 hält das.

**Ergebnis der Mutationen** (Wegwerfkopie; Hülle fehlt in der Entscheidung, P3, P4 und P8 auf `2b3da9efa`, die übrigen
auf `6bc4e44f7`; dazwischen ändert sich im Quelltext allein `TenantModelPolicy.kt`; P10 auf `0090f1090`,
a und b einzeln): Jede hat mindestens einen Fall rot gemacht. Fälle in `ForeignRowsDecisionTest` (P1 bis P4, P8 bis P10)
und `ForeignRowsGuardTest` (P5 bis P7).

| Zelle | Rote Mutationen |
|---|---|
| P1, P5 | fremde Zeile verwendet; Hülle fehlt in der Entscheidung |
| P2 | Weg endet am fehlenden Zwischenobjekt |
| P3 | je ungeprüft: Subjekt, Ressource, Ziel |
| P4 | gekürzte Seite gilt als Ende; fremde Zeile zählt zum Aufwand |
| P6 | fehlendes Objekt bzw. fehlendes Ziel gilt als fehlender Wert; angelegte Ressource bzw. angelegtes Ziel ist Verstoß; Identität ohne Objekt ist Verstoß (Bestandsfall in `MutationModelComparisonTest`) |
| P7 | Hülle fehlt im Guard; Anwesenheit nicht verlangt |
| P8 | Hülle verbirgt die Zeitgrenze; Prüffall läuft durch die Hülle; Hülle verbirgt eine `CaseFormView` (Bestandsfall in `ModelExpressionValuesTest`) |
| P9 | je nicht geprüft: mehr als `limit`, doppelte Kennung, Ordnung, Art, Knoten, Kennung und Typ des Objekts |
| P10 | Hülle fehlt allein im Zweig mit Zeitgrenze |
| Q4 | Eintrag zur fremden Zeile bzw. zur vertragswidrigen Antwort fehlt; Mandant im Eintrag |

**Aufrufer von `PolicyReadView` in `blf-policy`** (Suche am 2026-12-25; beim Start zu wiederholen):

| Aufrufer | Ausgang |
|---|---|
| `ModelEvaluation.kt`: `find` für Subjekt, Ressource und Ziel | P3 |
| `ModelEvaluation.kt`, `PseudonymEquality.kt`: `equalityForms` | Ausnahme: Formen tragen keinen Mandanten (§1); Gleichheit im Prüffall: P8 b) |
| `ModelPath.kt`: `relations` | P1, P2, P4, P9 |
| `ModelPath.kt` und `ModelRightsChangeGuard.kt` (`reachesIdentity`): `count` | Ausnahme: Anzahl (§1) |
| `TenantModelPolicy.kt`: `decide`, `decideBatch`, `decideForAuthorization` mit Zeitgrenze | P1 bis P4, P8 a), P9, P10 |
| `ModelRightsChangeGuard.kt`: `requirePresent` | P7 |
| `ModelRightsChangeGuard.kt`: `subjectMatches` (`find`) und die zwei `MutationReadView` | P5, P6; das Verwerfen dahinter: Bestand aus slice-434 |
| `MutationModelComparison.kt`: `attribute` (`find`), `existing` (`relations`), `withAccess` | P6; P5 |
| `UnknownCauseSearch.kt`: `page`, Wege über `ModelPath` | P5: Seite und Wege laufen über `MutationReadView`; Bestand aus slice-434 |
| `ModelCaseReader.kt`, `ModelCaseState.kt` | Ausnahme: Der Prüffall liest allein Angaben des Pakets; P8 b) hält seine Erkennung |
| `EffectiveRoleSource`, `PlannedRelationSource`, `PrincipalIdentity`, `CatalogView` (keine `PolicyReadView`, ebenso von außen gelesen) | Ausnahme: Die Antworten tragen keinen Mandanten (`SPEC-300` Nr. 5, Grenze); die Isolationsfälle halten sie |
| `GrantPolicy.kt` | Ausnahme: liest die Sicht nicht |
| `TenantModelPolicy.kt`: `decideInstallation` | Ausnahme: liest die Sicht nicht |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-300` Nr. 5: verwerfen, bevor etwas entsteht | P1 bis P7, P10 |
| Nr. 5: Bestand, Seite und Cursor | P4 |
| Nr. 5: Log | Q4 |
| Nr. 5: Grenze | Ausnahme: nicht erkennbar (§1) |
| Nr. 6: Antwort wie für eine unbenutzte Kennung | P3, P7 |
| `SPEC-441` Nr. 1 b) | P2, P6 |
| `SPEC-441` Nr. 1 a): vertragswidrige Antwort bei einer Entscheidung | P9; Prüfung auf Vorteile: slice-434 |
| `SPEC-388` Nr. 1 a): Vorherbild und Enden liegen in der Mandantensicht | P7 |
| `SPEC-385` Nr. 4 a) und Nr. 6: Prüffall, Zeitgrenze | P8 |
| DoD Mandant / Vertrag der Sicht | P1 bis P7, P10 a), Q4 / P8, P9, P10 b) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` ändert den Hauptquelltext von `blf-policy` (Ort: die
Pläne in `in-progress/`). `SPEC-441` Nr. 1 b) steht auf `main`. Der Nutzer hat den Bau nach Angabe des Koordinators am
2026-12-25 freigegeben, sobald ein Platz für den Lauf frei ist.
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) ist kein
Vorgänger: Er ändert `blf-policy` nicht, und die Hülle steht vor `MutationReadView`; die Regeln des Verwerfens sind in
beiden dieselben. Das [Planreview](../../../reviews/2026-12-25-slice-762-plan-review.md) ist eingearbeitet.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): P9 geht als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Eine Zeile trägt an einer genannten Lesung keinen Mandanten; der Architect
  entscheidet, ob der Port ihn liefert.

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

- **Aufwand:** Das Weiterlesen hinter fremden Zeilen kostet Lesungen; bei einem fehlerhaften Adapter kann die Policy an
  ihre Zeitgrenze stoßen und verweigert dann. Folgt auf eine fremde Zeile eine volle Seite, liest `MutationReadView`
  bis zu doppelt so viele Zeilen und schreibt je Antwort mit fremder Zeile einen Logeintrag; ohne fremde Zeile bleibt
  die Zahl der Aufrufe gleich (Probe im [Review](../../../reviews/2026-12-25-slice-762-review.md), F-2). —
  **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-policy`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`.

Alle berührten Sub-Areas GF.
