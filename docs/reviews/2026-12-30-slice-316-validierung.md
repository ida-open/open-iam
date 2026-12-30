# Review-Report: slice-316 — Validierung — 2026-12-30

**Review-Art:** Validierung des Betreiberbedarfs nach Modul 8, als externer Beleg für die Planung.

**Gegenstand:** slice-316-explizite-archivabschaltung-anbinden, Git-Baum
`2becd5c81ad51b76f7e89e038d3a176194c20d32` der Referenzanwendung nach den Korrekturen F-1 bis F-6.

**Rolle:** Validator gemäß `.claude/agents/validator.md` · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), insbesondere die Abnahmekriterien für
  die abgeschaltete Ablage und für die eigene Datenbank,
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) und
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a). Maßstab ist der vertraglich
  beschriebene Bedarf des Betreibers.
- SPEC-411 Nr. 10, SPEC-085 E2E-029, ARC-097, ARC-100, ARC-102 und
  [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md).
- `AGENTS.md`, `harness/README.md`, `.claude/commands/implement-slice.md` Schritt 23 und
  `v7.0.0` · `regelwerk/modul-08-agentenrollen.md` §Rollen-Regeln.
- Übergabe, Review, Nachschau und Verifikation vom 30. Dezember. Betriebsanleitung
  `docs/user/betrieb-restore.md` und `docs/user/komposition.md` im eigenen Archivabzug.
- Zusatzlauf `make e2e-embedded`, Kennung `openiam-durchstich-4066040-20800`, Exit 0.
  Der Laufnachweis und der JUnit-Bericht von `ArchivabschaltungPostgresTest` zeigen sechs bestandene
  Fälle ohne Auslassungen. Laut Verifikation stimmen die Produkt- und Testquellen mit dem Prüfbaum überein.
  Geprüft wurden auch die Ergebnisse von `ArchivbetriebTest` aus der Gegenprobe `f1green`.
  Der übergebene Lauf mit `make gates` endete auf dem Prüfbaum mit Exit 0.

## Findings

Keine Abweichung vom Betreiberbedarf im gelieferten Umfang.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Installation ohne zweite Datenbank | Der Betreiber kann mit einem Entscheidungsverweis und seiner Installationskennung ausdrücklich auf die Ablage verzichten. Eine vergessene Bindung, eine fehlende Begründung und eine fehlende Kennung führen zu unterscheidbaren Startfehlern. Ein Ausfall im Betrieb lässt das aktive Profil und die Altersmeldung bestehen. |
| Nachvollziehbarkeit der Entscheidung | Zwei Starts ergeben zwei Audit-Ereignisse mit dem Verweis. Die Warnung und der Bericht machen die Abschaltung am jeweiligen Start sichtbar. Auch bei einer angegebenen Wiederherstellung werden die Ketten von Mandant und Installation geprüft. |
| Verlust bei Restore | Im Versuch mit zwei Mandanten zählt die Anwendung vier ausstehende Einträge. Nach Rückkehr zur Sicherung ist der Zähler null und das gelöschte Objekt wieder vorhanden. Die Anleitung verlangt die Prüfung und erneute Durchsetzung betroffener Löschungen und Sperren durch den Betreiber. |
| Wiederanschluss | Nach erneutem Löschen und Setzen eines Vermerks erreichen beide Einträge die getrennte Ablage je einmal. Der nächste Restore der Datenhaltung mit aktiver Ablage entfernt das Objekt und setzt die Sperre. Eine zwischenzeitlich beendete Sperre bleibt im gesonderten Fall beendet. |
| Störung beim Wiederanschluss | Die Anleitung erklärt, warum nach dem Lesefehler der nächste erfolgreiche Start `reenabled = false` melden kann. Der Rückstand bleibt erhalten. Die ursprüngliche Kennung bleibt laut `ArchivbetriebTest` nach dem Fehler und nach erfolgreichem Anschluss verbindlich. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. Die Referenzanwendung deckt die begründete Ausnahme, deren Nachweis und
die Rückkehr zum geschützten Betrieb für Objektlöschungen und dauerhafte Vermerke ab. Die Prüfung
stützt sich auf die dokumentierten Betreiberabläufe und die vorliegenden Versuche. Eine Abnahme durch
einen Betreiber oder eine Messung von Wiederherstellungszeiten liegt diesem Urteil nicht zugrunde.

**Übergabe:** An die Planung. Die Mandantenlöschung ohne `purge` aus E2E-029 bleibt bei slice-458,
der vollständige Lebenszyklusbericht und die Zugriffsgrenze während der Initialisierung bei slice-522.
Die Abschlussläufe `make e2e-embedded` und `make keycloak-e2e-embedded` auf dem Lieferstand sowie
Stempelabgleich und Abschlussdokumentation bleiben getrennt nachzuweisen. Diese Validierung hat
keinen neuen Build oder Testlauf ausgelöst.
