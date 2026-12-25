# Slice slice-804: Gehaltene Körper ohne Treffer in process-proof-check melden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
[ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) ·
[ADR-0149](../../adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) ·
[ADR-0237](../../adr/0237-eintrag-der-auswahlliste-ohne-treffer.md)

**Berührte Spec-Stellen:** `SPEC-082` (Struktur-Fitness der Prozesswirkung: `PROCESS-STRUCTURE-06`, Auswahllisten) ·
`SPEC-005` Nr. 7 — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-804.

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

**Ziel:** `make process-proof-check` meldet jeden Eintrag beider Auswahllisten, auf den in den gebauten Klassen nichts
passt, und jeden beobachteten Aufruf, dessen Klasse oder Methode fehlt.

**Anlass:** Im Review zu [slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md)
(2026-12-25, F-1) fielen nach einer Umbenennung 31 gehaltene Körper aus der Prüfung, und das Gate blieb grün. Die Liste
wählt die Körper nach Namen aus; wer danach `soll.tsv` fortschreibt, entfernt die Zeilen ohne Befund.

**Entschieden** in [ADR-0237](../../adr/0237-eintrag-der-auswahlliste-ohne-treffer.md):
`PROCESS-STRUCTURE-06` mit Exit 1, für beide Listen, je JDK einzeln. Ein beobachteter Aufruf darf fehlen, seine Klasse
und Methode nicht. Eine Lockerung ist es nicht: Die bestehenden Befunde bleiben.

**Vor dem Bau gemessen** (2026-12-25, `724ce65de`, nach dem Umbau aus slice-775): 308 Einträge und beobachtete Namen
gegen alle Klassen und Mitglieder der neun Module, gelesen mit JDK 21 und JDK 25. Der Abzug beider JDKs ist gleich.

| Liste | JDK 21 | JDK 25 |
|---|---|---|
| `JvmProofPolicy.java`, Auswahl | keiner | keiner |
| `JvmProofPolicy.java`, beobachtete Aufrufe | keiner | keiner |
| `ExpressionProofPolicy.java` | `known` an `RulePackageReader` | derselbe |

Kein Eintrag trifft allein über ein Feld. Der Eintrag `known` ist auf `RulePackageKt` berichtigt, weil die Funktion dort
steht.

**Vorläufige Messung beim Planen** (2026-12-25, Abgleich der Listen mit der eingecheckten Sollform auf `37d92bba7`; auf
`main` im [Review der ADR](../../../reviews/2026-12-25-adr-0237-review.md) an den gebauten Klassen beider JDKs
wiederholt):

| Liste und Stand | Einträge ohne Treffer |
|---|---|
| `JvmProofPolicy.java`, `main` | keiner |
| `ExpressionProofPolicy.java`, `main` | einer: `known` an `RulePackageReader`; gehalten bis zum Umbau in slice-296, seither in `RulePackageKt`; Sollform ohne die Zeile seit `f16ab925f` |
| `JvmProofPolicy.java`, slice-775 vor der Nacharbeit (`182e2498e`) | `claimOne` und `ProcessKernel$FailurePlan` |

Die neue Befundart hätte den Anlass also gemeldet.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Befund, wenn ein Umbau Code in eine neue Methode zieht und der alte Name weiter trifft, wie in
  [slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md) — kein Eintrag zeigt
  dann ins Leere. Das hält weiter das Review; der Sensor nennt die Grenze.
- Keine Änderung an den gehaltenen Körpern oder an `soll.tsv` für die Übernahme — das trägt slice-775.
- Keine andere Prüfung an `AuthorityRules.java` — die Ortsregeln wählen keine Körper aus.

## 2. Definition of Done

### Liefer-Punkte

- [ ] **Bestand gemessen und bereinigt:** §3 nennt je Liste und JDK die Einträge ohne Treffer, gemessen vor der neuen
      Prüfung am gebauten Stand; jeder ist entfernt oder auf den heutigen Namen berichtigt, mit Grund.
- [ ] **Befund:** Der Lauf meldet jeden Eintrag ohne Treffer nach `SPEC-082`, auf beiden JDKs und
      unabhängig vom Inhalt der Sollform. G1 bis G10 sind belegt, ihre Mutationen rot.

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

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `tools/repo/process-proof/JvmProofPolicy.java` | update | Einträge als aufzählbare Liste, Auswahl und Prüfung lesen dieselbe; auch die beobachteten Namen aufzählbar |
| `tools/repo/process-proof/ExpressionProofPolicy.java` | update | ebenso; `known` steht am Eintrag `RulePackageKt` statt an `RulePackageReader` |
| `tools/repo/process-proof/soll.tsv` | update | drei Zeilen aus dem berichtigten Eintrag: `JVM-CLASS` zu `RulePackageKt`, `JVM-MEMBER` zu `known` und `access$known` |
| `tools/repo/process-proof/SelectionEntry.java` | neu | ein Eintrag mit seinem Vergleich von Klasse und Name für Auswahl und Trefferprüfung |
| `tools/repo/process-proof/ProofSelection.java` | neu | beide Listen und die beobachteten Aufrufe, Befund je Eintrag ohne Treffer |
| `tools/repo/process-proof/JvmShapes.java`, `tools/repo/process-proof/JvmClassParser.java`, `tools/repo/process-proof/ProcessProofFitness.java` | update | gelesene Klassen ohne Formen, Bericht aller Befundarten nebeneinander |
| `tools/repo/process-proof.sh` | update | räumt die beiden neuen Berichtsdateien weg |
| `tools/repo/process-proof/SelectionNeutralFixtures.java`, `tools/repo/process-proof/fixtures/NeutralSelection.java`, `tools/repo/process-proof/fixtures/NeutralSelectionRenamed.java` | neu | Neutralbeispiele, dieselben Klassen vor und nach Umbenennungen gebaut |
| `harness/sensors/process-proof-check.md`, `harness/README.md` §Sensors | update | Befundart, Beispiel, Grenze zu slice-651 |
| `harness/README.md` §Sensors, Zeile zu `make replay-catalog-upgrade` | update | Link direkt auf [`registry-text-upgrade.md`](../../../referenzanwendung/registry-text-upgrade.md#bestandskatalog-der-installierten-tabellen) statt auf die Anleitung zum Restore |

**Fachliche Prüfung der neuen Zeilen in `soll.tsv`:** Ein Feld außerhalb der erlaubten Menge führt zu
`PackageFormatException` mit seinem Pfad; der Rumpf von `known` ist derselbe wie vor dem Umzug.

**Festlegung beim Bau:** Ein Name trifft an einer Methode, nicht an einem gleichnamigen Feld, weil `SPEC-082` einen
Körper verlangt. Welche Körper gehalten werden, ändert das nicht. Neue Testfälle in Kotlin entstehen nicht; die
Neutralbeispiele liegen im Prüfer und tragen kein `@spec`, die Matrix der Abdeckung bleibt deshalb gleich.

**Matrix:**

| Zelle | Stand des Eintrags | Erwartung | Träger | Rote Mutation |
|---|---|---|---|---|
| G1 | Klasse und Methode vorhanden | kein Befund | Neutralbeispiel | jeder Eintrag gilt als leer |
| G2 | Methode umbenannt, Eintrag und Sollform nicht | Befund mit dem Eintrag | Neutralbeispiel | Prüfung entfällt; der Hauptlauf übergibt leere Listen; Exit 0 trotz Befund |
| G3 | wie G2, Sollform an den neuen Stand angepasst | derselbe Befund | Neutralbeispiel | Prüfung vergleicht mit der Sollform statt mit den Klassen |
| G4 | ganze Klasse fehlt, mit mehreren Namen in der Liste; Eintrag nach Anfang oder Teil des Klassennamens trifft keine Klasse | je genau ein Befund, bei der fehlenden Klasse für sie an Stelle ihrer Namen | Neutralbeispiel | allein Methodennamen geprüft; ein Befund je Name der fehlenden Klasse |
| G5 | ein Name von mehreren einer Klasse trifft nicht; ein Feld trägt den Namen | genau ein Befund, für diesen Namen | Neutralbeispiel | Klasse gilt mit einem Treffer als erfüllt; ein Feld genügt |
| G6 | Treffer allein über `-` oder `$` nach dem Namen | kein Befund | Neutralbeispiel | allein der genaue Name zählt |
| G7 | heutiger Bestand | kein Befund, auf jedem gepinnten JDK | `make process-proof-check` | Eintrag mit altem Namen `claimOne_alt` ergänzt; Prüfung allein auf JDK 21, rot am Neutralbeispiel auf JDK 25 |
| G8 | beobachteter Name: deklariert ohne Aufruf; Klasse umbenannt; Methode umbenannt | kein Befund; je ein Befund | Neutralbeispiel | beobachtete Namen ungeprüft; Aufruf verlangt |
| G9 | Eintrag ohne Treffer, zugleich ein Ortsbefund und eine Abweichung von der Sollform | alle drei stehen im Bericht, Exit 1 | Neutralbeispiel | ein Ortsbefund hält den Vergleich mit der Sollform zurück |
| G10 | Eintrag ohne Treffer je allein in `JvmProofPolicy` und allein in `ExpressionProofPolicy` | je ein Befund, der die Liste nennt | Neutralbeispiel | allein eine Liste geprüft |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD Bestand gemessen und bereinigt | Messung vor dem Bau, hier eingetragen; danach G7 |
| `SPEC-082`: Ein Eintrag nennt Klasse, Anfang oder Teil eines Klassennamens, Namen oder Namensanfang | G1, G2, G4, G6 |
| `SPEC-082`: Befund mit Kennung, Exit, Liste, Klasse und Name; je Eintrag einmal; fehlende Klasse | G2, G4, G5, G10 |
| `SPEC-082`: Maß sind die gebauten Klassen, nicht die Sollform; neben anderen Befunden | G3, G9 |
| `SPEC-082`: JDK | G7 |
| `SPEC-082`: beobachtete Aufrufe | G8 |
| `SPEC-082`: Grenze | Ausnahme: kein Befund, hält das Review; die Sensor-Beschreibung nennt sie |
| [ADR-0237](../../adr/0237-eintrag-der-auswahlliste-ohne-treffer.md), Fitness Function: Neutralbeispiele | G1 bis G6 und G8 bis G10, `make process-proof-check` |
| [ADR-0237](../../adr/0237-eintrag-der-auswahlliste-ohne-treffer.md), Fitness Function: gebaute Klassen je JDK | G7, `make process-proof-check` |

## 4. Trigger

**Einplanung** (`open` → `next`): Die ADR und der Text zu `SPEC-082` liegen auf `main`, und §3 ist daran angepasst.
Erfüllt am 2026-12-25; das [Review](../../../reviews/2026-12-25-adr-0237-review.md) nannte die Ergänzungen zum Plan.

**Start** (`next` → `in-progress`):
[slice-775](../done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) liegt in
`done/`, weil er dieselbe Liste ändert; vor dem Bau wird deshalb neu gemessen. Kein Slice in `in-progress/` ändert
`tools/repo/process-proof/` (Ort: die Pläne in `in-progress/`). Der Nutzer hat den Bau nach Angabe des Koordinators am
2026-12-25 freigegeben.

**Reihenfolge:** möglichst vor
[slice-784](../open/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md),
[slice-776](../open/slice-776-driving-ports-im-kontext-einer-activity-sperren.md) und
[slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md), weil sie gehaltene Körper umbauen. Keiner
von ihnen wartet auf diesen Slice.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Messung nennt Einträge, deren Berichtigung neue Körper in die Sollform bringt
  und eine fachliche Prüfung verlangt; sie geht als eigener Slice voraus. Für `known` gilt
  das nicht.
- `in-progress` → `open` (blockiert): Ein Eintrag trifft nur auf einem der JDKs. Das ist nach der ADR ein Befund, und
  seine Ursache liegt im Prüfer; sie wird vorher geklärt.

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

- Bis zu diesem Slice hält allein das Review gehaltene Körper nach einer Umbenennung in der Prüfung. — **Ausgang:** bei
  der Closure.
- Die Messung liegt vor der Closure von slice-775, der die Liste ändert. Auf `main` traf allein `known` nicht; danach
  kann es mehr sein. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Werkzeuge unter
`tools/repo/`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/waechter-verliert-gegenstand-beim-umbau` (zwei
Belege; dieser Slice nimmt ihr den Teil der Umbenennung und ist ihr Ausgang, sobald ein dritter Beleg vorliegt) und
`BEO-ALL/waechter-vor-dem-bestand` (daher zuerst messen).

Alle berührten Sub-Areas GF.
