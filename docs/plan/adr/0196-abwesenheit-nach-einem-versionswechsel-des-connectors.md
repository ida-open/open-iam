# ADR-0196: Nach einem Versionswechsel des Connectors zählt ein Fehlen erst nach einem Vorfinden

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), f), i), j),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a), c), e),
[ADR-0154](0154-connector-identitaet-und-version-in-der-zielbindung.md),
[ADR-0156](0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md),
[ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md),
[ADR-0170](0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md),
[ADR-0177](0177-vertragsmodul-und-konfiguration-des-connectors.md),
[ADR-0185](0185-pruefwert-nach-dem-restore.md) — bleiben, werden ergänzt;
[ADR-0197](0197-abwesenheit-einer-ressource-bestaetigen.md) — gibt den Ausweg für von Hand gelöschte Objekte

**Supersedes:** — (ADR-0185 nennt als Grenze, dass ein Versionswechsel keinen Nachweis `PTC-CT-08` verlangt und zwei
Versionen ein Stand sind. Beides gilt weiter.)

**Schärft:**
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3 c) und Nr. 5 b),
[SPEC-676](../../../spec/specification.md#spec-676--sollzustand-konflikte-und-schutzmaßnahmen) Nr. 1 a), b), g),
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 4,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 3,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

Die ADR hat zwei Teile, die einzeln angenommen werden können. Beide beantworten Fragen der externen Fachdomäne Open NET.

## Teil A: Versionswechsel des Connectors

### Kontext

Ein Betreiber bindet eine neue Version desselben Connectors ein. Die Bindung ist gesperrt, bis zwei Personen die neue
Version freigeben. Die Vertragsfälle sind für die neue Version bestanden, aber sie prüfen allein Objekte, die diese
Version selbst angelegt hat. Findet sie die Objekte der alten nicht, etwa weil sie Namen anders bildet, liefert sie
`ABSENT`. Geprüft wurde, ob eine andere Regel das abfängt:

| Regel | Hilft sie? |
|---|---|
| `PTC-CT-08` (`SPEC-675` Nr. 5 b)) | Nein, verlangt nur bei anderer `connectorId` oder anderem `configurationDigest` |
| `ABSENT` ist nach der Freigabe mehrdeutig (dort) | Nein, gilt nur nach „einer solchen“ Freigabe |
| `ABSENT` unter einem Zugang, der die Ressource nie zeigte (`SPEC-675` Nr. 6) | Nein, der Zugang ist derselbe |
| Eigentumsnachweis (`SPEC-675` Nr. 4) | Nein, er macht ein Fehlen nicht mehrdeutig |
| Bestandslauf (`SPEC-679` Nr. 1) | Nein, dieselbe Version findet dort ebenso wenig |
| Bestätigung nach offenem Aufruf oder Restore (`SPEC-677` Nr. 3 f)) | Nein, beides liegt nicht vor |

**Folge heute:** Ein Entzug wird `VERIFIED`, obwohl der Zugang im Ziel besteht. Gibt die Fachdomäne eine fehlende
Ressource zur Wiederherstellung frei, entsteht ein zweites Objekt. Findet die neue Version das Objekt, aber ein Mitglied
oder einen Feldwert nicht, gilt auch dessen Entzug als erledigt.

**Bedrohung:** Ein entzogener Zugang besteht unbemerkt weiter.

### Entscheidung

Wir wählen: **Nach der Freigabe einer anderen Version zählt ein Fehlen erst, wenn die neue Version das Objekt einmal
gezeigt hat. Ein Nachweis zwischen den Versionen ist nicht nötig.**

1. **Ganze Ressource:** Es gilt dieselbe Regel wie nach einer neuen Konfiguration und nach einer Ablösung, mit denselben
   Ausnahmen: nie angelegt, zuletzt verifiziert abwesend, Anlage nachweislich ohne Wirkung.
2. **Mitglied oder Feldwert:** Es gilt dieselbe Regel wie nach einem Wechsel des Zugangs. Der Entzug wird gesendet, auch
   wenn das Lesen den Inhalt nicht zeigt, und ist erst nach `APPLIED` und erneutem Lesen erledigt.
3. **Nichts hält auf.** Die Freigabe verlangt keinen neuen Nachweis. Was die neue Version zeigt, entzieht sie sofort.
4. **Rückwechsel** ist ein Wechsel wie jeder andere.

### Geprüfte Abläufe

| Ablauf | Ergebnis |
|---|---|
| Neue Version zeigt das Objekt | Mit dem ersten Lesen ist alles wie vorher; ein Entzug läuft im selben Auftrag |
| Neue Version zeigt es nicht, es besteht | Entzug nicht `VERIFIED`, keine Anlage, gemeldet, Schutzmaßnahme zusätzlich als blockiert |
| Objekt vorher von Hand gelöscht | Ebenso; Ausweg nach ADR-0197 |
| A nach B nach A, unter B angelegt | A muss das Objekt einmal zeigen |
| A nach B nach A, unter B nie gelesen | Bleibt offen, bis A es zeigt |
| Restore auf einen Stand mit A, eingebunden ist B | Die Bindung ist gesperrt; nach der Freigabe von B gilt Nr. 1 für jede Ressource der Sicherung |
| Restore, eingebunden ist eine ältere Version als vorher | Nicht erkennbar, siehe Grenzen |
| Dringender Entzug während der Versionssperre | Wartet wie bisher allein auf die Freigabe, nicht auf einen Nachweis |

### Akzeptierte Grenzen

- Bindet der Betreiber nach einem Restore eine ältere Version ein, als zuletzt lief, und nennt die Sicherung dieselbe,
  gibt es keine Freigabe und keinen Schutz. ADR-0177 verlangt schon, nach einem Restore keine ältere Komposition zu
  fahren; Nr. 3 c) nennt es jetzt auch für die Version.
- Was nach der Sicherung entstand, kennt die Bibliothek nicht. Zeigt es die neue Version nicht, bleibt es unbemerkt, wie
  nach jedem Restore.
- `iam` bleibt unverändert: Die neue Version gilt dort mit der Komposition des Betreibers, ohne Freigabe. Dieselbe Lücke
  besteht dort dem Grunde nach; die Regeln zum Vorfinden gelten für `iam` auch sonst nicht.

### Frage an den Operator (Teil A)

**Anforderung:** Keine. Das Lastenheft bleibt, wie es ist.

**Technik:** Soll die Bibliothek nach dem Einbau einer neuen Connector-Version ein fehlendes Objekt erst dann als
gelöscht ansehen, wenn die neue Version dieses Objekt vorher einmal gezeigt hat?

- **Ja (Empfehlung):** Ein entzogener Zugang gilt nicht mehr fälschlich als entfernt, nur weil die neue Version ihn
  nicht findet. Alles, was sie findet, läuft sofort. Der Einbau einer Version braucht keinen zusätzlichen Test. Für die
  eigene Kontenverwaltung von Open IAM ändert sich nichts: Findet dort eine neue Version ein Konto nicht mehr, kann ein
  Entzug weiter fälschlich als erledigt gelten.
  Nachteil: Hat jemand das Objekt vor dem ersten Lesen von Hand gelöscht, bleibt sein Entzug offen, bis zwei
  Personen das Fehlen bestätigen (ADR-0197). Ohne diesen Ausweg bleibt er offen und gemeldet.
- **Nein:** Der Hersteller des Connectors muss selbst sicherstellen, dass jede Version alte Objekte findet. Tut er es
  nicht, meldet die Bibliothek einen Entzug als erledigt, der es nicht ist.

### Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — `PTC-CT-08` auch zwischen Versionen für die Freigabe verlangen | Der Fehler fällt vor dem Einbau auf | Fehlt der Nachweis, bleibt die Bindung gesperrt, und jeder Entzug wartet; die alte Version läuft nicht mehr. Aufwand bei jedem Release, auch für jede übersprungene Version und den Rückwechsel |
| **B — Fehlen mehrdeutig bis zum Vorfinden (gewählt)** | Kein Aufwand je Release, hält nichts auf, was sichtbar ist; dieselbe Regel wie bei Konfiguration und Zugang | Von Hand gelöschte Objekte brauchen eine Bestätigung |
| C — beides | Zwei Sicherungen | Alle Nachteile von A |
| D — Pflicht der Fachdomäne, nur dokumentieren | Nichts zu bauen | Der Fehler bleibt still; „verifiziert“ wäre keine geprüfte Aussage |
| E — wie B, aber ein bestandener `PTC-CT-08` hebt die Mehrdeutigkeit auf | Weniger Bestätigungen | Ein Nachweis von B nach C sagt nichts über Objekte, die A schrieb und B nur las. Die Bibliothek müsste je Ressource jede schreibende Version führen. Nach einer neuen Konfiguration hebt er sie auch nicht auf |

**ADR-0195:** Ein Nachweis zwischen Versionen passt dort nicht hinein. Die Liste nennt Operationen, die nicht laufen;
hier läuft jede, und zweifelhaft ist allein ein Leseergebnis. Teil A verlangt ohnehin keinen Nachweis.

## Teil B: Neue Ressource nach einem abweichenden Aufbau

### Kontext

Beim Aufbau liest die Fachdomäne alle lebenden Bedarfe und übergibt sie. Stimmen sie mit den geführten überein, ist jede
Ressource belegt, und Entfernungen dürfen laufen. Bei einer Abweichung ist keine belegt. Danach gilt eine neue Ressource
als belegt, „wenn der Aufbau nach a) (1) festgeschrieben ist“. Ob das auch ein abweichender ist, sagt der Text nicht.

Geprüft wurde die Lesart „ja, weil die Abweichung nur schon geführte Bedarfe betrifft“:

| Fall | Trägt die Lesart? |
|---|---|
| Ein geführter, nicht genannter Bedarf wechselt später auf die neue Ressource | Ja. Er ist dort geführt und verhindert das Entfernen |
| Ein genannter Bedarf fehlt, weil sein Quellobjekt nicht besteht | Ja. Ohne Quellobjekt gibt es den Bedarf nicht; entsteht es, erfasst ihn eine reguläre Änderung |
| Die Fachdomäne hat ihren Bestand nur zum Teil gelesen | **Nein** |

Zum letzten Fall: Der Aufbau übersieht zwei lebende Bedarfe, den geführten x und den nie erfassten z. Wegen x weicht er
ab. Später entsteht durch einen Bedarf d die neue Ressource, die auch z verlangt. Nach der Lesart ist sie belegt.
Entfällt d, wird entfernt, was z noch braucht. Die Bibliothek hatte die Abweichung gesehen und trotzdem vertraut.

### Entscheidung

Wir wählen: **Eine neue Ressource ist belegt, wenn ein Aufbau mit übereinstimmender Menge festgeschrieben ist.** Nach
einem abweichenden ist sie es nicht, gleich ob sie in ihm oder danach entsteht. Ein früherer übereinstimmender Aufbau
gilt weiter, auch wenn ein späterer abweicht, außer für eine Ressource, die in diesem späteren erst entsteht; das
entspricht den vorhandenen Belegen, die dann ebenfalls bleiben.

**Mehr als eine Klarstellung:** Der Text lässt beide Lesarten zu, und die Wahl ändert, ob entfernt wird. Sie folgt aus
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e): Bei unvollständiger
Bedarfsermittlung bleibt die Ressource für Entfernungen gesperrt. Eine Abweichung lässt offen, ob sie vollständig war.

**Weg zurück:** Die Fachdomäne klärt die Abweichung, nennt den entfallenen Bedarf ausdrücklich und wiederholt den
Aufbau. Danach sind alle Ressourcen belegt, und Zurückgehaltenes läuft. Für einzelne genügt die Nachermittlung.

**Preis:** Bis dahin wird auch an neuen Ressourcen ein gefolgerter Entzug zurückgehalten und gemeldet. Das gilt nach
einem abweichenden Aufbau für die vorhandenen schon heute.

### Frage an den Operator (Teil B)

**Anforderung:** Keine.

**Technik:** Hat die Fachdomäne ihren Bestand übergeben und passte er nicht zu dem der Bibliothek: Soll die Bibliothek
auch bei später neu angelegten Ressourcen erst dann von sich aus entfernen, wenn eine Übergabe übereinstimmt?

- **Ja (Empfehlung):** Es wird nichts entfernt, was vielleicht noch gebraucht wird. Bis die Übergabe stimmt, bleiben
  manche Entzüge auch an neuen Ressourcen liegen und werden gemeldet.
- **Nein:** Neue Ressourcen laufen sofort voll mit. War die Übergabe unvollständig, kann ein noch gebrauchter Zugang
  entfernt werden.

### Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — jeder festgeschriebene Aufbau genügt | Entzüge an neuen Ressourcen laufen sofort | Vertraut einer Ermittlung, deren Abweichung bekannt ist; das Beispiel oben |
| **B — allein ein übereinstimmender (gewählt)** | Dieselbe Bedingung für alte und neue Ressourcen | Neue warten bis zum berichtigten Aufbau |
| C — nur belegt, wenn die Abweichung ein fehlendes Quellobjekt ist | Weniger Wartende | Eigene Fallunterscheidung und ein weiterer gespeicherter Befund für einen Zustand, den die Fachdomäne ohnehin berichtigt |

## Konsequenzen

- Positiv: `VERIFIED` heißt nach einem Versionswechsel dasselbe wie vorher.
- Negativ, akzeptiert: Nach jedem Versionswechsel braucht jede Ressource ein Lesen, bevor ihr Fehlen zählt. Ein
  Bestandslauf unmittelbar nach der Freigabe erledigt das für alles, was besteht; die Anwenderdokumentation empfiehlt
  ihn.
- Negativ, akzeptiert: Ein Entzug eines schon fehlenden Mitglieds kostet nach dem Wechsel einen Aufruf.
- Negativ, akzeptiert: Ein Kennzeichen eines aufgegebenen Entzugs überdauert den Versionswechsel. Es endet allein unter
  der Version, aus der es stammt.
- Keine Änderung an Ports, Typen oder Fehlercodes. Je Ressource kommt die Version zum letzten bestätigten Stand, zu den
  seither gesendeten Aufrufen und zum Kennzeichen hinzu.

## Fitness Function

| Zusage | Prüfung |
|---|---|
| Fehlen zählt nach dem Versionswechsel erst nach einem Vorfinden, auch beim Rückwechsel und nach einem Restore | `PRV-CT-168` in `make contract-test` |
| Entzug eines nicht gezeigten Inhalts wird gesendet | `PRV-CT-169` in `make contract-test` |
| Neue Ressource nach abweichendem und nach übereinstimmendem Aufbau | `PRV-CT-170` in `make contract-test` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text.

- Abweichung: Der Satz zu `SPEC-677` Nr. 4 steht hinter dem folgenden Satz und schließt so die Abweisung durch das Ziel
  ein.

**SPEC-675 Nr. 3 c),** nach „Der Betreiber beendet alte Instanzen vor dem Versionswechsel.“ (Teil A):

> Nach einem Restore bindet er keine ältere Version eines Connectors ein, als zuvor lief.

**SPEC-675 Nr. 5 b),** der Satz „Nach einer solchen Freigabe gilt `ABSENT` …“ beginnt und endet so; die Aufzählung der
Ressourcen dazwischen und der folgende Satz bleiben (Teil A):

> Nach einer Freigabe bei einer Fachdomäne außer `iam`, deren Stand oder `connectorVersion` von den zuletzt
> freigegebenen abweicht, auch beim Rückwechsel, gilt `ABSENT` für jede Ressource der Bindung, die […], wie nach einer
> Ablösung (Nr. 7 c)) als mehrdeutig, bis ein nach der Freigabe mit der freigegebenen Umsetzung und Konfiguration
> begonnenes Lesen sie gezeigt hat, mit den dort genannten Ausnahmen. Einen Nachweis `PTC-CT-08` verlangt eine andere
> `connectorVersion` allein nicht.

**SPEC-677 Nr. 4,** nach „bis der Aufruf unter dem aktuellen Zugang `APPLIED` ist.“ (Teil A):

> Für diese Regel, auch wo Nr. 7 a) und Nr. 8 auf sie verweisen, zählt eine andere `connectorVersion` derselben
> `connectorId` als die freigegebene wie ein anderer Zugang.

**SPEC-679 Nr. 3,** nach „dazu die des letzten bestätigten Stands und des Aufrufkontexts“ (Teil A):

> , beim letzten bestätigten Stand, bei jedem seither gesendeten Aufruf und beim Kennzeichen eines aufgegebenen Entzugs
> samt `connectorVersion`

**SPEC-676 Nr. 1 b),** letzter Satz (Teil B):

> Eine neue Ressource ist belegt, wenn ein Aufbau nach a) (1) mit übereinstimmender Menge festgeschrieben ist und
> seither kein Aufruf nach c) (2) die ganze Fachdomäne erfasst hat. Ein abweichender Aufbau genügt dafür nicht. Einem
> früheren übereinstimmenden nimmt er nichts für Ressourcen, die danach durch eine reguläre Änderung entstehen; für
> eine, die in ihm entsteht, gilt a) (3).

**SPEC-676 Nr. 1 a) (3),** nach „entsteht kein Beleg“ (Teil B):

> , bei (1) auch nicht für eine Ressource, die in diesem Aufbau erst entsteht, gleich ob ein früherer übereinstimmte

**SPEC-676 Nr. 1 g),** Zeile 5, Spalte „Beleg, andere Fachdomäne“ (Teil B):

> bleibt; entsteht allein für eine neue Ressource nach übereinstimmendem Aufbau (b))

**SPEC-679 Nr. 3:** „der festgeschriebene Aufbau“ heißt „der mit übereinstimmender Menge festgeschriebene Aufbau“
(Teil B).

**SPEC-682 Nr. 1:**

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-168` | c), e), f), i), j) | Fake-Connector in den Versionen A und B mit gleicher `connectorId` und gleichem Wert; B zeigt steuerbar Objekte von A nicht. Ohne Nachweis `PTC-CT-08` gelingt die Freigabe von B, als erneute Vorlage der gesperrten Bindung und als neue Fassung. **Nicht gezeigt:** Entzug, `DELETE` mit Löschfreigabe und Schutzmaßnahme `ABSENT` nicht `VERIFIED`, `WRITE_LOCKED`, gemeldet, die Schutzmaßnahme auch `PROTECTIVE_MEASURE_BLOCKED`; bei verlangter Anwesenheit auch nach `RESTORE` keine Anlage; ein vollständiger Bestandslauf ohne das Objekt und ein zweites `ABSENT` ändern nichts. **Gezeigt:** Der Entzug läuft im ersten Auftrag nach der Freigabe; ein späteres `ABSENT` zählt. **Ausnahmen:** nie angelegt und vor dem Wechsel verifiziert gelöscht: Anlage läuft. **Rückwechsel:** unter B angelegt, danach A, das es nicht zeigt: wie nicht gezeigt. **Restore** mit Angabe auf den Stand mit A, eingebunden B: nach der Freigabe von B ebenso. Fachdomäne `iam`: unverändert, `ABSENT` nach dem Wechsel erfüllt den Entzug |
| `PRV-CT-169` | e), f) | B zeigt die Ressource, aber weder ein unter A bestätigtes Mitglied noch einen Feldwert; beide sind zu entziehen: genau je ein Entzug wird gesendet, `VERIFIED` erst nach `APPLIED` und Lesen; bei `REJECTED` `QUARANTINED` und gemeldet. Ebenso, wenn A das Mitglied hinzugefügt hat (`APPLIED`) und vor dem Lesen danach endete. Nach einem Stand, den B bestätigt hat, genügt für den nächsten Entzug das Lesen. Ein unter A aufgegebener Entzug: Ein Lesen unter B, das den Inhalt nicht zeigt, beendet das Kennzeichen nicht. Fachdomäne `iam`: unverändert, kein Aufruf für ein nicht gezeigtes Mitglied |
| `PRV-CT-170` | c), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e) | **Abweichend** wegen eines nicht genannten geführten Bedarfs und in eigenem Lauf wegen eines genannten ohne Quellobjekt; eine Ressource entsteht im Aufbau, eine danach regulär. Entfällt je ein Bedarf für ein Mitglied: zurückgehalten, gemeldet, kein Aufruf. Wiederholter Aufbau mit übereinstimmender Menge: Beide Entzüge laufen; eine danach entstandene Ressource ist belegt. Ein weiterer abweichender Aufbau ändert daran nichts: Eine danach regulär entstandene ist belegt, eine in ihm entstandene nicht. Nach einem Aufruf nach c) (2) ist eine neue nicht belegt |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Versionswechsel macht `ABSENT` nicht mehrdeutig; nur bei erneuter Vorlage, nicht bei neuer Fassung (je eine) | `PRV-CT-168` |
| Rückwechsel zählt nicht als Wechsel | `PRV-CT-168` |
| Die Regel für die ganze Ressource gilt auch für `iam` | `PRV-CT-168` |
| Freigabe verlangt `PTC-CT-08` für die Version | `PRV-CT-168` |
| Bestandslauf ohne das Objekt beendet die Mehrdeutigkeit | `PRV-CT-168` |
| Auch nie angelegte Ressourcen werden mehrdeutig | `PRV-CT-168` |
| Vorfinden vor der Freigabe zählt | `PRV-CT-168` |
| Entzug eines nicht gezeigten Inhalts gilt ohne Aufruf als erfüllt | `PRV-CT-169` |
| Allein der letzte bestätigte Stand zählt, nicht ein seither gesendeter Aufruf | `PRV-CT-169` |
| Die Regel gilt auch nach einem unter B bestätigten Stand; auch für `iam` (je eine) | `PRV-CT-169` |
| Ein Lesen unter B beendet das Kennzeichen eines unter A aufgegebenen Entzugs | `PRV-CT-169` |
| Abweichender Aufbau belegt eine neue Ressource; die in ihm entstandene (je eine) | `PRV-CT-170` |
| Abweichender Aufbau hebt einen früheren übereinstimmenden auf | `PRV-CT-170` |
| Nach einem früheren übereinstimmenden Aufbau ist auch die in einem abweichenden entstandene belegt | `PRV-CT-170` |

## Sicht

Die Sicht ändert sich nicht: Weder Komponente noch Vertrauensgrenze kommen hinzu.

## Gesucht nach

`connectorVersion`, `CONNECTOR_VERSION_CHANGED`, `PTC-CT-08`, „Stand“, `ABSENT`, „mehrdeutig“, „Wechsel des Zugangs“,
„aktueller Zugang“, „Rückwechsel“, „Restore … wartet“, „Vollständigkeitsbeleg“, „Aufbau“, „neue Ressource“ in
Lastenheft, Spezifikation, ADRs und Plänen. Gelesen: `SPEC-674` Nr. 3 und Nr. 4 e), `SPEC-675` Nr. 3 bis 7, `SPEC-676`
Nr. 1, `SPEC-677` Nr. 2 bis 5, 7 und 8, `SPEC-678` Nr. 1 und 2, `SPEC-679` Nr. 1 bis 4, `SPEC-682`.

Unverändert bleiben die Fälle zur Versionssperre (`PRV-CT-28` bis `PRV-CT-31`), der Stand und das Kennzeichen nach einem
Restore (`SPEC-675` Nr. 3 b)) sowie der Aufrufkontext unbekannter Ausgänge (`SPEC-677` Nr. 3).

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass nach Versionswechseln regelmäßig viele Ressourcen bestätigt werden müssen; dann ist
  Alternative E neu zu prüfen.
- Ein Connector der Fachdomäne `iam` findet nach einem Release Objekte der früheren Version nicht.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`, Anlass sind zwei Fragen von Open NET. Befunde des Reviews gemeinsam mit dem
  Entwurf der Spezifikation eingearbeitet.
- 2026-12-23: `Accepted` durch den Operator.
