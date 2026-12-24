# Slice slice-726: Zeitlimit der Policy ohne Warten prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-019-pruefregeln-und-pruefwerkzeuge](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) ·
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
[ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) Nr. 3 (Wanduhr in Testquellen)

**Berührte Spec-Stellen:** `SPEC-385` Nr. 6 · `SPEC-393` · `SPEC-080` · `SPEC-111` (`SOLID-ZEIT-01`) — gelesen, nicht
geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-726.

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Der Test zum Zeitlimit einer Entscheidung stellt die Zeit, statt 1100 ms zu warten, und trifft die Grenze
genau. Damit entfällt `ZEIT-POLICY-BUDGET`, die einzige Ausnahme von `make solid-check`.

**Herkunft:** Hinweis des Operators vom 2026-12-24: Ausnahmen gelten nur vorübergehend. Die Ausnahme läuft am
2027-06-30 ab, und bisher löste kein Slice sie auf. Der Nutzer hat den Bau am 2026-12-24 freigegeben.

**Ausgang:** `TenantModelPolicy.attempt` misst `POLICY_MAX_DURATION` direkt mit `System.nanoTime()`. Der Test kann die
Zeit nicht stellen und schläft deshalb.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Anderes Verhalten im Betrieb, etwa ein Abbruch der laufenden Auswertung — die Spezifikation bleibt, wie sie ist.
- Änderung an der Regel `SOLID-ZEIT-01`, ihrer Zone oder ihren Beispielen — der Slice erfüllt sie.
- Eine öffentliche Uhr in `blf-policy` — kein Aufrufer braucht sie; sie wäre eine Zusage ohne Bedarf.
- Dauer von `withinPolicyBudget` — sie misst die Lesesicht, nicht die Policy.
- Schema-Berechtigungen in derselben Datei —
  [slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Zeitquelle:** `TenantModelPolicy` liest die Zeit aus einer modulintern übergebbaren Quelle mit der Vorgabe
      `System.nanoTime`; öffentliche Konstruktoren und Verhalten im Betrieb bleiben. ZP-1 bis ZP-3 sind grün, ihre
      Mutationen rot, und kein Test in `blf-policy` wartet.
- [ ] **Ausnahme entfällt:** `tools/repo/solid/ausnahmen.txt` führt keine Ausnahme mehr, allein den Kopf.
      `make solid-check` endet damit mit Exit 0 ohne Befund, `make solid-fixtures` mit Exit 0; ZP-4 ist belegt.

### Abnahme- und Closure-Pflichten
- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Alle übrigen Fälle in `blf-policy` und die Fälle mit der Policy in `blf-testing` bleiben unverändert
      grün. Der Fall „Entscheidung ueber 1000 ms ist POLICY_UNAVAILABLE“ behält seinen Namen (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] `make port-signaturen-check` zeigt den Signaturstand unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update: keines; kein öffentlicher Vertrag ändert sich.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/TenantModelPolicy.kt` | update | Primärer Konstruktor `private` mit der Zeitquelle `() -> Long`; die zwei öffentlichen Konstruktoren mit unveränderter Signatur übergeben `System::nanoTime`; eine `internal` Fabrik nimmt eine andere Quelle; `attempt` liest beide Zeitpunkte aus ihr |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/TenantModelPolicyTest.kt` | update | ZP-1 bis ZP-3; `Thread.sleep` entfällt |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/DecisionFixture.kt` | update | Policy mit gestellter Zeitquelle |
| `tools/repo/solid/ausnahmen.txt` | update | Zeile `ZEIT-POLICY-BUDGET` entfällt, der Kopf bleibt |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel schreibt der Lauf |

Die Konstruktoren vergleicht der Implementer vorher und nachher mit `javap -public` an der übersetzten Klasse; die
Ausgabe steht in §7. Ein `internal` Konstruktor stünde dort als öffentlicher, deshalb die Fabrik.

Träger U ist der Unit-Test in `blf-policy` in `make test`, W eine Probe in einer Wegwerfkopie des committeten Stands.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| ZP-1 Genau an der Grenze | U, `SPEC-385` Nr. 6, `SPEC-393` | Die Lesesicht stellt die Zeit beim Lesen um genau 1000 ms vor: `ALLOW` wie ohne Verzögerung. Eigener Lauf mit dem Anfangswert 600 ms vor `Long.MAX_VALUE`, vorgestellt um 500 ms: `ALLOW` | Vergleich mit `>=`; eigener Lauf: Zeitpunkte statt ihrer Differenz verglichen |
| ZP-2 Knapp darüber | U, `SPEC-385` Nr. 6, `SPEC-393`; Bestandsfall „Entscheidung ueber 1000 ms ist POLICY_UNAVAILABLE“ | Vorgestellt um 1000 ms und 1 ns: `FAILED` mit `POLICY_UNAVAILABLE`. | Prüfung entfernt; Grenze in ganzen Millisekunden verglichen |
| ZP-3 Vorgabe ist die laufende Uhr | U, je öffentlichem Konstruktor | Die Zeitquelle der so gebauten Policy, `internal` lesbar, liefert einen Wert zwischen zwei Lesungen von `System.nanoTime()` davor und danach, verglichen über Differenzen. Kein Warten | Fester Wert; `System.currentTimeMillis()`; ein Konstruktor übergibt eine andere Quelle |
| ZP-4 Leere Ausnahmeliste | W | `make solid-check` ohne Ausnahme: Exit 0, `0 Befund(e)`. `make solid-fixtures`: Exit 0; seine Beispiele nutzen eine eigene Liste, ein Lauf eine leere Datei | `Thread.sleep(1_100)` wieder im Test: `SOLID-ZEIT-01` `FAIL`, Exit 1 |

ZP-1 und ZP-2 belegen zugleich, dass `attempt` die übergebene Quelle liest; mit ZP-3 ist der Weg im Betrieb belegt.

**Satztabelle:**

| Stelle | Aussage | Zelle oder Ausnahme mit Grund |
|---|---|---|
| `SPEC-385` Nr. 6, letzter Satz zur Dauer | Entscheidung länger als `POLICY_MAX_DURATION` ist `POLICY_UNAVAILABLE` | ZP-1, ZP-2 |
| `SPEC-385` Nr. 6, übrige Sätze | Tiefe und Aufwand | Ausnahme: Bestandsfälle, unverändert |
| `SPEC-393` | 1000 ms | ZP-1, ZP-2; Frist von `keys` und Übergabe an die Lesesicht: Bestandsfälle, unverändert |
| `SPEC-080`, `SPEC-111` | Ausnahme mit Ablauf; Wanduhr in Testquellen verboten | ZP-4 |
| [ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) Nr. 3 a), b), d) | Zone, Muster, Ausnahme je weiterer Stelle | ZP-4; Produktivcode bleibt außerhalb der Zone |
| [ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md), Fitness Function | `make solid-check`; `make solid-fixtures` mit `ARCH-NEG-32` | ZP-4; Bestand, unverändert |

**Abgleich mit der Entscheidung:** [ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) lässt Produktivcode
außerhalb der Zone und nimmt an, dass Tests eine Zeit über einen Parameter stellen. Der Slice schafft diesen Parameter;
eine neue ADR braucht er nicht.

**Zustandsraum:**

| Achse | Stände |
|---|---|
| Dauer gegen die Grenze | darunter (Bestand) · gleich · darüber |
| Zeitquelle | gestellt · Vorgabe, je öffentlichem Konstruktor; Anfangswert gewöhnlich · nahe am Überlauf |
| Ausnahmeliste | leer; Wanduhr im Test nicht vorhanden · vorhanden |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat ZP-1 bis ZP-4 gegen die Spezifikation und
[ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) gelesen; der Bericht liegt nach der Vorlage unter
`docs/reviews/`.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` nennt in §3 `TenantModelPolicy.kt` oder
`tools/repo/solid/ausnahmen.txt`, und der Nutzer hat den Bau freigegeben. Er überschneidet sich nicht mit slice-578 und
slice-696.

**Bindung nach außen:** in `done/` vor dem 2027-06-30; danach ist `make solid-check` rot.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zurück zur Zerlegung): `make solid-check` meldet nach dem Entfernen der Zeile eine weitere
  Stelle, die dieser Plan nicht nennt.
- `in-progress` → `open` (blockiert): Die Zeitquelle lässt sich nicht übergeben, ohne die öffentlichen Konstruktoren
  zu ändern.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- [slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md) ändert dieselbe Klasse. Läuft er
  zuerst, wird §3 vor dem Start gegen den Bestand gelesen. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
