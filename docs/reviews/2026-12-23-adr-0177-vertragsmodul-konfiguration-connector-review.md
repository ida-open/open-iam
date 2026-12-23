# Review-Report: ADR-0177 (Vertragsmodul und Konfiguration des Connectors) — 2026-12-23

**Review-Art:** Design — Entwurf gegen Lastenheft, Spezifikation und die Nachbar-ADRs.

**Gegenstand:** [ADR-0177](../plan/adr/0177-vertragsmodul-und-konfiguration-des-connectors.md) in `35dec1da4` auf dem
Zweig `plan-start`, Teil A und Teil B getrennt.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) in Version 0.120.0
- SPEC-110, SPEC-119 Nr. 3, SPEC-166, SPEC-453, SPEC-674 bis SPEC-680, SPEC-682, ARC-223
- [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) mit eingearbeitetem F-8 (`b56a56739`),
  [ADR-0169](../plan/adr/0169-abloesung-und-stilllegung-einer-zielbindung.md)
- [Erster Bericht](2026-12-23-adr-0174-externe-fachdomaenen-review.md), F-7 bis F-9 und F-11, und der
  [Nachtrag zu 4b](2026-12-23-adr-0174-punkt-4b-nachtrag.md)

Alle Abläufe sind aus dem Text hergeleitet, keiner ist ausgeführt.

---

## A. Findings

„Blockiert“ heißt: vor der Vorlage an den Operator einarbeiten. Die übrigen Befunde kann der Verfasser mitnehmen.

| ID | Teil | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|---|
| F-1 | B | HIGH, blockiert | Nach einer Freigabe mit anderem Wert kann die Bindung nichts Neues mehr anlegen. `ABSENT` gilt „für jede Ressource der Bindung“ als mehrdeutig, bis ein Lesen sie gezeigt hat. Ablauf: Der neue Wert ist freigegeben, ein neuer Bedarf verlangt eine Anlage, das Lesen ergibt richtig `ABSENT`. Die Ressource wurde nie angelegt, also greift keine der beiden Ausnahmen. Der Auftrag endet mit `WRITE_LOCKED` in `QUARANTINED`, auch nach `RESUME`. Die Ablösung begrenzt die Regel auf Ressourcen mit Eigentumsnachweis oder einer Operation in `APPLIED` oder `UNKNOWN`. Der Fehler steht schon in meinem Wortlaut im Nachtrag zu 4b. | SPEC-675 Nr. 7 c) | [ADR-0177](../plan/adr/0177-vertragsmodul-und-konfiguration-des-connectors.md) · „gilt `ABSENT` für jede Ressource der Bindung“ | ja, `PRV-CT-105` erweitert | Regel weiter als ihr Vorbild |
| F-2 | B | HIGH, blockiert | Nach einem Restore kann ein Entzug zu Unrecht als erfüllt gelten. Ablauf: Die Sicherung nennt den Wert V1 und eine noch nicht gesendete Anlage. Danach wird V2 mit anderer Schreibweise freigegeben und legt das Objekt an. Nach dem Restore gilt V1, und dessen Nachweis ist vorgehalten. Ein Entzug liest unter V1 `ABSENT`. Eigentumsnachweis und gesendete Operation fehlen in der Sicherung, also gilt die Abwesenheit, und der Entzug ist erfüllt. Der Zugriff im Ziel besteht weiter. Gibt der Betreiber stattdessen die Anlage frei, entsteht ein zweites Objekt. `PTC-CT-08` prüft allein, dass der neue Wert die Objekte des alten liest, nicht umgekehrt. Bei der Ablösung fehlt nach dem Restore meist der alte Connector, hier ist er eingebunden. Meine Aussage im Nachtrag, der Nachweis gelte in beide Richtungen, war für neu angelegte Objekte falsch. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) und j), SPEC-682 Nr. 2 | [ADR-0177](../plan/adr/0177-vertragsmodul-und-konfiguration-des-connectors.md) · „die Komposition hält deren Nachweise vor“ | ja, `PRV-CT-105` erweitert | Nachweis nur in einer Richtung |
| F-3 | B | HIGH, blockiert | Für `iam` geht die Konfiguration als Teil des Nachweises verloren. „Die Konfiguration ist die mit dem `configurationDigest` der Bindung“ gilt ohne Ausnahme, und für `iam` ist der Wert immer leer. Ablauf: Zwei Ziele derselben Art haben verschiedene `settings`, etwa `clusterWideBindings`. Nachgewiesen ist eine Garantie allein für das erste. Beide Bindungen tragen den leeren Wert, also gilt der Nachweis auch für das zweite, und eine nicht nachgewiesene Garantie hebt dort eine Schreibsperre auf. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) und l), SPEC-453 Nr. 3, SPEC-674 Nr. 4 | [ADR-0177](../plan/adr/0177-vertragsmodul-und-konfiguration-des-connectors.md) · Entwurf zu SPEC-678 Nr. 2 | ja, eigener Lauf | Ausnahme für `iam` fehlt an einer Folgestelle |
| F-4 | B | MEDIUM | Der Entwurf sagt nicht, was gilt, wenn der Connector den Mangel erst nach einem gesendeten Aufruf bemerkt. Wer den Vertrag hält, lädt und prüft vorher, dann tritt das nicht ein. Ein Connector, der beim zweiten Teilschritt nachlädt, könnte aber `RETRYABLE` melden, und die Bibliothek nähme an, dass nichts gewirkt hat. | SPEC-677 Nr. 3 | [ADR-0177](../plan/adr/0177-vertragsmodul-und-konfiguration-des-connectors.md) · „`apply` ist `RETRYABLE`“ | ja, `PTC-CT-13` erweitert | Grenze der Zusage nicht genannt |
| F-5 | B | MEDIUM | Der fehlende Nachweis ist außerhalb der Aufträge unsichtbar. `BindingView.findings` nennt zur Umsetzung allein `PORT_NOT_CONFIGURED` und `CONNECTOR_VERSION_CHANGED`, und die Initialisierung meldet ihn nicht. Nach einem Restore erscheint die Bindung ohne Befund, bis der erste Auftrag wartet. | SPEC-675 Nr. 3 b) und Nr. 5 f) | [ADR-0177](../plan/adr/0177-vertragsmodul-und-konfiguration-des-connectors.md) · Entwurf zu SPEC-677 Nr. 2 a) 4. | ja | Lesesicht nicht nachgezogen |
| F-6 | B | LOW | „Wird jede Ressource einmal gelesen, bevor eine Abwesenheit zählt“ ist zu günstig. Ein Lesen genügt nicht, es muss das Objekt zeigen. | SPEC-675 Nr. 7 c) | [ADR-0177](../plan/adr/0177-vertragsmodul-und-konfiguration-des-connectors.md) · Konsequenzen | nein | Folge verkürzt dargestellt |
| F-7 | A | LOW | Drei kleine Ergänzungen zu Client-Bibliothek, Testkit und dem Fall „allein A“, siehe Abschnitt B. | SPEC-674 Nr. 1, SPEC-678 Nr. 2 | [ADR-0177](../plan/adr/0177-vertragsmodul-und-konfiguration-des-connectors.md) · Sicht und Entwurf zu Teil A | nein | Unvollständige Folgestellen |

## B. Wortlaut zu den Befunden

**F-1,** SPEC-675 Nr. 5 b), statt des letzten Satzes:

> Nach einer solchen Freigabe gilt `ABSENT` für jede Ressource der Bindung, die bei der Freigabe einen Eigentumsnachweis
> oder eine Operation in `APPLIED` oder `UNKNOWN` trägt, wie nach einer Ablösung (Nr. 7 c)) als mehrdeutig, bis ein
> Lesen unter dem neuen Wert sie gezeigt hat, mit den dort genannten Ausnahmen.

`PRV-CT-105` zusätzlich: „Nach der Freigabe legen ein neuer Bedarf und eine vorher nie gesendete Anlage ihr Objekt an“.
Rote Mutation: „`ABSENT` ist nach der Freigabe auch für eine nie angelegte Ressource mehrdeutig“.

**F-2,** SPEC-675 Nr. 3, nach dem Satz zum Vorhalten:

> Den Nachweis eines früheren Werts hält die Komposition allein vor, solange `PTC-CT-08` auch belegt, dass er die
> Objekte liest, die unter jedem später für die Bindung freigegebenen Wert angelegt wurden. Fehlt dieser Beleg, nimmt
> der Betreiber den Nachweis vor der Initialisierung nach einem Restore heraus. Die Bindung wartet dann nach SPEC-677
> Nr. 2 a) 4., bis die Fachdomäne den späteren Wert erneut vorgelegt hat und er freigegeben ist.

Dieselbe Pflicht gehört in die Betriebsdokumentation zum Restore. In den Entscheidungstext, Punkt „Rückwechsel und
Restore“: „Der frühere Wert gilt nur dann ohne neue Freigabe, wenn er auch die später angelegten Objekte findet.“

`PRV-CT-105` zusätzlich: „Restore auf den früheren Stand; unter dem späteren Wert entstand ein Objekt, das der frühere
nicht findet, und dessen Nachweis fehlt: Ein Entzug wartet und ist nicht erfüllt, keine Anlage; nach erneuter Freigabe
des späteren Werts wird der Entzug `VERIFIED`“. `PTC-CT-08` zusätzlich: „für einen früheren Wert, dessen Nachweis nach
dem Wechsel vorgehalten wird, auch umgekehrt“. Eine Rücknahme als neue Fassung braucht das nicht: Ihre Freigabe prüft
das Paar schon in der richtigen Richtung.

**F-3,** SPEC-678 Nr. 2, statt des ersten Halbsatzes:

> Bei einer Fachdomäne außer `iam` ist die Konfiguration die mit dem `configurationDigest` der Bindung; ein leerer Wert
> heißt, dass der Connector keine liest. Für `iam` ist sie die Zielkonfiguration des Betreibers (SPEC-453), und ein
> Nachweis gilt allein für die, zu der er erbracht ist.

SPEC-677 Nr. 2 a) 4., Beginn der Ergänzung, damit `iam` und der leere Wert eindeutig sind:

> Hat die Instanz bei einer Fachdomäne außer `iam` für den freigegebenen `configurationDigest`, auch einen leeren,
> keinen Nachweis, ist das ein lokaler Befund mit `CAPABILITY_MISSING`: …

Fall: zwei Ziele von `iam` derselben Art mit verschiedenen `settings`, Nachweis allein für das erste: Am zweiten zählt
die Garantie als `NONE`. Rote Mutation: „Der Nachweis eines Ziels von `iam` gilt für jede Zielkonfiguration“.

**F-4,** SPEC-678 Nr. 1, am Ende der Ergänzung:

> `RETRYABLE` mit diesem Code sagt zu, dass dieser Aufruf nichts an das Ziel gesendet hat. Nach einem gesendeten
> schreibenden Teilschritt ist das Ergebnis `UNKNOWN`, gleich aus welchem Grund der Connector abbricht.

`PTC-CT-13` zusätzlich: „Ablage fällt nach dem ersten von zwei schreibenden Zielaufrufen eines `apply` aus: nie
`RETRYABLE`“. `PRV-CT-105` zusätzlich: „Der zweite Aufruf eines Versuchs meldet den Code, der erste endete `UNKNOWN`:
Schreibsperre und Aufrufkontext bleiben“.

**F-5,** SPEC-675 Nr. 5 f), in der Klammer zum Befund der lesenden Instanz: „`PORT_NOT_CONFIGURED`,
`CONNECTOR_VERSION_CHANGED` oder bei fehlendem Nachweis für den freigegebenen `configurationDigest`
`CAPABILITY_MISSING`“. SPEC-675 Nr. 3 b), am Ende des Absatzes zur fehlenden Umsetzung:

> Fehlt bei einer solchen Bindung allein der Nachweis für den freigegebenen `configurationDigest`, gilt für Audit,
> Logeintrag und Bericht dasselbe mit `CAPABILITY_MISSING`.

`PRV-CT-105` zusätzlich: „`findings` und Bericht der Instanz ohne Nachweis nennen `CAPABILITY_MISSING`“.

**F-6,** Konsequenzen: „Nach einem Wechsel zählt die Abwesenheit einer verwalteten Ressource erst, wenn ein Lesen sie
unter dem neuen Wert einmal gezeigt hat. Wurde ihr Objekt vorher von Hand gelöscht, bleibt ein Entzug in Quarantäne und
gemeldet.“ Das gilt bei der Ablösung heute schon.

**F-7,** drei Ergänzungen zu Teil A:

- ARC-223: „… und daneben höchstens von der Client-Bibliothek ihres Ziels und einem Vertragsmodul ihrer Fachdomäne“.
  Ohne die Client-Bibliothek widerspricht die Sicht dem Entwurf zu SPEC-674.
- SPEC-674 Nr. 1 a), nach „`blf-api` ab“: „im Test auch von `blf-testing`“. Dort liegen die Fälle `PTC-CT-*`.
- Wird allein A angenommen, hält ein Satz in SPEC-674 Nr. 1 a) die Pflicht fest: „Ändert die Fachdomäne, was der
  Connector über das Vertragsmodul liest, gelten die Nachweise nach SPEC-678 Nr. 2 erst nach neuem Lauf; die Bibliothek
  erkennt die Änderung nicht.“ Mit Teil B entfällt er.

## C. Antworten auf die gestellten Fragen

**1, `RETRYABLE` ohne Versuch und ohne Sperre.** Richtig, solange der Aufruf nichts gesendet hat. Das ist der Regelfall,
weil der Connector vor jedem Zugriff lädt und prüft. Für frühere Aufrufe desselben Versuchs verweist der Entwurf richtig
auf SPEC-677 Nr. 3 und 4; eine bestehende Schreibsperre bleibt. Für einen Abbruch mitten in `apply` fehlt der Satz aus
F-4.

**2, Nachweis fehlt auf einer Instanz.** Fehlt er auf der freigebenden, scheitert die Freigabe, und die geltende Fassung
läuft weiter. Fehlt er auf einer anderen, wartet ein dort übernommener Auftrag höchstens 300 s (SPEC-166) und ist dann
für jede Instanz wieder fällig. Übernimmt ihn dieselbe Instanz erneut, wiederholt sich das. Das verzögert einen Entzug,
verliert ihn aber nicht. Die Bibliothek prüft bei der Freigabe nicht, ob alle Instanzen den Nachweis haben; der Entwurf
sagt richtig, dass das Sache des Betreibers ist.

**3, Ablösung und `PTC-CT-08`.** Trägt. Nr. 7 a) und b) nennen den Wert auf beiden Seiten, und der Fall gilt für beide.
Nach einer Folge V1, V2, V3 liest V3 die Objekte aus V1 nicht nachweislich. Das ist sicher, weil `ABSENT` nach jeder
Freigabe erneut mehrdeutig ist. Offen ist allein die Gegenrichtung nach einem Restore (F-2).

**4, wartende Entzüge.** Vereinbar mit
[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung). Buchstabe j) lässt Entzüge neben
der Restore-Sperre sofort laufen; hier hindert nicht die Sperre, sondern die fehlende technische Grundlage nach e) und
i). Dasselbe gilt schon für eine fehlende Umsetzung. Die Meldung je Auftrag erfüllt e): `PROTECTIVE_MEASURE_BLOCKED` für
eine Schutzmaßnahme, der Befund als unerledigt für jeden anderen Entzug. Damit der Betreiber es vor dem ersten Auftrag
sieht, braucht es F-5.

**5, Abgleich und Grenze.** Mit [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) samt F-8 kein
Widerspruch: `configurationDigest` tritt zur geschlossenen Liste hinzu, der gemeinsame Zähler und das Entfallen der
Vorlage beim Verlassen von `ACTIVE` gelten unverändert, und die erneute Vorlage zählt den Wert nicht zu den festen
Angaben. Das Vertragsmodul ist richtig begrenzt: Datentypen und Ports, keine Umsetzung, kein Geheimnis, keine
Zieladresse, vom Framework höchstens `blf-api` und `blf-provisioning-api`, kein Adapter.

## D. Negativbefunde

- F-7, F-8, F-9 und F-11 des ersten Berichts sind eingearbeitet, F-8 bis auf die Ausnahme für `iam` (F-3).
- Die Wartezeit nach unbekanntem Ausgang folgt dem Wert beim Senden, auch über eine Freigabe hinweg.
- Die eigene lesende Abfrage der Fachdomäne umgeht weder Freigabe noch Zuordnung: keine Session, eigene Zugangsdaten,
  kein Nachweis der Abwesenheit oder des Eigentums.
- Teil A nennt nichts aus Teil B. Der Lauf mit der anderen Adresse in `PTC-CT-13` steht für sich.
- Kein Verstoß gegen die Decken-Regel: Die Entwurfstexte nennen weder ADR noch Slice.

## E. Summary

| Teil | HIGH | MEDIUM | LOW | blockiert |
|---|---|---|---|---|
| A | 0 | 0 | 1 | 0 |
| B | 3 | 2 | 1 | 3 |

## Verdikt

**Teil A: vorlagereif, ja.** Er ist allein annehmbar. F-7 kann ohne neues Gegenlesen mit.

**Teil B: vorlagereif, nein.** F-1, F-2 und F-3 zuerst einarbeiten. Der gewählte Weg trägt; jeder der drei Befunde ist
mit dem Wortlaut in Abschnitt B behoben. Danach genügt ein Gegenlesen dieser Stellen. Entschieden wird B erst nach
[ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md).
