# Slice slice-192: `SRP-CT-03` und `CKP-CT-03` fassen allein `Exception`, kein `Error`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität);
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation);
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-382` Nr. 1 b) · `SPEC-500` (`SRP-CT`, `CKP-CT`)

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-192

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Fälle `SRP-CT-03` (`SystemRoleProvider`) und `CKP-CT-03` (`CursorKeyProvider`) nehmen eine Ausnahme des
Adapters hin, aber keinen `java.lang.Error`: `CursorKeyContract.refuses` und der Aufruf in `SystemRoleContract` fassen
heute jedes `Throwable` und lassen einen `Error` als bestandenen Fall gelten. Nach dem Slice verlässt ein `Error` den
Fall als rot bzw. `ERROR`, wie `endsUnavailable` des `PolicyPort` es seit
[`slice-163`](../done/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md) hält (`SPEC-382` Nr. 1
b): „eine Ausnahme des Adapters“ ist `java.lang.Exception`).

**Herkunft:** [`slice-163`](../done/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md),
§3 „Benannt statt gebaut“ (letzter Punkt), Review F-3 und Verifikation V-3; die DoD von `slice-163` nimmt beide Fälle
aus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ein neuer Fall oder eine neue Verletzung über die Einengung hinaus — der Slice ändert die Hinnahme, nicht die Menge
  der Fälle.
- Die Prüfung des Ausfalls des Providers am Autorisierungsschritt (`POL-CT-20`) — `slice-160`.
- Andere Kontrakte mit `Throwable`-Hinnahme außerhalb der Policy-Ports — sie stehen in keinem Befund; findet der Lauf
  welche, nennt er sie in §7 als Folge-Slice statt sie mitzunehmen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `CursorKeyContract.refuses` und der Aufruf in `SystemRoleContract` (`SRP-CT-03`) fassen allein `Exception`; ein
      Double, das bei Ausfall einen `java.lang.Error` wirft, färbt `SRP-CT-03` bzw. `CKP-CT-03` rot, ein Double mit
      `Exception` bleibt grün (je ein Eintrag im Katalog der Verletzungen, `PolicyViolationTest`).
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
| `blf-testing` (`main`: `SystemRoleContract`, `CursorKeyContract`) | update | `SRP-CT-03` und `CKP-CT-03` fassen den Aufruf mit `catch (Exception)` statt `runCatching` (`Throwable`); ein `java.lang.Error` verlässt den Fall |
| `blf-testing` (`test`: `PolicyDefect`, `MemoryAccess`) | update | zwei Verletzungen: Provider bzw. Verwahrung wirft bei Ausfall einen `java.lang.Error` |
| `blf-testing` (`test`: `PolicyViolationTest`) | update | je Verletzung die Menge der roten Fälle (`SRP-CT-03` bzw. `CKP-CT-03`) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Gelesen wurden** (nicht geändert): `SPEC-382` Nr. 3, `SPEC-387` Nr. 7 c), `SPEC-385` Nr. 6.

**Drift gegen den Plan oben.** `expectFailure` kommt in beiden Verträgen nicht vor: `CursorKeyContract` hat `refuses`
(`runCatching`), `SystemRoleContract` fasst den Aufruf in `neverGrantsWhenTheSourceIsUnreachable` selbst
(`runCatching`). Beide Stellen werden eingeengt; Ziel und DoD-Zeile 1 nennen sie jetzt so.

**Lesart (nicht Festlegung der Spezifikation).** `SPEC-382` Nr. 1 b) nennt „eine Ausnahme des Adapters“
`java.lang.Exception` und sagt, ein `java.lang.Error` sei keine Ausnahme des Adapters; die Klausel steht beim
`PolicyPort`. `SPEC-500` fordert für `CKP-CT-03` eine „Ausnahme“, für `SRP-CT-03` allein „nie eine Menge mit der Rolle“;
`SPEC-382` Nr. 3 sagt „wirft er“ ohne Typ. Der Slice überträgt die Klausel auf `SystemRoleProvider` und
`CursorKeyProvider`: Ein Adapter, der den Ausfall als `Error` meldet, erfüllt die Zusage nicht, und der Fall wird rot
(`FAIL`). Für `SRP-CT-03` ist das enger als der Wortlaut von `SPEC-500`; ein Adapter, dessen Ausfall als
`Error`-Untertyp endet (etwa `NoClassDefFoundError` aus einer Client-Bibliothek), erfüllt ihn und wird rot. Ob die
Aussage zum `Error` für jeden Driven Port gilt, ist als Frage an den Architect gestellt; bestätigt er sie nicht, nimmt
der Slice den Fall für den Provider zurück (Risiko in §6). Der Code bleibt bis zur Antwort, wie er ist; sein Träger ist
`slice-193` G-163-2, eine Entscheidung für alle drei Ports.

**Verdikt bei einem `Error`.** `runCases` wandelt jedes `Throwable` je Fall in ein Verdikt: `FAIL`, bei `IOException`,
`ContractError` oder `TransactionFailed` in der Ursachenkette `ERROR`. Ein `Error` aus dem Aufruf ist heute `FAIL`; ihn
unverändert durchzureichen (Abbruch des Laufs) änderte die Bericht-Semantik für alle Ports und ist nicht gebaut.
Optionen für den Architect: A) `FAIL` wie jetzt, mit der Lesart oben; B) durchreichen (`runCases` fängt keinen `Error`);
C) der Fall meldet den `Error` als `ERROR` („nicht beobachtbar“, Exit 2) statt `FAIL`, bis die Lesart entschieden ist.

**Mutation je Zusage.** Neue Verletzung `ROLE_ERROR_ON_OUTAGE` bzw. `KEY_ERROR_ON_OUTAGE`: Wer in `catch (Exception)`
wieder `Throwable` fasst (`runCatching`), färbt den Fall nicht mehr rot, und `PolicyViolationTest` meldet die Verletzung
als nicht beobachtet. Die konforme Seite (Ausnahme bei Ausfall) bleibt grün (Lauf ohne Verletzung, `ContractGateTest`).

**Benannt statt gebaut:**

- `ISO-01` von `CursorKeyContract` fasst `current` für einen Mandanten ohne Schlüssel ebenfalls mit `runCatching`. Die
  Form des Ergebnisses ist eine Lücke der Spezifikation; Träger ist G-163-1 in
  [`slice-193`](../open/slice-193-luecken-der-policy-ports-architect-entscheid-danach-faelle.md), der die Probe ohnehin
  neu fasst. Die DoD dieses Slice sagt dazu nichts zu.
  Vorschlag an den Planner für `slice-193`: eine DoD-Zeile „`ISO-01` `current(WITHOUT_KEYS)` fasst allein
  `Exception`, ein `Error` färbt den Fall“, mit Verletzung im Katalog; sonst kann die Probe nach dem Entscheid des
  Architect mit `runCatching` stehen bleiben.
- Weitere Hinnahmen von `Throwable` bei Ausfall, gleicher Form, ohne Träger: `expectFailure` in `ContractExpect.kt`
  (`LKP-CT-03`, `DLA-CT-02`, `DMA-CT-03`, Schlüssel von Audit und Pseudonym), `SecretProviderContract.refuses`
  (`SPV-CT-03`) und `ProcessExecutionContract.refuses`. Vorschlag an den Planner: ein Slice in `open/`, der je Stelle
  entscheidet, weil `expectFailure` auch Fälle ohne Ausfall trägt, und erst nach der Antwort des Architect zur Lesart
  oben beginnt. Die DoD dieses Slice sagt dazu nichts zu.
- Die Meldung des `FAIL` bei einem `Error` nennt dessen Klasse und Text (`runCases`, `describe`), nicht, dass die
  Hinnahme `Exception` verlangt. Ein Satz dazu stünde in `runCases` für alle Fälle aller Ports; das ist keine
  Änderung dieses Slice. Ein `Error` mit `IOException` in der Ursachenkette wird `ERROR` statt `FAIL` (`isUnreachable`);
  das Verdikt für diesen Rand legt kein Fall fest.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[`slice-163`](../done/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md) liegt in
`done/`, und kein Slice in `in-progress/` ändert `SystemRoleContract`, `CursorKeyContract` oder `PolicyDefect`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): nicht zu erwarten; der Slice ist eine Einengung an zwei
  Stellen.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-382` Nr. 1 b) nennt für Provider oder Schlüssel eine andere
  Hinnahme als `Exception`.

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

- Ein Adapter der Umsetzung wirft für den Ausfall einen `Error`-Untertyp (etwa `StackOverflowError` aus einer
  Bibliothek) und besteht den Fall bisher, der Slice färbt ihn rot — die Lesart oben ist enger als `SPEC-500` für
  `SRP-CT-03`. **Ausgang:** weiter offen; Träger: Architect-Entscheid (Frage gestellt). Bestätigt er die Lesart, bleibt
  der Code; sonst wird der Fall für den betroffenen Provider zurückgenommen.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): jede DoD-Zeile gegen die
Liste „Ausdrücklich NICHT“ lesen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): zu jeder Sicherung ein Fall, der
unter ihrem Bruch rot wird.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
