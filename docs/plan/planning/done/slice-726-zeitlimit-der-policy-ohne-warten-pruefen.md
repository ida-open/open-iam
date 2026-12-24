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

**Ausgang vor dem Bau** (`2b22c9bba`): `TenantModelPolicy.attempt` maß `POLICY_MAX_DURATION` direkt mit
`System.nanoTime()`. Der Test konnte die Zeit nicht stellen und schlief deshalb.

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

- [x] **Zeitquelle:** `TenantModelPolicy` liest die Zeit aus einer modulintern übergebbaren Quelle mit der Vorgabe
      `System.nanoTime`; öffentliche Konstruktoren und Verhalten im Betrieb bleiben. ZP-1 bis ZP-3 sind grün, ihre
      Mutationen rot, und kein Test in `blf-policy` wartet.
- [x] **Ausnahme entfällt:** `tools/repo/solid/ausnahmen.txt` führt keine Ausnahme mehr, allein den Kopf.
      `make solid-check` endet damit mit Exit 0 ohne Befund, `make solid-fixtures` mit Exit 0; ZP-4 ist belegt.

### Abnahme- und Closure-Pflichten

- [x] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [x] Bestand: Alle übrigen Fälle in `blf-policy` und die Fälle mit der Policy in `blf-testing` bleiben unverändert
      grün. Der Fall „Entscheidung ueber 1000 ms ist POLICY_UNAVAILABLE“ behält seinen Namen (`make umzugsbilanz`).
- [x] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [x] Die öffentlichen Konstruktoren von `TenantModelPolicy` sind unverändert, belegt durch `javap` nach §3.
      `make port-signaturen-check` bleibt grün; es liest `blf-policy` nicht
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
- [x] `make process-proof-check` ist grün. Das Delta von `soll.tsv` nennt allein `TenantModelPolicy`; die Schlüssel der
      drei bisherigen Konstruktoren bleiben.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün: Exit 0 auf `55e2a2efe`; der Lauf auf `main` steht aus, siehe §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [x] Doku-Update: keines; kein öffentlicher Vertrag ändert sich.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/TenantModelPolicy.kt` | update | Primärer Konstruktor `private` mit der Zeitquelle `() -> Long`; die zwei öffentlichen Konstruktoren mit unveränderter Signatur übergeben `System::nanoTime`; die Fabrik im `internal` Objekt `WithNanoTime` nimmt eine andere Quelle, der Companion bleibt `private`; `attempt` liest beide Zeitpunkte aus ihr |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/TenantModelPolicyTest.kt` | update | ZP-1 bis ZP-3; `Thread.sleep` entfällt |
| `blf/core/blf-policy/src/test/kotlin/io/github/pt9912/openiam/blf/policy/DecisionFixture.kt` | update | Policy mit gestellter Zeitquelle `SetNanos`; ihre Sicht stellt die Zeit beim Lesen des Dokuments vor und zählt mit |
| `tools/repo/solid/ausnahmen.txt` | update | Zeile `ZEIT-POLICY-BUDGET` entfällt, der Kopf bleibt |
| `tools/repo/process-proof/soll.tsv` | update | Sollform von `TenantModelPolicy`: Klasse, Konstruktoren, `attempt`, Feld der Zeitquelle; das Delta wird vor dem Fortschreiben gelesen und nennt keine andere Klasse |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel schreibt der Lauf |

Der Implementer vergleicht `javap -public` vorher und nachher; die Ausgabe steht in §7. Die drei bisherigen
Konstruktoren stehen unverändert da, in Kotlin auch mit Parameternamen und der Vorgabe von `snapshots`. Hinzu kommen
allein ein synthetischer Konstruktor mit `DefaultConstructorMarker`, den weder Java- noch Kotlin-Quelltext aufrufen
kann, und die Bytecode-Form der `internal` Mitglieder für Fabrik und Zeitquelle. Die Fabrik steht in einem `internal`
Objekt; der Companion mit den Konstanten bleibt `private`. Ein `internal` Konstruktor stünde als öffentlicher da,
deshalb die Fabrik.

Träger U ist der Unit-Test in `blf-policy` in `make test`, W eine Probe in einer Wegwerfkopie des committeten Stands.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| ZP-1 Genau an der Grenze | U, `SPEC-385` Nr. 6, `SPEC-393` | Die Lesesicht stellt die Zeit genau einmal je Entscheidung vor, beim Lesen des Dokuments, um genau 1000 ms: `ALLOW` wie ohne Verzögerung. Eigener Lauf mit dem Anfangswert 600 ms vor `Long.MAX_VALUE`, ebenso einmal vorgestellt um 500 ms: `ALLOW` | Vergleich mit `>=`; eigener Lauf: `jetzt > start + Grenze` statt `jetzt - start > Grenze` |
| ZP-2 Knapp darüber | U, `SPEC-385` Nr. 6, `SPEC-393`; Bestandsfall „Entscheidung ueber 1000 ms ist POLICY_UNAVAILABLE“ | Ebenso einmal vorgestellt um 1000 ms und 1 ns: `FAILED` mit `POLICY_UNAVAILABLE` | Prüfung entfernt; Grenze in ganzen Millisekunden verglichen |
| ZP-3 Vorgabe ist die laufende Uhr | U, je öffentlichem Konstruktor | Die Zeitquelle der so gebauten Policy, `internal` lesbar, liefert einen Wert zwischen zwei Lesungen von `System.nanoTime()` davor und danach, verglichen über Differenzen. Kein Warten | Fester Wert; `System.currentTimeMillis()`; ein Konstruktor übergibt eine andere Quelle |
| ZP-4 Leere Ausnahmeliste | W | `make solid-check` ohne Ausnahme: Exit 0, `0 Befund(e)`. `make solid-fixtures`: Exit 0; seine Beispiele nutzen eine eigene Liste, ein Lauf eine leere Datei | `Thread.sleep(1_100)` wieder im Test: `SOLID-ZEIT-01` `FAIL`, `solid-check.sh` mit Exit 1 |

Fälle in `TenantModelPolicyTest`:

- ZP-1: „Entscheidung von genau 1000 ms erlaubt wie ohne Verzoegerung“ und „Zeitlimit misst die Dauer auch nahe am
  groessten Wert der Zeitquelle“
- ZP-2: „Entscheidung ueber 1000 ms ist POLICY_UNAVAILABLE“
- ZP-3: „Oeffentliche Konstruktoren messen mit der laufenden Uhr“, auch mit der Vorgabe von `snapshots`

ZP-1 und ZP-2 belegen zugleich, dass `attempt` die übergebene Quelle liest; mit ZP-3 ist der Weg im Betrieb belegt.

**Satztabelle:**

| Stelle | Aussage | Zelle oder Ausnahme mit Grund |
|---|---|---|
| `SPEC-385` Nr. 6, letzter Satz zur Dauer | Entscheidung länger als `POLICY_MAX_DURATION` ist `POLICY_UNAVAILABLE` | ZP-1, ZP-2 |
| `SPEC-385` Nr. 6, übrige Sätze | Tiefe und Aufwand | Ausnahme: Bestandsfälle, unverändert |
| `SPEC-393` | 1000 ms | ZP-1, ZP-2; Frist von `keys` und Übergabe an die Lesesicht: Bestandsfälle, unverändert |
| `SPEC-080`, `SPEC-111` | Ausnahme mit Ablauf; Wanduhr in Testquellen verboten | ZP-4 |
| [ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) Nr. 3 a), b), d); a) in der Fassung von [ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) | Zone, Muster, Ausnahme je weiterer Stelle | ZP-4; `src/test/` bleibt in der Zone, Produktivcode außerhalb |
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
`docs/reviews/`. Der Slice ging am 2026-12-24 ohne `next/` nach `in-progress/`: Der Nutzer hatte den Bau freigegeben,
und das Review folgte vor dem ersten Code-Commit
([Bericht](../../../reviews/2026-12-24-slice-726-plan-review.md)). Seine Befunde sind in diesen Plan eingearbeitet.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` nennt in §3 `TenantModelPolicy.kt` oder
`tools/repo/solid/ausnahmen.txt`, und der Nutzer hat den Bau freigegeben. slice-578 und bedingt slice-696 ändern
`soll.tsv` in anderen Zeilen; wer später nach `main` geht, fährt `make process-proof-check` nach dem Merge erneut.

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
  zuerst, wird §3 vor dem Start gegen den Bestand gelesen. — **Ausgang:** entfallen; dieser Slice lief zuerst. Den Umbau
  übernimmt slice-712 als Bestand, sein §3 nennt ihn und `soll.tsv` jetzt.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

**Closure, 2026-12-24.** Der Test zum Zeitlimit einer Entscheidung stellt die Zeit und wartet nicht mehr. Damit ist
die Ausnahme `ZEIT-POLICY-BUDGET` weg, und `make solid-check` kommt ohne Ausnahme aus. Im Betrieb ändert sich nichts.

- **Was hat funktioniert:** Das Plan-Review fand vor dem Code, dass `soll.tsv` im Plan fehlte (F-1) und eine
  Entscheidung die Sicht zweimal liest (F-2). Beides hätte sonst erst ein roter Lauf gezeigt.
- **Was ging anders als geplant:** Der Slice ging ohne `next/` nach `in-progress/`; das Plan-Review folgte vor dem
  ersten Code-Commit (F-7).
- **Berichte:** [Plan-Review](../../../reviews/2026-12-24-slice-726-plan-review.md), F-1 bis F-8 eingearbeitet.
  [Review](../../../reviews/2026-12-24-slice-726-review.md) und
  [Verifikation](../../../reviews/2026-12-24-slice-726-verifikation.md): je 1 INFO, nicht merge-blockierend.
- **Befunde ohne Nacharbeit:**
  - R-1: Die Vorgabe `System::nanoTime` hält allein der Fall zu ZP-3, nicht `soll.tsv`. Der Fall wird bei jeder anderen
    Vorgabe rot.
  - V-1: Der Probelauf einer einzelnen Einheit endet auch ohne Mutation mit Exit 1, weil der Abschluss die nicht
    gefahrenen Einheiten als `ERROR` meldet. Beleg der Mutationen sind deshalb die Fallberichte.
- **Lerneintrag, benannte Lücke:** Die Ausnahme hatte ein Ablaufdatum, aber keinen Slice, der sie auflöst; aufgefallen
  ist das dem Operator. Dass eine befristete Ausnahme einen Folge-Slice braucht, steht schon in `AGENTS.md` §3.6
  und in `.claude/commands/plan-welle.md`. Der Ausnahmevertrag `SPEC-080` verlangt ihn nicht: `reviewIssue` nannte hier
  die Re-Evaluierung von [ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md), und `make solid-check` nahm das an.
- **Vorschlag, nicht eingetragen:** `reviewIssue` nennt den Slice, der die Ausnahme auflöst, und `make solid-check`
  weist eine Ausnahme ohne auffindbaren Slice ab. Das ändert `SPEC-080` und den Prüfer; darüber entscheidet der
  Operator.
- **Beobachtungs-Register:** neu ist die
  [Ausnahme ohne Slice](../observations/BEO-ALL/befristete-ausnahme-ohne-aufloesenden-slice/observation.md).
  R-1 und V-1 ohne Eintrag: Bei R-1 hält ein Fall die Stelle, V-1 betrifft allein den Probelauf einer Einheit.
- **E2E an der Closure:** entfällt, der Diff enthält keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7.
- **Stempel:** `stempel.sh check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel.
- **Ausstehend:** `make gates` auf `main` nach dem Merge. Die Belege unten nennen `db535ecc8`; der Zweig kommt deshalb
  per Merge nach `main`, nicht per Rebase.
- **Risiken aus §6:** eines, entfallen; Begründung dort.

### Belege des Implementers

**`javap -public` auf `TenantModelPolicy`, `2b22c9bba` gegen `db535ecc8`** (gepinnte JDK 21; Pakete in den Typen
gekürzt). Unverändert stehen da:

```text
public TenantModelPolicy(Function0<? extends CatalogView>, Function1<? super String, SchemaSnapshot>,
    Function3<? super Transaction, ? super TransactionScope, ? super PackageRef, String>,
    Collection<SchemaSnapshot>, Function1<? super TenantId, Unit>);
public TenantModelPolicy(Function0<? extends CatalogView>, Function1<? super String, SchemaSnapshot>,
    Function3<? super Transaction, ? super TransactionScope, ? super PackageRef, String>,
    Collection<SchemaSnapshot>);
public TenantModelPolicy(Function0, Function1, Function3, Collection, int, DefaultConstructorMarker);
```

Der ganze Unterschied der Ausgabe:

```text
> public final Function0<Long> getNanoTime$io_github_pt9912_openiam_blf_policy();
> public TenantModelPolicy(Function0, Function1, Function3, Collection, Function1, Function0,
>     DefaultConstructorMarker);
```

Dazu kommt die Klasse `TenantModelPolicy$WithNanoTime` mit `INSTANCE` und `create`, in Kotlin `internal`.

**Mutationen** auf `db535ecc8` in einer Wegwerfkopie, je mit den 27 Fällen von `TenantModelPolicyTest` auf JDK 21;
ohne Mutation sind alle grün:

| Zelle | Mutation | Rot |
|---|---|---|
| ZP-1 | `>=` statt `>` | „Entscheidung von genau 1000 ms erlaubt wie ohne Verzoegerung“ |
| ZP-1 | `jetzt > start + Grenze` | „Zeitlimit misst die Dauer auch nahe am groessten Wert der Zeitquelle“ |
| ZP-2 | Prüfung entfernt; Vergleich in ganzen Millisekunden | je „Entscheidung ueber 1000 ms ist POLICY_UNAVAILABLE“ |
| ZP-3 | fester Wert; `System.currentTimeMillis`; je Konstruktor eine andere Quelle | je „Oeffentliche Konstruktoren messen mit der laufenden Uhr“ |
| ZP-1, ZP-2 | Beginn mit `System.nanoTime` statt der Quelle | beide Fälle über 1000 ms und nahe am größten Wert |
| ZP-1 | Ende mit `System.nanoTime` statt der Quelle; Grenze 999 ms | je „Entscheidung von genau 1000 ms erlaubt wie ohne Verzoegerung“ |
| ZP-2 | Grenze 1001 ms | „Entscheidung ueber 1000 ms ist POLICY_UNAVAILABLE“ |
| ZP-4 | `Thread.sleep(1_100)` in einem Fall von `TenantModelPolicyTest` | `solid-check.sh` Exit 1, `SOLID-ZEIT-01` `FAIL`; ohne Mutation Exit 0, `0 Befund(e)` |

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** am 2026-12-24 vor dem ersten Code-Commit gegen das
[Register](../observations/README.md) nachgeholt. Den Gegenstand berühren:

- `BEO-ALL/fristfall-erreicht-ausgang-ueber-anderen-weg` und `BEO-ALL/fall-rot-an-anderer-stelle`: Ein Fehler der
  Lesesicht endet ebenfalls mit `POLICY_UNAVAILABLE`. Jeder Fall mit gestellter Zeit prüft deshalb, dass die Sicht die
  Zeit genau einmal vorgestellt hat, und ZP-1 zeigt mit derselben Sicht `ALLOW`.
- `BEO-ALL/geaenderter-fall-ohne-tag`: Der Bestandsfall behält seine Tags; jeder neue Fall trägt eigene.
- `BEO-ALL/generierte-methoden-verlieren-binaersignatur` und `BEO-ALL/annahme-ueber-den-compiler-ohne-pruefung`: Die
  Klasse ist keine `data class`; `javap` hält die Konstruktoren vorher und nachher.
- `BEO-ALL/exit-des-skripts-hinter-dem-exit-von-make`: ZP-4 nennt den Exit von `solid-check.sh`, nicht den von `make`.
- `BEO-ALL/commit-loescht-stempel-seiner-einheiten`: Der Commit der Stempel wird gegen die Basis verglichen und
  löscht keinen.

Alle berührten Sub-Areas GF.
