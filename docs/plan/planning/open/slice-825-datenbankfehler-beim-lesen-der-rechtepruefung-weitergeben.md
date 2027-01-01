# Slice slice-825: Datenbankfehler beim Lesen der Rechteprüfung weitergeben

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md). Ihr Ziel in §1 nennt die ausgelieferte Policy als Teil des Kerns;
Wächter, Vorschau und Autorisierungsschritt entstanden dort. Die Welle ist offen und schließt mit einem gemeinsamen
Stand des Kerns, zu dem diese Korrektur gehört.

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler)

**Berührte Spec-Stellen:** `SPEC-388` Nr. 1 a) und Nr. 7 e) · `SPEC-441` Nr. 2 a), d), e) und h) (5) ·
`SPEC-382` Nr. 1 b). Der Slice baut die Texte und ändert sie nicht.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Scheitert ein Lesen der Rechteprüfung am Konflikt der Transaktion oder am Verlust der Verbindung, erreicht
das den Anwendungsfall als `TransactionFailed`. Er wiederholt beim Konflikt und endet sonst mit
`PERSISTENCE_UNAVAILABLE`, statt die Handlung mit `POLICY_UNAVAILABLE` abzuweisen.

**Ist, gelesen am 2027-01-01** (V-1 und V-2 im [Review zu slice-574](../../../reviews/2027-01-01-slice-574-review.md),
dort mit Proben; bestätigt in der [Verifikation](../../../reviews/2027-01-01-slice-574-verifikation.md)): Die Speicher
von `blf-persistence-postgresql` werfen den SQL-Fehler roh. Erst `PostgresUnitOfWork.execute` stuft ihn ein. Auf dem
Weg dorthin fängt ihn der Kern:

- **V-1:** `ModelRightsChangeGuard.check` macht daraus `Reject(POLICY_UNAVAILABLE)`, auch wenn er aus
  `RuleGraphCalculationPreview.preview` kommt. Die Vorschau meldet ihn nach der ersten Rechnung als
  `PreviewUnavailable`.
- **V-2:** `DefaultAuthorizationStep.authorize` macht daraus `POLICY_UNAVAILABLE`, beim Bilden der Sicht und in der
  Policy.

Beide Wege weisen ab; eine unzulässige Erlaubnis entsteht nicht. Abgewiesen wird eine zulässige Handlung, die eine
Wiederholung ausgeführt hätte.

**Ausdrücklich NICHT in diesem Slice:**

- Die Spezifikation — sie legt beide Ausgänge fest.
- Ausnahmen, die kein Fehler der Datenhaltung sind — `SPEC-388` Nr. 1 a) gibt ihnen einen anderen Ausgang.
- Ein Fehler der Datenhaltung in `withinPolicyBudget`, der weder Verbindung noch Transaktion betrifft, und der Ablauf
  der Frist (`57014`) — nach `SPEC-388` Nr. 7 e) richtig `POLICY_UNAVAILABLE`; RF-5 hält das fest.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Wächter und Vorschau (V-1):** Ein Fehler der Datenhaltung beim Lesen verlässt `check` und `preview` als
      `TransactionFailed` mit der Art nach `SPEC-441` Nr. 2 h) (5) (RF-1 bis RF-3).
- [ ] **Entscheidung (V-2):** Dasselbe gilt für `authorize` beim Bilden der Sicht und in der Policy. In der Frist der
      Policy bleiben die übrigen Fehler der Datenhaltung `POLICY_UNAVAILABLE` (RF-4, RF-5).
- [ ] **Wirkung am Anwendungsfall:** Nach einem Konflikt läuft die Transaktion neu und die Handlung gelingt einmal;
      nach der letzten Wiederholung und bei Verbindungsverlust endet sie mit `PERSISTENCE_UNAVAILABLE` ohne Wirkung
      (RF-6, RF-7).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 wird unter ihrer Mutation rot; die Satztabelle stimmt mit dem gebauten Stand überein.
- [ ] §3 führt die Zuordnung je Aufrufstelle und Art der Ausnahme nach `implement-slice` Schritt 18.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Unabhängiges Review und unabhängige Verifikation mit Berichten unter `docs/reviews/`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben, oder §7 nennt, dass keine Beobachtung anfiel.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

**Vorschlag zum Ort, den der Architect vor dem Bau prüft:** Der Adapter stuft den SQL-Fehler an der Lesung ein, wie es
`PostgresPseudonymVault` schon tut. Der Kern kann ihn nicht erkennen: `.a-check.yml` lässt `java.sql` allein in den
JDBC-Adaptern zu. `TransactionFailed` reichen alle drei Fangstellen schon weiter. Zu beachten ist
`PostgresPolicyBudget`: Es entscheidet am SQL-Zustand, ob `POLICY_UNAVAILABLE` gilt, und braucht ihn weiter.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/src/main/` (`PostgresUnitOfWork.kt` mit `JdbcTransaction`, `PostgresPolicyBudget.kt`, `PostgresPolicyDataSource.kt`; je nach gewähltem Ort die lesenden Operationen der Speicher für Objekte, Beziehungen, Datensätze und Neuberechnung) | update | Einstufung an der Lesung; die Frist der Policy behält ihre Ausgänge |
| `blf/core/blf-policy/src/main/` (`ModelRightsChangeGuard.kt`), `blf/core/blf-engine/src/main/` (`RuleGraphCalculationPreview.kt`), `blf/core/blf-security/src/main/` (`DefaultAuthorizationStep.kt`) | read, update nur nach Entscheidung des Architects | Fangstellen |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/`, `src/test/` (`PostgresPolicyBudgetTest`, `PostgresPolicyDataSourceTest`) | update | RF-1 bis RF-5 am Adapter |
| `blf/core/blf-policy/src/test/`, `blf/core/blf-security/src/test/` (`SecurityTest`), `blf/testing/blf-testing/src/test/` (`PendingValueRightsTest`) | update | RF-1 bis RF-4 am Kern |
| `blf/core/blf-engine/src/test/` | update | RF-6 und RF-7 |
| `harness/README.md`, `harness/sensors/` | update | Zeilen der geänderten Targets |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Zustandsraum:** Ort der Lesung mal Art des Fehlers. Arten: Konflikt (`40P01`), Verbindungsverlust (`08006`), anderer
Fehler der Datenhaltung (`42883`), Ablauf der Frist (`57014`, allein in `withinPolicyBudget`). Jede Zelle hat zwei
Hälften: Integration belegt, womit die Lesung des Adapters endet, Unit, dass der Kern es weiterreicht.

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| RF-1 | Wächter, Lesung der Rollen; `40P01`, `08006`, `42883` | `TransactionFailed` mit `CONFLICT`, `UNAVAILABLE`, `UNAVAILABLE`; kein `Reject` | Einstufung an der Lesung der Datensätze entfällt; `check` fängt `TransactionFailed` | Integration, Unit |
| RF-2 | Wächter, Lesung von Objekt und Beziehung über die Sicht; dieselben Arten | wie RF-1 | Einstufung an der Objekt- bzw. Beziehungslesung entfällt | Integration, Unit |
| RF-3 | Vorschau, Fehler vor und nach der ersten Rechnung; dieselben Arten | wie RF-1, auch durch `check` hindurch; kein `PreviewUnavailable` | Die Vorschau meldet `TransactionFailed` nach der ersten Rechnung als `PreviewUnavailable` | Integration für die Lesungen der Neuberechnung, Unit |
| RF-4 | `authorize`, Fehler beim Bilden der Sicht und in der Policy; `40P01`, `08006` | wie RF-1; keine `BlfException` | Einstufung in der Frist der Policy entfällt; `policyAttempt` fängt `TransactionFailed` | Integration, Unit |
| RF-5 | Lesung in `withinPolicyBudget`; `57014` und `42883` | `POLICY_UNAVAILABLE`; die Transaktion liest danach weiter | Jeder Fehler der Datenhaltung in der Frist wird `TransactionFailed` | Integration |
| RF-6 | Objektbefehl; Konflikt an der Lesung des Wächters, der Vorschau und der Entscheidung, je einmal und bei jedem Versuch | einmal: zweiter Lauf gelingt, eine Version, ein Audit-Ereignis; immer: `PERSISTENCE_UNAVAILABLE` nach `TRANSACTION_MAX_ATTEMPTS` Läufen, nichts geschrieben | Konflikt als Abweisung; keine Wiederholung | Unit |
| RF-7 | Objektbefehl; Verbindungsverlust an denselben drei Stellen | `PERSISTENCE_UNAVAILABLE` nach einem Lauf, nichts geschrieben | Verbindungsverlust als `POLICY_UNAVAILABLE`; Wiederholung wie beim Konflikt | Unit |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-388` Nr. 1 a): `TransactionFailed` erreicht den Aufrufer nach `SPEC-441` Nr. 2 | RF-1 bis RF-3 |
| `SPEC-388` Nr. 1 a): andere Ausnahme beim Lesen ist `Reject(POLICY_UNAVAILABLE)` | Ausnahme: nicht Gegenstand (§1) |
| `SPEC-388` Nr. 7 e): Fehler außerhalb von `withinPolicyBudget` | RF-1 bis RF-3 |
| `SPEC-388` Nr. 7 e): Fehler in der Frist, Verbindung und Konflikt ausgenommen | RF-5; Ausnahme: RF-4 |
| `SPEC-382` Nr. 1 b): `TransactionFailed` auch während des Lesens | RF-4 |
| `SPEC-441` Nr. 2 d), h) (5): Einstufung | RF-1 bis RF-4 |
| `SPEC-441` Nr. 2 e): Wiederholung und Ende | RF-6, RF-7 |
| `SPEC-441` Nr. 2 a): abgebrochene Transaktion | Bestand: `PostgresAbortedTransactionTest`; Fortsetzung nach der Frist: RF-5 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat den Bau am 2027-01-01 erlaubt.

**Start** (`next` → `in-progress`), alle Bedingungen:

- [slice-568](../done/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) (erfüllt) und
  [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) (erfüllt)
  liegen in `done/`. Beide bauen in `blf-engine`.
- Der Architect hat den Ort der Einstufung geprüft; sein Ergebnis steht in §3.
- Kein Slice in `in-progress/` nennt in §3 eine der hier geänderten Dateien.

**Rückführungen:**

- `in-progress` → `next`: Die Einstufung verlangt mehr als die lesenden Operationen, etwa einen Umbau der Schreibwege
  oder einen neuen Typ an einem Port.
- `in-progress` → `open`: Der Bau zeigt, dass zwei der genannten Spec-Stellen für dieselbe Lesung Verschiedenes
  verlangen; der Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist grün, Review und Verifikation liegen vor, und die Closure-Notiz nennt
den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Einstufung an der Lesung verdeckt `PostgresPolicyBudget` den SQL-Zustand; Fehler, die `POLICY_UNAVAILABLE`
  bleiben, brächen dann die Transaktion ab. RF-5 prüft es. — **Ausgang:** bei der Closure.
- Ein Speicher übersetzt einen SQL-Zustand in eine eigene Verletzung und liest ihn dafür roh. Eine frühere Einstufung
  nähme ihm diesen Weg. — **Ausgang:** bei der Closure.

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

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert Adapter
und Tests darin.

**Vorgelagert — offene Beobachtungen sichten:** Der Anlass ist
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`
([Beleg](../observations/BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung/evidence/slice-574.md)). Die übrigen
Einträge sichtet der Übergang nach `next/`.

Alle berührten Sub-Areas GF.
