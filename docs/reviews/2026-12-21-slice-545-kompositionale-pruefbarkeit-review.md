# Review-Report: slice-545 – kompositionale Herkunftsprüfung – 2026-12-21

**Review-Art:** Design-Review.

**Gegenstand:** `/tmp/545-kompositionale-pruefbarkeit-entwurf.md`, Basis `2e044c0fa`.

**Skill:** `.harness/skills/reviewer.md` Version 12
**Modell:** GPT-6 (Codex) · **Datum:** 2026-12-21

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

- `slice-545`, [ursprüngliche Verifikation](2026-12-20-slice-545-verifikation.md),
  [Invariantenprüfung](2026-12-21-slice-545-invariantenpruefung.md) und
  [Verifikation der dritten Stufe](2026-12-21-slice-545-stufe3-verifikation.md).
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
  [ADR-0139](../plan/adr/0139-tatsaechliche-direkte-positionsbeobachtung.md) und
  [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md).
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  [LH-QA-22](../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen).
- SPEC-401 Nr. 4, SPEC-402, SPEC-441 Nr. 4 f) und g), SPEC-457 Nr. 5, SPEC-443, SPEC-454.
- `AGENTS.md`, `harness/conventions.md`, `v7.0.0` · `regelwerk/modul-11-verification.md`.
- Operatorbedingung: vollständiger bisheriger Schutz- und Abnahmevertrag, bestätigter Weg vor weiterem Produktbau.

---

## Findings

Die Vorlage hält ihre eigene fehlende Nachweisform ausdrücklich fest. Der bestehende Befund F-1 bleibt davon berührt.
Neue Implementierungsbefunde gibt es in diesem Design-Review nicht.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Interne verbindliche Herkunftsgrundlage | geprüft, fachlich nachvollziehbarer Entwurf |
| Altbestände, übrige Profile und Modulgrenze | geprüft, als Randbedingungen berücksichtigt |
| Wahl, Vorbereitung, Rückgriff und Transaktionsbindung | geprüft, bestehende Zusagen berücksichtigt |
| Konkretes Zusammenspiel aller fachlichen Beweisobligationen | geprüft, vollständiger Träger noch offen |

Die geplante unveränderliche, intern autoritativ geprüfte Herkunftsgrundlage setzt an der tatsächlichen Kopplung an.
Ihre zwingende Verwendung wäre ein stärkerer lokaler Vertrag für den realen Vorbereitungspfad. Der Prüfer muss die
notwendigen tatsächlich verwendeten Herkunftsfakten aus der betreffenden Auswertung und den historischen Belegen
selbst begründen. Die vorhandene Positionsbeobachtung entsteht im gebundenen Auswertungsmodul. Ihr semantisch
vollständiger Erfassungsumfang ist daher eigenständig zu prüfen. Für bereits vorhandene ausreichende Altbelege bleibt
der normative historische Vertrag maßgeblich.

Der Architekturprüfer kann die vorgesehenen Strukturformen und Rollenbereiche halten. Seine dokumentierte Grenze
betrifft unter anderem inferierte Typen und die fehlende Bytecodeprüfung. Die Typprüfung und ein unabhängiger Review
des vollständigen tatsächlichen autoritativen Aufrufkreises sind für den geplanten internen Übergang nötig.
Die Belegpflicht für die fachlichen Eingangsdaten und die Schutzentscheidung besteht daneben.

Die Begrenzung auf die Herkunfts- und Schutzbezüge der konkreten F-1-Aussage erlaubt eine lokale Begründung.
Die Vorlage weist bereits vorhandene fachliche Vertrags- und Kompositionsbelege ihren tatsächlichen Gegenständen zu.
Sie zeigt allerdings noch nicht, dass die im betreffenden historischen Zusammenhang erforderliche vollständige
Herkunft nachweislich genau diejenige der tatsächlichen Schutzentscheidung ist. Der vorgeschlagene reguläre
PostgreSQL-Rollenfall liefert eine Beobachtung in seinem zulässigen Fachfall. Die bisherige besondere gemeinsame
PostgreSQL-Abnahme nach SPEC-401 Nr. 4 h) und
[ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) ist damit noch nicht bestätigt. Die
Formgegenprobe trägt ihre
jeweilige strukturelle Zusage. Eine Aussage über die vollständige fachliche Rot-Beleg-Pflicht ergibt sich daraus nicht.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. F-1 der ursprünglichen Verifikation bleibt offen.

## Verdikt

**Merge-blockierend:** ja. Die stärkere Produktkopplung ist ein fachlich nachvollziehbarer Entwicklungsansatz.
Der Entwurf ist für diese lokale Sicherung deutlich konkreter als ein allgemeines formales Verifikationsprojekt.
Ein vollständiger ausführbarer und unabhängig bestätigter Weg unter dem unveränderten ursprünglichen Abnahmevertrag
ist damit noch nicht gegeben. Die Vorlage benennt diese Grenze selbst. Die Startbedingung für neue Produktarbeit
bleibt unerfüllt. Der Review hat keine Tests ausgeführt und das Produkt nicht geändert.

**Übergabe:** Architect und Operator erhalten die Bewertung der neuen lokalen Produktinvariante und die fehlende
konkrete vollständige Kompositionsbegründung. Weitere isolierte Zwischenschritte tragen allein keine Closure.
