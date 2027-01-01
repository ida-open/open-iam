# Review-Report: slice-816, Code — 2026-12-30

**Review-Art:** Code, unabhängiger Abgleich mit Plan, Entscheidungen und Hard Rules

**Gegenstand:** slice-816 auf der Basis `631cce261` von main. Den geprüften Änderungsumfang beschreiben
`docs/plan/adr/belege/0241/versuchsstand.tsv` und zusätzlich diese Dateiliste, `dienstmessungen.tsv` und
`messbericht.md` im selben Verzeichnis. Eigene Archivkopie des übergebenen Git-Baums.

**Skill:** `.harness/skills/reviewer.md` Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- slice-816 §§1–6, Planreview und Vorabreview mit drei Nachschauen, AGENTS.md §§3–6,
  `.claude/agents/reviewer.md`, `harness/README.md`. Die Vorabfreigabe gilt für Implementierung und Tests.
- [LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), ARC-037 bis ARC-040,
  [ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
[ADR-0015](../plan/adr/0015-end-to-end-teststrategie-und-paritaet-der-kompositionen.md) und
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) sind Entwürfe. Keine Treffer für die
  vier Architekturkennungen unter `open/`.
- Suche in der Spezifikation nach `SPEC-542`, `SPEC-540`, `e2e-embedded`, `durchstichTest`,
  `durchstich-abdeckung`, `runId`, `Laufnachweis`, `Target-Paar` und `Überschneidung`.
  Abgleich mit SPEC-542 Anm. 10 Nr. 1 und 5 bis 7, SPEC-540 Anm. 9, SPEC-086, SPEC-088, SPEC-089 und
  SPEC-121 Nr. 4. Die Gruppenausführung steht zum Review unter dem Entscheidungsvorbehalt aus §6.
- Protokolle der Übergabe zu Gates, Qualifikation, Auswertung, Startproben, Fehlerproben und Bericht.
  Auswahldateien, Ereignisse und JUnit-Ergebnisse des Gruppenlaufs sowie Befundlisten beider Betriebsarten.
  Die Angaben zu unentdeckten Mutationen folgen aus der Kontrolle der jeweils verbleibenden Prüfungen
  und Testdaten. Kein eigener Gradle-, Python-, Docker- oder E2E-Lauf.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Gegenprobe für eine geteilte Klasse ändert die Klasse der Ereignisse auf A, während B.xml weiterhin B nennt. Auch bei entfallener Klassensperre bleibt der Test durch den abweichenden XML-Bericht grün. | slice-816 §3 B, [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Entwurf Nr. 3 | `EmbeddedResultCheckTest.kt` · `reject(first, second.replace("\tB\t", "\tA\t"))`, `EmbeddedResultCheck.kt` · `check(seen.add(it))` | ja, `make test` mit isolierter Gegenprobe | Tragende Stelle ohne Fall |
| F-2 | MEDIUM | Eine ausgewählte und gemeldete Methode ohne registrierte Instanz kann bei Entfall der Ausführungsprüfung unentdeckt bleiben. Umgekehrt deckt kein Fall eine vollständige Kette mit passendem XML zu einer fremden Methoden-ID ab, die andere Methoden vollständig lässt. | slice-816 §3 B, [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Entwurf Nr. 3 | `EmbeddedResultCheck.kt` · `"Nicht ausgeführt: ${method.id}"` und `"Fremder Fall $id"`, `EmbeddedResultCheckTest.kt` · `reject(first, second, "a\nb\nc\n")` | ja, `make test` mit beiden Gegenproben | Tragende Stelle ohne Fall |
| F-3 | MEDIUM | Der direkte Einstieg akzeptiert bei passendem Scope, existierender PID und passendem Freigabepfad jede nicht leere Platzdatei, auch eine fremde oder beschädigte Buchung. Im positiven Gruppenversuch genügte dafür tatsächlich `{}`, ohne Inhaber, Startzeit, Boot-Kennung oder RAM-Limits. | slice-816 §3 A, [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Entwurf Nr. 1 | `tools/repo/durchstich.sh` · `[[ -s "$state/$slot.json" && -d "/proc/$owner" ]]` | ja, `make e2e-embedded` im gestellten Scope der Gruppenprobe | Wächter-Rand |
| F-4 | MEDIUM | Keine Startprobe übergibt der Buchung einen vorhandenen Freigabebeleg für einen abweichenden Rechner, einen anderen Eingangsbaum oder einen geänderten Arbeitsstand. Entfällt der Vergleich mit dem Profil oder die Sauberkeitsprüfung in auto, bleiben die Proben grün, auch die reale Qualifikation nutzt nur abort, trial und serial. | [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md) Re-Evaluierung, slice-816 §3 A und C | `docs/plan/adr/belege/0241/embedded.py` · `approved = PROFILE.exists()`, `startprobe.py` · `def test_approval_and_control(self):` | nein, lokale Startprobe | Tragende Stelle ohne Fall |
| F-5 | MEDIUM | Die Konkurrenz um den letzten Platz ist nur für reserve aus der Paarprobe belegt. Eine zweite gleichzeitige Buchung in book kann bei Entfall der Sperre denselben freien Platz sehen, ohne dass der sequenzielle Vorrangtest oder die isolierte RAM-Rechnung rot wird. | [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) Startentscheidung Nr. 3, [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md) Fitness Function, slice-816 §3 A | `docs/plan/adr/belege/0241/embedded.py` · `def book(name, mode, closure):`, `startprobe.py` · `def test_priority(self):` | nein, lokale Konkurrenzprobe | Tragende Stelle ohne Fall |
| F-6 | MEDIUM | Die Gegenprobe mit einem verbleibenden Volume trifft die Restkontrolle nach dem Lauf. Ein von beiden Gruppen gleichzeitig genutztes schreibbares Volume, das beim Abbau vollständig verschwindet, lässt diese Probe auch bei entfallener Kollisionsprüfung grün. | slice-816 §3 A, [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Entwurf Nr. 2 | `docs/plan/adr/belege/0241/embedded.py` · `if groups == 2 and current[0] & current[1]:` | nein, lokale Probe mit gestellten aktiven Diensten | Tragende Stelle ohne Fall |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/planning/` | Abgrenzung von Versuch, Annahme und Closure geprüft, ohne Befund |
| `docs/plan/adr/belege/0241/` | Messbericht, Abbruch, Zeiten, Ressourcenmessungen, Wiederholungsverbot und Veröffentlichung nach Restprüfung geprüft, ohne weiteren Befund |
| `docs/developer/` | Aufruf, serieller Rückfall und Matrixänderung geprüft, ohne Befund |
| `harness/` und `harness/sensors/` | Einträge zu Test und Durchstich geprüft, ohne weiteren Befund |
| `referenzanwendung/` | Ein Test-Task, Tag-Auswahl und vorgeschaltete Discovery geprüft, ohne Befund |
| `referenzanwendung/src/durchstich/` | Registrierung, Prozessbelegung, eigene Verzeichnisse, JDBC-, Archiv- und Generatorbindung geprüft, ohne Befund |
| `referenzanwendung/src/test/` | Fallketten, Instanzhäufigkeit und zeitliche Überschneidung geprüft, ohne weiteren Befund |
| `tools/repo/` | Abbau beider Gruppen, Kopierfehler, Entzug des alten Nachweises und Abschluss beider Keycloak-Läufe geprüft, ohne weiteren Befund |
| `tools/repo/architecture/` | Sollform gegen B41 verglichen, allein die Testkante weicht ab, ohne Befund |
| `stempel/` | Pfade und Zuordnung zu den vorgelegten Läufen geprüft, ohne Befund |

## Aussagegrenzen

Die sortierte Vereinigung der beiden Auswahldateien stimmt mit den 461 Methoden des ungeteilten
Solls überein. Beide vollständigen Läufe weisen 470 Fälle nach. Die Ereignisse enthalten die
JUnit-Kennung der jeweiligen Instanz. Im XML ist die Zuordnung nur nach Klasse, Anzeigename und
Häufigkeit möglich. In `AuftragssperrfolgeDurchstichTest` stehen je vier Instanzen mit den Anzeigenamen
`[1] SUSPENDED` und `[2] DELETION_PENDING`. Die individuelle Methodenidentität folgt hier aus den
Ereignissen. Ein einzelner gleichnamiger XML-Eintrag lässt sich keiner bestimmten dieser Methoden zuweisen.

`make e2e-report` ist in beiden Varianten rot. Der Vergleich der beiden sortierten Listen ergab
410 bytegleiche Befunde. Die Aufstellung zu sechs Methoden und ihren 15 Parameterinstanzen ist ebenfalls
bytegleich. Die Vollständigkeit der fachlichen Matrix bleibt nach §3 außerhalb des Slice.
Die noch laufende Messung mit Agent und die Stempelgültigkeit an der Verifikation sind nicht bestätigt.
Der Versuch belegt keinen Parallelbetrieb mit einem weiteren E2E-Target.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 6 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall · Wächter-Rand

## Verdikt

**Merge-blockierend:** ja. Die Nachschau umfasst die gesamte Klasse der verdeckten oder fehlenden
Gegenproben im geänderten Prüfumfang und die Startgrenze aus F-3.
[ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) steht zur Entscheidung aus.

**Übergabe:** F-1 bis F-6 gehen an den Implementer. Die Klassen gehen in die Slice-Closure §7.
Das Review ersetzt keine Verifikation der DoD.
