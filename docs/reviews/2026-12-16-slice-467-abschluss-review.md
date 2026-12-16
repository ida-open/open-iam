# Review-Report: slice-467 — 2026-12-16

**Review-Art:** Code-Review gegen Slice-Plan §3, Spezifikation und Repo-Konventionen.

**Gegenstand:** Veröffentlichter Planstand `b79f0ce777044a3e78a71344cd1b538377fd7824` bis zum technischen
Kandidaten `3cd881b1e7c09c912d8063cd5c96e2af74dcb169`.
Die Erstsichtung prüfte den Entwurf zur Migrationsnaht auf der Messbasis `a8f98681b`. Die nächste Runde
prüfte den kombinierten Audit- und Migrationsdiff derselben Basis. Der offizielle Quellstand `2a7fe95ac`
enthält beide Korrekturen. Der technische Kandidat ergänzt Matrix und Stempel.

**Skill:** `.harness/skills/reviewer.md` @ `3ec2742b8` · <!-- d-check:ignore (Repo-spezifischer Skill) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16.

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

- Slice 467 §1 und §3, Welle 011 §3 und §5 sowie die Referenznachweise der Slices 353 und 466.
- `SPEC-256` Nr. 2 b), `SPEC-428` Nr. 2, `SPEC-458` Nr. 1, `SPEC-482` Nr. 7, `SPEC-538`, `SPEC-539`,
  `SPEC-542` Anm. 10 und `SPEC-545` Anm. 12. [Spezifikation](../../spec/specification.md)
- `ARC-009`, `ARC-056`, `ARC-069` und `ARC-103` für Persistenz, Audit, Referenzanwendung und Lebenszyklus.
  [Architektur](../../spec/architecture.md)
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung).
- [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.6 bis §3.9, §4 und §6 sowie die Vorgängerbefunde für
  [Slice 353](2026-12-16-slice-353-abschluss-review.md) und [Slice 466](2026-12-16-slice-466-abschluss-review.md).

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

### F-1 · MEDIUM · Tag nennt mehr als der Fall prüft

- **Befund.** Der frühe Installationsfall kennzeichnete die Katalogprüfungen im exklusiven Zugang. Die positive
  Probe bleibt grün, wenn der Koordinator den gelesenen Digest abruft und seinen Vergleich mit dem gebundenen Wert
  auslässt.
- **Quelle.** `AGENTS.md` §3.7 und `SPEC-256` Nr. 2 b).
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5.
- **Pfad.** `RegistryTextUpgradeTest.kt` im frühen Migrationsentwurf auf `a8f98681b` ·
  `Die Katalogprüfungen liegen im exklusiven Zugang vor DDL und vor Commit.`
- **Durch ein Gate verifizierbar.** Nein. Die Reichweite ergibt sich aus dem Testkörper.
- **Nachschau.** Geschlossen vor dem kombinierten Messlauf und auf `3cd881b1e` bestätigt. Der Installationstest
  benennt Kataloglesungen und DDL-Übergabe an der Sitzungsnaht. Der `SPEC-256`-Tag dieser beiden neuen Fälle steht
  ausschließlich am Manifesttest. Die Produktfälle tragen Abweichung und Rücknahme am physischen Katalog.

### F-2 · LOW · Fall schreibt Ist fest, wo die Spezifikation schweigt

- **Befund.** Der frühe Manifesttest verglich den vollständigen Dateitext. Ein Manifest mit identischen
  Bindungswerten in anderer Zeilenreihenfolge oder ohne abschließendes LF ließe den Test rot werden.
- **Quelle.** `AGENTS.md` §3.9, `SPEC-256` Nr. 2 b) und Maintainability.
- **Pfad.** `RegistryTextUpgradeTest.kt` im kombinierten Messdiff auf `a8f98681b` ·
  `assertEquals(manifest, Files.readString(directory.resolve("upgrade.properties")))`.
- **Durch ein Gate verifizierbar.** Nein. Der frühere Textvergleich ist im Diff erkennbar.
- **Nachschau.** Geschlossen auf `2a7fe95ac` und in `3cd881b1e` bestätigt. `Properties.load` liest das Manifest
  wie beim Installationspfad. Der vollständige Map-Vergleich bindet alle erwarteten Namen und Werte, unabhängig
  von Zeilenreihenfolge und abschließendem Zeilenende.

### Öffentlicher JDBC-Pfad

- Die öffentlichen Aufrufe für Registry- und Herkunfts-Upgrade führen über `prepareBound` und `installBound` zum
  selben Ablauf. Sie konstruieren ihren jeweils konkreten Plan und binden ihn mit der übergebenen JDBC-Verbindung
  an die private `JdbcUpgradeSession`. Die Schnittstellen `UpgradeCatalog`, `UpgradeInstallSession` und `UpgradeDdl`
  und die Einspeisepunkte sind im Kotlin-Modul intern. Datei-, Revisions- und Manifestvalidierung behalten ihren
  Ort vor dem jeweiligen ersten Verbindungsbezug.
- `prepareBound` öffnet, prüft, liest und schließt erst die Quelle und dann das Ziel. Der Manifestzugriff folgt
  auf beide geschlossenen Verbindungen. Bei der Installation gehören das Lesen und Abschalten von `autoCommit`
  zur äußeren Verbindungsklammer. Der Rollback-Umfang beginnt danach, vor Ermittlung der Sperrmenge.
- Der Koordinator vereinigt und sortiert aktuelle und geplante Tabellen. Die JDBC-Sitzung qualifiziert sie mit
  `public`. Ein Statement setzt den lokalen Suchpfad, fordert die exklusive Tabellensperre an und führt die
  unveränderte DDL aus. Ausgangsprüfung und frischer Ausgangsdigest liegen vor DDL, Zielprüfung und frischer
  Zieldigest danach auf derselben Verbindung. `catalogDigest` und die konkreten Planabfragen behalten Bindungen,
  Cursoriteration und Ressourcenfreigabe. Der Registry-Plan vergleicht die Digests. Der Herkunftsplan führt
  zusätzlich seine konkrete Katalogprüfung aus.
- Das Statement schließt vor `commit`. Eine `Exception` im Transaktionsumfang, auch beim Statement-Schließen
  oder Commit, löst den Rollback-Versuch aus. Die ursprüngliche Ausnahme wird weitergegeben und ein Rollback-Fehler
  bleibt ihr unterdrückt beigefügt. Die Verbindung schließt per `use`. Fehler bei Verbindungsbezug und
  `autoCommit`-Vorbereitung sowie beim äußeren Schließen liegen außerhalb des Rollback-Umfangs.

### Geltung der Unit- und Sensor-Belege

- Der neue P-256-Fall prüft den öffentlichen TSV-Schlüssel mit festem Signaturvektor, SPKI-Bytes, Schlüsselkennung,
  Algorithmus, Gültigkeitsdaten und Mandant. Der geladene Installationsbestand bleibt leer. Die Java-Signaturprüfung
  verwendet den tatsächlich geladenen Schlüssel. Die Ed25519- und Kopplungsfälle tragen ihre eigenen Beobachtungen.
- Die Audit-Vorprüfung benutzt den öffentlichen JDBC-Konstruktor und `verifyInstallationChain`. Sie beobachtet
  `NOT_INITIALIZED` vor Verbindungs- und Schlüsselbezug. Der vorhandene Vorprüfungsfall verwendet interne Lesedoubles
  und prüft `verifyChain` für einen Mandanten. Der neue Fall trägt damit einen eigenen Aufrufweg.
- `harness/README.md` §Sensors nennt Audit, Referenzaufbau und Migration bei `make test`. Die Zelle umfasst
  196 Zeichen bei einer Grenze von 200. `harness/sensors/test.md` beschreibt die Manifestwerte, Sitzungsübergaben,
  Audit-Vorprüfung und den P-256-Fall. Es benennt die tatsächliche Installation am Registry-Durchstich.
- 899 von 1.209 gedeckten Unit-Zeilen entsprechen 74,3 %. Nach
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 bleibt die Untergrenze
  beim nächsten kleineren Vielfachen von fünf, also 70 %. Spezifikation, Historie und Gate-Konfiguration führen
  denselben Wert wie auf der Basis. Gegenüber 857 von 1.187 Zeilen steigen Zähler und Nenner um 42 und 22 Zeilen.
  Für 80 % sind mindestens 968 gedeckte Zeilen nötig, der Rest beträgt 69 Zeilen.

## Negativbefunde

- `referenzanwendung/src/main/` ist geprüft, ohne Befund. Die öffentliche Betriebsstrecke entspricht in Ablauf und
  Ressourcenbindung dem bisherigen JDBC-Pfad.
- `referenzanwendung/src/test/` ist geprüft, ohne offenen Befund. Die drei neuen Tags benennen ihre jeweiligen
  Beobachtungen am Manifest, Schlüsselbestand und öffentlichen Audit-Eingang.
- `harness/`, `spec/` und `tools/repo/coverage/` sind geprüft, ohne Befund. Die Sensoren folgen den neuen Fällen und
  die Sperrklinke ergibt dieselbe Untergrenze.
- `docs/plan/planning/`, `docs/developer/` und `stempel/` sind geprüft, ohne Befund. Der Plan ordnet die Testgrenzen
  den Trägern zu. Die Matrix zählt je einen neuen Unit-Fall für `SPEC-256`, `SPEC-458` und `SPEC-482`.
  Die Stempel-Köpfe entsprechen dem protokollierten Eingang beider gelaufenen Einheiten.

## Gelesene Laufbelege

- Der reguläre Lauf auf `2a7fe95accefe79102960da238fd522c5c7b4307` endete um 13:01:12 MEZ mit Exit 0. Die XML-Suiten
  weisen die vier neuen Fälle auf JDK 21 und 25 aus, jeweils ohne Fehler oder Auslassungen. Beide Unit-Stempel tragen
  `PASS`. Die Messdatei von JDK 21 trägt den Eingangs-Hash ihres Unit-Stempels.
- Der Abdeckungsbericht weist 899 von 1.209 Zeilen und 416 von 749 Zweigen aus. Der Matrixlauf meldet 2.347 Fälle
  mit Kennung und null Formbefunde. `git diff --check` für den vollständigen Kandidatendiff blieb leer.
- Das statische Review hält den fachlichen Diff und die gelesenen Unit-Belege fest. Die unabhängige Verifikation
  prüft technische DoD, Gate und Stempel. Die Slice-Closure trägt die E2E-Belege.

## Summary

| Kategorie | Gefunden | Offen |
|---|---:|---:|
| HIGH | 0 | 0 |
| MEDIUM | 1 | 0 |
| LOW | 1 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Tag nennt mehr als der Fall prüft · Fall schreibt Ist fest, wo die Spezifikation
schweigt.

## Verdikt

**Merge-blockierend:** nein. F-1 und F-2 sind am technischen Kandidaten `3cd881b1e` geschlossen.

**Übergabe:** Dieser Bericht begleitet den geprüften Diff zur unabhängigen Verifikation. Die Finding-Klassen gehen
in die Closure von Slice 467 §7 ein.
