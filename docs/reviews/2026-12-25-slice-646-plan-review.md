# Review-Report: Planreview slice-646 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-646 auf `main` `542b907ef`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-466 (`REG-E2E-005`, `-006`), SPEC-460 Nr. 10, SPEC-461 Nr. 2 bis 4;
[ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md); `AGENTS.md`.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf; dass F1 bis F3 am heutigen Code grün sind, ist aus dem Code
geschlossen.

**Schon gebaut:** der Hauptcode zu F1 bis F5 und F7. F4 und F5 laufen in `make e2e-embedded`, ohne die Kennung des
Szenarios
(`ValidierungDurchstichTest`, erster Fall). Zu F7 gibt es einen Einheitsfall, zu F1 bis F3 keinen Durchstich. Das
Löschen einer Identität (F6) weist der Objektport heute immer ab.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | F4 und F5 sind gebaut: zwei Regeln aus zwei Paketen in fester Folge, kein anderer geänderter Datensatz, abgewiesene Beziehung. Der Plan legt sie neu an. Es fehlt allein `@spec REG-E2E-006`. | SPEC-466 | `ValidierungDurchstichTest.kt` · „Validierungen weisen Objekt- und Beziehungsbefehle ab“ | ja — `git grep` | Plan hinter dem Bestand |
| F-2 | MEDIUM | Die Startbedingung zu slice-303 hält den Slice grundlos auf: `REJECT` und `DECIDE` sind angebunden. | — | Plan §4 | ja — `git grep` | Unnötige Bedingung |
| F-3 | LOW | „Nach dem Ersatzwert“ legt kein Ergebnis fest. Ein einziger Ersatzwert, der dasselbe ergibt wie das Fehlen, macht die Zelle nie rot. | SPEC-460 Nr. 10 c) | Plan §3 · F1 bis F3 | ja — F1 bis F3 | Orakel offen |
| F-4 | MEDIUM | F6 ist nicht herstellbar. Das Ziel von `identity_manager` ist eine Identität, und `ObjectComponent.delete` weist einen teilnehmerpflichtigen Typ mit `POLICY_UNAVAILABLE` ab. Das produktive Löschen bindet erst slice-460 in `wave-005-iam`. Ein Ersatztyp hilft nicht: `removedWithTarget` ist allein an zwei Relationen zu `identity` zulässig. Das Risiko in §6 nennt nur die Relation; sie besteht. | SPEC-125, SPEC-253 Nr. 12 | `ObjectComponent.kt` · „if (deletion.participantRequired)“; Plan §3 · F6 | ja — F6 | Aufbau nicht herstellbar |

## Wortlaute

**§1, Ziel,** danach einfügen:

> **Ist:** F4 und F5 laufen in `ValidierungDurchstichTest`; sie erhalten die Kennung des Szenarios. F1 bis F3 und F7
> sind
> neu.

**§1, Ausschlüsse, neu:**

> - Kein Löschen der Vorgesetzten (F6) — slice-460 in `wave-005-iam`; bis dahin weist der Objektport das Löschen einer
>   Identität ab. `REG-E2E-006` ist erst mit ihm vollständig belegt.

**§2, Liefer-Punkt „Validierungen“:** „`REG-E2E-006` läuft grün, ausgenommen das Löschen (slice-460)“.

**§3, Matrix:** ersetzen, F6 streichen

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| F1 | 005: `REJECT` am Typ `identity`, `when` vergleicht ein nicht gesetztes Attribut mit `a`; dasselbe mit `coalesce` auf `a` und auf `b` | abgewiesen; abgewiesen; angenommen | E2E | fehlender Wert gilt als falsch; `coalesce` liefert den fehlenden |
| F2 | 005: `DECIDE` mit denselben drei Bedingungen, danach `BRANCH` mit je einem Befehl | `otherwise`; `then`; `otherwise`; die Instanz endet ohne gescheiterten Versuch | E2E | fehlender Wert gilt als Fehler oder als wahr |
| F3 | 005: `SET_CALCULATED_ATTRIBUTE` aus einem Attribut am Ende eines Pfads: Beziehung besteht, dann entfernt; dasselbe mit `coalesce`; `if` mit wahrer Bedingung und fehlendem Wert im anderen Zweig | Wert, danach nicht gesetzt; Ersatzwert; nicht gesetzt | E2E | alter Wert bleibt; nur der gewählte Zweig zählt |
| F4, F5 | 006: zwei zutreffende Validierungen; Relation gegen eine Validierung der Quelle | wie gebaut; Tag `REG-E2E-006` | E2E, Bestand | erste beendet die Prüfung; Folge der Pakete; Relationsweg prüft nicht |
| F7 | 006: Übergabe mit `REJECT` auf den verwalteten Typ `role` | `RULE_PACKAGE_REJECTED` mit Regelkennung, kein Stand gespeichert | E2E | Paketprüfung lässt es zu |

**§3, Dateitabelle:** erste Zeile ersetzen

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (eine neue Testklasse auf `MutationRightsFixture`) | neu | F1 bis F3, F7 |
| ebenda `ValidierungDurchstichTest.kt` | update | F4, F5: Tag am ersten Fall |

**§3, Satztabelle:** `REG-E2E-006`: „F4, F5, F7; Löschen des Ziels: Ausnahme, slice-460“;
[ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md)
und DoD ebenso ohne F6.

**slice-460, neue Zelle:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| RV-1 `REG-E2E-006`, Löschen | Identität mit Vorgesetzter; danach wird eine Validierung aktiv, die eine Vorgesetzte verlangt; die Vorgesetzte wird gelöscht; Gegenprobe: eine Änderung der Identität danach | Löschen gelingt, Relation entfernt, `evaluations` ohne Validierung; Gegenprobe `VALIDATION_RULE_REJECTED` | E2E | Validierung hält das Löschen auf |

**§3, Größe:** „2 Kotlin-Dateien“.

**§4, Start:**

> Keine offene Bedingung; slice-302 liegt in `done/`, `DECIDE` ist angebunden. Der Nutzer gibt den Bau frei. Der Slice
> ändert `MutationRightsFixture.kt` nicht; braucht er es doch, stimmt er sich mit slice-737 ab.

**§1, zweiter Ausschluss:** „das nicht auf `REJECT` und `DECIDE` warten muss“ ersetzen durch „eigene Szenarien, eigener
Aufbau“.

**§6:** Risiko ersetzen durch „`REG-E2E-006` bleibt bis slice-460 unvollständig — **Ausgang:** weiter offen, slice-460“.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Satztabelle, Abgrenzung zu slice-512 und slice-706 | stimmt |
| slice-645 | eigene Klassen, keine Berührung außer Matrix und Sensor-Beschreibung |
| Laufende Zweige | slice-296, slice-742 und slice-775 ändern `MutationRightsFixture.kt`; dieser Slice liest es nur |
| Rückführung „zu groß“ | nicht zu erwarten |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Plan hinter dem Bestand · Unnötige Bedingung · Orakel offen · Aufbau nicht
herstellbar

## Verdikt

**Baubar:** ja, sofort, sobald F-1, F-2 und F-4 eingearbeitet sind und der Nutzer den Bau freigibt.
Eine Nachschau ist nicht
nötig, wenn die Wortlaute unverändert übernommen werden.
