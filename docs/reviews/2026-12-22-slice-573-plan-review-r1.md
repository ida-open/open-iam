# Review-Report: slice-573 — 2026-12-22

**Review-Art:** Plan-Review.

**Gegenstand:** Planner-Patch R1 `/tmp/lh63-spec-plan-r1/plan.patch`, SHA-256
`bb08f39553fc485af0a776af26d370c2ce4e85a714519152bbf01adac5333dfc`, Basis `2f0691ed5` (main).

**Skill:** `.harness/skills/reviewer.md` Version 12 ·
**Modell:** Codex · **Datum:** 2026-12-22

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

- Lastenheft-Draft 0.113.0, [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
  a)–i), 29 Akzeptanzkriterien und Out-of-Scope; bestehende
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten).
- [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md) und
  [ADR-0121](../plan/adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md).
  SPEC-674–682, SPEC-137/138, SPEC-363–365, ARC-005/043/222/223, THR-207, SEC-227.
- Pläne 559 und 541, Roadmap sowie lesender Normabgleich
  `/tmp/2026-12-22-lh-fa-63-spec-folge-abgleich.md`. Parallelstand `39a5bcf8f` (559 R1, Entwurf).
- [Nachschau zum Lastenheft-Draft](2026-12-22-lh-fa-63-cr-draft-nachschau-r2.md),
  [Planreview zur Vorabfestlegung 559](2026-12-22-slice-559-vorabfestlegung-planreview.md).
- AGENTS.md, Harness-Einstieg, Konventionen, Reviewer-Skill, Baseline v7.0.0,
  `regelwerk/modul-05-planning-harness.md` §§Lifecycle, Trigger, Ziel-Form Slice,
  `regelwerk/modul-10-review-harness.md` §§Drei Review-Arten, Finding-Kategorien, Negativbefunde.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die ausgeschriebene 541-Abnahmezelle `Negative (Erstübernahme ohne Freigabe)` verlangt nur „Meldung bzw. zutreffende Schutzsituation, keine Übernahme“; sie lässt die laut Kriterium geschuldete konkrete Situation fremd, zwingende Meldung und unveränderten Gesamtzustand offen. Die Zelle zur schon freigegebenen IAM-Automatik lässt die zugesagte Ausführung ohne neue individuelle Vorschau unerwähnt; dadurch lässt das Orakel auch eine sachlich unzulässige zusätzliche Vorschaupflicht zu. | [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d), die beiden gleichnamigen Akzeptanzkriterien; [Nachschau R2](2026-12-22-lh-fa-63-cr-draft-nachschau-r2.md) F-3 | slice-541 §3, „Planbasis für die regulären Testzellen“, Zeilen `Negative (Erstübernahme ohne Freigabe)` und `Boundary (bereits freigegebene automatische IAM-Erstübernahme)` | nein — lesender Plan-/Lastenheftabgleich; die konkreten regulären Fälle werden im Spec-Slice bestimmt. | Akzeptanzorakel verkürzt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Neuer Plan 573 §1/§2 | geprüft, ohne weiteren Befund. Drei eigenständig abnehmbare normative Lieferpunkte, vollständige fachliche Zusage a)–i), unabhängiger gemeinsamer Review mit Freigabe, vollständige Übergabe des Baus an 541. |
| Planung der technischen Festlegung und der Satz-/Zustandsachsen (§3) | geprüft, ohne Befund. Geschlossene Klassifikation aus belegten Fakten, getrennte Eigentums- und Verwaltungsprüfung, aktuelle Schutzfakten, vollständige Bedarfsregeln, sichere Wiederaufnahme, Meldung, Audit, Dokumentation und deklarative Behandlung sind erfasst. Der Plan fordert vor Spec-/Bauübergabe die vollständige konkrete Satz- und Falltabelle. |
| 541: §1, §2, §3 und §6 | geprüft, ohne weiteren Befund über F-1 hinaus. Die 29 Kriterienbenennungen im Lastenheft und in der Tabelle stimmen in beiden Differenzrichtungen überein. Alle bisherigen Lieferpunkte, RestoreHold-, regulären Vertrags-, Signatur-, IAM- und E2E-Pflichten bleiben erhalten. |
| Bestehende Normgrenze und Architektur | geprüft, ohne Befund. SPEC-675 Nr. 2 b), Nr. 4–5, SPEC-677 Nr. 2–5, SPEC-678 Nr. 1–3 und SPEC-679 Nr. 1–3 sind als maßgebliche Abgleichstellen erfasst. Der generische Vertrag setzt vorhandene nachweisbare Fakten, die Fachdomänen die Bedarfslage und die Bibliothek die Schutzaktionen voraus. Die Port-, Redaction- und Modulgrenzen der geltenden Entscheidungen bleiben verbindlich. |
| Vertrauensgrenze | geprüft, ohne weiteren Befund. THR-207 über DF-135 sowie SEC-227 bleiben über bestehende Schutzprüfungen, die neuen Klassifikations- und Wiederaufnahmefälle und das für 541 verpflichtende vollständige Abnahmeprogramm adressiert. Restore-Regeln bleiben erhalten. |
| Lifecycle, Scope, Roadmap und Dateireservierung | geprüft, ohne Befund. 573 erhält erst den integrierten und abgeschlossenen Normstand von 559. Die bestehende W4-Closure und formale W16-Eröffnung bleiben Voraussetzung des Produktstarts von 541. Die Vorabfestlegung bedarf des freigegebenen Umplanungsbeschlusses. 541 übernimmt den vollständigen Bau einschließlich sämtlicher bereits zugesagter Fälle und wartet auf 559 und 573 in `done/`. |
| Integration des Plan-Patches und der parallel erstellten 559-Bau-Zellen | geprüft, ohne Befund. SHA-256 stimmt. `git apply --check --whitespace=error-all` besteht auf `2f0691ed5`; in privater Kopie mit den betroffenen Plan-Dateien aus `39a5bcf8f` besteht der Apply-Check ebenfalls. Die festen 559-Bau-Zellen bleiben erhalten; beim tatsächlichen 573-Start folgen die konkreten Fallkennungen und Normzellen dem integrierten Stand aus 559. Lifecycle-Verweise können mit den vorgesehenen reinen Moves nachgeführt werden. |
| Start-/Closure-Trigger und GF | geprüft, ohne Befund. Nachweise, Risikoausgänge, unabhängige Verifikation, Beobachtungen, tatsächliche Matrix und Gates bleiben verpflichtend; die Spec-Slice-Closure behauptet keine Produktlieferung. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Akzeptanzorakel verkürzt

## Verdikt

**Merge-blockierend:** ja — F-1 betrifft zwei konkrete fachliche Pflichtausgänge der ausgeschriebenen Planbasis.
Der Lieferzuschnitt und die serielle Startfolge sind fachlich tragfähig. Die gezielte Plan-Korrektur kann die
Planung vollständig freigabereif machen. Die tatsächliche technische Ausformung, die vollständigen Satz- und
Fallzellen sowie die unabhängige Prüfung und Freigabe sind Gegenstand des neuen Spec-Slice.

**Übergabe:** Planner erhält F-1 zur gezielten Plan-Korrektur. Keine Produktänderung und kein neuer Sensor-Lauf
wurden vorgenommen. Der Bericht bildet den lesenden Plan-Review auf dem festen Patchstand ab.
