# Review-Report: ADR-0175 (Zielbindung mit mehreren Teilen, neue Fassung) — 2026-12-23

**Review-Art:** Design — Entwurf gegen Lastenheft, Spezifikation, Sicht und die angenommenen Nachbar-ADRs.

**Gegenstand:** [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) in `b2abd8167` auf dem Zweig
`plan-start`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) in Version 0.120.0,
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
- [ADR-0154](../plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md),
  [ADR-0169](../plan/adr/0169-abloesung-und-stilllegung-einer-zielbindung.md) bis
  [ADR-0173](../plan/adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md)
- SPEC-674 bis SPEC-680, SPEC-682

Alle Abläufe sind aus dem Text hergeleitet, keiner ist ausgeführt.

---

## A. Findings

„Blockiert“ heißt: vor der Vorlage an den Operator einarbeiten. Die übrigen Befunde kann der Verfasser mitnehmen.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert | Bei einem nur beobachteten Feld (`written = false`) entgeht ein fremder Teil der Prüfung, wenn die Ressource angelegt oder umgehängt wird. Ablauf: Eine Regel soll an Gruppe g hängen, die Fachdomäne nennt p1 und p2. Im Ziel enthält g auch p9. Vor der Anlage gibt es keinen Istzustand, geprüft wird allein die Angabe der Fachdomäne. Die Regel entsteht und wirkt auf p9. Das Lesen danach zeigt p9, und von da an weist die Bibliothek auch das Löschen ab. Der selbst verursachte Eingriff in den fremden Bereich bleibt stehen. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) „nicht sicher bestimmbare Änderungen werden abgewiesen“ | [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) · „Geschrieben wird nur, wenn jeder Teil aus Soll und Ist zur Bindung gehört“ | ja, `PRV-CT-107` und `PTC-CT-14` erweitert | Wirkung vor dem Schreiben unbekannt |
| F-2 | HIGH, blockiert | Ändert sich die geltende Fassung neben einer vorgelegten, ist der Stand nicht eindeutig. Ablauf: geltend 5, vorgelegt 6. `blockBinding` erhöht die geltende auf 6; nun tragen zwei verschiedene Stände die 6, auch im unveränderlichen Datensatz je Version. Ebenso offen: Wird die Bindung `BLOCKED`, etwa nach neuer Version des Connectors, greift für sie wieder die alte erneute Vorlage. Dann bestehen zwei Vorlagen, und die alte lässt sich später noch freigeben, sobald ihre Angaben wieder passen. | SPEC-675 Nr. 5 a) und b) | [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) · „`binding.version` ist der höchste vergebene Stand“ | ja, `PRV-CT-109` erweitert | Zwei Stände, ein Zähler |
| F-3 | MEDIUM, blockiert | Vorgelegte Fassung und vorgelegte Nachfolgerin derselben Bindung gelten als überschneidend. Die Ausnahme nennt nur das Paar aus Bindung und Nachfolgerin sowie Fassung und geltende. Liegen beide vor, ist jede Freigabe `BINDING_OVERLAP`. Eine vergessene Vorlage hält so die Ablösung auf. | SPEC-675 Nr. 3 a) und Nr. 7; [ADR-0169](../plan/adr/0169-abloesung-und-stilllegung-einer-zielbindung.md) | [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) · „nicht gegen die geltende derselben Bindung“ | ja, `PRV-CT-109` erweitert | Ausnahme unvollständig |
| F-4 | HIGH, blockiert | Unterscheidet ein Ziel bei Namen nicht nach Groß- und Kleinschreibung, führt die Aussage je Art zu falscher Trennung. Ablauf: Mandant A legt `Prod` vor, Mandant B `prod`. „Verschiedene Namen bezeichnen immer getrennte Bereiche“ macht beide freigebbar, im Ziel ist es derselbe Bereich. Die geforderte kanonische Schreibweise prüft niemand, denn die Bibliothek kennt sie nicht. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c) | [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) · „in dessen kanonischer Schreibweise“ | ja, `PRV-CT-106` erweitert | Verstoß nicht erkennbar |
| F-5 | MEDIUM, blockiert | Die Mutation „Prüfung vor dem Schreiben nimmt allein die Teile des Istzustands“ bleibt grün. Ein Soll außerhalb der Bindung weist schon die Erfassung ab, und die Freigabe lässt keinen Teil mit lebendem Bedarf entfallen. Kein Fall bringt ein solches Soll bis zum Schreibaufruf. Zu „zuletzt gelesene Teile zählen nicht als berührt“ fehlt der Teilfall mit Soll p1 und zuletzt gelesenem p2. | Regel „Zusage ohne Prüfform“ | [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) · Tabelle „Rote Mutationen“ | ja | Mutation bleibt grün |
| F-6 | MEDIUM | Entfällt ein Teil mit `leftParts`, enden Eigentumsbeleg und Löschfreigabe, nicht aber der Stand je Inhalt aus [ADR-0173](../plan/adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md). Kommt der Teil zurück und trägt das Ziel eigene Merkmale, gilt ein früherer Stand weiter: Einst Bestätigtes, das inzwischen fehlt, wird nicht hinzugefügt, sondern nur gemeldet. | SPEC-677 Nr. 7 a) | [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) · „endet der lokale Eigentumsbeleg“ | ja, `PRV-CT-110` erweitert | Nachbarentscheidung nicht nachgezogen |
| F-7 | LOW | Vier kleinere Lücken, siehe Abschnitt B. | — | — | nein | Unscharfer Bezug |

## B. Wortlaut zu den Befunden

**F-1,** SPEC-678 Nr. 1, nach dem Satz zum `partField`:

> Ändert eine Operation, welche Teile eine Ressource betrifft, bestimmt der Connector vor dem Aufruf aus dem Ziel, was
> sie danach betrifft; das gilt für jede Anlage und bei `written = false` für jedes Feld, von dem die Teile
> abhängen. Liegt ein Teil außerhalb von `session.binding.scope.parts`, ist das Ergebnis `REJECTED` mit
> `FIELD_NOT_MANAGED`, ist er nicht bestimmbar, `REJECTED` mit `WRITE_LOCKED`, jeweils ohne Schreibaufruf.

`PTC-CT-14` zusätzlich: „Anlage an einer Gruppe mit p9 und Wechsel von einer Gruppe mit p1 auf eine mit p1 und p9:
`REJECTED`, kein schreibender Zielaufruf“. Rote Mutation: „Der Connector prüft die Teile bei der Anlage nicht“. In den
Konsequenzen bleibt damit allein das genannte Fenster zwischen Lesen und Schreiben.

**F-2,** SPEC-675 Nr. 5 a), anstelle des Satzes „Sie entfällt mit `RETIRED`.“:

> Alle Stände einer Bindung kommen aus einem Zähler: Jede Vorlage und jede Änderung der geltenden Fassung erhält die
> nächste nie vergebene `version`. Verlässt die geltende Fassung `ACTIVE`, entfällt die vorgelegte in derselben
> Transaktion, auditiert; eine Freigabe ihres Stands ist danach `OBJECT_VERSION_CONFLICT`. `replaces.version` nennt den
> Stand der geltenden.

`PRV-CT-109` zusätzlich: „`blockBinding` neben einer Vorlage und Versionssperre nach Neustart neben einer Vorlage: Die
Vorlage ist fort, ihre Freigabe `OBJECT_VERSION_CONFLICT`, keine `version` doppelt.“ Rote Mutation: „Die Vorlage
überdauert die Sperre der geltenden“.

**F-3,** SPEC-675 Nr. 5 a), im Satz zur Überschneidung:

> Bei der Prüfung auf Überschneidung zählt sie wie jede vorgelegte Bindung, nicht gegen die geltende derselben Bindung
> und nicht gegen deren vorgelegte Nachfolgerin (Nr. 7).

Wird eine von beiden freigegeben, scheitert die andere schon heute am geänderten Stand bzw. entfällt mit `RETIRED`.

**F-4,** SPEC-675 Nr. 3 a), nach dem Satz zur Trennung:

> Eine Aussage je Art nennt auch die Form, in der das Ziel Namen dieser Art eindeutig schreibt, etwa allein
> Kleinbuchstaben. Eine Vorlage mit einem Namen in anderer Form ist `SCHEMA_VALIDATION_FAILED`. Kann der Betreiber die
> Form nicht nennen, ist die Aussage unzulässig, und es gelten allein Aussagen für das Paar. Widersprechen sich
> Aussagen, oder führt eine zwei Namen als Aliasse, gilt Überschneidung.

`PRV-CT-106` zusätzlich: „Art mit der Form Kleinbuchstaben, Vorlage mit `Prod`: `SCHEMA_VALIDATION_FAILED`; Aliasse
neben einer Aussage je Art: `BINDING_OVERLAP`“. Rote Mutation: „Die Aussage je Art geht einem Alias vor“.

**F-5,** Tabelle der Mutationen: Die genannte Zeile wird ersetzt durch „Die Erfassung prüft die Teile des Sollzustands
nicht“, rot in `PRV-CT-107` (Bedarf mit p9). Die Prüfung des Solls vor dem Schreiben darf als zweite Sicherung
bleiben. `PRV-CT-110` zusätzlich: „offene Ressource mit Soll p1 und zuletzt gelesenem p2: `BINDING_IN_USE`“.

**F-6,** SPEC-675 Nr. 5 b), in „Entfallender Teil“:

> Mit der Freigabe enden der lokale Eigentumsbeleg jeder Ressource, die einen entfallenen Teil berührt, ihr Stand je
> Inhalt (SPEC-677 Nr. 7) und ihre `RemovalRelease`;

**F-7,** kleinere Ergänzungen:

- `iam`: „Ohne Aussage ist das Verhältnis nicht bestimmbar“ darf bestehende Ziele nicht sperren. Ergänzung in SPEC-675
  Nr. 3 a): „Für zwei Bindungen der Fachdomäne `iam` bleibt es bei der Prüfung nach SPEC-674 Nr. 4 a); zwei Ziele, die
  bisher getrennt waren, bleiben es ohne neue Aussage.“ Der Text meint das, sagt es aber nur mittelbar.
- `leftParts` gilt allein für den Wechsel, mit dem die Teile entfallen. Eine folgende Vorlage beginnt leer.
- Die Sperre `FOR SHARE` nach SPEC-675 Nr. 7 d) muss auch gegen die Freigabe einer Fassung gelten, sonst kann ein
  Bedarf im entfallenden Teil neben der Freigabe entstehen.
- Eine Bindung ohne `partField` bekommt einen zweiten Teil erst nach einer Ablösung, weil die Fassung keine Klasse
  ändert. Das gehört in die Konsequenzen.

## C. Antworten auf die gestellten Fragen

**1, Fassung neben der geltenden.** Zwei Fassungen wirken nicht gleichzeitig: Jeder Schreibaufruf prüft den aktuellen
Stand der Bindung, und die Freigabe tauscht in einer Transaktion. Ein schon gesendeter Aufruf läuft aus und folgt den
Regeln für den unbekannten Ausgang. Eine Freigabe kann eine alte Vorlage treffen, bis F-2 behoben ist. Ein Entzug
bleibt durch eine Vorlage nicht hängen, die Ablösung kann es wegen F-3.

**2, Teile entfernen und prüfen.** „Kein Schreibaufruf, auch kein Entzug“ ist die richtige Folge, auch bei einer
Schutzmaßnahme. [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) lässt keine
Ausnahme von der Verwaltungsgrenze zu, und e) verlangt für die nicht ausführbare Schutzmaßnahme die Meldung. Der Preis
steht offen in den Konsequenzen: Wer im Ziel einen fremden Teil anhängen darf, kann einen Entzug aufhalten. Die
Auswege sind die Bereinigung im Ziel oder eine Fassung mit diesem Teil. Die einzige gefundene Lücke ist F-1. Beim
Entfernen eines Teils gehen Bedarf, offene Aufträge, Sperren und unbekannte Ausgänge vor; das trägt.

**3, Überschneidung.** Ohne Aussage bleibt gesperrt, auch bei verschiedenen Stufen und gegen `iam`. Das ist
konservativ und richtig. Falsch getrennt wird allein im Fall F-4.

**4, `Supersedes` für einen Satz.** Zulässig. Teilweise Ablösungen sind in diesem Repository üblich, auch für denselben
Satz schon in [ADR-0169](../plan/adr/0169-abloesung-und-stilllegung-einer-zielbindung.md). Der Umfang ist richtig: Ziel
und Abgrenzungsprüfung bleiben. Mit der Annahme sollte der Index bei
[ADR-0154](../plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md) „teils abgelöst durch 0169 und
0175“ nennen; der Hinweis auf 0169 fehlt dort schon heute.

**5, Lastenheft.** „Keine Änderung nötig“ trägt. c) verlangt abgegrenzte, nicht zusammenhängende Bereiche; Freigabe,
Abweisung und unvollständiger Bestand folgen aus h) und i). Die Ergänzung in 0.120.0 berührt das nicht.

**6, Fälle, Mutationen, Nachbarn.** Mit F-5 macht jede Mutation ihren Fall rot. Passung: zu 0169 mit F-3, zu 0170 und
0172 ohne Befund, zu 0171 ohne Befund, zu 0173 mit F-6. Eine Ressource mit zu entfernendem Inhalt gilt nach 0173 als
offen und hindert das Entfallen ihres Teils; das passt.

**Gemeinsamer Weg mit 4b.** Die neue Fassung trägt auch für die Konfiguration des Connectors; Wortlaut im
[Nachtrag zu ADR-0174](2026-12-23-adr-0174-punkt-4b-nachtrag.md). Frage 2 an den Operator ist damit mit „ja“
beantwortbar. F-2 und F-3 gelten für beide.

## D. Negativbefunde

- Kein Verstoß gegen die Decken-Regel im Entwurf der Spezifikation.
- Keine neuen Fehlercodes. Die Fallnummern `PRV-CT-106` bis `PRV-CT-111` und `PTC-CT-14` sind frei.
- Bestätigung und Sperre nach SPEC-677 Nr. 6 bleiben schlüssig: Eine Freigabe löscht `confirmedAt`, gesetzte Ursachen
  bleiben.
- Restore: Umfang und Aufträge gehen gemeinsam auf die Sicherung zurück; Erweiterungen bleiben zurückgehalten.

## E. Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 3 (F-1, F-2, F-4) |
| MEDIUM | 3 (F-3, F-5, F-6) |
| LOW | 1 (F-7) |
| INFO | 0 |

**Verdikt:** nicht vorlagereif, bis F-1 bis F-5 eingearbeitet sind. Der gewählte Weg trägt; alle Befunde sind einzelne
Sätze. Danach genügt ein Gegenlesen der geänderten Stellen.

---

## F. Nachtrag 2026-12-23: Gegenlesen der Überarbeitung

**Gegenstand:** `c0b4ee3b9` gegen `1e55dbf80`. F-1 bis F-7 sind eingearbeitet. Ein neuer Befund blockiert.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-8 | MEDIUM, blockiert | Nach einer zurückgezogenen Vorlage lässt sich keine neue Fassung mehr vorlegen. Ablauf: geltend 5, vorgelegt 6. Eine Vorlage mit dem Inhalt der geltenden verwirft die 6. Danach zeigt die Lesesicht nur die 5. Verlangt ist aber der höchste je vergebene Stand, und den zeigt niemand mehr. Jede Vorlage mit 5 ist `OBJECT_VERSION_CONFLICT`. Der Satz stand schon in der ersten Fassung; ich hatte ihn übersehen. | SPEC-675 Nr. 5 a) | [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) · „`binding.version` ist der höchste vergebene Stand“ | ja, `PRV-CT-109` erweitert | Zwei Stände, ein Zähler |
| F-9 | LOW | Drei Unschärfen, siehe unten. | — | — | nein | Unscharfer Bezug |

**F-8,** SPEC-675 Nr. 5 a), statt „`binding.version` ist der höchste vergebene Stand“:

> `binding.version` einer Vorlage nennt den Stand der vorgelegten Fassung, ohne eine solche den der geltenden

`PRV-CT-109` zusätzlich: „Vorlage mit dem Inhalt der geltenden: Die vorgelegte ist fort. Danach eine neue mit dem Stand
der geltenden: gelingt mit einer nie vergebenen `version`.“ Rote Mutation: „Die Vorlage verlangt den höchsten je
vergebenen Stand“.

**F-9,** nicht blockierend:

- SPEC-678 Nr. 1: „Einen Teil, der in keinem gleichen der Bindung steht“ ist unverständlich. Besser: „Einen Teil, der
  keinem Teil der Bindung gleicht,“.
- SPEC-678 Nr. 1, vorletzter Satz: `UPDATE` ändert je nach Feld die Teile oder nicht. Gälte die ganze Operation als
  nicht nachgewiesen, fiele auch ein Entzug über ein anderes Feld aus. Besser: „`CREATE` gilt ohne bestandenen Fall
  `PTC-CT-14` als nicht nachgewiesen (Nr. 2); jede andere Operation weist der Connector nur dann mit `WRITE_LOCKED` ab,
  wenn sie die Teile ändert.“
- `PTC-CT-14` zusätzlich: „Gruppe, deren Teile nicht lesbar sind: `REJECTED` mit `WRITE_LOCKED`, kein schreibender
  Zielaufruf“. Beim Fall mit p9 gehört der Code `FIELD_NOT_MANAGED` dazu.

**Antworten.**

1. Zusätzliche Sätze: SPEC-675 Nr. 3 a) trägt. Eine Aussage gilt nur zwischen Namen der genannten Form, alles andere
   bleibt gesperrt. Nr. 5 a), geschlossene Liste und eigene `version`: richtig, bis auf F-8. Nr. 5 b) für nicht aktive
   Bindungen: richtig, sonst ließe sich die Prüfung über eine gesperrte Bindung umgehen. SPEC-677 Nr. 2 e) ist
   schlüssig. Die drei Sätze in SPEC-678 Nr. 1 sind in der Sache richtig, siehe F-9.
2. Nr. 7 d) schließt die Lücke zwischen Freigabe und gleichzeitigem Bedarf. `leftParts`, die Klarstellung zu `iam` und
   die Grenze ohne `partField` sind ohne Befund.
3. Die Fälle decken die Regeln, jede genannte Mutation wird rot. Es fehlen allein die Ergänzungen aus F-8 und F-9.
4. Die Aussage stimmt: `TargetConnector` und `WriteOutcome` bleiben gleich. Session und Bindung tragen die nötigen
   Angaben, `REJECTED` trägt einen Code, und beide Codes bestehen. `CAPABILITY_MISSING` trifft für `CREATE` zu. Bei
   `UPDATE` kann die Bibliothek nicht wissen, ob ein Feld die Teile ändert; dort weist der Connector ab.

**Verdikt zum Nachtrag:** nicht vorlagereif, bis F-8 eingearbeitet ist. Es ist ein Halbsatz mit Teilfall. Wird er
wörtlich übernommen, ist kein weiteres Gegenlesen nötig.
