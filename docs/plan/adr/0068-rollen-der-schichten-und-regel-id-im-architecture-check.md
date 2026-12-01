# ADR-0068: Rollen der Schichten bei a-check und Regel-ID aus den Rollen der Module

**Status:** Proposed

**Datum:** 2026-12-01

**Autor:** Claude Code (Architect); Nachzug „Kanten in ein Typmodul“ vom 2026-12-01 durch einen Architect-Lauf auf
der Maschine w1, die das Review des Slice geführt hat — getrennter Kontext, Anlass in §Geschichte

**Supersedes:** [ADR-0014](0014-solid-und-architecture-fitness-functions.md) in zwei Teilentscheidungen — der Rolle des
Kerns in der Konfiguration von a-check (§Entscheidung, Punkt „a-check“, und die Zeile „a-check“ der Fitness Function)
und der Ableitung der Regel-ID eines a-check-Befunds „aus Regelname und Rollen der beteiligten Schichten“
(§Entscheidung, Absatz zum Überführungsschritt). Alle übrigen Teilentscheidungen von
[ADR-0014](0014-solid-und-architecture-fitness-functions.md) gelten unverändert.

**Bezug:**
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md), [ADR-0008](0008-generischer-framework-kern.md),
[ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Schärft:** [`SPEC-075`](../../../spec/specification.md#spec-075--architecture-rule-record),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus),
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis),
[`ARC-035`](../../../spec/architecture.md#1-komponenten-übersicht)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

[ADR-0014](0014-solid-und-architecture-fitness-functions.md) wählt kombinierte Fitness Functions; a-check prüft darin
die Importe der Quellen, und ein Überführungsschritt bildet jeden a-check-Befund auf eine Kennung `HEX-01` bis
`HEX-06` ab ([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 3); ein Befund
ohne Zuordnung ist ein Werkzeugfehler
([`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4). Was die ADR über
a-check sagt, ist dort ausdrücklich eine Annahme, die vor der Einführung am gepinnten Stand zu prüfen war. Zwei
Aussagen trägt der Stand nicht:

- **Rolle `domain` für den Kern.** [ADR-0014](0014-solid-und-architecture-fitness-functions.md) beschreibt die
  Konfiguration mit dem Kern als Schicht der Rolle `domain`, damit a-check den Import eines IAM-Moduls im Kern als
  `core-impurity` meldet. Am Pin `v0.24.0` (`a-check.mk`, [ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md))
  meldet a-check jeden Import aus einer Schicht mit der Rolle `domain` als `core-impurity`, auch über eine
  konfigurierte Kante zu einer Schicht mit der Rolle `port` (Probe P1, [`belege/0068/`](belege/0068/README.md)). Die
  Module des Kerns importieren die Ports aus `blf-api` ([ADR-0008](0008-generischer-framework-kern.md),
  [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2 e)); im heutigen Baum
  tun das `blf-engine` und `blf-policy`. Mit `domain` wäre jeder dieser Importe ein Befund.
- **Regel-ID aus dem Regelnamen.** Die Regelnamen von a-check folgen dessen Rollenmodell (`domain`, `app`, `port`,
  `adapter`), die HEX-Regeln den Rollen der Module nach
  [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2, und zwar den Rollen
  beider Enden einer Kante. Mit dem Kern als `app` meldet a-check den Import eines IAM-Moduls im Kern als
  `wrong-direction` (P1) — unter demselben Namen wie eine Kante eines Driving Adapters zu einem Driven Adapter. Der Name
  unterscheidet `HEX-01`, `HEX-03`, `HEX-04` und `HEX-05` nicht.

- **Kanten in ein Typmodul.** Die Typmodule tragen nach
  [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2 die Rolle Deklaration,
  keine HEX-Rolle; in `.a-check.yml` bilden sie die Schicht `iam-types`, zu der keine Kante führt. a-check meldet
  darum jeden Import eines Typmoduls als `wrong-direction`, aus dem Kern ebenso wie aus einem Fachmodul oder einem
  Connector (Probe P2), und die Überführung kennt für keines dieser Rollenpaare eine HEX-Regel: Der Befund bleibt ohne
  Zuordnung, das Gate endet mit Exit 2. Das trifft auch den Import eines Typmoduls im Kern, den
  [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures) als `ARCH-NEG-09` mit Exit 1
  verlangt und dessen Regel-ID nach
  [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) a) aus
  [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 3 kommt — Nr. 4 führt
  `ARCH-NEG-09` unter `HEX-05`. Der Modulgraph vergibt für dieselbe Projektkante heute `SPEC-061` oder, aus `blf-api`
  und `blf-model`, `HEX-01`.

Damit ist der Re-Evaluierungs-Trigger „eines der Werkzeuge weicht am gepinnten Stand von einer hier angenommenen
Eigenschaft ab“ von [ADR-0014](0014-solid-und-architecture-fitness-functions.md) bei der Einführung eingetreten (ein
Fall). Die übrigen Annahmen zu a-check trägt der Stand: Befundzeile `pfad:zeile: regel: meldung`, Exit 0, 1 und 2, die
genannten Regelnamen, Lauf ohne Netz, keine eigene Ausgabe als JUnit XML oder JSON.

Dieselbe Kante kann der Modulgraph, a-check und der Bytecode melden; die Schichtregeln liegen bewusst doppelt vor
([ADR-0014](0014-solid-und-architecture-fitness-functions.md) §Konsequenzen). Der Trigger derselben ADR zählt
genehmigte Ausnahmen je Regel-ID; er misst nur dann, wenn eine Kante dieselbe Regel-ID trägt, gleich welcher Prüfer sie
sieht.

Annahme: Der Prüfaufbau führt die Rolle jedes Moduls und die Pakete der zweiten Rolle in einer Tabelle, die er gegen
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2 abgleicht; ein Modul ohne
Rolle ist ein Fehler des Prüfaufbaus (Exit 2).

## Entscheidung

Wir wählen **Schichten in `.a-check.yml` mit den Rollen, die a-check am gepinnten Stand trägt, und die Regel-ID eines
a-check-Befunds allein aus den Rollen beider Enden nach
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2; der Regelname von a-check
entscheidet nur, ob ein Befund zugeordnet werden darf**.

1. **Rollen der Schichten.** Die Port-Module `blf-api` und `open-iam-api` tragen die a-check-Rolle `port`, alle übrigen
   Module von Kern und Anwendungsschicht, auch die Domain-Modelle, die Rolle `app`; Adaptermodule und die Pakete der
   zweiten Rolle tragen `adapter` mit ihrer Richtung, die Komposition steht unter `composition_root`. Die Rolle `domain`
   vergibt die Konfiguration nicht.
2. **Kanten der Schichten.** Die Kanten in `.a-check.yml` folgen den HEX-Regeln: Erlaubt ist jede Kante nach innen
   und jede Kante in die Schicht der Typmodule aus einer Schicht, deren Rolle nicht Kern ist; die Pakete der zweiten
   Rolle eines Kern-Moduls haben die Rolle ihres Pakets
   ([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2 a)).
   Kanten, die allein die Matrizen oder
   [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) d) bis g)
   verbieten, prüft der Modulgraph, nicht a-check. So hat jeder a-check-Befund, dessen Quelle eine HEX-Rolle trägt,
   eine HEX-Regel; Quellen ohne HEX-Rolle stehen unter §Konsequenzen.
3. **Regel-ID.** Die Überführung bestimmt beide Enden eines Befunds: das Quellende aus Datei und Paket (Modul, dazu das
   Paket der zweiten Rolle nach Nr. 2 a) und b)), das Zielende aus dem importierten Symbol (Modul und Paketrolle) oder,
   bei einem fremden Paket, aus der Technik-Klasse. Regel-ID ist die HEX-Regel, die diese beiden Rollen verletzen —
   dieselbe, die Modulgraph und Bytecode für dieselbe Kante vergeben. Ein Typmodul als Zielende verletzt aus der Rolle
   Kern `HEX-05` wie ein Modul der Anwendungsschicht: Der Kern hängt von keinem IAM-Modul ab
   ([`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) a)), und
   [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 4 führt den Fall
   (`ARCH-NEG-09`) unter `HEX-05`. Dieselbe Regel-ID vergibt der Modulgraph für die Projektkante eines Kern-Moduls in
   ein Typmodul.
4. **Regelname.** Der Regelname von a-check muss in der Menge der Namen liegen, die der Prüfaufbau kennt
   (`core-impurity`, `app-impurity`, `port-impurity`, `lateral-adapter`, `tech-leak`, `wrong-direction`); die Regel-ID
   bestimmt er nicht.
   Ein unbekannter Name, ein Ende, das sich nicht auflösen lässt, oder zwei Rollen ohne verletzte HEX-Regel ergeben
   einen Befund ohne Zuordnung, und der ist wie bisher ein Werkzeugfehler (Exit 2).

Ausgang des Trigger-Audits für [ADR-0014](0014-solid-und-architecture-fitness-functions.md): abgelöst in den zwei
Teilentscheidungen im Kopf, im Übrigen bestätigt — auch „Regel-ID ist nicht der Regelname von a-check“ und „ein Befund
ohne Zuordnung ist ein Werkzeugfehler“.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun: Konfiguration nach dem Wortlaut von [ADR-0014](0014-solid-und-architecture-fitness-functions.md), Kern mit `domain` | Keine Folge-ADR; `core-impurity` meldet den Import eines IAM-Moduls im Kern unter einem eigenen Namen | Jeder Import eines Ports aus `blf-api` im Kern ist ein Befund (P1); im heutigen Baum endet das Gate mit Exit 2 (Befund ohne HEX-Regel), sonst bräuchte jeder Port-Import eine Ausnahme nach [`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag) |
| B — Kern geteilt: Module ohne Port-Import als `domain`, die übrigen als `app` | `core-impurity` bliebe für einen Teil des Kerns | Kein Modul des Kerns ist dauerhaft frei von Port-Importen (`blf-model` hängt an `blf-api`); die Rolle eines Moduls hinge von seinen heutigen Importen ab und wechselte mit dem ersten Port-Import; zwei Rollen für dieselbe Rolle nach [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2 |
| C — Regel-ID aus Regelname und a-check-Rollen der Schichten (Wortlaut von [ADR-0014](0014-solid-und-architecture-fitness-functions.md)) | Die Überführung braucht keine eigene Rollentabelle | `wrong-direction` steht für Kanten mehrerer HEX-Regeln; dieselbe Kante könnte bei a-check eine andere Regel-ID tragen als bei Modulgraph und Bytecode, und der Trigger zu Ausnahmen je Regel-ID zählte getrennt; ein Pin, der Regeln umbenennt oder neu schneidet, verschöbe Regel-IDs |
| D — a-check aus dem Gate nehmen, Importe allein im Bytecode | Ein Rollenmodell, keine Überführung von Textbefunden | Löst die Werkzeugwahl von [ADR-0014](0014-solid-und-architecture-fitness-functions.md) ab, nicht nur ihre Konfiguration; der Bytecode läuft erst nach Übersetzung und nur ohne offenen Befund davor, ein Import ohne Projektkante übersetzt nicht und bliebe ohne Regel-ID |
| **E — Rollen `port`, `app`, `adapter`, Kanten nach den HEX-Regeln, Regel-ID aus den Rollen beider Enden (gewählt)** | Dieselbe Kante trägt bei allen drei Prüfern dieselbe Regel-ID; ein neuer Pin ändert keine Regel-ID, nur die Menge der bekannten Namen; der Kern kann seine Ports importieren | Der eigene Kern-Check von a-check (`core-impurity`) bleibt ungenutzt; die Überführung hängt an der Rollentabelle und an der Zuordnung von Paket zu Modul aus dem Quelltext |

Kanten in ein Typmodul, innerhalb von E:

| Option | Pro | Contra |
|---|---|---|
| F — Exit 2 als Grenze hinnehmen, die akzeptierte Grenze in §Konsequenzen auf das Zielende ausdehnen | Keine Änderung an Konfiguration, Code oder Fixtures | `ARCH-NEG-09` für ein Typmodul endet nie mit Exit 1 und Regel-ID, wie [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures) es verlangt; für einen Werkzeugfehler gibt es keinen Ausnahmeweg nach [`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag); jede Kante in ein Typmodul, auch die eines Connectors, ist ein Werkzeugfehler statt eines Befunds |
| G — Je Rollenpaar mit einem Typmodul als Ziel eine Regel-ID in der Überführung: Kern `HEX-05`, Driving `HEX-03`, Driven `HEX-04`, Port-Modul `HEX-01` | a-check meldet jede Kante in ein Typmodul selbst | Für Fachmodul und Werkzeug verbietet allein die Matrix die Kante; dort bleibt es bei Exit 2, außer die Überführung vergäbe eine Adresse der Matrix, was [ADR-0014](0014-solid-und-architecture-fitness-functions.md) ausschließt; die Fallunterscheidung des Modulgraphs stünde ein zweites Mal in der Überführung |
| H — Typmodule ohne Schicht in a-check oder aus dem Lauf von a-check genommen | Kleinere Konfiguration; auch Importe aus einem Typmodul heraus wären still | Der Prüfaufbau verlangt jedes Modul unter einer Schicht; ein Import eines Typmoduls im Kern ohne Projektkante (die Form von `ARCH-NEG-09`) sähe kein Prüfer mehr, das Gate endete an der Übersetzung mit Exit 2; das Verhalten von a-check bei einem Ziel ohne Schicht ist am Pin nicht geprobt |
| I — Einen a-check-Befund ohne Zuordnung verwerfen, wenn der Modulgraph dieselbe Kante meldet | Keine Änderung an `.a-check.yml` | Löst „ein Befund ohne Zuordnung ist ein Werkzeugfehler“ aus [ADR-0014](0014-solid-und-architecture-fitness-functions.md) ab, das diese ADR bestätigt; das Ergebnis eines Prüfers hinge an dem eines anderen; der Import ohne Projektkante bliebe Exit 2 |
| **J — Kanten in die Typmodule aus jeder Schicht außer dem Kern, `HEX-05` für Kern → Typmodul in Überführung und Modulgraph (gewählt)** | Jeder a-check-Befund mit einer Quelle der HEX-Rollen hat wieder eine HEX-Regel; `ARCH-NEG-09` für ein Typmodul endet mit Exit 1 und derselben Regel-ID aus a-check und Modulgraph (Probe P2); [ADR-0014](0014-solid-und-architecture-fitness-functions.md) bleibt unberührt; eine Zeile Code je Ableitung | Eine Kante in ein Typmodul aus einer anderen Schicht sieht allein der Modulgraph, und nur, solange kein Modul ein Typmodul über eine erlaubte Kante erreicht |

## Konsequenzen

- Positiv: Eine Regel-ID im Bericht hängt nicht davon ab, welcher Prüfer die Kante gesehen hat; der Trigger
  „Ausnahmen je Regel-ID“ von [ADR-0014](0014-solid-und-architecture-fitness-functions.md) bleibt messbar.
- Positiv: Ein neuer Pin von a-check, der Regeln umbenennt oder neu schneidet, ändert die Menge der bekannten Namen,
  keine Regel-ID; ein unbekannter Name fällt als Werkzeugfehler auf.
- Negativ: Den Import eines IAM-Moduls im Kern meldet a-check nur, solange `.a-check.yml` keine Kante vom Kern zu einer
  Schicht der IAM-Module führt. Eine solche Kante ließe a-check still; Modulgraph (Projektkante) und Bytecode melden die
  Kante weiter (`ARCH-NEG-09`,
  [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)).
- Negativ: Ein Symbol, dessen Paket in zwei Modulen liegt, lässt sich keinem Modul zuordnen; der Befund ist ein
  Werkzeugfehler (Exit 2), kein Befund mit Regel-ID.
- Negativ: Eine Kante in ein Typmodul aus einer Schicht außer dem Kern meldet a-check nicht. Sie trägt allein der
  Modulgraph, der die nötige Projektkante mit der Regel-ID der Rollen beider Enden meldet (Probe P2: Connector
  `HEX-04`, Fachmodul `SPEC-061`), auch aus einem Paket der zweiten Rolle eines Kern-Moduls (Projektkante des Moduls,
  `HEX-05`). Das hält, solange kein Modul ein Typmodul über eine erlaubte Kante erreicht; heute führt keine Zeile von
  `tools/repo/architecture/kanten.txt` in ein Typmodul. Ein Import ohne Projektkante übersetzt nicht und endet als
  Werkzeugfehler (Exit 2), nie Grün — wie jede Kante, die allein der Modulgraph prüft (Nr. 2). Akzeptiert: Ein
  Import ohne seine Projektkante übersetzt auch im gewöhnlichen Build nicht.
- Negativ: Ein a-check-Befund mit der Quelle in einem Modul ohne HEX-Rolle (Typmodul, Testkit) hat keine HEX-Regel
  und endet als Werkzeugfehler (Exit 2), obwohl der Modulgraph dieselbe Kante mit ihrer Regel-ID meldet. Akzeptiert
  für den heutigen Umfang: Keine Negativfixture des Gates liegt dort. `ARCH-NEG-12` (Typmodul,
  [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) verlangt Exit 1 und trifft
  diese Stelle, sobald sie entsteht; dann greift der erste Trigger unten.
- Folgepflicht aus Nr. 2 und 3 für Kanten in ein Typmodul, vor der Annahme: `.a-check.yml` führt eine Kante
  `{from: <schicht>, to: iam-types}` aus jeder Schicht außer `kern-port`, `kern-domain` und `kern`, und ihr
  Kopfkommentar nennt die Typmodule; die beiden Ableitungen der Regel-ID im Prüfaufbau (Modulgraph, Überführung samt
  Bytecode) vergeben für Kern → Deklaration `HEX-05`; die Fixtures aus §Fitness Function liegen vor;
  [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 5 nennt die Kante aus
  dem Kern in ein Typmodul als Befund `HEX-05`; die Grenze der Sensor-Beschreibung zu Typmodulen nennt beide Enden.
- Folgepflicht: Mit der Annahme nennen die Zeiger auf
  [ADR-0014](0014-solid-und-architecture-fitness-functions.md) in `.a-check.yml` und in der Zeile von
  `make architecture-check` in [`harness/README.md`](../../../harness/README.md) §Sensors auch diese ADR, und der
  ADR-Index vermerkt bei [ADR-0014](0014-solid-und-architecture-fitness-functions.md) die Teilablösung.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| a-check und Überführung, Lauf auf dem Arbeitsbaum | Die Module des Kerns importieren Ports aus `blf-api`; mit der Rolle `domain` ergäbe jeder Import einen Befund ohne HEX-Regel (Exit 2). Das Gate ist auf dem Baum grün | `make architecture-check` |
| Negativfixtures `ARCH-NEG-09`, `ARCH-NEG-14`, `ARCH-NEG-15`, `ARCH-NEG-16` ([`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) | Ein Import ohne Projektkante, den allein a-check sieht, erscheint mit der HEX-Regel der Rollen beider Enden: Kern → IAM-Fachmodul `HEX-05` (Regelname `wrong-direction`), Kern → Adapter `HEX-01` (Regelname `app-impurity`), Driving → Driven Adapter `HEX-03`, Driven → Driving Adapter `HEX-04` | `make architecture-check` (Fixtures: `make architecture-fixtures`) |
| Fixture `ARCH-NEG-09-typmodul` ([`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)): `blf-engine` importiert eine Klasse aus `open-iam-identity-types`, mit Projektkante | Exit 1 mit genau zwei Zeilen `HEX-05` für `blf-engine`: die Projektkante in `build.gradle.kts` (Modulgraph) und der Import (a-check). Fehlt `HEX-05` für Kern → Deklaration, endet das Fixture mit Exit 2 und `SPEC-061` | `make architecture-check` (Fixtures: `make architecture-fixtures`) |
| Fixture `TYPMODUL-ALS-ZIEL`: `open-iam-connector-scim` importiert eine Klasse aus `open-iam-identity-types`, mit Projektkante | Exit 1 mit genau einer Zeile `HEX-04` für die Projektkante. Fehlt die Kante `iam-driven` → `iam-types` in `.a-check.yml`, kommt der Befund ohne Zuordnung dazu (Exit 2) | `make architecture-check` (Fixtures: `make architecture-fixtures`) |
| Fixture `A-CHECK-KONFIGURATION` | Ein Konfigurationsfehler von a-check (Exit 2) ist ein Werkzeugfehler des Gates (Exit 2) | `make architecture-check` (Fixtures: `make architecture-fixtures`) |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine Negativfixture mit Exit 2 statt Exit 1 endet, weil a-check eine Kante aus einem Modul ohne HEX-Rolle meldet
  (erwartet mit `ARCH-NEG-12`; Messgröße: ein Fall);
- ein Modul ein Typmodul über eine erlaubte Kante erreicht, etwa weil `tools/repo/architecture/kanten.txt` eine Kante in
  ein Typmodul erhält (Messgröße: eine Zeile);
- ein Modul mit der Rolle Deklaration entsteht, das kein IAM-Modul ist (Messgröße: eine Zeile in
  `tools/repo/architecture/rollen.txt`); dann folgt Kern → Deklaration nicht mehr aus `SPEC-076` a);
- ein neuer Pin von a-check eine Rolle oder einen Regelnamen ändert oder einen Import aus einer Schicht mit der Rolle
  `app` über eine erlaubte Kante meldet (Messgröße: ein Fall bei einem Wechsel des Pins);
- a-check eine Regel-ID oder Rolle je Schicht aus der Konfiguration in seine Ausgabe übernimmt, sodass die Überführung
  die Rollen nicht mehr selbst bestimmen muss.

## Belege

[`belege/0068/`](belege/0068/README.md): Befunde von a-check `v0.24.0` für eine Schicht mit der Rolle `domain` und
`app`, die einen Port und ein IAM-Modul importiert (P1); Befunde für den Import eines Typmoduls aus Kern, Fachmodul und
Driven Adapter, ohne und mit Kanten in die Schicht der Typmodule, dazu die Ergebnisse des Gates in einer Kopie des Baums
(P2).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-01 | Proposed | — |
| 2026-12-01 | Nachzug, weiter Proposed: Nr. 2 und 3, Alternativen F bis J, Konsequenzen, Fitness Function, Trigger, Belege P2 — Kanten in ein Typmodul (Befund V-2 der Verifikation von `slice-004`). Architect-Lauf auf der Maschine w1, die das Review von `slice-004` geführt hat, getrennter Kontext. V-3 (Ausnahme für `HEX-02` außerhalb des Kerns) betrifft die Gültigkeit von Ausnahmen, nicht diese Entscheidung | [Verifikation](../../reviews/2026-12-01-slice-004-verifikation.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
