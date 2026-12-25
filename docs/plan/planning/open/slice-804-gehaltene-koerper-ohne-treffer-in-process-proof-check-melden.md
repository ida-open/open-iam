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
[ADR-0149](../../adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md)

**Berührte Spec-Stellen:** `SPEC-082` (Struktur-Fitness der Prozesswirkung, `PROCESS-STRUCTURE-01` bis
`PROCESS-STRUCTURE-05`) · `SPEC-005` Nr. 7 — die Festlegung zur neuen Befundart schreibt vorher der Architect.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

**Ziel:** `make process-proof-check` meldet jeden Eintrag in `JvmProofPolicy.java`, auf den kein Körper der gebauten
Klassen mehr passt.

**Anlass:** Im Review zu [slice-775](../in-progress/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md)
(2026-12-25, F-1) fielen nach einer Umbenennung 31 gehaltene Körper aus der Prüfung, und das Gate blieb grün. Die Liste
wählt die Körper nach Namen aus; wer danach `soll.tsv` fortschreibt, entfernt die Zeilen ohne Befund.

**Tragen ADR und Spezifikation das schon?** Nein, der Architect geht voraus.

- [ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) verlangt, dass eine
  abweichende Quellbrücke in die geprüfte Form aufgenommen wird, und `SPEC-082` lässt ein fehlendes Hauptartefakt mit
  Befund enden. Beide sagen nichts über einen Eintrag der Auswahlliste, der ins Leere zeigt.
- Die Befundarten sind in `SPEC-082` als `PROCESS-STRUCTURE-01` bis `PROCESS-STRUCTURE-05` abgeschlossen aufgezählt;
  keine passt. Eine neue Fehlerklasse braucht nach dem Baseline-Regelwerk `modul-04-adrs.md` §Kernidee eine eigene ADR.
- Eine Lockerung ist es nicht: Die bestehenden Befunde bleiben.

**Fragen an den Architect:**

1. Kennung und Wortlaut der Befundart und Exit. Vorschlag: `PROCESS-STRUCTURE-06`, Exit 1, die Meldung nennt den
   Eintrag.
2. Gilt sie auch für `ExpressionProofPolicy.java`? Vorschlag: ja, die Auswahl nach Namen ist dieselbe.
3. Gilt sie für die Namen beobachteter Aufrufe in `observedCall`? Vorschlag: nein, sie wählen keinen Körper aus.

**Ist, vorläufig gemessen** (2026-12-25, Abgleich der Listen mit der eingecheckten Sollform auf `37d92bba7`, ohne Lauf
des Gates):

| Liste und Stand | Einträge ohne Treffer |
|---|---|
| `JvmProofPolicy.java`, `main` | keiner |
| `ExpressionProofPolicy.java`, `main` | einer: `known` an `RulePackageReader` |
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
- [ ] **Befund:** Der Lauf meldet jeden Eintrag ohne Treffer nach der Festlegung des Architects, auf beiden JDKs und
      unabhängig vom Inhalt der Sollform. G1 bis G7 sind belegt, ihre Mutationen rot.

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
| `tools/repo/process-proof/JvmProofPolicy.java` | update | Einträge als aufzählbare Liste, Auswahl und Prüfung lesen dieselbe |
| `tools/repo/process-proof/ExpressionProofPolicy.java` | update | ebenso, falls der Architect Frage 2 bejaht; Eintrag `known` |
| `tools/repo/process-proof/JvmShapes.java`, `tools/repo/process-proof/ProcessProofFitness.java` | update | Treffer je Eintrag, Befund und Bericht |
| `tools/repo/process-proof/NeutralFixtures.java`, `tools/repo/process-proof/fixtures/NeutralProof.java` | update | rotes und grünes Neutralbeispiel |
| `harness/sensors/process-proof-check.md`, `harness/README.md` §Sensors | update | Befundart, Beispiel, Grenze zu slice-651 |

**Matrix** (vorläufig, bis zur Festlegung):

| Zelle | Stand des Eintrags | Erwartung | Träger | Rote Mutation |
|---|---|---|---|---|
| G1 | Klasse und Methode vorhanden | kein Befund | Neutralbeispiel | jeder Eintrag gilt als leer |
| G2 | Methode umbenannt, Eintrag und Sollform nicht | Befund mit dem Eintrag | Neutralbeispiel | Prüfung entfällt |
| G3 | wie G2, Sollform an den neuen Stand angepasst | derselbe Befund | Neutralbeispiel | Prüfung vergleicht mit der Sollform statt mit den Klassen |
| G4 | ganze Klasse fehlt; Eintrag nach Anfang des Namens trifft keine Klasse | je ein Befund | Neutralbeispiel | allein Methodennamen geprüft |
| G5 | ein Name von mehreren einer Klasse trifft nicht | genau ein Befund, für diesen Namen | Neutralbeispiel | Klasse gilt mit einem Treffer als erfüllt |
| G6 | Treffer allein über `-` oder `$` nach dem Namen | kein Befund | Neutralbeispiel | allein der genaue Name zählt |
| G7 | heutiger Bestand | kein Befund, auf jedem gepinnten JDK | `make process-proof-check` | Eintrag mit altem Namen `claimOne_alt` ergänzt; Prüfung allein auf einem JDK |

Die Satztabelle zur Festlegung des Architects trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

**Einplanung** (`open` → `next`): Die ADR und der Satz in `SPEC-082` zur Befundart sind angenommen und liegen auf
`main`; Matrix und Satztabelle in §3 sind daran angepasst und reviewt.

**Start** (`next` → `in-progress`):
[slice-775](../in-progress/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md) liegt in
`done/`, weil er dieselbe Liste ändert. Kein Slice in `in-progress/` ändert `tools/repo/process-proof/` (Ort: die Pläne
in `in-progress/`). Der Nutzer hat den Bau freigegeben; die Freigabe steht aus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Messung nennt Einträge, deren Berichtigung neue Körper in die Sollform bringt
  und eine fachliche Prüfung verlangt; sie geht als eigener Slice voraus.
- `in-progress` → `open` (blockiert): Ein Eintrag trifft nur auf einem der JDKs; der Architect entscheidet, ob das ein
  Befund ist.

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
- Die vorläufige Messung liest die Sollform, nicht die gebauten Klassen. — **Ausgang:** bei der Closure.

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
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/waechter-verliert-gegenstand-beim-umbau` (dieser Slice
nimmt ihr den Teil der Umbenennung) und `BEO-ALL/waechter-vor-dem-bestand` (daher zuerst messen).

Alle berührten Sub-Areas GF.
