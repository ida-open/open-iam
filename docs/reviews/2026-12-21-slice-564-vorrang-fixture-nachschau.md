# Review-Report: slice-564, Vorrang-Fixture — Nachschau 2026-12-21

**Review-Art:** Gezielte Code-Nachschau der regulären Durchstich-Fixture.

**Gegenstand:** `e401bfce2` gegenüber `b9aaefe37`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-21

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

- SPEC-004 j), SPEC-428, slice-564 §3 und AGENTS.md §§3–6.
- JUnit-Bericht `RecalculationPriorityPostgresTest` des regulären Durchstichlaufs auf dem Ausgangsstand:
  2 Fälle, 1 Fehlschlag während der Startprüfung `IdentityArchiveStartup.check` in `fixture.replica`.
- Fester Diff und tatsächliche Produktionsreihenfolge `RecalculationRunner.processJob`. Zwei reguläre
  Transaktionen bilden die Vorbereitung und den anschließenden Abschluss des übernommenen Auftrags.

## Findings

Keine neuen Befunde.

## Negativbefunde

- `RecalculationPriorityFixture.kt` · `AtomicBoolean(false)` und `fun arm()`. Die reine Testbeobachtung
  wird nach vollständiger Replikainitialisierung aktiviert. Jeder Commit ruft weiterhin zuerst den
  tatsächlichen Verbindungscommit auf; der einmalige beobachtete Commit löst dieselben Latches aus.
- `RecalculationPriorityPostgresTest.kt` · `pause.arm()`. Die Aktivierung liegt unmittelbar vor der
  Übergabe des älteren Auftrags an den Executor. Die erste Transaktion dieses Produktpfads ist die
  Vorbereitung; erst nach ihrem Commit beginnt die Abschlusstransaktion. Die Startprüfung läuft vollständig.
- Die fachlichen Assertions zu Sequenzmarker, Objektzustand, Outbox, offenen Jobs sowie beiden
  erfolgreichen Abschlüssen sind bytegleich erhalten. Beide begrenzten Wartebedingungen und die Freigabe
  im `finally` sind erhalten. Der Diff enthält ausschließlich die beiden Durchstichquellen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

## Verdikt

Die Fixture-Korrektur ist fachlich bestätigt. Sie richtet den Beobachtungszeitpunkt auf die im E2E-Fall
benannte Jobphase aus und erhält die tatsächliche produktive Startprüfung und das Vorrangorakel.
Die vollständige reguläre erneute E2E-Abnahme ist auszuführen. Diese Nachschau hat keinen eigenen Lauf
ausgeführt und keine Produktdateien geändert.
