# Review-Report: slice-315 — 2026-12-22 (Review des Normpatches C3, Kontozuordnungen) <!-- d-check:ignore -->

**Review-Art:** Review eines Spezifikations-Entwurfs gegen Lastenheft, ADRs und die übrige Spezifikation
(MR-005, Modul 10). <!-- d-check:ignore -->

**Gegenstand:** `315-norm-c3.patch`, SHA-256 `d3fc55b12fb5e9a01de7895b5435d55ca423f61f5d60fa21ce904aab2e2b04a1`
(nachgerechnet), anwendbar auf C2. Der Patch ändert allein `spec/specification.md`.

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

- [R5-Bericht](2026-12-22-slice-315-normpatch-r5-nachschau.md) zu C1 und C2.
- Lastenheft 0.114.0, freigegeben (`0e79ced38` auf dem Hauptzweig):
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) a) und e),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b) und e),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- Spezifikation: SPEC-123 g), 125 g) bis i), 300 Nr. 4, 301 Nr. 5, 309 Nr. 8, 314 Nr. 1, 341 Nr. 1 und 10, 363 bis 366,
  452 Nr. 2 i).
- Code allein zu den zwei gemeldeten Lücken, Stand `50cb6187b` (Zweig slice-315). <!-- d-check:ignore -->
- Suchausdrücke: `AccountAdoption`, `iam_account_adoption`, „offene Zuordnung“, „bestätigte Zuordnung“, `accountRef`,
  „Suchwert“, `INVENTORY_ACTION`, „interne Kennung“, „rückrechenbar“; im Code `replayDeletion`, `applied`,
  `discardDeletedSource`, `participantRequired`.
- Keine Gates, keine Testläufe. Der Patch wurde nur in einer eigenen Kopie angewandt.

---

## Umsetzung des Lastenhefts

- **Umfang:** SPEC-363 Nr. 9 entfernt jede `AccountAdoption` der Identität, offen oder vollzogen, in jedem Ziel. Die
  reguläre Löschung und die nach einem Restore haben denselben Umfang. Das ist der Wortlaut von
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e) und
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- **Träger:** `IdentityRemovalParticipant` bei der regulären Löschung, `replayDeletion` nach einem Restore; stimmig mit
  SPEC-314 Nr. 1 und SPEC-341 Nr. 1 c).
- **Audit:** Die Ereignisse bleiben, wie
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e) und
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) a) verlangen.

## Liest noch jemand die Aufzeichnung?

Nein. Offene Zuordnungen lesen SPEC-309 Nr. 8 b), 363 Nr. 6, 364 Nr. 2 und 5, 365 Nr. 2 und 5 und 452 Nr. 2 i). Alle
fragen über die Identität, ihr Paar, ihren Auftrag oder das Konto. Paar und offener Auftrag entfallen mit der Löschung;
beim Konto gibt der wegfallende Satz es frei, und das ist gewollt. Eine vollzogene Zuordnung liest nur der Auftrag, dem
sie gilt. Die Eindeutigkeit je Konto (SPEC-366 Nr. 5) hindert eine neue Zuordnung danach nicht mehr.

## Darf `accountRef` im Audit bleiben?

`accountRef` ist ein mit einem Schlüssel des Mandanten gebildeter Wert aus der externen Kennung des Kontos (SPEC-364
Nr. 5). Bei `REPLACED` ist er Pflicht (SPEC-365 Nr. 5 f)), bei `ASSIGNED` möglich (SPEC-366 Nr. 3 e)).
Denselben Wert trägt `DRIFT_REPORTED` bei `ACCOUNT_MISSING`, `ACCOUNT_REPLACED` und `ADMINISTRATIVE_RIGHTS` (SPEC-123
g)); für die ersten beiden ist das im Zweig schon
gebaut (`OrderWriter.kt`, `accountReplaced` und `accountMissing`).

- **Gegen** [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) **e): trägt.** Verlangt
  sind „nur Kennungen, keine Klartext-Personendaten“. Der Wert ist kein Klartext.
- **Gegen** [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)
  **„die allein interne Kennungen tragen“: trägt nicht sicher.** Das Lastenheft bestimmt „interne Kennung“ nicht. Es
  stellt sie den externen Kennungen
  gegenüber, zu denen die „Kennung im Zielsystem“ zählt, und aus ihr ist der Wert abgeleitet. Für solche Werte hat es
  ein eigenes Wort: „nicht rückrechenbar“, beim Sperrvermerk und beim Einschränkungsprotokoll
  ([LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore)). Wer den Schlüssel hat, kann
  außerdem prüfen, ob ein bekanntes Konto gemeint ist.

**Frage an den Operator:** Darf im Audit nach dem Löschen einer Person der mit Schlüssel gebildete Wert ihres Kontos
stehen bleiben?

| Option | Folge |
|---|---|
| **A (Empfehlung):** ja; das Lastenheft ergänzt „interne Kennungen und einen nicht rückrechenbaren Suchwert des Kontos“ | Das Audit belegt weiter, welches Konto abgelöst wurde. Die Spezifikation bleibt. Der Datenschutzbeauftragte bestätigt es mit. |
| **B:** nein; `ASSIGNED` und `REPLACED` tragen statt des Werts die Objekt-Kennung des `account` | Das Lastenheft bleibt. SPEC-365 Nr. 5 f) und SPEC-366 Nr. 3 ändern sich. Nach dem Löschen lässt sich das Konto im Ziel nicht mehr aus dem Audit nachweisen. |
| **C:** nein; beide tragen allein Ziel und Identität | Wie B, einfacher, aber mehrere Ablösungen derselben Identität sind nicht unterscheidbar. |

Die Antwort gilt für beide Ereignisarten; bei B und C ändert sich auch SPEC-123 g). Ereignisse sind unveränderlich. Die
Antwort muss deshalb vorliegen, bevor eine Installation mit echten Personendaten solche Ereignisse schreibt.

## Die zwei gemeldeten Codelücken

1. **`replayDeletion` kehrt bei anderen Quellobjekten vor `removePairs` zurück: richtig beschrieben.** Paar und
   `AccountCreation` bleiben dann stehen. Heute entstehen Aufträge allein für Identitäten; der Fall tritt mit dem
   gebauten Umfang nicht ein.
2. **Der reguläre Löschbefehl bereinigt Aufträge nicht: Ergebnis richtig, Grund ungenau.** Der Löschbefehl ruft
   `applied`, nicht `apply`. Der Provisionierungs-Teilnehmer überschreibt `applied` und leitet dort nur fortbestehende
   Identitäten neu ab. Für einen teilnehmerpflichtigen Typ kommt es nicht so weit: `ObjectComponent.delete` weist ihn
   mit `POLICY_UNAVAILABLE` ab. `removing` und eine Umsetzung von `IdentityRemovalParticipant` fehlen im Code.

Zwei weitere Abweichungen von C1 stehen in `discardDeletedSource` (C3-3).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| C3-1 | MEDIUM | `INVENTORY_ACTION` trägt `accountRef`, bei `REPLACED` als Pflicht; `DRIFT_REPORTED` trägt ihn ebenso. Ob das eine „interne Kennung“ ist, entscheidet das Lastenheft nicht, und die Spezifikation nennt ihre Lesart nicht. Szenario: Eine Person wird gelöscht; wer den Schlüssel des Mandanten hat, erkennt ihr Konto im Audit wieder. Vorbestehend, durch 0.114.0 sichtbar geworden; Frage an den Operator. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „allein interne Kennungen“ | `spec/specification.md` · SPEC-123 g), SPEC-365 Nr. 5 f), SPEC-366 Nr. 3 b) und e) | nein, `BES-E2E-055` prüft nur „keine externe Kennung“ | Lesart nicht ausgewiesen |
| C3-2 | MEDIUM | `BES-E2E-055` verlangt, dass der Bericht „vor der Zuordnung zu L“ keine externe Kennung der Konten von I enthält. Vor dieser Zuordnung liegt im selben Lauf eine neue Bestandsaufnahme, und sie führt K mit seiner Kennung, weil K im Ziel weiter besteht. Läuft der Scanner danach, ist der Fall bei richtigem Verhalten rot. | [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a), SPEC-363 Nr. 1 | `spec/specification.md` · `BES-E2E-055` | ja | Erwartung ohne eindeutigen Zeitpunkt |
| C3-3 | MEDIUM | `discardDeletedSource` lässt Aufträge in `VERIFIED` und `DISCARDED` unverändert und erhöht `leaseVersion` nicht. Szenario: Nach Restore und erneuter Löschung stehen Abgleichswert und externe Kennung der Person weiter in ihrem erfolgreichen Auftrag. Codelücke zu C1, in der Meldung nicht genannt. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „in Aufträgen jedes Zustands“, SPEC-125 e) (4) | `OrderWriter.kt` · `discardDeletedSource` | ja | Umfang der Löschung unvollständig |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel in allen hinzugefügten Zeilen | geprüft, ohne Befund |
| Zeilenlänge neuer Prosazeilen (120 Zeichen) | geprüft, ohne Befund |
| Herleitung aus Codestand oder Umbauaufwand | geprüft, ohne Befund |
| SPEC-125 g) und h), 300 Nr. 4, 301 Nr. 5 b), 363 Nr. 9 untereinander | geprüft, ohne Befund |
| Gleichzeitiges Löschen und Zuordnen (SPEC-366 Nr. 9) | geprüft, ohne Befund, Prüfform vorhanden |
| Übriger Code und Tests des Slice | nicht geprüft, nicht Gegenstand |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Lesart nicht ausgewiesen · Erwartung ohne eindeutigen Zeitpunkt · Umfang der Löschung
unvollständig

## Verdikt

**C3:** nicht blockiert, einbaufähig nach C2. C3 führt `accountRef` nicht ein und ändert ihn nicht.

**Übergabe:** C3-1 als Frage an den Operator, C3-2 an den Verfasser, C3-3 und die Berichtigung zur zweiten Lücke an den
Implementer. Der Report ersetzt keine Verifikation.
