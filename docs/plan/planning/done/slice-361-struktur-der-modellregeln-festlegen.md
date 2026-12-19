# Slice slice-361: Struktur der Modellregeln festlegen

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

**Berührte Spec-Stellen:** `SPEC-384` Nr. 1 bis 3 (Struktur, Regel, Prüfung des Inhalts) und Nr. 5 ·
`SPEC-385` Nr. 7 a) · `SPEC-387` Nr. 9 b) (1) (Feldpfad des doppelten geschützten Attributs und von `target.*` ohne
genau einen Zieltyp).

**Verantwortlich:** Claude (Zweig `slice-361`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `SPEC-384` Nr. 1 bis 3 legt fest, was die Struktur einer Regel des Modells heute offenlässt, und
`ModelPackageReader` und `ModelRelations` folgen dem Satz: der Standardwert von `onDenied`; ein Zieltyp einer
Relationsregel, der nicht zur Relation passt, und ein nicht eindeutiger Zieltyp einer Zielbedingung; ein leerer `path`
einer Regel; die Form von `ruleId` (`SPEC-461` gilt für Regelpakete) und von `definitionId`; ein doppeltes geschütztes
Attribut, eine leere und eine doppelte Aktion.

Spec-Lücken aus [slice-343](../done/wave-011-testabdeckung/slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md)
§6 (Verifikation
A-2). Die Mutationen P12, P21, P50, P64, P65, P115, R02 und R17 in slice-343 §3 blieben grün, weil keine Zusage den Fall
trägt. `onDenied` hat zwei Lesarten: Die Struktur in Nr. 1 führt es ohne `?`, `SPEC-385` Nr. 7 a) nennt „ohne Angabe
`HIDE`“; die Fälle von slice-343 folgen der Struktur (Code-Review F-6).

**Übernommen aus [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md)** §3 („Benannt statt
gebaut“): Legt der Satz einen dieser Verstöße fest, nennt sein Fall den Feldpfad nach `SPEC-387` Nr. 9 b) (1), und der
Leser folgt: beim doppelten geschützten Attribut den späteren Eintrag `protectedAttributes[<Index>]` (heute
`$.policyModel`), bei der doppelten Aktion den späteren Eintrag `actions[<Index>]` (heute `actions`), beim Zieltyp, der
nicht zur Relation passt, `target.typeId` (heute `target`).

**Übernommen aus [slice-363](../done/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md)**
§6: Seit der Bericht je Verstoß meldet, weist `RulePackageCatalog` bei der Übergabe mit dem ersten Eintrag der nach
`SPEC-387` Nr. 10 c) geordneten Liste ab. `SPEC-384` Nr. 3 und Nr. 5 legen nicht fest, welcher Code die Übergabe
abweist, wenn `RULE_PACKAGE_REJECTED` und `POLICY_RELATION_TARGET_MISSING` zugleich anstehen; der Durchgang legt es fest
oder hält die Freiheit ausdrücklich fest.

**Bündelung:** Alle Punkte liegen in der Struktur einer Regel (Nr. 1 bis 3) und in den Lesern `ModelPackageReader` und
`ModelRelations`; ein Architect-Durchgang über diese Struktur entscheidet sie zusammen. Die Prüffälle (Nr. 4) trägt
[slice-362](../done/slice-362-struktur-der-prueffaelle-festlegen.md),
weil sie eine eigene Struktur und einen eigenen
Leser
haben.

Zuerst ein **Architect-Durchgang**, danach folgen Leser und Fälle dem Satz.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Prüffälle — [slice-362](../done/slice-362-struktur-der-prueffaelle-festlegen.md).
- Kein Bericht eines Verstoßes (Form des Feldpfads, `ruleId`) —
  [slice-360](../done/slice-360-bericht-der-modellpruefung-festlegen.md).
- Keine Erweiterung der Aktionen, Ressourcen oder Ausdrücke —
  [slice-364](../done/slice-364-ausdruecke-und-werte-des-modells-angleichen.md) und
  [slice-365](../in-progress/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md) gleichen das Profil an die bestehenden
  Sätze an;
  hier geht es um offene Sätze.
- Keine Änderung am Lastenheft — die Punkte sind technische Festlegungen der Struktur.
- Keine Lese-Regeln aus `SPEC-387` Nr. 9 b) (4) und keine Fälle zu ihnen, in keiner Richtung, auch nicht für die neuen
  Verstöße dieses Slice (etwa was unter einem `target` mit unpassendem `typeId` noch geprüft wird):
  [slice-411](../done/slice-411-jede-lese-regel-des-modellberichts-in-beiden-richtungen-belegen.md)
  schließt die Klasse
  vollständig. Der Code folgt (4), wie es steht; dieser Slice belegt je neuer Festlegung den Verstoß bzw. die Annahme.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Eine Entscheidung des Architects legt in `SPEC-384` Nr. 1 bis 3 je Punkt aus §1 eine Zusage oder ausdrücklich die
      Freiheit fest, für `onDenied` zusammen mit `SPEC-385` Nr. 7 a), mit Zeile in der Historie; eine ADR nur, wenn der
      Weg Architektur-Wirkung hat, dann mit `SPEC-384` in `Schärft:`.
- [x] Leser und Fälle folgen dem Satz: je Punkt ein Fall zu
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) mit `RULE_PACKAGE_REJECTED` oder Annahme;
      die Proben P12, P21, P50, P64, P65, P115, R02 und R17 aus slice-343 §3 werden rot oder sind mit dem Satz
      äquivalent; jedes Glied einzeln mutiert in einem eigenen Arbeitsbaum (`AGENTS.md` §6).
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
| `spec/specification.md` (`SPEC-384` Nr. 1 bis 3 und Nr. 5, `SPEC-385` Nr. 7 a), `SPEC-387` Nr. 9 b) (1), Historie) | update | Entscheidung des Architects (unten) |
| `blf/core/blf-policy/src/main/` (`ModelPackageReader`) | update | Feldpfad der Doppel und des unpassenden Zieltyps folgt (1) |
| `blf/core/blf-policy/src/test/` (`ModelPackageReadTest`, `ModelDecisionTest`) | update | Fälle zum Satz |
| `blf/testing/blf-testing/src/test/` (`ModellWelt`, `ModellKatalogTest`) | update | Code der Abweisung bei mehreren Verstößen, Übergabe und Aktivierung |
| `docs/user/autorisierung-einrichten.md` | update | Doku folgt dem Wortlaut der neuen Sätze |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Ausgang: Mutationstabelle in slice-343 §3. Heute weist der Code in jedem Punkt strenger ab, als ein Satz es
  verlangt; ein Punkt, der frei wird, macht den Leser nachsichtiger.

**Entscheidung des Architects** (keine ADR: Jeder Satz legt Form, Feldpfad oder Code einer Abweisung fest und berührt
weder Modulgrenze noch Abhängigkeit noch eine Eigenschaft des Builds). Kein Punkt wird frei; jeder Satz folgt dem
Leser, wie er heute abweist, bis auf den Feldpfad dreier Verstöße, den (1) schon festlegt. Damit nimmt der Leser kein
Modell an, das er bisher abwies, und weist keines ab, das er annahm (Risiko §6 tritt nicht ein).

| Punkt aus §1 | Satz | Code |
|---|---|---|
| `onDenied` | Pflicht in jedem Eintrag (Nr. 1, wie die Struktur ohne `?`); `SPEC-385` Nr. 7 a) „ohne Angabe“ heißt: ein Attribut ohne Eintrag, allein mit `explicit` geschützt, ergibt beim Lesen ohne `ALLOW` `HIDE`. Stütze zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b) („legt das Modell fest, auch je geschütztem Attribut“), im Satz genannt: Jedes Attribut eines Typs kann einen Eintrag tragen, auch eines allein mit `explicit`, und `HIDE` gibt den Wert nicht preis | unverändert |
| Form von `ruleId` | `[a-z][a-z0-9_]{0,63}` wie bei Regelpaketen (`SPEC-461` Nr. 1), Verstoß am Feld `ruleId` mit dessen Wert nach (2) | unverändert |
| Form von `definitionId` | `[a-z][a-z0-9_]{0,63}` wie `id` einer Prozessdefinition (`SPEC-462`) | unverändert |
| leere und doppelte Aktion | Verstoß; leer nennt `actions`, ein Doppel nach (1) den späteren Eintrag `actions[<Index>]` | Doppel am Eintrag statt an `actions` |
| doppeltes geschütztes Attribut | Verstoß bei gleichem `typeId` und `attributeId`; (1) nennt den späteren Eintrag `protectedAttributes[<Index>]` | am Eintrag statt an `$.policyModel` |
| leerer `path` einer Regel | Verstoß an `path`; im `target` zählt ein leerer `path` wie ein fehlender (Nr. 2 f), wie heute) | unverändert |
| Zieltyp passt nicht zur Relation | Nr. 2 f) bestimmt die Zieltypen der Regel: die der Relationsarten in `relationTypes`, ohne `relationTypes` die aller Relationsarten des Typs der Ressource; `target.typeId` ist einer davon, Verstoß an `target.typeId` | an `target.typeId` statt an `target`; nach (4) hat `typeId` dann keinen Wert |
| nicht eindeutiger Zieltyp | ohne `typeId` beginnt `path` an einem der Zieltypen, und `target.*` verlangt genau einen; sonst Verstoß am Knoten des `attr` (Ergänzung in (1)) | unverändert |
| Code der Abweisung bei mehreren Verstößen (aus slice-363) | Nr. 5: Übergabe und Aktivierung weisen mit dem `code` des ersten Eintrags von `contentErrors` in der Ordnung nach `SPEC-387` Nr. 10 c) ab, `ruleId` und Feldpfad in der Meldung, soweit der Eintrag sie hat (beide sind in `contentErrors` optional) — so tut es `RulePackageCatalog` an beiden Stellen (`validateModel`) | unverändert |

**Matrix der Stände** (Erwartung aus dem Satz, nicht aus dem Ist; `R` = `$.policyModel.rules[1]`, `P` =
`$.policyModel.protectedAttributes`; A = keine Verstöße, V = genau der genannte Verstoß):

| Zelle | Stand | Erwartung | Stelle |
|---|---|---|---|
| O1 | Eintrag ohne `onDenied` | V `P[0].onDenied` (Fall der Pflichtfelder, besteht) | `SPEC-384` Nr. 1 |
| O2 | Lesen, `explicit`, ohne Eintrag, ohne benennende Erlaubnis | `HIDE` (Fall „explicit schuetzt …“, besteht) | `SPEC-385` Nr. 7 a) |
| O3 | Lesen, `explicit`, Eintrag `DENY`, ohne benennende Erlaubnis | `DENY` | `SPEC-385` Nr. 7 a) |
| I1 | `ruleId` `a` und 64 Zeichen | A | `SPEC-384` Nr. 1 |
| I2 | `ruleId` mit 65 Zeichen, leer, `1a`, `Ab`, `a-b` | V `R.ruleId` mit diesem Wert als `ruleId` | Nr. 1, Nr. 3; (1), (2) |
| D1 | `definitionId` `a` und 64 Zeichen | A | Nr. 1 |
| D2 | `definitionId` mit 65 Zeichen, leer, `1a`, `Ab` | V `R.process.definitionId` | Nr. 1, Nr. 3 |
| C1 | `actions` leer | V `R.actions` | Nr. 1, Nr. 3; (1) |
| C2 | `actions` `[object.read, object.update, object.read]` | V `R.actions[2]` | Nr. 1, Nr. 3; (1) Doppel |
| C3 | zwei verschiedene Aktionen | A (gültiges Modell, besteht) | Nr. 1 |
| G1 | zwei Einträge mit gleichem Paar, verschiedenem `onDenied` | V `P[1]` | Nr. 1, Nr. 3; (1) |
| G2 | drei Einträge, der dritte gleicht dem ersten | V `P[2]` | (1) späteres Vorkommen |
| G3 | gleicher Typ, verschiedene Attribute; verschiedener Typ, gleiches Attribut | A | Nr. 1 |
| W1 | `path` `[]` einer Regel an `document` und an `identity` | V `R.path` | Nr. 3 |
| W2 | `target` `{ typeId, path: [] }` einer Erlaubnis | A | Nr. 2 f) |
| T1 | `document`, ohne `relationTypes`, `target.typeId` `org_unit` bzw. `identity` | A | Nr. 2 f) |
| T2 | `document`, ohne `relationTypes`, `target.typeId` `role` | V `R.target.typeId` | Nr. 2 f), Nr. 3 |
| T3 | `document`, `relationTypes` `[document_owner]`, `target.typeId` `org_unit` | V `R.target.typeId` | Nr. 2 f), Nr. 3 |
| T4 | `document`, ohne `relationTypes` und `typeId`, `target.path` `[document_unit, identity_unit REVERSE]` (beginnt bei `document`) | V `R.target.path[0].relation` | Nr. 2 f) |
| U1 | `org_unit` (eine Relationsart), ohne `relationTypes` und `typeId`, `condition` über `target.name` | A | Nr. 2 f) |
| U2 | `document` (zwei Zieltypen), ohne `relationTypes` und `typeId`, `condition` über `target.name` | V `R.target.condition.args[0]` | Nr. 2 f), Nr. 3; (1) |
| U3 | wie U2 mit `relationTypes` `[document_owner]` und `target.department` | A (gültiges Modell, besteht) | Nr. 2 f) |
| K1 | Übergabe: `a_ziel` ohne `target`, `b_aktion` mit unbekannter Aktion | `POLICY_RELATION_TARGET_MISSING`, Meldung `a_ziel` mit Pfad | Nr. 5, `SPEC-387` Nr. 10 c) |
| K2 | Übergabe: dieselben Verstöße, Kennungen `b_ziel` und `a_aktion` | `RULE_PACKAGE_REJECTED`, Meldung `a_aktion` mit Pfad | Nr. 5 |
| K3 | Aktivierung eines entgegengenommenen Stands; `check` nennt `[MISSING a_ziel, REJECTED b_aktion]` bzw. `[REJECTED a_aktion, MISSING b_ziel]`, beide nach `SPEC-387` Nr. 10 c) geordnet | Code des ersten; aktiver Stand bleibt | Nr. 5 |

K3 braucht einen Bericht von `check` mit Inhaltsfehlern für einen Stand, den `checkCandidate` angenommen hat; der
Leser liefert ihn nur bei einer Änderung der Typen. `ModellWelt` bekommt dafür einen Ersatz des Berichts von `check`,
der allein `contentErrors` setzt; die Ordnung der Liste prüft der Compiler (slice-363), K1 und K2 prüfen beides
zusammen mit dem echten Leser.

**Mutationsproben** nach dem Commit der Fälle im Wegwerfbaum `open-iam-s361-mut` neben dem Repo, je Probe
`:blf-policy:test` mit `ModelPackageReadTest` und `ModelDecisionTest` bzw. `:blf-testing:test` mit
`ModellKatalogTest`: P12 (Doppel geschützter Attribute nicht geprüft), Doppel an `$.policyModel` bzw. am früheren
Eintrag; P21 (`ruleId` ungeprüft), `{0,62}`, `{0,64}`, erstes Zeichen `[a-z0-9]`; P115 und dieselben drei an
`definitionId`; P64 (leer zulässig), P65 (Doppel zulässig), Doppel an `actions`; R02 (leerer Weg zulässig), leerer Weg
im `target` als Weg geprüft; P50 (Zieltyp ungeprüft), Verstoß an `target`; R17 (`targets` ohne Quelltyp),
`singleOrNull` als `firstOrNull`; `onDenied`-Ersatz `DENY` statt `HIDE`, Eintrag bei `explicit` übergangen; in
`RulePackageCatalog` `lastOrNull`, Vorrang von `RULE_PACKAGE_REJECTED` bzw. `POLICY_RELATION_TARGET_MISSING`.

**Ergebnis der Mutationsproben** (Wegwerfbaum auf `80de9c131`, Grundläufe beider Test-Tasks grün): Alle 28 Proben
enden mit Exit 1, jede rot an ihrem Fall — P12 bis P12c an „doppeltes geschuetztes Attribut …“, P21 bis P21f an
„ruleId folgt …“, P115 bis P115e an „definitionId folgt …“, P64, P65 und P65b an „leere und doppelte Aktion …“, R02
und R02b an „leerer Weg einer Regel …“ (R02b dazu am bestehenden Fall des leeren Ziels), P50 und P50b an „Zieltyp
eines Ziels …“, R17 an diesem und „Attribut des Ziels verlangt genau einen Zieltyp“, `firstOrNull` an Letzterem, die
beiden Proben zu `onDenied` an „beim Lesen gilt onDenied des Eintrags …“ (der Ersatz `DENY` auch an „explicit
schuetzt …“, das Übergehen des Eintrags an „Verbot neben benannter Erlaubnis …“), die drei Proben in
`RulePackageCatalog` an beiden Fällen der Übergabe und Aktivierung. R02 an `document` allein bliebe gleichwertig
(der leere Weg endet nicht bei `identity`, derselbe Feldpfad); die Zelle W1 führt deshalb auch `identity`.

Nach dem Review (F-1, F-4) nennt K3 allein geordnete Berichte, und ein Fall heißt nach `SPEC-385` Nr. 7 a) um. Die
drei Proben in `RulePackageCatalog` laufen im Wegwerfbaum auf `d689e8f50` erneut (Grundlauf grün): `lastOrNull` und
beide Vorränge enden mit Exit 1, rot an beiden Fällen der Übergabe und Aktivierung. Ein Katalog, der selbst nach
`SPEC-387` Nr. 10 c) ordnet, erfüllt den Satz und bleibt grün. Das Übergehen des Eintrags bei `explicit` ist rot an
„beim Lesen gilt onDenied des Eintrags …“ und am umbenannten Fall.

Nach der Verifikation (V-1) belegt T4 den Satz „Ohne `typeId` beginnt `path` an einem der Zieltypen“ mit dem Fall „Weg
des Ziels ohne Zieltyp beginnt an einem Zieltyp der Regel“. Probe V1 (in `restrictedTarget` wird der Anfang des Wegs
ohne `typeId` um den Typ der Ressource erweitert) läuft im Wegwerfbaum auf `feb7c079d` (Grundlauf grün): Exit 1, rot
am neuen Fall, dazu an „Attribut des Ziels verlangt genau einen Zieltyp“ und „gueltiges Modell mit jedem Regelteil hat
keinen Verstoss“.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `ModelDecisionTest` „Verbot neben benannter Erlaubnis ergibt onDenied des Modells“ | `ModelDecisionTest` „Verbot neben benannter Erlaubnis ergibt onDenied des Eintrags“ | Ziel hält alles |

**Benannt statt gebaut:** keine Lese-Regel aus (4) und kein Fall dazu (§1, slice-411). Doppelte `caseId` (P14) bleibt
bei slice-362.

Gelesen wurden: `SPEC-384` Nr. 1 bis 8, `SPEC-385` Nr. 1 und Nr. 7, `SPEC-387` Nr. 9 b) (1) bis (4) und Nr. 10 c) und
d), `SPEC-461` Nr. 1, `SPEC-462` (Form von `id`), `SPEC-542` Anm. 10 Nr. 7 und
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) bis g). Boundary- und Negative-Kriterien
von [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell): b) (je geschütztem Attribut
ausblenden oder verweigern) halten O1 bis O3; e) und c) berührt kein Satz.

Auslöser der E2E nach `SPEC-542` Anm. 10 Nr. 7 ändert der Diff nicht (kein Pfad unter `referenzanwendung/` oder
`tools/repo/`); der Leser nimmt dieselbe Menge an Modellen an wie vorher.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice, der `blf-policy` ändert, liegt in `in-progress/`; aus
`wave-011-testabdeckung` hält weder slice-330 noch slice-331 `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Punkt verlangt eine Änderung der Auswertung
  (`SPEC-385`) über `onDenied` hinaus; dann trennt der Planner ihn ab.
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

- Wird eine heute abgewiesene Form zulässig, nimmt der Leser Modelle an, die er bisher abwies; die Fälle aus
  slice-343 zu dieser Abweisung ändern sich mit. **Ausgang: entfallen** — kein Punkt wurde frei, jeder Satz folgt der
  Abweisung des Lesers (Entscheidung in §3); die Fälle aus slice-343 blieben bis auf den Feldpfad der drei Verstöße nach
  (1) gleich (Verifikation, DoD).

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
  Punkt frei und nahm dem Leser keine Abweisung; die Matrix O1 bis K3 und die 28 Proben vor dem Review machten jedes
  geplante Glied rot. Keine ADR war nötig.
- **Was ging anders als geplant:** Der Satz zum nicht eindeutigen Zieltyp hat zwei Glieder, die Matrix führte nur das
  zweite (U1 bis U3); das erste („ohne `typeId` beginnt `path` an einem der Zieltypen“) blieb bis zur Verifikation ohne
  Zelle (V-1). Zwei neue Sätze sagten mehr, als ihr Träger hält (F-2, F-3), und K3 hielt eine Liste fest, die kein
  vertragsgemäßer Compiler liefert (F-1).
- **Doku-Update:** `SPEC-384` Nr. 1, 2 b), 2 f), 3 und 5, `SPEC-385` Nr. 7 a), `SPEC-387` Nr. 9 b) (1) mit Zeile in der
  Historie; `docs/user/autorisierung-einrichten.md` folgt den neuen Sätzen.
- **Review:** [Review](../../../reviews/2026-12-13-slice-361-review.md), nicht blockierend, ohne Nachschau.
  - F-1 (LOW): behoben, K3 nennt allein geordnete Berichte; Proben in `RulePackageCatalog` erneut rot auf `d689e8f50`.
  - F-2 und F-3 (LOW, als Klasse über alle neuen Sätze): behoben, `SPEC-384` Nr. 5 „soweit der Eintrag sie hat“, die
    Nutzerdoku begrenzt „mindestens einen Schritt“ auf `path` der Regel.
  - F-4 (LOW): behoben, die Testquelle spricht nicht mehr von „`onDenied` des Modells“; der umbenannte Fall steht in
    „Fall → Ziel“.
  - F-5 (INFO): behoben, `SPEC-384` Nr. 1 nennt die Stütze der Lesart in
    [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b).
  - F-6 (INFO): ohne Aktion.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-13-slice-361-verifikation.md), DoD bis auf V-1 und die
  Closure-Pflichten erfüllt, nicht blockierend.
  - V-1 (LOW): behoben, Zelle T4 und Fall „Weg des Ziels ohne Zieltyp beginnt an einem Zieltyp der Regel“ in
    `feb7c079d`, Probe V1 rot in §3 (`fa49ac998`).
  - V-2 (INFO): angenommen ohne Änderung; „eines Typs des Modells“ weicht nur nach der strengeren Seite ab.
  - V-3 (INFO): angenommen; V2 und V3 bleiben ohne Lücke an der Zusage grün.
  - V-4 (INFO): Die drei Stempel `integration-*` im Diff schrieb `make integration-test`, nicht `make gates`; an dieser
    Closure schrieb ihn `make integration-test` nach dem Merge von `main` erneut (Belege unten).
- **Risiko aus §6:** entfallen (Ausgang dort).
- **Übergaben mit Träger:** die Lese-Regeln nach `SPEC-387` Nr. 9 b) (4) für die neuen Verstöße (§1) an
  [slice-411](../done/slice-411-jede-lese-regel-des-modellberichts-in-beiden-richtungen-belegen.md),
  das die Klasse
  vollständig schließt und die Passung von `target.typeId` in V-3 nennt; die doppelte `caseId` (P14) an
  [slice-362](../done/slice-362-struktur-der-prueffaelle-festlegen.md),
  das P14 und `testCases[<Index>].caseId` nennt.
  Der Code der Abweisung bei mehreren Verstößen, den slice-363 hierher übergab, steht in `SPEC-384` Nr. 5 mit K1 bis K3.
- **Belege mit Commit:** `git merge main` in `fa55425d4`, ohne Konflikt. Der Diff gegen `main` ändert keinen Auslöser
  nach `SPEC-542` Anm. 10 Nr. 7 (keine Datei unter `referenzanwendung/`, kein Skript eines E2E-Targets, nichts am
  Rahmen); nach [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) entfallen die
  E2E-Läufe. Die Läufe nacheinander, je mit `systemd-run`-Deckel und `timeout`:
  - `make stempel-check` (8G) auf `fa55425d4`: Exit 0, `make test` mit 34 von 48 Einheiten übernommen; es nannte die
    drei Stempel `integration-*` nach dem Merge als ungültig.
  - `make contract-test` (8G) auf `fa55425d4`: Exit 0, 556 Fälle `PASS`, 0 `FAIL`.
  - `make integration-test` (8G) auf `fa55425d4`: Exit 0, 5 Einheiten `PASS` — die drei Integrationseinheiten
    gelaufen, `ddl-blf-archive-postgresql` übernommen, `ddl-blf-persistence-postgresql` als Stichprobe; Stempel in
    `296e78c07`.
  - `make gates` (12G) auf `296e78c07`: Exit 0, darin `make stempel-check` „Selbstprobe und Stempel gueltig“ ohne
    Integrations- oder Generator-Einheit mit ungültigem Stempel, `make coverage-check` 0 Module unter der Untergrenze,
    `make umzugsbilanz` 0 Befunde.
  - `make docs-check-host` (4G) auf dem Stand dieser Notiz: Exit 0.
- **Lerneintrag (geschärfte Regel, benannt, nicht verkörpert):** Ein Slice, der Sätze der Spezifikation schreibt und
  ihnen Fälle folgen lässt, führt neben der Matrix die Satztabelle der Planner-Regel seit slice-331 auch für die
  eigenen neuen Sätze: je Glied eines Satzes (durch „und“ verbundene Aussagen getrennt) eine Zelle oder eine Probe. Die
  Matrix war nach Punkten aus §1 geschnitten, nicht nach Gliedern; so blieb ein Glied bis V-1 ohne Zelle. Die Regel
  bleibt Lesestoff, bis `BEO-ALL/tragende-stelle-ohne-fall` an der Closure von wave-004 den geplanten zweiten Zielort
  bekommt.
- **Neuer Fund, nicht aus dem Diff:** `EngineContractsTest` „nach dem Fall haelt ein voller Puffer keinen Aufrufer des
  Testdoubles mehr“ war in einem `make gates` des Implementers rot (`[0, 0, 1, 0]`), der nächste Lauf auf demselben
  Stand grün. Zweiter Fund nach slice-401; Träger
  [slice-414](../done/wave-011-testabdeckung/slice-414-fall-zum-vollen-puffer-unter-last-stabil-machen.md).
- **Beobachtungs-Register:** `evidence/slice-361.md` ergänzt in
  - [`BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger`](../observations/BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger/observation.md)
    (F-2, F-3); drei Belege, über der Schwelle, gelesen an der Closure von wave-004;
  - [`BEO-ALL/tragende-stelle-ohne-fall`](../observations/BEO-ALL/tragende-stelle-ohne-fall/observation.md) (V-1);
  - [`BEO-ALL/flackernder-fall-unter-last`](../observations/BEO-ALL/flackernder-fall-unter-last/observation.md) (Fund
    oben, verkörpert; der Fall selbst hat mit slice-414 seinen Träger);
  - [`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt`](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/observation.md)
    (F-1).

  F-4 und F-5 (Wortlaut und Stütze der Lesart zu `onDenied`) passen zu keiner Beobachtung des Registers so, dass sie
  denselben Fehler zählen; sie bleiben ohne Eintrag.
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
`BEO-ALL/lesart-ohne-kennzeichnung-im-text` (verkörpert) — jede Lesart steht als solche im Satz.

Alle berührten Sub-Areas GF.
