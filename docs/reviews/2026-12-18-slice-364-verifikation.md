# Verifikation für Slice 364 vom 2026-12-18

**Gegenstand:** `b919a8426` auf Zweig `slice-364`, Diff `f478e07e3..b919a8426` (Basis ist `git merge-base HEAD main`).
Das Code-Review `2026-12-18-slice-364-code.md` entsteht parallel und ist weder gelesen noch geprüft.
**Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) · **Datum:** 2026-12-18.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

## Prüfgrundlage

- slice-364 §1 bis §8 am Stand `b919a8426`: Ziel, Planänderung 2026-12-18, „Ausdrücklich NICHT“, DoD, Datei-Tabelle,
  Messung, Weg je Familie, Matrix T1 bis T9, A1 bis A5, W1 bis W5, Mutationsproben, „Benannt statt gebaut“, Lesart.
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ganz (b) 3., c), e), Boundary und Negative) und
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ganz (Wirkungsbereich,
  „Reihenfolge, Regeln und Abfragen“, Boundary (Regeln), Negative (Wert für die Policy)).
- `SPEC-186` Nr. 2, 3, 5, 7; `SPEC-460` Nr. 3 bis 7 und 10; `SPEC-384` Nr. 2 d), 3, 4; `SPEC-385` Nr. 3, 4, 6, 8 c);
  `SPEC-386` Nr. 4 a); `SPEC-238` Nr. 1; `SPEC-542` Anm. 10 Nr. 7.
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md); `AGENTS.md` §3.7, §3.8, §6;
  `v7.0.0` · `regelwerk/modul-11-verification.md`.
- slice-308 und slice-309 (§1 und §2) am Stand `b919a8426`.

## Laufbelege

Selbst gefahren, nicht aus dem Plan übernommen:

- **Gate-Nachweis.** `.harness/state/gates-passed.head` nennt `86eaa25f9` (Merge von `main`).
  `tools/harness/working-tree-hash.sh` in einer Wegwerfkopie von `eef3c0a0b` ergibt `25697eab…05ed`, gleich
  `gates-passed.diffsha`; `make gates` lief also auf dem Inhalt von `eef3c0a0b`. Bis `b919a8426` ändern sich allein
  `docs/developer/spec-abdeckung.md`, zwei Stempel und drei `.abdeckung` der Integrationseinheiten; diese decken die
  Läufe unten (F-2).
- **`make stempel-check`** (3 GB) Exit 0, „Selbstprobe und Stempel gueltig“, 47 von 49 stempelbaren Einheiten
  übernommen, Stichprobe `test-open-iam-identity-jdk21` und `test-open-iam-provisioning-jdk25` `PASS`. Keine Zeile nennt
  eine Integrations- oder Generator-Einheit ohne gültigen Stempel
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- **`make umzugsbilanz`** (3 GB) Exit 0: Basis `f478e07e3`, Fälle 3062 → 3077, bilanzpflichtig 0, Befunde 0.
- **`make spec-abdeckung`** (3 GB) Exit 0, „0 Befunde“; die erzeugte Matrix weicht von der eingecheckten allein in den
  drei Zeilen der Integrationseinheiten ab (F-1). Die Datei ist danach auf den Stand des Commits zurückgesetzt.
- **Mutationen** in einer Wegwerfkopie von `b919a8426`, enger Lauf `:blf-policy:test` (JDK 21) unter `MemoryMax=6G`,
  vorher 10 GB verfügbar und ein schwerer `make gates` eines anderen Arbeitsbaums; unmutiert grün
  (`ModelExpressionTypesTest` 6, `ModelExpressionValuesTest` 7 Fälle):
  - M15 nachgefahren (`equal` gibt bei ungleicher Art `false` statt Typfehler): rot allein „Werte der Sicht ausserhalb
    der Signatur sind ein Typfehler“, wie §3 angibt.
  - Neu, Grenzwert von `@Size` an `LIST<TEXT>` (`..` → `until` in `ModelCaseReader.listValue`): rot „je Familie ein
    Pruefall mit ALLOW und DENY“ und „Werte im Pruefall in der Textform ihres Typs“.
  - Die Kopie ist entfernt.
- **Mutationstabelle gegen den Stand.** Zwischen `2ae347e4b` (letzter Lauf der Proben) und `b919a8426` ändert sich unter
  `blf/` nichts; zwischen `57d48295d` und `2ae347e4b` allein `ModelExpressionValuesTest`, wie §3 sagt.

## Matrix gegen Fälle und Spec

Orakel aus `ModelExpressionTypes`, `ExpressionValues`, `ModelCaseReader` und `MutationConditionReader` nachgerechnet:

| Zelle | Rechnung | Fall | Ergebnis |
|---|---|---|---|
| T1, T2 | `callType` „if“: `types[0]` ≠ `BOOLEAN` → Verstoß an `.args[0]`, `types[1]` ≠ `types[2]` → am Knoten | T „if verlangt …“ | stimmt; `INTEGER`/`DECIMAL` nach Lesart (F-4) |
| T3 | Literal `UUID` → `ExpressionType.UUID`; `comparable` verlangt gleiche Typen außer Zahlen | T „UUID und DATE …“ | stimmt `SPEC-460` Nr. 4, 6 |
| T4 | `ORDERED_TYPES` = `TEXT`, `DATE`, `DATETIME`; `DATE` ≠ `DATETIME` | ebenda | stimmt `SPEC-460` Nr. 6 |
| T5 | `ENUM` trägt `typeId`/`attributeId`; anderes Attribut ungleich; `lt` nicht geordnet | T „ENUM …“ | stimmt `SPEC-460` Nr. 5 |
| T6, T7 | `contains`: `TEXT`-Liste nur mit `TEXT`, Zahlenliste mit jeder Zahl; Liste unter `eq` nicht zulässig | T „containsItem …“ | stimmt |
| T8, T9 | `protectedOutside`: frei unter `exists`, `isNull`, in `eq`/`ne` nur bei gleichem Typ samt Attribut | T8, T9 | stimmt `SPEC-186` Nr. 5 |
| A1 | Prüffälle über `checkCandidate` (`ModelFixture.checkContent`); `numberIn` vergleicht mit `compareTo` | V „je Familie …“ | stimmt `SPEC-460` Nr. 7 |
| A2 | unbestimmt vor allem anderen; `if` in `YIELDS_MISSING` → fehlend | V „if ist mit …“ | stimmt `SPEC-460` Nr. 10 a), b) |
| A3 | `exists`/`isNull` vor der Prüfung auf `PseudonymizedValue`, danach unbestimmt | V „pseudonymisierter Wert …“, „Pruefall liest …“ | stimmt; `SPEC-385` Nr. 8 c) gleichwertig |
| A4 | `equal` wirft bei ungleicher Art außer Zahlen; `text(item)` wirft | V „Werte der Sicht …“ | stimmt `SPEC-385` Nr. 6 |
| A5 | offener Teil: Pseudonym → unbestimmt, fehlend nach `YIELDS_MISSING`, sonst `Call` | R „if bleibt …“, R „pseudonymisierter Wert …“ | stimmt `SPEC-386` Nr. 4 a) |
| W1 bis W5 | `boolean()` nur `JsonValue.Bool`; `UUID_FORM` klein; `DATE_FORM`, Jahr 0000, `LocalDate.parse` strikt; Werteliste; `@Size` | V „Werte im Pruefall …“, „BOOLEAN im Pruefall …“ | stimmt `SPEC-460` Nr. 4, `SPEC-384` Nr. 4 |

Ein Wert in `proposed` zu einem pseudonymisierten Attribut steht im Prüffall als `PseudonymizedValue`, nicht in
`proposedProtected`; nach A3 ergibt das dieselben Werte wie `SPEC-385` Nr. 8 c) (`exists` wahr, `isNull` falsch, jede
andere Verwendung unbekannt). Die Form erreicht keinen Restausdruck des Änderungsvergleichs und keine Fehlermeldung.

## Pseudonymisierung und der Vergleich zweier pseudonymisierter Werte

[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b) 3. bindet die Bedingungen an „die Grenzen“ der
Pseudonymisierung. [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) sagt
den deklarativen Regeln Existenz und Gleichheit mit einem Wert desselben Attributs zu; das Modell gehört nach e) der
erstgenannten Anforderung zum Regelkatalog. Boundary (Regeln) verlangt Annahme bei der Veröffentlichung und „ein
reproduzierbares Ergebnis“. Der Slice nimmt diese Ausdrücke an (T8) und liefert für `eq`/`ne` zweier solcher Werte
immer „unbekannt“: Eine Erlaubnis trifft nicht zu, ein Verbot zu (c) der Policy-Anforderung). Das ist reproduzierbar
und hält die Grenzen; es offenbart weder Klartext noch Pseudonym (Wirkungsbereich, Negative „Wert für die Policy“).
Die Gleichheit selbst „sieht“ das Modell damit nicht: Die Zusage der Pseudonymisierung ist für das Modell nicht
eingelöst, nur sicher verweigert. Die Spezifikation legt den Weg allein für Regeln fest (`SPEC-238` Nr. 1); `SPEC-385`
schweigt dazu. Der Slice sagt das nicht zu (§1, „Benannt statt gebaut“), die Anwenderdokumentation nennt es. Urteil:
Das Lastenheft ist nicht verletzt, die Lücke ist benannt; ihr Träger fehlt noch (F-3).

## DoD Punkt für Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Typprüfung | erfüllt | `RulePackage.POLICY_OPERATIONS` mit `if`; `ModelExpressionTypes`; T1 bis T9 mit Gegenfällen; Lesart F-4 |
| Auswertung | erfüllt | `ExpressionValues` (gemeinsam mit dem Änderungsvergleich); A1 bis A5; Pseudonym unbekannt wie §1 |
| Werte im Prüffall | erfüllt | `ModelCaseReader.value`; W1 bis W5; C87 bis C89 und W1 bis W5c rot laut §3, eine neue Probe hier rot |
| Tags, `make spec-abdeckung`, Matrix mit Commit | teilweise | Tags an jedem neuen Fall; Exit 0, 0 Befunde; Matrix nach dem Merge, aber vor den Stempeln (F-1) |
| `make gates` grün | belegt | Hash des Inhalts von `eef3c0a0b` gleich dem Nachweis; Rest durch eigene Läufe (F-2) |
| E2E bei Auslöser nach `SPEC-542` Anm. 10 Nr. 7 | entfällt | Diff allein unter `blf/core/blf-policy/`, `blf/domain/blf-model/src/main/`, `docs/`, `stempel/` |
| Review | entsteht parallel | — |
| Doku-Update | erfüllt | `docs/user/autorisierung-einrichten.md` „Bedingung“ gegen den Code gelesen, stimmt |
| Closure-Notiz, Register, Risiken, Wellen-Paarungen | offen | Closure; §6: jeder neuen Familie steht ein `DENY`-Fall gegenüber (A1, A3) |

Abgleich der DoD mit „Ausdrücklich NICHT“, „Benannt statt gebaut“ und den Grenzen von slice-391 und slice-343: Keine
Zeile sagt `in`, `size`, `isEmpty`, `distinct`, `dateAdd`, `dateDiff`, die Literale `DATE`, `ENUM`, `LIST<…>`, die
Quellen `principal.*` außer `issuer`, Aktionen oder Datensätze oder einen Vergleich über Gleichheitsformen zu. Der Satz
„bleiben unbekannt“ in DoD 2 sagt den sicheren Zwischenstand zu, nicht den benannten Vergleich.

**Übergaben.** slice-309 trägt die Übernahme: §1 nennt sie, die DoD verlangt Literale und Funktionen des Datums „von
der Paketannahme“ und einen Policy-Fall an einer Zeitbedingung. slice-308 trägt sie in §1; seine DoD nennt die Policy
allein beim Zugehörigkeitstest (F-5).

**Plan-Kopf und Datei-Tabelle gegen `git diff`.** Jede Datei aus `git diff --name-only main...slice-364` liegt unter
einer Zeile der Tabelle. Der Kopf nennt Spec-Stellen, die der Code umsetzt, nicht vollständig (F-6).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Die eingecheckte Matrix führt alle drei Integrationseinheiten als „nicht bewertet · Eingangshash weicht ab“; nach den Stempeln aus `b919a8426` erzeugt `make spec-abdeckung` für jede „Einheit PASS“. | DoD §2 Tags, [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) | `docs/developer/spec-abdeckung.md` · „nicht bewertet \| Eingangshash weicht ab“ | ja — `make spec-abdeckung`, danach `git diff` | Matrix vor den Stempeln erzeugt |
| F-2 | INFO | Der Gate-Nachweis deckt den Inhalt von `eef3c0a0b`, nicht `b919a8426`; der Unterschied ist Matrix und Stempel der Integrationseinheiten, kein Quelltext. | DoD §2 `make gates`; `AGENTS.md` §6 | `.harness/state/gates-passed.diffsha` | ja — `tools/harness/working-tree-hash.sh` je Stand | Gate-Nachweis vor dem letzten Commit |
| F-3 | LOW | „Benannt statt gebaut“ nennt als Träger des Vergleichs über Gleichheitsformen einen Slice, „den die Closure anlegt“; in `open/` liegt keiner, und die Zusage der Gleichheit bleibt für das Modell bis dahin uneingelöst. | [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Boundary (Regeln) | Slice-Plan §3 · „Träger: ein Slice in `open/` für den Architect, den die Closure anlegt“ | ja — `ls docs/plan/planning/open/` | Benannter Träger noch nicht angelegt |
| F-4 | LOW | `if` weist zwei Zweige `INTEGER` und `DECIMAL` ab; `SPEC-460` Nr. 5 kennt die Umwandlung `INTEGER` nach `DECIMAL`, und `SPEC-460` Nr. 6 sagt nicht, ob sie für `T, T` gilt. Die Lesart folgt `RuleChecker.ifType`, steht aber nur im Plan. | `SPEC-460` Nr. 5 und 6 | Slice-Plan §3 · „ohne Umwandlung `INTEGER` nach `DECIMAL`“ | ja — T „if verlangt …“ Fall „Zweige INTEGER und DECIMAL“ | Lesart ohne Spec-Stelle |
| F-5 | INFO | Die DoD von slice-308 nennt Policy und Modell allein beim Zugehörigkeitstest; `size`, `isEmpty`, `distinct` und die Literale `ENUM` und `LIST<…>` in der Bedingung eines Modells stehen nur im übernommenen Satz in §1. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice | slice-308 §2 · „in Regel und Policy dasselbe Ergebnis“ | ja — Lesen | Übernahme ohne DoD-Zeile |
| F-6 | INFO | „Berührte Spec-Stellen“ nennt `SPEC-460` Nr. 5 und 10, `SPEC-384` Nr. 4 und `SPEC-386` Nr. 4 a) nicht, obwohl T5, A2, W1 bis W5 und A5 sie umsetzen. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Ziel-Form: Slice | Slice-Plan, Kopf · „`SPEC-460` Nr. 4 und 6“ | ja — Lesen der Tags | Kopf des Plans gegen Diff |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `ModelExpressionTypes` gegen `SPEC-460` Nr. 5, 6 und `SPEC-186` Nr. 5 | geprüft, ohne Befund |
| `ExpressionValues` gegen `SPEC-460` Nr. 7, 10 und `SPEC-385` Nr. 4, 6 | geprüft, ohne Befund |
| `ModelCaseReader` gegen `SPEC-460` Nr. 4 und `SPEC-384` Nr. 4 a), d), e) (4) | geprüft, ohne Befund |
| `MutationConditionReader` gegen `SPEC-386` Nr. 4 a) | geprüft, ohne Befund |
| `ModelEvaluation`: Pseudonym als Form, `proposedProtected` unverändert | geprüft, ohne Befund |
| Offenlegung der Form in Restausdruck, Fehlermeldung, Entscheidung | geprüft, ohne Befund |
| Tags `@spec` an jedem neuen Fall | geprüft, ohne Befund |
| E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7 | geprüft, keiner |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 3 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Matrix vor den Stempeln erzeugt · Gate-Nachweis vor dem letzten Commit · Benannter
Träger noch nicht angelegt · Lesart ohne Spec-Stelle · Übernahme ohne DoD-Zeile · Kopf des Plans gegen Diff

## Verdikt

**Merge-blockierend:** nein. Die drei Liefer-Punkte sind gegen Code und Spec nachgerechnet, die Matrix des Plans
stimmt gegen die Fälle, eine Probe aus §3 und eine neue sind rot, `make stempel-check`, `make umzugsbilanz` und
`make spec-abdeckung` sind grün. F-1 erledigt eine neu erzeugte Matrix nach dem letzten Merge von `main`; F-3 legt die
Closure an, wie der Plan sagt; F-4 geht als Frage an den Architect; F-2, F-5 und F-6 brauchen keinen Eingriff.
`main` ist seit der Basis um einen Commit weiter (ein ADR-Vorschlag, nur Planung).

**E2E an der Closure:** nein — kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

**Übergabe:** an den Planner zur Closure; die Finding-Klassen gehen in §7 und von dort ins Beobachtungs-Register.
