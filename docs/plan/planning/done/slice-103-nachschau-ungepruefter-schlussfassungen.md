# Slice slice-103: Nachschau und Schließung der ungeprüften Schlussfassungen von slice-035 und slice-037

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle),
[LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel).

**Berührte Spec-Stellen:** Nachschau (gelesen): `SPEC-239` Nr. 2 d) · `PSEUDO-E2E-019` · `SPEC-506` Nr. 4, 5 ·
`SF-E2E-002` — Schließung (geändert): `SPEC-231` · `SPEC-358` Nr. 1 · `SPEC-450` Nr. 2 i), Nr. 10 (`TGT-CT-15`) ·
`SPEC-507` Nr. 4 · `SF-E2E-018` · `SPEC-135`, `SPEC-139`, `SPEC-143`, `SPEC-145`, `SPEC-147`, `SPEC-149` ·
`SPEC-239` Nr. 2 e) (1) · `SPEC-506` Nr. 3 · `ARC-043`

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-103`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02; um die Schließung der Funde des Folgeberichts erweitert
2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Ein anderer Kontext prüft die Fassungen, die mit der Closure geschlossen wurden, ohne dass ein Review sie
las, die zwei fehlenden Belege des Registers liegen vor, und die Funde des Folgeberichts (F-1 bis F-13,
`docs/reviews/2026-12-03-slice-103-nachschau-folgelauf.md`) haben je einen Ausgang mit benanntem Träger.

Befunde: Verifikation `slice-035` HIGH-1; `slice-037` V-1 und V-4; `slice-038` V-2; Nachschau und Folgebericht von
`slice-103`. Ausgang je Befund: Nachtrag in der Closure-Notiz von `wave-010-durchstich`, für die Funde des
Folgeberichts die Closure-Notiz dieses Slice.

**Vorlauf (geliefert, nicht Teil der Liefer-Punkte):** die zwei Berichte der Nachschau
(`docs/reviews/2026-12-03-slice-103-nachschau.md`, `-folgelauf.md`) zur Schlussfassung von `SPEC-239` Nr. 2 d)
(„nie `VERIFIED`“), `PSEUDO-E2E-019` und der Anwenderdoku (`slice-035`, Closure-Commit `195ab3c`) und zur Korrektur N1
bis N3 von `slice-037` ([LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c),
[LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a) und f), `SPEC-506`
Nr. 5, `SF-E2E-002`) sowie die zwei Register-Dateien (§3). Der Review der Schließung
(`docs/reviews/2026-12-03-slice-103-schliessung.md`, Funde „Schließung F-1“ bis „F-9“) ist in diesen drei Punkten und in
§6 eingearbeitet.

**Liefer-Punkte (drei)** — die Schließungen des Folgeberichts:

1. **Tag des Versuchs `runDate`** (F-1, F-2, F-5, F-6): Der Tag bleibt über die Aufrufe einer Übernahme gleich; der
   Port-Vertrag nennt, wer ihn bildet und woher die Zone kommt; Quelle und Connector rechnen in der Zeitzone der
   Installation (Wahl der Spezifikation, siehe Maßstab); Vertragsfall `TGT-CT-15` und
   Prüffall `SF-E2E-018` (9) mit Gegenprobe; der Aufbau von `SF-E2E-018` (2) ist herstellbar.
2. **Vorbehalt des Tresorausfalls** (F-3, F-12): Die sieben Familienzeilen „Zustand bereits erreicht“ führen den
   Vorbehalt von `SPEC-239` Nr. 2 d) und e); die Ausnahme in `SPEC-239` Nr. 2 e) (1) nennt die Bestimmung von
   „ausstehend“ mit.
3. **Wortlaut und Träger** (F-4, F-7, F-8 bis F-11, F-13): Die Sicht nennt e) neben c) und d); die Fehlerregel der
   festen Eigenschaften nennt `User.isPrimaryAssignment`; die übrigen Funde haben Ausgang und Träger (§6).

**Maßstab (w1-Entscheid):** Wo die Spezifikation und die Anwenderdoku sich widersprechen, entscheidet der Wortlaut des
Lastenhefts; die Anwenderdoku wird nur auf den Ist-Zustand gebracht. Die Zone der Installation
([LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität)) ist die einzige Zone des
Lastenhefts; für den Tag des Laufs sagt es nichts, die Spezifikation wählt sie, und
[ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) hat die Zone je
Mandant verworfen. Die je Mandant erfasste Zone ist der Zwischenstand bis zur Anpassung. Die Anwenderdoku nennt die
Zone der Installation und ändert sich nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Änderungen des Lastenhefts (Draft 0.93.0): Wo ein Wortlaut es braucht, steht eine Lesart-Frage an den Operator in §6,
  ohne neuen Slice.
- [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) (`Proposed`): Ihr `Schärft:`-Feld trägt `slice-120`
  (F-13); hier steht allein der Punkt dafür (§6).
- Die Lastenheft-Entscheidungen zu p) und zu den Abschwächungen (`slice-035` MEDIUM-2, `slice-037` V-3) — Operator.
- Eine weitere Nachschau der Schließung: Der Folgelauf wird nicht wiederholt; das Review dieses Slice liest die
  Änderungen der drei Punkte.
- Code: Der Slice ändert Text.

## 2. Definition of Done

- [x] Punkt 1: `runDate` hat eine Bildung (wer, aus welcher Uhr, in welcher Zone, wie lange gleich) im Port-Vertrag,
      den Vertragsfall `TGT-CT-15`, den Prüffall `SF-E2E-018` (9) mit Uhr als Fehlerinjektion, Orakel und Gegenprobe;
      `SPEC-231`, `SPEC-358` Nr. 1, `SPEC-507` Nr. 4 und `SF-E2E-018` (2) widersprechen weder einander noch
      [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität); jede Stelle mit `runDate` ist
      nach der Änderung gelesen. *Der Haken trägt den Stand, den das Review der Schließung las; die Aufbauten von
      `SF-E2E-018` (2) und (9) sind Nacharbeit zu seinen Funden F-1 und F-2 (`c948490e`) und ungelesen (§7).*
- [x] Punkt 2: Jede Familienzeile, die `VERIFIED` aus „Zustand bereits erreicht“ folgen lässt, führt den Vorbehalt oder
      verweist auf `SPEC-239` Nr. 2 d) und e); die Ausnahme in `SPEC-239` Nr. 2 e) (1) nennt Nr. 11 c) (1) und (3).
- [x] Punkt 3: `ARC-043` nennt e); `SPEC-506` Nr. 3 und `SF-E2E-018` (5) nennen `User.isPrimaryAssignment`; jeder
      Fund F-8 bis F-11 und F-13 trägt in §6 einen Ausgang mit Träger. *Die Träger von F-11 und F-13 sind Nacharbeit
      zu den Funden F-4 und F-5 des Reviews (`6dd54934`, `a6fff079`) und ungelesen (§7).*
- [x] `make gates` grün (Stand `a6fff079`, Exit 0 im Arbeitsbaum der Closure, ohne Pipe gelesen).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8). Die zwei Berichte der Nachschau liegen
      vor; das Review liest die Änderungen der Punkte 1 bis 3.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist (die Anwenderdoku nennt schon die Zone der Installation).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — `evidence/slice-037.md` in
      `BEO-ALL/empfehlung-auf-ungepruefter-annahme` (Voraussetzung „Mandant mit Employee Central“) und
      `evidence/slice-038.md` in `BEO-ALL/korrektur-erzeugt-neue-luecke` (Korrektur von
      [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) erzeugte K1 bis K4); **kein Zähler wird
      gesetzt**, er folgt aus den Dateien. Keine weitere Beobachtung angefallen ist ebenfalls eine Antwort und wird
      in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/reviews/2026-12-03-slice-103-nachschau.md` | neu | ein Bericht in zwei Teilen (Schlussfassung `slice-035`, Korrektur `slice-037`) nach `.harness/skills/reviewer.md`, eigener Kontext |
| `docs/reviews/2026-12-03-slice-103-nachschau-folgelauf.md` | neu | Folgelauf nach dem Start-Trigger (§4): Ausgang der Befunde an den Stellen von `slice-101` und `slice-102`, ihre Nacharbeit nach der Verifikation, `spec/architecture.md` |
| `docs/plan/planning/observations/BEO-ALL/` | update | zwei Dateien `evidence/`: `empfehlung-auf-ungepruefter-annahme/evidence/slice-037.md`, `korrektur-erzeugt-neue-luecke/evidence/slice-038.md` |
| `spec/specification.md` (`SPEC-231`, `SPEC-358`, `SPEC-450` Nr. 2 i) und Nr. 10, `SPEC-507` Nr. 4, `SF-E2E-018`) | update | Punkt 1: Bildung von `runDate`, Zone der Installation, `TGT-CT-15`, `SF-E2E-018` (2) und (9) |
| `spec/specification.md` (`SPEC-135`, `SPEC-139`, `SPEC-143`, `SPEC-145`, `SPEC-147`, `SPEC-149`, `SPEC-239` Nr. 2 e)) | update | Punkt 2: Vorbehalt in den sieben Familienzeilen, Lesehilfe zu „ausstehend“ |
| `spec/specification.md` (`SPEC-506` Nr. 3, `SF-E2E-018` (5)) | update | Punkt 3: Fehlerregel der festen Eigenschaften |
| `spec/architecture.md` (`ARC-043`) | update | Punkt 3: Sicht nennt e) |
| `docs/plan/planning/in-progress/roadmap.md` | update | Punkt 3: Träger mit Kennung und Trigger für I-3 (F-10), Zone der Installation im Halbsatz zu `wave-006-adapter`; Rest von F-1 und F-13 in `wave-006-adapter`, A-4 in `wave-005-iam` (Schließung F-3 bis F-5) |
| `docs/plan/planning/open/slice-131-lastenheft-aenderungen-zu-den-quelleneigenschaften-von-successfactors.md` | update | Punkt 1: O-3 nennt den Stand der Spezifikation (Zone der Installation), die Umkehr der Empfehlung, drei Punkte durchgängig (Schließung F-6, F-7) |

Nicht geändert: `docs/user/ziele-und-quellen.md` nennt die Zone der Installation und deckt sich mit der Spezifikation;
[ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) (`Proposed`, §6 zu F-13); das Lastenheft.

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-101` und `slice-102` liegen in `done/`: Dann steht die Fassung, die sie
schreiben, und der Lauf liest sie einmal.

**Vorarbeit:** Am 2026-12-02 las je ein Reviewer die Fassungen auf dem Stand von `main` vor `slice-101` und
`slice-102` (`docs/reviews/2026-12-02-slice-035-schlussfassung.md` und `-037-`). Beide Berichte sind Eingang dieser
Slices (F-2 bis F-6 und F-7 aus dem Bericht zu 035, F-1 bis F-7 aus dem Bericht zu 037). Der Lauf nach dem Start-Trigger
liest die dann geltende Fassung neu und schließt die zwei Register-Dateien; die Schließung der Funde des Folgeberichts
folgt auf Entscheid von w1.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die drei Punkte tragen mehr als einen Lauf — ein Slice je Punkt; sie ändern
  dieselbe Spezifikation und sind in einem Review zu lesen.
- `in-progress` → `open` (blockiert): Ein Bericht nennt ein HIGH, oder ein Punkt hängt an einer Antwort des Operators
  (§6) — der Slice geht nach `open/`, bis die Spezifikation es trägt.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Der Prüflauf liest die Fassung nicht unabhängig von den Slices, die sie schrieben —
  **Ausgang:** entfallen: Der Bericht entstand in einem Kontext ohne die Läufe von `slice-035`, `slice-037`,
  `slice-101` und `slice-102`; der Vorbehalt „gleiche Maschine, anderer Kontext“ (Modul 8) steht im Kopf des Berichts
  und bleibt.
- Die Schließung erzeugt eine neue Lücke (`BEO-ALL/korrektur-erzeugt-neue-luecke`: Der Wechsel der Zone von Mandant
  zu Installation und die Bildung je Übernahme berühren jede Stelle mit `runDate`) — **Ausgang:** bei Closure; das
  Review liest nach der Änderung jede Stelle (`grep` nach `runDate` und „Zeitzone des Mandanten“ in `spec/`, `docs/`).
- **F-1, Rest:** Jede neue Übernahme eines Auftrags nach Mitternacht, die auf einen schreibenden Aufruf folgt (Absturz
  oder abgelaufene Lease eines Workers, unbekannter Ausgang etwa durch Timeout, abweichender Istzustand, Wiederaufnahme
  aus `QUARANTINED`, `SPEC-119` Nr. 3), bildet den Tag neu und kann einen anderen Benutzer wählen; die Werte stehen dann
  an zwei Benutzern derselben Person. **Ausgang:** akzeptiert: Der erste Benutzer gehört zu einem inzwischen beendeten
  Verhältnis und trägt allein, was ihm der erste Aufruf schrieb; einen Tag im Auftrag zu halten verlangte ein
  persistiertes Feld in `ProvisioningOrder` und der Schemaressource, mehr als der Fall trägt. Die Spezifikation nennt
  die Folge als Grenze (`SPEC-450` Nr. 2 i)). Trigger der Neubewertung: Ein Betreiber meldet Werte an einem Benutzer
  eines beendeten Verhältnisses; Träger: Roadmap, Zeile `wave-006-adapter` (Kennung `slice-103` F-1, Rest).
- **F-2, Rest:** Den Tag bei `listAccounts` und in der Drift-Prüfung (kein Auftrag, keine Übernahme) legt die
  Spezifikation nicht fest. **Ausgang:** weiter offen, Träger Roadmap, Zeile `wave-006-adapter` (Kennung `slice-102`
  I-3, Trigger: der Slice von `open-iam-connector-successfactors` geht nach `in-progress/`, vor dem ersten Code).
- **Zone (F-5, F-6):** Die Zone der Installation
  ([LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität))
  ist die einzige Zone des Lastenhefts; für den Tag des Laufs sagt es nichts, die Spezifikation wählt sie, und
  [ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) hat die Zone je
  Mandant verworfen; die Entscheidung von `slice-102` F-6 (Zone des Mandanten, engere Lesart) ist damit gewendet.
  **Ausgang:** weiter offen als Lesart-Frage an den Operator (O-3), Träger `slice-131`, Trigger: die Antwort des
  Operators; bis dahin gilt die Zone der Installation. Akzeptiertes Negativ: Kein Fall trennt die zwei Lesarten, denn
  in einer Instanz im Zustand `READY` trägt jeder Mandant die konfigurierte Zone (`SPEC-450` Nr. 2 i)); der Aufbau mit
  abweichender erfasster Zone ist nicht herstellbar (Schließung F-1) und entfällt.
- **F-8** (die Ausnahme für `defect` hängt am Namen des Adapters): **Ausgang:** akzeptiert. Der Wortlaut trägt die
  Reichweite: [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) nennt „einen
  ausgelieferten Adapter“, und
  [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) a) liefert
  genau zwei Adapter aus; ein eigener Adapter wählt einen anderen `adapterType` (`SPEC-358` Nr. 1) und trägt die
  Ausnahme nicht.
  Offen bleibt allein eine eigene Implementierung unter dem vorbehaltenen Namen `successfactors`; für das Ziel nennt
  [LH-FA-54](../../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a) diese
  Voraussetzung ausdrücklich, für die Quelle steht sie nicht, und `SPEC-358` Nr. 1 sagt sie als Grenze („erkennt das
  Framework nicht“), ohne eine Zusage zu machen. Trigger der Neubewertung: Eine Änderung von
  [LH-FA-53](../../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) durch `slice-131`
  liest den Satz mit, oder ein Betreiber meldet einen eigenen Adapter unter dem Namen.
- **F-9** (Kopf von `slice-131`): **Ausgang:** behoben: Herkunft nennt O-1 bis O-3 und die Verifikation V-3, die
  Abgrenzung und die Rückführung sagen „drei Punkte“, der Kopf nennt `SPEC-450` und `SPEC-231` (Schließung F-6, F-7).
- **F-10** (I-3 ohne Roadmap-Zeile): **Ausgang:** behoben: Die Zeile `wave-006-adapter` führt I-3 mit Trigger (siehe
  F-2, Rest).
- **F-11** (A-4, die Strenge von `SPEC-239` Nr. 2 d) ohne Satz im Lastenheft): **Ausgang:** weiter offen; Träger:
  Roadmap, Zeile `wave-005-iam` (Kennung `slice-101` A-4); die Lesart-Frage zu
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) steht außerdem in der Closure-Notiz von
  `slice-101`; Trigger: die Antwort des Operators.
- **F-13** (Konsequenz und `Schärft:`-Feld von [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md)):
  **Ausgang:** weiter offen. Der Plan von
  [`slice-120`](../in-progress/slice-120-adr-0066-folgepflicht-und-schaerft.md)
  nennt den Punkt nicht (Stand `main`), seine DoD trägt ihn nicht; der Träger ist die Roadmap, Zeile
  `wave-006-adapter` (Kennung `slice-103` F-13), Trigger:
  [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) wird angenommen. Der Rest
  nach dem Stand von `slice-120` auf `main`: `SPEC-359` Nr. 7 a) fehlt im Feld, `SPEC-231` ist dort bewusst nicht
  aufgenommen (§3 von `slice-120`), und die Zahl „Drei Stellen“ der Konsequenz passt nicht zur Aufzählung der vier Typen
  (`IdentitySource`, `MappingCheck`, `TargetPair`, `TargetRef`). Die ADR selbst ändert dieser Slice nicht.

## 7. Closure-Notiz

**Vorbehalt:** Bau, Nachschau, Review und diese Closure liefen als Subagenten derselben Maschine (w2) in getrennten
Kontexten; kein unabhängiger Mensch hat gebaut, gelesen oder geprüft. **Review = gleiche Maschine, anderer Kontext**
([Nachschau](../../../reviews/2026-12-03-slice-103-nachschau.md),
[Folgelauf](../../../reviews/2026-12-03-slice-103-nachschau-folgelauf.md),
[Review der Schließung](../../../reviews/2026-12-03-slice-103-schliessung.md)); ein blinder Fleck des gemeinsamen
Modells kann allen Läufen entgehen. Eine Verifikation der Schließung gibt es nicht; die DoD verlangt keine.
**Die Nacharbeit nach dem Review der Schließung hat niemand nachgelesen:** die vier Commits `c948490e`
(Spezifikation: Aufbau von `SF-E2E-018` (2) und (9), Grenze der neuen Übernahme nach Mitternacht), `6dd54934` (Roadmap:
Träger für den Rest von F-1, F-13 und A-4), `ac62e976`
([slice-131](../open/slice-131-lastenheft-aenderungen-zu-den-quelleneigenschaften-von-successfactors.md):
O-3, drei Punkte, Kopf) und `a6fff079` (dieser Plan) sind auf F-1 bis F-8 und F-10 des Reviews gerichtet; weder ein
anderer Kontext noch ein Mensch hat sie gegen den Text gelesen. Die Haken zu Punkt 1 und Punkt 3 tragen den Stand des
Reviews, nicht den der Nacharbeit. **Der Zonen-Entscheid hat keinen zweiten Leser einer anderen Maschine:** Die Zone der
Installation statt der des Mandanten für `runDate` kehrt die Linie von `slice-102` F-6 (Zone des Mandanten, engere
Lesart) um; das Lastenheft sagt zum Tag des Laufs nichts, und die Wahl trägt allein die Spezifikation. Auch die
Änderungen dieser Closure (Plan §2, §7, Register) hat kein Review nachgelesen.

- **Ergebnis:** Drei Läufe prüften die Schlussfassungen von `slice-035` und `slice-037` und die Nacharbeit von
  `slice-101` und `slice-102`: die Nachschau (22 Befunde), der Folgelauf (13 Befunde, davon 2 MEDIUM) und das Review der
  Schließung von F-1 bis F-13 (0 HIGH, 4 MEDIUM, 5 LOW, 2 INFO). Alle elf Funde des Reviews sind auf `main`
  eingearbeitet (Spezifikation, Roadmap, `slice-131`, Plan). Die drei Liefer-Punkte stehen: Bildung und Zone von
  `runDate` mit `TGT-CT-15` und `SF-E2E-018` (9), der Vorbehalt in den sieben Familienzeilen, `ARC-043`/`SPEC-506`
  Nr. 3 mit den Trägern. Kein Produktcode, das Lastenheft und
  [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) sind unberührt; Durchstiche entfallen
  ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), nur Markdown). `make gates`
  fuhr die Closure im eigenen Arbeitsbaum auf dem Stand `a6fff079`: Exit 0, ohne Pipe gelesen.
- **Was hat funktioniert:** Der Schnitt in Lauf, Folgelauf und Schließung trug: Der Folgelauf fand an den Stellen, die
  `slice-101` und `slice-102` bauten, die zwei MEDIUM zu `runDate`, die Review und Verifikation dort nicht sehen
  konnten, und das Review der Schließung las jeden Fund gegen den Diff statt gegen die Meldung des Bauers (die Aussage
  zur Roadmap prüfte es gegen eine Suche über das Repo). Das Lastenheft blieb unberührt; Wo es schweigt (Tag des
  Laufs), steht eine Lesart-Frage, keine stille Entscheidung.
- **Was ging anders als geplant:**
  - Der Start-Trigger (§4) war nicht erfüllt: `slice-103` ging am 2026-12-02 nach `in-progress/`, kehrte nach `open/`
    zurück (Vorarbeit in §4) und lief erst nach `slice-101` und `slice-102` in `done/`. Der Plan sagte den Trigger
    vorab; gezogen wurde er erst im Lauf. Keine Klasse des Registers trifft (der Trigger war beobachtbar, nur nicht
    erfüllt), deshalb keine Datei.
  - Der Umfang wuchs: Aus der Nachschau zweier Schlussfassungen wurden Nachschau, Folgelauf und die Schließung von
    13 Funden in drei Liefer-Punkten; der Titel heißt jetzt „Nachschau und Schließung“.
  - **Die Schließungen erzeugten neue Lücken** (Review F-1, F-2, F-6, F-7): Der zweite Aufbau von `SF-E2E-018` (2)
    war nicht herstellbar, weil eine gescheiterte Anpassung die Instanz nie `READY` werden lässt; der Aufbau von (9)
    widersprach seinem Orakel; die Umkehr der Zone ließ in `slice-131` die Empfehlung an der Nummer hängen.
    Fehlerklassen: **Korrektur erzeugt neue Lücke** und **Aufbau nicht herstellbar** (Pflichtfall gegen eine Lage,
    die die Spezifikation nicht zulässt). Die Nacharbeit führt den Aufbau über zwei Initialisierungen und nennt, dass
    kein Fall die zwei Zonen trennt; sie ist ungelesen (Vorbehalt).
  - **Der Zonen-Entscheid kehrte die Linie von `slice-102` um:** F-6 von `slice-102` wählte die Zone des Mandanten;
    der Plan wählt die Zone der Installation, weil das Lastenheft den Tag des Laufs nicht nennt und
    [ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) die Zone je
    Mandant verworfen hat. Die Lesart-Frage geht an den Operator (O-3); bis dahin gilt die Zone der Installation.
- **Ausgang je Befund:**
  - Nachschau und Folgelauf: am Text auf `main` eingearbeitet oder mit Träger (Tabelle des Folgelaufs); A-4 und B-5
    stehen weiter offen beim Operator.
  - F-1, F-2, F-3 bis F-7, F-9, F-10, F-12 des Folgelaufs und F-1 bis F-8, F-10 des Reviews der Schließung: am Text
    eingearbeitet; F-9 und F-11 des Reviews (Verweis der Uhr, achte Familienzeile) sind in der Spezifikation behoben
    bzw. INFO ohne Befund.
  - Rest, ohne neuen Slice, mit Träger: F-1 Rest und F-13 in der Zeile `wave-006-adapter` der
    [Roadmap](../in-progress/roadmap.md), `slice-101` A-4 in der Zeile `wave-005-iam`, `slice-102` I-3 in
    `wave-006-adapter`; O-1 bis O-3 in `slice-131`; der `Schärft:`-Rest von
    [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) bei der Annahme.
- **Offen für den Operator (Lesart-Fragen, nicht entschieden):** A-4 (trägt das Negative-Kriterium von
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) das Ergebnis „nie `VERIFIED`“ bei einem Auftrag
  mit `TOKENIZED`-Attribut; Träger: Zeile `wave-005-iam`) und O-3 (Zone des Tags des Laufs, siehe oben; Träger
  [`slice-131`](../open/slice-131-lastenheft-aenderungen-zu-den-quelleneigenschaften-von-successfactors.md)). Trigger:
  die Antwort des Operators. Kein Haken der DoD verlangt sie.
- **Steering-Loop-Eintrag:** **Geschärfte Regel (gezählt, nicht verkörpert):** Ein Aufbau, den eine Schließung für
  einen Fall schreibt, wird gegen die Zustände gelesen, die die Spezifikation zulässt (`SPEC-339` Nr. 2, `SPEC-428`),
  bevor die Schließung zählt; eine Entscheidung, die eine frühere umkehrt, nennt die Umkehr an jeder Stelle, die an der
  Nummer der Option hängt (F-1, F-7). Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`. **Benannte
  Spec-Lücke:** A-4 und O-3 (oben); der Tag bei `listAccounts` und in der Drift-Prüfung (I-3) steht in der
  Roadmap.
- **Beobachtungs-Register (`../observations/`):** Die zwei Belege der Nachschau liegen
  (`BEO-ALL/empfehlung-auf-ungepruefter-annahme/evidence/slice-037.md`,
  `BEO-ALL/korrektur-erzeugt-neue-luecke/evidence/slice-038.md`). Dazu je eine Datei `evidence/slice-103.md`, kein
  Zähler gesetzt:
  - `BEO-ALL/korrektur-erzeugt-neue-luecke` (Schließung F-1, F-2, F-6, F-7)
  - `BEO-ALL/zusage-ohne-prueffall` (F-1; der Aufbau war nicht herstellbar, wie in `slice-090` und `slice-092`; eine
    neue Klasse „Aufbau nicht herstellbar“ legt diese Closure nicht an, die vorhandene trifft)
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-2)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (Folgelauf F-10, F-11; Schließung F-3, F-4, F-5)
  - `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (F-6, F-7)
  - `BEO-ALL/behauptung-ohne-bedingung-der-tragenden-stelle` (F-8, F-10; die Stellen stehen in Plan und Spezifikation)
  - `BEO-ALL/spec-commit-nach-dem-review` (die vier Commits nach dem Review, kein zweiter Leser einer anderen Maschine)
  Nicht angefallen: `trigger-nicht-beobachtbar` (der Start-Trigger war beobachtbar), `dod-vor-review-abgehakt`,
  `slice-ueber-der-grenze-der-liefer-punkte` (drei Liefer-Punkte). **Keine Klasse erreicht mit diesem Slice neu 3×:**
  die sieben vorhandenen sind verkörpert.
- **Die drei Paarungen:** (a) Anker: kein Feld `liegt in`, nichts verkörpert, leer erfüllt; (b) Folge-Slice:
  `slice-131` liegt in `open/`,
  [`slice-120`](../in-progress/slice-120-adr-0066-folgepflicht-und-schaerft.md)
  trägt den Punkt von F-13 nicht, der Träger ist die Roadmap;
  (c) Register: die sieben Verzeichnisse oben, jedes mit `evidence/slice-103.md`.
- **Folge-Slices:** keine neuen. Träger: Roadmap-Zeilen `wave-006-adapter` (`slice-103` F-1 Rest und F-13,
  `slice-102` I-3) und `wave-005-iam` (`slice-101` A-4), `slice-131` (O-1 bis O-3), `slice-120`
  ([ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md), Lauf von w3).
  **Carveouts:** keiner; kein Gate ist rot. **Validation:** nicht nötig, interne Spezifikation ohne End-Nutzer-Wert.
- **Risiken aus §6:**
  1. Der Prüflauf liest nicht unabhängig: **entfallen** mit Begründung aus §6 (anderer Kontext); der Vorbehalt
     „gleiche Maschine“ bleibt.
  2. Die Schließung erzeugt eine neue Lücke: **eingetreten** (F-1, F-2, F-6, F-7 des Reviews), im Slice behoben; die
     Nacharbeit ist ungelesen.
  3. F-1 Rest (neue Übernahme nach Mitternacht): **akzeptiert**, Träger Roadmap `wave-006-adapter`; Trigger: ein
     Betreiber meldet Werte an einem Benutzer eines beendeten Verhältnisses.
  4. F-2 Rest (Tag bei `listAccounts`, Drift-Prüfung): **weiter offen**, Träger Roadmap `wave-006-adapter`
     (`slice-102` I-3).
  5. Zone (F-5, F-6): **weiter offen**, Träger `slice-131` O-3; bis zur Antwort gilt die Zone der Installation.
  6. F-8 (Ausnahme für `defect` am Namen): **akzeptiert**, Trigger in §6.
  7. F-9, F-10: **behoben**.
  8. F-11 (A-4): **weiter offen**, Träger Roadmap `wave-005-iam`; Trigger: die Antwort des Operators.
  9. F-13: **weiter offen**, Träger Roadmap `wave-006-adapter`; Trigger:
     [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) wird angenommen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zusage-ohne-prueffall` und
`BEO-ALL/korrektur-erzeugt-neue-luecke` — beide treffen den Gegenstand; Zähler bleiben, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
