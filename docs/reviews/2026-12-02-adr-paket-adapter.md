# Review-Report: ADR-Nachzüge Adapter- und Sonstiges-Paket (0005, 0021, 0007) und Reviewer-Skill — 2026-12-02

**Review-Art:** Design — Nachzüge von drei `Proposed`-ADRs gegen die Pflichtpunkte der Entscheidungsvorlage
[`2026-12-02-adr-annahme-wave-002.md`](2026-12-02-adr-annahme-wave-002.md) §3.6 und §3.7, gegen Spezifikation,
Lastenheft, Sicht und die ADRs [0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
[0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md),
[0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) und
[0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md), und gegen die Form nach `v7.0.0` ·
`regelwerk/modul-04-adrs.md`. Nicht geprüft wird gegen die DoD (Verifier).

**Gegenstand:** `0634819` ([ADR-0005](../plan/adr/0005-opentelemetry-collector.md)), `6aec740`
([ADR-0021](../plan/adr/0021-workflow-engine.md)), `784149a`
([ADR-0007](../plan/adr/0007-deploymentunabhaengiges-framework.md)), `6b5a985` (Reviewer-Skill); Stand `6b5a985`.

**Skill:** `.harness/skills/reviewer.md` @ Version 8 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Vorbehalt:** Der Auftraggeber (w3) hat Nr. 5 von [ADR-0021](../plan/adr/0021-workflow-engine.md) mit seinem architect
geschrieben und die Befunde dazu eingearbeitet. Nr. 5 ist deshalb gegen die Spezifikation gelesen, nicht gegen seine
Vorgabe; keiner der vier Diffs ändert Nr. 5. Zählung: **0 HIGH, 2 MEDIUM, 2 LOW, 2 INFO.**

**Eingangs-Kontext:**

- die vier Diffs (`git show <hash>`), Vorlage §3.6 und §3.7; die Berichte
  `adr-paket-kern`, `-persistenz`, `-iam`, `-governance`, `adr-0021-0060-ergaenzung`, `adr-0073`
- Spezifikation: `SPEC-085` (`E2E-009`, `E2E-015`), `SPEC-455`, `SPEC-279` Nr. 3 d), `SPEC-454` Nr. 3, 6, 7, 9,
  `SPEC-082` (`ARCH-NEG-20`), `SPEC-440` Nr. 6 g) und h), `SPEC-441` Nr. 4 d) und Nr. 5, `SPEC-301` Nr. 5 a);
  Sicht `ARC-058`, `ARC-012`
- Code: `blf/core/blf-process` (`ProcessWorker.kt`, `ProcessKernel.kt`), `blf/core/blf-engine` (`ObjectComponent.kt`);
  `.a-check.yml`, `a-check.mk`, CHANGELOG von a-check (`gh api`, Release `0.25.0`)
- offene Slices: Suche nach `ProcessStepPort` und `ARCH-NEG-20` in `docs/plan/planning/`; `slice-071`

---

## Maßstab und Ergebnis je Frage

1. **Präzisiert oder verschiebt?** Keiner der drei Nachzüge verschiebt eine Entscheidung. 0005 verlegt einen Nachweis
   auf den Fall, den die Spezifikation dafür führt; 0021 nimmt eine Ausnahme heraus, die der Code nicht nutzt; 0007
   gleicht einen Satz an 0021 Nr. 2 an.
2. **Pflichtpunkte der Vorlage:**

| ADR | Pflichtpunkt der Vorlage | Stand |
|---|---|---|
| 0005 | `E2E-015` statt `E2E-009` in Folgepflicht, Fitness Function, Trigger | geschlossen (Fall stimmt mit `SPEC-085` überein) |
| 0005 | `ARC-058` in `Schärft:` | geschlossen |
| 0005 | Trigger für den Port | geschlossen (Messgröße je ein Fall; Optionen B und C stimmen mit den Optionen zum Port) |
| 0021 | Fitness-Zeile `ARCH-NEG-20` als akzeptiertes Negativ mit Trigger | teilweise: Form geschlossen, Trigger schon erfüllt, kein Slice (F-1) |
| 0021 | Ausnahme „außer dem Worker in `blf-process`“ bereinigen | in der ADR geschlossen, Spezifikation noch abweichend (F-2) |
| 0021 | Nr. 5 | nicht berührt; gegen die Spezifikation gelesen, kein Befund (siehe N-2) |
| 0007 | Prozessausführung an 0021 Nr. 2 angleichen | geschlossen |
| 0007 | Trigger für „keine Komposition“ | geschlossen; Trigger noch ohne Target (F-4) |
| 0007 | Kopf-Datum | geschlossen |

3. **Neue Fehler:** Alle `Schärft:`-Kennungen der drei ADRs lösen auf (`ARC-058` unter „1. Komponenten-Übersicht“,
   `ARC-012` unter „3. Externe Abhängigkeiten“, die `SPEC-*` auf ihre Überschrift; `make docs-check` grün). Die
   Behauptung „`E2E-009` führt weder Test-Empfänger noch Payload-Scanner“ stimmt mit `SPEC-085` überein, die
   Beschreibung von `E2E-015` in der Fitness-Zeile ebenso. „Der Worker in `blf-process` ruft `ProcessStepPort` nicht“
   stimmt mit `ProcessWorker.kt` (ruft `BackgroundWorkPort.runDue`) und mit `SPEC-279` Nr. 3 d) überein;
   `ProcessStepPort` kommt im Code nirgends vor. Widerspruch zur Spezifikation: F-2.
4. **Form nach Modul 4:** Historie-Zeile mit Verfallsvermerk bei allen drei; kein `slice-`/`wave-`-Kennzeichen im Text
   der drei ADRs; Kopf-Datum gleich der letzten Historie-Zeile; Trigger je Teilentscheidung bei 0005 und 0007.
5. **Fitness Function:** 0005 trägt die Aussage mit `E2E-015`. 0021 führt die Zeile ehrlich als Soll; „Review“ hat
   Warum und zwei Trigger, aber F-1.
6. **Trigger, die schon erfüllt sind:** 0005 und 0007 nicht (`E2E-015`, `OBS-CT` und `conformance-check` melden
   nichts). **0021: ja, F-1.**

---

## Findings

F-1 MEDIUM | quelle: [ADR-0021](../plan/adr/0021-workflow-engine.md) Re-Evaluierungs-Trigger, Modul 4 §Kernidee;
[ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) F-9 | verifizierbar: ja
klasse: Hinnahme mit Trigger, dessen Bedingung am heutigen Stand gilt

- Pfad: `docs/plan/adr/0021-workflow-engine.md` · „a-check das Importverbot für `ProcessStepPort` ausdrückt (Messgröße:
  Release-Notes beim Wechsel des Pins)“
- Befund: Der Pin steht seit `9696288` (07:29, vor dem Nachzug um 07:44) auf a-check `v0.25.0`. Dessen Release-Notes
  (CHANGELOG, „Listen je Schicht“) lassen `forbidden_constructs` an jeder Schicht gelten, nicht mehr nur am Port; die
  Lücke steht als F9 in `docs/plan/adr/belege/0014/a-check-issues/`. Ein Muster `\bProcessStepPort\b` je Driving-Schicht
  außer `blf-process-temporal-driving` ist damit ausdrückbar, und `tools/repo/architecture-check.sh` weist den Schlüssel
  nicht ab. Der Trigger ist erfüllt, die ADR nennt die Hinnahme weiter gültig. Ein Slice, der die Regel baut, steht in
  `open/` nicht (keine Nennung von `ProcessStepPort` oder `ARCH-NEG-20` unter `docs/plan/planning/`), die Zeile
  „kommt mit dem Slice, der die Regel baut“ hat also keinen Träger.
- Grenze meiner Aussage: Ich prüfe nur die Bedingung des Triggers. Das Muster träfe den Namen, nicht allein den Import,
  und ob es nach [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 und
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) zulässig ist, regelt eine
  Folge-ADR und nicht dieser Bericht.

F-2 MEDIUM | quelle: `SPEC-454` Nr. 9, `SPEC-082` `ARCH-NEG-20`, `SPEC-279` Nr. 3 d) | verifizierbar: ja
klasse: ADR folgt einer von zwei widersprüchlichen Stellen der Spezifikation

- Pfad: `docs/plan/adr/0021-workflow-engine.md` · „`ProcessStepPort` importiert kein anderer Driving Adapter, auch kein
  REST- oder gRPC-Adapter einer Komposition“, belegt mit „`SPEC-454` Nr. 6 und Nr. 9“
- Befund: `SPEC-454` Nr. 9 und der Fall `ARCH-NEG-20` nehmen weiter „die Pakete `adapter.driving` von `blf-process`“
  aus; die ADR hat die Ausnahme gestrichen und nennt Nr. 9 als Beleg. Die ADR deckt sich mit `SPEC-279` Nr. 3 d),
  `SPEC-454` Nr. 6 und dem Code, ist aber strenger als die Stelle, die sie zitiert. Das ist ein Wortlaut-Widerspruch zur
  ADR jetzt, keine verschobene Entscheidung (kein Verhalten ändert sich: der Worker ruft den Port nicht), und kein HIGH,
  weil die Spezifikation in sich selbst widersprüchlich ist. Das Beispiel, das der Slice für `ARCH-NEG-20` baut, folgt
  `SPEC-082` und nicht der ADR; der Nachzug von w1 schließt die Lücke, die Annahme der ADR sollte nicht davor liegen.

F-3 LOW | quelle: Reviewer-Skill, Eintrag „Regel, die kein Gate hält“; `SPEC-441` Nr. 5;
[ADR-0021](../plan/adr/0021-workflow-engine.md) Nr. 5 a) |
verifizierbar: nein
klasse: Regel im Skill weiter gefasst als ihre Quelle

- Pfad: `.harness/skills/reviewer.md` · „ein Anhängen an `OutboxStore` außerhalb von `EventWriter`
  (`SPEC-440` Nr. 6 h))“
- Befund: `SPEC-441` Nr. 5 und Nr. 5 a) der ADR begrenzen die Regel auf das Hexagon und nehmen Persistenz-Adapter,
  Testkit und Komposition ausdrücklich aus; der Skill-Satz sagt „außerhalb von `EventWriter`“ ohne diese Grenze, und
  jeder Verstoß dort ist HIGH. Ein Review, das ein `append` im Testkit oder in der Komposition meldet, meldet HIGH ohne
  Anker. Die Regel zu `ProcessStepPort` passt zu `SPEC-279` Nr. 3 d).

F-4 LOW | quelle: [ADR-0007](../plan/adr/0007-deploymentunabhaengiges-framework.md), Modul 4 §Kernidee |
verifizierbar: ja
klasse: Trigger hängt an einem Target, das dieses Repo nicht führt

- Pfad: `docs/plan/adr/0007-deploymentunabhaengiges-framework.md` · „`make conformance-check` einen fachlichen Diff
  meldet, dessen Ursache in der Verdrahtung einer Anwendung liegt“
- Befund: `make conformance-check` steht in keiner Make-Datei und nicht in `harness/README.md` §Sensors; der neue
  Trigger meldet nichts, bis das Target besteht. Der erste Trigger der ADR trägt dasselbe, deshalb LOW. Erfüllt ist
  er nicht.

## Informationen

N-1 INFO | [ADR-0007](../plan/adr/0007-deploymentunabhaengiges-framework.md) nennt jetzt
[ADR-0021](../plan/adr/0021-workflow-engine.md) im `Bezug:`; beide sind `Proposed`. 0007 trägt den Satz zur
Prozessausführung nur, wenn 0021 Nr. 2 gilt: zusammen oder 0021 zuerst annehmen. Zuständig: Orchestrator (§4 der
Vorlage).

N-2 INFO | [ADR-0021](../plan/adr/0021-workflow-engine.md) Nr. 5 gegen die Spezifikation: Der Satz zu
`append` (Nr. 5 a)) stimmt mit `SPEC-441` Nr. 5 und `SPEC-440` Nr. 6 h) überein; der Löschlauf liegt nach `SPEC-301`
Nr. 5 a) im Modul `open-iam-identity`; „Pflicht nach Nr. 6 g)“ trägt über „die übrigen Verträge“. Zwei Hinweise ohne
Befund: Nr. 5 a) sagt „allein `blf-engine`“, die Spezifikation „allein die Umsetzung von `EventWriter`“ —
`ObjectComponent.kt` in `blf-engine` hängt heute direkt an, die Code-Folgepflicht der ADR deckt das. Und der Trigger
„a-check … einen Ort für die Nutzer eines internen Vertrags bekommt“ ist gegen die Release-Notes `0.25.0` (Listen je
Schicht, `allowed_imports`) zu prüfen; ich entscheide ihn nicht. Zuständig: Architect.

---

## Geprüft, ohne Befund

- `docs/plan/adr/0005-opentelemetry-collector.md`: alle Pflichtpunkte geschlossen, Trigger nicht erfüllt, `Schärft:`
  löst auf.
- `docs/plan/adr/0007-deploymentunabhaengiges-framework.md`: Satz und Datum geschlossen; Form in Ordnung.
- `docs/plan/adr/0021-workflow-engine.md` Nr. 5: nicht durch die Diffs berührt; gegen `SPEC-440`, `SPEC-441`,
  `SPEC-454`, `SPEC-465` gelesen, ohne Befund.
- `.harness/skills/reviewer.md`: `make docs-check` grün (Zeilenlänge); die Regel zu `ProcessStepPort` ohne Befund.

## Ergebnis je ADR

| ADR | Urteil |
|---|---|
| 0005 | **annehmbar** |
| 0021 | **mit Nachzug** (F-1: Hinnahme neu bewerten und Träger nennen; F-2: Annahme nach dem Spec-Nachzug zu `SPEC-454` Nr. 9 und `ARCH-NEG-20`) |
| 0007 | **annehmbar**, zusammen mit oder nach 0021 (N-1) |
