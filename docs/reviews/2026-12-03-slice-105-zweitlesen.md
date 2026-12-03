# Review-Report: slice-105 — 2026-12-03 — Zweitlesen der Korrekturen

**Review-Art:** Dokumente (gegen Plan, Entscheidungen und Hard Rules); kein Produktcode im Diff. Die DoD ist nicht
geprüft;
das ist die Frage der Verifikation.

**Vorbehalt:** Zweiter Leser einer anderen Maschine als der Bauer (Bauer `w2`, Leser `w3`-Subagent in frischem Kontext);
kein Umbau, nur Befunde. Keine Einschätzung aus Plan, Closure-Notiz oder früheren Berichten ist ungeprüft übernommen;
jede Aussage unten ist gegen den Wortlaut von `spec/lastenheft.md`, `spec/specification.md` und `spec/architecture.md`
im Stand `origin/main` `75f8a0c5` gelesen. Gefahren: `make docs-check-host` im Wegwerfbaum: 1160 Dateien, 0 Befunde.
Kein `make gates`, kein Docker.

**Gegenstand:** die Korrekturen nach dem Review von slice-105: `40863857` (Spezifikation und Anwenderdoku), `799997e0`
(Sicht), `8bf3f576` (Plan); dazu die Lesart-Frage `LF-105-1`. Alle drei Commits liegen auf `origin/main`
(`git merge-base --is-ancestor`).

**Skill:** `.harness/skills/reviewer.md` Version 9 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Eingangs-Kontext:**

- Plan `slice-105` (§1, §6, §7), Roadmap Zeile `wave-005-iam` und Drift-Log
- [`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung) (Boundary Drift, Boundary Fremdbestand),
  [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [`LH-FA-25`](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) (Sicht der Keycloak-Zuordnungen),
  [`LH-FA-46`](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)
- `SPEC-119` Nr. 3, `SPEC-123` a), b), e1), g), `SPEC-138` Nr. 6, `SPEC-140` c), `SPEC-182`, `SPEC-183`, `SPEC-220` Nr.
  6 c),
  `SPEC-348`, `SPEC-442`, `SPEC-450` Nr. 2 f), g) und Nr. 8, `SPEC-483` Nr. 6, `SPEC-486`, `SPEC-531`;
  `PROV-E2E-003`, `-006`, `-007`, `-016`, `SF-E2E-016`
- `spec/architecture.md` (Use-Case Drift-Prüfung, Use-Case Entscheidung; `ARC-005`, `ARC-006`, `ARC-017`, `ARC-043`,
  `ARC-056`, `ARC-089`)
- `AGENTS.md` §3.4, §3.7; vorherige Berichte `2026-12-03-slice-105.md`, `2026-12-03-slice-105-verifikation.md`

---

## Antwort auf die Hauptfrage (Lesart 7)

**„Höchstens gemeldet“ trägt die Lesart.** Der Wortlaut von
[`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung) „Boundary (Fremdbestand)“ lautet: Aufträge oder
Abgleich, dann bleiben Objekte und Zuordnungen, die das System nicht verwaltet, unverändert; „sie werden höchstens
gemeldet und nie geändert, deaktiviert oder gelöscht“. „Höchstens“ ist eine Obergrenze, keine Pflicht zu melden; eine
fail-closed-Lesart („lesen und melden“) fände im Satz keinen Halt. Zwei Stellen des Lastenhefts bestätigen die enge
Lesart: [`LH-FA-25`](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) (Sicht der
Keycloak-Zuordnungen) lässt ausdrücklich Rollen nicht geführter Clients ungefunden („die
Prüfung auf Abweichungen und die Bestandsaufnahme finden sie nicht“) und meldet die Standard-Rolle nicht; und die
Ausweisung von Fremdbestand liegt bei der Bestandsaufnahme
([`LH-FA-46`](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[`LH-FA-43`](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) Out-of-Scope), nicht bei der
Drift-Prüfung. „Boundary (Drift)“ betrifft ein *verwaltetes* Objekt und nennt kein Fremdobjekt.

**Selbstwidersprüche:** `SPEC-450` Nr. 8 und `SPEC-138` Nr. 6 Satz 2 sagen jetzt dasselbe (Konten, die die Prüfung
liest,
und Zuordnungen verwalteter Objekte zu Zielobjekten außerhalb der Positivliste, auch zu einer Gruppe, werden gemeldet;
ein Zielobjekt ohne Konto und ohne Auftrag wird nicht gelesen und nicht gemeldet). `PROV-E2E-007` trennt die fremde
Gruppe als Zuordnung (gemeldet) von der fremden Gruppe als Objekt (nicht gemeldet) und stimmt mit der Sicht überein.
Verbleibende Reibung nur als Wortwahl, siehe F-8 (INFO) und die Messbarkeit von „nicht gelesen“, siehe F-6 (LOW).

## Je Commit

- `40863857` (Spezifikation, Anwenderdoku): Straten-Regeln gehalten (keine ADR, kein Slice, keine Welle, kein Hash im
  Diff
  und in der Historie-Zeile; Historie-Zeile zweizellig mit Datum; Lastenheft unberührt; die Sätze präzisieren Ereignis,
  Transaktion und Fehlerrand, keine neue Zusage gegenüber
  [`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung)/[`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit));
  Lücken in der Zuteilung von
  `DRIFT_REPORTED` bei `REPORT_ONLY` (F-1), im Wort „Paar“ (F-2) und im Rand des Lesefehlers (F-5).
- `799997e0` (Sicht): Mermaid der zwei Sequenzen ist balanciert (`rect`/`alt`/`opt`/`loop` gegen `end`), ohne Semikolon
  in
  Nachricht oder Notiz, `ARC-005/006/017/043/056/089` vorhanden, keine ADR-, Slice-, Welle- oder Hash-Nennung
  (`AGENTS.md` §3.4), Zustände und Reihenfolge der Spezifikation gleich bis auf die Reihenfolge der Abweisungen der
  Sammel-Wiederaufnahme (F-3).
- `8bf3f576` (Plan): Lesarten 1 bis 7 geben die Spezifikation richtig wieder; `LF-105-1` ist ehrlich geführt, mit
  Kennung,
  Trigger und Träger in der Roadmap, die Antwortstelle ist aber ein eingefrorenes Dokument (F-7).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `SPEC-123` g) ordnet `DRIFT_REPORTED` dem zu, „was die Drift-Policy nicht ändert“; bei `REPORT_ONLY` ändert die Policy nichts, also fiele nach dem Wortlaut auch die Abweichung eines verwalteten Objekts unter `DRIFT_REPORTED` neben das `DRIFT_DETECTED`. `SPEC-182` sagt für `REPORT_ONLY` weiter „erkennt und meldet nur“, und das Orakel von `PROV-E2E-006` verneint ein zweites Ereignis nicht; zwei Umsetzungen schreiben bei `REPORT_ONLY` ein bzw. zwei Ereignisse je Abweichung in die Audit-Kette. | [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) (Audit), [`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung) „Boundary (Drift)“ | `spec/specification.md` · „bei dem, was die\n  Drift-Policy (SPEC-182) nicht ändert“ (`SPEC-123` g)) und `SPEC-182` · „erkennt und meldet nur, ohne Rückführung“ | nein (kein Gate liest die Zuteilung; ein Pflichtfall würde sie belegen) | Zuteilung von Audit-Ereignissen an Ausprägung nicht ausschließend formuliert |
| F-2 | MEDIUM | `SPEC-450` Nr. 8 sagt „Scheitert das Lesen eines Paars (`SPEC-140` c))“ und meint das Paar mit verifiziertem Auftrag; `SPEC-140` c) und `PROV-E2E-006` (dritter Lauf: „das Lesen einer Seite des Vollinventars scheitert: kein Auftrag, kein Ereignis“) meinen das Vollinventar je Ziel und Abbildung. Der Plan führt das als Wortwahl, von der „kein Verhalten“ abhänge; bei zehn verwalteten Paaren, deren `readState` gelingt und deren Vollinventar scheitert, lassen beide Lesarten verschieden viele `DRIFT_DETECTED` zu (keines bzw. neun). | [`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung) „Boundary (Drift)“ | `spec/specification.md` · „Scheitert das Lesen\n   eines Paars (SPEC-140 c)), entsteht dafür weder Auftrag noch Ereignis“ (`SPEC-450` Nr. 8); Plan §6 · „kein Verhalten hängt daran“ | nein | Einheit des Fehlerrands in Spezifikation und Fall verschieden benannt |
| F-3 | MEDIUM | Die Sicht ordnet am Ende der Sammel-Wiederaufnahme mit `alt`/`else` zuerst die verfehlte Bedingung des Principals (`IDENTITY_CONTEXT_MISSING` bzw. `ACCESS_DENIED`), dann „für keinen Auftrag berechtigt oder alle zur eigenen Person“; `SPEC-483` Nr. 6 f) nennt keinen Vorrang gegenüber b) und d), und `SPEC-119` Nr. 3 b) lässt die Bedingung erst „nach der Berechtigung“ gelten. Ein Principal ohne Berechtigung und ohne Identität bekommt nach der Sicht `IDENTITY_CONTEXT_MISSING`, nach `SPEC-483` Nr. 6 b) `ACCESS_DENIED`; die Sicht legt damit eine Reihenfolge fest, die die Spezifikation nicht hat. | `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Architektur-Sicht (derivativ, präzisiert nur) | `spec/architecture.md` · „alt Bedingung des Principals verfehlt“ | nein | Diagramm legt Reihenfolge fest, die die Spezifikation offenlässt |
| F-4 | MEDIUM | `PROV-E2E-016` nennt im Orakel „ohne zugeordnete Identität des Principals endet die Sammel-Wiederaufnahme mit `IDENTITY_CONTEXT_MISSING`, je Auftrag ist `PROVISIONING_DECISION` mit `REJECTED` erfasst“, im Aufbau steht aber kein Principal ohne Identität; die neue Festlegung `SPEC-483` Nr. 6 f) hat so keinen herstellbaren Fall, und `PROV-E2E-003` führt sie nicht. Fällt die Zeile, bleibt der Pflichtfall grün. | [`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung)/[`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit); Skill §Spec-Review Prüffrage 4 | `spec/specification.md` · „ohne zugeordnete Identität des Principals endet die Sammel-Wiederaufnahme mit `IDENTITY_CONTEXT_MISSING`“ (`PROV-E2E-016`) | ja (Pflichtfall mit Aufbau würde rot, wenn die Zeile fehlt) | Orakel nennt einen Fall, den der Aufbau nicht herstellt |
| F-5 | MEDIUM | Scheitert das Lesen, „gilt die Prüfung als nicht ausgeführt, bleibt fällig und liest beim nächsten Aufruf erneut“; `processed` und `more` von `SPEC-486` Nr. 1 sind dafür nicht festgelegt, und kein Log, keine Metrik, kein Ereignis zeigt die nicht ausgeführte Prüfung. Bei einem dauerhaften Fehler (etwa `TARGET_DEFINITION_MISSING`, `SPEC-220` Nr. 6 b)) läuft die Erkennung von Drift still nie, und ein Worker, der bei `more` wahr sofort wieder ruft, liest dasselbe Ziel in Schleife. | [`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung) „Boundary (Drift)“ | `spec/specification.md` · „die Prüfung gilt als nicht ausgeführt, bleibt fällig und liest beim nächsten Aufruf\n   erneut“ (`SPEC-450` Nr. 8) | nein | Fehlerrand ohne Signal und ohne `more`-Regel |
| F-6 | LOW | Das Orakel von `PROV-E2E-007` sagt, die nicht verwaltete Gruppe als Objekt werde „weder gelesen noch gemeldet“; belegt sind „am Ziel gleich“ und ein Aufrufjournal, das keinen *schreibenden* Aufruf zeigt. „Nicht gelesen“ hat keine Messung, und das Lesen einer Zuordnung zu einer fremden Gruppe, die gemeldet wird, liefert die Gruppe als Darstellung mit. | Skill §Spec-Review Prüffrage 4; `AGENTS.md` §3.7 | `spec/specification.md` · „die nicht verwaltete Gruppe als Objekt ist am Ziel gleich und wird weder gelesen noch gemeldet“ (`PROV-E2E-007`) | nein | Orakel sagt mehr als der Messweg |
| F-7 | LOW | Die Antwort zu `LF-105-1` soll „in der Closure-Notiz von `slice-105`“ stehen, die in `done/` eingefroren ist (Alternative: Lastenheft mit Version-Bump). Die Roadmap trägt Kennung und Trigger, aber nur den Code der Lesarten 1, 4, 5, 6; Lesart 3 (Transaktion und Handelnder von `DRIFT_DETECTED`, ein Satz der Spezifikation mit Code) und die Bestätigungsfrage zu den Lesarten 1 bis 7 haben keinen Träger außerhalb von §7. | Skill §Klassifikation MEDIUM (Ausgang mit benanntem Träger), hier LOW wegen Alternative und Trigger | `docs/plan/planning/in-progress/roadmap.md` · „die Antwort steht dann in der Closure-Notiz von `slice-105`“; Plan §7 · „Zweite Frage: Bestätigt der Operator die Lesarten 1, 4, 5, 6 und 7?“ | nein | Träger ist ein eingefrorenes Dokument |
| F-8 | INFO | Allgemein gehaltene Sätze bleiben neben der neuen Grenze stehen: `SPEC-182` und `SPEC-119` Nr. 3 („nur als `DRIFT_REPORTED` gemeldet“), `SPEC-138` Nr. 6 Satz 1, `SPEC-123` g) `OUTSIDE_MAPPING` („Zielobjekte … `count` ist ihre Zahl“) und `SPEC-220` Nr. 6 c) („Gruppen, die die Positivliste nicht nennt, liefert der Connector in `listAccounts`“, gemeint sind Zuordnungen). Sie widersprechen bei wohlwollender Lesart nicht; eine wörtliche Lesart zählt fremde Gruppenobjekte mit. Der Plan hat das als INFO hingenommen. | Maintainability | `spec/specification.md` · „Zielobjekte außerhalb der Abbildung werden nie verändert, nur als `DRIFT_REPORTED` gemeldet“ (`SPEC-182`) | nein | Allgemeiner Satz neben enger Grenze |
| F-9 | INFO | Der Satz der Sicht „Ein Zielobjekt, das weder ein Konto ist noch ein Auftrag führt, etwa eine fremde Gruppe als Objekt, liest und meldet sie nicht“ hat das Zielobjekt als Subjekt und „sie“ als Objekt; gemeint ist die Prüfung. | Maintainability | `spec/architecture.md` · „liest und meldet sie nicht“ | nein | Satzbau mehrdeutig |
| F-10 | INFO | „`w1` hat zugestimmt“ (Plan §7, Lesart 7) nennt kein Artefakt; die Zustimmung eines anderen Agenten ersetzt weder die Antwort des Operators noch ist sie nachlesbar. Der Satz stützt die Lesart nicht, der Wortlaut des Lastenhefts tut es (siehe oben). | Rollen-Trennung, Modul 8 (kein Pfeil ohne Artefakt) | Plan · „`w1` hat\n     zugestimmt“ | nein | Zustimmung ohne Artefakt |

## Anzahl

HIGH 0 · MEDIUM 5 (F-1 bis F-5) · LOW 2 (F-6, F-7) · INFO 3 (F-8 bis F-10).

## Negativbefunde

Gesucht und nicht gefunden:

- `spec/`: keine ADR-, Slice-, Wellen- oder Commit-Hash-Nennung in den geänderten Stellen von `spec/specification.md`
  und `spec/architecture.md`, auch nicht in der Historie-Zeile (`git diff` der Commits, Suche nach `ADR-`, `slice-`,
  `wave-`, Hash); Historie-Zeile zweizellig mit Datum; `spec/lastenheft.md` in keinem der drei Commits berührt.
- Kein neues Audit-Ereignis: `DRIFT_DETECTED`, `DRIFT_REPORTED`, `PROVISIONING_DECISION` stehen in der Aktionsliste von
  `SPEC-123` b) und in der Schreiberliste von `SPEC-222` Nr. 1 b); `drift` „nur bei `DRIFT_REPORTED`“ (a)) und
  „`DRIFT_DETECTED` trägt kein `drift`“ (g)) widersprechen sich nicht. Das Lastenheft nennt die Aktionsnamen nicht.
- `IDENTITY_CONTEXT_MISSING` existiert (Fehlercode-Tabelle der Spezifikation, `SPEC-348` Nr. 2, `SPEC-483` Nr. 7);
  `SPEC-119` Nr. 3 b)
  und `SPEC-483` Nr. 6 f) zitieren sich gegenseitig richtig; Lesefehler endet in `SPEC-531` ohne Fehlercode, weil
  `SPEC-486` Nr. 3 keinen Verbindungsfehler führt.
- Kennungen: `grep -oE "^\| (THR|SEC|E2E|PROV-E2E|PERS-CT|PSEUDO-E2E)-[0-9]+ " spec/specification.md | sort | uniq -d`
  ist leer; die vier Zeilen `PROV-E2E-003/006/007/016` haben je drei Zellen (vier Trennstriche wie `PROV-E2E-001`).
- Orakel im Indikativ in allen vier Zeilen; kein Konjunktiv über eine verworfene Alternative (`AGENTS.md` §3.7).
- Sicht: kein Semikolon in Nachricht oder Notiz der zwei geänderten Diagramme, Blockbalance 0; eine Prüfung des
  Mermaid-Parsers selbst lief nicht (kein Werkzeug im Inventar).
- `LF-105-1`: Kennung, Trigger und Träger in der Roadmap vorhanden; die Frage ist nicht als gelöst geführt.
- Hashes im Plan (`40863857`, `799997e0`, `8bf3f576`) liegen auf `origin/main`.

Geprüft, ohne Befund: `docs/user/ziele-und-quellen.md` (Diff von `40863857`: Ereignisse bei `REPORT_ONLY`, Lesefehler
und
Grenze der Meldung stimmen mit `SPEC-123` g), `SPEC-450` Nr. 8 überein); `SF-E2E-016` (Änderung im Rahmen von
Lesart 1).
