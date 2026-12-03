# Verifikations-Report: slice-009 — 2026-12-03

**Art:** Verifikation (Modul 11): Bauen wir es richtig? DoD, Entscheidungs-Konformität und Plan gegen Diff. Es gibt
keinen Produktcode im Diff; das Review (`docs/reviews/2026-12-03-slice-009.md`) ist nicht wiederholt, seine Befunde
F-1 bis F-5 sind nachgeprüft (Abschnitt 3).

**Stand:** `origin/main` bei `0335da1d`, Arbeitsbaum `../open-iam-ver009` (detached). Gelesen sind der Plan
(`docs/plan/planning/in-progress/slice-009-missbrauchswege-identitaeten-und-quellen.md`), die zwölf Commits der
Anfrage mit ihrem Diff, `SPEC-057`, `SPEC-224` bis `SPEC-228`, `SPEC-239`, `SPEC-348`, `SPEC-356`, `SPEC-361`,
`SPEC-364`, `SPEC-365`, `SPEC-408`, die Zeilen `SEC-03`, `SEC-20`, `SEC-22`, `SEC-24`, `SEC-43`, `SEC-61`,
`GOV-E2E-021`, [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k),
[`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen), die Kopfzeilen und
Tabellen der drei ADRs, `spec/architecture.md` (`ARC-059`, `ARC-061`,
`ARC-089`, `ARC-093`, `ARC-095`,
`ARC-096`) und `harness/conventions/MR-004-bedrohungsregister.md`.

**Sensor, selbst gefahren:** `make docs-check-host` im Arbeitsbaum: `d-check: 789 Datei(en) geprüft, 0 Befund(e)`
(vorgeschaltet `environment-check` 5/5 und 31/31 grün, `build-tools-verify` ohne Abweichung). `make gates` und die
drei Durchstich-Targets sind nicht gefahren: Der Diff berührt allein Markdown unter `docs/` und `spec/` und keine
Datei außerhalb davon; die Bedingung für den Durchstich-Beleg (Verifier-Rolle des Repos,
[`ADR-0071`](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)) greift nicht.

**Skill:** kein Verifier-Skill im Repo; Klassen HIGH/MEDIUM/LOW/INFO wie `.harness/skills/reviewer.md`.
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

## 1. Die zwölf Commits, je ein Satz

| Commit | Was er tut |
|---|---|
| `bb277cf1` | Spezifikation: `SPEC-226` Nr. 8, `SPEC-348` Nr. 13, `SPEC-361` Nr. 6 (Verweis), `SPEC-365` Nr. 4 f), „Nicht verhindert“ in fünf Registerzeilen, eine Historie-Zeile. |
| `0e2a2703` | Anwenderdokumentation: Betreiberpflichten in vier Dateien unter `docs/user/` (Austritt, dieselbe Person, neues Abgleichsmerkmal). |
| `3e68c6ad` | Plan: Ausgang je Punkt, drei Vorschläge an den Architect, zwei Entscheidungen (A, B) beim Menschen. |
| `f3fd5c77` | [ADR-0026](../plan/adr/0026-lebenszyklus-der-identitaet.md): Zeile `THR-027` mit Geschichtszeile (Proposed). |
| `8fda04e8` | [ADR-0078](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) neu, Index, Plan §3 „Geschrieben“. |
| `891bde3f` | [ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md): Zeile `THR-044` mit Geschichtszeile (Proposed). |
| `f57e03e7` | `THR-043` geteilt (Register, [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md), Plan); Fitness Function nennt nur die geführten Fälle. |
| `5c0545e8` | Plan §3 nennt `SEC-22` nicht mehr, trennt Principal-Fälle; [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) verweist auf [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md). |
| `8fd03562` | Betreiber liest den Austritt im Audit (`LIFECYCLE_CHANGE`, `toReason`, `actor`) statt in der Outbox; [`ADR-0026`](../plan/adr/0026-lebenszyklus-der-identitaet.md), Plan, Spec, Doku. |
| `bc9dd985` | `SPEC-365` Nr. 4 f) verweist auf `SPEC-408` Nr. 5 b) statt Nr. 6. |
| `06fdcaa8` | Wortlaut „zwei Identitäten der Art `PERSON` und nicht zugeordnete Principals“ in Spec, [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md), Index, Doku, Plan. |
| `0335da1d` | Plan §6 nennt `slice-127` als Träger des offenen Teils von `THR-043`. |

Alle zwölf liegen auf `origin/main`; keine Commit-Meldung trägt eine `SPEC-*`- oder `ARC-*`-Kennung, jede trägt eine
`LH-*`-Kennung und die Zeile `Co-Authored-By`. Der Review-Report `4066e27f` ist nicht Gegenstand.

## 2. DoD-Zeilen (Plan §2)

Alle zehn Haken stehen im Plan offen (`- [ ]`); kein Haken ist ohne Beleg gesetzt. Bestätigt ist, was die Artefakte
belegen, unabhängig vom Haken.

| # | DoD-Zeile | Urteil | Beleg |
|---|---|---|---|
| 1 | Je Punkt in §1 ein Ausgang: gemindert, hingenommen oder mit Begründung weiter offen in einem Folge-Slice | **nicht bestätigt** | Für `THR-027`, `THR-025`, `THR-029`, `THR-052`, `THR-044` und die Freigabe zu `THR-043` steht ein Ausgang mit ADR-Zeile, Warum und Trigger (Abschnitt 4). Für Teil A (Wechsel des Korrelationsmerkmals, Neuanlage) und B (`source.unlink`) gibt es keinen Folge-Slice: `slice-127` ist keine Datei (V-1). |
| 2 | Bedrohungsregister und Negativtests entsprechen dem Ausgang | bestätigt | Sechs Registerzeilen tragen „Nicht verhindert“ (`THR-025`, `THR-027`, `THR-029`, `THR-043`, `THR-044`, `THR-052`), `THR-043` zusätzlich „Offen, Entscheidung des Operators“. Negativtests sind für die hingenommenen Punkte nicht ergänzt; der Plan §3 begründet es („Kein Pflichtfall“), und `SEC-20`, `SEC-24`, `SEC-61`, `GOV-E2E-021` führen den erkannten Fall (Abschnitt 3, F-2). |
| 3 | Anwenderdokumentation nennt die Betreiberpflichten | bestätigt | Vier Dateien: `identitaeten-verwalten.md` (Austritt, Audit, Frist), `autorisierung-einrichten.md` (Zuordnung), `pseudonymisierung.md`, `ziele-und-quellen.md` (Quellenkonfiguration, neues Abgleichsmerkmal). |
| 4 | `make gates` grün | nicht bestätigt | Kein Beleg im Plan, nicht gefahren; für reine Doku ist `make docs-check-host` der engste Sensor und grün. Der Haken bleibt bis zum Lauf des Implementers offen. |
| 5 | Review durchgeführt, Report liegt vor, kein Self-Review | bestätigt | `docs/reviews/2026-12-03-slice-009.md` (Commit `4066e27f`, anderer Lauf als der Implementer w1); 0 HIGH, 3 MEDIUM, 2 LOW, 4 INFO stimmen mit der Tabelle (neun Zeilen) überein. |
| 6 | Doku-Update, falls ein öffentlicher Vertrag berührt ist | bestätigt | Spezifikation, ADR-Index und Anwenderdoku nachgezogen; das Lastenheft ist in keinem der zwölf Commits berührt; `docs-check-host` 0 Befunde. |
| 7 | Closure-Notiz mit Steering-Loop-Lerneintrag | nicht bestätigt | Plan §7 steht auf „Offen.“ |
| 8 | Beobachtungs-Register fortgeschrieben oder „keine Beobachtung“ | nicht bestätigt | §7 offen; §8 sichtet nur `BEO-ALL/urheberregeln-oeffnen-ketten`. |
| 9 | Jedes Risiko aus §6 trägt einen Ausgang | nicht bestätigt | Beide Risiken tragen „Ausgang: bei Closure“, kein Ausgang. |
| 10 | Die drei Paarungen (Anker · Folge-Slice · Register) sind geprüft | nicht bestätigt | Kein Beleg; die Paarung Folge-Slice ist nicht herstellbar, solange V-1 offen ist. |

Zeilen 7 bis 10 sind Closure-Pflichten, die der Plan noch nicht ausgeführt hat; sie sind in `in-progress` kein
Fehler, der Slice darf aber nicht nach `done/`, solange sie offen sind.

## 3. Befunde des Reviews, nachgeprüft

| Review | Wortlaut von w1 | Beleg | Urteil |
|---|---|---|---|
| F-1 (`THR-043` zwei Ausgänge) | `THR-043` geteilt | Register: „Nicht verhindert: … (`SPEC-348` Nr. 13). Offen, Entscheidung des Operators: …“; [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) Kontext: „führt `THR-043` mit zwei Teilen“; Plan §3: zwei Zeilen (hingenommen / offen A); §6: „Die Freigabe … ist hingenommen und gehört nicht dazu“. Alle drei Orte nennen dieselben zwei Teile. | behoben |
| F-2 (`SEC-20`/`SEC-24` führen keinen zweiten Principal) | `SEC-61`/`GOV-E2E-021` als Fälle, `SEC-22` raus | [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md): `SEC-61` „denselben oder einen zweiten Principal derselben Person“ (Zeile in `SPEC-057` wörtlich so); `SEC-20` (a), (c): Principal A hebt auf bzw. wechselt nach `LEFT`, abgewiesen; `SEC-24` (b): „Freigabe durch den Anfordernden“; `GOV-E2E-021` nennt Sperre aufheben, selbst angeforderte Rückführung, Quellenkonfiguration über den zweiten Principal. Plan §3 nennt `SEC-22` nicht mehr und schreibt „zu `THR-027` gibt es keinen Fall“. | behoben |
| F-3 (Überwachung über ein Ereignis ohne Grund) | Audit `LIFECYCLE_CHANGE` statt `IdentityLifecycleChanged.v1`; `SPEC-227` Nr. 1 | `SPEC-227` Nr. 1: Ereignis `LIFECYCLE_CHANGE` mit `toReason?` und `trigger` `PRINCIPAL` mit `actor`; `SPEC-228`/Zeile 12844: Outbox trägt nur `identityId`, `version`. `SPEC-226` Nr. 8, [`ADR-0026`](../plan/adr/0026-lebenszyklus-der-identitaet.md)-Zeile, `identitaeten-verwalten.md` und Plan §3 sagen übereinstimmend „Audit statt Outbox“; der Anker `SPEC-101` ist weg. | behoben |
| F-4 (Verweis auf `SPEC-408` Nr. 6) | `SPEC-408` Nr. 5 b) | `SPEC-408` Nr. 5 b) ist die Prüfreihenfolge von `APPROVE` und nennt keine Prüfung vorhandener Werte; Nr. 6 ist der Personenvergleich. | behoben |
| F-5 („Zuordnung zweier Identitäten“) | Wortlaut ohne diese Wendung | `SPEC-348` Nr. 13, [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) (Titel, Kontext, Annahmen, Alternative E, Konsequenzen, Trigger), ADR-Index, `identitaeten-verwalten.md`, `ziele-und-quellen.md`, Plan §3: „zwei Identitäten der Art `PERSON`“ und „Principals … nicht derselben Identität zugeordnet“. Reste: V-6. | behoben, Reste INFO |
| F-6 bis F-8 (INFO) | — | Kein Handlungsbedarf; F-8 (Träger der Punkte A, B) ist durch V-1 überholt. | — |
| F-9 (INFO, „jedes Konto“ zu weit) | nicht gemeldet | `SPEC-365` Nr. 4 f) und `ziele-und-quellen.md` sagen weiter „jedes Konto des Ziels, das ihm gleicht“; kein Commit nach dem Review berührt es. | offen, INFO (V-5) |

## 4. Ausgang je Bedrohung (Modul 4 §Bedrohung, Grenze, Ausgang)

| Bedrohung | Ausgang | Ort | `Bezug:` auf `LH-*` | `Schärft:` auf `ARC-*` | Warum und Trigger |
|---|---|---|---|---|---|
| `THR-027` | akzeptiert | Zeile in [`ADR-0026`](../plan/adr/0026-lebenszyklus-der-identitaet.md) | [`LH-FA-32`](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) im Kopf | `ARC-059` im Kopf | stehen; Trigger „ein Konto gelöscht nach unbemerktem Austritt“ oder `LH` verlangt zweite Person |
| `THR-025` | akzeptiert | [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md), Zeile 1 | [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) | `ARC-059` | stehen; Trigger „ein Fall“ |
| `THR-029` | akzeptiert | [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md), Zeile 2 | [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k), [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | `ARC-061` | wie oben |
| `THR-052` | akzeptiert | [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md), Zeile 3 | [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k), [`LH-FA-46`](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) | `ARC-096` | wie oben |
| `THR-043`, Freigabe | akzeptiert | [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md), Zeile 4 | [`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) | `ARC-093` | „Wie oben“ |
| `THR-044`, Wert vor der Abbildung | akzeptiert | Zeile in [`ADR-0051`](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md) | [`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen), [`LH-FA-46`](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) im Kopf | `ARC-095` im Kopf | stehen; Trigger „ein Auftrag übernimmt ein fremdes Konto“ oder Freigabe soll Werte prüfen |
| `THR-043`, Wechsel/Neuanlage (A) | offen | Plan §3, §6, Register „Offen“ | — | — | **kein Slice in `open/`** (V-1) |
| `source.unlink` der eigenen Identität (B) | offen | Plan §3 | — | — | **kein Slice, kein Träger genannt** (V-1) |

**Proposed.** [ADR-0026](../plan/adr/0026-lebenszyklus-der-identitaet.md),
[ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md) und
[ADR-0078](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) tragen
`**Status:** Proposed`; die Annahme liegt beim Operator. Die Hard Rule §3.5 ist nicht berührt: Der Diff ändert keine
`Accepted`-ADR; [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
[ADR-0047](../plan/adr/0047-zielaenderungen-mit-zweiter-person.md) und
[ADR-0048](../plan/adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md) kommen im Diff nur als Verweis
vor. Die Spezifikation und die Anwenderdoku tragen die Hinnahmen schon vor der Annahme (V-2).

## 5. Plan gegen Diff

| Plan sagt | Diff | Urteil |
|---|---|---|
| §3 Tabelle: `spec/specification.md`, `docs/plan/adr/`, `docs/user/` | genau diese drei Pfadgruppen plus der Plan selbst; `spec/lastenheft.md` und `spec/architecture.md` in keinem der zwölf Commits | stimmt |
| Berührte Spec-Stellen, geändert: `SPEC-113`, `226`, `348`, `361`, `365` | Register (`SPEC-113`), `SPEC-226` Nr. 8, `SPEC-348` Nr. 13, `SPEC-361` Nr. 6 (ein Verweis), `SPEC-365` Nr. 4 f); `SPEC-408`, `356`, `362` unverändert | stimmt |
| §3 „Geschrieben“: Vorschlag 1 als Zeile [`ADR-0026`](../plan/adr/0026-lebenszyklus-der-identitaet.md), 2 als [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md), 3 als Zeile [`ADR-0051`](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md) | je ein Commit, Inhalt wie vorgeschlagen (`Schärft:` von [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md): `ARC-059`, `061`, `093`, `096`, `SPEC-348`) | stimmt |
| Vier Bedrohungen in [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md); fünf Alternativen | vier Kontext-Punkte, vier Tabellenzeilen, Alternativen A bis E | stimmt |
| Drei Vorschläge; drei Liefer-Punkte in der DoD; zwei Entscheidungen (A, B) | wie gezählt | stimmt |
| §1: sieben Punkte; §3: Ausgang je Punkt | §3 trägt acht Zeilen (`THR-043` geteilt); §1 hat keinen Punkt zur Freigabe der Quellenkonfiguration | V-3 |
| §3 „Gelesen wurden“ | Die Liste nennt nicht `SPEC-057`, `SPEC-225`, `SPEC-227`, `SPEC-228`, `SPEC-364` und die Governance-E2E-Tabelle, aus denen §3, [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) und `SPEC-226` Nr. 8 zitieren | V-4 |
| Berührte `ARC-*`: `059`, `061`, `089`, `093`, `095`, `096` | `ARC-089` wird von keiner ADR geschärft (`Schärft:` von [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) nennt es nicht) | V-7 |
| §6: Träger von A: `slice-127` | keine Datei, keine Erwähnung außerhalb des Plans; höchste vergebene Nummer ist `slice-126` | V-1 |

**Straten.** Die Zeilen des Diffs in `spec/specification.md` nennen weder ADR, Slice, Welle noch Hash (`grep` auf die
hinzugefügten Zeilen aller fünf Spec-Commits ohne Treffer). Die fünf Historie-Zeilen haben zwei Zellen (Datum,
Änderung).
Das Lastenheft und die Sicht sind unberührt. `docs-check-host` meldet 0 Befunde.

**Zählungen.** Neun Zeilen im Review-Report = 0/3/2/4 wie in Summary und Commit-Betreff; sechs Registerzeilen
„Nicht verhindert“ zu `THR-*` (die siebte Fundstelle des Wortes steht in `SPEC-412`-Text und gehört nicht zu diesem
Slice); vier Anwenderdoku-Dateien wie in §3 „vier geänderten Dateien“; ADR-Index: eine Zeile für 0078 mit dem Titel
der ADR (nach `06fdcaa8` gleich).

## Findings

| # | Kat. | Befund | Beleg | verifizierbar |
|---|---|---|---|---|
| V-1 | MEDIUM | **Der offene Ausgang hat keinen Träger.** Plan §6 nennt `slice-127` als künftigen Träger von A, aber es gibt keine Datei, weder in `open/` noch sonst; für B (`source.unlink`) nennt der Plan gar keinen Träger. Modul 4 verlangt für „offen“ einen Slice in `open/` mit `ARC-`-Bezug, sofort („wenigstens offen“); DoD 1 lässt „weiter offen“ nur „in einem Folge-Slice“ zu, DoD 10 prüft die Paarung Folge-Slice. Die Nummer 127 ist frei (höchste ist 126), aber nur im Plan reserviert, nicht gesetzt. Der Plan selbst trägt A und B (§3, §4, §6), das ist der Zustand vor der Entscheidung, nicht der Ausgang. | `find . -name 'slice-127*'` ohne Treffer; `grep -rl slice-127` allein der Plan | ja |
| V-2 | LOW | **„hingenommen“ ohne Vorbehalt der Annahme.** Plan §3 trägt in der Spalte „Ausgang“ „hingenommen“ und die Register-Sätze „Nicht verhindert“ stehen in der Spezifikation, obwohl alle drei ADRs `Proposed` sind; der Plan sagt „(Proposed)“ bei den Vorschlägen, aber nirgends, dass der Ausgang erst mit der Annahme durch den Operator gilt und dass die DoD-Zeile 1 bis dahin nicht abgeschlossen ist. Wird eine ADR nicht angenommen, stehen Spec und Doku ohne Träger. Review F-6 nannte das INFO. | `**Status:**` der drei ADR-Köpfe; Plan §3 Spalte „Ausgang“ | ja |
| V-3 | LOW | **§1 führt zur Freigabe der Quellenkonfiguration keinen Punkt**, §3 hat dazu eine eigene Zeile mit Ausgang („hingenommen“). DoD 1 gilt „je Punkt der Liste in §1“; der neue Teil ist damit durch die DoD nicht benannt (sieben Punkte in §1, acht Zeilen in §3). | Plan §1 Aufzählung, §3 Tabelle | ja |
| V-4 | LOW | **„Gelesen wurden“ ist unvollständig.** §3 stützt sich auf `SEC-03`, `SEC-20`, `SEC-24`, `SEC-61`, `GOV-E2E-021` (`SPEC-057`, Governance-E2E-Tabelle), `SPEC-225` Nr. 6, `SPEC-227` Nr. 1, `SPEC-228` und `SPEC-364` Nr. 4, nennt diese Stellen aber nicht in der Liste (`SPEC-057` auch nicht in „Berührte Spec-Stellen“). Die Sätze selbst habe ich gegen die Stellen geprüft und für zutreffend befunden; die Lücke liegt in der Angabe, nicht im Inhalt. | Plan §3 „Gelesen wurden“ | ja |
| V-5 | INFO | Review F-9 unverändert: `SPEC-365` Nr. 4 f) und `ziele-und-quellen.md` sagen „jedes Konto des Ziels, das ihm gleicht“; `SPEC-365` Nr. 2 a), d) nehmen Konten aus. Zu streng, nicht zu mild. | `SPEC-365` Nr. 2, Nr. 4 f) | ja |
| V-6 | INFO | Reste des alten Wortlauts: Der Dateiname von [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) trägt „nicht-zugeordnete-identitaeten“ (stabile Adresse, Titel ist berichtigt); `docs/user/autorisierung-einrichten.md` schließt mit „Zwei Identitäten oder Principals eines Menschen ohne diese Zuordnung“ (die Zuordnung gilt nur den Principals, der Satz davor nennt „genau eine Identität“); die Historie-Zeile der Spezifikation zu `THR-043` sagt „zwei nicht zugeordnete Identitäten“ (Protokoll, wird nicht geändert). | `grep -rn 'nicht zugeordnete Identit'` | ja |
| V-7 | INFO | Der Plan führt `ARC-089` (Principal-Zuordnung und entscheidende Handlungen) als berührt; keine ADR trägt es in `Schärft:`, obwohl `SPEC-348` Nr. 13 dort steht. Kein Mangel, aber Modul 4 erwartet je akzeptierter Bedrohung den `ARC-*` der Grenze, und das ist je Zeile gegeben. | Plan Kopf, `Schärft:` von [`ADR-0078`](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) | ja |
| V-8 | INFO | Für `THR-027` fehlt ein Fall zur berechtigten Deaktivierung mit `LEFT`, der Plan sagt es; kein Gate liest die Betreiberpflicht („Lesen Sie im Audit …“). Das ist die Grenze der Hinnahme, keine Lücke. | Plan §3, [`ADR-0026`](../plan/adr/0026-lebenszyklus-der-identitaet.md)-Zeile | nein |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Bewusstes Brechen (Modul 11) | Kein DoD-Punkt beruft sich auf einen Test; es gibt keinen Code und keinen Rot-Beleg zu verlangen. |
| Haken im Plan | Kein Haken ohne Beleg gesetzt (alle zehn offen). |
| Behauptungen der ADRs gegen die Spec | `SPEC-227` Nr. 1 (`LIFECYCLE_CHANGE`, `toReason`, `actor`), `SPEC-228` (Outbox ohne Grund), `SPEC-408` Nr. 5 b), Nr. 6, Nr. 10 b), `SEC-20`, `SEC-24`, `SEC-61`, `GOV-E2E-021`, `SPEC-225` Nr. 6, [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) gelesen, jede sagt, was die ADR behauptet. |
| Hard Rules `AGENTS.md` §3.1 bis §3.8 | Der Diff enthält keine Werkzeug-, Suppression-, Move-, Gate-, Stempel- oder Sichtänderung; kein Befund. |
| Gesucht, nicht gefunden | eine `Accepted`-ADR im Diff; eine Änderung am Lastenheft oder an der Sicht; eine ADR-, Slice-, Wellen- oder Hash-Nennung in `spec/`; eine `SPEC-`/`ARC-`-Kennung in einer Commit-Meldung; eine Datei `slice-127`; ein Träger für B. |

## Summary

0 HIGH, 1 MEDIUM, 3 LOW, 4 INFO. Die Behebung der Review-Befunde F-1 bis F-5 ist belegt, die Behauptungen der ADRs
tragen gegen die Spezifikation, die Straten-Regeln sind eingehalten, `docs-check-host` ist grün. Nicht bestätigt sind
DoD 1 (für A und B kein Folge-Slice, V-1) und die Closure-Zeilen 4 und 7 bis 10, die der Plan noch nicht ausgeführt
hat; DoD 2, 3, 5 und 6 sind bestätigt. Der Slice darf nicht nach `done/`, bevor die Träger von A und B als Slice in
`open/` liegen (Rolle: Planner) und die drei ADRs entschieden sind.
