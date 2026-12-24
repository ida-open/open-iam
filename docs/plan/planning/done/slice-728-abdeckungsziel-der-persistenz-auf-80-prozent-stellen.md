# Slice slice-728: Abdeckungsziel der Persistenz auf 80 % stellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-019-pruefregeln-und-pruefwerkzeuge](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md) Nr. 1 und
erster Re-Evaluierungs-Trigger ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 (Regel der Untergrenze) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 1 (Ziel 80 %). Keine Anforderung des Lastenhefts;
die Abdeckung ist ein Werkzeug der Entwicklung.

**Berührte Spec-Stellen:** `SPEC-538` · `SPEC-539` · `SPEC-294` Anm. 3 — geändert. `SPEC-537` Anm. 8 Nr. 5 bis 9 —
gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-728.

**Autor:** Claude (Architect, Entwurf). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Für `blf-persistence-postgresql` gilt wieder das Ziel aller Module, 80 % der Zeilen, und die Untergrenze folgt
ihrer Regel von 75 auf 80.

**Herkunft:** [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md) senkte das Ziel auf 75 % und nennt
das Ende selbst: Meldet `make coverage-check` 80 % oder mehr, gilt wieder das Ziel aller Module. Der Bericht vom
2026-12-24 nennt 3456 von 4068 Zeilen, 84,9 %.

**Keine neue ADR:** Den Ausgang legt die geltende fest, und beide Werte steigen. Sie bleibt `Accepted`: Ihre Nr. 2
(Grenzen der ausgenommenen JDBC-Klassen) gilt weiter.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die zehn ausgenommenen JDBC-Klassen — eigene Entscheidung in
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8, ohne Ablauf. Der Nutzer hat
  am 2026-12-24 entschieden: Sie und die zwei Testkit-Module bleiben vorerst ausgenommen.
- Untergrenzen anderer Module — sie steigen mit dem Slice, der ihre Fälle schreibt.
- Die Form der Zeile `ziele:` in `tools/repo/coverage-check.sh` — sie bleibt zulässig, ihre Beispiele auch; ein
  späteres abweichendes Ziel braucht wieder eine ADR.
- Neue Tests — das Ist reicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [x] **Ziel:** Spezifikation und Konfiguration nennen für das Modul kein eigenes Ziel; CZ-1 und CZ-3 sind belegt, ihre
      Mutationen wirken wie beschrieben.
- [x] **Untergrenze:** 80 in Spezifikation und Konfiguration; CZ-2 ist belegt, seine Mutationen rot.

### Abnahme- und Closure-Pflichten

- [x] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit der Prüfung, die sie zeigt.
- [x] Läufe in dieser Reihenfolge: `make test`, `make coverage-check`, `make docs-check-host`, `make gates`, das auch
      `make coverage-fixtures` fährt. Die Werte des Berichts zum Endstand stehen in der Closure-Notiz. Keine E2E: kein
      Auslöser nach `SPEC-542` Anm. 10 Nr. 7; kein eingecheckter Stempel wird ungültig. — Abweichung:
      `stempel/fixtures-coverage-check` wurde ungültig und ist erneuert, siehe §3. `make gates` Exit 0 auf `9e125a567`;
      auf `main` Exit 0 auf `92857fddd`, siehe §7.
- [x] `harness/sensors/coverage-check.md` im selben Commit nachgezogen.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag; sie nennt den Ausgang des eingetretenen Triggers.
- [x] Jedes Risiko aus §6 trägt einen Ausgang.
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md`, `SPEC-538` | update | Wert „80 % der Zeilen je Modul“ ohne den Code-Span der Zeile `ziele:`; in der Bedeutung statt „ein Modul mit anderem Ziel als 80 % steht in der Zeile `ziele:` der Konfiguration (SPEC-537 Anm. 8 Nr. 5)“: „kein Modul hat ein anderes Ziel, die Konfiguration führt darum keine Zeile `ziele:` (SPEC-537 Anm. 8 Nr. 5)“ |
| `spec/specification.md`, `SPEC-539` | update | `blf-persistence-postgresql 80` |
| `spec/specification.md`, `SPEC-294` Anm. 3 | update | „sowie die Zeile der Untergrenzen (SPEC-539) der Abdeckung mit …“; die Ziele entfallen |
| `spec/specification.md`, Historie | update | eine Zeile ohne Slice und ADR |
| `tools/repo/coverage/untergrenzen.txt` | update | Untergrenze 80; Zeile `ziele:` entfällt ganz, weil 80 dort kein zulässiger Wert ist; Kopfkommentar |
| `.d-check.yml` | update | Pin `coverage-line-target` und sein Teil des Kommentars entfallen: Ohne Zeile meldet er `pinsync-no-match` |
| `harness/sensors/coverage-check.md` | update | §Ziele: kein Modul mit eigenem Ziel, kein Pin |
| `docs/plan/adr/README.md` | update | Status von [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md): „Accepted; Ziel nach Nr. 1 ausgelaufen“ |
| `tools/repo/coverage-check.sh` | update | Kopfkommentar: `SPEC-538` nennt allein das Ziel 80 jedes Moduls; kein Verhalten |
| `stempel/fixtures-coverage-check` | update | vom Lauf `make coverage-fixtures` geschrieben, siehe Abweichung |

**Abweichung nach dem Review:** Der Kopfkommentar des Skripts nannte noch eigene Ziele in `SPEC-538`. Das Skript gehört
zum Eingang von `fixtures-coverage-check`; seine Änderung macht diesen Stempel ungültig. Entgegen der Annahme in §2,
kein eingecheckter Stempel werde ungültig, ist er darum mit `make coverage-fixtures` erneuert. Kein anderer Stempel ist
betroffen, und ein E2E-Auslöser ist die Änderung nicht.

| Zelle | Träger | Erwartung | Mutation |
|---|---|---|---|
| CZ-1 Ziel 80 % | `make coverage-check`, Bericht | Exit 0; für das Modul `ziel` 80, `abstandZiel` 0.0 | Zeile `ziele:` bleibt mit 75: der Bericht nennt `ziel` 75; mit 80: Exit 2 |
| CZ-2 Untergrenze 80 | `make coverage-check`, `make docs-check` | `untergrenze` 80 und `regelUntergrenze` `null`, kein Hinweis zum Modul; Pin `coverage-line-floor` grün | Konfiguration bleibt bei 75: `pinsync-mismatch`; 85 in der Konfiguration: Exit 1 |
| CZ-3 Pin der Ziele entfällt | `make docs-check` | grün | Pin bleibt: `pinsync-no-match` |

**Satztabelle:** `SPEC-538` CZ-1 und CZ-3 · `SPEC-539` CZ-2 · `SPEC-294` Anm. 3 CZ-3.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Nutzer hat den Bau am 2026-12-24 freigegeben, `slice-696` und `slice-722`
liegen auf `main`, `make coverage-check` auf `main` nennt für das Modul mehr als 80 % der Zeilen, und kein Slice in
`in-progress/` ändert `tools/repo/coverage/untergrenzen.txt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `open` (blockiert): Das Ist liegt nach dem Zusammenführen mit `main` bei 80 % oder darunter.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` ist grün, und die Closure-Notiz nennt Review, Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Ohne Pin fällt eine spätere Zeile `ziele:` in der Konfiguration, die `SPEC-538` nicht nennt, keinem Lauf auf. Das Ziel
  ist keine Schwelle; die Untergrenze bleibt gepinnt, und ein gesenktes Ziel liest das Review. Wer wieder ein Ziel
  einträgt, trägt auch den Pin ein. — **Ausgang:** weiter offen, im Register unter
  [Wert der Konfiguration ohne Abgleich](../observations/BEO-ALL/konfigurationswert-ohne-abgleich/observation.md).
  Die Probe zu CZ-1 zeigt es: Mit `ziele:` und 75 bleiben `make docs-check` und `make coverage-check` grün.
- Nach der Anhebung wird `make gates` rot, sobald das Modul rund 250 Zeilen ohne Test dazubekommt. — **Ausgang:**
  entfallen
  als Risiko dieses Slice. Bis zur Closure ist es nicht eingetreten, und das Rot ist die gewollte Wirkung der
  Untergrenze. Nachgerechnet sind 252 ungedeckte Zeilen mehr noch grün, ab 253 ist das Gate rot.

## 7. Closure-Notiz

**Closure, 2026-12-24.** Für `blf-persistence-postgresql` gilt wieder das Ziel aller Module, 80 % der Zeilen. Die
Untergrenze steht nach ihrer Regel auf 80 statt 75.

**Werte des Berichts** `coverage-check.json` aus `make gates` auf `9e125a567`:

| Modul | Zeilen | Untergrenze | Ziel | Abstand zum Ziel | Ergebnis |
|---|---|---|---|---|---|
| `blf-persistence-postgresql` | 3456 von 4068 (84,9 %) | 80 | 80 | 0,0 | `PASS` |

- **Ausgang des Triggers:** Der erste Re-Evaluierungs-Trigger von
  [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md), 80 % oder mehr, ist eingetreten und vollzogen.
  Nr. 1 ist damit ausgelaufen. Nr. 2 (Grenzen der ausgenommenen JDBC-Klassen) und Nr. 4 gelten weiter; die ADR bleibt
  `Accepted`, eine Folge-ADR braucht es nicht. Der zweite Trigger, 75 % nicht erreichbar, ist gegenstandslos.
- **Was hat funktioniert:** Die ADR nannte ihr Ende selbst, mit Messgröße und Folge. Der Bau brauchte darum keine neue
  Entscheidung, und jede Zelle ließ sich mit einem kurzen Lauf belegen.
- **Was ging anders als geplant:** Der Plan nahm an, dass kein eingecheckter Stempel ungültig wird. Die Korrektur zu F-1
  änderte einen Kommentar in `tools/repo/coverage-check.sh`; das Skript ist Eingang von `fixtures-coverage-check`.
  `make coverage-fixtures` hat den Stempel erneuert, siehe §3.
- **Berichte:** [Plan-Review](../../../reviews/2026-12-24-slice-728-plan-review.md): F-1 vor dem Bau berichtigt.
  [Review](../../../reviews/2026-12-24-slice-728-review.md): 1 LOW, 1 INFO, nicht blockierend.
  [Verifikation](../../../reviews/2026-12-24-slice-728-verifikation.md): kein Befund.
  - F-1 (Kommentar nennt entfallenen Inhalt): behoben, der Kopfkommentar nennt allein das Ziel 80.
  - F-2 (Folgezeile im Index nicht nachgezogen): angeglichen. Der ADR-Index nennt bei
    [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) und
    [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) jetzt, dass diese Ablösung allein das Ziel der
    Persistenz betraf und ausgelaufen ist. Sonst läse man dort weiter ein abweichendes Ziel.
- **Läufe zur Closure:** `make gates` Exit 0 auf `9e125a567`, der Gate-Nachweis nennt diesen Commit. Die Verifikation
  lief auf `eeb128d1d`; danach änderten sich bis `9e125a567` nur die Berichte, der Plan, der Kopfkommentar des Skripts
  und der Stempel seiner Beispiele. Der Merge von `main` (`b76285317`) brachte allein `spec/specification.md` und einen
  Bericht, keinen Code; die Werte oben gelten weiter. E2E ist nicht geschuldet: Der Diff ändert keinen Auslöser nach
  `SPEC-542` Anm. 10 Nr. 7. `stempel.sh check` nennt keine Einheit ohne gültigen Stempel.
- **Lauf auf `main`:** `make gates` Exit 0 auf `92857fddd`, dem Merge dieses Slice.
- **Lerneintrag, benannte Lücke:** Kein Lauf meldet, dass der Re-Evaluierungs-Trigger einer ADR eingetreten ist. Der
  Bericht von `make coverage-check` nannte die 84,9 % schon, und keine Closure-Notiz hielt es fest; aufgefallen ist es
  im Plan-Review von slice-727 (F-3), das nach etwas anderem suchte. Die Prüfung aus slice-727 sieht allein Ausnahmen
  von `make solid-check`. Bis es eine Regel gibt, findet es erst das Trigger-Audit der Wellen-Closure.
- **Beobachtungs-Register:** Belege zu
  [ADR-Trigger ohne Übergabe](../observations/BEO-ALL/adr-trigger-ohne-uebergabe-an-das-audit/evidence/slice-728.md)
  (der eingetretene Trigger),
  [Kommentar neben dem Code](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-728.md) (F-1)
  und neu
  [Wert der Konfiguration](../observations/BEO-ALL/konfigurationswert-ohne-abgleich/evidence/slice-728.md)
  (Risiko 1). `BEO-ALL/befristete-ausnahme-ohne-aufloesenden-slice` bekommt keinen Beleg: Das gesenkte Ziel war keine
  Ausnahme von einem Gate und hatte keinen Ablauf; gefehlt hat die Übergabe eines Triggers, und dafür gibt es den
  ersten Eintrag.
- **Risiken aus §6:** eines weiter offen im Register, eines entfallen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default, `ALL`); keine eigene Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/befristete-ausnahme-ohne-aufloesenden-slice` ist verwandt: Hier
blieb ein eingetretener Trigger ohne Slice. Ob er als Beleg zählt, entscheidet die Closure.

**Modus-Begründungsblock:** alle berührten Sub-Areas GF.
