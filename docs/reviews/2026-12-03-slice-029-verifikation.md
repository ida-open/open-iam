# Verifikation slice-029: Schlüsselwechsel, Vernichtung und Sperre der Pseudonymisierung — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen die DoD (§2), den Plan (§1, §3,
§6), den Review (`docs/reviews/2026-12-03-slice-029.md`, Stand `48d34763`, 1 HIGH, 4 MEDIUM, 3 LOW, 3 INFO) und
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates). Gegenstand sind die
Spec-Commits `96c7ad61`, `3e82af64`, `0916d96d`, `0550aa5a`, `a6eec387`, `509169c7`, die Doku `f7c6790a`, `75076089`,
[ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md)
(`48d34763`, `0916d96d`, `0550aa5a`, `5b25939d`), die Roadmap (`5b25939d`) und der Plan (`3298311a`). Es gibt keinen
Produktcode im Diff.

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Keine Aussage des Reviews ist übernommen: die Bedingung zum
Vernichten ist gegen `SPEC-241` Nr. 2 und Nr. 3, `SPEC-236` Nr. 1 und Nr. 7, `SPEC-484` gelesen und an den Folgen V0,
V1, V2 durchgespielt, die Zählungen mit `grep` und `awk` über `spec/specification.md` nachgezählt, die Straten-Regeln
per `grep` über alle `+`-Zeilen der Spec-Commits geprüft. Ein Sensor-Beleg des Implementers liegt nicht vor (kein Code);
gefahren ist `make docs-check-host` (869 Dateien, 0 Befunde). `make gates` ist nicht gefahren; der Nachweis
`gates-passed.head` im Hauptbaum nennt `22916569`, einen Stand vor diesem Slice.

**Stand:** `origin/main` bei `6adc5ed1` (Arbeitsbaum detached, außerhalb des Repos). Seit `3298311a` hat sich an
`spec/`, `docs/user/` und `docs/plan/adr/` nichts geändert (`git log 3298311a..origin/main` leer), die Prüfung gilt also
für den Stand des Plans. Außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/` und Markdown ändert der
Slice keine Datei; die drei Durchstich-Targets
([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)) sind deshalb nicht
gefordert.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Der Gegenstand trägt. Die Bedingung zum Vernichten ist für V0, V1, V2 und für das Szenario des Reviews
richtig gelesen, `validFrom` steht in der Sicht des Betreibers, die Straten halten, Spezifikation und Anleitung sagen
dasselbe. Der Review ist eingearbeitet: F-1 bis F-5, F-7 bis F-9 und F-11 behoben, F-6 und F-10 nur teilweise bzw.
nicht. Kein HIGH, kein MEDIUM. Offen bleiben, wie geplant, die Annahme der ADRs und die Closure.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 0 | 3 | 3 |

## 1. DoD Zeile für Zeile

Alle Zeilen des Plans stehen auf `[ ]`; die Spalte „Verifiziert“ sagt, ob der Haken gesetzt werden darf.

| # | Zeile (Kurzform) | Verifiziert | Beleg |
|---|---|---|---|
| 1 | Wechsel der Zeile über einen Port lesbar; Spezifikation und Anleitung nennen dieselbe Bedingung | bestätigt | `SPEC-241` Nr. 2 (`sealKeyId?` im Lauf), `SPEC-484` (`PseudonymizationRunView`), `SPEC-252`; `SPEC-241` Nr. 3 (1) bis (3) gleichlautend mit `docs/user/pseudonymisierung.md` Schritt 5 (drei Aufzählungspunkte, Beispiel V0, V1, Sicherungen) |
| 2 | Sperre in der Sperrreihenfolge; Wechsel unter überlappenden Schreibern, solange haltende Transaktionen enden (ohne Frist: Grenze mit Trigger); Pflichtfall auch für den Wiedereintritt | bestätigt als Festlegung, mit L-2 | `SPEC-386` Nr. 6 (Zeile hinter den Objektzeilen, Objektzeilen aufsteigend nach `typeId` und Kennung), `SPEC-236` Nr. 7 e), `SPEC-446` Nr. 3 d), `PERS-CT-09`, `PSEUDO-E2E-021` (e), `SEC-117`; die Grenze steht in §1 „Ausdrücklich NICHT“ und in [ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md) („Was kein Fall prüft“, vierter Trigger) |
| 3 | Ausgang „akzeptiert“ gilt: [ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md), [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) und [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) angenommen | nicht bestätigt, zu Recht offen | alle drei `Proposed` (ADR-Dateien und Index); die Zeile bleibt bis zur Annahme durch den Operator offen, „hingenommen gilt erst mit der Annahme“ steht in Plan §6 und [ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md) Kontext |
| 4 | `make gates` grün | nicht bestätigt | kein Beleg zu diesem Stand (`gates-passed.head` nennt `22916569`); `make docs-check-host` ist grün (0 Befunde). Der Slice ändert nur Markdown unter `docs/` und `spec/` |
| 5 | Review durchgeführt, Report unter `docs/reviews/` | bestätigt | `docs/reviews/2026-12-03-slice-029.md` (Rolle w2, Stand `48d34763`); die Einarbeitung steht in Abschnitt 2 |
| 6 | Doku-Update in `docs/user/` | bestätigt | `docs/user/pseudonymisierung.md` (`f7c6790a`, `0916d96d`, `75076089`) |
| 7 | Closure-Notiz mit Steering-Loop-Lerneintrag | nicht bestätigt | §7 steht auf „offen bis zur Closure“; Closure-Schritt, nicht Gegenstand dieser Verifikation |
| 8 | Beobachtungs-Register fortgeschrieben oder „keine Beobachtung“ in §7 | nicht bestätigt | §7 leer; kein `BEO-*` zu slice-029 angelegt (Closure-Schritt) |
| 9 | Jedes Risiko aus §6 trägt einen Ausgang | nicht bestätigt | Risiko 1 trägt „bei Closure“, das ist keiner der drei Ausgänge; Risiken 2 bis 4 tragen „weiter offen“ mit Träger (Closure-Schritt, siehe I-1) |
| 10 | Die drei Paarungen (Anker · Folge-Slice · Register) | nicht bestätigt | Closure-Schritt |

**Zeilen, die Ungebautes zusagen:** Keine DoD-Zeile sagt zu, was Plan §1 „Ausdrücklich NICHT“ oder §6 als benannt statt
gebaut führt. Geprüft gegen die drei Punkte von §1 (Wechsel binnen einer Frist bei unbegrenzt haltender Transaktion;
Erzwingen der Vernichtung und Sicherungen; die Befunde NS2-M-1 bis M-3) und gegen die Listen der Vorgänger
(`slice-028`: Grenze „Lauf unbegrenzt `PENDING`“, die `SPEC-241` Nr. 2 b) weiter nennt). Die Zeile 2 trägt die Grenze
„ohne Frist“ im Wortlaut; „Wechsel unter Dauerlast“ steht nirgends mehr (`grep Dauerlast` über Plan, Spec und Doku: kein
Treffer). Die Spannung zu §6 („`THR-096` gemindert erst mit dem Adapterbeleg“) steht als L-2.

## 2. Befunde des Reviews, Wortlaut gegen Artefakt

| Review | Gemeldet | Heute | Beleg |
|---|---|---|---|
| F-1 HIGH | Bedingung nur „ungleich V“, gilt auch für Läufe vor dem Schlüssel | behoben | `SPEC-241` Nr. 2 (Zeile wechselt nur auf späteres `validFrom`; ein Lauf mit späterem `sealKeyId` belegt den Wechsel) und Nr. 3 (1) bis (3), Anleitung Schritt 5; Szenario des Reviews („Zeile nennt V1, Läufe aus der V0-Zeit `COMPLETED`“) ist im Wortlaut als Beispiel entschieden: V1 nicht zu vernichten |
| F-2 MEDIUM | Halter hinter wartender ausschließlicher Sperre, Objektzeilen ungeordnet | behoben | `SPEC-446` Nr. 3 d) (Halter erhält erneut, Adapter, der ihn dahinter stellt, erfüllt den Vertrag nicht), `SPEC-236` Nr. 7 e), `SPEC-386` Nr. 6, `PERS-CT-09`, `PSEUDO-E2E-021` (e), `SEC-117` |
| F-3 MEDIUM | `THR-096` gemindert ohne Träger und Beleg der Sperrart | behoben | [ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md) Abschnitt „Beleg des Vorrangs“ und Fitness Function („`PERS-CT-09` mit dem Adapter, den die Persistenz-Zeile der Roadmap trägt“); Roadmap-Zeile `wave-003-persistenz` nennt `PERS-CT-09` und sagt, der Beleg von [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) gelte nur für die Zählersperre; Plan §6, Plan §3 („gemindert, soweit `PERS-CT-09` am Adapter besteht“) |
| F-4 MEDIUM | „akzeptiert“ auf `Proposed`, offener Punkt der Hoch-Bedrohung ohne Träger | behoben | Plan §3 Tabelle „Ausgang je Punkt“ (Zeilen „gilt mit der Annahme“, „weiter offen“), §6, DoD Zeile 3; Roadmap-Zeile `wave-008-release` (Entscheidung des Security Owners zu `THR-095`) |
| F-5 MEDIUM | DoD sagt „unter Dauerlast“ zu | behoben | DoD Zeile 2 nennt die Grenze; kein „Dauerlast“ mehr |
| F-6 LOW | `PSEUDO-E2E-020` ohne Weg in `QUARANTINED`, Aufbau unklar; `-021` ohne Korrelationskennungen | teilweise behoben | (c) nennt Fehlerinjektion des Tresors bis `MAX_RECALC_ATTEMPTS`, Objekte „vor (a) unter V0 angelegt“, `-021` (d) nennt Korrelationskennungen; offen: wer V2 als aktiven führt (L-1) |
| F-7 LOW | Zuordnung zur Hälfte nachgezogen | behoben | Zuordnung [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) nennt `SEC-116`, `SEC-117`, `PERS-CT-09`, `PSEUDO-E2E-001` bis `-021`; DSGVO-Abgleich nennt `THR-095`; [`LH-QA-33`](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e) bis `-021` |
| F-8 LOW | zwei Lesarten der Ausnahme für den Tresor-Fall | behoben | `SPEC-241` Nr. 2 b) („`VAULT`: der Schlüssel der Zeile nach `SPEC-236` Nr. 7“ zählt nicht), Anleitung Schritt 3 („auch nach dem Wechsel der Zeile des Tresors“, `75076089`) |
| F-9 INFO | `Schärft:` weicht vom Diff ab | behoben | `Schärft:` der ADR nennt elf Stellen (`ARC-061`, `SPEC-113`, `-057`, `-236`, `-241`, `-242`, `-252`, `-386`, `-441`, `-446`, `-484`), gleich Plan §3 und den geänderten Abschnitten des Diffs (Abschnitts-Zuordnung per Skript über die `+`-Zeilen); die geänderten Zuordnungen `SPEC-053`, `-250`, `-280` stehen als „nachgezogen“, nicht in `Schärft:`; `96c7ad61` steht in Plan §3 |
| F-10 INFO | kein Nummernblock | nicht behoben | Plan nennt keinen Block; keine Kollision (siehe I-2) |
| F-11 INFO | ADR-Satz „Zeile `THR-096` ist die Erfüllung von (b)“ unlesbar | behoben | ersetzt durch „Die Gegenmaßnahme zu `THR-096` steht in der Spezifikation …, nicht in dieser ADR“ (`5b25939d`); der Satz kommt nicht mehr vor |

### Die Vernichtungsbedingung, durchgespielt

`SPEC-241` Nr. 3 verlangt je `TOKENIZED`-Attribut: (1) ein Lauf `REKEY_VAULT` trägt einen `sealKeyId` mit späterem
`validFrom` als V; (2) jeder Lauf `REKEY_VAULT` mit `sealKeyId` V oder einem früheren `validFrom` ist `COMPLETED`; (3)
jeder Lauf mit dem frühesten `sealKeyId` aus (1) ist `COMPLETED`, keiner offen oder in `QUARANTINED`.

| Zustand | V0 | V1 | V2 |
|---|---|---|---|
| Zeile V0, Läufe aus anderem Anlass unter V0 `COMPLETED` | nicht (kein späterer `sealKeyId`) | nicht | nicht |
| Zeile V1, Läufe des Wechsels (V1) offen oder `QUARANTINED` | nicht (3) | nicht | nicht |
| Zeile V1, alle Läufe mit V0 und V1 `COMPLETED` (das Szenario des Reviews) | ja | **nicht** (kein späterer `sealKeyId`) | nicht |
| Zeile V2, Läufe mit V2 offen | ja | nicht (3) | nicht |
| Zeile V2, Läufe mit V2 `COMPLETED` | ja | ja | nicht |

Die drei Teilbedingungen stimmen: Ein Lauf vor dem Schlüssel (`sealKeyId` V0 bei Zeile V0) belegt weder (1) für V1 noch
V0; der Wechsel-Lauf ist über den frühesten späteren `sealKeyId` in (3) erfasst, weil die Läufe des Wechsels in
derselben Transaktion wie die Zeile entstehen (`SPEC-236` Nr. 7 d)). Ein Lauf mit späterem `sealKeyId` aus anderem
Anlass (Aktivierung eines `MAC`-Schlüssels unter V1) erfüllt (1) für V0 nur zusammen mit dem Wechsel-Lauf, denn (3)
nennt alle Läufe mit diesem `sealKeyId`. `validFrom` steht in `PseudonymKeyState` (`SPEC-236` Nr. 1, `keys(tenantId)`),
also in der Sicht des Betreibers. `PseudonymizationRun` kennt `PENDING`, `RUNNING`, `COMPLETED`, `QUARANTINED`, kein
`DISCARDED`; ein verworfener Lauf, der (2) oder (3) täuschen könnte, besteht nicht. `PSEUDO-E2E-020` (a) bis (g) deckt
V0, V1, V2: (a) V0 nicht, (b) Läufe nennen V1, (c) V0 nicht bei Quarantäne von Y, (d) V0 ja und V1 nicht trotz
abgeschlossener Läufe mit V0 und V1, (e) unverändert, (f) V1 erst nach Läufen mit V2, V2 nie, (g) `PURGE_KEY_FORMS` ohne
`sealKeyId`, danach Rückführung. `SEC-116` führt dieselbe Folge.

## 3. Ausgang je Bedrohung (Modul 4 §Bedrohung, Grenze, Ausgang)

| Bedrohung | Ausgang | Träger gefunden | Urteil |
|---|---|---|---|
| `THR-095`, gemindert | Spec + Fall | `SPEC-241` Nr. 2 und 3, `SPEC-484`, `PSEUDO-E2E-020`, `SEC-116` | bestätigt |
| `THR-095`, Rest „Nicht verhindert“ | akzeptiert, gilt mit Annahme | [ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md) (Warum, Trigger je Zeile, `ARC-061`) | bestätigt, `Proposed` |
| `THR-095`, inhärent Hoch | weiter offen | [ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md) „Stufe und Weg“, Roadmap `wave-008-release` | bestätigt, ehrlich offen (keine Stufe, kein Datum, keine Person gesetzt) |
| `THR-096`, gemindert | Spec + Fall, am Adapter belegt erst mit `PERS-CT-09` | `SPEC-446` Nr. 3 d), `SPEC-236` Nr. 7 e), `SPEC-386` Nr. 6, `PSEUDO-E2E-021`, `SEC-117`; Adapter: Roadmap `wave-003-persistenz` | bestätigt, Träger „Adaptercode“ ehrlich benannt ([ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) belegt nur die Zählersperre) |
| `THR-096`, Rest | akzeptiert, gilt mit Annahme | [ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md) | bestätigt, `Proposed` |

[ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md): Kopf (Status,
Datum, `Bezug:`, `Schärft:`), Kontext aufwärts auf
[`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`LH-QA-12`](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[`LH-RB-12`](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), vier Alternativen (A bis D) je mit
Pro und Contra, Entscheidung, Konsequenzen, Fitness Function mit Make-Targets und „Was kein Fall prüft“, vier Trigger
mit Messgröße. Im ADR-Index (`docs/plan/adr/README.md`) als `Proposed`; `make docs-check-host` löst alle Verweise auf.
`Bezug:` nennt [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) und
[ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md),
beide `Proposed`, und sagt das. Die Hinnahme ist ausdrücklich keine Risikoakzeptanz. Eine `Accepted`-ADR ist nicht
berührt; die Änderungen an
[ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md) in `0916d96d`,
`0550aa5a`, `5b25939d` betreffen eine `Proposed`-ADR. Kein neues Audit-Ereignis und kein neuer `reasonCode` im Diff
(`grep` über die `+`-Zeilen der Spec-Commits: kein Treffer; Alternative C ist verworfen).

## 4. Überschneidung mit slice-028

`96c7ad61` setzt „Ausnahme zu `SPEC-004` b) für diesen Lauf“ in `SPEC-241` Nr. 2 b), an die Stelle, an der `slice-028`
die Rückführung von `attempts` festlegte; `slice-028` §3 nennt die Ausnahme beim Namen („entschieden vom Architect“).
Die beiden Fassungen widersprechen sich nicht: `SPEC-004` b), e), f), h) bleiben, der Zwischenzustand gilt je Zweck
(`MAC`: erfasster aktiver Schlüssel, `VAULT`: Schlüssel der Zeile), ein fehlender gebrauchter Schlüssel geht vor und
zählt. Die Historie trägt die Zeilen beider Slices zweizellig. `slice-028` nennt die Überschneidung in §3 und §8;
`slice-029` nennt `slice-028` nur in §1 (Gegenstand der Befunde NS2-M-1 bis M-3), nicht die Überschneidung (L-3).

## 5. Straten, Historie, Zählungen

- Decken-Regel: `grep` über alle `+`-Zeilen der sechs Spec-Commits nach `ADR-<Ziffer>`, `slice-`, `wave-`, „Welle“ und
  Hash: kein Treffer. `spec/lastenheft.md` und `spec/architecture.md`: in keinem Commit berührt. Die Spezifikation
  präzisiert nur: jede neue Aussage (Feld `sealKeyId`, Vorrang, Zeilenordnung, Fälle) steht unter
  [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) und `SPEC-236`,
  nichts erweitert eine Zusage.
- Historie: sechs neue Zeilen (`3e82af64`: zwei, `0916d96d`, `0550aa5a`, `a6eec387`, `509169c7` je eine,
  dazu die Zeile von `96c7ad61`), alle zweizellig.
- Zählung: `PSEUDO-E2E` 21 Zeilen, fortlaufend `-001` bis `-021`, je drei Zellen; `SEC-116` und `SEC-117` je fünf Zellen
  (wie `SEC-98` bis `SEC-100`); `THR-095`, `THR-096` je sieben Zellen (wie `THR-077`, `THR-078`); `PERS-CT-09` einmal in
  `SPEC-441` Nr. 9 und einmal im Nachweis `SPEC-446` Nr. 6; Reichweite „bis `-021`“ in der Zuordnung von
  [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
  [`LH-QA-33`](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e); `SEC-116`, `SEC-117` in
  `SPEC-242`, `SPEC-053` a), `SPEC-057`.

## 6. Zweitlesen der Commits

- **`3e82af64`** (Spec) — Ein Satz: trägt `sealKeyId` in Lauf, Sicht und Register, den Vorrang der wartenden
  ausschließlichen Sperre und die Zeile in der Sperrreihenfolge ein, mit `THR-095`, `THR-096`, `SEC-116`, `SEC-117`,
  `PSEUDO-E2E-020`, `-021`; stratenrein, aber die Bedingung gilt nur als „ungleich V“ und der Halter fehlt (beides von
  den Folgecommits behoben).
- **`f7c6790a`** (Doku) — Ein Satz: nennt dem Betreiber die Bedingung am Lauf und den Ort von `sealKeyId`, mit dem
  Absatz zu den Sicherungen; gleichlautend zur Spec und mit deren Lücke aus `3e82af64`, die `0916d96d` mit schließt.
- **`0916d96d`** — Ein Satz: macht aus „ungleich V“ eine Bedingung mit Zeit (späteres `validFrom`, Läufe mit V oder
  früher, Läufe des Wechsels), Beispiel V0, V1 und Fall V0, V1, V2; behebt F-1 richtig und zieht Doku und ADR nach.
- **`0550aa5a`** — Ein Satz: der Halter erhält die geteilte Sperre erneut ohne Warten, die Objektzeilen stehen
  aufsteigend vor der Zeile, Fall und Vertragsfall dazu; behebt F-2 ohne neue Verklemmung (die Sperrreihenfolge bleibt
  total).
- **`75076089`** (Doku) — Ein Satz: die Anleitung nennt „den erfassten Schlüssel nicht als aktiven“ statt „den früheren“
  und wiederholt den Zwischenzustand wie `SPEC-241` Nr. 2 b); behebt die Doku-Hälfte von F-8.
- **`a6eec387`** — Ein Satz: `PSEUDO-E2E-020` nennt Fehlerinjektion und Anlage der Objekte, `-021` die
  Korrelationskennungen; macht die Fälle nachspielbar bis auf L-1.
- **`509169c7`** — Ein Satz: die Zuordnung von
[`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und der Abgleich mit DSGVO
Art. 32 führen `SEC-116`, `SEC-117`, `PERS-CT-09`, `THR-095`; behebt F-7.
- **`96c7ad61`** — Ein Satz: nennt die Rückführung von `attempts` beim Lauf `REKEY_VAULT` als Ausnahme zu `SPEC-004` b);
  reine Benennung, keine neue Zusage.
- **`d6cd0e89`** (einziger weiterer Spec-Treffer von `git log --grep=slice-029`) — Ein Satz: der Spec-Review von
  `slice-013`, dessen Körper `slice-029` als Träger der offenen MEDIUM nennt; kein Beitrag von slice-029 zur Spec.

## Findings

| # | Kat. | Pfad · Anker | Befund | verifizierbar |
|---|---|---|---|---|
| L-1 | LOW | `spec/specification.md` · `PSEUDO-E2E-020` (f) | Der Fall lässt offen, welche Instanz V2 als aktiven führt; der Abgleich wechselt die Zeile nur auf den Schlüssel, den seine Sicht als aktiven nennt (`SPEC-236` Nr. 7 d)), und in (a) führt A V1, B V0. Ohne Umstellung auf V2 ist (f) nicht nachspielbar (Rest von F-6) | ja — Lesen von (a) bis (f) |
| L-2 | LOW | `docs/plan/planning/in-progress/slice-029-…md` · DoD Zeile 2, §6 Risiko 4 | Die Zeile sagt „der Wechsel kommt … zustande“ und „ein Pflichtfall prüft es“; §6 führt `THR-096` erst mit dem Adapterbeleg als gemindert und den Vorrang für Zeilensperren als ungemessen. Geliefert ist die Festlegung samt Fall, nicht der Beleg; die Zeile ist mit „festgelegt“ statt „kommt zustande“ ehrlicher | nein |
| L-3 | LOW | `docs/plan/planning/in-progress/slice-029-…md` · §8 | `slice-028` nennt die Überschneidung (`SPEC-241`, `SPEC-236`, Historie-Tabelle) in §3 und §8; `slice-029` nennt `slice-028` nur in §1. Die Überschneidung steht in der anderen Richtung nicht | ja — `grep slice-028` im Plan |
| I-1 | INFO | Plan §6 Risiko 1 | „Bis zur Umsetzung behält der Betreiber jeden alten Tresorschlüssel“ trägt „bei Closure“; die Anleitung nennt jetzt die Bedingung, das Risiko ist mit der Closure als entfallen oder weiter offen zu setzen | nein |
| I-2 | INFO | Plan (F-10 des Reviews) | Kein Nummernblock deklariert (`THR-095`, `THR-096`, `SEC-116`, `SEC-117`, `PSEUDO-E2E-020`, `-021`, [ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md)); Kollision gefunden: keine (`slice-028`: `THR-090` bis `-094`, `SEC-111` bis `-115`, `ADR 0087`) | ja — `grep` der Kennungen |
| I-3 | INFO | Plan §1, DoD Zeile 2 | Der Trigger heißt dort „gemeldete Wartezeit des Abgleichs“; die ADR führt ihn als „ein Betreiber meldet, dass der Wechsel der Zeile wegen lang gehaltener Sperren ausbleibt“. Gleicher Sinn, nicht wortgleich | nein |

## Negativbefunde

| Gesucht | Ergebnis |
|---|---|
| `ADR-<Ziffer>`, `slice-`, `wave-`, „Welle“, Hash in den `+`-Zeilen der Spec-Commits | nicht gefunden |
| Änderung am Lastenheft oder an der Sicht durch slice-029 | nicht gefunden |
| `DISCARDED` oder ein Verwerfen für `PseudonymizationRun` | nicht gefunden |
| neues Audit-Ereignis, neuer `reasonCode` | nicht gefunden |
| Szenario V0, V1, V2, in dem die Bedingung V zu früh freigibt (auch das des Reviews) | nicht gefunden; Folgen in Abschnitt 2 durchgespielt |
| Widerspruch zwischen `SPEC-241` Nr. 2 b) (`slice-028`) und Nr. 3 (`slice-029`), zwischen Spezifikation und Anleitung | nicht gefunden |
| Wort „Dauerlast“ in Plan, Spec, Doku | nicht gefunden |
| DoD-Zeile, die Plan §1 „Ausdrücklich NICHT“ oder eine Grenze eines Vorgängers als Zusage führt | nicht gefunden (L-2 ist eine Spannung zu §6, keine Zusage von §1) |
| Kollision von Kennungen mit dem Nummernblock von `slice-028` oder einem Slice in `open/` | nicht gefunden |
| Datei außerhalb von `docs/`, `spec/`, Markdown im Diff (Durchstich-Beleg nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)) | nicht gefunden; Beleg nicht gefordert |
| Beleg zu `make gates` auf diesem Stand | nicht gefunden |

## Summary

0 HIGH, 0 MEDIUM, 3 LOW, 3 INFO. DoD bestätigt: Zeilen 1, 2 (als Festlegung), 5, 6. Nicht bestätigt: Zeile 3 (zu Recht
offen bis zur Annahme von
[ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md),
[ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
[ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)),
Zeile 4 (kein Beleg zu `make gates`), Zeilen 7 bis 10 (Closure). Die Bedingung zum Vernichten ist für V0, V1, V2
richtig, `validFrom` ist in der Sicht des Betreibers, Straten und Zählungen halten.
