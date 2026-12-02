# ADR-0068: Rollen und Kanten der Schichten bei a-check

**Status:** Accepted

**Datum:** 2026-12-01

**Autor:** Claude Code (Architect); Nachzug „Kanten in ein Typmodul“ vom 2026-12-01 durch einen Architect-Lauf auf
der Maschine w1, die das Review des Slice geführt hat — getrennter Kontext, Anlass in §Geschichte; Nachzug nach
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) durch einen Architect-Lauf in frischem Kontext

**Supersedes:** [ADR-0014](0014-solid-und-architecture-fitness-functions.md) in einer Teilentscheidung — der Rolle des
Kerns in der Konfiguration von a-check (§Entscheidung, Punkt „a-check“, und die Zeile „a-check“ der Fitness Function).
Die Ableitung der Regel-ID eines a-check-Befunds (§Entscheidung, Absatz zum Überführungsschritt) löst
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) mit der Überführung ab, nicht diese ADR. Alle übrigen
Teilentscheidungen von [ADR-0014](0014-solid-und-architecture-fitness-functions.md) gelten, soweit
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) sie nicht ablöst.

**Bezug:**
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md), [ADR-0008](0008-generischer-framework-kern.md),
[ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md), [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md)

**Schärft:** [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis),
[`ARC-035`](../../../spec/architecture.md#1-komponenten-übersicht)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

[ADR-0014](0014-solid-und-architecture-fitness-functions.md) wählt a-check für die Importe der Quellen und beschreibt
seine Konfiguration mit dem Kern als Schicht der Rolle `domain`.
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) macht a-check zum alleinigen Prüfer von
`make architecture-check` und nimmt die Schichten und Kanten dieser ADR auf (dort Nr. 3 a)); die Regel eines Befunds
ist der Regelname von a-check, eine Ausnahme kennt das Gate nicht (dort Nr. 2 und 3 f)). Was
[ADR-0014](0014-solid-und-architecture-fitness-functions.md) über a-check sagt, ist dort ausdrücklich eine Annahme, die
vor der Einführung am gepinnten Stand zu prüfen war. Zwei Aussagen zur Konfiguration trägt der Stand nicht:

- **Rolle `domain` für den Kern.** [ADR-0014](0014-solid-und-architecture-fitness-functions.md) beschreibt die
  Konfiguration mit dem Kern als Schicht der Rolle `domain`, damit a-check den Import eines IAM-Moduls im Kern als
  `core-impurity` meldet. Am Pin `v0.24.0` (`a-check.mk`, [ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md))
  meldet a-check jeden Import aus einer Schicht mit der Rolle `domain` als `core-impurity`, auch über eine
  konfigurierte Kante zu einer Schicht mit der Rolle `port` (Probe P1, [`belege/0068/`](belege/0068/README.md)). Die
  Module des Kerns importieren die Ports aus `blf-api` ([ADR-0008](0008-generischer-framework-kern.md),
  [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2 e)); im heutigen Baum
  tun das `blf-engine` und `blf-policy`. Mit `domain` wäre jeder dieser Importe ein Befund, ohne Ausnahmeweg. Mit der
  Rolle `app` meldet a-check allein den Import des IAM-Moduls, als `wrong-direction` (P1).
- **Kanten in ein Typmodul.** Die Typmodule tragen nach
  [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2 die Rolle Deklaration,
  keine HEX-Rolle; in `.a-check.yml` bilden sie die Schicht `iam-types`. Führt keine Kante dorthin, meldet a-check
  jeden Import eines Typmoduls als `wrong-direction`, aus dem Kern ebenso wie aus einem Fachmodul oder einem Connector
  (Probe P2). Nach den HEX-Regeln verboten ist davon der Import im Kern: Der Kern hängt von keinem IAM-Modul ab
  ([`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) a)),
  [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures) führt den Fall als
  `ARCH-NEG-09`. Ob ein anderes Modul ein Typmodul nutzen darf, sagen die Matrizen.

Damit ist der Re-Evaluierungs-Trigger „eines der Werkzeuge weicht am gepinnten Stand von einer hier angenommenen
Eigenschaft ab“ von [ADR-0014](0014-solid-und-architecture-fitness-functions.md) bei der Einführung eingetreten (ein
Fall). Die übrigen Annahmen zu a-check trägt der Stand: Befundzeile `pfad:zeile: regel: meldung`, Exit 0, 1 und 2, die
genannten Regelnamen, Lauf ohne Netz, keine eigene Ausgabe als JUnit XML oder JSON.

## Entscheidung

Wir wählen **Schichten in `.a-check.yml` mit den Rollen, die a-check am gepinnten Stand trägt, und Kanten der
Schichten nach den HEX-Regeln von
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 3**.

1. **Rollen der Schichten.** Die Port-Module `blf-api` und `open-iam-api` tragen die a-check-Rolle `port`, alle übrigen
   Module von Kern und Anwendungsschicht, auch die Domain-Modelle, die Rolle `app`; Adaptermodule und die Pakete der
   zweiten Rolle tragen `adapter` mit ihrer Richtung, die Komposition steht unter `composition_root`. Die Typmodule
   bilden eine eigene Schicht mit der Rolle `app`. Die Rolle `domain` vergibt die Konfiguration nicht.
2. **Kanten der Schichten.** Die Kanten in `.a-check.yml` folgen den HEX-Regeln: Erlaubt ist jede Kante nach innen
   und jede Kante in die Schicht der Typmodule aus einer Schicht, deren Rolle nicht Kern ist; die Pakete der zweiten
   Rolle eines Kern-Moduls haben die Rolle ihres Pakets
   ([`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2 a)).
   Kanten, die allein die Matrizen oder
   [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) d) bis g)
   verbieten, prüfen die Allowlists der Build-Dateien
   ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 d)), nicht die Kanten der Schichten.

Ausgang des Trigger-Audits für [ADR-0014](0014-solid-und-architecture-fitness-functions.md): abgelöst in der
Teilentscheidung im Kopf. Die Überführung samt Regel-ID und „ein Befund ohne Zuordnung ist ein Werkzeugfehler“ löst
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) ab; im Übrigen bestätigt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun: Konfiguration nach dem Wortlaut von [ADR-0014](0014-solid-und-architecture-fitness-functions.md), Kern mit `domain` | Keine Folge-ADR; `core-impurity` meldet den Import eines IAM-Moduls im Kern unter einem eigenen Namen | Jeder Import eines Ports aus `blf-api` im Kern ist ein Befund (P1); auf dem heutigen Baum ist das Gate rot, und für `architecture-check` gibt es keine Ausnahme ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f)) |
| B — Kern geteilt: Module ohne Port-Import als `domain`, die übrigen als `app` | `core-impurity` bliebe für einen Teil des Kerns | Kein Modul des Kerns ist dauerhaft frei von Port-Importen (`blf-model` hängt an `blf-api`); die Rolle eines Moduls hinge von seinen heutigen Importen ab und wechselte mit dem ersten Port-Import; zwei Rollen für dieselbe Rolle nach [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2 |
| C — Kern mit `domain`, die Port-Importe über `markers.ignore_symbols` oder `allow` freigegeben | `core-impurity` bliebe für den ganzen Kern, ohne die Rolle zu ändern | Genau die Unterdrückung, die [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) als Ausnahme ausschließt: Der Aufruf endet vor dem Start von a-check mit Exit 2; jeder neue Port bräuchte einen Eintrag |
| D — a-check aus dem Gate nehmen, Importe allein im Bytecode | Ein Rollenmodell, keine Abbildung zweier Rollenmodelle aufeinander | Widerspräche [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) (Accepted), die a-check allein als Prüfer wählt und den Bytecode streicht; ein Import ohne Projektkante übersetzt nicht und bliebe ohne Befund |
| **E — Rollen `port`, `app`, `adapter`, Kanten nach den HEX-Regeln (gewählt)** | Der Kern importiert seine Ports ohne Befund und ohne Ausnahme; ein Import eines IAM-Moduls oder Adapters im Kern bleibt ein Befund | Der eigene Kern-Check von a-check (`core-impurity`) bleibt ungenutzt; dieselbe verbotene Kante heißt je nach Schicht `app-impurity` oder `wrong-direction` ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) §Konsequenzen) |

Kanten in ein Typmodul, innerhalb von E:

| Option | Pro | Contra |
|---|---|---|
| F — Keine Kante in die Schicht der Typmodule | Kleinste Konfiguration; jeder Import eines Typmoduls fällt auf | Auch der Import, den die Matrizen erlauben, ist ein Befund `wrong-direction` (P2); das Gate wird mit dem ersten solchen Import rot, ohne Ausnahmeweg ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f)) |
| G — Kanten in die Typmodule aus jeder Schicht, auch aus dem Kern | Eine Regel ohne Abgrenzung | Den Import eines Typmoduls im Kern (`ARCH-NEG-09`) sähe a-check nicht mehr; allein die Allowlist der Build-Datei meldete die Projektkante, und die Kanten der Schichten folgten nicht mehr den HEX-Regeln |
| H — Typmodule ohne Schicht in a-check | Kleinere Konfiguration | Ein Modul ohne Schicht prüft a-check still nicht ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) §Konsequenzen): Importe aus einem Typmodul heraus wären frei, die Begrenzung der Typmodule auf `kern-port` ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 7) fiele weg; das Verhalten von a-check bei einem Importziel ohne Schicht ist am Pin nicht geprobt |
| I — Befunde zu Typmodulen im Aufruf des Gates herausfiltern | Keine Änderung an `.a-check.yml` | Eigener Prüfcode für eine Regel und eine Ausnahme außerhalb der Konfiguration, beides schließt [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) aus (Nr. 1 und 3 f)); der Import im Kern bräuchte eine Fallunterscheidung im Filter |
| **J — Kanten in die Typmodule aus jeder Schicht außer dem Kern (gewählt)** | Ein Import, den die Matrizen erlauben, macht das Gate nicht rot; der Import eines Typmoduls im Kern bleibt ein Befund `wrong-direction` (P2), seine Projektkante meldet zusätzlich die Allowlist | Eine Kante in ein Typmodul aus einer anderen Schicht, die allein die Matrizen verbieten, sieht nur die Allowlist der Build-Datei, und nur, solange kein Modul ein Typmodul über eine erlaubte Kante erreicht |

## Konsequenzen

- Positiv: Der Kern importiert seine Ports aus `blf-api` ohne Befund und ohne Ausnahme; der Import eines IAM-Moduls
  oder eines Adapters im Kern bleibt ein Befund (Beispiele 6 und 7 nach
  [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 4).
- Negativ: Den Import eines IAM-Moduls im Kern meldet a-check nur, solange `.a-check.yml` keine Kante vom Kern zu
  einer Schicht der IAM-Module führt, auch nicht zu `iam-types`. Eine solche Kante ließe a-check still; die Allowlist
  der Build-Datei meldet die Projektkante weiter (`ARCH-NEG-09`,
  [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)). Die Form mit einem Typmodul
  belegt kein Beispiel. Akzeptiert: Die Kante wäre ein Diff an `.a-check.yml`, den das Review als Änderung der
  Architekturregel liest ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f)).
- Negativ: Eine Kante in ein Typmodul aus einer Schicht außer dem Kern meldet a-check nicht. Verbieten sie die
  Matrizen, trägt sie allein die Allowlist der Build-Datei, die die nötige Projektkante meldet, auch aus einem Paket
  der zweiten Rolle eines Kern-Moduls (Projektkante des Moduls). Das hält, solange kein Modul ein Typmodul über eine
  erlaubte Kante erreicht; heute deklariert keine Build-Datei außerhalb der Typmodule eine Kante in ein Typmodul. Ein
  Import ohne Projektkante lässt das Gate grün und übersetzt in `make test` nicht. Akzeptiert: Ein Import ohne seine
  Projektkante übersetzt auch im gewöhnlichen Build nicht.
- Folgepflicht aus Nr. 2: `.a-check.yml` führt eine Kante `{from: <schicht>, to: iam-types}` aus jeder Schicht außer
  `kern-port`, `kern-domain` und `kern`, und ihr Kopfkommentar nennt die Typmodule.
- Folgepflicht: Mit der Annahme nennen die Zeiger auf
  [ADR-0014](0014-solid-und-architecture-fitness-functions.md) in `.a-check.yml` und in der Zeile von
  `make architecture-check` in [`harness/README.md`](../../../harness/README.md) §Sensors auch diese ADR, und der
  ADR-Index vermerkt bei [ADR-0014](0014-solid-und-architecture-fitness-functions.md) die Teilablösung.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| a-check über den Arbeitsbaum | Die Module des Kerns importieren Ports aus `blf-api`; mit der Rolle `domain` ergäbe jeder Import einen Befund `core-impurity` (P1). Das Gate ist auf dem Baum grün | `make architecture-check` |
| Negative Beispiele 6 bis 9 nach [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 4 (`ARCH-NEG-09`, `ARCH-NEG-14`, `ARCH-NEG-15`, `ARCH-NEG-16`, [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) | Ein Import, den die Kanten der Schichten verbieten, erscheint als erwartete Zeile `pfad:zeile: regel` mit dem Regelnamen von a-check: Kern → IAM-Modul `wrong-direction`, Kern → Adapter `app-impurity`, Driving → Driven Adapter, Driven → Driving Adapter. Rot macht den Lauf etwa eine Kante vom Kern zu `iam-app` oder eine Kante zwischen den Adapterschichten in `edges` | `make architecture-fixtures` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Modul ein Typmodul über eine erlaubte Kante erreicht, etwa weil eine Allowlist in `.a-check.yml` eine Kante in
  ein Typmodul erhält (Messgröße: eine Zeile);
- ein Modul mit der Rolle Deklaration entsteht, das kein IAM-Modul ist (Messgröße: ein neuer Glob in der Schicht der
  Typmodule oder eine weitere Schicht dieser Rolle in `.a-check.yml`); dann folgt Kern → Deklaration nicht mehr aus
  `SPEC-076` a);
- ein neuer Pin von a-check eine Rolle oder einen Regelnamen ändert, einen Import aus `domain` über eine erlaubte Kante
  zu `port` nicht mehr meldet (Probe P1) oder einen Import aus einer Schicht mit der Rolle `app` über eine erlaubte
  Kante meldet (Messgröße: ein Fall bei einem Wechsel des Pins).

## Belege

[`belege/0068/`](belege/0068/README.md): Befunde von a-check `v0.24.0` für eine Schicht mit der Rolle `domain` und
`app`, die einen Port und ein IAM-Modul importiert (P1); Befunde für den Import eines Typmoduls aus Kern, Fachmodul und
Driven Adapter, ohne und mit Kanten in die Schicht der Typmodule, dazu die Ergebnisse des Gates in einer Kopie des Baums
(P2). Der Abschnitt „P2 am Gate“ zeigt den Aufbau vor [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) mit
Modulgraph und Regel-ID; diese Entscheidung trägt allein der a-check-Teil von P1 und P2.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-01 | Proposed | — |
| 2026-12-01 | Nachzug, weiter Proposed: Nr. 2 und 3, Alternativen F bis J, Konsequenzen, Fitness Function, Trigger, Belege P2 — Kanten in ein Typmodul (Befund V-2 der Verifikation von `slice-004`). Architect-Lauf auf der Maschine w1, die das Review von `slice-004` geführt hat, getrennter Kontext. V-3 (Ausnahme für `HEX-02` außerhalb des Kerns) betrifft die Gültigkeit von Ausnahmen, nicht diese Entscheidung | [Verifikation](../planning/done/wave-001-geruest-und-gates/archive.zip) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-01 | Nachzug nach [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), weiter Proposed: Titel ohne Regel-ID; Supersedes auf die Rolle des Kerns verengt; Nr. 3 und 4 (Regel-ID aus den Rollen, Menge der bekannten Regelnamen), die Ableitung `HEX-05` für Kern → Typmodul und der Ausgang des Trigger-Audits zu „Befund ohne Zuordnung“ entfallen; Nr. 2 verweist statt auf den Modulgraph auf die Allowlists der Build-Dateien; Nr. 1 nennt die Schicht der Typmodule; `Schärft:` ohne `SPEC-075` und `SPEC-121`; Kontext, Alternativen A, C, D, E und F bis J, Konsequenzen, Fitness Function (Beispiele 6 bis 9 mit dem Regelnamen; `ARCH-NEG-09-typmodul`, `TYPMODUL-ALS-ZIEL`, `A-CHECK-KONFIGURATION` entfallen) und Trigger auf `.a-check.yml`. Architect-Lauf in frischem Kontext | [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) §Konsequenzen, Folgepflicht an diese ADR |
| 2026-12-01 | Accepted. Durchgesehen gegen [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) von einer anderen Maschine als der des Nachzugs, ohne Einwand; Annahme nach der Freigabe des Operators der Maschinengruppe, offene Fragen nach den Empfehlungen der Maschinen zu entscheiden | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
