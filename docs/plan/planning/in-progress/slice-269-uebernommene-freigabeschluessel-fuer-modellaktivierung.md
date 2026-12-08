# Slice slice-269: Übernommene Freigabeschlüssel für die Modellaktivierung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:**
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md).

**Berührte Spec-Stellen:** SPEC-041 · SPEC-123 · SPEC-185 · SPEC-249 · SPEC-336 · SPEC-441 · SPEC-445 ·
SPEC-446 · SPEC-463.

**Verantwortlich:** Codex (Zweig slice-269).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Modellaktivierung liest die zuvor wirksam übernommene
Freigeberliste des Mandanten, während ein aktivierter Stand über die
Schlüsselhistorie verifiziert lesbar bleibt.

Der Mandanten-`AllowlistPort` liefert die Freigabegrundlage für Slice 267.
Die Installations-Allowlist folgt beim Modell der Installation.

## 2. Definition of Done

- [x] `AllowlistPort.apply` übernimmt und versioniert die vollständige gültige
      Mandantenliste, prüft die beiden Schlüsselformen und behält bei No-op
      oder Abweisung Version und Schlüssel. Übernahme, Versionsvergleich
      und `ALLOWLIST_CHANGE` bilden eine PostgreSQL-Transaktion.
- [x] Der produktive Katalog liest für Aktivierung und Laden denselben
      übernommenen Bestand bzw. seine Historie. Tests belegen entfernte,
      abgelaufene und widerrufene Schlüssel, Scope-Trennung und weiterhin
      lesbare zuvor aktivierte Pakete gemäß SPEC-185/336.
- [x] Nach einem Speicherfehler sperrt die Instanz weitere Aktivierungen im betroffenen
      Mandanten bis zur erfolgreichen Übergabe. Bei ungültiger Liste bleibt die
      Aktivierung gegen den übernommenen Stand möglich. Eine zweite Instanz verwendet
      den gemeinsam übernommenen Stand. Beide können bereits aktive Pakete weiter laden.
- [x] `make gates` und der produktive PostgreSQL-Fall sind grün.
- [x] Unabhängiger Review und Verifikation sind belegt.
- [x] Betroffene Bindung und Anwenderdokumentation sind aktualisiert.
- [x] Closure-Notiz, Steering-Loop-Lerneintrag, Register und Risikoausgänge liegen vor.
- [x] Die Wellen-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-catalog` und Grundschema | update | Wirksame Allowlist und historische freigegebene Schlüssel |
| `PackageApprovals`, PostgreSQL-Durchstich | update | Transaktionaler Katalogleser und Scope-Gegenproben |
| Messkomposition | update | Betreiberübergabe nach Initialisierung, Replikate lesen Bestand |

`AllowlistPort` erhält die Liste nach der Initialisierung ohne Sicherheitskontext.
Der Anwendung obliegt, wer eine Liste übergeben darf. Der mandantengebundene
`RecordStore` hält die versionierten Bestände in `blf_allowlist`. Empfangene
Unterschriften referenzieren den Schlüsselstand zum Empfang. Aktivierung prüft
den aktuellen Stand, Laden den zum Empfang gebundenen Schlüssel. Gegenproben decken die erste
leere Liste, ungültige Listen, gesperrte und gelöschte Mandanten, konkurrierende
Übernahme und Rollback nach Auditfehler ab. `PackageApprovals` verwendet
kanonische Ed25519- und P-256-Schlüsselformen und prüft die öffentlichen Kurvenpunkte. `ALLOWLIST_CHANGE` erfasst im
Audit die hinzugefügten, entfernten und geänderten Schlüsselkennungen.

Die historische Schlüsselquelle des bisherigen Kataloganschlusses verifiziert unversionierte Belege. Die Prüfung
bindet den Schlüssel an den gespeicherten Principal und die Signatur. Bei einem gemischten Beleg wird jede Signatur
auf dem zu ihr gehörenden Weg gelesen. Der aktuelle Stand kommt aus der Übernahme über `AllowlistPort`.
Die Messsteuerung nutzt den Port nach Mandantenanlage. Replikate lesen die gesamte Historie aus PostgreSQL.

Die Kettenorakel der Messung und der bestehenden Durchstiche beziehen den gespeicherten Audit-Payload beim
Nachrechnen
jedes Glieds ein. Neu beobachtet werden die vollständige Standdifferenz, die Abweisung ungültiger Listen, der
wirksame
Schlüsselstand an zwei Instanzen sowie die Folge eines fehlgeschlagenen Audit-Schreibens.

## 4. Trigger

**Start** (`next` → `in-progress`): PostgreSQL-RecordStore, Audit und
Regelpaketkatalog liegen auf `main`. Das Mandantenprofil und die Anbindung an
den vorhandenen Katalog sind geprüft.

- `in-progress` → `next`, wenn das Vorhaben zugleich das Installationsmodell verlangt.
- `in-progress` → `open`, wenn Katalog und Speicher keine gemeinsame Transaktion tragen.

## 5. Closure-Trigger

Zwei Instanzen belegen aktive und historische Schlüssellesepfade,
fehlgeschlagene Übernahme und anschließende Wiederfreigabe. Slice 267
verwendet den integrierten Übernahmepfad.

## 6. Risiken und offene Punkte

- Historische Schlüssel bleiben versehentlich für eine neue Aktivierung
  zulässig. Die getrennten Leseorakel halten die Grenze. **Ausgang:** entfallen. PostgreSQL belegt Rotation,
  gescheiterte
  Aktivierung gegen den aktuellen Stand und weiterhin verifiziertes Laden aus der Historie.

## 7. Closure-Notiz

- **Was hat funktioniert:** Die Übernahme belegt Version und Schlüsseldifferenz mit Audit in derselben
  PostgreSQL-Transaktion. Der Katalog liest aktuelle Freigaben und historische Signaturschlüssel
  über getrennte Pfade. Zwei Instanzen, Rotation, Scope, Audit-Rollback und No-op sind belegt.
  [Verifikation](../../../reviews/2026-12-08-slice-269-verifikation.md).
- **Was ging anders als geplant:** Der Review ergänzte den nicht direkt aus SQL stammenden Fehler
  des Audit-Schreibers sowie kanonisch verpackte ungültige Kurvenpunkte. Gezielte Gegenproben
  machen beide Fehler und den Verlust der historischen Zuordnung sichtbar.
- **Steering-Loop-Eintrag:** Die Fehlerprobe für transaktionale Übernahmen beobachtet die
  lokale Folgesperre auch bei einem echten Audit-Wächterfehler nach dem Datenschreibschritt.
- **Beobachtungs-Register:** `BEO-ALL/tragende-stelle-ohne-fall`, mit dem Audit-Wächterfehler.
- **Folge-Slices:** Slice 267 verwendet den übernommenen Mandantenstand. Slice 268 bindet
  das aktive Modell an den Worker. Die Installations-Allowlist folgt dem Installationsmodell.
- **Risiko aus §6:** Die getrennte historische und aktuelle Schlüsselprüfung ist belegt.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Default-Sub-Area `*`.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall`
trägt Schlüssellebenszyklus- und Rollback-Gegenproben. Registerstand vor Start prüfen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF nach `harness/conventions.md`.
