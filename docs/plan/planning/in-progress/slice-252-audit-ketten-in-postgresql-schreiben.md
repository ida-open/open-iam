# Slice slice-252: Audit-Ketten in PostgreSQL schreiben

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md).

**Berührte Spec-Stellen:** `SPEC-123` · `SPEC-222` · `SPEC-352` · `SPEC-354` · `SPEC-441` · `SPEC-480`.

**Verantwortlich:** Codex (Zweig slice-252).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** `ChainedAuditWriter` und der PostgreSQL-Adapter schreiben Mandanten- und Installationsereignisse
atomar mit der Wirkung. Der Adapter speichert die kanonischen Ereignisinhalte verlustfrei und liest die für die
Kettenprüfung benötigten Felder aus PostgreSQL.

Der Leseweg mit Cursor, Prüfpunkten und Archivpräfix gehört zu
[slice-253](../open/slice-253-auditkette-und-ausstellerschluessel-lesen.md).
Die Zähleraggregation und der Worker haben ihre Träger in Wave 004 und Wave 005. Initialisierung und OIDC-Erzeuger
der Richtlinienereignisse bleiben bei ihren eigenen Slices. Diese Lieferung trägt `policyChange` für vorbereitete
Ereignisse an beiden Ketten; andere bislang unkodierte optionale Gruppen bleiben bei ihren Erzeugern.

## 2. Definition of Done

- [ ] Mandanten und die Installation schreiben in getrennte Ketten. Die Installationswurzel folgt SPEC-352.
      Ein Abbruch lässt im PostgreSQL-Nachweis weder Ereignis noch neuen Kettenkopf zurück. Eine abweichende
      Installation-ID scheitert unter der gespeicherten Wurzel vor `seal`; ein Gegenfall prüft die einzige Kopfzeile.
      Zwei gleichzeitige Appends sperren den vorhandenen Installationskopf; der zweite wartet im Kopf-SELECT.
- [ ] Der PostgreSQL-Test liest `governance`, `drift`, `occurred_at` und die verwendeten optionalen Feldgruppen
      verlustfrei aus dem produktiven Append-Pfad. Zwei Schreibvorgänge je Kette belegen die Kettenverkettung.
      Ein feststehender RFC-8785-Altvektor belegt das Fortsetzen ohne Neusiegelung. Die eigene Legacy-Datenbank
      zeigt die fehlenden Spalten vor dem Upgrade und ihren Zustand danach.
- [ ] `make gates` und die für den Code-Slice vorgesehenen Durchstiche sind grün.
- [ ] Review und Verifikation sind belegt. Die Closure hält Lerneintrag, Risiken und Beobachtungen fest.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-security` und `blf-model` | update | Kettenwurzel, Append-Pfad und kanonische Audit-Kodierung |
| `blf-persistence-postgresql`, Grundschema und Datenbankfälle | update | Kettenkopf, Ereignis, Rollback und Rohwerte |
| Produktionsnahe Gegenproben | neu | Falsche Installation-ID und Geltungsräume, entfallene Kopf-Fortschreibung und Kopfsperre |
| Gemeinsame Komposition und `durchstich.sql` | update | Installation-ID binden und bestehende Audit-Kette additiv anschließen |
| `harness/README.md` | update | Sensor-Bindung für den Audit-Schreibpfad auf dem abgeleiteten Schema und im Durchstich |

Die Komposition bindet dieselbe Installation-ID an Schreiber und Speicher. Der Installationskopf ist eindeutig.
Seine initiale Bindung, das neue Glied und der Kettenkopf gehören zur Transaktion. Der Geltungsraum wird vor JDBC
geprüft. `reasonCode`, die Regelpaketfelder, `governance` und `drift` bleiben kanonisch. `policyChange` kommt als
Feldgruppe für den nachfolgenden Lesepfad hinzu. Die vorhandenen Ereignisse behalten gespeicherte Werte und Hashes.
Der Speicherkopf der Installation hat einen einzigen zulässigen Primärschlüssel und trägt Installation-ID und Wurzel.
Ein Ereignisfeld hat genau einen Speicherort: Spalten der Mandantentabelle sind maßgeblich; die Installations-Payload
ergänzt ihre Spalten. JSON- und Zeitpunktparameter bedienen Textspalten des Referenzschemas und typisierte Spalten
des Grundschemas. Der Durchstich prüft beide Schemata. Wirkungen bei der Installation-Konfigurationsinitialisierung
bleiben beim Initialisierungs-Slice.

Die Lesart zu SPEC-123 a) (1), (3) und (4) begrenzt neue Audit-Entwürfe auf interoperable, exakte I-JSON-Zahlen
zwischen `-9007199254740991` und `9007199254740991` sowie gültige Unicode-Texte für Schlüssel und Werte.
Der Schreiber prüft das ganze Paket vor dem ersten Append. Ein ungültiger Entwurf bricht die Transaktion ab.
Die validierten Zahlen behalten ihren fachlichen Wert und die identischen kanonischen Bytes. Der Lesepfad nutzt für
gespeicherte Altwerte weiterhin die vorhandene exakte Kodierung. Für diesen Unterschied an der Eingangsgrenze braucht
die Kette kein Formatfeld, da die kanonischen Bytes und gespeicherten Hashes aller Altstände erhalten bleiben.

Eingebettete Audit-Gruppen liegen als kanonischer JSON-Text in PostgreSQL-`TEXT` (SPEC-470). Damit bleibt
auch das in JSON maskierte gültige U+0000 erhalten. Der Lesepfad nutzt die Textdarstellung gespeicherter
JSONB-Altwerte weiterhin. Direkt gespeicherte Kennungen verwenden ihre fachliche Form. Freie Werte von
`actor.principalId` aus SPEC-480 und einzelne aufrufabhängige Referenzkennungen haben noch keine allgemeine
Abbildung für U+0000 in PostgreSQL-Textspalten.

## 4. Trigger

**Start** (`next` → `in-progress`): Die PostgreSQL-Grundschemaressource und ihre Anwendung auf einer leeren
PostgreSQL-Datenbank sind auf `main` nachgewiesen. Der Audit-Pfad verwendet die Tabellen der Grundschemaressource.

- `in-progress` → `next`: Der produktive Vertrag braucht einen eigenständig lieferbaren zusätzlichen Schnitt.
- `in-progress` → `open`: Ein erforderlicher Vertrag des Ketten- oder Archivspeichers ist ungeklärt.

## 5. Closure-Trigger

Der produktive PostgreSQL-Fall, seine Gegenprobe und die unabhängige Verifikation liegen vor.
Die Closure-Notiz führt den Lerneintrag.

## 6. Risiken und offene Punkte

- Ein erfolgreicher Append ohne einen gesperrten und fortgeschriebenen Kettenkopf bleibt bei reinen Lese-Tests
  unentdeckt. Der Nachweis beobachtet den wartenden Kopf-SELECT in PostgreSQL und prüft seine Reihenfolge über die
  Hash-Verkettung. Gegenproben entziehen die Kopfsperre und die Kopf-Fortschreibung. **Ausgang:** bei Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall` tragen die Gegenprobe und den Abgleich der Vertragsfälle.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
