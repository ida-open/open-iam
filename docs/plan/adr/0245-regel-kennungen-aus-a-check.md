# ADR-0245: Regel-Kennungen im Befund von `architecture-check` aus a-check

**Status:** Accepted

**Datum:** 2026-12-31

**Autor:** Claude Code (Architect)

**Supersedes:** [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) und
[ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md), bei Annahme allein in den Stellen, die §Umfang der
Ablösung nennt. Alles Übrige gilt unverändert, darunter ein Prüfer ohne Überführungsschritt und „Keine Ausnahme“.

**Bezug:**
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
[ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md)

**Schärft:** [`SPEC-075`](../../../spec/specification.md#spec-075--architecture-rule-record),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag),
[`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

[ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md) nennt als ersten Re-Evaluierungs-Trigger, dass a-check
eines der Issues #13, #17, #18 oder #19 Teil 2 liefert. a-check v0.28.0 liefert #17 (`--format json|junit`) und #18
(`rule_ids`, `id`), v0.29.0 liefert #13 (`exceptions`, `--today`). Der Trigger ist eingetreten; #19 Teil 2 ist weiter
offen.

Heute nennt ein Befund allein den Regelnamen von a-check. Derselbe Name steht für mehrere Regeln dieses Repositories:
`app-impurity` ist eine Technik im Hexagon (`HEX-02`) oder eine Kante zu einem Adapter (`HEX-01`), `lateral-adapter`
ist `HEX-03` oder `HEX-04`, und ein `construct-leak` nennt ein Muster ohne seine Regel. Die Zuordnung steht in der
Sensor-Beschreibung und im Kommentar von `.a-check.yml`, nicht im Befund.
[`SPEC-075`](../../../spec/specification.md#spec-075--architecture-rule-record) verlangt von jedem anderen Werkzeug
eine Regel-ID und nimmt `architecture-check` aus, weil a-check keine kannte.

Gemessen mit v0.29.1 ([`belege/0245/`](belege/0245/README.md)): Mit 19 Einträgen unter `rule_ids` und einem `id` an
jedem der 15 Einträge unter `constructs` und an der Sollform von `blf-model-tests` trägt jeder der 107 Befunde der
Beispiele eine Kennung: 61 die ihrer Regel, 38 die des Falls in SPEC-082, der ihre Regel führt, und 8 allein
`SPEC-076`. Sie widerspricht keiner Regel, die
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures) und
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) zum Fall nennen (Grenzen in
§Konsequenzen). Befunde, Exit und Dauer ändern sich nicht. Eigener Code zur Abbildung ist nicht nötig.

Die Berichte in JSON und JUnit sind eigene Dokumente auf stdout, je Lauf genau eine Form; ein Lauf dauert 6 bis 7 s. Das
JSON hat nicht die Form nach [`SPEC-081`](../../../spec/specification.md#spec-081--ci-gates-und-reports) (`gate`,
`status`, `befunde[]`) und führt weder `commit` noch `artifactDigest`, die
[`SPEC-090`](../../../spec/specification.md#spec-090--abgrenzung-und-abnahme) vom Release-Nachweis verlangt. Einen
Leser hat es heute nicht: `make release-evidence-check` ist nicht gebaut, und das Repository führt keine CI. `jq` ist
kein gepinntes Werkzeug.

## Entscheidung

Wir übernehmen **die Regel-Kennungen und lassen Berichtsform und Ausnahmen, wie sie sind** (Option B). Der Vorsprung vor
Option A ist klein: Das Lastenheft verlangt die Kennung nicht, und wer die Zuordnung sucht, findet sie auch heute. Für B
spricht, dass der Grund für die Ausnahme in SPEC-075 entfallen ist und ein roter Lauf ohne Nachschlagen die Regel nennt,
wo ein Regelname von a-check für mehrere steht. Der Preis ist einmalig ein kleiner Slice, danach eine Kennung je neuem
Muster.

1. **Kennung je Befund (#18).** `.a-check.yml` führt `rule_ids` und ein `id` an jedem Eintrag unter `constructs`; an
   `tech` steht keines, unter `shapes` allein an der Sollform von `blf-model-tests` (`SPEC-076`), weil das Testprojekt
   in der Schicht des Testkits liegt und nicht dazugehört. Jeder Befund trägt genau eine Kennung nach
   [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 3. Die Zeile lautet
   `pfad:zeile: regel: meldung [id=… quelle=… ziel=…]`, wie a-check sie schreibt. Exit-Codes bleiben.
2. **Beispiele.** `erwartet.txt` führt je Zeile zusätzlich die Kennung, und der Lauf vergleicht sie mit. Neue Beispiele
   entstehen nicht: Eine Zuordnung verbietet nichts
   ([ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1).
3. **Berichtsform (#17): nicht übernommen.** Der Bericht bleibt die Textausgabe. Trigger: der Bau von
   `make release-evidence-check` oder ein anderer Lauf, der den Bericht maschinell liest.
4. **Ausnahmen (#13): nicht übernommen.** „Keine Ausnahme“ nach
   [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) bleibt; kein Befund im Bestand braucht eine.
5. **Schlüssel.** Der Aufruf weist die fünf Schlüssel nach
   [`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag) ab und lässt auf oberster Ebene
   allein die dort geführte Liste zu; `rule_ids` kommt mit dieser ADR hinein. Ein weiterer Schlüssel oberster Ebene ist
   eine Änderung der Spezifikation.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts übernehmen | Kein Aufwand, keine Pflege; Datei, Zeile und Import erfüllen das Lastenheft; die Sensor-Beschreibung ordnet die Prüfungen den Regeln zu | Die verletzte Regel steht in der Sensor-Beschreibung und im Kommentar, nicht im Befund; der Sonderfall in SPEC-075 bleibt, obwohl sein Grund entfallen ist |
| **B — Kennungen, Text bleibt (gewählt)** | Der Befund nennt die Regel der Spezifikation; allein Konfiguration, kein eigener Code, keine zusätzliche Laufzeit; die Beispiele prüfen die Zuordnung mit | 35 Angaben mehr in `.a-check.yml`; längere Befundzeile; 8 von 107 Befunden nur grob zugeordnet, 38 mit der Kennung eines Falls |
| C — B und JSON und JUnit von a-check als zusätzliche Dateien | Maschinenlesbarer Bericht ohne eigenen Code | Je Form ein weiterer Lauf von 6 bis 7 s, die Grenze von 3 s aus [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) ist schon überschritten; heute kein Leser |
| D — B, ein Lauf mit JSON, Text und SPEC-081-Form daraus erzeugt | Ein Lauf, eine Form mit den anderen Gates | Der Überführungsschritt kehrt zurück, den [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) abgeschafft hat; `jq` als neues gepinntes Werkzeug |
| E — B und befristete Ausnahmen über `exceptions` | a-check führt Kennung, Owner, Begründung, Genehmigung, Geltungsbereich und Ablauf | Lockerung ohne Fall; dass `reviewIssue` einen offenen Slice nennt, prüft a-check nicht, das bliebe eigener Code |
| F — B, ein Lauf mit JSON als alleinigem Bericht | Kein zusätzlicher Lauf, keine Überführung; alle Felder maschinenlesbar | Nicht die Form nach SPEC-081; ein roter Lauf zeigt statt einer Zeile je Befund ein Dokument von gut tausend Zeilen (Beispiele); die Auswertung der Beispiele bräuchte einen JSON-Leser, also `jq` oder eigenen Code |

## Umfang der Ablösung

| Stelle | Ausgang |
|---|---|
| [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 2, „Die Ausgabe `pfad:zeile: regel: meldung` ist der Bericht“ und „Die Regel ist der Regelname von a-check“ | geschärft durch Nr. 1: dazu Kennung und Schichten |
| ADR-0069 Nr. 4, Befundmenge der Beispiele `pfad:zeile: regel` | geschärft durch Nr. 2: dazu die Kennung |
| ADR-0069 §Konsequenzen, Negativ „Der Bericht ist Text …“, Trigger #17, #18 | Teil Regelname abgelöst durch Nr. 1; Teil Text gilt weiter mit dem Trigger aus Nr. 3 |
| [ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 4, „#13, #17, #18 … nicht geliefert“ | beantwortet durch Nr. 1, 3 und 4; #19 Teil 2 bleibt offen |
| ADR-0074 Nr. 5, „vier Schlüssel“, und §Konsequenzen, „Die Prüfung des Aufrufs nennt vier Schlüssel; ein künftiger Schlüssel … fällt erst im Review auf“ | abgelöst durch Nr. 5; unterhalb der obersten Ebene gilt das Negativ weiter |
| ADR-0074 §Re-Evaluierungs-Trigger, erster Punkt | beantwortet; für #19 Teil 2 gilt er weiter |
| ADR-0074 §Re-Evaluierungs-Trigger, vierter Punkt, „einen neuen Schlüssel von a-check, der etwas aus der Prüfung nimmt“ | für die oberste Ebene beantwortet durch Nr. 5; darunter gilt er weiter |

## Konsequenzen

- Positiv: Wer einen roten Lauf liest, findet die Regel in der Spezifikation ohne Umweg über `.a-check.yml`.
- Negativ, akzeptiert (Build-Dateien): 8 der 14 Befunde `shape-*` tragen allein `SPEC-076`, auch wo eine engere Regel
  gilt (etwa `SPEC-076.e` in Beispiel 14). Typmodule, Testkit und `open-iam-domain` haben je eine Regel für die ganze
  Datei und tragen deren Kennung; in den übrigen Dateien gelten mehrere, und a-check kennt ein `id` je Datei, nicht je
  Anweisung. Die Meldung nennt die Anweisung. Trigger: a-check liefert eine Kennung je Anweisung (Release-Notes beim
  Wechsel des Pins).
- Negativ, akzeptiert (Fall statt Regel): Für `AuditChainStore`, `AuditLog`, den Pseudonym-Schlüssel und die Abgabe an
  einen Thread führt allein der Fall in SPEC-082 die Regel; die Kennung ist `ARCH-NEG-<nn>`. Das sind 5 der 15 Muster
  und 38 der 107 Befunde, 28 davon zu `ARCH-NEG-11`. Eigene Regelbuchstaben unter SPEC-076 höben die Zahl, führten den
  Leser aber über eine Zwischenstelle zum selben Fall.
- Negativ, akzeptiert (Zuordnung ohne Beispiel): Die Einträge für `port-impurity`, für die Build-Datei von
  `open-iam-domain` und die Rückfalleinträge für die Rollen `app` und `port` löst kein Beispiel aus. Ein falscher
  Eintrag dort gibt eine falsche Kennung, keinen anderen Exit.
- `ARCH-NEG-09` steht im Nachweis bei `HEX-01` statt `HEX-05`: Der Import eines IAM-Moduls im Kern verletzt die
  Richtung, nicht den Ort eines Ports.
- Folgepflicht (bei Annahme): Der ADR-Index vermerkt bei
  [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) und
  [ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md) „teils abgelöst“ auch durch diese ADR; die
  Spezifikation bekommt ihre Historie-Zeile.
- Folgepflicht (Umsetzung nach Annahme, ein Slice): `.a-check.yml`, `tools/repo/architecture-check.sh` (Liste der
  Schlüssel), `tools/repo/architecture-fixtures.sh` (Auswertung und Vergleich), `erwartet.txt`,
  `harness/sensors/architecture-check.md`, die Zeilen in `harness/README.md` §Sensors und danach die Stempel aus dem
  Lauf.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Beispiele, ein Lauf | Die Multimenge `pfad:zeile: regel kennung` ist die erwartete. Rot machen sie etwa: der Eintrag `{to: adapter, id: HEX-01}` entfernt (Beispiel 6 trägt `HEX-02`), `{from: driven}` hinter `{from: adapter}` gestellt (Beispiel 9 trägt `HEX-03`), das `id` am Muster der Port-Namen entfernt | `make architecture-fixtures` |
| Schlüsselprobe | `rule_ids` ist zulässig, `cycles: fail` und `exceptions` sind Exit 2 vor dem Start von a-check | `make architecture-check`, `make architecture-fixtures` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der Bau von `make release-evidence-check` beginnt oder ein anderer Lauf den Bericht maschinell liest (Messgröße: der
  Slice-Plan nennt ihn);
- ein Befund eine befristete Ausnahme bräuchte (Messgröße: ein Fall);
- a-check #19 Teil 2 oder eine Kennung je Anweisung einer Build-Datei liefert (Messgröße: Release-Notes beim Wechsel des
  Pins).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-31 | Proposed. Anlass: der erste Re-Evaluierungs-Trigger von [ADR-0074](0074-was-architecture-check-von-a-check-uebernimmt.md) ist mit a-check v0.28.0 und v0.29.0 eingetreten | [`belege/0245/`](belege/0245/README.md) |
| 2027-01-01 | Accepted | Entscheidung des Auftraggebers samt den zugehörigen Spezifikationstexten; Reviews `2026-12-31-adr-0245-review` und `2026-12-31-adr-0245-review-r2` ohne offenen Befund |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
