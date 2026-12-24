# Review-Report: Zeitgrenze je Zielaufruf für jeden Connector — 2026-12-24

**Review-Art:** Spezifikation — gegen Lastenheft, ADRs, die übrige Spezifikation und den Bestand.

**Gegenstand:** Diff `d538d586e..c6d11fccf` auf `plan-start`, dazu zwei noch nicht eingesetzte Sätze (S-1, S-2). Der
Commit `fc4980628` gehört nicht dazu.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- freigegebener Wortlaut des Architects, Abschnitt 3
- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
- [ADR-0188](../plan/adr/0188-ergebnisse-des-connectors-mit-grund.md),
  [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md)
- SPEC-119 Nr. 3, SPEC-123, SPEC-127, SPEC-135, SPEC-139, SPEC-143, SPEC-145, SPEC-149, SPEC-162 bis SPEC-164,
  SPEC-401 Nr. 4, SPEC-674 Nr. 3 g), SPEC-677 Nr. 1 bis 3 und 9, SPEC-678 Nr. 1 und 2, SPEC-682 Nr. 2
- slice-651 (gebaut), slice-660, slice-678, slice-714

**Vorgehen:** Text und Quelltext gelesen, den Wortlaut maschinell verglichen. Keine Tests gefahren.

---

## Findings

F-1 hält auf: Ein Teil der Zusage hat keine Prüfform. F-2 bis F-4 gehen an den Verfasser oder in den Folge-Slice.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `PTC-CT-28` prüft den Verbindungsaufbau nicht. (a) bis (c) beginnen alle erst nach einer bestehenden Verbindung; ein Connector ohne `TARGET_CONNECT_TIMEOUT` besteht den Fall. Auch „Steht der Ausgang mit dem empfangenen Teil fest, gilt er“ prüft kein Teilfall. | Reviewer-Rolle, Zusage ohne Prüfform; SPEC-678 Nr. 1 | `spec/specification.md` · SPEC-682 Nr. 2, `PTC-CT-28` | ja, am Text | Zusage ohne Prüfform |
| F-2 | LOW | Drei Fälle haben kein Ergebnis: der Verbindungsaufbau für einen schreibenden Aufruf läuft ab, bevor etwas gesendet ist; ein Lesen läuft in `apply` nach einem schreibenden Aufruf ab; ein Aufruf, der weder liest noch schreibt (Sperre, Entwurf, Anmeldung), läuft ab. Meldet ein Connector im ersten Fall `UNKNOWN`, sperrt er die Ressource unnötig. | SPEC-139; SPEC-149; SPEC-677 Nr. 3 und Nr. 9 b) | `spec/specification.md` · SPEC-678 Nr. 1, „Zeitgrenze“ | ja, am Text | Fall ohne festgelegtes Ergebnis |
| F-3 | LOW | Ob der Verbindungsaufbau in `TARGET_REQUEST_TIMEOUT` enthalten ist oder davor liegt, ist offen. SPEC-119 Nr. 3 rechnet mit der Summe. Die Höchstdauer, an der `PTC-CT-28` misst, ist so 30 s oder 35 s. | SPEC-119 Nr. 3 (Fencing) | wie F-2, erster Satz | ja, am Text | Messgrenze nicht bestimmt |
| F-4 | INFO | Weder slice-678 noch slice-660 nennt `PTC-CT-28`, obwohl der Wortlaut beide als Träger vorsieht. | Wortlaut des Architects, „Nächster Schritt“ | slice-678, slice-660 | ja, Suche | Folgestelle nicht nachgezogen |

## Wortlaut zu den Befunden

Der eingesetzte Text gleicht dem freigegebenen. F-1 bis F-3 ändern ihn also und brauchen dieselbe Freigabe wie S-1 und
S-2.

**F-1**, in `PTC-CT-28` nach „ohne zu enden“:

> , (d) schon beim Verbindungsaufbau oder (e) nach dem Teil, mit dem der Ausgang feststeht

Im Orakel nach „(Zeitgrenze)“: „, bei (d) innerhalb von `TARGET_CONNECT_TIMEOUT` und bei (e) mit dem festgestellten
Ausgang“.

**F-2**, ersetzt „Sonst ist das Ergebnis … je mit `CONNECTOR_RETRYABLE`.“:

> Sonst ist der Ausgang eines gesendeten schreibenden Aufrufs unbekannt (`UNKNOWN`). Jeder andere Ablauf, auch der eines
> Verbindungsaufbaus vor dem Senden, ist ein vorübergehender Fehler ohne Zielwirkung: `UNREADABLE` in `read` und `list`,
> `RETRYABLE` in `apply`, soweit dort kein anderer Ausgang vorgeht. Beides trägt `CONNECTOR_RETRYABLE`.

**F-3**, ersetzt den ersten Satz:

> Der Verbindungsaufbau endet innerhalb von `TARGET_CONNECT_TIMEOUT` (SPEC-162), der Zielaufruf danach innerhalb von
> `TARGET_REQUEST_TIMEOUT` (SPEC-163), beides zusammen also innerhalb der Summe.

**F-4:** `PTC-CT-28` in slice-678 (Testkit und Fake-Connector) und slice-660 (Lauf am Keycloak-Connector) eintragen.

## Die beiden vorgelegten Sätze

**S-1**, „Die Summe beider Werte liegt unter `ORDER_LEASE_DURATION`.“ — richtig, aber so nicht einsetzen.

- **Richtig:** SPEC-119 Nr. 3 sendet schreibend nur, solange die Lease noch mindestens die Summe gilt. Erreicht die
  Summe die Lease, geht kein schreibender Aufruf mehr hinaus, auch kein Entzug. Mit den Vorgaben sind es 35 s von 300 s.
- **Ort:** SPEC-164. Dort steht die Lease samt Verweis auf das Fencing; der Satz bindet die Komposition, nicht den
  Connector.
- **Prüfung beim Start:** nötig. Die drei Werte sind nach SPEC-127 Nr. 1 einstellbar, und der Fehler fiele sonst erst
  dadurch auf, dass nichts gesendet wird. Eine Regel dafür gibt es nicht: SPEC-162 bis SPEC-164 nennen keinen
  ungültigen Wert, und `TargetTimeouts` prüft allein „größer null“. Vorbild ist `outageLimit` (SPEC-674 Nr. 3 g)).
- **Prüfform:** ein eigener Vertragsfall, sonst entsteht dieselbe Lücke wie in F-1.

Vorschlag für die Zeile SPEC-164:

> Die Summe aus `TARGET_CONNECT_TIMEOUT` und `TARGET_REQUEST_TIMEOUT` ist kleiner, je Ziel; sonst scheitert die
> Initialisierung mit `INSTALLATION_CONFIGURATION_INVALID` und `ORDER_LEASE_DURATION` in `parameter` (SPEC-428 Nr. 3
> a)).

Dazu die Zeile `INSTALLATION_CONFIGURATION_INVALID` in den Fehlercodes ergänzen und einen Fall `PRV-CT-*` anlegen:
Summe gleich der Lease wird abgewiesen, knapp darunter gelingt die Initialisierung.

**S-2**, „Einen Connector, der die Zeitgrenze nicht einhält, bricht die Bibliothek nicht ab.“ — richtig und am richtigen
Ort, aber ohne die Folge zu knapp. Kein Satz der Spezifikation und des Lastenhefts widerspricht. Der Betreiber muss
wissen, dass auch Entzüge warten. Der Satz nennt eine Grenze und keine Zusage, braucht also keinen Fall. Vorschlag:

> Einen Connector, der die Zeitgrenze nicht einhält, bricht die Bibliothek nicht ab: Solange der Worker die Lease
> verlängert, wartet jeder jüngere Auftrag der Ressource, auch ein Entzug (SPEC-677 Nr. 1 e)).

Offen für slice-660: SPEC-119 Nr. 3 sagt „verlängert sie während der Bearbeitung“, nicht wann. Der Bestand
von `iam` verlängert allein vor einem schreibenden Aufruf; dort läuft die Lease eines hängenden Aufrufs ab, und ein
anderer Worker übernimmt. Bleibt es dabei, ist das Warten begrenzt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Wortlauttreue | Absatz „Zeitgrenze“ zeichengleich; `PTC-CT-28` allein auf die zwei Spalten verteilt |
| SPEC-119 Nr. 3, SPEC-677 | geprüft, ohne Widerspruch; der Text trägt die Annahme des Fencings |
| SPEC-135 | geprüft, ohne Widerspruch; Keycloak ist ausgenommen, die dortige Regel zum Text gilt weiter |
| SPEC-139 und Tabellen zu SCIM, LDAP, Active Directory, Cloud, JDBC | geprüft, ohne Widerspruch; Lücke siehe F-2 |
| Kennung `PTC-CT-28`, Verweise in SPEC-162 und SPEC-163, Historie | geprüft, ohne Befund |
| Gleiche Werte für Connector und Bibliothek | Pflicht der Komposition; im Bestand trägt sie `TargetTimeouts` |
| SPEC-123, SPEC-401 Nr. 4 h) | Klarstellung ohne neuen Inhalt; passt zum Bau von slice-651, Testfall V10 |
| Decken-Regel | keine ADR und kein Slice in der Spezifikation |

Zu SPEC-123: Am `EVALUATE_RULE` ist der spätere Befehl noch nicht ausgewertet, `ProcessStandwahl` nennt dort deshalb
`UNDETERMINED_ATTRIBUTE` und am Befehl `ADDED_IDENTITY`. V10 in `ProcessUndeterminedAttributeTest` erwartet das und
die Folgeinstanz erst am Befehl.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Zusage ohne Prüfform · Fall ohne festgelegtes Ergebnis · Messgrenze nicht bestimmt ·
Folgestelle nicht nachgezogen

## Verdikt

**Merge-blockierend:** ja, allein F-1 und allein für die Zeitgrenze. Die Klarstellung in SPEC-123 und SPEC-401 ist
annehmbar. Mit dem Wortlaut zu F-1 ist auch die Zeitgrenze annehmbar; eine Nachschau ist dann nicht nötig.

**Übergabe:** Die Findings gehen an den Architect, F-4 an den Planner. S-1 und S-2 gehen in der vorgeschlagenen Fassung
an den Menschen, zusammen mit F-1 bis F-3.

## Nachschau vom 2026-12-24

**Gegenstand:** Commit `1bc95404d`, allein die Stellen zu F-1 bis F-3 und ihre Ergänzungen; dazu ein noch nicht
eingesetzter Satz für SPEC-119 Nr. 3 (S-3). Gelesen, nichts ausgeführt.

**Ergebnis zum Commit:** annehmbar, ohne Auflage. F-1 bis F-3 sind behoben.

| Stelle | Ergebnis |
|---|---|
| „sobald etwas davon gesendet sein kann“ | richtig; im Zweifel `UNKNOWN`, passt zu SPEC-139 und SPEC-149 |
| Anmeldung, Sperre, Entwurf, Lesen nach dem Schreiben | richtig; der Vorrang eines anderen Ausgangs bleibt |
| Freigeben und Verwerfen ändern den Ausgang nicht | richtig; ob das Ziel danach frei ist, prüft „der nächste Aufruf gelingt“ |
| Startprüfung in SPEC-164, Fehlercode, `PRV-CT-204` | richtig; Gleichheit wird abgewiesen, 1 ms darunter gelingt |
| `PTC-CT-28` mit (d) und (e) je Art von Aufruf | deckt die Zusage |

### S-3: Verlängern der Lease

> Der Worker verlängert die Lease allein zwischen zwei Aufrufen des Connectors und mit jedem PROCEED, nie während er auf
> eine Antwort des Connectors wartet.

**Ergebnis:** in der Sache richtig, so aber noch nicht einsetzen. Er passt zu SPEC-677 Nr. 1 e) und Nr. 3, zu SPEC-225
Nr. 3 und zu Z-14 in slice-674. Diese Stellen setzen voraus, dass eine Lease während eines Aufrufs ablaufen kann.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Reicht der Rest der Lease vor dem ersten `PROCEED` nicht, ist kein Zähler festgelegt. SPEC-119 Nr. 3 a) zählt allein die abgelaufene Lease. Im Bestand geht der Auftrag sofort fällig nach `RETRYABLE`, ohne Zähler. Braucht ein `apply` vor dem Schreiben regelmäßig mehr als 265 s, beginnt er endlos neu, ohne Quarantäne und Meldung, auch ein Entzug. | SPEC-119 Nr. 3 a); SPEC-677 Nr. 9 b) | `OrderStateMachine.stopped`; `ProvisioningTest`, „ohne Rest der Lease …“ | ja | Fall ohne festgelegtes Ergebnis |
| N-2 | MEDIUM | S-3 hat keine Prüfform. `PRV-CT-05` verlangt sogar „bis zur Antwort“ keinen Aufruf des Entzugs, ohne die Lease als Grenze zu nennen. | Reviewer-Rolle, Zusage ohne Prüfform | SPEC-682 Nr. 1, `PRV-CT-05` | ja, am Text | Zusage ohne Prüfform |
| N-3 | LOW | Mit S-3 stimmt der Satz „Solange der Worker die Lease verlängert, wartet jeder jüngere Auftrag“ nicht mehr zum Fall: Während des hängenden Aufrufs verlängert er sie nicht. | SPEC-677 Nr. 1 e) | SPEC-678 Nr. 1, „bricht die Bibliothek nicht ab“ | ja, am Text | Folgestelle nicht nachgezogen |
| N-4 | INFO | Der Bestand verlängert allein mit `PROCEED`, nicht zwischen `readState` und `apply`. | S-3 | `OrderProcessor.beforeWrite` | ja, Suche nach `renewed` | Bestand weicht vom Zielbild ab |

**Langer regulärer Lauf:** Ja, er kann die Lease verlieren. Zwischen dem Beginn eines `apply` und dem ersten `PROCEED`,
und ebenso zwischen zwei `PROCEED`, stehen mit den Vorgaben 265 s zur Verfügung. Das sind mindestens acht Aufrufe, die
fast die ganze Summe von 35 s brauchen. Geschrieben wird danach nichts, der Schaden ist also allein die Verzögerung. Das
ist hinnehmbar, wenn es nach N-1 zählt und so nach `PROVISIONING_MAX_READ_RETRIES` gemeldet in `QUARANTINED` endet.

**Hängender Aufruf nach Ablauf der Lease:**

- **Vor der Frage an `beforeWrite`:** Die Antwort ist `STOP`, es geht nichts hinaus.
- **Nach `PROCEED`:** Der Aufruf kann noch hinausgehen oder wirken; verhindern kann das niemand. Sein Eintrag steht in
  `calls`, die Frist beginnt mit der Übernahme, frühestens 300 s nach dem `PROCEED`. Bis zu ihrem Ende wartet jede
  Erweiterung, und ein Entzug wird nicht `VERIFIED`. Ohne `lateEffectBound` endet das Warten nicht von selbst.
- **Nach dem Ende der Frist:** Schreibt er erst dann, trägt ihn keine Sperre mehr; ein späteres Lesen zeigt die
  Abweichung. Das setzt einen Connector voraus, der `PTC-CT-28` nicht erfüllt, und gehört als Grenze in den Text.
- **Späte Antwort:** Der Compare-and-Set scheitert, das Ergebnis wird verworfen. Ausgenommen ist allein die gelieferte
  Kennung einer Anlage bei `iam`.

**Wortlaut für SPEC-119 Nr. 3**, ersetzt S-3 (N-1):

> Der Worker verlängert die Lease allein zwischen zwei Aufrufen des Connectors und mit jedem `PROCEED`, solange kein
> anderer den Auftrag übernommen hat; sonst nie, während ein Aufruf des Connectors läuft. Reicht ihr Rest vor dem ersten
> `PROCEED` einer Übernahme nicht für einen schreibenden Aufruf, geht der Auftrag nach `RETRYABLE`, und das zählt wie
> eine abgelaufene Lease ohne schreibenden Aufruf (a)).

**Wortlaut für SPEC-678 Nr. 1** (N-3):

> Einen Connector, der die Zeitgrenze nicht einhält, bricht die Bibliothek nicht ab. Bis die Lease abläuft, wartet jeder
> jüngere Auftrag der Ressource, auch ein Entzug (SPEC-677 Nr. 1 e), für `iam` SPEC-225 Nr. 3); danach übernimmt ein
> anderer Worker, und ein gesendeter Aufruf folgt SPEC-677 Nr. 3. Sendet der Connector erst nach dem Ende der dortigen
> Frist, hält keine Sperre das auf.

**Wortlaut für `PRV-CT-05`** (N-2): „Bis zur Antwort“ wird „Bis zur Antwort, längstens bis zum Ablauf der Lease“. Dazu:

> **Hängender Aufruf,** gestellte Uhr, je für die Beispiel-Fachdomäne und `iam`: Der Fake-Connector
> antwortet nach `PROCEED` nicht. 1 ms vor dem Ende der Lease, gerechnet ab diesem `PROCEED`, übernimmt
> Worker 2 nicht, mit ihrem Ende schon.  Der erste Aufruf kehrt danach zurück und fragt erneut: `STOP`,
> kein Aufruf, sein Ergebnis steht nicht am Auftrag. Eigener Lauf: `read` dauert 200 s, `apply` liest danach
> 200 s: `PROCEED`. Eigener Lauf: `apply` liest je Übernahme 270 s: kein schreibender Aufruf, `readRetries`
> steigt je Übernahme um eins, danach `QUARANTINED` mit `RETRIES_EXHAUSTED`.

**Verdikt der Nachschau:** Der Commit `1bc95404d` ist annehmbar. S-3 ist es in der Fassung oben. N-4 bauen slice-541 für
die Bibliothek und slice-660 für `iam`.
