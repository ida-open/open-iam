# Review-Report: Übernahme von ADR-0199 und ADR-0201 — 2026-12-23

**Review-Art:** Design — Übernahme angenommener Entscheidungen in Spezifikation und Sicht.

**Gegenstand:** auf dem Zweig `plan-start` `7b7a7d892` (Korrekturen zu
[ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) bis
[ADR-0198](../plan/adr/0198-zielbindung-ohne-ressourcenklassen.md)), `96abeb739`
([ADR-0199](../plan/adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md) gegen den Entwurf in `bfd474c3e`) und
`d864ad5e3` ([ADR-0201](../plan/adr/0201-warten-auf-ein-belegtes-ziel.md) gegen den Entwurf in `9694ea987`). Dazu eine
vorgeschlagene Präzisierung zum `DeferredConnector`, noch nicht in der Spezifikation.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), beide ADRs, dazu
  [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) und
  [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md)
- SPEC-202 Nr. 6, SPEC-428, SPEC-674 Nr. 3, SPEC-676 Nr. 3, SPEC-677 Nr. 2, 4, 7, 8, 9, SPEC-678 Nr. 1 und 2,
  SPEC-679 Nr. 2 und 3, SPEC-682, Fehlercodes, Bedrohungsregister, `ARC-222`, `ARC-223`
- Vorbericht zu `68229fe77`, Befunde F-1 bis F-3

**Vorgehen:** Ein Skript hat jeden Satz und jede Fallzeile beider Entwürfe in Spezifikation und Sicht gesucht und
umgekehrt jeden neuen Satz im Entwurf. Die Reste sind von Hand gelesen. Abläufe sind am Text hergeleitet, nichts ist
ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | INFO | Die Zeile `INSTALLATION_CONFIGURATION_INVALID` nennt jetzt `outageLimit`, in der Spalte der Anforderungen fehlt [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung). Blockiert nicht; beim nächsten Anfassen ergänzen | SPEC-674 Nr. 3 g) | `spec/specification.md` · Fehlercodes | nein, Review | Folgestelle |

## Antworten auf die gestellten Fragen

- **`7b7a7d892`:** F-1 bis F-3 des Vorberichts sind behoben. Die Ausnahme in SPEC-677 Nr. 7 a) ist nötig: Dort stand
  „auch nicht nach e)“ und hätte Nr. 4 widersprochen. Sie verweist auf Nr. 4 und wiederholt die Bedingung nicht. Die
  betroffenen ADRs vermerken die Abweichung.
- **`96abeb739`, inhaltsgleich?** Ja. Es fehlt keine Regel und kein Fall des Entwurfs. Die Ergänzungen tragen:
  - `INSTALLATION_CONFIGURATION_INVALID` folgt aus SPEC-674 Nr. 3 g).
  - SPEC-202 Nr. 6: „Der Betreiber der Installation ist keine Rolle …“ stellt den Bezug richtig, der Sinn bleibt.
  - `TB-124`, `DF-136` und `THR-516` passen zusammen und zur Sicht. Die Grenze liegt an `ConnectorAdmission`, die
    Maßnahme nennt die Pflicht des Betreibers. `SEC-535` verweist auf `PRV-CT-181` bis `-183`.
  - `ARC-222` und `ARC-223` nennen weder ADR noch Slice und stellen keine eigene Anforderung auf.
  - Rückverfolgbarkeit: `PRV-CT-181` belegt auch Mandantentrennung und Audit; richtig.
- **`d864ad5e3`, inhaltsgleich?** Ja, mit den beiden genannten Abweichungen in der Form:
  - Die Zelle „`RETRYABLE`, kein Zähler steigt; außer für `iam` gilt e)“ ist eindeutig. e) beginnt selbst mit „außer für
    `iam`“ und setzt `RETRYABLE` ohne Zähler voraus, schließt also an die erste Hälfte an.
  - `PTC-CT-27` ist vollständig verteilt. Jeder Auslöser steht im Fall, jede Folge im Orakel, auch die Ausnahme für
    Ziele, die die Belegung erst beim Schreiben melden.

## Präzisierung: `DeferredConnector` ohne `ConnectorAdmission`

**Der vorgeschlagene Wortlaut für SPEC-678 Nr. 1 und `PRV-CT-183` stimmt** und kann so übernommen werden.

- **Präzisierung, keine Änderung:** Die Entscheidung schließt `DeferredConnector` für `iam` aus. Für andere Fachdomänen
  verlangt sie ihn bei umgesetztem Vertrag und lässt `create` erst nach `ADMITTED` zu; ohne Vertrag gibt es diese
  Antwort nie. Was dann gilt, sagt sie nicht. Der Satz schließt diese Lücke und nimmt nichts Zugesagtes zurück.
- **Code:** `PORT_NOT_CONFIGURED` heißt, dass ein nötiger Vertrag fehlt, und nennt ihn; hier `ConnectorAdmission`.
  SPEC-428 Nr. 3 a) prüft die Bindungen ohne Verbindungsversuch, passend zu „ohne `create` aufzurufen“.
- **`iam`:** Kein Widerspruch zu SPEC-674 Nr. 3 g): Dort ist auch eine Umsetzung für `iam` abgewiesen. Beide Wege sind
  damit zu, wie entschieden.
- **Dazu, nicht blockierend:** ein Vermerk in der ADR bei „Mit der Annahme … übernommen“ und die Mutation „Ein
  `DeferredConnector` ohne umgesetzten Vertrag wird angenommen“, rot in `PRV-CT-183`.

## Zusammenspiel

- **SPEC-674 Nr. 3:** `lockId` und `waitingSince` schließen einander aus. Wartet ein Auftrag auf ein belegtes Ziel und
  wird der Connector dann gesperrt, endet die Übernahme anders, und `waitingSince` wird leer.
- **SPEC-677 Nr. 9 und SPEC-678 Nr. 1:** `STOPPED` nach `STOP` folgt der abweisenden Prüfung, also auch der Zulassung;
  `STOPPED` ohne `STOP` folgt Nr. 9 e). Die Sperre im Ziel gibt der Connector auch dann frei, wenn die Frage in
  `beforeWrite` mit `STOP` endet.
- **SPEC-677 Nr. 2 a):** Die Zulassung steht hinter der Prüfung der Version und vor den Prüfungen je Klasse. Mit
  [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) und
  [ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) gibt es keine zwei Antworten für
  denselben Fall.
- **[ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md):** `confirmAbsence` ruft den Connector nicht
  auf und braucht keine Zulassung; das Lesen danach braucht sie.
- **[ADR-0198](../plan/adr/0198-zielbindung-ohne-ressourcenklassen.md):** Eine Bindung ohne Klassen hat keine Umsetzung
  und löst keine Frage aus.
- **SPEC-679 Nr. 2 und 3:** Die neuen Vorgänge und Felder stehen nebeneinander. `cause` ist je Vorgang einmal bestimmt.
- **SPEC-676 Nr. 3:** Die Meldung bei `QUARANTINED` und die bei einer abgewiesenen Zulassung überschneiden sich nicht,
  weil jene Abweisung nie nach `QUARANTINED` führt.

## Negativbefunde

- `SPEC-1003`, `SPEC-1004`, `SEC-535`, `THR-516`, `TB-124` und `DF-136` sind in der Spezifikation je einmal vergeben.
- Kein neuer Text in Spezifikation oder Sicht nennt eine ADR oder einen Slice.

## Verdikt

**`d864ad5e3` nach `main`:** ja, ohne weitere Nachschau. Die Präzisierung kann in einem Folge-Commit kommen.
