# Review-Report: Übernahme von ADR-0193 und ADR-0194 — 2026-12-23

**Review-Art:** Design — Übernahme gegen die angenommenen Entscheidungen.

**Gegenstand:** `9cd4a899f` und `6a86e79cb` auf dem Zweig `plan-start` (nicht auf `main`), dazu das Zusammenspiel mit
`46e82e1a3`. Die Spezifikation ist aus `6a86e79cb` gelesen, nicht aus dem Arbeitsbaum.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [ADR-0193](../plan/adr/0193-anfangsgeheimnis-bei-der-anlage.md),
  [ADR-0194](../plan/adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md)
- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a) bis d)
- SPEC-348 Nr. 1 bis 8, SPEC-674 Nr. 3 und 4, SPEC-675, SPEC-676 Nr. 1, SPEC-677, SPEC-678, SPEC-679, SPEC-681,
  SPEC-682, Sicherheitstests und Bedrohungsregister
- `AGENTS.md`

**Vorgehen:** Ein Skript hat jeden Satz und jede Fallzeile der beiden Entwürfe in der Spezifikation gesucht und
umgekehrt jeden neuen Satz der Spezifikation in den Entwürfen. Was es meldete, ist von Hand gelesen. Die Abläufe sind am
Text hergeleitet, nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, blockiert | `identityField` gilt für `FOUND` und `InventoryItem`. `PTC-CT-24` prüft allein `read`, kein anderer Vertragsfall prüft die Kennung in `list`. Ein Connector, der sie dort weglässt, besteht. Der Umbenennungsbefund entsteht dann nie: Das Aufgeben gelingt, das umbenannte alte Konto bleibt aktiv, und seine Sperre gilt nach der Übernahme des neuen als erledigt. `PRV-CT-165` zeigt das nicht, es läuft gegen den Fake-Connector. | SPEC-678 Nr. 2, SPEC-675 Nr. 4 e) | `spec/specification.md` · `PTC-CT-24` | ja, `PTC-CT-24` | Zusage ohne Prüfform |
| F-2 | MEDIUM, blockiert nicht | Endet ein Löschauftrag nach dem eigenen `DELETE` an einem fremden Objekt, bleibt die Löschfreigabe bestehen. Übernimmt die Fachdomäne das Objekt, ohne den Auftrag vorher zu verwerfen, kann die alte Freigabe ein `DELETE` am neuen Objekt tragen, etwa nach `RESUME`. [ADR-0194](../plan/adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md) schließt genau das für den Weg über `releaseOwnership` aus (Entscheidung Nr. 7). | SPEC-675 Nr. 2 c) (2), Nr. 4 a), Nr. 5 d) | `spec/specification.md` · „**Ausführung der Erstübernahme:**“ | ja, `PRV-CT-161` | Freigabe überlebt den Wechsel des Objekts |
| F-3 | LOW | Der Ausweg nach dem eigenen `DELETE` ist möglich, steht aber nirgends. `releaseOwnership` führt dort nicht weiter. | SPEC-675 Nr. 4 a) | `spec/specification.md` · „bei einer Schutzmaßnahme auch mit der Meldung“ | ja, `PRV-CT-161` | Ausweg nicht benannt |
| F-4 | LOW | Die Zeile `FOUR_EYES_VIOLATION` nennt `adopt` durch die Person nicht, die den Nachweis aufgegeben hat. | SPEC-675 Nr. 4 e) (3) | `spec/specification.md` · Fehlercodes | nein, Review | Folgestelle |
| F-5 | LOW | „Die bestehenden öffentlichen Sicht- und Connector-Typen ändern sich dadurch nicht“ steht jetzt hinter Ersatz- und Umbenennungsbefund, die zwei Felder in `ResourceView` haben. | SPEC-679 Nr. 3 | `spec/specification.md` · „ändern sich dadurch nicht“ | nein, Review | Folgestelle |
| F-6 | LOW | „keine weitere … externe Kennung … vorausgesetzt“ liest sich gegen die verlangte stabile Kennung. | SPEC-678 Nr. 1 | `spec/specification.md` · „Für die Klassifikation wird keine weitere“ | nein, Review | Folgestelle |
| F-7 | LOW | In der Rückverfolgbarkeit zu [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) fehlen `PRV-CT-161` (eigen oder fremd, c)), `PRV-CT-162` (Übernahme, d)), `PRV-CT-165` (abgewiesene Übernahme, d)) und `PRV-CT-166` (mehrdeutig und fremd nach dem Restore, c)). | siehe Befund | `spec/specification.md` · Rückverfolgbarkeit | nein, Review | Folgestelle |
| F-8 | LOW | SPEC-679 Nr. 4 a) nennt die Orte der stabilen Kennung, aber nicht die Übernahmeabsicht, mit der die Bibliothek `targetIdentity` speichert. Ort und Dauer sind dort offen. | SPEC-675 Nr. 5 d), SPEC-679 Nr. 3 und Nr. 4 a) | `spec/specification.md` · „die stabile Kennung auch in Ersatzbefund und Vermerk“ | nein, Review | Folgestelle |

## Korrekturen im Wortlaut

**F-1,** `PTC-CT-24`. Klarstellung, keine neue Entscheidung. Am Ende des Falls:

> Dazu `list` vor und nach dem Ersatz

Am Ende des ersten Satzes im Orakel, nach „eine nicht leere Kennung“:

> , und `list` zeigt sie für dasselbe Objekt vor und nach dem Ersatz ebenso wie `read`

**F-2,** SPEC-675 Nr. 5 d), nach „Ein Aufruf mit anderer `targetIdentity` ist ein abweichender.“ Das ist eine **neue
Entscheidung**; sie braucht eine Folge-ADR oder einen Platz in einer der vorgelegten:

> Mit der Aufnahme der Übernahmeabsicht endet eine geltende `RemovalRelease` mit `RELEASE`; sie galt nicht dem
> übernommenen Objekt.

**F-3,** SPEC-675 Nr. 4 a), am Ende. Klarstellung:

> Die Fachdomäne lässt dann einen Bedarf mit `ABSENT` entfallen, wenn einer lebt, und verwirft den noch offenen
> Löschauftrag (SPEC-677 Nr. 5); damit endet auch die Löschfreigabe. Das neue Objekt bleibt unverändert, oder sie
> übernimmt es danach nach Nr. 5 c). `releaseOwnership` ist dafür nicht nötig.

Dazu am Ende des Orakels von `PRV-CT-161`:

> ; danach Entfall eines Bedarfs mit `ABSENT` und `DISCARD`: kein offener Auftrag, keine Löschfreigabe, das Objekt
> steht; mit neuem Bedarf `PRESENT`, Vorschau und Freigabe gelingt `adopt`

**F-4,** Zeile `FOUR_EYES_VIOLATION`, am Ende. Klarstellung:

> ; Übernahme einer Ressource durch die Person, die deren Eigentumsnachweis aufgegeben hat (SPEC-675 Nr. 4 e))

Die Tabelle in SPEC-348 Nr. 8 bleibt, wie sie ist. Sie nennt auch `approveBinding` der Bibliothek nicht.

**F-5,** SPEC-679 Nr. 3, statt des Satzes. Klarstellung:

> Öffentlich sichtbar sind sie allein über die Felder, die SPEC-675 Nr. 5 nennt.

**F-6,** SPEC-678 Nr. 1, nach „… oder Markerfähigkeit vorausgesetzt.“ Klarstellung:

> Was Anlage und Übernahme zusätzlich verlangen, sagt der Absatz „Stabile Kennung“; ohne sie bleibt die Klassifikation
> möglich.

**F-7,** Zeile zu [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs),
statt „`PRV-CT-156`, `PRV-CT-164`“:

> `PRV-CT-156`, `PRV-CT-161`, `PRV-CT-162`, `PRV-CT-164` bis `PRV-CT-166`

**F-8,** SPEC-679 Nr. 4 a). Klarstellung:

> … die stabile Kennung auch in Ersatzbefund, Vermerk und offener Übernahmeabsicht (SPEC-675 Nr. 4 e) und Nr. 5 d)),
> sonst allein in den Aufträgen nach b). Die im Ersatzbefund entfällt spätestens mit dem Eigentumsnachweis, die im
> Vermerk mit dem Vermerk, die in der Übernahmeabsicht mit deren Ende, jede spätestens mit der Ressource.

## Ist der Fall nach dem eigenen `DELETE` eine Sackgasse?

Nein.

| Lage | Weg |
|---|---|
| Löschauftrag schon `VERIFIED`, danach erscheint ein fremdes Objekt | Nichts ist offen. `adopt` ist möglich, weil das Objekt fremd ist (Rang 4). |
| Löschauftrag in `QUARANTINED`, kein lebender Bedarf | `DISCARD` gibt den Entzug auf und beendet die Löschfreigabe. Die Ressource ist fremd, nicht verwaist; eine Behandlung steht nicht aus, und die Bindung lässt sich stilllegen. |
| Ein Bedarf oder eine Schutzmaßnahme mit `ABSENT` lebt | `DISCARD` allein genügt nicht, der Entzug bleibt geschuldet. Die Fachdomäne lässt den Bedarf zuerst entfallen; das alte Konto ist gelöscht. |
| Quellobjekt gelöscht | Nach `DISCARD` steht nichts mehr aus, die Ressource entfällt. |

Bis ein Lesen den Sollzustand wieder ohne Abweichung zeigt, bleibt `inSync` nach `DISCARD` falsch.

## Negativbefunde

- **Übernahme:** satzgetreu, beide Entwürfe. Das Skript fand jeden Absatz, jede Signatur, jede Fallzeile und beide
  Bedrohungszeilen. Offen meldete es allein Einbauanweisungen der Entwürfe. Ohne Vorlage im Entwurf sind in der
  Spezifikation nur Historie, Rückverfolgbarkeit, die beiden Sicherheitstests, die zwei Registerspalten und die
  ausgeführten Sätze in SPEC-679 Nr. 4 a).
- **ADRs:** geändert sind Status, ein Hinweis zur Übernahme und die Geschichte; der Index zeigt `Accepted`. Kontext,
  Entscheidung, Alternativen und Entwurf sind unverändert.
- **SEC-532, SEC-533:** Die Fälle decken die Bedrohungen. „Beide“ und „Hoch“ passen: gleiche Bibliothek, gleicher
  Datenfluss und gleiche Schwere der Folge wie bei THR-207.
- **SPEC-679 Nr. 4 a):** Die ausgeführten Sätze sagen dasselbe wie der Entwurf.
- **Beide ADRs gegeneinander:** Nach einem eigenen `DELETE` entsteht kein Ersatzbefund, beide Stellen sagen es gleich.
  Weicht die Kennung in `apply` ab, ist noch kein `DELETE` `APPLIED`; das nächste Lesen setzt den Ersatzbefund, und
  `releaseOwnership` steht offen. Trägt allein ein Wert der Anlage die Kennung, fehlt sie am ersetzten Objekt: Aufgeben
  und Übernahme sind dann nicht möglich, wie [ADR-0193](../plan/adr/0193-anfangsgeheimnis-bei-der-anlage.md)
  es vorsieht.
- **`46e82e1a3`:** keine gemeinsame Stelle. Seine Sätze zu SPEC-236 Nr. 8 und zu den Wächtern stehen unverändert, die
  Zeilen der Historie folgen aufeinander.
- **Decken-Regel:** kein Verweis auf ADR oder Slice in den beiden Diffs der Spezifikation.
- **Beobachtet, nicht bewertet:** Wie die Bibliothek „dieselbe Person“ bestimmt, wenn jemand zwei Principals hat, steht
  weder bei `approveBinding` noch bei `adopt`. Das bestand vor beiden ADRs und gehört an den Architect.
- **Nicht geprüft:** Slice-Pläne; die nach `6a86e79cb` vorgelegten vier weiteren ADRs; ausgeführt ist kein Fall.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 6 |
| INFO | 0 |

**Verdikt:** Nach `main`, sobald F-1 behoben ist. F-3 bis F-8 sind Klarstellungen und passen in denselben Commit. F-2
braucht eine Entscheidung und hält die Übernahme nicht auf. Bei wörtlicher Übernahme ist keine Nachschau nötig.
