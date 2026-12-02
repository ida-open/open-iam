# Verifikation slice-066: Freigabenachweis der Regelpakete — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3, §6) und die
Zusagen der Spec-Stellen des Kopfes (`SPEC-041`, `SPEC-185`, `SPEC-463`, `SPEC-113`) mit
[LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), nicht gegen den Diff;
den hat das Review getan.

**Vorbehalt:** Verifier ist die Maschine w3. Gebaut hat slice-066 die Maschine w2, reviewt hat w1
([Review](2026-12-02-slice-066.md), F-1 bis F-4, INFO-1 bis INFO-6). w3 hat weder gebaut noch reviewt. Eine
Implementer-Datei liegt nicht vor; die Behauptung sind die DoD, die Commit-Folge und der Review-Report. Keine Aussage
aus Slice, Review oder Meldung ist ohne eigenen Lauf übernommen.

**Stand:** `4095987` (Arbeitsbaum `/Development/open-iam-verif-066`, detached, sauber). Slice-Commits seit dem
Anspruchs-Commit `7b9b273` (reiner Move nach `in-progress/`, liegt auf dem Hauptzweig): `72acd41` Plan, `a668ba4` Code,
`038a221` Risiken, `0661f4f` Fälle zu F-1 bis F-4, `4095987` Plan und Risiken. `a668ba4` liegt auf dem Hauptzweig.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02 · Rechner open-iam-w3.

**Ergebnis:** Die drei Liefer-Punkte der DoD und `make gates` sind auf `4095987` bestätigt. Die Mutationen aus F-1
(M4, M5, M12), F-2 und F-4 (M10, M11) sind rot, M9 ist grün wie vom Autor angegeben, und die Spec lässt die Gleichheit
offen. Die drei Durchstich-Targets enden mit Exit 0. Ein MEDIUM (V-1: `packageId` und `version` des Nachweises gegen die
Datei ohne Fall), drei LOW/INFO; kein HIGH. Alle zehn Kästchen von §2 stehen noch offen, davon vier Closure-Zeilen
inhaltlich ausstehend.

## DoD Zeile für Zeile

| Nr. | Behauptung (§2) | Beleg (selbst gefahren) | bestätigt |
|---|---|---|---|
| 1 | `submit`, `activate`, Laden prüfen Digest, `installationId`, `scope`, beide Unterschriften; `SCOPE_MISMATCH` bzw. `INTEGRITY_FAILED`; aktiver Stand bleibt; Fall je Bedingung, rot unter Mutation | `PackageApprovals.receive`/`checkActivation`/`checkLoad`; `blf-catalog:test` 26 Fälle (20 `FreigabenachweisTest`, 6 `RulePackageCatalogTest`) je JDK 21 und 25, 0 übersprungen, 0 Fehler; Helfer `rejected` prüft Code, `active()` unverändert, Audit `REJECTED`. Rot: Digest (Y2), Installation (X6), Scope (X5), Laden-Bindung (X7), Unterschriften beim Laden (M4, M4b, M5, M5b, M12, M12a, M12b), Aktivierung (X1, X2). **Aber** `packageId` (Y1) und `version` (X4) des Nachweises gegen die Datei bleiben unter Mutation grün (V-1). Bindung bei der Aktivierung allein (gleichwertig zum Laden, Review INFO-2) nicht mutiert | ja, mit V-1 |
| 2 | Fehlende Unterschrift, Schlüssel ohne Principal, derselbe Schlüssel, derselbe Principal ist `NOT_APPROVED`; Fälle aus `SEC-52` für Regelpakete grün | Fälle `eine Unterschrift allein aktiviert nicht …`, `derselbe Schluessel, derselbe oeffentliche Schluessel oder derselbe Principal …`, `ein Schluessel ohne Principal …`, `der Ersteller gibt selbst frei …`, `nach der Freigabe geaendert (SEC-52)`; rot unter X3, X8, X9, F2. Der Teil „dieselbe Person“ von `SEC-52` und `THR-006`/`THR-051` ist benannt statt gebaut (V-3) | ja, mit V-3 |
| 3 | Paket der Referenzanwendung trägt Freigabenachweis mit zwei vom Lauf erzeugten Schlüsseln; Allowlist übergibt die Komposition; `make durchstich` und `make durchstich-ganzer-weg` grün | `Freigabe.kt` erzeugt zwei Ed25519-Paare im Speicher; `git grep` nach `PRIVATE KEY` und Base64-Präfixen von Ed25519/EC ohne Treffer außerhalb von Baseline und Reports; `make durchstich` Exit 0 (`durchstichTest` 32 Fälle in vier Klassen, 0 übersprungen, davon `ohne Freigabe und mit fremden Schluesseln wird kein Paket aktiv …`), `make durchstich-ganzer-weg` Exit 0 (1 Fall); zusätzlich `make durchstich-keycloak` Exit 0 (6 Fälle) | ja |
| 4 | `make gates` grün | Exit 0, 56 s, `26 von 28 stempelbaren Einheiten uebernommen`, zwei Stichproben (`test-blf-persistence-postgresql-jdk21`, `fixtures-architecture-check`) liefen `PASS`; `solid-check: 8 Befund(e), davon 0 FAIL`; `gesamt: 0 Befund(e)`; Arbeitsbaum danach ohne Änderung (`git status` leer). Weil der Lauf die Tests von `blf-catalog` übernahm, habe ich sie selbst gefahren (Zeile 1) | ja |
| 5 | Review durchgeführt, Report liegt vor | `docs/reviews/2026-12-02-slice-066.md` von w1 (nicht Bauer w2) auf `a668ba4`; die Befunde F-1 bis F-4 sind in `0661f4f` gehalten (siehe unten); das Kästchen steht noch offen | Report ja; Kästchen offen |
| 6 | Doku-Update, falls öffentlicher Vertrag berührt | `docs/developer/bauen-und-testen.md` nennt Schlüssel des Durchstichs und der Messung; Zeile `make durchstich` in `harness/README.md` nennt keine Zahl und bleibt zutreffend; `make docs-check-host` siehe Läufe | ja; Kästchen offen |
| 7 | Closure-Notiz mit Lerneintrag | §7 steht auf „offen bis zur Closure“ | nein, steht aus |
| 8 | Beobachtungs-Register fortgeschrieben | kein Eintrag zu slice-066 unter `docs/plan/planning/observations/` | nein, steht aus |
| 9 | Jedes Risiko aus §6 trägt einen Ausgang | vier Zeilen „Ausgang: bei Closure“ (noch kein Wert), drei „weiter offen“ mit Träger `wave-004-kern` | nein, steht aus |
| 10 | Die drei Paarungen getragen | Closure-Pflicht der Welle | nein, steht aus |

## Befunde des Reviews: Ausgang je Befund

| Befund | Gehalten durch | Beleg | Ausgang vorhanden |
|---|---|---|---|
| F-1 MEDIUM | Fall `beim Laden zaehlt jede festgehaltene Unterschrift jeder Rolle, und beide Rollen muessen vorliegen` | M4, M4b, M5, M5b, M12, M12a, M12b alle rot, je Fall genau dieser (M12 zusätzlich der Ladefall) | ja |
| F-2 MEDIUM | `keyValue` über den Punkt der Kurve; Fall `derselbe Schluessel in zwei Kodierungen …` | alter Vergleich über Bytes (`contentEquals` der dekodierten Allowlist-Einträge) rot, ebenso Wegfall des Vergleichs (X9) | ja |
| F-3 LOW | Berechtigung vor `checkForm` in `RulePackageCatalog.submit`; Fall `ohne Berechtigung ist ACCESS_DENIED …` | Umstellung der Reihenfolge rot | ja |
| F-4 LOW | Fälle `validFrom gleich Zeitpunkt …`, `validUntil gleich Zeitpunkt …` | M10 und M11 rot, auch getrennt nach Zeitpunkt der Aktivierung und `signedAt` (M10n, M10s, M11n, M11s) | ja |
| INFO-3, INFO-6 | §6, zwei Zeilen „weiter offen, Träger `wave-004-kern`“ | Zeilen stehen in `4095987`; `wave-004-kern` führt in der Roadmap den Regelkatalog (`blf-catalog`) | ja |

## Mutationen

Wegwerfkopie `…/scratchpad/v066` (`git archive 4095987`), je eine Mutation an `PackageApprovals.kt` bzw.
`RulePackageCatalog.kt`, danach zurückgesetzt (Vergleich mit `git show` ohne Unterschied), je `:blf-catalog:test`
(JDK 21, strenge Prüfsummen, ohne Netz, Umgebung wie `tools/repo/gradle.sh`). Basislauf der Kopie grün, 26 Fälle je JDK.

| M | Mutation | Ergebnis | Fall |
|---|---|---|---|
| M4 | Laden: nur letzte Unterschrift je Rolle | rot | `beim Laden zaehlt jede festgehaltene Unterschrift …` |
| M4b | Laden: nur erste Unterschrift je Rolle | rot | derselbe |
| M5 | Laden: Unterschrift des Freigebenden nicht verifiziert | rot | derselbe |
| M5b | Laden: Unterschrift des Erstellers nicht verifiziert | rot | derselbe |
| M12 | Laden: fehlende Rolle (beide) nicht abgewiesen | rot (2) | derselbe und `beim Laden zaehlen Digest, Bindung …` |
| M12a | Laden: fehlender Ersteller nicht abgewiesen | rot | `beim Laden zaehlt jede …` |
| M12b | Laden: fehlender Freigebender nicht abgewiesen | rot (2) | beide Ladefälle |
| F2 | Schlüsselvergleich über die Bytes statt den Punkt | rot | `derselbe Schluessel in zwei Kodierungen …` |
| M10 | `validUntil` gleich Zeitpunkt gilt als abgelaufen | rot | `validUntil gleich Zeitpunkt …` |
| M10n / M10s | dasselbe nur für Zeitpunkt der Aktivierung / nur für `signedAt` | rot / rot | derselbe |
| M11 | `validFrom` gleich Zeitpunkt gilt als noch nicht gültig | rot | `validFrom gleich Zeitpunkt …` |
| M11n / M11s | nur Zeitpunkt der Aktivierung / nur `signedAt` | rot / rot | derselbe |
| M9 | `revokedAt` gleich Zeitpunkt gilt nicht als widerrufen | **grün**, wie vom Autor angegeben | — |
| F3 | Form des Nachweises vor der Berechtigung | rot | `ohne Berechtigung ist ACCESS_DENIED …` |
| X1 | Aktivierung: erste statt letzte Unterschrift je Rolle | rot | `je Rolle zaehlt die zuletzt entgegengenommene …` |
| X2 | Aktivierung: Principals nur der heutigen Zuordnung | rot | `der Principal zur Zeit der Entgegennahme zaehlt …` |
| X3 | Entgegennahme: neuer Stand ohne Ersteller | rot | `eine Unterschrift allein aktiviert nicht …` |
| X4 | Entgegennahme: `version` des Nachweises nicht gegen die Datei | **grün** | V-1 |
| Y1 | Entgegennahme: `packageId` des Nachweises nicht gegen die Datei | **grün** | V-1 |
| Y2 | Entgegennahme: `digest` nicht gegen die Datei | rot | `der Nachweis nennt einen anderen Stand …` |
| X5 | Entgegennahme: `scope` nicht verglichen | rot | `anderer Mandant, Installation statt Mandant …` |
| X6 | Entgegennahme: `installationId` nicht verglichen | rot | derselbe |
| X7 | Laden: `installationId` der Bindung nicht geprüft | rot | `beim Laden zaehlen Digest, Bindung …` |
| X8 | Schlüssel ohne Principal zugelassen | rot | `ein Schluessel ohne Principal …` |
| X9 | Aktivierung: gleicher Schlüssel zulässig | rot (2) | zwei Fälle |

Nicht mutiert: Bindung allein bei der Aktivierung und Verifikation des Freigebenden allein bei der Aktivierung (beide
doppelt gedeckt durch `graphOf` beim Laden, Review INFO-2), `revokedAt` mit einem Fall davor/danach (Review M17, M20).

### M9 und die Spec

`SPEC-185` Anm. 2: „kein Schlüssel darf zu diesem Zeitpunkt widerrufen sein (`revokedAt` vor der Aktivierung: nicht in
der Allowlist)“. „Vor der Aktivierung“ schließt die Gleichheit nicht eindeutig aus oder ein; „zu diesem Zeitpunkt
widerrufen“ ist beides lesbar. Der Katalog liest `revokedAt <= now` als widerrufen. Die Angabe des Autors stimmt: keine
Stelle legt die Gleichheit fest. Der Ausgang steht in §3 (Absatz nach der Befundtabelle) und in §6 („weiter offen,
Träger `wave-004-kern`“, Spezifikationsänderung vor der Übernahme der Allowlist). Der Träger ist eine Wellenzeile, kein
Slice mit eigener Kennung; die Roadmap-Zeile `wave-004-kern` führt den Regelkatalog (V-4).

## Spec gegen Code

| Zusage | Stelle | Beleg | bestätigt |
|---|---|---|---|
| `SPEC-041` g) (1): neuer Stand nur mit Unterschrift des Erstellers, sonst nichts gespeichert, keine `sequence` | `receive`; Fall `eine Unterschrift allein …` (`stored()` 0) | X3 rot | ja |
| g) (2): jede noch nicht geführte Unterschrift kommt hinzu, keine ersetzt; `activate` nimmt je Rolle die zuletzt entgegengenommene | `held + added`, `lastOrNull` | X1 rot | ja |
| g) (4): Berechtigung vor den Inhalten | `submit` | F3 rot | ja |
| d): Laden prüft Digest, `installationId`, `scope`, jede Signatur gegen die Schlüsselhistorie ohne Ablauf und Widerruf | `loaded`, `checkLoad` | Ladefälle, M4 bis M12b, X7 rot | ja |
| c): verschiedene öffentliche Schlüssel, auch unter zwei `keyId`; Schlüssel ohne Principal trägt keine Unterschrift | `keyValue`, `admitted` | F2, X8, X9 rot | ja |
| e): `NOT_APPROVED` (Unterschrift fehlt, Principal, Schlüssel), `INTEGRITY_FAILED` (Schlüssel/Unterschrift/Fenster), `SCOPE_MISMATCH` | Codes je Weg | Fälle je Code | ja |
| `SPEC-463` Nr. 7: `packageId`, `version`, `digest` des Nachweises gleich der Datei, sonst `INTEGRITY_FAILED` | `receive` | Digest rot, `packageId`/`version` grün | teilweise (V-1) |
| `SPEC-463` Nr. 6 c): Base64 mit Auffüllzeichen | `Base64.getDecoder()` toleriert fehlende | benannt in §6, Träger `wave-004-kern` | als Grenze benannt |
| `SPEC-041` c) zweiter Satz, h), i); `SPEC-336` | nicht gebaut | in §1, §3 „Benannt statt gebaut“ | als Grenze benannt |

## Plan §3 gegen den Diff

Basis ist der Anspruchs-Commit `7b9b273`; die Commits `72acd41`, `a668ba4`, `038a221`, `0661f4f`, `4095987` (ohne die
Stempel und die Plan-Datei). Aufgeführt und im Diff: `Rules.kt`, `Errors.kt`, `ApprovalTuple.kt`, `PackageApprovals.kt`,
`RulePackageCatalog.kt`, `CatalogFixture.kt`, `RulePackageCatalogTest.kt`, `FreigabenachweisTest.kt` (Plan: neu, trägt
die Abweichung `PackageApprovalsTest.kt` zu `FreigabenachweisTest.kt`), `Basiskomposition.kt`, `Freigabe.kt`,
`durchstich.sql`, `NeuberechnungTest.kt`, `ProzessTest.kt`, `GanzerWegTest.kt`, `messung/Steuerung.kt`, `Replikat.kt`,
`Freigeber.kt`, `bauen-und-testen.md`. Im Diff, nicht namentlich in der Tabelle: `ApprovalTupleTest.kt` (die Tabelle
nennt „Prüfvektor im Test“). Im Diff nicht erwartet: nichts außer 24 Stempeln unter `stempel/`. Nicht im Diff: ADRs,
`spec/`, `.a-check.yml`, Gradle-Prüfsummen, `tools/`, `harness/`, Compose. `compose-messung.yaml` unverändert wie
angegeben. Der Bereich `7b9b273..4095987` enthält daneben Commits fremder Slices (`slice-054` und andere); sie sind
nicht Gegenstand.

## Hard Rules und ADR-Konformität

| Regel / ADR | Prüfung | Ergebnis |
|---|---|---|
| `AGENTS.md` §3.1 Schlüssel, Pins | `git grep` nach privatem Material; keine Datei unter `gradle/`, `tools/`, `d-check.mk` im Diff | ohne Treffer |
| §3.2 Suppression | `git show a668ba4 0661f4f` nach `@Suppress`, `SuppressWarnings`, `noqa`; `make solid-check` 0 FAIL, acht Ausnahmen wie zuvor | ohne Treffer |
| §3.3 `git mv` | Diff der Slice-Commits ohne Rename | ok |
| §3.4 Sicht, Decke | `make docs-check-host` | ohne Befund |
| §3.5 ADR | keine ADR im Diff der Slice-Commits | ok |
| §3.7 Kommentare | KDoc gelesen: Indikativ, keine Slice- oder Wellennummer im Code | ok |
| §3.8 Stempel | von `make test`/`make gates` geschrieben (24 Dateien im Diff), `stempel-check` grün; dieser Lauf hat nichts geändert | ok |
| [ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md) | Verfahren (Tupel, Ed25519/ECDSA P-256), Rollen, Vorrang | Code wie die ADR gelesen, ohne Abweichung |
| [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | drei Durchstich-Targets | alle Exit 0 auf `4095987` |
| Commit-Messages der Slice-Commits | `git log` | nennen die Anforderung und die ADR, keine Struktur-ID |

Zur Aussage des Autors, der Diff berühre die Referenzanwendung nicht außer Stempeln: Sie trifft allein auf `0661f4f` zu.
`a668ba4` ändert `Basiskomposition.kt`, legt `Freigabe.kt` und `Freigeber.kt` an, ändert `durchstich.sql` und drei
Durchstich-Tests; der Pflichtlauf war also fällig, und ich habe ihn gefahren (V-2).

## Läufe

Alle auf `4095987` im Arbeitsbaum `/Development/open-iam-verif-066` (für `make` mit der Ablage von d-check und einem
Verweis auf die Werkzeuge des Hauptklons, beides ignoriert), Docker, Maschine w3, seriell. Auf dem Host lief zeitgleich
ein fremder `make gates` (`pgrep`), ohne beobachtete Störung.

| Befehl | Exit | Dauer | Maßgebliche Zeilen |
|---|---|---|---|
| `make gates` | 0 | 56 s | `26 von 28 stempelbaren Einheiten uebernommen`; `solid-check: 8 Befund(e), davon 0 FAIL`; `stempel-check: Selbstprobe und Stempel gueltig`; `gesamt: 0 Befund(e)` |
| `make durchstich` | 0 | 21 s | `BUILD SUCCESSFUL`; `durchstichTest` 11 + 11 + 3 + 7 Fälle, 0 übersprungen, 0 Fehler |
| `make durchstich-keycloak` | 0 | 38 s | `keycloakTest` 6 Fälle, 0 übersprungen, 0 Fehler |
| `make durchstich-ganzer-weg` | 0 | 32 s | `ganzerWegTest` 1 Fall, 0 Fehler |
| `:blf-catalog:test :blf-catalog:testJdk25` (Kopie) | 0 | 32 s | je JDK 20 + 6 Fälle, 0 Fehler |
| `:blf-model:test :referenzanwendung:test` (Kopie) | 0 | 17 s | `ApprovalTupleTest` 2 Fälle, `BasiskompositionTest` 1 Fall |
| Mutationen (Tabelle oben) | — | je ca. 20 s | siehe Tabelle |
| `make docs-check-host` mit diesem Bericht | 0 | — | siehe Commit |

Gestempelt übernommen hat `make gates` die Test-Tasks von `blf-catalog`, `blf-model` und `referenzanwendung`;
gleichwertig habe ich sie in der Kopie selbst gefahren. Nach allen Läufen ist `git status` im Arbeitsbaum ohne Änderung.

## Befunde

| ID | Kategorie | Befund | Beleg |
|---|---|---|---|
| V-1 | MEDIUM | `packageId` und `version` des Nachweises werden bei der Übergabe gegen die Datei verglichen (`SPEC-463` Nr. 7: sonst `RULE_PACKAGE_INTEGRITY_FAILED`), aber kein Fall wird unter dem Bruch rot: Entfällt der Vergleich von `version` (X4) oder `packageId` (Y1), bleiben alle Fälle grün; nur der `digest` (Y2) hat einen. Wirkung der Mutation: Ein Nachweis für ein anderes Paket oder eine andere Version wird mit gültiger Unterschrift angenommen und festgehalten, und der Fehler zeigt sich erst bei der Aktivierung oder beim Laden (das Tupel dort kommt aus dem Stand). Keine Umgehung der Freigabe, aber die Zusage der Spec an der Übergabe ist ohne Fall. Klasse `BEO-ALL/tragende-stelle-ohne-fall` (Risiko in §6). Übergabe: Implementer, zwei Fälle (Nachweis mit anderer `packageId`, mit anderer `version`; erwartet `INTEGRITY_FAILED` bei der Übergabe, nichts gespeichert). | X4, Y1 in `PackageApprovals.receive`, `approval.packageId != read.content.packageId \|\| approval.version != read.content.version \|\| …` |
| V-2 | INFO | Der Pflichtlauf nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) war fällig, weil `a668ba4` Code der Referenzanwendung ändert; der Autor hat die drei Targets laut Aufgabe nicht gefahren, das Review hat sie notiert, nicht gefahren. Gefahren auf `4095987`: alle drei Exit 0. | Läufe |
| V-3 | INFO | DoD 2 sagt „die Fälle aus `SEC-52` für Regelpakete grün“; `SEC-52` führt auch „derselben Person“, `THR-006` und `THR-051` bleiben nach `SPEC-113` offen. Der Slice baut das nicht (§1, §3 „Benannt statt gebaut“, Träger `wave-005-iam`); der Wortlaut trägt nur für „eine Unterschrift“ und „nach der Freigabe geändert“. Kein Befund gegen den Code; die Closure-Notiz sollte den Rest nennen, damit das Register nicht auf „bestanden“ gehoben wird. Übergabe: Planner (Closure). | `SEC-52` Zeile, §1 |
| V-4 | LOW | Die offenen Ausgänge „weiter offen“ (Gleichheit bei `revokedAt`, Kodierung ohne Auffüllzeichen und `signedAt` in der Zukunft, Allowlist als Schlüsselhistorie) nennen als Träger die Welle `wave-004-kern`, keinen Slice mit Kennung. Für die Spec-Lücke zu `revokedAt` (Spezifikationsänderung) braucht es einen Träger, der sie vor der Übernahme der Allowlist schließt; die Wellenzeile nennt sie nicht. Übergabe: Planner, bei der Closure einen Träger-Slice in `open/` oder die Zeile der Roadmap benennen. | §6, Roadmap-Zeile `wave-004-kern` |
| V-5 | INFO | Bindung und Unterschrift des Freigebenden bei der Aktivierung sind durch `graphOf` beim Laden doppelt geprüft; wer das Laden von der Aktivierung trennt, verliert beide Prüfungen, ohne dass ein Fall rot wird (Review INFO-2). Die Aktivierung hat damit keinen eigenen Fall für diese zwei Prüfungen; nicht mutiert, weil gleichwertig. | Review INFO-2 |
| V-6 | INFO | `make gates` übernimmt die Test-Tasks der betroffenen Einheiten über Stempel; der Beleg „grün“ der Test-Tasks hängt daher am Stempel. Eigene Läufe in der Kopie (Läufe oben) ersetzen die Übernahme für diese Verifikation. | Läufe |
| V-7 | INFO | DoD 5 bis 10 stehen aus bzw. offen (siehe unten). | Tabelle |

## Offene Kästchen (ohne Wertung)

Alle zehn Kästchen in §2 sind ungehakt. Inhaltlich erfüllt und nur noch zu haken: die drei Liefer-Punkte (Zeilen 1
bis 3,
mit V-1 zu Zeile 1), `make gates` (4), Review (5, Report liegt vor), Doku-Update (6). Inhaltlich ausstehend, vom
Implementer bzw. Planner nach dieser Verifikation zu schreiben: Closure-Notiz mit Lerneintrag (7), Beobachtungs-Register
(8), Ausgang je Risiko aus §6 (9, sieben Zeilen: vier „bei Closure“, drei „weiter offen“ mit Träger), die drei
Paarungen (10). §7 steht komplett auf „offen bis zur Closure“. Vier Closure-Zeilen stehen damit aus.

## Grenzen

- Nicht mutiert: `Freigabe`, `Freigeber`, `Steuerung`, `Replikat` (Referenzanwendung) und der Durchstich-Fall gegen
  PostgreSQL; die Mutationen laufen gegen `blf-catalog`. Ein Fall, den allein der Durchstich trägt, ist nicht belegt.
- Nicht gefahren: `make skalierungsmessung` (nicht Teil der DoD; die Datei der Schlüssel unter `MESSUNG_ARBEIT` ist
  gelesen,
  nicht ausgeführt).
- Die Spec ist gegen den Code gelesen, nicht gegen das Lastenheft neu geprüft.
- Der Bericht ersetzt kein Review und setzt keine DoD-Kästchen.

## Übergabe

Implementer: V-1 (zwei Fälle), danach Closure (DoD 7 bis 10, §6 mit Ausgängen, Register; V-3 in die Closure-Notiz).
Planner: V-4 (Träger mit Kennung).
