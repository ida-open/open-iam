# Slice slice-362: Struktur der Prüffälle festlegen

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

**Berührte Spec-Stellen:** `SPEC-384` Nr. 4 (Prüffälle) · `SPEC-387` Nr. 9 b) (1).

**Verantwortlich:** Claude (Zweig `slice-362`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `SPEC-384` Nr. 4 legt fest, was die Struktur eines Prüffalls heute offenlässt, und `ModelCaseReader` folgt dem
Satz: ob `action` zur Ressource passen muss; `objectId` nur bei `OBJECT`; `typeId` genau bei `OBJECT` und `NEW`;
`proposed` und `proposedRelations` nur bei `NEW`; die Grenzen eines Attributs (Skala, Präzision) für Werte eines
Prüffalls; leere und doppelte `caseId`; doppelte Kennungen in `identities`, `roles`, `principals` und `relations`; ein
doppeltes Objekt in `objects` (gleiche `typeId` und `objectId`); Identität und Objekt mit gleicher Kennung; ein Wert
zugleich konkret und unbestimmt.

Spec-Lücken aus [slice-343](../done/wave-011-testabdeckung/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md)
§6 nach
`580d6447f` (Verifikation A-2, A-6). Die Mutationen P14, C02, C42, C47, C47b, C49, C54b, C62, C67 bis C71, C79, C85 und
C86 in slice-343 §3 blieben grün, weil keine Zusage den Fall trägt. Die doppelte Berechtigung einer Rolle gehört nicht
dazu: Sie trägt `SPEC-308` Nr. 1 a), slice-343 hat den Fall (Nachverifikation, H-3).

**Übernommen aus [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md)** §3 („Benannt statt
gebaut“): Legt der Satz einen dieser Verstöße fest, nennt sein Fall den Feldpfad nach `SPEC-387` Nr. 9 b) (1), und der
Leser folgt: bei der doppelten `caseId` `testCases[<Index>].caseId` des späteren Falls (heute `$.policyModel`), bei der
doppelten Identität bzw. Rolle `identityId` bzw. `roleId` des späteren Eintrags (heute der Eintrag), beim doppelten
Objekt `objectId` des späteren Eintrags oder, als Bedingung über `typeId` und `objectId`, den Eintrag, je nach
Festlegung (heute der Eintrag `….state.objects[<Index>]`), bei der doppelten Beziehung den späteren Eintrag
`relations[<Index>]` und bei Identität und Objekt mit gleicher Kennung das Feld der Kennung (heute beide `state`), bei
`typeId`, das nicht zur Art der Ressource passt, `resource.typeId` (heute `resource`), bei der Grenze eines Attributs
(Präzision, Skala) in einem Listenwert den Eintrag `….amounts[<Index>]` (heute das Feld `….attributes.amounts`).
`ModellKatalogTest` aus slice-395 legt heute `….attributes.amounts` fest; dieser Slice stimmt den Fall mit dem Leser ab.

**Bündelung:** Alle Punkte liegen in der Struktur `TestState` und `TestRequest` von Nr. 4 und im Leser
`ModelCaseReader`; ein Architect-Durchgang über diese Struktur entscheidet sie zusammen. Die Struktur der Regeln trägt
[slice-361](../done/slice-361-struktur-der-modellregeln-festlegen.md).

Zuerst ein **Architect-Durchgang**, danach folgen Leser und Fälle dem Satz.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Struktur der Regeln — [slice-361](../done/slice-361-struktur-der-modellregeln-festlegen.md).
- Keine Datensätze (`records`, `recordKind`) im Prüffall —
  [slice-365](../in-progress/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md) nimmt sie nach `SPEC-384` Nr. 4
  b) an.
- Keine Wahrheitswerte und Wertformen nach `SPEC-460` Nr. 4 — die Abweichung trägt
  [slice-364](../done/slice-364-ausdruecke-und-werte-des-modells-angleichen.md).
- Keine Änderung am Lastenheft — die Punkte sind technische Festlegungen der Prüffälle.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Eine Entscheidung des Architects legt in `SPEC-384` Nr. 4 je Punkt aus §1 eine Zusage oder ausdrücklich die
      Freiheit fest, mit Zeile in der Historie; eine ADR nur, wenn der Weg Architektur-Wirkung hat, dann mit `SPEC-384`
      in `Schärft:`.
- [x] Leser und Fälle folgen dem Satz: je Punkt ein Fall zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell); die Proben aus §1 werden rot oder sind
      mit dem Satz äquivalent; jedes Glied einzeln mutiert in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
- [x] `make gates` grün; ändert sich ein Auslöser, fährt die Closure die bestehenden E2E-Targets nach
      [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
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
| `spec/specification.md` (`SPEC-384` Nr. 4, `SPEC-387` Nr. 9 b) (1), Historie) | update | Entscheidung des Architects (unten) |
| `blf/core/blf-policy/src/main/` (`ModelCaseReader`, `ModelPackageReader`) | update | Feldpfade nach (1), Doppel der Beziehungen nach (4), Element einer Liste |
| `blf/core/blf-policy/src/test/` (`ModelCaseReadTest`, `ModelFixture`) | update | Fälle zum Satz, Attribute mit Grenzen im Testaufbau |
| `blf/testing/blf-testing/src/test/` (`ModellKatalogTest`) | update | Feldpfad des Elements einer Liste |
| `docs/user/autorisierung-einrichten.md` (Form eines Prüffalls) | update | Doku folgt den neuen Verstößen |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Ausgang: Mutationstabelle in slice-343 §3. Heute weist der Code in jedem Punkt strenger ab oder entscheidet
  ohne Satz; ein Punkt, der frei wird, macht den Leser nachsichtiger.

**Entscheidung des Architects** (keine ADR: Jeder Satz legt Form, Feldpfad oder Verstoß eines Prüffalls fest und berührt
weder Modulgrenze noch Abhängigkeit noch eine Eigenschaft des Builds). Kein Punkt wird frei, bis auf die Länge eines
Textes, die der Leser heute nicht prüft. Jeder Satz folgt dem Leser, wie er heute annimmt und abweist; abweichen allein
Feldpfade, die `SPEC-387` Nr. 9 b) (1) schon festlegt. Damit nimmt der Leser kein Modell an, das er bisher abwies, und
weist keines ab, das er annahm (Risiko §6 tritt nicht ein). Der neue Satz steht in `SPEC-384` Nr. 4 e) (1) bis (6), die
Feldpfade der Doppel über mehrere Felder und des fehlenden `typeId` in `SPEC-387` Nr. 9 b) (1).

| Punkt aus §1 | Satz | Code |
|---|---|---|
| leere `caseId` | e) (1): mindestens ein Zeichen außerhalb des Leerraums; Leerraum sind die Zeichen, die `isBlank` des Lesers als Leerraum zählt (Kategorien `Zs`, `Zl`, `Zp`, U+0009 bis U+000D, U+001C bis U+001F) | unverändert |
| doppelte `caseId` (P14) | e) (1): zeichengleich zu einem früheren Fall; (1) nennt `testCases[<Index>].caseId` des späteren | `$.policyModel` → `caseId` des späteren |
| `typeId` der Ressource | e) (2): steht genau bei einer Art außer `TENANT`; (1) nennt `typeId`, beim Fehlen wie bei `objectId` | `resource` → `resource.typeId`; ohne Wert entfällt die Prüfung von `objectId` (4) |
| `objectId` nur bei `OBJECT` | e) (2): genau bei `OBJECT` | unverändert |
| `proposed`, `proposedRelations` nur bei `NEW` | e) (2) | unverändert |
| `action` zur Ressource | e) (3): Ressource der Aktion nach `SPEC-383` passt zur Anfrage | unverändert |
| Grenzen eines Attributs | e) (4): `@Range`, `@Decimal` an Wert und Element, `@Size` an Listen; Element nennt das Element; Länge eines Textes frei | Element einer `LIST<DECIMAL>` an `….amounts[<Index>]` statt am Attribut |
| doppelte Identität, Rolle | e) (5); (1) nennt `identityId` bzw. `roleId` des späteren Eintrags | am Eintrag → an der Kennung |
| doppelter Principal, doppeltes Objekt | e) (5): gleiches Paar `issuer`/`principalId` bzw. `typeId`/`objectId`; (1) nennt den späteren Eintrag | unverändert |
| Identität und Objekt mit gleicher Kennung | e) (5): Objekt des Typs `identity` mit der `identityId` einer Identität; (1) nennt den Eintrag in `objects` | `state` → `objects[<Index>]` |
| doppelte Beziehung | e) (5); (1) nennt den späteren Eintrag; nach (4) entfällt das Doppel, wenn ein Ende keinen Wert hat, auch weil ein Objekt keinen hat | `state` → `relations[<Index>]` |
| Wert konkret und unbestimmt | e) (6): Eintrag in `undetermined` mit Attribut aus `attributes` oder einem früheren Eintrag; Verstoß am Eintrag | unverändert |

Abweichung, die der Satz nicht schließt: Der Leser nimmt in e) (3) nur die Aktionen seines Profils an
(`object.*`, `attribute.*`, `relation.*`, `schema.read`, `rulepackage.*`, `policy.model.simulate`); sie trägt
[slice-365](../in-progress/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md). Ebenso `RECORD` und `recordKind`,
sodass e) (2) für `RECORD` keinen Fall hat.

**Matrix der Stände** (Erwartung aus dem Satz, nicht aus dem Ist; `C` = `$.policyModel.testCases`, `S` =
`C[0].state`, `Q` = `C[0].request`; A = keine Verstöße, V = genau die genannten Verstöße). Der Testaufbau bekommt für
die Grenzen den Typ `measure` ohne Relationen mit `score` (`INTEGER`, `@Range(0, 10)`), `weight` (`DECIMAL(4, 2)`,
`@Range(-1.5, 1.5)`), `slots` (`LIST<INTEGER>`, `@Size(1, 2)`), `parts` (`LIST<DECIMAL>`, `DECIMAL(3, 1)`,
`@Size(max 1)`) und `title` (`TEXT`, `@Size(max 3)`); die Typen der übrigen Fälle bleiben unverändert. Attribute einer
Identität, eines Objekts und `proposed` liest dieselbe Stelle (`value`).

| Zelle | Stand | Erwartung | Stelle |
|---|---|---|---|
| K1 | `caseId` `a`, ` a `, U+0085 | A | `SPEC-384` Nr. 4 e) (1) |
| K2 | `caseId` leer, ` `, U+00A0, U+2028, U+0009 U+001F | je V `C[0].caseId` | e) (1) |
| K3 | Fälle `a`, `b`, `a` | V `C[2].caseId` | e) (1); `SPEC-387` (1) Doppel |
| K4 | Fälle `a`, `a`, `a` | V `C[1].caseId`, `C[2].caseId` | e) (1); (1) |
| K5 | Fälle `a`, `A` | A | e) (1) zeichengleich |
| F1 | `OBJECT` ohne `typeId` | V `Q.resource.typeId` (nicht `objectId`) | e) (2); (1), (4) |
| F2 | `TENANT` mit `typeId` | V `Q.resource.typeId` | e) (2) |
| F3 | `NEW`, `ALL_OF_TYPE`, `ANY_OF_TYPE` ohne `typeId` | je V `Q.resource.typeId` | e) (2) |
| F4 | `ALL_OF_TYPE` und `ANY_OF_TYPE` mit `typeId`, `object.read` | A | e) (2) |
| F5 | `NEW` und `ALL_OF_TYPE` mit `objectId` | V `Q.resource.objectId` | e) (2) |
| F6 | `OBJECT` mit `proposed` bzw. `proposedRelations`; `ALL_OF_TYPE` mit `proposed` | V am Feld | e) (2) |
| A1 | `TENANT`: `schema.read`; `object.read` | A; V `Q.action` | e) (3) |
| A2 | mit `attributeId`: `attribute.read`; `object.read` | A; V `Q.action` | e) (3) |
| A3 | mit `relationTypeId` und `targetRef`: `relation.create`; `object.read` | A; V `Q.action` | e) (3) |
| A4 | ohne beide: `object.update`; `attribute.read`, `relation.create`, `schema.read` | A; je V `Q.action` | e) (3) |
| A5 | mit `attributeId`, `relationTypeId` und `targetRef`: `attribute.read` | A | e) (3) |
| B1 | `score` `0`, `10`; `-1`, `11` | A; V `S.objects[2].attributes.score` | e) (4) `@Range` |
| B2 | `weight` `-1.5`, `1.5`; `-1.51`, `1.51` | A; V am Attribut | e) (4) `@Range` an `DECIMAL` |
| B3 | `amount` von `document` (`DECIMAL(10, 6)`) `9999.999999`; `10000`, `0.0000001` | A; V am Attribut | e) (4) `@Decimal` |
| B4 | `slots` `[1]`, `[1, 2]`; `[]`, `[1, 2, 3]` | A; V `….slots` | e) (4) `@Size` |
| B5 | `parts` `[99.9]`; `[100]`, `[0.05]` | A; V `….parts[0]` | e) (4) Element |
| B6 | `parts` `[1, 2]`; `[1, 0.05]`; `[1, 2, 0.05]` | V `….parts`; V `….parts[1]` allein; V `….parts[2]` allein | e) (4) |
| B7 | `proposed` `score` `10`; `11` bei `NEW` | A; V `Q.resource.proposed.score` | e) (4) |
| B8 | `title` `abcd` | A | e) (4) Text frei |
| D1 | zwei Identitäten mit derselben `identityId` | V `S.identities[1].identityId` | e) (5); (1) |
| D2 | zwei Rollen mit derselben `roleId` | V `S.roles[1].roleId` | e) (5); (1) |
| D3 | zwei Principals gleich; anderer `principalId`; anderer `issuer` | V `S.principals[1]`; A; A | e) (5); (1) |
| D4 | Objekte `document`, `org_unit`, `document` mit gleicher Kennung; `org_unit` mit der Kennung des Dokuments | V `S.objects[2]`; A | e) (5); (1) |
| D5 | Objekt `identity` mit der `identityId` der Identität; Objekt `document` mit dieser Kennung | V `S.objects[2]`; A | e) (5); (1) |
| D6 | Beziehungen `e`, `e`; `e`, `e`, `e`; `e`, `e` ruhend; anderes Ziel | V `S.relations[1]`; V `[1]`, `[2]`; V `[1]`; A | e) (5); (1) |
| D7 | `e`, `e` neben einem Objekt mit unbekanntem Typ | V `S.objects[0].typeId` allein | e) (5); (4): die Enden haben keinen Wert |
| U1 | `name` in `attributes` und `undetermined` | V `S.objects[0].undetermined[0]` | e) (6) |
| U2 | `undetermined` `[name, name]` | V `….undetermined[1]` | e) (6) |
| U3 | `undetermined` `[name, rank]` ohne Werte | A | e) (6) |

`ModellKatalogTest` in `blf-testing` nennt für einen Listenwert danach `….attributes.amounts[0]` (B5 über den Katalog).
Die Fälle tragen `@spec SPEC-384 Nr. 4 e)` mit dem Glied und den Tag der Kennung
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) mit `e)`, ohne Kriterium: Kein Kriterium von
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) prüft die Struktur eines Prüffalls.

**Mutationsproben** nach dem Commit der Fälle im Wegwerfbaum `open-iam-s362-mut` neben dem Repo, je Probe
`:blf-policy:test` mit `ModelCaseReadTest` und `ModelViolationReportTest` bzw. `:blf-testing:test` mit
`ModellKatalogTest`: C02 (leere `caseId` angenommen), `isBlank` als `isEmpty`, als `Character.isWhitespace` je Zeichen,
U+0085 als Leerraum; P14 (Doppel angenommen), Doppel am früheren Fall, an `$.policyModel`; C47 (`typeId` ungeprüft),
C47b (`typeId` bei `OBJECT` entbehrlich), Verstoß an `resource`, `typeId` mit Verstoß behält den Wert; C49, C54b, C62;
C67 bis C71, C85, C86, Vorrang der Relation vor dem Attribut; C79 (Grenze ungeprüft), Element am Attribut, Element
ungeprüft, `@Size` auch neben einem Element mit Verstoß; Doppel in `entries` angenommen, Doppel von Identität und Rolle
am Eintrag; C06 (Identität und Objekt angenommen), an `state`; C42 (doppelte Beziehung angenommen), an `state`, auch
ohne Wert von `objects`, mit `dormant` verglichen; C13 und je eines seiner beiden Glieder.

**Ergebnis der Mutationsproben** (Wegwerfbaum auf `d23a59779`, Grundlauf grün; je Probe `:blf-policy:test` mit
`ModelCaseReadTest`, `ModelViolationReportTest` und `ModelPackageReadTest`, 6G): Alle 38 Proben enden mit Exit 1,
jede rot an ihrem Fall — C02 bis C02d und P14 bis P14c an „caseId traegt ein Zeichen ausserhalb des Leerraums …“ (C02
dazu an „ungueltige Kennungen sind kein Doppel“), C47 bis C47d, C49, C54b, C54c und C62 an „Felder der Ressource
stehen je Art“, C67 bis C71, C69b, C85 und C86 an „Aktion passt zur Ressource der Anfrage“ (C67, C71 und C86 dazu an
„Verweise der Anfrage auf nicht gefuehrte Objekte …“), C79 bis C79d an „Werte halten die Grenzen ihres Attributs“,
D01, D02, C06, C06b und C42 bis C42d an „Ausgangslage nennt keinen Eintrag zweimal“, C13 bis C13b an „ein Wert ist
nicht zugleich konkret und unbestimmt“. C42c (Doppel der Beziehungen auch ohne Wert von `objects`) ist die Probe M2,
die [slice-411](../done/slice-411-jede-lese-regel-des-modellberichts-in-beiden-richtungen-belegen.md)
als N-2 nennt;
die Zelle D7 hält sie. Der Wegwerfbaum ist entfernt.

Gelesen wurden: `SPEC-384` Nr. 1 bis 5, `SPEC-382` Nr. 1 h), `SPEC-383` (Spalte Ressource, Nr. 2), `SPEC-460` Nr. 4,
`SPEC-253` Nr. 3, `SPEC-254` Nr. 1 und 2, `SPEC-387` Nr. 9 b) (1) bis (4), `SPEC-542` Anm. 10 Nr. 7, `SPEC-545`
Anm. 12 und [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) bis k) mit den Kriterien.
Boundary- und Negative-Kriterien von [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell): Negative
(Aktivierung) hält der Prüffall ohne Ausgangslage nicht und berührt kein Satz; die übrigen betreffen die Auswertung.

**Benannt statt gebaut:** Doppel innerhalb eines Eintrags (`assignedTo`, `systemRoles`, `owners`, `permissions` von
`call`, `proposedRelations`) nennt §1 nicht; der Leser legt sie zusammen bzw. nimmt sie an, und kein Satz sagt es.
Träger: [slice-415](../done/slice-415-doppel-innerhalb-eines-eintrags-eines-prueffalls-festlegen.md).

Auslöser der E2E nach `SPEC-542` Anm. 10 Nr. 7 ändert der Diff nicht (kein Pfad unter `referenzanwendung/` oder
`tools/repo/`); der Leser nimmt dieselbe Menge an Modellen an wie vorher.

**Nacharbeit nach dem Review** (Report `docs/reviews/2026-12-13-slice-362-review.md`, F-1 bis F-3, I-1):

- F-1: e) (2) und (3) nennen die Arten einzeln und sagen für `RECORD` nichts. (3) zählt allein Verstöße auf, deren
  Ressource nach `SPEC-383` nicht zur Anfrage passt: `pseudonym.query` außer bei `ALL_OF_TYPE`, eine Aktion außerhalb
  von `SPEC-383` und eine, deren Ressource allein `T`, `R(art)`, die Installation, `O` mit `attributeId` oder das
  Quellobjekt mit `relationTypeId` und `targetId` ist. Ob eine Aktion, deren Ressource ein Objekt bestimmter Art ist
  (`O` Identität, Rolle, Einheit, Angebot, Auftrag), allein an einem Typ dieser Art passt, legt (3) nicht fest. Diese
  Frage und die Struktur der Ressource `RECORD` (Felder, passende Aktionen `R(art)`) trägt
  [slice-365](../in-progress/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md), sein §1 nennt sie. Einen Fall
  für `RECORD` gibt es nicht: Der Leser weist `RECORD` an `kind` ab, das ist die Abweichung im Profil, und danach hat
  `kind` keinen Wert, sodass er aus (2) und (3) nichts prüft. `SPEC-387` Nr. 9 b) (1) und die Nutzerdoku ziehen die
  Arten nach.
- F-2: Fälle D8 bis D10 für die Richtung, in der eine Kennung ohne Wert das Doppel nicht aufhebt.
- F-3: K2 nennt U+2029, U+000B, U+000C, U+000D und U+001C.
- I-1: [slice-411](../done/slice-411-jede-lese-regel-des-modellberichts-in-beiden-richtungen-belegen.md)
  §6 nennt, dass
  D7 die Probe N-2 trägt.

**Quantoren der Klasse, Glied für Glied** (Leser: `ModelCaseReader`, `ModelPackageReader`; „hält“ = Leser und
übrige Spec sagen dasselbe, „Profil“ = der Leser weist strenger ab, Träger
[slice-365](../in-progress/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md)):

| Stelle | Quantor | Gegen | Ergebnis |
|---|---|---|---|
| e) (1) | „ohne ein Zeichen außerhalb des Leerraums“ | `isBlank`; `Char.isWhitespace` | hält; K2 nennt jedes Glied der Menge |
| e) (1) | „ein früherer Fall zeichengleich“ | `duplicates` über `caseId` ohne Verstoß | hält; zwei leere `caseId` tragen ihren Verstoß an demselben Pfad |
| e) (2) | „bei einer anderen Art“ (`typeId` fehlt, `objectId` steht) | `SPEC-384` Nr. 2 `{ recordKind }`, `SPEC-382` Nr. 1 h) | **zu weit** (F-1): jetzt die Arten einzeln, `RECORD` ausgenommen |
| e) (2) | „bei einer anderen Art als `NEW`“ (`proposed`) | wie oben | **zu weit**: `RECORD` ausgenommen |
| e) (3) | „Bei `TENANT` … der Ressource `T`“ | `SPEC-383`; `TENANT_ACTIONS` | hält als Verstoß-Satz; Profil für die übrigen `T`-Aktionen |
| e) (3) | „bei jeder anderen Art“ | `SPEC-383` `R(art)` | **zu weit** (F-1): `RECORD` ausgenommen |
| e) (3) | „mit `attributeId` eine der Ressource `O` mit `attributeId`“ | `pseudonym.query` allein `ALL_OF_TYPE` | **zu weit** (F-1): `pseudonym.query` außer bei `ALL_OF_TYPE` ist Verstoß |
| e) (3) | „ohne beide jede andere der Ressource `O`“ | `SPEC-383` `O` einer bestimmten Art; `T`/`O` je Gebrauch (`organisation.read`, `access.report.read`) | **zu weit**: nur noch Verstöße, die Art-Frage ausdrücklich offen |
| e) (4) | „eine Zahl“ | `SPEC-254` Nr. 1: `@Range` an `INTEGER` und `DECIMAL` | hält |
| e) (4) | „ein Element einer `LIST<DECIMAL>`“ | `SPEC-254` Nr. 2; `listValue` | hält |
| e) (4) | „eine Liste“ (`@Size`) | `LIST<INTEGER>`, `LIST<DECIMAL>`; `LIST<TEXT>` | hält; `LIST<TEXT>` Profil (Leser weist sie im Prüffall ab) |
| e) (4) | „in `attributes` oder `proposed`“ | Identität, Objekt, `proposed` über `value` | hält |
| e) (5) | jede der sechs Doppel-Arten | `entries`, `state`, `edges`; `SPEC-387` (4) „Ein Doppel liest die Werte, die es vergleicht“ | hält; D8 bis D10 belegen die Richtung ohne Wert (F-2) |
| e) (6) | „das `attributes` desselben Objekts führt oder ein früherer Eintrag nennt“ | `objects`; `SPEC-387` (4) „`undetermined` … außerdem `attributes`“ | hält: ohne Wert von `attributes` entfallen beide Glieder |
| `SPEC-387` (1) | „`typeId` bei einer anderen Art als `TENANT`“ | wie e) (2) | **zu weit**: jetzt die vier Arten |
| `SPEC-387` (1) | „ein Eintrag …, der einem früheren derselben Liste … gleicht“ | `entries`, `edges` | hält |
| `SPEC-387` (1) | „ein Eintrag in `objects` des Typs `identity` mit der `identityId` einer Identität“ | `state` | hält |
| Nutzerdoku | „bei einer Art außer `TENANT`“, „außer bei `OBJECT`“, „außer bei `NEW`“, „sonst … das Objekt“ | e) (2), (3) | **zu weit**: folgt jetzt e) |
| Nutzerdoku | „bei einer Liste auch ein Element außerhalb von `@Decimal`“ | e) (4) | hält; genauer: Liste von Dezimalzahlen |

**Matrix, Nacharbeit:**

| Zelle | Stand | Erwartung | Stelle |
|---|---|---|---|
| K2 | zusätzlich U+2029, U+000B, U+000C, U+000D, U+001C | je V `C[0].caseId` | e) (1) |
| A6 | `pseudonym.query` an `OBJECT` mit `attributeId`; unbekannte Aktion an `OBJECT`, mit `attributeId`, mit `relationTypeId`, an `TENANT`; `role.assign` und `tenant.manage` an `OBJECT`; `tenant.manage` an `TENANT`; `calculated.value.read` an `OBJECT` ohne `attributeId` | je V `Q.action` | e) (3) |
| D8 | Identitäten `x` (ungültig), `i`, `i`; Rollen ebenso; Principals mit ungültigem `issuer`, `p`, `p`; Objekte mit unbekanntem Typ, `d`, `u`, `d` | V am ersten Eintrag und am Doppel | e) (5); `SPEC-387` (4) |
| D9 | Objekt `identity` mit der `identityId` der Identität neben einem Objekt mit unbekanntem Typ; neben einer Identität mit ungültiger Kennung | V am ersten Eintrag und `S.objects[…]` | e) (5); (4) |
| D10 | Beziehungen: eine mit ungültiger `sourceId`, `e`, `e` | V `S.relations[0].sourceId`, `S.relations[2]` | e) (5); (4) |

Mutationen der Nacharbeit (Wegwerfbaum auf `a2bbb8e97`, je Probe `:blf-policy:test` mit `ModelCaseReadTest`,
`ModelViolationReportTest` und `ModelPackageReadTest`, 6G; Grundlauf grün): R1 (U+2029 kein Leerraum), R1b bis R1e
(je eines von U+000B, U+000C, U+000D, U+001C kein Leerraum) rot an „caseId traegt ein Zeichen ausserhalb des
Leerraums …“; R2 (Identität gegen Objekt allein bei `objects.complete`), R2b (allein bei `identities.complete`), R3
(Doppel in `entries` allein, solange jede Kennung einen Wert hatte), R4 (Doppel der Beziehungen allein, wenn jede
Beziehung einen Wert hat) rot an „Doppel bleibt neben einer Kennung ohne Wert“; A6a (`pseudonym.query` passt mit
`attributeId`), A6b (ohne beide passt jede Aktion außer denen von `TENANT`), A6c (`tenant.manage` passt bei
`TENANT`), A6d (bei `TENANT` passt jede Aktion außerhalb der Objekt-Aktionen), A6e und A6f (unbekannte Aktion passt mit
`attributeId` bzw. `relationTypeId`), A6g bis A6i (`role.assign`, `tenant.manage`, `calculated.*` passen ohne beide)
rot an „Aktion passt zur Ressource der Anfrage“. Alle 19 Proben enden mit Exit 1. Der Wegwerfbaum ist entfernt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice, der `blf-policy` ändert, liegt in `in-progress/`; aus
`wave-011-testabdeckung` hält weder slice-330 noch slice-331 `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Grenzen eines Attributs verlangen eine Festlegung über
  die Prüffälle hinaus (Typen nach `SPEC-460`); dann trennt der Planner sie ab.
- `in-progress` → `open` (blockiert): Ein Punkt braucht eine Änderung des Lastenhefts.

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

- Eine Zusage zu `action` und Ressource kann Prüffälle in ausgelieferten Modellen ungültig machen; der Plan sucht vor
  dem Code nach Modellen im Repo, die solche Fälle tragen. **Ausgang: entfallen** — kein
  Punkt wurde frei, jeder Satz folgt der Abweisung des Lesers (Entscheidung in §3), und der Leser nimmt dieselbe Menge
  Modelle an wie vorher. Beleg der Verifikation: `ModellKatalogTest` und alle Modelle des Repos laufen grün in
  `make test` (Exit 0, 46 von 48 Einheiten übernommen, zwei als Stichprobe gefahren).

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

- **Was hat funktioniert:** Die Entscheidung des Architects als Tabelle je Punkt aus §1 mit Satz und Code ließ keinen
  Punkt frei und nahm dem Leser keine Abweisung; die Matrix mit Zellen je Stand und die 38 Proben vor dem Review machten
  jedes geplante Glied rot. Die Tabelle „Quantoren der Klasse, Glied für Glied“ (Spalten Stelle, Quantor, Gegen,
  Ergebnis) schloss die Klasse nach dem Review in einem Durchgang. Keine ADR war nötig.
- **Was ging anders als geplant:** Der Satz folgte dem Leser statt der Tabelle seiner tragenden Stellen: e) (2) und (3)
  sagten „jede andere Art“ und „jede andere Aktion der Ressource `O`“ und schlossen `RECORD` und `pseudonym.query` mit
  `attributeId` ein (F-1, HIGH). Die Doppel aus e) (5) hatten Fälle nur für die Richtung „Doppel gilt“, nicht für
  „Kennung ohne Wert hebt das Doppel nicht auf“ (F-2, MEDIUM); K2 nannte nicht jedes Zeichen des Leerraums (F-3, LOW).
- **Doku-Update:** `SPEC-384` Nr. 4 e) (1) bis (6) und `SPEC-387` Nr. 9 b) (1) mit Zeile in der Historie;
  `docs/user/autorisierung-einrichten.md` führt die Verstöße eines Prüffalls und nennt für `RECORD` keine Festlegung.
- **Review:** [Review](../../../reviews/2026-12-13-slice-362-review.md) mit Nachschau, alle Befunde geschlossen.
  - F-1 (HIGH): behoben, e) (2) nennt die Arten einzeln, e) (3) zählt allein Verstöße auf, für `RECORD` legen beide
    nichts fest; die Quantoren-Tabelle in §3 las jedes Glied.
  - F-2 (MEDIUM): behoben, D8 bis D10; R2 bis R4 rot.
  - F-3 (LOW): behoben, K2 nennt U+2029, U+000B, U+000C, U+000D und U+001C; R1 bis R1e rot.
  - I-1 (INFO): behoben, slice-411 führt N-2 und die Gegenrichtung der Doppel als von diesem Slice belegt, §1 und §2
    sind abgeglichen (Zelle D7 mit Probe C42c, D8 bis D10).
- **Verifikation:** [Verifikation](../../../reviews/2026-12-13-slice-362-verifikation.md), Verdikt erfüllt, keine
  Befunde über INFO; drei eigene Mutanten V1 bis V3 rot.
  - V-1 (INFO): angenommen ohne Änderung; Spec, Leser und Fall folgen §3 und der Regel für Doppel.
  - V-2 (INFO): Plan und Review führten die Länge eines Textes verschieden (Plan: entschieden, Review: offen). Es gilt
    der Plan: Die Spezifikation lässt die Länge eines Textes frei (`SPEC-384` Nr. 4 e) (4)), Leser und Nutzerdoku
    stimmen zu.
  - V-3 (INFO): angenommen; die einzelnen Arten in e) (2) haben keinen eigenen Fall, weil der Leser allgemein
    `kind != OBJECT` bzw. `kind != NEW` prüft.
- **Risiko aus §6:** entfallen (Ausgang dort).
- **Übergaben mit Träger:** `RECORD`, `recordKind` und die Frage, ob eine Aktion der Ressource `O` einer bestimmten Art
  allein an einem Typ dieser Art passt, an
  [slice-365](../in-progress/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md); Doppel innerhalb eines Eintrags
  (`assignedTo`, `systemRoles`, `owners`, `permissions` von `call`, `proposedRelations`) an
  [slice-415](../done/slice-415-doppel-innerhalb-eines-eintrags-eines-prueffalls-festlegen.md); die Lese-Regeln des
  Berichts in beiden Richtungen an
  [slice-411](../done/slice-411-jede-lese-regel-des-modellberichts-in-beiden-richtungen-belegen.md),
  das D7 bis D10 als
  belegt führt. Alle drei Dateien liegen in `open/`, und ihre Verweise auf diesen Slice stimmen (slice-365 §1, slice-415
  §1 und §4, slice-411 §1 und §6).
- **Belege mit Commit:** `git merge main` in `095c53528`; ein Konflikt, allein in der Historie von
  `spec/specification.md` (zwei Zeilen vom selben Tag), beide Zeilen behalten, `stempel/` ohne Konflikt. Der Diff gegen
  `main` ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (keine Datei unter `referenzanwendung/` oder
  `tools/repo/`, kein Skript eines E2E-Targets, nichts am Rahmen); nach
  [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) entfallen die E2E-Läufe. Die Läufe
  nacheinander, je mit `systemd-run`-Deckel und `timeout`:
  - `make stempel-check` (8G) auf `881e0056b`: Exit 0, `make test` mit 32 von 48 Einheiten übernommen; es nannte die
    drei Stempel `integration-*` nach dem Merge als ungültig.
  - `make contract-test` (8G): Exit 0, 556 Fälle `PASS`, 0 `FAIL`.
  - `make integration-test` (8G): Exit 0, 5 Einheiten `PASS`; Stempel in `47bfe634b`.
  - `make gates` (12G) auf `47bfe634b`: Exit 0, darin `make stempel-check` „Selbstprobe und Stempel gueltig“ ohne
    Integrations- oder Generator-Einheit mit ungültigem Stempel, `make coverage-check` 0 Module unter der Untergrenze,
    `make umzugsbilanz` 0 Befunde; der Lauf schrieb keinen Stempel.
  - `make docs-check-host` (4G) auf dem Stand dieser Notiz: Exit 0.
- **Lerneintrag (benannte Spec-Lücke und geschärfte Lesart, nicht verkörpert):** Ein Satz, der aus dem Leser geschrieben
  wird, erbt dessen Profil als Aussage über die Spezifikation. „Der Satz folgt dem Leser, wie er heute annimmt und
  abweist“ war die Methode des Architect-Durchgangs, und sie erzeugte die Klasse: Der Leser nimmt weniger Aktionen und
  Arten an als `SPEC-383` und `SPEC-384` Nr. 2 zulassen, und „jede andere Art“ machte das Profil zur Zusage. Das Review
  fing es als HIGH, nicht der Durchgang, obwohl die Regel in `.claude/agents/architect.md` die Klasse schon nennt.
  Wirksam war, was danach kam: ein Satz, der **allein Verstöße aufzählt** (alles Übrige bleibt offen), das Profil des
  Lesers getrennt mit Träger (slice-365), und die Tabelle der Quantoren je Glied mit der Spalte „Gegen“, die die
  tragende Stelle nennt. Zur Regel gehört deshalb: Ist der Leser strenger als die Spezifikation, steht der Satz in
  Verstoß-Form und das Profil bei seinem Träger. Die Spec-Lücke („welche Aktion der Ressource `O` passt an welche Art“,
  Struktur von `RECORD`) hat mit slice-365 ihren Träger. Die Klasse steht mit diesem Slice bei vier Belegen (slice-361,
  slice-408, slice-409, slice-362) und bleibt bei ihrer Verkörperung; ob die Tabelle der Quantoren in die Vorlage des
  Architect-Durchgangs gehört, entscheidet der Mensch bei der Closure von wave-004.
- **Beobachtungs-Register:** `evidence/slice-362.md` ergänzt in
  - [`BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger`](../observations/BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger/observation.md)
    (F-1); verkörpert, vier Belege;
  - [`BEO-ALL/tragende-stelle-ohne-fall`](../observations/BEO-ALL/tragende-stelle-ohne-fall/observation.md) (F-2, F-3).

  I-2 und V-2 (Länge eines Textes) passen zu keiner Beobachtung des Registers so, dass sie denselben Fehler
  zählen; sie bleiben ohne Eintrag.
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
