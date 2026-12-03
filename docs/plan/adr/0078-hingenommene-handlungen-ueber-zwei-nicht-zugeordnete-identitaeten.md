# ADR-0078: Hingenommene Handlungen über zwei Identitäten eines Menschen

**Status:** Proposed

**Datum:** 2026-12-03

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k),
[`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`LH-FA-45`](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[`LH-FA-46`](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md),
[ADR-0047](0047-zielaenderungen-mit-zweiter-person.md),
[ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md)

**Schärft:** [`ARC-059`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-061`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-093`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-096`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Bedrohung, Grenze, Ausgang.

---

## Kontext

Ein Mensch, den die Anwendung unter zwei Identitäten der Art `PERSON` führt oder dessen Principals sie nicht derselben
Identität zuordnet, ist für das Framework zwei Personen. Vier Bedrohungen folgen daraus; diese ADR nimmt sie hin. Grenze
ist je Zeile die Komponente aus `Schärft:`.

- **Sicherheitssperre (`THR-025`).** Wer unter einer Identität eine Sperre auslöst, hebt sie unter der anderen auf.
- **Rückführung (`THR-029`).** Wer unter einem Principal die Rückführung eines pseudonymisierten Werts anfordert, gibt
  sie unter dem anderen frei.
- **Zieländerung (`THR-052`).** Wer unter einem Principal eine Änderung der Abbildung oder der Erstübernahme eines Ziels
  vorlegt, gibt sie unter dem anderen frei.
- **Quellenkonfiguration (`THR-043`, Freigabe).** Dasselbe gilt für Vorlage und Freigabe der Konfiguration einer
  führenden Quelle. Das Register führt `THR-043` mit zwei Teilen: dieser hingenommenen und dem offenen Teil unten.

[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) bestimmt, was dieselbe Person
ist: eine Identität der Art `PERSON`, die Dienstidentitäten in ihrer Verantwortung und alle Principals dieser
Identitäten. Einen Menschen darüber hinaus erkennt das Lastenheft nicht; die Spezifikation hält die Grenze fest
([`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 13). Kein
Verfahren des Frameworks kann zwei Identitäten der Art `PERSON` als einen Menschen erkennen; der Fall ist von der
erlaubten Handlung zweier Personen nicht zu unterscheiden. Jede der Handlungen steht mit ihrem `actor` im Audit.

[ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md) nimmt dieselbe Aussage allgemein hin (zwei Principals, die das
Framework nicht als dieselbe Person erkennt, umgehen die Regel; Trigger ein Fall); diese ADR führt sie je Handlung und
ändert [ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md) nicht.

**Nicht Gegenstand, offen, Entscheidung des Operators:** der Wechsel des Korrelationsmerkmals einer Quelle bei
Sperrvermerken, der die Neuanlage gelöschter Identitäten durch eine Quelle mit anderem Merkmal berührt (`THR-043`,
Wechsel), und das Entknüpfen der eigenen Identität mit `source.unlink`. Beide berühren das Lastenheft; diese ADR
entscheidet sie nicht und nimmt sie nicht hin.

Annahmen, die die Entscheidung tragen: Die Anwendung führt einen Menschen als genau eine Identität der Art `PERSON` und
ordnet seine Principals dieser zu, wo sie es weiß; wer zwei Identitäten führt oder Principals nicht zuordnet, tut es mit
Absicht, oder die Anwendung hat es versäumt; der Betreiber verantwortet die Vergabe von Identitäten und Principals.

## Entscheidung

Wir wählen **hinzunehmen, dass das Framework dieselbe Person allein über Zuordnung und Verantwortung erkennt**. Die
Handlungen über zwei Identitäten oder nicht zugeordnete Principals eines Menschen bestehen jede Vier-Augen- und
Selbstausschlussregel wie die zweier Personen; das Framework hält sie im Audit fest und führt die Zuordnung als Pflicht
des Betreibers.

**Hingenommene Bedrohungen.**

| Bedrohung | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Sperre unter einer Identität auslösen, unter der anderen aufheben (`THR-025`) | `ARC-059` | Das Framework erkennt zwei Identitäten oder nicht zugeordnete Principals nicht als dieselbe Person, und [`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) verlangt es nicht; beide Handlungen brauchen die Berechtigung und stehen mit `actor` im Audit | ein Mensch über zwei Identitäten oder nicht zugeordnete Principals ein Recht erreicht, das ihm als eine Person verwehrt wäre (Messgröße: ein Fall) |
| Rückführung unter einem Principal anfordern, unter dem anderen freigeben (`THR-029`) | `ARC-061` | Wie oben; die Rückführung verlangt zudem die Berechtigung, ist befristet und einmalig und steht im Audit | wie oben |
| Änderung der Zielkonfiguration unter einem Principal vorlegen, unter dem anderen freigeben (`THR-052`) | `ARC-096` | Wie oben; die Änderung wirkt erst mit Freigabe und steht beider Handelnden im Audit | wie oben |
| Konfiguration einer führenden Quelle unter einer Identität vorlegen, unter der anderen freigeben (`THR-043`, Freigabe) | `ARC-093` | Wie oben | wie oben |

Alle vier Zeilen trägt dieselbe Annahme; sie kippt, wenn das Lastenheft ein Verfahren zusagt, das zwei Identitäten
derselben Person erkennt, oder wenn ein Betreiber meldet, dass er einen Fall im Bestand gefunden hat.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts festschreiben | Kein Aufwand | Der Ausgang bleibt offen; der nächste Lauf liest die Grenze aus [`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 13 als Lücke |
| B — Dieselbe Person aus Attributen erkennen (Name, Geburtsdatum, Mailadresse) | Fängt manche Fälle ohne Zuordnung | Fehltreffer weisen zwei Menschen ab, Nichttreffer bleiben; das Verfahren verarbeitet personenbezogene Daten zu einem Zweck, den [`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) nicht trägt; ein Angreifer wählt Attribute, die nicht übereinstimmen |
| C — Zuordnungszwang für jeden Principal | Schließt den Fall für zugeordnete Principals | Die Anwendung bestimmt ihre Principals, das Framework kennt nicht alle; Dienstkonten und Fremdsysteme haben keinen Menschen |
| D — Dritte Person je Handlung | Zwei Identitäten reichen nicht mehr | Das Lastenheft verlangt es nicht; jede Handlung wartet auf eine weitere Person, ohne dass der Fall (zwei Personen, eine Absicht) damit gelöst wäre |
| **E — Hinnehmen und festschreiben** | Folgt dem Lastenheft ohne Änderung; die Grenze steht in der Spezifikation, der erkannte Fall hat Pflichtfälle, beide Handlungen stehen im Audit | Ein Mensch mit zwei Identitäten oder nicht zugeordneten Principals umgeht die Vier-Augen-Regel; die Zuordnung liegt beim Betreiber |

## Konsequenzen

- Positiv: Kein neuer Weg im Code; die Regeln vergleichen weiter allein Personen nach
  [`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 5.
- Negativ: Wer zwei Identitäten oder nicht zugeordnete Principals führt, bestätigt, genehmigt und gibt frei, was das
  Lastenheft für eine Person verbietet; das Framework sieht es nicht und warnt nicht.
- Folgepflicht: Die Anwenderdokumentation nennt dem Betreiber die Pflicht, jedem Menschen genau eine Identität der
  Art `PERSON` zu geben und seine Principals dieser zuzuordnen, und dass die Prüfung nur zugeordnete Personen kennt.

## Fitness Function (falls maschinell prüfbar)

Geprüft ist die **erkannte** Variante: Zwei Handelnde, die das Framework als dieselbe Person führt, bestehen die Regel
nicht.

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Security-Negativtests | `SEC-61` (Zielkonfiguration): Selbstfreigabe über denselben oder einen zweiten Principal derselben Person endet mit der Abweisung; `SEC-20` (a), (c) und `SEC-24` (b) führen den Fall desselben Principals bei Sperre und Rückführung ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Governance-E2E | `GOV-E2E-021`: Person mit zwei Principals und Dienstidentität in ihrer Verantwortung; Sperre aufheben, Rückführung und Quellenkonfiguration über den zweiten Principal freigeben gelingt nicht als dieselbe Person | `make e2e-embedded`, `make e2e-distributed` |

Die **nicht erkannte** Variante hat keine Prüfung: Zwei Identitäten der Art `PERSON` eines Menschen und Principals, die
die Anwendung nicht derselben Identität zugeordnet hat, sind für das Framework zwei Personen; ein Test dafür belegte
nur, dass das Framework sie unterscheidet, nicht, dass die Absicht dahinter erkannt wird. `SEC-03` belegt, dass eine
privilegierte Änderung ohne ihr Audit nicht besteht; beide Handlungen stehen mit ihrem `actor` darin.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- das Lastenheft ein Verfahren zusagt, das zwei Identitäten derselben Person erkennt;
- ein Betreiber meldet, dass ein Mensch über zwei Identitäten oder nicht zugeordnete Principals ein Recht erreicht hat,
  das ihm als eine Person verwehrt wäre (Messgröße: ein Fall);
- das Lastenheft eine dritte Person für eine der Handlungen verlangt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-03 | Proposed | — |
| 2026-12-03 | Nachzug nach Review, weiter Proposed: Titel und Wortlaut nennen keine Zuordnung zweier Identitäten | — |
