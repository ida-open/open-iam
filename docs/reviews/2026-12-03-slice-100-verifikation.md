# Verifikation slice-100: Lücken am LDAP-Verweisteil nach der Nachverifikation — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6),
[LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) und
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell). Gegenstand sind die neun Commits `4b5a2acb`,
`1e4a1c8c`, `8e1afb97`, `a967fb4a`, `328ca7e1`, `1367a146`, `d1c638f0`, `491d008d`, `d35ce814` und der Plan-Stand
`fcbc4cd1`. Der Verifier ist für die drei Spec-Commits nach dem Review (`d1c638f0`, `491d008d`, `d35ce814`) zugleich
zweiter Leser (Abschnitt „Zweitlesen“).

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Es lag kein Sensor-Beleg des Implementers vor; gefahren ist
`make docs-check-host`. Die Aussagen der Commit-Nachrichten sind gegen den Diff gelesen, nicht übernommen.

**Stand:** `fcbc4cd1`, zugleich `origin/main`. Arbeitsbaum detached, `.harness/state` mit kopierter Werkzeugablage.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Alle Liefer-Punkte, die der Plan zusagt, sind im Stand erfüllt und decken sich mit `SPEC-239` Nr. 2,
`SPEC-453` Nr. 3 und `SPEC-501` Nr. 4 und 7. Offen bleiben die Punkte „ohne zu zählen“: die Antwort auf N-I-2 in der
Closure-Notiz (Beleg liegt noch nicht im Repo), `make gates`, die Gegenlesung nach dem Review, Closure-Notiz und
Ausgänge. Kein Befund über LOW.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 0 | 2 | 3 |

## DoD Zeile für Zeile

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| 1 | `SEC-24` (e) deckt sich mit der Zusage | Wortlaut „`QUARANTINED` mit `MAPPING_VIOLATION`, ohne Zielaufruf, wo kein Entzug in Betracht kommt, sonst nach dessen Entzügen ohne weiteren schreibenden Aufruf, und der Entzug ist im Ziel gelesen“ gegen `SPEC-239` Nr. 2 (Entzüge zuerst, sonst nichts, `MAPPING_VIOLATION`; ohne Entzug vor dem Zielaufruf) und Nr. 2 b) (Entzug durch Lesen verifiziert): deckungsgleich | ja |
| 1 | `PSEUDO-E2E-007` mit gleicher Aussage; Fall mit dem Entzug einer Zuordnung neben der Änderung | Orakel wortgleich zum Zweig von `SEC-24` (e); Aufbau um „je ein Auftrag mit dem Entzug einer Zuordnung neben der Änderung für die Abbildung, die das Attribut nicht nennt, für `DETERMINISTIC` und für die Policy …“ ergänzt; schließt die Lücke M-2 des Reviews. `SEC-24` (e) nennt den Fall im Aufbau („je auch mit einem Entzug neben der Änderung“) | ja |
| 1 | `SPEC-501` Nr. 7 d) und Boundary-Zeile in [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) unverändert, bei `slice-126` | `git diff c84dc5c0 HEAD -- spec/lastenheft.md` leer; Nr. 7 d) im Wortlaut unberührt (Diff trägt Nr. 7 a) allein); `slice-126` liegt in `open/` und nennt [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) | ja |
| 2 | `SEC-83`: nur ein Schlüssel von `referenceSearchBaseDns` / `referenceAccountBaseDns` | Aufbau „auch mit nur einem der beiden Schlüssel“ bei `find` und `remove`; Orakel `CONNECTOR_CONFIGURATION_INVALID` gegen `SPEC-501` Nr. 4 a) („Fehlt einer der beiden …, `CONNECTOR_CONFIGURATION_INVALID`, ohne Verbindung“) | ja |
| 2 | `SEC-83`: Schlüssel in den `settings` der Zielkonfiguration | Aufbau „… in den `settings` der Zielkonfiguration (SPEC-453 Nr. 3)“; Orakel „`CONNECTOR_CONFIGURATION_INVALID` und ohne Wirkung auf die Basen“; `SPEC-453` Nr. 3: Connector weist unbekannten Schlüssel mit diesem Code ab; die beiden Schlüssel stehen dort nicht unter den bekannten von `ldap` | ja (INFO N-1) |
| 2 | `accountRef` beim Entfernen allein nach Namen: `SPEC-501` Nr. 7 a) | Nr. 7 a): „`accountRef` ist der Suchwert von `formerDn` und fehlt ohne ihn“; `valueRef` nennt dann, auf wessen Verweise es sich bezieht, „Form nach `dnAttributes`“; die Form folgt dem folgenden Satz (`ID` bei Attribut aus `dnAttributes`, sonst `NAME`, `SPEC-364` Nr. 5). Gegen Nr. 4 (`dnAttributes` gehört zu `formerDn`, `nameAttributes` zu `formerNames`): Allein nach Namen ist `NAME` der Regelfall, die Form `ID` die Randform; die beiden Sätze widersprechen sich nicht (L-3 des Reviews behoben) | ja (INFO N-2) |
| 2 | `LDAP-E2E-013`: Orakel passt zu Nr. 7 a) | „`accountRef` (mit `formerDn`) … auch allein nach Namen (dann ohne `accountRef`, die Verweise nennt `valueRef`)“, Fixture-Schlüssel über die Schreibweise des Aufrufs; der Aufbau enthält `remove` allein nach Namen mit `includeHeld` | ja |
| 2 | Anwenderdoku `betrieb-rechte-im-ziel.md` Schritt 3 | Schritt 3 verlangt, einen Wert eines Verweisattributs hinzuzufügen, in der eigenen Basis scheitern zu lassen; passt zu `SPEC-501` Nr. 2 (Konto darf Werte entfernen, sonst nichts) | ja |
| 2 | `ziele-und-quellen.md`: `accountRef` nur mit früherem DN | Absatz „Was das Audit nennt“: „`accountRef`, nur wenn der Aufruf den früheren DN nennt; beim Entfernen allein nach Namen nennt `valueRef`, auf wessen Verweise es sich bezieht“; deckt sich mit Nr. 7 a); der Widerspruch L-2 des Reviews ist behoben | ja |
| 3 | N-I-2 beantwortet: Kriterium oder Begründung, dass keines nötig ist | §3 nennt die Entscheidung „kein eigenes Kriterium“ und verweist auf die Closure-Notiz; §7 steht „offen bis zur Closure“, die Begründung, die Anfrage der Freigabe und die Antwort des Architects (2026-12-03) liegen in keinem Artefakt im Repo | nein (offen; L-1) |
| 4 | `make gates` grün | nicht gefahren; die Änderungen liegen allein in `spec/specification.md` und zwei Dateien unter `docs/user/`; `make docs-check-host` Exit 0, 764 Dateien, 0 Befunde, `linelength` ohne Befund | teils |
| 5 | Review, Report unter `docs/reviews/` | `2026-12-03-slice-100.md` (Stand `bc198eb`, 0 HIGH, 2 MEDIUM, 5 LOW) liegt vor. M-1, M-2, L-1, L-2, L-3, L-5 sind im Stand behoben (DoD-Wortlaut, `491d008d`, `d1c638f0`, `1367a146`, `d35ce814`, `slice-126`); L-4 bleibt (siehe N-I-2). Die drei Spec-Commits nach dem Review hat kein Reviewer gelesen: dieser Bericht ist ihre Gegenlesung | ja, mit L-1 |
| 6–10 | Doku-Update, Closure-Notiz mit Lerneintrag, Beobachtungs-Register, Ausgänge aus §6, drei Paarungen | §7 „offen bis zur Closure“; §6 beide Risiken ohne Ausgang außer dem von `slice-126` getragenen (weiter offen) | nein (offen) |

Keine Kästchen gesetzt, nichts nach `done/` bewegt.

## Zweitlesen der Spec-Commits

- **`d1c638f0` (`SEC-24` (e) „ohne Zielaufruf“):** Der Wortlaut ist jetzt der von `PSEUDO-E2E-007` und deckt sich mit
  `SPEC-239` Nr. 2 („kommt für ihn kein Entzug in Betracht … endet er so vor dem Zielaufruf“); L-1 des Reviews ist
  behoben, die Historie-Zeile hat zwei Zellen.
- **`491d008d` (Fall mit Entzug neben einem der drei Verstöße):** Aufbau und Orakel beider Fälle sind gleichlaufend
  (Entzüge zuerst, kein weiterer schreibender Aufruf, Entzug durch Lesen verifiziert, `SPEC-239` Nr. 2 und Nr. 2 b));
  eine Umsetzung, die vor den Entzügen quarantäniert, wird jetzt rot — M-2 ist geschlossen; die Policy-Variante steht
  nur in `PSEUDO-E2E-007`, nicht in `SEC-24` (e), das sie nicht nennt.
- **`d35ce814` (`SPEC-501` Nr. 7 a), Form von `valueRef`):** Die Fassung „Form nach `dnAttributes`“ schließt die Lücke
  L-3 (Randform mit Attribut aus `dnAttributes` ohne `formerDn`) und widerspricht weder Nr. 4 noch `SPEC-364` Nr. 5;
  `LDAP-E2E-013` verlangt die Form nicht mehr eigens, der Gleichheitsvergleich „über die Schreibweise des Aufrufs“
  prüft sie mit.

## Plan gegen Diff

- §3: `spec/specification.md` (`SEC-24`, `SEC-83`, `SPEC-501`, `LDAP-E2E-013`, `PSEUDO-E2E-007`) und
  `betrieb-rechte-im-ziel.md` geändert wie geplant; `spec/lastenheft.md` unverändert (die Zeile gilt nur „wenn Punkt 1
  es verlangt“; das Lastenheft ist Sache von `slice-126`). Dazu `docs/user/ziele-und-quellen.md`, im Kopf und in der
  Tabelle von §3 nicht genannt, im „Stand der Umsetzung“ genannt (L-2).
- „Stand der Umsetzung“ gegen Commits: die genannten Hashes `4b5a2acb`, `1e4a1c8c`, `8e1afb97`, `328ca7e1`, `a967fb4a`
  liegen auf `main` und tragen, was der Plan sagt; die Review-Folgen stehen ohne Hash, jede ist einem der Commits
  `d1c638f0`, `491d008d`, `d35ce814`, `1367a146` zuzuordnen.
- „Ausdrücklich NICHT“ (§1): `SPEC-501` Nr. 9 unverändert, kein Code, keine Prüfung der Schemata gegen die Sperrliste.
  Keine DoD-Zeile sagt zu, was dort steht; die erste Zeile nennt die zwei Lastenheft-Punkte ausdrücklich als Sache von
  `slice-126` (M-1 des Reviews behoben).
- Durchstich-Belege (`make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`) sind nach
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) nicht verlangt: Die neun
  Commits ändern nur `spec/` und `docs/user/`, beide Markdown. `make gates` nicht gefahren, aus demselben Grund.

## Straten, Zeilenlänge, Form

- Hinzugefügte Zeilen in `spec/specification.md` seit `c84dc5c0`: kein `slice-`, `wave-`, `ADR-`, kein Hash; sieben neue
  Historie-Zeilen, alle mit zwei Zellen.
- Hinzugefügte Zeilen ohne Tabellenzeilen: keine über 120 Zeichen; Gate `linelength` grün.
- Commit-Nachrichten der neun Commits tragen `LH-*` und keine `SPEC-*`/`ARC-*`-Kennung (`SEC-`, `PSEUDO-E2E-` und
  `LDAP-E2E-` sind Szenario-Kennungen).
- `make docs-check-host`: Exit 0, `d-check: 764 Datei(en) geprüft, 0 Befund(e)`.

## Befunde

**HIGH, MEDIUM:** keine.

**LOW**

- **L-1 N-I-2 ohne Beleg im Repo.** DoD-Zeile 3 hängt an der Closure-Notiz und an einer Entscheidung des Architects
  vom 2026-12-03; beide liegen nicht im Repo. Der Stand erfüllt die Zeile erst, wenn §7 die Begründung („kein eigenes
  Kriterium“), die Anfrage der Freigabe und die Antwort nennt (AGENTS.md §3.7, Herkunft in ein auflösbares Feld). Der
  Verifier hat die Entscheidung des Architects nicht sehen können und bestätigt allein, dass der Plan sie behauptet.
- **L-2 Kopf und Tabelle von §3 ohne `ziele-und-quellen.md`.** `1367a146` ändert die Anwenderdoku, die weder „Berührte
  Spec-Stellen“ noch die Tabelle in §3 nennt; nur „Stand der Umsetzung“ tut es.

**INFO**

- **N-1 `SEC-83` stützt sich auf eine Ableitung.** `SPEC-453` Nr. 3 nennt `referenceSearchBaseDns` und
  `referenceAccountBaseDns` nicht als unbekannte Schlüssel eines Ziels vom Typ `ldap`; die Ablehnung folgt aus „einen
  unbekannten weist er ab“. Ergebnis stimmt mit Nr. 4 a) überein; der Zeitpunkt der Abweisung ist nicht festgelegt.
- **N-2 Kurzform in Nr. 7 a).** „(Form nach `dnAttributes`)“ ist knapp; die Auflösung steht im folgenden Satz und in
  der Historie-Zeile. Eine Zusage der DoD verlangt nicht mehr.
- **N-3 Offene Nebenpunkte.** `make gates`, Closure-Notiz mit Lerneintrag, Beobachtungs-Register und Ausgänge aus §6
  sind vor `done/` zu liefern; `SPEC-501` Nr. 7 d) und die Boundary-Zeile in
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) bleiben bei `slice-126`
  (Freigabe des Operators).

## Grenzen dieser Verifikation

- `make gates` und die Durchstiche nicht gefahren (nur `docs/` und `spec/`).
- Die Entscheidung des Architects zu N-I-2 ist nicht belegt gesehen (L-1).
- Kein Code des LDAP-Ziels existiert; die Pflichtfälle sind als Wortlaut gelesen, nicht gelaufen.
