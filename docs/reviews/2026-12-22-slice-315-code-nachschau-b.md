# Review-Report: slice-315 — Nachschau Teil B — 2026-12-22

**Review-Art:** Code — gezielte Nachschau gegen Plan, Entscheidungen, Spezifikation und Hard Rules.

**Gegenstand:** Zweig `slice-315`, Stand `b499022f0` (Zweig-Stand, nicht auf `main`), gegen `611c16baf`. Korrekturen
`7160b3bc1`, `0e9876dbf`, `202c59090`; Vermerke `edc45162c`, `d1e27f64c`, `0e9876dbf`; gelieferte Kennung `6483b4b44`,
`29aefde63`, `2e4a1a2c7`, `7a66bbf0d`, `df75e8182`; Sollform `ba5f2decb`; Merge `8ed8d0aff`; Verlinkung `2a07abb7b`.
Teil A (Löschen des Quellobjekts, Rollenliste, Schlüsselwechsel, Transportschleife) prüft ein anderer Lauf.

**Skill:** `.harness/skills/reviewer.md` @ Version 13 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext:**

- Plan slice-315 (§3, Zellen N-1 bis N-17, K-1 bis K-8, L-9 bis L-12), Pläne slice-507, slice-510, slice-512, slice-554
- Erster Bericht: `docs/reviews/2026-12-22-slice-315-code-review-ausnehmungen.md`
- [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0157](../plan/adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md)
- SPEC-119 Nr. 3, SPEC-123 g), SPEC-319 Nr. 6, SPEC-362 Nr. 5 und 6, SPEC-364 Nr. 5 und 7, SPEC-365 Nr. 3,
  SPEC-446 Nr. 3 c), SPEC-450 Nr. 2 g)
- `AGENTS.md` §3 (Hard Rules)
- Übergabe des Implementers; ihre Aussagen sind Behauptungen, nicht Beleg

**Schon festgelegt und in Arbeit, hier kein Befund** (Commits `27e8a9ba4`, `1f6965a38`): `CLEAR` ohne Datensatz,
ungültige Nutzlast neben `ClosedMark`, `CLEAR` mit Nutzlast, Widerspruch an einer beendeten Ausnehmung, Textform der
Suchwerte, Lease-Ablauf bei `recordDelivered`.

---

## Ausgang der Befunde aus dem ersten Bericht

| ID | Ausgang | Beleg |
|---|---|---|
| F-1 | geschlossen | Meldung in der Transaktion von `VERIFIED`, mit beiden Suchwerten, auch ohne Schlüssel und ohne anderes Konto; Code und Fälle gelesen |
| F-2 | geschlossen | Fall mit zwei Kodierungen desselben Abgleichswerts, für Anlage und verwaltetes Konto; gelesen |
| F-3 | geschlossen, durch neue Norm ersetzt | Der Start gelingt ohne das Modul (SPEC-362 Nr. 6 d)); Fälle in `IdentityArchiveStartupTest` und `BasiskompositionTest`, danach Start mit Modul |
| F-4 | geschlossen | Zellen in slice-507, slice-510, slice-512 und slice-554 eingetragen |
| F-5 | geschlossen | Lease-Rest und Verlängerung mit der Zeit nach der Ausnehmungsprüfung; Fall mit langsamer Schlüsselverwahrung |
| F-6 | geschlossen | Das offene Sichtbarkeitsfenster geht jedem dauerhaften Grund vor; Fall vorhanden |
| F-7 | geschlossen | keine neue Zeile über 120 Zeichen in `src/main` gegen die Merge-Basis, gemessen |
| N-1, N-2 | festgelegt | eigene Übergänge in SPEC-364 Nr. 7 a), Start ohne Modul in SPEC-362 Nr. 6 d) |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NB-1 | MEDIUM | Trägt ein archivierter `SET` eine Frist feiner als Mikrosekunden, legt der erste Start die Ausnehmung an und jeder weitere bricht mit `ARCHIVE_CONFIGURATION_INVALID` ab. Der Speicher kürzt `until` beim Schreiben, `compared` vergleicht den gekürzten mit dem ungekürzten Wert und hält denselben Vermerk für widersprechend. Die Ablage ist append-only; der Betreiber kann den Eintrag nicht berichtigen. Probe unten: rot. Heute schreibt kein Weg im Repo einen solchen `SET`; der Bau von `exempt` wird es, sofern er nicht vorher kürzt. | `AGENTS.md` §3.9; SPEC-446 Nr. 3 c); SPEC-364 Nr. 7 | `RecordAccountExemptions.kt` · „current.until == archived.until“ | ja — `make test` mit einem `SET`, dessen Frist Nanosekunden trägt, und zweitem Anwenden | Gleichheit gegen gekürzten Speicherwert |
| NB-2 | LOW | `initialize` und `check` haben `MarkReplay.UNBOUND` als Vorgabe. Wer den Parameter weglässt, startet mit unangewandten Vermerken aller Kategorien und ohne den verlangten Logeintrag. Der einzige produktive Aufrufer übergibt ihn. Ein Pflichtparameter hält das. | SPEC-362 Nr. 6 d) (2) | `IdentityArchiveStartup.kt` · „replayMarks: MarkReplay = MarkReplay.UNBOUND“ | ja — Übersetzung ohne Vorgabe | Stille Vorgabe an der Startgrenze |
| NB-3 | INFO | Beim Neuschreiben eines nicht geltenden `account` fragt `reportAccount` die Schlüsselverwahrung innerhalb der Transaktion von `VERIFIED`, die Paar und Konto sperrt. Beim verschwundenen Konto entstehen die Suchwerte davor. Eine Regel dagegen habe ich nicht gefunden. | — | `OrderProcessor.kt` · „val refs = references.of(order.tenantId, order.targetId, id)“ | nein, Review | Fremdaufruf unter Sperre |

Zu NB-1 gehört dieselbe Prüfung an den Quellenvermerken. Sie ist gemacht: `sameMark` vergleicht keine Zeitpunkte, der
Fehler liegt allein bei den Ausnehmungen.

## Offene Norm

- **O-1 — Was außer Suchwert und Vergleichskennung ein Widerspruch ist.** `compared` weist auch ein anderes `targetId`,
  `keyId` und `until` ab. SPEC-364 Nr. 7 nennt allein widersprechende Suchwerte und Vergleichskennungen; die Tabelle in
  a) sagt „jeder andere Fall: keiner“. Regulär ändert sich keine dieser Angaben. Die Regel steht nur im Code und im
  Fall `eine ungültige Nutzlast …`. Der Architect entscheidet; das gebaute Verhalten ist nicht bestätigt. Die
  Korrektur von NB-1 hängt nicht davon ab.

## Antworten auf die Fragen des Auftrags

1. **Zellen N-1 bis N-17:** Die Fälle belegen ihren Satz, gelesen gegen den Plan. Lücke ist allein NB-1.
2. **Gelieferte Kennung:** Der Code folgt SPEC-365 Nr. 3 a) und SPEC-319 Nr. 6. Die Antwort ergänzt allein den
   bestehenden Satz, überschreibt ohne Lease keine andere Kennung und wirkt nicht nach dem Löschen. Der übernehmende
   Worker liest den Nachweis neu, bevor er ein Konto als fremd abweist. Die Frage des Lease-Ablaufs ist in Arbeit.
3. **DDL und Upgradeweg:** `up.sql` führt zum Katalog der Neuinstallation, der Fall vergleicht Bestand und Katalog. Die
   neue Spalte `activation_pending` ist leer gleich „nicht ausstehend“; Bestand mit Active Directory gibt es noch nicht.
   `df75e8182` berichtigt nur den Vergleich leerer Spalten im Test. Der dort entfernte Stempel der Integration steht am
   geprüften Stand wieder, mit `PASS`.
4. **Sollform (`ba5f2decb`): zulässige Nachführung, keine Lockerung.** Geändert ist ein Hash, der des
   Hauptkonstruktors. Menge der Formen, Ortsregeln und Prüfprogramm sind unverändert. Ich habe den Rumpf gegen
   `611c16baf` gelesen: `standCauses` entsteht weiter einmal aus `objectStore` und geht an die Zuweisungsschranke, den
   Teilnehmer und die Wiederanwendung; Ressourcenspeicher, Prozessauswertung und Versionsherkunft sind gleich gebunden.
   Neu sind die Anwendung der Vermerke und die Wahl des Objektspeichers über `ObjectPersistence.of`. Diese Wahl liegt
   damit außerhalb des gehashten Rumpfs; `LegacyRoleObjectStoreTest` hält sie. Die Berichte des Sensors im Arbeitsbaum
   (14:28 und 14:29 Uhr) sind für beide JDK ohne Befund.
5. **Merge `8ed8d0aff`:** Nichts aus `main` ist verloren. Jede nur auf einer Seite geänderte Datei gleicht dieser
   Seite, keine Datei weicht ohne Grund ab. Von Hand gelöst sind fünf Dateien: ADR-Index, slice-541, slice-561 und die
   Historie der Spezifikation führen beide Seiten bzw. den neueren Stand; slice-559 folgt `main`, die Änderung des
   Zweigs war allein Umbruch.
6. **Verlinkung `2a07abb7b`:** wortgleich, geändert sind allein Links und Umbrüche.

## Proben

Wegwerfkopie des Stands `b499022f0`, Tests von `open-iam-provisioning` und `referenzanwendung`, ein Lauf mit einem
zusätzlichen Fall: `SET` mit einer Frist um 1500 ns nach einer vollen Sekunde, zweimal angewandt. Ergebnis: 543 Fälle,
ein Fehlschlag, der zusätzliche Fall beim zweiten Anwenden mit `ARCHIVE_CONFIGURATION_INVALID`. Alle übrigen sind grün.

Eigene Mutationen liefen nicht, weil zwei fremde `make` den Rechner belegten. Die Mutationsprotokolle des Implementers
nennen jede Mutation zu F-1, F-2, F-5, F-6, N-1 bis N-17 und K-1 bis K-7 rot, zwei davon nach ergänzten Fällen; ich habe
sie gelesen, nicht nachgefahren. Volle Gate-Läufe am Stand stehen laut Übergabe aus.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `open-iam-provisioning`: `Accounts.kt`, `OrderProcessor.kt`, `AccountReferences.kt` | Nachweis, Fencing, Meldung und Sichtbarkeitsfenster geprüft; außer NB-3 ohne Befund |
| `open-iam-provisioning`: `AccountExemptionArchiveReplay.kt`, `RecordAccountExemptions.kt` | Übergänge, Akteure, Urheber und gesperrter Mandant geprüft; außer NB-1 und O-1 ohne Befund |
| `open-iam-identity`: `SourceMarkArchiveReplay.kt`, `RecordSourceMarks.kt` | Bezug, Zählung und Abschluss geprüft, ohne Befund; Schlüsselwechsel prüft Teil A |
| `blf-api`: `AuditSourceAndTargetChanges.kt` | Akteur je Übergang geprüft, ohne Befund |
| Migrationspaar `account-creation-upgrade` | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Gleichheit gegen gekürzten Speicherwert · Stille Vorgabe an der Startgrenze ·
Fremdaufruf unter Sperre. Keine Klasse des ersten Berichts kehrt wieder.

## Verdikt

**Merge-blockierend:** ja, allein NB-1: Ein gültiger Vermerk kann jeden weiteren Start verhindern. Die Korrektur ist
klein (Frist beim Lesen des Eintrags auf Mikrosekunden kürzen) und braucht einen Fall mit zweitem Anwenden. NB-2 und
NB-3 blockieren nicht. F-1 bis F-7 sind geschlossen.

**Übergabe:** NB-1 und NB-2 an den Implementer, O-1 an den Architect. Für NB-1 genügt der Blick auf Korrektur und Fall.
DoD und Spezifikation prüft der Verifier separat.
