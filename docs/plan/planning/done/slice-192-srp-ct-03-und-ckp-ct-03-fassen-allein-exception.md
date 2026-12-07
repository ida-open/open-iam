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
heute jedes `Throwable` und lassen einen `Error` als bestandenen Fall gelten. Nach dem Slice ist ein `Error` des
Aufrufs `ERROR` („nicht beobachtbar“), nie ein bestandener Fall und nicht `FAIL`; die Lesart, dass er die Zusage
verletzt (`SPEC-382` Nr. 1 b): „eine Ausnahme des Adapters“ ist `java.lang.Exception`), ist Frage an den Architect (§3).
`endsUnavailable` des `PolicyPort` hält den `Error` seit
[`slice-163`](../done/slice-163-isolationsfaelle-der-policy-ports-und-verletzung-bei-ausfall.md) außerhalb.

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

- [x] `CursorKeyContract.refuses` und der Aufruf in `SystemRoleContract` (`SRP-CT-03`) fassen allein `Exception`; ein
      Double, das bei Ausfall einen `java.lang.Error` wirft, macht `SRP-CT-03` bzw. `CKP-CT-03` zu `ERROR`, ein
      Double mit `Exception` bleibt grün (je ein Eintrag im Katalog der Verletzungen, `PolicyViolationTest`).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
      Der Review (`95ee683d`) prüfte den Stand vor Option C; die Nacharbeit (`fabef55c`) hatte keinen zweiten
      Review-Lauf, die Verifikation las und fuhr sie (§7); ein `-r2` entfällt (Entscheid des Leads, 2026-12-04).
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
| `blf-testing` (`main`: `SystemRoleContract`, `CursorKeyContract`, `ContractCases`) | update | `SRP-CT-03` und `CKP-CT-03` fassen den Aufruf mit `catch (Exception)` statt `runCatching` (`Throwable`); ein `java.lang.Error` ist `ERROR` (`attemptWithException` in `ContractCases`) |
| `blf-testing` (`test`: `PolicyDefect`, `MemoryAccess`) | update | zwei Verletzungen: Provider bzw. Verwahrung wirft bei Ausfall einen `java.lang.Error` |
| `blf-testing` (`test`: `PolicyViolationTest`) | update | je Verletzung die Menge der roten Fälle, bei den zwei neuen die der `ERROR`-Fälle (`SRP-CT-03` bzw. `CKP-CT-03`) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Gelesen wurden** (nicht geändert): `SPEC-382` Nr. 3, `SPEC-387` Nr. 7 c), `SPEC-385` Nr. 6.

**Drift gegen den Plan oben.** `expectFailure` kommt in beiden Verträgen nicht vor: `CursorKeyContract` hat `refuses`
(`runCatching`), `SystemRoleContract` fasst den Aufruf in `neverGrantsWhenTheSourceIsUnreachable` selbst
(`runCatching`). Beide Stellen werden eingeengt; Ziel und DoD-Zeile 1 nennen sie jetzt so.

**Lesart (nicht Festlegung der Spezifikation).** `SPEC-382` Nr. 1 b) nennt „eine Ausnahme des Adapters“
`java.lang.Exception` und sagt, ein `java.lang.Error` sei keine Ausnahme des Adapters; die Klausel steht beim
`PolicyPort`. `SPEC-500` fordert für `CKP-CT-03` eine „Ausnahme“, für `SRP-CT-03` allein „nie eine Menge mit der Rolle“;
`SPEC-382` Nr. 3 sagt „wirft er“ ohne Typ. Ob die Aussage zum `Error` für jeden Driven Port gilt, ist Frage an den
Architect, Träger `slice-193` G-163-2 (eine Entscheidung für alle drei Ports). Bis dahin gilt: Ein Adapter, dessen
Ausfall als `Error`-Untertyp endet (etwa `NoClassDefFoundError` aus einer Client-Bibliothek), besteht den Fall nicht,
wird aber nicht als nicht konform ausgewiesen; der Fall meldet `ERROR`.

**Vorgabe des Architect (2026-12-04) und Option C.** Der Architect (Lauf open-iam-w1) hat am 2026-12-04 per NATS an
den Lauf dieses Slice (open-iam-w2) vorgegeben: „`catch (Exception)` beibehalten als Lesart der Spezifikation
(Architect-Frage, Träger `slice-193` G-163-2), Fall darf bei `Error` nicht `FAIL` (nicht-konform) melden; eine
Entscheidung für alle drei Ports“. Die Vorgabe stand bis zur Closure nur im Chat und ist hier festgehalten; sie ändert
keine Stelle der Spezifikation und beantwortet die Frage G-163-2 nicht, sie bindet den Lauf bis dahin. **Option C** ist
die daraus gewählte Umsetzung (Entscheid des Laufs open-iam-w2, 2026-12-04): `runCases` wandelt jedes `Throwable` je
Fall in ein Verdikt, `FAIL`, bei `IOException`, `ContractError` oder `TransactionFailed` in der Ursachenkette `ERROR`.
Der Fall fängt den `Error` deshalb selbst (`attemptWithException`) und wirft ihn als `ContractError` weiter; `runCases`
bleibt unverändert. Verworfen: A) `FAIL` — verletzt „nicht `FAIL`“; B) den `Error` durchreichen, `runCases` fängt keinen
`Error` — Abbruch des Laufs, Bericht-Semantik für alle Ports geändert. „Eine Entscheidung für alle drei Ports“ ist mit
diesem Slice nicht erreicht: `PolicyPort` führt den `Error` weiter als `FAIL` (`endsUnavailable`), `SRP-CT-03` und
`CKP-CT-03` als `ERROR`, die `runCatching`-Stellen von `slice-215` als bestanden; das Verdikt je Port ist Teil der
Frage an den Architect in `slice-193`. Die KDoc von `attemptWithException` begründet `ERROR` mit `SPEC-382` Nr. 1 b),
die Abbildung auf `ERROR` trägt `SPEC-087`; auch diese Stelle nennt der Architect dort.

**Mutation je Zusage.** Neue Verletzung `ROLE_ERROR_ON_OUTAGE` bzw. `KEY_ERROR_ON_OUTAGE`: Wer in `attemptWithException`
`catch (Exception)` wieder auf `Throwable` stellt, lässt den `Error` als Antwort des Falls gelten; `ERROR` bleibt aus,
und `PolicyViolationTest` meldet die Verletzung als nicht beobachtet. Die konforme Seite (`Exception` bei Ausfall)
bleibt grün (Lauf ohne Verletzung, `ContractGateTest`).

**Benannt statt gebaut:**

- `ISO-01` von `CursorKeyContract` fasst `current` für einen Mandanten ohne Schlüssel ebenfalls mit `runCatching`. Die
  Form des Ergebnisses ist eine Lücke der Spezifikation; Träger ist G-163-1 in
  [`slice-193`](../open/slice-193-luecken-der-policy-ports-architect-entscheid-danach-faelle.md), der die Probe ohnehin
  neu fasst. Die DoD dieses Slice sagt dazu nichts zu. `slice-193` trägt dazu seit der Closure eine Zeile in seiner DoD
  („`ISO-01` `current(WITHOUT_KEYS)` fasst allein `Exception`“).
- Weitere Hinnahmen von `Throwable` bei Ausfall, gleicher Form: `expectFailure` in `ContractExpect.kt`
  (`LKP-CT-03`, `DLA-CT-02`, `DMA-CT-03`, Schlüssel von Audit und Pseudonym), `SecretProviderContract.refuses`
  (`SPV-CT-03`) und `ProcessExecutionContract.refuses`. Träger ist
  [`slice-215`](../in-progress/slice-215-weitere-throwable-hinnahmen-der-vertraege-bei-ausfall-je-stelle-entscheiden.md): je
  Stelle entscheiden, weil `expectFailure` auch Fälle ohne Ausfall trägt; Start nach der Antwort des Architect zur
    Lesart
  oben. Die DoD dieses Slice sagt dazu nichts zu.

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
  Bibliothek) und besteht den Fall bisher, der Slice macht ihn zu `ERROR` — die Lesart oben ist enger als `SPEC-500` für
  `SRP-CT-03`. **Ausgang:** weiter offen; Träger: Architect-Entscheid zu
  [`slice-193`](../open/slice-193-luecken-der-policy-ports-architect-entscheid-danach-faelle.md) G-163-2 (Frage um das
  Verdikt je Port ergänzt, Vorgabe vom 2026-12-04 in §3). Bestätigt er die Lesart mit `ERROR`, entfällt das Risiko;
  sonst ändert `slice-193` oder `slice-215` das Verdikt oder nimmt den Fall für den betroffenen Provider zurück.
- Das Verdikt eines `Error` ist je Port uneinheitlich (Verifikation V-3): `PolicyPort` `FAIL`, `SRP-CT-03` und
  `CKP-CT-03` `ERROR`, übrige Stellen bestanden. **Ausgang:** eingetreten; Träger: `slice-193` (Frage) und
  [`slice-215`](../in-progress/slice-215-weitere-throwable-hinnahmen-der-vertraege-bei-ausfall-je-stelle-entscheiden.md)
  (übrige Stellen).
- Die Nacharbeit zu Option C (`fabef55c`) hat keinen zweiten Review-Lauf (Verifikation V-1). **Ausgang:** eingetreten;
  der Planner verzichtet auf einen Lauf `-r2`, Begründung in §7; die Verifikation las und fuhr die Nacharbeit.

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

- **Was hat funktioniert:** Bau, Review und Verifikation je in frischem Kontext (gleiche Maschine, anderer Kontext).
  Der Review fand kein HIGH, ein MEDIUM (F-1), drei LOW und zwei INFO, die Verifikation kein HIGH, ein MEDIUM (V-1),
  drei LOW (V-2 bis V-4) und zwei INFO (V-5, V-6); die sechs Mutationen der Verifikation (M1 bis M6) färbten die
  erwarteten Fälle rot, die konforme Seite (`Exception` bei Ausfall) blieb grün. Beleg: `make gates` Exit 0 auf
  `c6cd6d47` (Merge mit `origin/main` auf `4cae2e1d`, Stand von `main` zur Zeit des Laufs; `contract-test`: 387
  Fälle `PASS`, 0 `FAIL`; Stempel von dem Lauf, Commit `b2740ae7`); `make docs-check-host` grün; `make durchstich`,
  `make durchstich-keycloak` und `make durchstich-ganzer-weg` Exit 0 auf demselben Stand, weil mit `origin/main`
  Code hereinkam; die Closure ändert danach allein Markdown unter `docs/` und Stempel. Der Beleg gilt für den Zweig;
  liegt `main` beim Merge weiter, läuft er neu.
- **Was ging anders als geplant:** Die DoD nannte `expectFailure` in beiden Verträgen, wo es nicht vorkommt (F-2,
  behoben). Der Plan las die Klausel des `PolicyPort` auf `SRP-CT-03` und `CKP-CT-03` und schrieb „Die Spezifikation
  entscheidet damit“ (F-1); der Architect gab dann am 2026-12-04 vor, `catch (Exception)` als Lesart zu führen und den
  `Error` nicht als `FAIL` zu melden (§3, Vorgabe); der Lauf wählte Option C (`ERROR` über `attemptWithException`). Der
  Beleg für die Vorgabe lag nur im Chat (V-2) und steht jetzt in §3. **Nacharbeit ohne zweiten Review-Lauf (V-1):** Der
  Planner verzichtet auf einen Lauf `-r2` — die Nacharbeit ist klein (eine Funktion, zwei Verletzungen, die Menge der
  `ERROR`-Fälle im Katalog, Wortlaut von §3), die Verifikation las sie am Quelltext und fuhr sie mit sechs Mutationen
  ohne Mangel; eine Lücke, die ein zweiter Review-Lauf fände, ist damit nicht ausgeschlossen, und DoD Zeile 3 bleibt
  deshalb ungesetzt. Berichte: [Review](../../../reviews/2026-12-04-slice-192-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-192-verifikation.md). Die Closure ergänzte außerdem das KDoc von
  `runCases` um den `Error` des Adapters (V-5, nur Kommentar).
- **Steering-Loop-Eintrag:** Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert): Eine Klausel, die die
  Spezifikation für einen Port nennt (`SPEC-382` Nr. 1 b) beim `PolicyPort`), wird auf einen Nachbar-Port nur als Lesart
  mit Frage an den Architect und Träger übertragen, nie als „die Spezifikation entscheidet“ (F-1); und eine Vorgabe des
  Architect, die nur im Chat liegt, steht mit Datum und Absender im Plan, bevor der Lauf auf ihr baut (V-2). Benannte
  Spec-Lücke: das Verdikt eines `Error` des Adapters je Port, Träger `slice-193` G-163-2. Es wurde nichts verkörpert,
  deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je eine Datei `evidence/slice-192.md` in
  `BEO-ALL/nacharbeit-zu-medium-ohne-zweiten-lauf` (V-1), `BEO-ALL/uebergebener-befund-ohne-traeger` (F-3, F-4, V-4),
  `BEO-ALL/dod-sagt-ungebautes-zu` (F-2) und `BEO-ALL/spec-luecke-ohne-traeger` (V-2, V-3); neu angelegt:
  `BEO-ALL/lesart-einer-port-klausel-auf-andere-ports-uebertragen` (F-1). Nicht angefallen:
  `BEO-ALL/kotlin-zeile-ueber-120-zeichen` (keine neue Zeile über 120 Zeichen),
  `BEO-ALL/kommentar-beschreibt-nicht-den-code` (V-5: das KDoc war unvollständig, nicht falsch).
- **Folge-Slices:** Angelegt in `open/`, beide in `wave-002-ports` und vor `slice-147`:
  [`slice-215`](../in-progress/slice-215-weitere-throwable-hinnahmen-der-vertraege-bei-ausfall-je-stelle-entscheiden.md)
  (weitere `Throwable`-Hinnahmen bei Ausfall: `expectFailure`, `SPV-CT-03`, `ProcessExecutionContract.refuses`; je
  Stelle entscheiden, Start nach der Antwort des Architect zu G-163-2). `slice-193` trägt jetzt eine DoD-Zeile zu
    `ISO-01`
  `current(WITHOUT_KEYS)` und die Frage nach dem Verdikt je Port (V-3) mit der Stelle, die `ERROR` trägt; `slice-193`
  liegt in `open/`, kein Slice ist verschoben.
- **Risiken aus §6:** je ein Ausgang, siehe dort (weiter offen mit Träger `slice-193` · eingetreten · eingetreten).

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
