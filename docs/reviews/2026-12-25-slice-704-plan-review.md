# Review-Report: Planreview slice-704 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-704 auf `main` `2e2a37650`; Zweig slice-434 `9a57481d9`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-238 Nr. 1, SPEC-461 Nr. 3 und 6, SPEC-388 Nr. 1 b), SPEC-401 Nr. 4 d);
[ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md); Pläne slice-561, slice-615, slice-635,
slice-641, slice-696; `AGENTS.md` (Hard Rules).

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:** die Validierungen am Objekt-, Beziehungs- und Prozessbefehl (slice-302, slice-696) und
`afterEqualityForms` an der geplanten Änderung, auch im Prozessbefehl vor der Validierung (slice-650). Die in §4
befürchtete Blockade entfällt damit. Den Vergleich baut erst slice-615.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Setzt ein Befehl denselben Klartext erneut, nennt die geplante Änderung für ihn keine Formen: Der Wert gilt dann als nicht gesetzt. Wer jeden im Befehl genannten Wert allein in `afterEqualityForms` sucht, findet nichts, und eine zulässige Änderung endet mit `EVALUATION_ERROR`. R2 deckt den Fall nicht. | SPEC-388 Nr. 1 b); SPEC-238 Nr. 1 c) und d) | `EngineObjectWriter.kt` · „Trägt der Vorherstand dieselbe Form, gilt der Wert nicht als gesetzt“ | ja — R2 (e) | Randlage fehlt |
| F-2 | MEDIUM | Ein Pfad kann zum geänderten Objekt zurückführen, über eine Beziehung auf sich selbst oder einen Ring. Die Validierung liest dort den gesetzten Wert, seine Formen liegen aber nur in der Änderung. Ohne Zelle sucht der Bau sie in der Datenhaltung: „nicht entscheidbar“, bei einer Anlage `CONFLICT`. | SPEC-238 Nr. 1 c) „Setzt die laufende Mutation den Wert“ | `ObjectValidations.kt` · „private class PlannedObject“ | ja — R2 (f) | Randlage fehlt |
| F-3 | MEDIUM | C1 verlangt „beide gebauten Kompositionen“. Die zweite führt keinen Typ mit pseudonymisiertem Attribut und keinen Schlüsselanbieter; der Fall lässt sich dort nicht bauen. Gemeint ist wie in slice-615 die Basiskomposition ohne und mit `blf-policy`. Zugleich fehlt der Fall ohne gebundene Quelle. | slice-615 C1 und C2 | Plan §3 · C1; `BlfModelComposition.kt` · „ReadableEqualityForms(…, null)“ | ja — C1, C2 | Zelle nicht baubar |
| F-4 | MEDIUM | slice-561 ändert dieselbe Stelle in `ObjectValidations.kt`: `read` hält `PSEUDONYMIZATION_UNAVAILABLE` künftig fest und meldet es nach den Wächtern. §4 nennt weder diese noch eine andere Berührung in `blf-engine`. Nebeneinander gebaut, widersprechen sich B3 und L14 aus slice-561. | SPEC-401 Nr. 4 d) | Plan §4; slice-561 §3 · „`read` hält auch“ | ja — Pläne | Berührung nicht genannt |
| F-5 | LOW | Die Satztabelle ordnet SPEC-238 Nr. 1 c) Satz 3 der Zelle B2 zu. B2 prüft Satz 1 am Ausweichkandidaten; den Wert eines pseudonymisierten Attributs auf der Ereignisgrundlage bildet erst slice-641. | SPEC-401 Nr. 4 a) (2) letzter Satz | Plan §3, Satztabelle · „c) Satz 3“ | nein — Review | Satz falsch zugeordnet |
| F-6 | LOW | „die beiden laufen nicht nebeneinander“ verlängert die Kette ohne Grund. Mit slice-635 gemeinsam sind allein zwei kurze Stellen und die erzeugte Sollform. | Plan §3 | Plan §3 · „Gemeinsame Dateien“ | nein — Review | Unnötige Reihenfolge |

## Wortlaute

**§3, Matrix:** R2, Klasse ergänzen

> ; (e) der gesetzte Wert hat denselben Klartext wie der gespeicherte, unter demselben und unter einem neuen aktiven
> Schlüssel; (f) der Pfad führt zum geänderten Objekt zurück, bei Anlage und Änderung

Erwartung ergänzen „; (e) derselbe Ausgang wie bei unverändertem Wert; (f) wie (d): beide Seiten tragen den gesetzten
Wert, `eq` ist wahr“. Rote Mutation ergänzen „; (e) ohne Eintrag in `afterEqualityForms` gilt der Wert als formlos; (f)
Formen am Pfadende stets aus der Datenhaltung“.

**§3, Zellen C1 und C2:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| C1 | gebaute Basiskomposition, ohne und mit `blf-policy`: Schlüssel vernichtet, Formen gespeichert, `REJECT` mit `eq` über einen Pfad; Gegenprobe im selben Aufbau mit lesbarem Schlüssel | `EVALUATION_ERROR`; Gegenprobe: `VALIDATION_RULE_REJECTED` bei gleichem, geschrieben bei verschiedenem Klartext | Unit (`make test`) | Quelle ohne Dekorator oder gar nicht gebunden |
| C2 | gebaute Basiskomposition ohne `blf-policy`, Typen allein mit `TOKENIZED`, ohne Quelle: `REJECT` mit `eq` über einen Pfad | abgewiesen bei gleicher, geschrieben bei verschiedener Form | Unit (`make test`) | Validierung verlangt die Quelle bei jedem Vergleich |

**§3, Dateitabelle:** `BlfModelComposition.kt` von „update“ auf „prüfen“: „Kein Typ mit pseudonymisiertem Attribut;
bleibt voraussichtlich unverändert.“ In §2 „Objektbefehle“ und in der letzten Zeile der Satztabelle C2 ergänzen,
in der Zeile
zu a) ebenso.

**§3, Satztabelle:**

| Satz | Ausgang |
|---|---|
| c) Satz 1: gesetzter Wert mit den Formen der Mutation | R2, B1, B2 |
| c) Satz 3: Wert auf der Ereignisgrundlage aus gespeicherten Eingaben | Ausnahme: slice-641 (O6, O14) |
| `SPEC-388` Nr. 1 b): Wert mit gleicher Form gilt nicht als gesetzt | R2 (e) |

**§3, „Gemeinsame Dateien“:** „die beiden laufen nicht nebeneinander“ ersetzen durch

> beide dürfen nebeneinander laufen: Jeder gibt in `RuleChecker.kt` eine eigene Art von Ausdruck frei und reicht in
> `Basiskomposition.kt` dieselbe Quelle an eine andere Klasse. Wer als Zweiter auf `main` geht, gleicht beide Stellen ab
> und erzeugt die Sollform neu.

**§4, Start,** nach der Liste:

> slice-434 liegt auf `main`; er ändert `ObjectComponent.kt` und die Fixtures der Validierungen. Kein Slice in
> `in-progress/` nennt in §3 `ObjectValidations.kt` oder `ObjectComponent.kt` (Ort: die Pläne in `in-progress/`).
> **slice-561** ändert `read` in `ObjectValidations.kt`; die beiden laufen nicht nebeneinander. Liegt slice-561 vorher
> in `done/`, meldet der Befehl in B3 `PSEUDONYMIZATION_UNAVAILABLE` nach den Wächtern; sonst zieht slice-561 B3 nach.

**§4, Rückführung „blockiert“** ersetzen durch

> Ein Vergleich braucht Formen, die weder die geplante Änderung noch die Datenhaltung führt; der Architect entscheidet.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| T1, T2, R1, R3 bis R8, B1 | geprüft gegen SPEC-238 Nr. 1 und SPEC-461 Nr. 3, ohne Befund |
| B3 | ohne Befund am heutigen Stand; W4 und W5 aus slice-696 gelten weiter |
| Schreibwege | vollständig: Validierungen laufen allein über `CommandValidation` in `ObjectComponent` und den beiden Prozessbefehlen |
| Zwei Lesesichten bei ruhender Beziehung | R7 deckt sie |
| slice-280, slice-296, slice-775 | keine Berührung außer `Basiskomposition.kt` und `soll.tsv` |
| Größe | an der oberen Grenze, aber ein Lauf; der Schnitt in §4 (B1 bis B3) trägt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Randlage fehlt (zweimal) · Zelle nicht baubar · Berührung nicht genannt · Satz falsch zugeordnet ·
Unnötige Reihenfolge

## Verdikt

**Baubar:** ja, sobald F-1 bis F-4 eingearbeitet sind, slice-615 in `done/` und slice-434 auf `main` liegt und der
Nutzer den Bau freigibt; nicht neben slice-561, aber neben slice-635. Eine Nachschau ist nicht nötig, wenn die Wortlaute
unverändert übernommen werden.
