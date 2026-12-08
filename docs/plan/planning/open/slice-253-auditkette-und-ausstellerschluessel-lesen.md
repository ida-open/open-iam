# Slice slice-253: Auditkette und Ausstellerschlüssel lesen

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

**Berührte Spec-Stellen:** `SPEC-222` · `SPEC-441` · `SPEC-480`.

**Verantwortlich:** —

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der PostgreSQL-Adapter liest Audit-Ketten einschließlich Prüfpunkten und Archivpräfix. Der Leseweg für
`IssuerKeyRecordPort` findet den zuständigen Stand der RSA-Mindestbitzahl im richtigen Mandanten.

Schreiben und kanonische Audit-Kodierung trägt
[slice-252](../in-progress/slice-252-audit-ketten-in-postgresql-schreiben.md).
Den periodischen Verifier und die Aufbewahrungs-Orchestrierung trägt Wave 004.

Die PostgreSQL-Datenform der auditierbaren Kennungen gehört zum gemeinsamen Schreib- und Lesepfad.
Der Durchstich belegt, dass ein gültiger I-JSON-Text mit U+0000 in `actor.principalId` und `objectRef.id`
exakt zurücklesbar bleibt und der Hash die ursprünglichen Werte belegt.

## 2. Definition of Done

- [ ] `AuditChainStore` liest die Kette mit Fortsetzung über das Archivpräfix und behandelt einen unbekannten
      Cursor neutral. `PERS-CT-16` läuft gegen PostgreSQL.
- [ ] `IssuerKeyRecordPort` liest den passenden Eintrag für Mandant, Aussteller und Mindestbitzahl aus Online-Speicher
      und Archiv. Die Fälle unterscheiden Abwesenheit und `PERSISTENCE_UNAVAILABLE`.
- [ ] Schreib- und Lesepfad halten die exakten Fachwerte der auditierbaren Kennungen bei U+0000.
- [ ] `make gates` und die für den Code-Slice vorgesehenen Durchstiche sind grün.
- [ ] Review und Verifikation sind belegt. Die Closure hält Lerneintrag, Risiken und Beobachtungen fest.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-persistence-postgresql` | update | Produktiver Kettenleser, Prüfpunkte, Archivpräfix und Cursorfälle |
| `blf-security` | update | Leseweg des Ausstellerschlüsselstands und fachliche Fehlergrenzen |

## 4. Trigger

**Start** (`next` → `in-progress`):
[slice-252](../in-progress/slice-252-audit-ketten-in-postgresql-schreiben.md) ist abgeschlossen.
Die Archiveinbindung für den Audit-Leseweg hat einen ausführbaren Vertrag.

- `in-progress` → `next`: Der produktive Vertrag braucht einen eigenständig lieferbaren zusätzlichen Schnitt.
- `in-progress` → `open`: Ein erforderlicher Vertrag des Ketten- oder Archivspeichers ist ungeklärt.

## 5. Closure-Trigger

Der produktive PostgreSQL-Fall, seine Gegenprobe und die unabhängige Verifikation liegen vor.
Die Closure-Notiz führt den Lerneintrag.

## 6. Risiken und offene Punkte

- Ein gültig aussehender, aber fremder Cursor oder eine fehlende Lesesicht wird als leerer Erfolg behandelt.
  Die Fälle prüfen die Trennung von Abwesenheit, Abweisung und Speicherausfall. **Ausgang:** bei Closure.

## 7. Closure-Notiz

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall` tragen die Gegenprobe und den Abgleich der Vertragsfälle.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
