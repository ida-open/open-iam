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

- [ ] Punkt 1: `runDate` hat eine Bildung (wer, aus welcher Uhr, in welcher Zone, wie lange gleich) im Port-Vertrag,
      den Vertragsfall `TGT-CT-15`, den Prüffall `SF-E2E-018` (9) mit Uhr als Fehlerinjektion, Orakel und Gegenprobe;
      `SPEC-231`, `SPEC-358` Nr. 1, `SPEC-507` Nr. 4 und `SF-E2E-018` (2) widersprechen weder einander noch
      [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität); jede Stelle mit `runDate` ist
      nach der Änderung gelesen.
- [ ] Punkt 2: Jede Familienzeile, die `VERIFIED` aus „Zustand bereits erreicht“ folgen lässt, führt den Vorbehalt oder
      verweist auf `SPEC-239` Nr. 2 d) und e); die Ausnahme in `SPEC-239` Nr. 2 e) (1) nennt Nr. 11 c) (1) und (3).
- [ ] Punkt 3: `ARC-043` nennt e); `SPEC-506` Nr. 3 und `SF-E2E-018` (5) nennen `User.isPrimaryAssignment`; jeder
      Fund F-8 bis F-11 und F-13 trägt in §6 einen Ausgang mit Träger.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8). Die zwei Berichte der Nachschau liegen
      vor; das Review liest die Änderungen der Punkte 1 bis 3.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist (die Anwenderdoku nennt schon die Zone der Installation).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — `evidence/slice-037.md` in
      `BEO-ALL/empfehlung-auf-ungepruefter-annahme` (Voraussetzung „Mandant mit Employee Central“) und
      `evidence/slice-038.md` in `BEO-ALL/korrektur-erzeugt-neue-luecke` (Korrektur von
      [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) erzeugte K1 bis K4); **kein Zähler wird
      gesetzt**, er folgt aus den Dateien. Keine weitere Beobachtung angefallen ist ebenfalls eine Antwort und wird
      in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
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
  **Ausgang:** weiter offen. Der Plan von [`slice-120`](slice-120-adr-0066-folgepflicht-und-schaerft.md) nennt den Punkt
  nicht (Stand `main`), seine DoD trägt ihn nicht; der Träger ist die Roadmap, Zeile `wave-006-adapter` (Kennung
  `slice-103` F-13), Trigger: [ADR-0066](../../adr/0066-sap-successfactors-quelle-und-ziel.md) wird angenommen. Der Rest
  nach dem Stand von `slice-120` auf `main`: `SPEC-359` Nr. 7 a) fehlt im Feld, `SPEC-231` ist dort bewusst nicht
  aufgenommen (§3 von `slice-120`), und die Zahl „Drei Stellen“ der Konsequenz passt nicht zur Aufzählung der vier Typen
  (`IdentitySource`, `MappingCheck`, `TargetPair`, `TargetRef`). Die ADR selbst ändert dieser Slice nicht.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zusage-ohne-prueffall` und
`BEO-ALL/korrektur-erzeugt-neue-luecke` — beide treffen den Gegenstand; Zähler bleiben, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
