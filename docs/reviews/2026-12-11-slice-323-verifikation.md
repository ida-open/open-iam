# Verifikation zu slice-323 — 2026-12-11

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Spezifikation (Modul 11). Die Frage ist
„Bauen wir es richtig?“, gegen die Zusage des Plans, nicht gegen den Diff.

**Gegenstand:** `slice-323`, Zweig `slice-323`, letzter Merge von `main` `cdeed8b3e`, verifizierter Stand `95faf2692`
(Nachschau abgelegt; davor `2f7c12ad8` mit der DoD-Zeile zu N-1 und `5bbd34224` mit den Stempeln).

**Rolle:** `.claude/agents/verifier.md` in der Fassung von `main` (`49f08193a`) · **Modell:** Claude Opus 5.5
(`claude-opus-5-5`) · **Datum:** 2026-12-11.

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

- slice-323 §1, §2, §3 (Abgleich, Befund beim ersten Lauf, Aufbau, Fälle, Mutationstabelle, Lesart, Laufzeit, Benannt
  statt gebaut, Gegen die Kriterien im Bezug), §6, §8.
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary (Hintergrundverarbeitung)“, b) 1.,
  „Negative (auslösende Person)“; [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse).
- `SPEC-386` Nr. 4 f), Nr. 8 b) bis d), Nr. 9 a) (1) bis (3) und b); `SPEC-401` Nr. 3 b) und Nr. 4 a) bis d);
  `SPEC-402` Nr. 9 i); `SPEC-309` Nr. 3 h).
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) T3.
- Code-Review `2026-12-11-slice-323-code.md` und Nachschau `2026-12-11-slice-323-nachschau.md` in diesem Verzeichnis;
  N-1 mit `2f7c12ad8` geschlossen, N-2 und F-5 an die Verifikation.
- Grenzen der Vorgänger: slice-300 §3 „Benannt statt gebaut“ und Entscheidungsvermerk zu F-3; slice-355, slice-057,
  slice-061, slice-246 (open); Zeile `wave-005-iam` der Roadmap (`DerivedEffectGuard` nach `SPEC-404`).
- Hauptcode gelesen, nicht im Diff: `AssignmentGate.kt`, `AssignmentPeople.kt` (`open-iam-access`),
  `RecordPrincipalIdentity.kt` (`open-iam-identity`), `AssignmentGateTest.kt`.
- Sensor-Belege des Implementers: `make durchstich` auf `41b00b6e0` (434 Fälle, 787 s), Keycloak und ganzer Weg grün,
  Mutationstabelle in §3. Die Sensoren unten hat der Verifier selbst gefahren.

---

## Eigene Läufe

Im Arbeitsbaum `/Development/ida-open/open-iam-slice-323` unter `systemd-run --user --scope -p MemoryMax=12G`, strikt
nacheinander.

| Lauf | Stand | Exit | Dauer | Fälle | Anmerkung |
|---|---|---|---|---|---|
| `make gates` | `95faf2692` | 0 | — | — | `stempel-check` gültig, `coverage-check` 22 Module, 0 unter der Untergrenze; kein Diff unter `stempel/`, also kein Stempel-Commit |
| `make durchstich` | `95faf2692` | 0 | 733 s | `durchstichTest` 434, 0 Fehlschläge, 0 Fehler, 0 ausgelassen | allein; `MutationRightsBackgroundPostgresTest` 7,99 s (Fälle 1,03 s und 1,42 s) |
| `make durchstich-keycloak` | `95faf2692` | 0 | 68 s | `keycloakTest` 13, 0/0/0 | allein |
| `make durchstich-ganzer-weg` | `95faf2692` | 0 | 59 s | `ganzerWegTest` 1, 0/0/0 | allein |

**Warum neu gefahren.** `git diff --name-only 41b00b6e0 95faf2692` nennt neben Dokumenten, Stempeln und Dateien von
slice-371 (`tools/repo/solid-*`, Detekt-Build unter `tools/repo/solid/`, Inventar) die Datei
`MutationRightsBackgroundPostgresTest.kt` (`2685e5d44`, allein das KDoc der Klasse). Sie liegt im Quellsatz, den
`make durchstich` übersetzt, also liest der Durchstich sie; dazu lag `41b00b6e0` vor dem letzten Merge von `main`
(`cdeed8b3e`) und ist kein Commit des Hauptzweigs. Damit trug der Beleg nach AGENTS.md §6 nicht, und die drei Targets
liefen einmal auf dem Endstand.

**Fremde Läufe.** Vor dem ersten Start zeigte `docker ps` keinen Container; ein fremder `make durchstich` aus dem
Arbeitsbaum `open-iam-slice-330` war aber schon in der Schema-Erzeugung, noch ohne Container. Der Verifier beendete
seinen eigenen Lauf nach 170 s (eigene Prozesse, Container vom Skript entfernt) und wartete per Skript, das je 60 s
`docker ps` und laufende Durchstich-Skripte prüft: belegt von 13:03 bis 13:14 (fremder PostgreSQL-Durchstich, danach
zwei fremde Keycloak-Läufe), dann frei vor jedem der drei Starts. Die Dauern oben stammen aus Läufen ohne fremden
Durchstich. Damit liegt der Beleg nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) auf dem verifizierten
Stand vor.

## Gegenproben des Verifiers (F-5)

Je eine Wegwerfkopie von `95faf2692` (`git archive`, unter dem Scratchpad außerhalb des Repos, danach entfernt),
`tools/repo/durchstich.sh` mit Testfilter auf `ProzessRechtePostgresTest`, `MutationRightsBackgroundPostgresTest`,
`MutationRightsPostgresTest`, `MutationRightsSourcesPostgresTest` und `PrincipalIdentityDurchstichTest` (95 Fälle),
unter `MemoryMax=6G`, jeweils erst nach der Wartepruefung. Mutiert ist allein `RecordPrincipalIdentity.belongsTo`, der
Personenvergleich, den die Zuweisungsschranke über `AssignmentPeople.linked` für h) ruft.

| Nr. | Mutation in `belongsTo` | Ergebnis |
|---|---|---|
| G1 | Personen des Urhebers allein aus der heutigen Principal-Zuordnung, ohne die beim Auslösen festgehaltene (`actor.personId`, Person von `actor.identityId`) | rot allein in `PrincipalIdentityDurchstichTest` „Personenprojektion enthält Dienstidentität …“; alle Fälle der Schranke grün |
| G2 | Personen des Urhebers allein aus dem beim Auslösen festgehaltenen Eintrag, ohne die heutige Zuordnung | grün, 95 von 95 |

`AssignmentGateTest` ersetzt `AssignmentPeople` durch eine Attrappe, und `open-iam-identity` hat keinen Unit-Fall zu
`belongsTo`; `make test` hätte G2 also nicht gefangen. Den übrigen Durchstich hat der Verifier mit den Mutanten nicht
gefahren; die Klassen außerhalb des Filters rufen die Schranke nicht mit `OWN_ADVANTAGE_REJECTED`.

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1 — Regelpaket und Prozess am produktiven Einstieg zugunsten einer anderen Person: Wert und Zuweisung mit Aufträgen, Outbox, Audit; Beziehung des Objektmodells als Abweichung | erfüllt | Fall 1 (`Neuberechnung und Prozess wirken …`): `x_display_name` und `summary` geschrieben ohne Vermerk, je Schritt neue Aufträge bzw. Outbox mit `operator`, Zuweisung `ACTIVE`/`RULE`, Relation `role_assignment`, Audit `EXECUTED`, drei `OBJECT_UPDATE` `EXECUTED`; grün in `make durchstich` auf `95faf2692`. Abweichung in §6 |
| 2 — zugunsten der auslösenden Person Rückschreiben und Prozessbefehl abgewiesen und auditiert, ohne Wert und Zuweisung, zwei Verarbeitungsschritte, Schranke nach `SPEC-309` Nr. 3 h) | erfüllt | Fall 2: Instanz aus dem Rückschreiben `FAILED`, Audit `REJECTED` `OWN_ADVANTAGE_REJECTED`, keine Zuweisung, keine Relation, keine Meldung (`SPEC-386` Nr. 9 b)); zweiter Schritt `summary` `UndeterminedValue` mit Vermerk, Audit `REJECTED`, Auftrag `COMPLETED`, kein neuer Auftrag (Nr. 9 a) (3)); zwischen Befehl und Wirkung liegen die Instanz aus dem Befehl und ein bzw. zwei Rückschreiben |
| 3 — Gegenprobe, die die Urheber an einem Schritt verliert, rot, mit Ergebnis in §3 | erfüllt | Mutationstabelle §3, Zeile „dasselbe, ohne die Zusicherung …“ rot; M1 des Code-Reviews belegt den zweiten Schritt allein |
| `make gates` grün | erfüllt | Lauf oben |
| Review mit Report | erfüllt | Code-Review und Nachschau; F-1/N-1, F-2, F-3, F-4, F-6 geschlossen, N-2 und F-5 hier |
| Doku-Update | erfüllt | `harness/sensors/durchstich.md` (Fälle und §Grenze mit Ersetzung des Teilnehmers und fehlendem Relationsbefehl); Zeile in `harness/README.md` trägt weiter (F-7 des Code-Reviews) |
| Closure-Notiz, Register, Ausgänge der Risiken, Slice für Relationsbefehle, Paarungen der Welle | offen | Closure-Pflichten; Auflagen A-1 bis A-5 |

**DoD gegen „Ausdrücklich NICHT“, „Benannt statt gebaut“ und die Grenzen der Vorgänger.** Punkt 1 nimmt die Beziehung
des Objektmodells ausdrücklich aus, wie §1 und „Benannt statt gebaut“. Punkt 2 nutzt die Schranke, die §1 als
Gegenstand von slice-300 ausschließt, und sagt allein h) am Prozessbefehl zu; slice-300 hat h) „mit der heutigen
Person der Identität“ gebunden, die Person beim Auslösen trägt slice-355 — keine Zeile sagt mehr zu. Ohne Befund an
der DoD.

**Fälle gegen den Wortlaut.** Die Orakel folgen `SPEC-386` Nr. 9 a) und b) und `SPEC-309` Nr. 3 h), nicht der Ausgabe:
Abweisung ohne Wert und ohne Zuweisung, `FAILED` ohne Wiederholung, Vermerk, Auftrag `COMPLETED`. Eine Zusicherung in
Fall 2 hält ein Ist fest, das die Spezifikation zulässt, aber nicht verlangt: die Zuweisung an `A` aus der Änderung
von `O` (V-3).

## Entscheidungs-Konformität

| Entscheidung | Ergebnis |
|---|---|
| [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) (Prüfung beim Rückschreiben, Abweisung über die Schranke) | eingehalten: Rückschreiben über `RecalculationRightCheck`, Prozessbefehl über die Zuweisungsschranke; Hauptquelltext unverändert (`git diff e3fd19785 95faf2692 -- blf iam referenzanwendung/src/main` leer) |
| [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) (Urheber an Instanz und Ereignis) | eingehalten: Ereignisse der Rückschreiben tragen `operator`; die Mutationen „Instanz ohne Handelnde“ und „mit fremdem Akteur“ sind rot |
| [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), AGENTS.md §3.8 | eingehalten: Stempel nur in den Commits `5703b22a7` und `5bbd34224` aus Gate-Läufen; `make gates` auf `95faf2692` schreibt keinen |
| [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | eingehalten mit den Läufen oben |
| AGENTS.md §4 (Sensor-Beschreibung im selben Commit, keine Bestandszahl) | eingehalten |
| AGENTS.md §6 (Beleg mit Commit auf dem Hauptzweig) | Der Beleg des Implementers nannte `41b00b6e0`, vor dem letzten Merge; ersetzt durch die Läufe oben auf `95faf2692`, der mit dem Merge auf den Hauptzweig kommt |

## Plan-vs-Code-Diff

| Plan §3 | Code | Abweichung |
|---|---|---|
| `MutationRightsModel`: Modell `background`, Regelpaket mit zwei berechneten Attributen, Entscheidung, Prozess | `background()`, `backgroundRules()` wie Aufbau 1 und 2 | keine |
| `MutationRightsFixture`: `prepareBackground`, Lesehilfen, Teilnehmer `reported` | so; Teilnehmer statt `DesiredStateRecorder` mit Träger slice-246 | keine (§3 „Befund beim ersten Lauf“) |
| `MutationRightsBackgroundPostgresTest` neu, Fälle je Liefer-Punkt | zwei Fälle wie die Tabelle in §3, Reihenfolge der Worker festgelegt | keine |
| `harness/sensors/durchstich.md` | Absatz und §Grenze | keine |
| Laufzeit in §3 | Keycloak 79 s und ganzer Weg 76 s ohne Stand; „vor dem Slice 432 Fälle in 715 s“ mit Slice statt Commit | V-1 (N-2) |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | N-2 bestätigt: §3 nennt für `make durchstich-keycloak` 79 s und für `make durchstich-ganzer-weg` 76 s ohne Stand; der Vergleichswert „432 Fälle in 715 s“ nennt einen Slice, keinen Commit. Auf `95faf2692` maß der Verifier 733 s (434 Fälle), 68 s und 59 s, zusammen 860 s von 1200 s; die Summe „etwa 940 s“ in §3 hängt an Werten unbekannten Stands. | AGENTS.md §6 (Beleg mit Commit), §3.7; `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` | slice-323 §3 · „Keycloak 79 s, ganzer Weg 76 s“ | ja — die drei Targets mit Commit | Messwert im Plan ohne Stand |
| V-2 | LOW | F-5: Ein Teil von `SPEC-309` Nr. 3 h) bleibt ohne Fall und ohne Träger — die **heutige** Person des auslösenden Urhebers. G2 (Vergleich allein mit der beim Auslösen festgehaltenen Person) bleibt in allen Fällen der Schranke grün, der Unit-Fall ersetzt den Vergleich durch eine Attrappe. Die festgehaltene Person hält G1 nur über einen Fall von `PrincipalIdentityDurchstichTest`, nicht über die Schranke. Die übrigen Teile haben Fall oder Träger: Herkunft `RULE` (slice-300, dieser Slice), heutige Person der Identität (Fall 2, slice-300), Person der Identität beim Auslösen (slice-355), Herkunft des Kandidaten (slice-057); `REQUEST` mit `requester.causes` führt die Schranke des Prozesses nicht. Kein Befund an diesem Diff — §1 schließt die Schranke aus —, aber eine Lücke, die mit dem Slice auffiel. | `SPEC-309` Nr. 3 h) „weder beim Stand des Auslösens noch heute“; Code-Review F-5 | `RecordPrincipalIdentity.kt` · `return current.people(actor).intersect(targetPeople).isNotEmpty()` | ja — G1, G2 | Teilbedingungen eines genutzten Wächters ohne eigenen Fall |
| V-3 | INFO | Fall 2 sichert die Zuweisung an `A` aus der Änderung von `O` (`EXECUTED`) als Erwartung, obwohl `SPEC-402` Nr. 9 i) nur sagt, dass je nach Zeitpunkt abgewiesen wird, „nie zusätzlich zu Gunsten“. Die Zusicherung ist Vorbedingung des zweiten Schritts und durch die Lesart in §3 gedeckt; ändert slice-057 die Wahl der Kandidaten so, dass sie abgewiesen wird, muss der Aufbau die Rolle anders herstellen. | `SPEC-402` Nr. 9 i), `SPEC-401` Nr. 4; Code-Review F-6 | `MutationRightsBackgroundPostgresTest.kt` · `assertEquals(listOf(Triple(own, "ACTIVE", "RULE")), test.teamAssignments())` | nein | Vorbedingung eines Falls als Erwartung festgehalten |
| V-4 | LOW | „Benannt statt gebaut“ führt „Konto oder Zuordnung im Ziel als Vorteil (`SPEC-404`)“ ohne Träger; §6 nennt ihn nicht. Den Träger gibt es: `DerivedEffectGuard` in der Zeile `wave-005-iam` der Roadmap (dort mit slice-324 und slice-325). | Rolle Verifier: jede Lücke mit Träger | slice-323 §3 · „Konto oder Zuordnung im Ziel als Vorteil (SPEC-404): Der Durchstich führt kein Ziel.“ | nein | Benannte Lücke ohne genannten Träger |

## Auflagen an die Closure

- **A-1** (V-1) — §3 oder §7 nennt die Laufzeiten mit Commit: die Werte dieses Berichts auf `95faf2692` (733 s,
  68 s, 59 s, zusammen 860 s) oder eigene mit Stand; der Vergleichswert vor dem Slice nennt einen Commit. Die
  Beobachtung `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` wird damit fortgeschrieben, wie §3 sagt.
- **A-2** (V-2) — Die Closure gibt der heutigen Person des Urhebers in h) einen Träger: ein Slice in `open/` oder eine
  Zeile in slice-355, je mit dem Fall „die Principal-Zuordnung des Urhebers wechselt zwischen Auslösen und Schritt zur
  Person der Identität; das Zuweisen endet mit `OWN_ADVANTAGE_REJECTED`“, und nennt ihn in §7.
- **A-3** — Die DoD-Zeile zu den Relationsbefehlen eines Prozesses wird erfüllt: Slice in `open/` mit `SPEC-401`
  Nr. 3 b) und `SPEC-386` Nr. 4 d), §6 nennt seine Kennung.
- **A-4** (V-4) — §6 oder §7 nennt `DerivedEffectGuard` in `wave-005-iam` als Träger von `SPEC-404`.
- **A-5** — Jedes Risiko aus §6 bekommt einen Ausgang (Reihenfolge der Worker: entfallen für diese Fälle, andere
  Reihenfolgen weiter offen; Abweichung Beziehung: Träger aus A-3; `DesiredStateRecorder`: slice-246); die
  Finding-Klassen von Review, Nachschau und Verifikation stehen im Lerneintrag; `make gates` auf `main` nach dem Merge.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 3 |
| INFO | 1 |

## Verdikt

**DoD erfüllt, soweit sie vor der Closure prüfbar ist; Merge-blockierend: nein.** Belegt auf `95faf2692` sind die
drei Liefer-Punkte, `make gates` und die drei Durchstiche (434, 13 und 1 Fälle grün). Die Fälle folgen dem Wortlaut von
`SPEC-386` Nr. 9 und `SPEC-309` Nr. 3 h); V-3 nennt die eine Zusicherung, die eine zulässige Lesart festhält. Offen sind
die Closure-Pflichten A-1 bis A-5; A-2 schließt eine Lücke der Schranke, die nicht dieser Slice gebaut hat, die aber
mit ihm ohne Träger aufgefallen ist.

**Übergabe:** an den Planner zur Closure. Dieser Bericht ersetzt kein Review; er prüft Zusage und Beleg, nicht den Diff
gegen Plan und Hard Rules.
