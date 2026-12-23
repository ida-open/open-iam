# Review-Report: ADR-0162, Urheber schon ausgeführter Prozessschritte — 2026-12-22

**Review-Art:** Design — ADR und Spezifikationsentwurf gegen Lastenheft, übrige Spezifikation und angenommene ADRs.

**Gegenstand:** `1e64d6c37` (Klarstellung), `02d5b9570` (ADR und Index), `38c235af3` (Spezifikation) auf dem Zweig
`spec-schrittfolge`, Basis `6f62bf7f0`. Die drei Commits liegen nicht auf `main`.

**Skill:** `.harness/skills/reviewer.md` @ Version 15 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code. Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) mit Akzeptanzkriterien,
  [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
- [ADR-0162](../plan/adr/0162-urheber-schon-ausgefuehrter-prozessschritte.md),
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
  [ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md)
- `SPEC-124`, `SPEC-309`, `SPEC-310`, `SPEC-311`, `SPEC-338`, `SPEC-348`, `SPEC-365`, `SPEC-382`, `SPEC-386`,
  `SPEC-401`, `SPEC-402`, `SPEC-424`, `SPEC-440`, `SPEC-457`, `SPEC-461`, `SPEC-462`, `SPEC-465`, `SPEC-994`, `SEC-53`
- Quelltext des Zweigs `slice-566`, nur gelesen
- `AGENTS.md` (Hard Rules)

Die Abläufe sind am Text und am Quelltext hergeleitet. Kein Test wurde gefahren; gelaufen ist allein die
Doku-Prüfung.

---

## Findings

V löst die Instanz aus. U ist die Person, die am Ende eine Rolle bekommt. I ist eine Identität einer anderen Person.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die Ausnahmeliste ist nicht dicht. Ihr Grund, die ausgenommenen Stände entschieden allein zwischen „gewirkt“ und „nichts zu tun“, stimmt nicht: Bei `NO_EFFECT` entfallen Prüfungen, die den Befehl sonst abweisen. Wer den Stand herstellt, lässt den Schritt gelingen und zählt nicht (Abläufe 1a bis 1c). | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); SPEC-309 Nr. 3 e) vor g); SPEC-310 Nr. 3 | `spec/specification.md` · „weil sie allein zwischen beiden entscheiden und den Befehl“; [ADR-0162](../plan/adr/0162-urheber-schon-ausgefuehrter-prozessschritte.md) Nr. 1 | ja — je ein Fall wie `SEC-53` (o) mit `NO_EFFECT`; (n) bis (u) decken das nicht | Ausnahme mit falschem Grund |
| F-2 | HIGH | Die benannte Grenze hebt die Zusage auf, mit der die ADR sich begründet. Eine Person allein beseitigt das Hindernis (Verantwortliche benennen, eindeutigen Wert freigeben) und erhält danach eine Rolle ohne Zustimmung anderer. Das Lastenheft nennt zwei Fälle als „nicht zugesagt“; dieser gehört nicht dazu. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) „ohne die Zustimmung anderer weder ein Recht noch eine Rolle“ | `spec/specification.md` · „Grenze: Was f) ausnimmt, zählt auch hier nicht.“; [ADR-0162](../plan/adr/0162-urheber-schon-ausgefuehrter-prozessschritte.md) Nr. 5 | ja — Fall nach Ablauf 2a | Benannte Grenze hebt Zusage auf |
| F-3 | HIGH | [ADR-0162](../plan/adr/0162-urheber-schon-ausgefuehrter-prozessschritte.md) Nr. 5 nennt die Grenze dem Operator unvollständig. Über SPEC-402 Nr. 7 f) sind auch die Ausnahme der Funktionstrennung (3) und die offene Anfrage (1) ausgenommen. Beide setzt eine Person allein, und beide lassen einen früheren Schritt gelingen (Abläufe 3a, 3b). Der Grund „verhindern eine Wirkung nur“ trägt für spätere Schritte nicht. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); SPEC-402 Nr. 7 f), Schlusssatz „Eine Prüfung bleibt nur Ausnahme, wenn …“ | [ADR-0162](../plan/adr/0162-urheber-schon-ausgefuehrter-prozessschritte.md) · „Wer allein einen vergebenen eindeutigen Wert freigibt oder Zustand“ | ja — Fall nach Ablauf 3a | Benannte Grenze unvollständig |
| F-4 | MEDIUM | In der Gegenrichtung fehlt eine Ausnahme: Bei `CREATE_RELATION` einer Art ohne `max`, ohne Angebot und ohne lesende Validierung entscheidet die Kantenmenge nur zwischen `APPLIED` und `NO_EFFECT`, zählt aber. Damit bricht A' den zugesagten Wechsel auf dem Weg, mit dem die ADR Variante A verwirft (Ablauf 4). | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Boundary (Wechsel durch Prozess)“: „beides neu setzt“, „läuft zu Ende“ | `spec/specification.md` · „bei `DELETE_RELATION` die Kantenmenge und `$id` des Ziels“; [ADR-0162](../plan/adr/0162-urheber-schon-ausgefuehrter-prozessschritte.md) · „Ablauf 3 läuft zu Ende“ | ja — `SEC-53` (p) um `CREATE_RELATION` ergänzt | Aussperrung eines gewöhnlichen Ablaufs |
| F-5 | MEDIUM | Die Konsequenzen verschweigen die Fortpflanzung: `passedCauses` gehört zu den Urhebern jeder späteren Wirkung und geht damit dauerhaft in jeden geschriebenen Stand ein. Gemeinsame Kantenmengen, etwa einer Gruppe, sammeln so Personen, die sie nie geschrieben haben (Ablauf 5). Die Zeile „Größe“ spricht allein von der Instanz. | SPEC-402 Nr. 7 c) (3) mit e) | [ADR-0162](../plan/adr/0162-urheber-schon-ausgefuehrter-prozessschritte.md) · „Eine Menge je Instanz, nicht je Schritt“ | teils — `make skalierungsmessung` für die Größe | Folge der Entscheidung nicht benannt |
| F-6 | LOW | Die Begründung gegen A überzieht das Akzeptanzkriterium. „Boundary (Wechsel durch Prozess)“ nennt keine frühere eigene Rückgabe. Ohne sie läuft der Wechsel auch unter A. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) | [ADR-0162](../plan/adr/0162-urheber-schon-ausgefuehrter-prozessschritte.md) · „bricht den zugesagten Wechsel (Ablauf 3)“ | nein | Begründung weiter als die Quelle |
| F-7 | LOW | Der Entwurf führt schon seine Historie-Zeile. Nach dem Skill kommt sie erst mit der Annahme. | Reviewer-Skill „ADR mit Spec-Entwurf“ | `spec/specification.md` · „Urheber schon ausgeführter Schritte: Stände, an denen“ | nein | Historie vor der Annahme |
| F-8 | LOW | Für sich allein ist `1e64d6c37` im Doku-Gate rot: Eine Zeile hat 145 Zeichen, erlaubt sind 120. Erst `38c235af3` bricht sie um. Die Klarstellung lässt sich so nicht einzeln übernehmen. | `make docs-check-host` | `spec/specification.md` · „tatsächlich verwendeten früheren Resultate mit den nach SPEC-402 Nr. 7 f)“ | ja — d-check an einer Kopie von `1e64d6c37`, Exit 1 | Zwischenstand im Gate rot |
| F-9 | INFO | Außerhalb des Diffs: SPEC-309 Nr. 3 prüft die Genehmigungspflicht d) vor der bestehenden Zuweisung e). Trägt die Identität eine genehmigungspflichtige Rolle schon, scheitert `ASSIGN_ROLE`. SPEC-401 Nr. 1 und das Lastenheft sagen dafür „erledigt“ zu. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) „ist der Schritt erledigt“ | `spec/specification.md` · „sonst `ROLE_APPROVAL_REQUIRED`, auch für den Regelkatalog“ | ja | Zwei Stellen derselben Festlegung ohne Abgleich |

### Abläufe zu F-1

- **1a, `ASSIGN_ROLE`:** I trägt R9 bis zum 31. März; R9 und R1 sind unverträglich. Schritt 1 weist I die Rolle R1 ab
  sofort zu und scheitert mit `SOD_CONFLICT`. U darf Rollen zuweisen und gibt I die Rolle R1 von Hand ab dem 31. März;
  das ist nach „Boundary (Gültigkeit)“ von [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod)
  zulässig. Bei der Wiederholung besteht eine nicht beendete Zuweisung, also `NO_EFFECT` vor der Prüfung der
  Funktionstrennung. Schritt 2 weist U eine Rolle zu. Die Lage (I, R1), in der U steht, ist ausgenommen.
- **1b, `DELETE_RELATION`:** Die Relationsart ist geschützt, und die Policy erlaubt dem Prozess das Entfernen nicht.
  Schritt 1 scheitert mit `ACCESS_DENIED`. U darf es und entfernt die Relation. Schritt 1 ergibt `NO_EFFECT` ohne Frage
  an die Policy. Schritt 2 weist U eine Rolle zu. Keine andere Prüfung liest die Kantenmenge.
- **1c, `REQUEST_ASSIGNMENT`:** SPEC-310 Nr. 3 stellt `NO_EFFECT` vor alle Prüfungen a) bis d). Schritt 1 scheitert mit
  `MANAGER_MISSING`; U weist I die Rolle ohne Ende von Hand zu, soweit sie keine Genehmigung braucht. Schritt 1 gelingt.

Unklar bleiben zwei weitere Stellen derselben Klasse. Bei `DELETE_RELATION` mit `min` sagt der Text nicht, ob die
Untergrenze den Stand auch bei `NO_EFFECT` liest: U ersetzt das einzige Ziel in einem `update`, und der Schritt gelingt
ohne Wirkung. Bei `UPDATE_OBJECT` nennt weder f) noch die Ausnahmeliste den gespeicherten Wert, dessen Gleichheit
`NO_EFFECT` ergibt und die Frage zum geschützten Merkmal erspart. Die Klasse ist vollständig abzudecken: je Befehlsart
jede Prüfung, die bei `NO_EFFECT` entfällt. Zugleich muss Ablauf 3 der ADR weiter gelingen.

### Abläufe zu F-2 und F-3

- **2a, Verantwortliche:** Schritt 1 weist einer Dienstidentität ohne wirksame Verantwortliche eine Rolle zu und
  scheitert mit `IDENTITY_NOT_ASSIGNABLE`. U benennt allein eine Verantwortliche (SPEC-338 Nr. 4). Schritt 1 gelingt,
  Schritt 2 weist U eine Rolle zu.
- **2b, eindeutiger Wert:** Schritt 1 legt ein Objekt an und scheitert mit `UNIQUENESS_VIOLATED`. U ändert den Wert am
  eigenen Objekt. Schritt 1 gelingt, Schritt 2 weist U eine Rolle zu.
- **3a, Ausnahme der Funktionstrennung:** Schritt 1 scheitert für I mit `SOD_CONFLICT`. Der Security Officer S
  genehmigt allein eine Ausnahme für I. Schritt 1 gelingt, Schritt 2 weist S eine Rolle zu. SPEC-309 Nr. 3 j) greift
  nicht: Die Rolle für S braucht die Ausnahme nicht.
- **3b, offene Anfrage:** Schritt 1 fragt für I die Rolle R1 an und scheitert mit `SOD_CONFLICT`. U stellt für I eine
  Anfrage auf R1 mit späterem Beginn. Schritt 1 ergibt `NO_EFFECT`. Niemand hat zugestimmt.

Für die Wirkung des Befehls selbst tragen die Gründe aus
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) und
[ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) weiter. Neu ist allein der
Schluss auf
spätere Schritte. Ist das Beseitigen eines Hindernisses ein Auslösen, gilt das auch hier; ist es keines, entfällt der
Anlass der ADR. Eine Grenze dazwischen ist eine Aussage über die Anforderung und steht nicht im Lastenheft.

### Abläufe zu F-4 und F-5

- **4:** U hat früher selbst eine Gruppe verlassen (Relation `mitglied_in`, ohne `max`, ohne Rechte). V versetzt U. Der
  Prozess ruft `END_ASSIGNMENT` R1, `DELETE_RELATION` alte Gruppe, `CREATE_RELATION` neue Gruppe, `ASSIGN_ROLE` R2. Der
  dritte Schritt gelingt mit und ohne frühere Mitgliedschaft, trägt U aber in `passedCauses`. R2 endet mit
  `OWN_ADVANTAGE_REJECTED`. Heute gelingt dieser Ablauf.
- **5:** Schritt 1 wertet eine Regel über den selbst gepflegten Anzeigenamen von X aus, ohne `BRANCH`. Schritt 2 legt
  eine Relation mit der Gruppe G als Quelle an. X steht danach dauerhaft in der Kantenmenge von G, ohne sie je
  geschrieben zu haben. Jeder spätere Prozess, der diese Kantenmenge vor einer Rolle für X prüft, weist X ab.

## Antworten auf die Prüffragen

1. **Anlass:** Echt. SPEC-402 Nr. 7 e) zählt vor dem Entwurf nur Resultate mit `BRANCH` oder `result` und die eigenen
   Prüfungen. Der Quelltext folgt dem: `executeHandler` in `ProcessCommandStep.kt` vereinigt `current.causes`,
   `branchCauses` und die Feldlesungen. Division durch null ist `EVALUATION_ERROR`, die verletzte Kardinalität
   `RELATION_INVALID`; beide werden nach `retryPolicy` wiederholt.
2. **A' statt A:** Im Ergebnis ja, aus dem Satz zu den auslösenden Personen: Eine Rückgabe, von der nichts abhing, löst
   nichts aus. Das Akzeptanzkriterium allein trägt es nicht (F-6). Sind R1 und R2 unverträglich, scheitert Ablauf 3 auch
   unter A', weil die Funktionstrennung die Lage von R1 liest. Das gilt schon nach
   [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md); Fall (p) schließt es aus.
3. **Ausnahmeliste:** Weder dicht (F-1) noch vollständig (F-4).
4. **Grenze:** Mit dem Lastenheft in der bestätigten Lesart nicht vereinbar (F-2, F-3).
5. **Verhältnismäßigkeit:** Gegen eine Zusage verstößt F-4. Ohne Zusage, aber spürbar: Ein Eintritt legt zuerst ein
   Objekt mit dem selbst gepflegten Anzeigenamen an und weist danach Rollen zu; alle Rollen bleiben aus. Die ADR nennt
   das. Der Austritt läuft durch, soweit kein entfallendes Verbot U begünstigt. Antrag und Genehmigung laufen durch. Der
   Grundsatz ist für Verfasser verständlich, die Ausnahmeliste je Befehlsart nicht; die Abhilfe „Zuweisung zuerst“ ist
   brauchbar, aber im Paket nicht prüfbar.
6. **Betrieb:** Upgrade, Replay, Restore und Löschen sind geprüft, ohne Befund. Zur Menge siehe F-5.
7. **Form:** `1e64d6c37` ist eine Klarstellung. SPEC-402 Nr. 7 e) und
   [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 5 a) nennen schon
   „jedes `BRANCH`“, und der Quelltext folgt ihnen; SPEC-457 Nr. 6 d) zieht nach. Zur Zeilenlänge siehe F-8.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `EVALUATE_RULE`, `BRANCH`, `EMIT_EVENT`, Warten | geprüft, ohne Befund; `EMIT_EVENT` scheitert an keinem fehlenden Objekt (SPEC-465 Nr. 4) |
| `REPLACE_RELATION`, `CREATE_OBJECT` | geprüft, ohne Befund außer der Eindeutigkeit (F-2); die Kantenmenge zählt bei `REPLACE_RELATION` |
| Activity mit mehreren Befehlen | geprüft, ohne Befund; Wirkungen und Menge stehen im selben Commit |
| Standwahl, Rückgriff auf O, Wegwechsel, Folgeinstanz | geprüft, ohne Befund |
| Bestandsinstanz, Replay, Restore, `unknown`, Löschen | geprüft, ohne Befund; `unknown` in einem früheren Schritt beschränkt die Instanz auf Entzüge, die ADR nennt es |
| Übergabe an `conditions` | geprüft, ohne Befund; fehlende und doppelte Übergabe sind geregelt und baubar |
| `SEC-53` (n) bis (u) | geprüft; jeder Fall ist herstellbar und seine Mutation trennt. Lücken stehen bei F-1 bis F-4 |
| Referenz-Richtung, ADR-Index | geprüft, ohne Befund; kein Spec-Satz nennt eine ADR oder einen Slice |
| „Supersedes teils“ gegen [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) | geprüft, ohne Befund; Nr. 5 a) zählt abschließend auf, der Vermerk an [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) folgt mit der Annahme |
| `Schärft:` gegen den Diff | geprüft, ohne Befund |
| `spec/architecture.md` | geprüft, ohne Befund; keine Stelle zählt die Urheber einer Wirkung auf |

Volltextsuche in der Spezifikation: „Regelresultat“, „Urheber … Wirkung“, „`results[]`“, „`NO_EFFECT`“,
„Prozessinstanz“, „Division durch“, „`min`“.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 3 |
| MEDIUM | 2 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Ausnahme mit falschem Grund · Benannte Grenze hebt Zusage auf · Benannte Grenze
unvollständig · Aussperrung eines gewöhnlichen Ablaufs · Folge der Entscheidung nicht benannt · Begründung weiter als
die Quelle · Historie vor der Annahme · Zwischenstand im Gate rot · Zwei Stellen derselben Festlegung ohne Abgleich

## Verdikt

**Merge-blockierend:** ja — F-1 bis F-4. F-5 blockiert nicht, weil nichts falsch wirkt; der Satz gehört aber vor die
Vorlage an den Operator, weil er den Preis der Entscheidung ändert. F-6 bis F-9 blockieren nicht. `1e64d6c37` ist
inhaltlich unabhängig von der ADR; vor einer einzelnen Übernahme ist F-8 zu beheben.

**Entscheidung des Operators, Anforderung:** Gilt als auslösend, wer allein ein Hindernis beseitigt, an dem ein früherer
Schritt scheitert, auch über eindeutigen Wert, Verantwortliche oder Zustand einer Identität, Ausnahme der
Funktionstrennung und offene Anfrage? Soll einer dieser Wege offen bleiben, braucht das Lastenheft dafür einen Satz
unter „nicht zugesagt“.

**Entscheidung des Operators, Technik:** Erst nach der Korrektur von F-1 und F-4 die Annahme von A' mit ihrem Preis:
mehr Abweisungen je nach Reihenfolge der Schritte, weniger Genehmigende und die Fortpflanzung nach F-5.

**Übergabe:** Die Findings gehen an den Architect. Danach folgt eine Nachschau. Der Report ersetzt keine Verifikation.
