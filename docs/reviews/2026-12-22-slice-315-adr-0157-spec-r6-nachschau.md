# Review-Report: slice-315 — 2026-12-22 (Nachschau R6 zu ADR-0157 und Spezifikation) <!-- d-check:ignore -->

**Review-Art:** gezielte unabhängige Nachschau des ADR-/Spec-/Plan-Entwurfs (MR-005, Modul 10).

**Gegenstand:** ADR-0157 Proposed, Entwurf R6 auf `a6b834c2d`, allein die Differenz zu R5. <!-- d-check:ignore -->
Patch `315-adr0157-r6.patch`, SHA-256 `c226ac84233a0ce921f8742cbb7f99ae823e63d7933e1a69713f7469687bbad5`
(nachgerechnet).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** Claude Opus 5.6 · **Datum:** 2026-12-22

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

- [R5-Bericht](2026-12-22-slice-315-adr-0157-spec-r5-nachschau.md) (R5-1 bis R5-3), `r5-r6.diff`, Übergabe des
  Verfassers (als Behauptung gelesen).
- Lastenheft [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j) und p),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b) und d)
  samt Kriterien.
- Spezifikation mit angewandtem R6: SPEC-348 Nr. 1 und 2, SPEC-362 Nr. 5, SPEC-363 Nr. 6, SPEC-364 Nr. 5 bis 8, SPEC-365
  Nr. 2, SPEC-366 Nr. 11, SPEC-368, SPEC-450 Nr. 2 und 5, SPEC-452 Nr. 2 k), SPEC-220 Nr. 8.
- Pläne slice-315 (§3, A-19) und slice-510; Bestand von `InventoryPort` mit allen Aufrufern im Code.
- `AGENTS.md` (Hard Rules).
- Suchausdrücke: `InventoryPort`, `exempt`, `matchCovered`, `ExemptionResult`, `eigenen Person`.
- Keine Gates, keine Testläufe. Der Patch wurde nur in einer eigenen Kopie angewandt.

---

## Ausgang der R5-Findings

| [R5](2026-12-22-slice-315-adr-0157-spec-r5-nachschau.md) | Ausgang | Fundstelle |
|---|---|---|
| R5-1 HIGH (`exempt` weist dauerhaft ab) | **behoben** | SPEC-364 Nr. 5 d): „entsteht die Ausnehmung sofort allein über die Kennung“; SPEC-368; Option N der ADR; Fälle in slice-510 und Zelle A-19. |
| R5-2 LOW (Fehlercode bei Störung) | **behoben, gegenstandslos** | Auch bei `RETRYABLE` gelingt `exempt`; `matchCovered` und `matchFailure` nennen Zustand und Ursache. |
| R5-3 INFO (Historie, Index) | **behoben** | Die Zeile in der Übergabe nennt SPEC-450 Nr. 6 b) und LH-QA-08; ADR und Übergabe führen dieselbe Indexform. | <!-- d-check:ignore (Kennung als Text der Übergabe) -->

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R6-1 | MEDIUM | Ist der Abgleichswert des Kontos nicht lesbar, kann auch die Suche des Ziels danach ohne Fehler leer bleiben. Dann gilt das Konto als nicht das eigene, und die Ausnehmung entsteht. Der Selbstausschluss ist in diesem Fall nicht entschieden, sondern still verneint; die Spezifikation nennt das nicht als Grenze. | [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) d) und „Negative (eigenes Konto ausnehmen)“; SPEC-450 Nr. 5 | `spec/specification.md`, SPEC-364 Nr. 5 f): „nennt ein Treffer die `externalId` des Kontos, ist es `FOUR_EYES_VIOLATION`“ | nein | Ungeklärte Prüfung ohne ausgewiesene Grenze |
| R6-2 | LOW | Nr. 5 sagt, fehlende Vergleichsform und nicht bestimmbarer Abgleichswert „hindern es nie“; f) lässt bei gescheiterter Suche keine Ausnehmung entstehen. Der Fall des nachträglich pseudonymisierten Quellattributs steht allein in der Übergabe. | SPEC-364 Nr. 5 und Nr. 5 f) | `spec/specification.md`, SPEC-364 Nr. 5 | nein | Absolute Aussage mit ungenannter Ausnahme |
| R6-3 | INFO | Nr. 8 a) verspricht durchgehenden Schutz beim Ersetzen, ohne auf `matchCovered` der neuen Ausnehmung zu verweisen. Dass der Schutz enger sein kann, steht erst in c). Bei einer nur vorübergehenden Störung gäbe ein Betreiber so ohne Not einen brauchbaren Suchwert auf. | SPEC-364 Nr. 8 a) und c) | `spec/specification.md`, SPEC-364 Nr. 8 a) | nein | Hinweis nicht an der Handlung |

**Failure-Szenario R6-1:** Der Connector darf in einem Verzeichnis das Abgleichsmerkmal eines Kontos nicht lesen. Das
Verzeichnis wertet dann auch den Suchfilter nicht aus und liefert eine leere Menge ohne Fehler. Eine Person mit
`inventory.exempt` nimmt ihr eigenes, nicht verwaltetes Administrationskonto aus. `exempt` gelingt mit `matchCovered`
falsch. Nach der Berichtigung des Leserechts bleibt das Konto ausgenommen und lässt sich nicht zuordnen.

**Einordnung R6-1, warum nicht blockierend:**

- Die Spezifikation verlangt den Selbstausschluss und verwendet dieselbe Suche, mit der auch ein Auftrag das Konto
  fände. Was sie nicht findet, übernimmt auch kein Auftrag.
- Eine sichere Abweisung träfe jedes Konto mit unlesbarem Wert und stünde gegen b), den Gegenstand von R5-1. Das
  Lastenheft löst diesen Fall nicht auf.
- Die Handlung verlangt eine Berechtigung, wird auditiert, und `exemptions` zeigt `exemptedBy` und `matchCovered`. Das
  spätere Vervollständigen durch dieselbe Person weist der reguläre Selbstausschluss ab.

## Antworten auf die Prüfaufträge

**1. R5-1 bis R5-3 sind behoben, der Schutz wirkt sofort.** Ein über das Abgleichsmerkmal gefundenes Konto wird über
seine Kennung verglichen, bevor die Erstübernahme an die Reihe kommt: SPEC-365 Nr. 2 a) steht vor d), und jeder
schreibende Aufruf prüft erneut. Ein gleichzeitiger Beginn der Übernahme scheitert am gemeinsamen Zähler (SPEC-364 Nr.
5). Für andere Konten ist `trifft nicht` richtig: Jedes gefundene Konto trägt eine Kennung, und deren Vergleich ist
entschieden. Bei einer Anlage gibt es kein Konto, das geschützt werden müsste; träfe sie auf das ausgenommene, meldet
das Ziel `ALREADY_PRESENT`, und die Prüfung über die Kennung greift. A-19 belegt beides, auch nach einem Restore.

**2. Ersetzen einer nicht vergleichbaren Ausnehmung: Der Schutz wird enger, aber nicht unbemerkt.** Das Ergebnis von
`exempt` und `exemptions` zeigen `matchCovered` falsch. SPEC-364 Nr. 8 c) sagt „Das ist die Wahl des Betreibers; der
Schutz nach einem Wechsel der Kennung entfällt bis zum Vervollständigen“. Die alte Ausnehmung endet nur durch
ausdrückliches Aufheben. Der Hinweis in a) fehlt (R6-3).

**3. Selbstausschluss über `readState`:**

- **Lastenheft:** Eingehalten, soweit das Ziel den Vergleich ausführen kann. Eigene und verantwortete Identitäten sind
  erfasst, ebenso ein zweiter Principal derselben Person. Dienstkonten findet `readState` bei Keycloak über dieselbe
  exakte Suche (SPEC-220 Nr. 8 b)).
- **Umgehbar:** Allein im Fall R6-1. Eine fehlende Vergleichsform bei lesbarem Wert öffnet keine Umgehung.
- **Zielaufrufe:** Zulässig. `readState` „liest allein und schreibt nie“; `exempt` liest das Konto ohnehin, und die
  weiteren Aufrufe sind durch die Identitäten der eigenen Person begrenzt.
- **Restfall ohne Ausnehmung:** Mit b) vereinbar. Scheitert die Suche über das Abgleichsmerkmal, scheitert auch der
  Vorab-Abgleich eines Auftrags, und keiner übernimmt das Konto. Beim nachträglich pseudonymisierten Quellattribut endet
  jeder anlegende oder ändernde Auftrag ohnehin mit `MAPPING_VIOLATION` (SPEC-452 Nr. 2 k)). Kein Konto bleibt damit
  ungeschützt, und d) verlangt den Ausschluss.

**4. `ExemptionResult` ist slice-510 vollständig zugewiesen, slice-315 bleibt allein baubar.** slice-510 nennt
`Inventory.kt`, Signaturstand, `JavaCallersTest.java`, Double und Vertragsszenarien; das sind alle Stellen im Bestand,
die `exempt` umsetzen oder aufrufen. `make port-signaturen-check` hält den Signaturstand gegen den Quelltext, nicht
gegen die Spezifikation, und bleibt ohne die Änderung grün. slice-315 braucht das Ergebnis nicht: A-19 legt die
Ausnehmung im Fachspeicher und über einen `SET` an, und `matchMac` ist schon wahlfrei.

**5. Die drei Operatorentscheidungen sind unverändert.** Die beiden Absätze zu Option E und J und die akzeptierte Grenze
(1) sind in R5 und R6 wortgleich.

**Folge für den Operator:** Zu entscheiden ist nichts Weiteres. Kennen sollte er neben der Grenze der Kennung den Fall
R6-1: Kann der Connector den Abgleichswert eines Kontos nicht lesen, erkennt das System unter Umständen nicht, dass
jemand sein eigenes Konto ausnimmt; sichtbar bleibt das an `exemptedBy` und im Audit.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| SPEC-364 Nr. 5 d) gegen b), c) und SPEC-365 Nr. 2 a), g) | geprüft, ohne Befund |
| SPEC-364 Nr. 5 e): zwei Ausnehmungen desselben Kontos, `SET` und `CLEAR` je `exemptionId` | geprüft, ohne Befund |
| SPEC-362 Nr. 5: `SET` ohne MATCH-Suchwert | geprüft, ohne Befund |
| SPEC-366 Nr. 11: `matchCovered`, `matchVerifiable`, `matchFailure` untereinander | geprüft, ohne Befund |
| Offenlegung durch `matchCovered` und `ExemptionResult` | geprüft, ohne Befund: kein Wert, keine Kennung des Ziels |
| Decken-Regel in den hinzugefügten Zeilen der Spezifikation | geprüft, ohne Befund |
| Suche der Übergabe nach weiteren Schutzhandlungen, die an der Vergleichsform hängen | nachvollzogen, keine weitere gefunden |
| Fehlercode bei nicht antwortendem Ziel | schon in der Basis offen; in slice-510 als Risiko geführt |
| Anwendbarkeit des Patches | auf `a6b834c2d` ohne Befund, auch ohne Leerraumfehler |
| Unveränderte Teile aus R1 bis R5, übriger Code | nicht erneut geprüft |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Ungeklärte Prüfung ohne ausgewiesene Grenze · Absolute Aussage mit ungenannter
Ausnahme · Hinweis nicht an der Handlung

## Verdikt

**Freigabe-blockierend:** nein. R5-1 bis R5-3 sind behoben; ein Widerspruch zu Lastenheft oder angenommener ADR, ein
Verstoß gegen die Decken-Regel oder eine Zusage ohne Prüfform wurde nicht gefunden.

**Übergabe:** an den Architect mit R6-1 bis R6-3; sie können beim Einbau oder in slice-510 behoben werden. Der Operator
erhält vor der Annahme die Folge aus R6-1 zur Kenntnis.
