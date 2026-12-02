# Review-Report: ADR-Nachzüge Kern-Paket (0002, 0003, 0009, 0046, 0050) — 2026-12-02

**Review-Art:** Design — Nachzüge von fünf `Proposed`-ADRs gegen die Pflichtpunkte der Entscheidungsvorlage
[`2026-12-02-adr-annahme-wave-002.md`](2026-12-02-adr-annahme-wave-002.md) §3.1, gegen Spezifikation, Lastenheft, Sicht
und die ADRs [0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md),
[0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und
[0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md), und gegen die Form nach `v7.0.0` ·
`regelwerk/modul-04-adrs.md`. Nicht geprüft wird gegen die DoD (Verifier).

**Gegenstand:** `9cc38d3` ([ADR-0002](../plan/adr/0002-code-first-objektmodell.md)), `55cbfc6`
([ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md)), `6569d78`
([ADR-0009](../plan/adr/0009-zentraler-business-logic-catalog.md)), `c0eb553`
([ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md)), `68024fa`
([ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md)); Stand `68024fa`. Nachträglich
gelesen: der Bericht `docs/reviews/2026-12-02-adr-0073.md` (`origin/main` `0c36004`), besonders F-3, F-4 und
F-9.

**Skill:** `.harness/skills/reviewer.md` @ Version 7 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Vorbehalt:** Der Auftraggeber (w3) hat keine der fünf ADRs und keinen der Nachzüge geschrieben. Er hat
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) geschrieben und dabei die Fragen zu
[0021](../plan/adr/0021-workflow-engine.md) Nr. 5 und [0037](../plan/adr/0037-aufbau-der-referenzanwendung.md) Nr. 9
entschieden. Keiner der fünf Diffs ändert Nr. 5 von 0021 oder Nr. 9 von 0037; 0046 nennt 0021 und 0060 allein im Kopf
unter `Bezug`.

**Eingangs-Kontext:**

- die fünf Diffs (`git show <hash>`), die Vorlage §3.1 und §5 Querbefunde
- `Schärft:` je ADR; die Abschnitte der Spezifikation `SPEC-076`, `SPEC-082`, `SPEC-035`, `SPEC-041`, `SPEC-352`,
  `SPEC-386`, `SPEC-401`, `SPEC-460`, `SPEC-461` und `SPEC-253`;
  [`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [`LH-FA-01`](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code);
  `ARC-025`
- `harness/sensors/architecture-check.md` §Grenze; offene Slices `slice-061` und `slice-074`
- `AGENTS.md` §3; Skill Version 7

---

## Maßstab und Ergebnis je Frage

1. **Präzisiert oder verschiebt?** Keiner der fünf Nachzüge verschiebt eine Entscheidung. `access_offer` in 0002 gleicht
   die ADR an `SPEC-253` Nr. 8 an; die Trigger in 0003, 0009, 0046 und 0050 fügen Bedingungen hinzu, ändern aber keine
   Wahl. Die Grenze in 0046 benennt eine Lücke, die `slice-061` führt.
2. **Pflichtpunkte der Vorlage:**

| ADR | Pflichtpunkt der Vorlage | Stand |
|---|---|---|
| 0002 | `access_offer` als vierter erweiterbarer Typ, geschlossene Menge | geschlossen (stimmt mit `SPEC-253` Nr. 8 überein) |
| 0002 | Fitness Function auf das Geprüfte einschränken (Allowlist, Sperrliste) | geschlossen (stimmt mit Sensor-Grenze 3) |
| 0002 | Teil Logik als Review oder Soll ausweisen | teilweise: ausgewiesen als Review, der Ausgang ist unvollständig (F-1) |
| 0003 | je Teilentscheidung Trigger oder „permanent“ (fünf) | geschlossen, alle fünf mit Messgröße |
| 0003 | Kopf-Datum und Geschichte angleichen | geschlossen |
| 0009 | `ARCH-NEG-07` als Review oder Soll führen | geschlossen als Form; Trigger der Review-Lücke fehlt (F-3) |
| 0009 | optional Trigger zum Audit | geschlossen |
| 0046 | Grenze der eigenen Policy in der Bedrohungszeile | geschlossen (stimmt mit `SPEC-386` Kopf und 0043 Nr. 5) |
| 0046 | `ARCH-NEG-19` als Soll oder Review | geschlossen als „Beispiel kommt mit dem Slice“, Reichweite offen (F-2) |
| 0046 | Trigger Nr. 6 und Nr. 7 | geschlossen |
| 0046 | optional Lücke aus `slice-061` als Grenze | geschlossen; Ausgang „offen“ trägt `slice-061` in `open/` |
| 0050 | `ARC-025` in `Schärft:` | geschlossen |
| 0050 | Trigger Nr. 3 und Nr. 5 | teilweise: Nr. 5 geschlossen, Nr. 3 offen (F-4) |

3. **Neue Fehler:** keiner gegen Spezifikation, Lastenheft oder eine Accepted-ADR. Alle `Schärft:`-Kennungen der fünf
   ADRs lösen auf eine vorhandene Section oder Zeile auf (maschinell geprüft: Überschriften `SPEC-*`, `LH-*`, Zeilen
   `ARC-*`). Behauptungen über a-check:
   0002 „Allowlist der Build-Datei, Sperrliste im Quelltext, Logik nicht“ stimmt mit
   `harness/sensors/architecture-check.md` Grenze 3 überein; 0009 „`HEX-06`“ stimmt mit Grenze 7 überein.
4. **Form nach Modul 4:** Historie-Zeile mit Verfallsvermerk bei allen fünf; kein `slice-`/`wave-`-Kennzeichen im Text
   der fünf ADRs; Kopf-Datum und letzte Historie-Zeile gleich.
5. **Fitness Function:** siehe F-1 bis F-3 und §Abhängigkeiten von
   [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Zeile „Review“ für den Logik-Teil von `ARCH-NEG-12` ist ein akzeptierter Ausgang, ohne dass die ADR einen Trigger nennt, der einen übersehenen Verstoß meldet; die drei Trigger betreffen [`LH-FA-01`](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), Framework-Felder und Mandanten. Das Interim „bis ein Test in `make test` sie hält“ hat keinen Slice in `open/`: `slice-074` schließt „Logik im Typmodul“ ausdrücklich aus. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Bedrohung, Grenze, Ausgang | `docs/plan/adr/0002-code-first-objektmodell.md` · „Logik im Typmodul hält das Review“ | nein | Review als Ausgang ohne Trigger und ohne Slice für das Interim |
| F-2 | MEDIUM | Die Zeile `ARCH-NEG-19` nennt „Kein Modul einer Activity importiert einen Driving Port“ mit `make architecture-check`; `SPEC-401` Nr. 3 d) lässt die Regel „das Testkit für Anwendungen“ liefern. Ein Lauf über `.a-check.yml` dieses Repos trifft nur Module dieses Repos; ob und wie die Regel Module einer Anwendung erreicht, nennt die ADR nicht. | `SPEC-401` Nr. 3 d), `SPEC-082` `ARCH-NEG-19`; Skill, MEDIUM „Wächter-Rand“ | `docs/plan/adr/0046-urheber-und-prozessbefehle.md` · „a-check drückt das als Import aus; das Beispiel kommt mit dem Slice“ | nein | Prüfung allgemein zugesagt, Reichweite nicht als Grenze benannt |
| F-3 | LOW | `ARCH-NEG-07` läuft als Review; ein Trigger für den Fall „ein Verstoß ging durch das Review“ fehlt. Der Trigger zu den Positivlisten (Anforderung, die „in einem Adapter entschieden würde“) liegt daneben und deckt diesen Fall nicht. `SPEC-035` und `SPEC-111` `SOLID-OCP-01` tragen den Review-Anteil in der Spezifikation selbst, deshalb LOW. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Bedrohung, Grenze, Ausgang | `docs/plan/adr/0009-zentraler-business-logic-catalog.md` · „sie hält das fachliche Review nach“ | nein | Review als Ausgang ohne Trigger |
| F-4 | LOW | Die Vorlage nannte Nr. 3 und Nr. 5 von 0050 ohne Trigger; der Nachzug schließt Nr. 5. Nr. 3 („Zwei Schritte am Katalog“) hat weiter keinen Trigger. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Kernidee (Trigger je Teilentscheidung) | `docs/plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md` · „Zwei Schritte am Katalog“ | nein | Teilentscheidung ohne Trigger |
| F-5 | INFO | `ARC-025` sagt „zwei Unterschriften verschiedener Personen“; [`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) und `SPEC-041` sagen „verschiedene Principals“, bei Mandanten-Paketen zusätzlich verschiedene Identitäten und Person, soweit zugeordnet; im Modell der Installation allein Principals und Schlüssel. 0050 Nr. 1 und Nr. 8 der Konsequenzen folgen dem Lastenheft wörtlich. Die Sicht ist hier die Kurzform; ihr Nachzug ist eine Änderung der Sicht (Rolle Architect/Spec), nicht Sache der ADR. | [`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) | `spec/architecture.md` · „zwei Unterschriften verschiedener Personen“ | nein | Sicht gröber als Lastenheft und Spezifikation |
| F-6 | INFO | 0009 nennt als Grenze „die Sensor-Beschreibung von `architecture-check` (`HEX-06`)“. Grenze 7 dort nennt `HEX-06` unter „Nicht geprüft“, aber weder `ARCH-NEG-07` noch die Entscheidung im Connector. Der Zusammenhang steht in `SPEC-279`. | Maintainability | `harness/sensors/architecture-check.md` · „Nicht geprüft:** `HEX-06`“ | nein | Verweis auf Grenze, die den Fall nicht beim Namen nennt |

## Die zwei offenen Punkte nach w1

**`ARC-025` gegen 0050 (F-5).** Kein Widerspruch, den die ADR auflösen müsste, und keine Änderung an der Sicht durch den
Diff: Er berührt allein `Schärft:` und die Historie, `spec/` ist unverändert. 0050 gibt
[`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete)
und `SPEC-041`
wieder; die Abweichung liegt in `ARC-025`, das bei der Installation und bei nicht zugeordneten Identitäten mehr
verspricht, als Lastenheft und Spezifikation zusagen. Die ADR darf das nicht auflösen (Rang: Lastenheft, Spezifikation,
Sicht vor ADR); sie tut es auch nicht. Dass die Kante `Schärft:` nun besteht, ist richtig. Der Satz der Historie „die
Entscheidung legt deren Inhalt fest“ liest sich stärker als der Befund trägt; er ist harmlos, solange die Sicht
nachgezogen wird.

**`ARCH-NEG-19` und Anwendungen (F-2).** Als Grenze reicht der Satz „klärt der Slice“ nicht, solange die ADR ihn nicht
selbst nennt: Die ADR sagt „Kein Modul einer Activity importiert einen Driving Port“ und führt `make
architecture-check` und `make architecture-fixtures` als Träger, beide laufen nur über Module dieses Repos. Dass der
Slice die Reichweite klärt, ist als Ausgang zulässig (Slice in `open/` oder Teil des Slices, der die Regel baut), wenn
die ADR die Grenze in einem Satz benennt: der Lauf trifft die Module dieses Repos; Anwendungen erreicht die Regel über
das Testkit nach `SPEC-401` Nr. 3 d). Die Laufzeit-Abweisung („`ACCESS_DENIED` aus dem Ausführungskontext“) hält den
Weg unabhängig davon; deshalb MEDIUM, nicht HIGH.

## Abhängigkeiten von ADR-0073 (keine Findings gegen 0002, 0009 oder 0046)

Diese Punkte hängen an [0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) und werden dort
behoben; w1 ergänzt „Review“ als dritten Weg in Nr. 3, sobald der Bericht vorliegt.

- **D-1:** 0002 und 0009 zitieren „Nr. 3“ für einen Weg, den Nr. 3 in `e720e4b` nicht nennt (0073 F-9). Beide sind erst
  mit der Fassung von Nr. 3 annehmbar, die „Review“ führt. Die Mindestbedingungen eines akzeptierten Ausgangs
  (Warum, Trigger „ein Fall übersehen“, Träger, Slice bei einem Interim) gehören in Nr. 3; F-1 und F-3 sind die Hälfte,
  die in den ADRs selbst steht, der Trigger dieser ADR und der Slice.
- **D-2 (Träger):** Weder Reviewer-Skill (Version 7) noch `AGENTS.md` nennen einen Anker für „Logik im Typmodul“ oder
  für die Entscheidung im Connector; das ist 0073 F-2. Eine Teilwirkung gibt es: Der Kontext-Eingang des Skills lädt
  „aktive ADRs, deren `Schärft:` eine berührte `ARC-*` nennt“. 0002 schärft `ARC-001` und `ARC-063`, 0009 `ARC-019` und
  `ARC-023`; nach `Accepted` lädt ein Review, das eine dieser Komponenten berührt, die ADR. Das trägt nicht für einen
  Slice, der ein Typmodul ändert, ohne `ARC-001` zu nennen. Bei 0009 trägt zusätzlich die Spezifikation (`SPEC-035`).
- **D-3:** `SPEC-076` d) sagt „jede Logik weist `architecture-check` ab (`ARCH-NEG-12`)“; die ADR 0002 sagt nun, das
  Gate prüfe sie nicht. Das stimmt mit der Sensor-Grenze 3 überein; der Widerspruch liegt zwischen Spezifikation und
  Gate und besteht seit [0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) (0073 F-3). Er wird nicht
  durch 0002 eingeführt.
- **D-4:** Für den Interim-Test „in `make test`“ gilt 0073 F-4: Liest der Test Quelltext anderer Module, übernimmt
  `make test` seinen Stempel nach einer Änderung dort.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md): fünf Trigger mit Messgröße gegen `SPEC-460` Nr. 3 (`coalesce`, `isNull`, kein Kurzschluss) und `SPEC-461` Nr. 3 d) bis f) | geprüft, ohne Befund |
| [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md): Kopf-Datum, Geschichte (Zeile vom 2026-11-29 nachgetragen) | geprüft, ohne Befund |
| [ADR-0002](../plan/adr/0002-code-first-objektmodell.md): `access_offer` gegen `SPEC-253` Nr. 8 (Zeile mit „genau `identity`, `role`, `account` und `access_offer`“); keine andere ADR nennt `@Extensible` | geprüft, ohne Befund |
| [ADR-0009](../plan/adr/0009-zentraler-business-logic-catalog.md): Fitness-Function-Zeile gegen `SPEC-035`, `SPEC-111` `SOLID-OCP-01` und `SPEC-279` `HEX-06` | geprüft, ohne Befund (Trigger siehe F-3) |
| [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md): Grenze der eigenen Policy gegen `SPEC-386` Kopf („Mit einer eigenen Umsetzung entfällt die Prüfung der Rechte“) und [0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) Nr. 5 | geprüft, ohne Befund |
| [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md): Grenze zu Urhebern gelesener Objekte gegen den Wortlaut von `slice-061` (Ausgang „offen“, Slice in `open/`) | geprüft, ohne Befund |
| [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md): Trigger Nr. 6 und Nr. 7 gegen den Wortlaut der Entscheidungen Nr. 6 und Nr. 7 | geprüft, ohne Befund |
| [ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md): Trigger Nr. 5 gegen `SPEC-352` Nr. 4 und Nr. 6 | geprüft, ohne Befund |
| [ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md) Nr. 1 gegen [`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) und `SPEC-041` (Principals, Identität, Person, Installation) | geprüft, ohne Befund |
| Decken-Regel: `spec/` im Diff unverändert, kein Spec-Dokument nennt eine ADR | geprüft, ohne Befund |
| Hard Rule `AGENTS.md` §3.5: alle fünf `Proposed`, keine Accepted-ADR im Diff berührt | geprüft, ohne Befund |
| Zeilen und Verweise: `make docs-check` auf `68024fa` mit diesem Bericht | grün, Exit 0 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Review als Ausgang ohne Trigger und ohne Slice für das Interim · Prüfung allgemein
zugesagt, Reichweite nicht als Grenze benannt · Review als Ausgang ohne Trigger · Teilentscheidung ohne Trigger · Sicht
gröber als Lastenheft und Spezifikation · Verweis auf Grenze, die den Fall nicht beim Namen nennt

## Verdikt je ADR

| ADR | Verdikt |
|---|---|
| 0002 | mit Nachzug: Trigger „übersehener Verstoß“ und ein Slice (oder die ausdrückliche Aussage, dass der Test nicht kommt) für den Logik-Teil (F-1); annehmbar erst mit 0073 Nr. 3 einschließlich „Review“ (D-1) |
| 0003 | annehmbar |
| 0009 | mit Nachzug: ein Trigger-Satz (F-3); annehmbar erst mit 0073 Nr. 3 einschließlich „Review“ (D-1) |
| 0046 | mit Nachzug: ein Satz zur Reichweite von `ARCH-NEG-19` (F-2); 0073 Nr. 1 ist für die Zeile ausreichend |
| 0050 | annehmbar; Trigger zu Nr. 3 ist LOW und blockiert nicht (F-4) |

**HIGH:** keines. **Annahme-blockierend:** F-1 und F-2, je ein Nachzug in der ADR; F-3 bis F-6 blockieren nicht.

**Übergabe:** Die Findings gehen an den Architect. Dieser Report ersetzt keine Verifikation.
