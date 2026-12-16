# Verifikation zu Slice 480 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** Slice 480 mit Anspruchsbasis `46e468761`,
Quell- und Spec-Stand `58e138e9b0a7e539a66a7d12e54702729819e1e4`
und technischem Lieferstand `c14bd81eced5323c0865a7e1c23952f2557e3fab`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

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

- Slice 480 §1–3 und §5–7, Slice 350 §4 sowie
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
  und [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung).
- SPEC-256, SPEC-470, SPEC-441, SPEC-411, SPEC-222, SPEC-388, SPEC-537 bis SPEC-539 und SPEC-542 Anm. 10.
- [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4.
- `AGENTS.md` §4 und §6 sowie `v7.0.0` · `regelwerk/modul-11-verification.md`
  §Bewusstes Brechen für DoD-Testbehauptungen.

## Plan- und DoD-Abgleich

| Zusage | Nachweis |
|---|---|
| Auswahl, Bindung und Restlimit der Relationen | Der Einzelfund bindet Mandant, Relationskennung und Limit 1 und vergleicht den vollständigen Fachwert. Der Nichtfund liefert `null`. Der gelesene eindeutige Quellenindex führt zu `RELATION_INVALID`. Die Tilgung beobachtet die Mandantenkennung, Restlimits 3 und 1 und die Summe 3. |
| Satzschlüssel und Schemadatei | Die Schlüsselprobe hält zwei Darstellungen des 2. Januar für denselben BOOLEAN-Wert zusammen. Änderungen am Wahrheitswert oder Kalendertag erzeugen unterschiedliche Schlüssel. Die Schemaableitung serialisiert den zusammengesetzten Fremdschlüssel und weist eine optionale Primärschlüsselspalte, umgestellte Zielspalten und eine fehlende Quellspalte ab. |
| Historie, Audit-Gap und Urhebertext | Der Verlauf verbindet die gespeicherte Markierung eines unbestimmten Werts mit der Historienprojektion. Die Audit-Schreibprojektion erhält Sequenzwerte zu beiden Seiten von 2^53 und Zeitwerte mit einer Nanosekunde Abstand. Der Urhebertext liefert im migrierten Format den erwarteten Fachwert. Unlesbarer Inhalt führt weiterhin zu `CAUSES_MISSING`. |
| Policy-Lesesichten | Die öffentliche Sicht hält Transaktion und Scope. Mit registrierten Typen im Installationskontext und unbekannten Typen im Mandantenkontext bleiben direkte Abfrage, Paging, Relationszählung und Relationslesen leer. |
| Fachlicher Umfang und Sensoren | Sieben Unit-Dateien, die gemeinsame Testbindung und der Pin werden angepasst. Hauptquellen, DDL, JDBC-Ausnahmen und Testtags sind bytegleich zum Anspruchsstand. Der Diff fällt außerhalb der E2E-Auslöser nach SPEC-542 Anm. 10 Nr. 7. |
| Untergrenze und Restziel | SPEC-539 und die Konfiguration tragen die bytegleiche Liste. Der einzige veränderte Wert erhöht die PostgreSQL-Untergrenze von 65 auf 70. Bei 2.268/3.233 gedeckten Unit-Zeilen liegt die Sperrklinke nach [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 bei 70 %. Die Schwelle benötigt 2.264 Zeilen. Das Ziel von 80 % benötigt 2.587 Zeilen, davon bleiben 319 offen. |

## Nativer Lauf, Matrix und Stempel

Der Lieferlauf auf `58e138e9b` endete um 19:47:19 MEZ mit Exit 0.
Die archivierten JUnit-Suiten weisen 277 bestandene Unit-Fälle je JDK und
144 bestandene PostgreSQL-Integrationsfälle aus. In keinem dieser Berichte
stehen Auslassungen, Fehlschläge oder Fehler. Der Vertragsbericht nennt 558
bestandene Port-Vertragsfälle.

Fünf Integrations- und Generator-Einheiten meldeten PASS. Die Stichprobe
des Archivgenerators war grün. Der native PostgreSQL-Lauf schrieb
`integration-blf-persistence-postgresql-jdk21` mit Eingangshash
`3d4ff7e0bfb72f5af769cdabc50dec8d27118e9bcd81a4f3307a871a2c9c00ff`.
Der Generatorstempel für PostgreSQL passte zum Eingang und wurde übernommen.

Der Matrix- und Stempellauf endete um 19:47:50 MEZ mit Exit 0.
`make spec-abdeckung` meldete 2.374 Fälle mit Kennung, 490 Festlegungen
ohne Nachweis und null Befunde. Die erzeugte Matrix ist bytegleich mit
der Matrix auf der Anspruchsbasis. Sie führt die PostgreSQL-Integration
als `Einheit PASS`. `make stempel-check` meldete die gültige Selbstprobe
und gültige Stempel.

## Gegenproben

Die sieben Testblobs der Vorprobe `2ea4bc5d` stimmen bytegleich mit `58e138e9b` überein.
Die Vorprobe führte 277 Unit-Fälle je JDK ohne
Auslassungen oder Fehler aus.

Mit gezielt veränderten Sollwerten endete die getrennte Kopie von `2ea4bc5d` um
19:44:07 MEZ mit Make-Exit 2. Je JDK liefen 277 Fälle. Genau die zehn vorgesehenen
Vergleiche meldeten `AssertionFailedError`, alle übrigen Modul-Fälle bestanden.
Die JUnit-XMLs weisen keine Fehler oder Auslassungen aus. Der Sollwertlauf belegt
das Eingreifen der Vergleiche bei den protokollierten Abweichungen.

Der zweite Prüflauf wich in drei fachlichen Projektionen auf `58e138e9b` ab.
Er endete um 19:51:21 MEZ mit dem erwarteten Make-Exit 2.
Die Tests und ihre Sollwerte blieben dabei bytegleich zum Lieferquellstand.
Auf JDK 21 und JDK 25 meldeten je 277 Modul-Fälle die drei erwarteten
`AssertionFailedError` an den neuen Orakeln und acht weitere
`AssertionFailedError` in den DDL-Fixture-Bytevergleichen nach der Änderung der
kanonischen Fremdschlüsselausgabe. Alle übrigen Modul-Fälle bestanden.
Das Laufprotokoll der Referenzanwendung weist je JDK vier
`DdlFixtureCoreTest`-Abweichungen an ihren Vergleichen desselben Outputs aus.

| Kontrollierte Abweichung | Beobachteter Grund |
|---|---|
| Der Einzelabruf gibt die gelesene Relationsversion um eins erhöht zurück. | Der Fachwert enthält Version 4 bei erwartetem Wert 3. Mandant, Kennungen und Typ bleiben gleich. |
| Der kanonische Fremdschlüsselname enthält den zusätzlichen Suffix `_probe`. | Die Prüfung auf den vollständigen erwarteten Fremdschlüsseleintrag liefert `false`. |
| Die Audit-Gap-Ausgabe verkürzt den oberen Zeitwert auf Mikrosekunden. | Die Projektion meldet `07:02:00.123456Z` bei erwartetem `07:02:00.123456790Z`. Die übrigen Gap-Werte bleiben gleich. |

Jede der drei Fallgruppen weist damit einen Fehlschlag nach Abweichung im beobachteten
fachlichen Verhalten auf. Der LOW-Befund des Reviews betrifft die Bezeichnung der
Audit-Gap-Endpunkte. Das Orakel erfasst Ganzzahlen um 2^53 und Nanosekunden.

## Lieferstand und Verdikt

Auf dem technischen Stand `8765145f3` meldete das erste Vollgate eine
Vertragszelle im Sensorindex mit 207 Zeichen. In `c14bd81ec` wurde
allein diese Zelle gekürzt. Matrix und PostgreSQL-Integrationsstempel
sind am Lieferstand `c14bd81ec` bytegleich zu den archivierten
Laufartefakten. Quellen und SPEC-539 entsprechen dem geprüften Quellstand.
Die Stempel- und Messdateien stammen aus den beobachteten Läufen.

`make gates` endete nach dem Doku-Nachzug auf `c14bd81ec` um
19:56:27 MEZ mit Exit 0. Das Doku-Gate meldete null Befunde.
`make stempel-check` bestätigte erneut die Stempel.
Der Vollgate-Bericht hält 2.268/3.233 gedeckte Unit-Zeilen und
1.385/1.988 gedeckte Zweige bei Untergrenze 70 % fest. Der technische
Worktree ist sauber. Die drei Fallgruppen, der Zielabstand, die native
Bindung und die Matrix sind am Lieferstand bestätigt.

**Merge-blockierend:** nein.

**Übergabe:** Der Planner verankert Laufbelege, Risikoausgänge, Registersichtung und Steering-Loop-Eintrag
in §7 vor dem getrennten Lifecycle-Move. Die Prüfung der drei Paarungen folgt an der Wellen-Closure.
