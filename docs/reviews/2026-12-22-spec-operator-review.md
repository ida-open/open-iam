# Review-Report: Handlungen des Betreibers ohne bekannte Person, Spezifikationsentwurf — 2026-12-22

**Review-Art:** Design (Spezifikation und Sicht gegen Lastenheft und ADRs).

**Gegenstand:** `git diff 63c0ec4ae..466fe46b1`, Zweigstand, nicht auf `main`; `spec/specification.md` und eine Zeile in
`spec/architecture.md`

**Skill:** `.harness/skills/reviewer.md` @ Version 13 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext:**

- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h), m),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j), m), n),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k),
  [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h),
[LH-FA-64](../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) d)
- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md),
  [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md)
- `SPEC-241`, `SPEC-309`, `SPEC-339`, `SPEC-348`, `SPEC-357`, `SPEC-365`, `SPEC-388`, `SPEC-402`, `SPEC-406`,
  `SPEC-556`, `SPEC-978`, `SPEC-994`; Plan slice-563

Gelesen, nichts gebaut und kein Test gefahren.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | **Die neue Ausnahme widerspricht einer angenommenen ADR, und keine Folge-ADR löst sie ab.** Eine Prüfung bleibt nach [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 4 nur Ausnahme, wenn jeder Weg, der ihre Grundlage lockert, eine zweite Person braucht, allein verhindert oder einen gelesenen Stand schreibt; „sonst bekommt sie einen Stand“. Die Erklärung zur Eindeutigkeit erfüllt keine der drei Bedingungen, und der Entwurf setzt mit „Für (5) gilt der dort genannte Grund“ das Kriterium außer Kraft. Der Trigger der ADR („eine Prüfung, deren Grund das Kriterium nach 4 nicht trägt“) ist damit eingetreten. Außerdem ändert der Entwurf Nr. 2 a) der ADR (Schreiben beim Verlassen des Konfigurationsteils, `unknown` bei `OPERATION`) und den Grund in [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 5 c) und [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 4 (zwei Personen geben jede Änderung der Genehmigungspflicht frei). Szenario: U gibt als Betreiber die Erklärung ab, und ein Prozess weist U die Rolle ohne Genehmigung zu. Wer nach der ADR baut, legt dafür einen Stand an und weist U ab; wer nach der Spezifikation baut, lässt es zu | [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2 a), Nr. 4; [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 5 c); AGENTS.md §3.5 | `spec/specification.md`, `SPEC-402` Nr. 7 f) (2), (5) und Schlussabsatz, `SPEC-365` Nr. 4 g) | ja, Textvergleich | Festlegung ändert eine ADR ohne Folge-ADR |
| F-2 | LOW | **`changedBy` ohne zugeordnete Identität.** `SPEC-348` Nr. 11 schließt dann allein den Principal aus. Nennt U sein Betriebskonto, das keiner Identität zugeordnet ist, gilt der Urheber als bekannt, und ein Prozess setzt das Merkmal an der Identität von U. Das ist die bestehende Regel und kein Widerspruch, aber die Empfehlung, `changedBy` mitzugeben, führt hier zu weniger Schutz als das Weglassen | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) | `SPEC-357` Nr. 4 | ja, Lesen | Empfehlung ohne ihre Bedingung |
| F-3 | LOW | **Verworfene Aufträge.** Das Entfernen setzt offene Aufträge auf `DISCARDED`, schreibt also Auftragszeilen. Ob das „damit … einen Provisionierungsauftrag schreibt“, sagt Nr. 2 nicht; dieselbe Übergabe wäre dann nach Nr. 2 ein `CAUSES_UNKNOWN`, nach `CAU-E2E-21` d) keines | — | `SPEC-402` Nr. 2, Zeile `OPERATION`; `CAU-E2E-21` d) | ja, Lesen | Bedingung zweideutig |
| F-4 | LOW | **Aufzählung der Metrik nicht nachgezogen.** `SPEC-406` zählt auf, wann `blf.causes.unknown` zählt. Die neue Zählung nach Nr. 7 i) fehlt dort | — | `SPEC-406` | ja, Lesen | Aufzählung unvollständig |
| F-5 | INFO | slice-563 baut die Schutzlage und nennt allein [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2 a). Konfigurationsteil, `unknown` bei `OPERATION` und `CAU-E2E-21` a) bis d) gehören mit der Folge-ADR in seinen Plan | — | Plan slice-563 | ja, Lesen | Plan folgt der Spezifikation |

## Fertiger Wortlaut

**F-1.** Folge-ADR (nächste freie Nummer; 0160 ist auf dem Zweig slice-486 vergeben), Freigabe durch den Operator.
`Supersedes`: [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
teils (Nr. 2 a) und Nr. 4), [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md)
teils (Nr. 5 c), Grund für die Genehmigungspflicht). `Schärft`: `SPEC-402` Nr. 2, 5, 6, 7, `SPEC-365` Nr. 4 g),
`SPEC-357` Nr. 4, `SPEC-388` Nr. 1 b). Entscheidung:

> 1. **Handlung des Betreibers ohne bekannten Principal.** Eine Transaktion mit `OPERATION` ohne bekannten Principal
>    führt `unknown`, wenn sie ihre `causes` in einen Stand, eine Zeile der Outbox, einen Provisionierungs- oder einen
>    Neuberechnungsauftrag schreibt, sonst eine leere Liste. Die Ersatzmenge nach
>    [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2 c)
>    bleibt leer.
> 2. **Ende des Schutzes während eines laufenden Auftrags.** `Protection` schreibt auch die Transaktion, nach der ein
>    Mitglied nicht mehr zum Konfigurationsteil des Beitrags gehört, selbst wenn ein offener Auftrag oder Lauf es noch
>    schützt. Der Abschluss des Auftrags oder Laufs schreibt weiter wie nach
>    [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2 a).
> 3. **Genehmigungspflicht.** Soweit sie aus `approvalRequired`, den `permissions` der Rolle oder der Abbildung folgt,
>    geben zwei Personen ihre Änderung frei; sie bleibt Ausnahme.
> 4. **Erklärung zur Eindeutigkeit.** Sie bleibt Ausnahme, obwohl eine Person sie allein abgibt und sie keinen Stand
>    schreibt. Grund: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) n) lässt sie ohne Freigabe wirken,
>    kein Mandant gibt sie ab, und [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) zählt sie nicht
>    zu den Angaben. Das Kriterium nach
>    [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 4 gilt
>    im Übrigen weiter. **Akzeptierte Grenze:** Wer sie als Betreiber abgibt, kann danach über einen Prozess eine Rolle
>    mit Rechten in diesem Ziel ohne Genehmigung erhalten.
>
> **Alternativen:** (A) wie entschieden. (B) Ein Stand „Erklärungslage“ je Ziel, den jede Zuweisung der Verarbeitung
> liest: schließt die Grenze, braucht einen weiteren Träger und sperrt ohne `changedBy` jede solche Zuweisung, bis
> jemand sie bestätigt, wofür [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) keinen Weg nennt.
> (C) Leere `causes` belassen: Wer den Schutz als Betreiber beendet, gewinnt über einen Prozess.
>
> **Trigger:** Das Lastenheft regelt, ob die Erklärung als Handlung einer auslösenden Person zählt, oder ein weiterer
> Weg des Betreibers lockert eine Prüfung ohne Stand.
>
> **Fitness Function:** `CAU-E2E-21` a) bis d) mit ihren roten Mutationen.

Den Schlusssatz in Nr. 7 f) dazu genauer fassen: „Ausgenommen ist allein die Erklärung des Betreibers nach (5) aus dem
dort genannten Grund.“ Sonst gilt die Befreiung für alles, was unter (5) steht.

**F-2.** `SPEC-357` Nr. 4, letzter Satz: „Die Anwenderdokumentation nennt das und empfiehlt, `changedBy` mitzugeben, und
zwar den Principal, der der Identität der handelnden Person zugeordnet ist; ohne Zuordnung ist allein der Principal
ausgeschlossen (SPEC-348 Nr. 11).“

**F-3.** `SPEC-402` Nr. 2, Zeile `OPERATION`, nach „Neuberechnungsauftrag schreibt“: „(das Verwerfen eines bestehenden
Auftrags zählt nicht, er behält seine `causes`)“.

**F-4.** `SPEC-406`, vor „und je Mandant einmal die Einrichtung“: „je anderer Transaktion der Zeile `OPERATION`, die
`unknown` führt, einmal (SPEC-402 Nr. 7 i)),“.

## Antworten auf die Fragen des Auftrags

**1. Lastenheft.** Es trägt den Kern: [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) nennt das
Ende des Schutzes eines Merkmals unter den Angaben mit nicht feststellbarem Auslöser, und dann kann jede Person
auslösend sein. Die leere Liste war dagegen zu locker. Strenger ist der Entwurf nicht: Betroffen sind allein Prozesse;
Änderungen durch Personen und Läufe einer Quelle bleiben möglich, und ohne geänderten Stand entsteht kein `unknown`.
Weitere Handlungen des Betreibers:

| Handlung | Ergebnis |
|---|---|
| Läufe der Pseudonymisierung (`SPEC-241`) | berühren den Objektzustand nicht, leer ist richtig |
| Zeitzonenwechsel (`SPEC-339` Nr. 2) | schreibt allein die Zone und das Audit; der spätere Übergang führt `dueCauses` |
| Startzustand, Allowlist | kein Stand und kein Auftrag; die Zuordnungen darin sind Commands |
| Notfallentzug (`SPEC-556` Nr. 3) | schreibt Sperre, Ereignis und Audit und verhindert nur; für sein Ereignis gilt die neue Regel der Zeile `OPERATION` |
| Fehlerhafte Vermerke (`SPEC-978`) | Wiederanwenden, stets `unknown` |
| Initialisierung mit geänderten Eingaben eines Merkmals | im Entwurf jetzt `unknown` |
| Erklärung zur Eindeutigkeit | bleibt ohne Stand, siehe 3 |

**2. Schutzende während eines laufenden Auftrags.** Die richtige Person zählt: Wer Abbildung, Ziel oder Konfiguration
ändert oder entfernt, steht sofort in der Schutzlage. „Nur sie“ stimmt nicht ganz: Beim Abschluss kommen die Urheber des
Auftrags dazu, wie bisher nach
[ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md). Das ist enger,
nicht offener. Schützt ein anderes Ziel das Merkmal weiter, wird nichts geschrieben (`CAU-E2E-21` d)).

**3. Grenze bei der Erklärung.** Vor [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h) haltbar: h)
handelt von Beziehungen und Attributen, [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) n) lässt die
Erklärung ausdrücklich ohne Freigabe wirken, und m) zählt sie nicht auf. Es bleibt eine Spannung zum Grundsatz in g),
dass niemand durch eigene Handlung ohne andere eine Rolle gewinnt. Das ist eine benannte Grenze, keine unbemerkte Lücke;
sie gehört dem Operator vorgelegt und in die Anwenderdokumentation. Der neue Satz in (2), nach dem die nächste Abbildung
oder Zuordnung geprüft wird, stimmt mit `SPEC-309` Nr. 8 d) überein.

**4. Folge-ADR.** Ja, siehe F-1.

**5. Bestätigen, wenn alle das Merkmal tragen.** Die Folge stimmt. Trägt jede Person mit den nötigen Rechten eine
Personalnummer, darf niemand bestätigen, und kein Prozess setzt die Nummer mehr, auch nicht, wenn sie später neu
geschützt wird. Von Hand und durch die Personalquelle bleibt sie änderbar. Ausweg heute: zwei Berechtigte ohne
Personalnummer, etwa Externe.

- **Lücke, wenn zwei Träger bestätigen dürften:** klein. Beide gelten danach als Auslösende und gewinnen selbst durch
  keinen Prozess. War eine von ihnen die unbekannte Person, bleibt sie dadurch ebenfalls ausgeschlossen. War es eine
  dritte, kann sie gewinnen; das nimmt m) schon heute hin. Verloren geht allein, dass Unbeteiligte bestätigen: Zwei
  Träger könnten sich mit der dritten Person absprechen, was zwei Personen ohne das Merkmal heute auch könnten. Preis
  für die beiden: Ihre eigene Nummer setzt kein Prozess mehr.
- **Engerer Weg, ohne das Lastenheft zu ändern:** Das Unbekannte gar nicht entstehen lassen. Beendet eine Übergabe den
  Schutz eines Merkmals und fehlt `changedBy`, wird sie abgewiesen. Das ist eine eigene Entscheidung und gehört als
  Alternative in die Folge-ADR.
- **Rest:** Restore mit Löschprotokoll und eine Initialisierung mit geänderten Eingaben haben keine handelnde Person.
  Nur dafür bliebe die Frage an den Operator, ob beim Schutz eines Merkmals zwei verschiedene Personen bestätigen
  dürfen, die es tragen, eine davon Security Officer, beide danach auslösend.
- **Empfehlung:** erst den engeren Weg, dann die Frage zum Rest.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel in Spezifikation, Sicht und Historie | geprüft, ohne Befund |
| Widerspruch zum Lastenheft | geprüft, ohne Befund |
| Zusage ohne Prüfform | geprüft, ohne Befund: `CAU-E2E-21` a) bis d) mit je einer Mutation; die Grenze in (5) ist keine Zusage |
| Bestätigung in `CAU-E2E-21` b) gegen `SPEC-994` Nr. 5 b) | geprüft, ohne Befund: V und F tragen M nicht |
| Ersatzmengen nach `SPEC-402` Nr. 7 h) neben der neuen Regel | geprüft, ohne Befund: dort hat niemand gehandelt |
| `SPEC-388` Nr. 1 b) gegen `SPEC-402` Nr. 5 | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Festlegung ändert eine ADR ohne Folge-ADR · Empfehlung ohne ihre Bedingung · Bedingung
zweideutig · Aufzählung unvollständig · Plan folgt der Spezifikation

## Verdikt

**Mergebereit:** nein, bis die Folge-ADR aus F-1 angenommen ist. Der Inhalt der Spezifikation widerspricht dem
Lastenheft nicht. F-2 bis F-4 blockieren nicht und passen in denselben Durchgang.

**Übergabe:** F-1 bis F-4 an den Architect, F-5 an den Planner, die Grenze aus 3 und die Frage aus 5 an den Operator.
Der Report ersetzt keine Verifikation.

## Nachtrag: Nachschau zu ADR-0161 und Spezifikation — 2026-12-22

**Gegenstand:** `git diff 5f3921c6c..6c1a39ebb`, Zweigstand, nicht auf `main` (73920ee35
[ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md), 6c1a39ebb Spezifikation und Sicht).
Gelesen, nichts gebaut und kein Test gefahren.

**Frühere Befunde:** F-1 bis F-4 sind geschlossen.
[ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) löst
[ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2 a) und Nr.
4 und [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 5 c) im nötigen
Umfang teils ab, und der Schlusssatz in `SPEC-402` Nr. 7 f) ist auf die Erklärung begrenzt. F-5 bleibt für den Planner
offen.

### Neue Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | **`CAU-E2E-21` e) lässt sich so nicht herstellen.** Der Fall verlangt eine neue Schemaversion, „in der die Berechnung E nicht mehr liest“. Was eine Berechnung liest, steht aber in der Regel des Regelpakets, und das ändert allein eine Aktivierung (Ursprung `ACTIVATION`), kein Schema. Szenario: Wer den Fall baut, ändert das Paket; dann stehen Aktivierende und Unterzeichnende als Urheber fest, `unknown` entsteht nicht, und die Regel für die Initialisierung bleibt ungeprüft. Ein Schema beendet den Schutz von E, wenn M nicht mehr `@Calculated` ist | `SPEC-027`, `SPEC-253` Nr. 1 d), `SPEC-461` Nr. 2, `SPEC-463` Nr. 5 | `SPEC-402` Nr. 6, `CAU-E2E-21` e) | ja, Lesen | Prüffall nicht herstellbar |
| N-2 | MEDIUM | **[ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) nennt nicht alle Wege, auf denen die Schutzlage weiter `unknown` bekommt.** Nr. 2 sagt „allein die Initialisierung“ neben dem Löschprotokoll, die Konsequenzen sagen, das Entfernen hinterlasse „keinen unbekannten Urheber mehr“. Aufträge können selbst `unknown` führen, etwa nach dem Anwenden des Einschränkungsprotokolls. Szenario: Ein solcher Auftrag läuft, U entfernt das Ziel mit `changedBy`, der Auftrag wird beim nächsten Compare-and-Set verworfen, und die Schutzlage erhält U und `unknown`. Der Operator entschiede über den Rest auf unvollständiger Grundlage | `SPEC-984` Nr. 4, `SPEC-402` Nr. 2 (Zeile `PROVISIONING`), `SPEC-357` Nr. 4 c), `SPEC-365` Nr. 4 g) | [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 2, Konsequenzen | ja, Lesen | Aufzählung unvollständig |
| N-3 | LOW | **„Ein Entzug wird nicht aufgehalten“ gilt nur im Normalbetrieb.** Nach einem Restore mit `RestoreNotice` gilt kein Stand der Bindungen, bis eine Übergabe gelingt. Wird sie wegen des fehlenden Principals abgewiesen, warten auch Entzüge in den übrigen Zielen. Die Konsequenzen nennen die Ursache, der Kontext behauptet das Gegenteil. Der Betreiber hat zwei Auswege: Principal nennen, oder zuerst ohne das Entfernen übergeben | `SPEC-357` Nr. 3 und Nr. 5 | [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Kontext und Konsequenzen | ja, Lesen | Aussage weiter als die Regel |

### Fertiger Wortlaut

**N-1.** `CAU-E2E-21` e), Anfang bis „steigt um eins“:

> - e) Das Abgleichsmerkmal ist berechnet, und seine Regel liest ein Attribut E, aus dem eine Rolle folgt; nichts
>   anderes schützt E. Eine Initialisierung mit einem Release, das das Merkmal nicht mehr als `@Calculated` deklariert,
>   gelingt; die Schutzlage von E führt `OPERATION` mit `unknown`, es entsteht genau ein `CAUSES_UNKNOWN`, und
>   `blf.causes.unknown` steigt um eins. Danach wird ein Stand des Regelpakets ohne diese Regel aktiviert (SPEC-463 Nr.
>   5); der Prozess steht in einem anderen Paket.

Der Rest ab „Schreibt danach ein Prozess E“ bleibt.

**N-2.** [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 2, letzter Satz:

> Für die Schutzlage bleiben davon die Initialisierung mit geändertem Schema und, wie bisher, das Anwenden des
> Löschprotokolls und das Ende eines Auftrags, der selbst `unknown` führt, wenn seine Abbildung nicht mehr gilt.

Konsequenzen, erster und dritter Punkt:

> - Positiv: Das Entfernen eines Ziels bringt selbst keinen unbekannten Urheber mehr in die Schutzlage.
> - Negativ: Nach einer Initialisierung mit geändertem Schema, nach dem Anwenden des Löschprotokolls und nach dem Ende
>   eines Auftrags mit unbekannten Urhebern, dessen Abbildung nicht mehr gilt, kann die Schutzlage weiter `unknown`
>   führen.

Der Rest des dritten Punkts bleibt.

**N-3.** [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md), Kontext, statt „Ein Entzug
wird nicht aufgehalten, weil das Entfernen im Ziel nichts ändert.“:

> Im laufenden Betrieb hält die Abweisung keinen Entzug auf: Das Entfernen ändert im Ziel nichts, und der übernommene
> Stand gilt weiter. Nach einem Restore warten Entzüge in allen Zielen des Mandanten auf eine gelungene Übergabe; der
> Betreiber nennt den Principal oder übergibt zuerst ohne das Entfernen.

### Antworten

**Abweisung bei jedem Entfernen.** Das Lastenheft lässt sie zu.
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) m) gibt das Entfernen dem Betreiber, verlangt es
ausdrücklich und nennt keine Angabe, die fehlen darf. Freiwillig ist der ändernde Principal nur in
[LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), und dort allein für
die Freigabeschlüssel. Die Regel für jedes Entfernen ist besser als mein Vorschlag, weil sie vorher feststeht. Das
Wiederholen nach einem Restore bleibt ohne neue Bindung möglich, braucht aber den Principal. Eine erneut genannte, schon
wirkungslose Kennung braucht ihn nicht; ein gewöhnlicher Neustart scheitert daran also nicht. Zum Entzug siehe N-3.

**Frage an den Operator.** Ihr Wortlaut steht in keinem Commit; beurteilt ist sie nach dem Auftrag und den Konsequenzen
der ADR. Die Wahl zwischen A und B ist die richtige. Sie braucht drei Ergänzungen:

- Es gibt drei Fälle, nicht zwei (N-2).
- Zwei davon sind selten: Löschprotokoll und Auftrag treffen die Schutzlage nur, wenn allein ein noch offener Auftrag
  mit einer nicht mehr geltenden Abbildung das Merkmal schützt.
- Der Schemafall ist vermeidbar: Wird vor dem Release ein Stand des Regelpakets ohne die Regel aktiviert, endet der
  Schutz durch die Aktivierung, und die Urheber stehen fest. Betroffen ist dort das Attribut, das die Regel las, nicht
  das Merkmal selbst.

Vorschlag für die Frage:

> In seltenen Fällen lässt sich nicht feststellen, wer den Schutz eines Merkmals beendet hat: nach einem Restore, wenn
> Löschungen nachgeholt werden; wenn ein Auftrag mit unbekanntem Auslöser endet, dessen Abbildung nicht mehr gilt; und
> wenn ein neues Release ein berechnetes Merkmal nicht mehr berechnet. Dann setzt kein Prozess das betroffene Merkmal,
> bis zwei Personen bestätigen, die es selbst nicht tragen. Tragen es alle Berechtigten, bleibt es dabei. Personen und
> die führende Quelle setzen es weiter.
>
> - **A, so lassen (empfohlen):** Keine Änderung am Lastenheft. Ausweg: zwei Berechtigte ohne das Merkmal. Der Fall mit
>   dem Release lässt sich vermeiden, wenn vorher die Regel aus dem Regelpaket genommen wird.
> - **B, lockern:** Zwei verschiedene Personen, eine davon Security Officer, dürfen auch bestätigen, wenn sie das
>   Merkmal tragen. Beide gewinnen danach selbst durch keinen Prozess etwas daraus. Es bestätigen dann aber nicht mehr
>   nur Unbeteiligte. Das ändert [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m).

### Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel in Spezifikation und Sicht | geprüft, ohne Befund |
| Fehlercode an allen Stellen (`SPEC-357`, `SPEC-368`, Sicht, `BES-E2E-009`) | geprüft, ohne Befund |
| `CAU-E2E-21` a) bis d) | geprüft, ohne Befund |
| Lesart zu Betriebskonten ohne Identität | geprüft, ohne Befund: benannt, akzeptiert und in der Anwenderdokumentation verlangt |

### Verdikt des Nachtrags

**Vorlagereif:** nein, bis N-1 und N-2 eingearbeitet sind. Beide ändern die Entscheidung nicht. N-3 gehört in denselben
Durchgang, weil die ADR nach der Annahme nicht mehr änderbar ist. Wird der Wortlaut übernommen, ist keine weitere
Nachschau nötig.

**Befunde des Nachtrags:** 0 HIGH, 2 MEDIUM, 1 LOW. N-2 ist dieselbe Klasse wie F-4 (Aufzählung unvollständig). Der
Verfasser prüft deshalb jede Aufzählung der Entstehungen von `unknown` in ADR und Spezifikation, nicht nur diese Stelle.

**Übergabe:** N-1 bis N-3 an den Architect, danach
[ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) und die Frage an den Operator. Mit
der Annahme bekommen die Zeilen zu
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) und
[ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) im ADR-Index den
Vermerk der Teilablösung.

### Gegenlesen von 807b9c1d3 — 2026-12-22

- Vierter Fall (Einschränkungsprotokoll überholt den letzten schützenden Auftrag, `SPEC-984` Nr. 3 und 4, `SPEC-225`
  Nr. 3 b) (1)), Sicht, Betreiberpflicht und Ausweg (`SPEC-461` Nr. 2 a) lässt ein Merkmal ohne Regel zu): stimmen.
- **N-4, MEDIUM:** `SPEC-365` Nr. 4 g) nennt alle Wege, aber „(mit dessen `causes`, …)“ beim Verwerfen lässt weg, wer
  verwirft oder überholt; verwirft U den letzten schützenden Auftrag, fehlte U in der Schutzlage. Wortlaut: „(mit den
  `causes` der Transaktion, auch wenn sie `unknown` tragen: beim Abschluss die des Auftrags, beim Verwerfen auch die der
  Entscheidenden, beim Überholen die der überholenden Änderung)“.
- **Vorlagereif:** ja, die ADR ist nicht betroffen. N-4 vor dem Merge der Spezifikation einarbeiten, ohne Nachschau.
