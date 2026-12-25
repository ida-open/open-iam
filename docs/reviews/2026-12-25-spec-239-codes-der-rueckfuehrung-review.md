# Review-Report: Codes der Rückführung (SPEC-237, SPEC-239) — 2026-12-25

**Review-Art:** Design — Änderung der Spezifikation gegen Lastenheft, übrige Spezifikation und Architektur-Sicht.

**Gegenstand:** Patch `s-279-codes.patch` (SHA-256 beginnt mit `1178d206`) auf `main` `2e2a37650`; Vorarbeit zu
slice-279, noch nicht committet.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Begründung des Verfassers und das Planreview zu slice-279 vom selben Tag
- SPEC-119, SPEC-125, SPEC-126, SPEC-236, SPEC-237, SPEC-239, SPEC-240, SPEC-241, SPEC-242, SPEC-383, SPEC-443 Nr. 4,
  SPEC-484, Codetabellen; ARC-061
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md); Pläne slice-664, slice-665, slice-740
- `AGENTS.md` (Hard Rules)

**Verfahren:** gelesen und im Hauptquelltext gesucht. `make docs-check` lief in einer Wegwerfkopie mit dem Patch: Exit
0, 0 Befunde. Kein Test, kein `make gates`. Die Ersatzwortlaute stehen im Nachtrag.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der neue Absatz verbietet `reidentify` das Öffnen unter einem widerrufenen oder kompromittierten Schlüssel ohne Ausnahme. Der Lauf `REKEY_VAULT` muss genau das tun, und slice-740 plant ihn über dieselbe Funktion. Nach dem Wortlaut gebaut, siegelt der Lauf solche Einträge nie um, und die Rückführung bleibt dauerhaft aus. | SPEC-236 Nr. 3 b), SPEC-241 Nr. 2 b); [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) | Patch, SPEC-237 Nr. 5 · „ruft `reidentify` `open` nicht“ | ja — slice-740 Zelle C4 | Ausnahme im Satz verloren |
| F-2 | LOW | Nr. 4 a) sagt, `decide` weise wegen eines gelöschten Objekts nicht ab. Wer die Freigabeberechtigung allein am Objekt hat, erhält nach dem Löschen aber `ACCESS_DENIED`. Nr. 4 c) nennt für `execute` nur das Leserecht, nicht die Berechtigung zur Anforderung. | SPEC-126, SPEC-383 (`O`, nicht vorhandene Kennung) | Patch, SPEC-239 Nr. 4 a) und c) | ja — Fall mit Recht allein am Objekt | Berechtigung auf Typebene unvollständig |
| F-3 | LOW | Die Freigabe kann das Löschen länger als 24 Stunden überdauern: Eine offene Anforderung lässt sich noch freigeben, und damit beginnt die Frist neu. Beim Höchstwert sind es bis zu 48 Stunden. Der Patch nennt keine Zahl, die Begründung nennt 24. | SPEC-239 Nr. 3 a), SPEC-247 | Patch, SPEC-239 Nr. 3 h) · „endet durch den Ablauf der Frist“ | ja — Lesen | Zusage ohne ihre Grenze |
| F-4 | LOW | SPEC-241 Nr. 3 sagt weiter, `reidentify` liefere vor, während und nach dem Lauf dieselben Ergebnisse. Bei widerrufenem oder kompromittiertem altem Schlüssel gilt das vor und während des Laufs nicht. | SPEC-237 Nr. 5 (neu), SPEC-236 Nr. 3 b) | SPEC-241 Nr. 3 | ja — Lesen | Zweite Stelle nicht nachgezogen |
| F-5 | LOW | Für die Provisionierung hat der neue Satz keinen Fall. slice-665 führt als Ursachen Provider, Tresor, Datenhaltung, Policy und „ein Schlüssel von mehreren“, nicht den widerrufenen oder kompromittierten Schlüssel. | SPEC-237 Nr. 5 (neu), SPEC-239 Nr. 2 c) | slice-665 §3, Achse „Ursache“ | ja — neuer Stand der Zelle T8 | Zusage ohne Fall |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Existenzaussagen | ohne Befund: Ohne uneingeschränkte Leseberechtigung für den Typ lautet die Antwort `ACCESS_DENIED`. Unbekannte `grantId` und fremder Anfordernder werden vor dem Bestehen des Objekts abgewiesen |
| Provisionierung, SPEC-239 Nr. 2 | ohne Widerspruch: Der Code führt nach c) und d), also Entzüge ohne Auflösung, danach Wiederholung; e) (1) bleibt auf fehlenden Eintrag und vernichteten Schlüssel beschränkt. Der Vorrang des dauerhaften Grunds entspricht e) (3) |
| Gebauter Keycloak-Weg (slice-317, slice-732) | nicht berührt: Im Hauptquelltext ruft nichts `open` oder `reidentify`; gebaut ist allein das Siegeln. Die Auflösung im Auftrag bauen slice-664 und slice-665, beide in `open/` |
| [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) a) | ohne Befund: Zu entfernen sind Werte, Pseudonym und Zusatzwissen; die Freigabe trägt nichts davon |
| [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | ohne Befund: Die Freigabe trägt interne Kennungen und keinen Attributwert. Der Patch macht einen Zustand ausdrücklich, den SPEC-125 schon hatte |
| Anderes Objekt mit demselben Token | ohne Befund: Gelesen wird der geltende Stand des Objekts, nie allein das Token |
| Audit und Fehlerlisten | ohne Befund: SPEC-239 Nr. 5 erfasst jede Abweisung mit ihrem Code; SPEC-484 Nr. 6 führt alle Codes |
| Prüfform der neuen Codes | vorhanden: Zellen G9 und G10 für slice-279, mit den Anpassungen aus der Begründung; für den Auftrag siehe F-5 |
| Decken-Regel | eingehalten: keine ADR und kein Slice im Patch |
| Architektur-Sicht | ohne Widerspruch; Zustände der Freigabe unverändert |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 4 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Ausnahme im Satz verloren · Berechtigung auf Typebene unvollständig · Zusage ohne ihre
Grenze · Zweite Stelle nicht nachgezogen · Zusage ohne Fall

## Verdikt

**Merge-blockierend:** ja, allein F-1. Mit dem übergebenen Wortlaut zu F-1 ist der Patch frei; eine Nachschau ist dann
nicht nötig. F-2 bis F-4 gehen an den Verfasser, F-5 an den Planner.

**Übergabe:** Befunde und Ersatzwortlaute gehen an den Verfasser. Der Report ersetzt keine Verifikation.

## Nachtrag: Wortlaute und Abgleich der zweiten Fassung

### Ersatzwortlaute des Reviews zur ersten Fassung

**F-1**, SPEC-237 Nr. 5, neuer Absatz:

> Trägt der Schlüssel, ohne vernichtet zu sein, in `keys` oder im erfassten Stand (SPEC-236 Nr. 4) `revokedAt` oder
> `compromisedFrom`, öffnet ihn allein der Lauf `REKEY_VAULT` (SPEC-236 Nr. 3 b), SPEC-241 Nr. 2 b)). Bei der Ausführung
> einer Freigabe und im Auftrag (SPEC-239 Nr. 2 und Nr. 4) wird `open` nicht gerufen, und die Rückführung endet mit
> `PSEUDONYMIZATION_UNAVAILABLE`; hat der Lauf den Eintrag neu gesiegelt, gelingt sie wieder. Ein ruhender Schlüssel
> öffnet.

**F-2**, SPEC-239 Nr. 4 a), Ende:

> … `request` und `decide` weisen deswegen nicht ab, `decide` bei erteilter Berechtigung (für ein gelöschtes Objekt auf
> Typebene, SPEC-126) auch nicht wegen eines gelöschten Objekts.

und Nr. 4 c):

> Besteht das Objekt nicht mehr, folgen schon Berechtigung und Leserecht der Entscheidung auf Typebene (SPEC-126,
> Existenzaussagen): ohne uneingeschränkte Berechtigung für den Typ `ACCESS_DENIED`, sonst …

**F-3**, SPEC-239 Nr. 3 h), statt „sie endet durch den Ablauf der Frist“:

> sie endet spätestens mit ihrer Frist, die eine Freigabe nach dem Löschen neu beginnt (a)).

**F-4**, SPEC-241 Nr. 3, in der Klammer:

> ; ist der alte `VAULT`-Schlüssel widerrufen oder kompromittiert, gilt für `reidentify` bis zur neuen Siegelung
> SPEC-237 Nr. 5

**F-5**, slice-665, Achse „Ursache“ um „Schlüssel widerrufen oder kompromittiert“ ergänzt, dazu in T8:

> ebenso, wenn der Schlüssel des Eintrags widerrufen oder kompromittiert ist: `open` nicht gerufen, nie `VERIFIED`; nach
> `REKEY_VAULT` und, falls schon in Quarantäne, Wiederaufnahme `VERIFIED`

Rote Mutation: widerrufener Schlüssel gilt als dauerhaft nicht rückführbar (`MAPPING_VIOLATION`).

### Abgleich

**Gegenstand:** `s-279-codes-r2.patch` (SHA-256 beginnt mit `b8a12934`) auf `main` `2e2a37650` nach den Patches
`s-776-access-denied-r2`, `s-781-arch-neg-19-r2` und `s-297-sperren-r3`. Der Verfasser hat eigene Wortlaute gewählt;
geprüft sind allein F-1 bis F-5 und neue Widersprüche. Die drei anderen Patches sind nur auf Berührung gelesen.

| Befund | Ergebnis |
|---|---|
| F-1 | behoben: Das Verbot gilt „außerhalb des Laufs `REKEY_VAULT`“, und der Absatz sagt, dass der Lauf öffnet |
| F-2 | behoben: Nr. 4 c) nennt für `execute` Berechtigung und Leserecht, für `decide` die Freigabeberechtigung; Nr. 4 a) verweist darauf |
| F-3 | behoben: höchstens zwei Fristen nach `requestedAt`, beim Höchstwert 48 Stunden; das folgt aus Nr. 3 a) |
| F-4 | behoben: SPEC-241 Nr. 3 nimmt den noch nicht neu gesiegelten Eintrag aus |
| F-5 | in den Planwortlauten behoben: eigene Zelle T19 und Achse „Ursache“ für slice-665; T19 ersetzt den Zusatz zu T8 |
| G14 für slice-279 | stimmt mit Nr. 3 a), Nr. 3 h) und Nr. 4 c) überein |
| Neuer Widerspruch | keiner gefunden, auch nicht zu den drei vorangehenden Patches |

Alle vier Patches lassen sich in dieser Reihenfolge anwenden; `make docs-check` in einer Wegwerfkopie: Exit 0, 0
Befunde. Kein Test, kein `make gates`.

**Verdikt nach dem Abgleich:** frei. Das Verdikt oben gilt der ersten Fassung.
