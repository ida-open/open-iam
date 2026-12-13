# Slice slice-360: Bericht der Modellprüfung festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-387` Nr. 9 b) (Bericht, (1) bis (3)) · `SPEC-384` Nr. 3 · `SPEC-388` Nr. 1 c).

**Verantwortlich:** Claude (Zweig `slice-360`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `SPEC-387` Nr. 9 b) legt fest, wie der Bericht von `PolicyModelCompiler.checkCandidate` einen Verstoß nennt:
die Form des Feldpfads, die `ruleId` eines Verstoßes außerhalb einer Regel und bei doppelter `ruleId`, und den Bericht,
wenn `PackageRef` oder Inhalt nicht zum Stand in `checkedEnvelope` passt. Code und Fälle in `blf-policy` folgen dem
Satz.

Drei Spec-Lücken aus [slice-343](../done/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md) §6
(Verifikation A-2): Nr. 9 b) nennt „Feldpfad ohne Wert“, aber keine Form und nicht, ob er das verletzte Feld oder das
umgebende Objekt nennt; beim unbekannten `typeId` eines geschützten Attributs nennt er den Eintrag. Die Fälle aus
slice-343 prüfen deshalb nur, dass der Pfad den Schlüssel enthält, und bleiben grün, wenn eine Mutation ein fehlendes
Behälterfeld durch `{}` ersetzt (Nachschau F-9, Proben X01, X03, X10, X25). Welche `ruleId` ein Verstoß außerhalb einer
Regel trägt, prüft kein Fall (Probe T05 grün). Für einen `PackageRef`, der nicht zum Inhalt passt, ist kein Bericht
festgelegt.

**Bündelung:** Alle drei Lücken liegen in derselben Stelle (Nr. 9 b)) und im selben Bericht; ein Architect-Durchgang
legt die Form eines Verstoßes in einem Zug fest. Drei Slices änderten dreimal denselben Helfer `rejected` der Fälle.

Zuerst ein **Architect-Durchgang**, danach baut der Implementer die Fälle zum Satz und gleicht den Code an.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht „je Verstoß“ — die Abweichung, dass der Bericht nur den ersten Verstoß nennt, trägt
  [slice-363](../in-progress/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md); hier wird die Form
  eines
  einzelnen
  Verstoßes festgelegt, die er dann je Verstoß meldet.
- Keine Änderung am Lastenheft — die Form des Berichts ist eine technische Festlegung.
- Keine Fälle zur Auswertung des Modells — die trägt slice-330 aus `wave-011-testabdeckung`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Eine Entscheidung des Architects legt in `SPEC-387` Nr. 9 b) die Form des Feldpfads (verletztes Feld oder
      umgebendes Objekt), die `ruleId` eines Verstoßes außerhalb einer Regel und bei doppelter `ruleId` und den Bericht
      bei nicht passendem `PackageRef` oder Inhalt fest, mit Zeile in der Historie; eine ADR nur, wenn der Weg
      Architektur-Wirkung hat, dann mit `SPEC-387` in `Schärft:`.
- [x] Code und Fälle in `blf-policy` folgen dem Satz: Der Helfer `rejected` prüft die festgelegte Form statt `key in
      path`; je Punkt ein Fall zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell). Die Proben
      X01, X03, X10, X25 und T05 aus slice-343 §3 werden rot oder sind mit dem Satz äquivalent; jedes Glied einzeln
      mutiert in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [x] `make gates` grün; ändert sich Hauptcode, fährt die Closure die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a). Vermerk der Closure:
      Der Code-Diff liegt allein im Core (`blf/core/blf-policy/`); nach `SPEC-542` Anm. 10 Nr. 9 fährt ein Diff
      allein im Core keine Durchstich-Targets, die Spezifikation steht über dieser Zeile. Keine Durchstiche (§7).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-387` Nr. 9 b) (1) bis (3), Historie) | update | Entscheidung des Architects |
| `blf/core/blf-policy/src/main/` (`ModelPackageReader`, `ModelCaseReader`) | update | Bericht folgt dem Satz (Liste unten) |
| `blf/core/blf-policy/src/test/` (`ModelFixture`, `ModelPackageReadTest`, `ModelCaseReadTest`) | update | Fälle zum Satz |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |
| `docs/user/autorisierung-einrichten.md` (Fehlerkennungen der Freigabe) | update | Form des Berichts von `checkModel` |
| `docs/plan/planning/open/` (slice-361, slice-362, §1) | update | Übernahme der Feldpfade aus „Benannt statt gebaut“ |

`TenantModelPolicy` ändert sich nicht: Der Abgleich mit `packageRef` und die `ruleId` aus dem Pfad folgen dem Satz
schon; die Fälle belegen es.

**Entscheidung des Architects** (Wortlaut in `SPEC-387` Nr. 9 b) (1) bis (3), keine ADR: Der Satz legt die Form eines
Berichts einer Operation fest und berührt weder Modulgrenze noch Abhängigkeit noch eine Eigenschaft des Builds).

- (1) Feldpfad: `$` und je Schritt `.<Schlüssel>` bzw. `[<Index>]`; er nennt das verletzte Feld, nicht das umgebende
  Objekt. Ein fehlender Behälter nennt sich selbst, ein Verweis auf ein nicht geführtes Objekt das Feld mit der
  Kennung, ein Doppel sein späteres Vorkommen, eine Bedingung über mehrere Felder ohne einzeln verletztes Feld das
  Objekt. Im Ausdruck nennen die Rechenfunktionen das Argument mit falschem Typ, jede andere Funktion ihren Knoten.
- (2) `ruleId`: der Wert von `ruleId` der Regel, in der der Pfad liegt, wenn er eine Zeichenkette ist; bei doppelter
  `ruleId` die doppelte Kennung am späteren Vorkommen; sonst keine.
- (3) Inhalt, der nicht zu `packageRef` passt: nach Form und Kopf der Datei allein `RULE_PACKAGE_REJECTED` an `$`
  ohne `ruleId`, ohne Prüffall und ohne `rightsRelevant`. Vor dem Abgleich wird allein gelesen, was er braucht; die
  Prüfung auf ein unbekanntes Feld folgt danach (Review F-1, Entscheidung: die Spezifikation folgt dem Code).
- Zu (1): Ein Schlüssel außerhalb von `[A-Za-z0-9_]` nennt das Objekt, das ihn führt, wie `RulePackageReaderTest` es
  festlegt (Review F-3).

Gelesen wurden: `SPEC-384` Nr. 1 bis 4, `SPEC-388` Nr. 1 c), `SPEC-460` Nr. 2, 5 und 6, `SPEC-463` Nr. 1 bis 4,
`SPEC-186` Nr. 5, `SPEC-382` Nr. 1 h) und [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a)
bis k). Keines dieser Kriterien nennt die Form des Berichts; ihre Boundary- und Negative-Kriterien halten
die Fälle aus slice-343 und slice-330, dieser Slice ändert keines.

**Matrix der Stände** (Erwartung je Zelle aus dem Satz, nicht aus dem Ist; `R` = `$.policyModel.rules[1]`, `F` =
`$.policyModel.testCases[0]`):

| Zelle | Stand | Erwartung | Stelle |
|---|---|---|---|
| F1 | Pflichtfeld fehlt, auch Behälter (`policyModel`, `resource` einer Regel, `request`, `resource` der Anfrage) | Pfad des fehlenden Felds (`$.policyModel`, `R.resource`, `F.request`, `F.request.resource`) | (1) |
| F2 | unbekanntes Feld, Feld an unzulässiger Stelle (`attributes`, `relationTypes`, `target`, `path` bei `TENANT`, `process` gegen Nr. 2 g)) | Pfad dieses Felds | (1) |
| F3 | Wert falscher Art oder Form, unbekannte Kennung, Listeneintrag | Feld bzw. Eintrag mit Index > 0 (`R.actions[1]`, `$.policyModel.protectedAttributes[0].typeId`) | (1) |
| F4 | Verweis auf nicht geführtes Objekt: `sourceId`, `targetId`, `identityId`, `assignedTo[1]`, `objectId`, `targetRef`, `targetId` des Vorschlags; `objectId` fehlt bei `OBJECT` | Feld mit der Kennung | (1) |
| F5 | Doppel: `ruleId` an Regel 0 und 2, Berechtigung `a, b, a` | `$.policyModel.rules[2].ruleId`, `….permissions[2]` | (1) |
| F6 | `request` mit beiden oder keinem von `principal`/`process`; `relationTypeId` ohne `targetRef` und umgekehrt | `F.request` | (1) |
| F7 | Ausdruck: unzulässige Funktion oben und als Argument; Typprüfung bei `eq`, `lt`, `and`, `not`, `containsItem`, `exists`, `coalesce`; `add` über `TEXT`; `attr` mit unzulässiger Quelle, unbekanntem oder pseudonymisiertem Attribut; Tiefe 33 | `….op`, `….args[1].op`; Knoten der Funktion; `….args[0].args[0]`; Knoten `attr`; Knoten der Tiefe 33 | (1) |
| F8 | Kopf und Datei: `formatVersion`, `packageId`, `version` fehlen, `metadata`, `schemaRefs` | `$.<Feld>`, `$.schemaRefs[1]` | (1) |
| R1 | Verstoß in einer Regel mit `ruleId` | deren `ruleId` | (2) |
| R2 | Regel ohne `ruleId`, `ruleId` keine Zeichenkette, Eintrag von `rules` kein Objekt, `rules` keine Liste | keine `ruleId` | (2) |
| R3 | Verstoß im Kopf, an `$.policyModel`, in `protectedAttributes`, in `testCases` | keine `ruleId` | (2) |
| R4 | doppelte `ruleId` | doppelte Kennung | (2) |
| P0 | Inhalt passt zu `packageRef` | kein Verstoß | (3) |
| P1 bis P4 | anderes `packageId`, andere `version`, anderer `digest`, Text nicht kanonisch | allein `RULE_PACKAGE_REJECTED` an `$`, ohne `ruleId`, `testResults` und Listen von `rightsRelevant` leer | (3) |
| P5 | verletzte Regel und anderer `digest` | wie P1, die Regel ist nicht gelesen | (3) |
| P6 | `formatVersion` fehlt, Stand passt nicht | `$.formatVersion` | (3) |
| P7 | unbekanntes Feld `extra` an der Wurzel: Stand passt; Stand passt nicht; als JSON-Zahl und Stand passt nicht | `$.extra`; allein `$` wie P1; `$.extra` | (3) |

Der Helfer `rejected` vergleicht den ganzen Verstoß (`code`, `ruleId`, Feldpfad) mit der Erwartung; ohne `ruleId`
erwartet er keine. Damit sind „Pfad ohne Wert“ und „Schlüssel im Pfad“ in der Gleichheit enthalten.

**Code, der dem Satz folgt** (ein Grund für alle: der Bericht nannte das umgebende Objekt statt des verletzten Felds):
`typeId` eines geschützten Attributs, doppelte `ruleId`, `path` bei `TENANT` (`ModelPackageReader`); doppelte
Berechtigung, `identityId` eines Principals, `sourceId` und `targetId` einer Beziehung, `objectId` der Ressource,
`targetRef`, `targetId` eines Vorschlags (`ModelCaseReader`). Die Reihenfolge der Prüfungen bleibt.

**Benannt statt gebaut** — Stellen, an denen der Code einen Verstoß meldet, den die Spezifikation nicht nennt (Lücke
mit Träger); ihr Feldpfad folgt (1), sobald der Träger den Verstoß festlegt, und erst dann bekommt er einen Fall:

- doppeltes geschütztes Attribut (heute `$.policyModel`), doppelte Aktion (heute `actions`), Zieltyp, der nicht zur
  Relation passt (heute `target`) → [slice-361](../open/slice-361-struktur-der-modellregeln-festlegen.md);
- doppelte `caseId` (heute `$.policyModel`), doppelte Identität und Rolle (heute der Eintrag), doppeltes Objekt mit
  gleicher `typeId` und `objectId` (heute der Eintrag `….state.objects[<Index>]`; nach (1) `objectId` des späteren
  Eintrags oder, als Bedingung über zwei Felder, der Eintrag — Verifikation V-1), Identität und Objekt mit gleicher
  Kennung und doppelte Beziehung (heute `state`), `typeId` passend zur Art der Ressource (heute `resource`), Grenze
  eines Attributs (Präzision, Skala) in einem Listenwert eines Prüffalls (heute das Feld `….attributes.amounts`, nach
  (1) der Eintrag `….amounts[<Index>]`) → [slice-362](../open/slice-362-struktur-der-prueffaelle-festlegen.md).

Keine Abweichung: Die Verstöße aus den Seeds der Port-Fälle in `blf-testing` (`PolicyQueryModelCases`) führen Pfade
ohne `$` und eine `ruleId` außerhalb einer Regel. Sie sind Testdaten der Ordnung nach Nr. 10 c); der Port reicht den
Bericht des Compilers weiter und prüft seine Form nicht.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `ModelPackageReadTest` „doppelte ruleId wird abgewiesen“ | `ModelPackageReadTest` „doppelte ruleId nennt die Kennung an ihrem spaeteren Vorkommen“ | Ziel hält alles |

**Mutationsproben** nach dem Commit der Fälle im Wegwerfbaum open-iam-s360-mut neben dem Repo, je Probe
`:blf-policy:test` mit `ModelPackageReadTest` und `ModelCaseReadTest`: X01, X03, X10, X25 und T05 aus slice-343,
jede Code-Änderung einzeln zurückgenommen, jede der vier Bedingungen des Abgleichs einzeln, der Abgleich nach dem
Lesen, die `ruleId` außerhalb einer Regel, bei doppelter Kennung und aus einer `ruleId`, die keine Zeichenkette ist,
die Form der Schritte (`.<Schlüssel>`, `[<Index>]`) und das erste statt des späteren Vorkommens. Ergebnis in der
Tabelle unten.

Gelaufen auf `b63fbf949` (Zweig `slice-360`, vor dem Merge), je Probe der Fall, der rot wurde:

| Probe | Mutation | Zelle | Ergebnis |
|---|---|---|---|
| X01 | fehlendes `policyModel` als `{}` | F1 | rot: „jedes Pflichtfeld des Modells fehlt und wird abgewiesen“ |
| X10 | fehlende `resource` einer Regel als `{}` | F1 | rot: dito |
| X03 | fehlende `request` als `{}` | F1 | grün, gleichwertig: Eine leere `request` scheitert an genau einem von `principal` und `process` an `F.request`, also mit Code, Pfad und ohne `ruleId` wie das fehlende Feld; der Bericht trägt keinen Grund |
| X25 | fehlende `resource` der Anfrage als `{}` | F1 | rot: „jedes Pflichtfeld des Pruefalls fehlt und wird abgewiesen“ |
| F01, F02 | Index als `.<i>`, Schlüssel mit `/` | F1 bis F8 | rot: alle Fälle mit Pfad |
| C01 | `typeId` eines geschützten Attributs am Eintrag | F3 | rot: „geschuetztes Attribut ausserhalb der Struktur wird abgewiesen“ |
| C02 | `path` bei `TENANT` ungeprüft | F2 | rot: „Pfad ausserhalb der Typen und Relationen wird abgewiesen“ |
| C03 bis C06 | `sourceId`, `targetId` an der Beziehung, `sourceId` als `targetId`, `identityId` am Principal | F4 | rot: „Verweise der Ausgangslage auf nicht gefuehrte Objekte werden abgewiesen“ |
| C07 bis C09 | fehlendes und unbekanntes `objectId` an der Ressource, `targetRef` an der Anfrage | F4 | rot: „Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen“ |
| C10 | `targetId` am Vorschlag | F4 | rot: „Vorschlag eines neuen Objekts wird mit Werten und Beziehungen gelesen“ |
| D01, D02 | doppelte `ruleId` am Modell, am ersten Vorkommen | F5, R4 | rot: „doppelte ruleId nennt die Kennung an ihrem spaeteren Vorkommen“ |
| D03, D04 | doppelte Berechtigung an der Rolle, am ersten Vorkommen | F5 | rot: „Rolle wird mit Berechtigungen Verantwortlichen und Zuordnung gelesen“ |
| E01 | Prädikat am Argument statt am Knoten | F7 | rot: „Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen“ |
| E02 | Quelle von `attr` am Feld `name` | F7 | rot: dito und „resource-Attribut bei TENANT wird abgewiesen“ |
| E03 | Rechenfunktion am Knoten statt am Argument | F7 | rot: „Ausdruck ausserhalb der Signaturen wird mit Regel abgewiesen“ |
| T05 | `ruleId` der ersten Regel außerhalb einer Regel | R3 | rot: Fälle des Kopfs und der Prüffälle |
| R01 | nie eine `ruleId` | R1 | rot: Fälle in Regeln |
| R02 | `ruleId`, die keine Zeichenkette ist, als Kennung | R2 | rot: „ein Verstoss ohne ruleId als Zeichenkette nennt keine Regel“ |
| P01 bis P04 | `packageId`, `version`, `digest`, kanonische Form je einzeln nicht abgeglichen | P1 bis P4 | rot: „Inhalt der nicht zum Stand passt nennt allein die Wurzel“ |
| P05 | Abgleich nach dem Lesen der Regeln | P5 | rot: Fälle mit verletzter Regel |
| P06 | Abgleich vor dem Kopf | P6 | rot: „Kopf der Datei wird vor dem Abgleich mit dem Stand geprueft“ |
| P07 | Abgleich an `$.packageId` statt `$` | P1 bis P4 | rot: „Inhalt der nicht zum Stand passt nennt allein die Wurzel“ |
| P08 | unbekannte Felder der Wurzel vor dem Abgleich geprüft (Nachgang zu Review F-1, auf `3480d071d`) | P7 | rot: „unbekanntes Feld wird erst nach dem Abgleich mit dem Stand geprueft“ |

- Ausgang: Mutationstabelle in slice-343 §3 (T05, Gegenproben X01 bis X25 der Nachschau). Die Fälle prüften
  `key in path` als Teilzeichenkette.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice, der `blf-policy` ändert, liegt in `in-progress/`; aus
`wave-011-testabdeckung` hält weder slice-330 noch slice-331 `in-progress/`, weil beide den Helfer `rejected` nutzen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Entscheidung ändert auch den Bericht von `check` bei der
  Aktivierung (`SPEC-384` Nr. 5) über `blf-policy` hinaus; dann trennt der Planner die Teile.
- `in-progress` → `open` (blockiert): Die Entscheidung braucht eine Änderung des Lastenhefts.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine andere Form des Feldpfads ändert jeden Fall, der `rejected` nutzt; entfallen Zeilen, sinkt die Abdeckung von
  `blf-policy` gegen ihre Untergrenze.
- Nr. 10 c) ordnet Verstöße ohne Feldpfad, und `ModelContentError.fieldPath` ist optional; ein Compiler nach (1)
  liefert stets einen Feldpfad. Die Seeds in `PolicyQueryModelCases` (Pfade ohne `$`, `ruleId` außerhalb einer Regel,
  ein Verstoß ohne Feldpfad) bleiben unverändert, weil der Port-Fall die Weitergabe und Ordnung prüft, nicht die Form
  (Review F-4); ob Nr. 10 c) und der Typ nachgezogen werden, entscheidet der Architect bei der nächsten Berührung von
  Nr. 9 b).
- Die Erwartung `sourceId` im Fall einer Beziehung mit zwei nicht geführten Enden (`PARENT`, `PARENT`) hängt an der
  Reihenfolge der Prüfungen, die (1) nicht festlegt; mit „je Verstoß“ aus
  [slice-363](../in-progress/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md) ändert sie sich
  (Review F-6).

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** Die Matrix der Stände in §3 vor dem ersten Fall und der Helfer `rejected`, der den ganzen
  Verstoß vergleicht, machten jede Probe aus §3 rot außer X03 (gleichwertig). Die Entscheidung des Architects kam ohne
  ADR aus; (1) bis (3) präzisieren, was `SPEC-384` Nr. 3 und `SPEC-463` Nr. 2 schon verlangen.
- **Was ging anders als geplant:** Das Review fand, dass der Code das unbekannte Feld der Wurzel erst nach dem Abgleich
  mit dem Stand prüft (F-1); die Spezifikation folgt dem Code, (3) begrenzt das Lesen vor dem Abgleich auf Form und
  Kopf, und P08 belegt die Reihenfolge. Die Übergabeliste „Benannt statt gebaut“ war zweimal unvollständig (F-2, V-1).
- **Doku-Update:** `SPEC-387` Nr. 9 b) (1) bis (3) mit zwei Zeilen in der Historie;
  `docs/user/autorisierung-einrichten.md` beschreibt Feldpfad und `ruleId` des Berichts von `checkModel`.
- **Review:** [Review](../../../reviews/2026-12-12-slice-360-review.md), F-1 bis F-6; F-1 bis F-3 behoben, F-4 und F-6
  als Risiko in §6, F-5 ohne Auflage.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-360-verifikation.md), DoD bis zur Closure erfüllt.
  V-1: das doppelte Objekt steht jetzt in §3 „Benannt statt gebaut“ und im Ziel und Übernahme-Absatz von
  [slice-362](../open/slice-362-struktur-der-prueffaelle-festlegen.md); heute meldet der Code den Eintrag
  `….state.objects[<Index>]`. V-2: siehe Durchstiche unten. V-3: siehe Mutationen unten.
- **Mutationen:** Beleg der Mutationstabelle in §3 sind die Proben V-M1 bis V-M10 der Verifikation auf `64f5d7ee3`, je
  Exit 1 mit genau einem roten Fall: Gegenprobe zu F-1 an anderer Stelle und ihre Umkehrung (P7), der Abgleich ohne
  kanonische Form (P4), `objectId` an der Ressource (F4), doppelte Berechtigung und doppelte `ruleId` am ersten
  Vorkommen (F5, R4), `ruleId`, die keine Zeichenkette ist (R2), `typeId` eines geschützten Attributs (F3), `path` bei
  `TENANT` (F2), `targetId` einer Beziehung (F4). Dazu P08 aus dem Lauf des Implementers. Die Rohdaten der Läufe X01 bis
  P07 auf `b63fbf949` liegen nicht mehr vor; der Lauf zu P08 überschrieb ihr Protokoll.
- **Belege mit Commit:** `main` steht bei `bfa8af1f8` und ist im Zweig enthalten, der Merge von `main` war leer. Auf
  `dbeb1e216` liefen `make gates` (Exit 0, 135 s, 12G), `make contract-test` (Exit 0, 33 s, 8G; 556 Fälle PASS) und
  `make stempel-check` (Exit 0, 40 s, 8G; „Selbstprobe und Stempel gueltig“). `make stempel-check` nennt keine
  Integrations- oder Generator-Einheit ohne gültigen Stempel, `make integration-test` war nicht nötig.
- **Durchstiche:** nicht gefahren. Der Code-Diff liegt allein unter `blf/core/blf-policy/`, die übrigen Dateien unter
  `docs/`, `spec/` und `stempel/`. Nach `SPEC-542` Anm. 10 Nr. 9 ist mindestens ein Adapter umgestellt, und ein Diff
  allein im Core fährt keine Durchstich-Targets; die DoD-Zeile ist mit diesem Vermerk abgehakt (V-2).
- **Risiken aus §6:**
  - Andere Form des Feldpfads senkt die Abdeckung von `blf-policy`: **entfallen** — `make coverage-check` meldet
    96,0 % Zeilen bei Untergrenze 95 %.
  - Nr. 10 c) und das optionale `ModelContentError.fieldPath` gegen (1): **weiter offen** beim Architect bei der
    nächsten Berührung von `SPEC-387` Nr. 9 b), spätestens
    [slice-363](../in-progress/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md); die Seeds in
    `PolicyQueryModelCases` bleiben bis dahin unverändert (Review F-4).
  - Erwartung `sourceId` bei zwei nicht geführten Enden hängt an der Reihenfolge der Prüfungen: **weiter offen** bei
    [slice-363](../in-progress/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md), der „je Verstoß“
    meldet (Review F-6).
- **Lerneintrag (geschärfte Regel und benannte Spec-Lücke):** Drei Finding-Klassen aus der Verifikation.
  (1) *Übergabeliste „Benannt statt gebaut“ unvollständig* — zweimal (F-2, V-1); erst der Abgleich jeder Meldung der
  Leser gegen die Liste schloss die Klasse. Eine Übergabeliste ist eine abschließende Liste: Wer sie schreibt, leitet
  sie aus jeder Meldestelle des Codes gegen die Spezifikation ab, nicht aus den Fällen, die ihm begegnen.
  (2) *DoD-Zeile verlangt mehr als die Spezifikation* — die Zeile „Hauptcode → drei Durchstiche“ ist älter als die
  Ausnahme für den Core in `SPEC-542` Anm. 10 Nr. 9; dieselbe Zeile tragen slice-359 und slice-361 bis slice-366. Der
  Planner gleicht sie beim Übergang nach `next/` an die Regel in `.claude/agents/planner.md` an.
  (3) *Beleg einer Tabelle nicht mehr im Belegverzeichnis* — eine Mutationstabelle bekommt je Lauf ein eigenes
  Protokoll, ein späterer Lauf überschreibt es nicht. Benannte Spec-Lücke: das doppelte Objekt, Träger slice-362.
- **Beobachtungs-Register:** neu
  [`BEO-ALL/dod-verlangt-mehr-als-die-spezifikation`](../observations/BEO-ALL/dod-verlangt-mehr-als-die-spezifikation/observation.md)
  (1×, V-2). Evidence zu
  [`BEO-ALL/abschliessende-liste-unvollstaendig`](../observations/BEO-ALL/abschliessende-liste-unvollstaendig/observation.md)
  (F-2, V-1),
  [`BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder`](../observations/BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder/observation.md)
  (F-2 und V-1, nun 5×) und
  [`BEO-ALL/beleg-und-gelaufener-stand-getrennt`](../observations/BEO-ALL/beleg-und-gelaufener-stand-getrennt/observation.md)
  (V-3).
- **Paarungen:** prüft nach der DoD die Closure der Welle; das Kästchen bleibt offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt die Spezifikation und
`blf-policy`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied einzeln mutieren;
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet` (verkörpert) — Erwartungen aus dem Satz, nicht aus dem Ist.

Alle berührten Sub-Areas GF.
