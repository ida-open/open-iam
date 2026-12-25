# Review-Report: Planreview slice-644 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-644 auf `main` `2e2a37650`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-057 (`SEC-53` (n) bis (p)), SPEC-401 Nr. 4, SPEC-402 Nr. 7 e) und f);
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md); `AGENTS.md` (Hard Rules).

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf; dass die Fälle am heutigen Code grün sind, ist aus dem Code
geschlossen, nicht beobachtet.

**Schon gebaut:** der ganze Hauptcode. Außerhalb von `ObjectChanged.v2` wertet `ProcessCommandStep` die Felder am Stand
beim Schritt aus und vereinigt allein Instanz, gelesene Felder und Resultate der genommenen `BRANCH`.
`ProcessWaitingSteps` vereinigt die Urheber des verbrauchten Ereignisses. Ein Fall zu (n), (o) oder (p) besteht nicht.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Plan nennt den Auslöser nicht. SEC-53 verlangt für (n) bis (p) `RelationChanged.v2` aus Vs Handlung. Die vorhandenen Pakete der Klasse lösen meist mit `ObjectChanged.v2` aus. Dort greift die Standwahl: Die Regel scheitert auf der Ereignisgrundlage weiter an der 0, und N1 wird aus einem anderen Grund rot. In N3 darf der Prozess außerdem nicht auf die Art auslösen, die er selbst anlegt. | SPEC-057, SPEC-401 Nr. 4 | Plan §3, Matrix | ja — N1, N3 | Aufbau trifft den Satz nicht |
| F-2 | MEDIUM | Der Teilfall „nach dem ersten gescheiterten Versuch“ ist mit der Fixture nicht herstellbar. Ihre Uhr steht; der zweite Versuch ist erst nach dem Backoff fällig, `drain` endet vorher. Für N5 fehlt der Lauf der Ereignisverarbeitung, für N1 ein Zahlenattribut an der Identität. | SPEC-462 Nr. 7, SPEC-166 | `ProzessUrheberFixture.kt` · „Die Uhr steht“ | ja — N1, N3, N5 | Aufbau unvollständig |
| F-3 | LOW | „`result` im Feld“ hängt an slice-312, der auf slice-303 wartet, also sicher nicht vor diesem Slice fertig ist. Der Plan überlässt die Übergabe dem Start-Commit; zugleich verlangt die DoD jede genannte Mutation. Besser jetzt übergeben. | Plan §4 | Plan §2, §3, §4 | ja — `git grep` | Übergabe offen |

## Wortlaute

**§2, Liefer-Punkt:**

> - [ ] **Szenarien:** `SEC-53` (n), (o) und (p) laufen mit ihren Gegenproben in `make e2e-embedded`, ausgenommen
>       „`result` im Feld“ (slice-312); jede übrige dort genannte Mutation wird rot.

**§3, über der Matrix einfügen:**

> **Gemeinsamer Aufbau:** Auslöser ist `RelationChanged.v2` mit `CREATED` zu `urheber_mitglied_person`: V hängt den
> Eintrag an die Identität von U, alles andere legt X an. Der zweite Schritt ist `ASSIGN_ROLE` für diese Identität. So
> greift die Standwahl nicht, und keine Handlung von U löst den Prozess aus. Die Beziehung in N3 ist
> `urheber_mitglied_einheit`. „Nach dem ersten Versuch“ heißt: Die Instanz steht mit einem gezählten Versuch auf
> `RUNNING`, U handelt, dann rückt die Uhr über das Backoff.

**§3, Matrix:** N1 bis N3 und N5 ersetzen

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| N1 | (n): Regel des ersten Schritts teilt über den Pfad durch ein Zahlenattribut der Identität von U mit dem Wert 0; U setzt es vor bzw. nach dem ersten gescheiterten Versuch auf 1; kein Schritt verwendet das Resultat | U trägt die Rolle, `origin_causes` der Zuweisung nennt V und nicht U; im zweiten Lauf vorher `RUNNING` mit einem Versuch | E2E | jedes Regelresultat zählt |
| N2 | N1 mit einem `BRANCH` über das Resultat | `OWN_ADVANTAGE_REJECTED`, keine Rolle, `FAILED` | E2E | Regelresultat am `BRANCH` ohne Urheber |
| N3 | (o): erster Schritt legt mit `CREATE_RELATION` die Beziehung zur Einheit aus `ziel` an (`max` 1, kein Vorteil für U); U entfernt die bestehende vor bzw. nach dem ersten gescheiterten Versuch | Beziehung besteht, U trägt die Rolle, `origin_causes` nennt V und nicht U; im zweiten Lauf vorher `RUNNING` mit einem Versuch | E2E | geprüfte Kantenmenge eines früheren Schritts zählt |
| N5 | (p): erster Schritt wartet mit `WAIT_FOR_EVENT` auf `ObjectChanged.v2`, `UPDATED`; U ändert mit der Korrelation von V ein Objekt, das kein Schritt liest | vorher `RUNNING` am Warteschritt; danach `OWN_ADVANTAGE_REJECTED`, `causes` der Instanz nennen V und U | E2E | Urheber des konsumierten Ereignisses werden nicht vereinigt |

**§3, Dateitabelle:** erste Zeile ersetzen

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (neue Testklasse mit eigener Datenbank) | neu | Zellen N1 bis N6 |
| ebenda `ProzessUrheberFixture.kt` | update | verstellbare Uhr und Ereignislauf wie `ProzessRechteFixture`, Zahlenattribut an `UrheberIdentitaet`, Lesen von `origin_causes` |

**§3, Satztabelle:** Zeile „Teilfall `result` im Feld“ ersetzen

| Satz | Ausgang |
|---|---|
| Teilfall „`result` im Feld“ in (n) | Ausnahme: slice-312, Zelle R-2 |

**§4, Start:**

> slice-566 liegt in `done/`. Kein Slice in `in-progress/` nennt in §3 `ProzessUrheberFixture.kt`. Weitere Vorgänger
> gibt es nicht. Der Nutzer gibt den Bau frei.

**§6:** Risiko streichen; der Teilfall hat mit slice-312 einen Träger.

**slice-312, Tabelle in §3, neue Zelle:**

| Zelle | Aufbau | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| R-2 `SEC-53` (n), Feld | Aufbau von N1 aus slice-644; ein Feld des zweiten Schritts liest das Regelresultat mit `result` | `OWN_ADVANTAGE_REJECTED`, keine Rolle; mit X statt U trägt U die Rolle | E2E | `result` im Feld ohne Urheber |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| N4, N6 | geprüft gegen SEC-53 (o) und (p), ohne Befund |
| slice-737 P4 | gleicher Weg über `WAIT_FOR_EVENT`, aber für `POL-E2E-033` an einer Beziehung; keine Dopplung |
| Laufende Zweige | keiner ändert `ProzessUrheberFixture.kt`; gemeinsam sind `harness/sensors/durchstich.md`, die Matrix und Stempel |
| Größe | 2 bis 3 Kotlin-Dateien, ein Lauf |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Aufbau trifft den Satz nicht · Aufbau unvollständig · Übergabe offen

## Verdikt

**Baubar:** ja, sofort, sobald F-1 und F-2 eingearbeitet sind und der Nutzer den Bau freigibt. Eine Nachschau ist nicht
nötig, wenn die Wortlaute unverändert übernommen werden.
