# ADR-0103: E2E an der Slice-Closure je betroffener Komposition

**Status:** Proposed

**Datum:** 2026-12-11

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0102](0102-teststufen-unit-integration-e2e.md), allein in zwei Stellen: Nr. 4 b) im Satz „Dann
laufen alle E2E-Targets auf dem Stand der Verifikation“ und in §Übergang der Punkt „Jeder andere Slice mit Code“ für
einen Diff, dessen Code allein unter `referenzanwendung/`, in umgestellten Adaptern und im Core liegt. Weil jener Punkt
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) wörtlich übernimmt, löst diese ADR für
denselben Diff auch dort „je einmal `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg`“ ab.
Alles Übrige der beiden gilt fort, darunter ADR-0102 Nr. 4 a), c) und d) und die Liste der Auslöser in Nr. 4 b).

**Bezug:**
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[`LH-FA-22`](../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
[ADR-0102](0102-teststufen-unit-integration-e2e.md),
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) — teilweise abgelöst, siehe `Supersedes`

**Schärft:** [`SPEC-054`](../../../spec/specification.md#spec-054--gate-stufen-und-exit-codes),
[`SPEC-088`](../../../spec/specification.md#spec-088--ci-stufen-make-targets-und-exit-codes) und
[`SPEC-542`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Anm. 10, Pflichtläufe, Auslöser
und Übergang). Diese ADR ändert keine Spec-Datei; die Schärfungen landen nach ihrer Annahme.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

[ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 4 b) fährt an einer Slice-Closure, deren Diff einen Auslöser
ändert (`referenzanwendung/`, die Skripte der E2E-Targets, den Rahmen), **alle** E2E-Targets. Die Spezifikation zählt
dazu jedes Target, dessen Fälle eine Komposition binden: die Läufe je Komposition und Bereich, die
Security-Negativtests, den OIDC-Check, den Smoke der Basiskomposition und den Konformitätstest. Im Übergang gilt für
jeden Slice mit Code, dessen Diff nicht allein in umgestellten Adaptern und im Core liegt,
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a): alle drei Durchstiche.

Ein Slice, der eine Datei einer Komposition ändert, zahlt damit die Läufe jeder Komposition, auch der, die er nicht
berührt. Die Welle-Closure fährt den vollen Satz auf einem frischen Klon, das Release ihn ohne Übernahme
(ADR-0102 Nr. 4 c) und d)); ein Bruch einer nicht gefahrenen Komposition fällt dort auf.

Entscheidung des Menschen (2026-12-11): An der Slice-Closure laufen nur die E2E- bzw. Durchstich-Targets der
betroffenen Komposition; den vollen Satz gibt es nur an Welle-Closure und Release. Ein Slice mit Code, der
`referenzanwendung/` nicht berührt, fährt im Übergang weiter alle drei Durchstiche, bis sein Adapter umgestellt ist.

Annahmen: Welche Komposition ein Diff betrifft, folgt aus seinen Pfaden, ohne Urteil. Heute teilen sich die
Kompositionen in `referenzanwendung/` die Hauptquellen (`src/main/`), den Quellsatz `src/durchstich/` und
`compose.yaml`; nur ein Teil der Pfade gehört genau einer Komposition (etwa `compose-keycloak.yaml` und `keycloak/`).

## Entscheidung

Wir wählen **D — eine geschlossene Tabelle Pfad → Komposition in der Spezifikation, Vorgabe „alle“**.

1. **Betroffene Komposition.** Die Spezifikation führt eine geschlossene Tabelle, die Pfade (Datei oder Verzeichnis)
   einer oder mehreren Kompositionen zuordnet, und ordnet jedem E2E- und Durchstich-Target die Kompositionen zu, die es
   fährt. Betroffen ist jede Komposition, der ein Pfad des Diffs zugeordnet ist. Ein Pfad, den die Tabelle nicht
   zuordnet, macht **alle** Kompositionen betroffen; das gilt auch für die Skripte der Targets und den Rahmen, solange
   die Tabelle sie nicht zuordnet. Dateien der Ausnahme der Slice-Closure (Doku, Markdown) zählen nicht mit.
2. **Slice-Closure, E2E (ersetzt ADR-0102 Nr. 4 b) letzter Satz):** Ändert der Diff einen Auslöser, laufen die
   E2E-Targets, die eine betroffene Komposition fahren, auf dem Stand, der nach `main` geht, nach Nr. 1 von
   [ADR-0112](0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md), nie gestempelt, Beleg Exit 0 mit Commit
   nach deren Nr. 2. Kein anderes E2E-Target ist an der Slice-Closure Pflicht.
3. **Übergang (ersetzt den Punkt „Jeder andere Slice mit Code“ für den genannten Diff):** Liegt der Code eines Diffs
   allein unter `referenzanwendung/`, in umgestellten Adaptern und im Core, laufen die Durchstich-Targets, die eine
   betroffene Komposition fahren. Jeder andere Slice mit Code fährt weiter alle drei Durchstiche nach
   [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), bis sein Adapter umgestellt ist;
   ein Diff, der beides enthält, fährt alle drei.
4. **Welle-Closure und Release** bleiben bei ADR-0102 Nr. 4 c) und d) und §Übergang: der volle Satz.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — nichts tun: alle E2E-Targets an jeder Slice-Closure mit Auslöser (ADR-0102 Nr. 4 b)) | Ein Bruch jeder Komposition fällt am Slice auf; keine Tabelle zu pflegen | Jeder Slice in `referenzanwendung/` zahlt die Läufe aller Kompositionen samt Security-, OIDC- und Konformitätsläufen; widerspricht der Entscheidung des Menschen |
| B — Auswahl nach Urteil des Implementers, die Verifikation bestätigt | Kein Pflegeaufwand, trifft im Einzelfall am genauesten | Zwei Lesarten je Closure; was gefahren wird, ist nicht nachrechenbar, und ein Streit darüber hat keinen Maßstab |
| C — Auswahl aus einer Analyse der Abhängigkeiten (Klassen, Gradle-Hülle, Compose-Referenzen) durch ein Werkzeug | Maschinell, ohne Tabelle, folgt dem Code | Neues Werkzeug mit eigener Fehlerklasse; bei geteilten Hauptquellen ergibt es fast immer „alle“, also wenig Gewinn für viel Aufwand |
| **D — geschlossene Tabelle Pfad → Komposition, unzugeordnet heißt alle (gewählt)** | Aus den Pfaden des Diffs nachrechenbar, eine Lesart; die Vorgabe „alle“ macht die Tabelle vollständig, ohne dass sie jeden Pfad nennt; ein Fehler der Tabelle kann nur zu viel fahren, wenn sie zu wenig zuordnet | Eine zu weit gefasste Zuordnung lässt eine betroffene Komposition aus; das fängt erst die Welle-Closure. Die Tabelle wächst mit den Kompositionen |
| E — an der Slice-Closure keine E2E, nur an Welle-Closure und Release | Billigste Slice-Closure | Ein Bruch der Verdrahtung durch einen Slice in `referenzanwendung/` bleibt bis zur Welle-Closure unentdeckt; widerspricht der Entscheidung, die die betroffene Komposition am Slice fährt |

## Konsequenzen

- Positiv: Ein Slice in `referenzanwendung/` zahlt nur die Läufe seiner Komposition; was Pflicht ist, folgt aus
  `git diff --name-only` und der Tabelle, ohne Urteil.
- Negativ: Ein Bruch einer nicht betroffenen Komposition, den ein Slice dennoch verursacht (falsch zugeordneter
  Pfad), fällt erst an der Welle-Closure auf. Akzeptiert, weil die Welle-Closure den vollen Satz auf frischem Klon
  fährt und das Release ihn ohne Übernahme.
- Negativ, im Übergang: Heute sind `src/main/`, `src/durchstich/` und `compose.yaml` allen Kompositionen gemeinsam;
  ein Diff dort macht alle betroffen. Der Gewinn entsteht vor allem, wenn Pfade und Targets je Komposition getrennt
  liegen.
- Folgepflicht: Die Spezifikation führt die Tabelle Pfad → Komposition und Target → Kompositionen und zieht
  Pflichtläufe, Auslöser und Übergang in `SPEC-054`, `SPEC-088` und `SPEC-542` nach, nach Annahme dieser ADR. Ein neuer
  Pfad oder ein neues Target bekommt seine Zeile mit dem Slice, der ihn anlegt; ohne Zeile gilt „alle“.

## Fitness Function (falls maschinell prüfbar)

Kein Gate. Die Auswahl ist eine Funktion der Pfade des Diffs und der Tabelle; Träger ist die Verifikation der
Slice-Closure, die die Menge aus `git diff --name-only` gegen die Tabelle nachrechnet und mit den belegten Läufen
vergleicht. Das Review hält, dass ein neuer Pfad einer einzelnen Komposition seine Zeile bekommt. Ein Werkzeug, das
die Menge ausgibt, lohnt erst, wenn die Verifikation die Auswahl bestreitet (Trigger unten).

| Tooling | Regel | Make-Target |
|---|---|---|
| Verifikation der Slice-Closure | Gefahrene E2E- bzw. Durchstich-Targets ⊇ Targets der betroffenen Kompositionen nach der Tabelle | — |
| Review | Neuer Pfad oder neues Target unter `referenzanwendung/` mit Zeile in der Tabelle, sonst „alle“ | — |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine Welle-Closure einen Bruch einer Komposition findet, den ein Slice verursacht hat, an dessen Closure diese
  Komposition nach der Tabelle nicht betroffen war (ein Fall) — dann ist die Tabelle zu eng oder Alternative A zu
  wägen;
- die Verifikation die Auswahl in einer Welle zweimal anders rechnet als der Implementer — dann ist ein Werkzeug nach
  Alternative C oder ein Target, das die Menge ausgibt, zu wägen;
- in einer Welle mehr als die Hälfte der Slice-Closures mit Auslöser alle Kompositionen fährt — dann trägt die Tabelle
  ihre Pflege nicht, und die Trennung der Pfade je Komposition ist zu wägen;
- ADR-0102 Nr. 4 c) oder d) abgelöst oder `Deprecated` wird.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-11 | Proposed | — |
| 2026-12-13 | Proposed; Nr. 2 nennt den Stand nach Nr. 1 und den Beleg nach Nr. 2 von [ADR-0112](0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) statt „auf dem Stand der Verifikation“ | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
