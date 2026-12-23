# Review-Report: ADR-0209, verbotener Inhalt während einer Übernahme — 2026-12-23

**Review-Art:** Design — vorgeschlagene Entscheidung mit Entwurf für die Spezifikation, vor der Vorlage; dazu die
eingearbeitete Klarstellung `3ac169e07`.

**Gegenstand:** [ADR-0209](../plan/adr/0209-verbotener-inhalt-waehrend-einer-uebernahme.md) (`Proposed`) in
`bfd503e8d` und `3ac169e07`, beide auf dem Zweig `plan-start`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), h), i),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d)
- [ADR-0206](../plan/adr/0206-auftraege-einer-uebernahme.md)
- SPEC-674 Nr. 3, SPEC-675 Nr. 4 bis 7, SPEC-676 Nr. 1 e) und Nr. 3, SPEC-677 Nr. 1, 2 und 7, SPEC-679 Nr. 1 und 3,
  `PRV-CT-174`, `PRV-CT-177`, `PRV-CT-178`, Stand `a0d0d361e`

**Vorgehen:** Die Texte sind gelesen, die Fälle daran hergeleitet. Kein Vertragsfall ist gelaufen.

**Vorbefassung:** Der Befund N-3 und der verworfene Vorschlag, den Entzug immer bis `ADOPTED` warten zu lassen, stammen
vom selben Reviewer. Der Einwand des Architect dagegen stimmt: Am eigenen Konto verschöbe er einen Entzug, der heute
gilt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert | „Eigen“ genügt nicht. Nach einer Ablösung kommen bei einer übernommenen Ressource neue Felder und die Mitgliederverwaltung erst mit der neuen Übernahme hinzu; das ist ein Hauptgrund, erneut zu übernehmen. Liegt z in diesem neuen Umfang, darf die Bibliothek ihn vor `ADOPTED` nicht ändern. Der eigene Auftrag endet mit `FIELD_NOT_MANAGED` in `QUARANTINED`, und die erweiternden und neutralen Aufträge der Übernahme warten auf ihn: Sie hängt | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i), SPEC-675 Nr. 7 c), SPEC-677 Nr. 1 und Nr. 2 e) | Entscheidung Nr. 2, Entwurf d) (4) | ja, `PRV-CT-179` | Umfang nicht geprüft |
| F-2 | HIGH, blockiert | Bei „Nein“ steht „Das Kennzeichen entfällt“. Das stimmt nicht: Auch dann, und am fremden Konto immer, entsteht mit `ADOPTED` ein Entzug zur selben `desiredVersion`, den die Freigabe nicht nennt. Der `OrderStore` erfährt das Ende der Übernahme nicht und kann ihn von einem unzulässigen weiteren Auftrag der Übernahme nicht unterscheiden. Der Operator wählte nach einem Preis, der in beiden Fällen anfällt | SPEC-674 Nr. 3, SPEC-675 Nr. 5 c) (2) und d) (4) | Frage an den Operator, Alternative B | ja, `PRV-CT-179`, fremdes Objekt | Entscheidungsgrundlage |
| F-3 | MEDIUM | Der Entwurf meint mit „eines solchen Inhalts“ den seit der Freigabe hinzugekommenen. Kommt z zwischen Freigabe und `adopt` hinzu, verlangt d) (2), dass der einschränkende Auftrag ihn trägt, und `adopt` ist `ACCESS_DENIED` (`PRV-CT-178`). Der neue Satz „Kein Auftrag der Übernahme nimmt ihn auf“ widerspricht dem | SPEC-675 Nr. 5 d) (2), `PRV-CT-178` | Entwurf d) (4) | ja, `PRV-CT-178` | Zeitpunkt unbestimmt |
| F-4 | MEDIUM | Der Auftrag für z nimmt nach SPEC-677 Nr. 7 b) alles zu Entfernende mit. Taucht a wieder auf, während er offen ist, entzieht er a mit `adoption` falsch, ohne Vergleich mit der Freigabe und an der Grenze von drei Malen vorbei | SPEC-677 Nr. 7 b), SPEC-675 Nr. 5 d) (4) | Entwurf d) (4) | ja, `PRV-CT-179` | Inhalt des Auftrags offen |
| F-5 | MEDIUM | `ReleaseCheck` antwortet je `desiredVersion`, nicht je Auftrag. Zieht die Fachdomäne die Freigabe der Übernahme zurück, während b in `QUARANTINED` steht, endet der Auftrag für z mit `RELEASE_WITHDRAWN`. Nach dem Entwurf beendet das die Übernahme nicht, b prüft nicht erneut, und jeder neue Auftrag für z endet ebenso. z bliebe ohne Ende | SPEC-674 Nr. 3 b), SPEC-677 Nr. 2 c) | Entwurf d) (4), letzter Satz | ja, `PRV-CT-179` | Abbruch unvollständig |
| F-6 | MEDIUM | „Schon vor der Aufnahme eigen (Nr. 4 a))“ ist während der Übernahme nicht mehr ablesbar: Der Marker kann einer erweiternden Entfernung vorausgehen, und nach einem gescheiterten Versuch trägt auch ein fremdes Objekt das eigene Merkmal (d) (6)). Nach einem Neustart hielte die Bibliothek es für eigen. Der Befund muss gespeichert sein und auf Nr. 6 verweisen | SPEC-675 Nr. 5 d) (3) und (6), Nr. 6 | Entwurf d) (4), SPEC-679 Nr. 3 | ja, `PRV-CT-179` | Neustart |
| F-7 | LOW | `PRV-CT-179`: Steht b in `QUARANTINED` oder `HELD`, liest kein Auftrag. „Sofort“ gilt ab dem nächsten Lesen; der Fall braucht einen Bestandslauf, und die Entscheidung sollte es sagen | SPEC-677 Nr. 7 f) | `PRV-CT-179`, Entscheidung Nr. 2 | ja | Auslöser fehlt |

F-3 bis F-7 blockieren nicht, gehören aber in dieselbe Überarbeitung; der Wortlaut unten löst alle zusammen.

## Wortlaut

**Entscheidung Nr. 2** (F-1, F-7):

> **Eigenes Konto:** Verwaltet die Bibliothek z dort schon, wird es entzogen, sobald ein Lesen es zeigt, mit einem
> eigenen Auftrag neben der Übernahme. Allein ein noch offener Entzug der Übernahme geht vor, weil je Art höchstens ein
> Auftrag offen ist; so lange ist z gemeldet. Kommt z erst mit der Übernahme in die Verwaltung, gilt Nr. 1.

**SPEC-675 Nr. 5 d) (4)** (F-1, F-3 bis F-6), statt des Entwurfs:

> Verlangt eine lebende Schutzmaßnahme die Abwesenheit eines Inhalts, dessen Entfall die Freigabe nicht ausweist und den
> erst ein Lesen nach der Aufnahme zeigt, ist er nie eine Abweichung (SPEC-677 Nr. 7 f)). Kein Auftrag der Übernahme
> nimmt ihn auf, und er hindert `ADOPTED` nicht. Die Schutzmaßnahme ist `PROTECTIVE_MEASURE_BLOCKED`, bis sein Entzug
> beginnen darf, je `desiredVersion` einmal gemeldet. War die Ressource bei der Aufnahme eigen (Nr. 6 Rang 5 oder 6) und
> gehörte der Inhalt schon zu ihrem verwalteten Umfang, entsteht der Auftrag nach SPEC-677 Nr. 7 f) neben der Übernahme,
> sobald kein einschränkender offen ist; ein weiterer einschränkender der Übernahme entsteht erst nach dessen Ende.
> Sonst entsteht er in der Transaktion, die `ADOPTED` speichert, wenn deren Lesen den Inhalt zeigt. Er trägt allein
> solche Inhalte und gehört nicht zur Übernahme. Sein Ende beendet sie nicht, außer mit `RELEASE_WITHDRAWN`: Dann endet
> sie nach (6), wie wenn einer ihrer Aufträge `DISCARDED` ist. Für die Reihenfolge gilt SPEC-677 Nr. 1.

**SPEC-679 Nr. 3** (F-6), nach dem Satz zu `adoption`:

> Mit der Übernahmeabsicht hält die Bibliothek fest, ob die Ressource bei der Aufnahme eigen war und welchen Umfang sie
> bis dahin verwaltete.

**Frage an den Operator, Technik** (F-1, F-2):

> **Technik:** Ein Konto gehört der Bibliothek schon, und ein bestimmtes Recht ist dort verboten. Das Konto wird gerade
> neu übernommen, und die Freigabe dafür nennt dieses Recht nicht. Nun trägt es jemand von Hand ein. Soll die Bibliothek
> es entziehen, sobald sie es bemerkt, ohne auf das Ende der Übernahme zu warten?
>
> - **Ja (Empfehlung):** Das Verbot wirkt wie sonst auch. Läuft gerade ein anderer Entzug der Übernahme, kommt dieser
>   zuerst. Scheitert der Entzug, wartet die Übernahme mit dem Hinzufügen weiterer Rechte, und die Störung ist gemeldet.
> - **Nein:** Der Entzug wartet auf den Abschluss oder Abbruch der Übernahme. Hängt sie, bleibt das verbotene Recht so
>   lange bestehen, gemeldet, aber wirksam.
>
> In beiden Fällen erhalten Aufträge ein Kennzeichen, das jede Fachdomäne mit Übernahmen auswertet, etwa Open PAM. Keine
> Wahl gibt es, wenn das Konto fremd ist oder die Bibliothek dieses Recht erst durch die Übernahme verwaltet: Dann wird
> vor dem Abschluss nur geschrieben, was freigegeben ist, und das verbotene Recht bleibt bis dahin gemeldet bestehen.

**Verglichene Alternativen** (F-2): In B „kein Kennzeichen“ streichen. Neue Zeile:

| Option | Pro | Contra |
|---|---|---|
| F — Die Fachdomäne unterscheidet mit vorhandenen Angaben | Kein neues Feld | Sie sieht Art, Operationen und Sollversion, aber nicht, ob der Auftrag zur Übernahme gehört oder ob diese beendet ist. Ließe sie jeden Entzug zu, den eine eigene Schutzmaßnahme verlangt, fiele ein nicht gedeckter Auftrag der Übernahme am fremden Konto nicht mehr auf |

**`PRV-CT-179`,** im Teil „Eigene Ressource“ (F-1, F-4 bis F-7): nach „in eigenem Lauf in `HELD` steht“ einfügen
„, danach Bestandslauf“. Am Ende des Teils ergänzen:

> a kommt wieder hinzu, während der Auftrag für z offen ist: Sein Aufruf nennt a nicht, danach entzieht ein Auftrag mit
> `adoption` wahr a. Freigabe entzogen, während b in `QUARANTINED` steht: Auftrag für z `DISCARDED` mit
> `RELEASE_WITHDRAWN`, Absicht beendet; mit der neuen, freigegebenen Sollversion wird z entfernt. Mitglieder verwaltet
> die Ressource erst mit der neuen Übernahme: kein Aufruf für z vor `ADOPTED`, keine `FIELD_NOT_MANAGED`, danach
> entfernt. **Neustart,** nachdem der Marker am fremden Objekt gesetzt ist und bevor eine erweiternde Entfernung folgt,
> z kommt hinzu: kein Aufruf für z vor `ADOPTED`.

**Rote Mutationen,** zusätzlich, alle in `PRV-CT-179`: „z außerhalb des bisherigen Umfangs erhält sofort einen Auftrag“,
„Der Auftrag für z nimmt a mit“, „`RELEASE_WITHDRAWN` am Auftrag für z lässt die Absicht offen“, „Nach einem Neustart
gilt das Objekt am eigenen Marker als eigen“. In `PRV-CT-178`: „Ein vor der Aufnahme vorhandener, nicht gedeckter
Inhalt lässt `adopt` gelingen“.

## Antworten

1. **`3ac169e07`:** entspricht dem vorgeschlagenen Wortlaut; der Zusatz „außer für `iam`“ steht richtig. Der Hinweis auf
   SPEC-677 Nr. 7 f) stimmt, und „die drei vorigen Sätze“ trifft genau die drei gemeinten. Offen bleibt damit nur, was
   die ADR regelt.
2. **Sofortiger Entzug neben der Übernahme:** trägt, soweit die Bibliothek z schon verwaltet (F-1). Dass nur ein
   einschränkender Auftrag offen ist und die übrigen auf ihn warten, folgt aus SPEC-677 Nr. 1.
3. **Feld `adoption`:** nötig, und zwar unabhängig von der Antwort des Operators. Es dient auch dem Entzug, den
   `RESTRICT` nach `ADOPTED` auslöst und den `PRV-CT-177` schon verlangt.
4. **Frage:** richtig gewählt, aber mit falschem Preis bei „Nein“ (F-2) und ohne die Grenze des Umfangs (F-1). Dass das
   Lastenheft unverändert bleibt, stimmt.

## Negativbefunde

- Fremdes Objekt: Kein Weg des Entwurfs sendet dort vor `ADOPTED` etwas, das die Freigabe nicht nennt.
- Neue Sollversion und `DISCARD`: d) (6) und SPEC-677 Nr. 2 b) überholen auch den Auftrag für z; die Ableitung stellt
  ihn neu.
- Nicht belegte Schutzmaßnahme und Erweiterungssperre gehen weiter vor.
- Die Nummer `PRV-CT-179` ist in der Spezifikation frei. Der Entwurf nennt dort weder Entscheidung noch Slice.
- [ADR-0206](../plan/adr/0206-auftraege-einer-uebernahme.md) bleibt unberührt; eine Ablösung ist nicht nötig.

## Verdikt

**Nicht vorlagereif.** F-1 und F-2 sind vorher zu beheben. Mit dem Wortlaut oben ist die ADR vorlagereif; eine weitere
Runde ist nicht nötig, wenn er unverändert übernommen wird.

## Nachtrag: Übernahme gegengelesen

**Gegenstand:** `0a9987655` (Annahme und Übernahme), dazu `302c6c06b` (Art einer Anlage). Kein Vertragsfall ist
gelaufen.

- **Wortgleich:** Alle sechs Zitate des Entwurfs und `PRV-CT-179` stehen unverändert in der Spezifikation, maschinell
  verglichen. Die Signatur führt `adoption` nach `kind`. Die Historie nennt keine Entscheidung.
- **`302c6c06b`:** kein Widerspruch. Eine Übernahme legt nichts an, und der Auftrag für z ist einschränkend. Die
  Lesart der Anlage passt zu SPEC-677 Nr. 1 f) und Nr. 7 b).
- **`PRV-CT-178`:** braucht keinen neuen Text. „Deckt die Freigabe x nicht: `ACCESS_DENIED`“ wird unter der Mutation zum
  vor der Aufnahme vorhandenen Inhalt schon rot.
- **Mitteilung an die Fachdomänen:** Sie stimmt, braucht aber einen Zusatz. Nach dem Entzug der Freigabe antwortet
  `ReleaseCheck` auch zur neu abgeleiteten Sollversion `WITHDRAWN`. Der verbotene Inhalt wird erst entzogen, wenn die
  Fachdomäne einen Sollstand mit der Schutzmaßnahme wieder freigibt.

**Verdikt:** Übernahme in Ordnung, keine Befunde am Text.
