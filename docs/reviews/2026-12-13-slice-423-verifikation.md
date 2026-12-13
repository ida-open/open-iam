# Verifikations-Report: slice-423 — 2026-12-13

**Art:** Verifikation nach Modul 11 — Konformität gegen DoD (§2), Plan (§1 bis §3, §6),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5,
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und die Hard Rules (`AGENTS.md` §3.7, §3.8).
Gefragt ist „Bauen wir es richtig?“, nicht „das Richtige?“ (Validator) und nicht der Diff-Review (Reviewer, Report
`2026-12-13-slice-423-review.md` mit Nachschau).

**Gegenstand:** slice-423, Zweig `slice-423`, Kopf `774e9d321`, Basis `d5071dac2` (Merge-Basis mit `main`).
`main` steht bei `005fb25a5`.

**Rolle:** Verifier, frischer Kontext. **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-13

**Eingang:** DoD-Bestätigung und Sensor-Belege des Implementers (laut Auftrag), Plan, Review mit Nachschau.
Die Belege habe ich nicht übernommen, sondern die Läufe unten selbst gefahren. Kein `make gates`, kein E2E-Target,
kein Push (Auftrag).

> **Zitier-Form.** Dieser Report friert ein. Kennung statt Adresse, `make <target>` statt Link auf die
> Sensor-Datei, Baseline-Stellen als Tag und Pfad in Inline-Code.

---

## Läufe (selbst gefahren, unter `systemd-run --scope` mit `MemoryMax`, `timeout`; je ein schwerer Lauf, vorher
`free -g` und `pgrep -ax make`: 18 GB verfügbar, kein anderes `make`)

| Lauf | Ergebnis |
|---|---|
| Quellen ohne Kommentare und Leerraum, Basis gegen Kopf (Wegwerfskript, versteht Zeichenketten, Raw-Strings, geschachtelte Blockkommentare) | alle 18 geänderten Testdateien beider Module `SAME`; keine Datei hinzugefügt, gelöscht oder umbenannt (`git diff --name-status`) |
| `make umzugsbilanz` | PASS; Fälle der Basis 2193, des Arbeitsbaums 2193; bilanzpflichtig 0, Befunde 0 |
| `make spec-abdeckung` (fährt `make test`, 8G) | Exit 0; 334 Fälle mit Kennung, 0 Befunde, kein `nicht-definiert`; `git status` danach leer, die Matrix ist byte-gleich zum Commit |
| `make stempel-check` (zweimal) | Exit 0, „Selbstprobe und Stempel gueltig“, keine Einheit ohne gültigen Stempel, auch keine Integrations- oder Generator-Einheit |
| `make solid-check` | Exit 0, 0 FAIL; der eine Befund (`SOLID-ZEIT-01`, `TenantModelPolicyTest`) ist PASS einer Ausnahme und liegt nicht im Diff |
| `make docs-check-host` (vor dem Report) | Exit 0, 0 Befunde |
| `git merge-tree --write-tree HEAD main` | ein Inhaltskonflikt, siehe V-3 |

---

## DoD je Punkt

| # | Punkt (Kurzform) | Stand | Beleg |
|---|---|---|---|
| 1 | Umformen: keine Kennung allein im Kommentar, wo der Fall sie prüft; Ausnahmen mit Datei in §7 | Code erfüllt, §7 offen | Kennungen in Kommentaren außerhalb von `@spec`: nur `Doubles.kt` und `ProvisioningFixture.kt` (Hilfen, kein Fall). §7 trägt noch die Vorlage; die Liste der entfallenen Kennungen (F-5 des Reviews) fehlt, siehe V-1 |
| 2 | Matrix: `make spec-abdeckung` Exit 0 ohne Befund der Form; Matrix mit Commit, nach dem letzten Merge von `main` erzeugt | für diesen Stand erfüllt; nach dem Merge neu | Exit 0, 0 Befunde, Matrix byte-gleich. „Nach dem letzten Merge“ gilt erst nach der Rückführung, siehe V-3 |
| 3 | `make gates` grün; Stempel der berührten Einheiten committet; `make stempel-check` ohne Einheit ohne Stempel; `make umzugsbilanz` ohne Wegfall | teilweise belegt | `make stempel-check` Exit 0, `make umzugsbilanz` 0 Befunde (beides selbst). `make gates` nicht gefahren (Auftrag), im Plan kein Beleg; siehe V-2 |
| 4 | Review durchgeführt, Report liegt vor | erfüllt | `docs/reviews/2026-12-13-slice-423-review.md` mit Nachschau; F-1 bis F-4, F-6 bis F-8 geschlossen |
| 5 | Doku-Update bei Änderung eines öffentlichen Vertrags | entfällt | Der Diff ändert nur Kommentare, die Matrix, Stempel und Pläne; kein Vertrag |
| 6 | Closure-Notiz mit Steering-Loop-Lerneintrag | offen (Closure) | §7 leer; die Notiz entsteht aus diesem Report |
| 7 | Beobachtungs-Register fortgeschrieben, §7 nennt Beleg oder Ausgang | offen (Closure) | nichts im Diff unter `docs/plan/planning/observations/` |
| 8 | Jedes Risiko aus §6 trägt einen Ausgang | offen (Closure) | Ausgänge siehe unten „Risiken aus §6“ |
| 9 | Drei Paarungen von der Wellen-Closure geprüft | offen (Wellen-Closure) | nicht Gegenstand dieses Slice-Laufs |

**Prüfung der DoD gegen „Benannt statt gebaut“ und „Ausdrücklich NICHT“ (§1) und die Vorgänger-Grenzen:** Keine
DoD-Zeile sagt zu, was §1 ausschließt. Punkt 1 verlangt nur Ausnahmen, keine Zuordnung für Fälle ohne Kennung (dritter
Ausschluss); Punkt 2 und 3 verlangen keinen strengen Modus und keine Formprüfung in `make gates` (vierter Ausschluss);
kein Fall wurde umbenannt (fünfter Ausschluss, belegt durch `make umzugsbilanz` und den Vergleich ohne Kommentare).
Kein Befund an der DoD.

**Risiken aus §6:** (1) Klassen-Tag über Fälle mit verschiedenen Festlegungen: eingetreten bei `ProvisioningTest`
(zwei Fälle ohne [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung)-Gegenstand), im Review F-3 behoben,
der Tag sitzt jetzt an 40 Fällen. (2) Eingang vieler
Einheiten: eingetreten für sechs Einheiten (Beleg unten); nach dem Merge von `main` neu zu fahren. (3) Matrix nach
Merge veraltet: noch offen, tritt bei der Rückführung ein (V-3).

---

## Nur Kommentare (Plan §1, erster Ausschluss; ADR-0111 Nr. 5)

Verglichen: je Datei der Quelltext ohne Zeilenkommentare, Blockkommentare und Leerraum, `d5071dac2` gegen
`774e9d321`, beide Modulpfade. Ergebnis: 18 von 18 gleich. Damit ist kein Fall umbenannt (Namen stehen im Code), keine
Assertion und keine Annotation geändert. `@Test` zählt 265 über beide Module (263 plus 2 in `TargetObjectJsonTest`,
unberührt). Außerhalb von `iam/`, `stempel/` und `docs/` ändert der Diff nichts, insbesondere keine Schwelle und keine
Ausnahme in `tools/repo/solid/` (`LargeClass` bleibt bei 600 Zeilen; `make solid-check` meldet an
`ProvisioningTest` nichts).

## Zahlen

`build/spec-abdeckung/faelle.tsv` nach `make spec-abdeckung`: 241 verschiedene getaggte Fälle der beiden Module von
265 (351 Tag-Zeilen), 24 ohne Tag. `git grep` zählt 345 `@spec`-Zeilen im Testquelltext; die Differenz zu den 351
Tag-Zeilen der Fallliste (Klassen-Tags gelten je Fall, ein Tag am Fall und an der Klasse zählt einmal) habe ich nicht
Zeile für Zeile aufgelöst, die Fallzahl 241 stimmt mit der Nachschau überein. Je Klasse: AuditTest 25,
EigentumsnachweisTest 8, FehlerwegeKontoTest 9, IamBackgroundWorkPortTest 16,
JitterQuelleTest 6, KontoEigentumTest 16, KontoTest 8, MandantenbindungTest 6, OrderStateMachineTest 26,
ProviderAusfallTest 2, ProvisioningTest 40, ProvisioningTypesTest 2, RejectedRevocationsTest 12,
RelationStoreBlaetternTest 6, RevocationOutcomeTest 24, RevocationsTest 14, SollzustandTest 17,
StandardRolleAusserhalbPositivlisteTest 4; Summe 241. Die Matrix `docs/developer/spec-abdeckung.md` ist aus diesem
Stand erzeugt: ein Lauf von `make spec-abdeckung` ändert sie nicht.

## Kosten der Stempel (ADR-0111, Plan §3)

Gradle nennt `:open-iam-provisioning` allein in `referenzanwendung/build.gradle.kts` (`implementation`) und
`:open-iam-provisioning-types` ebenfalls dort (`testImplementation`); `git grep` über alle `*.kts` findet keine
weitere Kante. Folge: geändert sind Stempel von drei Einheiten je Familie (9 Dateien im Diff): `test-open-iam-
provisioning-jdk21/25` und `-types-jdk21/25` (Eingang geändert), `test-referenzanwendung-jdk21/25`. Die Types-Stempel
wurden im Commit `2edf99f20` neu geschrieben und in der Nacharbeit `d2f6473b4` nicht mehr berührt (dort keine
Types-Datei im Diff; Stempel der Nacharbeit: sechs Dateien). Das stimmt mit der Aussage des Implementers überein, die
Types-Einheiten seien in der Nacharbeit übernommen worden; für die erste Runde liefen sie. Keine Integrations- oder
Generator-Einheit hat das Modul im Klassenpfad (`make stempel-check` Exit 0, `make integration-test` nicht nötig,
`SPEC-542` Anm. 10 Nr. 6 a)). Im Lauf von `make spec-abdeckung` wurden 46 von 48 Einheiten übernommen; die Stichprobe
(rotiert nach dem Hash des Arbeitsbaums) fuhr `test-open-iam-provisioning-jdk25` und
`test-open-iam-access-types-jdk25` tatsächlich und endete PASS.

## E2E-Auslöser (`SPEC-542` Anm. 10 Nr. 7)

Der Diff berührt nichts unter `referenzanwendung/` (die Dateien dort ändert er nicht, allein deren Stempel unter
`stempel/`), kein E2E-Skript, nicht den Rahmen, kein Compose. `git diff --name-only d5071dac2 HEAD` zeigt allein
`iam/…/src/test`, `stempel/`, `docs/`. Kein Auslöser; kein E2E-Lauf nötig.

## Tags gegen Wortlaut (Stichprobe)

**Geprüft: 38 Fälle, davon 35 ohne Vorbehalt tragend, 3 knapp bzw. mittelbar, 0 nicht tragend.** Gewählt nach
`random.seed(423)` über die getaggten Fälle (26 Fälle), dazu 12 gezielt (SEC-103 (c), (e), (i); die vier Fälle von
`StandardRolleAusserhalbPositivlisteTest`; `SPEC-225`, `SPEC-340`, `SPEC-308`, `SPEC-095`, `SPEC-531`). Die Review-
Stichprobe habe ich nicht nachgebaut; die Fälle, die der Review ausdrücklich nennt (F-1, F-6, F-7 und ihre Nachbarn),
sind nicht dabei. Gelesen: Name, KDoc, Rumpf gegen den Wortlaut in `spec/specification.md` bzw. `spec/lastenheft.md`.

| Klasse | Fälle | Festlegung (Wortlaut gelesen) | Urteil |
|---|---|---|---|
| AuditTest | „erschöpfte Wiederholungen enden als QUARANTINED, ein zurückgerollter Übergang nach VERIFIED schreibt nichts“; „zwei Treffer im Ziel enden als QUARANTINED mit MATCH_AMBIGUOUS“ | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) c) (Ergebnis jedes Auftrags als Audit-Ereignis), `SPEC-139` (Quarantäne, Audit-Ergebnis `QUARANTINED`) | trägt, 2 |
| FehlerwegeKontoTest | „ein nicht lesbarer Istzustand im Sichtbarkeitsfenster zählt als lesende Wiederholung und wartet auf das Retry-After“; „nach einem überholten Lauf wird ein fremdes Objekt mit gleichem Abgleichsmerkmal nicht verwaltet“ | `SPEC-210`, `SPEC-138` Nr. 5, `SPEC-166` (r gilt auch bei nicht lesbarem Istzustand); `SPEC-365` Nr. 3 („Übereinstimmung des Abgleichsmerkmals … nie ein Nachweis“) und Nr. 2 e) | trägt, 2 |
| IamBackgroundWorkPortTest | „scheitert die Übernahme der Aufträge eines Mandanten, ist TENANT PERSISTENCE_UNAVAILABLE“; „INSTALLATION ist SCHEMA_VALIDATION_FAILED …“ | `SPEC-486` Nr. 3, `SPEC-531` Nr. 3 (Form und Regeln von `SPEC-486`) | trägt, 2 |
| KontoEigentumTest | `SEC-103` (c), (e), (i); „ein account ohne verwaltetes Paar führt den Auftrag nicht auf ein fremdes Objekt“; „… vor einem fremden Objekt mit gleichem Abgleichsmerkmal endet mit SCOPE_VIOLATION ohne Schreiben“ | `SEC-103` Fälle (c), (e), (i) gegen Aufbau und Orakel; `SPEC-365` Nr. 3 d) (geltend), Nr. 2 e); `SPEC-253` Nr. 10 c) nur mit dem Teil „Neuschreibung des `account` nach `VERIFIED`“, den die Fälle belegen | trägt, 5 |
| OrderStateMachineTest | „die lesenden Wiederholungen eines nicht lesbaren Istzustands enden nach der Grenze in der Quarantäne“; „retryAfter über der Höchstwartezeit ergibt genau die Höchstwartezeit, ohne Jitter auf r“; „retryAfter wird in Millisekunden genau gelesen“; „unbekannter Ausgang nach einem Schreiben führt nach RECONCILING, die Versuche begrenzen“ | `SPEC-210`, `SPEC-166`, `SPEC-119` Nr. 3, `SPEC-165` | trägt, 3; „Millisekunden genau“ trägt knapp: `SPEC-166` nennt r, nicht die Auflösung (V-4) |
| ProvisioningTest | „eine Client-Rolle eines anderen Clients als in der Positivliste wird nie aufgerufen“ | Klassen-Tag [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) ohne Kriterium: Navigation, kein Satz | trägt als Navigation; deckt in der Matrix keine Festlegung (kein Kriterium) |
| ProviderAusfallTest | „scheitert der Provider in apply vor dem ersten schreibenden Aufruf, endet der Versuch RETRYABLE“ | `SPEC-095` f) (2): temporärer Fehler vor dem ersten schreibenden Aufruf | trägt |
| RejectedRevocationsTest | „bleibt der angenommene Entzug wirkungslos, läuft der Auftrag bis zur Erschöpfung der Versuche“; „fällt aus einem mehrwertigen Feld ein Wert weg, bleibt der Auftrag offen, bis der Wegfall verifiziert ist“ | `SPEC-165`, `SPEC-137` Nr. 11 c), (3) (Wegfall bei mehrwertigem Feld), `PROV-E2E-022` | trägt, 2 |
| RevocationOutcomeTest | `PROV-E2E-019`: „läuft die Zuordnung neben dem Entzug einer Zuordnung bis zur Erschöpfung in ein Timeout …“; `PROV-E2E-022`: „geht ein Entzug vorübergehend aus, folgen die übrigen, die Wiederholung sendet allein ihn“; „trägt das Lesen … mehrere Treffer, endet der Auftrag mit MATCH_AMBIGUOUS“ (`SPEC-139`); „trägt das vorübergehend gescheiterte Lesen … ein retryAfter, wartet der Auftrag so lange“ (`SPEC-166`, `SPEC-137` Nr. 11 c) (3)); „liefert das Lesen nach einem abgewiesenen Entzug kein Ergebnis, bleibt der Auftrag offen“ | Orakel von `PROV-E2E-019` und `PROV-E2E-022`, `SPEC-137` Nr. 11 c) (2) und (3), `SPEC-139`, `SPEC-166` | trägt, 4; der letzte trägt nur mittelbar: der Satz „kein Ergebnis“ steht nicht wörtlich in (3), der Fall belegt die Folge „bleibt offen solange ein Entzug aussteht“ (im Review als INFO geführt) |
| RevocationsTest | „DISABLED bleibt, ACTIVE und ein fehlender Zustand ergeben keinen“; „die Abweisung gilt für Art und Name, nicht für den Namen allein“; „ein abgewiesener Entzug gilt nach dem Maß des Ziels, nicht nach Gleichheit“; „ein Gruppenpfad in anderer Schreibweise ist eine andere Zuordnung“ | `SPEC-137` Nr. 11 a) (`state` allein `DISABLED`/`DELETED`), `SPEC-138` Nr. 7 (Maß: `kind`, `name`, Art, `qualifier`; `sameGrant`) | trägt, 3; der Gruppenpfad-Fall trägt knapp: Nr. 11 a) sagt „die das Objekt schon trägt“, die Groß-/Kleinschreibung entscheidet `SPEC-138` Nr. 7 (V-4) |
| SollzustandTest | „im Sichtbarkeitsfenster liest ein Auftrag ohne erneutes apply, danach ruft er mit neuem Versuch“; „jede Meldung gibt dem Auftrag die correlationId ihrer Änderung“; „bei verzögerter Sichtbarkeit gilt der entziehende Auftrag ohne gesendeten Aufruf nicht als verifiziert“; „ein unbestimmter Abgleichswert bleibt in der Zielvorgabe leer“; „ohne Abgleichswert läuft ein Auftrag mit DISABLED ohne das Feld“ | `SPEC-138` Nr. 5; `SPEC-451` Nr. 6; `SPEC-225` Nr. 3 b) (3) (`RECONCILING`, nach Ablauf des Fensters, ohne erneutes `apply`); `SPEC-340` Nr. 7 d) | trägt, 5 |
| KontoTest | „die Zuordnungen kommen aus permissions der Rolle“ | `SPEC-308` Nr. 1 a) (Abbildung bildet Berechtigungsnamen auf die Positivliste ab) | trägt |
| StandardRolleAusserhalbPositivlisteTest | die vier Fälle (ohne Treffer, mit Treffer ohne Entzug, mit Treffer und Entzug, mit Treffer und Deaktivieren) | `SPEC-137` Nr. 8, `SPEC-220` Nr. 6 a) (`PRIVILEGE_EXCEEDED`, wenn die Positivliste die Standard-Rolle nicht nennt; Rolle wird nie zugeordnet oder entzogen) | trägt, 4 |

Kriterium (`Happy`, `Boundary`, `Negative`): `faelle.tsv` führt für beide Module keine einzige Tag-Zeile mit
Kriterium (alle 351 Zeilen `-`). Die Fälle „Grenze - …“ tragen die Grenze im Namen, nicht im Tag. Der Auftrag nannte
„Fälle mit Kriterium“; es gibt keine, die Prüfung entfällt und ist damit nicht verfehlt (der Plan verlangt kein
Kriterium).

Katalog-Kennungen: `SEC-103` (9 Fälle, davon 3 gelesen, die übrigen 6 im Review), `PROV-E2E-019` (8, davon 1 gelesen),
`PROV-E2E-022` (17, davon 5 gelesen, einer mittelbar). `SPEC-253` Nr. 10 c): in der Stichprobe 3 Fälle (`SEC-103`
(c), (e), (i)) mit dem Teil „Neuschreibung des `account`“; die fünf Fälle mit Freitext „ohne den Zustand nach dem
Scheitern“ habe ich nicht neu gelesen (Review-Nachschau F-1 geschlossen; offener Widerspruch trägt slice-435).

## Falsche Tags — bleiben sie unbemerkt? (ADR-0111 Nr. 6 / Grenze 1)

Wegwerfkopie des Stands `774e9d321` (`git clone --no-hardlinks`, `build/` kopiert), dort drei Tags in vorhandene
KDocs gesetzt, `bash tools/repo/spec-abdeckung.sh`:

| Mutation | Erwartung | Ergebnis |
|---|---|---|
| `@spec [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) Boundary` an „scheitert der Provider in apply vor dem ersten schreibenden Aufruf …“ (prüft keine Grenze) | nicht erkannt | Exit 0, 0 Befunde; Matrix zählt nun [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) Boundary` 1 statt „ohne Nachweis“ |
| `@spec SPEC-166` an „die Zuordnungen kommen aus permissions der Rolle“ (kein Backoff) | nicht erkannt | Exit 0, 0 Befunde; `SPEC-166` 23 auf 24 |
| `@spec PROV-E2E-019` an „INSTALLATION ist SCHEMA_VALIDATION_FAILED …“ (Katalog-Kennung eines anderen Falls) | nicht erkannt | Exit 0, 0 Befunde; `PROV-E2E-019` 8 auf 9 |
| Gegenprobe: `@spec SPEC-99999` (nicht definiert) | erkannt | Exit 1, `nicht-definiert: SPEC-99999` |

Bestätigt: Das Werkzeug erkennt die Form und die Existenz der Kennung, nicht ob der Fall sie prüft. Das Urteil trägt
allein die Stichprobe des Reviews und diese Verifikation. Die Wegwerfkopie ist gelöscht; die Arbeitskopie blieb
unverändert (`git status` sauber).

## Rückführung von `main` (`git merge-tree --write-tree HEAD main`)

Konflikt (Inhalt): `docs/plan/planning/wave-004-kern.md` (beide Seiten ändern die Tabelle; hier kommen `slice-435`
und `slice-436` hinzu, auf `main` zwei Zeilen von slice-411). Ohne Konflikt gemischt, aber danach ungültig:
`stempel/test-open-iam-provisioning-jdk21`, `….abdeckung`, `…-jdk25`, `stempel/test-referenzanwendung-jdk21`,
`….abdeckung`, `…-jdk25` (der Merge-Treiber `stempel/` behält die eigene Seite; `main` hat dieselben Dateien durch
Änderungen an `blf/core/blf-policy`, `blf/domain/blf-model` und `spec/specification.md` neu geschrieben). Die Matrix
`docs/developer/spec-abdeckung.md` erscheint nicht als Konflikt, weil `main` sie nicht ändert; sie ist nach dem Merge
trotzdem veraltet (Tags und Spezifikation von `main` fehlen) und wird mit `make spec-abdeckung` neu erzeugt, nie von
Hand. `main` ändert an `spec/specification.md` den Abschnitt zu Prüfungen und Regeln der Modellpakete
(`SPEC-…`-Zeilen zu `target`, `relationTypes`, Wege); keine Festlegung, die ein Tag dieses Slice nennt.

---

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | §7 des Plans trägt noch die Vorlage. DoD Punkt 1 verlangt je Ausnahme (Kennung ohne Tag) eine Zeile mit Datei in §7; die Liste aus F-5 des Reviews ([LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) k) in `KontoEigentumTest`; [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und `SPEC-453` Nr. 1 und Nr. 2 in `MandantenbindungTest`; `SPEC-308` Nr. 1 a) und `SPEC-137` Nr. 11 in `FehlerwegeKontoTest`; `SPEC-357` Nr. 5 in `IamBackgroundWorkPortTest`) und die Zahl der Fälle ohne Kennung je Datei stehen nirgends im Plan | Plan §2 Punkt 1, §1 dritter Ausschluss | `docs/plan/planning/in-progress/slice-423-…md` · „Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.“ | ja — Lesen von §7 | DoD-Ausnahme ohne Eintrag (Auflage an die Closure) |
| V-2 | LOW | `make gates` ist weder im Plan noch im Review belegt; ich habe es nicht gefahren (Auftrag). Gefahren und grün sind die Gates, die ein Kommentar berühren kann (`make docs-check-host`, `make solid-check`, `make stempel-check`, `make umzugsbilanz`). Für DoD Punkt 3 fehlt der Lauf auf dem Stand, der nach `main` geht | Plan §2 Punkt 3 | wie oben | nein — `make gates` auf dem gemergten Stand | Gate-Beleg steht aus (an der Closure nach dem Merge) |
| V-3 | MEDIUM | Der Zweig geht nicht ohne Nacharbeit nach `main`: ein Inhaltskonflikt in `wave-004-kern.md`, sechs gemischte Stempel sind nach dem Merge ungültig, die Matrix ist nach dem Merge veraltet. Die DoD (Punkt 2 „nach dem letzten Merge von `main`“, Punkt 3 „Stempel committet“) ist damit erst nach dem Merge und neuem Lauf erfüllt | Plan §2 Punkte 2 und 3, §6 dritter Punkt, `AGENTS.md` §3.8 | `docs/plan/planning/wave-004-kern.md` · Tabelle der Slices; `stempel/test-open-iam-provisioning-jdk21` | ja — `make spec-abdeckung`, `make stempel-check` nach dem Merge | Rückführung nach Basiswechsel (Matrix und Stempel nicht von Hand) |
| V-4 | INFO | Drei Fälle tragen ihren Tag knapp oder mittelbar, kein Fehler: „retryAfter wird in Millisekunden genau gelesen“ (`SPEC-166`, Auflösung nicht festgelegt), „ein Gruppenpfad in anderer Schreibweise ist eine andere Zuordnung“ (`SPEC-137` Nr. 11 a), Schreibweise liegt bei `SPEC-138` Nr. 7), „liefert das Lesen nach einem abgewiesenen Entzug kein Ergebnis“ (`SPEC-137` Nr. 11 c) (3), mittelbar; schon als INFO im Review) | [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5 | `OrderStateMachineTest`, `RevocationsTest`, `RevocationOutcomeTest` | nein | Tag trägt nur mittelbar |
| V-5 | INFO | Kein Tag der beiden Module trägt ein Kriterium; ein Tag ohne Kriterium an einem [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung)-Fall deckt in der Matrix keine Festlegung. Die Zeile [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) (60) liest sich stärker, als sie belegt. Ein späterer Fall-Slice kann Kriterien setzen | [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 e), `harness/sensors/spec-abdeckung.md` Grenze 1 | `docs/developer/spec-abdeckung.md` · Zeile [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) | nein | Zahl ohne Kriterium liest sich als Abdeckung |
| V-6 | INFO | Falsche Tags bleiben unbemerkt (Mutationsprobe oben, drei von drei); die Sicherung ist allein die Lektüre des Reviews. Das ist die in [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) benannte Grenze, kein Mangel dieses Slice | [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 6 | siehe Tabelle „Falsche Tags“ | ja — Probe wiederholbar | Grenze des Werkzeugs bestätigt |

Keine Befunde der Klassen, die der Review schon führte (Klasse aus der Runde davor wiederholt sich nicht): V-1 ist die
Fortführung des offenen F-5 (Auflage, kein neuer Fund).

**Offene Punkte aus dem Review (nennen, nicht lösen):**

- F-5 (LOW): Liste der Kennungen, die ohne Tag aus den Quellen entfielen, gehört in §7 der Closure-Notiz (V-1).
- slice-435 (Zustand nach gescheitertem Schreiben des Kontos, Widerspruch `RECONCILING` gegen `RETRYABLE`, Architect
  entscheidet) und slice-436 (Grenze „Feld ohne Felder“ beim ausstehenden Entzug) liegen in `open/`, sind in
  `wave-004-kern.md` gelistet und tragen Ziel, Abgrenzung und DoD. Die zwei INFO aus der Nachschau zu slice-435
  („Der Slice bringt die Entscheidung“ gegen „keine Entscheidung“) bleiben Sache des Planners.
- Neue Lerneinträge für die Closure-Notiz (Vorschlag, nicht gesetzt): Tag-Prüfung bleibt Lektüre
([ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Grenze 1);
  ein Klassen-Tag an einer Klasse mit gemischten Gegenständen wurde erst im Review gefunden; die Ausnahme „Kennung ist
  nicht definiert“ trug für `PROV-E2E-019` und `PROV-E2E-022` nicht, weil beide in der ersten Spalte der Tabelle der
  Pflichtfälle stehen (Klasse F-2 des Reviews).

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 (V-3, Rückführung) |
| LOW | 2 (V-1, V-2) |
| INFO | 3 (V-4, V-5, V-6) |

## Verdikt

**Konform mit Auflagen.** Der Diff tut, was der Plan nennt, und nicht mehr: nur Kommentare (18 von 18 Dateien gleich
ohne Kommentare, 2193 gegen 2193 Fälle, 0 Befunde), 241 von 265 Fällen getaggt, `make spec-abdeckung` Exit 0 ohne
Befund und ohne Änderung der Matrix, `make stempel-check` Exit 0, `make solid-check` und `make docs-check-host` grün,
kein E2E-Auslöser. Von 38 gelesenen Fällen trägt keiner nicht; drei tragen knapp oder mittelbar. Nicht erfüllt sind
allein Punkte, die an der Closure entstehen (§7, Notiz, Register) und der Gate-Lauf auf dem gemergten Stand.

Vor dem Merge nach `main` (Auflagen an die Closure, in dieser Reihenfolge): (1) `main` in den Zweig holen,
`wave-004-kern.md` von Hand zusammenführen (beide Zeilenmengen behalten), Matrix und Stempel nie von Hand; (2) `make
spec-abdeckung` (fährt `make test`) und `make gates` auf dem gemergten Stand, Stempel und Matrix committen; (3) §7 mit
den Ausnahmen aus V-1, den Zahlen je Datei und den Lerneinträgen füllen, Register fortschreiben. Kein Self-Review der
Nachschau nötig; die Nachschau-Zählung (241 von 265) stimmt mit der Fallliste überein.

Der Report ist ein Lauf-Beleg (dieser Diff, dieser Stand, dieses Modell, dieses Verdikt) und ersetzt weder die
Validierung gegen den Bedarf noch den Review.
