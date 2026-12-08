# Slice slice-265: Alle Audit-Feldgruppen in PostgreSQL fortschreiben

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

**Berührte Spec-Stellen:** SPEC-123 · SPEC-222 · SPEC-249 · SPEC-352 · SPEC-441 Nr. 7 · SPEC-470.

**Verantwortlich:** Codex (Zweig slice-265).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** PostgreSQL schreibt und liest alle kanonischen Gruppen vorbereiteter Audit-Entwürfe in der Mandanten-
und Installationskette. Der Lieferpunkt trägt den Speicherteil von
[CO-004 Teil 4b](../../carveouts/CO-004-persistenz-ohne-commandledger-und-verletzungen.md#auflösungs-trigger).

Die produzierenden Fachpfade bleiben in den Wellen 004 und 005. Wave 004 trägt die periodische Prüfung, die
Aufbewahrung und die Lesart der Governance-Zustandsschlüssel bei Pflichtlisten. Der PostgreSQL-Nachweis nutzt
fachlich zulässige vorbereitete Entwürfe. Er hält die ursprünglichen Bytes und Hashes der vorhandenen Ketten.

## 2. Definition of Done

- [x] Ein typisierter Codec führt jede Feldgruppe zu den kanonischen Bytes und zurück. Pflichtlisten wie
      `evaluations[].matchedRuleIds` bleiben als leere Liste erhalten, wenn der Feldvertrag die Liste verlangt.
- [x] Beide Ketten lesen die vollständig gespeicherten Gruppen online und aus dem Archiv. Schemaänderungen sind
      additiv. Die bestehenden `payload`-Textspalten tragen die Ergänzungen. Der Decoder erkennt fremde
      Schlüssel und behält die getrennt gelesenen Kernfelder und Hashes.
- [x] PostgreSQL-Roundtrips mit unabhängigen Sollbytes und SHA-256-Werten belegen jede zusätzliche Gruppe,
      ein Archivglied, die Weiterführung eines Altglieds und ein eingebettetes U+0000.
- [x] `make gates` und die vorgesehenen Datenbank-Durchstiche sind grün.
- [x] Review, Verifikation, Risikoausgänge, Beobachtung und Closure-Lerneintrag sind belegt.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-model` | update | Typisierte kanonische und verlustfreie Projektion, Rückleseform und unabhängige Hashvektoren |
| `blf-persistence-postgresql` | update | Bestehende Text-Payloads beider Ketten, gemeinsamer Zeilendecoder |
| `blf-model-tests`, `blf-security` | update | Pflichtlisten, Suchwertform und Vorprüfung der ergänzten Entwürfe |
| `referenzanwendung` | update | PostgreSQL-Orakel beider Ketten, Archiv und Rückleseprobe unter Mutation |
| `harness/README.md` | update | Bindung der erweiterten Modell- und Datenbankfälle |

Die Feldliste folgt der Sperrliste des heutigen Audit-Codecs. Sie umfasst `decisionId`, `evaluations`,
`lifecycle`, `tenantChange`, `allowlistChange`, `ruleApproval`, `archiveChange`, `messagingChange`,
`chainMaintenance`, `rejectionSummary`, `confirmation`, `organisation`, `zoneChange`, `principalLink`,
`principalOpening`, `reidentification`, `pseudonymizationRun`, `rightsChange`, `referenceRemoval`,
`source`, `sourceRun`, `inventory`, `targetSetting`, `targetChange`, `bindingChange` und `accountRelease`.

Der Mandant schreibt die Ergänzungsgruppen in `blf_audit.payload`. Die vorhandenen Spalten behalten ihren Inhalt.
Die Installations-Payload ergänzt ihre bisherigen Stammgruppen um denselben Feldsatz. Der Zeilendecoder setzt
Kern und typisierte Ergänzungen vor der ersten Validierung des Entwurfs zusammen. Das Archivpräfix verwendet
unverändert dieselbe Zeile und denselben Decoder. Für Altdaten ergeben `{}` im Mandanten und fehlende
Gruppenschlüssel in der Installation dieselbe kanonische Folge wie vor der Erweiterung.

Die Speicherform erhält die volle Präzision der Gruppenzeitpunkte und leere Listen, wo der Entwurf sie führt.
Die Hashform schneidet Zeitpunkte auf Millisekunden ab und lässt leere optionale Listen weg. Pflichtlisten
wie `matchedRuleIds` und `releasedFields` bei ausgeführtem Vorlegen oder Freigeben einer Abbildung bleiben
als `[]` erhalten. `inventory.accountRef` ist ein 32-Byte-Suchwert in Base64url ohne Füllzeichen.

Bei `chainMaintenance` halten getrennte Entwürfe die Form von `AUDIT_RETENTION`,
`AUDIT_CHAIN_REMOVED` und `AUDIT_RESTORE`. Die festen Vektoren prüfen Reihenfolge, verschachtelte
Pflichtliste, optional fehlende Schlüssel und die in der Spezifikation bestimmten Zahlen-, UUID- und
Zeitformen. Eine Gegenprobe ändert genau einen Feldtyp in der kanonischen Projektion. Ein unabhängiger alter
Vektor hält den ursprünglichen `eventHash` und den `previousHash`-Bezug des nächsten Glieds.

Die Feldabbildung setzt pro Gruppe Pflichtfelder und optionale Felder ausdrücklich. Ein gemeinsamer Leser
prüft Schlüssel, An- und Abwesenheit und den JSON-Typ vor der typisierten Rekonstruktion. Die Audit-Zeile
übergibt Kopf, Stammdaten und Ergänzungen an denselben Entwurfskonstruktor. Die Kanonisierung führt die
Ergänzungen als Teil des bisherigen Hashinhalts. Vendor- und Referenzschema liefern die bestehenden Payloads
als `TEXT`. Eine Migration physisch älterer JSONB-Spalten bleibt beim Migrationspfad der Wave 007.

Die Prüfmatrix verbindet jede Gruppe mit einem festen, unabhängig gebildeten JSON- und Hashorakel. Die
Speicherprobe belegt Nullabgrenzung, Pflichtlisten, exakte Zeitwerte und U+0000. Die Datenbankfälle prüfen rohe
Payload, getrennte Ketten, gesperrte Kernschlüssel und die beobachtete Archivgrenze einschließlich Cursor.
Gegenläufe lassen ein Pflichtfeld oder eine gespeicherte Ergänzung weg und erklären den ausgelösten Befund.
Erzeugung fachlicher Ereignisse, fachliche Rechteprüfung und periodischer Verifier bleiben bei ihren Trägern.

## 4. Trigger

**Start** (`next` → `in-progress`):
[slice-252](../done/slice-252-audit-ketten-in-postgresql-schreiben.md) ist abgeschlossen.
[slice-253](../done/slice-253-auditkette-und-ausstellerschluessel-lesen.md) liegt ebenfalls in `done/`.

- `in-progress` → `next`: Eine Gruppe erfordert eine eigenständig lieferbare Schema- oder Portänderung.
- `in-progress` → `open`: Ein fachlich gültiger Entwurf hat eine ungeklärte kanonische Form.

## 5. Closure-Trigger

Beide PostgreSQL-Ketten und der Archivpfad bestehen gegen unabhängige Byte- und Hashorakel. Die Gegenprobe,
die unabhängigen Berichte und der Lerneintrag liegen vor. CO-004 führt den Speicherbeleg und den
verbleibenden Prüfpfad der Wave 004.

## 6. Risiken und offene Punkte

- Ein gemeinsamer fehlerhafter Encoder lässt Writer und Sollwert gleich aussehen. Feste unabhängige
  Bytevektoren und der Übergang vom Alt- zum Neuglied machen die Abweichung sichtbar. **Ausgang:** eingetreten im
  Solltext der Pflichtliste. Ein korrigierter fester Vektor und die gezielten Gegenproben unterscheiden Produkt und
  Orakel.

## 7. Closure-Notiz

- **Was hat funktioniert.** Mandanten- und Installationskette lesen die 26 Ergänzungsgruppen aus ihren bestehenden
  Payloads. Altglied, Archiv, Pflichtlisten und eingebettetes U+0000 sind durch feste Byte- und Hashorakel belegt.
- **Was ging anders als geplant.** Die unabhängige Verifikation erkannte ein Zusatzzeichen im Soll-JSON.
  Das korrigierte Orakel ist auf beiden JDKs grün. Jede der vier Modellmutationen trifft dort genau einen Fall.
- **Steering-Loop-Eintrag.** Ein Gegenlauf prüft den grünen Ausgang und vergleicht die vollständige Menge der
  beobachteten Fehler mit den erwarteten Fällen.
- **Beobachtungs-Register.** `BEO-ALL/tragende-stelle-ohne-fall` ist gesichtet. Fünf isolierte
  PostgreSQL-Gegenproben
  treffen erwartete Fehler beim Lesen, an der Kettenbindung oder an der Archivgrenze.
- **Folge-Slices.** Slice 249 nutzt die gespeicherte Feldgruppe `bindingChange`. Wave 004 trägt die Einbindung
  von `AuditVerifier` und die Lesart leerer Strukturen in CO-004 Teil 4b.
- **Belege auf `main` (`1acc8e21`).** `make gates` und die drei Durchstiche sind grün.
  Die XML-Berichte zählen 148 PostgreSQL-Fälle, 13 Keycloak-Fälle und einen Gesamtpfad.
  [Unabhängige Nachschau](../../../reviews/2026-12-08-slice-265-r2.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-265-verifikation.md).

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` trägt die Gegenprobe.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
