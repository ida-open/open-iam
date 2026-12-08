# Verifikationsbericht · slice-243 — 2026-12-08

**Review-Art:** Verifikation von DoD und Spec mit Plan-vs.-Code-Abgleich.

**Gegenstand:** `slice-243` auf `81b8dd78a8060402e92a1005a130c3ed1ae9c64b`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- `slice-243` §§1–3 und §6, einschließlich der übernommenen Fälle aus `slice-173` und `slice-198`.
- `SPEC-126`, `SPEC-238` Nr. 3, `SPEC-299` Nr. 2, 5 und 7, `SPEC-403` Nr. 2–4, `SPEC-428` Nr. 2,
  `SPEC-441` Nr. 4 e), `SPEC-443` Nr. 4, `SPEC-456` Nr. 1–3 und `SPEC-463` Nr. 1 a). `AGENTS.md` §§3.8, 4
  und 6.
- Erstreview auf `42a62932` und Nachschau auf `3978ffbc`. Verifikationsmaßstab
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Ausgeführte Sensoren und ausgewertete Belege

- `make -j4 gates` endete auf `81b8dd78` mit Exit 0. Der Marker `gates-passed.head` nennt diesen Commit.
- Der zusammengeführte JSON-Bericht weist 556 bestandene Vertragsfälle aus. Alle zwölf `BLR-SC` und elf
  `UVP-SC` stehen mit ihren Teil-Vermerken auf PASS. `stempel-check` bestätigt Einheiten und Belege.
- Die BLF-Testkit-XML enthalten auf JDK 21 und 25 je 4.228 Tests ohne Fehler, Skip oder Abbruch. Darunter sind
  je 898 Einträge in `DrivingViolationTest`. Die 101 Runtime- und 78 UVP-Gegenadapter treffen die erwarteten
  Fallmengen ohne Harness-Fehler. Der Katalog führt 19 neue und acht geänderte Fallmengen.
- Die JDK-21-XML von `3978ffbc` belegen die Korrektur des Sollkatalogs. Der absteigende Attributvergleich
  traf zusätzlich zu `UVP-SC-01` die Folgeseite nach `aB` in `UVP-SC-02`. Auf `81b8dd78` bestätigt jede
  JVM die Menge aus beiden Fällen.
- `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf `3978ffbc`
  mit Exit 0. Die XML belegen in dieser Reihenfolge 73, 13 und einen bestandenen Test. Bis `81b8dd78`
  änderten sich genau zwei Dateien.
  - `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/DrivingViolationTest.kt`
    führt die zusätzliche Sollzuordnung.
  - `docs/developer/bauen-und-testen.md` präzisiert die Entwicklerdokumentation und ihre Zeilenumbrüche.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| `BLR-SC-01/02`, Kontext | Vier Operationen mit passendem, fehlendem und anderem Mandanten ergeben vor READY `NOT_INITIALIZED`. READY-Kontrolle derselben Operationen und getrennte Kontextprüfungen in `BLR-SC-02` unterscheiden fehlenden und abweichenden Mandanten. Der Zähler bestätigt ausbleibende Schreibvorgänge am Initialisierungsrand. |
| `BLR-SC-03/04`, Paket und Trace | Die aktive Paketfolge `d1,a1` unterscheidet sich von lexikografischer Folge. `matchedRuleIds` und `effects` werden als geordnete Listen geprüft, einschließlich des früheren Stands. Bei existierendem Objekt und gültiger Schemaversion trennt derselbe unbekannte Paketname mit `a/b` und `1` Formfehler und fehlenden Stand. |
| `BLR-SC-05/08`, Version und Existenz | `validate` und `evaluate` prüfen blinde Aufrufe mit Versionsfehler und fehlender Kennung. Objektgebundene Leseerlaubnis erlaubt das vorhandene eigene Objekt. Für unbekannte und fremdmandantliche IDs bleibt die Antwort `ACCESS_DENIED`. `RuntimeTypeReadFixture` stellt `ALL_OF_TYPE` ausdrücklich bereit und macht Versionsfehler sowie `OBJECT_NOT_FOUND` beobachtbar. Der delegierte Basisaufbau besteht `BLR-SC-08` mit einem Teil-Vermerk für diese Variante. |
| `BLR-SC-06/07/12`, Ergebnis und Query | Derselbe gespeicherte FLAG-Stand liefert in `-06` eine echte Regelabweisung bei Simulation und eine leere Abweisungsliste ohne Simulation. `-07` hält `decisions` über gültige und ungültige Validierungen leer. `-12` beobachtet den Vorrang von Berechtigung und Adressverwendung über der Indexprüfung am selben Attribut. |
| `UVP-SC-01/02/03`, Ordnung und Cursor | Die beiden UUID-Hälften, Attributnamen in UTF-8-Folge und die genauen Seitengrenzen samt Cursor werden beobachtet. Beide Cursorteile werden mit gültigen und ungültigen Werten variiert. Ein verborgener Rest erzeugt keinen weiteren Cursor. Bei absteigendem Attributvergleich betrifft der Defekt auch die Folgeseite nach `aB` in `-02`. |
| `UVP-SC-06/08/09`, Vorschau und Bestätigung | Vorschau- und Bestätigungsrecht sind getrennt. Derselbe Principal mit Confirm-Aktion und Policy-Leserecht, aber ohne Read-Aktion, führt Erst- und Wiederholungsaufruf aus. Wert, Vermerk und einzelner Bestätigungseintrag sind beobachtet. Read-Aktion allein und Confirm-Aktion ohne Policy-Lesen sind eigenständige Abweisungen. |
| Grenzen und Anschluss | Die Testkit-Aussagen sind in Sensor- und Entwicklerdoku gebunden. Der produktive UVP-Anschluss in `wave-004-kern` trägt die weitere READY- und Mandantenprüfung, getrennte Policy-Leserechte sowie `E2E-054` mit `CALCULATION_CONFIRMATION.actor` des bestätigenden Principals. Der externe Verbrauchernachweis von `OWN-ADAPTER-02` bleibt bei `slice-147`. |

## Befunde und Übergabe

Der Planner trägt den UVP-Prüfauftrag samt Auslöser in die W004-Roadmap ein, dokumentiert die
Risikoausgänge, den Registerbeleg und den Lerneintrag. Die drei Paarungen gehören zur Wellen-Closure.

**Verdikt:** Die fachlichen Lieferpunkte sind bestätigt. Die unabhängige Verifikation meldet keine
weiteren blockierenden Befunde.
