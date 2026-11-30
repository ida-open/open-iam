# Welle wave-009-spec-review — Review der Spec-Dokumente — Closure-Notiz

> **Zitier-Form** *(bleibt stehen — Norm, kein Ausfüll-Hinweis).* Dieses
> Artefakt friert ein; was es zitiert, bewegt sich weiter. Deshalb: **Kennung,
> nicht Adresse** — `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>`
> statt eines Links auf die Sensor-Datei, eine Baseline-Stelle als
> `v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt> statt als Link
> (Baseline-Regelwerk `grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — beim Ausfüllen mit dem adoptierten Tag schreiben).

**Welle:** wave-009-spec-review
**Abschluss:** 2026-11-30
**Verantwortlich:** Claude Code, Entscheidungen beim Nutzer

## Was wurde geliefert?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — *was gelernt wurde*: geliefert · was
funktionierte · was anders lief. Mit ID-Bezug, wo es einen gibt.

- Alle 106 Anforderungen des Lastenhefts stehen mit Befund oder Negativbefund in den Berichten zu `slice-012` bis
  `slice-017` (mechanisch nachgezählt).
- Lastenheft von 0.84.0 auf 0.89.0; die HIGH der Berichte sind behoben oder in Slices in `open/`.
- Spec-Review als vierte Review-Art im Reviewer-Leitfaden.

## Was hat funktioniert?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3.

- Reine Prüf-Slices, die gleichzeitig laufen, ein einziger Korrektur-Slice, eine Nachschau, danach Schluss.
- Ein festes Budget je Gebiet: `slice-014` bis `slice-017` und `slice-031` rund 124 Agentenminuten gegen 186.

## Was ging anders als geplant?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — jede Zeile moeglichst mit der Konsequenz,
die daraus schon gezogen wurde (Folge-Slice, Spec-Version).

- Vor der Budget-Regel brauchten `slice-012` und `slice-013` Folgeläufe und bis zu fünf Nachschauen.
- Jeder Bericht zu `slice-014` bis `slice-017` nennt Ungelesenes; ein eigener Verifikationslauf fand für
  `slice-014` bis `slice-017` und `slice-031` nicht statt.
- `slice-031` brachte über die Korrekturen hinaus zwei neue Zusagen und eine Messung.
- Aus der Welle kamen Slices `slice-018` bis `slice-030` und `slice-032` bis `slice-034` nach `open/`.
- Das Archivierungswerkzeug schreibt Zeilen über 120 Zeichen in die Kurzfassungen; sie wurden von Hand umbrochen.

## Entscheidungen der Closure

Der Nutzer hat die Closure am 2026-11-30 der ausführenden Session überlassen und ihre Empfehlung angenommen.

**Leitfaden:** Der Abschnitt „Spec-Review“ bleibt (Festlegung der Session); `harness/conventions/MR-005-spec-review.md`
ist damit dauerhaft.

**MEDIUM:** 59 in den Berichten zu `slice-014` bis `slice-017` und `slice-031`, gesichtet am Stand `f4719cb` von
einem Lauf mit gezielter Suche: 8 erledigt, 5 mit Folge für Sicherheit, Audit oder Mandantentrennung, 46 für den Bau.
`slice-034` führt N-M-7 und N-M-5 (Nachschau); N-M-5 stufte der Lauf als „für den Bau“ ein. Die übrigen liest der
Slice, der den Teil baut. Kein Slice führt diese vier mit Folge für eine zugesagte Eigenschaft:

| Finding | Folge | Liest vor dem Bauen |
|---|---|---|
| `slice-015` M-6 | Ein überholter Auftrag lässt eine verspätet sichtbare Zuordnung bestehen. | Provisionierung |
| `slice-017` M-16 | Ohne Observability-Adapter bleibt das Löschen des jüngsten Prüfpunkts unerkannt. | Audit |
| `slice-031` N-M-4 | Einige LDAP-Attribute für Anmeldung und Gültigkeit sind nicht gesperrt. | LDAP-Connector |
| `slice-031` N-M-6 | Das Audit eines Verweis-Entfernens nennt unter Umständen weder Konto noch Gruppen. | LDAP-Connector |

Die übrigen für den Bau, je Teil (Bericht: Kennungen):

| Teil | Findings |
|---|---|
| Identitäten, Governance, Quellen | 014: M-1 bis M-10 |
| Provisionierung und Connectoren | 015: M-3, M-4, M-5, M-8, M-10, M-11; 031: N-M-1, N-M-5, N-M-8, N-M-10 |
| Gates, Release, Lieferkette | 016: M-1 bis M-5, M-8 bis M-10; 017: M-1, M-4; 031: N-M-2, N-M-3, N-M-9 |
| Persistenz und Restore | 016: M-6; 017: M-10, M-11, M-13 |
| Threat Model, Sicherheitsfälle, Nachweise | 017: M-5, M-7, M-8, M-14 |
| Leistung, Usability, Observability, Keycloak-E2E | 017: M-9, M-12, M-15, M-17 |
| Anleitung eigene Policy | 017: X-1 |

Die Volltexte der Berichte liegen im Archiv der Welle:
`unzip -p docs/plan/planning/done/wave-009-spec-review/archive.zip docs/reviews/<datei>.md`.

## Trigger-Audit

- **Carveouts:** 0 offen.
- **Gates mit Reifestufen:** `.d-check.yml` führt das Modul `reviews` mit einem Aktivierungs-Trigger (Nachtrag).
- **ADRs:** 61 geprüft, alle `Proposed`. Eingetreten und bestätigt:
  [ADR-0002](../../adr/0002-code-first-objektmodell.md),
  [ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md),
  [ADR-0015](../../adr/0015-end-to-end-teststrategie-und-paritaet-der-kompositionen.md),
  [ADR-0033](../../adr/0033-zeilenlaenge-der-dokumente-als-gate.md); fehlende Einträge zu
  [ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md) führt `slice-018`. Nicht geprüft: Bedingungen,
  die Netz, Code, Gates oder Betrieb brauchen, und ein Teil der Bedingungen „Das Lastenheft verlangt …“.

## Steering-Loop-Einträge

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 (hier stehen **nur** Beobachtungen, die im
Register 3× erreicht haben; jeder Eintrag nennt seine `BEO-<KUERZEL>/<slug>`) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (Feld
und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der Backticks; die
**Spec-Lücke** trägt statt `liegt in` ihre `LH-*`-ID — das ist kein Versehen).

- **Reviewer-Leitfaden** geschärft: Ein Gebiet über 3.000 Zeilen wird geteilt.
  — liegt in `.harness/skills/reviewer.md §Spec-Review: Prüfung bestehender Spec-Dokumente`.
  Auslöser: `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross` (5×).
- **Reviewer-Leitfaden** ergänzt: eine Nachschau, danach keine Korrektur.
  — liegt in `.harness/skills/reviewer.md §Spec-Review: Prüfung bestehender Spec-Dokumente`.
  Auslöser: `BEO-ALL/korrektur-erzeugt-neue-luecke` (3×).
- **Reviewer-Leitfaden** ergänzt: vollständige Zuordnung prüfen.
  — liegt in `.harness/skills/reviewer.md §Spec-Review: Prüfung bestehender Spec-Dokumente`.
  Auslöser: `BEO-ALL/regel-verweist-auf-fehlende-zuordnung` (4×).
- **Reviewer-Leitfaden** geschärft: jede Zusage braucht Kriterium oder Pflichtfall (Prüffrage 4).
  — liegt in `.harness/skills/reviewer.md §Spec-Review: Prüfung bestehender Spec-Dokumente`.
  Auslöser: `BEO-ALL/zusage-ohne-prueffall` (6×).

## Beobachtungs-Register (Zeiger)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register — der Zähler wird **nicht** hier gepflegt; diese
Sektion ist ein Zeiger und trägt keine Daten.

Der Zähler steht in [`../observations/`](../observations/).
Was in dieser Welle **3×** erreicht hat, steht oben unter
*Steering-Loop-Einträge*.

## Folge-Slices

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — **derivativ**: Diese Liste zeigt nur,
das Original ist die Slice-Datei. Jeder genannte Folge-Slice muss als Datei im
Planning-Lifecycle existieren; genannt ohne angelegt ist dieselbe Klasse wie
ein halluziniertes Gate.

- `slice-034` (Grenze der Verweis-Funktionen und Rücknahme) — als nächster.
- `slice-018` bis `slice-030`, `slice-032`, `slice-033`.
- Danach `slice-001` aus `wave-001-geruest-und-gates`.

## Verifikation

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 1 — keine Behauptung ohne nachprüfbaren
Anker (Hash, Lauf, Zahl).

- Alle acht Slices der Welle liegen in `done/` (Stand `f4719cb`).
- `make gates` grün; `make doc-trace`: 106 Anforderungen, 0 Waisen.
- Offene HIGH stehen in `slice-005`, `slice-009`, `slice-030` und `slice-033`.

## Nachtrag vom 2026-11-30: Konformität der Archivierung

- **Review-Reports ohne Kurzfassung:** Der Träger legt für Berichte Kurzfassungen an; das Regelwerk sieht keine vor.
  Die 22 Kurzfassungen sind entfernt, die Verweise der Slices zeigen auf das Archiv.
- **Kurzfassungen der Slices:** `Hervorgegangen:` um die Beobachtungen ergänzt, bei `slice-002` das Datum.
- **Wellenlose Slices vor der ersten Closure:** `done/altbestand/` ist ihr Sammel-Archiv.
- **Geltungsbereich der Sensoren:** vor der Archivierung nicht geprüft. `make doc-trace` führt archivierte Slices
  nicht mehr in der Spalte „Slices“.
- **Prüfung der Review-Zusagen:** Der Trigger in `.d-check.yml` war eingetreten; das Modul `reviews` ist aktiviert
  ([ADR-0065](../../adr/0065-pruefung-der-review-zusagen.md)). Die Angabe „Gates mit Reifestufen: keine“ war falsch.
