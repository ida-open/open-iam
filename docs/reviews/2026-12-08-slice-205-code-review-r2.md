# Review-Report: slice-205 — 2026-12-08 — R2

**Review-Art:** Code-Nachschau.
**Gegenstand:** `slice-205` · `6faa11d7..724f8129`.
**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex · **Datum:** 2026-12-08.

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

- `slice-205` §§1 und 3, Festlegungen `81563eb3` und `f1ad3bd4`, `AGENTS.md` §3.
- [Erstreview](2026-12-08-slice-205-code-review.md) F-1 bis F-5.
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- `SPEC-385` Nr. 8 h), `SPEC-483` Nr. 4, 6 und 9, `SPEC-408` Nr. 7 d).

---

## Nachschau

| Befund | Ergebnis | Beleg |
|---|---|---|
| F-1 | behoben | `MemoryOrderWorld.typePermission` liest aus dem separaten Quellobjektbestand. Die Aufbauten ohne Aufträge in `listsWithoutAnOrderForTheSourceType` und `permitsMappedSourceWithoutOrders` verlangen eine leere sichtbare Ergebnismenge trotz objektgebundener Typberechtigung. Der Mutant `TYPE_PERMISSION_NEEDS_ORDER` stellt die alte Kopplung her. |
| F-2 | behoben | `releaseSnapshots` prüft die Ausgangsform eines vorhandenen Kontos und einer vorhandenen Zielbindung. Der vollständige Snapshot-Vergleich erkennt die drei Änderungen an externer Kontokennung, Zielbindung und Paarversion. Die Teil-Vermerke nennen fehlende optionale Sichten und sichtbar unvollständige Felder. |
| F-3 | behoben | `MAP-SC-09` und `ADP-SC-09` führen die weiterhin fehlenden Fehleinträge und deren Seitengröße. Die Ablösung bleibt im Fallkörper belegt und wird nicht als ausgelassen geführt. |
| F-4 | behoben | Das KDoc bei `listsUtf8` beschreibt Byteordnung. Die Zusagen zu Berechtigung und Mandant stehen bei `listPermission`. |
| F-5 | behoben | §1 benennt die Weiterentwicklung der vorhandenen Szenarien in den Fragen 11 bis 22 und verweist die Bestandsaufnahme an ihren eigenen Slice. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-6 | MEDIUM | Beide Positivfälle geben dieselben zwei Leserechte an dasselbe Quellobjekt. Eine Implementierung, die deshalb fälschlich ein gemeinsames Objekt für die Typentscheidung verlangt, besteht die Fälle auch dann, wenn ihr bei zwei verschiedenen Objekten desselben Typs je eine Aktion erlaubt ist und sie die Liste dennoch abweist. | SPEC-385 Nr. 8 h), SPEC-483 Nr. 4 | `ProvisioningOrderContract.kt` · „`fixture.allow(actor, READ, ResourceRef.Object(source))`“ in `listsWithoutAnOrderForTheSourceType` | ja · Typentscheidungsprobe in `make contract-test` | Prüfumfang kleiner als die Zusage |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Wiederaufnahme | Der Negativfall vergibt das richtige Entscheidungsrecht an einen Typ außerhalb der gespeicherten Abbildung. Der Positivfall bindet diesen Typ über die Abbildung ein. Die Prüfung Berechtigung vor aktiver Identität bei leerer Menge bleibt erhalten. |
| Listen | Der Fall aus zwei verschiedenen Quelltypen bleibt abgewiesen. Die Rangfolgenprüfung mit gleichzeitig ungültigem Limit und unbekannten Filterkennungen bleibt erhalten. |
| Kontofreigaben | Der Snapshot gehört jeweils zu Identität und Ziel der jeweiligen Freigabe. Der vollständige `ActorRecord` enthält den Principal und dessen eigene aktive PERSON-Identität. |
| Q10 | Der Entwurf für `slice-248` trägt die produktiven Nachweise. Auf dem geprüften Commit ist der Entwurf noch keine Datei im Planning-Lifecycle. |

**Ausführung:** Statische Nachschau am festen Arbeitsbaum. `git diff --check 6faa11d7` endete erfolgreich.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Prüfumfang kleiner als die Zusage.

## Verdikt

**Merge-blockierend:** ja. F-6 bleibt im geänderten Typfall beobachtbar.

**Übergabe:** F-6 an den Implementer. Der Planner verankert den produktiven Folge-Slice zu Q10 bei Closure.
