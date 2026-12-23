# ADR-0169: Ablösung und Stilllegung einer Zielbindung

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0154](0154-connector-identitaet-und-version-in-der-zielbindung.md), allein in Nr. 3 der Satz „Eine
Änderung von Ziel oder Bereich braucht eine neue Bindung und ihre reguläre Abgrenzungsprüfung.“, soweit er für eine neue
Bindung, die eine bestehende ablöst, auch die Abgrenzung gegen diese verlangt. Alles Übrige von ADR-0154 gilt fort,
auch die Versionssperre und die erneute Freigabe derselben Bindung.

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), f), i), l),
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) m),
[ADR-0154](0154-connector-identitaet-und-version-in-der-zielbindung.md) — teilweise abgelöst, siehe `Supersedes`,
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md) (ergänzt)

**Schärft:**
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 3 und Nr. 4 b), c) und e),
[SPEC-451](../../../spec/specification.md#spec-451--provisionierungsauftrag-datensatz-und-persistenz) Nr. 4,
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3, Nr. 3 a), Nr. 5
und neu Nr. 7,
[SPEC-676](../../../spec/specification.md#spec-676--sollzustand-konflikte-und-schutzmaßnahmen) Nr. 1, auch d) und g),
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 a),
Nr. 3,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 1 bis
3,
[SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
[ARC-222](../../../spec/architecture.md#arc-222), [ARC-223](../../../spec/architecture.md#arc-223)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Die erneute Vorlage einer Bindung verlangt unveränderte Klassen, für andere Ziele oder Bereiche eine neue Bindung
(`SPEC-675` Nr. 5 a)). Die neue Bindung wird gegen alle Bindungen der Installation geprüft (`SPEC-675` Nr. 3 a)), also
auch gegen die alte. Einen Weg, eine Bindung zu beenden, gibt es nicht. Verlangt ein neuer Connector andere Klassen,
Felder oder Abgleichsmerkmale, scheitert die neue Bindung mit `BINDING_OVERLAP` an der alten, und Ressourcen, Eigentum
und Schreibsperren hängen an der alten fest.

Dieselbe Lücke trifft die Fachdomäne `iam`: Eine vom Betreiber entfernte Bindung wird `BLOCKED` (`SPEC-674` Nr. 4 b))
und zählt nach dem Wortlaut weiter bei der Überschneidung. Der Ersatz der Bindung eines Ziels unter neuer `bindingId`
(`SPEC-357` Nr. 4) bliebe so `BLOCKED` mit `BINDING_OVERLAP` gegen seine eigene Vorgängerin.

**Technik oder Zusage:** Technik. Das Lastenheft nennt keinen Weg, setzt aber die Grenzen für jeden: „Nicht sicher
abgrenzbare oder koordinierbare Bereiche werden nicht zum Schreiben freigegeben“ (c)); „bei unbekanntem Ausgang bleibt
die betroffene Ressource für weitere Schreibzugriffe gesperrt, bis eine sichere Fortsetzung nachgewiesen ist“ (e));
manuelle Entscheidungen „umgehen keine Schutzgrenzen“ (f)); „Eigentum an einer Ressource berechtigt nicht automatisch
zur Änderung aller Attribute“ (i)). Die Entscheidung bleibt darin. Sie nimmt keinen Entzug still zurück; das wäre eine
neue Zusage, wie sie [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) m) allein für den Betreiber und
`iam` trifft.

## Entscheidung

Wir wählen **die Ablösung mit engem Übergang: Eine neue Bindung nennt ihre Vorgängerin, und ihre Freigabe legt diese in
derselben Transaktion still und übernimmt Ressourcen, Bedarfe, Eigentum, Aufträge und Sperren unverändert. Ist an einer
Ressource etwas offen, darf sich ihre Klasse nicht ändern; sonst wird die Freigabe im Ganzen abgewiesen. Ohne
Nachfolgerin lässt sich eine Bindung nur stilllegen, wenn an ihr nichts mehr offen ist**.

1. **Vorlage.** Die neue Bindung nennt Vorgängerin, deren erwartete Revision und je alter Klasse die neue, dazu, wo
   nötig, umbenannte Felder und einen deklarativen Ausdruck für den neuen Schlüssel. Mandant, Fachdomäne, Ziel
   (`endpoint`), `container` und `coordinationRef` bleiben gleich. Zielart, Connector und Klassen dürfen wechseln.
2. **Freigabe.** Sie folgt dem Vier-Augen-Weg der Bindungen. Vorgängerin und vorgelegte Nachfolgerin prüfen einander
   nicht auf Überschneidung, alle anderen Bindungen schon. Bis zur Freigabe ändert sich an der Vorgängerin nichts.
3. **Übernahme in einer Transaktion.** `resourceId`, Bedarfe, Eigentum, Vollständigkeitsbeleg, Löschfreigabe und Sperren
   bleiben und hängen danach an der neuen Bindung. Eine Schreibsperre endet weiter nur mit dem Nachweis für den früheren
   und den neuen Aufrufweg; die Freigabe hebt keine auf.
4. **Offenes bleibt, wie es ist.** Ein offener Auftrag zieht mit Kennung, Zustand, Ursache, Versuchen und Aufrufkontext
   um und läuft nach dem Vorab-Abgleich unter der neuen Bindung weiter. Er wird weder verworfen noch neu abgeleitet.
   Das geht nur, wenn die Klasse seiner Ressource gleich bleibt: Name, Schlüssel, Felder, Kennzeichen, Verhalten beim
   letzten Bedarf und freigegebene Operationen.
5. **Quarantäne bleibt Quarantäne.** Die Freigabe der Ablösung ist keine Entscheidung über einen einzelnen Auftrag. Auch
   ein quarantänisierter Entzug läuft erst nach der eigenen Entscheidung wieder an und bleibt bis dahin gemeldet.
   [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) unterscheidet hier nicht
   nach Entzug und Erweiterung: „kein weiterer automatischer Schreibversuch erfolgt ohne zulässige Wiederaufnahme“, und
   die Wiederaufnahme beantragt eine berechtigte Person.
6. **Eigentum wächst nicht.** Bei einer übernommenen fremden Ressource (`ADOPTED`) bleibt der Umfang auf das
   Freigegebene begrenzt; neue Felder brauchen eine neue Übernahme.
7. **Im Zweifel nichts.** Bei einer geänderten Klasse mit offener Ressource, fehlender Nachfolgeklasse, nicht
   eindeutigem Schlüssel, wegfallendem berechtigendem Wert, laufendem Auftrag oder offener Übernahme wird die Freigabe
   im Ganzen mit `BINDING_IN_USE` abgewiesen.
8. **Abwesenheit zählt erst nach dem Wiederfinden.** Bis die Nachfolgerin ein verwaltetes Objekt unter seiner belegten
   Zielkennung gelesen hat, erfüllt „nicht gefunden“ keinen Entzug und erlaubt keine Anlage. Außerdem belegt ein
   Vertragsfall für das Paar der beiden Umsetzungen, dass die neue dieselben Objekte, Schlüssel, Werte und Mitglieder
   gleich liest; ohne ihn gibt es keine Freigabe.
9. **Stilllegung ohne Nachfolgerin.** Eine eigene Operation, allein ohne lebenden Bedarf und ohne Offenes. Sie schreibt
   nie ins Ziel. So geht kein Entzug still verloren: Die Fachdomäne lässt zuerst die Bedarfe entfallen, und deren
   Entzüge laufen aus.
10. **Neuer Zustand `RETIRED`.** Eine solche Bindung schreibt nicht, zählt nicht bei der Überschneidung und bleibt
    lesbar. Einen Bedarf, der sie noch nennt, übersetzt die Bibliothek auf die Nachfolgerin.
11. **`iam`.** Eine vom Betreiber entfernte Bindung wird `RETIRED` statt `BLOCKED`; übergibt er dieselbe `bindingId`
    erneut, wird sie neu geprüft und wieder wirksam. Beim Ersatz gehen offene Aufträge und Schreibsperren auf die neue
    Bindung über. Vorlegen, ablösen und stilllegen kann ein Principal dort weiterhin nicht.

**Warum der enge Übergang:** Dürfte eine Klasse mit offenen Aufträgen wechseln, müsste für jeden Zustand und jedes
Kennzeichen geregelt werden, ob ein Auftrag überholt ist, seine Art wechselt oder neu anläuft. Jede vergessene
Kombination verlöre einen Entzug oder ließe einen Zugriff ohne Freigabe zu. Der Preis ist eine Reihenfolge: Offenes
läuft unter dem bisherigen Connector aus, oder die Klasse bleibt zunächst gleich und wechselt in einer zweiten Ablösung.

### Zustand mal Änderung der Klasse

„Unverändert“ heißt wie in Nr. 4; Zielart und Connector dürfen auch dann wechseln.

| Zustand der Ressource bzw. ihres Auftrags | Klasse unverändert | Klasse umbenannt, Schlüssel, Feld oder Kennzeichen geändert | keine Nachfolgeklasse | Fall |
|---|---|---|---|---|
| Nichts offen, lebender Bedarf | übernommen, kein neuer Auftrag | übernommen mit neuen Namen; abgewiesen bei wegfallendem berechtigendem Wert oder nicht eindeutigem Schlüssel | abgewiesen | `PRV-CT-74`, `-76` |
| Nichts offen, kein Bedarf, Eigentum | übernommen | übernommen | bleibt als Aufzeichnung bei der Vorgängerin | `PRV-CT-74` |
| `PENDING`, `RETRYABLE` | zieht um, läuft nach Vorab-Abgleich | abgewiesen | abgewiesen | `PRV-CT-74`, `-76` |
| `IN_PROGRESS` | abgewiesen | abgewiesen | abgewiesen | `PRV-CT-76` |
| `RECONCILING`, Schreibsperre | zieht um, Kontext bleibt, kein Schreibaufruf ohne gemeinsamen Nachweis | abgewiesen | abgewiesen | `PRV-CT-75`, `-76` |
| `QUARANTINED`, auch Entzug | zieht um, bleibt `QUARANTINED` bis zur Entscheidung | abgewiesen | abgewiesen | `PRV-CT-75`, `-76` |
| `HELD` | zieht um, bleibt bis zur Freigabe der Restore-Sperre | abgewiesen | abgewiesen | `PRV-CT-80`, `-76` |
| Zurückgehaltener Entzug, Konflikt- oder Erweiterungssperre | besteht fort | abgewiesen | abgewiesen | `PRV-CT-75`, `-76` |
| Verwaist, Behandlung `DISABLE` oder `REMOVE` offen | besteht fort, samt Löschfreigabe | abgewiesen | abgewiesen | `PRV-CT-75`, `-76` |
| Offene Übernahmeabsicht | abgewiesen, erst beenden | abgewiesen | abgewiesen | `PRV-CT-76` |

**Weitere geprüfte Abläufe:**

| Ablauf | Ergebnis | Fall |
|---|---|---|
| Die neue Umsetzung findet das alte Objekt nicht, ein Entzug ist oder wird offen | mehrdeutig, gesperrt und gemeldet; kein erfüllter Entzug, keine zweite Anlage | `PRV-CT-81` |
| Eine Anlage wirkte, der Auftrag blieb unvollständig, ein Eigentumsnachweis fehlt noch | wie eine Ressource mit Eigentumsnachweis behandelt | `PRV-CT-81` |
| Die neue Umsetzung bezeichnet Mitglieder oder Werte anders, sodass ein Entzug als erfüllt gälte | Freigabe `CAPABILITY_MISSING` ohne Nachweis `PTC-CT-08` | `PRV-CT-81` |
| Der neuen Umsetzung fehlt eine Operation, die ein offener Entzug braucht | nicht verloren: `CAPABILITY_MISSING`, `QUARANTINED`, gemeldet | `PRV-CT-22` |
| Restore-Sperre aktiv, die neue Klasse nimmt ein Kennzeichen zurück; ein erweiternder Auftrag wäre danach neutral und liefe | abgewiesen bis zur Freigabe der Restore-Sperre | `PRV-CT-80` |
| Fachliche Änderung während der Freigabe | beide warten an der Zeile der Bindung; die spätere sieht den neuen Stand und wird übersetzt | `PRV-CT-82` |
| Fachliche Änderung, auch eine Schutzmaßnahme, nennt nach der Freigabe noch die Vorgängerin | übersetzt, auch über mehrere Ablösungen | `PRV-CT-82` |
| Schreibaufruf mit abgelaufener Lease wirkt nach der Freigabe | er hinterließ `RECONCILING` oder Schreibsperre; beide ziehen um | `PRV-CT-75` |
| Verwaiste Ressource mit `RETAIN`, neue Klasse mit `REMOVE` | Löschen verlangt weiter die Löschfreigabe | `PRV-CT-74` |
| `iam`: Ersatz mit offenem Entzug | Auftrag geht auf die neue Bindung über | `PRV-CT-79` |
| `iam`: entferntes Ziel mit unbekanntem Ausgang, ein anderes Ziel beansprucht den Bereich | Bereich bleibt belegt, bis der Betreiber das Ziel wieder bindet und der Ausgang geklärt ist | `PRV-CT-79` |
| Vor der Ablösung verifiziert gelöschte Ressource; danach neuer Bedarf oder neue Schutzmaßnahme | die Abwesenheit gilt weiter: Anlage bzw. erfüllt | `PRV-CT-81` |
| Auftrag aus einer Abweichung oder Löschfreigabe entsteht während der Freigabe | wartet auf sie und nennt danach die Nachfolgerin | `PRV-CT-82` |
| Ein Worker liest während der Freigabe einen Auftrag in `RECONCILING` | seine Lease endet; er schreibt nichts mehr | `PRV-CT-82` |

**Durchdacht:**

- **Wechsel der Zielart am selben Ziel:** Das ist der Weg nach Nr. 1. Beide Zielarten nennen denselben `endpoint`;
  `targetKind` begründet keine Abgrenzung (`SPEC-675` Nr. 3 a)). Beide Umsetzungen können zugleich eingebunden sein,
  sodass Offenes unter der alten ausläuft. Fällt die alte schon vorher weg, setzt der Weg
  [ADR-0168](0168-fehlender-connector-einer-nicht-iam-bindung.md) voraus: Ohne sie muss sie bis zur Freigabe und nach
  einem Restore auf den Stand davor gebunden sein, sonst scheitert die Initialisierung.
- **Wechsel bei gleicher Zielart:** Je Zielart ist nur eine Umsetzung eingebunden. Mit der neuen sperrt der Start die
  Vorgängerin; versuchte Aufträge sind dann `QUARANTINED`. Ändern sich Klassen, arbeitet die Fachdomäne Offenes vor dem
  Austausch ab; `bindingResources` mit `openOnly` zeigt es. Ist es zu spät, bindet der Betreiber die alte Umsetzung
  wieder ein und gibt sie frei, oder die Klassen bleiben in der ersten Ablösung gleich.
- **Rückweg:** Eine Bindung in `RETIRED` kehrt nicht zurück. Der Rückweg ist eine weitere Ablösung unter neuer
  `bindingId`. Unter Dauerlast sperrt die Fachdomäne die Vorgängerin mit `blockBinding`; die Freigabe braucht dann
  `BINDING_REOPEN`.
- **Restore:** Zeigt die Sicherung die Vorgängerin wieder als `ACTIVE`, hält die Restore-Sperre erweiternde Aufträge.
  Ist ihr Connector nicht mehr oder in anderer Version eingebunden, schreibt sie nicht, und nicht ausführbare Entzüge
  werden gemeldet. Die Ablösung wird wiederholt; hatte der Stand der Sicherung Offenes in einer geänderten Klasse, läuft
  es zuerst unter der alten Umsetzung aus. Die Betreiberanleitung nennt das und die Aufbewahrung der alten Umsetzung.
- **Gleichzeitige Instanzen:** Die Freigabe sperrt beide Bindungen. Von zwei Freigaben gelingt eine, die andere ist
  `OBJECT_VERSION_CONFLICT`. Die Prüfung der Bindungsrevision je Schreibaufruf verhindert danach jeden Versand unter der
  Vorgängerin.
- **Audit:** Je Bindung ein Ereignis, ohne Feldwerte und Schlüssel.

## Fragen an den Operator

Keine. Die Wiederaufnahme quarantänisierter Entzüge beantwortet
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) (Nr. 5), das Verwerfen offener
Entzüge ebenso (e)); [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) m) erlaubt es allein dem
Betreiber für `iam`. Zur Kenntnis: Fällt ein Ziel dauerhaft weg und bleibt eine Schreibsperre unklärbar, bleibt seine
Bindung bestehen; das verlangt e). Ein Ausweg wäre eine neue Zusage.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts regeln; Wechsel mit geänderten Klassen ausschließen | Kein Aufwand | Kein Weg von einem Connector zu einem mit anderem Schnitt; Eigentum und Sperren hängen dauerhaft fest |
| B — Erneute Vorlage derselben Bindung mit geänderten Klassen | Keine zweite Bindung, kein neuer Zustand | Die Vorlage überschreibt den freigegebenen Stand, bevor jemand freigibt: Bis dahin schreibt die Bindung auch keine Entzüge, und ein Verwerfen stellt nichts wieder her; dieselbe Übernahme der Ressourcen ist trotzdem nötig; Audit und Auftrag nennen unter einer Kennung zwei Klassenstände |
| C — Stilllegen oder beide Bindungen mit derselben nachgewiesenen `coordinationRef` führen, dann jede Ressource einzeln mit `adopt` übernehmen | Der zweite Weg ist heute schon möglich | Verliert Schreibsperren und Eigentum; jede Übernahme braucht eine eigene Freigabe; Lücke ohne Verwaltung |
| D — Stilllegen jederzeit erlauben, offene Entzüge verwerfen | Einfach, auch bei weggefallenem Ziel | Ein Entzug ginge verloren; das bräuchte eine Zusage im Lastenheft |
| E — Ablösung, die auch offene Aufträge auf geänderte Klassen umrechnet | Kein Auslaufen vor dem Wechsel | Neue Übergänge für jeden Auftragszustand; ein geändertes Kennzeichen macht aus einem gehaltenen Auftrag einen laufenden, eine neue Klasse aus einem offenen Entzug einen scheinbar erfüllten |
| **F — Ablösung, die Offenes nur bei unveränderter Klasse übernimmt, und Stilllegung ohne Offenes (gewählt)** | Bestand und Sperren bleiben; kein neuer Übergang eines Auftrags; die Vorgängerin bleibt bis zur Freigabe unberührt; ein Weg für Klassen, Zielart und Connector | Ein Zustand, eine Operation, ein Code; Offenes muss vor einer Klassenänderung auslaufen; eine Transaktion über alle Ressourcen der Bindung |

## Konsequenzen

- Positiv: Ein Connector mit anderem Schnitt ist ohne Verlust von Eigentum, Sperren und Entzügen einführbar.
- Negativ: Die Übernahme schreibt alle Ressourcen der Bindung in einer Transaktion. Wie lange sie bei großen Beständen
  dauert, ist nicht gemessen.
- Negativ, akzeptiert: Eine Schreibsperre ohne Nachweis hält eine Änderung ihrer Klasse auf; die übrigen Klassen
  derselben Bindung wechseln dann auch nicht. Mit gleichen Klassen geht die Ablösung.
- Negativ, akzeptiert: Fällt ein Ziel dauerhaft weg und bleibt eine Schreibsperre unklärbar, lässt sich die Bindung
  nicht stilllegen. Sie bleibt gesperrt sichtbar und schreibt nicht; ihr Bereich bleibt belegt.
- Negativ, akzeptiert: Verschwindet ein verwaltetes Objekt im Ziel zwischen der letzten Bestätigung und dem ersten Lesen
  der Nachfolgerin, bleibt seine Ressource mehrdeutig; ihr Auftrag endet durch eine autorisierte Entscheidung, und unter
  diesem Schlüssel entsteht sie danach nicht neu. Ein Bestandslauf gleich nach der Freigabe verkleinert das Fenster.
  Eine Bestätigung durch eine Person ist nicht vorgesehen; die Ressource bleibt gesperrt und gemeldet.
- Negativ, akzeptiert: Ein Feld mit berechtigendem Wert, das die neue Klasse nicht führt, muss vor der Ablösung unter
  der Vorgängerin geleert werden.
- Folgepflicht: neue Typen im ersten Signaturstand von `blf-provisioning-api`, Fälle `PRV-CT-74` bis `PRV-CT-82` und
  `PTC-CT-08`, Betreiberanleitung (Auslaufen vor dem Wechsel, Rückweg, Restore, Bestandslauf nach der Freigabe).

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-74` bis `PRV-CT-82`, `PTC-CT-08`; `PRV-CT-20`, `PRV-CT-23`, `PRV-CT-27` und `PRV-CT-36` bleiben | `make test` |
| Signaturstand | `BindingSuccession`, `RETIRED`, `retireBinding`, `BINDING_RETIRE` | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text. Abschließende Listen, die der Entwurf
nicht nennt, sind dabei nachgezogen: `SPEC-676` Nr. 1 d) und g) (die Ablösung behält den Vollständigkeitsbeleg),
`SPEC-675` Nr. 5 f) (keine Befunde in `RETIRED`), `SPEC-679` Nr. 3 (aufgezeichneter früherer Bezug), die Zeilen
`BINDING_NOT_ACTIVE` und `CAPABILITY_MISSING` in `SPEC-681`; `PTC-CT-08` gilt allein für die Umsetzung einer
Nachfolgerin. Vorlage, Freigabe, Sperre und erneute Stilllegung einer Bindung in `RETIRED` sind `BINDING_NOT_ACTIVE`
(`SPEC-675` Nr. 7, `PRV-CT-78`); der Entwurf nannte dafür keinen Code.

**SPEC-674 Nr. 3,** `AuthorityOperation` zusätzlich `BINDING_RETIRE`. **Nr. 4 b),** statt „Eine entfernte Bindung wird
`BLOCKED`.“:

> Eine entfernte Bindung wird `RETIRED`, vor der Prüfung der hinzugekommenen in derselben Transaktion. Gegen eine
> Bindung mit anderer `targetId`, anderem Mandanten oder anderer Fachdomäne zählt sie bei der Überschneidung weiter,
> solange ein Auftrag ihres Ziels in `IN_PROGRESS` steht oder `outcomeUnknown` trägt. Übergibt der Betreiber ihre
> `bindingId` erneut, wird sie wie eine neue geprüft und `ACTIVE` oder `BLOCKED`. Bei einem Ersatz (SPEC-357 Nr. 4)
> gehen Ressourcen, nicht abgeschlossene Aufträge und Schreibsperren des Ziels in derselben Transaktion auf die neue
> Bindung über. `resourceId`, `orderId`, Zustand, Lease, `outcomeUnknown` und Aufrufkontext bleiben, und SPEC-677 Nr. 2
> a) prüft vor dem nächsten Schreibaufruf die neue Bindung. SPEC-675 Nr. 7 gilt für `iam` nur in seinem ersten Absatz.

**Nr. 4 c),** `BINDING_RETIRE` tritt zu den für jeden Principal abgewiesenen Operationen. **Nr. 4 e),** statt „Eine
anderweitig gesperrte oder entfernte Bindung bleibt gesperrt.“:

> Eine anderweitig gesperrte Bindung bleibt gesperrt, eine entfernte `RETIRED`.

**SPEC-451 Nr. 4,** „`bindingId` eines Auftrags ist die der Zielkonfiguration (SPEC-453) bei seinem Entstehen“, Zusatz:

> ; ein Ersatz der Bindung führt sie nach (SPEC-674 Nr. 4 b))

**SPEC-675 Nr. 3,** `TargetBinding` zusätzlich `replaces: BindingSuccession?`, `state` zusätzlich `RETIRED`:

```text
BindingSuccession { bindingId: Text, version: Long, classes: List<ClassSuccession> }
ClassSuccession { from: Text, to: Text, fields: Map<Text, Text>, key: Text? }
```

**SPEC-675 Nr. 3 a),** nach „gleich welcher Mandant und welche Fachdomäne.“:

> Ausgenommen sind Bindungen in `RETIRED`, für `iam` nach SPEC-674 Nr. 4 b), und das Paar aus einer Bindung und ihrer
> vorgelegten Nachfolgerin (Nr. 7).

**SPEC-675 Nr. 5,** `DomainProvisioningPort` zusätzlich `retireBinding(context, commandId, bindingId: Text,
expectedVersion: Long): TargetBinding`. In a) nach „andere Ziele oder Bereiche bedürfen einer eigenen neuen
Bindungsvorlage und Freigabe“:

> , geänderte Klassen am selben Ziel und Container einer Ablösung (Nr. 7)

**SPEC-675 Nr. 7,** neu:

> 7. **Ablösung und Stilllegung:** Eine Bindung in `RETIRED` schreibt nicht und bleibt lesbar; bei der Überschneidung
>    zählt sie nach Nr. 3 a). Sie trägt keinen Sperrgrund, und der Bericht der Initialisierung nennt sie nicht. Außer
>    für `iam` (SPEC-674 Nr. 4 b)) verlässt sie den Zustand nicht. **Offen** ist eine Ressource mit nicht
>    abgeschlossenem Auftrag, Schreib-, Konflikt- oder Erweiterungssperre, zurückgehaltener Entfernung oder
>    Schutzmaßnahme (SPEC-676 Nr. 1 e)) oder, wenn sie verwaist ist, ausstehender Behandlung nach `DISABLE` oder
>    `REMOVE` (Nr. 2 b)).
>    - a) **Vorlage der Ablösung:** `replaces` nennt eine Bindung derselben Fachdomäne und desselben Mandanten, die
>      nicht `RETIRED` ist, und deren aktuelle `version`. `endpoint`, auch als bekannter Alias, `container` und
>      `coordinationRef` stimmen überein; `targetKind`, Umsetzung und Klassen dürfen abweichen. Je Vorgängerin gibt es
>      höchstens eine vorgelegte Nachfolgerin. `ClassSuccession` ordnet jeder Klasse der Vorgängerin höchstens eine der
>      neuen zu, und zwei Klassen nie dieselbe. `fields` nennt umbenannte Felder; jedes übernommene Feld behält seinen
>      Typ, ein nicht genanntes auch seinen Namen. `key` ist ein deklarativer Ausdruck (SPEC-043) über bisherigen
>      Schlüssel und Felder des Sollzustands; ohne ihn bleibt der Schlüssel. Eine unzulässige Vorlage ist
>      `SCHEMA_VALIDATION_FAILED`, ausführbarer Code `PROVISIONING_MAPPING_REJECTED`, eine abweichende Revision
>      `OBJECT_VERSION_CONFLICT`. Die Vorgängerin ändert sich nicht.
>    - b) **Freigabe:** `approveBinding` prüft nach Nr. 5 b) und sperrt beide Bindungen. Weicht die Revision der
>      Vorgängerin von `replaces.version` ab, ist das `OBJECT_VERSION_CONFLICT`. Ist sie manuell gesperrt, verlangt die
>      Freigabe zusätzlich `BINDING_REOPEN` für sie. `BINDING_OVERLAP` der Vorgängerin entscheidet die Prüfung nach
>      Nr. 3 a) für die Nachfolgerin; ihre Versionssperre entfällt mit der Ablösung. Zur technischen Grundlage gehört
>      der bestandene Fall `PTC-CT-08` für die freigegebene Umsetzung der Vorgängerin und die der Nachfolgerin, sonst
>      `CAPABILITY_MISSING`. Die Freigabe ist `BINDING_IN_USE`, auditiert und ohne Wirkung, wenn
>      - (1) eine Klasse, die nicht **unverändert** bleibt, eine offene Ressource hat. Unverändert ist sie mit gleichem
>        Namen, gleichen `keyFields`, ohne `key`, mit jedem bisherigen Feld samt Namen und Angaben, mit gleichem
>        `presenceGrants`, `membersGrant` und `onLastDemand` und mit jeder bisher freigegebenen Operation;
>        hinzukommende Felder und Operationen ändern sie nicht,
>      - (2) eine Klasse mit einer offenen Ressource oder einem lebenden Bedarf keine Nachfolgeklasse hat,
>      - (3) ein neuer Schlüssel nicht bestimmbar ist oder zwei Ressourcen denselben erhielten,
>      - (4) ein Feld mit `grants` oder die Mitglieder mit `membersGrant` entfielen, für die der Sollzustand einen Wert
>        führt,
>      - (5) ein Auftrag der Vorgängerin in `IN_PROGRESS` steht oder eine Übernahmeabsicht nach Nr. 5 d) offen ist,
>      - (6) die Restore-Sperre der Fachdomäne im Mandanten besteht (SPEC-680) und `presenceGrants`, `membersGrant` oder
>        `grants` einer übernommenen Klasse von `true` auf `false` wechselt.
>    - c) **Wirkung,** in der Transaktion der Freigabe: Die Vorgängerin wird `RETIRED`, die Nachfolgerin `ACTIVE`. Jede
>      Ressource mit Nachfolgeklasse gehört danach zur Nachfolgerin, mit neuer Klasse, neuen Feldnamen und neuem
>      Schlüssel und mit unveränderter `resourceId`; ihr bisheriger Bezug bleibt für d) aufgezeichnet. Bedarfe,
>      `desiredVersion`, Vollständigkeitsbeleg, `RemovalRelease` und alle Sperren bleiben. Jeder nicht abgeschlossene
>      Auftrag nennt die Nachfolgerin; `orderId`, Zustand, Code, Versuche, Schlüssel der Operationen und Aufrufkontext
>      bleiben. Eine laufende Lease endet; `leaseVersion` steigt. Einer in `QUARANTINED` läuft erst nach der
>      Entscheidung nach SPEC-677 Nr. 5, auch ein einschränkender. Vor dem nächsten Schreibaufruf jeder Ressource steht
>      der reguläre Vorab-Abgleich. `managedFields` folgt den Umbenennungen. Bei `CREATED` umfasst er die Felder der
>      neuen Klasse; bei `ADOPTED` kommen Felder und Mitgliederverwaltung allein mit einer neuen Übernahme nach Nr. 5 c)
>      hinzu. Ein laufender Bestandslauf der Vorgängerin endet `INCOMPLETE`. Eine übernommene Ressource mit
>      Eigentumsnachweis oder einer Operation in `APPLIED` oder `UNKNOWN` gilt als mehrdeutig (Nr. 6, Rang 1), bis ein
>      Lesen oder ein Bestandslauf der Nachfolgerin das Objekt unter der belegten stabilen Zielkennung gezeigt hat:
>      `ABSENT` erfüllt bis dahin keinen Entzug und erlaubt keine Anlage, und ein fehlender Eintrag im Bestandslauf
>      belegt keine Abwesenheit. Ausgenommen ist eine Ressource, deren Abwesenheit zuletzt verifiziert wurde und für die
>      seither kein Schreibaufruf gesendet wurde, und eine Anlage, deren Ausgang nach SPEC-677 Nr. 3 als nicht gewirkt
>      geklärt ist. Ohne belegte Zielkennung endet die Mehrdeutigkeit mit dem ersten eindeutig eigenen Treffer (Nr. 4
>      a)).
>    - d) **Bedarf nach der Ablösung:** Jede Operation, die zu einer Bindung einen Bedarf, einen Auftrag, eine
>      Löschfreigabe oder eine Übernahmeabsicht anlegt oder einen Auftrag übernimmt, liest die Bindung mit `FOR SHARE`
>      und wartet so auf eine laufende Freigabe; danach gilt für sie die Nachfolgerin. Ein Bedarf, der eine abgelöste
>      Bindung nennt, wird nach dem aufgezeichneten Bezug, bei einer neuen Ressource nach `replaces`, auf die
>      Nachfolgerin übersetzt, auch über mehrere Ablösungen. Lässt er sich nicht übersetzen oder gibt es keine
>      Nachfolgerin, scheitert die Transaktion mit `BINDING_NOT_ACTIVE`.
>    - e) **Stilllegung:** `retireBinding` fragt `BINDING_RETIRE` und verlangt den erwarteten Revisionsstand. Hat keine
>      Ressource der Bindung einen lebenden Bedarf, ist keine offen und keine Nachfolgerin vorgelegt, setzt es
>      `RETIRED`, auch bei `PROPOSED` und `BLOCKED`; sonst ist es `BINDING_IN_USE` ohne Wirkung. Es greift nicht auf das
>      Ziel zu. Ressourcen mit `RETAIN` bleiben dort stehen; Aufzeichnungen und Eigentumsnachweise bleiben erhalten.

**SPEC-676 Nr. 1,** nach „`removed` nennt die entfallenen `demandId`.“:

> Ein Entfall wirkt auch nach einer Ablösung unter derselben `demandId`; einen Bedarf mit abgelöster Bindung übersetzt
> SPEC-675 Nr. 7 d).

**SPEC-677 Nr. 2 a) 2.,** Zusatz: „Dasselbe gilt für eine Bindung in `RETIRED`.“ **Nr. 3,** nach „Der Versionswechsel
löscht diesen Kontext nicht.“: „Die Ablösung (SPEC-675 Nr. 7) auch nicht; für die Nachfolgerin gilt dasselbe wie für
eine gewechselte Umsetzung.“

**SPEC-679 Nr. 1,** Zusatz: „Für eine Bindung in `RETIRED` beginnt kein Lauf (`BINDING_NOT_ACTIVE`).“ **Nr. 2,**
erfasst werden zusätzlich „Vorlage, Freigabe, Ablösung und Stilllegung einer Bindung, die Ablösung für beide
Bindungen“.

**SPEC-681,** neuer Code:

| Code | Bezug | Auslöser |
|---|---|---|
| `BINDING_IN_USE` | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i) | Ablösung oder Stilllegung bei offenem oder nicht übertragbarem Bestand (SPEC-675 Nr. 7 b) und e)) |

**SPEC-682,** neue Fälle:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-74` | c), i) | Nachfolgerin mit anderer `targetKind`; Klasse A unverändert mit wartendem Entzug, Klasse B ohne Offenes umbenannt, mit umbenanntem Feld mit `grants` und neuem Schlüssel: bis zur Freigabe schreibt die Vorgängerin; danach `RETIRED` und `ACTIVE`, gleiche `resourceId`, Bedarfe, `desiredVersion`, Eigentum, Beleg und `RemovalRelease`; der Entzug an A wird mit derselben `orderId` unter der Nachfolgerin nach dem Vorab-Abgleich `VERIFIED`; für B entsteht kein Auftrag; kein Aufruf über die Vorgängerin; je ein Audit-Ereignis für beide Bindungen. Eine `ADOPTED`-Ressource: neues Feld bleibt `FIELD_NOT_MANAGED`. Verwaist mit `RETAIN`, neue Klasse mit `REMOVE`: kein Löschauftrag ohne Löschfreigabe |
| `PRV-CT-75` | e), f) | Unveränderte Klasse, je eine Ressource mit Schreibsperre, mit `RECONCILING`, mit quarantänisiertem `REMOVE_MEMBER` und `ADD_MEMBER`, mit Konflikt- und Erweiterungssperre, mit zurückgehaltener Entfernung und verwaist mit `REMOVE` und Löschfreigabe: Sperren, `orderId`, Zustand, Code, Versuche und Aufrufkontext bleiben; ohne gemeinsamen Nachweis kein Schreibaufruf, bei einer Schutzmaßnahme `PROTECTIVE_MEASURE_BLOCKED`; beide quarantänisierten Aufträge schreiben erst nach `RESUME` |
| `PRV-CT-76` | e), i) | Je eigener Lauf für (1) bis (5) aus SPEC-675 Nr. 7 b), (1) für jede Art des Offenen und für jede Angabe der Klasse, darunter `onLastDemand`, `grants` und eine nicht mehr freigegebene Operation: `BINDING_IN_USE`, beide Bindungen, alle Ressourcen und Aufträge unverändert, auditiert. Gegenprobe: hinzugekommenes Feld bei offener Ressource gelingt |
| `PRV-CT-77` | c), i) | Gleiche Person `FOUR_EYES_VIOLATION`; dritte Bindung im selben Bereich `BINDING_OVERLAP`; anderer Container, andere Fachdomäne oder anderer Mandant, zweite vorgelegte Nachfolgerin und Vorgängerin in `RETIRED` abgewiesen; manuell gesperrte Vorgängerin ohne `BINDING_REOPEN` `BINDING_NOT_ACTIVE`; zwei gleichzeitige Freigaben: eine gelingt, die andere `OBJECT_VERSION_CONFLICT`; Abbruch vor dem Commit lässt alles unverändert |
| `PRV-CT-78` | c), e) | `retireBinding` mit je lebendem Bedarf, jeder Art des Offenen aus `PRV-CT-75` und vorgelegter Nachfolgerin: `BINDING_IN_USE`; ohne sie `RETIRED` ohne Zielzugriff, auditiert, danach eine neue Bindung im selben Bereich freigebbar; ein Bestandslauf für die stillgelegte und ein neuer Bedarf `BINDING_NOT_ACTIVE`, dieser mit Rollback der fachlichen Änderung; `findings` leer und kein Eintrag im Bericht der Initialisierung |
| `PRV-CT-79` | i), l) | `iam`: Ersatz unter neuer `bindingId` für dieselbe `targetId` und denselben `endpoint` wird `ACTIVE`; ein offener Entzug wird unter ihr `VERIFIED`, eine Schreibsperre besteht fort; danach Rückkehr zur alten `bindingId`: Sie wird `ACTIVE`, die andere `RETIRED`. Entferntes Ziel mit unbekanntem Ausgang: eine Bindung eines anderen Mandanten im selben Bereich `BINDING_OVERLAP`, ohne unbekannten Ausgang `ACTIVE`. `retireBinding` und eine Vorlage mit `replaces` sind `ACCESS_DENIED` |
| `PRV-CT-80` | j) | Restore mit Angabe auf den Stand vor der Ablösung, nur der neue Connector eingebunden: kein Schreibaufruf der Vorgängerin; Ablösung mit unveränderter Klasse wiederholt: ein Entzug in `PENDING` läuft sofort, der erweiternde Auftrag bleibt `HELD` bis zur Freigabe der Restore-Sperre. Nimmt eine Klasse ohne Offenes `membersGrant` zurück, ist die Freigabe davor `BINDING_IN_USE`, danach gelingt sie |
| `PRV-CT-81` | e), i) | Der Schlüssel der Nachfolgerin trifft ein nicht vorhandenes Objekt; nach der Freigabe entstehen ein `DELETE` und der Entzug eines Mitglieds: beide nicht `VERIFIED`, `WRITE_LOCKED`, gemeldet, keine Anlage, das alte Objekt unverändert, auch nach einem vollständigen Bestandslauf ohne die Kennung. Ein teilweise ausgeführter Auftrag mit `CREATE` in `APPLIED` ohne Eigentumsnachweis: nach `RESUME` keine zweite Anlage. Zeigt ein Lesen oder ein Bestandslauf das Objekt unter der belegten Kennung, laufen die Entzüge. Eine vor der Ablösung verifiziert gelöschte Ressource: Eine neue Schutzmaßnahme ist erfüllt, ein neuer Bedarf legt sie an; ebenso legt der Auftrag einer Anlage sie an, deren unbekannter Ausgang als nicht gewirkt geklärt ist. Ohne `PTC-CT-08` für das Paar ist die Freigabe `CAPABILITY_MISSING` |
| `PRV-CT-82` | d), e) | Nach einer und nach zwei Ablösungen nennt eine Schutzmaßnahme bzw. ein Bedarf mit weniger Mitgliedern noch die erste Bindung: übersetzt, der Entzug wird unter der letzten `VERIFIED`; ein Bedarf einer neuen Ressource erhält neue Klasse und neuen Schlüssel; einer ohne Nachfolgeklasse `BINDING_NOT_ACTIVE` mit Rollback. Erfassung während der Freigabe wartet und wird danach übersetzt; ebenso ein Auftrag aus `RESTORE` und `releaseRemoval` während der Freigabe; ein Worker, der dabei einen Auftrag in `RECONCILING` liest, schreibt nichts mehr |

**SPEC-682 Nr. 2,** neuer Fall:

| Kennung | Fall und Orakel |
|---|---|
| `PTC-CT-08` | Nachfolge einer Umsetzung: Objekte, die die frühere freigegebene Umsetzung angelegt und mit Feldern und Mitgliedern beschrieben hat, liest die neue unter den zugeordneten Klassen und Schlüsseln mit derselben stabilen Zielkennung, denselben Feldwerten und denselben Mitgliedern; eine Änderung der einen zeigt die andere |

**Sicht:** [ARC-222](../../../spec/architecture.md#arc-222), Ablauf, zwei Sätze: „Eine Zielbindung kann eine andere am
selben Ziel ablösen. Die Freigabe übernimmt Ressourcen, Bedarfe, Eigentum, Aufträge und Sperren in einer Transaktion und
legt die Vorgängerin still.“ [ARC-223](../../../spec/architecture.md#arc-223): „jede Zielbindung hält die freigegebene
Umsetzung“ wird ergänzt um „und nennt gegebenenfalls ihre Vorgängerin“. Die Invariante zur Schreibwirkung bleibt.

**Rote Mutationen für den Bau:**

| Zelle | Mutation | rot |
|---|---|---|
| Vorgängerin bis zur Freigabe wirksam | Vorlage setzt sie `BLOCKED` | `PRV-CT-74` |
| Übernahme samt Eigentum | neue `resourceId`; Umfang der neuen Klasse auch bei `ADOPTED`; `RemovalRelease` verworfen | `PRV-CT-74` |
| Auftrag zieht unverändert um | verworfen und neu abgeleitet, oder alte `bindingId` behalten | `PRV-CT-74` |
| Audit beider Bindungen | Ereignis der Vorgängerin fehlt | `PRV-CT-74` |
| Schreibsperre bleibt | Freigabe löscht sie oder den Aufrufkontext | `PRV-CT-75` |
| Quarantäne bleibt | Freigabe setzt `QUARANTINED` auf `PENDING`, auch nur für Entzüge | `PRV-CT-75` |
| Abweisungsgründe (1) bis (5) | je Grund und je Art des Offenen: Prüfung fehlt | `PRV-CT-76` |
| Geänderte Kennzeichen | je Angabe der Klasse: nicht verglichen | `PRV-CT-76` |
| Abgrenzung | Ausnahme gilt für jede Bindung der Fachdomäne | `PRV-CT-77` |
| Höchstens eine Nachfolgerin | Prüfung fehlt | `PRV-CT-77` |
| Stilllegung | je Bedingung: Prüfung fehlt; Audit fehlt; Bestandslauf beginnt | `PRV-CT-78` |
| `iam`, Ersatz | entfernte Bindung bleibt in der Überschneidungsprüfung; Aufträge behalten die alte `bindingId` | `PRV-CT-79` |
| `iam`, Bereich | Bereich trotz unbekanntem Ausgang frei | `PRV-CT-79` |
| Restore | Ablösung hebt die Restore-Sperre auf; Grund (6) fehlt | `PRV-CT-80` |
| Abwesenheit | `ABSENT` oder vollständiger Bestandslauf zählt als Zielabwesenheit; `APPLIED` ohne Eigentum ausgenommen | `PRV-CT-81` |
| Ausnahme von der Mehrdeutigkeit | Ausnahme fehlt, je für verifiziert gelöscht und für geklärte Anlage | `PRV-CT-81` |
| Laufende Freigabe | `FOR SHARE` je Weg weggelassen: Erfassung, `RESTORE`, `releaseRemoval`, Übernahme durch den Worker; `leaseVersion` unverändert | `PRV-CT-82` |
| Nachweis der Nachfolge | Freigabe ohne `PTC-CT-08` | `PRV-CT-81` |
| Übersetzung | Bedarf mit abgelöster Bindung abgewiesen; allein eine Ablösung verfolgt; ohne `FOR SHARE` | `PRV-CT-82` |

**Gesucht nach** `blf_prov_binding`, `BINDING_OVERLAP`, „alle Bindungen“, „entfernte Bindung“, „Ersatz“,
`PROPOSED | ACTIVE`, `AuthorityOperation`, `outcomeUnknown`, `onLastDemand`, `presenceGrants`, `membersGrant`,
„Zielabwesenheit“, `ABSENT`. Gelesen und mit ihrem Ausgang: `SPEC-674` Nr. 3, Nr. 4 b), c), e), `SPEC-451` Nr. 4,
`SPEC-675` Nr. 3 a) und Nr. 5, `SPEC-676` Nr. 1, `SPEC-677` Nr. 2 a) und Nr. 3, `SPEC-679`, `SPEC-681`, `SPEC-682` —
geändert; `SPEC-119` Nr. 3 — bleibt, kein neuer Übergang; `SPEC-674` Nr. 4 a) und d), `SPEC-675` Nr. 3 b) und c), Nr. 4
und Nr. 6, `SPEC-677` Nr. 1 e) und Nr. 5, `SPEC-678` (`ABSENT` „im konkret gebundenen Lesekontext“), `SPEC-680`,
`SPEC-357` Nr. 4 — bleiben, der Entwurf folgt ihnen. `PROPOSED | ACTIVE | BLOCKED` in den Bindungen der externen
Zugriffsentscheidung ist ein anderer Gegenstand und bleibt.

## Re-Evaluierungs-Trigger

Eine nutzende Fachdomäne meldet, dass die Freigabe einer Ablösung an der Dauer der Transaktion scheitert, festgehalten
mit Zahl der Ressourcen und Dauer als Beobachtung im Beobachtungs-Register; oder eine Fachdomäne kann eine Bindung nach
dem dauerhaften Wegfall ihres Ziels nicht stilllegen und braucht deren Bereich; oder das Lastenheft regelt das Entfernen
eines Ziels für Fachdomänen außer `iam`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed; Anlass ist ein Anliegen der externen Fachdomäne Open NET | setzt bei einem Wechsel der Zielart [ADR-0168](0168-fehlender-connector-einer-nicht-iam-bindung.md) voraus, wenn die frühere Umsetzung vor der Freigabe entfällt |
| 2026-12-23 | Accepted durch den Operator | „Entscheidung“ |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
