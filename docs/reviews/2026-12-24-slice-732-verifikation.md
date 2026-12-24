# Verifikation: slice-732, Verbindung nach einer Antwort ohne Text — 2026-12-24

**Review-Art:** Verifikation — geprüft gegen Plan, DoD, Spezifikation und Entscheidungen (Modul 11).

**Gegenstand:** slice-732, Zweig `slice-732`, Basis `d5ec8c876`, in zwei Ständen:

- **Stand A** `a1c456395`: V-1 bis V-6, mit Stempeln, Matrix und Gate-Nachweis.
- **Stand B** `9eac3ed35`: dazu V-7 nach dem Review. Stempel und Matrix sind dort absichtlich noch die von Stand A.

**Rolle:** Verifier · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei.

**Eingangs-Kontext:**

- Pläne von slice-732 und slice-714
- [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel);
  [SPEC-135](../../spec/specification.md#spec-135--fehlerklassen-der-keycloak-admin-api),
  [SPEC-163](../../spec/specification.md#3-defaults-und-konstanten), SPEC-542 Anm. 10 Nr. 5 bis 7
- [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
- Der Review-Bericht lag erst vor, als die Prüfung von Stand A fast fertig war; gelesen für Stand B.

## Ergebnis

Die drei Liefer-Punkte sind erfüllt, auf Stand B durch eigene Läufe des Connectors belegt. Alle nachgespielten
Mutationen sind rot, am erwarteten Fall und auf beiden JDKs. Offen sind die großen Läufe auf dem Stand, der nach `main`
geht (V-A).

## DoD

| Punkt | Ergebnis | Beleg |
|---|---|---|
| Verbindung bleibt | erfüllt | V-1 bis V-3 grün auf A und B, Mutationen rot; Messung unten; das KDoc von `UnneededText` stimmt mit Code und Quelltext der Plattform überein |
| Kein Hänger | erfüllt | V-4 bis V-7 grün auf B, Mutationen rot; Abrissprobe unten ohne Ablauf |
| Tag | erfüllt | der Fall trägt kein `@spec` mehr; SPEC-135 behält seinen Nachweis über V-4, V-7, Z-1, Z-5 und Z-6 |
| Rot vor Grün | erfüllt | eigener Lauf mit `Transport.kt` aus `5ff04b2b3`: V-2 und V-5 rot mit der im Plan genannten Meldung, der Rest grün. Für V-7 auf `3736f70f6` nur gelesen; die Mutation unten zeigt dasselbe für den Ablauf |
| Messung | erfüllt | Tabelle in §7 vollständig; eigene Stichprobe unten |
| Bestand | erfüllt | `umzugsbilanz` auf A und B: 0 bilanzpflichtig, 0 Befunde; alle Klassen `KeycloakTarget*Test` auf B grün |
| Mutationen | erfüllt | §7 nennt je Mutation den roten Fall; eigene unten |
| `make test`, `make contract-test`, `make spec-abdeckung` | A erfüllt, B offen | Stempel auf A gültig (nachgerechnet); Matrix auf A neu erzeugt, bytegleich |
| Integration | A erfüllt, B offen | auf A nennt `stempel.sh check` keine Einheit ohne gültigen Stempel; auf B ist der des Keycloak-Connectors ungültig, wie angekündigt |
| E2E | entfällt | siehe unten |
| `make gates` | A erfüllt, B offen | der Nachweis nennt `a1c456395`, Tree und Hash des Arbeitsbaums stimmten überein |
| Review | erfüllt | Bericht liegt vor, nicht blockierend; F-1 bis F-4 sind auf B eingearbeitet, F-5 verlangt nichts |
| Closure-Notiz, Register, Risiken, Paarungen | offen | Closure-Pflichten |

Kein DoD-Punkt sagt etwas zu, das §1 ausschließt.

**E2E-Auslöser:** keiner, auf A und B. Der Diff nennt fünf Dateien unter `open-iam-connector-keycloak/src/`, die Matrix,
den Plan, den Review-Bericht und Dateien unter `stempel/`. Nichts davon steht in SPEC-542 Anm. 10 Nr. 7.

**Matrix:** Auf A passt sie zu den Tags: SPEC-135 von 29 auf 30 (einer weg, zwei neu), SPEC-163 von 8 auf 9. V-7 bringt
drei weitere Tags zu SPEC-135; nach dem nächsten Lauf sind dort 33 zu erwarten, `main` nicht eingerechnet.

**Kritikalität:** „Kein Hänger“ ist korrektheitskritisch: Ein verlorener Status macht aus einem angenommenen Entzug
einen unbekannten Ausgang oder verwirft ein `Retry-After`. Für V-4 bis V-7 liegen eigene rote Mutationen vor. Die
Wiederverwendung der Verbindung ist unkritisch; sie ändert kein Ergebnis.

## V-7 gegen Plan und Spezifikation

SPEC-135 „Text der Antwort“ lässt mit vollständigen Kopfzeilen den Status gelten, samt `Retry-After`; allein eine 2xx
auf einen lesenden Aufruf und auf die Anforderung eines Tokens braucht ihren Text. `Transport.send` auf B tut das:

- Die Kopfzeilen merkt er sich allein im Zweig ohne gebrauchten Text. Lesend 2xx und Token bleiben beim Ablauf
  `RETRYABLE`.
- Ablauf, Unterbrechung und Abbruch der Verbindung liefern den gemerkten Status; ohne Kopfzeilen gilt der Fehler wie
  bisher. Abbruch des Aufrufs und gesetzte Unterbrechung bleiben.
- Auch ein TLS-Fehler nach den Kopfzeilen folgt damit dem Status statt `TRANSPORT_NOT_SECURED`. Das entspricht SPEC-135.
  Ein eigener Fall fehlt; der Weg ist derselbe wie beim Abbruch.

Die drei Fälle in `TransportTest` decken die Zelle: schreibend 200 und 429, lesend 403 und 200, je mit allen drei Enden.

**V-1 bis V-6 mit dem geänderten Transport:** gelten weiter. `UnneededText` und `announcesText` sind unverändert, der
normale Weg liefert dieselbe Antwort, und bei V-6 fehlen die Kopfzeilen, also bleibt es bei `OUTCOME_UNKNOWN`. Der
eigene Lauf auf B bestätigt es.

## Eigene Mutationen

Wegwerfkopie, je auf JDK 21 und 25, mit gleichem Ergebnis auf beiden. Ohne Mutation sind alle Fälle grün.

| Stand | Zelle | Mutation | Rot |
|---|---|---|---|
| A | V-1 | jede Antwort ohne gebrauchten Text gilt als angekündigt | „eine Antwort ohne Text behält die Verbindung“ (bei 200), „ein Lesen mit 404 ohne Text behält die Verbindung“ |
| A | V-2 | Ergebnis mit den Kopfzeilen fertig (`5ff04b2b3`) | beide Fälle aus `UnneededTextTest` |
| A | V-2 | `onComplete` beendet nicht | der Fall zu V-2, beide Fälle zu V-1 und sechs weitere |
| A | V-3 | jeder Aufruf meldet `Connection: close` an | beide Fälle zur Verbindung, der erste schon bei 204 |
| A | V-4 | wartet auch bei angekündigtem Text | der Fall zu V-4 und vier aus slice-714 |
| A | V-4 | bricht nicht ab | der Fall zu V-4 und „nach einem Entzug ohne Text ist die Verbindung geschlossen …“ |
| A | V-4 | Text in Stücken gilt nicht als angekündigt | allein der Fall zu V-4 |
| A | V-4 | Text bis zum Ende der Verbindung gilt nicht als angekündigt | allein der Fall zu V-4 |
| A | V-5 | `onError` beendet nicht | der Fall zu V-5 |
| A | V-5 | `onError` macht den Ausgang zum Fehler | der Fall zu V-5 |
| A | V-6 | Warten ohne Frist | der Fall zu V-6 und fünf aus slice-714 |
| B | V-7 | der Ablauf verwirft den Status | allein „läuft die Zeitgrenze nach den Kopfzeilen ab, gilt der Status“ |
| B | V-7 | lesend 200 zählt schon mit den Kopfzeilen | alle drei Fälle aus `TransportTest` und sieben aus slice-714 |

Gebündelt liefen „wartet“ mit „macht zum Fehler“ und „bricht nicht ab“ mit „`onError` beendet nicht“; die roten Fälle
sind je eindeutig zuzuordnen, weil V-5 allein am Empfänger läuft. Die übrigen fünf Mutationen zu V-7 aus §7 sind nur
gelesen.

## Eigene Messung

1200 `DELETE` nacheinander über `Transport.send` gegen einen HTTPS-Server auf `127.0.0.1`; gezählt ist jeder Wechsel des
Client-Ports nach der ersten Verbindung. Auf dem Rechner liefen fremde Builds.

| Antwort | Last | JDK | `5ff04b2b3` | A | B |
|---|---|---|---|---|---|
| 200, Länge 0 | 40 Threads | 21 | 1180 | 0 | 0 |
| 200, Länge 0 | 40 Threads | 25 | 1192 | 0 | 0 |
| 200, Länge 0 | keine eigene | 21 | 1156 | 0 | 0 |
| 200, Länge 0 | keine eigene | 25 | 1194 | 0 | 0 |
| 204 | 40 Threads | 21 und 25 | 0 | 0 | 0 |

Das bestätigt §7. Ohne eigene Last nennt §7 für JDK 21 vorher 0 statt 1156; dieser Wert hängt an der Fremdlast.

**Abrissprobe:** Der Server schließt direkt nach 200 mit Länge 0, mit und ohne `Connection: close`, geordnet, ohne
TLS-Abschluss und mit Reset; je Stand 7200 Aufrufe mit einer Frist von 3 s. Auf `5ff04b2b3`, A und B lief keiner in die
Frist. Mit `Connection: close` und ohne Reset waren alle angenommen. In den übrigen Läufen endete ein Teil sofort mit
`OUTCOME_UNKNOWN`, vor und nach der Korrektur in ähnlicher Zahl; auf B kann das nach dem Code nur ohne vollständige
Kopfzeilen vorkommen.

**Reihenfolge der Plattform:** In den Quellen von JDK 21.0.13.1 und 25.0.5.1 ruft der Zweig für die Länge 0 zuerst die
Rückgabe der Verbindung, dann `onComplete`. Die Kopplung im KDoc stimmt für beide.

## Findings

### V-A — Pflicht vor der Closure — Belege gelten noch für Stand A

**Quelle:** DoD „`make test` …“, „Integration“, „`make gates`“; SPEC-542 Anm. 10 Nr. 6 a).

`Transport.kt` und Testquellen haben sich nach den Läufen geändert. Stempel, Matrix und Gate-Nachweis tragen Stand B
nicht. Das ist angekündigt und kein Fehler des Baus. `main` ist seit der Basis weitergelaufen; ein Probe-Merge hat genau
einen Konflikt, in `docs/developer/spec-abdeckung.md`. Die Datei wird neu erzeugt, nicht von Hand aufgelöst.

### V-B — INFO — Zustandsraum nennt lesend 2xx nicht

**Stelle:** Plan §3, Zustandsraum, Achse „Aufruf“.

Die Achse nennt „schreibend“ und „lesend mit einem anderen Status als 2xx“. V-7 prüft auch lesend 200. Bei der Closure
„lesend mit 2xx (V-7)“ ergänzen.

## Rest für die Closure

1. `main` in den Zweig holen, dann `make test`, `make contract-test`, `make integration-test` und
   `make spec-abdeckung`; Stempel und Matrix committen, danach `make gates`.
2. Bestätigen, dass `make stempel-check` dort keine Einheit ohne gültigen Stempel nennt; das braucht kein Docker.
3. §7: Zeile „Läufe“ auf den neuen Stand, Closure-Notiz mit Lerneintrag, Register nach §2, V-B.
4. §6: Das Risiko zur Reihenfolge der Plattform bekommt einen Ausgang. Es ist nicht eingetreten; die Kopplung steht im
   KDoc, und ein neues JDK kann sie weiter ändern.

E2E bleiben ohne Lauf, solange kein Auslöser hinzukommt.

## Verdikt

**Bestätigt**, mit der Pflicht aus V-A. Eine neue Verifikationsrunde braucht es nicht, wenn nach Stand B allein der
Merge von `main`, Stempel, Matrix und Dokumentation hinzukommen; dann genügt Punkt 2 oben.

## Nachtrag: Gegenstelle ohne TLS — 2026-12-24

**Gegenstand:** Stand C `3d01133f2`, hier allein der dritte Liefer-Punkt mit V-8 bis V-10. Die Korrektur steht in
`cbc468235`, die Fälle in `2d254ecc5`. Danach ändert sich unter dem Connector allein KDoc in `KeycloakTarget.kt`.

**Rolle:** Verifier · **Modell:** claude-opus-5-6

**Eingang:** Plan §1 bis §3, §6 und §7; die Nachschau dazu;
[SPEC-141](../../spec/specification.md#spec-141--zugangsdaten-transportabsicherung-und-redaction) Nr. 3 b),
[SPEC-135](../../spec/specification.md#spec-135--fehlerklassen-der-keycloak-admin-api),
[LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) Negative; Quelltext der JDKs 21.0.13.1
und 25.0.5.1.

### Dritter Liefer-Punkt: erfüllt

| Zusage | Ergebnis | Beleg |
|---|---|---|
| In HTTP ohne TLS: `TRANSPORT_NOT_SECURED`, verpackt oder nicht, lesend und schreibend | erfüllt | V-8 mit beiden Formen; Bestand in `KeycloakTargetTest`; Stichprobe unten |
| Ein Abbruch, nach dem die Anfrage gesendet sein kann, behält seine Klasse | erfüllt | V-9; `WITHOUT_TLS` zählt allein an der direkten Ursache einer `IOException` |
| Die Meldung kommt nur vor dem ersten gültigen TLS-Satz | erfüllt | V-10; in `SSLEngineInputRecord` beider JDKs steht der Wurf nur im Zweig ohne `formatVerified`, und nichts setzt das Feld zurück |
| V-8 bis V-10 grün, Mutationen rot | erfüllt | Tabelle unten |
| Lastmessung ohne `RETRYABLE` | erfüllt | Urteil unten |

- **SPEC-141 Nr. 3 b) und [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) Negative:**
  Der Auftrag endet dauerhaft, und keine Anfrage geht hinaus; der Bestandsfall zählt am Server null Aufrufe.
- **SPEC-135:** Andere verpackte TLS-Fehler und Abbrüche ohne TLS-Fehler sind lesend `RETRYABLE` und schreibend
  `OUTCOME_UNKNOWN`. Ein TLS-Fehler im Text einer lesenden 200 bleibt vorübergehend.
- **Grenze:** Für andere verpackte Fehler des TLS-Aufbaus ist SPEC-141 Nr. 3 b) weiter nicht erfüllt. Das war schon vor
  dem Slice so, §1 nimmt es ausdrücklich aus, und slice-717 trägt es in DoD, Zelle TA-13 und §6. Die DoD hier sagt
  nichts davon zu.

**Kritikalität:** sicherheitskritisch, weil der Punkt eine Vertrauensgrenze betrifft. Eine falsche Einordnung in die
Gegenrichtung verdeckte einen unbekannten Ausgang eines Entzugs. Für beide Richtungen liegen eigene rote Mutationen vor.

### Eigene Mutationen

Wegwerfkopie von Stand C, `TransportTest` je auf JDK 21.0.13.1 und 25.0.5.1, gleiches Ergebnis auf beiden. Unverändert
sind alle sieben Fälle grün, ebenso die 24 aus `KeycloakTargetTest`.

| Mutation | Rot |
|---|---|
| nur die äußere Ausnahme | allein der Fall zu V-8, an der verpackten Form |
| `SSLException` in der ganzen Ursachenkette | „ein anderer verpackter TLS-Fehler …“ und „ein TLS-Fehler im Text einer lesenden 200 …“ |
| jede `SSLException` als direkte Ursache | dieselben zwei |
| anderer Text in `WITHOUT_TLS` | „allein als erste Antwort meldet die Plattform Klartext …“ und der Fall zu V-8 |

Das deckt sich mit §7.

### Lastmessung: trägt

Die Angaben in §7 nennen Commit, Aufbau, Last, Zahl der Aufrufe und Ergebnis. Vorher waren es 2 bis 6 falsche Ausgänge
in 17500 bis 20600 Aufrufen. Bei so seltenen Fehlern belegte eine Null allein wenig. Tragend ist der Zähler am neuen
Zweig: Die verpackte Form trat viermal auf und endete jedes Mal richtig.

Eigene Stichprobe auf Stand C, 30 s je JDK, 40 rechnende Threads, `Transport.send` abwechselnd lesend und schreibend
gegen den `HttpServer` der JDK; die verpackte Form ist am `HttpClient` gezählt:

| JDK | Aufrufe | davon verpackt | `TRANSPORT_NOT_SECURED` | anderer Ausgang |
|---|---|---|---|---|
| 21 | 10580 | 1 | 10580 | 0 |
| 25 | 9893 | 1 | 9893 | 0 |

Beide verpackten Fehler sind also echt aufgetreten und richtig eingeordnet.

### Läufe und Stempel

V-A ist für den Zweig erledigt: Der Gate-Nachweis nennt `3395f90ef`, und bis Stand C ändern sich allein Dateien unter
`docs/`. `stempel.sh check` endet auf Stand C mit Exit 0 und nennt keine Einheit ohne gültigen Stempel. V-B ist
eingearbeitet. Der Diff hat weiter keinen E2E-Auslöser.

### Verdikt

**Bestätigt**, ohne neuen Befund. Der dritte Liefer-Punkt, „Mutationen aus §3“ und „Review und Verifikation“ können
abgehakt werden; der Absatz „Offen vor `done/`“ in §7 ist damit erledigt. Es bleibt `make gates` auf `main` nach dem
Merge.
