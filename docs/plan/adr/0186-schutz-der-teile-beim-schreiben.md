# ADR-0186: Schutz der Teile zwischen Lesen und Schreiben als Angabe des Connectors

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), i),
[ADR-0175](0175-zielbindung-mit-mehreren-teilen.md) — ergänzt, siehe `Supersedes`;
[ADR-0177](0177-vertragsmodul-und-konfiguration-des-connectors.md),
[ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md) — bleiben

**Supersedes:** [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md) teilweise, allein im Absatz „Ändert die Prüfung des
Connectors den Port?“ die Aussage, dass keine Angabe im Deskriptor hinzukommt. Das dort hingenommene Restfenster bleibt
hingenommen, wird aber angegeben und freigegeben.

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3 und
Nr. 5 a), b), [SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre)
Nr. 4, [SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1 und Nr. 2,
[SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Ressource kann mehrere Teile eines Ziels betreffen, etwa eine Regel an einer Gruppe von Ports. Geschrieben wird
nur, wenn jeder Teil zur Bindung gehört. Kommt zwischen dem Lesen und dem Schreiben ein fremder Teil hinzu, trifft der
Aufruf ihn mit, auch ein Entzug. [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md) nimmt dieses Fenster hin, aber
niemand sieht, bei welchem Connector es besteht. Die externe Fachdomäne Open NET bittet, dass der Connector es angeben
muss.

**Was sie von ihren Zielen berichtet** (Angaben der Fachdomäne, hier nicht geprüft):

| Ziel | Teil der Ressource | Fenster |
|---|---|---|
| Kubernetes, nftables | steht in der Adresse | keins |
| OVN | Mitglieder der Port-Gruppe, vor dem Schreiben gelesen | soll mit der OVSDB-Operation `wait` in derselben Transaktion geschlossen werden, noch nicht getestet |
| SR Linux | Schnittstellen, an denen der Filter hängt | noch kein Ergebnis |
| Open vSwitch | nicht untersucht | unbekannt |

**Was der angenommene Stand abdeckt:**

- `PTC-CT-14` prüft, ob der Connector die Teile richtig bestimmt, nicht, was bei einer Änderung danach geschieht.
- `PTC-CT-12` prüft eine Änderung zwischen Lesen und Schreiben allein für Mitglieder der Ressource.
- `VERSION_TAG` sagt etwas über die Ressource. Ändert sich die Gruppe, an der sie hängt, muss sich ihr Versionsstand
  nicht ändern. Die Angabe sagt also nicht, ob das Fenster geschlossen ist.

**Verlangt das Lastenheft mehr?** Nein.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) verlangt schon, dass die
Garantien eines Connectors samt Konkurrenzkontrolle dokumentiert und nachgewiesen sind; daraus folgt die Angabe. e)
verlangt die Prüfung des Umfangs vor jedem Schreibaufruf; die findet statt. Ob i) „nicht sicher ausführbare Operationen
werden vor dem Schreiben abgewiesen“ auch ein solches Fenster meint, sagt der Text nicht ausdrücklich. Die Lesart hier:
Er meint, was vor dem Aufruf erkennbar unzulässig oder nicht bestimmbar ist. Deshalb die Frage an den Operator.

## Entscheidung

1. **Angabe.** Der Connector nennt je Klasse, ob das Fenster geschlossen ist (`partsGuarded`). Wahr heißt: Kein
   Schreibaufruf wirkt, während die Ressource einen Teil außerhalb der Bindung betrifft, auch wenn sich die Zuordnung
   nach dem Lesen ändert. Falsch heißt: offen oder unbekannt. Zwischen beiden wird nicht unterschieden, weil daraus
   dasselbe folgt.
2. **Nachweis.** Wahr zählt nur mit bestandenem Fall `PTC-CT-16` für Umsetzung, Version und Konfiguration, wie jede
   Garantie. Ohne ihn gilt falsch.
3. **Freigabe.** Beim Vorlegen trägt die Bibliothek die Klassen ohne geschlossenes Fenster in die Bindung ein
   (`unguardedClasses`). Die zweite Person gibt genau diese Vorlage frei. Will sie das nicht, lehnt sie ab.
4. **Kleines Fenster.** Ohne geschlossenes Fenster liest der Connector die Teile unmittelbar vor jedem Schreibaufruf
   noch einmal selbst, auch vor einem Entzug und einem Löschen. Findet er einen fremden Teil, schreibt er nicht.
5. **Danach.** Zeigt das Lesen nach dem Schreiben einen fremden Teil, wird das gemeldet, und es folgt kein weiterer
   Aufruf. Zurückgenommen wird nichts; das wäre ein weiterer Eingriff in den fremden Bereich.
6. **Entzüge** folgen derselben Regel. Sie laufen, solange der Connector keinen fremden Teil findet.

**Beide offenen Ergebnisse passen ohne spätere Änderung des Ports:** Besteht OVN mit `wait` den Fall, wird die Angabe
wahr und die Klasse verschwindet mit der nächsten Fassung aus der Liste. Bleibt SR Linux offen, steht sie dort, und die
Freigabe entscheidet.

**Zeitpunkt:** `partsGuarded` und `unguardedClasses` gehören in den ersten Signaturstand von `blf-provisioning-api`.
Das Modul gibt es noch nicht, deshalb bricht nichts. Später wäre `partsGuarded` eine neue Pflichtangabe für jeden
Connector.

## Frage an den Operator

Manche Connectoren können nicht ausschließen, dass zwischen Prüfung und Schreiben ein fremder Bereich hinzukommt. Dürfen
sie trotzdem schreiben, wenn die Vorlage das nennt und eine zweite Person sie so freigibt?

- **Ja (Empfehlung):** Solche Ziele sind nutzbar, und Entzüge laufen. In seltenen Fällen kann eine Änderung, ein Entzug
  oder ein Löschen einen fremden Bereich mit treffen. Nach einem Löschen fällt das nicht auf.
- **Nein:** Solche Ziele bleiben gesperrt, bis der Nachweis vorliegt. Dann laufen dort auch keine Entzüge.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Unverändert | Nichts zu bauen | Das Fenster bleibt unsichtbar; die Garantie zur Konkurrenz ist für die Teile nicht dokumentiert |
| B — Allein in der Dokumentation des Connectors | Kein Feld | Die freigebende Person sieht es nicht in der Vorlage; kein Vertragsfall hält die Aussage |
| C — Ohne Nachweis kein Schreiben | Kein fremder Bereich wird getroffen | Ein Entzug bliebe liegen, obwohl ein fremder Teil selten hinzukommt; SR Linux und Open vSwitch wären bis zu einem Nachweis nur lesbar |
| D — Ohne Nachweis allein Entzüge sperren | Kein Entzug trifft einen fremden Bereich | Zugänge ließen sich anlegen, aber nicht wegnehmen |
| E — Angabe je Operation statt je Klasse | Genauer, falls ein Ziel nur einzelne Operationen absichert | Mehr Angaben und Fälle ohne bekannten Bedarf |
| **F — Angabe je Klasse, Freigabe, Lesen vor und nach dem Schreiben (gewählt)** | Sichtbar und bewusst freigegeben; Entzüge laufen; trägt beide Ergebnisse der offenen Prüfungen | Zwei Felder, ein Vertragsfall; ein Lesen je Schreibaufruf bei offenem Fenster; ein kleines Fenster bleibt |

## Konsequenzen

- Negativ, akzeptiert: Nach einem `DELETE` gibt es nichts mehr zu lesen. Kam vorher ein fremder Teil hinzu, bleibt das
  unbemerkt.
- Negativ, akzeptiert: Zieht die Komposition einen Nachweis nach der Freigabe zurück, ändert sich die Liste der
  geltenden Fassung nicht. Nachweise gelten für genau eine Version und Konfiguration; ein zurückgezogener war falsch,
  und wer ihn zurückzieht, legt die Bindung neu vor oder sperrt sie.
- Grenze: Die Angabe betrifft den Zeitpunkt des Schreibens. Kommt ein fremder Teil später hinzu, gilt weiter die Regel
  aus [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md) Nr. 5.
- Grenze: Für eine Klasse ohne `partField` prüft niemand die Teile; sie steht nicht in der Liste. Für `iam` ist die
  Liste deshalb leer.

## Fitness Function

| Aussage | Prüfung |
|---|---|
| Ein als geschlossen angegebenes Fenster ist es; sonst liest der Connector vor jedem Schreiben | `PTC-CT-16` je Connector |
| Die Vorlage nennt offene Fenster, und die Bibliothek meldet einen danach gelesenen fremden Teil | `PRV-CT-141` in `make test` |
| Form der öffentlichen Typen | `make port-signaturen-check` |

## Entwurf der Spezifikation

Bezugsstand ist die Spezifikation auf `main` (`7201c3ed2`). Ein neuer Fehlercode oder ein neues Audit-Ereignis entsteht
nicht.

**SPEC-675 Nr. 3,** `TargetBinding` erhält nach `configurationDigest` das Feld `unguardedClasses: List<Text>`, dazu:

> `unguardedClasses` nennt aufsteigend jede Klasse der Bindung mit `partField`, für die `partsGuarded` nicht
> nachgewiesen ist (SPEC-678 Nr. 2). Bei der Art `target` ist die Liste leer, ebenso für `iam`. Die Bibliothek trägt sie
> beim Vorlegen ein; eine Angabe des Aufrufers bleibt ohne Wirkung.

**SPEC-675 Nr. 5 a),** im Absatz „Neue Fassung“, nach der Liste der Angaben, die eine Fassung ändern darf:

> `unguardedClasses` bestimmt die Bibliothek je Vorlage neu; eine andere Liste ist ein anderer Inhalt als der der
> geltenden Fassung.

**SPEC-675 Nr. 5 b),** im Absatz zum Nachweis bei der Freigabe:

> Fehlt der Nachweis für `partsGuarded` bei einer Klasse mit `partField`, die `unguardedClasses` nicht nennt, ist die
> Freigabe `CAPABILITY_MISSING`, außer bei der Art `target`. Sie verlangt dann eine neue Vorlage. Eine genannte Klasse,
> deren Nachweis inzwischen vorliegt, hindert die Freigabe nicht.

**SPEC-677 Nr. 4,** am Ende:

> Zeigt das Lesen nach einem Schreibaufruf einen Teil außerhalb der Bindung, folgt der Ausgang des Auftrags weiter
> dieser Nummer. Die Bibliothek meldet die Situation außerhalb-der-Verwaltung mit `FIELD_NOT_MANAGED`, ohne den Teil zu
> nennen, `ResourceView.inSync` ist falsch, und es beginnt kein weiterer Schreibaufruf (Nr. 2 e)). Sie nimmt nichts
> zurück.

**SPEC-678 Nr. 1,** nach dem Satz „jede andere Operation weist der Connector nur dann mit `WRITE_LOCKED` ab, wenn sie
die Teile ändert“:

> Hat die Klasse ein `partField`, umfasst die Bindung nicht das ganze Ziel und ist `partsGuarded` für die Klasse nicht
> nachgewiesen, liest der Connector die betroffenen Teile in jedem `apply` unmittelbar vor dem ersten schreibenden
> Zielaufruf, auch vor einem Entzug und einem `DELETE`. Betrifft die Ressource einen Teil außerhalb der Bindung, ist das
> Ergebnis `REJECTED` mit `FIELD_NOT_MANAGED`; misslingt das Lesen, ist es `RETRYABLE` mit `CONNECTOR_RETRYABLE`, je
> ohne schreibenden Zielaufruf.

**SPEC-678 Nr. 2,** `ConnectorClass` erhält `partsGuarded: Boolean`, dazu:

> `partsGuarded` sagt zu, dass kein Schreibaufruf dieser Klasse wirkt, während die Ressource einen Teil außerhalb von
> `session.binding.scope.parts` betrifft, auch wenn sich das nach dem Lesen ändert. Das gilt für jede Operation der
> Klasse samt Anlage. Tragen kann es, dass der Teil unveränderlich in der Adresse der Ressource steht oder dass das Ziel
> Prüfung und Schreiben in einer Transaktion ausführt. Die Zusage gilt nur mit bestandenem Fall `PTC-CT-16`; sonst gilt
> falsch. Auch ein Connector, der es nicht weiß, nennt falsch. `VERSION_TAG` allein trägt sie nicht: Der Versionsstand
> einer Ressource muss sich nicht ändern, wenn sich ihre Teile ändern.

**SPEC-681,** `CAPABILITY_MISSING`, Auslöser ergänzt um: „Freigabe einer Vorlage, die eine Klasse ohne Nachweis für
`partsGuarded` nicht nennt (SPEC-675 Nr. 5 b))“.

**SPEC-682,** neue Fälle:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PTC-CT-16` | e), i) | Klasse mit `partField`, je Operation der Beschreibung samt Anlage und `DELETE`. **Angabe wahr:** Der Test ordnet der Ressource bzw. ihrer Gruppe einen fremden Teil zu, nachdem der Connector die Teile gelesen hat und bevor der Schreibaufruf wirkt: Das Ziel bleibt unverändert, das Ergebnis ist nicht `APPLIED`. Steht der Teil in der Adresse, versucht der Test, ihn zu ändern: Das Ziel lässt es nicht zu, oder es entsteht eine andere Ressource, und die geschriebene liegt in der Bindung. **Angabe falsch:** Der fremde Teil kommt nach dem `read` der Bibliothek und vor `apply` hinzu: `REJECTED` mit `FIELD_NOT_MANAGED`; Lesen in `apply` gestört: `RETRYABLE`; je kein schreibender Zielaufruf |
| `PRV-CT-141` | e), i) | Fake-Connector mit einer Klasse mit und einer ohne Nachweis für `partsGuarded`. Vorlage: `unguardedClasses` nennt allein die zweite, auch wenn der Aufrufer anderes angibt; nach der Freigabe laufen Erweiterung, Entzug und `DELETE` beider. Behauptet der Deskriptor wahr ohne `PTC-CT-16`: genannt. Nachweis entfällt zwischen Vorlage und Freigabe: `CAPABILITY_MISSING`, geltende Fassung unverändert. Nachweis kommt nach der Freigabe hinzu: Eine sonst gleiche Vorlage ist eine neue Fassung mit leerer Liste. Bindung mit der Art `target`: leer. Fremder Teil erscheint während des Schreibaufrufs, je Erweiterung und `REMOVE_MEMBER`: Das Lesen danach bestätigt den Auftrag, Meldung mit `FIELD_NOT_MANAGED` ohne Namen, `inSync` falsch, der nächste Auftrag ohne Aufruf |

**Sicht:** Keine Änderung.

## Rote Mutationen

| Mutation | Fall |
|---|---|
| Connector sichert allein den Versionsstand der Ressource, nicht die Gruppe | `PTC-CT-16` |
| Anlage oder `DELETE` ohne Absicherung bei Angabe wahr (je eine) | `PTC-CT-16` |
| Connector liest bei Angabe falsch vor Entzug oder `DELETE` nicht (je eine) | `PTC-CT-16` |
| Gestörtes Lesen in `apply` wird übergangen | `PTC-CT-16` |
| Behauptung des Deskriptors zählt ohne bestandenen Fall | `PRV-CT-141` |
| Liste des Aufrufers wird übernommen | `PRV-CT-141` |
| Freigabe prüft den Nachweis nicht erneut | `PRV-CT-141` |
| Geänderte Liste gilt als gleicher Inhalt | `PRV-CT-141` |
| Bindung an das ganze Ziel nennt Klassen | `PRV-CT-141` |
| Danach gelesener fremder Teil wird nicht gemeldet; `inSync` bleibt wahr (je eine) | `PRV-CT-141` |

## Gesucht nach

`partField`, `scope.parts`, `VERSION_TAG`, `concurrency`, `ConnectorClass`, `ConnectorDescriptor`, `TargetBinding`,
`BindingView`, `findings`, `PTC-CT-12`, `PTC-CT-14`, „Restfenster“, „zwischen Lesen und Schreiben“ in Spezifikation,
Plänen und ADRs. Gelesen: `SPEC-428` Nr. 1, `SPEC-675` Nr. 3 bis 6, `SPEC-677` Nr. 1 bis 7, `SPEC-678`, `SPEC-679` Nr. 1
bis 3, `SPEC-681`, `SPEC-682`, ADR-0175 und die Pläne zum Bau der Bibliothek. `BindingView`
braucht kein Feld: `binding` und `proposed` tragen die Liste.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass eine Änderung trotz des Lesens davor einen fremden Teil getroffen hat.
- Ein Ziel sichert nachweislich nur einzelne Operationen einer Klasse ab (Option E).

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`, Anlass ist ein Wunsch der externen Fachdomäne Open NET. Das Review gemeinsam mit
  dem Entwurf der Spezifikation steht aus.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
