# Verifikation von slice-842 am Stand 58ed889bb, Teil 1 — 2027-01-02

**Review-Art:** Unabhängige Verifikation von DoD, Entscheidungen und Plan gegen Code vor der Closure.

**Gegenstand:** `38b9d8010..58ed889bb` auf dem Zweig `slice-842`.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-02

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-842, sein Code-Review mit Nachschau und Nachtrag
- [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität);
  `SPEC-513` Anm. 6, `SPEC-540` Anm. 9, `SPEC-542` Anm. 10
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md);
  der Entwurf 0249 vom Zweig `slice-843`, auf diesem Zweig liegt sie nicht
- Gate-Nachweis und Protokolle des Implementers

Selbst gefahren, in einer Wegwerfkopie von `58ed889bb`: die Probe der Aufzeichnung unverändert und mit sechs eigenen
Mutationen in zwei Sammelläufen, `werte-check.sh`, 20 Gegenbeispiele mit den Quellen des Reviews und zwei neue.
Integration und E2E fuhr die Verifikation nicht.

---

## Verdikt

**Teil 1 bestanden, kein blockierender Befund.** Der Slice ist noch nicht fertig: DoD C, die Fälle der Stufe
Integration und die Closure stehen aus (Teil 2).

| DoD | Verdikt | Beleg |
|---|---|---|
| **A** Aufzeichnung | bestätigt, soweit ohne Docker prüfbar; A5 und A14 in Teil 2 | Probe Exit 0; Gegenbeispiele; Code gelesen |
| A, ohne Schalter kein Agent, Bericht nennt den Schalter | bestätigt | A13; Plugin wird allein mit `OPENIAM_AUFZEICHNUNG=1` angewandt; Fälle der Integrationsprobe |
| **B** Vorschau mit Gründen | bestätigt; B1 im Lauf in Teil 2 | B2 bis B12 in der Probe; B5: Exit 2 ohne Zuordnung |
| **C** Messung | offen | Messbericht fehlt am Stand |
| `make gates` | bestätigt für diesen Stand | Protokoll mit Exit 0; der Hash des Nachweises gleicht dem der Wegwerfkopie. Danach geänderte Dateien verlangen einen neuen Lauf für den Stand, der nach `main` geht |
| Jede Mutation aus §3 rot, §7 nennt ihre Meldung | offen | Läufe zu N-10 und N-11 und §7 stehen aus |
| `make stempel-check` | am Stand nicht erfüllt: fünf Einheiten ungültig; mit `b4f4b158a` behoben | Die Eingangs-Hashes der dort committeten Stempel gleichen denen, die `make stempel-check` nannte; Lauf ohne Schalter Exit 0, 5 Einheiten `PASS` |
| E2E | offen, Pflicht an der Closure | siehe „Nötige Läufe“ |
| Review | liegt vor, seit `afd6b6faa` im Zweig | keine weitere Nachschau verlangt |
| Bauanleitung, Sensor-Beschreibung, `harness/README.md` | bestätigt, V-3 | gelesen gegen Code |
| §7, Register, Risiken, Paarungen | offen | Closure |

**Einstufung.**

| Punkt | Stufe | Geschützte Eigenschaft und Folge |
|---|---|---|
| Vollständiger Eingang je Testklasse | korrektheitskritisch, sobald `slice-843` übernimmt | Fehlt ein Eingang still, gilt ein alter `PASS` für geänderten Code: falsche Freigabe. Heute überspringt nichts |
| Werte nur als Prüfsumme | sicherheitskritisch | Ein Geheimnis stünde lesbar in Ablage oder Ausgabe |
| Probelauf schreibt keinen Stempel | korrektheitskritisch | Ein Lauf mit Agent gälte als Nachweis |
| Summen, Texte | unkritisch | Diagnose |

**Anforderung und Entscheidungen.**
[LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität)
bleibt unberührt: Kein Contract-Test entfällt oder ändert seinen Exit.
Zum Entwurf 0249 passen Nr. 1 (eigene Sonde, ASM 9.10.1, kein neues Artefakt), Nr. 3 (benutzte Klassen, Initialisierung,
Suche) und Nr. 4 (kein Auffanggrund, leere Liste der Ausnahmen). Bei fremden Archiven ist der Code strenger: Andere
Klassennamen zählen für alle. `WECHSELND`, Freigabe und Übernahme gehören zu `slice-843` und sind hier nicht behauptet.

## Befunde des Reviews am Endstand

| Befund | Ergebnis |
|---|---|
| F-1, F-2, F-3, F-4 | nachgestellt: je der erwartete Grund mit Namen |
| F-5 | nachgestellt: Exit 2 mit Zeile und Klasse |
| F-6 | nachgestellt: kein Klartext; anderer Wert nennt `PGPASSWORD: geändert` |
| F-7, F-8, F-9 | Fälle in der Probe vorhanden und grün |
| F-10, F-11, F-13 | Texte gelesen; ältere Commits nennen weiter [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) |
| F-12 | Probe mit tieferem `TMPDIR` grün |
| N-1, N-2, N-3 | nachgestellt: jede Testklasse bzw. die lesende ist betroffen |
| N-4, N-7, N-8, N-9 | Fälle oder Grenze vorhanden, nicht eigens nachgestellt |
| N-5 | nachgestellt: drei zu weite Muster, der Testprozess startet nicht |
| N-6 | ein Name mit „geheim“ unter `wert` oder `verzeichnis` wird abgewiesen |
| N-10 | S1, S2b, S3, S5: Die zweite Testklasse ist jetzt betroffen. S4 (Strom aus einmaliger Arbeit) bleibt „wäre übernommen“ und steht als Grenze in der Sensor-Beschreibung |
| N-11 | S9 und S10 zählen jetzt |
| N-12 | als Grenze genannt |

## Eigene Mutationen

| Mutation | Rot in |
|---|---|
| Ein beteiligter zulässiger Schreiber genügt | B12 Faden aus einmaliger Arbeit, kind aus einmaliger Arbeit, Faden der anderen |
| Erkennung der Datei entfällt | B12 Verweis |
| Neues, entfallenes oder umbenanntes Archiv zählt nicht | B2 neues Archiv, Archiv entfallen, neue Klassennamen, zweites Archiv |
| Weitere JVM zählt nicht zum laufenden Abschnitt | B12 kind aus einmaliger Arbeit |
| `RandomAccessFile` gilt als Lesen | B12 RandomAccessFile |
| Neue und entfallene Werte zählen nicht | B2 zone, docker, ohne-wert, eigenschaft, user.timezone und weitere; B5 Art |

## Befunde

| ID | Stufe | Befund | Abhilfe |
|---|---|---|---|
| V-1 | LOW | **Löschen zählt nicht als Schreiben.** Einmalige Arbeit legt ein Verzeichnis mit einer Datei an, die erste Testklasse löscht sie, die zweite listet das Verzeichnis. Löscht die erste nach einer Änderung nicht mehr, sieht die zweite einen Namen statt keinem und gilt als „wäre übernommen“. Das steht weder unter „Nicht gezählt“ noch in der Sensor-Beschreibung. Auch S4 fehlt in der Tabelle des Plans. Keine Testklasse der drei Integrationseinheiten listet heute ein Verzeichnis | beide Grenzen in Plan und Sensor-Beschreibung nennen oder zählen |
| V-2 | LOW | §1 sagt „Kein Gate in `make gates`“, §3 und `repo.mk` hängen `aufzeichnung-werte-check` ein. Es prüft hier „0 Liste(n)“; die erste Liste bringt `slice-845` | §1 um die Ausnahme ergänzen |
| V-3 | INFO | `werte-check.sh` und `harness/README.md` nennen allein die Regel `wert`; der Code weist Geheimnisse auch unter `verzeichnis` ab, die Selbstprobe hat dafür keinen Fall | Text und Fall ergänzen |
| V-4 | INFO | Eigene Probeläufe der Verifikation (Deckel 5G) liefen während der Messung ohne Schalter (23:59 bis 00:07) und am Beginn der ersten mit Schalter (00:10 bis 00:14). Der Plan verlangt Läufe ohne weiteren schweren Lauf | im Messbericht als fremde Last nennen; stützt sich eine Zahl auf den Laufzeitvergleich, diese Läufe wiederholen |

**Klasse.** V-1 gehört zu „Eingang fehlt still“. Sie trat im Review, in der Nachschau und im Nachtrag auf und hier
wieder. Nach der Regel der Rolle entscheidet jetzt der Mensch:

1. **Grenze nennen und weitergehen** (Empfehlung): V-1 und S4 kommen in Tabelle und Sensor-Beschreibung, und
   `slice-843` nimmt beide in die Liste seiner eingebauten Fehler auf. Heute wird nichts übersprungen.
2. **Weiterarbeiten:** Löschen und fremde Ströme in der Sonde erfassen, mit je einem Fall, vor dem Merge.
3. **Rest als Slice in `open/`**, als Startbedingung der Freigabe in `slice-843`.

## Plan gegen Diff

Jede Datei aus §3 liegt vor, bis auf `messbericht.md`. Keine Datei im Diff fehlt im Plan.
`gradle/verification-metadata.xml` und `tools/repo/gradle.sh` sind unverändert, wie zugesagt. Außer V-2 sagt keine Zeile
der DoD zu, was unter „Ausdrücklich NICHT“ steht.

## Nötige Läufe

**E2E an der Closure: ja.** Der Diff ändert den Rahmen nach `SPEC-513` Anm. 6 Satz 3 (`build-logic/`, `gradle/`,
`repo.mk`, `tools/repo/stempel.sh`); das ist ein Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Es laufen, je einmal und
nacheinander, nach dem letzten Merge von `main` und vor dem Merge nach `main`:

1. `make e2e-embedded` über den Runner, Modus `auto`, mit `--closure`
2. `make keycloak-e2e-embedded`

Ein zusätzlicher Lauf vor dem Review entfällt: Start und Verdrahtung der Komposition stehen nicht im Diff. Deshalb gibt
es auch keinen Vorabtest, der sich anrechnen ließe.

**Läufe von `slice-845` ersetzen sie nicht.** Nr. 6 b) verlangt den Stand, der nach `main` geht; `slice-845` hat andere
Dateien, darunter `durchstich.sh`, `e2e-lauf.sh` und `EmbeddedInventory.kt`, und die Anrechnung gilt allein für den
Vorabtest desselben Slice. Gingen beide Slices als ein Stand nach `main`, liefe die Folge auf diesem Stand. Ob sie dann
für beide zählt, sagt die Spezifikation nicht ausdrücklich; das wäre vorher zu entscheiden.

Nach den beiden Läufen sind nur noch Dateien der Ausnahme zulässig (`docs/`, `spec/`, `stempel/`, `.claude/`,
`.harness/`), sonst laufen sie neu. Alle Korrekturen an Probe und Werkzeug gehören davor.

## Teil 2

- Mutationen zu N-10 und N-11 und die Tabelle der Meldungen in §7
- A5 (umgekehrte Reihenfolge), A14 (gleiche Fälle, Ergebnisse, Exit) und B1 (falscher Spaltentyp) an der Sonde des
  Endstands: Die vorliegenden vollen Läufe mit Schalter sind älter als die Korrekturen ab `6b701ef79` und endeten mit
  Exit 1, weil in ihrer Kopie der Bericht von `make contract-test` fehlte
- Messbericht mit den drei Läufen und den 24 Slices. Der Plan ändert seit `afd6b6faa` den Weg der Messung (Abschnitte
  eigener Commits statt erster bis letzter Commit); der Bericht hat diesem Weg zu folgen
- `make gates` am Stand mit den neuen Fällen der Probe, `make stempel-check`, E2E, §7
