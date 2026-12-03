# Review-Report: slice-105 — 2026-12-03 — Zweitlesen des Nachtrags

**Review-Art:** Dokumente (gegen Plan, Entscheidungen und Hard Rules); kein Produktcode im Diff. Die DoD ist nicht
geprüft; das ist die Frage der Verifikation.

**Vorbehalt:** Zweiter Leser einer anderen Maschine als der Bauer (Bauer `w2`, Leser `w3`-Subagent in frischem Kontext);
kein Umbau, nur Befunde. Keine Einschätzung des Bauers ist ungeprüft übernommen; jede Aussage unten ist gegen den
Wortlaut von `spec/lastenheft.md`, `spec/specification.md` und `spec/architecture.md` im Stand `origin/main` `1f26121a`
gelesen. Gefahren: `make docs-check-host` im Wegwerfbaum: 1164 Dateien, 0 Befunde. Kein `make gates`, kein Docker.

**Gegenstand:** die drei Commits „slice-105 Nachtrag:“ — `482c333a` (Spezifikation), `19345034` (Sicht), `1f26121a`
(Roadmap) —, die die Befunde F-1 bis F-10 aus `2026-12-03-slice-105-zweitlesen.md` einarbeiten. Alle drei liegen auf
`origin/main`. `slice-105` ist `done/` und eingefroren; Ziele sind Spezifikation und Sicht, nicht der Plan.

**Skill:** `.harness/skills/reviewer.md` Version 9 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Eingangs-Kontext:**

- Bericht `2026-12-03-slice-105-zweitlesen.md` (F-1 bis F-10), je Befund seine Stelle gelesen
- [`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung) (Boundary Drift, Boundary Fremdbestand,
  Negative Verwaltungsrechte),
  [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [`LH-FA-46`](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)
- `SPEC-119` Nr. 3, `SPEC-123` g), `SPEC-128`, `SPEC-131`, `SPEC-138` Nr. 6, `SPEC-140` c), `SPEC-165`, `SPEC-182`,
  `SPEC-183`, `SPEC-220` Nr. 6 c), `SPEC-450` Nr. 2 f), g) und Nr. 8, `SPEC-483` Nr. 6, `SPEC-486`, `SPEC-531`;
  `PROV-E2E-003`, `-006`, `-007`, `-016`, `-018`, `KC-E2E` zu Verwaltungsrechten (Anm. 6), `SF-E2E-016`
- `spec/architecture.md` (Use-Case Drift-Prüfung, Entscheidung über Aufträge), `AGENTS.md` §3.4, §3.7

---

## Je Befund des ersten Zweitlesens

| Befund | Stand nach dem Nachtrag |
|---|---|
| F-1 | `REPORT_ONLY` ist gelöst (ein Ereignis, `PROV-E2E-006` und `SF-E2E-016` verneinen das zweite); der neue Satz „nie daneben `DRIFT_REPORTED`“ schafft einen Widerspruch, siehe N-1 bis N-3 |
| F-2 | Verhalten gelöst (Vollinventar je Ziel und Abbildung, für kein Paar ein Ereignis); das Wort „Paar“ trägt weiter zwei Bedeutungen, siehe N-7 |
| F-3 | gelöst: Berechtigung vor Bedingung in `SPEC-483` Nr. 6 f), `SPEC-119` Nr. 3 b) und Sicht gleich; Mermaid balanciert (11 Blöcke gegen 11 `end`, kein Semikolon); Rest in N-8 |
| F-4 | gelöst: `PROV-E2E-016` führt im Aufbau einen Principal ohne zugeordnete Identität mit allen Berechtigungen |
| F-5 | teilweise: keine neue Anforderung ohne Stütze, kein Widerspruch zu `SPEC-486` und `SPEC-165`; Lücken in N-4, N-5, N-6 |
| F-6 | teilweise: „nicht gelesen“ ist aus dem Orakel genommen, das neue „nennt sie“ hat keinen Messweg, siehe N-9 |
| F-7 | gelöst: Roadmap trägt Lesart 3, die Bestätigung der Lesarten 1 bis 7 und die Antwortstelle (Spezifikation oder Lastenheft) |
| F-8 | fast gelöst: vier der fünf Stellen angeglichen, ein Rest in N-10 |
| F-9 | gelöst: „liest die Prüfung nicht und meldet es nicht“ |
| F-10 | nicht berührt (Plan eingefroren), siehe N-11 |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | HIGH | `SPEC-123` g) sagt „je Abweichung eines verwalteten Zielobjekts in jeder Ausprägung … genau ein Ereignis `DRIFT_DETECTED`, nie daneben `DRIFT_REPORTED`“. `SPEC-450` Nr. 2 f) lässt für ein verwaltetes Konto mit Verwaltungsrechten `DRIFT_REPORTED` „bei jeder `DRIFT_POLICY`“ und „daneben“ `DRIFT_DETECTED` zu, `SPEC-450` Nr. 2 g) (3) meldet das verschwundene verwaltete Konto als `DRIFT_REPORTED` und lässt bei `RECONCILE_MANAGED` die Drift-Policy gelten, und die Anm. 6 der Keycloak-Fälle erwartet „`DRIFT_REPORTED` und `DRIFT_DETECTED`“ für dasselbe Konto. Eine Umsetzung nach `SPEC-123` g) unterdrückt bei einem wieder aktivierten Konto mit Verwaltungsrechten die Meldung `ADMINISTRATIVE_RIGHTS` (Audit lückenhaft an einem Sicherheitssignal), eine nach `SPEC-450` schreibt beide; der Keycloak-Fall wird für die erste rot. Die schonende Lesart („für dieselbe Abweichung“) steht nicht im Wortlaut. | [`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung) „Negative (Verwaltungsrechte)“ und „Boundary (Drift)“, [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) (Audit) | `spec/specification.md` · „nie daneben `DRIFT_REPORTED`“ (`SPEC-123` g)) gegen „Daneben misst sie Abweichungen eines solchen Kontos vom\n     Sollzustand“ (`SPEC-450` Nr. 2 f)) | ja (ein Fall mit wieder aktiviertem Konto mit Verwaltungsrechten unter `REPORT_ONLY` und `RECONCILE_MANAGED` würde es belegen) | Absoluter Ausschluss zweier Ereignisse widerspricht Fällen, die beide verlangen |
| N-2 | MEDIUM | `SPEC-123` g) sagt, `DRIFT_REPORTED` „meldet allein die drei Werte von `finding`“, und führt darunter vier (`OUTSIDE_MAPPING`, `ACCOUNT_MISSING`, `ADMINISTRATIVE_RIGHTS`, `ACCOUNT_REPLACED`). Wörtlich gelesen fällt `ACCOUNT_REPLACED`, das die Transaktion der Ersetzung erfasst (`SPEC-253` Nr. 10 c)), aus der Zuteilung; „allein“ stützt diese Lesart. | [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) (Audit) | `spec/specification.md` · „meldet allein die drei\n  Werte von `finding`“ | nein | Zahl im Satz weicht von der Aufzählung ab |
| N-3 | MEDIUM | Die Einheit „Abweichung“ ist offen: `SPEC-123` g) zählt „je Abweichung … genau ein Ereignis“, die Sicht „für ein verwaltetes Zielobjekt mit Abweichung … das eine Ereignis“. `PROV-E2E-006` ändert ein Attribut **und** entzieht eine Zuordnung und sagt unter `REPORT_ONLY` „je Abweichung genau ein Ereignis“, ohne die Zahl zu nennen; der Zweig `RECONCILE_MANAGED` des Orakels verneint ein zweites Ereignis nicht. Ein Verwalter sieht je Objekt eine, je Änderung zwei Zeilen im Audit. | [`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung) „Boundary (Drift)“ | `spec/specification.md` · „(je Abweichung genau ein Ereignis)“ (`PROV-E2E-006`) und `spec/architecture.md` · „das eine Ereignis `DRIFT_DETECTED`“ | ja (Pflichtfall mit Zahl des Orakels) | Zähleinheit eines Audit-Ereignisses nicht festgelegt |
| N-4 | MEDIUM | `SPEC-450` Nr. 8 trägt „bleibt fällig und liest beim nächsten Aufruf erneut“ nicht mehr; `PROV-E2E-006` („der nächste Aufruf liest erneut (SPEC-450 Nr. 8)“), die Sicht („die Prüfung liest beim nächsten Aufruf erneut“) und `docs/user/ziele-und-quellen.md` sagen es weiter, und der Abstand `DRIFT_CHECK_INTERVAL` (`SPEC-183`) hat sein Messmaß offen. Das Orakel und die Sicht nennen ein Verhalten, das die zitierte Stelle nicht mehr hat; wie `more` bei einem nicht ausgeführten Aufruf steht („folgt `SPEC-486` Nr. 1“), bestimmt die Spezifikation nicht. | [`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung) „Boundary (Drift)“; Skill §Klassifikation MEDIUM (Kommentar sagt mehr als die Stelle, hier Orakel und Sicht) | `spec/specification.md` · „der nächste Aufruf liest erneut (SPEC-450 Nr. 8)“ (`PROV-E2E-006`) | ja | Orakel und Sicht sagen mehr als die zitierte Festlegung |
| N-5 | MEDIUM | Das Signal bei einem Lesefehler ist „im Span und im Logeintrag des Aufrufs (SPEC-131, SPEC-128)“, und `PROV-E2E-006` verlangt, dass „Span und Logeintrag den Fehler tragen“. `SPEC-131` legt Spans „je Command und je Worker-Auftrag“ fest, `SPEC-128` nennt `result` ohne Wertemenge, und der Aufruf endet „ohne Fehlercode“, also als Erfolg des Ports; welches Feld mit welchem Wert den Fehler trägt, steht nirgends. Zwei Umsetzungen schreiben `result` gleich wie bei einer ausgeführten Prüfung, und ein dauerhafter Lesefehler bleibt im Betrieb unsichtbar (der Ausgang von F-5). | [`LH-QA-03`](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz); Skill §Spec-Review Prüffrage 4 | `spec/specification.md` · „Das Scheitern steht im Span und im Logeintrag des Aufrufs“ (`SPEC-450` Nr. 8) | nein (kein Fall kann Feld und Wert prüfen) | Signal ohne festgelegtes Feld und Wert |
| N-6 | MEDIUM | `SPEC-450` Nr. 8 schließt mit „sie führt keinen Zähler und keine Frist ein, bis ein Slice mit Code für `DRIFT_CHECK` sie braucht“. Eine Spezifikation nennt damit einen Slice (umschrieben, ohne Kennung, das Doku-Gate sieht es nicht) und einen Planungsstand statt des Zielbilds; die Frage und ihr Trigger gehören in die Roadmap, wo beides schon steht (`AGENTS.md` §3.4; Skill: Decken-Regel, auch umschriebene Nennung, und Stand statt Zielbild). Als HIGH nur dann, wenn man „ein Slice“ als Nennung eines konkreten Slice liest; es ist die Klasse, nicht eine Kennung. | Skill §Spec-Review Klassifikation MEDIUM (Stand statt Zielbild), HIGH-Anker Decken-Regel | `spec/specification.md` · „bis ein Slice mit Code für `DRIFT_CHECK` sie\n   braucht“ | nein | Planungsbezug in der Spezifikation (umschrieben) |
| N-7 | LOW | „Paar“ trägt weiter zwei Bedeutungen: `SPEC-531` Nr. 1 („die Prüfung eines Paars aus Ziel und Abbildung“) gegen `SPEC-450` Nr. 8, `PROV-E2E-006` und Sicht („je Paar mit verifiziertem Auftrag“, „zehn verwalteten Paaren“, „für kein Paar“; Paar aus Quellobjekt und Ziel). Das Verhalten ist durch „Vollinventar je Ziel und Abbildung“ eindeutig; die Wortwahl nicht. | Maintainability (Bezeichner) | `spec/specification.md` · „auch\n   nicht für ein Paar, dessen `readState` gelang“ (`SPEC-450` Nr. 8) | nein | Ein Wort, zwei Gegenstände |
| N-8 | LOW | Der neue erste Satz von `SPEC-483` Nr. 6 f) („gilt erst nach der Berechtigung“) hat keinen Fall: `PROV-E2E-016` hat einen Principal ohne Identität **mit allen** Berechtigungen, und ein Principal ohne Berechtigung und ohne Identität (`ACCESS_DENIED`) steht in keinem Pflichtfall. Die Sicht ordnet außerdem die Bedingung vor `FOUR_EYES_VIOLATION`; `SPEC-483` Nr. 6 d) und f) nennen diese Reihenfolge nicht. | Skill §Spec-Review Prüffrage 4 | `spec/specification.md` · „gilt erst nach der Berechtigung“ (`SPEC-483` Nr. 6 f)) | ja | Festlegung der Reihenfolge ohne Pflichtfall |
| N-9 | LOW | `PROV-E2E-007` sagt, bei der fremden Gruppe als Objekt „nennt“ kein `DRIFT_REPORTED` sie. `DRIFT_REPORTED` trägt keine Objektkennung dafür, und `count` ist im Orakel nicht beziffert; die drei fremden Zuordnungen (Realm-Rolle, Rolle, Gruppe) und die fremde Gruppe als Objekt sind im Aufbau nicht als verschiedene Gruppen benannt. Die Zusage „liest die Prüfung nicht“ (`SPEC-138` Nr. 6, `SPEC-450` Nr. 8, Sicht) hat weiter keinen Messweg. | Skill §Spec-Review Prüffrage 4; `AGENTS.md` §3.7 | `spec/specification.md` · „kein `DRIFT_REPORTED` nennt sie“ (`PROV-E2E-007`) | nein | Orakel sagt mehr als der Messweg |
| N-10 | INFO | Reste der allgemeinen Sätze (F-8): in `SPEC-138` „die Reconciliation meldet nicht verwaltete Zielobjekte nur (`DRIFT_REPORTED`, Nr. 6)“, in `docs/user/ziele-und-quellen.md` „`OUTSIDE_MAPPING` … Objekte oder Zuordnungen außerhalb der Abbildung“ sowie „Scheitert das Lesen des Ziels, entsteht nichts“ ohne das Signal. Die Zeile der Anwenderdoku zählt `ACCOUNT_REPLACED` nicht auf (Bestand vor dem Nachtrag). | Maintainability | `spec/specification.md` · „die Reconciliation meldet nicht verwaltete Zielobjekte nur“ | nein | Allgemeiner Satz neben enger Grenze |
| N-11 | INFO | F-10 („`w1` hat zugestimmt“ ohne Artefakt) bleibt: Der Plan ist eingefroren, die Roadmap führt die Bestätigung der Lesarten als offene Frage an den Operator, also ohne die Zustimmung zu stützen. Kein Befund am Nachtrag. | Rollen-Trennung, Modul 8 | Plan `slice-105` · „`w1` hat\n     zugestimmt“ | nein | Zustimmung ohne Artefakt |

## Anzahl

HIGH 1 (N-1) · MEDIUM 5 (N-2 bis N-6) · LOW 3 (N-7 bis N-9) · INFO 2 (N-10, N-11).

## Negativbefunde

Gesucht und nicht gefunden:

- Spec-Straten: keine ADR-, Wellen-, Slice-Kennung und kein Commit-Hash in den hinzugefügten Zeilen von
  `spec/specification.md` und `spec/architecture.md` (die einzige umschriebene Nennung steht in N-6); die Historie-Zeile
  ist zweizellig mit Datum und nennt nichts außerhalb der Straten; `spec/lastenheft.md` ist in keinem der drei Commits
  berührt; die Sätze präzisieren Ereignis, Zähleinheit und Fehlerrand und führen keine Zusage ein, die
  [`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung) „Boundary (Drift)“ („erkannt und als Audit-Ereignis
  erfasst“) und „Boundary (Fremdbestand)“ („höchstens gemeldet“) nicht trügen.
- Lesefehler (F-5): `processed` und `more` stehen in `SPEC-486` Nr. 1 und gelten für `SPEC-531` („Der Port hat die Form
  und die Regeln von SPEC-486“); kein Widerspruch dazu. `SPEC-165` (`PROVISIONING_MAX_ATTEMPTS`) betrifft Versuche eines
  Auftrags, ein Lesefehler der Prüfung legt keinen an: kein Widerspruch. Das Lastenheft nennt den Lesefehler der
  Drift-Prüfung nicht; der Nachtrag führt keine Anforderung („muss“, „darf nicht“) ein, die Offenheit steht als Lesart
  (Befund N-6 zu ihrer Stelle).
- Kennungen: `grep -oE "^\| (THR|SEC|E2E|PROV-E2E|PERS-CT|PSEUDO-E2E)-[0-9]+ " spec/specification.md | sort | uniq -d`
  ist leer; die geänderten Zeilen `PROV-E2E-006`, `-007`, `-016` und `SF-E2E-016` haben je drei Zellen, `SPEC-182` vier.
- Fehlercodes `IDENTITY_CONTEXT_MISSING`, `ACCESS_DENIED`, `FOUR_EYES_VIOLATION`, `TARGET_DEFINITION_MISSING` stehen in
  der Spezifikation; `SPEC-010`, `SPEC-013` und `SPEC-139` sind von den Commits nicht berührt.
- Orakel im Indikativ; kein Konjunktiv über eine verworfene Alternative (`AGENTS.md` §3.7). Zeilenlänge der
  hinzugefügten Fließtextzeilen höchstens 120 (geprüft), `docs-check-host` grün.
- Sicht: Mermaid der Drift-Prüfung und der Entscheidung ohne Semikolon in Nachricht oder Notiz, `alt`/`else`/`end` je
  Block balanciert; der Parser selbst lief nicht (kein Werkzeug im Inventar).
- Roadmap: `LF-105-1` mit Kennung, Trigger und Antwortstelle; der Drift-Log-Eintrag ist eine Umplanung, keine
  Schließung (`AGENTS.md` §3.7, Zustandsfelder).
- Commits `482c333a`, `19345034`, `1f26121a` liegen auf `origin/main` (`git merge-base --is-ancestor`).

Geprüft, ohne Befund: `docs/plan/planning/in-progress/roadmap.md` (Zeile `wave-005-iam`, Drift-Log);
`SF-E2E-016` (Spalte „kein `DRIFT_REPORTED`“ passt zu seinem Aufbau: eine Person ohne Verwaltungsrechte).
