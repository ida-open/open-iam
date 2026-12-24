# Verifikations-Report: slice-634 — Quelle der Gleichheitsformen beim Start, Aufruf von `keys` — 2026-12-24

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-634`, Zweig `slice-634`, Basis `4ce502cbe`, Stand `2b32a01ec`. Produktstand ist `8f597fe37`;
`82f69a388` und `2b32a01ec` ändern allein Stempel und Matrix.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-634` §1 bis §8, die Stellen zu ihm in `slice-615`
- SPEC-235 Nr. 1, SPEC-388 Nr. 1, SPEC-101, SPEC-082 (`ARCH-NEG-11`, Aufruf von `keys`), SPEC-542 Anm. 10 Nr. 6 und 7
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
- [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) mit Fitness Function,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten
- Laufprotokolle des Implementers (außerhalb des Repos), Stempel und Gate-Nachweis. Ein Review-Report lag nicht vor.

---

## Kritikalität

- **Start: sicherheitskritisch.** Die Quelle trägt den Vergleich pseudonymisierter Werte allein über lesbare Schlüssel
  ([LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)). Startet eine
  Installation ohne sie oder bindet sie ohne Dekorator, kann eine spätere Regel über einen vernichteten Schlüssel
  entscheiden. Q1a bis Q4 sind deshalb selbst mutiert.
- **Architekturregel: sicherheitskritisch.** Sie hält den Schlüsselbestand hinter der Pseudonymisierung. Die Mutationen
  zu Q5 bis Q7 sind am Protokoll des Implementers geprüft, nicht wiederholt.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Start | erfüllt | Q1a bis Q3 rot unter jeder Mutation. Fehler `PORT_NOT_CONFIGURED` mit `PolicyDataSource`, vor der ersten Verbindung |
| Architekturregel | erfüllt | Muster in `.a-check.yml`, Beispiel B47; 47 Beispiele, 107 Befunde wie erwartet; 17 Mutationen je mit der erwarteten Abweichung |
| Jede Zelle mit Fall und roter Mutation, Satztabelle stimmt | erfüllt bis auf Q4 an der gebauten Komposition | V-1 |
| `make e2e-embedded` vor dem Review, mit Exit und Commit | erfüllt | Protokoll: Exit 0 auf `82f69a388`, 1255 s; 276 Fälle, 0 Fehler, 0 übersprungen. Im Repository steht die Angabe noch nicht (V-2) |
| `@spec` und Matrix | erfüllt auf dem Zweig | `make spec-abdeckung` Exit 0 auf `8f597fe37`, 0 Befunde. Nach dem Merge von `main` neu zu erzeugen |
| `make stempel-check` ohne ungültige Integrations- oder Generator-Einheit | erfüllt auf dem Zweig | selbst gefahren, Exit 0; `make integration-test` übernimmt 5 Einheiten |
| E2E an der Closure | offen, geschuldet | Auslöser liegt vor, siehe unten |
| `make gates` grün | erfüllt auf dem Zweig | Exit 0 auf `2b32a01ec`; Nachweis passt zu Commit, Baum und Arbeitsstand |
| Review | offen | läuft parallel |
| Closure-Notiz, Register, Ausgang der Risiken, Paarungen | offen | §7 leer, §6 „bei der Closure“ |

Keine Zeile der DoD sagt zu, was §1 ausschließt: Die Übergabe der Quelle an die Auswertung nennen Plan und Sensor als
Sache von `slice-615`.

## Zellen

| Zelle | Eigene Mutation | Ergebnis |
|---|---|---|
| Q1a | Pflicht nur mit `blf-policy`; nur für den Typ `identity`; nur wenn jeder Typ ein `DETERMINISTIC`-Attribut hat | je 3 Fälle rot |
| Q1b | Teilnehmer nicht geprüft; statt der Sicht der Auswertung die stets vorhandene der Autorisierung gebunden | rot |
| Q1c | Pflicht nur an `DETERMINISTIC` | 3 Fälle rot |
| Q2 | Komposition bindet nur mit `blf-policy`; Voreinstellung ohne Quelle; Teilnehmer fehlt im Startblock oder in der Modulliste | rot |
| Q3 | Pflicht bei jeder Pseudonymisierung; Pflicht immer | je 2 Fälle rot |
| Q4 | Sicht fehlt ohne `blf-policy`; ohne Dekorator, auch nur ohne `blf-policy`; Dekorator ohne Schlüssel; Quelle immer angefordert; Quelle nur zu einem Teil der Typen | rot |
| Q4 | `PolicyQuellen`: Autorisierung, Vergleich oder Vorschau lesen ohne `blf-policy` | je 1 Fall rot |
| Q4 | Basiskomposition übergibt `modelPolicyBound = true` statt ihres Schalters | **grün**, V-1 |

Am Protokoll geprüft, Stand `8f597fe37`:

- **Q5:** Auf `.keys(` verengt fehlen die Fundstellen ohne Punkt in derselben Zeile. Ohne den Zweig für den Verweis und
  ohne Leerraum vor `(` fehlt je die passende Fundstelle.
- **Q5r:** Jeder Zweig des Musters und die Backticks haben eine Fundstelle, die allein mit ihnen verschwindet.
- **Q5o:** Ohne `composition_root: forbid` und bei jeder geweiteten Zone fehlen genau die Klassen des Orts.
- **Q6:** Ohne die Ausnahme für `fun` und ohne `blf-security` kommen Befunde in den Gegenproben hinzu.
- **Q7:** Ohne Testkit oder E2E-Quellsatz kommen Befunde im Arbeitsbaum hinzu.

Dass die Prüfung vor dem Verbindungsvorrat stehen muss, belegt das Protokoll eines früheren Baus: Dort war der Fall zu
Q1b rot, weil der Bau die Datenhaltung schon berührt hatte.

## Selbst gefahren

- Eine Wegwerfkopie von `2b32a01ec`, danach gelöscht. 22 schaltbare Mutationen gegen die 16 Fälle von
  `ParticipantPortsTest`, `GleichheitsformenStartTest` und `PolicyQuellenTest` in einem Gradle-Lauf, Exit 0. Ohne
  Mutation sind alle 16 grün, vor und nach der Reihe. Ein Aufruf davor endete mit Exit 1 vor jedem Test, weil ich ein
  Target nannte, das es nicht gibt.
- `make stempel-check` als Skript im Arbeitsbaum, ohne Docker: gültig.
- Merge-Probe gegen `main` (`f5a2aa576`) ohne Arbeitsbaum. Im Ergebnis steht `keys` in den Hauptquellen außerhalb der
  erlaubten Orte allein in vier Deklarationen nach `fun`. Den Lauf der Regel ersetzt das nicht.
- Nicht gefahren: E2E-Targets, `make gates`, `make architecture-fixtures`.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Q4 nennt die Basiskomposition ohne `blf-policy` und die Mutation „Autorisierung liest die Quelle ohne `blf-policy`“. Belegt ist sie an `PolicyQuellen`. Übergibt die Basiskomposition `true` statt `tenantPolicyEnabled`, bleiben alle 16 Fälle grün. Rechte ändert das nicht: Ohne `blf-policy` bindet sie `GrantPolicy` über die Rechte des Aufrufs. Ob ein anderer Fall aus `make test` es findet, ist nicht geprüft | Plan §3 Q4, SPEC-388 Nr. 1 | `Basiskomposition.kt:311`, `GleichheitsformenStartTest.kt` | ja, Mutation | Beleg an der Klasse statt an der Verdrahtung |
| V-2 | LOW | Exit und Commit der Läufe stehen allein in Protokollen außerhalb des Repositorys; §7 ist leer. Ein Vergleich mit §7 ist deshalb nicht möglich. Die Protokolle passen zu Stempeln, Commits und Nachweis | DoD, [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) | Plan §7 | ja, lesend | Laufangabe nicht im Repository |
| V-3 | INFO | Die Basiskomposition verlangt den `PseudonymKeyProvider` weiter nur bei Attributen von `identity`; SPEC-235 Nr. 1 verlangt ihn bei jeder solchen Definition. Bestand, im Plan §6 benannt. Ohne ihn liefert die neue Sicht `POLICY_UNAVAILABLE` und keine Form. Ein Träger fehlt | SPEC-235 Nr. 1, Plan §6 | `Basiskomposition.kt:277` | ja, lesend | Rest ohne Träger |
| V-4 | INFO | Die Regel meldet auch Deklarationen nach `fun` mit Klammer in den Typparametern oder mit dem Namen in Backticks. SPEC-082 nimmt die Deklaration nach `fun` aus und nennt das unter „Mehr als nötig“ nicht. Strenger als verlangt; der Sensor sagt es | SPEC-082 | `.a-check.yml:360`, `harness/sensors/architecture-check.md` Nr. 14 | ja, lesend | Grenze nur im Sensor |
| V-5 | INFO | Der Fall zur Voreinstellung sagt, sie binde die Quelle des Persistenzadapters. Er belegt, dass sie eine Quelle liefert und der Start gelingt, nicht welche | `AGENTS.md` §3.7 | `GleichheitsformenStartTest.kt`, letzter Fall | ja, lesend | KDoc sagt mehr als der Fall |

**Vorschläge:**

- V-1: Ein Fall baut die Komposition ohne `blf-policy` mit einer Quelle, deren `view` wirft, und stellt eine
  autorisierte Anfrage. Er wird unter der Mutation rot. Das passt in diesen Slice.
- V-2: §7 nennt je Lauf Target, Exit und Commit, auch den Lauf vor dem Review.
- V-3: Die Closure legt einen Slice an oder nennt einen bestehenden, der diesen Punkt in seine DoD nimmt.
- V-4: Ein Halbsatz unter „Mehr als nötig“ in SPEC-082 bei der nächsten Änderung dort. Dann kann auch „bis diese Regel
  samt Beispiel in `.a-check.yml` steht, hält ihn das Review“ entfallen.
- V-5: „bindet eine Quelle“ im KDoc und im Namen, oder den Typ prüfen.

## Plan gegen Code

- Alle Dateien aus §3 sind geändert, außer `harness/README.md`. Ihre Zeilen zu `make architecture-check`,
  `make architecture-fixtures` und `make test` nennen Textmuster, Gegenproben und Start schon allgemein und bleiben
  richtig. Die Sensor-Beschreibungen sind nachgezogen.
- Zusätzlich geändert, nicht in §3: `PolicyDatenTestTypes.kt` mit einem Testtyp für Q3. Unbedenklich.
- `docs/user/komposition.md` und `docs/user/pseudonymisierung.md` nennen die Pflicht mit und ohne `blf-policy` und den
  Port im Fehler, wie der Code.
- `soll.tsv` ersetzt die zwei Konstruktorzeilen der Basiskomposition; `make process-proof-check` lief in `make gates`.
- Matrix: Der Zuwachs bei SPEC-101, SPEC-235, SPEC-240 und SPEC-388 folgt aus den neuen Kennungen. Bei SPEC-341 zählt
  der neue Fall über die Kennung der Klasse `ParticipantPortsTest`.

## Läufe des Implementers

| Lauf | Stand | Exit | Abgleich |
|---|---|---|---|
| `make test` | `8f597fe37` | 0 | Hashes der Einheiten der Referenzanwendung gleich den Stempeln in `82f69a388` |
| `make contract-test`, `make integration-test`, `make spec-abdeckung` | `8f597fe37`, offen nur Stempel und Matrix | 0 | Stempel gültig |
| `make e2e-embedded` | `82f69a388` | 0 | Laufnachweis im Arbeitsbaum, 276 Fälle |
| `make gates` | `82f69a388` | 0 | schreibt den Stempel in `2b32a01ec` |
| `make gates` | `2b32a01ec` | 0 | Nachweis passt zum Stand |

## Auslöser der E2E

Der Diff ändert Dateien unter `referenzanwendung/`, also einen Auslöser nach SPEC-542 Anm. 10 Nr. 7. Die Closure fährt
`make e2e-embedded` und `make keycloak-e2e-embedded` nacheinander nach dem letzten Merge von `main`. Der Lauf vor dem
Review ersetzt das nicht.

## Verdikt

**Nicht blockierend.** Beide Liefer-Punkte sind gebaut und belegt. V-1 ist eine kleine Beleglücke ohne Wirkung auf
Rechte; sie lässt sich in diesem Slice schließen.

## Ausstehend für die Closure

1. V-1 schließen oder Q4 auf die belegte Stufe eingrenzen.
2. `main` mergen: Es enthält inzwischen `slice-631`. Ein Konflikt entsteht allein in der Matrix; sie wird neu erzeugt.
3. Danach `make test`, `make integration-test`, `make spec-abdeckung` und `make gates`, Stempel committen,
   `make stempel-check` ohne Docker. `slice-631` ändert Persistenz, Engine, Policy und Testkit, also auch deren Stempel.
4. Beide E2E-Targets auf dem Stand für `main`, mit Exit und Commit in §7 (V-2).
5. Review-Report und dieser Report unter `docs/reviews/`.
6. Ausgang der drei Risiken: Das erste ist entfallen, das Muster ist ausdrückbar. Das zweite ist nach dem Lauf vor dem
   Review nicht eingetreten; der Lauf an der Closure bestätigt es. Das dritte bleibt offen, ihm fehlt ein Träger (V-3).
7. Lerneintrag, Beobachtungs-Register, Häkchen der DoD, die drei Paarungen bei der Welle.
