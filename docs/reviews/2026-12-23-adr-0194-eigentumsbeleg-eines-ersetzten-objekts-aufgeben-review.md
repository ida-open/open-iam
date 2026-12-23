# Review-Report: ADR-0194, Eigentumsbeleg eines ersetzten Objekts aufgeben — 2026-12-23

**Review-Art:** Design — Entscheidung und Entwurf der Spezifikation vor der Vorlage.

**Gegenstand:** [ADR-0194](../plan/adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md) in `aa51dfbe5` auf dem
Zweig `plan-start`, Status `Proposed`, gelesen gegen Spezifikation und Lastenheft desselben Stands und gegen den Entwurf
von [ADR-0193](../plan/adr/0193-anfangsgeheimnis-bei-der-anlage.md) (`96ef9d2f0`) samt Nachschau (`00975d5c1`).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
- SPEC-443 Nr. 3 bis 8; SPEC-674 Nr. 3; SPEC-675 Nr. 2 und 4 bis 7; SPEC-676; SPEC-677 Nr. 1 bis 5 und 7; SPEC-678
  Nr. 1; SPEC-679; SPEC-680
- `AGENTS.md`

**Vorgehen:** Abläufe, Fälle und Mutationen sind am Text hergeleitet, nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Das Aufgeben kann ein Konto oder Rechte herstellen, die niemand mehr verlangt. Nach dem Entfall des letzten Bedarfs gelten bestätigte Inhalte weiter als verlangt. Der Entwurf stellt „jeder andere verlangte Inhalt“ auf „hinzuzufügen“, also auch sie und die Anwesenheit. Ablauf: `RETAIN`, letzter Bedarf entfallen, Konto ersetzt, `releaseOwnership`; danach löscht jemand das neue Konto. Der Abgleich liest „fehlt“, Anwesenheit ist hinzuzufügen: Die Bibliothek legt das Konto mit den alten Mitgliedschaften an | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), i); SPEC-677 Nr. 7 a) | Entwurf zu SPEC-675 Nr. 4 e) (1) | ja, am Text | Erweiterung ohne Bedarf |
| F-2 | MEDIUM, blockiert | „Nichts Geschuldetes verschwindet“ stimmt nicht, wenn das alte Konto nur umbenannt ist. Ablauf: Eine Schutzmaßnahme soll das Konto sperren, jemand benennt es um und legt unter dem alten Namen ein neues an. Heute bleibt die Maßnahme blockiert und gemeldet. Nach Aufgeben und Übernahme wird das neue Konto gesperrt, die Maßnahme ist `VERIFIED`, und die Meldung endet, obwohl das alte Konto aktiv ist. Die Pflicht der Fachdomäne steht nicht in der Spezifikation, die Folge nicht in der Frage. Außerdem stimmt „erkennt das nicht“ nicht: Der Bestandslauf liefert nach [ADR-0193](../plan/adr/0193-anfangsgeheimnis-bei-der-anlage.md) die Kennung je Objekt, und die Bibliothek kennt die bisherige | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) | „Was die Bibliothek nicht sieht“; Frage; Entwurf zu SPEC-675 Nr. 4 e) | ja, am Text | Entzug am falschen Objekt bestätigt |
| F-3 | MEDIUM, blockiert | Nach einer Ablösung ist die Übernahme unmöglich. SPEC-675 Nr. 7 c) hält eine übernommene Ressource mit einer Operation in `APPLIED` für mehrdeutig, bis ein Lesen sie unter der belegten Kennung zeigt, ohne Kennung bis zum ersten eigenen Treffer. Nach dem Aufgeben gibt es keine Kennung, und wegen des Vermerks ist kein Treffer eigen. Rang 1 geht vor, `adopt` scheitert auf Dauer. Das gilt für Aufgeben vor und nach der Ablösung | SPEC-675 Nr. 7 c) | Entwurf zu SPEC-675 Nr. 4 e) (2), (4) | ja, am Text | Sackgasse |
| F-4 | MEDIUM, blockiert | Der Name des Kontos bleibt nach dem Löschen des Quellobjekts gespeichert. `releaseOwnership` liefert `ResourceView`, die `ResourceRef` mit `externalKey` enthält. SPEC-443 zeichnet die Antwort auf; das Löschen entfernt dort allein den Digest, nicht das Ergebnis. Die übrigen aufgezeichneten Operationen zu einer Ressource liefern keinen `externalKey` | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Löschumfang“; SPEC-679 Nr. 4 a); SPEC-443 Nr. 5, 7 und 8 | Entwurf zu SPEC-675 Nr. 5 | ja, am Text | Angabe an zweitem Ort |
| F-5 | MEDIUM, blockiert | Der Ersatzbefund entsteht auch nach einem eigenen `DELETE`. Nach [ADR-0193](../plan/adr/0193-anfangsgeheimnis-bei-der-anlage.md) widerspricht ein später erscheinendes Objekt mit anderer Kennung dann nicht; es ist schon fremd und unmittelbar übernehmbar. Trotzdem wäre `identityChanged` wahr, und ein Aufgeben beendete die Löschfreigabe des noch nicht verifizierten Löschauftrags | Entwurf [ADR-0193](../plan/adr/0193-anfangsgeheimnis-bei-der-anlage.md) zu SPEC-675 Nr. 4 a) | Entwurf zu SPEC-675 Nr. 4 e) | ja, am Text | Ausnahme fehlt |
| F-6 | MEDIUM, blockiert | Die Vorschau muss nur „noch geschuldete Entfernungen“ zeigen. Das Deaktivieren durch eine Schutzmaßnahme oder nach `onLastDemand = DISABLE` ist damit nicht genannt; ohne `absenceGrants` läuft es nach der Übernahme ohne weitere Freigabe. Die zweite Person gäbe eine Übernahme frei und sperrte damit unbemerkt ein womöglich fremdes Konto | [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d) | Entwurf zu SPEC-675 Nr. 4 e) (3) | ja, am Text | Wirkung nicht vorgelegt |
| F-7 | MEDIUM, blockiert | Die Frage an den Operator verschweigt zwei Grenzen: Bei einem dauerhaft unbekannten Ausgang bleibt der Weg zu, und bis zur Übernahme wirkt auch keine Sperre auf das neue Konto. Dazu kommt die Folge aus F-2 | — | „Frage an den Operator“ | ja, am Text | Frage unvollständig |
| F-8 | MEDIUM, blockiert nicht | Die Folge für die Fachdomäne widerspricht sich. Ruft ein technischer Zugang die Bibliothek für beide Personen auf, sieht sie einen Principal, und jede Übernahme ist `FOUR_EYES_VIOLATION`, ohne Ausweg | SPEC-675 Nr. 5 | „Konsequenzen“ | ja, am Text | Text ungenau |
| F-9 | LOW | (a) `PRV-CT-164`: Mit `PRESENT` und einer nicht vorrangigen Maßnahme gilt die Konfliktsperre, das Konto würde nie deaktiviert. (b) Eine eigene Anlage, deren Wirkung erst später belegt wird, bleibt wegen des Vermerks fremd. (c) Der Ersatzbefund, also die Kennung eines womöglich fremden Kontos, endet nicht mit dem Aufgeben. (d) „Stimmt diese nicht mehr, passiert nichts“: Verglichen wird mit dem letzten Lesen, nicht mit dem Ziel. (e) Das Kennzeichen eines aufgegebenen Entzugs betrifft Inhalte des alten Kontos; bleibt es, kann ein späterer Bedarf am neuen Konto Fremdes ohne Vorlage entfernen. (f) Die Lesart „auch mit eigenem Merkmal fremd“ steht nicht in der Spezifikation | SPEC-676 Nr. 3; SPEC-677 Nr. 3 und Nr. 7 a) | Entwurf | ja | Genauigkeit |

## Wortlaut

**W-1 (F-1, F-9 e)).** SPEC-675 Nr. 4 e) (1), statt „Bedarfe, Vollständigkeitsbeleg, … (SPEC-677 Nr. 7 a)).“:

> Bedarfe, Vollständigkeitsbeleg und zu entfernende Inhalte bleiben. Hinzuzufügen ist allein, was ein lebender Bedarf
> ohne `protective` verlangt; jeden anderen bisher bestätigten Inhalt, auch Anwesenheit und Aktivsein, führt die
> Bibliothek nicht mehr als verlangt. Das Kennzeichen nach SPEC-677 Nr. 7 a) entfällt.

`PRV-CT-166`, neuer Teil: „`RETAIN`, letzter Bedarf entfallen, ein Mitglied bestätigt, Konto ersetzt,
`releaseOwnership`, der Test löscht das neue Konto: kein `CREATE`, kein `ADD_MEMBER`.“ Mutation: „Bestätigte Inhalte
ohne Bedarf werden hinzuzufügen“.

**W-2 (F-2).** SPEC-675 Nr. 4 e), nach „Er greift nicht auf das Ziel zu.“:

> Vor dem Aufruf stellt die Fachdomäne fest, dass das bisherige Objekt nicht unter anderem Namen fortbesteht: Jeder
> geschuldete Entzug gilt danach dem neuen Objekt, und am bisherigen führt ihn die Bibliothek nicht mehr aus und meldet
> ihn nicht mehr.

Empfohlen, weil die Angaben vorliegen, dazu in der Liste der Abweisungen:

> `OBJECT_VERSION_CONFLICT`, solange der letzte Bestandslauf der Bindung unter einem anderen `externalKey` derselben
> Klasse ein Objekt mit der bisherigen stabilen Kennung zeigt; die Bibliothek hält das neben dem Ersatzbefund fest,

`PRV-CT-165` erhält dann: „bisheriges Konto umbenannt und vom Bestandslauf gezeigt“. In der ADR lautet „Sie liest nach
dem Namen und erkennt das nicht, heute wie danach.“:

> Beim Abgleich erkennt sie das nicht, weil sie nach dem Namen liest. Zeigt ein Bestandslauf das Konto mit der
> bisherigen Kennung unter anderem Namen, ist das Aufgeben abgewiesen. Außerhalb des Umfangs der Bindung bleibt es
> unbemerkt.

Ohne die Empfehlung entfallen die beiden letzten Sätze. Punkt 5 der Entscheidung beginnt: „Nichts Geschuldetes
verschwindet, wenn das alte Konto nicht mehr besteht.“

**W-3 (F-3).** SPEC-675 Nr. 4 e) (2), am Ende:

> Die Mehrdeutigkeit nach Nr. 7 c) endet für eine Ressource mit Vermerk mit dem ersten Lesen, das unter ihrer
> `ResourceRef` genau ein Objekt mit belegter Kennung zeigt.

`PRV-CT-164` erhält zwei Läufe mit einer Ablösung, einen vor und einen nach dem Aufgeben: `adopt` durch B gelingt.

**W-4 (F-4).** SPEC-675 Nr. 5:

```text
releaseOwnership(context, commandId, resourceId: UUID, targetIdentity: Text, causeCode: Text): Long
```

> Die Antwort ist die neue `desiredVersion`.

Den Stand liest die Fachdomäne mit `resource`.

**W-5 (F-5, F-9 c)).** SPEC-675 Nr. 4 e), nach „… hält die Bibliothek diese als **Ersatzbefund** an der Ressource
fest.“:

> Er entsteht nicht, wenn das Objekt nach a) nach einem eigenen `DELETE` erschienen ist und dem Eintrag deshalb nicht
> widerspricht; dort gilt a) allein. Er entfällt mit dem Aufgeben und

Der bisherige Folgesatz schließt an: „…, sobald ein späteres Lesen etwas anderes zeigt; …“. `PRV-CT-165` erhält: „neues
Objekt nach eigenem `DELETE`: `identityChanged` falsch, `OBJECT_VERSION_CONFLICT`, die Löschfreigabe bleibt“.

**W-6 (F-6).** SPEC-675 Nr. 4 e) (3), letzter Satz:

> Die Vorschau weist auch jeden noch geschuldeten Entzug aus, einschließlich eines Deaktivierens, und die ausstehende
> Behandlung nach `DISABLE` oder `REMOVE`.

**W-7 (F-7, F-2).** In der Frage unter „Ja“, statt „Bis zur Übernahme ändert sie nichts. Offene Sperren und Entzüge
gehen nicht verloren; sie wirken auf das neue Konto, sobald es übernommen ist.“:

> Bis zur Übernahme ändert sie nichts; auch eine Sperre wirkt so lange nicht auf das neue Konto. Offene Sperren und
> Entzüge bleiben bestehen und wirken auf das neue Konto, sobald es übernommen ist. Die zweite Person sieht sie vorher.

Statt des letzten Satzes unter „Ja“:

> Dass das alte Konto nicht nur umbenannt wurde, muss die Fachdomäne vorher prüfen. Übersieht sie es, bleibt das alte
> Konto aktiv, und seine Sperre gilt als erledigt, weil sie am neuen Konto ausgeführt wurde. Ist bei einem früheren
> Aufruf nicht zu klären, ob er gewirkt hat, bleibt auch dieser Weg zu: Die Bibliothek schreibt dort nicht mehr, und
> der Betreiber handelt am Ziel.

**W-8 (F-8).** In den Konsequenzen, statt „auch wenn ein technischer Zugang …“ bis zum Ende des Punkts:

> und übergibt im Sicherheitskontext jeweils die handelnde Person. Ruft sie die Bibliothek für beide unter demselben
> technischen Principal auf, ist jede Übernahme `FOUR_EYES_VIOLATION`.

**W-9 (F-9).** (a) `PRV-CT-164`: „dazu eine vorrangige Schutzmaßnahme mit `DISABLED`“. (b) In (4): „mit einer eigenen
Anlage in `APPLIED` oder mit nach SPEC-677 Nr. 3 belegter Wirkung“. (d) Punkt 2 der Entscheidung: „Stimmt diese nicht
mit dem letzten Lesen überein, passiert nichts.“ (f) In (2) nach „auch mit eigenem Merkmal“:

> (Lesart zu [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c): Ohne
> gespeicherte Kennung gibt es keine passende, und das Merkmal allein kann aus einer Sicherung stammen)

## Antworten

**1. Verschwindet etwas, oder lassen sich die vier Augen umgehen?**

| Weg | Ergebnis |
|---|---|
| Geschuldeter Entzug, Schutzmaßnahme | bleiben an der Ressource; verloren sind sie allein für ein umbenanntes altes Konto (F-2) |
| Restore-Sperre | unberührt; Erweiterndes bleibt `HELD` |
| Ausstehende Behandlung | bleibt offen, hält Bindung und Ressource; Ende nur durch Ausführen, `KEEP`, Entscheidung oder Abwesenheit |
| Dieselbe Person gibt erneut auf, damit der Vermerk wechselt | `OWNERSHIP_MISSING`, der Vermerk bleibt |
| Übernahme vor dem Aufgeben freigeben lassen | trägt nicht: Das Aufgeben erhöht `desiredVersion`, die Freigabe gilt der alten |
| Ablösung oder Restore dazwischen | Der Vermerk geht über; ohne ihn besteht der Beleg wieder |
| Neue Vorlage mit anderem Konto | `targetIdentity` weicht ab, kein Aufruf |
| Zwei Principals derselben Person, ein gemeinsamer technischer Zugang | nicht erkennbar bzw. gesperrt (F-8) |

**2. Offener Aufruf und verspätete eigene Anlage.** Richtig gelöst: `calls` sperrt, bis die Spätwirkung ausgeschlossen
ist. Dass der Weg bei dauerhaft unbekanntem Ausgang zubleibt, ist vertretbar, denn das Lastenheft verlangt den Nachweis,
und ein Aufgeben dürfte ihn nicht ersetzen. Dem Operator ist es nicht gesagt (F-7).

**3. Alte Entzüge am neuen Konto.** Richtig, soweit die Vorschau sie zeigt (F-6). Ein alter `ABSENT`-Bedarf löscht das
neue Konto nicht: Das Aufgeben beendet die Löschfreigabe, das Löschen über das Merkmal ist ausgeschlossen, und nach der
Übernahme braucht es eine neue Freigabe, die diesen Bedarf nennt.

**4. Umbenanntes Konto.** Der Hinweis genügt nicht (F-2). Mindestens gehören Pflicht und Folge in Spezifikation und
Frage. Die Prüfung am Bestandslauf empfehle ich; vollständig ist auch sie nicht.

**5. Nachbarn.**

| Nachbar | Ergebnis |
|---|---|
| [ADR-0189](../plan/adr/0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md) | verträglich; der Merkmalsbefund ist ausgeschlossen |
| [ADR-0190](../plan/adr/0190-form-eines-entziehenden-bedarfs.md) | verträglich |
| [ADR-0191](../plan/adr/0191-entzug-ohne-lebenden-bedarf-aufgeben.md) | verträglich; das Kennzeichen sollte enden (F-9 e)) |
| [ADR-0193](../plan/adr/0193-anfangsgeheimnis-bei-der-anlage.md) | Ausnahme nach eigenem `DELETE` fehlt (F-5). `WriteOperation.targetIdentity` verlangt hier nichts: Die neue Sollversion leert ältere Aufträge, und jeder Abgleich setzt die Kennung neu |
| Löschfreigabe | endet richtig; `KEEP` bleibt richtig |
| Löschumfang | Lücke in der Aufzeichnung (F-4), sonst geschlossen |
| Restore | sperrt in beiden Lagen; eine Löschfreigabe der Sicherung lebt auf, trifft das neue Konto aber nicht |
| `iam` | richtig abgewiesen |
| Lastenheft | trägt es ohne Änderung, mit der Lesart in W-9 (f) |

**6. Zeitpunkt und Frage 4.** Ja, vor dem ersten Signaturstand entscheiden: Neue Operation und neuer Wert in
`AuthorityOperation` treffen Verträge, die Fachdomänen selbst umsetzen. Zwingend ist es vor der ersten
Veröffentlichung. Die Frage ist verständlich und richtig gestellt, aber erst mit W-7 vollständig.

## Negativbefunde

- **Decken-Regel:** Der Entwurf der Spezifikation nennt weder ADR noch Slice noch Welle.
- **Accepted-ADRs:** keine wird geändert.
- **Fremdes Konto:** Kein Ablauf gefunden, in dem die Bibliothek ein nicht übernommenes Konto ändert.
- **Kennungen:** `PRV-CT-164` bis `-166` und `THR-512` sind frei.
- **Alternativen:** fünf mit tragfähigen Gründen. Die getrennte Übernahme durch eine zweite Person ist die richtige
Wahl.

## Verdikt

**Noch nicht vorlagereif.** Der Ansatz trägt. Vor der Vorlage sind F-1 bis F-7 zu übernehmen, alle mit fertigem
Wortlaut; F-8 und F-9 empfehle ich gleich mitzunehmen. Eine kurze Nachschau an F-1 bis F-3 genügt.
