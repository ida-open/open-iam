# Review-Report: ADR-0174 (Externe Fachdomänen: Typen, Datensätze, Konfiguration des Connectors) — 2026-12-23

**Review-Art:** Design — Entwurf gegen Lastenheft, Spezifikation, Sicht und die angenommenen Nachbar-ADRs.

**Gegenstand:** [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) in `d66ad7293`
auf dem Zweig `plan-start`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) und
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) in Version 0.119.0
- [ADR-0154](../plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md),
  [ADR-0169](../plan/adr/0169-abloesung-und-stilllegung-einer-zielbindung.md),
  [ADR-0170](../plan/adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md)
- SPEC-107, SPEC-123, SPEC-125, SPEC-253, SPEC-341, SPEC-357, SPEC-366, SPEC-386, SPEC-423, SPEC-428, SPEC-440,
  SPEC-441, SPEC-446, SPEC-646, SPEC-648, SPEC-674 bis SPEC-682, soweit der Entwurf sie berührt

Punkt 2 (`@Extensible`) wandert auf Wunsch des Operators in einen eigenen Entwurf und ist hier nicht beurteilt.
Abschnitt D nennt, was seiner Freigabe im Weg steht. Alle Abläufe sind aus dem Text hergeleitet, keiner ist
ausgeführt.

---

## A. Ergebnis je Punkt

| Punkt | Vorlagereif | Grund |
|---|---|---|
| 1 Geschützte Typen | nein | F-1 bis F-5 |
| 3 `ModuleWorkspace` | nein | F-6; sonst tragfähig |
| 4a Vertragsmodul im Connector | ja, mit dem Satz aus F-9 | — |
| 4b `configurationDigest` | nein | F-7 und F-8, je ein Satz |
| `decision_delegation` | ja | Der Widerspruch besteht; F-11 nennt eine kleine Ergänzung |
| Aufteilung | vor der Vorlage teilen | F-10 |

## B. Findings

„Blockiert“ heißt: vor der Vorlage an den Operator einarbeiten. Die übrigen Befunde kann der Verfasser mitnehmen.

| ID | Kategorie | Punkt | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert | 1 | `applied` läuft auch dort, wo der Wächter nicht läuft: beim Anwenden des Löschprotokolls und bei Relationen, die eine Löschwirkung mitentfernt. Ablauf: Ein geschütztes Objekt wurde nach der Sicherung gelöscht, die Installation wird zurückgespielt. Das Löschprotokoll löscht es erneut, `applied` findet keine offene Genehmigung und meldet `CONFLICT`. Jede Wiederholung endet gleich, die Initialisierung scheitert. Nach dem Restore startet die Installation nicht mehr. | SPEC-125 g) (7) und (9), SPEC-440 Nr. 6 i) (3) | [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) · „ist sie dort nicht mehr offen, ist das `TransactionFailed(CONFLICT)`“ | ja, `E2E-065` erweitert | Pflicht ohne Rücksicht auf Wege ohne Wächter |
| F-2 | HIGH, blockiert | 1 | Berechnete Attribute sind an einem geschützten Typ nicht nutzbar. Das Zurückschreiben entsteht später im Hintergrund; Wert und Version kennt beim Genehmigen niemand. Der Wächter weist jede Neuberechnung ab, der Auftrag endet nach allen Versuchen `QUARANTINED`. Der Fall „berechneter Wert … allein die passende gelingt“ ist so nicht erfüllbar. | SPEC-004 e), SPEC-440 Nr. 2 g) | [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) · „Zurückschreiben berechneter Werte“ | ja, `E2E-065` | Genehmigung für Unvorhersehbares |
| F-3 | MEDIUM, blockiert | 1 | Bei einem pseudonymisierten Attribut sieht der Wächter nur die gespeicherte oder neue Form, nie den Klartext. „Werte genau“ kann er dort nicht vergleichen. Entweder weist er jede solche Änderung ab, oder er lässt einen ungenehmigten Wert durch. | SPEC-366 Nr. 1 a) | [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) · „Objekt, erwartete Version, Werte und Relationen“ | ja, `E2E-065` | Zusage ohne Vergleichsgrundlage |
| F-4 | HIGH, blockiert | 1 | Ein Zugriffsangebot darf eine Relation nennen, deren Quelle ein geschützter Typ ist. Endet der Zugriff durch Ablauf oder Austritt, entfernt das Framework die Relation. Der Wächter kennt dazu keine Genehmigung und weist ab: Der Zugriff bleibt bestehen, und beim Austritt scheitert dessen Transaktion. | SPEC-423 a), SPEC-424 Nr. 4 und 6 | [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) · „jede Änderung einer Relation, deren Quelle der Typ ist“ | ja, `E2E-065` erweitert | Schutz verhindert einen Entzug |
| F-5 | MEDIUM, blockiert | 1 | Die Mutation „`applied` verbraucht ohne Vergleich des Zustands“ wird bei einer Änderung nicht rot. Die Genehmigung nennt die erwartete Version; der zweite Aufruf scheitert schon an ihr. Den Vergleich braucht es für einen anderen Ablauf: Die Fachdomäne widerruft die Genehmigung, nachdem der Wächter sie gelesen hat und bevor `applied` läuft. Dieser Fall fehlt. | Regel „Zusage ohne Prüfform“ | [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) · „zwei parallele Verbräuche, einer gelingt“ | ja, `E2E-065` erweitert | Mutation bleibt grün |
| F-6 | HIGH, blockiert | 3 | Rückrufe der Bibliothek dürfen eigene Datensätze nur lesen. Bei der Erstübernahme einzelner Ressourcen muss die Fachdomäne aber im Rückruf schreiben: Ihr `OrderStore` hält den Bezug des Auftrags zur Freigabe in derselben Transaktion fest. Nach dem Entwurf kann eine externe Fachdomäne diese Übernahme nicht anbieten. | SPEC-675 Nr. 5 c) (1) und (2), SPEC-674 Nr. 3 a) | [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) · „Ein Rückruf der Bibliothek liest eigene Datensätze ohne Sperre“ | ja, `PRV-CT-103` erweitert | Regel gegen bestehenden Vertrag |
| F-7 | HIGH, blockiert | 4b | Für `iam` bleibt `configurationDigest` leer, die Connectoren von `iam` lesen aber eine Konfiguration (`settings` der Zielbindung). Der neue Satz verbietet jeden Zugriff, wenn ein Connector eine Konfiguration liest und die Bindung keinen Wert nennt. Wörtlich genommen steht damit die gesamte IAM-Provisionierung still. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l); SPEC-357 Nr. 5, SPEC-674 Nr. 4 | [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) · „liest der Connector eine Konfiguration, ohne dass die Bindung einen Wert nennt“ | ja, `PTC-CT-13` erweitert | Ausnahme für `iam` nur an einer Stelle |
| F-8 | MEDIUM, blockiert | 4b | Es ist offen, woher die Bibliothek die Grenze je Konfiguration kennt. `descriptor()` nimmt keine Konfiguration entgegen und nennt je Umsetzung genau ein `lateEffectBound`. Meldet er 10 s und ist die alte Konfiguration mit 60 s nachgewiesen, kann die Sperre nach 10 s fallen, obwohl der Aufruf noch wirken kann. | SPEC-678 Nr. 1 und 2, SPEC-677 Nr. 3; [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) und f) | [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) · „ist die Grenze, die für die Konfiguration des ursprünglichen Aufrufs nachgewiesen ist“ | ja, `PRV-CT-105` | Wert ohne benannte Quelle |
| F-9 | MEDIUM | 4a | Das Vertragsmodul selbst hat keine Grenze für seine Abhängigkeiten. Hängt es von `blf-engine`, einem IAM-Modul oder einem anderen Adapter ab, erreicht der Connector diese mittelbar. | SPEC-674 Nr. 1, SPEC-279 `HEX-04` | [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) · „Dieses enthält allein Datentypen und Ports“ | nur im Build der Fachdomäne | Mittelbare Abhängigkeit |
| F-10 | MEDIUM | alle | Die Punkte sind fachlich trennbar, das Dokument ist es nicht. Der Status gilt für die ganze ADR, und nach der Annahme ist sie unveränderlich. Lehnt der Operator einen Punkt ab, muss geprüfter Text nach dem Review umziehen. | `AGENTS.md` §3.5 | [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) · „zieht der Rest vor der Annahme in eine eigene ADR um“ | nein | Mehrere Entscheidungen, ein Status |
| F-11 | LOW | mehrere | Kleinere Ergänzungen, siehe Abschnitt C. | — | — | nein | Unvollständige Folgestellen |

## C. Wortlaut zu den Befunden

**F-1,** SPEC-341 Nr. 1 c), Ergänzung zu `MutationChange`:

> `MutationChange` nennt je Objekt und Relation, ob der `MutationGuard` die Änderung geprüft hat. Nicht geprüft sind
> Änderungen beim Anwenden des Löschprotokolls und Entfernungen aus einer Löschwirkung.

SPEC-253 Nr. 12 e), statt des Satzes zu `applied`:

> `applied` verbraucht die Genehmigung jeder geprüften Änderung an einem solchen Typ in derselben Transaktion; ist sie
> dort nicht mehr offen, ist das `TransactionFailed(CONFLICT)`. Für eine nicht geprüfte Änderung verlangt es keine
> Genehmigung und führt allein die eigenen Datensätze nach; offene Genehmigungen zu einem gelöschten Objekt entfallen.

`E2E-065` zusätzlich: „Restore mit einem danach gelöschten geschützten Objekt und mit einem danach gelöschten Nachbarn,
auf den es zeigt: Die Initialisierung endet `READY`, Objekt und Relation fehlen.“ Rote Mutation: „`applied` verlangt
auch beim Anwenden des Löschprotokolls eine Genehmigung“.

**F-2 und F-3,** SPEC-253 Nr. 12 e), anstelle des letzten Satzes:

> Kein Attribut eines solchen Typs trägt `@Calculated` oder `@Pseudonymized`, sonst `TYPE_REGISTRATION_INVALID` mit dem
> Feldpfad.

Beides lässt sich später öffnen, ohne etwas zu brechen. Die Entscheidung nennt die Einschränkung als negative
Konsequenz: Personenbezogene Werte, die pseudonymisiert sein müssen, gehören nicht an einen geschützten Typ. In
`E2E-065` entfällt „berechneten Wert“; dafür kommt „Attribut mit `@Calculated` oder `@Pseudonymized`:
`TYPE_REGISTRATION_INVALID`“ hinzu. Die erste Mutation lautet dann „Der Wächter läuft nicht bei einem Prozessbefehl“.
Der Satz zu `x_` entfällt hier, siehe Abschnitt D.

**F-4,** SPEC-423 a), Ergänzung, auch für `responsibleRelationTypeId`:

> Die Quelle der Relation ist kein geschützter Typ (SPEC-253 Nr. 12 e)), sonst `ACCESS_OFFER_INVALID` mit dem
> Attributpfad.

`E2E-065` zusätzlich: „Zugriffsangebot auf eine Relation eines geschützten Typs: `ACCESS_OFFER_INVALID`“.

**F-5,** `E2E-065` zusätzlich:

> Widerruf der Genehmigung, nachdem der Wächter sie gelesen hat und bevor `applied` läuft: Objekt unverändert, kein
> Bedarf, Genehmigung widerrufen.

**F-6,** SPEC-446 Nr. 7 d), statt des letzten Satzes:

> Ein Rückruf der Bibliothek liest eigene Datensätze ohne Sperre. Ausgenommen ist ein `OrderStore` der Fachdomäne
> (SPEC-675 Nr. 5 c)): Er schreibt in der übergebenen Transaktion nach den Datensätzen der Bibliothek den Bezug des
> Auftrags zur Freigabe. Ein Deadlock ist dort ein `CONFLICT` und wird wiederholt.

In SPEC-386 Nr. 6 steht dieselbe Ausnahme bei den Datensätzen eines externen Moduls. `PRV-CT-103` zusätzlich:
„Erstübernahme einer einzelnen Ressource durch eine externe Fachdomäne: Auftrag und Bezug zur Freigabe in einem Commit;
Abbruch davor: keines von beiden“.

**F-7,** SPEC-678 Nr. 1, neuer Absatz, zweiter Satz beginnt so:

> Fehlt sie, weicht der Wert ab oder liest der Connector einer anderen Fachdomäne als `iam` eine Konfiguration, ohne
> dass die Bindung einen Wert nennt, greift er nicht auf das Ziel zu;

Für `iam` bleibt die Konfiguration die Zielbindung des Betreibers. `PTC-CT-13` erhält die Gegenprobe: „Fachdomäne `iam`
mit `settings` und ohne Wert: der Zugriff läuft“.

**F-8,** SPEC-678 Nr. 2, nach dem Satz zum Nachweis:

> Der Nachweis führt je `configurationDigest` die maßgeblichen Angaben, darunter `retrySafety`, `lateEffectBound` und
> `readAfterWrite`. Die Bibliothek verwendet diese und nicht die des Deskriptors; ohne Angabe im Nachweis gilt `NONE`
> bzw. keine Grenze, und die Ressource bleibt nach einem unbekannten Ausgang gesperrt. Der Aufrufkontext hält die
> Angaben fest, die beim Senden galten.

`PRV-CT-105` stellt dazu einen Deskriptor mit 10 s neben einen Nachweis mit 60 s. Rote Mutation: „Die Grenze stammt aus
dem Deskriptor“.

**F-9,** SPEC-674 Nr. 1 a), nach „keine fachliche Entscheidung“:

> Es hängt vom Framework höchstens von `blf-api` und `blf-provisioning-api` ab und von keinem Adapter. Der Connector
> erreicht darüber weder ein anderes Modul des Kerns noch ein IAM-Modul.

**F-10,** Vorschlag zur Aufteilung:

| ADR | Inhalt | Grund |
|---|---|---|
| ADR A | Punkte 1 und 3 | Punkt 1 setzt Punkt 3 voraus. Soll Punkt 3 allein annehmbar sein, werden es zwei. |
| ADR B | 4a und 4b | Beide ändern den Vertrag des Connectors. 4a bleibt allein annehmbar, wenn 4b vor der Annahme gestrichen wird. |
| ADR C | `decision_delegation` | Berichtigt einen Widerspruch und hängt von keinem Punkt ab |

Aus dem verbleibenden Text entfallen Punkt 2, sein Trigger und die Frage dazu.

**F-11,** kleinere Ergänzungen:

- Punkt 3: `audit` ist in `applied` nicht erlaubt. Der Verbrauch einer Genehmigung hat damit kein eigenes Ereignis. Ein
  Satz genügt: „Den Verbrauch belegt das Audit-Ereignis der Objektänderung mit derselben `correlationId`.“
- Punkt 3: Bei einem regulär gelöschten Objekt entfernt niemand ausdrücklich die eigenen Datensätze. Ergänzung in
  SPEC-341 Nr. 1 c): „bei einer regulären Löschung tut das `applied`“.
- Punkt 3: SPEC-123 a) braucht `domainRecord` auch im Aufbau des Ereignisses, nicht nur Aktion und Objektbezug.
- 4b: Ist die Ablage der Konfiguration nur vorübergehend nicht erreichbar, sollte `apply` `RETRYABLE` melden. Mit
  `REJECTED` ginge auch ein Entzug nach `QUARANTINED` und bräuchte eine Entscheidung.
- 4b: `PTC-CT-08` nennt im Zusatz nur die Zielkennung. Ändert sich die Schreibweise auch für Mitglieder, gehören
  „dieselben Mitglieder und Feldwerte“ dazu, sonst gilt ein Entzug unter der neuen Schreibweise als erfüllt.
- `decision_delegation`: Der Vorspann von SPEC-253 Nr. 1 und Nr. 10 d) spricht nur von den Typartefakten der
  IAM-Module. Beide nennen künftig auch `blf-decision-types`; seine Version folgt dem BLF.
- `Schärft:` nennt SPEC-123, SPEC-256, SPEC-341, SPEC-366, SPEC-386, SPEC-428, SPEC-646 und SPEC-107 nur mittelbar.

## D. Hinweise für den eigenen Entwurf zu `@Extensible`

Keiner der Punkte 3, 4a, 4b und `decision_delegation` steht der Freigabe eigener Typen im Weg. Zu Punkt 1:

| Stelle | Hindernis | Vorschlag |
|---|---|---|
| Verbot von `x_` am geschützten Typ | Der Präfix gehört den Erweiterungen. Das Verbot braucht jeder freigegebene Typ, nicht nur der geschützte. | Aus Punkt 1 streichen und dort für jeden Typ mit `@Extensible` festlegen |
| „deckt genau … Werte“ | Der Wächter der Fachdomäne kennt Felder einer Anwendung nicht. Er weist jede Änderung mit einem solchen Feld ab, oder er lässt es ungeprüft durch. | Festlegen, dass eine Genehmigung Erweiterungsfelder mit Namen und Wert aufnimmt. Der Wächter weist ein nicht genehmigtes Feld ab. |
| F-2 und F-3 | Erweiterungen dürfen `@Calculated` und `@Pseudonymized` tragen. | Das Verbot am geschützten Typ gilt auch für seine Erweiterungen |
| SPEC-253 Nr. 8 a) | „Ein Typ im Typmodul der Anwendung wird nicht erweitert, sondern geändert“, dazu die geschlossene Liste der freigegebenen Typen | Beides dort ändern. Zu klären ist auch, wie sich das Typmodul einer Fachdomäne von dem der Anwendung unterscheidet. |

## E. Antworten auf die gestellten Fragen

**1, Schreibwege am Wächter vorbei.** Keinen unzulässigen gefunden. Prozessbefehle und Regelpakete gehen über den
Wächter. Quellen schreiben nur Identitäten. Unveränderter Inhalt schreibt nichts, eine Wiederholung mit gleicher
`commandId` auch nicht. Löschprotokoll und Löschlauf laufen gewollt ohne ihn. Das Problem liegt auf der anderen Seite:
Der Schutz trifft Wege, die gelingen müssen (F-1, F-2, F-4).

**Lastenheft.** „Keine Änderung nötig“ trägt für die Punkte 1, 3 und 4.
[LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) verbietet geschützte Typen nicht,
und [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), g) und i) tragen sie.

**3, Notwendigkeit.** Ja. Ohne den Arbeitsbereich müsste jede Fachdomäne Zählersperre, Mandantensperre, Wiederholung
und Audit selbst ordnen und erreichte dabei alle Tabellen. Gemeinsamer Commit, Mandantenlöschung, Austragen, Restore und
die Sperrreihenfolge passen, bis auf F-6. Die Audit-Listen erweitert der Entwurf ausdrücklich.

**4b, Vergleich.** Dass der Connector selbst nachrechnet, trägt so weit wie bei Zugangsdaten und Gegenstellen auch: Ein
Vertragsfall belegt es, erzwungen wird es nicht. Der Entwurf sagt das offen.

**4b, Ablösung für eine Seitengröße.** Angemessen. Ein einfacherer sicherer Weg bei laufenden Entzügen wurde nicht
gefunden. Die erneute Vorlage hält Entzüge an. Eine zweite vorgelegte Konfiguration an derselben Bindung wäre ein neuer
Zustand mit denselben Prüfungen. Eine Liste „harmloser“ Werte müsste die Bibliothek glauben. Da die Klassen gleich
bleiben, behindern offene Aufträge die Ablösung nicht, außer während eines laufenden Aufrufs.

**`decision_delegation`.** Der Widerspruch besteht: Die abschließende Liste in SPEC-253 Nr. 12 d) nennt den Typ nicht,
und SPEC-253 Nr. 1 verlangt ein eigenes Artefakt. Die genannte Zahl der Artefakte (23 ohne BOM) stimmt.

**Rote Mutationen.** Elf der zwölf machen ihren Fall rot, die erste und die zur Grenze aber erst nach F-2 und F-8. Eine
bleibt grün (F-5).

**Codes und Ereignisse.** Neue Fehlercodes gibt es nicht. `DOMAIN_RECORD_CHANGE` und `DOMAIN_RECORD` sind neu und
ausdrücklich ergänzt. Die neuen Fallnummern sind frei.

## F. Negativbefunde

- Kein Verstoß gegen die Decken-Regel im Entwurf der Spezifikation.
- Kein Widerspruch zu den Nachbar-ADRs 0169 bis 0172.
- Fehlt der Wächter oder ist er doppelt, startet die Installation nicht; ein offener Typ entsteht nicht.
- Die lesende Abfrage vor der Freigabe widerspricht SPEC-678 Nr. 1 nicht.

## G. Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 5 (F-1, F-2, F-4, F-6, F-7) |
| MEDIUM | 5 (F-3, F-5, F-8, F-9, F-10) |
| LOW | 1 (F-11) |
| INFO | 0 |

**Verdikt:** 4a und `decision_delegation` sind vorlagereif. Die Punkte 1, 3 und 4b sind es nach dem Einarbeiten der
blockierenden Befunde; der gewählte Weg bleibt überall derselbe. Eine zweite volle Runde ist nicht nötig, ein
Gegenlesen der geänderten Sätze genügt.

---

## H. Nachtrag 2026-12-23: Nachschau zu den geschützten Typen

**Gegenstand:** `b40f9e646`; [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md)
umfasst nur noch Punkt 1. F-1 bis F-5 sind eingearbeitet, ebenso der passende Teil von F-11. Ein neuer Befund blockiert.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-12 | HIGH, blockiert | Über eine nicht geprüfte Änderung kann ein weiterer Bedarf entstehen als genehmigt. Ablauf: Die geschützte Regel R erlaubt Zugriff allein von Gruppe G. Nach der Sicherung wurde G gelöscht, R vorher mit Genehmigung geändert. Der Restore bringt R und G zurück, das Löschprotokoll löscht G und entfernt die Relation von R auf G. `applied` leitet den Bedarf von R neu ab, nun ohne Quelle, und das heißt in vielen Zielen „von überall“. Niemand hat das genehmigt. Ohne `RestoreNotice` läuft der Auftrag nach `READY` sofort, mit Angabe nach Freigabe der Restore-Sperre. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i); SPEC-125 g) (4) und (6) | [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) · „führt allein die eigenen Datensätze und Bedarfe nach“ | ja, `E2E-065` erweitert | Weg ohne Wächter schreibt neuen Inhalt |
| F-13 | LOW | Zwei kleinere Ergänzungen, siehe unten. | — | — | nein | Unvollständige Folgestellen |

**F-12,** SPEC-253 Nr. 12 e), statt des Satzes „Für eine nicht geprüfte Änderung verlangt es …“:

> Für eine nicht geprüfte Änderung verlangt es keine Genehmigung. Es führt die eigenen Datensätze nach und erfasst den
> Entfall der Bedarfe zum gelöschten Objekt; offene Genehmigungen dazu entfallen. Verliert ein fortbestehendes
> geschütztes Objekt dabei eine Relation, verlangt der nachgeführte Bedarf nichts, was der bisherige nicht verlangt hat.
> Wäre er weiter, etwa weil eine Einschränkung wegfällt, entfällt er ganz, bis eine genehmigte Änderung ihn neu erfasst.

`E2E-065`, Teil Löschung, zusätzlich: „Der gelöschte Nachbar ist die einzige Einschränkung des fortbestehenden Objekts,
Restore ohne Angabe: Dessen Bedarf ist entfallen, kein Auftrag ohne die Einschränkung.“ Rote Mutation:
„`applied` erfasst nach einer nicht geprüften Änderung einen weiteren Bedarf“.

**F-13,** nicht blockierend:

- `E2E-065`: „Zwei parallele Verbräuche“ sollte eine Anlage sein. Bei einer Änderung weist schon die erwartete Version
  den zweiten Aufruf ab, bei der Anlage allein der Verbrauch.
- SPEC-253 Nr. 12 e): „Kein Attribut eines solchen Typs, auch keines aus einer Erweiterung, trägt …“. Heute ist kein
  geschützter Typ erweiterbar; die Freigabe eigener Typen für Erweiterungen kommt aber getrennt.

**Antworten.**

1. Die Abweichung ist richtig begründet, mein früherer Wortlaut war zu eng. Nach dem Restore steht der Bedarf zum
   gelöschten Objekt wieder in der Datenhaltung. Führt `applied` ihn nicht nach, bleibt die Ressource im Ziel. SPEC-676
   Nr. 1 d) verlangt das Nachführen ebenso. Den Weg zu einem ungeprüften weiteren Bedarf gibt es aber, siehe F-12.
2. `@ParticipantRequired` außer `identity`: ohne Befund. Kein anderer Typ des Frameworks trägt die Kennzeichnung.
3. Eine Genehmigung für eine Anlage ist nicht mehrfach verwendbar. `applied` verbraucht sie per Compare-and-Set im
   selben Commit. Von zwei gleichzeitigen Anlagen endet eine mit `CONFLICT`, ihre Wiederholung weist der Wächter ab. Die
   Wiederholung mit gleicher `commandId` liefert das erste Ergebnis, ohne den Wächter zu fragen.
4. `rejected` ohne eigenes Ereignis: richtig. Die Abweisung eines `MutationGuard` erfasst das Framework nach SPEC-123
   e) selbst, solange kein Teilnehmer ein eigenes Ereignis liefert.
5. Genehmigungen aus der Zeit vor einem Restore: Der Wächter kann `lastRestoreId` in der Transaktion des Aufrufs lesen.
   Die Lücke vor `READY` aus dem Bericht zu [ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md), dort
   F-1, betrifft diesen Weg nicht, weil die Objektports vor `READY` abweisen.
6. Die Grenze ist durchgesetzt. Beide Eigenschaften entstehen allein durch die Annotation, und die Registrierung weist
   sie bei jedem Start ab. Sie passt zum Lastenheft:
   [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) überlässt die Wahl der
   Deklaration, und eine Kombination mit geschützten Typen sagt es nirgends zu.

**Verdikt zum Nachtrag:** nicht vorlagereif, bis F-12 eingearbeitet ist. Wird der Wortlaut mit Teilfall und Mutation
übernommen, ist kein weiteres Gegenlesen nötig. Die Annahme setzt die von
[ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md) voraus.

## I. Nachtrag 2026-12-23: Gegenlesen zu F-12

**Gegenstand:** `951b3288a`, gelesen von einem anderen Reviewer. Nichts ausgeführt. F-13 ist eingearbeitet. Die
Abweichung bei F-12 ist sachlich richtig, sie verletzt aber die Löschzusage. Das blockiert.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-14 | HIGH, blockiert | Der stehen gelassene Bedarf trägt die Zielkennung des gelöschten Nachbarn weiter, ohne Zweck und ohne Ende. Das Lastenheft lässt eine solche Angabe in Aufträgen zu anderen Objekten nur stehen, soweit und solange ein ausstehender Entzug sie braucht. Hier steht kein Entzug aus: Der Bedarf verlangt den Eintrag. Jeder spätere Auftrag kann die Kennung wieder tragen, und `RESTORE` bei einer Abweichung oder ein noch offener Auftrag des Sicherungsstands fügt den gelöschten Nachbarn dem Ziel sogar neu hinzu. Ist er eine Person oder ihr Gerät, ist die Kennung personenbezogen; die Zusage gilt aber für jedes Objekt. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) („Löschumfang“, „Löschung nach Restore“); [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) · „bleibt der bisherige Bedarf unverändert“ | ja, `E2E-065` erweitert | Sicherheitsregel verletzt Löschzusage |

**F-14,** SPEC-253 Nr. 12 e), nach „das Modul hält das in seinen Datensätzen fest“:

> Der Entzug der Angaben des gelöschten Nachbarn steht damit aus: Das Modul führt ihn in derselben Transaktion als
> offenen Vorgang und meldet ihn, bis eine genehmigte Änderung den Bedarf ersetzt. Bis dahin dienen diese Angaben allein
> diesem Entzug. Kein Auftrag fügt sie dem Ziel hinzu, auch kein offener des Sicherungsstands, und zu ihnen antwortet
> `DriftHandler` nicht mit `RESTORE`. Aus jedem anderen Datensatz und Auftrag entfernt sie die Transaktion der Löschung.
> Ist der Entzug `VERIFIED`, trägt sie kein Datensatz und kein Auftrag mehr.

`E2E-065`, Teil Löschung, zusätzlich:

> Der stehen gelassene Bedarf nennt die Zielkennung eines gelöschten Nachbarn mit synthetischen Personendaten: Ein
> offener Vorgang ist gemeldet, und außer ihm und diesem Bedarf trägt kein Datensatz und kein Auftrag die Kennung. War
> ihr Hinzufügen im Sicherungsstand noch offen, erreicht es das Ziel nicht. Entfernt der Test sie im Ziel, fügt eine
> Bestandsaufnahme sie nicht wieder hinzu. Nach der genehmigten Änderung und ihrer Verifikation findet der Scanner sie
> nirgends mehr

Rote Mutationen: „Der Bedarf bleibt ohne offenen Vorgang stehen“, „Ein offener Auftrag des Sicherungsstands fügt den
gelöschten Nachbarn hinzu“, „Die Kennung bleibt nach dem Entzug in einem abgeschlossenen Auftrag“.

Der Architect legt vor dem Einbau fest, wie der offene Auftrag angehalten wird, ohne Entzüge anderer Bedarfe derselben
Ressource aufzuhalten; `ReleaseCheck` gilt für die ganze Sollversion und reicht dafür nicht. Die Konsequenz „behält auch
ein gelöschter Nachbar seinen Zugang“ nennt danach auch, dass seine Zielkennung bis zum Entzug gespeichert bleibt.
Wie bald ein solcher Vorgang entschieden sein muss, sagt das Lastenheft nicht. Der Operator sollte das bei der Vorlage
ausdrücklich lesen.

**Antworten.**

- **Gegenprobe bei gemeinsamen Ressourcen:** richtig. Entfiele der Bedarf ganz, verschwände sein sperrendes Mitglied aus
  der Ressource, und das öffnet bei `memberRemovalGrants` `ALWAYS`. Der Wortlaut aus F-12 war dafür zu eng. Der Maßstab
  „Sollzustand der Ressource nach der Transaktion“ trägt auch, wenn zwei Nachbarn nacheinander gelöscht werden oder zwei
  Bedarfe dasselbe Mitglied verlangen: Erst die letzte öffnende Entfernung bleibt stehen.
- **Orakel und Mutationen:** Die drei neuen Mutationen werden rot, die dritte allein durch die Gegenprobe mit zwei
  Nachbarn. Den Verbleib der Kennung prüft keiner der Fälle, siehe F-14.
- **Erste Grenze, der Nachbar behält seinen Zugang:** mit
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i) und j) vereinbar. Es wird
  nichts geschrieben, was niemand freigegeben hat, und j) hält eine öffnende Entfernung ebenso zurück. Mit der
  Löschzusage ist sie erst mit F-14 vereinbar.
- **Zweite Grenze, der Bedarf zum gelöschten Objekt entfällt immer:** vereinbar. Die Löschung war genehmigt, und c)
  verlangt für das Löschen der Ressource weiter eine eigene Freigabe. Mit Restore-Angabe hält die Sperre eine öffnende
  Entfernung an. Ohne Angabe gilt der Restore nach j) ausdrücklich als Neustart.

**Verdikt zum Nachtrag:** nicht vorlagereif, bis F-14 eingearbeitet ist. Weil der Weg zum Anhalten des offenen Auftrags
noch festzulegen ist, genügt danach ein kurzes Gegenlesen dieser Stelle.

## J. Nachtrag 2026-12-23: Gegenlesen zu F-14

**Gegenstand:** `234daf451`, allein der Weg zum gelöschten Nachbarn in
[ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) und die Stellen aus Teil A von
[ADR-0182](../plan/adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md), auf die er sich stützt. **Modell:**
claude-opus-5-6. Nichts ausgeführt; der Löschumfang selbst ist nicht geprüft.

Der Weg ist besser als der stehen gelassene Bedarf und löst F-14. An zwei Stellen kann er aber noch einen Zugang öffnen.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-15 | HIGH, blockiert | Zurückgehalten wird allein das Entfernen, nicht das Anlegen ohne die Einschränkung. Ablauf: Im Sicherungsstand ist die Anlage der Regel R mit der einzigen Quelle G noch offen. Das Löschprotokoll löscht G. Der Bedarf nennt R nun ohne Quelle, G ist zurückgehalten und wird nicht hinzugefügt. Der neue Auftrag legt R ohne Quelle an, und das heißt in vielen Zielen „von überall“. Ohne Restore-Angabe läuft er nach `READY` sofort. Dasselbe geschieht, wenn R im Ziel fehlt und `RESTORE` sie neu anlegt, oder wenn R ohne G besteht und ein Port hinzukommt. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i); SPEC-677 Nr. 7 b) und d) | [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) · Entwurf zu SPEC-676 Nr. 1 e) (5) | ja, `E2E-065` erweitert | Ungeprüfte Änderung erweitert einen Zugang (wie F-12) |
| F-16 | HIGH, blockiert | Das Zurückhalten endet auch ohne Genehmigung. Es genügt, dass die Fachdomäne den Bedarf erneut erfasst. Das tut sie auch, wenn sich ein anderer Nachbar ändert, etwa die Adresse eines zweiten Ziels von R. Der Wächter ist daran nicht beteiligt. Danach ist G zu entfernen, und R steht offen. Ebenso endet es, wenn ein zweiter Bedarf den Inhalt vorübergehend verlangt. | wie F-15 | [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) · „den Bedarf dieses Quellobjekts erneut erfasst“ | ja, `E2E-065` erweitert | wie F-15 |
| F-17 | MEDIUM | Steht der Inhalt nachweislich nicht im Ziel, braucht kein Entzug seine Kennung mehr. Sie bleibt trotzdem bis zur genehmigten Änderung gespeichert. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) („Löschumfang“) | [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) · „er ist ein ausstehender Entzug“ | ja | Angabe länger als nötig |
| F-18 | LOW | SPEC-676 Nr. 1 a) (3) und Zeile 3 der Tabelle in g) sagen weiter, dass ein Aufbau Zurückgehaltenes laufen lässt. | SPEC-676 Nr. 1 | Entwurf | nein | Folgestelle nicht nachgezogen |

**Wortlaut,** SPEC-676 Nr. 1 e) (5).

F-16, statt der drei Sätze ab „Das Zurückhalten endet“:

> Das Zurückhalten endet allein mit einer geprüften Änderung (SPEC-253 Nr. 12 e)) an diesem Quellobjekt oder einer
> Relation mit ihm als Quelle, in deren Transaktion sein Bedarf erfasst wird oder entfällt, oder wenn das Entfernen
> nach einer späteren Ableitung nicht mehr erweitert. Dann ist der Inhalt nach SPEC-677 Nr. 7 a) zu entfernen. Erfasst
> die Fachdomäne den Bedarf aus einem anderen Anlass neu, auch in einem Aufbau, bleibt es bestehen; die übrigen
> Änderungen laufen. Verlangt ein Bedarf den Inhalt wieder, ruht es und gilt erneut, sobald keiner ihn mehr verlangt.

F-15, dahinter:

> Zeigt der Vorab-Abgleich einen so zurückgehaltenen Inhalt nicht im Ziel, sendet kein Auftrag der Ressource ein
> `CREATE` oder eine andere erweiternde Operation, auch nicht nach `RESTORE`: Er endet ohne Schreibaufruf in
> `QUARANTINED` mit `REMOVAL_NOT_AUTHORIZED` und wird gemeldet. Einschränkende Aufträge laufen. Die genehmigte Änderung
> stellt ihn neu.

F-17, dahinter:

> Zeigt ein Lesen des ganzen verwalteten Umfangs den Inhalt nicht und ist kein Ausgang eines Aufrufs offen, der ihn
> hinzugefügt haben kann, entfällt seine Angabe; ohne sie gilt er weiter als zurückgehalten und nicht im Ziel.

F-18: In a) (3) nach „was nach e)“ und in Zeile 3 von g) nach „Zurückgehaltenes“ jeweils „, außer nach e) (5),“.

**`E2E-065`,** Teil Löschung, zusätzlich:

> War im Sicherungsstand die Anlage der Ressource mit dem Nachbarn als einziger Einschränkung noch offen, entsteht sie
> nicht, `REMOVAL_NOT_AUTHORIZED` ist gemeldet, nach der genehmigten Änderung entsteht sie mit deren Inhalt. Dasselbe
> mit einer im Ziel fehlenden Ressource und der Antwort `RESTORE`. Ändert sich ein anderer Nachbar und erfasst die
> Fachdomäne den Bedarf deshalb neu, bleibt der Eintrag im Ziel, und die übrige Änderung wirkt. Verlangt ein zweites
> Objekt den Eintrag und lässt ihn wieder entfallen, bleibt er ebenso

Rote Mutationen: „Die Ressource wird ohne die zurückgehaltene Einschränkung angelegt“, „Jede neue Erfassung des Bedarfs
beendet das Zurückhalten“, „Ein zweiter Bedarf beendet das Zurückhalten auf Dauer“.

**Antworten.**

- **Wird ein Zugang geöffnet?** Beim Entfernen selbst nicht, auch nicht bei `LAST` und `ALWAYS` und wenn zwei Nachbarn
  nacheinander gelöscht werden. Beim Anlegen und nach einer ungeprüften neuen Erfassung doch, siehe F-15 und F-16.
- **Bleibt die Kennung stehen?** Nicht auf Dauer. Sie steht allein im zurückgehaltenen Inhalt, ältere Aufträge verlieren
  sie nach dem Entwurf zu SPEC-679 Nr. 4 b), und mit der Verifikation nach der genehmigten Änderung entfällt sie. Kürzer
  geht es mit F-17. Ohne den Löschumfang (Teil A) gilt das nicht; die Voraussetzung ist richtig genannt.
- **Läuft jeder andere Entzug?** Ja. Das Schreibziel ist der gelesene Istzustand ohne das zu Entfernende. Der
  zurückgehaltene Inhalt gehört nicht dazu, bleibt also auch beim Schreiben der ganzen Liste stehen, und der Auftrag ist
  an seinem Teil gemessen `VERIFIED`.
- **`DriftHandler`:** wird zu dem Inhalt nicht gefragt, weil zurückgehaltene Inhalte keine Abweichung sind (SPEC-677
  Nr. 7 c)).

**Verdikt zum Nachtrag:** nicht vorlagereif, bis F-15 und F-16 eingearbeitet sind. Wird der Wortlaut mit Teilfällen und
Mutationen übernommen, ist kein weiteres Gegenlesen nötig. F-17 und F-18 können mit.

## K. Nachtrag 2026-12-23: Abgleich mit Löschfreigabe und Warten nach einem Restore

**Gegenstand:** `edf5e6fbd`, allein die neuen Punkte, gegen die Spezifikation desselben Stands mit den übernommenen
[ADR-0180](../plan/adr/0180-wirkung-und-ende-der-loeschfreigabe.md),
[ADR-0182](../plan/adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md) und
[ADR-0185](../plan/adr/0185-pruefwert-nach-dem-restore.md). Dazu Teil e) in
[ADR-0176](../plan/adr/0176-eigene-typen-fuer-erweiterungen-freigeben.md).

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-19 | LOW, blockiert nicht | In einem seltenen Fall lässt sich keine „danach erteilte“ Löschfreigabe erteilen. Ablauf: Die Sicherung enthält eine Freigabe ohne Bedarfe und danach einen Bedarf mit `protective`; der beendet sie nicht. Mit dem Löschprotokoll entfällt dieser Bedarf, das Löschen ist zurückgehalten. Die Fachdomäne gibt erneut frei, wieder ohne Bedarfe, und erhält nur die alte Freigabe zurück. Es öffnet sich nichts, und `KEEP` mit folgender Freigabe hilft; das steht aber nirgends. Im gewöhnlichen Fall nannte die alte Freigabe den entfallenen Bedarf, und die neue ersetzt sie. | SPEC-675 Nr. 2 c) (2) und (3) | Entwurf zu SPEC-676 Nr. 1 e) (5) · „danach erteilte beendet es“ | ja, `E2E-065` | Neue Regel gegen bestehende Wiederholung |
| F-20 | LOW, vor der Vorlage zu ergänzen | Die Frage an den Operator nennt nur Annahme oder Ablehnung. Mit der Annahme gilt aber auch Teil e) von [ADR-0176](../plan/adr/0176-eigene-typen-fuer-erweiterungen-freigeben.md) samt Teilfällen und zwei Mutationen in `E2E-065`. Auch die spürbarste Folge steht erst in den Konsequenzen. | [ADR-0176](../plan/adr/0176-eigene-typen-fuer-erweiterungen-freigeben.md) | „Fachlich offen ist nichts“ | nein | Wirkung der Annahme nicht genannt |

**Wortlaut zu F-19,** nach „eine danach erteilte beendet es, ebenso `KEEP`.“:

> Bis dahin ist auch eine Freigabe mit denselben `demands` und demselben `onLastDemand` eine neue und ersetzt die
> frühere, abweichend von SPEC-675 Nr. 2 c) (3).

In `E2E-065` nach „nach einer neuen Löschfreigabe wird sie es“: „, auch wenn die frühere dieselben `demands` nennt“.

**Wortlaut zu F-20,** der Abschnitt „Fragen an den Operator“:

> Annahme oder Ablehnung. Mit der Annahme gilt auch Teil e) aus
> [ADR-0176](../plan/adr/0176-eigene-typen-fuer-erweiterungen-freigeben.md): Eine Genehmigung muss auch Felder nennen,
> die ein anderes Modul am geschützten Typ ergänzt hat. Seine Teilfälle und Mutationen kommen zu `E2E-065` hinzu. Zu
> wissen ist vor allem eine Folge: Würde nach einem Restore das Entfernen eines gelöschten Nachbarn einen Zugang öffnen,
> behält auch dieser Nachbar seinen Zugang im Ziel, gemeldet, bis die Fachdomäne eine Änderung genehmigt.

**Geprüft und in Ordnung:**

- **Löschfreigabe vor dem Löschprotokoll:** Sie öffnet nichts. Eine danach erteilte ist eine Entscheidung der Fachdomäne
  mit `RELEASE_REMOVAL` und löscht weiter nur mit Vollständigkeitsbeleg und Eigentumsnachweis. `KEEP` lässt die
  Ressource stehen. Das Zurückhalten eines einzelnen Eintrags hebt eine Löschfreigabe nicht auf, weil der Satz
  allein das Löschen und Deaktivieren der ganzen Ressource betrifft.
- **Warten nach einem Restore:** richtig ausgenommen. Der geltende Stand kann den Eintrag übersehen; ohne die Ausnahme
  entfiele seine Angabe, obwohl er noch im Ziel steht. Erweiternde Aufträge warten dann ohnehin.
- **`E2E-065` in SPEC-085:** Zwischen `E2E-064` und `E2E-066` fehlt heute genau diese Nummer. Der Satz „`E2E-059` bis
  `E2E-068`“ stimmt mit der Annahme.
- **Mutationen:** Jede der drei neuen wird durch einen der neuen Teilfälle rot.
- **Teil e) von [ADR-0176](../plan/adr/0176-eigene-typen-fuer-erweiterungen-freigeben.md):** passt zu SPEC-253 Nr. 12 e)
  des Entwurfs; das Verbot berechneter und pseudonymisierter Attribute nennt Erweiterungen in beiden Texten.

**Verdikt zum Nachtrag:** vorlagereif. Nichts blockiert. F-20 gehört vor der Vorlage in den Text, F-19 kann mit; danach
ist kein weiteres Gegenlesen nötig. Die Voraussetzungen
[ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md) und
[ADR-0182](../plan/adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md) sind angenommen.

---

## Gegenlesen der Übernahme am Stand `abc9db1c2`

Verglichen ist der Spezifikationstext mit dem Entwurf in `e37d8a20f`, Satz für Satz, dazu die nachgezogenen Stellen und
der Fall `E2E-065`. Abläufe sind am Text hergeleitet, nichts ist ausgeführt.

**Die Übernahme ist vollständig. Dem Operator ist nichts neu vorzulegen.** Ein Befund ist nachzutragen.

| ID | Kategorie | Befund | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|
| Ü-1 | HIGH, vor dem Bau zu beheben | Nennen zwei geschützte Objekte denselben gelöschten Nachbarn, gibt das Ende für das eine auch das andere frei. Ablauf: O1 und O2 verlangen an der gemeinsamen Ressource R den Eintrag E, abgeleitet aus Nachbar N; E ist die einzige Einschränkung. Das Löschprotokoll löscht N, E ist zurückgehalten. Danach wird O1 gelöscht oder genehmigt geändert. Das Zurückhalten „endet mit … diesem Quellobjekt“, E ist zu entfernen, und R steht für O2 offen, ohne dass dort jemand etwas genehmigt hat. SPEC-679 Nr. 3 führt je Inhalt nur „das Quellobjekt“. Die Lücke steht schon im Entwurf; mit dem Ende durch Löschen tritt sie auch ohne Zutun beim Anwenden des Löschprotokolls ein. | SPEC-676 Nr. 1 e) (5), SPEC-679 Nr. 3 | ja, `E2E-065` erweitert | Ende eines Schutzes nicht je Träger geführt |

### Wortlaut zu Ü-1

**SPEC-676 Nr. 1 e) (5),** vor „Dann ist der Inhalt nach SPEC-677 Nr. 7 a) zu entfernen.“:

> Folgt die Entfernung desselben Inhalts aus den Bedarfen mehrerer Quellobjekte, gilt das je Quellobjekt; das
> Zurückhalten endet erst, wenn es für jedes geendet hat.

**SPEC-679 Nr. 3,** statt „das Quellobjekt, dessen geprüfte Änderung ihn freigibt“:

> jedes Quellobjekt, für das das Zurückhalten noch gilt

**`E2E-065`,** neuer Buchstabe (w) unter „Löschung“, die Aufzählung unter „Einrichtung“ bleibt:

> (w) wie (g), zwei geschützte Objekte verlangen denselben Eintrag an derselben Ressource; eines wird gelöscht, danach
> das andere genehmigt geändert

Orakel:

> (w) nach dem Löschen bleibt der Eintrag im Ziel und gemeldet, nach der genehmigten Änderung wird er entzogen

Rote Mutation: Das Ende für ein Quellobjekt beendet das Zurückhalten des Inhalts.

Das setzt die angenommene Entscheidung durch („bis die Fachdomäne eine Änderung genehmigt“) und legt nichts Neues fest.
Eine danach erteilte Löschfreigabe und `KEEP` gelten weiter für die ganze Ressource.

### Antworten

- **Ende mit dem Löschen des Quellobjekts:** folgt aus der Entscheidung. Zurückgehalten wird allein für ein
  *fortbestehendes* Quellobjekt; ohne die Ergänzung hinge das Ergebnis an der Reihenfolge im Löschprotokoll.
- **Bleibt ein Zugang ungemeldet stehen?** Nein. Der Inhalt ist danach zu entfernen und damit ein ausstehender Entzug
  nach SPEC-679 Nr. 4 e) (1): Ressource, Auftrag und Meldung bleiben, bis er `VERIFIED` ist. Entfällt mit dem Objekt der
  letzte Bedarf, gilt der gewöhnliche Weg mit `ORPHANED` und Löschfreigabe; ohne Vollständigkeitsbeleg bleibt der
  Entzug zurückgehalten und gemeldet.
- **`E2E-065`:** Alle Teilfälle des Entwurfs stehen in (a) bis (d), (f) bis (r) und (t) bis (v), je mit Orakel. Neu sind
  (e) aus [ADR-0176](../plan/adr/0176-eigene-typen-fuer-erweiterungen-freigeben.md) und (s) zur Ergänzung.
- **SPEC-675 Nr. 2 c):** Die Ausnahmen in (1) und (3) nennen von dort aus, was SPEC-676 Nr. 1 e) (5) schon abweichend
  sagt. Keine neue Regel.
- **SPEC-677 Nr. 2 e) und SPEC-120:** nennen denselben Code für denselben Fall. Einschränkende Aufträge laufen weiter.
- **SPEC-679 Nr. 3:** nötig, damit das Ende bestimmbar ist; zu ergänzen nach Ü-1.
- **SPEC-440 Nr. 6:** stellt klar, dass eine Fachdomäne außerhalb des Frameworks Wächter und Teilnehmer umsetzt, wie die
  Entscheidung es verlangt. „Ohne Sperre“ ist verträglich, weil `applied` die Genehmigung per Compare-and-Set
  verbraucht.
- **„Typmodul der Anwendung oder einer Fachdomäne außerhalb des Frameworks“:** genauer als der Entwurf, gleiche
  Bedeutung.
- **`iam`:** keine Änderung. `identity` ist kein geschützter Typ, die Voreinstellung von `guardedTypes` ist leer, und
  SPEC-676 Nr. 1 e) gilt für `iam` nicht. Für die IAM-Typen bleiben alle Kennzeichnungen wie bisher.

**Verdikt:** Der Zusammenführung mit `main` steht nichts im Weg. Ü-1 gehört in den Text, bevor ein Slice das
Zurückhalten baut; am einfachsten davor.
