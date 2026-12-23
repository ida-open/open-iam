# Review-Report: Übernahme von ADR-0200 und ADR-0205, Lastenheft 0.126.0, offene Aufträge — 2026-12-23

**Review-Art:** Design — Übernahme angenommener Entscheidungen in Lastenheft und Spezifikation.

**Gegenstand:** auf dem Zweig `plan-start` `e2dd5603d`
([ADR-0200](../plan/adr/0200-uebernahme-beendet-die-loeschfreigabe.md) gegen den Entwurf in `02d4cef59`), `03726ab3b`
(Lastenheft 0.126.0) und `e74bf090e`
([ADR-0205](../plan/adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md), beide gegen den Entwurf in
`a1feee8be`) sowie `cef9bee51` (`OrderSummary`, bisher ohne Review).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs), beide ADRs
- SPEC-119 Nr. 3, SPEC-210, SPEC-348, SPEC-674 Nr. 3, SPEC-675, SPEC-677, SPEC-678, SPEC-679, SPEC-682

**Vorgehen:** Ein Skript hat die Sätze und Fälle beider Entwürfe in der Spezifikation gesucht und umgekehrt; die Reste
sind von Hand gelesen. Buchstabe j) und das neue Kriterium sind nach Angleichen von Umbruch und Verweispfad byteweise
verglichen. Abläufe sind am Text hergeleitet, nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | „Die Zähler zeigen die gezählten Versuche und lesenden Wiederholungen des Auftrags insgesamt“ stimmt nach `RESUME` nicht: Der Übergang `QUARANTINED → RECONCILING` setzt beide zurück | SPEC-119 Nr. 3 | `spec/specification.md` · SPEC-675 Nr. 5 | nein, Review | Lesart |
| F-2 | LOW | Die Leseregel sagt nichts zu `PENDING`, `IN_PROGRESS` und `RECONCILING`, formuliert Belegung und Zulassung aber als Gegenwart. Während einer Übernahme stammen die Werte noch vom letzten Ausgang | SPEC-674 Nr. 3, SPEC-677 Nr. 9 e) | `spec/specification.md` · SPEC-675 Nr. 5 | nein, Review | Lesart |
| F-3 | LOW | `PRV-CT-70`: „der dritte allein `readRetries` über 0“ lässt sich als „nur der dritte“ lesen. Dann widerspräche es dem zweiten Auftrag, der nach seinem Fehlversuch auch einen Zähler über 0 trägt. Erster, zweiter und fünfter haben kein Orakel für die Zähler | SPEC-682 Nr. 1 | `spec/specification.md` · `PRV-CT-70` | ja, Testfall | Orakel |
| F-4 | LOW | b) sagt ohne Ausnahme, dass Port- und Connector-Verträge unverändert bleiben; Out-of-Scope nennt jetzt eine. Kein Widerspruch, aber der Umkehrschluss liegt nahe | [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) b), j) | `spec/lastenheft.md` | nein, Operator | Lesart |

Keiner blockiert.

## Wortlaut

**F-1 und F-2,** in SPEC-675 Nr. 5 statt des Satzes „Die Zähler zeigen …“:

> In `PENDING`, `IN_PROGRESS` und `RECONCILING` stammen `code`, `reasonCode` und `waitingSince` vom letzten Ausgang und
> können überholt sein; ohne früheren Ausgang sind sie leer. Die Zähler zeigen die gezählten Versuche und lesenden
> Wiederholungen seit der letzten Wiederaufnahme aus `QUARANTINED` (SPEC-119 Nr. 3), ohne eine seit dem Entstehen des
> Auftrags, nicht die des letzten Ausgangs.

**F-3,** in `PRV-CT-70` statt „allein die beiden ersten tragen `waitingSince`, … allein `attempts` über 0“:

> `waitingSince` tragen nur die beiden ersten; beim ersten und fünften sind beide Zähler 0, beim zweiten zählt der
> frühere Fehlversuch weiter, beim dritten ist `readRetries` über 0 und `attempts` 0, beim vierten `attempts` über 0 und
> `readRetries` 0

**F-4,** beide Sätze legt der Operator frei:

> b): Vorhandene Port- und Connector-Verträge, öffentliche Signaturen und die Signatur-Baseline bleiben unverändert,
> außer für den bestätigten Entzug nach j).

> „Negative (Portgrenze und Kundenlogik)“: … ohne Änderung der vorhandenen Port-Verträge, zugehörigen Vertragsprüfungen
> und Signatur-Baseline, außer für den bestätigten Entzug nach j).

## Antworten auf die gestellten Fragen

- **`e2dd5603d`, inhaltsgleich?** Ja. Es fehlt keine Regel und kein Fall. Neu sind Rückverfolgbarkeit, Sicherheitstests,
  Bedrohungen und Historie, wie in der ADR vorgesehen.
- **`03726ab3b`:** j) und das Kriterium sind wortgleich. Die zehn Ausnahmen stehen an den genannten Stellen. Sonst
  ändert sich nur Version, Umbruch und Historie. Der Text verweist allein auf Kennungen des Lastenhefts. „Negative
  (widersprechende Fremdmerkmale)“ bleibt zu Recht ohne Ausnahme: j) verbietet dort jedes Schreiben.
- **Offene Frage, Widerspruch?** Nein. Beide Stellen handeln von der Klassifikation; das Kriterium sagt es selbst
  („Wenn: die Klassifikation bereitgestellt … wird“). Die Einstufung braucht für j) keinen neuen Vertrag, erst die
  Ausführung des Entzugs. Den Vertrag dafür trägt j). Eine Klarstellung lohnt sich dennoch (F-4).
- **`e74bf090e`, inhaltsgleich?** Ja. Die Ergänzungen tragen:
  - `SEC-536` und `SEC-537` gehören zu `THR-514` und `THR-515` und nennen vorhandene Fälle.
  - Dieselbe Person bei der Löschfreigabe: SPEC-348 Nr. 8 und 13, `ActorRecord`, Speicherort, Ende und
    `FOUR_EYES_VIOLATION` stimmen überein. Eine neue Löschfreigabe beendet die Bestätigung; die Prüfung ist so nicht
    durch die Reihenfolge zu umgehen.
  - Leere `targetIdentity` bei `confirmedState`: nötig. Die erwartete Kennung wiche sonst immer ab.
  - Rückverfolgbarkeit: `PRV-CT-190` und `-191` gehören zu Teil A und fehlen bei der Klassifikation zu Recht.
  - `PRV-CT-164` bis `-166` und `-173`: Die Eingrenzung auf Klassen, deren Kennung das Ziel vergibt, ist nötig. Für die
    anderen gibt es keinen Ersatzbefund, und `releaseOwnership` ist dort `CAPABILITY_MISSING`.
- **`cef9bee51`, Leseregel:** Die Reihenfolge stimmt. `QUARANTINED` und `HELD` entstehen nur, wenn eine Übernahme anders
  endet; `waitingSince` ist dort leer. Belegung und Zulassung schließen einander aus. In `RETRYABLE` ist jede Ursache
  eindeutig, auch `BINDING_NOT_ACTIVE` und `PORT_NOT_CONFIGURED`. Für die übrigen Zustände fehlt ein Satz (F-2).
- **`PRV-CT-70`, fünf Aufträge:** Die Codes und Zähler folgen aus SPEC-677 Nr. 2 a) 6. und Nr. 9 b). Die Formulierung
  ist zu schärfen (F-3).
- **Vertraulichkeit:** `reasonCode` trägt nach SPEC-674 Nr. 3 keinen Wert aus dem Ziel; die Sicht verlangt weiter
  `READ`.

## Zusammenspiel

- **[ADR-0194](../plan/adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md):** Ersatzbefund und verlorene
  Kennung schließen einander je Klasse aus. Ein Umbenennungsbefund sperrt Anzeige und Bestätigung.
- **[ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md):** Nach einer bestätigten Abwesenheit gilt
  ein Objekt mit anderer Kennung als ein anderes; ein Befund entsteht nicht.
- **[ADR-0199](../plan/adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md):** Der bestätigte Entzug nimmt nur
  die Folge der Mehrdeutigkeit aus. Bei `DENIED` wartet er, bei `UNAVAILABLE` läuft er innerhalb der Frist als
  einschränkender Auftrag.
- **[ADR-0201](../plan/adr/0201-warten-auf-ein-belegtes-ziel.md):** Ein belegtes Ziel beendet die Bestätigung nicht. Die
  nächste Übernahme liest erneut und sendet nur beim bestätigten Stand.
- **[ADR-0200](../plan/adr/0200-uebernahme-beendet-die-loeschfreigabe.md) und
  [ADR-0205](../plan/adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md):** Endet die Löschfreigabe,
  entfällt ihr `ActorRecord` mit ihr; ohne Freigabe gibt es auch kein zu bestätigendes Löschen.

## Negativbefunde

- Kein neuer Text in Lastenheft oder Spezifikation nennt eine ADR oder einen Slice.
- `SEC-536`, `SEC-537`, `THR-514`, `THR-515` und die neuen Fälle sind je einmal vergeben.
- Beide ADRs ändern sich mit der Annahme nur in Status, Übernahmevermerk und Geschichte.

## Verdikt

**`cef9bee51` nach `main`:** ja, ohne weitere Nachschau. F-1 bis F-3 können in einem Folge-Commit kommen; F-4 braucht
die Freigabe des Operators.
