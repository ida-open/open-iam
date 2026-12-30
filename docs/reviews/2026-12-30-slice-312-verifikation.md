# Verifikation von slice-312 am 30.12.2026

**Review-Art:** Unabhängige Verifikation der Lieferpunkte und der Abnahmepflichten.

**Gegenstand:** Eigene Archivabzüge ab `cce34c78c` auf main. Geprüft wurde die erste Lieferung bis
„Klassenformen des Paketlesers und Stempel fortschreiben“ (Git-Baum `0b34cdafefc1e06f8f885b42274bb6e2f6fb915b`).
Für das Urteil zählt der Stand „Korrektur für Lesefehler aus 789 einbinden“
(Git-Baum `1b37ae6e74a274238479bb7756ea7d7884bd0dda`) gegen den darin enthaltenen Stand von slice-789
(Git-Baum `89c0f7fa747474b9be733563466c7b196b778093`).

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

- Plan von slice-312 §§1 bis 7, Grenzen und Übergaben von slice-566, slice-617, slice-641 und slice-644,
  beide Übergaben, Erstbericht und Nachschau, Diffs, Laufberichte, Mutationen, JUnit-Berichte und Fallliste.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), ARC-004,
  SPEC-041 d), SPEC-043, SPEC-124, SPEC-186, SPEC-401 Nr. 4 a) (2) und (5), SPEC-402 Nr. 7 e) und 8,
  SPEC-441 Nr. 4 f), SPEC-457 Nr. 5 und 6, SPEC-460 bis SPEC-462, SEC-53 (n), SPEC-542 Anm. 10.
- [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md),
  [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md),
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
  AGENTS.md §§3–6, `harness/README.md`, `.claude/commands/implement-slice.md` Schritte 17 bis 22.

## Abgleich von Plan, DoD und Code

**Prüfen · P1 bis P5 erfüllt.** Der Paketleser beginnt die Menge früherer Regeln je Definition leer und
ergänzt sie erst nach gelesenen Regelschritten. Nur die Befehlsfelder einschließlich `properties` erhalten
sie rekursiv. Im Modell und in Regeln bleibt die Operation unzulässig. Der Ladetest unterscheidet den
unbekannten Befehl neben einem zulässigen Prozessbezug von der unzulässigen Operation in einer Regel.
Die Typprüfung führt `BOOLEAN`. Sie schließt falsche Feldtypen, Addition, `exists` und den geschützten
Zweig aus. Die Auswertung des gemischten Zahlenpaars liefert die ganze Zahl als Dezimalwert.

**Auswerten · P6, P9, P10, R-1 und R-1a erfüllt.** Schritt und erneute Auswertung lesen den übergebenen
Wert auch bei `false`. Ohne Eintrag scheitert der direkte Feldzugriff mit `EVALUATION_ERROR`, während
`coalesce` den Ersatz liefert. Ein fremder Ergebnisschlüssel scheitert vor dem Ersatz. Ohne Objekt reicht
das Regelergebnis. Schon der zusätzliche Attributzugriff benötigt das Objekt. Der Fehler im ungewählten
Zweig zählt. Zwei Literale, `and` und zwei Vorkommen von `result` verbrauchen fünf Schritte. Vier erlaubte
Schritte lösen `EvaluationBudgetExceeded` mit `maxSteps` aus. Die Grenztiefe wird angenommen, eine weitere
Schachtelung abgewiesen.

**Urheber · P7, P7a, P8, P11 und P11a erfüllt.** Die Auswertung sammelt je Feld die ersten Zugriffe.
Der Kern prüft die geordnete Liste am Ausdruck, bei Kandidaten zusätzlich die Übereinstimmung der beiden
Träger. Im regulären Fall wurden fehlende, fremde und dem falschen Feld zugeordnete Bezüge geprüft,
beim Kandidaten übereinstimmend leere und falsch zugeordnete Listen. Beide Varianten stoppen vor der
Wirkung. Der doppelte Bezug liefert einen Beitrag, der übersprungene keinen. Eine unbekannte
Urhebermenge führt zu `CAUSES_MISSING`. Auch der ungewählte Zweig liefert den Partner als Urheber.

Die Frage nach „neu“ ergibt auf O mit „alt“ falsch, auf N mit „neu“ wahr. Läuft `zusatz` allein auf N,
entstehen auf O `neinaltneinnein` und auf N `janeujaja`. Läuft er allein auf O, entstehen
`jaaltneinja` und `neinneujanein`. N schreibt die Notiz und weist im zweiten Fall `NOT_EVALUATED` aus.
O hält `zusatz`, `args[1]` und `frage` in dieser Reihenfolge. Der weitere Versuch mit fest übersprungenem
Schritt ergibt auf N `jaja`, nach erneutem Lesen auf O `neinja` und genau einen Entzug. Nur der vorhandene
Ergebniseintrag ohne `matched` erlaubt den Ersatz. Ein verlorener oder fremder Eintrag lässt die Position
offen. O16 d) und O18 c) trennen einen möglichen vom ausgeschlossenen Regelschritt am Eintrag mit
`open` bzw. `version`.

**P12 und R-2 erfüllt im fokussierten PostgreSQL-Lauf.** V erzeugt die Beziehung. Bei Teiler 1 wählt das
Feld U, bei 2 das andere Ziel. Mit X als Urheber von 1 tragen die Zuweisung V und X, mit U als Urheber
von 2 zusätzlich U. Beide Fälle prüfen Abschluss, tatsächlichen Empfänger und das ausgeführte Audit.
Setzt U selbst den Teiler auf 1, folgen `OWN_ADVANTAGE_REJECTED`, `FAILED` und keine Zuweisung.
Die Gegenprobe mit X gelingt. Der Zeitpunkt variiert jeweils vor dem ersten Versuch und nach dem mit
Teiler 0 fehlgeschlagenen Versuch. Vor der Korrektur des Teilers zeigt die Wiederholungsvariante
`RUNNING` mit einem Versuch.

**Umfang und Entscheidungen.** Die Tabellen in §3 entsprechen dem korrigierten Stand. Der gemeinsame
Ausdruckslauf bleibt für Werte, Lesungen und Budget zuständig. Regelbezüge und direkte Positionen bleiben
getrennt. Der Prozesskern verwendet die Ergebnisse des jeweiligen Aufrufs und die gespeicherten Eingaben
für O. Die Verschiebung des Engine-Tests ins Testkit und die zusätzlichen Prüfungen an Feld und Eingabe
sind im Plan nachgezogen. Die Ausschlüsse für Activity-Parameter, Regelwirkungen, pseudonymisierte
Vergleiche, Wegsuche und die in §3 abgegrenzten weiteren Prozesspflichten bleiben gewahrt.
R-1 und R-2 haben mit den abgeschlossenen Vorgängern ihren Träger hier.

## Gegenproben und Sensoren

Die Mutationsdiffs und die Fehlermeldungen der betroffenen Fälle stimmen überein. Die gefilterten
Unit-Läufe belegen einzelne Fälle. Der Stempeltreiber verwirft den unvollständigen Lauf auch bei
erfolgreichem Gradle-Teil.

| Zellen | Beobachtete Gegenprobe |
|---|---|
| P1 bis P5 | Die Sperre des geschachtelten Zugriffs trifft den Annahmefall. Ausgelassene Schritt-, Form- und Kontextprüfungen verlieren die erwartete Abweisung. Der falsche Typ verschiebt den Fehlerpfad. Freigegebenes `exists` und der zugelassene geschützte Zweig bleiben jeweils ohne erwarteten Fehler. Beide vertauschten Ladeklassifikationen treffen den Ladetest auch nach Auslagerung der Suche. |
| P6, P9, P10, R-1 | Ein fehlender Wert als falsch und der ersetzte Gegenast verlieren die erwartete Ausnahme. Die erzwungene Objektlesung meldet das fehlende Objekt. Ohne Knotenaufwand bleiben Tiefen- bzw. Budgetfehler aus. Ohne Ergebnismenge fehlt dem erneut ausgewerteten Feld der Wert. |
| P7, P8, P11, O16 d), O18 c) | Fehlende Träger, doppelte Beiträge und die Ergebnisse der Instanz statt der Kandidaten verändern Feldlisten, Urheber oder Beleg. Verdopplung, Umordnung und `matched=false` beim übersprungenen Schritt verletzen die erwarteten Eingaben. Die pauschale Einordnung der Regelbezüge vertauscht offene und bestimmte Fälle. |
| P7a, R-1a, P11a | Fünf rote Fälle nach Rücknahme der Prüfungen. Zweimal folgt `STEPPED` statt `FAILED`, zweimal fehlt eine Ausnahme für Reihenfolge oder fremde Eingabe, einmal entsteht `Inputs` statt `Open`. Die Wiederherstellung ergibt einen erfolgreichen Gradle-Teil. |
| P12, R-2 | Die getrennten Rücknahmen der Ergebnisübergabe und der Herkunft treffen jeweils beide Durchstiche. Der fokussierte Lauf mit wiederhergestellter Übergabe ist erfolgreich. |

Der erste Lieferstand hat `make gates` mit Exit 0, 626 bestandene Vertragsfälle und gültige Stempel.
Der korrigierte Zwischenstand vor Übernahme der letzten Änderung von slice-789 hat 637 bestandene
Vertragsfälle, beide Prozessprüfungen ohne Befund und `make stempel-check` mit gültigen Stempeln.
Die Hashes der drei Integrationen und zwei Generatoren beider Läufe stimmen jeweils mit dem zugehörigen
Archiv überein. Der Zwischenlauf endete wegen der unverlinkten Anforderung in der Durchstichbeschreibung
mit Exit 2. Der Link steht im geprüften gemeinsamen Baum.

Die von `make spec-abdeckung` erzeugte Matrix des Zwischenlaufs entspricht bytegenau der archivierten
Matrix. Alle Zeilen des Auszugs zu den Korrekturen gehören zur vollständigen Fallliste, die Unit-Fälle
tragen PASS. Die E2E-Fälle sind dort unbewertet. Die beiden Diffs bestehen `git diff --check`.
Auf dem gemeinsamen Stand sind der Gradle-Lauf der Unit-Tests und alle 637 Vertragsfälle erfolgreich.

## Findings

Keine offenen Verifikationsbefunde. Die Nachschau zu F-1 bis F-6 ist durch Code, Fälle und Belege bestätigt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Modell, Leser, Regeln und Policy | Gültigkeitsbereich, Typ und Fehlerpfade geprüft, ohne Befund. |
| Engine, Prozesskern und Testkit | Kandidaten, Urheber, Wiederholung und geschlossene Eingabemenge geprüft, ohne Befund. |
| Durchstiche und Sensoren | Ziel, Urheber, Audit, Kennungen und Zuordnung der Teststufen geprüft, ohne Befund. |
| Plan, Nutzeranleitung und Abdeckungsmatrix | Abgrenzung und Dokumentation der Fehler- und Ersatzfälle geprüft, ohne Befund. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** Kein neuer Befund aus dieser Verifikation. Die drei Lieferpunkte sind am korrigierten
Stand bestätigt. Die frühere Lieferung allein enthielt noch die im Erstbericht genannten Lücken.

**Übergabe:** Der laufende gemeinsame Gate-Lauf einschließlich Stempelprüfung und neuer Matrix bleibt offen.
Die vollständigen E2E-Läufe mit Exit und Lieferstand gehören zur Closure. Die Verifikation hat keine
eigenen E2E-Läufe gestartet. Die Closure übernimmt die Berichte, die Ausgänge der zwei Risiken in §6,
Lerneintrag und Beobachtungsregister. Die Prüfung der drei Paarungen bleibt bei der Wellen-Closure.
