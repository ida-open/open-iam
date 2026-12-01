# Eine Commit-Nachricht nennt eine Struktur-ID der Spezifikation oder der Sicht

**Sub-Area:** `*`

Eine Commit-Nachricht nennt `SPEC-*` oder `ARC-*`, obwohl `AGENTS.md` §5 Regel 1 dort nur Anforderungs-IDs und
ADR-Nummern vorsieht; der `commit-msg`-Hook verlangt nur, dass eine Kennung da ist, und nimmt die Nachricht an. Die
Regel hält allein das Review, nachdem der Commit auf `main` liegt.
