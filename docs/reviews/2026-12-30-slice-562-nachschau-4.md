# Review-Report: slice-562 — vierte Nachschau — 2026-12-30

**Review-Art:** Gezielte unabhängige Nachschau zum Code-Review gegen Plan, Entscheidungen und Hard Rules.

**Gegenstand:** F-11 aus der dritten Nachschau zu slice-562 und die Zuordnung der Fehler in den angrenzenden
Vertragsfällen. Der geprüfte Diff ist „Abweisung dem geprüften Speicheraufruf und Abschluss zuordnen“
gegen seinen unmittelbaren Vorgänger auf dem Zweig `slice-562`. Ausgangspunkt des Slice auf `main` ist
`c329ab5252e225b9e4fe488e1c22a5902869a48a`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- slice-562 §3, insbesondere B3, B4, B8 und B10, Erstbericht und drei Nachschauen zu F-1 bis F-11.
  Die Abgrenzung zu slice-792 und slice-793 sowie die [Planprüfung](2026-12-25-slice-562-plan-review.md)
  und die [Prüfung des Parallelstarts](2026-12-30-slice-562-plan-review-parallel.md) bleiben maßgeblich.
- [Lastenheft](../../spec/lastenheft.md)
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m),
  [Architektur](../../spec/architecture.md) ARC-034, ARC-072 und ARC-086.
- [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md), insbesondere
  `PERS-CT-29`, [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6,
  [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md),
  [ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md),
  [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) und
  [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md).
  Zur Testbindung [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §§3 bis 6, `harness/README.md`, `.claude/agents/reviewer.md`.

## Findings

Keine neuen Befunde im geprüften Diff.

### Ausgang zu F-11

**F-11 behoben.** Die in der dritten Nachschau aufgeführten vorzeitigen und verspäteten Ausnahmen
können die erwartete Abweisung nicht mehr ersetzen.

- `StandCauseConfirmationFixture.kt` Z. 17–33 erfasst die Ausnahme direkt am Speicheraufruf und prüft am
  Ausgang der Transaktion deren Identität. Eine gewöhnliche Ausnahme beim Öffnen, bei der Vorbereitung
  oder erst nach erfolgreichem Aufruf ergibt `FAIL`. Bei normaler Rückkehr beider Ebenen scheitert die
  äußere Erwartung. Auch eine ersetzte oder verschluckte Ausnahme fällt auf.
- `StandCauseConfirmationCases.kt` Z. 128–167 verwendet diesen Vergleich bei fehlender Sperre.
  Beim veralteten Stand verlangt `ConflictCheck` den Konflikt am Aufruf von `confirm` und die Abweisung
  beider Lesungen vor der Abweisung des Abschlusses. Eine gewöhnliche Ausnahme beim Öffnen oder an der
  gültigen Sperre geht bis zum Bericht durch.
- In Z. 282–317 haben die konkurrierende Anlage des Trägers und die des Objekts jeweils eine eigene
  Prüfung. Bei zu frühem Ende wertet der Fall den Ausgang des Nebenlaufs aus. Sonst liefert
  `Background.result()` das Ergebnis nach Abschluss des Nebenlaufs. Der erfolgreiche Vergleich einer
  anderen Transaktion kann die Prüfung nicht erfüllen.
- `StandCauseStoreContract.kt` Z. 451–489 und 526–552 prüft die Identität für jedes widersprüchliche
  `update` und jeden fremden Zugriff. Das gültige `unite` in A liegt außerhalb der erwarteten Abweisung
  des Zugriffs auf B. Danach werden die beiden Bestände nachgelesen.

### Abgleich der Fehlerwege

- `observedFailure` in `ContractCases.kt` lässt `UNAVAILABLE` und `OUTCOME_UNKNOWN` vor dem
  Identitätsvergleich und vor der Auswertung des Abschlusses weiterlaufen. `observe` meldet `ERROR`.
  Das gilt auch bei erfolgloser Beobachtung über `ContractError`. Ein gebrochenes Orakel bleibt `FAIL`.
- Ein `CONFLICT` beim Öffnen, anstelle der Abweisung einer Folgeabfrage oder beim Abschluss erfüllt
  die Erwartung nicht. Eine eigene gewöhnliche Ausnahme des Adapters kann die Abweisung belegen.
  Bei Erstellung mit fehlerhaften Urheberangaben, beim Lesen einer Kante mit Version und an der
  Löschgrenze umfasst die Erwartung jeweils nur den betreffenden Aufruf.
- Die unerwartete Ausnahme an Öffnung oder Vorbereitung erscheint bei F-11 mit Klasse und Meldung.
  Bei einer verletzten Typprüfung am erwarteten Aufruf liefert der gemeinsame Helfer die eigene
  Meldung des Orakels. Der Diff ändert die Diagnose dieser Typprüfung nicht.
- `StandCauseOperationTest.kt` prüft die fehlerhaften Abläufe über den öffentlichen Vertrag.
  `StandCauseProgramErrorTest.kt` erzeugt die eigene Ausnahme für die fehlende Sperre am Speicheraufruf.
  Der Abgleich mit `StandCauseOutageTest.kt` deckt die beiden Ausfallanzeigen und die Abgrenzung
  zum unerwarteten Konflikt beim Öffnen ab.

### Prüfweg und Grenzen

Die Suche in der [Spezifikation](../../spec/specification.md) umfasste `PERS-CT-18`, `PERS-CT-29`,
`StandCauseStore`, `ScopeViolation`, `RecordViolation`, `TransactionFailed`, `UNAVAILABLE`, `OUTCOME_UNKNOWN`,
„Ausnahme ohne Fehlercode“, „nicht erreichbare Infrastruktur“ und „verletzte Testaussage“.
Gelesen wurden SPEC-087 einschließlich der Tabelle der Ausfallaufrufe, SPEC-299 Nr. 2 c) und d),
SPEC-441 Nr. 2 a) bis g), Nr. 4 d) und g) sowie Nr. 9 und SPEC-446 Nr. 3 g) und h).

Die Nachschau lief auf einer eigenen Archivkopie. `git diff --check` blieb ohne Befund.
Der Lauf des Implementers in `r4-rot.log` Z. 759–760 zeigt die fehlgeschlagene Gegenprobe
in `StandCauseOperationTest`. Die Beurteilung der Korrektur beruht auf dem Diff und den gelesenen
Aufrufwegen. Es gab keinen eigenen Build oder Testlauf. Das Ergebnis des abschließenden Gate-Laufs
des Implementers steht für diesen Bericht noch aus.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/testing/blf-testing/src/main` | geprüft, ohne Befund an Herkunft und Weitergabe der Abweisung und an beiden Nebenläufen |
| `blf/testing/blf-testing/src/test` | geprüft, ohne Befund an den Gegenproben und der eigenen Ausnahme des Adapters |
| `docs/plan/planning` | geprüft, ohne Befund am Nachtrag |
| `harness` | geprüft, ohne Befund an den Sensorzeilen |
| `harness/sensors` | geprüft, ohne Befund an den Beschreibungen der Test-, Vertrags- und Integrationsläufe |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine

## Verdikt

**Merge-blockierend:** nein. F-11 ist für alle im Vorbericht benannten Operationen behoben.

**Übergabe:** Der Implementer ergänzt die Laufbelege für die Übergabe an den Verifier.
Die Prüfung gegen die DoD bleibt dem Verifier vorbehalten.
