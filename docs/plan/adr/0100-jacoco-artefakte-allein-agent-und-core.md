# ADR-0100: JaCoCo-Artefakte allein Agent und Core

**Status:** Accepted

**Datum:** 2026-12-10

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), allein in den Stellen,
die §Umfang der Ablösung nennt: die Menge der Artefakte, die der Build nach Nr. 1 bezieht. Alle übrigen Punkte der
ADR-0099 gelten fort, auch die Version 0.8.15 und die Herkunftsprüfung nach Nr. 11.

**Bezug:** keine Anforderung des Lastenhefts; die Abdeckung ist ein Werkzeug der Entwicklung.
[ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Schärft:** — [`SPEC-537`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) nennt JaCoCo mit der
Version aus `gradle/libs.versions.toml`, aber keine Artefakte; die Spezifikation bleibt unverändert.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

[ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 1 lässt den Build
`org.jacoco.agent`, `org.jacoco.ant`, `org.jacoco.core` und `org.jacoco.report` beziehen und die Auswertung über
`org.jacoco.core` und `org.jacoco.report` laufen. Die Liste stammt aus dem Erkundungslauf
([`belege/0099/`](belege/0099/README.md)): Er erzeugte die Berichte je Modul mit dem Report-Task des Gradle-Plugins
`jacoco`, und der bezieht `ant` und `report` (`jacoco.log` des Belegs).

Die Umsetzung braucht davon zwei:

- **Messung:** Das Gradle-Plugin `jacoco` setzt den Agent an den Test-Task `test` (`openiam.stempel`, `toolVersion`
  aus `gradle/libs.versions.toml`). Es läuft kein Report-Task.
- **Auswertung:** `build-logic/src/main/java/openiam/abdeckung/Abdeckung.java` liest die Ausführungsdaten und zählt je
  Modul allein mit `org.jacoco.core` (`ExecutionDataReader`, `Analyzer`, `CoverageBuilder`); `build-logic` bindet von
  JaCoCo nur `libs.jacoco.core` ein. `make coverage-check` startet sie ohne Gradle mit dem Klassenpfad aus Core und
  ASM.
- **Bericht:** JSON und JUnit XML nach [`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports)
  schreibt `tools/repo/coverage-check.sh` aus der Ausgabe der Auswertung. `org.jacoco.report` liefert XML, HTML und
  CSV, keines dieser Formate.

`gradle/libs.versions.toml` führt `jacoco-core` und `jacoco-agent`; `gradle/verification-metadata.xml` trägt
Prüfsummen für `org.jacoco.agent`, `org.jacoco.core`, das Eltern-POM `org.jacoco.build`, `asm`, `asm-commons`,
`asm-tree`, `asm-bom` (9.10.1) und das Eltern-POM `org.ow2:ow2`, aber keine für `ant` und `report`. Die Metadaten
prüfen mit `verify-metadata` und ohne `verify-signatures`; `tools/repo/gradle.sh` fährt `make test` mit `--offline` und
`--dependency-verification strict`. Die Herkunft der acht Komponenten ist bei der Aufnahme nach Nr. 11 der ADR-0099
geprüft.

Bekannt ist eine neuere Version, JaCoCo 0.8.16; ihr Inhalt ist hier nicht geprüft. Gewählt bleibt 0.8.15: Erkundung
und Herkunftsprüfung liefen auf ihr, und ein Wechsel ändert Pins, die Eingang jeder Einheit sind
([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 a)) — jede gemessene Einheit führe neu, jede Messdatei
entstünde neu, dazu neue Prüfsummen und Signaturprüfung. Kein Befund des Repos verlangt den Wechsel, und die Version
ist nicht Gegenstand dieser Ablösung; ihr Trigger steht in ADR-0099.

## Entscheidung

Wir wählen **allein Agent und Core** (Option C).

1. **Artefakte.** Der Build bezieht `org.jacoco.agent` und `org.jacoco.core` in der Version aus
   `gradle/libs.versions.toml` (0.8.15, unverändert nach ADR-0099 Nr. 1) samt der Hülle, die Gradle für sie auflöst:
   das Eltern-POM `org.jacoco.build`, `asm`, `asm-commons`, `asm-tree`, `asm-bom` und das Eltern-POM `org.ow2:ow2`.
   `org.jacoco.ant` und `org.jacoco.report` bezieht er nicht.
2. **Rollen.** Der Agent misst, Core wertet aus. Den Bericht nach `SPEC-081` schreibt das Gate selbst.
3. **Erweiterung.** Die Menge ist die Hülle dessen, was Messung und Auswertung tatsächlich auflösen. Braucht ein
   späterer Lauf ein weiteres JaCoCo-Artefakt (etwa `report` für den Lauf der Durchstiche nach ADR-0099 Nr. 9), kommt
   es mit Eintrag in `gradle/libs.versions.toml`, Prüfsumme und Herkunft nach ADR-0099 Nr. 11 und `AGENTS.md` §3.1,
   ohne neue ADR. Ein Eintrag ohne Nutzer kommt nicht in die Metadaten.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Alle vier beziehen, wie ADR-0099 Nr. 1 | Wortlaut der ADR-0099 bleibt, keine Folge-ADR; ein späterer Report-Task bräuchte keinen Nachtrag | Zwei Artefakte ohne Nutzer mit Prüfsumme und Signaturprüfung; `make build-checksums` schreibt nur, was ein Task auflöst, also kämen sie von Hand oder über einen Schein-Task in die Metadaten; einen Eintrag, den kein Lauf liest, hält kein Lauf gegen Drift |
| B — `report` für den Bericht nutzen (Report-Task oder `org.jacoco.report` in der Auswertung) | Bewährte Formate, HTML zum Lesen; die Zähler kommen aus derselben Bibliothek | Keines seiner Formate ist der Bericht nach `SPEC-081`, eine Umwandlung bleibt; der Report-Task startet Gradle, wo `make coverage-check` heute ohne Gradle läuft; die Prüfung fremder Klassen-Kennungen (ADR-0099 Nr. 6) läuft trotzdem daneben; `report` mehr zu pinnen |
| **C — Allein Agent und Core (gewählt)** | Bezogen ist, was läuft; jeder Eintrag in den Metadaten hat einen Nutzer, der ihn unter strenger Prüfung auflöst; kein Gradle-Start in der Auswertung | Ein späterer Bericht in HTML oder XML braucht einen Nachtrag nach Nr. 3; der Bericht nach `SPEC-081` ist eigener Code im Gate |
| D — Kommandozeile `org.jacoco.cli` für Zusammenführen und Bericht | Fertige Werkzeuge ohne eigene Auswertung | Liefert ebenfalls kein JSON oder JUnit XML; bezieht `report` und eine Bibliothek für Argumente zusätzlich; die Textform der Messdatei nach ADR-0099 Nr. 5 und die Prüfung der Klassen-Kennungen bräuchten trotzdem Core |

## Umfang der Ablösung

[ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) (Accepted); alles Übrige gilt weiter,
darunter die Version 0.8.15, die Lizenzen und die Herkunftsprüfung nach Nr. 11:

| Stelle | Ausgang |
|---|---|
| Nr. 1 Satz 1, „Auswertung über `org.jacoco.core` und `org.jacoco.report`“ | abgelöst durch Nr. 2: Auswertung allein über Core |
| Nr. 1 Satz 2, die Liste `org.jacoco.agent`, `org.jacoco.ant`, `org.jacoco.core` und `org.jacoco.report` | abgelöst durch Nr. 1: Agent und Core samt Hülle; „samt der ASM-Bibliotheken“, Maven Central, Version und Prüfsummen weiter erfüllt |
| Verglichene Alternativen, Option C, Contra „vier Artefakte plus ASM“ | abgelöst: zwei Artefakte plus ASM |
| Fitness Function, Zeile „Umgebung“, soweit sie `make build-tools-verify` als Träger nennt | abgelöst durch die Fitness Function hier: `make build-tools-verify` prüft die Werkzeuge aus `tools/repo/tool-pins.txt` und die Gradle-Version, keine Bibliothek; der Träger ist der Build mit strenger Prüfung |

## Konsequenzen

- Positiv: Jeder JaCoCo-Eintrag in `gradle/verification-metadata.xml` hat einen Nutzer unter `make test`; die Menge
  folgt dem, was läuft.
- Positiv: Zwei Artefakte weniger mit Prüfsumme und Signaturprüfung.
- Negativ, akzeptiert: Ein Bericht in HTML oder XML von JaCoCo fehlt; wer ihn lokal braucht, nimmt ihn nach Nr. 3
  auf. Grund: Kein Lauf des Repos braucht ihn heute; Nr. 3 macht den Nachtrag zu einer Pin-Änderung, nicht zu einer
  Entscheidung.
- Negativ, akzeptiert: Gradle prüft keine Signaturen (`verify-signatures` aus); ein neues Artefakt bekommt seine
  Prüfsumme beim ersten Laden, die Herkunft prüft der Lauf nach ADR-0099 Nr. 11 von Hand. Grund: unverändert aus
  ADR-0099 und `AGENTS.md` §3.1; diese ADR ändert daran nichts.
- Folgepflicht: keine an Code, Spezifikation oder Plan; der Stand, auf dem `make gates` grün ist, setzt Nr. 1 schon
  um. Mit der Annahme vermerkt der ADR-Index die Teilablösung der ADR-0099.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Gradle, `--offline --dependency-verification strict` gegen `gradle/verification-metadata.xml` (`verify-metadata` an) | Ein Artefakt, das ein Task auflöst und das keine Prüfsumme in den Metadaten hat, bricht den Lauf, auch wenn es im Cache liegt; bezieht der Build `ant` oder `report` ohne Nachtrag nach Nr. 3, wird `make test` rot | `make test` |

Belegt ([`belege/0100/`](belege/0100/README.md)): Gegen die Metadaten des Repos lösen `org.jacoco.agent` und
`org.jacoco.core` mit Exit 0 auf; `org.jacoco.report` und `org.jacoco.ant` brechen mit „Dependency verification
failed“ und Exit 1, obwohl beide aus der Erkundung im Cache liegen.

Grenze: Ein Eintrag in den Metadaten, den kein Task auflöst, fällt keinem Lauf auf; Gradle meldet nicht genutzte
Prüfsummen nicht. Nr. 3 („ein Eintrag ohne Nutzer kommt nicht in die Metadaten“) hält das Review.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Lauf des Repos einen Bericht von JaCoCo in HTML, XML oder CSV braucht, etwa der Lauf der Durchstiche nach
  ADR-0099 Nr. 9 — dann ist zu entscheiden, ob Nr. 3 ihn trägt oder die Auswertung den Bericht schreibt;
- die Auswertung für JSON oder JUnit XML nach `SPEC-081` eigene Zählung braucht, die Core nicht liefert;
- eine Gradle-Version das Plugin `jacoco` beim Test-Task Artefakte über den Agent hinaus auflösen lässt (Messgröße:
  `make test` rot mit „Dependency verification failed“ für ein JaCoCo-Artefakt);
- [ADR-0099](0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) `Deprecated` wird oder in Nr. 1
  weiter abgelöst wird, etwa in der Version.

## Belege

[`belege/0100/`](belege/0100/README.md): Auflösung je JaCoCo-Artefakt gegen die Metadaten des Repos, ohne Netz, mit
Skript und Protokoll. Nicht gemessen: ein Lauf über `make test` mit einem Task, der `report` oder `ant` bezieht.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-10 | Proposed | — |
| 2026-12-10 | Accepted (Operator) | slice-320 |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
