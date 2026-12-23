# ADR-0169: Ablösung und Stilllegung einer Zielbindung

**Status:** Proposed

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
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3 a) und Nr. 5,
[SPEC-676](../../../spec/specification.md#spec-676--sollzustand-konflikte-und-schutzmaßnahmen) Nr. 1,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 a),
Nr. 3,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 1, 2,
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

Wir wählen **die Ablösung: Eine neue Bindung nennt ihre Vorgängerin, und ihre Freigabe legt diese in derselben
Transaktion still und übernimmt Ressourcen, Bedarfe, Eigentum und Sperren. Ohne Nachfolgerin lässt sich eine Bindung
nur stilllegen, wenn an ihr nichts mehr offen ist**.

1. **Vorlage.** Die neue Bindung nennt Vorgängerin, deren erwartete Revision und je alter Klasse die neue, dazu, wo
   nötig, umbenannte Felder und einen deklarativen Ausdruck für den neuen Schlüssel. Mandant, Fachdomäne, Ziel
   (`endpoint`), `container` und `coordinationRef` bleiben gleich. Zielart, Connector und Klassen dürfen wechseln.
2. **Freigabe.** Sie folgt dem Vier-Augen-Weg der Bindungen. Vorgängerin und vorgelegte Nachfolgerin prüfen einander
   nicht auf Überschneidung, alle anderen Bindungen schon. Bis zur Freigabe ändert sich an der Vorgängerin nichts.
3. **Übernahme in einer Transaktion.** `resourceId`, Bedarfe, Eigentum, Vollständigkeitsbeleg, Löschfreigabe und Sperren
   bleiben und hängen danach an der neuen Bindung. Eine Schreibsperre endet weiter nur mit dem Nachweis für den früheren
   und den neuen Aufrufweg; die Freigabe hebt keine auf.
4. **Aufträge.** Ein offener Auftrag ohne unbekannten Ausgang ist überholt und wird unter der neuen Bindung neu
   abgeleitet. Einer mit unbekanntem Ausgang schreibt nicht mehr, klärt aber seinen Ausgang unter der neuen Bindung.
5. **Eigentum wächst nicht.** Bei einer übernommenen fremden Ressource (`ADOPTED`) bleibt der Umfang auf das
   Freigegebene begrenzt; neue Felder brauchen eine neue Übernahme.
6. **Im Zweifel nichts.** Fehlt einer Klasse mit Bestand die Nachfolgeklasse, ist ein neuer Schlüssel nicht eindeutig,
   fiele ein Wert weg, der eine Berechtigung trägt, oder läuft gerade ein Auftrag, wird die Freigabe im Ganzen mit
   `BINDING_IN_USE` abgewiesen.
7. **Stilllegung ohne Nachfolgerin.** Eine eigene Operation, allein ohne lebenden Bedarf, offenen Auftrag, Sperre und
   zurückgehaltenen Entzug. Sie schreibt nie ins Ziel. So geht kein Entzug still verloren: Die Fachdomäne lässt zuerst
   die Bedarfe entfallen, und deren Entzüge laufen aus.
8. **Neuer Zustand `RETIRED`.** Eine solche Bindung schreibt nicht, zählt nicht bei der Überschneidung, nimmt keinen
   Bedarf an und bleibt lesbar.
9. **`iam`.** Eine vom Betreiber entfernte Bindung wird `RETIRED` statt `BLOCKED`; übergibt er dieselbe `bindingId`
   erneut, wird sie neu geprüft und wieder wirksam. Vorlegen, ablösen und stilllegen kann ein Principal dort weiterhin
   nicht.

**Durchdacht:**

- **Wechsel der Zielart am selben Ziel:** Das ist der Weg nach Nr. 1. Beide Zielarten nennen denselben `endpoint`;
  `targetKind` begründet keine Abgrenzung (`SPEC-675` Nr. 3 a)).
- **Restore:** Zeigt die Sicherung die Vorgängerin wieder als `ACTIVE`, hält die Restore-Sperre erweiternde Aufträge.
  Ist ihr Connector nicht mehr oder in anderer Version eingebunden, schreibt sie ohnehin nicht. Die Ablösung wird
  wiederholt, bevor die Restore-Sperre freigegeben wird; die Betreiberanleitung nennt das. Bis dahin nicht ausführbare
  Entzüge werden gemeldet.
- **Gleichzeitige Instanzen:** Die Freigabe sperrt beide Bindungen. Von zwei Freigaben gelingt eine, die andere ist
  `OBJECT_VERSION_CONFLICT`. Die Prüfung der Bindungsrevision je Schreibaufruf verhindert danach jeden Versand unter der
  Vorgängerin.
- **Audit:** Je Bindung und je beendetem Auftrag ein Ereignis, ohne Feldwerte und Schlüssel.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts regeln; Wechsel mit geänderten Klassen ausschließen | Kein Aufwand | Kein Weg von einem Connector zu einem mit anderem Schnitt; Eigentum und Sperren hängen dauerhaft fest |
| B — Erneute Vorlage derselben Bindung mit geänderten Klassen | Keine zweite Bindung, kein neuer Zustand | Die Vorlage überschreibt den freigegebenen Stand, bevor jemand freigibt: Bis dahin schreibt die Bindung auch keine Entzüge, und ein Verwerfen stellt nichts wieder her; dieselbe Übernahme der Ressourcen ist trotzdem nötig; Audit und Auftrag nennen unter einer Kennung zwei Klassenstände |
| C — Stilllegen und jede Ressource einzeln neu übernehmen | Nutzt `adopt` | Verliert Schreibsperren und Eigentum; jede Übernahme braucht eine eigene Freigabe; Lücke ohne Verwaltung |
| D — Stilllegen jederzeit erlauben, offene Entzüge verwerfen | Einfach, auch bei weggefallenem Ziel | Ein Entzug ginge verloren; das bräuchte eine Zusage im Lastenheft |
| **E — Ablösung und Stilllegung ohne offenen Bestand (gewählt)** | Bestand und Sperren bleiben; die Vorgängerin bleibt bis zur Freigabe unberührt; ein Weg für Klassen, Zielart und Connector | Ein Zustand, eine Operation, ein Code; eine Transaktion über alle Ressourcen der Bindung |

## Konsequenzen

- Positiv: Ein Connector mit anderem Schnitt ist ohne Verlust von Eigentum, Sperren und Entzügen einführbar.
- Negativ: Die Übernahme schreibt alle Ressourcen der Bindung in einer Transaktion. Wie lange sie bei großen Beständen
  dauert, ist nicht gemessen.
- Negativ: Zwischen der Freigabe und der Umstellung ihrer Ableitung scheitert eine fachliche Änderung, die einen Bedarf
  mit der alten `bindingId` erfasst, sichtbar mit Rollback. Ein Entfall über `removed` wirkt weiter.
- Negativ, akzeptiert: Fällt ein Ziel dauerhaft weg und bleibt eine Schreibsperre unklärbar, lässt sich die Bindung
  nicht stilllegen. Sie bleibt gesperrt sichtbar und schreibt nicht; ihr Bereich bleibt belegt.
- Negativ, akzeptiert: Ein Feld mit berechtigendem Wert, das die neue Klasse nicht führt, muss vor der Ablösung unter
  der Vorgängerin geleert werden.
- Folgepflicht: neue Typen im ersten Signaturstand von `blf-provisioning-api`, Fälle `PRV-CT-74` bis `PRV-CT-80`,
  Betreiberanleitung (Reihenfolge nach einem Restore).

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-74` bis `PRV-CT-80`; `PRV-CT-20`, `PRV-CT-27` und `PRV-CT-36` bleiben | `make test` |
| Signaturstand | `BindingSuccession`, `RETIRED`, `retireBinding`, `BINDING_RETIRE` | `make port-signaturen-check` |

## Entwurf der Spezifikation

Gilt erst mit der Annahme; bis dahin bleibt `spec/` unverändert.

**SPEC-674 Nr. 3,** `AuthorityOperation` zusätzlich `BINDING_RETIRE`. **Nr. 4 b),** statt „Eine entfernte Bindung wird
`BLOCKED`.“:

> Eine entfernte Bindung wird `RETIRED`, vor der Prüfung der hinzugekommenen in derselben Transaktion. Übergibt der
> Betreiber ihre `bindingId` erneut, wird sie wie eine neue geprüft und `ACTIVE` oder `BLOCKED`. SPEC-675 Nr. 7 a) bis
> e) gilt für `iam` nicht.

**Nr. 4 c),** `BINDING_RETIRE` tritt zu den für jeden Principal abgewiesenen Operationen. **Nr. 4 e),** statt „Eine
anderweitig gesperrte oder entfernte Bindung bleibt gesperrt.“:

> Eine anderweitig gesperrte Bindung bleibt gesperrt, eine entfernte `RETIRED`.

**SPEC-675 Nr. 3,** `TargetBinding` zusätzlich `replaces: BindingSuccession?`, `state` zusätzlich `RETIRED`:

```text
BindingSuccession { bindingId: Text, version: Long, classes: List<ClassSuccession> }
ClassSuccession { from: Text, to: Text, fields: Map<Text, Text>, key: Text? }
```

**SPEC-675 Nr. 3 a),** nach „gleich welcher Mandant und welche Fachdomäne.“:

> Ausgenommen sind Bindungen in `RETIRED` und das Paar aus einer Bindung und ihrer vorgelegten Nachfolgerin (Nr. 7).

**SPEC-675 Nr. 5,** `DomainProvisioningPort` zusätzlich `retireBinding(context, commandId, bindingId: Text,
expectedVersion: Long): TargetBinding`. In a) nach „andere Ziele oder Bereiche bedürfen einer eigenen neuen
Bindungsvorlage und Freigabe“:

> , geänderte Klassen am selben Ziel und Container einer Ablösung (Nr. 7)

**SPEC-675 Nr. 7,** neu:

> 7. **Ablösung und Stilllegung:** Eine Bindung in `RETIRED` schreibt nicht, zählt nicht bei der Überschneidung und
>    bleibt lesbar. Außer für `iam` (SPEC-674 Nr. 4 b)) verlässt sie den Zustand nicht. Erfasst die Fachdomäne für sie
>    einen Bedarf, scheitert die Transaktion mit `BINDING_NOT_ACTIVE`. **Abgeschlossen** ist eine Ressource ohne
>    lebenden Bedarf, nicht abgeschlossenen Auftrag, Sperre und zurückgehaltenen Entzug (SPEC-676 Nr. 1 e) (1)).
>    - a) **Vorlage der Ablösung:** `replaces` nennt eine Bindung derselben Fachdomäne und desselben Mandanten, die
>      nicht `RETIRED` ist, und deren aktuelle `version`. `endpoint`, auch als bekannter Alias, `container` und
>      `coordinationRef` stimmen überein; `targetKind`, Umsetzung und Klassen dürfen abweichen. Je Vorgängerin gibt es
>      höchstens eine vorgelegte Nachfolgerin. `ClassSuccession` ordnet jeder Klasse der Vorgängerin höchstens eine der
>      neuen zu. `fields` nennt umbenannte Felder gleichen Typs; nicht genannte behalten ihren Namen. `key` ist ein
>      deklarativer Ausdruck (SPEC-043) über bisherigen Schlüssel und Felder des Sollzustands; ohne ihn bleibt der
>      Schlüssel. Eine unzulässige Vorlage ist `SCHEMA_VALIDATION_FAILED`, ausführbarer Code
>      `PROVISIONING_MAPPING_REJECTED`, eine abweichende Revision `OBJECT_VERSION_CONFLICT`. Die Vorgängerin ändert sich
>      nicht.
>    - b) **Freigabe:** `approveBinding` prüft nach Nr. 5 b) und sperrt beide Bindungen. Weicht die Revision der
>      Vorgängerin von `replaces.version` ab, ist das `OBJECT_VERSION_CONFLICT`. Ist sie manuell gesperrt, verlangt die
>      Freigabe zusätzlich `BINDING_REOPEN` für sie. `BINDING_OVERLAP` der Vorgängerin entscheidet die Prüfung nach
>      Nr. 3 a) für die Nachfolgerin; ihre Versionssperre entfällt mit der Ablösung. Die Freigabe ist `BINDING_IN_USE`,
>      auditiert und ohne Wirkung, wenn
>      - (1) eine Klasse mit nicht abgeschlossener Ressource keine Nachfolgeklasse hat,
>      - (2) ein neuer Schlüssel nicht bestimmbar ist oder zwei Ressourcen denselben erhielten,
>      - (3) ein Feld mit `grants` oder die Mitglieder mit `membersGrant` entfielen, für die der Sollzustand oder ein
>        noch nicht verifizierter Entzug einen Wert führt,
>      - (4) ein Auftrag der Vorgängerin in `IN_PROGRESS` steht.
>    - c) **Wirkung,** in der Transaktion der Freigabe: Die Vorgängerin wird `RETIRED`, die Nachfolgerin `ACTIVE`. Jede
>      nicht abgeschlossene Ressource und jede mit Eigentumsnachweis und Nachfolgeklasse gehört danach zur
>      Nachfolgerin, mit neuer Klasse, neuen Feldnamen und neuem Schlüssel und mit unveränderter `resourceId`. Bedarfe,
>      Vollständigkeitsbeleg, `RemovalRelease` und alle Sperren bleiben. `managedFields` folgt den Umbenennungen. Bei
>      `CREATED` umfasst er die Felder der neuen Klasse; bei `ADOPTED` kommen Felder und Mitgliederverwaltung allein mit
>      einer neuen Übernahme nach Nr. 5 c) hinzu. Eine offene Übernahmeabsicht endet ohne Beleg; steht ihr Ausgang nicht
>      fest, mit dessen Klärung. Ein laufender Bestandslauf der Vorgängerin endet `INCOMPLETE`.
>    - d) **Aufträge:** Jede Ressource mit nicht abgeschlossenem Auftrag erhält eine neue `desiredVersion` und wird
>      unter der Nachfolgerin neu abgeleitet. Ein Auftrag ohne unbekannten Ausgang endet `DISCARDED` mit
>      `ORDER_SUPERSEDED`. Einer in `RECONCILING` oder mit Schreibsperre behält Zustand und Aufrufkontext, nennt die
>      Nachfolgerin und beginnt keinen Schreibaufruf mehr; seinen Ausgang klärt SPEC-677 Nr. 3 mit deren Umsetzung. Vor
>      dem ersten Schreibaufruf jeder Ressource steht der reguläre Vorab-Abgleich.
>    - e) **Stilllegung:** `retireBinding` fragt `BINDING_RETIRE` und verlangt den erwarteten Revisionsstand. Ist jede
>      Ressource der Bindung abgeschlossen und keine Nachfolgerin vorgelegt, setzt es `RETIRED`, auch bei `PROPOSED` und
>      `BLOCKED`; sonst ist es `BINDING_IN_USE` ohne Wirkung. Es greift nicht auf das Ziel zu. Ressourcen mit `RETAIN`
>      bleiben dort stehen; Aufzeichnungen und Eigentumsnachweise bleiben erhalten.

**SPEC-676 Nr. 1,** nach „`removed` nennt die entfallenen `demandId`.“:

> Ein Entfall wirkt auch nach einer Ablösung (SPEC-675 Nr. 7) unter derselben `demandId`; ein neuer oder geänderter
> Bedarf nennt die Nachfolgerin.

**SPEC-677 Nr. 2 a) 2.,** Zusatz: „Dasselbe gilt für eine Bindung in `RETIRED`.“ **Nr. 3,** nach „Der Versionswechsel
löscht diesen Kontext nicht.“: „Die Ablösung (SPEC-675 Nr. 7) auch nicht; für die Nachfolgerin gilt dasselbe wie für
eine gewechselte Umsetzung.“

**SPEC-679 Nr. 1,** Zusatz: „Für eine Bindung in `RETIRED` beginnt kein Lauf (`BINDING_NOT_ACTIVE`).“ **Nr. 2,**
erfasst werden zusätzlich „Vorlage, Freigabe, Ablösung und Stilllegung einer Bindung“.

**SPEC-681,** neuer Code:

| Code | Bezug | Auslöser |
|---|---|---|
| `BINDING_IN_USE` | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i) | Ablösung oder Stilllegung bei offenem oder nicht übertragbarem Bestand (SPEC-675 Nr. 7 b) und e)) |

**SPEC-682,** neue Fälle:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-74` | c), i) | Nachfolgerin mit anderer `targetKind`, umbenannter Klasse, umbenanntem Feld mit `grants` und neuem Schlüssel: bis zur Freigabe schreibt die Vorgängerin; danach `RETIRED` und `ACTIVE`, gleiche `resourceId`, Bedarfe, Eigentum und Beleg; ein wartender Entzug wird unter der Nachfolgerin nach dem Vorab-Abgleich `VERIFIED`; kein Aufruf über die Vorgängerin. Eine `ADOPTED`-Ressource: neues Feld bleibt `FIELD_NOT_MANAGED` |
| `PRV-CT-75` | e), f) | Ressource mit Schreibsperre und Entzug: Sperre, `orderId` und Aufrufkontext bleiben; ohne gemeinsamen Nachweis kein Schreibaufruf, bei einer Schutzmaßnahme `PROTECTIVE_MEASURE_BLOCKED`; mit Nachweis endet der frühere Auftrag ohne Schreibaufruf, danach läuft der Entzug. Konflikt-, Erweiterungs- und Restore-Sperre bestehen fort |
| `PRV-CT-76` | e), i) | Je eigener Lauf (1) bis (4) aus SPEC-675 Nr. 7 b): `BINDING_IN_USE`, beide Bindungen und alle Ressourcen unverändert, auditiert |
| `PRV-CT-77` | c), i) | Gleiche Person `FOUR_EYES_VIOLATION`; dritte Bindung im selben Bereich `BINDING_OVERLAP`; anderer Container, andere Fachdomäne oder anderer Mandant abgewiesen; manuell gesperrte Vorgängerin ohne `BINDING_REOPEN` `BINDING_NOT_ACTIVE`; zwei gleichzeitige Freigaben: eine gelingt, die andere `OBJECT_VERSION_CONFLICT`; Abbruch vor dem Commit lässt alles unverändert |
| `PRV-CT-78` | c), e) | `retireBinding` mit je lebendem Bedarf, offenem Auftrag, Schreibsperre, zurückgehaltenem Entzug, vorgelegter Nachfolgerin: `BINDING_IN_USE`; ohne sie `RETIRED` ohne Zielzugriff, danach eine neue Bindung im selben Bereich freigebbar; neuer Bedarf `BINDING_NOT_ACTIVE` mit Rollback der fachlichen Änderung |
| `PRV-CT-79` | i), l) | `iam`: Ersatz unter neuer `bindingId` für dieselbe `targetId` und denselben `endpoint` wird `ACTIVE`; danach Rückkehr zur alten `bindingId`: Sie wird `ACTIVE`, die andere `RETIRED`; `retireBinding` und eine Vorlage mit `replaces` sind `ACCESS_DENIED` |
| `PRV-CT-80` | j) | Restore auf den Stand vor der Ablösung, nur der neue Connector eingebunden: kein Schreibaufruf der Vorgängerin; Ablösung wiederholt, der Entzug läuft sofort, der erweiternde Auftrag erst nach der Freigabe der Restore-Sperre |

**Sicht:** [ARC-222](../../../spec/architecture.md#arc-222), Ablauf, zwei Sätze: „Eine Zielbindung kann eine andere am
selben Ziel ablösen. Die Freigabe übernimmt Ressourcen, Bedarfe, Eigentum und Sperren in einer Transaktion und legt die
Vorgängerin still.“ [ARC-223](../../../spec/architecture.md#arc-223): „jede Zielbindung hält die freigegebene Umsetzung“
wird ergänzt um „und nennt gegebenenfalls ihre Vorgängerin“. Die Invariante zur Schreibwirkung bleibt.

**Rote Mutationen für den Bau:**

| Zelle | Mutation | rot |
|---|---|---|
| Vorgängerin bis zur Freigabe wirksam | Vorlage setzt sie `BLOCKED` | `PRV-CT-74` |
| Übernahme samt Eigentum | neue `resourceId`, oder Umfang der neuen Klasse auch bei `ADOPTED` | `PRV-CT-74` |
| Schreibsperre bleibt | Freigabe löscht sie oder verwirft den Auftrag mit unbekanntem Ausgang | `PRV-CT-75` |
| Vier Abweisungsgründe | je Grund: Prüfung fehlt | `PRV-CT-76` |
| Abgrenzung | Ausnahme gilt für jede Bindung der Fachdomäne | `PRV-CT-77` |
| Stilllegung | je Bedingung: Prüfung fehlt | `PRV-CT-78` |
| `iam` | entfernte Bindung bleibt in der Überschneidungsprüfung | `PRV-CT-79` |
| Restore | Ablösung hebt die Restore-Sperre auf | `PRV-CT-80` |

**Gesucht nach** `blf_prov_binding`, `BINDING_OVERLAP`, „alle Bindungen“, „entfernte Bindung“, `PROPOSED | ACTIVE`,
`AuthorityOperation`. Gelesen und mit ihrem Ausgang: `SPEC-674` Nr. 3, Nr. 4 b), c), e), `SPEC-675` Nr. 3 a) und Nr. 5,
`SPEC-676` Nr. 1, `SPEC-677` Nr. 2 a) und Nr. 3, `SPEC-679`, `SPEC-681` — geändert; `SPEC-674` Nr. 4 a) und d),
`SPEC-675` Nr. 3 b) und c), Nr. 4 und Nr. 6, `SPEC-677` Nr. 1 e) und Nr. 5, `SPEC-680`, `SPEC-357` Nr. 4 — bleiben, der
Entwurf folgt ihnen. `PROPOSED | ACTIVE | BLOCKED` in den Bindungen der externen Zugriffsentscheidung ist ein anderer
Gegenstand und bleibt.

## Re-Evaluierungs-Trigger

Eine nutzende Fachdomäne meldet, dass die Freigabe einer Ablösung an der Dauer der Transaktion scheitert, festgehalten
mit Zahl der Ressourcen und Dauer als Beobachtung im Beobachtungs-Register; oder eine Fachdomäne kann eine Bindung nach
dem dauerhaften Wegfall ihres Ziels nicht stilllegen und braucht deren Bereich; oder das Lastenheft regelt das Entfernen
eines Ziels für Fachdomänen außer `iam`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed; Anlass ist ein Anliegen der externen Fachdomäne Open NET | unabhängig entscheidbar von [ADR-0168](0168-fehlender-connector-einer-nicht-iam-bindung.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
