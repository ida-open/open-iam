# MR-001 — Belege der ADRs im Repository

- **Datum:** 2026-11-23
- **Geltungsbereich:** `docs/plan/adr/belege/` und der Abschnitt „Belege“ jeder ADR, die eine Probe nennt
- **Ersetzt-Baseline-Regel:** [`grundlagen-harness-dateien.md`
  §Verzeichniskonvention](../../.harness/baseline/v7.0.0/regelwerk/grundlagen-harness-dateien.md#verzeichniskonvention)
- **Adaption:** Unter `docs/plan/adr/` liegt zusätzlich `belege/<NNNN>/`, je ADR ein Verzeichnis mit den Proben, auf
  die sie sich stützt: Skripte, Eingaben, Protokolle, die Ausgaben, die ein Text beim Namen nennt (bei einer
  Abfrage im Netz das Skript und die Ausgabe mit Abrufdatum), die Messberichte dazu und ein `README.md`, das jede
  Probe dem Image (Tag und Digest) und ihrem Unterverzeichnis zuordnet; wo ein Aufruf nicht beiliegt, sagt das
  `README.md` es. Die ADR verweist darauf. Die Ablage enthält keine Zugangsdaten, und kein Gate führt ihre Skripte
  aus. Die Regeln der Ablage stehen in
  [`docs/plan/adr/belege/README.md`](../../docs/plan/adr/belege/README.md).
- **Begründung:** Eine ADR, die das Verhalten eines Fremdwerkzeugs behauptet, nennt Image und Ablageort der Probe.
  Eine Ablage außerhalb des Repositorys überdauert den Lauf nicht, und der Verweis der ADR löst dann nicht mehr auf.
  Die Verzeichniskonvention der Baseline kennt für solche Rohdaten keinen Ort.
- **Auflösungs-Trigger:** Die Baseline legt einen Ort für die Belege einer ADR fest.
