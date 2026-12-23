# ADR-0182: Löschumfang in der Provisionierungsbibliothek

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) („Löschumfang“, „Löschung
nach Restore“), [LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), i), j), l),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0173](0173-abweichung-und-aenderung-getrennt-ausfuehren.md) — ergänzt, nichts davon abgelöst

**Setzt voraus:** [ADR-0180](0180-wirkung-und-ende-der-loeschfreigabe.md), allein für Teil B: Eine spätere Löschfreigabe
für eine verwaiste Ressource erzeugt den Löschauftrag, und eine Vorabfreigabe wirkt beim Entfall des letzten Bedarfs.
Wirkung und Ende der Freigabe regelt allein sie.

**Schärft:** [SPEC-125](../../../spec/specification.md#spec-125--relationen-und-löschen) e),
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 5 c) und f),
[SPEC-676](../../../spec/specification.md#spec-676--sollzustand-konflikte-und-schutzmaßnahmen) Nr. 1,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 5 und Nr.
7 a), [SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) neu
Nr. 4, `SPEC-341` Nr. 1 c), [SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) sagt für jedes Objekt zu, dass sein
Löschen Attributwerte und externe Kennungen aus Aufträgen jedes Zustands entfernt, auch nach einem Restore. Für `iam`
ist das festgelegt (`SPEC-125` e), `SPEC-451`, `SPEC-999`). Für jede andere Fachdomäne sagt die Spezifikation nichts:
Bedarfe, Sollzustand, Aufträge und Ressourcenbestand der Bibliothek führen Feldwerte, Namen von Mitgliedern und den
Schlüssel im Ziel, und niemand entfernt sie.

Die Regelung von `iam` passt nicht unverändert. Dort hat ein Auftrag genau ein Quellobjekt. In der Bibliothek gehört er
einer Ressource, die mehreren Quellobjekten dienen kann. Und eine Identität lässt sich erst löschen, wenn ihre Konten
nachweislich deaktiviert sind; ein Objekt einer anderen Fachdomäne lässt sich löschen, während sein Zugang im Ziel noch
besteht.

## Entscheidung

Wir wählen **einen einzigen Ort für Inhalte: Ein Inhalt steht im Bestand der Ressource, bis er im Ziel nachweislich
entfernt ist, und in einem Auftrag nur, solange dieser ihn ausführt**. Teil A gilt nach dem heutigen Lastenheft und ist
für sich annehmbar. Teil B braucht einen Satz im Lastenheft.

### Teil A — Aufträge und gemeinsame Ressourcen

- **Aufträge behalten keine Inhalte.** Abgeschlossene und überholte Aufträge verlieren Feldwerte, Mitglieder und
  Schlüssel sofort. Es bleiben Kennungen, Zustand, Codes und Zeitpunkte. Damit muss die Bibliothek nicht wissen, von
  welchem Objekt ein Name stammt: Auch die Kennung eines gelöschten Nachbarn verschwindet, sobald ihr Entzug verifiziert
  ist.
- **Das Löschen eines Quellobjekts beendet seine Bedarfe,** in derselben Transaktion, für jede Fachdomäne und ohne deren
  Zutun. Eine verspätete Ableitung bringt sie nicht zurück.
- **Eine Ressource mit weiteren Bedarfen besteht fort.** Was allein das gelöschte Objekt verlangte, ist zu entfernen;
  der Entzug läuft und trägt die Angabe bis zu seiner Verifikation. Das ist die Ausnahme, die das Lastenheft für
  Aufträge zu anderen Objekten schon enthält.
- **Laufender Versuch:** Er beginnt keinen weiteren Schreibaufruf und verliert seine Inhalte mit seinem Ende. Ein
  abgebrochener Aufruf kann noch wirken; der folgende Entzug braucht seinen Ausgang.
- **Restore:** Das Anwenden des Löschprotokolls wirkt gleich, auf dem Stand der Sicherung.
- **Kein neuer Port, kein neuer Zustand, kein neuer Code.** Die Bibliothek setzt den vorhandenen `MutationParticipant`
  um.

### Teil B — Ressourcen, die allein dem gelöschten Objekt dienten

Wörtlich gelesen verlangt das Lastenheft hier, dass die offenen Aufträge verworfen werden, nichts mehr im Ziel geschieht
und jede Kennung verschwindet. Der Zugang des gelöschten Objekts bliebe dann im Ziel bestehen, und niemand wüsste davon.
Wir schlagen deshalb vor: **Ein ausstehender Entzug läuft auch hier zu Ende.** Bis dahin bleibt allein, was er braucht:
Schlüssel, Eigentumsnachweis und die zu entfernenden Inhalte. Danach entfällt die Ressource ganz.

- Ausstehend ist auch die Behandlung nach `DISABLE` und `REMOVE`, bei `REMOVE` auch ohne Löschfreigabe: Sonst hülfe eine
  spätere Freigabe nicht mehr.
- Bei `RETAIN` ohne offenen Entzug entfällt die Ressource sofort; das Objekt im Ziel bleibt und ist nicht mehr
  verwaltet.
- Verwirft ein Berechtigter den letzten Auftrag, ist der Entzug aufgegeben und die Angaben entfallen. So endet der
  Vorgang immer durch Verifikation oder durch eine auditierte Entscheidung.
- Verlangt ein neuer Bedarf dieselbe Ressource, bevor sie entfallen ist, wird entfernt, was er nicht verlangt. Der neue
  Eigentümer erbt keinen Zugang des gelöschten.

**Geprüfte Abläufe** — gesucht nach verbliebenen Angaben und nach einem Zugang, den das Löschen im Ziel vergisst:

| Ablauf | Ergebnis | Teil | Fall |
|---|---|---|---|
| Zwei Quellobjekte an einer Ressource, eines wird gelöscht | sein Mitglied wird entzogen, danach findet der Scanner es nirgends | A | `PRV-CT-120` |
| Beide verlangen dasselbe Mitglied | es bleibt, als Angabe des anderen | A | `PRV-CT-120` |
| Löschen, während ein Versuch das Mitglied hinzufügt | kein weiterer Aufruf, danach Entzug | A | `PRV-CT-120` |
| Ausgang eines Aufrufs unbekannt | Angabe bleibt bis zum Nachweis sicherer Fortsetzung | A | `PRV-CT-120` |
| Zurückgehaltener Auftrag (`HELD`) oder einer in `QUARANTINED` mit älterem Stand | verliert seine Inhalte, ohne dass ihn ein Worker übernimmt | A | `PRV-CT-120` |
| Verspätete Ableitung erfasst einen Bedarf des gelöschten Objekts | er entsteht nicht | A | `PRV-CT-120` |
| Restore vor das Löschen, danach Löschprotokoll | wie beim Löschen; ein offener Entzug der Sicherung läuft | A, B | `PRV-CT-122` |
| Letzter Bedarf, `REMOVE` mit Vorabfreigabe | wird gelöscht, danach keine Angabe mehr | B | `PRV-CT-121` |
| Letzter Bedarf, `REMOVE` ohne Freigabe | gemeldet; nach späterer Freigabe gelöscht | B | `PRV-CT-121` |
| Letzter Bedarf, `RETAIN`, ein Entzug noch offen | Entzug läuft, danach entfällt die Ressource | B | `PRV-CT-121` |
| Neues Objekt verlangt dieselbe Ressource vor dem Entfernen | Zugänge des gelöschten werden entzogen | B | `PRV-CT-121` |

**Lesarten:** Nicht entfernt werden Werte, die ein fortbestehendes Objekt selbst als nicht berechnetes Attribut führt;
das Lastenheft nimmt sie aus. Berechnete Werte folgen von selbst: Ändert die Neuberechnung nach dem Löschen einen Wert,
leitet die Fachdomäne den Bedarf neu ab, und der alte Inhalt fällt nach Teil A weg.

## Fragen an den Operator

1. **Lastenheft-Satz zu Teil B.** Vorschlag in
   [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), Absatz „In Aufträgen zu anderen
   Objekten …“, am Ende, Version 0.121.0:

   > Diente eine Ressource der fachdomänenunabhängigen Provisionierung
   > ([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)) allein dem gelöschten
   > Objekt, bleibt ihr ausstehender Entzug ebenso ausführbar, auch ein Löschen oder Deaktivieren, das noch auf eine
   > Freigabe wartet. Ihre Kennung und die Angaben, die er oder ein schon gesendeter Aufruf braucht, bleiben allein,
   > bis er verifiziert oder durch eine berechtigte Entscheidung verworfen ist; der offene Vorgang wird gemeldet. Für
   > jede Ausnahme, die dieses Lastenheft für einen Entzug an einem anderen Objekt nennt, steht er diesem gleich. Alle
   > übrigen Aufträge zu ihr werden verworfen. Für die IAM-Provisionierung ändert sich nichts.

   Neues Kriterium:

   > - **Boundary (Löschumfang, Ressource einer Fachdomäne):** Gegeben: Objekt O einer Fachdomäne ohne IAM und eine
   >   Ressource mit nachgewiesenem Eigentum, die allein O dient und beim Wegfall des letzten Bedarfs entfernt werden
   >   soll, ohne erteilte Löschfreigabe. Wenn: O gelöscht und die Freigabe danach erteilt wird; in einem zweiten Lauf
   >   wird die Löschung zuvor nach einem Restore erneut angewendet. Dann: ist der offene Vorgang bis zur Freigabe
   >   gemeldet, danach ist die Ressource im Ziel entfernt, und kein Auftrag und kein Bestand der Provisionierung
   >   trägt noch eine Angabe von O.

   | Option | Folge |
   |---|---|
   | **1 — Satz aufnehmen (empfohlen)** | Kein vergessener Zugang; eine Kennung bleibt länger gespeichert, solange der Entzug offen ist |
   | 2 — Lastenheft unverändert | Offene Aufträge werden verworfen, alle Angaben entfallen, der Zugang bleibt im Ziel. Jede Fachdomäne muss vor dem Löschen selbst entziehen und auf die Verifikation warten; nach einem Restore geht auch das nicht |
   | 3 — Löschen abweisen, solange ein Entzug offen ist | Kein vergessener Zugang im Normalbetrieb; ein nicht erreichbares Ziel verhindert die Löschung personenbezogener Daten. Das Löschprotokoll lässt sich nicht abweisen, dort bleibt die Lücke von 2. Braucht ebenfalls einen Satz |

   Teil B setzt Option 1 um. Bei 2 oder 3 entfällt er und wird vor dem Bau neu vorgelegt; Teil A bleibt.
2. **Frist: Wir empfehlen keine.** Nach Ablauf einer Frist gäbe es zwei Automatismen, und beide schaden: die Kennung
   löschen und den Zugang vergessen, oder ohne Freigabe entfernen. Das Ende ist auch ohne Frist bestimmt, und der
   Vorgang bleibt gemeldet. Will der Auftraggeber dennoch eine Höchstdauer bis zur Entscheidung, ist das eine neue
   Zusage im Lastenheft; ihre Folge sollte allein eine Meldung sein. Ob die unbefristete Aufbewahrung bis zur
   Entscheidung rechtlich genügt, beurteilt der Datenschutzbeauftragte.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Regelung von `iam` übernehmen: jeder Auftrag trägt sein Quellobjekt und wird mit ihm bereinigt | Vorbild vorhanden | Ein Auftrag dient mehreren Quellobjekten; Verwerfen nähme den übrigen ihre Änderung, und der Name eines Nachbarn bliebe |
| B — Jede Angabe trägt die Kennung ihres Objekts, das Löschen sucht danach | Entfernt gezielt | Neues öffentliches Feld an jedem Mitglied und Wert; eine Fachdomäne, die es vergisst, behält Personendaten unbemerkt |
| C — Die Fachdomäne räumt selbst auf | Kein Text in der Bibliothek | Sie erreicht Aufträge und Bestand der Bibliothek nicht; jede müsste dieselbe Regel nachbauen |
| **D — Inhalte allein im Bestand der Ressource, bis entfernt (gewählt)** | Gilt ohne Zutun, auch für Nachbarn; keine neue Signatur | Ein abgeschlossener Auftrag zeigt nicht mehr, welche Werte er schrieb |

## Konsequenzen

- Positiv: Die Löschzusage gilt für jede Fachdomäne, ohne dass sie etwas dafür tut.
- Negativ, bewusst: Ein abgeschlossener Auftrag nennt seine Operationen und Ausgänge, nicht die Werte. Wer wissen will,
  was geschrieben wurde, sieht den bestätigten Sollzustand oder das Ziel.
- Negativ, akzeptiert: Ein Quellobjekt, das kein Objekt des Frameworks ist, etwa ein eigener Datensatz der Fachdomäne,
  erreicht diese Regel nicht; das Lastenheft sagt den Löschumfang für Objekte zu. Lässt die Fachdomäne seine Bedarfe
  entfallen, verschwinden seine Angaben nach Teil A aus Aufträgen und, sobald ihr Entzug verifiziert ist, aus
  gemeinsamen Ressourcen; der Schlüssel einer allein ihm dienenden Ressource bleibt. Die Anwenderdokumentation nennt die
  Grenze.
- Negativ, akzeptiert: Eine Fachdomäne mit eigenem `OrderStore` und eigenen Freigabedatensätzen (`SPEC-675` Nr. 5 c))
  entfernt die Angaben dort selbst.
- Folgepflicht: Der erste Bau der Bibliothek setzt beide Teile um und beginnt erst, wenn über beide entschieden ist: Was
  ein Auftrag speichert, lässt sich nachträglich nur mit einer Migration ändern. Der Signaturstand ändert sich nicht.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-120` bis `PRV-CT-122` | `make test` |
| Signaturstand | keine geänderte Signatur | `make port-signaturen-check` |

## Entwurf der Spezifikation

Gilt erst mit der Annahme; bis dahin bleibt `spec/` unverändert.

### Entwurf zu Teil A

**SPEC-679 Nr. 4,** neu:

> 4. **Löschumfang** ([LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
>    [LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)), außer für `iam` (SPEC-125
>    e), SPEC-999): Angaben sind Feldwerte, Mitglieder, `externalKey`, stabile Zielkennung und Versionsmerkmale des
>    Ziels.
>    - a) **Ein Ort:** Angaben stehen in Bedarf, Sollzustand, Stand je Inhalt (SPEC-677 Nr. 7), Bezug und
>      Eigentumsnachweis der Ressource, sonst allein in den Aufträgen nach b). Der Sollzustand führt allein die aktuelle
>      `desiredVersion`, ein Bedarf allein seinen aktuellen Inhalt; ein entfallener Bedarf wird entfernt. Ein Inhalt,
>      der nach SPEC-677 Nr. 7 a) entfernt ist, steht nirgends mehr.
>    - b) **Aufträge:** Die Transaktion, die einen Auftrag nach `VERIFIED` oder `DISCARDED` stellt, leert `operations`.
>      Die Transaktion, die `desiredVersion` einer Ressource erhöht, leert `operations` jedes älteren Auftrags der
>      Ressource, auch in `HELD` und `QUARANTINED`. Einer in `IN_PROGRESS` oder `RECONCILING` behält sie, bis er diesen
>      Zustand verlässt, einer mit unbekanntem Ausgang, solange die sichere Fortsetzung sie braucht (SPEC-677 Nr. 3).
>      `results`, `code`, Versuche, Kennungen und Zeitpunkte bleiben. Was die Bibliothek über schon vorgelegte
>      Abweichungen festhält, gehört zum Auftrag und entfällt mit `operations`.
>    - c) **Löschen eines Quellobjekts:** Wird ein Objekt gelöscht, entfällt in derselben Transaktion jeder Bedarf jeder
>      Fachdomäne, dessen `source` seinen Typ und seine Kennung nennt, wie ein ausdrücklich genannter Entfall; der
>      Vollständigkeitsbeleg bleibt nach SPEC-676 Nr. 1 b). Jede betroffene Ressource wird mit neuer `desiredVersion`
>      abgeleitet. `blf-provisioning` setzt dafür `MutationParticipant.applied` um; das gilt auch beim Anwenden des
>      Löschprotokolls (SPEC-125 g) (7)).
>    - d) **Verbleibende Bedarfe:** Führt die Ressource danach noch einen Bedarf, ist zu entfernen, was allein das
>      gelöschte Objekt verlangte. Diese Angaben bleiben, bis der Entzug `VERIFIED` ist, auch wenn er zurückgehalten,
>      gesperrt oder in `QUARANTINED` ist; gemeldet ist er nach den dafür geltenden Regeln.

**SPEC-125 e),** neu:

> - (6) **Provisionierungsbibliothek:** Ein Auftrag einer anderen Fachdomäne als `iam` gehört einer Ressource, die
>   mehreren Quellobjekten dienen kann. Was mit dem Löschen eines davon entfällt, legt SPEC-679 Nr. 4 fest; (1) bis (5)
>   gelten dort nicht.

**SPEC-341 Nr. 1 c),** Ergänzung nach den Sätzen zu `applied`:

> `applied` des Teilnehmers von `blf-provisioning` ruft die Object-Komponente nach dem aller anderen, damit Bedarfe, die
> ein anderer Teilnehmer in derselben Transaktion erfasst, schon geführt sind.

**SPEC-676 Nr. 1,** nach „Nichtnennung ist kein Entfall.“:

> Ein schon entfallener Bedarf in `removed` ist ohne Wirkung. Nennt `source` einen registrierten Typ, hält `record` das
> Objekt bis zum Commit geteilt gegen das Löschen; besteht es nicht, entsteht der Bedarf nicht, und ein geführter mit
> dieser `demandId` entfällt. Die übrigen des Aufrufs werden erfasst. Ein Deadlock mit einem gleichzeitigen Löschen ist
> `CONFLICT` und wird wiederholt (SPEC-441 Nr. 2).

**SPEC-675 Nr. 5 c) (2),** letzter Satz: Nach „Lease-, Status-, Wiederaufnahme- und Verifikationseinträge“ steht „und
das Leeren von `operations` (SPEC-679 Nr. 4 b))“.

### Entwurf zu Teil B

**SPEC-679 Nr. 4,** nach d):

>    - e) **Kein weiterer Bedarf:** Endet mit c) der letzte Bedarf, ist jeder nicht abgeschlossene Auftrag der Ressource
>      `DISCARDED` mit `ORDER_SUPERSEDED`, einer nach b) laufender oder ungeklärter mit seinem Ende. **Ausstehend** ist
>      ein Entzug, solange eines davon besteht: ein zu entfernender Inhalt; bei vorhandener eigener Ressource die
>      Behandlung nach `DISABLE` oder `REMOVE` (SPEC-675 Nr. 2 b)), auch ohne Löschfreigabe; ein unbekannter Ausgang
>      eines Aufrufs, der noch eine dieser Folgen haben kann. Bestätigte Inhalte und Bedarfe werden sofort entfernt;
>      `externalKey`, Eigentumsnachweis und zu entfernende Inhalte bleiben, bis nichts mehr aussteht. Für ihr Leeren und
>      Löschen genügt das Lesen des Ziels (SPEC-677 Nr. 1 g)); eine Abweichung an ihr wird nicht vorgelegt.
>    - f) **Ende:** Mit der Transaktion, nach der nichts mehr aussteht, oft schon der des Löschens, entfallen Ressource,
>      Sollzustand, Stand, Eigentumsnachweis, Löschfreigabe und Sperren. Das Ziel ändert das nicht; ein dort
>      verbliebenes Objekt ist nicht mehr verwaltet. Verwirft eine Entscheidung nach SPEC-677 Nr. 5 den letzten offenen
>      Auftrag einer solchen Ressource, ist ihr Entzug aufgegeben, und sie entfällt ebenso; das Audit-Ereignis der
>      Entscheidung nennt die `resourceId`. Solange etwas aussteht, nennt die Lesesicht sie mit `orphaned` und ohne
>      Bedarf, und die Meldung `ORPHANED` steht.

**SPEC-677 Nr. 7 a),** nach „dann ist zu entfernen, was der neue Sollzustand nicht verlangt (SPEC-676 Nr. 1 e))“:

> ; sind bestätigte Inhalte nach SPEC-679 Nr. 4 e) schon entfernt, ist das jeder Inhalt des verwalteten Umfangs, den der
> nächste Vorab-Abgleich zeigt und der neue Sollzustand nicht verlangt

**SPEC-677 Nr. 5,** am Ende:

> `DISCARD` am letzten offenen Auftrag einer Ressource, deren letzter Bedarf mit dem Löschen seines Quellobjekts endete,
> gibt ihren Entzug auf (SPEC-679 Nr. 4 f)).

**SPEC-675 Nr. 5 f),** Ergänzung:

> `resource` einer nach SPEC-679 Nr. 4 f) entfallenen Ressource ist leer; `releaseRemoval` ist dort `ACCESS_DENIED` wie
> bei einer unbekannten.

## Fälle

| Fall | Kriterium | Inhalt |
|---|---|---|
| `PRV-CT-120` | [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Boundary (Löschumfang)“ und „(…, Auftrag zu einem anderen Objekt)“, [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e) | O und P verlangen dieselbe Ressource, O die Mitglieder a und b, P b und c, alle mit synthetischen Personendaten. Aufträge in `VERIFIED`, `DISCARDED`, `QUARANTINED` und `HELD`; O wird gelöscht. Sofort: kein Bedarf mit `source` O, `operations` jedes dieser Aufträge leer, Kennungen, Zustand, `results` und Codes unverändert. Danach genau ein Entzug von a, b und c bleiben im Ziel. Bis `VERIFIED` steht a allein an der Ressource und im Entzug, danach findet der Scanner a in keiner Tabelle der Bibliothek. Derselbe Lauf mit abgewiesenem Entzug: a bleibt bis nach `RESUME` und `VERIFIED`. Löschen, während ein Auftrag mit zwei Aufrufen a hinzufügt, nach dem ersten: kein zweiter Aufruf, `operations` mit seinem Ende leer, dann Entzug. Erster Aufruf `UNKNOWN`: kein Schreibaufruf bis zum Nachweis, dann Entzug. `record` mit einem Bedarf von O nach dem Löschen und gleichzeitig in beiden Reihenfolgen, daneben ein Bedarf von P: allein der von P ist geführt. `removed` nennt einen schon entfallenen Bedarf: gelingt. Gegenprobe: P lässt b entfallen: b wird entzogen und ist danach nirgends mehr |
| `PRV-CT-121` | neues Kriterium, c), e) | O verlangt eine Ressource allein. **`REMOVE` mit Vorabfreigabe:** O gelöscht: ein `DELETE`, `VERIFIED`; danach keine Angabe, kein Datensatz der Ressource, Aufträge mit Kennungen. **Ohne Freigabe:** kein `DELETE`, `ORPHANED` und `REMOVAL_NOT_AUTHORIZED` gemeldet, Feldwerte und bestätigte Mitglieder sofort entfernt, Schlüssel vorhanden; nach `releaseRemoval` gelöscht und nirgends mehr. **`DISABLE`:** deaktiviert, dann entfallen. **`RETAIN`:** ohne offenen Entzug sofort entfallen, Ziel unverändert; mit offenem Entzug von a läuft dieser zuerst. **Aufgegeben:** `DELETE` abgewiesen, `DISCARD` durch einen Berechtigten: entfallen, auditiert, Ziel unverändert. **Neuer Bedarf** von Q für denselben Schlüssel vor der Freigabe, mit Mitglied d: a im Ziel entzogen, d hinzugefügt, `DriftHandler` nicht gefragt. **Nie angelegt:** offene Anlage verworfen, kein Aufruf, sofort entfallen |
| `PRV-CT-122` | [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Boundary (Löschen nach Restore)“, j) | Sicherung mit den Beständen von `PRV-CT-120` und `PRV-CT-121`, je einem offenen Entzug und einem offenen Hinzufügen von a; danach O gelöscht, Restore mit und ohne Angabe. Vor `READY` derselbe Bestand wie nach dem Löschen. Danach laufen die Entzüge sofort, a wird nie hinzugefügt, und am Ende findet der Scanner keine Angabe von O. Eine im Verlustfenster schon gelöschte Ressource mit `REMOVE`: nach der erneuten Freigabe `VERIFIED` ohne Schreibaufruf |

`PRV-CT-121` und die Teile mit der allein von O verlangten Ressource in `PRV-CT-122` gehören zu Teil B.

## Rote Mutationen

| Mutation | Rot in | Teil |
|---|---|---|
| Ein abgeschlossener Auftrag behält `operations` | `PRV-CT-120` | A |
| Ein überholter Auftrag in `HELD` oder `QUARANTINED` behält sie | `PRV-CT-120` | A |
| `operations` eines Auftrags mit unbekanntem Ausgang wird sofort geleert | `PRV-CT-120` | A |
| Das Löschen lässt die Bedarfe des Objekts bestehen | `PRV-CT-120` | A |
| Das Löschen verwirft den Entzug an der gemeinsamen Ressource | `PRV-CT-120` | A |
| Das Löschen entfernt a aus dem Bestand, bevor der Entzug `VERIFIED` ist | `PRV-CT-120` | A |
| Auch b wird entzogen | `PRV-CT-120` | A |
| `record` nimmt einen Bedarf eines gelöschten Objekts an | `PRV-CT-120` | A |
| `applied` wirkt beim Anwenden des Löschprotokolls nicht | `PRV-CT-122` | A |
| Die allein von O verlangte Ressource entfällt trotz offenem Entzug sofort | `PRV-CT-121` | B |
| Sie bleibt nach `VERIFIED` bestehen | `PRV-CT-121` | B |
| `REMOVE` ohne Freigabe gilt nicht als ausstehend | `PRV-CT-121` | B |
| `DISCARD` lässt ihre Angaben stehen | `PRV-CT-121` | B |
| Ein neuer Bedarf lässt den Zugang des gelöschten Objekts als Abweichung stehen | `PRV-CT-121` | B |
| Bestätigte Inhalte bleiben bis zum Löschen gespeichert | `PRV-CT-121` | B |

## Sicht

`blf-provisioning` setzt `MutationParticipant` um; die Tabelle der Verträge nennt es dort.

## Gesucht nach

`Löschumfang`, `SourceObject`, `source`, `operations`, `OrderStore`, `externalKey`, `SOURCE_OBJECT_DELETED`,
`ORDER_SUPERSEDED`, `MutationParticipant`, `replayDeletion`, `blf_prov_`, `ORPHANED`, `onLastDemand`, `releaseRemoval`,
„Entzug an einem anderen Objekt“. Gelesen: `SPEC-119` Nr. 3, `SPEC-125`, `SPEC-225` Nr. 7, `SPEC-341` Nr. 1 c),
`SPEC-386` Nr. 6, `SPEC-428` Nr. 3 und 8, `SPEC-451` Nr. 8, `SPEC-674` Nr. 3, `SPEC-675` Nr. 1, 2, 5 und 7, `SPEC-676`,
`SPEC-677`, `SPEC-678` Nr. 1, `SPEC-679`, `SPEC-680`, `SPEC-997` bis `SPEC-999`, dazu die Entwürfe von
[ADR-0174](0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md),
[ADR-0179](0179-arbeitsbereich-eines-externen-moduls.md) und [ADR-0180](0180-wirkung-und-ende-der-loeschfreigabe.md).
`iam`: verglichen mit [ADR-0158](0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md);
[ADR-0156](0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md) trägt den Vollständigkeitsbeleg,
[ADR-0157](0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md) und
[ADR-0159](0159-ausweg-bei-fehlerhaften-vermerken-der-ablage.md) berühren den Löschumfang der Bibliothek nicht.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass sie nach Abschluss eines Auftrags die geschriebenen Werte aus ihm lesen muss.
- Ein offener Vorgang nach Teil B ist bei einem Betreiber liegen geblieben, weil ihn niemand entschieden hat.

Ort für beide: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`; Anlass sind die offene Festlegung vor dem Bau der Bibliothek und der Befund F-14
  zu [ADR-0174](0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md).

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
