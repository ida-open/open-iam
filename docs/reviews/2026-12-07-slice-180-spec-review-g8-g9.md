# Review-Report: slice-180, Spezifikation G-8 und G-9 — 2026-12-07

**Review-Art:** Spec. Begrenzte Prüfung der Persistenzverträge.

**Gegenstand:** `slice-180`, Stand `eb7d38fe441c5ce043eed7c04ccb30e4cdfa9d4a`, Basis `f99d4eb1`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

- `slice-180` §1 und [AGENTS.md](../../AGENTS.md).
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [SPEC-256](../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 3 und
  [SPEC-441](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4 und 9.
- [SPEC-440](../../spec/specification.md#spec-440--objekt--und-relationsports) und
  [SPEC-481](../../spec/specification.md#spec-481--port-zum-lesen-der-audit-ereignisse).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Die Erklärung für `pendingDeletions` verweist auf „Ordnung der Kennung nach Satz 2“. In der neuen Fassung bestimmt Satz 2 den Anfang einer Seite ohne `after`. Die vorzeichenlose Byteordnung steht in Satz 3. | Maintainability | [specification.md](../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) · „Ordnung der Kennung nach Satz 2“ | Nein. Der Satzverweis ist beim Lesen prüfbar. | Verschobener Satzverweis |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| G-8 und `PERS-CT-04` | `SPEC-256` Nr. 3 bindet die Quell- und Ziel-ID samt Mandant an die jeweilige Typentabelle, mit `ON DELETE RESTRICT` an beiden Enden. `SPEC-441` bildet die Abweisung an der auslösenden Operation ab. Der Pflichtfall trennt Quelle und Ziel sowohl beim Löschen als auch beim Fehlen eines Endes. Die Behandlung des Transaktionsgeltungsraums und das Entfernen ausgehender Kanten beim Driving-Löschen bleiben bestehen. |
| G-9 und `PERS-CT-20` | `bySource`, `byTarget`, `page` und `pageByValue` beginnen beim ersten passenden Treffer strikt nach der übergebenen UUID, auch wenn sie in der Auswahl fehlt. Die vorzeichenlose Reihenfolge und der unmittelbare Nachfolger sind bestimmt. `PERS-CT-20` verlangt das fehlende und gelöschte `after` ausdrücklich bei `page`. Das bestehende Relationsorakel prüft nur einen tatsächlich passenden Grenzwert. Der Fallaufbau für die weiteren Driven-Abfragen gehört zum angekündigten Katalogschritt von `slice-180`. |
| Abgrenzung | Die Änderung betrifft vier Stellen in `SPEC-441`. Die mitgliedschaftsgebundene Regel `AuditCursorNotFound` aus G-10 bleibt bestehen. Der Diff trifft keine Entscheidung über Prüfungsrang oder Ergebnisform an den Driving-Ports. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Verschobener Satzverweis.

## Verdikt

**Merge-blockierend:** nein. Die Regeln zu beiden Fremdschlüsseln und zur UUID-Seitengrenze sind bestimmt.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Prüfung war statisch.
Der bereitgestellte Gate-Lauf meldet 514 erfolgreiche Contract-Fälle.
