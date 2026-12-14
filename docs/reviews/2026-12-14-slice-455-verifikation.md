# Verifikationsbericht für slice-455 · 2026-12-14

**Rolle** Verifier auf `verify-slice-455`, Codex (GPT-6), nach `v7.0.0` · `regelwerk/modul-11-verification.md`.

**Geprüfter Stand** `565b9e0c4..2c18f101a` auf `slice-455`. `565b9e0c4` liegt auf `main`. Die unabhängigen
Berichte des Reviewers sind `bd01cf283` und `9260d16c4`. Die Nachschau bestätigt F-1 bis F-4 am Prüfstand.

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

- Slice 455 §1–3 und §6–7, die Katalogzeilen `E2E-007`, `E2E-011`, `E2E-053`, `TEN-E2E-004` sowie
  `SPEC-004` j), `SPEC-123`, `SPEC-125` d) und f), `SPEC-301` Nr. 5, `SPEC-384` Nr. 2 f) und `SPEC-545` Anm. 12.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) und `AGENTS.md`.

## DoD und Planabgleich

| DoD aus §2 | Befund am Stand `2c18f101a` |
|---|---|
| Objektmutation und Löschung | E2E-007/011 sind in slice-456 zugeordnet. 456 trägt den Gewinnerwert, das exakt zugehörige gespeicherte Löschprotokoll sowie dessen Leserprojektion und den Audit-Fachfeldsatz. Die Katalogverweise für Provisionierung und Restore bleiben eigenständige Nachweise. 458 trägt TEN-E2E-004 vom Verwaltungsport über den produktiven Löschlauf bis zum Schlüsselabschluss. Der erste Commit verankert das Löschprotokoll. Je löschpflichtigem Speicher sind Vorherbestand und die Orakel »A leer« und »B unverändert« gefordert. |
| Aktivierung und Neuberechnung | Slice 457 trägt die getrennten Läufe, T1–T3, Auftragsidentität und Abschluss sowie vollständige offene Mengen. Das Orakel am Commit und mehrere erwartete Rückschreibwirkungen fehlen im Träger. V-1 und V-2 halten die Lücken. |
| Policy-Graph | Slice 073 verlangt dieselbe Relationsanfrage, denselben Mandanten, wirksame Rolle, Zieltyp und Pfad. Die Quellressource bleibt neutral. Ausschließlich der Zielwert wechselt. Erwartet sind `ALLOW` und `DENY`. |
| Gates und Stempel | `make gates` endet mit Exit 0 nach 499 s. Der integrierte `make stempel-check` meldet gültige Stempel. Der Gate-Beleg umfasst `2c18f101a` und die während der Stichprobe aktualisierte Messdatei. Der nächste Stand braucht seinen eigenen Beleg. |
| Unabhängiges Review und Verifikation | Erstbericht und Nachschau liegen als getrennte Commits vor. Dieser Bericht hält die DoD-Verifikation am geprüften Stand. |
| Öffentlicher Vertrag | Entfällt. Der Diff ändert sechs Planungsdateien. |
| Closure-Notiz und Register | §7 trägt den Lerneintrag und den vorhandenen Beleg aus Slice 429. Die Planner-Closure verankert die Rollenberichte und den Ausgang der neuen Befunde. |
| Risiken aus §6 | Beide Risiken tragen einen Ausgang. Der benannte Haltepunkt vor Fortsetzung und der Prozessabbruch nach festgeschriebener Gruppe sind in §3 und 457 unterschieden. V-1 und V-2 gehören in den Abschlussstand. |
| Paarungen | Die Wellen-Closure prüft Anker, Folge-Slices und Register. |

Die drei Lieferpunkte wurden gegen §1 und die Grenzen von 429, 346, 338 und 454 gelesen. Die Planung ordnet die
künftigen Orakel zu. Katalog, Teststufen, Assertions, Werkzeuge, Matrix und Laufcode behalten ihren Vertragsstand.
Die vier Katalognachweise gehören je in beide Kompositionen. Die Roadmap führt 456 bis 458 für Welle 007. Deren
Start-Trigger verlangen den gemeinsamen Runner und beobachtbare Fachwege. Slice 458 verlangt zusätzlich die
gebundene produktive Mandantenverwaltung samt Löschworker aus Welle 005.

## Findings

| ID | Kategorie | Befund | Quelle und Ort | Gegenprobe im Planabgleich |
|---|---|---|---|---|
| V-1 | MEDIUM | Slice 457 fordert die sofortige Wirksamkeit ausdrücklich für Stand 3. Für Stand 1 und Stand 2 fehlt das Ablesen des aktiven Stands am erfolgreichen Commit vor Fortschritt des Workers. Bei den zwei Fehlversuchen in Lauf 2 fehlen die fehlenden Aufgaben als ausdrückliches Orakel. | `SPEC-085` E2E-053 · Slice 455 §2 und §3 · Slice 457 §2, Läufe 1 und 2 | Der Plan ließe einen nach dem Commit verzögert sichtbaren Stand 2 oder eine früh angelegte Aufgabe im fehlgeschlagenen Lauf zu. Auftragsmengen, Fehler-Audit und Wiederanlauf können zugleich die beschriebenen Bedingungen erfüllen. |
| V-2 | MEDIUM | Slice 457 nennt Regelentfall und `RULE_SNAPSHOT_UNAVAILABLE` ohne erwartete Wirkung auf den gespeicherten Zustand. Bei vollständiger Auslassung steht »endet ohne Objektmutation«. `COMPLETED`, unveränderte Objektversion und ausbleibendes Objektänderungsereignis sind im Träger ungenannt. Die Satztabelle zu Slice 455 verlangt die Wirkungen. | `SPEC-085` E2E-053 und `SPEC-004` j) · Slice 455 §2 und §3 · Slice 457 §2, Rückschreiben | Der Fehlercode mit zusätzlichem Rückschreiben, die Wirksamkeit einer entfallenen Regel oder ein Auftrag mit abweichendem Endzustand und leeren offenen Einträgen können die benannten Trägerprüfungen bestehen. |

**Befundklasse** Erwartete Wirkung geht bei der Übergabe an den Nachweisträger verloren. Den ganzen Stand
von Slice 457 am vollständigen Katalogorakel nachziehen. In 456 ist `OBJECT_VERSION_CONFLICT` der im Satzabgleich
belegte Ausgang des zweiten Schreibversuchs. Der Träger kann den Code an der Stelle ausdrücklich nennen.

## Sensorbelege

- `git diff --check 565b9e0c4..2c18f101a` war grün. `git merge-base --is-ancestor f0b9bdb7b 565b9e0c4` bestätigt
  die Abstammung des archivierten Referenzlaufs.
- Drei JSON-Berichte für den Referenzlauf `f0b9bdb7b` zählen 171, 12 und einen Fall. Alle 184 melden `PASS` in
  `embedded`. Die neun in §3 abgeglichenen Fälle sind nach Klasse und Name eindeutig auflösbar und führen
  jeweils `scenarioId: []`. Der archivierte Sollabgleich zu 429 zählt 126 erwartete `ohne-szenario`-Fälle.
  Es gibt keinen Bericht für `distributed`. Das stützt die Zuordnung als Teilbeleg und den offenen Paritätsnachweis.
- `make gates` protokolliert Exit 0 auf HEAD `2c18f101a`. Der Lauf aktualisiert allein die Messdatei
  `stempel/test-blf-testing-jdk21.abdeckung`. Aus dem Commit und der einzeln archivierten Messdatei
  reproduziert der Inhaltsabgleich den Gate-Hash
  `0b3a529b335bdbf4f9566655c317dbd3b609f9fca1ec1f5805757c06a2ac532d`.
  Damit liegt der grüne Beleg für den tatsächlich geprüften Inhalt vor. Der integrierte Stempelcheck
  meldet keine Integrations- oder Generator-Einheit ohne gültigen Stempel.
- Der Planungsdiff enthält keinen E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

## Verdikt

**Merge-blockierend** V-1 und V-2. Der Übergang an die Planner-Closure setzt die vollständige Orakelzuordnung
und die Bestätigung des korrigierten Stands voraus.
