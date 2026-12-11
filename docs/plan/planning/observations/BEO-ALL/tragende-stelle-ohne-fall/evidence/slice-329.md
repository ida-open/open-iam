**Vorgang:** slice-329
**Fund:** Zwei Glieder blieben unter Mutation grün, obwohl §3 die Bedingung als geprobt führte: `y >= p` der
  P-256-Prüfung (F-1) und die Stellenprüfung in `toNumber` (F-2); der Zweig `insertIfAbsent` falsch blieb grün und
  ungenannt (F-4); die Sperre `ordered` wurde nicht mutiert (F-8, INFO). Nach zwei Review-Runden fand die
  Verifikation den Mandantenbezug der Aktivierungssperre ohne Fall: Sperre für alle Mandanten und Freigabe für alle
  nach Erfolg in einem blieben unter allen Fällen grün (V-1, MEDIUM). Der Schlüssel eines Zustands ist kein Glied,
  kein Vergleich und keine Grenze; die Liste der Mutationen in der DoD nannte ihn nicht.
**Quelle:** [Review](../../../../../../reviews/2026-12-11-slice-329-code.md) F-1, F-2, F-4, F-8;
  [Verifikation](../../../../../../reviews/2026-12-11-slice-329-verifikation.md) V-1;
  [zweite Verifikation](../../../../../../reviews/2026-12-11-slice-329-verifikation-r2.md) M2, M2b (Ausgang).
