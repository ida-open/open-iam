# Verifikation von slice-795 am 30.12.2026

**Review-Art:** Unabhängige Verifikation der Lieferpunkte und der Abnahmepflichten gegen Plan und Spezifikation.

**Gegenstand:** Vom gemeinsamen Stand `99eba2592` auf main bis einschließlich „Stempel der Referenzanwendung
nach Signalaufzeichnung übernehmen“. Eigener Archivabzug des Lieferbaums
`0947dc97ade32779daf124d3388a2e8b4d66d454` vor der Integration mit slice-303.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`.
**Berichtsform:** `.harness/skills/reviewer.md` @ 18 · **Modell:** OpenAI Codex GPT-6 · **Datum:** 2026-12-30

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

- Plan von slice-795, Abgrenzungen aus slice-168, slice-739 und slice-740, Implementer-Übergabe,
  Erstbericht, Korrekturbericht, unabhängige Nachschau, Gate-Protokolle, Vertragsberichte, Patches und JUnit-XML.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), ARC-061 und ARC-062, SPEC-081,
  SPEC-236, SPEC-239 Nr. 7 b),
  SPEC-241 Nr. 2 und 3, SPEC-242, SPEC-299 Nr. 2, SPEC-484 und SPEC-542 Anm. 10 Nr. 6 und 7.
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) und
  [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md).
  AGENTS.md §§3–6, `harness/README.md` und `.claude/commands/implement-slice.md` Schritte 17 bis 22.

## Abgleich von Plan, DoD und Code

**Port · L1 erfüllt.** `ContractGateTest` führt einen Katalog für `pseudonymization-run`.
Der Kernlauf mit `DefaultPseudonymizationRuns` und einer frischen `RunFixture` je Fall wird mit dem
Einzeltest geteilt. Ich habe die Sollmenge aus den Nummern 1 bis 11 der Zeile PSEUDO-E2E-009 für
`core` und `memory` gegen JSON und JUnit XML geprüft, jeweils im BLF-Stempel und im Summenbericht.
Alle vier enthalten genau die 22 Paare mit PASS. Die Teilvermerke grenzen Gruppen und MIGRATION ab,
XML kennzeichnet die Fälle mit `(Teil)`. Der Gesamtlauf meldet 637 PASS. Die BLF-Hashes des ersten
frischen Laufs auf JDK 21 und 25 stimmen mit den übernommenen Stempeln im letzten Gate-Lauf überein.

**E2E · L2 bis L6 im vereinbarten Umfang der Basiskomposition belegt.** Die Positivkontrollen stammen
aus dem gefilterten Lauf gegen PostgreSQL. Die vollständigen Läufe des Integrationsstands gehören zur Closure.

- **Stabiler Wechsel.** Die alte Form bleibt unter `mac-1`, die neue entsteht unter `mac-2`.
  Die Portsuche findet beide Objekte. Der Fall trägt allein die Szenariokennung PSEUDO-E2E-009.
  PSEUDO-E2E-001 bleibt mit dem eigenen Fall in beiden Ansichten der Matrix.
- **L2.** 501 verschiedene Werte des nicht eindeutigen Attributs `pin` ergeben 501 Einträge.
  Der Auftrag für `phone` wartet einen Tag. Vor der Übernahme stimmen `list` und `read` auf
  PENDING mit 0 und ohne `total` und `unreadable` überein. Nach dem Commit liest die zweite Verbindung
  RUNNING mit 500 von 501. Beim 500. und 501. Objekt nach vorzeichenloser Kennung sind die Siegel
  verschieden. Die letzte Gruppe ergibt COMPLETED mit 501 von 501, 0 unlesbaren und einem
  Migrationsereignis mit 501. Die Prüfungen vergleichen Objektstand und Historie, die Treffer und
  Rückführungen an den Positionen 1, 500 und 501 an allen vier Lesepunkten. Nach Abschluss beider
  Attributläufe prüft die Instanz mit der Vernichtungsmeldung Treffer und Rückführung für jedes Objekt.
- **L3 und L4.** Acht fehlgeschlagene gebundene Lesungen führen in Quarantäne. Ohne Recht bleibt der
  Lauf nach ACCESS_DENIED dort. Mit Recht führt die Wiederaufnahme über PENDING zum Abschluss.
  Vor der ersten Gruppe und nach der ersten Gruppe sind jeweils 0 und 500 Objekte geöffnet.
  Deshalb lauten die Ereignisfolgen für dieselbe Laufkennung jeweils `[0, 1]` und `[500, 1]`.
  Objektverweis, EXECUTED und MIGRATION werden an jedem Ereignis geprüft.
- **L5.** C11 weist vor der Vernichtung abgeschlossene Läufe je Attribut mit späterem Siegelschlüssel
  nach. Nach der Vernichtungsmeldung für V0 und V1 liefern Antrag, Freigabe und `execute` für zwei
  Objekte und je zwei Attribute die erwarteten Texte. Alle vier Einträge nennen V2. Das Testmodell
  meldet die Vernichtung über `destroyedAt` in der Schlüsselsicht. Physische Löschung von Schlüsselmaterial
  ist damit nicht geprüft.
- **L6.** Der Scanner liest die Mandantentabellen, öffnet die gesiegelten Einträge zum Vergleich und
  prüft Ausgaben, Fehler und Signale. Beim stabilen Wechsel umfasst er beide Stände. Das gebundene
  `MemoryObservability` bleibt für die Auslieferung zuständig. `PseudonymSignals` erfasst die Eingaben
  vor seiner Puffergrenze. Die Portaufrufe geben keine separaten Exporte oder Decision Traces zurück.
  Das SQL-Anweisungsprotokoll des Treibers bleibt ausgeschaltet.

**Umfang.** Die Datei- und Satztabellen passen zum Diff. Die getrennten Portfälle der Rückführung
bleiben bei slice-168, die eigenständigen Kernfälle bei slice-739 und die kleinen Gruppen sowie der
übrige Ablauf von C11 bei slice-740. Gleichzeitige Anlagen und Löschungen beim Siegelwechsel gehören
zu slice-463, die weitere Komposition zu slice-512. Die Lieferpunkte greifen in diesen Grenzen.
Hauptquellen, öffentliche Verträge und Schwellen bleiben unverändert.

## Gegenproben und Sensoren

Beide Mutationspatches sind auf dem Archivabzug mit `git apply --check` anwendbar.
Die Unit-Berichte beider JDKs zeigen den fehlenden Adapter, das unerlaubte `resume` in .3
sowie die falsche Kennungsfolge in .6 und im Seitentest.

Die Methodenmenge des letzten E2E-Patches mit SHA-256
`005c11a5b9fa4691a6720fb5c7118d0d067829a59518e24571b1bacbda6d2e15` stimmt exakt mit den 20
fehlgeschlagenen Varianten in den vier XML-Berichten überein. Die übrigen 26 Fälle bestanden,
keine Fehler oder übersprungenen Tests. Der gefilterte Lauf endete erwartungsgemäß mit Exit 2.

| Zelle | Beobachtete Folge der Mutation |
|---|---|
| Stabil und L2 | Nur der neue Suchschlüssel verliert einen Treffer. Vorzeitiger Abschluss liefert COMPLETED am ersten Commit, vorzeitiges Zählen liefert 501 bei Anlage. Auch der fehlende Treffer erst nach Vernichtung führt zum Fehlschlag. |
| L3 | Das unberechtigte `resume` liefert keine Ausnahme. |
| L4 | Neustart ab dem ersten Objekt ergibt `[500, 501]`. |
| L5 | Unter V0 belassene Einträge führen bei der Rückführung zu REIDENTIFICATION_NOT_POSSIBLE. |
| L6 | Klartext und Form im Such- oder Migrationsereignis treffen den Scanner in `public.blf_audit`. Die ausgegebene Form und sieben späte Signale treffen ihn in den Ausgaben. Die Varianten betreffen Spanbeginn, Ergebnis, Zähler, Verteilung, Log, Messwert und Namen des Momentwerts. |

Ich habe die übergebenen Ausgaben ausgewertet. Der letzte Lauf von `make -k solid-check spec-abdeckung gates`
endete mit Exit 0. Die Matrix meldet keine Befunde. `make stempel-check` nennt keine Integrations-
oder Generatoreinheit ohne gültigen Stempel. Alle fünf Hashes stimmen mit dem protokollierten
`make integration-test` überein. Die drei Integrationen liefen zuvor frisch, die beiden DDL-Einheiten
wurden übernommen. Alle Test-Hashes stehen im letzten Gate-Protokoll. Die Prüfsummen der Messdateien
habe ich nachgerechnet. Den Quellbaum und den Lieferbaum trennen nur die beiden Stempel der
Referenzanwendung und die Messdatei. `git diff --check` blieb ohne Befund. Keine eigenen E2E-Läufe.

## Findings

Keine offenen Verifikationsbefunde. Die Nachschau zu F-1 bis F-3 ist durch Code, Matrix und Gegenproben bestätigt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/testing/blf-testing/src/test/` · Katalog, Kern und Double | geprüft, ohne Befund |
| `referenzanwendung/src/durchstich/` · Schlüsselwechsel, Ausfall, Wiederaufnahme und Scanner | geprüft, ohne Befund |
| `docs/plan/planning/` und `docs/developer/` · Abgrenzung, Satztabelle und Matrix | geprüft, ohne Befund |
| `harness/` · Index und Beschreibungen der drei betroffenen Ziele | geprüft, ohne Befund |
| `stempel/` · Test-, Integrations- und Generatorbelege | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** Kein Befund aus dieser Verifikation. Die Lieferpunkte sind am geprüften Stand bestätigt.

**Übergabe:** Die Integration mit slice-303 und der Gate-Lauf für den gemeinsamen Stand stehen separat aus.
Nach SPEC-542 Anm. 10 Nr. 6 b) und 7 sind alle E2E-Targets nacheinander auf dem Stand für main erforderlich.
Die Closure übernimmt die Berichte und belegt je Target Exit, Commit, Rechnerprofil, Limits, gleichzeitig
laufende Targets, Wartezeit und Laufzeit. Sie dokumentiert die gemessene Dauer der 501er-Fälle, den Ausgang
des Risikos, Lerneintrag und Beobachtungsregister. Die Prüfung der drei Paarungen bleibt bei der Wellen-Closure.
