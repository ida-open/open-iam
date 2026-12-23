# ADR-0209: Verbotener Inhalt während einer Übernahme: Das Eigentum entscheidet, wann er entzogen wird

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), h), i),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d),
[ADR-0173](0173-abweichung-und-aenderung-getrennt-ausfuehren.md),
[ADR-0206](0206-auftraege-einer-uebernahme.md) — bleiben, werden ergänzt

**Supersedes:** —

**Schärft:**
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 3,
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 5 c) und d)
(4),
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 7 f),
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 3,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Schutzmaßnahme verbietet das Recht z an einem Konto. Während eine Übernahme dieses Kontos läuft, trägt jemand z von
Hand ein. Die freigegebene Übernahme nennt z nicht. Eine neue Sollversion entsteht nicht, die Übernahme läuft also
weiter.

`SPEC-677` Nr. 7 f) sagt: z ist nie eine Abweichung, und die Bibliothek legt einen Entzug an, wenn kein einschränkender
Auftrag offen ist. `SPEC-675` Nr. 5 c) (3) sagt: Kein Auftrag der Übernahme sendet, was die Freigabe nicht ausweist.
Offen ist, was daraus folgt:

| Fall | Was der Text ergibt |
|---|---|
| **Fremdes Konto,** ohne Eigentumsnachweis | [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d): Allein die freigegebene Übernahme darf schreiben. z kann vor dem Abschluss nicht entzogen werden. Ob z die Übernahme aufhält, ist nicht gesagt |
| **Eigenes Konto,** Nachweis schon vor der Übernahme, etwa nach einer Ablösung der Zielbindung | Verwaltet die Bibliothek z dort schon, braucht der Entzug nach Nr. 7 f) die Übernahme nicht und gilt heute. Ihn bis zum Abschluss warten zu lassen, wäre eine neue Festlegung, und die Wartezeit hätte kein Ende, wenn die Übernahme in `HELD` oder `QUARANTINED` hängt. Kommt z erst mit der Übernahme in die Verwaltung, darf die Bibliothek ihn vorher nicht ändern |
| **Prüfung durch die Fachdomäne** | Ihr `OrderStore` vergleicht während der Übernahme jeden Auftrag mit der Freigabe. Er erkennt nicht, dass der Entzug von z nicht dazugehört, und wiese ihn ab |

**Technik oder Zusage:** Technik.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) trennt Eigentum und
Verwaltungsumfang, e) verlangt die Meldung nicht ausführbarer Schutzmaßnahmen. Beides bleibt erfüllt.

## Entscheidung

Wir lassen Eigentum und bisherigen Verwaltungsumfang entscheiden, nicht die laufende Übernahme.

1. **Fremdes Konto:** z bleibt bis zum Abschluss, wird sofort als Sicherheitsproblem gemeldet und hält die Übernahme
   nicht auf. Direkt mit dem Abschluss entsteht der Entzug, ohne neue Freigabe der Übernahme.
2. **Eigenes Konto:** Verwaltet die Bibliothek z dort schon, wird es entzogen, sobald ein Lesen es zeigt, mit einem
   eigenen Auftrag neben der Übernahme. Allein ein noch offener Entzug der Übernahme geht vor, weil je Art höchstens ein
   Auftrag offen ist; so lange ist z gemeldet. Kommt z erst mit der Übernahme in die Verwaltung, gilt Nr. 1.
3. **Kein Auftrag der Übernahme nimmt z auf,** solange die Freigabe seinen Entfall nicht ausweist.
4. **Kennzeichen:** Jeder Auftrag sagt, ob er zu einer Übernahme gehört. Die Fachdomäne vergleicht allein solche mit der
   Freigabe der Übernahme.

`iam` bleibt unverändert.

## Frage an den Operator

**Anforderung:** Keine. Das Lastenheft bleibt, wie es ist.

**Technik:** Ein Konto gehört der Bibliothek schon, und ein bestimmtes Recht ist dort verboten. Das Konto wird gerade
neu übernommen, und die Freigabe dafür nennt dieses Recht nicht. Nun trägt es jemand von Hand ein. Soll die Bibliothek
es entziehen, sobald sie es bemerkt, ohne auf das Ende der Übernahme zu warten?

- **Ja (Empfehlung):** Das Verbot wirkt wie sonst auch. Läuft gerade ein anderer Entzug der Übernahme, kommt dieser
  zuerst. Scheitert der Entzug, wartet die Übernahme mit dem Hinzufügen weiterer Rechte, und die Störung ist gemeldet.
- **Nein:** Der Entzug wartet auf den Abschluss oder Abbruch der Übernahme. Hängt sie, bleibt das verbotene Recht so
  lange bestehen, gemeldet, aber wirksam.

In beiden Fällen erhalten Aufträge ein Kennzeichen, das jede Fachdomäne mit Übernahmen auswertet, etwa Open PAM. Keine
Wahl gibt es, wenn das Konto fremd ist oder die Bibliothek dieses Recht erst durch die Übernahme verwaltet: Dann wird
vor dem Abschluss nur geschrieben, was freigegeben ist, und das verbotene Recht bleibt bis dahin gemeldet bestehen.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts festlegen | Kein Aufwand | Der Entzug am eigenen Konto wird von der Fachdomäne abgewiesen; am fremden ist offen, ob die Übernahme hängt |
| B — z wartet immer bis zum Abschluss | Eine Regel | Verschiebt einen Entzug, der heute sofort gilt, bei hängender Übernahme ohne Ende |
| C — z hält die Übernahme an und verlangt eine neue Freigabe | Niemand übersieht z | Wer z einträgt, kann jede Übernahme anhalten; z bliebe dann erst recht stehen |
| D — Der offene Entzug der Übernahme nimmt z mit | Schnellster Weg | Sendet am fremden Konto, was niemand freigegeben hat |
| F — Die Fachdomäne unterscheidet mit vorhandenen Angaben | Kein neues Feld | Sie sieht Art, Operationen und Sollversion, aber nicht, ob der Auftrag zur Übernahme gehört oder ob diese beendet ist. Ließe sie jeden Entzug zu, den eine eigene Schutzmaßnahme verlangt, fiele ein nicht gedeckter Auftrag der Übernahme am fremden Konto nicht mehr auf |
| **E — Eigentum entscheidet (gewählt)** | Kein Entzug kommt später als heute; am fremden Konto und außerhalb des bisherigen Umfangs geschieht nur Freigegebenes | Ein Kennzeichen am Auftrag |

## Konsequenzen

- Positiv: Eine laufende Übernahme schwächt keine Schutzmaßnahme, die die Bibliothek an einem eigenen Konto schon
  durchsetzen konnte.
- Negativ, akzeptiert: Am fremden Konto und außerhalb des bisherigen Umfangs bleibt z bis zum Abschluss wirksam. Hängt
  die Übernahme, beendet sie eine Entscheidung oder eine neue Sollversion; eine neue Freigabe kann z dann als
  entfallend nennen.
- Negativ, akzeptiert: Steht der Entzug der Übernahme in `QUARANTINED`, wartet z auch am eigenen Konto auf die
  Entscheidung dazu. Das gilt ohne Übernahme für jeden offenen Entzug ebenso.
- Aufwand: ein Feld an `ProvisioningOrder` in `blf-provisioning-api`, eine Spalte, zwei Angaben zur Übernahmeabsicht,
  ein Vertragsfall.

## Fitness Function

| Zusage | Prüfung |
|---|---|
| Zeitpunkt, Meldung, Umfang, Abschluss, Kennzeichen | `PRV-CT-179` in `make contract-test` |
| Vor der Aufnahme vorhandener, nicht gedeckter Inhalt | `PRV-CT-178` in `make contract-test` |
| Signatur | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text. Die Frage ist mit Ja beantwortet.

**SPEC-674 Nr. 3,** `ProvisioningOrder` erhält nach `kind` das Feld `adoption: Boolean`. Im Text nach dem Satz zu
`waitingSince`:

> `adoption` ist wahr allein bei einem Auftrag einer Übernahme (SPEC-675 Nr. 5 d)), auch nach deren Ende; für `iam` ist
> es falsch.

**SPEC-675 Nr. 5 c) (2),** am Ende:

> Außer für `iam` gilt der Vergleich mit der Freigabe bei `create` allein für einen Auftrag mit `adoption`; jeden
> anderen Auftrag der Ressource prüft die Umsetzung wie ohne Übernahme.

**SPEC-675 Nr. 5 c),** im Absatz „Die fachdomänenseitige Umsetzung liest …“, statt „es werden außer `targetIdentity`
keine öffentlichen Zusatzfelder“:

> es werden außer `targetIdentity` und `ProvisioningOrder.adoption` keine öffentlichen Zusatzfelder

**SPEC-675 Nr. 5 d) (4),** statt „Für einen Inhalt, dessen Abwesenheit eine lebende Schutzmaßnahme verlangt, gelten die
drei vorigen Sätze nicht; für ihn gilt weiter SPEC-677 Nr. 7 f).“:

> Verlangt eine lebende Schutzmaßnahme die Abwesenheit eines Inhalts, dessen Entfall die Freigabe nicht ausweist und den
> erst ein Lesen nach der Aufnahme zeigt, ist er nie eine Abweichung (SPEC-677 Nr. 7 f)). Kein Auftrag der Übernahme
> nimmt ihn auf, und er hindert `ADOPTED` nicht. Die Schutzmaßnahme ist `PROTECTIVE_MEASURE_BLOCKED`, bis sein Entzug
> beginnen darf, je `desiredVersion` einmal gemeldet. War die Ressource bei der Aufnahme eigen (Nr. 6 Rang 5 oder 6) und
> gehörte der Inhalt schon zu ihrem verwalteten Umfang, entsteht der Auftrag nach SPEC-677 Nr. 7 f) neben der Übernahme,
> sobald kein einschränkender offen ist; ein weiterer einschränkender der Übernahme entsteht erst nach dessen Ende.
> Sonst entsteht er in der Transaktion, die `ADOPTED` speichert, wenn deren Lesen den Inhalt zeigt. Er trägt allein
> solche Inhalte und gehört nicht zur Übernahme. Sein Ende beendet sie nicht, außer mit `RELEASE_WITHDRAWN`: Dann endet
> sie nach (6), wie wenn einer ihrer Aufträge `DISCARDED` ist. Für die Reihenfolge gilt SPEC-677 Nr. 1.

**SPEC-677 Nr. 7 f),** statt des letzten Satzes:

> SPEC-676 Nr. 1 e) (4) und Nr. 3 gehen vor, außer für `iam` auch SPEC-675 Nr. 5 d) (4), solange eine Übernahmeabsicht
> offen ist.

**SPEC-679 Nr. 3,** bei den Spalten von `blf_prov_order`:

> `blf_prov_order` führt `adoption`. Außer für `iam` hält die Bibliothek mit der Übernahmeabsicht fest, ob die Ressource
> bei der Aufnahme eigen war und welchen Umfang sie bis dahin verwaltete.

### Vertragsfall

| Fall | Kriterium | Ablauf und Erwartung |
|---|---|---|
| `PRV-CT-179` | e), h), i), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d) | Lebende Schutzmaßnahme gegen z, z fehlt bei der Aufnahme; Übernahme entfernt a, fügt b hinzu, setzt einen Marker; die Freigabe nennt z nicht. **Fremdes Objekt:** Der Test fügt z hinzu, je eigener Lauf bei offenem Entzug von a und vor dem Lesen des Marker-Auftrags: keine Vorlage, kein Aufruf entfernt z, genau eine Meldung `PROTECTIVE_MEASURE_BLOCKED`, `ADOPTED`; danach ein Auftrag mit `adoption` falsch, der z ohne neue Freigabe entfernt, und die Meldung endet. Die Freigabe nennt z als entfallend: Die Übernahme entfernt z. Abbruch vor `ADOPTED`: Auftrag für z ohne Aufruf in `QUARANTINED` mit `OWNERSHIP_MISSING`; neue Freigabe mit z als entfallend und `adopt`: z entfernt, `ADOPTED`. **Eigene Ressource,** nach einer Ablösung erneut übernommen: z kommt hinzu, während b in `QUARANTINED` und in eigenem Lauf in `HELD` steht, danach Bestandslauf: z entfernt, `adoption` falsch, Absicht weiter offen; `RESUME` bzw. Freigabe: `ADOPTED`. z kommt bei offenem Entzug von a hinzu: erst a, dann z, dann b; der Aufruf zu a nennt z nicht. Entzug von z scheitert: b wartet, gemeldet. a kommt wieder hinzu, während der Auftrag für z offen ist: Sein Aufruf nennt a nicht, danach entzieht ein Auftrag mit `adoption` wahr a. Freigabe entzogen, während b in `QUARANTINED` steht: Auftrag für z `DISCARDED` mit `RELEASE_WITHDRAWN`, Absicht beendet; mit der neuen, freigegebenen Sollversion wird z entfernt. Mitglieder verwaltet die Ressource erst mit der neuen Übernahme: kein Aufruf für z vor `ADOPTED`, keine `FIELD_NOT_MANAGED`, danach entfernt. **Neustart,** nachdem der Marker am fremden Objekt gesetzt ist und bevor eine erweiternde Entfernung folgt, z kommt hinzu: kein Aufruf für z vor `ADOPTED`. Das `create` jedes Auftrags der Übernahme trägt `adoption` wahr. Fachdomäne `iam`: unverändert |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Der offene Entzug nimmt z ungedeckt mit | `PRV-CT-179` |
| z hält die Übernahme an; z bleibt ungemeldet (je eine) | `PRV-CT-179` |
| Nach `ADOPTED` entsteht kein Auftrag für z | `PRV-CT-179` |
| Am eigenen Objekt wartet z bis `ADOPTED` | `PRV-CT-179` |
| Am fremden Objekt wird z vor `ADOPTED` entzogen | `PRV-CT-179` |
| Der Auftrag für z trägt `adoption` wahr; sein Ende mit `VERIFIED` beendet die Übernahme (je eine) | `PRV-CT-179` |
| z außerhalb des bisherigen Umfangs erhält sofort einen Auftrag | `PRV-CT-179` |
| Der Auftrag für z nimmt a mit | `PRV-CT-179` |
| `RELEASE_WITHDRAWN` am Auftrag für z lässt die Absicht offen | `PRV-CT-179` |
| Nach einem Neustart gilt das Objekt am eigenen Marker als eigen | `PRV-CT-179` |
| Ein vor der Aufnahme vorhandener, nicht gedeckter Inhalt lässt `adopt` gelingen | `PRV-CT-178` |

## Sicht

Die Sicht ändert sich nicht: keine neue Komponente, Schnittstelle oder Vertrauensgrenze.

## Gesucht nach

„Schutzmaßnahme“, `PROTECTIVE_MEASURE_BLOCKED`, „Übernahmeabsicht“, `ProvisioningOrder`, `OrderStore`, `waiting_since`
und „Zusatzfelder“ in der Spezifikation. Gegen den Entwurf gelesen: `SPEC-674` Nr. 3, `SPEC-675` Nr. 5 c) und d), Nr. 6
und Nr. 7 c), `SPEC-677` Nr. 1, Nr. 2 und Nr. 7, `SPEC-679` Nr. 1 und Nr. 3, `PRV-CT-102`, `PRV-CT-177`, `PRV-CT-178`.
Ein neuer Fehlercode, eine neue Aktion und ein neues Audit-Ereignis entstehen nicht.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass ein verbotener Inhalt an einem fremden Objekt wegen einer hängenden Übernahme länger als
  einen Tag bestand. Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`. Anlass ist ein Befund beim Gegenlesen der Klarstellung zu ADR-0206.
- 2026-12-23: Nach dem Review ergänzt: bisheriger Verwaltungsumfang, Inhalt und Ende des eigenen Auftrags, Frage.

*Nach `Accepted` ist diese ADR immutable; Änderungen entstehen als neue ADR mit `Supersedes ADR-0209`.*
- 2026-12-23: `Accepted` durch den Operator.
