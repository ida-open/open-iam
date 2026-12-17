# MR-006 — Change Requests zum Lastenheft im Repository

Regeln dieser Datei: Baseline-Regelwerk `grundlagen-harness-dateien.md` §harness/conventions.md als
Konventionsspeicher.

- **Datum:** 2026-12-12
- **Geltungsbereich:** `docs/plan/cr/`, je Change Request eine Datei `CR-<titel>.md`
- **Ersetzt-Baseline-Regel:** [`grundlagen-source-precedence.md`
  §Spec-Stratifizierung](../../.harness/baseline/v7.0.0/regelwerk/grundlagen-source-precedence.md#spec-stratifizierung)
- **Adaption:** Ein vorgeschlagener oder schwebender Change Request zum Lastenheft liegt als Datei unter
  `docs/plan/cr/`. Auftraggeber- und Entwickler-Rolle fallen hier zusammen; der Mensch schreibt den Antrag. Die Datei
  ist ein Antrag, keine Quelle: Sie steht in keinem Rang der Source Precedence, und keine Spec-Datei, kein Plan und
  keine ADR leitet aus ihr eine Zusage ab. Erst ein angenommener Antrag ändert in einem eigenen Commit allein das
  Lastenheft; dessen Historie nennt den Antrag in der Spalte „Verweis“ mit seinem Titel als Text, ohne Link und ohne
  Pfad, weil die Spec nicht nach `docs/` verweist. Eine `CR-*`-Kennung gibt es nicht, die Datei heißt nach ihrem Titel.
  Ein abgelehnter Antrag bleibt mit seinem Status in der Datei stehen.
- **Begründung:** Der Antrag ist länger als ein Ticket, wird im Repo überarbeitet und reviewt, und ein Vorgang
  außerhalb des Repositorys überdauert die Sitzung nicht. Die Baseline lässt schwebende Change Requests außerhalb des
  Repositorys leben und kennt für sie keinen Ort.
- **Auflösungs-Trigger:** Der Vorgang der Change Requests bekommt einen Ort außerhalb des Repositorys (Ticketsystem),
  oder die Baseline legt einen Ort im Repository fest.
