# Verifikationsbericht: slice-123 — 2026-12-03

**Vorbehalt:** Gleiche Maschine, anderer Kontext: Gebaut hat der Architect-Lauf von w2, den Plan hat der Reviewer in
frischem Kontext gelesen ([Review](2026-12-03-slice-123.md)), verifiziert hat dieser Lauf in einer Wegwerfkopie
(`/Development/open-iam-ver123`, losgelöst, Stand `ade17c34` = `origin/main`). Keine Zusage des Implementers ist
ungeprüft übernommen; gefahren und gelesen ist am Stand selbst.

**Frage:** Bauen wir es richtig? — gegen Plan, DoD und die Funde F-1 bis F-12 des Reviews. Nicht Gegenstand: ob es das
Richtige ist (Validator) und der Diff gegen Plan und Hard Rules (Reviewer).

**Gegenstand:** die 14 Commits `slice-123` auf `origin/main` (`git log origin/main --grep='slice-123'`), geändert
sind allein Markdown-Dateien unter `docs/` und `spec/`. Das Lastenheft
([`LH-FA-27`](../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen),
[`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)) ist unverändert (`git diff` leer;
letzte Änderung `80acba0a`, Entwurf 0.93.0).

**Urteil:** Die Funde F-1, F-2, F-4 bis F-9 und F-12 sind behoben, F-10 und F-11 sind Hinweise ohne Pflicht. **F-3 ist
nicht behoben** (V-1). Die DoD ist erwartungsgemäß nicht erfüllt, keine Zeile ist gehakt, und das ist richtig (V-3).
**Der Fortschritt des Slice ist bestätigt, die Bestätigung der Closure-Reife nicht.**

## Sensoren — Belege

| Sensor | Ergebnis |
|---|---|
| Durchstich-Targets | nicht verlangt: Der Slice ändert keine Datei außer Markdown unter `docs/` und `spec/` |
| `make docs-check-host` | `make` bricht in der Kopie an `environment-check` (d-check fehlt in der Kopie); direkt mit dem Binary aus dem Hauptverzeichnis (`.harness/state/bin/d-check`): 1129 Dateien, **0 Befunde**, Exit 0 |
| doppelte Kennungen `THR`, `SEC`, `E2E` | `uniq -d` über die Kennungs-Spalten: leer |
| ADR-, Slice-, Wellen-Kennung oder Hash in den Zeilen, die der Diff in `spec/` hinzufügt | kein Treffer |
| Commit-Nachrichten `slice-123` | keine `SPEC-`/`ARC-`-Kennung |
| `make gates` | nicht gefahren (Kopie ohne Werkzeuge); ungeprüft |

## Funde des Reviews: je Fund behoben, ohne neue Lücke

| Fund | Stand | Beleg am Stand |
|---|---|---|
| F-1 Stufe `THR-082` | behoben | Register: Stufe `Hoch`; [ADR-0086](../plan/adr/0086-prozesse-einer-installation-mit-verschiedenen-brokern-hingenommen.md) führt Herleitung (Folge wie `THR-079`) und Weg nach [`LH-QA-12`](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) (Akzeptanz höchstens 90 Tage, einmal verlängerbar: stimmt mit dem Lastenheft) |
| F-2 Digest | behoben | siehe unten, widerspruchsfrei |
| F-3 Bedrohung als Vergleichsfall | **nicht behoben** | V-1 |
| F-4 akzeptiertes Negativ ohne Träger | behoben | Cache-Regel jetzt `SPEC-129` (kein Negativ mehr); Schema, DDL, Ablageort trägt `SPEC-298` Nr. 2 und Nr. 5 |
| F-5 Träger ohne Kennung | behoben | `LF-123-1` mit Wortlaut und Trigger in Plan §6 und im Drift-Log der Roadmap; Kennung ohne Dublette |
| F-6 Verweise | behoben | `grep 'SPEC-298 Nr. 3\|Nr. 4'` trifft allein die Transportabsicherung, `SPEC-187` Nr. 12 und das Register; `SPEC-085` und `blf-process-temporal` zeigen auf `SPEC-187` |
| F-7 Stufe `THR-083` | behoben | Stufe `Hoch`, Herleitung im Plan und in der Historie (Offenlegung wie `THR-048`, Hoch) |
| F-8 Einleitungssatz `SPEC-298` | behoben | „Nr. 1 bis 5 nennen je Port das Produkt, Nr. 3 und Nr. 4 auch, was ohne Adapter gilt; Nr. 6 …“; Connectoren über `SPEC-137` |
| F-9 Sicht | behoben | Spalte „(Installation ohne Broker)“ in `spec/architecture.md` |
| F-10, F-11 | Hinweis | unverändert, kein Handlungsbedarf (V-5) |
| F-12 | behoben | „wenn er die Vertragsfälle besteht und Sie selbst sichern, was die Fälle nicht prüfen“ |

### Stufe `THR-082` und `THR-083`, Weg nach `LH-QA-12`

- Vergleich: `THR-079` steht auf `Hoch` mit gleicher Folge (Dienst, der Rechte entzieht, erhält das Ereignis nie);
  `THR-048` auf `Hoch` (Offenlegung über Listen und Fehlercodes). Beide neuen Zeilen tragen `Hoch`; die Herleitung
  steht in der ADR bzw. im Plan und trifft den Vergleich.
- Kein Vorwegnehmen: Die ADR sagt, die Hinnahme sei **keine Risikoakzeptanz**, setze weder Stufe noch Datum noch
  Person; `residualRisk` und Akzeptanz entscheidet der Security Owner. Träger ist die Zeile `wave-008-release` der
  Roadmap (Trigger: das Release-Gate) und das Drift-Log.
- [ADR-0086](../plan/adr/0086-prozesse-einer-installation-mit-verschiedenen-brokern-hingenommen.md) ist `Proposed`,
  der Ausgang im Plan „weiter offen“, **die DoD-Zeile „Jedes Risiko aus §6 trägt einen Ausgang“ ist nicht gehakt**.
  Das Register führt „Nicht verhindert“ als Stand; das ist F-11 (Übung des Repos, Plan §6 hält die Closure).

### `previewDigest` — `SCHEMA_VALIDATION_FAILED` gegen `UNDETERMINED_VALUE_CHANGED`

Gelesen an allen Stellen; **widerspruchsfrei**: fehlender Digest = Formfehler `SCHEMA_VALIDATION_FAILED`, Digest einer
früheren Vorschau = `UNDETERMINED_VALUE_CHANGED`.

- `SPEC-403` Nr. 1: `confirm(…, previewDigest, commandId) // beide Pflicht`; Nr. 4: fehlt er, wie eine fehlende
  `commandId` (`SPEC-443` Nr. 1) `SCHEMA_VALIDATION_FAILED`, vor allen Prüfungen.
- `SPEC-405`: „`POST …/confirm` bestätigt mit `previewDigest` und `commandId` im Rumpf“.
- `E2E-054` (b) „ohne `previewDigest`“ → `SCHEMA_VALIDATION_FAILED`, (c) früherer Digest → `UNDETERMINED_VALUE_CHANGED`.
- `docs/user/autorisierung-einrichten.md`: beide Fälle getrennt benannt.
- Historie: die Zeile zu `SPEC-403` (erste) nennt noch die frühere Aussage „ohne `previewDigest` ist
  `UNDETERMINED_VALUE_CHANGED`“, die spätere Zeile korrigiert sie. Protokoll, nicht rückwirkend geändert (V-5).

### `SPEC-129` „`Cache-Control: no-store` an jeder Antwort“

- Gegen vorhandene Aussagen gelesen: `grep -i 'no-store\|cache-control\|etag\|if-none-match\|304\|zwischenspeicher'`
  in `spec/`: Kein Satz erlaubt eine Zwischenspeicherung einer Antwort der Schnittstelle, kein Fall kennt bedingte
  `GET`-Anfragen. `If-Match` und `ETag` stehen für Schreibvorgänge bzw. Zielsysteme (SCIM), nicht für Lesen mit
  Zwischenspeicher. `SPEC-288` (`limit`) und `SPEC-284` (Antwortzeit) nehmen keinen Zwischenspeicher an; „Cache-Warmup“
  in `SPEC-189` meint den Server. Lastenheft: Zwischenspeicherung nur im Sinne
  verzögerten Entzugs. **Kein Widerspruch.**
- Prüfbarkeit: Pflichtfall vorhanden (`SEC-102` und `E2E-054` (e)), aber nur an Stichproben (V-2).

### Weitere Prüfungen

- `spec/` ohne ADR-, Slice-, Wellen-Kennung oder Hash: bestätigt (Zeilen des Diffs).
- Nummernblock:
  [`ADR-0086`](../plan/adr/0086-prozesse-einer-installation-mit-verschiedenen-brokern-hingenommen.md),
  `THR-082`, `THR-083`, `SEC-102`, `E2E-054` ohne Dublette; im Plan §3 stimmt die Liste.
- `LF-123-1`: Kennung, Wortlaut, Trigger und Folge in Plan §6 und Roadmap (Drift-Log), `slice-134` ist frei (höchster
  vorhandener Slice `slice-133`).
- Lastenheft: unverändert; Plan „Ausdrücklich NICHT“ gegen die Änderungen gelesen: kein Treffer.

## Befunde

| ID | Stufe | Befund | Fundstelle |
|---|---|---|---|
| V-1 | MEDIUM | F-3 ist nicht behoben. Der Vergleichssatz fiel aus der Entscheidung, die Bedrohung dahinter bleibt ohne Ausgang: Ein Prozess mit Prozess-Adapter neben einem Prozess mit Worker (`SPEC-298` Nr. 4, `SPEC-454` Nr. 7: „denselben Adapter oder keinen; das Framework vergleicht das nicht“) kann eine Instanz zweimal oder nie ausführen. Im Register steht keine Bedrohung, in Plan §6 und Roadmap kein Ausgang; `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang: eine im Slice aufgefallene Bedrohung bekommt sofort wenigstens *offen* (Slice in `open/`) mit Kennung und Trigger. Eine Zeile der Roadmap mit Kennung und Trigger ist in diesem Repo der Träger der Übung, aber auch sie fehlt. Dazu bleibt die Pro-Spalte der Option A in der ADR („gleiche Lage wie beim Prozess-Adapter“) ein Vergleich mit einem Fall ohne Ausgang. | `spec/specification.md` · `SPEC-298` Nr. 4; `docs/plan/adr/0086-…` · Tabelle der Alternativen, Option A; Plan §6 |
| V-2 | LOW | „Jede Antwort … trägt `no-store`“ (`SPEC-129`) prüfen die Fälle an der Vorschau und an `GET /v1/objects/{id}`; Fehlerantworten nur über „ohne Unterschied in … Köpfen“ (`SEC-102`) und „die Fehler die Status nach `SPEC-129`“ (`E2E-054` (e)), also nicht, dass die Fehlerantwort `no-store` trägt. Die Zusage ist weiter als die Fälle. | `spec/specification.md` · `SEC-102`, `E2E-054` (e) |
| V-3 | INFO | DoD (alle Zeilen offen, so ist es richtig): Zeile 1 (Report mit Befund oder Negativbefund je `SPEC-298` und `SPEC-405`) trägt der Review nur zum Teil — er ist ein Plan-Review („DoD nicht geprüft“), zur Tabellenzeile `SPEC-405` steht kein eigener Negativbefund, ein Spec-Review der beiden Abschnitte nach `MR-005` ist nicht Teil dieses Stands. Zeile 3 (Nachtrag in `wave-009-spec-review-results.md`) fehlt noch: Die Notiz sagt weiter „trägt `slice-123`“. Zeilen 2, 7 hängen an [`ADR-0086`](../plan/adr/0086-prozesse-einer-installation-mit-verschiedenen-brokern-hingenommen.md) (`Proposed`). | `docs/plan/planning/in-progress/slice-123-…` · §2 |
| V-4 | INFO | Plan §6 führt `ARCH-NEG-01` als „akzeptiertes Negativ“ mit Grund, aber ohne Trigger und ohne dauerhaften Träger; nach dem Maßstab von F-4 trägt der Plan allein. Keine Bedrohung, daher kein Befund der Stufe. | Plan §6 · „`ARCH-NEG-01` führt je ein Beispiel“ |

Hinweise zu F-10, F-11 und zur Historie:

- V-5 INFO: F-10 (`no-store` ist Technik ohne Lastenheft-Satz), F-11 (Spezifikation führt „Nicht verhindert“ vor der
  Annahme der ADR) und die Historie-Zeile zu `SPEC-403` mit der früheren Digest-Aussage sind Hinweise ohne Pflicht;
  fällt die Wahl von B oder C, ändern sich `SPEC-298` Nr. 3 und `THR-082`.

## Offene Beobachtung außerhalb des Slice

Im Hauptverzeichnis stand beim Start dieses Laufs ein unaufgelöster Merge (`roadmap.md` unmerged, Dateien von
`slice-105` gestaged); er gehört nicht zu `slice-123` und ist hier nicht berührt.

## Ungeprüft

`make gates` und `make docs-check-host` über `make` (Werkzeuge in der Kopie fehlen; d-check direkt gefahren);
Durchrechnen der Aufbauten `SEC-102` und `E2E-054` gegen eine Umsetzung (es gibt keinen Code); Mutationsprobe;
Kafka- und NATS-Abschnitte über Nr. 5 bzw. Nr. 6 hinaus.
