# ADR-0209: Verbotener Inhalt während einer Übernahme: Das Eigentum entscheidet, wann er entzogen wird

**Status:** Proposed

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
| **Eigenes Konto,** Nachweis schon vor der Übernahme, etwa nach einer Ablösung der Zielbindung | Der Entzug nach Nr. 7 f) braucht die Übernahme nicht und gilt heute. Ihn bis zum Abschluss warten zu lassen, wäre eine neue Festlegung, und die Wartezeit hätte kein Ende, wenn die Übernahme in `HELD` oder `QUARANTINED` hängt |
| **Prüfung durch die Fachdomäne** | Ihr `OrderStore` vergleicht während der Übernahme jeden Auftrag mit der Freigabe. Er erkennt nicht, dass der Entzug von z nicht dazugehört, und wiese ihn ab |

**Technik oder Zusage:** Technik.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) trennt Eigentum und
Verwaltungsumfang, e) verlangt die Meldung nicht ausführbarer Schutzmaßnahmen. Beides bleibt erfüllt.

## Entscheidung

Wir lassen das Eigentum entscheiden, nicht die laufende Übernahme.

1. **Fremdes Konto:** z bleibt bis zum Abschluss, wird sofort als Sicherheitsproblem gemeldet und hält die Übernahme
   nicht auf. Direkt mit dem Abschluss entsteht der Entzug, ohne neue Freigabe der Übernahme.
2. **Eigenes Konto:** z wird sofort entzogen, mit einem eigenen Auftrag neben der Übernahme. Allein ein noch offener
   Entzug der Übernahme geht vor, weil je Art höchstens ein Auftrag offen ist; so lange ist z gemeldet.
3. **Kein Auftrag der Übernahme nimmt z auf,** solange die Freigabe seinen Entfall nicht ausweist.
4. **Kennzeichen:** Jeder Auftrag sagt, ob er zu einer Übernahme gehört. Die Fachdomäne vergleicht allein solche mit der
   Freigabe der Übernahme.

`iam` bleibt unverändert.

## Frage an den Operator

**Anforderung:** Keine. Das Lastenheft bleibt, wie es ist.

**Technik:** Ein Recht ist an einem Konto verboten, das der Bibliothek schon gehört. Das Konto wird gerade neu
übernommen, und die Freigabe dafür nennt dieses Recht nicht. Nun trägt es jemand von Hand ein. Soll die Bibliothek es
sofort wieder entziehen, ohne auf das Ende der Übernahme zu warten?

- **Ja (Empfehlung):** Das Verbot wirkt wie sonst auch. Läuft gerade ein anderer Entzug der Übernahme, kommt dieser
  zuerst. Scheitert der Entzug, wartet die Übernahme mit dem Hinzufügen weiterer Rechte, und die Störung ist gemeldet.
  Aufträge erhalten ein Kennzeichen, das Open PAM und Open NET auswerten müssen.
- **Nein:** Der Entzug wartet auf den Abschluss oder Abbruch der Übernahme. Hängt sie, bleibt das verbotene Recht so
  lange bestehen, gemeldet, aber wirksam. Das Kennzeichen entfällt.

Bei einem fremden Konto gibt es diese Wahl nicht: Dort darf vor dem Abschluss nur geschrieben werden, was freigegeben
ist.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts festlegen | Kein Aufwand | Der Entzug am eigenen Konto wird von der Fachdomäne abgewiesen; am fremden ist offen, ob die Übernahme hängt |
| B — z wartet immer bis zum Abschluss | Eine Regel, kein Kennzeichen | Verschiebt einen Entzug, der heute sofort gilt, bei hängender Übernahme ohne Ende |
| C — z hält die Übernahme an und verlangt eine neue Freigabe | Niemand übersieht z | Wer z einträgt, kann jede Übernahme anhalten; z bliebe dann erst recht stehen |
| D — Der offene Entzug der Übernahme nimmt z mit | Schnellster Weg | Sendet am fremden Konto, was niemand freigegeben hat |
| **E — Eigentum entscheidet (gewählt)** | Kein Entzug kommt später als heute; am fremden Konto geschieht nur Freigegebenes | Ein Kennzeichen am Auftrag |

## Konsequenzen

- Positiv: Eine laufende Übernahme schwächt keine Schutzmaßnahme an einem eigenen Konto.
- Negativ, akzeptiert: Am fremden Konto bleibt z bis zum Abschluss wirksam. Hängt die Übernahme, beendet sie eine
  Entscheidung oder eine neue Sollversion; eine neue Freigabe kann z dann als entfallend nennen.
- Negativ, akzeptiert: Steht der Entzug der Übernahme in `QUARANTINED`, wartet z auch am eigenen Konto auf die
  Entscheidung dazu. Das gilt ohne Übernahme für jeden offenen Entzug ebenso.
- Aufwand: ein Feld an `ProvisioningOrder` in `blf-provisioning-api`, eine Spalte, ein Vertragsfall.

## Fitness Function

| Zusage | Prüfung |
|---|---|
| Zeitpunkt, Meldung, Abschluss, Kennzeichen | `PRV-CT-179` in `make contract-test` |
| Signatur | `make port-signaturen-check` |

## Entwurf der Spezifikation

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

> Verlangt eine lebende Schutzmaßnahme die Abwesenheit eines solchen Inhalts, ist er nie eine Abweichung (SPEC-677 Nr. 7
> f)). Kein Auftrag der Übernahme nimmt ihn auf, und er hindert `ADOPTED` nicht. Die Schutzmaßnahme ist
> `PROTECTIVE_MEASURE_BLOCKED`, bis sein Entzug beginnen darf, je `desiredVersion` einmal gemeldet. War die Ressource
> schon vor der Aufnahme eigen (Nr. 4 a)), entsteht der Auftrag nach SPEC-677 Nr. 7 f) neben der Übernahme, sobald kein
> einschränkender offen ist; ein weiterer einschränkender der Übernahme entsteht erst nach dessen Ende. Sonst entsteht
> er in der Transaktion, die `ADOPTED` speichert, wenn deren Lesen den Inhalt zeigt. Er gehört nicht zur Übernahme, und
> sein Ende beendet sie nicht; für die Reihenfolge gilt SPEC-677 Nr. 1.

**SPEC-677 Nr. 7 f),** statt des letzten Satzes:

> SPEC-676 Nr. 1 e) (4) und Nr. 3 gehen vor, außer für `iam` auch SPEC-675 Nr. 5 d) (4), solange eine Übernahmeabsicht
> offen ist.

**SPEC-679 Nr. 3,** bei den Spalten von `blf_prov_order`:

> `blf_prov_order` führt `adoption`.

### Vertragsfall

| Fall | Kriterium | Ablauf und Erwartung |
|---|---|---|
| `PRV-CT-179` | e), h), i), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d) | Lebende Schutzmaßnahme gegen z, z fehlt bei der Aufnahme; Übernahme entfernt a, fügt b hinzu, setzt einen Marker; die Freigabe nennt z nicht. **Fremdes Objekt:** Der Test fügt z hinzu, je eigener Lauf bei offenem Entzug von a und vor dem Lesen des Marker-Auftrags: keine Vorlage, kein Aufruf entfernt z, genau eine Meldung `PROTECTIVE_MEASURE_BLOCKED`, `ADOPTED`; danach ein Auftrag mit `adoption` falsch, der z ohne neue Freigabe entfernt, und die Meldung endet. Die Freigabe nennt z als entfallend: Die Übernahme entfernt z. Abbruch vor `ADOPTED`: Auftrag für z ohne Aufruf in `QUARANTINED` mit `OWNERSHIP_MISSING`; neue Freigabe mit z als entfallend und `adopt`: z entfernt, `ADOPTED`. **Eigene Ressource,** nach einer Ablösung erneut übernommen: z kommt hinzu, während b in `QUARANTINED` und in eigenem Lauf in `HELD` steht: z sofort entfernt, `adoption` falsch, Absicht weiter offen; `RESUME` bzw. Freigabe: `ADOPTED`. z kommt bei offenem Entzug von a hinzu: erst a, dann z, dann b; der Aufruf zu a nennt z nicht. Entzug von z scheitert: b wartet, gemeldet. Das `create` jedes Auftrags der Übernahme trägt `adoption` wahr. Fachdomäne `iam`: unverändert |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Der offene Entzug nimmt z ungedeckt mit | `PRV-CT-179` |
| z hält die Übernahme an; z bleibt ungemeldet (je eine) | `PRV-CT-179` |
| Nach `ADOPTED` entsteht kein Auftrag für z | `PRV-CT-179` |
| Am eigenen Objekt wartet z bis `ADOPTED` | `PRV-CT-179` |
| Am fremden Objekt wird z vor `ADOPTED` entzogen | `PRV-CT-179` |
| Der Auftrag für z trägt `adoption` wahr; das Ende dieses Auftrags beendet die Übernahme (je eine) | `PRV-CT-179` |

## Sicht

Die Sicht ändert sich nicht: keine neue Komponente, Schnittstelle oder Vertrauensgrenze.

## Gesucht nach

„Schutzmaßnahme“, `PROTECTIVE_MEASURE_BLOCKED`, „Übernahmeabsicht“, `ProvisioningOrder`, `OrderStore`, `waiting_since`
und „Zusatzfelder“ in der Spezifikation. Gegen den Entwurf gelesen: `SPEC-674` Nr. 3, `SPEC-675` Nr. 4 a) und Nr. 5 c)
und d), `SPEC-677` Nr. 1 und Nr. 7, `SPEC-679` Nr. 1 und Nr. 3, `PRV-CT-102`, `PRV-CT-177`, `PRV-CT-178`. Ein neuer
Fehlercode, eine neue Aktion und ein neues Audit-Ereignis entstehen nicht.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass ein verbotener Inhalt an einem fremden Objekt wegen einer hängenden Übernahme länger als
  einen Tag bestand. Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`. Anlass ist ein Befund beim Gegenlesen der Klarstellung zu ADR-0206.

*Nach `Accepted` ist diese ADR immutable; Änderungen entstehen als neue ADR mit `Supersedes ADR-0209`.*
