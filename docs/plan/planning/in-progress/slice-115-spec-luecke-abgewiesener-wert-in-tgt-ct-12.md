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

- [ ] **(1) `TGT-CT-12` Fall 1, „abgewiesener Wert“:** Die Zeile `TGT-CT-12` in `SPEC-450` legt je Ziel fest, ob es den
      Fall „abgewiesener Wert“ im ersten Fall als `notApplicable` führt, und sagt, wie das Ziel das belegt (Tabelle
      der gesperrten Felder, nicht der Kommentar eines Tests); sie nennt auch, was für den dritten bis achten Fall bei
      `keycloak` gilt. Der Wortlaut folgt dem Satz zum dritten
      bis achten Fall; die Festlegung erweitert keinen Port-Vertrag.
- [ ] `make docs-check-host` grün; `make gates` entfällt (allein Spezifikation, kein Code).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag (benannte Spec-Lücke geschlossen).
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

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
| `jdbc:postgresql` `ACCOUNTS_AND_ROLES` | Konten und Rollen | nein: jedes Feld einer Rolle fest gesperrt | `notApplicable` |
| `aws-identity-center`, `vault` | Identitäten | ja: die Tabelle sperrt nur die genannten Felder | führt den Fall |
| `keycloak`, `scim`, `ldap`, `active-directory`, `aws-iam`, `google`, `successfactors`, `jdbc:postgresql` `APPLICATION_TABLES` | Stammdaten, Attribute, Spalten | ja | führt den Fall | `PROV-E2E-019` (c) sagt schon „Ziel ohne … Attribute“ und braucht keine Änderung: Dasselbe Kriterium, in anderen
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
  zum dritten bis achten Fall; es gilt die Konfliktregel Lastenheft › Spezifikation.
- **Weiter offen:** Der Test von `TGT-CT-12` Fall 1 mit abgewiesenem Wert für den Keycloak-Connector fehlt; der
  Kommentar in `KeycloakTargetKindsTest.kt` nennt Fall 1 und Fall 3 bis 8 `notApplicable` („kein freischaltbares
  Feld“), und `RevocationOutcomeTest.kt` nennt `PROV-E2E-019` (c) so („das Ziel führt keine Attribute“, ein Zieldouble:
  der Satz stimmt dort, sagt aber nichts über `keycloak`); die Spezifikation trägt das für `keycloak` nicht. Das ist
  Code, nicht dieser Slice. **Träger:** Zeile `wave-006-adapter` der Wellentabelle der Roadmap (Umfang: beide Dateien),
  Trigger: Start dieser Welle, sonst der Code-Slice, der den Keycloak-Test baut.
- Eine Fassung öffnet eine neue Lücke (`BEO-ALL/korrektur-erzeugt-neue-luecke`) — **Ausgang:** bei Closure.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/korrektur-erzeugt-neue-luecke` trifft den Gegenstand; der
Zähler bleibt, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
