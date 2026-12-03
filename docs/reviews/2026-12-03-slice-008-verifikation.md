# Verifikation slice-008: Offenlegung über Abweisungen und Wachstum der Installationskette — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6)
und die Quellen, auf die sich
[ADR-0077](../plan/adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md) stützt:
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
[LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b), c), g),
[LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c). Gegenstand sind die
Commits `44eeb28d` (ADR), `957fc61c`, `70b8bd37`, `86539982`, `4d3fdd2e` (Spezifikation), `1adedbb9` (Anwenderdoku),
`ffaf1da7` und `3b849c6c` (Nachbesserung nach dem Review w3).

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Es lag kein Sensor-Beleg des Implementers vor; keine Aussage
einer Commit-Nachricht ist ohne eigenes Lesen übernommen. Gefahren ist `make docs-check-host`. `make gates` und die drei
Durchstiche sind nicht gefahren und nicht verlangt: Der Slice ändert nur Dateien unter `spec/`, `docs/` und Markdown
([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)); die Zeile „`make gates`
grün“ der DoD bleibt damit dem Lauf des Implementers vor dem Handoff überlassen und ist hier nicht bestätigt.

**Stand:** `3b849c6c`, zugleich `origin/main` beim Start. Arbeitsbaum detached, sauber.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Die inhaltlichen Liefer-Punkte (Ausgang je Bedrohung, Register und Negativtests, Anwenderdoku) sind im
Stand
erfüllt; die Quellen der ADR stimmen mit dem Lastenheft überein. Ein MEDIUM: Der Verweis „vorgelegt mit slice-126“ für
die zwei offenen Lastenheft-Klarstellungen löst nicht auf. Offen bleiben die Punkte „ohne zu zählen“ (Gate-Lauf,
Closure,
Annahme der ADR).

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 1 | 2 | 4 |

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung. Kein Kästchen ist gesetzt,
nichts liegt in `done/`.

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | `THR-048` Fehlerkennung und Antwortzeit: Ausgang | akzeptiert, [ADR-0077](../plan/adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md) Tabellenzeile 1 mit Warum und Trigger; Grenze `ARC-082` in `Schärft:`; `Bezug:` trägt [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen), [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation). Die Zusagen stimmen: [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) „eine eigene Fehlerkennung“; [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) b) „mit ihrer Fehlerkennung“, c) „eindeutige Fehlerkennung“; [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) und [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) verlangen die Gleichheit allein für den anderen Mandanten, ADR sagt das (Kontext, Tabelle, Alternative C) | ja |
| (1) | `THR-048` `POSSIBLE` als Erlaubnis | [ADR-0077](../plan/adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md) Zeile 2, `ARC-084`; Trigger „ein Fall im Bestand“ beobachtbar; [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) f) („keine Erlaubnis“) und `SPEC-387` Nr. 2 (`POSSIBLE`, `complete` falsch, `unconsidered`) tragen die Aussage; Pflichtfall `POL-E2E-022` steht in der Policy-E2E-Tabelle gleichlautend | ja |
| (1) | `THR-035` Weitergabe durch berechtigten Abrufer | [ADR-0077](../plan/adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md) Zeile 3, `ARC-080`, Trigger „Lastenheft verlangt Nachweis oder Kennzeichnung“ oder neues Feld mit Begründung/Klartext; `SPEC-313` Nr. 2, 3, 6 tragen „keine Begründungen, kein Klartext, Lesen ist keine Änderung“; „kein Test“ ist ausgewiesen | ja |
| (1) | Wachstum der Kette: offen, Träger `slice-028` | Plan §1 (4. Punkt) und §6 (3. Risiko) nennen Klasse NS2-M-1 und `slice-028`; `open/slice-028-…` liegt, trägt in §1 „Klasse NS2-M-1“ mit `ARC-056`, `ARC-082`, und in der DoD die Zeile „Ausgang je Bedrohung der Klasse … (NS2-M-1)“; Plan nennt die Kette nicht mehr `THR-047` | ja |
| (2) | Register und Negativtests (`SPEC-113`, `SPEC-057`) entsprechen dem Ausgang | `THR-048`: Ausnahmen genannt, Antwortzeit „gleicht das Framework nicht an“, `POSSIBLE` keine Erlaubnis; `THR-035`: „Weitergabe … prüft das Framework nicht“; `SEC-48` (e) prüft `FAILED` für ein nicht lesbares Objekt mit `POLICY_*`, ohne Wert, Regelkennung, Kennung eines anderen; `SEC-34` und `POL-E2E-022` unverändert tragend. `SPEC-126` (siehe unten) | ja |
| (3) | Anwenderdokumentation nennt Pflichten | `autorisierung-einrichten.md` (nur `ALLOW` erlaubt; `POLICY_*` unterscheiden vorhanden von nicht vorhanden; nicht ungeprüft weitergeben) und `zugriffe-verwalten.md` (Nutzung nach Abruf prüft das Framework nicht, `access.report.read` sparsam) decken die Folgepflicht der ADR; Formulierung zu `POSSIBLE`: N-2 | ja, mit N-2 |
| — | `make gates` grün | nicht gefahren; `make docs-check-host` Exit 0: 783 Dateien, 0 Befunde, `linelength` 773 Dateien ohne Befund, `pinsync` grün | teils |
| — | Review durchgeführt | `docs/reviews/2026-12-03-slice-008.md` (w3) liegt; F-1 bis F-6 sind im Stand eingearbeitet (siehe unten); kein Nachreview der Einarbeitung | ja, N-4 |
| — | Doku-Update bei Vertrag | Anwenderdoku und Index (`docs/plan/adr/README.md` führt 0077) | ja |
| — | Closure-Notiz, Beobachtungs-Register, Ausgänge aus §6, drei Paarungen | §7 „Offen.“; alle drei Risiken in §6 tragen „weiter offen“ mit Träger, bis auf N-1 auflösbar | nein (offen) |

## Einarbeitung des Reviews w3

| Befund | Stand `3b849c6c` |
|---|---|
| F-1, F-2 Kette ohne Träger, falsche Kennung | Träger `slice-028`, Klasse NS2-M-1; `THR-047` im Plan nicht mehr genannt |
| F-3 [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g) nicht genannt | ADR Kontext nennt den letzten Satz von g), Gleichheit nur über die Mandantengrenze, Klarstellung beim Operator; Alternative C ohne „folgt dem Lastenheft“ |
| F-4 Klarstellungen nicht im Plan | Plan §6 führt beide als „weiter offen“ (Anker: N-1) |
| F-5 Annahme ohne Fall | Annahme nennt Grenze der Auswertung und Einfluss durch Schreibrecht; Trigger „gezielt auslösen kann“ |
| F-6 `SPEC-126` trägt keine Antwortzeit | Register: „die Antwortzeit gleicht das Framework nicht an“ |
| F-8 Plan-Kopf gegen `Schärft:` | Kopf nennt `SPEC-057`, `-113`, `-126`, `-313`, `-387`, `ARC-080`, `-082`, `-084` |

## Plan gegen Stand

- Plan-Kopf gegen Diff: Die Spezifikation ist in `SPEC-057` (`SEC-48`), `SPEC-113` (`THR-048`, `THR-035`) und `SPEC-126`
  geändert; `SPEC-313` und `SPEC-387` sind genannt, aber nicht geändert (sie tragen die Aussagen schon); `ARC-*` und
  Lastenheft unberührt. `git diff f35cb665 origin/main --stat -- spec/lastenheft.md spec/architecture.md` ist leer.
  §3 nennt vier Dateiarten, alle berührt (`slice-028` durch `18e1b34f`, Vorfahre von `origin/main`).
- Die im Diff seit `f35cb665` zusätzlich stehenden Änderungen der Spezifikation (`THR-025`, `THR-027`, Zeilen zu
  Identitäten und Quellen) gehören anderen Slices und sind nicht Gegenstand.
- „Ausdrücklich NICHT“ (§1): kein Code; `validate`, `evaluate` und das Fehlen eines Katalogeintrags bleiben bei
  [ADR-0009](../plan/adr/0009-zentraler-business-logic-catalog.md)
  und [ADR-0054](../plan/adr/0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md) (beide tragen
  „Hingenommene Bedrohungen“). Keine DoD-Zeile sagt zu, was dort steht; keine Liste „Benannt
  statt gebaut“ im Plan. Die Zeile „Wachstum der Kette bleibt offen“ ist mit der Abgrenzung vereinbar.
- Hashes in §3 „Stand“ (`44eeb28d`, `957fc61c`, `70b8bd37`, `4d3fdd2e`, `86539982`, `1adedbb9`) liegen auf
  `origin/main`.

## Zweite Lesung der vier Spec-Commits und der Zeile aus `3b849c6c`

- `957fc61c` (`SPEC-126`): Der Satz „nie mit einem anderen Code als `ACCESS_DENIED`“ trägt jetzt „außer bei einer
  Entscheidung `FAILED` (unten)“, und der Absatz „Port, Rechte und Ausnahmen“ führt die Ausnahme aus; der Widerspruch zu
  „unterscheidbar“ ist beseitigt. Rest: N-3 (`SPEC-387` Nr. 5).
- `70b8bd37` (`THR-048`): Das Register nennt die Ausnahmen der Gegenmaßnahme (Code unterscheidbar, `POSSIBLE` keine
  Erlaubnis) mit Verweis auf `SPEC-126` und `SPEC-387` Nr. 2; die Zeile trägt das, was beide Abschnitte sagen.
- `86539982` (`SEC-48` (e)): Der Pflichtfall prüft `FAILED` für ein vorhandenes, nicht lesbares Objekt mit
  `POLICY_LIMIT_EXCEEDED` bzw. `POLICY_UNAVAILABLE` ohne Wert und Regelkennung; wie der Zustand erzeugt wird, steht bei
  `SEC-49` (nicht erreichbare Datenhaltung, tiefe Beziehungen), das Orakel stimmt mit `SPEC-382` Nr. 1 b) überein.
- `4d3fdd2e` (`THR-035`): Das Register nennt die Weitergabe durch einen berechtigten Abrufer als Grenze („prüft das
  Framework nicht“); die Zeile verspricht keine Prüfung und lässt `SEC-34` als einzigen Fall.
- `3b849c6c` (Zeile `THR-048`): „im Code unterscheidbar“, „die Antwortzeit gleicht das Framework nicht an“; die Zeile
  verweist für die Antwortzeit nicht mehr auf `SPEC-126`, und ADR und Register stimmen überein.

## Straten, Hard Rules, Länge

- Hinzugefügte Zeilen der Spezifikation seit `f35cb665`: 0 Treffer für `ADR-`, `slice-`, `wave-`; im ganzen `spec/` 0
  Treffer für `ADR-0`, `slice-0`, `wave-0`. Die vier Historie-Zeilen zu diesem Slice tragen zwei Zellen (Datum,
  Änderung) und nennen weder ADR noch Slice noch Hash.
- Lastenheft und Sicht unberührt. ADR verweist aufwärts (`Bezug:`, `Schärft:`); der Verweis auf den Slice steht in der
  Spalte „Verweis“ der Geschichte, wie die Vorlage ihn führt.
- Zeilenlänge: `make docs-check-host` grün, `linelength` ohne Befund.
- `AGENTS.md` §3.1, §3.2, §3.3, §3.6, §3.8 nicht berührt: kein Gate gelockert, keine Suppression, keine Stempel, kein
  Move mit Inhaltsänderung im Diff.

## Befunde

**HIGH:** keine.

**MEDIUM**

- **N-1 Anker „vorgelegt mit slice-126“ löst nicht auf.** Plan §6 (1. und 2. Risiko) trägt als Ausgang „weiter offen“,
  Träger der Operator-Entscheid, „vorgelegt mit `slice-126`“. `open/slice-126-…` führt in Bezug, Berührten Spec-Stellen
  und Liefer-Punkten allein `[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)`,
  `[LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel)`,
  `[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung)` (N-L-2, N-L-3);
  `[LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen)`, `THR-035` und die zwei
  Klarstellungen kommen dort nicht vor (`grep` ohne Treffer), und kein anderer Plan unter `docs/plan/planning/` nennt
  sie. Der Ausgang „weiter offen“ hat damit keinen auffindbaren Träger im Repo;
  [ADR-0077](../plan/adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md) trägt allein den
  Trigger. Kein
  Gate liest das. Fix liegt beim Planner: Klarstellungen als Liefer-Punkte in `slice-126` oder eigener `open/`-Slice,
  oder den Verweis auf die Entscheidung benennen, die im Repo steht. Betrifft die DoD-Zeile „Jedes Risiko aus §6 trägt
  einen Ausgang“ und „Paarungen (Anker · Folge-Slice · Register)“.

**LOW**

- **N-2 Anwenderdoku zu `POSSIBLE`.** `autorisierung-einrichten.md`: „wer nur `complete` liest, hält `POSSIBLE`
  fälschlich für eine Erlaubnis“. `complete` ist bei `POSSIBLE` falsch; wer nur `complete` liest, sieht „unvollständig“.
  Die ADR meint den Aufrufer, der `complete` übergeht (und `outcome` ungleich `DENY` als Erlaubnis liest). Der Satz
  beschreibt den umgekehrten Fehler.
- **N-3 `SPEC-387` Nr. 5 ohne die Ausnahme.** „Ein Objekt …, das der Aufrufer nicht lesen darf, verhält sich in jeder
  Abfrage über andere wie eine nicht vorhandene Kennung … enden mit dem Code, den `SPEC-126` bestimmt“; Nr. 6 lässt
  `POLICY_UNAVAILABLE`/`POLICY_LIMIT_EXCEEDED` je Eintrag zu. Über den Verweis auf `SPEC-126` ist es lesbar, aber der
  Satz sagt „wie nicht vorhanden“ ohne `FAILED`, derselbe Widerspruch wie in `SPEC-126` vor `957fc61c`. Kein Diff in
  `SPEC-387`; `SPEC-387` steht in `Schärft:` der ADR.

**INFO**

- **N-4 Kein Nachreview der Einarbeitung.** Der Report w3 nennt F-1 bis F-6; `ffaf1da7` und `3b849c6c` sind nicht
  gegengelesen (hier nur als zweite Lesung, nicht als Review).
- **N-5 [ADR-0077](../plan/adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md) `Proposed`,
  Register trägt sie schon.** Der Ausgang „akzeptiert“ der drei Bedrohungen gilt nach Modul 4
  mit der Annahme der ADR; die Spezifikation führt die Grenzen schon (Review F-9). Der Plan sagt „Proposed“ offen; die
  Annahme ist Sache des Architects vor `done/`. Die Vorlage trägt den Absatz „Nach `Accepted` …“ am Ende der
  Geschichte; [ADR-0077](../plan/adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md) führt
  ihn nicht ([ADR-0076](../plan/adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) und
  [ADR-0078](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) ebenso,
  [ADR-0078](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) führt ihn).
- **N-6 `Schärft:` gegen geänderte Stellen.**
  [ADR-0077](../plan/adr/0077-hingenommene-offenlegung-ueber-fehlerkennung-possible-und-weitergabe.md) schärft
  `SPEC-313` und `SPEC-387` (nicht geändert) und nennt
  `SPEC-113` und `SPEC-057` (geändert) nicht; der Plan führt alle fünf. Keine Zusage der DoD verlangt Gleichheit.
- **N-7 Plan-Kopf.** „Autor … Datum: 2026-11-29“ und „Verantwortlich … Zweig `slice-008`“ stehen gegen Läufe vom
  2026-12-03 auf `main`; keine Zusage der DoD.

## Grenzen dieser Verifikation

- `make gates` und die Durchstiche nicht gefahren (nur `spec/`, `docs/`, Markdown;
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)). Die
  Gate-Zeile der DoD ist damit nicht bestätigt, nur `make docs-check-host`.
- Die Behauptungen der ADR sind gegen Lastenheft und Spezifikation gelesen, nicht gegen Code (es gibt keinen).
- Das Lastenheft ist nicht neu bewertet; ob `[LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen)` g)
  die Fehlerkennung der Policy meint, ist offen und nicht
  Gegenstand.
