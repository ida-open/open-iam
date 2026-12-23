# ADR-0194: Den Eigentumsbeleg aufgeben, wenn ein Objekt im Ziel ersetzt wurde

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a), c), d),
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i), j), l),
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) („Löschumfang“),
[ADR-0193](0193-anfangsgeheimnis-bei-der-anlage.md) — Voraussetzung: Kennung (`identityField`) und `adopt` mit
`targetIdentity`; [ADR-0156](0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md),
[ADR-0180](0180-wirkung-und-ende-der-loeschfreigabe.md),
[ADR-0189](0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md),
[ADR-0190](0190-form-eines-entziehenden-bedarfs.md),
[ADR-0191](0191-entzug-ohne-lebenden-bedarf-aufgeben.md) — bleiben, werden ergänzt

**Supersedes:** —

**Schärft:**
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 3 und Nr. 4,
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 4, Nr. 5 und Nr. 7,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 2 bis
4, [SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek) und das Bedrohungsregister

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Die Bibliothek führt ein Konto. Jemand löscht es im Ziel und legt es unter gleichem Namen neu an. Die Kennung ist jetzt
eine andere und widerspricht dem gespeicherten Eigentumsbeleg. Die Ressource ist mehrdeutig, und die Bibliothek schreibt
nicht ([LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c)). Das ist
richtig: Das neue Konto kann jemand anderem gehören.

Es gibt aber keinen angemessenen Weg zurück:

| Versuch | Ergebnis heute |
|---|---|
| `adopt` | Übernommen wird allein ein fremdes Objekt; dieses ist mehrdeutig |
| `DISCARD` (`SPEC-677` Nr. 5) | Gibt höchstens zu entfernende Inhalte auf, nicht den Eigentumsbeleg |
| `releaseRemoval` (`SPEC-675` Nr. 2 c)) | `RELEASE` führt zu `WRITE_LOCKED`, `KEEP` beendet allein die Behandlung |
| Quellobjekt löschen | Danach entfällt die Ressource samt Beleg, aber auch das Quellobjekt |
| Bindung stilllegen und neu vorlegen | Trifft jedes Konto der Bindung |

An Zielen, an denen der Betreiber Konten selbst anlegt (ADR-0193), gehört das zum normalen Betrieb. Bis dahin wirkt auch
keine Schutzmaßnahme: Sie wird als blockiert gemeldet, das neue Konto bleibt aktiv.

**Jetzt entscheiden:** `DomainProvisioningPort` setzt auch die Fachdomäne um (`SPEC-675` Nr. 5 c) (1)). Eine Operation,
die nach dem ersten Signaturstand von `blf-provisioning-api` hinzukommt, bräche sie.

**Bedrohung:** Jemand gibt den Beleg auf, um einer Löschung oder Sperre zu entgehen, oder um ein fremdes Konto zu
übernehmen.

## Entscheidung

Wir wählen: **Eine berechtigte Person gibt den Beleg auf, eine andere übernimmt das neue Objekt.**

1. **Nur bei festgestelltem Ersatz.** Die Bibliothek hält fest, wenn ein Lesen unter dem Namen der Ressource genau ein
   Objekt mit anderer Kennung zeigt. Nur dann ist das Aufgeben möglich. Es ist damit keine bloße Behauptung.
2. **Eigene Operation** `releaseOwnership`, mit eigener Berechtigung (`OWNERSHIP_RELEASE`), einem Begründungscode und
   der neuen Kennung. Stimmt diese nicht mehr, passiert nichts.
3. **Danach ist das neue Objekt fremd,** auch wenn es ein eigenes Merkmal trägt; das kann aus einer Sicherung des Ziels
   stammen. Die Bibliothek schreibt nicht, bis es mit `adopt` übernommen ist, mit Vorschau und einzelner Freigabe.
4. **Vier Augen:** Wer den Beleg aufgegeben hat, kann nicht selbst übernehmen. Das Aufgeben allein braucht keine zweite
   Person: Es schreibt nichts, erweitert nichts und erlässt nichts. Vorher und nachher ist jede Änderung am Objekt
   gesperrt.
5. **Nichts Geschuldetes verschwindet.** Bedarfe, Schutzmaßnahmen und zu entfernende Inhalte bleiben und laufen nach der
   Übernahme. Eine ausstehende Löschung oder Deaktivierung bleibt sichtbar offen, bis sie nach der Übernahme ausgeführt
   oder mit `KEEP` beendet ist. Eine Schutzmaßnahme bleibt als blockiert gemeldet.
6. **Eine Löschfreigabe endet.** Sie galt dem alten Konto und darf das neue nicht treffen. Nach der Übernahme ist sie
   neu zu erteilen.
7. **Nicht während offener Aufrufe.** Läuft ein Auftrag oder ist ein Ausgang unbekannt, ist das Aufgeben abgewiesen: Das
   neue Konto könnte aus der eigenen verspäteten Anlage stammen. Die Schreibsperre endet allein nach `SPEC-677` Nr. 3.

**Was die Bibliothek nicht sieht:** Das alte Konto kann umbenannt statt gelöscht sein und unter anderem Namen
weiterbestehen. Sie liest nach dem Namen und erkennt das nicht, heute wie danach. Die Fachdomäne klärt es, bevor sie
aufgibt. Eine Bestandsaufnahme nennt ein solches Konto als nicht geführtes Objekt (ADR-0189).

**Restore:** Liegt die Sicherung vor dem Aufgeben, ist die Ressource wieder mehrdeutig, und der Weg beginnt neu. Liegt
sie zwischen Aufgeben und Übernahme, ist das Objekt fremd. Beides sperrt; keines schreibt.

**Verhältnis zu den Nachbarn:** Das Löschen über das eigene Merkmal (ADR-0189) gilt für ein solches Objekt nicht, bis es
übernommen ist. Die Form eines entziehenden Bedarfs (ADR-0190) bleibt. `DISCARD` (ADR-0191) gibt weiter Inhalte auf,
`releaseOwnership` allein den Beleg.

**Lastenheft:** Es trägt das ohne Änderung. Mit dem Beleg entfällt der Widerspruch; ein eindeutig bestimmter Treffer
ohne tragfähigen Beleg ist nach
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c) fremd, und die
Erstübernahme nach d) bleibt die einzige Schreiboperation darauf. Eine passende Kennung, die mit einem eigenen Merkmal
Eigentum belegen könnte, gibt es nach dem Aufgeben nicht.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) erlaubt autorisierte,
auditierte Entscheidungen, die keine Schutzgrenze umgehen.

**`iam`** bleibt unverändert: Dort ist die Operation abgewiesen; es gelten `SPEC-364` und `SPEC-365`.

## Frage an den Operator

**Anforderung:** Keine. Das Lastenheft bleibt, wie es ist.

**Technik** (setzt ein Ja zu ADR-0193, Teil B, voraus): Ein verwaltetes Konto wurde im Ziel gelöscht und unter gleichem
Namen neu angelegt. Soll eine berechtigte Person die alte Zuordnung aufgeben dürfen, damit eine zweite Person das neue
Konto übernehmen kann?

- **Ja (Empfehlung):** Ein einzelnes Konto lässt sich wieder verwalten. Die Bibliothek erlaubt das nur, wenn sie selbst
  gesehen hat, dass das Konto ein anderes ist. Bis zur Übernahme ändert sie nichts. Offene Sperren und Entzüge gehen
  nicht verloren; sie wirken auf das neue Konto, sobald es übernommen ist. Eine erteilte Löschfreigabe gilt für das neue
  Konto nicht. Dass das alte Konto nicht nur umbenannt wurde, muss die Fachdomäne vorher selbst prüfen.
- **Nein:** Das Konto bleibt gesperrt. Auswege sind allein, das zugehörige Objekt in der Fachdomäne zu löschen oder die
  ganze Zielbindung stillzulegen und neu anzulegen. Sperren und Entzüge für das neue Konto erledigt der Betreiber am
  Ziel. Später nachzurüsten bräche die Schnittstelle für Open PAM und Open NET.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Bleibt so | Nichts zu bauen | Zwei unverhältnismäßige Auswege; an Zielen, an denen der Betreiber anlegt, ein häufiger Fall; Schutzmaßnahmen bleiben blockiert |
| B — `adopt` ersetzt den alten Beleg in einem Schritt | Eine Operation weniger, kein Zwischenzustand | Die Übernahme beginnt auf einem mehrdeutigen Objekt; das Lastenheft erlaubt sie allein auf einem fremden. Ohne Übernahmewunsch lässt sich der Beleg nicht aufgeben; dieselbe Person kann beides |
| **C — Aufgeben und Übernehmen getrennt, durch zwei Personen (gewählt)** | Jeder Schritt folgt der Situationstabelle; beide sind auditiert; die vorhandene Übernahme bleibt der einzige schreibende Weg | Eine Operation, eine Berechtigung und ein Feld der Sicht mehr |
| D — Aufgeben mit Vorlage und Freigabe durch zwei Personen, danach `adopt` | Auch das Aufgeben hat zwei Augenpaare | Drei Schritte, ein Zustand mehr; das Aufgeben allein bewirkt nichts, was das rechtfertigt |
| E — Die Bibliothek erkennt den Ersatz und gibt den Beleg selbst auf | Keine Handarbeit | Ein Austausch im Ziel entzöge ihr still das Eigentum; niemand prüft, ob das alte Konto noch besteht |

## Konsequenzen

- Positiv: Der Weg nach einem Ersatz ist derselbe wie für jedes vom Betreiber angelegte Konto.
- Negativ, akzeptiert: Bis zur Übernahme wirkt keine Schutzmaßnahme auf das neue Konto. Das ist heute auch so und bleibt
  gemeldet; schneller ist allein der Betreiber am Ziel.
- Negativ, akzeptiert: Bleibt ein Ausgang ohne Nachweis unbekannt, bleibt auch dieser Weg zu. Die Sperre verlangt das
  Lastenheft.
- Negativ, akzeptiert: Kehrt das alte Konto nach dem Aufgeben unter seinen Namen zurück, ist es fremd und muss einzeln
  übernommen werden.
- Folge für die Fachdomäne: Sie bietet `releaseOwnership` und `adopt` verschiedenen Personen an, auch wenn ein
  technischer Zugang die Bibliothek aufruft. Die Prüfung der Bibliothek vergleicht allein die aufrufenden Principals.
- Aufwand: eine Operation, ein Wert in `AuthorityOperation`, ein Feld in `ResourceView`, drei Vertragsfälle. Alles
  gehört in den ersten Signaturstand von `blf-provisioning-api`.

## Fitness Function

| Zusage | Prüfung |
|---|---|
| Aufgeben, fremd, Übernahme durch eine andere Person, danach wirkt die Schutzmaßnahme | `PRV-CT-164` in `make contract-test` |
| Ohne festgestellten Ersatz, bei offenem Aufruf oder ohne Berechtigung passiert nichts | `PRV-CT-165` in `make contract-test` |
| Geschuldetes bleibt, Löschfreigabe endet, Restore sperrt | `PRV-CT-166` in `make contract-test` |

## Entwurf der Spezifikation

**SPEC-674 Nr. 3,** `AuthorityOperation` erhält nach `ADOPT` den Wert `OWNERSHIP_RELEASE`. **Nr. 4,** in der Zuordnung
für `iam`:

> Auf `OWNERSHIP_RELEASE` antwortet `ProvisioningAuthority` mit `DENY` und `ACCESS_DENIED`.

**SPEC-675 Nr. 4,** neuer Buchstabe e):

> - e) **Beleg aufgeben,** außer für `iam`: Zeigt ein Vorab-Abgleich oder ein Bestandslauf unter der `ResourceRef` einer
>   Ressource mit Eigentumsnachweis genau ein Objekt mit einer belegten anderen stabilen Kennung (SPEC-678 Nr. 1), hält
>   die Bibliothek diese als **Ersatzbefund** an der Ressource fest. Er entfällt, sobald ein späteres Lesen etwas
>   anderes zeigt; ein nicht lesbares Ergebnis ändert ihn nicht. An der Situation nach Nr. 6 ändert er nichts.
>   `releaseOwnership` fragt `OWNERSHIP_RELEASE` und gibt den Eigentumsnachweis auf. `causeCode` hat die Form nach
>   SPEC-677 Nr. 6 a). Nach der Autorisierung ist der Aufruf, auditiert und ohne Wirkung,
>   - `BINDING_NOT_ACTIVE` bei einer Bindung in `RETIRED`,
>   - `OWNERSHIP_MISSING` ohne Eigentumsnachweis,
>   - `WRITE_LOCKED`, solange `calls` nicht leer ist, ein Auftrag der Ressource in `IN_PROGRESS` oder `RECONCILING`
>     steht oder eine Übernahmeabsicht offen ist,
>   - `OBJECT_VERSION_CONFLICT` ohne Ersatzbefund oder wenn `targetIdentity` ihm nicht gleicht.
>
>   Eine unbekannte `resourceId` und eine eines anderen Mandanten sind `ACCESS_DENIED`. Er greift nicht auf das Ziel zu.
>   - (1) **Wirkung,** in einer Transaktion unter der Sperre der Ressource: Eigentumsnachweis und stabile Zielkennung
>     entfallen, `RemovalRelease` mit `RELEASE` endet, `KEEP` bleibt. Bedarfe, Vollständigkeitsbeleg, zu entfernende
>     Inhalte und Kennzeichen bleiben; jeder andere verlangte Inhalt ist hinzuzufügen (SPEC-677 Nr. 7 a)). Die
>     Bibliothek leitet mit neuer `desiredVersion` neu ab und vermerkt den Aufrufer an der Ressource.
>   - (2) **Bis zur Übernahme:** Solange der Vermerk besteht, gilt ein eindeutig bestimmtes Objekt unter dieser
>     `ResourceRef` als fremd (Nr. 6 Rang 4), auch mit eigenem Merkmal; Rang 1 bis 3 gehen vor. d) gilt nicht. Eine
>     ausstehende Behandlung nach `DISABLE` oder `REMOVE` (Nr. 2 b)) steht weiter aus, bis sie nach einer Übernahme
>     ausgeführt, mit `KEEP` beendet oder das Objekt nachweislich abwesend ist. Eine nicht ausführbare Schutzmaßnahme
>     ist `PROTECTIVE_MEASURE_BLOCKED`.
>   - (3) **Übernahme:** `adopt` durch dieselbe Person ist `FOUR_EYES_VIOLATION`, ohne Auftrag und ohne
>     Übernahmeabsicht. Die Vorschau weist auch die noch geschuldeten Entfernungen aus.
>   - (4) **Ende des Vermerks:** mit `ADOPTED`, mit einer eigenen Anlage in `APPLIED` und mit der Ressource. Bei einer
>     Ablösung geht er auf die Nachfolgerin über.

**SPEC-675 Nr. 5,** `DomainProvisioningPort` erhält nach `adopt`:

```text
releaseOwnership(context, commandId, resourceId: UUID, targetIdentity: Text, causeCode: Text): ResourceView
```

`ResourceView` erhält nach `ownership` das Feld `identityChanged: Boolean`. **Nr. 5 f)** dazu:

> `identityChanged` ist wahr, solange der Ersatzbefund nach Nr. 4 e) besteht und der Eigentumsnachweis nicht aufgegeben
> ist; die Kennung selbst nennt die Sicht nicht. `inSync` ist falsch, solange der Vermerk nach Nr. 4 e) besteht.

**SPEC-675 Nr. 7,** in der Bestimmung von „Offen“, nach „ausstehender Behandlung nach `DISABLE` oder `REMOVE` (Nr. 2
b)),“:

> auch nach Nr. 4 e) (2) ohne Einstufung als verwaist,

**SPEC-679 Nr. 2,** in der Aufzählung der erfassten Vorgänge:

> das Aufgeben eines Eigentumsnachweises mit `transition = OWNERSHIP_RELEASED` und dem `causeCode` als `cause`, ohne
> Kennung des Ziels,

**SPEC-679 Nr. 3,** nach „Der Eigentumsbestand führt die tatsächlich belegte stabile Identitätsbindung.“:

> Der Ressourcenbestand führt den Ersatzbefund und den Vermerk nach SPEC-675 Nr. 4 e).

**SPEC-679 Nr. 4 a),** `adopt` heißt „`adopt` und `releaseOwnership`“ im Satz zur Aufzeichnung der `commandId`; der
Ersatzbefund steht neben dem Eigentumsnachweis unter den Orten der Angaben. **Nr. 4 e) (2):**

> bei vorhandener eigener Ressource oder einer mit Vermerk nach SPEC-675 Nr. 4 e) die Behandlung nach `DISABLE` oder
> `REMOVE` (SPEC-675 Nr. 2 b)), auch ohne Löschfreigabe;

**SPEC-681,** Auslöser ergänzt: `OWNERSHIP_MISSING` und `WRITE_LOCKED` je um „oder `releaseOwnership` (SPEC-675 Nr. 4
e))“. `OBJECT_VERSION_CONFLICT`, `FOUR_EYES_VIOLATION` und `BINDING_NOT_ACTIVE` gelten schon.

**SPEC-682 Nr. 1:**

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-164` | e), f), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c), d) | Eigenes Konto, Bedarf `PRESENT`, dazu eine Schutzmaßnahme mit `DISABLED`. Der Test ersetzt das Konto im Ziel durch eines gleichen Namens mit anderer Kennung, in einem zweiten Lauf mit eigenem Merkmal. Abgleich: mehrdeutig, `identityChanged` wahr, `PROTECTIVE_MEASURE_BLOCKED`, kein Aufruf. Person A: `releaseOwnership`; das Konto ist in beiden Läufen fremd, kein Aufruf, Schutzmaßnahme weiter gemeldet, ein Audit-Ereignis `OWNERSHIP_RELEASED` mit Code und ohne Kennung. `adopt` durch A: `FOUR_EYES_VIOLATION`. `adopt` durch B nach Vorschau und Freigabe: allein die freigegebenen Unterschiede, `ADOPTED`, das Konto ist deaktiviert |
| `PRV-CT-165` | e), i) | Je einzeln: ohne Berechtigung; Kennung unverändert; Konto abwesend; zwei Treffer; Kennung nicht belegt; `targetIdentity` eines inzwischen erneut ersetzten Kontos; Aufruf mit unbekanntem Ausgang; Auftrag in `IN_PROGRESS`; offene Übernahmeabsicht; Bindung in `RETIRED`; Fachdomäne `iam`. Jeweils der Code nach SPEC-675 Nr. 4 e), Beleg und Aufträge unverändert, kein Zugriff auf das Ziel. Wirkt die eigene verspätete Anlage und erzeugt die neue Kennung: `WRITE_LOCKED`, bis ihr Ausgang geklärt ist |
| `PRV-CT-166` | c), e), j), [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Boundary (Löschumfang)“ | `REMOVE`, Ressource verwaist, `RELEASE` erteilt, ein Mitglied zu entfernen, Konto ersetzt. `releaseOwnership`: `removalRelease` leer, das neue Konto steht unverändert, `inSync` falsch, `retireBinding` `BINDING_IN_USE`. Quellobjekt gelöscht: Die Ressource bleibt, bis `KEEP` und das Verwerfen des Entzugs nichts mehr ausstehen lassen. Mit neuem Bedarf und Übernahme: Das Mitglied wird entfernt, gelöscht wird nichts. Restore auf den Stand vor dem Aufgeben: mehrdeutig; auf den danach: fremd; beide Male kein Aufruf |

**Bedrohungsregister,** neue Zeile; Kennung des Sicherheitstests bei der Übernahme vergeben:

| Kennung | Klasse | Bedrohung | Maßnahme |
|---|---|---|---|
| `THR-512` | T/E/R | Jemand gibt einen Eigentumsnachweis auf, um einer Sperre oder Löschung zu entgehen oder ein fremdes Konto zu übernehmen, bei DF-135; A-123 | Aufgeben allein bei festgestelltem Ersatz, eigene Berechtigung, Audit mit Grund, Geschuldetes bleibt, Übernahme durch eine andere Person mit einzelner Freigabe (SPEC-675 Nr. 4 e)) |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Nach dem Aufgeben gilt das Objekt wegen eigenen Merkmals als eigen | `PRV-CT-164` |
| Dieselbe Person übernimmt | `PRV-CT-164` |
| Aufgeben beendet die Schutzmaßnahme; ihre Meldung entfällt (je eine) | `PRV-CT-164` |
| Audit fehlt oder nennt die Kennung (je eine) | `PRV-CT-164` |
| Aufgeben ohne Ersatzbefund; `targetIdentity` nicht verglichen (je eine) | `PRV-CT-165` |
| Aufgeben trotz unbekanntem Ausgang, laufendem Auftrag oder offener Übernahme (je eine) | `PRV-CT-165` |
| Aufgeben räumt `calls` | `PRV-CT-165` |
| Löschfreigabe gilt für das neue Konto weiter | `PRV-CT-166` |
| Ausstehende Behandlung oder zu entfernendes Mitglied entfällt (je eine) | `PRV-CT-166` |
| `inSync` wahr; Stilllegen gelingt (je eine) | `PRV-CT-166` |

## Sicht

Die Sicht ändert sich nicht: Weder Komponente noch Vertrauensgrenze kommen hinzu.

## Gesucht nach

„Eigentumsbeleg“, „Eigentumsnachweis“, „mehrdeutig“, „widersprüchliche Identität“, „stabile Kennung“, `Ownership`,
`adopt`, `releaseRemoval`, `KEEP`, `DISCARD`, `REMOVAL_ABANDONED`, `AuthorityOperation`, `ResourceView`, `inSync`,
`FOUR_EYES_VIOLATION`, „Ausstehend“, „Offen“, `PRV-CT-16`, `THR-51` in Lastenheft, Spezifikation, Sicht, ADRs und
Plänen. Gelesen: `SPEC-674` Nr. 3, `SPEC-675` Nr. 2 und 4 bis 7, `SPEC-677` Nr. 2 e), Nr. 3, Nr. 5 bis 7, `SPEC-678` Nr.
1 und 2, `SPEC-679` Nr. 2 bis 4, `SPEC-680`, `SPEC-681`, ADR-0189 und ADR-0191.

Unverändert bleiben: die Reihenfolge der Situationen (`SPEC-675` Nr. 6), das Ende der Schreibsperre (`SPEC-677` Nr. 3)
und die Restore-Sperre (`SPEC-680`); das Aufgeben schreibt nicht, und der Auftrag der Übernahme folgt ihr wie jeder
andere.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass Konten in großer Zahl ersetzt werden und der Weg je Konto nicht trägt.
- Eine Fachdomäne meldet einen Fall, in dem ein umbenanntes altes Konto nach dem Aufgeben unbemerkt weiterbestand.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`, Anlass ist der Befund F-7 im Review zu ADR-0193. Das Review gemeinsam mit dem
  Entwurf der Spezifikation steht aus.

---

**Accepted-ADRs werden nicht überschrieben.** Eine inhaltliche Änderung entsteht als neue ADR mit `Supersedes`.
