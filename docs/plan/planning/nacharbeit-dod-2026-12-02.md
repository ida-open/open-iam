# Nacharbeit der offenen DoD-Punkte — Liste zum Abarbeiten

**Datum:** 2026-12-02. **Autor:** Claude Code (Planner). **Stand:** `main` auf `ebdcbdc`.

**Anlass:** Der Operator hat am 2026-12-02 gefordert, die Umsetzung der offenen DoD-Punkte zu koordinieren. Die
Nachverifikationen und die Berichte zum Umschnitt der Sicht-Slices fanden DoD-Punkte ohne Beleg, nicht umgesetzte
Liefer-Punkte, Risiken mit falschem Ausgang und Befunde ohne Träger. Diese Datei führt jeden solchen Befund einmal,
ordnet ihm einen Träger oder einen Vorschlag zu und bündelt die Arbeit in Pakete. Sie ändert keinen Plan, keine
Spezifikation und kein Archiv; die Pakete tun das, jedes in seinem eigenen Commit.

**Quellen:**

- Nachverifikationen: [slice-001](../../reviews/2026-12-02-slice-001-verifikation.md),
  [slice-003](../../reviews/2026-12-02-slice-003-verifikation.md),
  [slice-014](../../reviews/2026-12-02-slice-014-verifikation.md),
  [slice-015](../../reviews/2026-12-02-slice-015-verifikation.md),
  [slice-016](../../reviews/2026-12-02-slice-016-verifikation.md),
  [slice-017](../../reviews/2026-12-02-slice-017-verifikation.md),
  [slice-031](../../reviews/2026-12-02-slice-031-verifikation.md),
  [slice-034](../../reviews/2026-12-02-slice-034-verifikation.md),
  [slice-035](../../reviews/2026-12-02-slice-035-verifikation.md),
  [slice-037](../../reviews/2026-12-02-slice-037-verifikation.md),
  [slice-038](../../reviews/2026-12-02-slice-038-verifikation.md)
- Umschnitt der Sicht-Slices: [Bericht zum Umschnitt](../../reviews/2026-12-02-umschnitt-sicht-slices.md) und die
  Kurzberichte [slice-024](../../reviews/2026-12-02-slice-024.md), [slice-025](../../reviews/2026-12-02-slice-025.md),
  [slice-026](../../reviews/2026-12-02-slice-026.md), [slice-027](../../reviews/2026-12-02-slice-027.md)
- Träger-Kandidaten: die Pläne unter `docs/plan/planning/open/` und `docs/plan/planning/in-progress/` (`next/` ist
  leer), das Beobachtungs-Register unter `docs/plan/planning/observations/BEO-ALL/`, die Roadmap
  `docs/plan/planning/in-progress/roadmap.md`, [CO-008](../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md)

## Wie die Liste zu lesen ist

**Eingefroren ist, was in einem Archiv liegt** (`docs/plan/planning/done/*/archive.zip`): Pläne, Review-Reports und
Closure-Notizen der Slices. Sie bleiben, wie sie sind. Nachgezogen wird in Dateien, die nicht eingefroren sind: den
flachen Ergebnisnotizen unter `docs/plan/planning/done/`, dem Register, den offenen Plänen, der Roadmap und den ADRs.

**Art** (eine je Zeile): *nicht umgesetzt* · *Beleg fehlt* · *Ausgang trägt nicht* · *Spec-Lücke* · *Entscheidung des
Menschen nötig*.

**Vorschlag** (einer je Zeile): *bestehender Slice erweitern* · *neuer Slice* · *Eintrag in
[CO-008](../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md)* · *Ausgang im
Register nachziehen* (das Register, die Ergebnisnotiz oder die Roadmap, je nachdem, wo der Ausgang steht) · *nur
benennen*. Drei Zusätze kommen vor: *nur benennen (nicht nachholbar)* für einen Beleg, den kein späterer Lauf ersetzt
(eingefroren, oder der Stand von damals ist vergangen), *erledigt* für einen Befund, dessen Träger geprüft
vorliegt (zu ihm steht kein Auftrag), und *Architect-Aufgabe (ADR)* für ADR-Arbeit, die kein Slice trägt (P8).

**Regel ab jetzt** für die nicht nachholbaren Belege (*make gates* ohne Lauf-Anker, Paarungen ungeprüft, Closure ohne
Verifikation, Lerneintrag ohne `LH-*`-Kennung):
[ADR-0071](../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
Nr. 3 b) und `.claude/commands/close-welle.md` Schritt 1 und 3 verlangen Exit 0 mit Commit auf einem frischen Klon und
die drei Paarungen; `.claude/commands/implement-slice.md` Schritt 22 und 24 verlangen Verifier vor Closure und den
Träger als Kennung. [ADR-0075](../adr/0075-offene-dod-haken-in-abgeschlossenen-plaenen-als-gate.md) (`Proposed`) macht
die offenen Haken zum Gate; mit ihrer Annahme färbt ein offener Haken künftig `make docs-check` rot.

**Träger heute** nennt eine Kennung, die ich in `open/`, `in-progress/`, `done/` oder im Register nachgesehen habe;
`next/` ist leer. Ein Träger in `done/` zählt nicht als Träger.

**Nicht einzeln geführt** sind INFO-Befunde ohne Anspruch an einen Träger (Lesehinweise, Stilfragen, Zählungen) und
Befunde, die ein Bericht selbst als *behoben* oder *getragen* belegt (etwa die HIGH der Spec-Reviews: alle am heutigen
Text bestätigt, ein HIGH offen, siehe Z-14). Der Umschnitt-Bericht trägt acht INFO; sie stehen in Z-84.

**Carveout:** Null Zeilen gehen nach [CO-008](../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md). Der Carveout
nimmt Stellen auf, an denen *gebauter Code* anders handelt als die Spezifikation (Maß dort: „Was fehlt, ohne anders zu
handeln, ist keine Abweichung“). Keiner der Befunde dieser Liste betrifft Code; alle betreffen Pläne, Spezifikation,
Doku, Register oder Belege.

## Befunde ohne Träger oder mit falschem Ausgang

Spalte *Pkt* nennt das Paket (P1 bis P9, unten) oder *E* mit der Entscheidung des Menschen (E1 bis E6, unten) oder *—*.

| Nr | Quelle | Kurzfassung | Art | Träger heute | Vorschlag | Pkt |
|---|---|---|---|---|---|---|
| Z-01 | 001 F-1 | Drei Risiken tragen „eingetreten: slice-036“; slice-036 führt Risiko 1 als entfallen, 2 als offen | Ausgang trägt nicht | Register `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (offen), nur Risiko 3 | Ausgang im Register nachziehen (Nachtrag in der Ergebnisnotiz wave-001) | P1 |
| Z-02 | 001 F-2 | Closure ohne Verifikation | Beleg fehlt | keiner | nur benennen (nicht nachholbar); der Verifikationsbericht ist die Nachholung; Regel ab jetzt: implement-slice Schritt 22, 24 | — |
| Z-03 | 001 F-3 | „make gates grün“ ohne Lauf mit Commit am Stand der Closure | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel ab jetzt: [ADR-0071](../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 b), close-welle Schritt 1 | — |
| Z-04 | 001 F-4 | Messbericht §1 und §10 tragen die Aussage, die erst der Nachtrag zurücknimmt | Beleg fehlt | Nachtrag im Messbericht (Kopf verweist), Results-Notiz wave-001 führt die richtige Fassung | nur benennen: der Nachtrag geht den Aussagen vor | — |
| Z-05 | 001 F-5 | §3 des Plans nennt für den Messbericht einen anderen Ort als die Lieferung | Beleg fehlt | keiner | nur benennen (nicht nachholbar): Plan im Archiv eingefroren, Begründung steht in [MR-001](../../../harness/conventions/MR-001-belege-der-adrs.md) | — |
| Z-06 | 001 F-6 | Register zur Closure unvollständig | Beleg fehlt | Register (heute vollständig: alle vier Klassen führen `evidence/slice-001.md`) | erledigt | — |
| Z-07 | 003 L-1 | Übersetzungsziel 25 von `blf-micronaut` ohne Klasse und ohne Test nicht belegt | Beleg fehlt | keiner (Roadmap-Zeile wave-007 nennt das Modul; [ADR-0057](../adr/0057-laufzeitversionen-je-baustein.md) Fitness Function gehört zu wave-008) | Ausgang im Register nachziehen: Nachweis als Closure-Kriterium in der Roadmap-Zeile wave-007, Stand in `BEO-ALL/zugesagte-versionsbreite-ungebaut` | P1 |
| Z-08 | 003 L-2 | Drei Finding-Klassen des Reviews ohne Beleg `slice-003` im Register | Beleg fehlt | keiner | Ausgang im Register nachziehen (nach Abgleich mit vorhandenen Namen) | P1 |
| Z-09 | 003 L-3 | Vorgabe „.viper.sh installiert nur“: erfüllt oder ausgelegt? Nie festgehalten | Entscheidung des Menschen nötig | keiner | siehe E5 | E5 |
| Z-10 | 003 L-4 | Spec-Lücke Basispakete (ein Paketname je Modul) hat keinen sichtbaren Ausgang | Spec-Lücke | slice-039 (done, ohne Quittung) | neuer Slice | P7 |
| Z-11 | 003 I-2 | „make gates grün“ der Closure ohne Ausgabe | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel wie Z-03 | — |
| Z-12 | 003 I-4 | Nach einem gebrochenen Test in `blf-api` übernimmt `make test` 0 von 28 Stempeln; Ursache nicht untersucht | Beleg fehlt | keiner | nur benennen: INFO ohne Anspruch an einen Träger | — |
| Z-13 | 014 V-1 | „make gates grün“ ohne Beleg | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel wie Z-03 | — |
| Z-14 | 014 V-2 | H-4 (gelöschte Identität bei anderem Korrelationsmerkmal) offen; Träger slice-009 nennt SPEC-356 Nr. 3 f) nicht, Verantwortlicher fehlt | Ausgang trägt nicht | slice-009 (open) | bestehender Slice erweitern: slice-009 | P2 |
| Z-15 | 014 V-3 | Paarungen ungesetzt; Lerneintrag nennt keine `LH-*`-Kennung | Beleg fehlt | keiner | nur benennen (nicht nachholbar): Archiv; die Spec-Lücke ist durch Korrektur geschlossen | — |
| Z-16 | 014 V-4 | „14 Agentenminuten“ ohne Messung, falsche Vergleichshälfte | Beleg fehlt | keiner | nur benennen (nicht nachholbar) | — |
| Z-17 | 014 V-5 | Ungelesener Rest des Gebiets (SPEC-333, 343, 334, 380, Fehlercode-Tabellen, ADR-Alternativen) ohne Träger; Risiko trat ein, steht auf „weiter offen“ | Entscheidung des Menschen nötig | keiner | siehe E4 | E4 |
| Z-18 | 014 V-6 | M-1 bis M-10, L, I stehen unverändert im Bestand, „für den Bau“ ohne Slice-Kennung; M-3 widerspricht [LH-FA-49](../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) (Lastenheft gilt) | Ausgang trägt nicht | Zuordnung nur als Teil „Identitäten, Governance, Quellen“ in der Ergebnisnotiz wave-009 | Ausgang im Register nachziehen: Teil → Welle der Roadmap mit Kennung (Nachtrag), M-3 dort als Lastenheft-Vorrang benennen | P2 |
| Z-19 | 015 V-1 | Kästchen der Paarungen offen, Welle-Closure vermerkt die Prüfung nicht | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel wie Z-15 | — |
| Z-20 | 015 V-2 | „make gates grün“ ohne Beleg | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel wie Z-03 | — |
| Z-21 | 015 V-3 | Lerneintrag „benannte Spec-Lücke“ ohne `LH-*`-Kennung | Beleg fehlt | keiner | nur benennen (nicht nachholbar) | — |
| Z-22 | 015 V-4 | Unabhängigkeit des Review-Laufs und Wortgleichheit der Ablage nicht belegbar | Beleg fehlt | keiner | nur benennen (nicht nachholbar) | — |
| Z-23 | 015 V-5 | Risiko-Ausgang „weiter offen“, obwohl der Eintritt im eigenen Beleg steht | Ausgang trägt nicht | Register `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross` (verkörpert) | nur benennen: der Ausgang trägt in der Form, sagt weniger als der Beleg | — |
| Z-24 | 015 V-6 | „15 Agentenminuten“ ohne Messung, Vergleich uneinheitlich | Beleg fehlt | keiner | nur benennen (nicht nachholbar) | — |
| Z-25 | 015 V-7 | Form von Bericht und Plan-Kopf weicht von Leitfaden und Vorlage ab | Beleg fehlt | keiner | nur benennen (nicht nachholbar) | — |
| Z-26 | 015 V-8 | Register-Beleg nennt eine Teilmenge der Findings | Beleg fehlt | Register `BEO-ALL/zusage-ohne-prueffall` | nur benennen: der Zähler zählt Dateien, der Wortlaut ist enger als der Bericht | — |
| Z-27 | 015 V-9 | 015 M-6 (überholter Auftrag lässt Zuordnung bestehen), N-I-2 (Vault-Variante N nicht als eine Form gemessen), N-M-8 (Rest von H-4): kein Slice | Spec-Lücke | keiner (Ergebnisnotiz wave-009: „Liest vor dem Bauen: Provisionierung“) | bestehender Slice erweitern: slice-060 (M-6; SPEC-225, SPEC-451) und slice-051 (N-M-8; SPEC-123); N-I-2 geht in die Zuordnung von Z-18 | P2 |
| Z-28 | 015 V-10 | Negativzeilen zu [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) bis 44 tragen nur so weit wie „Ungeprüft“ (SPEC-067, 120, 121, 202, 401, 407, 485) | Entscheidung des Menschen nötig | keiner | siehe E4 | E4 |
| Z-29 | 016 V-1 | Risiko „Gebiet zu groß“ eingetreten: SPEC-298 und SPEC-405 hat bis heute kein Lauf gelesen; Negativzeile zu [LH-FA-27](../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) sagt mehr als gelesen | Entscheidung des Menschen nötig | keiner | siehe E4 | E4 |
| Z-30 | 016 V-2 | 15 Finding-Klassen des Laufs übergeben, 3 im Register, 12 ohne Eintrag | Beleg fehlt | keiner | Ausgang im Register nachziehen (nach Abgleich mit vorhandenen Namen) | P1 |
| Z-31 | 016 V-3 | Negativbefund-Tabelle ist kein vollständiger Index der Findings | Beleg fehlt | keiner | nur benennen (nicht nachholbar) | — |
| Z-32 | 016 V-4 | Paarungen offen, Welle-Closure vermerkt die Prüfung nicht | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel wie Z-15 | — |
| Z-33 | 016 V-5 | Lerneintrag nennt Befund-Nummern statt `LH-*`-Kennung | Beleg fehlt | keiner | nur benennen (nicht nachholbar) | — |
| Z-34 | 016 V-6 | „make gates grün“, „13 Agentenminuten“, Freigaben ohne Beleg | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel wie Z-03 | — |
| Z-35 | 016 V-8 | „Behoben“ gilt in `spec/`; die Gates dazu (`threat-model-check` bis `api-compatibility-check`) fehlen im Makefile | nicht umgesetzt | Roadmap-Zeile wave-008-release | nur benennen: die Gates sind Lieferung von wave-008, nicht dieser Nacharbeit | — |
| Z-36 | 017 V-1 | Closure ohne Verifikation | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel wie Z-02 | — |
| Z-37 | 017 V-2 | Fünf Kennungen ohne Negativbefund ([LH-RB-08](../../../spec/lastenheft.md#lh-rb-08--scim-20-standard), [LH-RB-09](../../../spec/lastenheft.md#lh-rb-09--ldap-v3-standard), [LH-RB-11](../../../spec/lastenheft.md#lh-rb-11--jdbc-als-zugriffsschnittstelle-der-datenbank-ziele), [LH-RB-16](../../../spec/lastenheft.md#lh-rb-16--active-directory-zugriff), [LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)); die Welle zählt sie als gedeckt | Entscheidung des Menschen nötig | keiner | siehe E4 | E4 |
| Z-38 | 017 V-3 | X-1: Anleitung zur eigenen Policy nennt die Rechte der auslösenden Personen nicht; Anker unverändert | Spec-Lücke | keiner | neuer Slice | P7 |
| Z-39 | 017 V-4 | „make gates grün“ ohne Beleg | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel wie Z-03 | — |
| Z-40 | 017 V-5 | Paarungen offen; Lerneintrag ohne `LH-*`-Kennung | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel wie Z-15 | — |
| Z-41 | 017 V-6 | Ungelesen: zwölf Pflichtfall-Reihen, SPEC-057 und weitere; der Leitfaden schließt den Folgelauf aus | Entscheidung des Menschen nötig | keiner | siehe E4 | E4 |
| Z-42 | 017 V-10 | M-9 (keine Obergrenze der Fehlerrate in der Lastmessung) nicht behoben, nur „für den Bau“ | Ausgang trägt nicht | Zuordnung nur als Teil „Leistung, Usability, Observability, Keycloak-E2E“ | Ausgang im Register nachziehen (wie Z-18) | P2 |
| Z-43 | 017 M-16 | Metriken der Prüfpunkte sind die Quelle der Signaturausfall-Meldung; ohne Observability-Adapter fällt das Signal aus, kein Logeintrag ersatzweise | Spec-Lücke | keiner (Ergebnisnotiz wave-009: „Kein Slice führt …“) | bestehender Slice erweitern: slice-018 (Bedrohungsmodell; führt 017 M-7 schon) | P2 |
| Z-44 | 031 M-1 | Lerneintrag zu slice-032 ohne `LH-*`-Kennung; Anker-Paarung rot | Beleg fehlt | slice-032 (open; Bezug nennt [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) und [LH-FA-29](../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel)) | nur benennen (nicht nachholbar) | — |
| Z-45 | 031 L-1 | Ein Risiko trägt zwei Ausgänge | Beleg fehlt | keiner | nur benennen (nicht nachholbar) | — |
| Z-46 | 031 L-2 | Reviewter Stand der Nachschau ist kein Commit | Beleg fehlt | keiner | nur benennen (nicht nachholbar) | — |
| Z-47 | 031 L-3 | N-M-2 (Felder `approvalMode`, `approvals[]` in SPEC-079 und SPEC-074 fehlen) ohne bindenden Träger | Spec-Lücke | keiner | bestehender Slice erweitern: slice-069 (dieselben Gate-Berichte, SPEC-081 und SPEC-111; SPEC-079 und SPEC-074 kommen in seine Spec-Stellen) | P2 |
| Z-48 | 031 L-4 | Ergebnisnotiz wave-009 führt N-M-4 und N-M-6 als „kein Slice“; slice-034 hat sie am selben Tag behoben | Ausgang trägt nicht | slice-034 (done, behoben mit `6f9a931`) | Ausgang im Register nachziehen (Nachtrag in der Ergebnisnotiz wave-009) | P1 |
| Z-49 | 031 DoD 4, 10 | „make gates grün“ ohne Lauf; Paarungen: Anker rot | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel wie Z-03 und Z-15 | — |
| Z-50 | 031 Tabelle N-M-1 | SPEC-137 Nr. 11 c) (`reasonCode` bei zwei Teilen) unverändert, „im Bericht“ | Spec-Lücke | keiner | bestehender Slice erweitern: slice-065 (SPEC-137) | P2 |
| Z-51 | 031 Tabelle N-L-2 | SPEC-356 Nr. 3 f) „Verknüpfungen oder Sperren“: Deckung der Sperrvermerke offen, „ohne Folge“ | Spec-Lücke | slice-009 (open), nennt SPEC-356 nicht | bestehender Slice erweitern: slice-009 (zusammen mit Z-14) | P2 |
| Z-52 | 031 Tabelle N-L-3 | Anwenderdoku „Teilweise ausgeführt“ unverändert, „ohne Folge“ | Spec-Lücke | keiner | neuer Slice (zusammen mit Z-55 bis Z-57) | P6 |
| Z-53 | 031 Tabelle N-M-3, N-M-8, N-M-9, N-M-10, N-I-1, N-I-2 | Ausgang „im Bericht, Teil …“: der Slice, der den Teil baut | Ausgang trägt nicht | keiner (nur Teil-Name) | Ausgang im Register nachziehen (wie Z-18) | P2 |
| Z-54 | 034 V-1 | Mandantengrenze gilt nur bei überschneidungsfreier Festlegung; Restfall ohne belegte Entscheidung des Nutzers, [ADR-0018](../adr/0018-provisionierungsziele-connector-vertrag.md) `Proposed` | Entscheidung des Menschen nötig | [ADR-0018](../adr/0018-provisionierungsziele-connector-vertrag.md) (Proposed) trägt die Grenze mit Trigger | siehe E3 | E3 |
| Z-55 | 034 V-4 | N-L-1 bis N-L-4 und N-I-2 der Nachschau ohne Ausgang, vier stehen an `main` unverändert | Spec-Lücke | keiner | neuer Slice | P6 |
| Z-56 | 034 V-5 | `accountRef` beim Entfernen allein nach Namen: Festlegung und Orakel lesen sich verschieden | Spec-Lücke | keiner | neuer Slice (zusammen mit Z-55) | P6 |
| Z-57 | 034 V-2 | Paarungen ungesetzt, Prüfung nicht festgehalten | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel wie Z-15 | — |
| Z-58 | 034 V-3 | „make gates grün“ ohne dauerhaften Beleg | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel wie Z-03 | — |
| Z-59 | 035 HIGH-1 | Blockierendes Verdikt der Nachschau durch ungeprüfte Selbstkorrektur aufgelöst: SPEC-239 Nr. 2 d) „nie `VERIFIED`“, PSEUDO-E2E-019 | Ausgang trägt nicht | keiner | neuer Slice: Nachschau des geschlossenen Stands (Entscheidung selbst: E2) | P3 |
| Z-60 | 035 MEDIUM-1 | Spec-Lücke Tresorausfall: Auftrag nach ausgeführtem Entzug zählt weder als Versuch noch als Wiederholung; SPEC-119 Nr. 3 widerspricht sich | Spec-Lücke | keiner | neuer Slice | P5 |
| Z-61 | 035 MEDIUM-2 | [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) um eine Ausnahme abgeschwächt (Entzug braucht Klartext des Pseudonyms), ohne Entscheidung des Nutzers | Entscheidung des Menschen nötig | keiner | siehe E2 | E2 |
| Z-62 | 035 LOW-1 | „make gates grün“ ohne Beleg | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel wie Z-03 | — |
| Z-63 | 035 LOW-2 | Kopf und §3 des Plans folgen dem gebauten Stand nicht | Beleg fehlt | keiner | nur benennen (nicht nachholbar) | — |
| Z-64 | 035 LOW-3 | SPEC-119 Nr. 3 trägt für `VERIFIED` keinen Vorbehalt zum Tresorausfall mehr | Spec-Lücke | keiner | neuer Slice (zusammen mit Z-60) | P5 |
| Z-65 | 035 LOW-4 | Kriterium „Negative (Entzug ohne Zusatzwissen)“ lässt den Erfolg des ersten Auftrags offen | Spec-Lücke | keiner | neuer Slice (zusammen mit Z-60; ändert das Lastenheft, nach E2) | P5 |
| Z-66 | 035 DoD 9 | Paarungen nicht bestätigt: Anker rot (Lücke aus Z-60), Folge-Slice leer | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Anker gedeckt, sobald Z-60 einen Träger hat | — |
| Z-67 | 037 V-1 | Der geschlossene Stand ist nicht reviewt: Korrektur von N1 (HIGH) bis N3 entstand im Closure-Commit; [LH-FA-53](../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c), SPEC-506 Nr. 5, SF-E2E-002 | Ausgang trägt nicht | keiner | neuer Slice: Nachschau des geschlossenen Stands (zusammen mit Z-59) | P3 |
| Z-68 | 037 V-2 | M2 bis M7, L1, L2, L4 bis L6, N4 „liest der Slice, der den Adapter baut“; diesen Slice gibt es nicht | Ausgang trägt nicht | keiner | neuer Slice | P4 |
| Z-69 | 037 V-3 | Abschwächung von [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) für SuccessFactors ist Festlegung der Session; Rückführungs-Trigger eingetreten; Voraussetzung „Mandant mit Employee Central“ ohne Beleg | Entscheidung des Menschen nötig | [ADR-0066](../adr/0066-sap-successfactors-quelle-und-ziel.md) (Proposed; Annahme ist Startbedingung von wave-006) | siehe E1 | E1 |
| Z-70 | 037 V-4 | Risiko-Ausgang „weiter offen“ zählt nicht: `evidence/slice-037.md` fehlt in `BEO-ALL/empfehlung-auf-ungepruefter-annahme` | Ausgang trägt nicht | Register (Verzeichnis liegt, nur `slice-031.md`) | Ausgang im Register nachziehen | P1 |
| Z-71 | 037 V-5 | Beleg zu [ADR-0066](../adr/0066-sap-successfactors-quelle-und-ziel.md) aus dem Repo nicht erneuerbar (Textfassung und Konverter nicht abgelegt) | Beleg fehlt | keiner | neuer Slice (zusammen mit Z-68) | P4 |
| Z-72 | 037 V-6 | Zwei Zahlen der Spezifikation (Seitengröße 1000, 300 000 Sätze) gehen über den eigenen Beleg hinaus | Spec-Lücke | keiner | neuer Slice (zusammen mit Z-68) | P4 |
| Z-73 | 037 V-7 | „make gates grün“ ohne Beleg im Slice | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel wie Z-03 | — |
| Z-74 | 037 I-3 | [ADR-0066](../adr/0066-sap-successfactors-quelle-und-ziel.md) `Proposed`; Folgepflicht gegenüber [ADR-0018](../adr/0018-provisionierungsziele-connector-vertrag.md) und [ADR-0026](../adr/0026-lebenszyklus-der-identitaet.md) (Ausnahmen für `successfactors`) und `Schärft:` unvollständig | Spec-Lücke | [ADR-0066](../adr/0066-sap-successfactors-quelle-und-ziel.md) selbst; Review `2026-12-02-adr-paket-iam.md` I-4 | Architect-Aufgabe (ADR) | P8 |
| Z-75 | 038 V-1 | Risiko „unerprobte Werkzeugannahmen“ als „entfallen“: neun Stunden nach der Closure löst [ADR-0069](../adr/0069-a-check-allein-als-architektur-pruefer.md) (`Proposed`) Stellen von [ADR-0014](../adr/0014-solid-und-architecture-fitness-functions.md) und [ADR-0001](../adr/0001-hexagonale-kotlin-module.md) ab | Ausgang trägt nicht | [ADR-0069](../adr/0069-a-check-allein-als-architektur-pruefer.md) (Accepted), [ADR-0074](../adr/0074-was-architecture-check-von-a-check-uebernimmt.md) (Proposed) | Ausgang im Register nachziehen (Nachtrag in der Ergebnisnotiz wave-010: eingetreten, Träger [ADR-0069](../adr/0069-a-check-allein-als-architektur-pruefer.md)) | P1 |
| Z-76 | 038 V-2 | Beobachtungs-Antwort „keine angefallen“ widerspricht §7; `evidence/slice-038.md` fehlt in `BEO-ALL/korrektur-erzeugt-neue-luecke` | Ausgang trägt nicht | Register (Verzeichnis liegt, `verkörpert`) | Ausgang im Register nachziehen | P1 |
| Z-77 | 038 L-1 | AGENTS.md §3.1 nennt die Build-Konfiguration nicht als Ort der Pins; Lücke ohne Träger, zum Teil geschlossen | Spec-Lücke | keiner | neuer Slice | P7 |
| Z-78 | 038 L-2 | Paarungen offen, Welle-Closure vermerkt die Prüfung nicht | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel wie Z-15 | — |
| Z-79 | 038 L-3 | `2a7d9a0` ändert den Plan eines anderen Slice, §3 und §7 nennen es nicht | Beleg fehlt | keiner | nur benennen (nicht nachholbar) | — |
| Z-80 | 038 L-4 | S1 (kein Pflichtfall: `referenceSearchBaseDns` öffnet nichts) und I3 (SEC-83 nennt den fehlenden Schlüssel nicht einzeln) ohne Ausgang | Spec-Lücke | keiner | neuer Slice (zusammen mit Z-55) | P6 |
| Z-81 | 038 L-5 | Satz in [ADR-0008](../adr/0008-generischer-framework-kern.md) nach dem geprüften Stand, vor dem Statuswechsel geschrieben | Beleg fehlt | keiner | nur benennen (nicht nachholbar): ADR `Accepted` | — |
| Z-82 | 038 L-6 | „make gates grün“ ohne Beleg | Beleg fehlt | keiner | nur benennen (nicht nachholbar); Regel wie Z-03 | — |
| Z-83 | 038 I-4 | Trigger-Audit der Closure deckt [ADR-0012](../adr/0012-maven-modularisierung-bom-versionierung.md) und [ADR-0057](../adr/0057-laufzeitversionen-je-baustein.md) nicht | Ausgang trägt nicht | keiner | Architect-Aufgabe (ADR) | P8 |
| Z-84 | Umschnitt F-1 bis F-3, I-1 bis I-8 | F-1 (Doku-Gate gegen SPEC-023): slice-077 §1 führt die Entscheidung. F-3 (Verweis auf slice-015): §1 sagt „kein Träger“. I-1, I-8: Ziel und Berichte 024 bis 027 liegen | Ausgang trägt nicht | slice-076, slice-077 (open) | erledigt (F-1, F-3, I-1, I-8); die übrigen INFO ohne Anspruch; F-2 siehe Z-85 | — |
| Z-85 | Umschnitt F-2 | Zehn Akzeptanzkriterien in drei Zeilen; nach der Teilung trägt slice-076 sieben in drei Zeilen, slice-077 drei | Ausgang trägt nicht | slice-076, slice-077 (open); §4 von slice-076 benennt die Rückführung | siehe E6 | E6 |
| Z-86 | Kurzberichte 024 bis 027 | Gegenstand an slice-076 übernommen, nichts verloren; Befunde stehen im Nehmer; die vier Pläne liegen in `done/` ohne eigene Lieferung | Entscheidung des Menschen nötig | slice-076 (open) | siehe E6 | E6 |

## Entscheidungen des Menschen

Keine dieser Entscheidungen nimmt diese Liste vorweg. Jede nennt, was offen ist, die Optionen und was folgt. Solange
sie fehlt, bleibt der Auftrag der betroffenen Pakete bedingt.

**E1 — Abschwächungen für SuccessFactors (Z-69).** Der Plan von slice-037 (§1, Archiv) hat drei Zusagen für das Ziel
`successfactors` abgeschwächt: [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) (Konten
hindern das Löschen nicht),
[LH-FA-32](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) (Gründe und Löschfrist wirken nicht) und
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung)
p) (kein erfasster Entzug). Dazu steht die Voraussetzung „Mandant mit Employee Central“ ohne Beleg. Nur Lesen und
Zurückschreiben hat der Nutzer entschieden. Das Lastenheft ist `Draft`,
[ADR-0066](../adr/0066-sap-successfactors-quelle-und-ziel.md)
ist `Proposed`.

- (a) Bestätigen: die Abschwächungen bleiben, als eigene, reviewte Änderung des Lastenhefts mit Version-Bump;
  [ADR-0066](../adr/0066-sap-successfactors-quelle-und-ziel.md) darf angenommen werden. Folge: P4 ohne Rücknahme, P8
  nimmt [ADR-0066](../adr/0066-sap-successfactors-quelle-und-ziel.md) an.
- (b) Widerrufen: die drei Zusagen gelten auch für `successfactors`; Spezifikation, Prüffälle und ADR werden an das
  Lastenheft angepasst. Folge: P4 trägt die Rücknahme als Liefer-Punkt, wahrscheinlich mit Mehrarbeit am
  Adapter-Entwurf.
- (c) Teilen: je Anforderung getrennt entscheiden (die drei sind unabhängig). Folge wie (a) oder (b) je Zeile.
- (d) Vertagen: Stand bleibt `Draft`/`Proposed`; die Annahme von
  [ADR-0066](../adr/0066-sap-successfactors-quelle-und-ziel.md) hält `wave-006-adapter` auf (Startbedingung).
  Folge: P4 läuft ohne die Abschwächungen, P8 ohne [ADR-0066](../adr/0066-sap-successfactors-quelle-und-ziel.md).

**E2 — Entscheidungen der Session in slice-035 (Z-59, Z-61).** Die Closure ersetzte die Regel für den Entzug bei
Tresorausfall durch „nie `VERIFIED`“ (SPEC-239 Nr. 2 d)) und schwächte
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) um die
Ausnahme „Entzug braucht Klartext des Pseudonyms, solange das Zusatzwissen fehlt“ ab. Der Nutzer hat nur den
Mindestumfang der Sperrliste entschieden. Berührt dieselbe Klausel p) wie E1; zusammen entscheiden ist sinnvoll.

- (a) Bestätigen: beide Festlegungen bleiben; P3 prüft den Wortlaut, P5 schärft SPEC-119 und das Kriterium.
- (b) Die Ausnahme in p) streichen und die Spezifikation an die Zusage anpassen (Entzug ohne Klartext bleibt Pflicht).
- (c) Die Regel „nie `VERIFIED`“ zurücknehmen und die frühere Ausnahme („`VERIFIED` ohne Bedarf an der Auflösung“)
  wiederherstellen, mit Review (Nachschau-Verdikt war „blockierend“).

**E3 — Mandantengrenze bei geteilter LDAP-Gruppe (Z-54).** Nennt der Betreiber eine gemeinsame Gruppe für zwei
Mandanten, entfernt ein Principal von A Namensverweise (`memberUid`), die B gehören. Lastenheft
([LH-FA-29](../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h)) und
[ADR-0018](../adr/0018-provisionierungsziele-connector-vertrag.md) nehmen es
als Grenze mit Trigger hin; eine Entscheidung des Nutzers dazu fehlt.

- (a) Akzeptieren: [ADR-0018](../adr/0018-provisionierungsziele-connector-vertrag.md) nimmt die Grenze mit ihrem Trigger
  an (P8); [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) bleibt.
- (b) Folge-Slice für die Erkennung von Überschneidungen der Festlegungen; das Lastenheft sagt es dann zu.
- (c) Das Lastenheft verschärfen: die Grenze gilt auch bei geteilten Gruppen (Änderung des Vertrags, Version-Bump).

**E4 — Ungelesenes der Spec-Reviews (Z-17, Z-28, Z-29, Z-37, Z-41).** Die Spec-Reviews ließen Teile ihres Gebiets
ungelesen: fünf Kennungen ohne Negativbefund, SPEC-298, SPEC-405 und weitere Abschnitte, zwölf Pflichtfall-Reihen.
Der Reviewer-Leitfaden ([MR-005](../../../harness/conventions/MR-005-spec-review.md)) kennt keinen Folgelauf; die Welle
zählte „alle 106 Anforderungen“ als gedeckt.

- (a) Restlauf: der Planner schneidet Prüf-Slices (Gebiete höchstens 3.000 Zeilen, je ein Bericht); der Leitfaden
  bekommt eine Zeile zum Restlauf (P9).
- (b) Bewusst ungeprüft lassen: die Welle, die den Teil baut, liest ihn vor dem Bauen (Eintrag in ihrer Roadmap-Zeile,
  P2); die Ergebnisnotiz wave-009 trägt einen Nachtrag, dass „alle 106 mit Befund oder Negativbefund“ nur für die
  zählbare Hälfte gilt.
- (c) Mischung: Restlauf allein für Teile mit Folge für Sicherheit, Audit oder Mandantentrennung (SPEC-298,
  SPEC-405), der Rest nach (b).

**E5 — „.viper.sh installiert nur“ (Z-09).** Die Vorgabe des Nutzers beim Gerüst (slice-003) heißt womöglich, dass
das Einrichtungsskript keine Versionen vergleicht. Es vergleicht weiter, und SPEC-487 sagt es so.

- (a) Es vergleicht weiter: die Vorgabe ist ausgelegt als „installiert und prüft“; ein Satz in
  `harness/sensors/environment-check.md`
  hält es fest. Keine Änderung am Skript.
- (b) Es installiert nur: der Vergleich entfällt im Skript und bleibt in `make environment-check`; SPEC-487 und
  `.viper.sh` ändern sich.

**E6 — Die vier Sicht-Slices in `done/` (Z-85, Z-86).** `slice-024` bis `slice-027` liegen mit leeren Liefer-Punkten
und der Zeile `Gegenstand:` in `done/`; geliefert ist nichts, der Gegenstand liegt bei `slice-076` und `slice-077`
(beide `open/`, ohne Verantwortlichen). Der Bericht zum Umschnitt hält den Übergang für vertretbar (nichts verloren),
und die Baseline kennt ihn als Übernahme. Nach der Teilung trägt slice-076 sieben Akzeptanzkriterien in drei Zeilen.

- (a) Bleiben: die Übernahme gilt; slice-076 und slice-077 bleiben in `open/`. Offen bleibt, ob slice-076 weiter
  geteilt wird (Zustandsmaschinen | Abläufe und Telemetrie), damit die Zählung der Größenregel hält, oder der Operator
  den einen Slice mit der Rückführung aus §4 behält.
- (b) Zurück nach `open/`: die vier Pläne bleiben eigenständig, slice-076 und slice-077 entfallen oder gehen zurück.
  Folge: Doppelträger, solange nicht eine Seite entfällt; die Reihenfolge der Sicht-Arbeit muss neu gelegt werden.
- (c) Löschen: die vier Dateien entfallen. Folge: die Herkunft der zehn Liefer-Punkte steht nur noch in §3 von
  slice-076; Verweise der Ergebnisnotiz wave-001 und des Drift-Logs müssen nachgezogen werden.

## Arbeitspakete

Jedes Paket ist ein Slice oder eine Planänderung, trägt höchstens drei Liefer-Punkte und nennt Ziel, Dateien,
Reihenfolge und Rolle. *Rolle* nennt die Rolle, die die Arbeit tut; Review und Verifikation folgen nach
`.claude/commands/implement-slice.md` Schritt 22 und 24 und sind nicht jedes Mal aufgeführt. Die Verteilung auf
Maschinen macht der Orchestrator.

**P1 — Ausgänge nachziehen (Planner).** Ziel: Ergebnisnotizen und Register nennen die Ausgänge, die der Stand trägt.

- Liefer-Punkte: (1) Nachträge in drei Ergebnisnotizen: wave-001 (Z-01: Risiko 1 entfallen mit Messbericht §7
  p95 14,3 ms gegen 500 ms, Risiko 3 weiter offen im Register, Risiko 4 entfallen mit 39 Minuten aus slice-036),
  wave-009 (Z-48), wave-010 (Z-75); (2) Register: die Klassen aus Z-08 und Z-30 nach Abgleich mit den vorhandenen
  Namen, `evidence/slice-037.md` (Z-70), `evidence/slice-038.md` (Z-76); (3) Z-07: Closure-Kriterium in der Zeile
  wave-007 der Roadmap und Stand der Beobachtung.
- Dateien: `docs/plan/planning/done/wave-001-geruest-und-gates-results.md`,
  `docs/plan/planning/done/wave-009-spec-review-results.md`, `docs/plan/planning/done/wave-010-durchstich-results.md`,
  `docs/plan/planning/observations/BEO-ALL/zugesagte-versionsbreite-ungebaut/state.md`,
  `docs/plan/planning/observations/BEO-ALL/empfehlung-auf-ungepruefter-annahme/evidence`,
  `docs/plan/planning/observations/BEO-ALL/korrektur-erzeugt-neue-luecke/evidence`,
  `docs/plan/planning/in-progress/roadmap.md`.
- Reihenfolge: unabhängig; der Nachtrag zu wave-009 (Z-48) und P2 (1) berühren dieselbe Datei, P1 zuerst.
- Rolle: Planner.

**P2 — Träger mit Kennung (Planner).** Ziel: Jeder Befund, der „für den Bau“ oder „im Bericht“ stehen blieb, hat eine
Kennung als Träger, und sechs offene Pläne tragen ihre Befunde.

- Liefer-Punkte: (1) Zuordnung Teil → Welle der Roadmap (Z-18, Z-42, Z-53) als Nachtrag in der Ergebnisnotiz
  wave-009, mit der Zeile „liest vor dem Bauen“ in den Roadmap-Zeilen wave-003 bis wave-008; (2) sechs offene Pläne
  erweitern: slice-009 (Z-14, Z-51), slice-018 (Z-43), slice-051 und slice-060 (Z-27), slice-065 (Z-50),
  slice-069 (Z-47), je mit Befund-Kennung im Ziel oder in der DoD; (3) bei Entscheidung E4 (b) der Nachtrag, dass die
  Zählung der Welle nur
  die zählbare Hälfte deckt.
- Dateien: `docs/plan/planning/done/wave-009-spec-review-results.md`, `docs/plan/planning/in-progress/roadmap.md`,
  `docs/plan/planning/open/slice-009-missbrauchswege-identitaeten-und-quellen.md`,
  `docs/plan/planning/open/slice-018-bedrohungsmodell-zustellung-ports.md`,
  `docs/plan/planning/open/slice-051-provisionierung-schreibt-ihr-audit.md`,
  `docs/plan/planning/in-progress/slice-060-konto-und-sollzustand-der-provisionierung.md`,
  `docs/plan/planning/done/slice-065-keycloak-ziel-fuehrt-alle-arten-der-zuordnung.md`,
  `docs/plan/planning/open/slice-069-feldmenge-der-gate-berichte.md`.
- Reihenfolge: nach P1; Punkt (3) nach E4.
- Rolle: Planner (die Pläne ändern, nicht ausführen).

**P3 — Nachschau der ungeprüften Schlusskorrekturen (Implementer, als Prüf-Slice nach
[MR-005](../../../harness/conventions/MR-005-spec-review.md)).** Ziel: Der geschlossene
Stand von SPEC-239 Nr. 2 d) und der Austrittsregel von SuccessFactors ist von einer anderen Rolle gelesen.

- Liefer-Punkte: (1) Prüfbericht zu SPEC-239 Nr. 2 c) und d), SPEC-119 Nr. 3 und PSEUDO-E2E-018 und -019 (Z-59);
  (2) Prüfbericht zu [LH-FA-53](../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c),
  SPEC-506 Nr. 4 und 5 und SF-E2E-002 (Z-67).
- Dateien: `spec/specification.md`, `spec/lastenheft.md`, `docs/reviews` (ein Bericht je Slice-Nummer).
- Reihenfolge: vor P4 und P5, damit deren Korrekturen nicht auf ungelesenem Stand aufbauen; E2 ändert den Umfang von
  (1).
- Rolle: Implementer (ein Slice in `open/`, danach Reviewer-Lauf in frischem Kontext).

**P4 — Offene Befunde von SuccessFactors (Implementer).** Ziel: Die Befunde des Reviews zu slice-037 sind
abgearbeitet und der Beleg ist erneuerbar.

- Liefer-Punkte: (1) M2 bis M7, L1, L2, L4 bis L6 und N4 in Spezifikation, Prüffällen und Doku (Z-68); (2) die zwei
  Zahlen gegen den Beleg und die Erzeugung der Textfassung ablegen (Z-71, Z-72); (3) nach E1 (b) oder (c) die
  Rücknahme der Abschwächungen.
- Dateien: `spec/specification.md`, `spec/lastenheft.md`, `docs/plan/adr/belege/0066/README.md`,
  `docs/user/ziele-und-quellen.md`, `docs/user/betrieb-rechte-im-ziel.md`.
- Reihenfolge: nach P3 und nach E1; vor P8 ([ADR-0066](../adr/0066-sap-successfactors-quelle-und-ziel.md) nimmt den
  Stand).
- Rolle: Implementer.

**P5 — Tresorausfall schärfen (Implementer).** Ziel: SPEC-119 Nr. 3 und das Kriterium zu
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung)
sagen für den Entzug bei Tresorausfall dasselbe wie SPEC-239 Nr. 2.

- Liefer-Punkte: (1) Zähler und Versuch nach ausgeführtem Entzug in SPEC-119 Nr. 3 (Z-60); (2) Vorbehalt für
  `VERIFIED` an den Übergängen (Z-64); (3) Kriterium „Negative (Entzug ohne Zusatzwissen)“ (Z-65), Änderung des
  Lastenhefts.
- Dateien: `spec/specification.md`, `spec/lastenheft.md`, `docs/user/ziele-und-quellen.md`.
- Reihenfolge: nach P3 und nach E2; Punkt (3) ändert den Vertrag und ist eine eigene, reviewte Änderung.
- Rolle: Implementer.

**P6 — Reste der LDAP-Verweis-Funktionen (Implementer).** Ziel: Die Befunde der Nachschau zu slice-034 und die der
ADR-Durchsicht (slice-038) haben Festlegung und Pflichtfall.

- Liefer-Punkte: (1) N-L-1, N-L-3, `accountRef` allein nach Namen und N-I-2 in SPEC-501 Nr. 7, SEC-24 und LDAP-E2E-013
  (Z-55, Z-56); (2) S1 und I3: Pflichtfall zu `referenceSearchBaseDns`, SEC-83 mit dem fehlenden Schlüssel (Z-80);
  (3) N-L-2 im Lastenheft ([LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) Boundary), N-L-4 und
  „Teilweise ausgeführt“ in der
  Anwenderdoku (Z-52).
- Dateien: `spec/specification.md`, `spec/lastenheft.md`, `docs/user/betrieb-rechte-im-ziel.md`,
  `docs/user/ziele-und-quellen.md`.
- Reihenfolge: unabhängig; Punkt (3) ändert den Vertrag (eigene Änderung).
- Rolle: Implementer.

**P7 — Kleine Lücken (Implementer).** Ziel: Drei Befunde, die keinen Plan berühren, haben einen Slice.

- Liefer-Punkte: (1) Paketnamen je Modul in der Spezifikation (Z-10); (2) AGENTS.md §3.1 nennt die Build-Konfiguration
  als Ort der Pins (Z-77); (3) Anleitung zur eigenen Policy nennt die Rechte der auslösenden Personen (Z-38).
- Dateien: `spec/specification.md`, `AGENTS.md`, `docs/user/autorisierung-einrichten.md`.
- Reihenfolge: unabhängig; (2) ändert eine Hard Rule und braucht den Architect als Gegenleser.
- Rolle: Implementer.

**P8 — ADR-Nachzug (Architect).** Ziel: Die ADR-Folgepflichten aus den Verifikationen sind erfüllt.

- Liefer-Punkte: (1) [ADR-0066](../adr/0066-sap-successfactors-quelle-und-ziel.md): `Schärft:` und Folgepflicht
  gegenüber [ADR-0018](../adr/0018-provisionierungsziele-connector-vertrag.md) und
  [ADR-0026](../adr/0026-lebenszyklus-der-identitaet.md), Annahme nach E1 und P4
  (Z-74); (2) [ADR-0018](../adr/0018-provisionierungsziele-connector-vertrag.md) nach E3 annehmen oder eine Folge-ADR
  vorbereiten (Z-54); (3) Trigger-Audit von
  [ADR-0012](../adr/0012-maven-modularisierung-bom-versionierung.md) und
  [ADR-0057](../adr/0057-laufzeitversionen-je-baustein.md):
  bestätigen oder Folge-ADR (Z-83).
- Dateien: `docs/plan/adr/0066-sap-successfactors-quelle-und-ziel.md`,
  `docs/plan/adr/0018-provisionierungsziele-connector-vertrag.md`,
  `docs/plan/adr/0012-maven-modularisierung-bom-versionierung.md`,
  `docs/plan/adr/0057-laufzeitversionen-je-baustein.md`, `docs/plan/adr/README.md`.
- Reihenfolge: (1) nach E1 und P4, (2) nach E3, (3) unabhängig. Eine `Accepted`-ADR wird nicht überschrieben
  (AGENTS.md §3.5); (3) bestätigt allein, ein Wortlaut ändert sich nur durch Folge-ADR.
- Rolle: Architect.

**P9 — Restlauf der Spec-Reviews (Planner, bedingt).** Ziel: Das Ungelesene der Spec-Reviews hat einen Träger oder ist
ausdrücklich ungeprüft.

- Liefer-Punkte: (1) nach E4 (a) oder (c): Prüf-Slices schneiden (Gebiet höchstens 3.000 Zeilen) für die Kennungen aus
  Z-17, Z-28, Z-29, Z-37 und Z-41; (2) eine Zeile zum Restlauf im Reviewer-Leitfaden und in
  [MR-005](../../../harness/conventions/MR-005-spec-review.md), weil der Leitfaden
  heute keinen Folgelauf kennt; bei E4 (b) entfällt das Paket; der Nachtrag steht in P2.
- Dateien: `.harness/skills/reviewer.md`, `harness/conventions/MR-005-spec-review.md`; die neuen Slices entstehen
  unter `docs/plan/planning/open/`.
- Reihenfolge: nach E4; die Prüf-Slices vor dem Bau der Welle, die den Teil baut.
- Rolle: Planner (Schnitt), Architect (Leitfaden).

## Reihenfolge der Pakete

```text
E1, E2, E3, E4, E5, E6 (Operator)  ->  bedingte Pakete: P4, P5, P8, P9
P1 -> P2
P3 -> P4 -> P8 (Punkt 1)
P3 -> P5
P6, P7: unabhängig
```

P1, P2, P6 und P7 können sofort beginnen; P3 beginnt ohne Entscheidung, sein Umfang folgt E2. E5 und E6 halten kein
Paket auf; E5 ändert höchstens eine Zeile in `harness/sensors/environment-check.md` und `.viper.sh`, E6 den Zustand
von vier Dateien unter `docs/plan/planning/done/`.

## Zählung

86 Zeilen. Je Art:

| Art | Zeilen |
|---|---|
| nicht umgesetzt | 1 |
| Beleg fehlt | 42 |
| Ausgang trägt nicht | 16 |
| Spec-Lücke | 17 |
| Entscheidung des Menschen nötig | 10 |

Je Vorschlag:

| Vorschlag | Zeilen |
|---|---|
| nur benennen (nicht nachholbar) | 34 |
| neuer Slice | 15 |
| Ausgang im Register nachziehen | 11 |
| Entscheidung des Menschen (siehe E) | 11 |
| bestehender Slice erweitern | 6 |
| nur benennen (kein Anspruch) | 5 |
| erledigt | 2 |
| Architect-Aufgabe (ADR) | 2 |

Je Paket (Spalte *Pkt*):

| Pkt | Zeilen |
|---|---|
| E1 | 1 |
| E2 | 1 |
| E3 | 1 |
| E4 | 5 |
| E5 | 1 |
| E6 | 2 |
| P1 | 8 |
| P2 | 9 |
| P3 | 2 |
| P4 | 3 |
| P5 | 3 |
| P6 | 4 |
| P7 | 3 |
| P8 | 2 |
| — | 41 |
