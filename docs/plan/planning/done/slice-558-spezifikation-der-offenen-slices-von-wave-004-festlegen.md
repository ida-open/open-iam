# Slice slice-558: Spezifikation der offenen Slices von wave-004 festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) (j), Lastenheft 0.110.0) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
· [LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) ·
[LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) ·
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) ·
[LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) ·
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
Aus diesem Slice, angenommen:
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) ·
[ADR-0127](../../adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) ·
[ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) ·
[ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) ·
[ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) ·
[ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) ·
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md);
`ADR-0124` und `ADR-0126` sind im selben Slice abgelöst (ADR-Index). <!-- d-check:ignore (abgelöste ADR) -->

**Berührte Spec-Stellen** (gegen `git diff main...HEAD` am 2026-12-19 gehalten; je Frage nennt die Spalte
„Spec-Stelle“ der Fragentabelle in §3 die Nummer):

- Lastenheft 0.110.0: [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und m),
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m) mit Kriterien, Glossar, Historie.
- Spezifikation: `SPEC-004`, `SPEC-057`, `SPEC-082` (`ARCH-NEG-41`, `-42`), `SPEC-085`, `SPEC-087`, `SPEC-107`,
  `SPEC-113`, `SPEC-119`, `SPEC-123` bis `SPEC-125`, `SPEC-128`, `SPEC-129`, `SPEC-137`, `SPEC-172`, `SPEC-204`,
  `SPEC-222`, `SPEC-235`, `SPEC-236`, `SPEC-239`, `SPEC-240`, `SPEC-253`, `SPEC-256`, `SPEC-279`, `SPEC-280`,
  `SPEC-299` bis `SPEC-301`, `SPEC-304`, `SPEC-309` bis `SPEC-311`, `SPEC-314`, `SPEC-336`, `SPEC-338` bis
  `SPEC-341`, `SPEC-346`, `SPEC-348`, `SPEC-349`, `SPEC-356`, `SPEC-357`, `SPEC-359`, `SPEC-360`, `SPEC-362`,
  `SPEC-365`, `SPEC-366`, `SPEC-368`, `SPEC-382` bis `SPEC-389`, `SPEC-391`, `SPEC-392`, `SPEC-399`, `SPEC-401` bis
  `SPEC-404`, `SPEC-406`, `SPEC-411`, `SPEC-412`, `SPEC-423` bis `SPEC-425`, `SPEC-428`, `SPEC-440`, `SPEC-441`,
  `SPEC-443`, `SPEC-445`, `SPEC-446`, `SPEC-454`, `SPEC-455`, `SPEC-457`, `SPEC-460` bis `SPEC-462`, `SPEC-483`,
  `SPEC-486`, `SPEC-500`, `SPEC-501`, `SPEC-531`, `SPEC-532` Anm. 7 Nr. 1, `SPEC-982` bis `SPEC-984`, `SPEC-992`,
  `SPEC-993`, `SPEC-994` (neu, mit `CNF-01` bis `CNF-07`), Bedrohungsregister `THR-046` und `SEC-53`, Historie.
- Sicht: `ARC-002`, `ARC-004`, `ARC-008`, `ARC-086`, `ARC-088`, Vertragstabelle und Pflichtverträge.
- Gelesen, nicht geändert: `SPEC-465` Nr. 4 (F02), `SPEC-061` (Modul-Abhängigkeitsregeln, CR-Abgleich).

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-558`

**Autor:** Claude (Planner). **Datum:** 2026-12-18.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Bevor ein weiterer Bau-Slice von `wave-004-kern` startet, beantworten `spec/specification.md` und, wo
nötig, `spec/architecture.md` jede Frage, die die offenen Slices der Welle noch an die Spezifikation stellen, als
Zielbild. Danach trägt kein offener Slice der Welle mehr einen Architect-Teil, und jeder baut gegen festgelegte Stellen.

**Rolle:** Architect, der die Stellen festlegt und die Pläne der Herkunfts-Slices nachzieht; danach ein Spec-Review
nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) mit höchstens einer Nachschau. Der Slice
schreibt keinen Code.

**Anlass:** Entscheidung des Operators vom 2026-12-18: Die Spezifikation ist Zielbild, der Code folgt ihr. Die offenen
Slices der Welle tragen 77 Fragen an die Spezifikation (Tabelle in §3; F76 und F77 kamen im Durchgang hinzu):
Lesarten A/B oder 1 bis 3, Stellen, zu denen die Spezifikation schweigt, Abweichungen zwischen Spezifikation und Code,
Architect-Teile vor dem Code und Startbedingungen der Form „der Architect hat die Lesart genannt“. Bisher fiel jede
Antwort erst im Bau-Slice; ein Durchgang legt sie jetzt vor dem Bau fest.

**Gegenstand:** Gelesen sind die 36 offenen Slices der Welle in `open/` und
`slice-557` auf dem Zweig `slice-555` (Messbefehl in §3). 17 von ihnen tragen mindestens eine Frage, 20 keine (Liste
in §3). Die Entscheidungs-Slices `slice-375`, `slice-378`, `slice-415`, `slice-434`, `slice-435`, `slice-436`,
`slice-446`, `slice-448` und `slice-452` verlieren ihren Festlegungs-Teil an diesen Slice; was sie danach bauen
(Fälle, Tags, Code), bleibt ihr Gegenstand. Sie bleiben in `open/`.

**Bündelung:** Die Fragen liegen in fünf Gebieten (Zählung in §3). Nach der Regel „Ein Slice mit
Entscheidungsgegenstand bleibt getrennt“ trägt der Slice höchstens drei Liefer-Punkte, und der Operator will einen
Slice, keine Zerlegung. Deshalb drei Bündel:

- **Prozesskern** (Engine, Prozess, Regelpaket-Katalog) allein: das größte Gebiet, und seine Fragen hängen
  aneinander (`slice-528` d) ist Eingang von `slice-545`, `slice-528` b) legt die Übergabe für `slice-297` fest,
  `slice-446` Nr. 5 fällt mit `slice-434` Nr. 2 und Nr. 13 zusammen).
- **Policy und Modell** mit **Provisionierung und IAM**: Beide fragen, was die Lesesicht und die Berechtigungen einem
  Vorgang erlauben (`SPEC-382` bis `SPEC-388`, `SPEC-137`, `SPEC-253`, `SPEC-339`); die IAM-Fragen sind wenige und
  berühren keine Stelle des Prozesskerns oder der Persistenzverträge.
- **Persistenz, API und Archiv** mit **Sonstiges** (Testkit und Vertragsbericht): Die Fragen von „Sonstiges“ betreffen
  Doubles und Vertragsfälle der Ports (`SPEC-087`, `SPEC-299`, `SPEC-454` Nr. 12, `SPEC-455`). Sie stellen dieselbe
  Frage wie die Persistenzfälle: Was sagt ein Vertragsfall zu, und was ist nur Ist des Doubles oder Adapters?

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Code, keine Fälle, keine Tags, kein Bau — den tragen die Herkunfts-Slices nach der Festlegung; ein Slice, der
  festlegt und baut, prüfte seine Festlegung am eigenen Code.
- `slice-555` und `slice-556` — ihre Spezifikation ist schon geschärft; sie laufen weiter und sind vom Halt in §4
  ausgenommen.
- Keine Änderung am Lastenheft — eine Frage, die es berührt, sammelt §6 als Operator-Frage oder als CR-Bedarf nach
  [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md); der Slice entscheidet sie nicht.
  Planänderung 2026-12-19: Der Operator hat den Wortlaut 0.110.0 zu
  [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) freigegeben; er liegt als eigener,
  reviewter Commit `cd577baff` auf diesem Zweig (Review `docs/reviews/2026-12-19-slice-558-review-cr-abgleich.md`);
  `8d9d10894` setzt danach den Verweis seiner Historie-Zeile auf „—“ (V-7 der Verifikation), ohne den Wortlaut zu
  ändern.
- Keine Annahme einer ADR — eine Frage mit Architekturwirkung liegt als ADR mit Status `Proposed` vor; annehmen kann
  allein der Operator.
- Keine Fragen außerhalb von `wave-004-kern` — die zweite Frage von
  [slice-412](../open/slice-412-offene-fragen-der-betreiberbindung-entscheiden.md) (Reaktivierung des Mandanten) bleibt
  dort;
  nur seine erste Frage fällt mit `slice-446` Nr. 2 zusammen und bekommt einen Verweis auf die Stelle.
- Kein Wechsel des Lifecycle-Zustands eines Herkunfts-Slice — sie bleiben in `open/`; der Slice ändert allein ihren
  Inhalt.
- Keine Prüfung der Risiken in §6 der Bau-Slices als Spec-Frage — sie sind Risiken der Lieferung
  (Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken). Findet der Architect beim Durchgang dennoch
  eine Stelle ohne Antwort, nimmt §3 sie als weitere Zeile auf (Planänderung mit Datum).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

Für jeden Liefer-Punkt gilt dieselbe Form. Jede Frage seines Gebiets aus der Tabelle in §3 ist in
`spec/specification.md` entschieden, und wo die Antwort eine Komponente oder Schnittstelle ändert, auch in
`spec/architecture.md`. Jede Festlegung hat eine Zeile in der Historie. Je Frage nennt §3 die festgelegte Stelle und
die verworfene Lesart mit Grund. Das Lastenheft sticht. Kein Spec-Satz nennt eine ADR, einen Slice oder eine Welle,
auch nicht in der Historie (Decken-Regel). Jeder Herkunfts-Slice des Gebiets verliert danach seinen Architect-Teil:
§1 und §2 verweisen auf die festgelegten Stellen, §3 nennt sie in der Datei-Tabelle, und eine Startbedingung der Form
„der Architect hat …“ entfällt.

### Liefer-Punkte

- [x] **Prozesskern** (31 Fragen): entschieden, Herkunfts-Slices `slice-061`, `slice-290`, `slice-434`, `slice-528`,
      `slice-530` und `slice-446` (Nr. 3 und 5) nachgezogen. `slice-297` und `slice-545` verweisen auf die Antworten
      zu `slice-528` b) und d), die sie als Eingang nehmen.
- [x] **Policy, Modell, Provisionierung und IAM** (20 Fragen): entschieden, Herkunfts-Slices `slice-315`, `slice-365`,
      `slice-375`, `slice-377`, `slice-378`, `slice-415`, `slice-452`, `slice-435`, `slice-436`, `slice-529`,
      `slice-446` (Nr. 2, 6 und 9) und `slice-448` (Nr. 18) nachgezogen. `slice-412` verweist bei seiner ersten Frage
      auf die Stelle zu `slice-446` Nr. 2.
- [x] **Persistenz, API, Archiv und Testkit** (26 Fragen): entschieden, Herkunfts-Slices `slice-448` (alle Nummern
      außer 18) und `slice-446` (Nr. 1, 4, 7, 8 und 10) nachgezogen. Die Festlegung zu `slice-557` steht in
      `SPEC-441` Nr. 9; seinen Plan zieht der Architect nach, sobald `slice-555` auf `main` liegt.

### Abnahme- und Closure-Pflichten

- [x] Satztabelle: §3 nennt nach dem letzten Spec-Commit jeden neuen oder geänderten Satz der Spezifikation und der
      Sicht mit seinem Ausgang: Frage der Tabelle und Herkunfts-Slice, der ihn als Fall baut, oder Ausnahme mit Grund
      (etwa ein Satz, der allein klarstellt und keinen Fall verlangt).
- [x] Lastenheft: Der Diff ändert `spec/lastenheft.md` allein in den Commits `cd577baff` und `8d9d10894` (Version
      0.110.0, [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und m),
      [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m)), mit dem Wortlaut, den der
      Operator freigegeben hat (Planänderung 2026-12-19, §1); `8d9d10894` setzt allein den Verweis der Historie-Zeile
      auf „—“. Jede weitere Frage, deren Antwort eine neue Zusage
      bräuchte, den Wortlaut des Lastenhefts einschränkte oder ihm widerspräche, steht in §6 als Operator-Frage oder
      CR-Bedarf nach [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md), mit
      Herkunfts-Slice; ihre Festlegung folgt erst der Antwort des Operators.
- [x] ADR: Eine Frage mit Architekturwirkung liegt als ADR mit Status `Proposed` vor, mit den Stellen in `Schärft:` und
      einer Zeile im [ADR-Index](../../adr/README.md). Beispiele sind neue Felder in `blf-api`, ein Zugriff von
      `blf-catalog` auf das Schema, Übergänge der Zustandsmaschine des Auftrags oder eine Ziel-Schnittstelle mit
      Feldern. Der Spec-Satz entsteht nach der Annahme durch den Operator. Ein Herkunfts-Slice baut nie gegen eine
      `Proposed`-ADR. Planänderung 2026-12-19: Ab
      [ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) ist der Spec-Entwurf
      vor der Annahme committet, ohne Historie-Zeile, und mit der ADR gemeinsam reviewt; die Historie-Zeile kam
      mit der Annahme (Regel in §7).
- [x] Spec-Review: Nach dem letzten Spec-Commit prüft ein unabhängiger Reviewer die geänderten Stellen nach
      [MR-005](../../../../harness/conventions/MR-005-spec-review.md) (`.harness/skills/reviewer.md`); der Report liegt
      unter `docs/reviews/`. Es gibt höchstens eine Nachschau. Ein Befund, der danach bleibt, steht als benannte Frage
      mit Träger in §7. Kein Self-Review (Modul 8). Planänderung 2026-12-19: Je Liefer-Punkt und je ADR gab es eine
      Nachschau; zu [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) wählte
      der Operator eine dritte Nachrunde, und für einzelne Befunde liefen gezielte
      Prüfungen. Der Ausgang steht in §6, Risiko 3.
- [x] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel;
      nennt es eine, fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die bestehenden E2E-Targets nach Nr. 1 dort
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)); nach §3 ändert er keinen.
- [x] Halt aufgehoben: Der Closure-Commit nimmt die Anschlussbedingung „Halt der Bau-Claims“ aus
      [wave-004-kern](../wave-004-kern.md) §4 zurück.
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
| `spec/specification.md` | update | Festlegung je Frage der Tabelle unten, Zeile in der Historie |
| `spec/architecture.md` | update, wo nötig | Komponente oder Schnittstelle, die eine Antwort ändert |
| `docs/plan/adr/` | neu, je Frage mit Architekturwirkung | ADR mit Status `Proposed`, Stellen in `Schärft:` |
| `docs/plan/adr/README.md` | update | Zeile je neuer ADR |
| Pläne der 17 Herkunfts-Slices in `docs/plan/planning/open/` | update | Architect-Teil entfällt, Verweis auf die Stellen |
| `slice-297`, `slice-545` in `docs/plan/planning/open/` | update | Verweis auf die Antworten zu `slice-528` b) und d) |
| `slice-412` in `docs/plan/planning/open/` | update | erste Frage verweist auf die Stelle zu `slice-446` Nr. 2 |
| Plan von `slice-557` | update nach dem Merge von `slice-555` | Verweis auf `SPEC-441` Nr. 9 |
| `docs/plan/planning/wave-004-kern.md` | update | Halt der Bau-Claims zurücknehmen (Closure) |
| `docs/reviews/` | neu | Report des Spec-Reviews und der Nachschau |
| `spec/lastenheft.md` | update (Planänderung 2026-12-19, §1) | Wortlaut 0.110.0, vom Operator freigegeben, eigener Commit |
| `slice-315`, `slice-514` in `docs/plan/planning/open/` | update | F77 bzw. F58: Verweis auf die festgelegten Stellen |
| `docs/plan/planning/observations/BEO-ALL/` | neu / update | Closure: Register fortgeschrieben (§7) |
| `.harness/skills/reviewer.md`, `.claude/agents/architect.md` | update | Closure: Steering-Loop-Eintrag (§7) |
| `docs/plan/planning/open/slice-560-…` | neu | Closure: Träger für N-3 des CR-Abgleichs (§7) |
| `docs/plan/planning/open/slice-561-…` bis `slice-565-…` | neu | Closure: Bau-Träger der ADRs zu F01b und F01c (§7) |
| `slice-061`, `slice-315` in `docs/plan/planning/open/`, `wave-004-kern.md` §4 und §5 | update | Closure: Träger und Folge eingetragen |
| `slice-534` in `docs/plan/planning/open/` | update | Abgrenzung gegen die Bau-Slices der ADRs zu F01b und F01c |
| `slice-315`, `slice-365`, `slice-366`, `slice-375`, `slice-377`, `slice-378`, `slice-434` bis `slice-436`, `slice-446`, `slice-448`, `slice-452`, `slice-523`, `slice-529`, `slice-545`, `slice-557`, `slice-561` in `docs/plan/planning/open/` | update | Nachzug nach der Verifikation (V-1): offene Wahl, Architect-Teil und bedingte Zeilen durch die festgelegten Stellen ersetzt |
| `docs/reviews/2026-12-19-slice-558-einordnung-wave-004.md` | neu | Einordnungsbericht des Koordinators als Eingang der Einsortierung nach dem Merge (§7) |

Kein Pfad unter `referenzanwendung/`, kein Code, kein Test: Der Diff ändert keinen Auslöser nach `SPEC-542` Anm. 10
Nr. 7.

**Messung des Bestands (2026-12-18, `main` auf `9471ccd59`):** Die Liste der offenen Slices liefert
`grep -l '^\*\*Welle:\*\*.*wave-004-kern' docs/plan/planning/open/*.md` (36 Dateien), dazu
`git show slice-555:docs/plan/planning/open/slice-557-abbruchzustand-nach-recordviolation-im-gebundenen-double.md`.
Gelesen sind §1, §2, §4 und §6 jedes Plans. Als Frage zählt eine Stelle, die der Plan selbst als offen,
als Lesart, als Abweichung zwischen Spezifikation und Code oder als Teil des Architects vor dem Code nennt. Ein
Risiko der Lieferung in §6 zählt nicht. Eine nummerierte Liste zählt je Nummer, Teile a) bis e) zählen je Teil.

**Gebiete:** PK Prozesskern (Engine, Prozess, Regelpaket-Katalog) · PM Policy und Modell · PI Provisionierung und
IAM · PAA Persistenz/API/Archiv · SO Sonstiges (Testkit und Vertragsbericht).

| Nr. | Frage | Herkunft | Spec-Stelle | Gebiet |
|---|---|---|---|---|
| F01 | Urheber gelesener Objekte und Beziehungen über Relationspfade, für jede Art von Auslöser | slice-061 | `SPEC-402`, `SPEC-462` | PK |
| F02 | Liest die Instanz bei `RelationChanged.v2` die Quelle der Relation, und als was | slice-061 | `SPEC-465` Nr. 4 | PK |
| F03 | Ende, Neustart und Lease eines Workers nach weitergereichtem `java.lang.Error` | slice-290 §6 | `SPEC-382` Nr. 1 b), `SPEC-486`, `SPEC-531` | PK |
| F04 | Aufwand der Vorschau: ein Schritt je gelesenem Zielobjekt | slice-434 Nr. 1 | `SPEC-388` Nr. 1 d), `SPEC-172` | PK |
| F05 | Reaktion auf eine ungültige Form im Tresorverweis beim Löschen | slice-434 Nr. 2 | `SPEC-235` Nr. 3 | PK |
| F06 | Reaktion auf vertragswidrige Eingaben der Lesesicht | slice-434 Nr. 3 | `SPEC-388` Nr. 1, `SPEC-441` Nr. 4 e) | PK |
| F07 | Verlorenes Compare-and-Set eines Vermerks, Ergebnis von `removeBlock` | slice-434 Nr. 4 | `SPEC-441` Nr. 6 d) | PK |
| F08 | Weitere `StoreViolation`-Codes beim Schreiben und Löschen eines Objekts | slice-434 Nr. 5 | `SPEC-441` Nr. 4 c) | PK |
| F09 | Andere Ablehnungscodes der Rechteprüfung der Neuberechnung | slice-434 Nr. 6 | `SPEC-386` Nr. 9 a) (3) | PK |
| F10 | Sperre des Objekts beim Aktualisieren (`forUpdate`) | slice-434 Nr. 7 | `SPEC-440` Nr. 5 g), `SPEC-441` Nr. 4 b), `SPEC-386` Nr. 6 | PK |
| F11 | Urheber bei einem bestehenden Vermerk (`causes`) | slice-434 Nr. 8 | `SPEC-386` Nr. 9 a) (2) | PK |
| F12 | Eingabe eines berechneten Attributs ohne Rechteprüfung des Aufrufers | slice-434 Nr. 9 | `SPEC-386` | PK |
| F13 | Fehler eines aufgelösten Relationspfads im `Evaluator`, fehlender vorbereiteter Pfad | slice-434 Nr. 10 | `SPEC-461` | PK |
| F14 | Reaktion auf verletzte Vorbedingungen des Schreibpfads | slice-434 Nr. 11 | `SPEC-440` | PK |
| F15 | Reihenfolge der Freigaben beim Löschen | slice-434 Nr. 12 | `SPEC-240` Nr. 1 | PK |
| F16 | Code bei Ausfall des Tresors, Lesart 1 bis 3 | slice-434 Nr. 13 | `SPEC-236` Nr. 5 und 8, `SPEC-441` Nr. 2 e) | PK |
| F17 | Reihenfolge der Fragen und Zählungen je Attribut | slice-434 Nr. 14 | `SPEC-385` Nr. 7, `SPEC-440` Nr. 4 a), `SPEC-236` Nr. 2 | PK |
| F18 | Ganzzahliges Ergebnis für ein berechnetes `DECIMAL`-Attribut | slice-434 Nr. 15 | `SPEC-460`, `SPEC-440` | PK |
| F19 | Sammlung mit anderem Elementtyp; unbekanntes Attribut des Zieltyps | slice-434 Nr. 16 | `SPEC-460` Nr. 3 c) | PK |
| F20 | Form der Reaktion auf eine Zeile eines anderen Mandanten aus dem Speicher | slice-434 Nr. 17 | `SPEC-300` Nr. 5 und 6, `SPEC-388` Nr. 1 | PK |
| F21 | Inhalt der Vergleichsinformation am `MutationGuard` | slice-434 Nr. 18 | `SPEC-366` Nr. 1 a), `SPEC-356` Nr. 7 | PK |
| F22 | Zahl der Lesungen der Schlüsselhistorie, Lesart A/B | slice-446 Nr. 3 | `SPEC-336` Nr. 4 | PK |
| F23 | Ungebundener Tresor beim Löschen, mit F05 und F16 | slice-446 Nr. 5 | `SPEC-236` Nr. 5, `SPEC-120`, `SPEC-235` Nr. 4 | PK |
| F24 | Deklaration von `properties`; Attribute und Typen bei Übergabe; Schemawechsel | slice-528 a) | `SPEC-457` Nr. 3, `SPEC-253` | PK |
| F25 | Werttypen in Deklaration und Übergabe, auch für Activities (`slice-297`) | slice-528 b) | `SPEC-460`, `SPEC-401` Nr. 1 | PK |
| F26 | Abgleich mit `SPEC-440` Nr. 2: `null`, berechnet, pseudonymisiert, `NO_EFFECT` | slice-528 c) | `SPEC-440` Nr. 2, `SPEC-401` Nr. 1 | PK |
| F27 | Attribut von `properties` als eigenes Feld, Eingang von `slice-545` | slice-528 d) | `SPEC-401` Nr. 4, `SPEC-457` Nr. 5 | PK |
| F28 | Widerspruch zwischen `E2E-055` und `SPEC-462` Nr. 4 (`title`) | slice-528 e) | `SPEC-462` Nr. 4 | PK |
| F29 | Quelle der Rolle eines Eintrags zum Bezug von `onlyBy`; eine Auswahl für beide Pfade | slice-530 a), b) | `SPEC-402` Nr. 9 | PK |
| F30 | Lesart gespeicherter Ursachen ohne Rolle | slice-530 §6 | `SPEC-402` Nr. 9 | PK |
| F31 | Felder der Ressource `RECORD` eines Prüffalls | slice-365 | `SPEC-384` Nr. 4 e) (2) | PM |
| F32 | Aktion, die zur Ressource `RECORD` passt (`R(art)`) | slice-365 | `SPEC-384` Nr. 4 e) (3), `SPEC-383` | PM |
| F33 | Passt eine Aktion mit Objekt-Ressource allein an einem Typ ihrer Art | slice-365 | `SPEC-383`, `SPEC-384` Nr. 4 e) (3) | PM |
| F34 | Lesart von „außerhalb von `exists`, `isNull` und `coalesce`“ | slice-375 | `SPEC-385` Nr. 4, `SPEC-460` Nr. 10 a), c) | PM |
| F35 | Gilt die Grenze von 38 Stellen für einen gelesenen `DECIMAL`, mit welchem Ergebnis | slice-375 | `SPEC-460` Nr. 7 a) | PM |
| F36 | Aufwand einer ruhenden Beziehung im Durchlauf ohne die ruhenden | slice-377 | `SPEC-385` Nr. 6 und 9 | PM |
| F37 | Aufwand einer vorgeschlagenen Beziehung, die nicht Anfang der Kette ist | slice-377 | `SPEC-385` Nr. 6 und 8 c) | PM |
| F38 | `active` wahr für eine Identität, die die Sicht nicht kennt | slice-378 | `SPEC-382` Nr. 1 c), `SPEC-385` Nr. 3 | PM |
| F39 | `explicit` an einer Frage außerhalb von `attribute.*` und `relation.*` | slice-378 | `SPEC-385` Nr. 7 | PM |
| F40 | Relationsfrage ohne oder mit unbekanntem Ziel: `DENY` oder `FAILED`, Kennung | slice-378 | `SPEC-385` | PM |
| F41 | Doppel innerhalb eines Eintrags eines Prüffalls, je Liste der fünf | slice-415 | `SPEC-384` Nr. 4 e) | PM |
| F42 | Ansatz eines Schritts: welche Felder des eigenen Schritts, Lesart A bis C | slice-452 | `SPEC-387` Nr. 9 b) (4) | PM |
| F43 | Zustand nach gescheitertem Schreiben des Kontos, Lesart 1 bis 3 | slice-435 | `SPEC-253` Nr. 10 c) | PI |
| F44 | Grenze „Feld ohne Felder“ beim ausstehenden Entzug, Lesart 1 bis 3 | slice-436 | `SPEC-137` Nr. 11 c), f), `SPEC-450` Nr. 2 h) | PI |
| F45 | Mandant ohne Zeile der Zeitzone bei der Initialisierung | slice-529 | `SPEC-339` Nr. 2, `SPEC-428` Nr. 3 e) | PI |
| F46 | Quellprofil mit unbekanntem `adapterType`, mit `slice-412` Q1 | slice-446 Nr. 2 | `SPEC-357` Nr. 2 | PI |
| F47 | Folge von `participantRequired` für die Löschung | slice-446 Nr. 6 | `SPEC-440` Nr. 6 i), `SPEC-253` Nr. 10 d) | PI |
| F48 | Ende einer Vormerkung in `planned` | slice-446 Nr. 9 | `SPEC-388` Nr. 1 e) (2), `SPEC-424` Nr. 4 | PI |
| F49 | Schließt „nach `SPEC-341` Nr. 10“ den Satz zur Voreinstellung ein | slice-448 Nr. 18 | `SPEC-349` Nr. 7, `SPEC-366` Nr. 10 | PI |
| F50 | Mandant des Entwurfs aus `seal` | slice-448 Nr. 1 | `SPEC-441` Nr. 2 g) | PAA |
| F51 | `typeId` je Art bei `TENANT` und `RECORD`, Abweisung im API-Typ | slice-448 Nr. 2 | `SPEC-382` Nr. 1, `SPEC-383` | PAA |
| F52 | Rollback-Fehler und Ausnahme der Prüfung beim Verleihen | slice-448 Nr. 3 | `SPEC-441` Nr. 2 h) (2) | PAA |
| F53 | Textform der Typen des Einlesens als Weg ins Log | slice-448 Nr. 4 | `SPEC-403` Nr. 3, `SPEC-128` | PAA |
| F54 | `limit` unter 1 bei `eraseTenant` jedes Speichers | slice-448 Nr. 5 | `SPEC-441` Nr. 4 d), `SPEC-236` g), `SPEC-446` Nr. 3 i) | PAA |
| F55 | Abweisung unbestimmter und pseudonymisierter Werte beim Binden | slice-448 Nr. 6 | `SPEC-256` Nr. 2, `SPEC-446` Nr. 3 h) | PAA |
| F56 | Schemaergänzung ohne Tabelle | slice-448 Nr. 7 | `SPEC-470` Nr. 2 | PAA |
| F57 | Bereichsregeln der Teilspalten der Zeitspalten der Outbox | slice-448 Nr. 8 | `SPEC-256` | PAA |
| F58 | Art der Abweisung in der Long-Darstellung der Prüfpunkte | slice-448 Nr. 9 | `SPEC-222` Nr. 2 c) | PAA |
| F59 | I-JSON, Kettengeltungsraum, `before` und `after` des Audits: Typ und Zeitpunkt | slice-448 Nr. 10 | `SPEC-123`, `SPEC-441` Nr. 2 g), `SPEC-314` Nr. 4 b) | PAA |
| F60 | Feldwerte des Abbruchs im Log | slice-448 Nr. 11 | `SPEC-382` Nr. 1 b), `SPEC-128` | PAA |
| F61 | Werfender Handler des Loggers | slice-448 Nr. 12 | `SPEC-382` Nr. 2 c), `SPEC-128` | PAA |
| F62 | JVM-Konstruktoren der Audit-Typen für Java-Aufrufer | slice-448 Nr. 13 | `SPEC-532` Anm. 7 | PAA |
| F63 | Gleichheit von `CauseSet`, Namensform der Codes, Standardmeldung, Paket der Ursache | slice-448 Nr. 14 | `SPEC-402` Nr. 1, `SPEC-204` Nr. 2, `SPEC-004` i) | PAA |
| F64 | Ist-Anteile getaggter Audit-Fälle | slice-448 Nr. 15 | `SPEC-239` Nr. 5, `SPEC-501` Nr. 7, `SPEC-366` Nr. 3, `SPEC-483` Nr. 9 d) | PAA |
| F65 | Einstellungen, Einrichtung und Bindung der Persistenz | slice-448 Nr. 16 | `SPEC-514`, `SPEC-515`, `SPEC-530`, `SPEC-236`, `SPEC-446` Nr. 3 h) | PAA |
| F66 | Zweige des Vorrats, SQL-Zustände der Transaktion | slice-448 Nr. 17 | `SPEC-441` Nr. 2 und 2 h) | PAA |
| F67 | Doppelter Relationsschlüssel auf der Altform | slice-448 Nr. 19 | `SPEC-441` Nr. 4 c) | PAA |
| F68 | `due` in der Zeile `PERS-CT-12` des Katalogs | slice-448 Nr. 20 | `SPEC-441` Nr. 6, Katalog | PAA |
| F69 | Ende erschöpfter Wiederholungen, Grenze der Wechsel der Sperre | slice-448 Nr. 21 | `SPEC-401` Nr. 3 c), `SPEC-441` Nr. 2 e), `SPEC-445` | PAA |
| F70 | Altbestand mit `subjects` beim Löschen | slice-446 Nr. 1 | `SPEC-443` Nr. 7 | PAA |
| F71 | Vertragsfall zur abgefangenen Indexverletzung in `execute` | slice-557 | `SPEC-441` Nr. 9, `SPEC-446` Nr. 3 g) | PAA |
| F72 | Gewöhnliche Ausnahme des Adapters im Vertragsbericht | slice-446 Nr. 4 | `SPEC-087` | SO |
| F73 | Aufrufer nach dem vollen Puffer des Doubles | slice-446 Nr. 7 | `SPEC-455` Nr. 7, `SPEC-299` Nr. 2 c) | SO |
| F74 | Teil-Vermerk des Doubles im Bericht | slice-446 Nr. 8 | `SPEC-299` Nr. 2 c), `SPEC-429` Nr. 11 i) | SO |
| F75 | Mittel `restart` und `setReachable` des Aufrufers von `ProcessExecution` | slice-446 Nr. 10 | `SPEC-454` Nr. 12 | SO |
| F76 | Ausnahme mit dem Code einer Abweisung aus einem Handler | slice-530 c) | `SPEC-401` Nr. 3 e) (3) | PK |
| F77 | Vertrag, über den die IAM-Module beim Anwenden des Löschprotokolls die Folgen nach `SPEC-125` g) (2), (3) und (5) ausführen | slice-315 §1 | `SPEC-125` g), `SPEC-341` Nr. 1 c), `SPEC-428` Nr. 3 f) | PI |

**Planänderung 2026-12-18** (Architect): F76 aus `slice-530` c) kommt hinzu; der Plan nennt dort eine Abweichung
zwischen Spezifikation und Code. Prozesskern damit 31 Fragen.

**Planänderung 2026-12-19** (Architect): F77 aus `slice-315` §1 kommt auf Entscheidung des Operators hinzu; die
Spezifikation lässt dort den Vertrag offen. PI damit 8 Fragen.

**Festlegungen Prozesskern** (Architect, 2026-12-18). Ausgang: *festgelegt* (Satz steht in der Spezifikation),
*erledigt* (ADR angenommen, kein Satz nötig), *ADR Proposed* (Satz nach Annahme), *Operator* (Frage in §6),
*zurückgestellt* (nach dem Merge von `slice-556`, §6).

| Nr. | Stelle | Satz in Kurzform | Erwartung für den Bau | Verworfen, mit Grund | Ausgang |
|---|---|---|---|---|---|
| F01 | [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) (angenommen 2026-12-19); `SPEC-386` Nr. 8 b) bis d) und Nr. 9 a), `SPEC-004`, `SPEC-401` Nr. 2, 3 und 4, `SPEC-402` Nr. 7 (Absatz und a) bis l)) und 8, `SPEC-406`, `SPEC-441` Nr. 4 g) und Nr. 9, `SPEC-446` Nr. 1, `SPEC-440` Nr. 2 d), 3 und 6 k), `SPEC-125` j), `SPEC-340` Nr. 1 und 5 c), `SPEC-309` Nr. 3 k), `SPEC-124`, `SPEC-462` Nr. 2 und 3, `SPEC-057` (`SEC-53`), `SPEC-113` (`THR-046`), `ARC-004` | Jede Position, Kantenmenge (vorwärts, samt Ruheeinträgen) und Zuweisungslage hat eine Urhebermenge, die seit der Anlage nur wächst; jede Transaktion, die einen Stand schreibt, auch ohne Änderung, vereinigt ihre `causes` und die Mengen aller Stände, aus denen der Wert entsteht (Command, Prozessschreibung, Zurückschreiben samt nicht gewählter Zweige); jede Lesung nimmt die Menge aus dem neuesten Stand ihres Trägers, für O und N gleich; Träger am Port mit `CauseSet` als Pflichtangabe; nicht Bestimmbares ist `unknown`, auch weitergegeben über Entzug; neue Relationsart oder neues Attribut beginnt an einem Objekt aus der Einrichtung mit `OPERATION` ohne Handelnde, weil die Schemaversion mit der Initialisierung wirksam wird; Alarm beim Entstehen; Bestand nach der Operator-Wahl in §6 | Beide Beispiele der Bedrohung, „U ändert `a`, V überschreibt `a`“, „V schreibt denselben Wert, auch pseudonymisiert“, Eigenänderung aus Pfadlesung unter O, auch mit gleichem Wert nach fremder Zwischenversion, berechnetes Attribut ohne Formänderung, eigene beendete Rolle in Funktionstrennung und Entfernen eines Ruheeintrags enden mit `OWN_ADVANTAGE_REJECTED` bzw. vereinigen; rot unter „Menge an der letzten Änderung beenden“, „Menge zur verwendeten Version lesen“, „ohne neue Version wird nicht vereinigt“ und „Träger vor den Relationen lesen“ | Lesarten „nur der Auslöser“ (A) und „nach dem Auslöser“ (C): P2 gewänne die Rolle durch eine eigene, nicht geprüfte Änderung, entgegen dem Halbsatz „gewinnt sie auch dann nicht“ in [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) (§6); Vorentwurf V (Ende an der letzten nachweislichen Änderung): jede Lesung außerhalb des Vergleichs verliert Urheber; Menge aus den Versionen, vereinigt nur bei geänderter Form: fail-open; Urheber nur der letzten Änderung: fail-open; Menge je Objekt: jede Selbstpflege sperrt; Übernahme zu zweit: neue Ausnahme, CR; Urheber beim Upgrade setzen: fail-open | festgelegt |
| F02 | `SPEC-465` Nr. 4, `SPEC-462` Nr. 2 b) und c) (bestehend); Urheber nach [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 5, `SPEC-402` Nr. 7 e) | Bei `RelationChanged.v2` ist die Quelle das auslösende Objekt, Typ aus `relationTypeId`, Stand beim Schritt; ihre gelesenen Stände bringen ihre Mengen mit wie bei jedem Auslöser | `EventTrigger` liest die Quelle; Fall mit `RelationChanged.v2` | kein Objekt lesen: die Tabelle nennt `sourceId` schon | festgelegt |
| F01b | [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) (angenommen 2026-12-19); `SPEC-402` Nr. 7 a), b), f) bis l), `SPEC-441` Nr. 4 g) und Nr. 9, `SPEC-424` Nr. 1 g) und Nr. 2, `SPEC-423` Nr. 4 b), `SPEC-356` Nr. 7, `SPEC-362` Nr. 4 e), `SPEC-382` Nr. 5 f), `SPEC-082` `ARCH-NEG-41`/`ARCH-NEG-42`, `SEC-53` (h) bis (k), `PERS-CT-29`; Sicht `ARC-004` | Vorgemerkte Zugriffe zählen zur Kantenmenge der Quelle der Beziehung; neue Stände Verknüpfungslage (`Link`) und Angebotslage (`Offers`) mit Ersatz `$id` bzw. `OPERATION`, Einrichtung vereinigt `unknown` in die Angebotslage; je ein Schreiber von `iam_access_grant` und `iam_source_link` mit `CauseSet` als Pflichtangabe und abschließender Wegeliste; Policy-Bedingung bringt ihre Positionen und `target.path`-Kantenmengen mit, eigene Umsetzung `unknown` und gezählt; Ausnahmen (5) bis (7) mit Grund, Grundlagen der Prüfung auf eigene Vorteile | Angriffe A1 bis A3 enden `OWN_ADVANTAGE_REJECTED` (`SEC-53` (h), (j), (k)); (i) ausgeliefert abgewiesen, eigene Umsetzung `CAUSES_MISSING` und `blf.causes.unknown` +1; je Schreibweg ein Einheitsfall; `architecture-fixtures` mit den Beispielen beider Regeln; rote Mutationen: „vereinigt in die Kantenmenge der Identität statt der Quelle“, „Weg vereinigt nicht“ je Weg, „Suche nach dem Angebot ohne Menge“, „Prüfung geführter Attribute liest die Verknüpfungslage nicht“, „Positionen der Bedingung nicht vereinigt“, „`Offers` ohne Träger `unknown`“, Literal außerhalb des Schreibers ohne Befund | Bedingungen als Ausnahme lassen (A1 bis A3 offen); Prüfung der Policy ohne Mengen (fail-open); B7 (eigene Umsetzung nennt ihre Stände, Port-Änderung): vom Operator verworfen; Altbestand übernehmen statt `unknown`: fail-open | festgelegt |
| F01c | [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) (angenommen 2026-12-19); `SPEC-402` Nr. 7 a), b), f), g), h), k), l), `SPEC-441` Nr. 4 g) und Nr. 9, `SPEC-423` Nr. 4 b), `SPEC-365` Nr. 4 g), `SPEC-125` g) (8) und (9), `SPEC-428` Nr. 8 a), `SPEC-446` Nr. 5, `SPEC-301` Nr. 5 b), `SPEC-428` Nr. 8 und 8 b), `SPEC-402` Nr. 2 und Nr. 7 i), `SPEC-984` Nr. 1 a) und Nr. 4, `SPEC-982` Nr. 1, `SPEC-994` Nr. 1 bis 3, 5 und 9, `SEC-53` (l), (m); Sicht `ARC-004` | Das Anwenden des Löschprotokolls vereinigt `unknown` in die Angebotslage jeder Art eines gelöschten Angebots; neuer Stand Schutzlage `Protection { typeId, memberId }`, geschrieben von jedem Weg, nach dem ein Mitglied den Beitrag eines Moduls verlässt, gelesen von jedem Prozessbefehl, der das Mitglied schreibt, Ersatz `OPERATION`; Kriterium für jeden Grund einer Ausnahme; Bestätigung der Schutzlage als eigener Gegenstand mit Ausschluss der Personen, deren Identität das Mitglied trägt; Aktivierung eines Regelpakets als Weg der Schutzlage (`onlyBy`); Bindung beim Anwenden des Löschprotokolls an jedes Modul des Modulverzeichnisses `blf_installation_module`, das jede Initialisierung vor dem ersten Schreiben ergänzt und kein Weg verkleinert (`SPEC-125` g) (8), `SPEC-428` Nr. 8 a)); der Löschlauf eines Mandanten läuft allein in einem Prozess mit jedem Modul des Verzeichnisses; Typregel zu `role`, `access_offer`, `identity` gestrichen; jedes Wiederanwenden eines Eintrags der Ablage führt `causes` mit `unknown`; Bindung nach dem Verzeichnis auch beim Einschränkungsprotokoll, ohne `open-iam-identity` gilt jeder Eintrag als ausstehend; Austragen eines Moduls als Werkzeuglauf, allein bei leeren Tabellen; der Kern bewertet das Einschränkungsprotokoll ohne IAM-Kennung über `keepsRestrictionLog`, `restrictionLogPending` und `keeps_restriction_log`, die Pflicht der Ablage-Ports folgt aus `requiredPorts`; `requiredPorts` je IAM-Teilnehmer abschließend aufgezählt, `DurableMarkLedger` ebenso; `open-iam-identity` ohne Ablage-Port endet `PORT_NOT_CONFIGURED`, rot unter „Teilnehmer nennt den Ablage-Port nicht in `requiredPorts`“; Zonen von `ARCH-NEG-41`/`-42` mit der Schemadeklaration als Ressource; Ordnung von `list` und Geltungsbereich in `SPEC-383` | (l) Restore mit Löschprotokoll endet `CAUSES_MISSING`; (m) `source.remove` durch U endet `OWN_ADVANTAGE_REJECTED`, mit X zulässig; je Weg der Schutzlage ein Einheitsfall; rote Mutationen: „Anwenden vereinigt nicht in die Angebotslage“, „`source.remove` vereinigt nicht in die Schutzlage“, „Befehl liest die Schutzlage nur am geschützten Mitglied“, „Weg vereinigt nicht“; nach einer Komposition mit `open-iam-provisioning` und einem Auftrag zu O endet eine Komposition ohne das Modul `PORT_NOT_CONFIGURED`, ohne `account` und ohne Datensatz des Moduls ebenso, mit nicht lesbarem Verzeichnis ebenso, ohne Eintrag im Verzeichnis initialisiert sie; rot unter „Bindung allein nach Objekttypen“ und „Initialisierung trägt nicht ein“; Löschlauf mit fehlendem Modul schreibt nichts, meldet `WARN` und die Metrik, rot unter „Löschlauf ohne Prüfung des Verzeichnisses“ und „Auslassen ohne Signal“; je Art der Ablage trägt jeder geschriebene Stand `unknown`, `ACCESS_END` im Verlustfenster und Prozess für P endet `CAUSES_MISSING`, rot unter „Wiederanwenden mit leerem `OPERATION`“; ausstehendes `ASSIGNMENT_END` und Komposition ohne `open-iam-access` bzw. ohne `open-iam-identity` endet `PORT_NOT_CONFIGURED`, rot unter „Bindung allein beim Löschprotokoll“ und „ohne führenden Teilnehmer nichts ausstehend“; Kernfall mit Test-Teilnehmer ohne IAM, rot unter „Kern prüft einen Modul- oder Typnamen“; Austragen mit Datensatz `IN_USE`, ohne `DEREGISTERED`, rot unter „Austragen ohne Prüfung der Tabellen“; Aktivierung, die eine Eingabe streicht, vereinigt mit `onlyBy`, rot unter „Aktivierung vergleicht nicht“; `open-iam-access.yaml` ohne Befund, rot unter „Ressource als Zone fehlt“ | B (einmal geschützt, für Prozesse immer geschützt): trifft jeden Prozess; C (ein Träger je Mandant): sperrt jede Selbstpflege; D (Wege zu zweit): Lauf und Auftrag ohne Stand; E (Schranke liest das Löschprotokoll): zweite Quelle; G (Eintrag nennt die Teilnehmer): kennt das Modul nicht, das dem löschenden Prozess fehlte; H (Datensätze je Tabelle lesen): fail-open ohne das Modul im Classpath; J (Worker erst nach dem Anwenden): Restore ohne `RestoreNotice` nicht erkennbar, Anfragen vor dem Anwenden; K (kein Austragen): Mandantenlöschung dauerhaft aufgehalten | festgelegt |
| F03 | `SPEC-486` Nr. 5, `SPEC-531` Nr. 5, `SPEC-359` Nr. 8, `SPEC-128`, `SPEC-992`, `SPEC-993`, Zeile `SOURCE_UNAVAILABLE`, Sicht `ARC-008` | `VirtualMachineError`: alle Fäden des Workers enden, Rückruf `onFatal` der Komposition, die Referenzanwendung hält die JVM mit `Runtime.halt(1)`; jeder andere `Error`: bei einer Einheit mit Zählung, deren Ablauf der Lease als Versuch zählt (abschließend Recalculation-Auftrag, Schritt mit Lease, Pseudonymisierungslauf, Provisionierungsauftrag, Gruppe oder Paar einer Neuableitung, Quellenlauf mit Lease), läuft die Arbeit in neuem Faden weiter; bei jeder anderen Einheit, auch ohne Zählung in einer dieser Arbeiten (`BRANCH`, Warteschritte, `PROCESS_WAKE`, Abgleich des Schlüsselbestands, Beginn eines Quellenlaufs vor der Lease, Probelauf), hält die Arbeit im Replikat an und meldet `blf.work.halted` bzw. `iam.work.halted`; Logzeile mit `operation` und `error`, ohne Typ, Nachricht, Stapel; Ablauf der Lease eines Quellenlaufs zählt als Versuch, erschöpft `FAILED` mit `SOURCE_UNAVAILABLE` bzw. `SOURCE_APPLY_INCOMPLETE` | `slice-290`, Fall je Fehlerart und Klasse: `OutOfMemoryError` ruft `onFatal` genau einmal, danach läuft kein Faden des Workers; `LinkageError` bei `RECALCULATION`: neuer Faden, der Auftrag endet nach `MAX_RECALC_ATTEMPTS`; bei `EVENT_DELIVERY`: Arbeit angehalten, Metrik 1 mit `work`, `RECALCULATION` läuft weiter; je ein Fall für einen `BRANCH`-Schritt, `PROCESS_WAKE`, den Abgleich des Schlüsselbestands und den Beginn eines Quellenlaufs zu einem fälligen Zeitpunkt: Arbeit angehalten, kein zweiter Aufruf der Einheit im Replikat; Quellenlauf nach erschöpften Abläufen der Lease in `FAILED`; rot unter „Faden ohne Zählung neu starten“ (der Fall mit `EVENT_DELIVERY` endet nicht), „Einheit ohne Zählung in einer Arbeit aus b) fortsetzen“ (die Fälle zu `BRANCH`, `PROCESS_WAKE`, Abgleich und Beginn enden nicht), „Typ des Fehlers im Log“ und „Ablauf zählt nicht als Versuch“ | Neustart auch ohne Zählung: Schleife ohne Ende; Zählung für jede Arbeit: neue Felder in mehreren Speichern, und der Defekt bleibt; JVM auch beim anderen `Error` beenden: Neustartschleife, die alle Arbeiten anhält statt einer; Rückruf als ADR: er ist ein Parameter des Workers aus der Komposition, ohne neuen öffentlichen Typ und ohne neue Kante (§6) | festgelegt |
| F04 | `SPEC-172`, `SPEC-388` Nr. 1 d) | ein Schritt je über einen Pfad gelesenem Zielobjekt, auch in der Vorschau | Ist gilt (14 statt 10); Fall hält die Zahl | nur Ausdrucksknoten zählen: Lesen ist Aufwand wie ein Sammlungselement | festgelegt |
| F05 | `SPEC-235` Nr. 3 | ungültige gespeicherte Form: `PSEUDONYMIZATION_UNAVAILABLE`, keine Wirkung, Form nicht im Log | Fall Löschen mit ungültiger Form | überspringen: [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) sagt „Ist das Zusatzwissen nicht verfügbar, scheitert die Mutation“; eine ungültige Form adressiert keinen Eintrag, das Zusatzwissen ist also nicht verfügbar | festgelegt |
| F06 | `SPEC-441` Nr. 1 a) | vertragswidrige Antwort eines Speichers oder der Lesesicht ist Ausfall des Ports: Rollback, `PERSISTENCE_UNAVAILABLE`, bei Entscheidung oder Prüfung auf Vorteile `POLICY_UNAVAILABLE` | Programmfehler im Ist wird Code; Fall je Art der Verletzung | Programmfehler ohne Code: der Aufrufer ist nicht schuld | festgelegt |
| F07 | `SPEC-441` Nr. 6 d) | `removeBlock` mit Compare-and-Set; `false` aus `putBlock`/`removeBlock` ist `CONFLICT` mit Wiederholung | Fall verlorenes Compare-and-Set | `false` übergehen: verlöre die Urheber einer gleichzeitigen Änderung | festgelegt |
| F08 | `SPEC-441` Nr. 4 c) | `StoreViolation` mit gleichnamigem Code, wenn die Operation, an der sie steht, ihn nach Nr. 4 c) meldet, für jeden Aufrufer (Ports, Prozessbefehle, `ObjectWriter`); sonst Ausfall nach Nr. 1 a) | Fall `RELATION_INVALID` bei `delete` endet als Ausfall; Fall `UNIQUENESS_VIOLATED` aus `CREATE_OBJECT` endet als `CommandRejected` | jeden Code weitergeben: Codes außerhalb des Vertrags der Operation; allein nach der Tabelle in `SPEC-440` Nr. 3: führt nicht jeden Aufrufer | festgelegt |
| F09 | `SPEC-388` Nr. 1 a) | `Reject` mit anderem Code wirkt wie `POLICY_UNAVAILABLE`, auch bei der Neuberechnung | Fall mit `ACCESS_DENIED` vom Guard | als Abweisung übernehmen: der Vertrag kennt drei Codes | festgelegt |
| F10 | `SPEC-440` Nr. 5 d) | `update` und `delete` sperren ihr Objekt mit `forUpdate` in der Sperrreihenfolge vor g) | Fall belegt die Sperre | keine Sperre: Versionsprüfung allein ließe Schreibkonflikte erst am Commit sehen | festgelegt |
| F11 | `SPEC-386` Nr. 9 a) (2) | ohne bisherige `causes` prüft allein die beendende Prüfung; jede andere nimmt die `causes` aller Vermerke hinzu | Ist gilt; Fall je Zweig | überall ohne `causes`: ein zweiter Wert der Berechnung entginge der Prüfung | festgelegt |
| F12 | `SPEC-386` Nr. 4 f), Nr. 5 und Nr. 9 a) (4) | Eingabe eines berechneten Attributs ohne gelaufene Prüfung im Befehl eines Principals oder Prozesses: `POLICY_UNAVAILABLE`, auditiert; jeder Lauf einer führenden Quelle, auch der zeitgesteuerte, prüft mit den Beteiligten und hält nach `SPEC-361` Nr. 2 zurück; Zurückschreiben, übrige zeitgesteuerte Übergänge, Aktivierung, Einschränkungsprotokoll, Schutzoperation, Notfallentzug und jeder andere Weg eines Systemakteurs ohne Prüfung im Befehl; der Vermerk des Verwerfens endet mit der Prüfung der Berechnung | Fall je Seite: Befehl ohne Prüfung abgewiesen; zeitgesteuerter Lauf bei nicht auswertbarer Policy hält zurück, ohne Abweisung; Zurückschreiben eines berechneten Attributs, das ein berechnetes liest, zeitgesteuerter Übergang und Einschränkungsprotokoll ohne Abweisung und ohne Wiederholung | durchlassen auf Befehlswegen: fail-open; jede Änderung ohne Prüfung abweisen: weist Wege ab, denen [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) Wirkung zusagt; zeitgesteuerten Lauf zu den Übergängen ohne Prüfung: `SPEC-361` Nr. 2 hält jeden Lauf an seine Beteiligten ([LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) l)) | festgelegt |
| F13 | `SPEC-461` Nr. 6 | Fehler eines Pfads wirkt erst beim Lesen mit eigenem Code; fehlender vorbereiteter Pfad `EVALUATION_ERROR` | `PORT_NOT_CONFIGURED` im Ist wird `EVALUATION_ERROR` | `PORT_NOT_CONFIGURED`: keine fehlende Bindung, sondern eine unvollständige Auswertung | festgelegt |
| F14 | `SPEC-440` Nr. 6 b) | verletzte Vorbedingung, auch leeres `actors`: `IllegalArgumentException` vor Datenzugriff; mehrere Änderungen und Handelnde zulässig; der erste Eintrag stellt den `actor` des Audits: Principal, Eintrag der Verarbeitung, Anfordernder bzw. `source-scheduler` eines Laufs, sonst der Systemakteur der Stelle des Wegs oder der Name der Arbeit; Systemakteur ohne Identität, kein Handelnder; weitere Einträge allein für früher Handelnde und die Beteiligten eines Laufs; Urheber einer Verarbeitung allein in `causes` | Fall je Vorbedingung; Fall mit zwei Handelnden prüft `actor` gleich dem ersten; fälliger Austritt mit `lifecycle-scheduler` und Einschränkungsprotokoll ohne `IllegalArgumentException` und ohne `POLICY_UNAVAILABLE`; die Grenze auf eine Änderung im Ist ist eine Lücke für den Bau | Code statt Ausnahme: Programmfehler des Aufrufers; `actor` aus einem beliebigen Eintrag: zwei Umsetzungen schrieben verschiedene Akteure; leeres `actors` im Systemkontext: jeder fällige Übergang scheiterte; Urheber als weitere Einträge: machte sie zu Handelnden des Befehls und doppelte `causes` | festgelegt |
| F15 | `SPEC-240` Nr. 1 | Freigaben nach `attributeId`, dann Token nach UTF-8-Bytefolge | Ist gilt; Fall | ohne Ordnung: gleichzeitige Löschungen mit geteilten Token könnten sich verklemmen | festgelegt |
| F16 | `SPEC-236` Nr. 8 | Lesart 3: Ausnahme der Operation `PSEUDONYMIZATION_UNAVAILABLE`; `TransactionFailed` nach `SPEC-441` Nr. 2 e), auch am Tresor | `UNAVAILABLE` am Tresor wird `PERSISTENCE_UNAVAILABLE`, `CONFLICT` wiederholt | Lesart 1 und 2: je ein Fehlerweg bliebe falsch benannt | festgelegt |
| F17 | `SPEC-385` Nr. 7 d), `SPEC-440` Nr. 4 a), `SPEC-236` Nr. 2 | Frage zum Objekt zuerst, dann je Attribut aufsteigend nach `attributeId` in der Bytefolge von UTF-8; die erste Antwort, an der die Operation endet, setzt den Code, und keine weitere Frage folgt; `HIDE` beim Lesen beendet nichts; `addRef` je Attribut in derselben Ordnung | Ist gilt; Fall: `update` mit `a` (`DENY`) und `b` (`FAILED`) endet mit `ACCESS_DENIED` nach genau zwei Fragen (Objekt, `a`); Fall: zwei Token, `addRef` in der Ordnung der Kennung; rot unter umgekehrter Ordnung (`POLICY_UNAVAILABLE`) und unter „alle Fragen stellen“ (drei Fragen) | Ordnung offen: der Code hinge von der Umsetzung ab, zwei Kompositionen gäben bei derselben Eingabe verschiedene Codes; alle Fragen stellen und den strengsten Code wählen: eine Rangfolge der Codes, die keine Stelle trägt. Akzeptiertes Negativ: die Lage der Fragen zu Relationen gegenüber denen zu Attributen legt Nr. 7 d) nicht fest, weil `slice-434` Nr. 14 allein Attribute nennt; eine Frage wird es, wenn der Bau zwei Lesarten findet | festgelegt |
| F18 | `SPEC-461` Nr. 2 | `INTEGER`-Wert für ein berechnetes `DECIMAL`-Attribut als `DECIMAL` desselben Zahlenwerts; passt er nicht in `precision` und `scale`, `EVALUATION_ERROR` nach `SPEC-460` Nr. 7 c); bei gleichem Zahlenwert keine Änderung | Ist gilt (`ObjectComponent.calculatedChange`); Fall: gespeichert `5.00`, Regel liefert `INTEGER` 5, keine neue Version; Fall: `INTEGER` 1000 bei `precision` 3, `EVALUATION_ERROR`; rot unter „Kodierung vergleichen“ (neue Version) und „ohne Umwandlung schreiben“ (Wert ohne den Typ des Attributs) | abweisen: widerspricht der Umwandlung nach `SPEC-460` Nr. 5 und „`INTEGER` auch für `DECIMAL`“ in Nr. 2; als `INTEGER` speichern: der gespeicherte Wert trüge nicht den Typ seines Attributs (`SPEC-001`) | festgelegt |
| F19 | `SPEC-461` Nr. 6 (Attribut); `SPEC-460` Nr. 3 c) (Elementtyp) | unbekanntes Attribut des Zieltyps `EVALUATION_ERROR`; Sammlung über einen Pfad für jeden skalaren Typ: Zahlen numerisch, `TEXT`, `BOOLEAN`, `DATE`, `DATETIME`, `UUID` und `ENUM` nach der Bytefolge der kanonischen Textform, Typ `LIST<T>`; ein Attribut `LIST<T>` am Ende eines solchen Pfads weist die Typprüfung ab | `EVALUATION_ERROR` des `Evaluator` für andere Elementtypen ist eine Lücke; Fall je Typ mit zwei Werten, deren Kennungen umgekehrt liegen: Ordnung nach Wert; Paket mit `LIST`-Attribut am Ende eines Pfads mit `max` über 1 `RULE_PACKAGE_REJECTED` mit Ausdruckspfad; rot unter „Ordnung nach Kennung“ und „Typprüfung nimmt `LIST` an“ | Sammlung auf `TEXT`, `INTEGER` und `DECIMAL` beschränken (Ist): verengt die Ausdrucksform, deren Ordnung Nr. 3 c) für jeden Typ schon nennt, und `slice-308` führt die Elementtypen nach `SPEC-460`; Sammlung aus Listen: kein Typ nach Nr. 4, `in` und `distinct` wären nicht bestimmt | festgelegt |
| F20 | `SPEC-300` Nr. 5, `SPEC-441` Nr. 1 a) und Nr. 4 a) (2), `SPEC-387` Nr. 7 | fremde Zeile wird verworfen, bevor etwas aus ihr entsteht: nicht gefolgt, nicht gelesen, kein Guard; nach Kennung die Antwort für eine nicht vorhandene Kennung; in Liste, Seite, Zählung, Prüfung und Arbeit im Hintergrund weder Kandidat noch Treffer, zählt nicht gegen `limit` oder `POLICY_QUERY_SCAN_SIZE`, setzt kein `restrictedToReadable` und kein anderes Feld, nennt keinen Cursor; Log ohne Werte und Kennungen; Grenze: was der Adapter selbst bildet, halten `ISO-01` bis `ISO-06` | Fall je Ort aus `slice-434` Nr. 17: Antwort gleich der für eine unbenutzte Kennung, auch bei einem Adapter, der die Isolation verletzt; Seite eines voll lesenden Aufrufers mit fremder Zeile gleich der ohne sie | `PERSISTENCE_UNAVAILABLE`: macht die Existenz im anderen Mandanten unterscheidbar, entgegen [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c); zählen wie ein nicht lesbarer Treffer: setzt `restrictedToReadable` und verrät die Zeile; `ScopeViolation`: gilt dem Aufrufer, nicht dem Speicher; `RELATION_INVALID`, `EVALUATION_ERROR`: abweichend von der Antwort für eine nicht vorhandene Kennung | festgelegt |
| F21 | `SPEC-366` Nr. 1 a) | `change` nennt Vorher/Nachher, Relationen und verglichene Pseudonyme; gleich, verschieden, Vergleich fehlt; ein geändertes geführtes Attribut ohne Pseudonymisierung ist `ATTRIBUTE_SOURCE_MANAGED` | Fall je Zustand am Wächter der Identitäten, dazu ein nicht pseudonymisiertes geführtes Attribut | nur Kennungen ohne Zustand: der Wächter könnte gleich und fehlend nicht trennen | festgelegt |
| F22 | `SPEC-336` Nr. 4 | Lesart B: jeder Aufruf liest den Stand in eigener Transaktion; Zahl offen | Fälle prüfen Ergebnis, nicht Zahl | Lesart A: Zahl ist keine Zusage | festgelegt |
| F23 | `SPEC-236` Nr. 5 | ungebundener Tresor, wo gebraucht, ist fehlgeschlagener Aufruf | Fall trägt den Tag | Lesart B: Löschen ohne Freigabe der Token | festgelegt |
| F24 | `SPEC-401` Nr. 1 e) | `fields` nur `typeId`, `objectId`; `properties` Teil der Form, geprüft gegen den Snapshot, den die Typprüfung schon liest; Schemawechsel nach `SPEC-463` Nr. 5; ein Objektbefehl aus einer Activity wird bei der Ausführung geprüft: kein `properties.*`, unbekanntes oder berechnetes Attribut, Feld ohne Wert, fremdes Feld oder unpassender Typ sind `CommandRejected` mit `SCHEMA_VALIDATION_FAILED`, Weg und Folge nach Nr. 3 e) (1) und (3), also ein gescheiterter Versuch nach `retryPolicy` | Handler und Prüfung in `blf-rules`; `slice-297` belegt je Verstoß einen Fall ohne Wirkung mit gezähltem Versuch, auch wenn die Activity die Ausnahme fängt | `properties` als Feldtyp in `FieldDeclaration`: neuer öffentlicher Typ ohne Nutzen; keine ADR, weil `RuleChecker` die Snapshots schon liest; für die Activity `PROCESS_DEFINITION_INVALID`: Code der Übergabe, die sie nicht durchläuft; kein Versuch: eine eigene Folge neben Nr. 3 e) (3), die jede andere Abweisung als Versuch zählt | festgelegt |
| F25 | `SPEC-401` Nr. 1 e) (4) (Übergabeform) und (5) (Werttypen), `SPEC-401` Nr. 3 (`ProcessCommand`), `SPEC-457` (`StepInputs`) | jedes Attribut als Feld `properties.<attributeId>`; sein Wert ist ein `ObjectValue` in der Form nach `SPEC-001` für den Datentyp des Attributs; `TypedValue.Integer` für `DECIMAL` gilt als derselbe Zahlenwert; jede andere Form, Text in der Textform eines anderen Typs, `PseudonymizedValue` und `UndeterminedValue` passen nicht; übrige Felder und Parameter bleiben `TypedValue`, `FieldDeclaration` bleibt | `StepInputs.values` und `ProcessCommand.fields` als `Map<name, ObjectValue>`; `slice-528`: je Werttyp `NO_EFFECT` mit zwei Kodierungen desselben Werts (`1.5`, `1.50`); `slice-297`: `TypedValue.Text("1.50")` für ein `DECIMAL` aus einer Activity ist `CommandRejected` mit `SCHEMA_VALIDATION_FAILED`; rot unter „Text in kanonischer Form annehmen und lesen“; `slice-528` und `slice-297`: ein `PseudonymizedValue` aus `StepInputs` an `UPDATE_OBJECT` eines anderen Attributs und ein `UndeterminedValue` sind abgewiesen wie der Text, rot unter „`PseudonymizedValue` bzw. `UndeterminedValue` als Wert annehmen“; `TypedValue.Integer(2)` für ein `DECIMAL` schreibt `2` und ist gegen einen gespeicherten `2.0` `NO_EFFECT`, rot unter „`Integer` für `DECIMAL` abweisen“ | Text in kanonischer Form für jeden Typ: zwei Formen desselben Werts, und die Activity umginge die Typprüfung; neuer Werttyp in `blf-api`: doppelt zu `ObjectValue`; `FieldDeclaration` um Werttypen erweitern: `properties` ist kein deklariertes Feld (F24). Keine ADR: ein bestehender Vertrag nimmt einen Obertyp, den `blf-api` schon führt, ohne neue Kante; vor dem ersten Release gilt keine Zusage früherer Signaturen (F62) | festgelegt |
| F26 | `SPEC-401` Nr. 1 e) (1) bis (3) | kein Entfernen; berechnet abgewiesen; pseudonymisiert nie `NO_EFFECT`; Versionen; Wertgleichheit | Fälle je Punkt mit zwei Kodierungen | Entfernen per fehlendem Wert: ein fehlender Pfad löschte still | festgelegt |
| F27 | `SPEC-401` Nr. 1 e) (4) | jedes Attribut eigenes Feld, auch in `fieldDependencies` | Eingang von `slice-545` | ganzes `properties` als ein Feld: Positionsbelege verlören die Attributgrenze | festgelegt |
| F28 | `E2E-055`, `SPEC-401` Nr. 1 e) | `title` unter `properties`, auch an beiden Objektbefehlen von P2; `properties` Pflicht mit mindestens einem Attribut, `objectId` allein bei `UPDATE_OBJECT` | Fall nach E2E-055; Übergabe ohne oder mit leerem `properties` `PROCESS_DEFINITION_INVALID` | `SPEC-462` Nr. 4 ändern: dort ist `properties` die Form | festgelegt |
| F29 | [ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) (angenommen 2026-12-19, löst `ADR-0124` ab); `SPEC-402` Nr. 9, b), e), k), l), `SPEC-348` Nr. 4 und Nr. 11, `SPEC-401` Nr. 2, `SPEC-309` Nr. 3 h) und j), `SPEC-388` Nr. 1 b), `SPEC-404` Nr. 3, Sicht `ARC-086`, Vertragstabelle und Pflichtverträge | Geltung von `onlyBy` aus dem Bezug zur Prüfzeit über `OnlyByCondition` (Umsetzung je Art in `blf-catalog`, `open-iam-provisioning`, `open-iam-governance`); bei `ACTIVATION` allein am Stand der `version` in der Verweisform; die Umsetzung ist Pflicht, sobald das Modul komponiert ist, das die Art setzt, sonst `PORT_NOT_CONFIGURED`; fehlender Bezug, fehlende Angabe (auch `ACTIVATION` ohne `version`) oder nicht komponiertes Modul `false`, der Eintrag zählt; Ausfall des Speichers ist Ausfall der Transaktion; eine Auswahl in `blf-api` mit dem Weg, die e), g) und je Weg f), h), j) anwendet und die jede Stelle ruft: Prozessbefehle, Zuweisungsschranke, Anfrage der Verarbeitung, Zugriffsschranke, Abgleichsmerkmal, `MutationGuard`, `RightsChangeGuard` je `context` samt Zurückschreiben, `DerivedEffectGuard` | `slice-530` Matrix Aufrufer × Art × Personenstand mit denselben Erwartungen; je Aufrufer ein Fall, je Weg von `RightsChangeGuard` einer (unmittelbar, Verarbeitung, Zurückschreiben mit `checked` nach f), Entscheiden und Bestätigen nach h) mit jedem Eintrag), Zugriff mit `exemptAt` nach j); rot unter „eigene Auswahl in einem Aufrufer“ (der Fall dieses Aufrufers weicht ab), „f) auch außerhalb des Zurückschreibens“ und „h) wählt aus“; Fall je Art: Bezug im Mandanten A mit derselben Person, dieselbe Kennung im Mandanten B mit verschiedenen Personen, in A zählt der Eintrag; Komposition mit dem Modul ohne gebundene Umsetzung: Start scheitert mit `PORT_NOT_CONFIGURED`, rot unter „fehlende Umsetzung ergibt `false`“; Ersteller aktiviert selbst: Ausnahme gilt; Stand 1 mit A und B, Stand 2 mit C und D, C und D zusammengeführt: die Ausnahme aus Stand 1 gilt, die aus Stand 2 nicht; Codec `ACTIVATION` mit `version` hin und zurück, ohne `version` gilt nicht; rot unter „Person des Eintrags vergleichen“, „`onlyBy` ohne Bezug gilt“, „Bedingung über jeden Stand“ und „allein der jüngste Stand“ | Rolle am Eintrag: Kodierungswechsel und Altbestand, der Bezug muss trotzdem gelesen werden; Bedingung beim Setzen einfrieren: widerspricht „nach dem Stand der Prüfung“. `ACTIVATION` ohne Stand: Lesart über jeden Stand, abgelöst durch die Folge-Entscheidung (§6) | festgelegt | <!-- d-check:ignore (abgelöste ADR) -->
| F30 | `ADR-0124` Nr. 4, abgelöst durch [ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md); `SPEC-402` Nr. 9 (Verweisform unverändert) | gespeicherte `causes` bleiben; keine Lesart ohne Rolle nötig | — | — | erledigt | <!-- d-check:ignore (abgelöste ADR) -->
| F76 | `SPEC-401` Nr. 3 e) (3) | allein `CommandRejected` ist Abweisung; andere Ausnahme mit dem Code ist gescheiterter Versuch | `FINAL_CODES` im Kern folgt; Fall | Code der Ausnahme übernehmen: zwei Wege für dieselbe Abweisung | festgelegt |

**Planänderung 2026-12-18** (Architect, nach dem Spec-Review `docs/reviews/2026-12-18-slice-558-spec-prozesskern.md`):
Ausgang je Befund. F-1 → F20 neu, fremde Zeile wie nicht vorhanden. F-2 → F12 neu, Grenze auf die Wege nach `SPEC-386`
Nr. 4 f). F-3 → F21, nicht pseudonymisiertes geführtes Attribut. F-4 → F08, Regel je meldender Operation. F-5 → F14,
`actor` aus dem ersten Eintrag. F-6, F-7 →
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 4 als Lesart, Folge für
Bestand ohne Herkunft in den Konsequenzen; §6. F-8, F-14 → F28 und `SPEC-401` Nr. 1 e). F-9 → `SPEC-236` Nr. 5 und 5 c)
verweisen auf Nr. 8. F-10 → `SPEC-386` Nr. 5, `SPEC-391`, `SPEC-392` zählen wie `ENGINE_MAX_STEPS`; `SPEC-385` Nr. 6
bleibt bis zum Merge von `slice-556` unberührt, die Zeile `SPEC-391` trägt die Einheit. F-11 → `PERS-CT-25` führt
`removeBlock`; den Tag hält `slice-434` in seiner DoD. F-12 → Reste in `slice-528` entfernt. F-13 →
`ADR-0124` `Schärft:`, Folgepflicht und Fitness <!-- d-check:ignore (abgelöste ADR) -->
Function. F-15: Historie der Commits, ohne Aktion. F-16 → §6 F03 neu. F-17 → F05, Grund aus
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute). F-18 → Titel von
`slice-434`; die Satztabelle entsteht nach dem letzten Spec-Commit (DoD).

**Planänderung 2026-12-18** (Architect, nach der Nachschau
`docs/reviews/2026-12-18-slice-558-spec-prozesskern-nachschau.md`): Ausgang je Befund. N-1 → F20: Die fremde Zeile wird
verworfen, bevor eine Anzahl, ein Feld, `restrictedToReadable`, `limit`, `POLICY_QUERY_SCAN_SIZE` oder ein Cursor sie
sieht; die Regel steht einmal in `SPEC-300` Nr. 5 und nennt die Antworten mit `restrictedToReadable`; `SPEC-441` Nr. 1
a) und Nr. 4 a) (2) und `SPEC-387` Nr. 7 verweisen darauf. N-2 und N-5 →
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) neu: Urheber der Version
des gelesenen Werts, Kantenmenge vereinigt statt ersetzt, Übernahme des Bestands zu zweit statt Neuschreiben, Lesart
auf den Halbsatz zum Vorteil gestützt, Option C neu bewertet; F01 und §6 F01/F02. N-3 → F14: `SPEC-440` Nr. 6 b)
nennt den ersten Eintrag von `actors` je Weg, den Systemakteur ohne Identität und die Urheber einer Verarbeitung
allein in `causes`; `SPEC-386` Nr. 5 nimmt die Wege der Systemakteure aus. N-4 → F24: `SPEC-401` Nr. 1 e) prüft den
Objektbefehl einer Activity bei der Ausführung, `slice-297` baut die Fälle. N-6 → F12: (a) jeder Lauf einer führenden
Quelle hält nach `SPEC-361` Nr. 2 zurück, `SPEC-386` Nr. 4 f) nimmt ihn von den zeitgesteuerten Übergängen aus;
(b) `SPEC-386` Nr. 9 a) (4) nennt die Prüfung der Berechnung. N-7 → §6 F03 je Arbeit. N-8 → F20, Grenze in
`SPEC-300` Nr. 5; die Fälle halten `ISO-01` bis `ISO-06`, ein neuer Fall entsteht nicht.

**Planänderung 2026-12-18** (Architect, nach der Prüfung der Korrekturen
`docs/reviews/2026-12-18-slice-558-prozesskern-pruefung.md`): P-1 und P-3 →
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 2 und 3: Versionen
bis zur letzten nachweislichen Änderung, nach Wert verglichen, pseudonymisiert nach dem Vergleich beim Schreiben;
Kantenmenge mit Anfangsstand ab dem Objekt, `causes` der Anlage bei neuen, `unknown` bei bestehenden Objekten; F01.
P-2 → Übernahme aus der Entscheidung gestrichen (Option G), Operator-Wahl (i)/(ii) in §6 F01/F02 mit Empfehlung (i).
P-4 → `SPEC-401` Nr. 1 e) verweist auf Nr. 3 e) (1) und (3): gescheiterter Versuch nach `retryPolicy`; F24. P-5 →
`SPEC-300` Nr. 5 nennt `SPEC-312` Nr. 7 g) und `SPEC-456`, die Aufzählung ist ein „darunter“, und die fremde Zeile
geht in keinen Prüfwert ein. P-6 → `SPEC-386` Nr. 2 nennt bei einer Verarbeitung den Eintrag nach `SPEC-348` Nr. 11.
P-7 → §6 F03 verweist für `AUDIT_CHECKPOINT` auf `SPEC-222` Nr. 3.

Die Sicht ändert sich durch keine dieser Festlegungen: Keine Komponente und keine Kante kommt hinzu; die Kanten für
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) und
`ADR-0124` zieht der Architect mit ihren Sätzen nach <!-- d-check:ignore (abgelöste ADR) -->
der Annahme nach.

**Planänderung 2026-12-19** (Architect, nach der Annahme von
`ADR-0124` und der Operator-Antwort zu F03): F29 und <!-- d-check:ignore (abgelöste ADR) -->
F30 stehen in der Spezifikation, die Kante der Sicht dafür ist gezogen (Vertragstabelle, `ARC-086`); die
Aufzählung der Pflichtverträge über der Tabelle bleibt, weil `OnlyByCondition` ohne Umsetzung `false` liefert und
damit keine Pflicht ist. F03 ist nach der Antwort festgelegt, Q-8 und Q-9 der Prüfung
`docs/reviews/2026-12-18-slice-558-adr-0125-pruefung.md` sind in §6 F03 geschlossen. F17, F18, F19 (Elementtyp) und
F25 (Werttypen) sind nach dem Merge von `slice-556` festgelegt; die Träger-Slices tragen den Vermerk. Die Sätze stehen
in der Satztabelle Onlyby, Worker und Werttypen.

**Planänderung 2026-12-19, Nachreview** (Architect, nach
`docs/reviews/2026-12-19-slice-558-nachreview-adr-0124-spec.md`):
B-1: `SPEC-402` Nr. 9 k) (2) nennt die Prüfung über jeden Stand als Lesart zu „Boundary (Aktivierung eines
Regelpakets)“ und die Verengung; die Ablösung steht als
[ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) `Proposed` vor, ihre Spec-Sätze folgen erst
nach der Annahme. B-2: l) nimmt den Weg und wendet f), h) und j) selbst an; l) und die Vertragszeile der Sicht nennen
jeden Aufrufer. `SPEC-388` Nr. 1 b) und `SPEC-404` Nr. 3 bleiben unverändert: Sie liegen außerhalb des
`Schärft:`-Felds der angenommenen Entscheidung, `SPEC-388` Nr. 1 b) verweist schon auf Nr. 9, und l) bindet beide;
dass sie die Auswahl ausdrücklich nennen, gehört zur Folgepflicht der Folge-Entscheidung. B-3: Die Pflicht der
Bedingung beim Start widerspricht Nr. 2 und den Konsequenzen der angenommenen Entscheidung („sonst zählt der
Eintrag“) und steht deshalb allein in Nr. 2 der Folge-Entscheidung, mit Fall und roter Mutation in ihrer Fitness
Function; bis zur Annahme gilt k) (4), das fail-closed ist. B-4: `SPEC-486` Nr. 5 b) und c) schneiden nach Einheiten;
jede Einheit ohne Zählung hält an. B-5: Fälle in F25. B-6: §6. B-7: k) (4) ist die engere Präzisierung von Nr. 2 der
angenommenen Entscheidung („Bezug nicht lesbar“): Ein Ausfall des Speichers lässt die ganze Transaktion scheitern, es
entsteht weder eine Wirkung noch eine Ausnahme, also ebenso fail-closed; `false` wäre bei einem vorübergehenden
Ausfall eine Abweisung mit Audit, die nach dem Ausfall nicht mehr zutrifft. Keine Zusage ändert sich; die
Folge-Entscheidung übernimmt in Nr. 2 den Wortlaut von k) (4). B-8: keine Änderung.

**Planänderung 2026-12-19, Annahme der Folge-Entscheidung** (Architect): Nach der Annahme von
[ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) stehen die Sätze aus ihrem `Schärft:`-Feld
in der Spezifikation und der Sicht: Verweisform mit `version`, Bedingung am Stand, Pflicht der Bedingung beim Start,
`MutationGuard` unter den Aufrufern, die Auswahl in `SPEC-348` Nr. 4 und Nr. 11, `SPEC-388` Nr. 1 b) und `SPEC-404`
Nr. 3, `OnlyByCondition` unter den Pflichtverträgen. Die Lesart über jeden Stand entfällt; der Fall in `slice-530` ist
umgedreht. F29 und die Operator-Frage in §6 sind angenommen und erledigt.

**Zählung je Gebiet:** PK 31 · PM 12 · PI 8 · PAA 22 · SO 4, zusammen 77. Liefer-Punkt 1 trägt PK (31), Liefer-Punkt 2
PM und PI (20), Liefer-Punkt 3 PAA und SO (26).

**Herkunfts-Slices ohne offene Spec-Frage (20):** `slice-073`, `slice-168`, `slice-279`, `slice-280`, `slice-289`,
`slice-296`, `slice-297`, `slice-302`, `slice-303`, `slice-304`, `slice-305`, `slice-308`, `slice-309`, `slice-312`,
`slice-315`, `slice-316`, `slice-317`, `slice-366`, `slice-488`, `slice-545`. Ihre Pläne nennen festgelegte Stellen.
`slice-366` und `slice-488` nennen eine Entscheidung allein als Rückführung, falls der Bau sie verlangt.
`slice-297` und `slice-545` nehmen die Antworten F25 und F27 als Eingang; eine eigene Frage tragen sie nicht.

**Satztabelle Prozesskern** (Architect, 2026-12-18, nach dem letzten Spec-Commit dieses Liefer-Punkts; Bereich
`e902eb9a9..` auf `spec/specification.md`). Die Sicht ändert sich nicht. Ein Satz, der allein neu umbrochen ist,
steht nicht in der Tabelle. Ausgang: Herkunfts-Slice, der den Satz als Fall baut, oder Ausnahme mit Grund.

| Stelle | Satz in Kurzform | Frage | Ausgang |
|---|---|---|---|
| `SPEC-440` Nr. 5 d) | `update` und `delete` lesen ihr Objekt mit `forUpdate` an seinem Platz der Sperrreihenfolge, vor g) | F10 | `slice-434` Nr. 7 |
| `SPEC-440` Nr. 6 b) | verletzte Vorbedingung, auch leeres `actors`: `IllegalArgumentException` vor jedem Datenzugriff; mehrere Änderungen und Handelnde zulässig | F14 | `slice-434` Nr. 11 |
| `SPEC-440` Nr. 6 b) | erster Eintrag von `actors` stellt den `actor`: Principal, Eintrag der Verarbeitung, Anfordernder bzw. `source-scheduler`, Systemakteur der Stelle, sonst Name der Arbeit | F14 | `slice-434` Nr. 11 |
| `SPEC-440` Nr. 6 b) | Systemakteur ohne Identität, kein Handelnder; weitere Einträge allein für früher Handelnde und Beteiligte eines Laufs; Urheber einer Verarbeitung allein in `causes` | F14 | `slice-434` Nr. 11 |
| `SPEC-440` Nr. 6 b) | ob ein Weg die Prüfung im Befehl verlangt, sagt `SPEC-386`, nicht `actors` | F14 | Ausnahme: Rang-Zeiger auf `SPEC-386` Nr. 4 f) und Nr. 5, deren Fälle `slice-434` Nr. 9 baut |
| `SPEC-441` Nr. 1 a) | vertragswidrige Antwort eines Speichers oder der Lesesicht: Ausfall, Rollback, `PERSISTENCE_UNAVAILABLE` bzw. `POLICY_UNAVAILABLE`, Log ohne Werte | F06 | `slice-434` Nr. 3 |
| `SPEC-441` Nr. 1 a) | eine Zeile eines anderen Mandanten ist keine vertragswidrige Antwort, sie wird verworfen | F20 | `slice-434` Nr. 17 |
| `SPEC-441` Nr. 4 a) (2) | die Seitenform verwirft die fremde Zeile vor dem Zählen, bildet `nextCursor` allein aus Treffern und liest hinter ihr weiter | F20 | `slice-434` Nr. 17 |
| `SPEC-441` Nr. 4 c) | `StoreViolation` mit dem Code allein an der meldenden Operation, für jeden Aufrufer; sonst Nr. 1 a) | F08 | `slice-434` Nr. 5 |
| `SPEC-441` Nr. 6 d) | `removeBlock` mit Compare-and-Set; `false` aus `putBlock` oder `removeBlock` ist `CONFLICT` | F07 | `slice-434` Nr. 4 |
| `PERS-CT-25` | `removeBlock` mit veralteter und passender Version und ohne Vermerk | F07 | `slice-434` (Tag in der DoD) |
| `SPEC-336` Nr. 4 | jeder ladende oder aktivierende Aufruf liest den Stand in eigener Transaktion | F22 | `slice-446` Nr. 3 |
| `SPEC-336` Nr. 4 | wie oft ein Aufruf liest, legt die Spezifikation nicht fest | F22 | Ausnahme: Abgrenzung, die nichts zusagt; ein Fall zählte nur das Ist |
| `SPEC-300` Nr. 5 | fremde Zeile verworfen: nicht gefolgt, nicht gelesen, kein Wächter; nach Kennung die Antwort für eine nicht vorhandene Kennung | F20 | `slice-434` Nr. 17 |
| `SPEC-300` Nr. 5 | in jedem Bestand weder Kandidat noch Treffer: kein `limit`, kein `POLICY_QUERY_SCAN_SIZE`, keine Anzahl, kein `restrictedToReadable`, kein Prüfwert, kein Cursor; gilt für jede Antwort mit `restrictedToReadable`, darunter `SPEC-312` Nr. 7 g) und `SPEC-456` | F20 | `slice-434` Nr. 17 |
| `SPEC-300` Nr. 5 | Log nennt den Verstoß ohne Werte und Kennungen, die Antwort nicht | F20 | `slice-434` Nr. 17 |
| `SPEC-300` Nr. 5 | Grenze: Anzahl, Eindeutigkeit und `insert` des Adapters sieht der Anwendungsfall nicht | F20 | Ausnahme: Grenze; die Fälle sind die bestehenden `ISO-01` bis `ISO-06` (`SPEC-304` Nr. 1) |
| `SPEC-387` Nr. 7 | eine fremde Zeile ist kein Kandidat einer Liste | F20 | `slice-434` Nr. 17 |
| `SPEC-401` Nr. 1 e) | `properties` als Form, `fields` allein `typeId` und bei `UPDATE_OBJECT` `objectId`, `typeId` ein Literal | F24 | `slice-528` a) |
| `SPEC-401` Nr. 1 e) | `properties` Pflicht mit mindestens einem Attribut, sonst `PROCESS_DEFINITION_INVALID` | F28 | `slice-528` e) |
| `SPEC-401` Nr. 1 e) | Prüfung gegen den Snapshot bei Übergabe und Aktivierung, Schemawechsel nach `SPEC-463` Nr. 5 | F24 | `slice-528` a) |
| `SPEC-401` Nr. 1 e) | Objektbefehl einer Activity bei der Ausführung geprüft, Verstöße `CommandRejected` mit `SCHEMA_VALIDATION_FAILED`, Folge nach Nr. 3 e) (1) und (3) | F24 | `slice-297` |
| `SPEC-401` Nr. 1 e) (1) bis (3) | kein Entfernen, fehlender Wert `EVALUATION_ERROR`; pseudonymisiert nie `NO_EFFECT`; Versionen; Wertgleichheit | F26 | `slice-528` c) |
| `SPEC-401` Nr. 1 e) (4) | jedes Attribut ein eigenes Feld `properties.<attributeId>` | F25, F27 | `slice-528` b) und d); `slice-297` und `slice-545` nehmen die Form als Eingang |
| `SPEC-401` Nr. 3 e) | allein `CommandRejected` ist Abweisung; der Code einer Abweisung in anderer Ausnahme ist gescheiterter Versuch | F76 | `slice-530` c) |
| `SPEC-386` Nr. 2 | bei einer Verarbeitung ist der Handelnde der Eintrag nach `SPEC-348` Nr. 11, die Urheber stehen in dessen `causes`, ohne eigene Einträge in `actors` | F14 | Ausnahme: gleicht den Namen an `SPEC-440` Nr. 6 b) an, deren Fälle `slice-434` Nr. 11 baut |
| `SPEC-386` Nr. 4 f) | Aktivierung und zeitgesteuerte Übergänge außer dem Lauf einer führenden Quelle prüft erst die Berechnung | F12 | `slice-434` Nr. 9 |
| `SPEC-386` Nr. 5 | Aufwand der Prüfung gezählt wie `POLICY_MAX_EFFORT` | F04 | `slice-434` Nr. 1 |
| `SPEC-386` Nr. 5 | ohne gelaufene Prüfung im Befehl eines Principals oder Prozesses `POLICY_UNAVAILABLE` | F12 | `slice-434` Nr. 9 |
| `SPEC-386` Nr. 5 | jeder Lauf einer führenden Quelle prüft mit den Beteiligten und hält nach `SPEC-361` Nr. 2 zurück | F12 | `slice-434` Nr. 9 |
| `SPEC-386` Nr. 5 | Zurückschreiben, übrige zeitgesteuerte Übergänge, Aktivierung, Einschränkungsprotokoll, Schutzoperation, Notfallentzug, Systemakteure ohne Prüfung im Befehl, auch bei nicht auswertbarer Policy | F12 | `slice-434` Nr. 9 |
| `SPEC-386` Nr. 5 | jedes Ergebnis dieses Punkts weist die ganze Änderung ab | F12 | Ausnahme: Wortlaut an den neuen Satz davor angepasst, Wirkung unverändert |
| `SPEC-386` Nr. 9 a) (2) | ohne bisherige `causes` prüft allein die beendende Prüfung | F11 | `slice-434` Nr. 8 |
| `SPEC-386` Nr. 9 a) (4) | der Vermerk des Verwerfens endet mit der Prüfung der Berechnung auf Vorteile | F12 | Ausnahme: klarstellend, die Prüfung der Berechnung nach Nr. 9 a) ist unverändert, und ihren Fall baut `slice-434` Nr. 8 |
| `SPEC-388` Nr. 1 a) | ein `Reject` mit anderem Code wirkt wie `POLICY_UNAVAILABLE`, auch bei der Neuberechnung | F09 | `slice-434` Nr. 6 |
| `SPEC-388` Nr. 1 d) | die Vorschau zählt das Lesen eines Zielobjekts über einen Relationspfad als Schritt | F04 | `slice-434` Nr. 1 |
| `SPEC-172`, `SPEC-391`, `SPEC-392` | ein Schritt je über einen Pfad gelesenem Zielobjekt; Aufwand gezählt wie `ENGINE_MAX_STEPS` | F04 | `slice-434` Nr. 1 |
| `SPEC-461` Nr. 6 | Fehler eines Pfads wirkt erst beim Lesen mit seinem Code; fehlender Pfad oder unbekanntes Attribut `EVALUATION_ERROR` | F13, F19 | `slice-434` Nr. 10 und 16 |
| `SPEC-085` (`E2E-055`) | `title` an `document` und `note`, beide Objektbefehle mit `properties` | F28 | `slice-528` e) |
| `SPEC-366` Nr. 1 a) | `change` mit Vorher, Nachher, Relationen und verglichenen Pseudonymen; Wächter der Identitäten je Zustand | F21 | `slice-434` Nr. 18 |
| `SPEC-235` Nr. 3 | ungültige gespeicherte Form: `PSEUDONYMIZATION_UNAVAILABLE` ohne Wirkung, Form nicht im Log | F05 | `slice-434` Nr. 2 |
| `SPEC-236` Nr. 5 | ungebundener Tresor, wo gebraucht, ist fehlgeschlagener Aufruf; `TransactionFailed` folgt Nr. 8 | F23, F16 | `slice-446` Nr. 5, `slice-434` Nr. 13 |
| `SPEC-236` Nr. 5 c) und Nr. 8 | `TransactionFailed` am Tresor ist kein Ausfall der Operation, er folgt `SPEC-441` Nr. 2 e) | F16 | `slice-434` Nr. 13 |
| `SPEC-240` Nr. 1 | Aufrufe nach `attributeId`, dann nach der Bytefolge des Tokens | F15 | `slice-434` Nr. 12 |
| Historie | fünf Zeilen vom 2026-12-18 | — | Ausnahme: Protokoll, kein Satz mit Zusage |

**Festlegungen Policy/Modell/IAM** (Architect, 2026-12-18). Ausgänge wie bei den Festlegungen Prozesskern. Die
Spalte „Rote Mutation“ nennt die Änderung am Bau, die der Fall rot zeigen muss.

| Nr. | Stelle | Satz in Kurzform | Erwartung für den Bau | Rote Mutation | Verworfen, mit Grund | Ausgang |
|---|---|---|---|---|---|---|
| F31 | `SPEC-384` Nr. 4 b), d), e) (2) und (5), `SPEC-387` Nr. 9 b) (4) | bei `RECORD` Pflicht `recordKind` und `recordId`, verboten `typeId`, `objectId`, `proposed`, `proposedRelations` und in der Anfrage `attributeId`, `relationTypeId`, `targetRef`; `recordKind` und `recordId` bei jeder anderen Art verboten; `recordKind` außerhalb `SPEC-383` Nr. 2, `recordId` ohne Eintrag gleicher Art in `records` und ein zweiter Datensatz mit gleichem `recordKind` und `recordId` sind Verstöße; in `fields` und `links` eines Datensatzes allein die Felder, die `SPEC-383` Nr. 2 für seine Art nennt, bei `ACCESS_REQUEST` `requestedRole` nicht zusammen mit `requestedTarget`, `offerId` oder `relationTypeId`; ein fehlendes Feld hat keinen Wert; `beneficiary`, `requestedRole`, `requestedTarget` und `identityId` eines Prüfers verweisen nach d) und lesen `identities`, `roles` bzw. `objects` und `identities` | `ModelCaseReader` nennt je Feld den Verstoß mit Feldpfad; je Feld und Art ein Fall; je Art ein Fall mit fremdem Feld in `fields` und `links` und je Verweis in `links` ein Fall mit nicht geführter Kennung | Prüfung „`recordId` ohne Eintrag“ entfernt: der Fall mit nicht geführtem `recordId` besteht; Prüfung der Felder je Art entfernt: `links.beneficiary` bei `CAMPAIGN` besteht; Verweis in `links` nicht geprüft: `beneficiary` ohne Identität besteht | Freiheit lassen: ein Prüffall über einen nicht geführten Datensatz prüft nichts, ein Fehler im Modell bliebe unbemerkt; fremde Felder übergehen: ein Schreibfehler im Modell bliebe stumm; ein fehlendes Feld als Verstoß: `dormant` ist nach `SPEC-384` Nr. 4 b) wahlfrei | festgelegt |
| F32 | `SPEC-383` (Passung), `SPEC-384` Nr. 4 e) (3) | bei `RECORD` passt allein eine Aktion mit `R(art)` und `art` gleich `recordKind` | Fall `campaign.*` mit `recordKind` `ASSIGNMENT` ist Verstoß, mit `CAMPAIGN` nicht | Vergleich von `art` mit `recordKind` entfernt: der Fall mit fremder Art besteht | jede Aktion mit `R` an jedem Datensatz: die Entscheidung über einen Datensatz der falschen Art sagte über das Modell nichts | festgelegt |
| F33 | `SPEC-383` (Passung), `SPEC-384` Nr. 4 e) (3) | `O` passt bei jedem Typ; die Art in der Spalte (`O` Identität) nennt das gefragte Objekt und schränkt den Typ nicht ein | Aktion mit `O` Identität an einem Objekt eines anderen Typs ist kein Verstoß, in Prüffall und Inhaltsprüfung (`SPEC-384` Nr. 3) | Typprüfung je Art eingebaut: der Fall wird Verstoß | Prüfung je Art: „Quellobjekt“ und „Dienstidentität“ (`kind`) sind keine Typen, und `blf-policy` kennt die IAM-Typen nicht | festgelegt |
| F34 | `SPEC-385` Nr. 4, `SPEC-460` Nr. 10 a), c) | ein fehlender Wert eines vorhandenen Objekts reicht durch jede Funktion bis zum Ergebnis der Bedingung, außer durch `exists`, `isNull` und `coalesce`, die ihn auswerten, auch geschachtelt in ihrem Argument; ohne Kurzschluss | Erlaubnis mit `isNull(eq(rank, 1))` bzw. `coalesce(eq(rank, 1), true)` und fehlendem `rank`: `ALLOW`; Erlaubnis mit `eq(rank, 1)`: `DENY`; Verbot mit `eq(rank, 1)`: `DENY`; je Funktion aus `SPEC-460` Nr. 10 a) unter `isNull` ein Fall | Vergleich, Logik oder `containsItem` mit fehlendem Argument bleibt unbestimmt (Ist, E80): der Fall `isNull(eq(rank, 1))` liefert `DENY` | „von einer anderen Funktion gebraucht“ (unbekannt auch unter `isNull`): `SPEC-460` Nr. 10 a) sagt jeder Funktion außer den drei ein fehlendes Ergebnis zu, und `isNull` wäre über einem Vergleich wirkungslos; [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) c) („braucht“) trägt die Lesart, weil das Fehlen dort ausgewertet, nicht gebraucht wird | festgelegt |
| F35 | `SPEC-460` Nr. 7 a) | die Grenze von 38 Stellen gilt für Werte, die eine Funktion berechnet; ein gelesener `DECIMAL` innerhalb von `precision` seines Attributs wird exakt gelesen und verglichen | gelesener Wert mit 40 Stellen: `eq` mit sich selbst, `eq(coalesce(betrag, 0), betrag)` und `eq(if(true, betrag, 0), betrag)` ergeben je eine Entscheidung, nicht `FAILED`; `add` mit einem Ergebnis über 38 Stellen ist `EVALUATION_ERROR` (`POLICY_UNAVAILABLE`) | Stellenprüfung am gelesenen Wert (Ist `checkDigits`, Q6): der Vergleich liefert `FAILED`; Stellenprüfung am Ergebnis von `coalesce` bzw. `if`: diese Fälle liefern `FAILED` | Grenze auch beim Lesen: ein gespeicherter gültiger Wert machte jede Entscheidung über das Objekt zu `POLICY_UNAVAILABLE`, ohne Ende wiederholt (`SPEC-382` Nr. 7); `precision` hat keine Obergrenze | festgelegt |
| F36 | `SPEC-385` Nr. 6 und 9 | geprüft ist jede Beziehung, die die Auswertung liest und gegen einen Schritt hält; im Durchlauf ohne die ruhenden zählt eine übersprungene ruhende | Fall an der Grenze `POLICY_MAX_EFFORT` mit einer ruhenden Beziehung im Durchlauf ohne die ruhenden: mit ihr über der Grenze `POLICY_LIMIT_EXCEEDED`, eine Beziehung weniger darunter | ruhende im Durchlauf ohne die ruhenden nicht gebucht (V05): der Fall über der Grenze liefert eine Entscheidung | nicht zählen: der Aufwand hinge davon ab, ob die Datenhaltung ruhende vorab ausfiltert, gegen „in jeder Komposition gleich“ | festgelegt |
| F37 | `SPEC-385` Nr. 6 und 8 c) | bei `NEW` zählt je Verbot mit `path` jede vorgeschlagene Beziehung der Anfrage einmal, auch eine, mit der die Kette nicht beginnen kann | Fall an der Grenze mit einer vorgeschlagenen Beziehung einer anderen Art als jeder Anfang: mit ihr über der Grenze `POLICY_LIMIT_EXCEEDED`, ohne sie darunter; je `ONCE`, `ONE_OR_MORE`, `ZERO_OR_MORE` | allein Beziehungen der Art eines möglichen Anfangs gebucht (Ist): der Fall über der Grenze liefert eine Entscheidung; V06 (jede buchen) ist damit Soll, nicht Mutation | allein mögliche Anfänge zählen: `SPEC-385` Nr. 8 c) wertet jede vorgeschlagene Beziehung als Anfang, die Auswertung liest also jede; die Menge hinge sonst von der Art der Filterung ab | festgelegt |
| F38 | `SPEC-382` Nr. 1 c) und Nr. 8, `POL-CT-24` | eine Identität, die im Mandanten der Anfrage nicht vorhanden ist, auch eine, die allein in einem anderen Mandanten vorhanden ist: jede Umsetzung verweigert bei jedem Wert von `active`, mit derselben Entscheidung wie für eine Identität, die in keinem Mandanten vorhanden ist; maßgeblich ist der Bestand des Mandanten, nicht der der Umsetzung | `POL-CT-24` im Testkit mit `active` wahr und einer Identität, die in einem anderen Mandanten `ACTIVE` ist; die ausgelieferte Umsetzung verweigert auch bei einer Erlaubnis ohne Bezug zur Identität | Prüfung gegen die Identitäten des Mandanten entfernt, allein `active` gelesen: `POL-CT-24` liefert `ALLOW`; Prüfung installationsweit statt im Mandanten: die Anfrage mit der Identität des anderen Mandanten liefert `ALLOW` | `active` vertrauen: [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und d) verlangen die Verweigerung von jeder Umsetzung; eine verschiedene Antwort für fremd und unbekannt verriete den anderen Mandanten ([LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c)) | festgelegt |
| F39 | `SPEC-382` Nr. 1 h), `SPEC-385` Nr. 7 c) | eine `PolicyRequest` mit `explicit` bei einer Aktion außerhalb von `attribute.*` und `relation.*` lässt sich nicht bilden (`IllegalArgumentException`), ein Programmfehler wie jede andere Form nach Nr. 1 h) | Bilden mit `explicit` und `object.read`, `object.create`, `campaign.*` je `IllegalArgumentException`; mit `attribute.write` und `relation.create` gebildet | `explicit` außerhalb angenommen und wie bei einer Relation ausgewertet (E35) oder ohne Wirkung angenommen: das Bilden gelingt | ohne Wirkung annehmen: ein Aufrufer, der Schutz verlangt, bekäme still keinen; `DENY`: eine Entscheidung über eine Frage, die kein Aufrufer stellt (`explicit` setzen allein `SPEC-227` Nr. 2 und `SPEC-365` Nr. 4), verdeckte den Programmfehler | festgelegt |
| F40 | `SPEC-382` Nr. 1 h) und Nr. 8, `POL-CT-25` | Frage `relation.*` ohne `relationTypeId` oder `targetId` lässt sich nicht bilden; ein Ziel, das im Mandanten der Anfrage nicht vorhanden ist, auch allein in einem anderen Mandanten, verweigert jede Umsetzung (`DENY`) mit derselben Entscheidung wie ein Ziel in keinem Mandanten | Bilden ohne Ziel: `IllegalArgumentException`; `POL-CT-25` unter Erlaubnis mit Ziel „jedes“: beide Anfragen `DENY`, gleich; dasselbe unter einem Verbot | unbekanntes Ziel als `FAILED`: `POL-CT-25` rot; Prüfung des Ziels installationsweit: die Anfrage mit dem fremden Ziel liefert `ALLOW` | `FAILED`/`POLICY_UNAVAILABLE`: würde nach `SPEC-382` Nr. 7 ohne Ende wiederholt; eine verschiedene Antwort für fremd und unbekannt verriete den anderen Mandanten ([LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c)); die trennende Eingabe ist der Mandant der Anfrage ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und i) samt „Negative (Mandant)“) | festgelegt |
| F41 | `SPEC-384` Nr. 4 e) (5), `SPEC-387` Nr. 9 b) (4) | die genannten Listen innerhalb eines Eintrags sind Mengen: `assignedTo` und `permissions` einer Rolle, `owners` (nach `issuer` und `principalId`), `systemRoles`, `reviewers` (nach `identityId`), `permissions` von `call`, `proposedRelations` (nach `relationTypeId` und `targetId`); ein zweites gleiches Element ist Verstoß mit dem Feldpfad des späteren; der Wert eines `LIST`-Attributs in `attributes` oder `proposed` ist keine dieser Listen | `ModelCaseReader` legt nicht mehr zusammen und nimmt kein Doppel an; ein Fall je Liste; ein Fall mit gleichen Elementen im Wert eines `LIST`-Attributs besteht | Zusammenlegen statt Abweisen: der Fall mit Doppel besteht; Mengenprüfung auf jede Liste ausgedehnt: der Fall mit dem `LIST`-Wert wird Verstoß | Zusammenlegen oder Annehmen: ein Doppel ist ein Schreibfehler im Modell; `SPEC-308` Nr. 1 a) und „doppelte Aktion“ (`SPEC-384` Nr. 3) weisen ebenso ab | festgelegt |
| F42 | `SPEC-387` Nr. 9 b) (4) | der Ansatz eines Schritts liest den Typ am Beginn, die Schritte davor und `direction` des eigenen Schritts, nicht `repeat` und kein anderes Feld; ohne Wert von `direction` entfällt er | `ModelRelations` liest für den Ansatz `direction`, nicht den ganzen Schritt; Fall: Verstoß an `repeat` und falscher Ansatz nennen beide | Ansatz liest `repeat` mit: der Ansatz-Verstoß fehlt; Ansatz ohne `direction`: falscher Ansatz bei `REVERSE` | Lesart A: ohne Richtung ist der Anfang nicht bestimmt; Lesart C: `repeat` ändert den Anfang nicht | festgelegt |
| F43 | `SPEC-119` Nr. 3 und b), `SPEC-253` Nr. 10 c) | scheitert die Transaktion des Übergangs nach `VERIFIED`: aus `RECONCILING` bleibt der Auftrag dort, aus `IN_PROGRESS` nach einem schreibenden Aufruf `RECONCILING`, ohne ihn `RETRYABLE`; jede dieser Wiederholungen zählt gegen `PROVISIONING_MAX_READ_RETRIES` (`SPEC-119` Nr. 3 b)), danach `QUARANTINED` mit `RETRIES_EXHAUSTED` | `OrderProcessor.verifiedNotWritten` und die fünf Fälle auf `RECONCILING` | Zustand nach dem Scheitern `RETRYABLE` trotz schreibendem Aufruf: Fall rot | Lesart 2: der Versuch hatte Zielwirkung, `RETRYABLE` heißt „ohne Zielwirkung“; Lesart 3: kein neuer Zustand und keine neue Kante, die geschlossene Liste in Nr. 3 nimmt den Anlass auf | festgelegt |
| F44 | `SPEC-137` Nr. 11 a), c) (1), f) (bestehend) | das Ziel führt die Felder mit den Werten des Objekts; das Entfernen eines Werts aus einem freigeschalteten Feld, das nicht in `restrictingFields` steht, ist ein Entzug und zählt in `pending` ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p)); die Änderung eines einschränkenden Felds ist ein neues Recht (`SPEC-137` Nr. 11 e), f)) | `Revocations.goal` setzt die Felder, `pending` zählt Wertentfernungen, nicht die eines einschränkenden Felds; Start, wenn `slice-554` in `done/` liegt | `pending` zählt allein `REVOKE` und Zustand: der Fall mit entferntem Wert endet ohne Entzug | Lesarten 2 und 3 verengten [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p); kein neuer Satz, die Stelle ist eindeutig | festgelegt |
| F45 | `SPEC-339` Nr. 2, `SPEC-341` Nr. 3 | ein Mandant außer `DELETED`, auch gesperrt, ohne Zeile weicht ab: die Initialisierung schreibt die konfigurierte Zone mit `LIFECYCLE_TIME_ZONE_CHANGE`, `zoneChange.from` fehlt | Zelle „ohne Zeile“ der Matrix von `slice-529` mit Fall; ein `DELETED` Mandant ohne Zeile bleibt | Zeile ohne Ereignis geschrieben: der Fall findet kein Ereignis | ohne Ereignis wie beim Anlegen: die wirksame Zone wechselte ohne Audit, gegen [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) „Zeitzone“; Mandant ohne Zeile belassen: jede Operation bliebe `PERSISTENCE_UNAVAILABLE` ohne Weg zurück | festgelegt |
| F46 | `SPEC-357` Nr. 2 | Quellbindung mit `adapterType` außer `csv` und `successfactors` ohne Quellprofil: ungültig, `OPERATOR_BINDING_INVALID`; ein Quellprofil unter der Kennung eines Connectors bleibt zulässig (`slice-412` Q1) | Fall „unbekannte Quellprofile werden abgewiesen“ trägt `SPEC-357` Nr. 2; der Fall mit Quellprofil unter `keycloak` bleibt | Prüfung auf ein Quellprofil entfernt: die Bindung `ghost` wird übernommen | Q1 abweisen: Quell- und Zielkennungen sind getrennte Mengen, eine Quellbindung wählt nie einen Connector; Lesart B: eine Bindung ohne Ortsvertrag liefe bis zum ersten Lauf | festgelegt |
| F47 | `SPEC-440` Nr. 5 g) und Nr. 6 i), `SPEC-341` Nr. 1 c), `SPEC-125` c) und g) (1); Vertrag nach `ADR-0126`, Handelnde und Rückfluss nach [ADR-0127](../../adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) | die Markierung teilnehmerpflichtig weist keine Löschung ab; `ObjectCommandPort.delete` ruft nach Existenz und Version `MutationParticipant.removing` bei jedem gebundenen Teilnehmer, `open-iam-identity` führt darin die Folgen nach `SPEC-125` h) und i) aus, eine `BlfException` bricht ab, h) sieht den Stand danach; beim Anwenden des Löschprotokolls (`SPEC-125` g)) läuft `removing` nicht; Handelnde, Audit und Rückfluss in `SPEC-440` Nr. 6 i) (1) bis (6) nach [ADR-0127](../../adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) | der Fall „pflichtiger Modulteilnehmer lässt die Objektlöschung … offen“ entfällt mit Ziel F47; `removing` entsteht erst nach Annahme von [ADR-0127](../../adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md), mit Fällen, aufgebaut über die Ports: (a) Identität nach Austritt mit Lebenszyklus `DELETED` und bestätigtem Konto (`SPEC-125` i) (1)) wird gelöscht, Konto samt `account_of` entfernt; (b) Identität in `PLANNED` mit Zuweisung in `SCHEDULED` (zuweisbar, `SPEC-309` Nr. 3 b); ohne `role_assignment`, `SPEC-309` Nr. 1 c)) wird gelöscht, die Zuweisung endet mit `LIFECYCLE`; (c) Identität ohne Konto mit Zuweisung in `ACTIVE`: `OBJECT_REFERENCED`, Stand unverändert; `BlfException` aus `removing` lässt das Objekt stehen; Anwenden des Löschprotokolls ruft `removing` nicht; nach Annahme die Fälle der Fitness Function der ADR: (d) eigene Vorteile über eine Zuweisung in `SCHEDULED` mit Verbot: `OWN_ADVANTAGE_REJECTED`; (e) eigene Vorteile über einen vorgemerkten Zugriff in eine Gruppe, deren Mitgliedschaft ein Verbot trägt: `OWN_ADVANTAGE_REJECTED`; (f) der löschende Principal ist allein der gelöschten Identität zugeordnet, Zuweisung in `SCHEDULED` mit Verbot: `OWN_ADVANTAGE_REJECTED`; (g) Identität in `PLANNED` mit Zuweisung in `SCHEDULED`, Zugriff aus Anfrage und offener Anfrage als Begünstigte: `ROLE_ASSIGNMENT_CHANGE` mit dem Principal, `ACCESS_REQUEST_CHANGE` mit `governance-scheduler`, alle mit der `correlationId` des Commands, zur Beziehung des Zugriffs genau ein `ACCESS_GRANT_CHANGE`, kein `RELATION_DELETE` und genau eine Zeile `RelationChanged.v2`; (h) Vertragsrand: doppelte Zuweisungskennung zweier Teilnehmer oder ein Objekt eines anderen Mandanten in der Wirkung: Abbruch, Stand unverändert; (i) Doppel innerhalb von `open-iam-identity`: die `removeIdentity`-Umsetzungen von `open-iam-access` und `open-iam-governance` nennen dieselbe `pendingId` bzw. dieselbe Zuweisungskennung: `IllegalStateException` ohne Kennungen, Stand unverändert; (j) `blf-decision` hält eine Entscheidung, deren Abhängigkeitsstand allein die Gruppe eines Zugriffs aus Anfrage der gelöschten Identität nennt: nach der Löschung invalidiert; (k) `open-iam-provisioning` erhält in `apply` das entfernte Konto samt `account_of`, es entsteht kein Auftrag; (l) Identität mit `ACTIVE`-Ausnahme der Funktionstrennung, `ACTIVE`-Vertretung und offenem Auftrag eines Paars `successfactors`: `SOD_EXCEPTION_CHANGE` und `DEPUTYSHIP_CHANGE` mit `lifecycle-scheduler`, `PROVISIONING_DECISION` `DISCARDED` mit `provisioning-worker`, alle mit der `correlationId` des Commands; (m) Konto mit `DETERMINISTIC`-Attribut und Verbot über `eq` auf diesem Attribut gegen ein Attribut der Identität: die Löschung gelingt; (n) `RightsChangeGuard.check` mit `beforeEqualityForms` bei `context` `PROCESSING`, an einem Eintrag mit `after`, an einem ohne `before` und mit einem Attribut, das `before` nicht als `DETERMINISTIC` trägt: je `IllegalArgumentException` ohne Kennungen vor dem Datenzugriff, auch ohne aktives Modell | `POLICY_UNAVAILABLE` beibehalten: der Fall „Identität löschen“ endet abgewiesen; `removing` nach h) gerufen: in (a) hindert `account_of` noch, die Löschung endet mit `OBJECT_REFERENCED`; `removing` nicht gerufen: in (b) bleibt die Zuweisung `SCHEDULED`; `removing` beim Löschprotokoll gerufen: der Fall dazu wird rot; `removing` beendet auch `ACTIVE`: in (c) gelingt die Löschung; Guard liest das Vorher aus der Lesesicht: (d) endet `ALLOW` statt `OWN_ADVANTAGE_REJECTED`; `pending` fehlt in der Wirkung: (e) endet `ALLOW`; `identityMembership` fehlt: (f) endet `ALLOW`; Object-Komponente schreibt trotz `ownAudit` `RELATION_DELETE`: (g) zählt zwei Audit-Ereignisse zur Beziehung; doppelte Kennung zusammengelegt statt abgebrochen: (h) gelingt; `open-iam-identity` legt die Wirkungen zusammen statt nach Nr. 5 zu prüfen: (i) gelingt; `apply` erhält allein die Schreibvorgänge aus l): (j) die Entscheidung bleibt gültig; `apply` ohne die entfernten Konten oder ein Auftrag aus ihrer Entfernung: (k) wird rot; `actor` = erster Eintrag von `actors` statt Systemauslöser: (l) wird rot; Vorher-Formen aus der Lesesicht nach dem Entfernen: (m) endet `OWN_ADVANTAGE_REJECTED`; Vorbedingung entfernt: (n) liefert `Allow` bzw. `Reject` statt der Ausnahme | Lesart B (Ist ohne Tag): eine Identität wäre nie löschbar, `SPEC-125` h) und i) liefen leer; `removing` auch beim Löschprotokoll: `SPEC-125` g) (1) bis (6) legen dort Umfang und Folgen ohne Handelnden schon fest, ein zweiter Weg zu denselben Folgen liefe ohne Transaktion des Commands | festgelegt | <!-- d-check:ignore (abgelöste ADR) -->
| F48 | `SPEC-388` Nr. 1 e) (2) und Signatur, `PRS-CT-01` | ein vorgemerkter Zugriff mit `validTo` ≤ `at` trägt in `planned` nicht bei; zwei Aufrufer: die Prüfung auf eigene Vorteile (`SPEC-386` Nr. 4 c)) mit `at` gleich `RightsChange.at`, die Prüfung eigener Vorteile in Zielen (`SPEC-404` Nr. 3 a)) ohne `RightsChange` mit dem Prüfzeitpunkt, den `DerivedEffectGuard.check` einmal je Aufruf aus `Clock` liest; eine Entscheidung liest keinen vorgemerkten Zugriff ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b)) | `RecordPlannedAccess` mit `at`; `PRS-CT-01` mit `validTo` gleich `at` (nicht geliefert) und `validTo` nach `at` (geliefert); ein Fall mit vorgemerktem Zugriff und Erlaubnis über die Beziehung: `decide` liefert `DENY`; ein Fall an `DerivedEffectGuard.check` mit einer steuerbaren Uhr, die je Lesung um Δ vorrückt: Vorher ohne Zugriff, die Änderung legt einen vorgemerkten Zugriff mit `validTo` gleich erster Lesung plus Δ an, aus dem nachher ein Konto `ACTIVE` folgt: Gewinn, `REJECT` | Vergleich mit `at` entfernt: `PRS-CT-01` liefert den beendeten; `<` statt `≤`: der mit `validTo` gleich `at` wird geliefert; `decide` liest `planned`: ein Fall mit vorgemerktem Zugriff und Regel über die Beziehung liefert `ALLOW` statt `DENY`; `DerivedEffectGuard.check` liest die Uhr für Nachher erneut: Nachher steht bei `validTo`, der Zugriff trägt nicht bei, kein Gewinn, `ALLOW` statt `REJECT` | Lesart B: bis zum Lauf der Zeitsteuerung zählte ein Recht, das nie entsteht, gegen `SPEC-424` Nr. 4 („Prüfungen … als beendet“) | festgelegt |
| F49 | `SPEC-341` Nr. 10 | keine Voreinstellung an einer Operation der Ports und Verträge in `open-iam-api`, auch wo die Signaturen allein „Typen und Kennungen nach `SPEC-341` Nr. 10“ nennen | `keineOperationTraegtEineVoreinstellung` erfasst jede Operation jedes Ports und Vertrags in `open-iam-api`; `PORTS` führt sie alle | Voreinstellung an einem Parameter von `SourcePortRuns`: Fall rot | Lesart B: Kotlin- und Java-Aufrufer sähen verschiedene Verträge ([LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen)) | festgelegt |
| F77 | `SPEC-125` g) (1) bis (6) und j), `SPEC-402` Nr. 2 und Nr. 8, `SPEC-341` Nr. 1 c), `SPEC-428` Nr. 3 f) und Nr. 5, weitere nach [ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) | `MutationParticipant.replayDeletion(tx, tenantId, typeId, objectId, causes, correlationId): RemovalEffect` je Eintrag, bei jedem Teilnehmer und für jeden Typ, in der Transaktion, die die Löschung anwendet; `causes` `{ DELETION, actors: [], unknown }` an jeden Schreibweg, ein `CAUSES_UNKNOWN` je Eintrag; Bestehen nach den Sperren geprüft; `role_assignment` und Beziehung eines Zugriffs nennt `open-iam-access` mit `ownAudit`; kein `removeIdentity`; Bindung je Mandant nach Objekten vom Typ `role`, `access_offer`, `account`, `identity` und je Eintrag nach registrierten Typen und Arten; Audit mit `bootstrap` an jeder Stelle mit eigenem Handelnden; Mandant des Eintrags; Fehler rollt den Eintrag zurück | (a) Identität mit Zuweisung `ACTIVE`, Zugriff aus Anfrage, offener Anfrage als Begünstigte, Vertretung, Ausnahme, offenem Auftrag und Konto mit Freigabe, X mit Beziehung auf eine gelöschte Gruppe; Löschen, Datenhaltung zurück, Initialisierung: alles beendet bzw. entfernt, jedes Ereignis mit `bootstrap` und derselben `correlationId`, genau ein `ROLE_ASSIGNMENT_CHANGE` und ein `RelationChanged.v2` zur `role_assignment` ohne `RELATION_DELETE`, ein `CAUSES_UNKNOWN`, Kantenmenge von X `unknown`; (b) Rolle, (c) Zielobjekt, (e) Angebot, je mit offener Anfrage, (f) Organisationseinheit mit Mitglied und Untereinheit: `REVOKED` bzw. `TARGET_DELETED`, jede Anfrage `FAILED`, Mitglied ohne `identity_unit`, Untereinheit Wurzel; (d) dieselbe `objectId` in A und B mit Zuweisung `ACTIVE`, Eintrag allein in A: B unverändert; (g) Teilnehmer wirft: `InitializationFailed`, die nächste wendet einmal an; zwei Initialisierungen gleichzeitig: ein Satz Ereignisse, beide `READY`; (h) Rolle im Mandanten ohne gebundenen Teilnehmer von `open-iam-access`, Identität ohne gebundenen Teilnehmer von `open-iam-governance`: `PORT_NOT_CONFIGURED` ohne Schreiben, ohne anzuwendenden Eintrag `READY`; (i) Handelnde: Identität mit zugeordnetem Principal und offener Anforderung, als Verantwortliche einer Dienstidentität, als Mitglied einer Einheit und in einem angehaltenen Lauf: `PRINCIPAL_LINK_CHANGE` `DETACHED` und `LAPSED`, `RESPONSIBLE_LOST`, `ORGANISATION_CHANGE` und `SOURCE_RUN_CHANGE` `EXPIRED` mit `DATA_DELETED`, jedes mit `bootstrap`; (j) Zielobjekt mit einem Zugriff in `SCHEDULED`: `TARGET_DELETED`, genau ein `ACCESS_GRANT_CHANGE` mit `bootstrap`, kein `RelationChanged.v2`, Kantenmenge der Art an der Identität `unknown` | `replayDeletion` nicht gerufen: (a) Zuweisung bleibt `ACTIVE`; nach dem Entfernen der Relationen: (a) `role_assignment` weg, Zuweisung nicht beendet; allein Identitäten: (b), (c), (e) offen; Anfragen nur nach Begünstigtem, Rolle, Zielobjekt: (e) rot; `governance-scheduler`, `lifecycle-scheduler` oder `provisioning-worker` statt `bootstrap`: (a) rot; `OPERATION` ohne `unknown` oder Entfernen ohne Vereinigung: (a) rot; `removeIdentity` gerufen: (a) Abbruch; Teilnehmer sucht allein nach `objectId`: (d) rot; Bestehen vor der Sperre geprüft: (g) doppelte Ereignisse; Bindungsprüfung fehlt: (h) rot; `principal-link-scheduler`, Akteur eines früheren Übergangs oder ein Principal an einem Ereignis von (i): (i) rot; vorgemerkter Zugriff bleibt oder endet ohne `unknown`: (j) rot | `removing` mit Systemkontext (widerspricht [ADR-0127](../../adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) Nr. 8); `removeIdentity` (nur Identitäten); `apply` (nach dem Schreiben); Operation je Mandant an `InitializationParticipant` (Folgen außerhalb der Transaktion); Urheber im Eintrag des Löschprotokolls (Change Request, nicht fail-closed); `OPERATION` ohne Person (fail-open) | ADR Accepted, Spec-Sätze geschrieben |

**Satztabelle Policy/Modell/IAM** (Architect, 2026-12-18; Bereich `008008051..` auf `spec/specification.md`). Die
Sicht ändert sich nicht: `ADR-0126` <!-- d-check:ignore (abgelöste ADR) -->
nutzt die bestehende Kante `MutationParticipant` (Object-Komponente zu den IAM-Modulen), `planned` die Kante
`PlannedRelationSource`. Ein allein umbrochener Satz steht nicht in der Tabelle.

| Stelle | Satz in Kurzform | Frage | Ausgang |
|---|---|---|---|
| `SPEC-383` | Passung: `O` bei jedem Typ, `R(art)` allein bei gleichem `recordKind`, `T` allein bei `TENANT` | F32, F33 | `slice-365` |
| `SPEC-384` Nr. 4 b) | Felder von `fields` und `links` je Art, fehlendes Feld ohne Wert, Verweise in `links` | F31 | `slice-365` |
| `SPEC-384` Nr. 4 d) | `recordKind` außerhalb `SPEC-383` Nr. 2, `recordId` ohne Eintrag gleicher Art, Verweis in `links` ohne geführtes Ziel | F31 | `slice-365` |
| `SPEC-384` Nr. 4 e) (2) | Felder bei `RECORD` und bei den anderen Arten | F31 | `slice-365` |
| `SPEC-384` Nr. 4 e) (3) | Aktion bei `RECORD`; `O` bei jedem Typ | F32, F33 | `slice-365` |
| `SPEC-384` Nr. 4 e) (5) | zweiter Datensatz gleicher Art und Kennung | F31 | `slice-365` |
| `SPEC-384` Nr. 4 e) (5) | genannte Listen innerhalb eines Eintrags als Mengen, Feldpfad des späteren Elements; Wert eines `LIST`-Attributs ausgenommen | F41 | `slice-415` |
| `SPEC-387` Nr. 9 b) (4) | Ansatz liest `direction`, nicht `repeat` | F42 | `slice-452` |
| `SPEC-387` Nr. 9 b) (4) | Doppel von Datensätzen und innerhalb eines Eintrags; Leser von `recordKind`, `recordId`, `targetRef`, `action` und der Felder von `fields` und `links` | F31, F41 | `slice-365`, `slice-415` |
| `SPEC-382` Nr. 1 c) und Nr. 8 | Identität, die im Mandanten nicht vorhanden ist, wird bei jedem `active` verweigert | F38 | `slice-378` |
| `POL-CT-24` | Fall dazu im Testkit, fremde Identität aktiv im anderen Mandanten | F38 | `slice-378` |
| `SPEC-119` Nr. 3 (Einleitung, `IN_PROGRESS → RECONCILING`, `RECONCILING → RECONCILING`, b)) | gescheiterte Transaktion des Übergangs nach `VERIFIED` | F43 | `slice-435` |
| `SPEC-119` Nr. 3 (Fehler vor dem ersten schreibenden Aufruf) | Ausnahme für `RECONCILING` an der allgemeinen Regel | F43 | `slice-435` |
| `SPEC-253` Nr. 10 c) | dasselbe am Konto | F43 | `slice-435` |
| `SPEC-339` Nr. 2, `SPEC-341` Nr. 3 | Mandant ohne Zeile, `zoneChange.from` fehlt; Ausnahme der Initialisierung an der Regel „Fehlt die Zeile“, allein für einen Mandanten, der nicht `DELETED` ist | F45 | `slice-529` |
| `SPEC-357` Nr. 2 | Quellbindung ohne Quellprofil ungültig; Quellprofil unter Connector-Kennung zulässig | F46 | `slice-446` Nr. 2 |
| `SPEC-440` Nr. 6 i) | Markierung weist keine Löschung ab, Modul führt die Folgen über `removing` vor h) aus; nicht beim Löschprotokoll, dort `SPEC-125` g) (1) bis (6) | F47 | `slice-446` Nr. 6 (Fall entfällt); Bau nach `ADR-0126` und nach Annahme von [ADR-0127](../../adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) an der Zeile `wave-005-iam` der Roadmap | <!-- d-check:ignore (abgelöste ADR) -->
| `SPEC-440` Nr. 5 g) | Schritt `removing` nach Existenz und Version | F47 | wie oben |
| `SPEC-341` Nr. 1 c) | Operation `removing` mit Signatur, Wirkung in `open-iam-identity`, Abbruch; Ausnahme an der Regel „Der Teilnehmer weist keine Änderung ab“ | F47 | wie oben |
| `SPEC-125` c) und g) (1) | Folgen des Modulteilnehmers zwischen Version und Referenzen; `removing` nicht beim Löschprotokoll | F47 | wie oben |
| `SPEC-388` Nr. 1 e) (2), Signatur von `planned`, `SPEC-304` Nr. 1 (`PRS-CT-01`) | Vormerkung mit `validTo` ≤ `at` trägt nicht bei; zwei Aufrufer mit je eigener Quelle von `at` (`RightsChange.at`, Prüfzeitpunkt von `DerivedEffectGuard.check`); Grenzfall `validTo` gleich `at` | F48 | `slice-446` Nr. 9 |
| `SPEC-137` Nr. 11 f) | einschränkendes Feld ändert sich als neues Recht (Verweis auf e) und das Lastenheft) | F44 | `slice-436` |
| `SPEC-341` Nr. 10 | keine Voreinstellung an Ports und Verträgen in `open-iam-api` | F49 | `slice-448` Nr. 18 |
| Historie | drei Zeilen vom 2026-12-18 | — | Ausnahme: Protokoll, kein Satz mit Zusage |

**Satztabelle Löschen mit Teilnehmer und Policy-Nachtrag** (Architect, 2026-12-19; nach Annahme von
[ADR-0127](../../adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md)
und dem Merge von `slice-556`, Bereich `aa4ac2993..` auf `spec/specification.md` und `spec/architecture.md`). Ein
allein umbrochener Satz steht nicht in der Tabelle.

| Stelle | Satz in Kurzform | Frage | Ausgang |
|---|---|---|---|
| `SPEC-341` Nr. 1 c) | `removing(tx, write, typeId, objectId): RemovalEffect`; Typen `RemovalEffect`, `RemovedRelation`; (1) bis (4) Inhalt, `before`/`after`, Vollständigkeit gegen die Quellen der Prüfung, `auditEvents` ohne eigenes Audit | F47 | `slice-446` Nr. 6 |
| `SPEC-341` Nr. 10 d) | `removeIdentity(tx, write, identityId): RemovalEffect` in `removing` | F47 | wie oben |
| `SPEC-440` Nr. 2 h) | `ownAudit` ist eine eigene Aktion an Stelle von `RELATION_DELETE` | F47 | wie oben |
| `SPEC-440` Nr. 5 g), h), k), l), n) | Vorlesen der Relationen mit Ruhestand, `removing`, Entfernen; h) danach; k) mit der Änderung nach Nr. 6 i); l) schon entfernt; n) Ereignisse der Wirkungen | F47 | wie oben |
| `SPEC-440` Nr. 6 b) | `actor` der Ereignisse aus der Wirkung nach Nr. 6 i) (5) | F47 | wie oben |
| `SPEC-440` Nr. 6 i) (1) bis (6) | Vereinigung, Vertragsrand mit `IllegalStateException` ohne Kennungen, Entfernen und `ownAudit`, eine Prüfung mit Vorher aus `before`, Handelnde je Ereignisart und `correlationId`, Audit allein durch die Object-Komponente | F47 | wie oben |
| `SPEC-388` Nr. 1 b) | `RightsChange.pending`, `PlannedPendingChange`, `PendingState`; `pendingId` höchstens einmal; Vorher beim Löschen allein aus `before` | F47 | wie oben |
| `SPEC-388` Nr. 1 e) (2) | Einträge aus `pending` treten zu `unended` und `planned` | F47 | wie oben |
| `SPEC-125` b), c), h), i) | Zugriffe aus Anfragen und Konten entfernt die Object-Komponente aus der Wirkung; Freigaben `open-iam-provisioning` | F47 | wie oben |
| `SPEC-424` Nr. 6 b), Nr. 7 | Zugriffe mit `ownAudit`, vorgemerkte in `pending`; genau ein `ACCESS_GRANT_CHANGE` und ein `RelationChanged.v2` | F47 | wie oben |
| `SPEC-310` Nr. 6 d), `SPEC-314` Nr. 4 | gescheiterte Anfragen beim Löschen in der Wirkung, `actor` `governance-scheduler` | F47 | wie oben |
| `SPEC-311` Nr. 4 e), `SPEC-412` Nr. 7 | Ende der Ausnahme bzw. Vertretung beim Löschen als Ereignis der Wirkung | F47 | wie oben |
| `SPEC-123` e1) | Verwerfen beim Löschen einer Identität trägt `provisioning-worker` | F47 | wie oben |
| `ARC-002` (Sicht) | Object-Komponente entfernt beim Löschen auch, was die Teilnehmer nennen, prüft einmal, schreibt deren Audit | F47 | wie oben |
| `SPEC-385` Nr. 4 | fehlender Wert durch jede Funktion außer `exists`, `isNull`, `coalesce`, auch geschachtelt; Lesart zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) c) | F34 | `slice-375` |
| `SPEC-460` Nr. 7 a) | Stellengrenze allein für Werte, die eine Funktion berechnet; gelesener `DECIMAL` exakt | F35 | `slice-375` |
| `SPEC-385` Nr. 6 | geprüfte Beziehung: übersprungene ruhende, jede vorgeschlagene je Verbot mit `path` | F36, F37 | `slice-377` |
| `SPEC-382` Nr. 1 h) | `explicit` außerhalb `attribute.*`/`relation.*` und `relation.*` ohne Ziel nicht bildbar; Ziel nicht im Mandanten `DENY`, gleich für fremd und unbekannt | F39, F40 | `slice-378` |
| `SPEC-382` Nr. 8, `POL-CT-25` | Vertrag und Fall im Testkit zum Ziel | F40 | `slice-378` |
| `SPEC-385` Nr. 7 c) | Verweis auf Nr. 1 h) | F39, F40 | `slice-378` |
| `SPEC-341` Nr. 1 c) (`apply`, (4)), Nr. 10 d) | `apply` erhält die entfernten Objekte und Relationen; Vereinigung in `open-iam-identity` mit Abbruch; `auditEvents` als `AuditEventDraft` | F47 (Nachreview R-1, R-4, R-9) | `slice-446` Nr. 6 |
| `SPEC-440` Nr. 5 g), l), Nr. 6 i) (2) bis (5) | Lesezeitpunkt von Stand und Formen des Vorher vor dem Entfernen; Änderung an `apply`; Doppel in `open-iam-identity`; `lifecycle-scheduler` und `provisioning-worker` beim Löschen | F47 (R-1 bis R-4) | wie oben |
| `SPEC-388` Nr. 1 b) | `beforeEqualityForms` allein beim Löschen mit Teilnehmer; Vorherbild nennt dessen Formen | F47 (R-3) | wie oben |
| `SPEC-388` Nr. 1 b) (Vorbedingung) | `beforeEqualityForms` außerhalb seiner Form: `IllegalArgumentException` am Guard | F47 (Nachschau N-2) | wie oben |
| `SPEC-311` Nr. 4 e), `SPEC-412` Nr. 7 | `lifecycle-scheduler` beim Löschen | F47 (R-2) | wie oben |
| `SPEC-125` i) | kein Auftrag aus der Änderung an `apply` | F47 (R-4) | wie oben |
| `SPEC-460` Nr. 7 a) | durchreichende Funktionen (`if`, `coalesce`, `min`, `max`) ohne Stellengrenze | F35 (R-5) | `slice-375` |
| `SPEC-382` Nr. 1 h) | Lastenheft-Punkte a) und i) | F40 (R-7) | `slice-378` |
| Historie | vier Zeilen vom 2026-12-19 | — | Ausnahme: Protokoll, kein Satz mit Zusage |

**Satztabelle Onlyby, Worker und Werttypen** (Architect, 2026-12-19; nach Annahme von
`ADR-0124` und der Operator-Antwort zu F03, auf <!-- d-check:ignore (abgelöste ADR) -->
`spec/specification.md` und `spec/architecture.md` ab `819931634`). Ein allein umbrochener Satz steht nicht in der
Tabelle.

| Stelle | Satz in Kurzform | Frage | Ausgang |
|---|---|---|---|
| `SPEC-402` Nr. 9 e) | ob ein `onlyBy` gilt, liest die Prüfung beim Bezug nach k); Person des Eintrags ohne Einfluss | F29 | `slice-530` |
| `SPEC-402` Nr. 9 k) (1) bis (4) | `OnlyByCondition` je Art mit Umsetzung und Bedingung; `false` bei fehlendem Bezug, fehlender Angabe, fehlender Umsetzung; fremder Mandant wie nicht vorhanden; `ScopeViolation`; Ausfall des Speichers | F29 | `slice-530` |
| `SPEC-402` Nr. 9 Verweisform, b), k) (2), nach Annahme von [ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) | `ACTIVATION` mit `version`, gesetzt von der Aktivierung; Bedingung allein an diesem Stand; ohne `version` fehlende Angabe | F29 | `slice-530` |
| `SPEC-402` Nr. 9 k) (4), nach Annahme | Umsetzung Pflicht, sobald das Modul der Art komponiert ist, sonst `PORT_NOT_CONFIGURED` | F29 | `slice-530` |
| `SPEC-348` Nr. 4 und Nr. 11, `SPEC-388` Nr. 1 b), `SPEC-404` Nr. 3, nach Annahme | `ActorRecord.onlyBy` in der Verweisform; auslösende Urheber ausgewählt nach Nr. 9 l), auch im Guard der Rechteänderung und der Konten | F29 | `slice-530` (Prozessbefehle, Zuweisungsschranke); jede weitere Stelle folgt mit ihrem Bau |
| Sicht: Pflichtverträge über der Vertragstabelle, nach Annahme | `SPEC-402` Nr. 9 k) unter den Pflichtverträgen | F29 | `slice-530` |
| `SPEC-402` Nr. 9 l) | eine Auswahl in `blf-api` mit dem Weg, wendet e), g) und f), h), j) an; jede Stelle ruft sie, Aufrufer namentlich, nach Annahme auch `MutationGuard` | F29 | `slice-530` (Prozessbefehle, Zuweisungsschranke); jede weitere Stelle folgt mit ihrem Bau, ihr Fall steht in der Matrix von `slice-530` |
| `SPEC-401` Nr. 2, `SPEC-309` Nr. 3 h) und j) | auslösende Urheber ausgewählt nach Nr. 9 l) | F29 | `slice-530` |
| `ARC-086`, Vertragstabelle (Sicht) | Auswahl in `blf-api`, Zeile `OnlyByCondition` mit jedem Aufrufer | F29 | `slice-530` |
| `SPEC-486` Nr. 5 a) bis d) | `Error` im Worker: Rückruf, Fortsetzen allein bei einer Einheit mit Zählung, sonst Anhalten im Replikat, Logzeile | F03 | `slice-290` §6: der Planner schneidet den Bau als eigenen Slice |
| `SPEC-531` Nr. 5 | Verweis auf SPEC-486 Nr. 5 mit `iam.work.halted` | F03 | `slice-290` §6: der Planner schneidet den Bau als eigenen Slice |
| `SPEC-359` Nr. 8 | Ablauf der Lease als Versuch, Ende mit `SOURCE_UNAVAILABLE` bzw. `SOURCE_APPLY_INCOMPLETE` | F03 | `slice-290` §6: der Planner schneidet den Bau als eigenen Slice |
| `SPEC-128`, `SPEC-368` (Zeile `SOURCE_UNAVAILABLE`), `SPEC-992`, `SPEC-993`, `SPEC-455` Nr. 2 c) | Feld `error`; Fehlercode; zwei Momentwerte | F03 | `slice-290` §6: der Planner schneidet den Bau als eigenen Slice |
| `ARC-008` (Sicht) | Worker bei `Error`, je Einheit | F03 | `slice-290` §6: der Planner schneidet den Bau als eigenen Slice |
| `SPEC-385` Nr. 7 d), `SPEC-440` Nr. 4 a) | Reihenfolge der Fragen | F17 | `slice-434` Nr. 14 |
| `SPEC-236` Nr. 2 | Reihenfolge von `addRef` | F17 | `slice-434` Nr. 14 |
| `SPEC-461` Nr. 2 | `INTEGER` für berechnetes `DECIMAL` | F18 | `slice-434` Nr. 15 |
| `SPEC-460` Nr. 3 c) | Elementtypen der Sammlung, `LIST<T>` am Pfadende abgewiesen | F19 | `slice-434` Nr. 16 |
| `SPEC-401` Nr. 1 e) (5), Nr. 3, `SPEC-457` | Werttypen der Felder `properties.<attributeId>` | F25 | `slice-528` b), `slice-297` |
| Historie | drei Zeilen vom 2026-12-19 | — | Ausnahme: Protokoll, kein Satz mit Zusage |

**Festlegungen Persistenz/API/Testkit** (Architect, 2026-12-18). Ausgänge wie bei den Festlegungen Prozesskern; die
Spalte „Rote Mutation“ wie bei Policy/Modell/IAM. Keine Festlegung hat Architekturwirkung: Jede schärft einen
bestehenden Port, Adapter oder Fallkatalog, keine Kante der Sicht und keine Abhängigkeit ändert sich. Deshalb entsteht
keine ADR.

| Nr. | Stelle | Satz in Kurzform | Erwartung für den Bau | Rote Mutation | Verworfen, mit Grund | Ausgang |
|---|---|---|---|---|---|---|
| F50 | `SPEC-441` Nr. 7, Ausnahme an Nr. 2 g) (2), `PERS-CT-18` | das Ereignis aus `seal` gehört zur Kette von `scope` (`TENANT(t)`: `tenantId` t; `INSTALLATION`: `installationId`, kein `tenantId`); sonst `ScopeViolation` nach `seal`, vor dem Schreiben von Ereignis und Kopf, Rollback nach Nr. 2 a); Meldung ohne Kennung eines Mandanten | `AuditLog.append` beider Bindungen prüft das Ergebnis von `seal`; `PERS-CT-18` mit drei `append`, je im passenden Geltungsraum von `execute`: in `TENANT(A)` mit Ereignis von B und mit Ereignis der Installation, in `INSTALLATION` mit Ereignis von A; je `seal` einmal gerufen, Meldung ohne A, B und Installation | Prüfung nach `seal` entfernt: in jedem der drei Aufrufe steht das fremde Ereignis in der Kette, Fall rot; Mandant in die Meldung geschrieben: Fall rot | Lesart A (Prüfung vor `seal`): das Ereignis entsteht erst in `seal`; allein der Kern prüft: eine fremde Bindung des Ports schriebe in die falsche Kette ([LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)) | festgelegt |
| F51 | `SPEC-382` Nr. 1 h) | `typeId` genau bei `OBJECT`, `NEW`, `ALL_OF_TYPE`, `ANY_OF_TYPE`; `objectId` Pflicht bei `OBJECT`, wahlfrei bei `NEW`, fehlt bei den übrigen; andere Form ist `IllegalArgumentException` beim Bilden | `Resource` prüft im Konstruktor; ein Fall je Art mit fehlendem und mit überzähligem Feld | Prüfung von `objectId` bei `ALL_OF_TYPE` entfernt: der Fall mit `objectId` bildet sich | Entscheidung `DENY` bei falscher Form: eine falsche `Resource` ist ein Fehler des Aufrufers, keine Frage an die Policy | festgelegt |
| F52 | `SPEC-441` Nr. 2 h) (2) | scheitert das Zurückrollen bei der Rückgabe, ist es ein Fehler der Verbindung; wirft die Prüfung, ist sie nicht bestanden | Vorrat verwirft die Verbindung in beiden Fällen; Fall mit werfendem Rollback und mit werfender Prüfung | Ausnahme der Prüfung als bestanden gewertet: die Verbindung wird wieder verliehen, Fall rot | Ausnahme weiterreichen: die Rückgabe käme nach dem Ergebnis, der Aufrufer erhielte einen Fehler einer schon beendeten Transaktion | festgelegt |
| F53 | `SPEC-128` | `toString` von `ValidationRequest`, `EvaluationRequest` samt `change`, `AttributeQuery` und `UndeterminedPreview` nennt keinen Attributwert und kein `previewDigest`; das sind die Eingaben, die die Laufzeit von einem Aufrufer annimmt und bei einer Abweisung in der Hand hat | je Typ ein Fall mit gesetztem Wert und Digest, die Textform enthält keines von beiden | `data class` ohne eigenes `toString`: der Wert steht im Text, Fall rot | allein Logeinträge regeln: die Textform gelangt über Ausnahmen in Logs ([LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz), „keine … vollständigen Attributwerte“); jeden Typ der Port-Module mit Werten einschließen (`ObjectInstance`, `Record`): sie erreichen Log und Fehlerantwort nach dem Satz davor allein über Kennungen, akzeptiertes Negativ (§6) | festgelegt |
| F54 | `SPEC-441` Nr. 4 d) | `limit` > 0 bei `eraseTenant` jedes Speichers, des `RecordStore` und des Tresors sowie bei `removeForms`, `purgeSent`, `purge`; 0 und negativ sind `IllegalArgumentException` vor jedem Zugriff | je Operation ein Fall mit 0 und mit −1, Speicher unverändert | Prüfung bei `purge` entfernt: `purge(0)` kehrt zurück, Fall rot | 0 als „nichts“: verdeckt einen Fehler des Aufrufers in einer Schleife ohne Fortschritt; lesende Operationen mit `limit` sind ausgenommen (akzeptiertes Negativ: sie entfernen nichts, `limit` 0 liefert eine leere Seite ohne Schaden) | festgelegt |
| F55 | `SPEC-441` Nr. 4 a) (3), `PERS-CT-21` | bei `TOKENIZED` nimmt `COLUMN` die Formen aus `equalityForms` und vergleicht mit dem Text der Form; unbestimmter Wert, Form bei einem Attribut ohne `TOKENIZED` und Klartext bei einem Attribut mit `TOKENIZED` sind Programmfehler vor dem Zugriff | `pageByValue` beider Bindungen; `PERS-CT-21`: `COLUMN` mit der Form findet das Objekt, Klartext, unbestimmter Wert und Form ohne `TOKENIZED` sind eine Ausnahme ohne Fehlercode; `BindTest` prüft das interne `bind` und trägt die Stelle nicht | Vergleich mit dem Klartext statt der Form: das Objekt wird nicht gefunden, Fall rot; Klartext bei `TOKENIZED` angenommen: die Seite ist leer statt Ausnahme, Fall rot | Form allein bei `FORM_TABLE`: `SPEC-256` Nr. 4 legt die Form auch in die Spalte; Klartext als „trifft nichts“: verdeckt einen Fehler des Anwendungsfalls, der die Form vorher bildet (`SPEC-238` Nr. 2) | festgelegt |
| F56 | `SPEC-256` Nr. 1 a) (neu) | Schemaergänzung: Schemadatei mit mindestens einer Tabelle; ohne Tabelle, unbekannte Tabelle des Grundschemas oder Modulressource mit Grundtabelle ist `IllegalArgumentException` ohne Datei; jede Tabelle gleicht der der vollen Datei mit allen Spalten und Constraints, die die Ableitung bildet, auch denen, deren Form der Adapter wählt | Fälle: leere Wahl, unbekannte Tabelle, Modul mit `outbox`; Vergleich jeder Tabelle der Ergänzung mit der vollen Datei | ein Constraint einer Tabelle in der Ergänzung weggelassen: Vergleich rot | Ergänzung ohne Constraints: eine bestehende Datenhaltung nähme Werte an, die die volle Datei abweist | festgelegt |
| F57 | `SPEC-441` Nr. 5, `PERS-CT-13` | `occurredAt`, `handledAt`, `sentAt` unverändert auf die Nanosekunde, nicht gekürzt wie `DATETIME` | `PERS-CT-13` mit Nanosekundenanteil 1 und 999 999 999 über `unsent`, `unhandled`, `trace` | Spalte `timestamptz` ohne Rest: der Anteil 1 kommt als 0 zurück, Fall rot | Kürzen auf Mikrosekunden wie `DATETIME`: der Prüfwert nach `SPEC-402` Nr. 3 g) über den Zeitpunkt passte nicht mehr | festgelegt |
| F58 | `SPEC-222` Nr. 2 c) | unzulässige Zeichenkette bei der Erzeugung: `IllegalArgumentException` vor `sign`, weder Signatur noch Prüfpunkt noch `AUDIT_CHECKPOINT` | Fall über die Erzeugung eines Prüfpunkts mit einzelnem Surrogat: Signierer nicht gerufen, kein Prüfpunkt, kein Ereignis; er entsteht mit dem Bau der Erzeugung (slice-514); bis dahin nennt kein KDoc diese Abweisung | Prüfung nach `sign`: der Signierer wird gerufen, Fall rot | Fehlercode an der Erzeugung: die Eingabe stammt aus dem Kern selbst, ein Fehler dort ist ein Programmfehler | festgelegt; Fall in slice-514, Tag der Long-Darstellung in slice-448 Nr. 9 |
| F59 | `SPEC-440` Nr. 6 d), `SPEC-314` Nr. 4 c) | `AuditWriter.append` prüft jedes Ereignis vor dem ersten Anfügen: Mandant zu `scope` (`ScopeViolation`), Werte in I-JSON (`IllegalArgumentException`); nach Abweisung keines angefügt; `before`/`after` von `governance` allein JSON-Werte ohne Zyklus und Bruchzahl | Fälle: zweites Ereignis der Liste aus B, Zahl 2^53, einzelnes Surrogat, Zyklus in `before`; kein Ereignis angefügt | Abweisung nach dem ersten Anfügen: das erste Ereignis steht, Fall rot; `IllegalArgumentException` statt `ScopeViolation` beim Mandanten: Fall rot | Prüfung je Ereignis beim Anfügen: eine halb geschriebene Liste bliebe bis zum Rollback in der Transaktion sichtbar | festgelegt |
| F60 | `SPEC-382` Nr. 1 b) | Abbruch im Log mit den Feldern nach `SPEC-128`, `outcome` und `result` `ABORTED`, `code` ohne Wert; weder Typ noch Meldung noch Stapel des Fehlers | Fall mit werfender Policy und Meldung mit Wert: Logeintrag mit den Feldern, Meldung fehlt | Meldung der Ausnahme geloggt: Fall rot | Typ des Fehlers loggen: der Typ einer Bibliothek kann Werte oder Pfade tragen | festgelegt |
| F61 | `SPEC-382` Nr. 2 f) | wirft das Schreiben des Logeintrags eines Schritts, bleiben Abweisung, Code und Entscheidung unverändert | Fall mit werfendem Logger bei `DENY` und `FAILED`: Ergebnis unverändert | Ausnahme des Loggers weitergereicht: Fall rot | Abbruch nach Nr. 1 b): ein Fehler der Beobachtung änderte eine Entscheidung | festgelegt |
| F62 | `SPEC-532` Anm. 7 Nr. 1 | vor dem ersten Release keine Zusage früherer Konstruktoren, Signaturen oder Voreinstellungen der Port-Module, auch nicht für Java; ab dem Release gilt `SPEC-079` | die vier Fälle zu früheren Formen entfallen mit Ziel F62 in der Umzugsbilanz oder bleiben ohne Tag | — (keine Zusage, kein Fall) | Lesart A (Zusage je Typ jetzt): band jede Änderung vor dem Release; [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) setzt die Kompatibilität am Release | festgelegt |
| F63 | `SPEC-402` Nr. 1, `SPEC-204` Nr. 2, `SPEC-004` i) | `CauseSet` gleich nach Mengen und `unknown`; `ErrorCode`-Namen nach `[A-Z][A-Z0-9_]*`, `BlfException` ohne Meldung trägt den Namen; Auftrag aus einer Aktivierung mit `ruleVersion` desselben Pakets, sonst `IllegalArgumentException` | Fälle: zwei `CauseSet` in anderer Reihenfolge gleich; der Fall zur Namensform prüft jeden Wert von `ErrorCode` gegen genau `[A-Z][A-Z0-9_]*` und belegt sein Muster an Proben (`X1` und `X_` passen, `1X`, `x` und `X-` nicht); Auftrag mit fremdem Paket wirft | Gleichheit nach Liste: Fall rot; Muster des Falls auf `[A-Z][A-Z_]*[A-Z]` zurückgesetzt: die Proben `X1` und `X_` passen nicht, Fall rot; Paketprüfung entfernt: Fall rot | Gleichheit nach Reihenfolge: `SPEC-402` Nr. 1 nennt Mengen; Muster des heutigen Falls (`[A-Z][A-Z_]*[A-Z]`): enger als `SPEC-204` Nr. 2 | festgelegt |
| F64 | `SPEC-239` Nr. 5, `SPEC-501` Nr. 7 a), `SPEC-366` Nr. 3 c) und e), `SPEC-483` Nr. 9 d) | `grantId` allein bei `REQUESTED`, `APPROVED`, `REJECTED`, `EXECUTED`; `actor` ist der Aufrufer, bei `STARTED`, `COMPLETED` bzw. `EXECUTED` nie ein Systemkontext, die Abweisung eines Systemkontexts trägt ihn als `actor`; eigene Kopie der 32 Bytes; geschlossene Liste der Ereignisse mit `outcome` `EXECUTED` oder `REJECTED` | je Stelle ein Fall: `grantId` bei `MIGRATION` wirft, Systemakteur bei `COMPLETED` bzw. `EXECUTED` wirft, Abweisung eines Systemkontexts erzeugt `REJECTED` mit ihm, geänderte Bytes ändern das Ereignis nicht, `outcome` außerhalb wirft | Kopie entfernt: das Ereignis ändert sich mit dem Feld, Fall rot; Systemakteur auch bei `REJECTED` verboten: die Abweisung endet ohne Ereignis, Fall rot | Systemakteur in jedem Entwurf verboten: die Abweisung nach `SPEC-501` Nr. 7 d) und `SPEC-483` Nr. 9 d) ließe sich nicht erfassen; für `confirmAccountRelease` verlangt [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) sie („abgewiesen und auditiert“), für `SPEC-501` Nr. 7 d) die Spezifikation | festgelegt |
| F65 | `SPEC-441` Nr. 2 h) (1), `SPEC-256` Nr. 7 | ungültige Einstellung des Vorrats: `InitializationFailed` mit `INSTALLATION_CONFIGURATION_INVALID` und Name in `parameter`, keine Verbindung; Text der Anlage des Tresors nur mit Bezeichnern `[a-z][a-z0-9_]{0,62}`, verschiedene Rollen, Quellschema außerhalb des Tresors | Fall je Einstellung (Code, `parameter`, keine Verbindung geöffnet); Fälle mit Bezeichner `A`, gleichen Rollen, Quellschema `blf_vault` | `IllegalArgumentException` statt `InitializationFailed`: Fall rot; Bezeichnerprüfung entfernt: Text mit `"; drop` entsteht, Fall rot | Inhalt der Meldung zusagen (Lesart A): `SPEC-428` Nr. 3 a) trägt `parameter`, die Meldung bleibt frei; `BindTest` bleibt ohne Tag (intern, über `PERS-CT-20` sichtbar) | festgelegt |
| F66 | `SPEC-441` Nr. 2 d), h) (4) und (5), `PERS-CT-11` | Randformen des Vorrats; `CONFLICT` allein bei `40001`, `40P01`, `55P03` und `23505` an einer Operation, die einen vom Aufrufer bestimmten, in derselben Transaktion als fehlend gelesenen Schlüssel anlegt (`TenantRegistry.insert`, Zähler, `RecalculationStore.insert`, `insertActivation`, `CommandStore.put`); jeder andere Fehler `UNAVAILABLE`, nach dem Senden des Commits `OUTCOME_UNKNOWN`; keine Operation in einer abgebrochenen Transaktion erreicht die Datenhaltung | Fälle je Randform (Größe, doppelte Rückgabe, gescheitertes Öffnen von Ersatz und Initialisierung, Schließen, Unterbrechung, gescheiterter Abbruch) und je Zustand `40001`, `40P01`, `55P03`, `23505` beim Anlegen eines Zählers, `23505` an einer anderen Tabelle, anderer Zustand; `PERS-CT-11`: zwei gleichzeitige `insert` desselben Mandantensatzes nach `find`, die zweite `CONFLICT` | Unterbrechungsflag gelöscht: Fall rot; `23505` beim Anlegen als `UNAVAILABLE`: Fall rot; `23505` an `blf_tenant` als `UNAVAILABLE`: `PERS-CT-11` rot; jeder `23505` als `CONFLICT`: der Fall an der anderen Tabelle wird rot | Einstufung je Speicher: dieselbe Ursache erhielte je Speicher ein anderes Ergebnis; jeder `23505` als `CONFLICT`: ein deterministischer Doppelschlüssel würde bis zur Höchstzahl wiederholt; allein Zähler, Auftrag und `commandId`: von zwei gleichzeitigen `CREATE` derselben `tenantId` endete der zweite mit `PERSISTENCE_UNAVAILABLE` statt `TENANT_ALREADY_EXISTS` ([LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)) | festgelegt |
| F67 | `SPEC-441` Nr. 4 c) | zweite Relation mit derselben `relationId` im Mandanten ist `UNIQUENESS_VIOLATED` mit `relationTypeId`; eine Bindung ohne registrierte Typen ist keine Bindung nach `SPEC-256` Nr. 3 | Fall über den registrierten Pfad beider Bindungen; dieselbe `relationId` in B gelingt; der Fall auf der Altform (`PostgresRelationStore()` ohne registrierte Typen) bleibt ohne Tag | Übersetzung entfernt: rohe `SQLException`, Fall rot; Eindeutigkeit ohne `tenant_id`: der Fall in B wird rot | Zusage auch ohne registrierte Typen (Lesart A von `slice-448` Nr. 19): sie schriebe die Altform des Durchstichs als Zielbild fest | festgelegt |
| F68 | `SPEC-441` Nr. 6 und g), `PERS-CT-12` | fällig `nextRunAt` ≤ `now`, abgelaufen `leaseUntil` ≤ `now`; gesperrter Auftrag nicht geliefert; `PERS-CT-12` mit Aufbau und Orakel für `due` | `PERS-CT-12` nach Nr. 9 (Grenzen gleich `now`, Ordnung, `limit` 2, B, gesperrt, eigene Änderungen) | `<` statt `≤`: der Auftrag mit `nextRunAt` gleich `now` fehlt, Fall rot; Mandantenfilter entfernt: der von B erscheint | Grenze „echt kleiner“: ein Auftrag mit `nextRunAt` gleich `now` wartete einen Takt ohne Grund | festgelegt |
| F69 | `SPEC-441` Nr. 2 e), Zeile `SPEC-445` | `TRANSACTION_MAX_ATTEMPTS` begrenzt auch die Wechsel der Sperre je Prozessschritt; Ende ist `CONFLICT` ohne Wirkung und ein gescheiterter Versuch nach `retryPolicy` | Fall mit stets wechselnder Sperre: nach dem Grenzwert kein Effekt, Versuch nach `retryPolicy` gezählt, kein `PERSISTENCE_UNAVAILABLE` | Ende als `PERSISTENCE_UNAVAILABLE`: Fall rot; Schleife ohne Grenze: Fall endet nicht | eigener Grenzwert: ein zweiter Wert für dieselbe Ursache ohne Bedarf | festgelegt |
| F70 | `SPEC-443` Nr. 7 | maßgeblich ist `subjects`: jeder Digest des Mandanten, dessen `subjects` das Objekt nennen, wird entzogen, auch aus früherem Stand | Fall: Aufzeichnung mit dem Objekt in `subjects`, ohne Wert im Inhalt, verliert den Digest; Aufzeichnung in B mit derselben `objectId` behält ihn | Suche über den Inhalt statt `subjects`: die erste behält den Digest, Fall rot; Mandantenfilter entfernt: die von B verliert ihn, Fall rot | Inhalt durchsuchen: der Inhalt ist nach `SPEC-443` nicht als Werteliste lesbar, `subjects` ist dafür gebildet | festgelegt |
| F71 | `SPEC-441` Nr. 2 a) (abgebrochene Transaktion), Rückverweis in `SPEC-446` Nr. 3 g) und `SPEC-236` Nr. 8 c), `PERS-CT-28` (neu), `VLT-CT-02` | eine Transaktion ist bei jeder Bindung abgebrochen, sobald eine Operation mit `RecordViolation`, `StoreViolation` eines Speichers oder einem Fehler der Datenhaltung endet: jede weitere Operation, die `tx` nimmt (Speicher, `RecordStore`, Tresor, `PolicyDataSource.view`, Verträge nach b)), und eine normale Rückkehr von `work` sind eine Ausnahme ohne Fehlercode, kein `TransactionFailed`, keine Wiederholung; nach einer `StoreViolation` des Tresors bleibt sie fortsetzbar, ein folgendes `insert` und der Commit gelingen | Adapter und gebundenes Double merken sich den Abbruch; `PERS-CT-28` mit vier Ausführungen (Rückkehr, weitere Operation, `StoreViolation`, gefangener Fehler der Datenhaltung über `ContractWriteFaults.failNextWrite`); `VLT-CT-02` mit `insert` und Commit nach jeder Verletzung des Tresors | Merker entfernt: PostgreSQL rollt das `COMMIT` still zurück, `execute` kehrt normal zurück, Fall rot; Merker allein nach den Verletzungen: die vierte Ausführung kehrt normal zurück, Fall rot; im Double festgeschrieben: d1 steht, Fall rot; weitere Operation an die Datenhaltung gesendet: `25P02` als `UNAVAILABLE`, Fall rot; `insert` des Tresors als einfaches `INSERT` ohne Absicherung: das folgende `insert` endet mit `25P02` als `UNAVAILABLE`, `VLT-CT-02` rot; Double nach der Verletzung des Tresors abgebrochen: `VLT-CT-02` rot | normale Rückkehr ohne Fehler (heutiges Verhalten des PostgreSQL-Adapters, der Treiber meldet das zurückgerollte `COMMIT` nicht): der Aufrufer hält verworfene Schreibvorgänge für festgeschrieben; Abbruch auch nach dem Tresor: `SPEC-237` Nr. 4 zieht in derselben Transaktion ein neues Token; weitere Operationen allein der Speicher: eine Operation des Tresors nach einer `RecordViolation` endete unter PostgreSQL mit `25P02` als `UNAVAILABLE` | festgelegt |
| F72 | `SPEC-087`, `SPEC-299` Nr. 2 d) (1) | nicht erreichbare Infrastruktur zeigen allein an: `TransactionFailed` mit `UNAVAILABLE` oder `OUTCOME_UNKNOWN`, eine Ausnahme aus Fabrik oder Mittel des Aufrufers, das Ende einer Frist und die Probe der Testinstanz (`ContractEnvironment.reachable()` vor und nach dem Fall), `ERROR`, die Probe auch statt `PASS`; jede andere unerwartete `Exception` des Adapters ist `FAIL`, Detail mit einfachem Klassennamen und Meldung | Fälle im Vertragsbericht: werfender Adapter mit `IllegalStateException("kaputt")` ist `FAIL` mit Detail `IllegalStateException: kaputt`; `TransactionFailed` mit `UNAVAILABLE` ist `ERROR`; Aufbau mit Probe `false` nach einem bestandenen Fall ist `ERROR`; Probe `false` vor dem Fall: der Fall läuft nicht, `ERROR`; Adapter wirft `java.net.ConnectException` bei Probe `true`: `FAIL`; Fall mit verletzter Aussage und Probe `false` danach: `FAIL`, das Detail nennt die Testinstanz. Die Integrationsaufbauten dieses Repos mit einer Testinstanz außer der Datenbank setzen die Probe um | `IllegalStateException` als `ERROR`: Fall rot; `TransactionFailed(UNAVAILABLE)` als `FAIL`: Fall rot; Probe nicht gerufen: der bestandene Fall bleibt `PASS`, Fall rot; `IOException` in der Ursachenkette als `ERROR` behalten: die `ConnectException` bei Probe `true` wird `ERROR`, Fall rot; Probe nach dem Fall macht `FAIL` zu `ERROR`: der Fall mit verletzter Aussage wird `ERROR`, Fall rot | `FAIL` bei Probe `false` zu `ERROR`: ein Adapter, der die Testinstanz beschädigt und wirft, erschiene als Umgebungsproblem; jede Ausnahme `ERROR`: verdeckte einen Fehler des Adapters als Umgebungsproblem; ohne Liste: zwei Testkits stuften `TransactionFailed` verschieden ein; Ursachenkette mit `IOException`: Kafka und gRPC melden einen Ausfall ohne sie, und eine `IOException` aus dem Adapter selbst wäre kein Ausfall der Umgebung; Erkennung je Ausnahmetyp: die Verträge der Verwahrung, Schlüsselverwaltung und Ablage nennen allein „Ausnahme“, und ein Ziel meldet einen Ausfall auch als Ergebnis | festgelegt |
| F73 | `SPEC-455` Nr. 7 | „keine Blockade“: kein Aufrufer des Ports wartet auf Empfänger oder Puffer, auch nicht nach dem Ende des Falls | `OBS-CT-03` prüft nach dem Ende, dass kein Aufrufer gehalten ist | Puffer mit Warten bei voller Kapazität: Fall rot | allein während des Falls: ein nach dem Fall wartender Aufrufer bliebe unentdeckt | festgelegt |
| F74 | `SPEC-299` Nr. 2 c) | `teil` steht allein bei den zwei genannten Bedingungen; ganze Zeile und nicht ausführbarer Fall führen keines | Bericht des vollständigen Doubles ohne `teil`; nicht ausführbarer Fall ohne `teil` | `teil` bei `ERROR`: Fall rot | `teil` bei nicht ausführbaren Fällen: läse sich als teilweise bestanden | festgelegt |
| F75 | `SPEC-454` Nr. 12 f) (neu) | der Einstieg der Fälle verlangt `ProcessEngineFixture` mit `restart()` und `setReachable`, ohne sie lässt er sich nicht rufen; wirft ein Mittel, ist der Fall `ERROR` (nicht ausführbar, `SPEC-081`) | KDoc von `ProcessEngineFixture` nennt Pflicht und Wirkung, die Signatur bleibt; Fall im Bericht: werfendes `restart()` ergibt `PRC-CT-04` als `ERROR` | Ausnahme des Mittels als `FAIL` eingestuft: Fall rot | Mittel wahlfrei (nullbar): der Fall bestünde ohne Prüfung; Signatur ändern: die Schnittstelle trägt schon beide Mittel als Pflicht | festgelegt |

**Satztabelle F01** (Architect, 2026-12-19; nach Annahme von
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) (F01),
[ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) (F77),
[ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) (F01b),
[ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) (F01, Ausweg aus `unknown`) und
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) (F01c); Stand
`04ac7e707` von `spec/specification.md` und `spec/architecture.md`). Die Spalte „Fall“ nennt die Kennung aus der
Spezifikation oder, wo die Spezifikation keine Kennung führt, den Fall der Fitness Function der Entscheidung. Ein
allein umbrochener Satz steht nicht in der Tabelle; was eine spätere Entscheidung ablöst, steht in der Zeile der
geltenden Fassung.

| Stelle | Satz in Kurzform | Fall | Frage | Ausgang |
|---|---|---|---|---|
| `SPEC-402` Nr. 7 a), b) (1) bis (3), c), d), e) | Stände Position, Kantenmenge, Zuweisungslage; Menge wächst ohne Version auch ohne Änderung; Fortpflanzung aus Command, Zurückschreiben samt nicht gewählter Zweige und Prozessbefehl; Lesung aus dem neuesten Stand, für O und N gleich; Schritt bringt die Mengen seiner Werte mit | `SEC-53` (a) bis (f); Fitness-Fälle W-1 bis W-7 als Fälle unter `SEC-53` nach Nr. 7 l) | F01 | `slice-061` |
| `SPEC-402` Nr. 7 f) Einleitung, Zuweisungslagen und Antrag; Ausnahmen (1) bis (4) | Befehl liest Kantenmenge (Bestehen, `max`), `$id` und Zuweisungslagen samt Funktionstrennung als Stand; Antrag nach `SPEC-310` Nr. 3; vier Ausnahmen mit Grund | `SEC-53` (d), (e) | F01 | `slice-061` |
| `SPEC-402` Nr. 7 g) (Träger, Positionen, Kantenmengen, Zuweisungslagen), h) (1) bis (3); `SPEC-441` Nr. 4 g), Nr. 9 | `StandCauseStore` je Mandant, `causes` Pflichtangabe an `ObjectStore` und `RelationStore`; Ersatz über `$id`, sonst `unknown` | `PERS-CT-29` (Vereinigen, Lesen, Ersatz der drei Stände); `SEC-53` (f) | F01 | `slice-061` |
| `SPEC-402` Nr. 7 i) (Regelresultat, Weitergabe), j) ohne Angebotslage, k); Nr. 8 | `unknown` für Regelresultat ohne Menge und über Entzug weitergegeben; Einrichtung schreibt `$id` mit `unknown`, ein `CAUSES_UNKNOWN` je Mandant, Zählung; Folgen für Anwender; fehlende Urheber beim Entzug brechen nicht ab | `SEC-53` (a), (g) | F01 | `slice-061` |
| `SPEC-386` Nr. 8 b) bis d), Nr. 9 a); `SPEC-004` j) | Zurückschreiben vereinigt die Mengen aller Eingaben und der nicht gewählten Zweige | Fitness-Fall W-2 unter `SEC-53` | F01 | `slice-061` |
| `SPEC-401` Nr. 2 bis 4; `SPEC-124`; `SPEC-462` Nr. 2 und 3 | `results[].causes`, Urheber der Wirkung, `EventTrigger` liest bei `RelationChanged.v2` die Quelle | `SEC-53` mit `RelationChanged.v2` (Fitness-Fall der ersten Zeile) | F01, F02 | `slice-061` |
| `SPEC-440` Nr. 2 d), 3, 6 k); `SPEC-125` j); `SPEC-340` Nr. 1 und 5 c); `SPEC-309` Nr. 3 k); `SPEC-446` Nr. 1 | Vereinigung in `ObjectWriter.apply`, beim Löschen in die Kantenmengen, über `DormantRelationWriter` und in der Zuweisungsschranke auch ohne Wirkung | `SEC-53` (b), (c), (d); Fitness-Fälle W-4, W-5 | F01 | `slice-061` |
| `SPEC-309` Nr. 3 k), `SPEC-341` Nr. 10 c) | `causes` als Parameter an `AssignmentGate`, `firstActivation` und `exit`, vereinigt in die Zuweisungslage und die Kantenmenge | Einheitsfall je Weg | F01b | `slice-561` |
| `SPEC-299` Nr. 6 | `StandCauseStore` in der Liste der Ports eines eigenen Adapters | `PERS-CT-29` | F01 | `slice-061` |
| `SPEC-280` Nr. 3 (Zeile [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)) | `PERS-CT-29` in der Rückverfolgbarkeit | — | F01 | Ausnahme: Rückverfolgbarkeit, kein Satz mit Verhalten; der Fall steht in der Zeile `SPEC-402` Nr. 7 g) |
| `SPEC-406` | Metrik `blf.causes.unknown` | `SEC-53` (g) | F01 | `slice-061` |
| `SPEC-113` (`THR-046`), `SPEC-057` (`SEC-53`-Zeile) | Bedrohung und Fallzeile | — | F01 | Ausnahme: Register und Fallliste, kein eigener Satz mit Verhalten; die Fälle tragen die Zeilen darüber |
| `ARC-004` (Sicht) | Process-Komponente liest Stände mit Urhebermengen | — | F01, F01b, F01c | Ausnahme: Sicht, derivativ; die Zeilen darüber tragen die Fälle |
| `SPEC-125` g) (1), (5) bis (7) und (9), j); `SPEC-341` Nr. 1 c), Nr. 3 c), Nr. 8; `SPEC-428` Nr. 3 a) und f), Nr. 5; `SPEC-402` Nr. 2 (`DELETION`); `SPEC-309`, `SPEC-310`, `SPEC-314`, `SPEC-311`, `SPEC-412`, `SPEC-123` e1), `SPEC-424`, `SPEC-425` an den Stellen der Entscheidung; `SPEC-338` Nr. 5, `SPEC-346` Nr. 7, `SPEC-349` Nr. 3 a), `SPEC-360` Nr. 10, `SPEC-386` Nr. 6; `ARC-002` | `MutationParticipant.replayDeletion` je Eintrag in der Transaktion der Löschung, für jeden Typ, Urheber `unknown`; Folgen je Modul; Abbruch mit `InitializationFailed`; Mandantengrenze; (9) `causes` mit `unknown` | Fitness-Fälle der Entscheidung zu F77 (Identität, je gelöschter Typ, Handelnde, vorgemerkter Zugriff, Mandant, Abbruch), E2E-025; Wiederanwenden mit `unknown` beim Löschprotokoll | F77, F01c | `slice-315` |
| Typregel der Bindung (vormals in `SPEC-125` g) (8)) | gestrichen; die Bindung folgt dem Modulverzeichnis (Zeile unten) | Fitness-Fall „Initialisierungsfall, Bindung“ der Entscheidung zu F77 entfällt; an seine Stelle tritt der zu F01c | F77, F01c | `slice-564` |
| `SPEC-402` Nr. 7 b) (2) mit vorgemerktem Zugriff, f) Zugriffsschranke, `SPEC-424` Nr. 1 und 2, `SPEC-125` g) (2) | ein Schreiber von `iam_access_grant` mit `CauseSet`, vereinigt in die Kantenmenge (Quelle, R) auf der abschließenden Wegeliste | `SEC-53` (h); Einheitsfall je Weg | F01b | `slice-561` |
| `SPEC-402` Nr. 7 b) (4), f) geführte Attribute, h) (2) Verknüpfungslage; `SPEC-356` Nr. 7; `SPEC-362` Nr. 4 | Verknüpfungslage `Link`, ein Schreiber von `iam_source_link` | `SEC-53` (k); `PERS-CT-29` (`Link`); Einheitsfall je Schreibweg | F01b | `slice-561` |
| `SPEC-402` Nr. 7 b) (5) Wege `APPLIED` und Einrichtung, f) Zugriffsschranke, h) (4), j) Angebotslage; `SPEC-423` Nr. 4 b) ohne Löschprotokoll | Angebotslage `Offers`, Ersatz `OPERATION`, Einrichtung vereinigt `unknown` | `SEC-53` (j); `PERS-CT-29` (`Offers`, mit und ohne Einrichtung) | F01b, F01c | `slice-561` |
| `SPEC-402` Nr. 7 f) Policy, i) eigene Umsetzung; `SPEC-382` Nr. 5 f); `SPEC-401` Nr. 1 | Policy-Bedingung bringt Positionen und `target.path`-Kantenmengen mit, eigene Umsetzung `unknown` und gezählt; keine Befehlsart stellt eine Anfrage auf einen Zugriff | `SEC-53` (i); Prüfung der Befehlsmenge | F01b | `slice-561` |
| `SPEC-402` Nr. 7 f) Ausnahmen (5) bis (7) und Kriterium je Grund | Grund jeder Ausnahme und Bedingung, unter der sie Ausnahme bleibt; die Stellen der Gründe (SPEC-365 Nr. 4, SPEC-408 Nr. 1 und 6, SPEC-348 Nr. 5, 8 und 9, SPEC-346, SPEC-337 Nr. 3) behalten ihren Wortlaut | `SEC-43`, `SEC-77`, Fälle zu `SPEC-408` Nr. 6 | F01b, F01c | `slice-561`; das Kriterium selbst ist Ausnahme: Prüfregel für künftige Ausnahmen, kein Verhalten |
| `SPEC-082` (`ARCH-NEG-41`, `ARCH-NEG-42`) | Einzelschreiber, Zonen Paket des Schreibers und Schemaressource, allein Hauptquellen | `ARCH-NEG-41`, `ARCH-NEG-42` in `make architecture-fixtures` | F01b, F01c | `slice-561` |
| `SPEC-402` Nr. 7 b) (5) Anwenden des Löschprotokolls; `SPEC-423` Nr. 4 b) | Anwenden des Löschprotokolls vereinigt `unknown` in die Angebotslage jeder Art eines gelöschten Angebots | `SEC-53` (l) | F01c | `slice-563` |
| `SPEC-402` Nr. 7 b) (6), f) Schutz, h) (5); `SPEC-365` Nr. 4 g); `SPEC-441` Nr. 4 g) | Schutzlage `Protection { typeId, memberId }` je Mitglied, Wege einschließlich Aktivierung mit `onlyBy`, gelesen von jedem Befehl, der das Mitglied schreibt | `SEC-53` (m); `PERS-CT-29` (`Protection`); Einheitsfall je Weg und Aktivierung | F01c | `slice-563` |
| `SPEC-125` g) (8); `SPEC-428` Nr. 8 a); `SPEC-446` Nr. 1 und 5 | Modulverzeichnis `blf_installation_module`, Eintragen vor dem ersten Schreiben, Bindung des Löschprotokolls an jedes Modul des Verzeichnisses | Fitness-Fall „Initialisierungsfall, Bindung“ zu F01c | F01c | `slice-564` |
| `SPEC-301` Nr. 5 b) und f) | Löschlauf allein mit jedem Modul des Verzeichnisses, sonst `WARN` und `iam.tenant.erasure.pending` ab `deletionDueAt` | Fitness-Fall „Löschlauf, Verzeichnis“ | F01c | `slice-564` |
| `SPEC-428` Nr. 8 b) (Austragen) | `ModuleRegistry.deregister`: `DEREGISTERED` allein bei leeren Tabellen, sonst `IN_USE`; kein DDL | Fitness-Fall „Austragen“ | F01c | `slice-564` |
| `SPEC-428` Nr. 8 b) (Grenze) | keine technische Sperre gegen laufende Prozesse; Träger ist die Betreiberanleitung | — | F01c | `slice-564` (Betreiberanleitung); den Weg statt der Grenze legt `slice-560` fest, vor dessen Start |
| `SPEC-341` Nr. 1 i) außer den Zeilen des Einschränkungsprotokolls; `SPEC-362` Nr. 5 a); `SPEC-411` Nr. 1; `SPEC-366` Nr. 1 | `requiredPorts` je IAM-Teilnehmer abschließend, darunter `DurableMarkLedger` und `IdentityDirectory` | Fitness-Fall „Initialisierungsfall, verlangte Ports“ | F01c | `slice-564` |
| `SPEC-402` Nr. 2 (`OPERATION`), Nr. 7 i) Wiederanwenden; `SPEC-984` Nr. 4 | jedes Wiederanwenden eines Eintrags der Ablage führt `causes` mit `unknown`: Einschränkungsprotokoll, Vermerke jeder Kategorie, Vertrauensstände | Fitness-Fall „Einheitsfälle Wiederanwenden“ | F01c | `slice-565`; beim Löschprotokoll (`DELETION`) `slice-315` |
| `SPEC-428` Nr. 1 (`keepsRestrictionLog`, `restrictionLogPending`), Nr. 8 a) (`keeps_restriction_log`); `SPEC-446` Nr. 5; `SPEC-984` Nr. 1 a); `SPEC-982` Nr. 1; `SPEC-983` Nr. 1; `SPEC-341` Nr. 1 i) Zeilen des Einschränkungsprotokolls | Bindung des Einschränkungsprotokolls nach dem Verzeichnis, generisch im Kern; ohne führenden Teilnehmer gilt jeder Eintrag als ausstehend | Fitness-Fälle „Initialisierungsfall, Einschränkungsprotokoll“, „Einheitsfall im Kern, generisch“, verlangte Ports `RestrictionLogArchive` und `IamRestrictionLedger` | F01c | `slice-565` |
| `SPEC-994` Nr. 1 bis 10 | Port mit Liste, Vorschau, Vorlage, Freigabe, Ablehnen, Zurückziehen; Gegenstände Objekt, Relationsart, geschütztes Mitglied, Angebotslage; zwei Personen, Ausschluss der Betroffenen; Sperre mit `lockForConfirm`, Ersatz allein von `unknown`; bestätigt ab Version | `CNF-01` bis `CNF-06` (`SPEC-994` Nr. 11) | F01 (Ausweg), F01c | `slice-562` |
| `SPEC-994` (Kopf) | Überschrift und Einleitung des Abschnitts | — | F01 (Ausweg) | Ausnahme: Einleitung ohne eigene Zusage; die Nummern tragen die Fälle |
| `SPEC-107` | `blf-engine` setzt `UnknownCausesPort` um | `CNF-01` bis `CNF-06` laufen gegen diese Umsetzung | F01 (Ausweg) | `slice-562` |
| `SPEC-222` Nr. 1 b) | `CAUSES_CONFIRMATION` in der Liste der Aktionen der Audit-Kette | Audit `CAUSES_CONFIRMATION` in den Fällen des Use Case (`slice-562` §2), `CAU-E2E-22` als Fall der Zeile in `SPEC-402` Nr. 2 | F01 (Ausweg) | `slice-562` |
| `SPEC-399` c) | `CAU-E2E-01` bis `CAU-E2E-22` laufen in den Kompositionen | `CAU-E2E-22` | F01 (Ausweg) | `slice-562` |
| `SPEC-280` Nr. 3 (Zeilen [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) und [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)) | Verweis auf `SPEC-994` und `CAU-E2E-22` | — | F01 (Ausweg) | Ausnahme: Rückverfolgbarkeit, kein Satz mit Verhalten; die Fälle stehen in den Zeilen darüber |
| `SPEC-994` Nr. 11; `SPEC-402` Nr. 6 | Durchstich nach Restore; Urheber der Bestätigung | `CNF-07`, `CAU-E2E-22` | F01 (Ausweg) | `slice-562` |
| `SPEC-402` Nr. 2 (`CAUSES_CONFIRMATION`), Nr. 7 b) und d) (`confirmedFrom`), Nr. 8; `SPEC-441` Nr. 4 g) und Nr. 9 (`confirm`, `lockForConfirm`); `SPEC-403` Nr. 4; `SPEC-348` Nr. 1, 8 und 12; `SPEC-383` (`causes.*`); `SPEC-389`; `SPEC-129`; `SPEC-123`; `SPEC-279` | Audit, Lesen ab Version, Sperre und Vergleich am Träger, Abgrenzung zu bestätigten Werten, dieselbe Person, Aktionen, Fehlercodes und ihre Transportform, Driving Port | `PERS-CT-29` (`confirm`); `CNF-04`, `CNF-05` | F01 (Ausweg) | `slice-562` |
| `ARC-088` (Sicht) | Port der Bestätigung | — | F01 (Ausweg) | Ausnahme: Sicht, derivativ; `slice-562` baut den Port |
| Historie | Zeilen vom 2026-12-19 zu den fünf Entscheidungen | — | — | Ausnahme: Protokoll, kein Satz mit Zusage |

Jeder Fall dieser Tabelle hat seinen Ort: die Kennungen `SEC-53` (a) bis (m) in `SPEC-057` (Nachweis `SPEC-402` Nr. 7
l)), `PERS-CT-29` in `SPEC-441` Nr. 9, `CNF-01` bis `CNF-07` in `SPEC-994` Nr. 11, `CAU-E2E-22` in `SPEC-402` Nr. 6,
`ARCH-NEG-41` und `ARCH-NEG-42` in `SPEC-082`. Die Fälle ohne Kennung (W-1 bis W-7 und die benannten Fitness-Fälle)
führt die Fitness Function ihrer Entscheidung und der §2 des tragenden Slice; die Spezifikation führt für sie keine
Kennung, und die Zeilen F01, F01b, F01c und F77 nennen ihre Erwartung und rote Mutation. Akzeptiertes Negativ: Eine
eigene Kennung je solchem Fall brächte nur eine zweite Liste neben der Fitness Function, die der Bau-Slice ohnehin
abhakt.

**Satztabelle Persistenz/API/Testkit** (Architect, 2026-12-18; Spec-Commit dieses Laufs auf `3717d191e`). Die Sicht
ändert sich nicht: Alle Sätze schärfen bestehende Ports (`UnitOfWork`, Speicher, `AuditLog`, `AuditWriter`), den
Adapter der Persistenz und die Fallkataloge; keine Kante kommt hinzu oder entfällt. Die geschlossenen Mengen stehen
mit ihren Treffern in der Mengentabelle darunter.

| Stelle | Satz in Kurzform | Frage | Ausgang |
|---|---|---|---|
| `SPEC-004` i) | Paket des Auftrags aus einer Aktivierung | F63 | `slice-448` Nr. 14 |
| `SPEC-440` Nr. 6 d) | Prüfung aller Ereignisse vor dem ersten Anfügen | F59 | `slice-448` Nr. 10 |
| `SPEC-441` Nr. 2 a) | abgebrochene Transaktion nach `RecordViolation`, `StoreViolation` oder Fehler der Datenhaltung, Tresor ausgenommen, an der allgemeinen Regel; Menge der weiteren Operationen: jede, die `tx` nimmt | F71 | `slice-557` |
| `SPEC-441` Nr. 2 g) (1) | `ScopeViolation` gilt für jede Operation, die ihren Geltungsraum nach diesem Punkt prüft | F50, F59 | `slice-448` Nr. 1 und 10 |
| `SPEC-236` Nr. 8 c) | Transaktion nach `StoreViolation` des Tresors fortsetzbar | F71 | `slice-557` |
| `SPEC-500` (`VLT-CT-02`) | `insert` und Commit nach jeder Verletzung des Tresors | F71 | `slice-557` |
| `SPEC-280` (Zeile [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)) | `PERS-CT-01` bis `PERS-CT-28` | F71 | Rückverfolgbarkeit, kein Fall |
| `SPEC-441` Nr. 2 e) | Wechsel der Sperre begrenzt, `CONFLICT` und `retryPolicy` | F69 | `slice-448` Nr. 21 |
| `SPEC-441` Nr. 2 g) (2) | Ausnahme für `AuditLog.append` an der allgemeinen Regel | F50 | `slice-448` Nr. 1 |
| `SPEC-441` Nr. 2 h) (1) | ungültige Einstellung des Vorrats | F65 | `slice-448` Nr. 16 |
| `SPEC-441` Nr. 2 h) (2) | Rollback und Prüfung bei der Rückgabe | F52 | `slice-448` Nr. 3 |
| `SPEC-441` Nr. 2 d), h) (4), (5) | Randformen und Einstufung; `23505` als `CONFLICT` beim Anlegen eines gelesenen, vom Aufrufer bestimmten Schlüssels, auch des Mandantensatzes | F66 | `slice-448` Nr. 17 |
| `SPEC-441` Nr. 4 a) (3) | Formen bei `TOKENIZED` und `COLUMN`, unbestimmter Wert, Klartext bei `TOKENIZED` | F55 | `slice-448` Nr. 6 |
| `SPEC-441` Nr. 4 c) | doppelte `relationId` im Mandanten | F67 | `slice-448` Nr. 19 |
| `SPEC-441` Nr. 4 d) | `limit` größer 0; Menge: `eraseTenant` aller Speicher nach `SPEC-441`, `RecordStore`, Tresor, `removeForms`, `purgeSent`, `purge`; lesende Operationen ausgenommen | F54 | `slice-448` Nr. 5 |
| `SPEC-441` Nr. 5 | Zeitpunkte auf die Nanosekunde | F57 | `slice-448` Nr. 8 |
| `SPEC-441` Nr. 6 und g) | Fälligkeit, Sperre, Nachweis `PERS-CT-12` | F68 | `slice-448` Nr. 20 |
| `SPEC-441` Nr. 7 | Mandant des Ereignisses aus `seal` | F50 | `slice-448` Nr. 1 |
| `SPEC-441` Nr. 9 | `PERS-CT-11`, `PERS-CT-12`, `PERS-CT-13`, `PERS-CT-18`, `PERS-CT-21` erweitert, `PERS-CT-28` neu mit vier Ausführungen | F66, F68, F57, F50, F55, F71 | wie die Zeilen; `PERS-CT-11` `slice-448` Nr. 17, `PERS-CT-28` `slice-557` |
| `SPEC-443` Nr. 7 | Entzug allein nach `subjects`, ein Kriterium | F70 | `slice-446` Nr. 1 |
| `SPEC-446` Nr. 3 g) | nach `RecordViolation` abgebrochen, Verweis auf `SPEC-441` Nr. 2 a) | F71 | `slice-557` |
| `SPEC-222` Nr. 2 c) | Abweisung bei der Erzeugung vor `sign` | F58 | Fall über die Erzeugung `slice-514`; Tag der Long-Darstellung `slice-448` Nr. 9 |
| `SPEC-382` Nr. 1 b) | Abbruch als Eintrag nach `SPEC-128` mit dessen Bedingungen | F60 | `slice-448` Nr. 11 |
| `SPEC-382` Nr. 1 h) | Form der `Resource`; Menge der Arten: `OBJECT`, `NEW`, `ALL_OF_TYPE`, `ANY_OF_TYPE`, `TENANT`, `RECORD` | F51 | `slice-448` Nr. 2 |
| `SPEC-382` Nr. 2 f) | werfender Logger | F61 | `slice-448` Nr. 12 |
| `SPEC-402` Nr. 1 | Gleichheit von `CauseSet` | F63 | `slice-448` Nr. 14 |
| `SPEC-445` (Zeile) | alle Verwendungen: Nr. 2 e), `SPEC-401` Nr. 3 c), `SPEC-647` Nr. 5, `SPEC-653` Nr. 2 f) (3) | F69 | `slice-448` Nr. 21 |
| `SPEC-128` | Textform; Menge: `ValidationRequest`, `EvaluationRequest` samt `change`, `AttributeQuery`, `UndeterminedPreview` | F53 | `slice-448` Nr. 4 |
| `SPEC-454` Nr. 12 f) | Mittel des Aufrufers | F75 | `slice-446` Nr. 10 |
| `SPEC-455` Nr. 7 | keine Blockade | F73 | `slice-446` Nr. 7 |
| `SPEC-532` Anm. 7 Nr. 1 | keine Referenzversion vor dem ersten Release (`SPEC-079`) | F62 | `slice-448` Nr. 13 |
| `SPEC-204` Nr. 2 | `ErrorCode` und Meldung | F63 | `slice-448` Nr. 14 |
| `SPEC-087` | Anzeigen nicht erreichbarer Infrastruktur `ERROR`, auch die Probe der Testinstanz; Ausfall ohne Anzeige an der allgemeinen Regel; `FAIL` bleibt `FAIL` bei Probe `false` danach; jede andere unerwartete Ausnahme des Adapters `FAIL` | F72 | `slice-446` Nr. 4 |
| `SPEC-299` Nr. 2 d) (1) | Probe der Testinstanz (`ContractEnvironment`) vor und nach dem Fall | F72 | `slice-446` Nr. 4 |
| `SPEC-483` Nr. 9 d) | `actor` bei `EXECUTED` kein Systemkontext, Abweisung eines Systemkontexts mit ihm als `actor` | F64 | `slice-448` Nr. 15 |
| `SPEC-501` Nr. 7 a) | `actor` bei `STARTED` und `COMPLETED` kein Systemkontext, Abweisung nach d) mit ihm als `actor` | F64 | `slice-448` Nr. 15 |
| `SPEC-314` Nr. 4 c) | Werte von `before` und `after` | F59 | `slice-448` Nr. 10 |
| `SPEC-366` Nr. 3 c) | Ausgänge; Menge: `sourceRun`, `inventory`, `targetSetting`, `bindingChange`, `targetChange` außer `DERIVATION_FAILED` und `RESUMED` | F64 | `slice-448` Nr. 15 |
| `SPEC-366` Nr. 3 e) | eigene Kopie der Bytes | F64 | `slice-448` Nr. 15 |
| `SPEC-239` Nr. 5 | `grantId` je Ausgang | F64 | `slice-448` Nr. 15 |
| `SPEC-256` Nr. 1 a) | Schemaergänzung | F56 | `slice-448` Nr. 7 |
| `SPEC-256` Nr. 7 | Text der Anlage des Tresors | F65 | `slice-448` Nr. 16 |
| `SPEC-299` Nr. 2 c) | `teil` | F74 | `slice-446` Nr. 8 |
| Historie | vier Zeilen vom 2026-12-18 | — | Ausnahme: Protokoll, kein Satz mit Zusage |

**Mengentabelle Persistenz/API/Testkit** (Architect, 2026-12-18, nach dem Spec-Review): je geschlossene Menge dieses
Liefer-Punkts die Stellen, die sie trifft, gegen den Bestand gehalten.

| Menge | Stelle | Treffer im Bestand und Ausgang |
|---|---|---|
| Arten der `Resource` mit Pflicht und Verbot von `typeId` und `objectId` (F51) | `SPEC-382` Nr. 1 h) | sechs Arten `OBJECT`, `NEW`, `ALL_OF_TYPE`, `ANY_OF_TYPE`, `TENANT`, `RECORD`; vereinbar mit `SPEC-384` Nr. 4 e) (2) |
| Typen der Textform (F53) | `SPEC-128` | vier Typen; übrige Typen der Port-Module ausgenommen, akzeptiertes Negativ (§6) |
| Operationen mit `limit` > 0 (F54) | `SPEC-441` Nr. 4 d) | `eraseTenant` der Speicher nach Nr. 3 bis Nr. 8, des `RecordStore` (`SPEC-446` Nr. 3 i)), des Tresors (`SPEC-236` Nr. 8 g)), `removeForms`, `purgeSent` (Nr. 5 a)), `purge` (Nr. 8 a)); lesende ausgenommen |
| Ereignisse mit `outcome` `EXECUTED` oder `REJECTED` (F64) | `SPEC-366` Nr. 3 c) | `sourceRun`, `inventory`, `targetSetting`, `bindingChange`, `targetChange` außer `DERIVATION_FAILED` und `RESUMED` (`SPEC-408` Nr. 9 c)) |
| Ausgänge mit `grantId` (F64) | `SPEC-239` Nr. 5 | `REQUESTED`, `APPROVED`, `REJECTED`, `EXECUTED`; ohne bei `TARGET_APPLY` und `MIGRATION` |
| SQL-Zustände `CONFLICT` (F66) | `SPEC-441` Nr. 2 h) (5), d) | `40001`, `40P01`, `55P03`; `23505` an den Operationen, die einen vom Aufrufer bestimmten, in derselben Transaktion als fehlend gelesenen Schlüssel anlegen und deren Doppel kein Speicher übersetzt: `TenantRegistry.insert`, Zähler, `RecalculationStore.insert`, `insertActivation`, `CommandStore.put`. Gegenrichtung: übersetzt sind Objekte und Relationen (Nr. 4 c)), `RecordStore` (`SPEC-446` Nr. 3 g)) und Tresor (`SPEC-236` Nr. 8 c)); Historie, Gleichheitsformen, Outbox, Löschprotokoll, Audit und Prüfpunkte legen erzeugte oder gesperrte Schlüssel an, ihr `23505` ist ein Programmfehler und `UNAVAILABLE`. Ein deterministisches Doppel an einer der fünf Operationen endet nach `TRANSACTION_MAX_ATTEMPTS` mit `PERSISTENCE_UNAVAILABLE` wie `UNAVAILABLE`; jeder Aufrufer liest vorher |
| Ausgänge, die eine Transaktion abbrechen (F71) | `SPEC-441` Nr. 2 a) | `RecordViolation` (`SPEC-446` Nr. 3 g)), `StoreViolation` nach Nr. 4 c) an `ObjectStore` und `RelationStore`, jeder Fehler der Datenhaltung (d), h) (5)); ausgenommen die `StoreViolation` des Tresors (`SPEC-236` Nr. 8 c), f)); nicht dazu gehören `ScopeViolation` und die Programmfehler vor dem Zugriff, sie erreichen die Datenhaltung nicht; Fänger im Hauptcode (`EngineObjectWriter`, `ObjectComponent`, `ObjectRelationWriter`) werfen weiter, keiner setzt die Transaktion fort |
| Operationen, die in einer abgebrochenen Transaktion werfen (F71) | `SPEC-441` Nr. 2 a) | jede, die `tx` nimmt: Speicher nach Nr. 3 bis Nr. 8, `RecordStore`, Tresor, `PolicyDataSource.view`, Verträge in der Transaktion des Aufrufers nach b) (`Pseudonymizer`, `SPEC-341` Nr. 1, `SPEC-366` Nr. 1, `SPEC-388` Nr. 1); deckungsgleich mit der Menge, die b) `tx` gibt |
| Operationen mit `ScopeViolation` (F50, F59) | `SPEC-441` Nr. 2 g) (1) | Speicher dieses Abschnitts, `RecordStore`, Tresor (`SPEC-236` Nr. 8 b)), Verträge nach b) (etwa `SPEC-388` Nr. 1, `SPEC-366` Nr. 1), `AuditWriter.append` (`SPEC-440` Nr. 6 d)) |
| Anzeigen nicht erreichbarer Infrastruktur (F72) | `SPEC-087` | `TransactionFailed` mit `UNAVAILABLE` oder `OUTCOME_UNKNOWN`, Ausnahme aus Fabrik oder Mittel des Aufrufers, Ende einer Frist, Probe der Testinstanz. Grundmenge: jede Testinstanz, die der Aufrufer nach `SPEC-299` Nr. 2 d) stellt; die Datenbank meldet sich über `TransactionFailed`, jede andere (Broker, Zielsystem, Verwahrung, Quelle, Schlüsselverwaltung, Ablage, Engine) über die Probe. Ohne Probe bleibt ihr Ausfall `FAIL` mit Detail, so sagt es der Satz |
| Verwendungen von `TRANSACTION_MAX_ATTEMPTS` (F69) | Zeile `SPEC-445` | Nr. 2 e), `SPEC-401` Nr. 3 c), `SPEC-647` Nr. 5, `SPEC-653` Nr. 2 f) (3); Suche nach dem Namen und nach `SPEC-445` in `spec/specification.md` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): sofort, auf Entscheidung des Operators vom 2026-12-18.

**Halt:** Kein weiterer Bau-Slice von `wave-004-kern` geht nach `in-progress/`, bevor dieser Slice in `done/` liegt.
`slice-555` und `slice-556` laufen weiter. Der Halt steht als Anschlussbedingung in
[wave-004-kern](../wave-004-kern.md) §4; die Closure dieses Slice nimmt ihn dort zurück.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Durchgang findet weitere Fragen, und die Tabelle in §3
  wächst über 100 Zeilen. Dann legt der Planner dem Operator eine Teilung nach Gebiet vor; er teilt nicht selbst, weil
  der Operator einen Slice verlangt.
- `in-progress` → `open` (blockiert): Eine Operator-Frage, ein CR-Bedarf oder eine `Proposed`-ADR aus §6 ist nach dem
  Spec-Review unbeantwortet, und ohne die Antwort lässt sich ein Herkunfts-Slice nicht nachziehen. Der Halt bleibt bis
  zur Antwort.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Jede Frage der Tabelle in §3 hat eine festgelegte Stelle oder eine Antwort des Operators, jede ADR aus diesem Slice ist
angenommen oder mit neuer Festlegung abgelehnt, und kein Herkunfts-Slice nennt noch einen Architect-Teil (Suche nach
„Architect“ in §1, §2 und §4 der Pläne der Welle in `open/`; ausgenommen
[slice-560](../in-progress/slice-560-austragen-eines-moduls-gegen-laufende-prozesse-sperren.md), der die neue offene
Frage N-3 mit Festlegung vor dem Bau trägt und kein Herkunfts-Slice ist). Das Spec-Review liegt mit höchstens einer
Nachschau vor,
`make gates` ist grün, der Halt in [wave-004-kern](../wave-004-kern.md) §4 ist zurückgenommen, und §7 enthält den
Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- `slice-555` und `slice-556` ändern dieselbe Datei an benachbarten Stellen (`SPEC-385` Nr. 4 und 8 c), `SPEC-460`,
  `SPEC-401`, `SPEC-454`). Die Festlegungen zu F34, F37, F25 und F75 setzen auf ihrem Stand auf. Der Architect legt
  diese Fragen nach dem Merge des jeweiligen Slice nach `main` fest. **Ausgang:** entfallen — `slice-555` und
  `slice-556` liegen in `done/` auf `main`, `main` ist in diesen Zweig gemergt (`3f6bf7b84`), und F34 bis F40, F25 und
  F75 sind danach auf dem gemergten Stand festgelegt.
- Eine Antwort „der Code gilt“ schreibt das Ist als Zielbild fest, ohne es zu begründen
  (`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt`). Deshalb nennt jede Festlegung die verworfene
  Lesart mit Grund (DoD). **Ausgang:** entfallen — jede Festlegungstabelle in §3 führt die Spalte „Verworfen, mit
  Grund“; wo der Code galt, nennt die Zeile die verworfene Lesart, und die Reviews je Liefer-Punkt prüften das.
- 77 Fragen in einem Durchgang ergeben viele Review-Befunde, und es gibt höchstens eine Nachschau. Ein Befund, der
  danach bleibt, darf nicht als neuer Architect-Teil in einen Herkunfts-Slice zurückfallen. Er bekommt einen Träger
  mit Kennung (§7). **Ausgang:** eingetreten — es gab mehr Runden als eine Nachschau (Planänderung an der DoD-Zeile
  „Spec-Review“). Jeder Befund ist vor der Annahme seiner ADR geschlossen, bis auf N-3 des CR-Abgleichs (Sperre beim
  Austragen eines Moduls gegen laufende Prozesse); Träger ist
  [slice-560](../in-progress/slice-560-austragen-eines-moduls-gegen-laufende-prozesse-sperren.md). Kein Befund fiel in
  einen Herkunfts-Slice zurück.
- Der Plan von `slice-557` liegt nur auf dem Zweig `slice-555`, und sein Nachzug wartet auf den Merge.
  **Ausgang:** entfallen — `slice-555` ist gemergt, und der Plan von `slice-557` ist in diesem Zweig nachgezogen.

**Operator-Fragen und CR-Bedarf** (Pflicht der DoD; der Architect füllt die Liste beim Durchgang).

Prozesskern (Architect, 2026-12-18):

- **F03** (`slice-290`), Operator-Frage, beantwortet am 2026-12-19: festgelegt wie unten empfohlen, die Sätze stehen
  in `SPEC-486` Nr. 5, `SPEC-531` Nr. 5 und `SPEC-359` Nr. 8 (Satztabelle Onlyby, Worker und Werttypen). Die frühere
  Empfehlung („der Prozess endet“) ist zurückgezogen, ein `java.lang.Error` beendet den Faden, nicht die JVM.
  **Was heute geschieht** (Code am 2026-12-18 gelesen): `RecalculationWorker` und `ProcessWorker` führen eigene Fäden,
  `ProvisioningWorker` läuft im Faden seines Aufrufers; alle drei fangen allein `RuntimeException`. Ein `Error` aus
  `runDue` verlässt den Worker unverändert, wie `SPEC-382` Nr. 1 b) es für die Policy sagt, und beendet den Faden. Die
  JVM, die übrigen Fäden und die Anwendung laufen weiter, und nichts meldet den Verlust. Die Einheit, die der Faden
  hielt, bleibt bis zum Ablauf ihrer Lease belegt; danach nimmt sie ein anderer Faden oder ein anderes Replikat über
  Lease und Compare-and-Set wieder auf (`SPEC-486` Nr. 1). Endet der letzte Faden einer Arbeit, beim `ProcessWorker` ist
  es der einzige, ruht diese Arbeit im Replikat still bis zum Neustart.
  **Wiederkehrender `Error` je Arbeit** (Stellen gelesen, Tabelle aus der Nachschau), wenn der Worker den Faden neu
  startet und nichts weiter tut:

  | Arbeit | Ablauf der Lease zählt | Folge ohne weitere Grenze | Grenze nötig |
  |---|---|---|---|
  | `RECALCULATION` | ja, `attempts` vor der Verarbeitung (`SPEC-004` b) und d)) | Auftrag endet nach `MAX_RECALC_ATTEMPTS` | nein |
  | `PROCESS_STEP`, `PROCESS_WAKE` | ja (`SPEC-454` Nr. 3 c)) | Schritt endet nach `retryPolicy` | nein |
  | `PROVISIONING_ORDER` | ohne schreibenden Aufruf gegen `PROVISIONING_MAX_READ_RETRIES` (`SPEC-210`), mit ihm als Versuch (`SPEC-119`, Versuche a)) | Auftrag endet nach der jeweiligen Höchstzahl | nein |
  | `TARGET_DERIVATION` | ja, je Paar (`SPEC-408` Nr. 7 d) (5)) | Paar endet nach seinen Höchstversuchen, die Gruppe läuft weiter | nein |
  | `PSEUDONYMIZATION_RUN` | ja (`SPEC-241` Nr. 2 a)) | wie Neuberechnung | nein |
  | `SOURCE_RUN` | mittelbar über `JOB_RETRY_POLICY` (`SPEC-359` Nr. 3 und 8, `SPEC-213`) | Lauf endet nach der Wiederholungsgrenze | nein, wenn der Satz den Ablauf als Versuch nennt |
  | `INVENTORY_RUN` | nein, weder Lease noch Versuche (`SPEC-363` Nr. 2) | jeder neue Faden stirbt am selben Lauf, ohne Ende | ja |
  | `EVENT_PROCESSING`, `EVENT_DELIVERY` | nein, „ohne Höchstzahl“ (`SPEC-492` Nr. 3 d)) | dasselbe Ereignis beendet jeden neuen Faden, die Zustellung dahinter steht | ja |
  | `AUDIT_CHECKPOINT` | nein, Wiederholung „bis sie gelingt“ ohne Höchstzahl (`SPEC-222` Nr. 3) | ohne Ende | ja |
  | `RULE_ACTIVATION`, `ROLE_RECALCULATION`, `TENANT_ERASURE`, `REQUEST_EXECUTION` | nicht genannt (`SPEC-308` Nr. 5 b), `SPEC-301` Nr. 5, `SPEC-310` Nr. 6) | Fortsetzen nach Abbruch ohne Zähler, ohne Ende | ja |
  | `LIFECYCLE_DUE` (`SPEC-226`), `PRINCIPAL_LINK_EXPIRY` (`SPEC-346`), `ASSIGNMENT_DUE` (`SPEC-315`, `SPEC-424`), `GOVERNANCE_DUE` (`SPEC-315`), `EXEMPTION_EXPIRY` (`SPEC-364`), `RECALCULATION_CATCHUP`, `CLEANUP`, `PROCESS_ABORT`, `PROCESS_CLEANUP`, `ISSUER_REJECTION_SUMMARY` (`SPEC-486`), `SOURCE_HOLD_EXPIRY`, `SOURCE_REPORT_CLEANUP`, `DRIFT_CHECK` (`SPEC-531`) | keine Zählung genannt | nicht geprüft; ohne Lease nimmt der neue Faden die Einheit sofort wieder | ja |

  **Empfehlung, je Fehlerart und Arbeit:**
  - `VirtualMachineError` (`OutOfMemoryError`, `StackOverflowError`, `InternalError`), jede Arbeit: Der Zustand der
    JVM ist unbestimmt. Der Worker beendet alle seine Fäden, nimmt keine Einheit mehr an, schreibt eine Zeile ins Log
    mit Arbeit und Fehlerklasse, ohne Werte, und reicht den Fehler an einen Rückruf der Komposition für fatale Fehler.
    Die Referenzanwendung beendet in diesem Rückruf die JVM mit einem Exit-Code ungleich 0 (`Runtime.halt`, weil
    Shutdown-Hooks in diesem Zustand hängen können), und die Überwachung des Betreibers startet sie neu. Eine
    Anwendung, die das Framework einbettet, setzt den Rückruf selbst; das Framework beendet keine fremde JVM.
  - Jeder andere `Error` (`LinkageError`, `AssertionError`, `ExceptionInInitializerError`) ist ein Defekt von Code oder
    Auslieferung, den kein Versuch behebt. Bei den Arbeiten mit „nein“ in der letzten Spalte startet der Worker den
    Faden nach `idleWait` neu, schreibt dieselbe Logzeile und gibt die Lease nicht frei; die Einheit endet über ihre
    Zählung. Der Satz für `SOURCE_RUN` nennt den Ablauf der Lease ausdrücklich als Versuch. Bei den Arbeiten mit „ja“
    hält der Worker die Arbeit, die den Fehler warf, in diesem Replikat an: Er nimmt für sie keine Einheit mehr an,
    schreibt die Logzeile und meldet die Arbeit über eine Metrik als angehalten; die übrigen Arbeiten laufen weiter.
    Ein anderes Replikat nimmt die Einheit nach dem Ablauf ihrer Lease und hält dieselbe Arbeit an, höchstens einmal je
    Replikat; der Neustart eines Replikats nimmt die Arbeit wieder auf.
  - Verworfen: Neustart des Fadens auch ohne Zählung (Schleife ohne Ende bei den Arbeiten mit „ja“); eine Zählung der
    Versuche für jede Arbeit (neue Felder in mehreren Speichern, und der Defekt bleibt); JVM beenden auch hier
    (Neustartschleife, die alle Arbeiten anhält, statt einer).
  Die Tabelle nennt jede Arbeit aus `SPEC-486` und `SPEC-531` genau einmal; `SPEC-486` Nr. 5 b) zählt die Arbeiten
  mit „nein“ abschließend auf, c) gilt für jede andere. Der Rückruf entsteht ohne ADR, abweichend von der früheren
  Ankündigung: Er ist ein Parameter, den die Komposition dem Worker reicht, ohne neuen öffentlichen Typ, ohne neues
  Modul und ohne neue Kante; die Sicht nennt ihn bei `ARC-008`. Der Satz zu `SOURCE_RUN` beendet einen Lauf in
  `RUNNING` nach erschöpften Versuchen mit `SOURCE_UNAVAILABLE` (Zeile ergänzt), weil kein Code für dieses Ende
  bestand. Akzeptiertes Negativ: Die Logzeile nennt den Typ des Fehlers nicht (wie F60); welcher `Error` geworfen
  wurde, zeigt erst die Wiederholung unter Diagnose, nicht der Betrieb. Annahme, nicht geprüft: Jede Einbettung hat
  eine Überwachung, die neu startet; sonst bleibt die Arbeit nach einem `VirtualMachineError` bzw. eine angehaltene
  Arbeit bis zum Neustart von Hand liegen. **Ausgang:** erledigt; `slice-290` trägt den Vermerk.
- **F01/F02** (`slice-061`), Annahme von
  [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md), Neuentwurf vom 2026-12-19
  nach der Operator-Wahl (a) „weiterarbeiten, einfacheres fail-closed-Modell“, nach der Prüfung des Neuentwurfs
  überarbeitet: Jede Position, jede Kantenmenge und jede Zuweisungslage hat eine Urhebermenge, die seit der Anlage
  nur wächst. Jede Transaktion, die einen Stand schreibt, auch ohne ihn zu ändern, vereinigt ihre `causes` und die
  Mengen aller Stände, aus denen der geschriebene Wert entsteht; das gilt für Commands, eigene Prozessschreibungen
  und das Zurückschreiben einer Berechnung samt nicht gewählter Zweige. Jede Lesung nimmt die Menge aus dem
  neuesten Stand ihres Trägers, für O und N gleich. Was nicht bestimmbar ist, ist `unknown`. Kein Vergleich
  entscheidet mehr, ab wann ein Urheber nicht mehr zählt. Drei Fragen.
  **Frage 1, Lesart.** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) sagt nicht, ob
  eine Änderung, die ein Schritt allein liest, die Verarbeitung auslöst. Drei Lesarten: „nur der Auslöser und seine
  Kette“ (Option A der ADR): Der Ausgang wäre *akzeptiert*, und P2 gewinnt die Rolle durch eine eigene, nicht
  geprüfte Änderung. „Gelesene Änderungen nach dem Auslöser“ (Option C): P2 gewinnt die Rolle, wenn er vor dem
  Auslöser geändert hat, und C braucht dieselben Träger und dazu eine Commit-Ordnung. „Jede gelesene Änderung löst
  aus“ (Option K). Empfehlung: K. Der Satz in g) nennt zwei Fälle, in denen allein der Zeitpunkt der Abweisung offen
  ist: einen berechneten Wert mit gemeinsam eingehenden selbst gesetzten Angaben und, nicht auf berechnete Werte
  beschränkt, eine frühere eigene, nicht geprüfte Änderung; für beide gilt „einen Vorteil, den die Ausnahmen nicht
  zulassen, gewinnt sie auch dann nicht“. Wählt der Operator A oder C, ersetzt eine andere Entscheidung die
  vorgeschlagene, ohne CR; hält er keine der drei, ist das CR-Bedarf nach
  [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md).
  **Frage 2, Folgen des Modells.** Gegenüber dem Vorentwurf (Option V der ADR) gilt zweierlei, und beides nimmt der
  Operator mit der Annahme an:
  - Mehr Abweisungen: Wer einen gelesenen Stand je selbst geschrieben hat, auch ohne ihn zu ändern, wird als
    Begünstigter einer Wirkung, die ihn liest, abgewiesen, auch nachdem andere den Wert überschrieben haben. Das
    gilt auch für eigene Zuweisungen: Wer eine eigene Rolle selbst beendet oder verkürzt hat oder deren selbst
    beantragte Zuweisung abgelaufen ist, erhält diese Rolle und jede mit ihr in Funktionstrennung stehende nicht
    mehr aus einem Prozess. Der Weg bleibt eine Zugriffsanfrage, die andere genehmigen.
  - `unknown` ohne Ende: Ein Stand mit `unknown` bleibt es, solange Objekt bzw. Identität bestehen; eine Instanz,
    die ihn liest, führt allein `END_ASSIGNMENT` und `DELETE_RELATION` aus, alles andere endet mit `CAUSES_MISSING`
    in `FAILED` (`SPEC-402` Nr. 8). Quellen: (1) Bestand einer Installation, die vor den Trägern lief; (2) die
    Fehlerfälle nach `SPEC-402` Nr. 8, etwa ein Austritt ohne `dueCauses`, an jedem Stand, den der Übergang
    schreibt; (3) Stände, auch neuer Objekte, in die eine Instanz mit `unknown` entzieht. Ein Attribut oder eine
    Relationsart, die eine spätere Schemaversion hinzufügt, ist keine Quelle: Ihr Stand beginnt mit den Urhebern
    der Aktivierung. Abhilfe ist ein neues Objekt an seiner Stelle.
  Zur Wahl beim Bestand: (i) **ohne Übernahme**, Folge wie oben, kein Lastenheft-Satz ändert sich; (ii) **Übernahme
  per CR** nach [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md): Eine neue
  Ausnahme zu g) erlaubt zwei Personen, `unknown` durch sich selbst zu ersetzen; Preis: Der unbekannte frühere
  Urheber gewinnt danach den Vorteil, den g) heute ausschließt, und es entsteht ein Port mit Berechtigung und Audit.
  Das Repo hat keinen Release-Tag, und die Versionen in der Nutzerdoku sind Platzhalter (`docs/user/komposition.md`);
  Bestand ohne Träger entsteht allein in einer Installation, die vor deren Bau lief.
  **Empfehlung: (i).** Vor dem ersten Release trifft der Bestand allein Installationen aus der Entwicklung, die sich
  neu aufsetzen lassen. Annahme, nicht geprüft: Es gibt keine produktive Installation vor dem ersten Release. Hält
  sie nicht, gilt (i) dort mit der Folge oben, oder der Operator wählt (ii). Quelle (2) trifft auch neue
  Installationen, allein im Fehlerfall, der heute schon alarmiert.
  **Frage 3, Verhältnis zu
  [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md).** Der Neuentwurf fügt jedem
  Kandidaten nach `SPEC-401` Nr. 4 die Mengen seiner Lesungen hinzu, je aus dem neuesten Stand ihres Trägers, für O
  und N gleich. Kandidatenbildung, Wahl und Ablauf des Fallbacks bleiben; dessen Wirkung ändert sich: Weist die
  Prüfung N ab, weil der abweisende Eintrag in einem Stand liegt, den auch O liest, weist sie O ebenso ab; O wirkt
  nur noch, wenn der Eintrag allein in Ständen liegt, die nur N liest. Er führt das als Schärfung, nicht als
  Ablösung, und die Prüfung des Neuentwurfs hat das bestätigt (Wirkung des Fallbacks nach der Nachprüfung, Y-1).
  Empfehlung: so annehmen. Liest der Operator die Ergänzung der Urheber als Änderung der angenommenen
  Entscheidung, braucht es statt dessen eine Folge-ADR, die
  [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) mit `Supersedes` ablöst.
  Angenommen am 2026-12-19, alle drei Fragen nach Empfehlung: Lesart K, die Folgen nach Frage 2, Bestand (i) ohne
  Übernahme und ohne CR, Schärfung der angenommenen Entscheidung zur Ereignisgrundlage. Die Sätze stehen in
  `SPEC-402` Nr. 7 und an den Stellen der Zeile
  F01 in §3. Präzisiert beim Schreiben: Eine Schemaversion wird mit der Initialisierung wirksam (`SPEC-255` Nr. 4),
  nicht in einer Transaktion mit Urhebern; „die Urheber der Aktivierung“ sind deshalb `OPERATION` ohne Handelnde,
  allein an Objekten, die bei der Einrichtung bestanden (`SPEC-402` Nr. 7 h)). An einem später angelegten Objekt
  gilt die Menge seines `$id`, also die Urheber der Anlage; das ist strenger als nur `OPERATION`, also fail-closed.
  Der Ersatz über `$id` präzisiert die Operator-Antwort zum Bestand (i) fail-closed; eine eigene Frage braucht es
  nicht. Die Sätze stehen als Absatz in `SPEC-402` Nr. 7, weil `Schärft:` dort Nr. 7 und 8 nennt.
  Nach dem Nachreview der Sätze (R-1 bis R-7, I-1): Jeder Weg, der einen Träger anlegt, beginnt ihn mit der
  Ersatzmenge nach `SPEC-402` Nr. 7 h), die `StandCauseStore` selbst bildet (`SPEC-441` Nr. 4 g) (1)); gerechnet:
  U setzt vor der Einrichtung `wunschrolle = R` an der eigenen Identität, danach schreibt X denselben Wert ohne
  Version; die Menge ist `unknown` ∪ {X}, der Befehl `ASSIGN_ROLE` unterbleibt, und die Instanz endet `FAILED` mit
  `CAUSES_MISSING` (`SEC-53` (a)). `PERS-CT-29` steht in der Tabelle unter `SPEC-441` Nr. 9 mit `portId`
  `stand-cause-store`, der Einrichtungsstand über `StandCauseStore.recordSetup` (`SPEC-446` Nr. 1), die Fälle zu
  `NO_EFFECT`, Schranke ohne Wirkung, Ruheeinträgen, `max` und `$id`, Ersatz und Einrichtung in `SEC-53` (b) bis
  (g). In `SPEC-402` Nr. 7 f) gilt die allgemeine Regel für jede Bedingung, die einen Stand liest; Zugriffsschranke
  und Antrag sind zugeordnet. Offen, weil weder Stand noch genannte Ausnahme und damit eine neue Entscheidung:
  vorgemerkte Zugriffe (`SPEC-424` Nr. 2 e) und Nr. 3), die Verantwortlichen des Zielobjekts (`SPEC-424` Nr. 5,
  Lesen über das Ziel) und die geführten bzw. geschützten Attribute aus Quellen- und Zielkonfiguration
  (`SPEC-356` Nr. 7, `SPEC-365` Nr. 4); dem Koordinator gemeldet, nicht festgelegt.
  Den Bau trägt `slice-061`. **Ausgang:** entschieden (unten).
  Folge-Entscheidung: [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md)
  (angenommen, löst [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md)
  Nr. 1, die Ausnahmen in Nr. 5 c) und die Schreiber in Nr. 6 d) teils ab), nach dem Review überarbeitet
  (`docs/reviews/2026-12-19-slice-558-review-adr-0130.md`, S-1 bis S-9). Sie ordnet jede Bedingung, jede Suche nach
  Wert und jede Lesung über ein Ziel eines Befehls zu; die drei Angriffe des Reviews enden je mit
  `OWN_ADVANTAGE_REJECTED`. **Empfehlung an den Operator:** annehmen. (1) Vorgemerkte Zugriffe gehören zur
  Kantenmenge der Quelle der Beziehung, auch wenn die Identität Ziel ist; ein einziger Schreiber der Zugriffsdatensätze
  vereinigt mit Pflichtangabe, jeder Weg mit Fall. (2) Neuer Stand `Offers { R }`: Freigaben von Anlegen, Ändern und
  Löschen eines Angebots vereinigen; Löschen und `approvalRequired = false` verhalten sich gleich. (3) Neuer Stand
  `Link { I }`: Entknüpfen, Entfernen der Quelle und jeder andere Weg vereinigen; geführte Attribute sind keine
  Ausnahme mehr. (4) Geschützte Attribute bleiben Ausnahme, weil der Schutz nur über eine freigegebene Abbildung endet.
  (5) Die Bedingung der Policy bringt die Mengen ihrer Positionen und Pfade mit; eine eigene Umsetzung des
  `PolicyPort` ergibt `unknown` und zählt den Alarm je Befehl. **Fragen an den Operator:** Annahme wie
  vorgeschlagen? Gilt mit einer eigenen Umsetzung des `PolicyPort`, dass ein Prozess ein geschütztes Merkmal nur
  entzieht, dass der entziehende Befehl `unknown` dauerhaft in den geschriebenen Stand trägt und jeder solche Befehl
  den Alarm zählt, oder soll der Vertrag des Ports die gelesenen Daten melden (Alternative B7)? Gilt, dass in einem
  Mandanten, der bei der Einrichtung bestand, ein Prozess eine Beziehung einer damals angebotenen Art nur noch
  entziehend anlegt und an einer Identität aus der Einrichtung (`Link` ist dort `unknown`) kein Attribut setzt, bis
  die Bestätigung durch zwei Personen aus der laufenden Folge-Entscheidung zu
  [ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) das bereinigt? Nach der
  Nachschau trägt die ADR die Architekturregel je Einzelschreiber mit Ort im Katalog, die Wege `DIRECT` und
  `REVOKED` und einen Fall je Weg von `Link`. Die Spec-Sätze, darunter die Korrektur der Kantenmenge auf die
  Quelle, und die Fälle folgen nach der Annahme; den Bau trägt weiter `slice-061`.
  **Antwort des Operators (2026-12-19):** angenommen. (2) Mit eigener Umsetzung des `PolicyPort` gilt Entscheidung
  Nr. 7, B7 ist verworfen. (3) Der Altbestand aus der Einrichtung wird hingenommen; der Ausweg ist die Bestätigung nach
  [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md), angenommen am 2026-12-19.
- **Folge-Entscheidung**
  [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) zu
  [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) und
  [ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md): angenommen am 2026-12-19
  mit (1) Option A, Schutzlage je Mitglied, und (2) Schutz vor der Einrichtung als Negativ hingenommen; die Sätze
  stehen in der Zelle F01c in §3. **Ausgang:** erledigt.
- **F29/F30** (`slice-530`), Annahme von `ADR-0124`, abgelöst durch <!-- d-check:ignore (abgelöste ADR) -->
  [ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md).
  Empfehlung: annehmen. Die Wahl hält [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und
  „Boundary (Aktivierung eines Regelpakets)“ wörtlich: Wer aktiviert, ist für die Bedingung gleich. Kein CR-Bedarf.
  Angenommen am 2026-12-19; die Sätze stehen in `SPEC-402` Nr. 9 e), k) und l) (Satztabelle Onlyby, Worker und
  Werttypen). **Ausgang:** erledigt.
- **Neue Operator-Frage zu F29** (`slice-530`): Die Verweisform `{ kind: ACTIVATION, packageId }` nennt keinen
  Stand, und `ADR-0124` Nr. 4 hält die Kodierung. <!-- d-check:ignore (abgelöste ADR) -->
  `SPEC-402` Nr. 9 k) (2) prüft deshalb jeden Stand des Pakets, dessen
  Aktivierung den Bezug gesetzt hat. Werden Ersteller und Freigebender eines späteren Stands später als dieselbe
  Person zusammengeführt, verliert damit auch die Ausnahme aus einem früheren Stand mit zwei verschiedenen Personen
  ihre Geltung. Das ist fail-closed, aber es verengt „Boundary (Aktivierung eines Regelpakets)“ in
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) in diesem einen Fall. Geprüft am
  2026-12-19: Kein Code im Hauptquelltext setzt heute ein `ACTIVATION` (`OnlyBy.Activation` lesen allein
  `ObjectProcessRelationCommands` und `AssignmentGate`, `CauseSetCodec` kodiert sie), es gibt also keinen Bestand.
  - (a) Die Verengung als Lesart hinnehmen und per CR ins Lastenheft schreiben.
  - (b) Folge-ADR, die Nr. 4 der angenommenen ablöst und die Verweisform um `version` ergänzt; k) (2) prüft dann
    allein diesen Stand. Kosten: ein Feld im Codec und an der Aktivierung, ohne Altbestand.

  Empfehlung (b): Sie hält das Lastenheft wörtlich, und ohne Bestand kostet sie wenig. Bis zur Antwort gilt k) (2)
  als Lesart wie geschrieben; sie ist fail-closed, und der Bau kann mit ihr beginnen. Der Operator hat am 2026-12-19
  Option (b) gewählt.

  Ergänzt nach dem Nachreview (B-6): Die Wirkung geht in beide Richtungen; auch eine Zusammenführung in einem früheren
  Stand nimmt die Ausnahme eines späteren. Und k) (2) weicht schon von Nr. 1 der angenommenen Entscheidung ab, die den
  „festgehaltenen Stand“ nennt. Option (b) löst die Entscheidung deshalb ganz ab, nicht allein Nr. 4. Der Entwurf
  liegt als [ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) `Proposed` vor; er nimmt
  außerdem die Pflicht der Bedingung beim Start (B-3) und die vollständige Liste der Aufrufer (B-2) auf. Geprüft am
  2026-12-19: Eine Version bestimmt den aktivierten Stand, weil zu einer je aktivierten Version kein anderer `digest`
  angenommen wird (`SPEC-041` g) (3)). Annahme ohne Prüfung: Die Komposition der Referenzanwendung bindet alle drei
  Module; hält das nicht, scheitert ihr Start nach Nr. 2 der Folge-Entscheidung, bis die Umsetzung gebunden ist.
  Angenommen am 2026-12-19 als
  [ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md), die die frühere Entscheidung ablöst; die
  Sätze stehen in `SPEC-402` Nr. 9 (Verweisform, b), k) und l)), `SPEC-348` Nr. 4 und Nr. 11, `SPEC-388` Nr. 1 b),
  `SPEC-404` Nr. 3 und unter den Pflichtverträgen der Sicht (Satztabelle Onlyby, Worker und Werttypen).
  **Ausgang:** angenommen, erledigt.
- **F34 bis F37, F39 und F40 nach dem Merge von `slice-556` festgelegt** (2026-12-19, Zeilen oben). Kein CR-Bedarf;
  zwei Lesarten legt der Architect dem Operator offen, mit Empfehlung, sie zu bestätigen:
  - F34 liest „braucht“ in
    [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) c) so, dass ein Wert, dessen
    Fehlen `exists`, `isNull` oder `coalesce` auswertet, nicht gebraucht wird. Liest der Operator „braucht“ als jede
    Nennung, wäre `isNull` über einem Vergleich wirkungslos, und das ginge per CR ins Lastenheft. Empfehlung: Lesart
    bestätigen.
  - F39 und F40 weichen vom Vorschlag vor dem Merge (`DENY` auch ohne Ziel und bei `explicit`) ab: Eine Anfrage, die
    kein Aufrufer stellen kann, lässt sich nicht bilden wie jede andere Form nach `SPEC-382` Nr. 1 h); `DENY` gilt
    allein für ein Ziel, das im Mandanten nicht vorhanden ist. Empfehlung: so belassen.
  Vom Operator am 2026-12-19 bestätigt: F34 mit der Lesart von „braucht“, F39 und F40 wie geschrieben, je ohne CR.
  **Ausgang:** erledigt; `slice-375`, `slice-377` und `slice-378` tragen den Vermerk.
- **F47** (`slice-446` Nr. 6):
  `ADR-0126` ist angenommen; <!-- d-check:ignore (abgelöste ADR) -->
  der Satz dazu steht in `SPEC-341` Nr. 1 c), `SPEC-440` Nr. 5 g) und Nr. 6 i) und `SPEC-125` c) und g) (1).
  Solange `ObjectCommandPort.delete` der einzige Weg zum Löschen ist (`SPEC-125` b)), ist eine Identität ohne
  `removing` nicht löschbar. Beim Anwenden des Löschprotokolls (`SPEC-125` g)) läuft `removing` nicht; das
  präzisiert den Geltungsbereich der ADR („beim Löschen … nach Schritt g)“ des Commands) und ändert ihre Entscheidung
  nicht, weil g) (1) bis (6) dort Umfang und Folgen schon ohne Handelnden festlegen. Kein CR-Bedarf. Über welchen
  Vertrag die IAM-Module dort wirken, legt F77 fest.
- **F77** (`slice-315` §1), vom Operator in diesen Slice gelegt: Kein bestehender Vertrag trägt die Folgen nach
  `SPEC-125` g) (2), (3) und (5) beim Anwenden des Löschprotokolls;
  [ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) liegt als `Proposed` vor
  (`MutationParticipant.replayDeletion` je Eintrag). Das Review vom 2026-12-19 fand R-1 bis R-9; die ADR ist
  überarbeitet:
  - R-1: Urheber `unknown` (`DELETION`, leere `actors`), fail-closed nach
    [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 6;
    nachgerechnet, dass jede Folge entzieht und kein `CAUSES_MISSING` entsteht, dazu die Stände, die danach
    dauerhaft `unknown` tragen. Urheber im Eintrag des Löschprotokolls und `OPERATION` ohne Person stehen als
    Alternativen: das erste verlangt einen CR (Glossar „keine Personendaten“) und ist trotzdem nicht fail-closed, das
    zweite ist fail-open.
  - R-2: Bindung je Mandant nach vorhandenen Objekten und je Eintrag nach registrierten Typen, sonst
    `PORT_NOT_CONFIGURED`; `open-iam-identity` ruft `removeIdentity` nicht.
  - R-3: `bootstrap` als Regel an g) (1), Ausnahme an jeder Stelle mit eigenem Handelnden, `Schärft:` vollständig.
  - R-4 bis R-7: Mandantenfall mit derselben `objectId`, Prüfung des Bestehens nach den Sperren samt nebenläufigem
    Fall, Fall Angebot, `role_assignment` mit `ownAudit` von `open-iam-access` und Zahl der Ereignisse.
  - R-8: Bezug korrigiert. R-9: Lesart „Konten sind Aufzeichnungen der Identität“ vom Operator am 2026-12-19
    bestätigt; sie wird Spec-Satz an `SPEC-125` g) (5).

  - R-3 war nicht vollständig: Die Nachschau fand mit N-1 die Ereignisse der Principal-Zuordnung (`SPEC-349`,
    `DETACHED` und `LAPSED`) ohne Ausnahme. Die Aussage „`Schärft:` vollständig“ hielt nicht. Jetzt führt Nr. 5
    jedes Ereignis aus dem Umfang nach g) und h) mit der Stelle, die seinen `actor` festlegt, gefunden über die ganze
    Spezifikation nach `principalId = "`, „Auslöser System“ und „weder `issuer`“: dazu `RESPONSIBLE_LOST` und
    `ORGANISATION_CHANGE` (`SPEC-341` Nr. 3 c), `SPEC-338` Nr. 5) und `SOURCE_RUN_CHANGE` mit `DATA_DELETED`
    (`SPEC-360` Nr. 10, ohne eigene Festlegung); Feld und Fall „Handelnde“ sind nachgezogen.
  - N-2: `open-iam-governance` ist Pflicht, sobald der Mandant eine Identität führt (Vertretungen ohne Rolle). N-3:
    Begründung gegen U2 „auch eine andere Person“. N-4: der Preis bei Rollen mit vielen Inhabern steht in den
    Konsequenzen, mit der Bereinigung über
    [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md). N-5: Fall mit vorgemerktem
    Zugriff.
  - Ausweg aus dem dauerhaften `unknown`: Der Operator hat Weg D gewählt, die Bestätigung durch zwei Personen. Er
    steht als eigene
    [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md)
    (`Proposed`), weil er
    [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) allgemein ändert
    (Supersedes teils: Nr. 2 für `unknown`, „`unknown` ohne Ende“, Verwerfung von Option G) und jeden Stand mit
    `unknown` bereinigt, auch Bestand und Übergänge ohne Urheberangabe.
    [ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md)
    behält U1 und verweist auf ihn. Weg E (Urheber aus dem, was den Restore überlebt) steht dort als verworfene
    Alternative U4: Nichts davon führt die Urheber des Verlustfensters.
  - **CR-Bedarf für D:**
    [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) zählt die entscheidenden
    Handlungen abschließend auf, ohne das Vorlegen und Freigeben der Bestätigung;
    [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) zählt die Ausnahmen abschließend auf,
    ohne die, dass nach der Bestätigung durch zwei nicht betroffene Personen eine unbekannte frühere Person gewinnen
    kann (das Gegenstück zu l) für berechnete Werte). Die ADR bleibt bis zur Annahme des CR `Proposed`.

  **Entschieden (2026-12-19):** Der Operator hat
  [ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md)
  mit U1 (`unknown`) ohne Änderung des Lastenhefts angenommen und die Lesart bestätigt. Die Zelle F77 in §3 nennt
  die Fälle (i) Handelnde und (j) vorgemerkter Zugriff. Für D bereitet der Architect die Änderung von
  [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) als eigene, reviewte Änderung des
  Lastenhefts vor; [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) bleibt bis dahin
  `Proposed`. **Ausgang:** angenommen, Spec-Sätze geschrieben; `slice-315` kann starten.

  **Entschieden zu
  [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md)
  (2026-12-19):** Der Operator behält die Freigabe der Bestätigung allein dem Security
  Officer vor und nimmt das Restrisiko des Komplizen-Angriffs an. Die Frage zum Satz über den Ausgangszustand entfällt;
  der Satz ist nach P-1 der Nachschau gestrichen. Der Operator hat den korrigierten Wortlaut mit Lastenheft 0.110.0
  freigegeben und die ADR am 2026-12-19 angenommen. **Ausgang:** erledigt.
- **Nachschau N-3 und N-7, Prüfung R-1 bis R-7 und Nachreview Q-1 bis Q-9**, Annahme von
  [ADR-0127](../../adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md)
  (löst die Vorgängerin ab), angenommen am 2026-12-19; die Sätze stehen in der Satztabelle Löschen mit
  Teilnehmer. `removing(tx, tenantId, typeId, objectId, causes)` trägt weder
  `actor` und `correlationId` der Audit-Ereignisse noch einen Rückfluss dessen, was es beendet oder entfernt, in die
  Prüfung auf eigene Vorteile (`SPEC-386` Nr. 4 c) und Nr. 7 b), `SPEC-440` Nr. 5 k)). Eine Lesart der bestehenden
  Signatur reicht nicht: `causes` führt keine `correlationId` und nicht den Eintrag für `actor`, und dass
  `RightsChangeGuard.open` ein Vorher festhält, sagt `SPEC-388` Nr. 1 a) nicht. Die Folge-ADR legt fest:
  - `removing` und `removeIdentity` erhalten den `WriteContext` und liefern ein `RemovalEffect`: Objekte und
    Beziehungen, die die Object-Komponente selbst entfernt (Konten samt `account_of`, Zugriffe aus Anfragen),
    beendete Zuweisungen und geänderte Datensätze mit `before` und `after`, dazu `pending` (gescheiterte offene
    Anfragen `ASSIGN` auf Rollen und Zugriffe, entfallene vorgemerkte Zugriffe) und `identityMembership` (Person der
    Identität, Zuordnungen der Principals). Eine Tabelle gegen `SPEC-125` h) und i) nennt je Folge den Ort in der
    Wirkung oder den Grund, sie aus der Prüfung zu nehmen; dieser Grund ist allein, dass keine Quelle der Prüfung sie
    liest.
  - Die Object-Komponente liest das Vorher der Beziehungen des Objekts vor `removing`; genau ein Guard-Aufruf in k)
    nimmt das Vorher jedes geführten Eintrags aus `before`, nie aus der Lesesicht nach `removing`. `RightsChange`
    erhält dafür `pending`.
  - Eine Beziehung mit `ownAudit` (Zugriff aus Anfrage) ergibt genau ein `ACCESS_GRANT_CHANGE` an Stelle von
    `RELATION_DELETE` und genau ein `RelationChanged.v2` (`SPEC-424` Nr. 7, `SPEC-440` Nr. 2 h)).
  - `actor` steht je Ereignisart fest: der erste Eintrag von `actors` für Zuweisungsende, Zugriffs- und
    Kontoentfernung, der Systemauslöser seiner Stelle für gescheiterte Anfragen, Ausnahmen, Vertretungen und
    verworfene Aufträge. Doppelte Objekte und Beziehungen werden ein Eintrag; eine doppelte Zuweisungs-, Datensatz-
    oder Vormerkungskennung und ein Eintrag ohne Bezug zum gelöschten Objekt brechen mit `IllegalStateException`
    ohne Kennungen ab.

  Das `Schärft:`-Feld der Vorgängerin nennt Nr. 5 h) statt g) und viele bewegte Stellen nicht; ein Nachzug nach
  Baseline-Regelwerk `modul-04-adrs.md` §Nachzug deckt allein Adresse und Form, deshalb steht das vollständige Feld in
  der Folge-ADR. Die Sätze aller Stellen ihres `Schärft:`-Felds stehen; jede bewegte Stelle liegt im Feld, der
  Ablauf des Löschens steht als Teil von `SPEC-440` Nr. 6 i), weil das Feld keine neue Nummer nennt. Kein CR-Bedarf.
  **Ausgang:** erledigt, der Bau folgt in `slice-446` Nr. 6.
  Nachreview R-1 bis R-9 (2026-12-19) im Rahmen der ADR geschlossen. `beforeEqualityForms` (R-3) ist keine neue
  Entscheidung:
  [ADR-0127](../../adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md)
  Nr. 4 nimmt das Vorher jedes geführten Eintrags allein aus dem Delta, und das Objekt wird vor h) entfernt; ohne die
  Formen im Delta bliebe allein die Lesesicht nach dem Entfernen. `lifecycle-scheduler` (R-2) füllt den „Auslöser
  System“, auf den die ADR bei `SPEC-311` Nr. 4 e) und `SPEC-412` Nr. 7 verweist; beide liegen im `Schärft:`-Feld.
  Nachschau N-2: Die Konsequenzen der angenommenen ADR zählen die Vertragsänderung an `RightsChangeGuard` (Feld
  `beforeEqualityForms` und seine Vorbedingung) nicht auf; die ADR bleibt unverändert, die Spezifikation trägt beides
  in `SPEC-388` Nr. 1 b), das im `Schärft:`-Feld liegt.
- Kein CR-Bedarf in diesem Gebiet: F38 hält
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und d) sowie
  [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c), F44
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p), F45
  [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) „Zeitzone“ und F49
  [LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) wörtlich.
  Die Ausnahme der einschränkenden Felder in `SPEC-137` Nr. 11 f) verengt
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) nicht: p) selbst nimmt
  sie vom Entzug aus („kein Entzug, sondern ein neues Recht“); f) verweist jetzt darauf.
- Akzeptiertes Negativ: Ob eine Zuweisung mit vergangenem Ende vor dem Lauf der Zeitsteuerung in `SPEC-386` Nr. 4 c)
  zu „nicht beendet“ zählt, bleibt hier offen (Review F-15). Die Stelle ist ungeändert und gehört zu den
  Zuweisungen, nicht zu diesem Gebiet; eine Frage wird es, wenn der Bau der Prüfung zwei Lesarten findet.
- **Zurückgestellt bis zum Merge von `slice-556`:** F34 und F35 (`SPEC-460` Nr. 7 a) und Nr. 10, `SPEC-385` Nr. 4),
  F36 und F37 (`SPEC-385` Nr. 6, 8 c) und 9), F39 (`SPEC-385` Nr. 7) und F40 (`SPEC-385`). `slice-375`, `slice-377`
  und `slice-378` (F39, F40) warten darauf. Vorschlag für den Durchgang nach dem Merge, nicht festgelegt: Bei F39 und
  F40 verweigert die Umsetzung (`DENY`), statt `FAILED` zu liefern, weil `POLICY_UNAVAILABLE` nach `SPEC-382` Nr. 7 ohne
  Ende wiederholt würde. Ein unbekanntes und ein fremdes Ziel ergeben dieselbe Entscheidung
  ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) c), i) und k)).
- `slice-412` Q2 (Übergabe bei Reaktivierung des Mandanten) gehört nicht zu diesem Gebiet; Q1 fällt mit F46 zusammen.

Persistenz, API, Archiv und Testkit (Architect, 2026-12-18):

- Keine Operator-Frage und kein CR-Bedarf in diesem Gebiet. Jede Festlegung F50 bis F75 präzisiert einen Port, einen
  Adapter oder einen Fallkatalog, ohne eine Zusage des Lastenhefts zu verengen oder zu erweitern. Die
  Mandantenregeln in F50, F59 und F70 halten
  [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), die Textform in F53
  [LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) („keine … vollständigen
  Attributwerte“ in der Telemetrie) wörtlich. F64 hält
  [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j): Das Bestätigen,
  eine Identität trotz nicht bestätigt deaktivierter Konten zu löschen (`SPEC-483` Nr. 9 d)), ist eine entscheidende
  Handlung, deren Abweisung j) „abgewiesen und auditiert“ verlangt; die Erfassung der Abweisung nach `SPEC-501`
  Nr. 7 d) stammt aus der Spezifikation. Die Abweisung eines Systemkontexts trägt ihn als `actor`. F62 hält
  [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität): Die Kompatibilität
  prüft dort das Gate am Release-Kandidaten, vor dem ersten Release gibt es keinen.
- Keine ADR: Keine Festlegung ändert eine Kante, eine Abhängigkeit oder einen Port-Typ. `PERS-CT-28` ist ein Fall
  des bestehenden Katalogs, und die Randformen des Vorrats (F66) gehören zum Adapter, den `SPEC-441` Nr. 2 h) schon
  führt.
- Akzeptiertes Negativ zu F54: Lesende Operationen mit `limit` (Seiten, `due`, `unsent`) bekommen keine Untergrenze.
  Sie entfernen nichts, und `limit` 0 liefert eine leere Seite ohne Schaden; eine Frage wird es, wenn ein Bau einen
  Aufrufer findet, der mit 0 in einer Schleife ohne Fortschritt hängt.
- Akzeptiertes Negativ zu F65: Der Inhalt der Meldung von `InitializationFailed` ist nicht zugesagt. `parameter`
  nennt die Einstellung, und darauf prüft der Fall; die Meldung bleibt frei wie bei jedem `InitializationFailed`.
- `slice-557` wartet nicht mehr auf die Spezifikation: `PERS-CT-28` steht in `SPEC-441` Nr. 9.
- Akzeptiertes Negativ zu F53: Die Textform von `ObjectInstance`, `Record` und den übrigen Typen der Port-Module
  mit Werten ist nicht geregelt. Sie erreichen Log und Fehlerantwort nach `SPEC-128` allein über Kennungen; eine
  Frage wird es, wenn ein Bau eine Ausnahme findet, deren Meldung die Textform eines solchen Typs trägt.
- Spec-Review (`docs/reviews/2026-12-18-slice-558-spec-persistenz-api.md`): F-1 bis F-22 behoben, F-23 und F-24
  geprüft und behoben; Ausgang je Befund im Bericht des Laufs. Die wiederkehrenden Klassen sind über F50 bis F75
  geprüft: Ausnahmen an der Regel (F-1, F-14: `SPEC-441` Nr. 2 a), g) (1), `SPEC-236` Nr. 8 c)), Zuordnung „der
  Fall trägt“ gegen den Aufruf (F-3: slice-448 Nr. 6, 9, 16, 17, 19), Quantoren (F-19 und die Mengentabelle),
  trennende Eingabe im Mandantenfall (F-6, F67), Punkte des Lastenhefts (F-12, F64).
- Nachschau (`docs/reviews/2026-12-18-slice-558-spec-persistenz-api-nachschau.md`): N-1 bis N-7 behoben. N-1:
  `VLT-CT-02` verlangt `insert` und Commit nach jeder Verletzung des Tresors (F71). N-2: Die Probe der Testinstanz
  schließt die Anzeigen über jede Testinstanz des Aufrufers (F72). N-3: `23505` ist `CONFLICT` an jeder Operation,
  die einen gelesenen, vom Aufrufer bestimmten Schlüssel anlegt, auch `TenantRegistry.insert`; `PERS-CT-11` hält
  es (F66). N-4: Den Fall über die Erzeugung baut slice-514, bis dahin nennt kein KDoc die Abweisung (F58). N-5:
  F64 zitiert [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j).
  N-6: Abbruch nach jedem Fehler der Datenhaltung, die weiteren Operationen sind jede, die `tx` nimmt;
  `PERS-CT-28` hat eine vierte Ausführung (F71). N-7: Der Fall zu F63 belegt sein Muster an Proben.
- Akzeptiertes Negativ zu F71: Kein Fall ruft den Tresor oder `PolicyDataSource.view` in einer abgebrochenen
  Transaktion. Adapter und Double halten den Abbruch je Transaktion, nicht je Speicher; `PERS-CT-28` prüft ihn an
  `get`. Eine Frage wird es, wenn ein Bau den Merker an einen einzelnen Speicher hängt.
- Nachreview (`docs/reviews/2026-12-18-slice-558-persistenz-api-nachreview.md`): R-1 bis R-4 geschlossen. R-1: `FAIL`
  bleibt `FAIL`, wenn die Probe danach `false` liefert; das Detail nennt die Testinstanz (F72). R-4: Der Ausfall ohne
  Anzeige steht an der allgemeinen Regel von `SPEC-087`. R-2: `PERS-CT-28` nennt das Mittel
  `ContractWriteFaults.failNextWrite`; slice-557 §3 hat die Zeilen für Mittel, Aufbau und Merker. R-3: slice-514 trägt
  den Fall zu F58 in §2 und `SPEC-222` unter Berührte Spec-Stellen.

Kandidaten, die die Pläne schon nahelegen (Stand vor dem Durchgang):

- F03 (`slice-290`): Ende, Neustart und Wiederaufnahme der Lease eines Workers. Der Plan verlangt die Klärung mit dem
  Betreiber.
- F29 (`slice-530`): Die Auswahl muss
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und „Boundary (Aktivierung eines
  Regelpakets)“ halten. Weicht eine Lesart davon ab, ist das CR-Bedarf, keine Festlegung.
- F01 und F02 (`slice-061`): Der Ausgang der Bedrohung ist *offen*. Die Festlegung macht ihn zu *gemindert*
  (Spec-Stelle mit Prüfung) oder zu *akzeptiert* (ADR mit Trigger), nach Baseline-Regelwerk `modul-04-adrs.md`
  §Bedrohung, Grenze, Ausgang.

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

Closure-Notiz vom 2026-12-19. Verifikation: [erste Runde](../../../reviews/2026-12-19-slice-558-verifikation.md)
NICHT BESTÄTIGT (V-1 bis V-9), [Nachrunde](../../../reviews/2026-12-19-slice-558-verifikation-2.md) BESTÄTIGT; ihre
zwei LOW (V2-1, V2-2) sind ohne weitere Runde nachgezogen. Die Kästchen der DoD stehen nach dieser Bestätigung; die
drei Paarungen prüft die Wellen-Closure.

- **Was hat funktioniert:** Der Schnitt in drei Liefer-Punkte mit je eigenem Spec-Review und Nachschau hielt jeden
  Durchgang lesbar. Alle 77 Fragen der Fragentabelle tragen einen Ausgang. Die Fragen mit Architekturwirkung gingen als
  ADR an den Operator, statt als Satz in die Spezifikation; angenommen sind
  [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0127](../../adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) bis
  [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md);
  `ADR-0124` und `ADR-0126` sind im Slice abgelöst. <!-- d-check:ignore (abgelöste ADR) -->
  Ab [ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) lag der Spec-Entwurf vor der
  Annahme committet vor, und das gemeinsame Review fand gegen ihn, was gegen die ADR allein nicht sichtbar war
  (`Schärft:` gegen den Diff, Zonen von `ARCH-NEG-41`/`-42`, fehlende Sperre im Port). Der Abgleich mit dem Wortlaut
  des Lastenhefts (CR-Abgleich) fand vor der Annahme zwei Stellen, an denen der Kern eine IAM-Kennung als Bedingung las.
- **Was ging anders als geplant:** Die Urheber-Frage (F01) wuchs von einer Festlegung zu fünf ADRs (die erste und die
  vier ab der Folgen der Löschung, oben verlinkt): Jede Runde fand einen weiteren Weg, auf dem Urheber verloren gehen.
  Statt „höchstens einer Nachschau“ liefen je ADR Review und Nachschau, zur ersten dieser ADRs eine dritte Nachrunde
  nach Wahl des Operators und gezielte Prüfungen einzelner Befunde. Der Slice änderte das Lastenheft (0.110.0,
  [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und m),
  [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m)), freigegeben vom Operator in einem
  eigenen Commit (`cd577baff`); `8d9d10894` setzte danach den Verweis der Historie-Zeile auf „—“. Die Änderung steht als
  Planänderung in §1 und an der DoD-Zeile „Lastenheft“, die ADR-Folge an den DoD-Zeilen „ADR“ und „Spec-Review“. Die
  Verifikation fand die Herkunfts-Slices nur teilweise nachgezogen: Meist stand ein Absatz „Festgelegt“ neben der alten
  offenen Wahl. Der Nachzug ersetzte sie in jedem offenen Plan der Welle, den der Diff berührt.
- **Steering-Loop-Eintrag:** Eine ADR geht erst zur Annahme an den Operator, wenn ADR und Spec-Entwurf gemeinsam
  reviewt sind; der Entwurf ist ohne Historie-Zeile committet, parallele ADRs werden gegeneinander gelesen, danach eine
  Nachschau; die Historie-Zeile kommt mit der Annahme
  — liegt in `.harness/skills/reviewer.md §Spec-Review` und `.claude/agents/architect.md` · seit slice-558.
  Auslöser: `BEO-ALL/schaerft-feld-deckt-bewegte-stellen-nicht` und `BEO-ALL/urheberregeln-oeffnen-ketten` — die
  Klassen waren erst gegen den committeten Entwurf belegbar, und die Runden gegen die ADR allein fanden sie je einzeln.
- **Beobachtungs-Register:** fortgeschrieben mit `evidence/slice-558.md` in
  `BEO-ALL/urheberregeln-oeffnen-ketten` (4, verkörpert; Zeile „Wirkung seit slice-558“ in `state.md`),
  `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` (26, verkörpert),
  `BEO-ALL/waechter-verbietet-ueber-die-klasse-hinaus` (3, mit diesem Slice erreicht; Ausgang verkörpert durch die
  Regel „Wächter-Rand“ in `.harness/skills/reviewer.md`, die den Befund fand),
  `BEO-ALL/abschliessende-liste-unvollstaendig` (17, verkörpert),
  `BEO-ALL/festlegung-widerspricht-architekturregel-derselben-spezifikation` (2, offen; IAM-Kennung als Bedingung im
  BLF-Kern). Neu: `BEO-ALL/aufrufer-oder-sperre-ohne-vertrag` (1),
  `BEO-ALL/schaerft-feld-deckt-bewegte-stellen-nicht` (1),
  `BEO-ALL/ausnahme-steht-nicht-an-der-allgemeinen-regel` (1; die Nachschau Policy/IAM verlangte den Eintrag). Weitere
  Klassen der Reviews („Begründung zitiert den falschen Punkt des Lastenhefts“, „Mandantenfall lässt die trennende
  Eingabe offen“) erreichten innerhalb des Slice den Zähler zwei und stehen nicht im Register.
- **Folge-Slices:** [slice-560](../in-progress/slice-560-austragen-eines-moduls-gegen-laufende-prozesse-sperren.md)
  trägt N-3 des CR-Abgleichs: technische Sperre beim Austragen eines Moduls gegen laufende Prozesse
  ([ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 7 und
  Re-Evaluierungs-Trigger); er startet nach slice-564. Bau-Träger der Folgepflichten der angenommenen ADRs, je mit
  den Fällen ihrer Fitness Function:
  - [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md):
    [slice-061](../open/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md) (vorhanden).
  - [ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md):
    [slice-315](../open/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) (vorhanden; Bindung jetzt nach dem
    Modulverzeichnis, Start nach slice-564).
  - [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md):
    [slice-561](../open/slice-561-einzelschreiber-angebotslage-und-verknuepfungslage-bauen.md), samt der Grenze von
    `ARCH-NEG-41`/`-42` im Reviewer-Skill und in der Sensor-Beschreibung (INFO I-1).
  - [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md):
    [slice-562](../open/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md).
  - [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md): Nr. 1 b)
    und 2 [slice-563](../open/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md), Nr. 3, 7 und
    `requiredPorts` [slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md),
    Nr. 5
    und 6
    [slice-565](../open/slice-565-bindung-beim-einschraenkungsprotokoll-und-wiederanwenden-als-unknown-bauen.md)
    (`wave-005-iam`, nach slice-534).

  Die Folge steht in [wave-004-kern](../wave-004-kern.md) §5. Das Schneiden von F03 aus `slice-290` und die übrige
  Einsortierung der offenen Slices von `wave-004-kern` übernimmt nach dem Merge ein eigener Planner-Auftrag auf
  `main`: Die Einsortierung liest den Stand, den dieser Slice nach `main` bringt, und ändert Pläne
  außerhalb seiner Datei-Tabelle. Eingang ist der
  [Einordnungsbericht des Koordinators](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md) vom 2026-12-19;
  die dort vorgeschlagenen Zusammenführungen (slice-365 mit slice-415, slice-375 mit slice-378, slice-377 mit
  slice-452, slice-308 mit slice-309) gehören zur Einsortierung, nicht zu diesem Slice.
- **Risiken aus §6:** Risiko 1 entfallen, Risiko 2 entfallen, Risiko 3 eingetreten mit Träger `slice-560`, Risiko 4
  entfallen; die Ausgänge stehen in §6.
- **Belege der Liefer-Punkte** (Behauptung des Planners, geprüft vom Verifier): Die Festlegungstabellen in §3 tragen je
  Frage einen Ausgang; F01c ist mit der Annahme seiner ADR auf „festgelegt“ nachgezogen. Die Herkunfts-Slices der
  drei Liefer-Punkte sowie `slice-297`, `slice-545`, `slice-412`, `slice-557`, `slice-315` und `slice-514` sind im Diff
  `git diff main...HEAD -- docs/plan/planning/open/` geändert. Die Reports liegen unter `docs/reviews/` mit dem Präfix
  `2026-12-1*-slice-558-`. Der Halt in [wave-004-kern](../wave-004-kern.md) §4 ist in einem eigenen Commit
  zurückgenommen und gilt mit dem Merge. Die Satztabelle zu F01 nennt die Sätze der fünf ADRs zu F01. `make gates` mit
  `make stempel-check` ist grün auf dem Stand vor dem Merge. E2E an der Closure: nein, der Diff ändert keinen Auslöser
  nach `SPEC-542` Anm. 10 Nr. 7.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`), die einzige deklarierte Sub-Area.
Der Slice berührt die Spec-Straten und Planungsdokumente, keinen Code.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-18 durchgegangen; Zähler ist die Zahl der Dateien
unter `evidence/`. Treffer mit Bezug zu Spec-Fragen:

- `BEO-ALL/praezisierung-laesst-lesart-offen` — 3, offen. Dieser Slice antwortet auf genau dieses Muster; die
  Welle-Closure liest den Eintrag bei 3×.
- `BEO-ALL/spezifikation-schraenkt-den-wortlaut-des-lastenhefts-ein` — 3, offen. Wird bei der DoD-Pflicht
  „Lastenheft“ gelesen: Keine Festlegung schränkt den Wortlaut einer `LH-*` ein.
- `BEO-ALL/mittel-des-aufrufers-der-faelle-ohne-spezifikation` — 2, offen. Betrifft F75; mit der Festlegung bekommt
  der Eintrag seinen Ausgang.
- `BEO-ALL/spec-aussage-ueberlebt-die-lastenheft-entscheidung` — 2, offen. Betrifft die Operator-Fragen in §6.
- `BEO-ALL/lesart-einer-port-klausel-auf-andere-ports-uebertragen` — 1, offen. Betrifft F49.
- `BEO-ALL/messaufbau-legt-offene-entscheidung-fest` — 1, offen. Betrifft F22 (Zahl der Lesungen).
- Verkörpert und hier zu beachten: `BEO-ALL/abweichung-gedeckt-von-proposed-adr` (kein Bau gegen eine
  `Proposed`-ADR, DoD „ADR“), `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (§6),
  `BEO-ALL/urheberregeln-oeffnen-ketten` (F01, F02).

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
