# Slice slice-439: Löschen und Rechteprüfung der Engine zu den restlichen Zusagen belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md) — Test-Slice ohne eigene Untergrenze; er trägt die
DoD-Zeilen 2 und 3 von slice-334, die dessen Klassen nicht trugen.

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).

**Berührte Spec-Stellen:** `SPEC-126` · `SPEC-441` Nr. 4 c) · `SPEC-366` Nr. 1 a) · `SPEC-356` Nr. 7.

**Verantwortlich:** —

**Autor:** Claude (Planner, Closure von slice-334). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die zwei Zusagen, die die DoD von slice-334 nannte und die seine Klassen nicht trugen, haben ihre Fälle
an der Klasse, die sie trägt. Die Zuordnung des Bestandsfalls zum Vergleich pseudonymisierter Werte ist geklärt und die
fachliche Präzisierung hat einen Träger.

Herkunft: Verifikation von [slice-334](../done/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md), V-5
und
V-6.

1. **Löschen, Negative:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Negative
   (Löschen)“: Solange ein anderes Objekt auf O verweist, wird die Löschung mit eindeutiger Fehlerkennung abgelehnt, O
   und
   die Referenzierer bleiben unverändert. Die DoD von slice-334 band die Zeile an `ObjectDeletionCleanup`; die Klasse
   räumt Tresorverweise und Daten der Neuberechnung, sie prüft keine Referenzen. Den Fall trägt der Pfad, der
   `OBJECT_REFERENCED` aus dem Speicher auf die Abweisung abbildet (`ObjectComponent`, Löschen). Der Slice liest zuerst,
   welche Klasse es ist, und schreibt den Fall dorthin: Abweisung mit Fehlerkennung, O unverändert, Referenzierer
   unverändert, kein Ereignis, kein Audit der Löschung (soweit `SPEC-441` Nr. 4 c) und `SPEC-126` es sagen, nicht
   soweit das Ist es zeigt).
2. **Rechteprüfung der Neuberechnung:** `SPEC-126` und
   [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) haben an `RecalculationRightCheck` keinen
   Tag: Die 19 Fälle tragen Tag-Zeilen zu `SPEC-386` (11), `SPEC-388` (1), `SPEC-402` (2), `SPEC-440` (1) und `SPEC-441`
   (3); `SPEC-126` trägt allein ein Fall in `ObjectAttributeChecksTest`,
   [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) keiner. Der Slice liest, welche Sätze von
   `SPEC-126` die Rechteprüfung der Neuberechnung berühren (Deny-by-default, `ACCESS_DENIED`, geschützte Werte in
   Fehlermeldungen und Payloads, Mandantengrenze), und taggt die Fälle, die sie prüfen, oder schreibt die fehlenden; die
   Sätze, die sie nicht berühren, stehen als Ausnahme mit Grund in der Satztabelle.
3. **N-4 (Architect, 2026-12-14):** `SPEC-366` Nr. 1 a) verlangt den transaktionalen Guard-Aufruf mit `change`.
   `SPEC-356` Nr. 7 bestimmt die Gleichheit pseudonymisierter Werte und schützt geführte Attribute, solange eine
   Identität verknüpft ist. Die Bedeutung der vom Kern für den Guard mitgegebenen Vergleichsinformation bleibt offen.
   Das Feld `comparedPseudonymAttributes` gehört zum öffentlichen Port in `blf-api`. Der `IdentityMutationGuard`
   unterscheidet damit bei einem abweichenden geplanten Zustand eines geführten pseudonymisierten Attributs zwischen
   einem durchgeführten Vergleich und einem fehlenden Vergleichsergebnis. Diese Informationsgrenze folgt der
   Aufteilung in [ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md)
   Nr. 1 und dem Quellschutz aus
   [ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md).
   [slice-434](slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) §1 Nr. 18 trägt die
   fachliche Präzisierung des Portvertrags und deren späteren Beleg. Slice 439 entfernt die unbelegte Zuordnung zu
   `SPEC-356` Nr. 7 aus dem KDoc. Der ausführbare Feldtest bleibt als technische Regression erhalten.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung des Portvertrags und der daran gebundene fachliche Nachweis zu Nr. 3 liegen bei
  [slice-434](slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) §1 Nr. 18.
- Keine Änderung von `src/main` — ein Fall zu Nr. 1 oder Nr. 2, der gegen die Spezifikation rot wird, bekommt einen
  Träger.
- Keine Fälle der Mandantenkennung
  ([slice-438](../done/slice-438-mandantenkennung-der-aufrufe-der-engine-belegen.md)) und der
  Reihenfolgen
  ([slice-437](slice-437-reihenfolgen-und-schritte-der-objektpfade-der-engine-auf-die-spezifikation-stellen.md))
  — andere Klassen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Löschen: Satztabelle der Kriterien von
      [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)
      zum Löschen (Boundary, Negative) mit Zelle und Fall; ein Fall
      [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Negative für „referenziert“
      in der
      Klasse, die `OBJECT_REFERENCED` abbildet; der Fall wird unter der Mutation „Löschung trotz Referenz zugelassen“
      und „Referenzierer verändert“ rot.
- [ ] Rechte: Satztabelle von `SPEC-126` (jeder Satz: Zelle mit Fall an `RecalculationRightCheck` oder Ausnahme mit
      Grund) und von [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation); jeder Fall, der einen
      Satz prüft, trägt `@spec` mit der Stelle, deren Nummer gegen den Wortlaut gelesen ist; keine Zelle ohne Fall
      steht als gedeckt.
- [ ] N-4: Der Bestandsfall führt die ausführbare Prüfung des Guard-Arguments weiter. Sein KDoc beschreibt diese
      Prüfung. Die unbelegte Tag-Zuordnung ist entfernt und in §3 mit Grund und Träger erfasst. Der fachliche Nachweis
      nach Präzisierung des Vertrags steht in der DoD von
      [slice-434](slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) (§1 Nr. 18).
- [ ] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur `blf/core/blf-engine/src/test/` und
      `stempel/`, dazu die Matrix `docs/developer/spec-abdeckung.md`; `src/main` bleibt unberührt; die Fälle der Zeilen
      1 und 2 prüfen die Zusage, nicht das Ist.
- [ ] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/test/` (Test des Löschpfads in `ObjectComponent`) | update | Fall [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Negative für das Löschen mit Referenz |
| `blf/core/blf-engine/src/test/` (`RecalculationRightCheckTest`, `ObjectAttributeChecksTest`) | update | `@spec` `SPEC-126` und [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), fehlende Fälle |
| `blf/core/blf-engine/src/test/` (`ObjectMutationCommandRightsTest`) | Update des KDoc bei N-4 | Technische Prüfung präzise beschreiben und unbelegte Zuordnung entfernen |
| `docs/developer/spec-abdeckung.md` | update | Matrix nach `make spec-abdeckung` |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Dateien des Gegenstands** — gemessen am Stand von `main` (`3715130c8`, 2026-12-13) mit `git ls-files` über die vier
Testdateien, die §3 nennt oder aus dem Ziel folgen (`RecalculationRightCheckTest.kt`, `ObjectAttributeChecksTest.kt`,
`ObjectMutationCommandRightsTest.kt`, `ObjectComponentTest.kt`) (`.kt` und `.java`); Fälle sind die Zeilen mit `@Test`,
`@TestFactory`, `@ParameterizedTest` oder `@RepeatedTest` am Zeilenanfang, Kennungen die `LH-`, `SPEC-` und
Katalog-Kennungen im Text der Datei. Summe: 4 Dateien mit Fall (78 Fälle), davon 3 mit `@spec` (45 Fälle), 0 mit Kennung
im Kommentar (0) und 1 ohne Kennung (33); keine Hilfsdatei ohne Fall. Der Lauf misst am Start neu (Schritt 12 von
`implement-slice.md`); weicht die Messung ab, gilt sie, und §1 und die DoD ziehen im selben Commit nach.

Bestand zu Nr. 1 des Ziels: Der Fall `eine Verletzung OBJECT_REFERENCED beim Loeschen der Objektzeile ist
OBJECT_REFERENCED` in `ObjectMutationCommandRightsTest` trägt `SPEC-441` Nr. 4 c) und prüft Fehlerkennung und dass die
Objektzeile bleibt; Referenzierer, Ereignis und Audit der Löschung prüft er nicht, und kein Fall dieser Dateien trägt
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Negative.

| Datei | Fälle | `@spec`-Zeilen | Kennungen im Kommentar | erwartete Festlegungen |
|---|---|---|---|---|
| `RecalculationRightCheckTest.kt` | 19 | 18 | SPEC-386 SPEC-388 SPEC-402 SPEC-440 SPEC-441 | `SPEC-126`, [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) (Satztabelle am Start); heute `SPEC-386`, `SPEC-388`, `SPEC-402`, `SPEC-440`, `SPEC-441` |
| `ObjectAttributeChecksTest.kt` | 4 | 6 | SPEC-126 SPEC-385 SPEC-440 | `SPEC-126` (ein Tag vorhanden); Rest am Start zu messen |
| `ObjectMutationCommandRightsTest.kt` | 22 | 5 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) SPEC-041 SPEC-356 SPEC-366 SPEC-386 SPEC-440 SPEC-441 SPEC-442 | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Negative (Löschen); ein Fall zu `OBJECT_REFERENCED` trägt `SPEC-441` Nr. 4 c). N-4 bleibt gemäß der Zuordnung unter der Tabelle ohne Tag. |
| `ObjectComponentTest.kt` | 33 | 0 | — | Klasse für den Fall zu Nr. 1 des Ziels am Start zu bestimmen (`git grep -n OBJECT_REFERENCED`) |

**Tag-Zuordnung N-4:** `ObjectMutationCommandRightsTest` „eine Aktualisierung mit Relationen gibt die verglichenen
Pseudonyme an den Guard“ prüft den Inhalt der Map für einen verglichenen Wert und für eine Änderung eines anderen
Attributs. `SPEC-356` Nr. 7 beschreibt den Quellschutz für verknüpfte Identitäten. Der Bestandsfall nutzt ein Objekt
vom Typ `note` mit einem Guard-Double. `SPEC-366` Nr. 1 a) bestimmt den Aufruf und die Wirkung eines ablehnenden Guards.
Der Wortlaut lässt die Vergleichsinformation im Argument offen. Daher hat die reine Feldprüfung gemäß
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5 keine belegte Kennung.
KDoc und Matrix folgen dieser Zuordnung. Name, Quellsatz, Aufbau und beide Assertions des Falls bleiben erhalten.
Der spätere fachliche Nachweis liegt bei
[slice-434](slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) §1 Nr. 18.

**Vor dem ersten Fall:** (1) Der Implementer liest `SPEC-126` Satz für Satz und
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Boundary und Negative des
Löschens und legt die Satztabelle an (Satz, Klasse, Fall oder Ausnahme mit Grund). (2) Er sucht für Nr. 1 die Klasse
mit `OBJECT_REFERENCED` (`git grep -n OBJECT_REFERENCED blf/core/blf-engine/src/main/`) und nennt sie. (3) Er hält den
Befund N-4 beim Abgleich der Tag-Zuordnung fest. Erst dann Fälle.

**Zustandsraum Löschen:** Referenzen auf O (keine · eine · mehrere · die letzte entfernt) gegen Ausgang (gelingt ·
abgelehnt mit Fehlerkennung); Referenzierer und O nach der Ablehnung (unverändert). Die Zelle „die letzte entfernt“ ist
die Boundary (Löschen) aus dem Lastenheft und hat in slice-334 vier Fälle.

**Mutationsläufe (geplant, vor dem Review nach dem letzten Fall):** Jede Mutation einzeln, in einem Wegwerfbaum des
committeten Stands neben dem Repo (`AGENTS.md` §6), Sensor `:blf-engine:test` über `make test`-Wege des Moduls; bleibt
sie dort grün, läuft zusätzlich `:blf-testing:test`, und der Fall gehört dann in `blf-engine`, nicht dorthin
verschoben. Jeder Lauf unter `systemd-run --user --scope -q -p MemoryMax=8G` mit `timeout`, nach `free -g` und
`pgrep -ax make`, nie neben einem fremden `make`. Die Tabelle aus Stelle, Mutation und rotem Fall steht in §3; eine
Mutation, die grün bleibt, bekommt einen Fall oder steht in §7 als benannte Grenze mit Träger.

Erste Mutationen, geplant: Löschung trotz Referenz zugelassen (`OBJECT_REFERENCED` nicht abgewiesen); Referenzierer
nach der Ablehnung verändert; in `RecalculationRightCheck` die Entscheidung `DENY` als Erlaubnis gelesen (Deny-by-
default gebrochen); ein geschützter Wert in der Fehlermeldung; die Prüfung im Mandanten eines anderen Auftrags (die
Mandanten-Mutationen selbst trägt slice-438).


## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`open` → `next` → `in-progress`):
[slice-334](../done/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md)
liegt in `done/` und ist auf `main` gemergt. Die Entscheidung zu N-4 steht in §1 Nr. 3 und der Präzisierungsauftrag in
[slice-434](slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) §1 Nr. 18.
Die Closure von
[slice-437](slice-437-reihenfolgen-und-schritte-der-objektpfade-der-engine-auf-die-spezifikation-stellen.md)
liegt nach der [Engine-Folge in Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten) auf `main`. Die
Testdateien von `blf-engine` sind frei von laufenden Änderungen in großem Umfang.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Satztabelle von `SPEC-126` hat mehr Zellen mit Fall, als ein Lauf mit
  Mutationen belegt; dann trennt der Planner die Rechteprüfung vom Löschen.
- `in-progress` → `open` (blockiert): Ein Satz von `SPEC-126` verlangt eine Reaktion, die der Code nicht zeigt; dann
  trägt ein eigener Slice mit Spezifikationsstelle die Korrektur.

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

- Die Klasse mit `OBJECT_REFERENCED` ist nicht `ObjectComponent`, und der Fall braucht einen Aufbau, den keine
  Testklasse
  hat. — **Ausgang:** weiter offen, bis der Lauf es zeigt; ein Aufbau über Sichtbarkeit oder Konstruktor hinaus geht
  zurück zur Zerlegung.
- Eine falsche Tag-Zuordnung zu N-4 zählt in der Matrix als fachlicher Beleg. Bei der Closure belegen der erzeugte
  Bericht und die unveränderte ausführbare Prüfung die Korrektur. §7 nennt den offenen fachlichen Nachweis mit
  [slice-434](slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) §1 Nr. 18 als Träger.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen von
`blf-engine`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer:
`BEO-ALL/spec-zeile-sagt-mehr-als-ihre-tragende-stelle`, `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jede
Zeile der DoD nennt, was die Klasse trägt, nicht was der Titel des Slice sagt.

Alle berührten Sub-Areas GF.
