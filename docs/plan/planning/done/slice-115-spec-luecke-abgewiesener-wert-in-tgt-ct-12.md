# Slice slice-115: Spec-Lücke „abgewiesener Wert“ in TGT-CT-12

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel).

**Berührte Spec-Stellen:** `SPEC-450` (Zeile `TGT-CT-12`, erster Fall) — in `spec/specification.md`.

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-115`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Spec-Lücke aus Nr. 5 des [Reviews zu `slice-107`](../../../reviews/2026-12-02-slice-107.md) hat ihre
Fassung in der Spezifikation: Die Zeile `TGT-CT-12` in `SPEC-450` nennt für den „abgewiesenen Wert“ im ersten Fall
keine `notApplicable`-Regel, während sie für den dritten bis achten Fall eine nennt („ein Ziel ohne freischaltbares
Feld führt den dritten bis achten Fall als `notApplicable`“). Der Keycloak-Connector führt keine Attribute; Test und
Plan von `slice-107` führen den Fall deshalb als `notApplicable`, und kein Test erzeugt je ein `notApplicable`, es
steht nur im Kommentar. Offen war, welches Ziel diesen Fall als `notApplicable` führt und wie das Ziel das belegt; die
Annahme „Keycloak führt keine Attribute“ trägt die Spezifikation nicht (`SPEC-220` Nr. 2, `SPEC-452` Nr. 2 l)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- **Code und Tests** — die Änderung ist allein ein Text der Spezifikation; ein Test, der `notApplicable` erzeugt oder
  den Fall belegt, wäre ein eigener Slice, weil Code und Spec je einen eigenen Review tragen.
- **Lastenheft und Sicht** — die Sicht ist abgeleitet und ändert sich nicht; das Lastenheft sagt zu, was gilt, und
  verlangt hier nichts Neues (Konfliktregel Lastenheft › Spezifikation › Architektur: die Spezifikation präzisiert).
- **Die anderen Spec-Lücken aus dem Review von `slice-065`** — Gegenstand eines anderen Slice,
  [slice-108](../done/slice-108-spec-luecken-aus-dem-review-von-slice-065.md);
  die Abgrenzung nach Zeile und Fall bleibt: dieser
  Slice berührt allein `TGT-CT-12`, jener `SPEC-137`, `SPEC-220`, `SPEC-185`, `SPEC-041` und `SPEC-450` Nr. 2.
- **Weitere Findings des Reviews zu `slice-107`** — Nr. 1 bis 4 und 6 tragen ihren Ausgang im Review und in der
  Closure von `slice-107`; sie sind keine Spec-Lücke.

## 2. Definition of Done

Ein Liefer-Punkt:

- [x] **(1) `TGT-CT-12` Fall 1, „abgewiesener Wert“:** Die Zeile `TGT-CT-12` in `SPEC-450` legt je Ziel fest, ob es den
      Fall „abgewiesener Wert“ im ersten Fall als `notApplicable` führt, und sagt, wie das Ziel das belegt (Tabelle
      der gesperrten Felder, nicht der Kommentar eines Tests); sie nennt auch, was für den dritten bis achten Fall bei
      `keycloak` gilt. Der Wortlaut folgt dem Satz zum dritten
      bis achten Fall; die Festlegung erweitert keinen Port-Vertrag.
- [x] `make docs-check-host` grün; `make gates` entfällt (allein Spezifikation, kein Code).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag (benannte Spec-Lücke geschlossen).
- [x] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-450`, Zeile `TGT-CT-12`) | update | Punkt 1: Regel für den abgewiesenen Wert |
| `spec/specification.md` (Historie) | update | eine Zeile, ohne ADR- und Slice-Verweis |
| `docs/plan/planning/in-progress/roadmap.md` (Drift-Log) | update | eine Zeile: Träger des offenen Tests (§6) |
| `docs/reviews/<datum>-slice-115-….md` | neu | Review-Report |

Test: kein Code. Der engste Sensor ist `make docs-check-host` (Verweise, Zeilenlänge `SPEC-286`).

**Festlegung (Architect, nach dem Review):** Ein Ziel führt den abgewiesenen Wert im ersten Fall als `notApplicable`
genau dann, wenn die Abbildung dort kein Feld als `attributes[].target` nennen darf (`SPEC-452` Nr. 2 l)); den Beleg
liefert diese Tabelle, nicht ein Test, und der Bericht des Vertragstests nennt die Zeile der Tabelle. Gegen die Annahme
des Plans von `slice-107` führt `keycloak` den Fall: Es schreibt Stammdaten (`SPEC-220` Nr. 2); die Klasse einer
Abweisung sagt `SPEC-135`. Für den dritten bis achten Fall gilt der Satz der Zeile unverändert: `keycloak` führt mit
`emailVerified` ein freischaltbares Feld, also führt es `notApplicable` dort allein aus einer der genannten
Eigenschaften, nicht aus einem fehlenden Feld. Der Wortlaut folgt dem Satz zum dritten bis achten Fall; der
Port-Vertrag bleibt.

| Ziel | Gegenstand schreibt Werte | Feld als `attributes[].target` zulässig | Fall 1, abgewiesener Wert |
|---|---|---|---|
| `azure`, `kubernetes` | Zuordnungen allein (`SPEC-146` Nr. 1) | nein: jedes Attribut fest gesperrt | `notApplicable` |
| `aws-identity-center`, `vault`, `jdbc:postgresql` `ACCOUNTS_AND_ROLES` | Identitäten bzw. Konten und Rollen | ja: die Tabelle sperrt nur die genannten Felder | führt den Fall |
| `keycloak`, `scim`, `ldap`, `active-directory`, `aws-iam`, `google`, `successfactors`, `jdbc:postgresql` `APPLICATION_TABLES` | Stammdaten, Attribute, Spalten | ja | führt den Fall |

`PROV-E2E-019` (c) sagt schon „Ziel ohne … Attribute“ und braucht keine Änderung: Dasselbe Kriterium, in anderen
Worten. Alle Stellen mit `TGT-CT-12` und `notApplicable` in `spec/` und `docs/` nach der Änderung gegrept: keine weitere
nennt den Fall 1; im Code stehen zwei Kommentare, siehe §6.

**Benannt statt gebaut:** ein Fall, der `notApplicable` für den abgewiesenen Wert erzeugt — ein eigener Slice, falls
die Festlegung ihn verlangt.

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-107` liegt in `done/` (erfüllt). Der Slice berührt dieselbe Zeile
`TGT-CT-12` wie [slice-108](../done/slice-108-spec-luecken-aus-dem-review-von-slice-065.md)
über `SPEC-450`; laufen beide
zugleich, liest der spätere den Stand des früheren.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): die Festlegung verlangt mehr als eine Regel für den Ausfall, etwa eine neue Zusage
  zur Fähigkeit der Ziele — der Punkt geht als eigener Slice nach `open/`.
- `in-progress` → `open` (blockiert): die Festlegung berührt eine Anforderung des Lastenhefts — das wäre ein Change
  Request und die Entscheidung des Menschen.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make docs-check-host` ist grün, und die Closure-Notiz nennt den
Lerneintrag.

## 6. Risiken und offene Punkte

- Die Fassung ändert den Gehalt der Zeile statt ihres Wortlauts (die Spezifikation erweitert dann) — **Ausgang:** bei
  Closure; der Review liest gegen [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) und den Satz
  zum dritten bis achten Fall; es gilt die Konfliktregel Lastenheft › Spezifikation. **Ausgang (Closure): entfallen.**
  Review und Verifikation lasen die Zeile gegen [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung)
  und den Satz zum dritten bis achten Fall; die Festlegung erweitert den Port-Vertrag nicht, die Port-Operationen
  bleiben unverändert.
- **Weiter offen:** Der Test von `TGT-CT-12` Fall 1 mit abgewiesenem Wert für den Keycloak-Connector fehlt; der
  Kommentar in `KeycloakTargetKindsTest.kt` nennt Fall 1 und Fall 3 bis 8 `notApplicable` („kein freischaltbares
  Feld“), und `RevocationOutcomeTest.kt` nennt `PROV-E2E-019` (c) so („das Ziel führt keine Attribute“, ein Zieldouble:
  der Satz stimmt dort, sagt aber nichts über `keycloak`); die Spezifikation trägt das für `keycloak` nicht. Das ist
  Code, nicht dieser Slice. **Träger:** Zeile `wave-006-adapter` der Wellentabelle der Roadmap (Umfang: beide Dateien),
  Trigger: Start dieser Welle, sonst der Code-Slice, der den Keycloak-Test baut. **Ausgang (Closure): weiter offen.**
  Die Zeile steht in der Wellentabelle der Roadmap mit Umfang und Trigger; im Register trägt
  `BEO-ALL/uebergebener-befund-ohne-traeger` (`evidence/slice-115.md`) den Fund, dass der Träger zuerst allein im
  Drift-Log stand.
- Eine Fassung öffnet eine neue Lücke (`BEO-ALL/korrektur-erzeugt-neue-luecke`) — **Ausgang:** bei Closure.
  **Ausgang (Closure): eingetreten und behoben.** Die Einarbeitung des Reviews nannte für `jdbc:postgresql`
  `ACCOUNTS_AND_ROLES` „jedes Feld“ fest gesperrt, die Tabelle führt dort nur benannte Felder (Verifikation F-1,
  MEDIUM); das Ziel führt den Fall jetzt wie `aws-identity-center` und `vault`. Die Register-Datei
  `evidence/slice-115.md` liegt unter der Klasse.

## 7. Closure-Notiz

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr; ein anderer Kontext hat sie nicht
gelesen. Die Korrekturen nach dem Review las der Planner nach (Zeile `TGT-CT-12` und Historie gegen `SPEC-452` Nr. 2 l)
und `SPEC-146` Nr. 1, `make docs-check-host`): ein Nachlesen des Planners in der Orchestrierung, auf derselben Maschine
und kein Review eines anderen Kontexts.

- **Ergebnis:** Der Liefer-Punkt (1) ist geliefert: Die Zeile `TGT-CT-12` führt den abgewiesenen Wert im ersten Fall als
  `notApplicable` genau dann, wenn die Abbildung kein Feld als `attributes[].target` nennen darf (`azure`,
  `kubernetes`); jedes andere Ziel führt den Fall, auch `keycloak`. Den Beleg liefert die Tabelle, und für `keycloak`
  steht im dritten bis achten Fall `notApplicable` allein aus einer der genannten Eigenschaften. Review
  (`docs/reviews/2026-12-03-slice-115.md`: 0 HIGH, 3 MEDIUM, 3 LOW, 2 INFO) und Verifikation
  (`docs/reviews/2026-12-03-slice-115-verifikation.md`: bestätigt, F-1 MEDIUM, F-2 und F-3 LOW) liegen vor; `make gates`
  entfällt, es gibt keinen Code.
- **Was hat funktioniert:** Der Review las die Festlegung gegen die Tabelle und gegen den Code und fand die zweite
  Fundstelle der Annahme im Code (F-3, F-4), die der Plan mit „alle Stellen gegrept“ nicht trug. Die Verifikation hielt
  jede Zielfamilie gegen `SPEC-452` Nr. 2 l) und `SPEC-146` Nr. 1 und fand das Ziel, dessen Aussage die Tabelle nicht
  trug.
- **Was ging anders als geplant:** Die Annahme des Plans von `slice-107` („Keycloak führt keine Attribute“) war falsch:
  `keycloak` führt den Fall, und im dritten bis achten Fall bleibt `emailVerified` als freischaltbares Feld. Die
  Korrektur des Reviews schrieb eine neue Lücke (`jdbc:postgresql` `ACCOUNTS_AND_ROLES`), die die Verifikation fand; sie
  ist behoben (§6). Der Plan widersprach sich zwischen §1/DoD und §3 (Review F-5) und trug in §3 eine überzählige
  Tabellenzelle (Verifikation F-2); beides ist berichtigt. Die Kommentare im Code (F-3, F-4) ändert dieser Slice
  nicht, sie liegen beim Träger.
- **Steering-Loop-Eintrag:** **Geschärfte Regel (gezählt, nicht verkörpert):** Eine Zeile der Spezifikation, die
  Ziele auf Fälle verteilt, braucht je Ziel eine tragende Stelle in der Tabelle, auf die sie zeigt; eine Aussage mit
  „jedes“ („jedes Feld fest gesperrt“) steht nur, wo die Tabelle selbst „jedes“ sagt, sonst nennt sie die benannten
  Felder. Der Sensor ist das Review, kein Gate (`BEO-ALL/spec-zeile-sagt-mehr-als-ihre-tragende-stelle`, 1×). **Benannte
  Spec-Lücke, jetzt geschlossen:** der abgewiesene Wert im ersten Fall von `TGT-CT-12` je Ziel (`SPEC-450`, Nr. 10).
  **Benannte Grenze:** Der Beleg einer `notApplicable`-Ausnahme ist Prosa, die kein Gate liest (Review F-8;
  `BEO-ALL/ausnahme-beleg-ohne-pruefung`, 1×). Der Träger des Tests von Fall 1 für den Keycloak-Connector ist die Zeile
  `wave-006-adapter` der [Roadmap](../in-progress/roadmap.md). Es wurde nichts verkörpert, deshalb steht kein
  Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** je Klasse eine Datei `evidence/slice-115.md`, kein Zähler gesetzt:
  - `BEO-ALL/korrektur-erzeugt-neue-luecke` (Verifikation F-1: Zielliste der Einarbeitung trug `jdbc:postgresql`
    `ACCOUNTS_AND_ROLES` nicht)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (Review F-2, F-3, F-4: Träger nur im Drift-Log, Kommentare ohne Träger)
  - `BEO-ALL/kommentar-beschreibt-nicht-den-code` (Review F-3, F-4)
  - `BEO-ALL/spec-zeile-sagt-mehr-als-ihre-tragende-stelle` (neu; Verifikation F-1; nahe bei
    `rang-zeiger-traegt-aussage-nicht`, dessen Gegenstand ein Kommentar ist)
  - `BEO-ALL/ausnahme-beleg-ohne-pruefung` (neu; Review F-8)
  - Keine Klasse trifft: Review F-1 (zwei Lesarten der Regel „über den Gegenstand“;
    `regel-verweist-auf-fehlende-zuordnung` liegt nah, meint aber eine Zuordnung, die einen Teil nicht führt), F-5, F-6,
    F-7 und Verifikation F-2 (Plan-Wortlaut,
    Wiederholung, Tabellenzelle; `plan-tabelle-neben-dem-code` meint Module, die der Lauf nicht ändert).
  - Lese-Schritt: keine Klasse erreicht mit diesem Slice neu die Schwelle von drei Dateien ohne Ausgang; „kein Eintrag
    über der Schwelle“.
- **Folge-Slices:** keine. Der Test von `TGT-CT-12` Fall 1 für `keycloak` und die beiden Kommentare tragen die Zeile
  `wave-006-adapter` der Roadmap.
- **Carveouts:** keine berührt.
- **Risiken aus §6:** alle mit Ausgang: eines entfallen (Gehalt statt Wortlaut), eines weiter offen mit Träger
  (Test, Zeile `wave-006-adapter`), eines eingetreten und behoben (neue Lücke bei `jdbc:postgresql`
  `ACCOUNTS_AND_ROLES`).
- **Belege der Korrekturen auf dem Hauptzweig:** `1b8765d5` (Zeile je Ziel eindeutig, Fall 3 bis 8 bei `keycloak`),
  `954c7c99` (Träger und Trigger in der Wellenzeile), `22c034ef` (`jdbc:postgresql` `ACCOUNTS_AND_ROLES`), `434a7373`
  und `281d6c43` (Plan).
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig. Folge-Slice: keiner, der Träger ist eine Zeile
  der Roadmap, kein Slice. Register: die Dateien oben; jedes Verzeichnis trägt ein nicht leeres `evidence/`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/korrektur-erzeugt-neue-luecke` trifft den Gegenstand; der
Zähler bleibt, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
