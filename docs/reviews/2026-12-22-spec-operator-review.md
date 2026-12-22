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
