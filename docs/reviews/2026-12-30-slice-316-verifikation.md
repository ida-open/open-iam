# Review-Report: slice-316 — Verifikation — 2026-12-30

**Review-Art:** Unabhängige Verifikation nach Modul 11 gegen Lieferpunkte, Spezifikation und Entscheidungen.

**Gegenstand:** slice-316-explizite-archivabschaltung-anbinden. Gemeinsamer Vorfahr auf
`main` ist `f83995433`. Der Vergleich der Git-Bäume `64a22ea18f12dfa92672b1b4175b8157e3adf5e9`
und `2becd5c81ad51b76f7e89e038d3a176194c20d32` grenzt die Lieferung gegenüber den bereits
eingebundenen parallelen Arbeiten ab. Der zweite Baum enthält die Korrekturen des ersten Reviews.

**Rolle:** Verifier gemäß `.claude/agents/verifier.md` · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- Plan slice-316 §§1 bis 8, Übergabe des Implementers, Erstbericht und Nachschau vom 30. Dezember,
  Grenzen von slice-315 sowie Zuordnung der offenen Teile zu slice-458 und slice-522.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) mit den beiden Grenzen
  zur Ablage, [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) und
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a).
- SPEC-411 Nr. 2, 3 und 10, SPEC-428 Nr. 1 und 3 bis 6, SPEC-352, SPEC-354, SPEC-446, SPEC-123,
  SPEC-222 Nr. 5, SPEC-362 Nr. 5, SPEC-422, THR-057, SEC-70 und E2E-029. ARC-097, ARC-100,
  ARC-102 und ARC-103.
- [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
  [ADR-0056](../plan/adr/0056-ausdrueckliche-initialisierung-und-integrationen.md),
  [ADR-0153](../plan/adr/0153-vollstaendige-anzahl-ausstehender-loeschprotokolleintraege.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md). `AGENTS.md`,
  `harness/README.md`, `harness/conventions.md` §Kritikalität von DoD-Punkten,
  `.claude/commands/implement-slice.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`.

## DoD und Entscheidungen

| Punkt | Urteil und geschützte Eigenschaft | Beleg |
|---|---|---|
| 1. Richtlinie und Bindung | Bestätigt, sicherheitskritisch. Ein stiller Wechsel des Profils umgeht den Schutz nach Restore. | `Basiskomposition` prüft die Portpflichten vor `ArchiveSettings.validate` und vor dem Verbindungsvorrat. `ArchivstartTest`, `ArchiveSettingsTest`, FLC-SC-04 und die Abweisungen von E2E-029 prüfen A1 bis A11. |
| 2. Abschaltung | Bestätigt, sicherheits- und korrektheitskritisch. Eine unbelegte Abschaltung oder verlorene Einträge gefährden die Nachweisbarkeit und den späteren Schutz. | `ArchiveState.record`, `ArchivbetriebTest`, `RestoreStartReihenfolgeTest` und `ArchivabschaltungPostgresTest` prüfen T1 bis T3, T6, B1 bis B4, R1 und M1. Der Bericht umfasst hier die beiden Archivfelder der Komposition. |
| 3. Wiederanschluss | Bestätigt, sicherheits- und korrektheitskritisch. Ein vorzeitiger Start könnte gelöschte Objekte oder beendete Sperren wieder wirksam machen. | `IdentityArchiveStartup.initialize`, `ActiveArchive` und die Startfälle prüfen T4, T5, R2, W1 bis W3 und M2. Die bestehende Kette bindet die Kennung auch nach einem fehlgeschlagenen Anwenden. |
| Tags und Matrix | Bestätigt, redaktionell | Der Lauf nach dem Merge meldet null Formbefunde. Die Fallliste nennt alle sechs Archivfälle über ihre Anforderung. Die Matrix enthält E2E-029 einmal und SEC-70 viermal. Den Erfolg der Fälle belegt der Laufbericht. |
| Zusätzlicher Embedded-Lauf | Bestätigt | Sauberer Lauf `openiam-durchstich-4066040-20800`, Exit 0. Die Archivklasse hat sechs bestandene Fälle ohne Auslassung. |
| SEC-70, S1 bis S4 | Bestätigt, sicherheitskritisch wegen THR-057 | Getrennte negative Orakel für fehlende Entscheidung, Laufzeitausfall, gemeinsame Datenbank und Wiederanwendung ohne Restore-Angabe. Gegenproben unten. |
| Gates und Stempel | Bestätigt am Prüfbaum | `make gates` und `make stempel-check` mit Exit 0. Keine Integrations- oder Generatoreinheit ohne gültigen Stempel. |
| Review und Bedienung | Inhaltlich bestätigt | Nachschau F-1 bis F-6 ohne offenen Befund. `betrieb-restore.md` und `komposition.md` erklären Profil, Eingaben, Migration, unveränderte Kennung, Ausfall und Risiken. Die Berichte sind zur Ablage in `docs/reviews/` übergeben. |
| E2E an der Closure | Ausstehend | `make e2e-embedded` und `make keycloak-e2e-embedded` nacheinander auf dem Lieferstand nach [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md). Der zusätzliche Lauf zählt allein für die Übergabe. |
| Abschlussarbeiten | Ausstehend | Berichte verankern, §6 mit den drei Risikoausgängen und §7 mit Lerneintrag und Beobachtungsregister ausfüllen. Die Prüfung der drei Paarungen gehört zur Wellen-Closure. |

## Plan und tatsächlich ausgeführte Schritte

Die betroffenen Dateien und Rollen entsprechen §3. Das Richtlinienobjekt liegt im BLF-Port, der Zustand
in der Ressource von `blf-engine` mit Zugriff über `RecordStore`. Die Komposition nimmt die beiden Ports
als gebundene Adapter entgegen. Eine separat übergebene `ArchiveDatabaseConfiguration` prüft die
Engine über ihr Bindungsmerkmal. Die Signatur und beide JVM-Konstruktorformen folgen den Eingängen.
Die Lesung des Kettenkopfs bleibt in der Kettenrolle. `PostgresAuditHead` vergleicht Kennung und Wurzel.

Die DoD-Zeilen wurden gegen §1, die Liste „Benannt statt gebaut“ und die Grenzen von slice-315 geprüft.
Der aktive Weg bleibt der Standard. Die Ausnahme zur Mandantenlöschung ohne `purge` in E2E-029
trägt slice-458. Den vollständigen Lebenszyklus, E2E-043 und den Zugriff vor und während der
Initialisierung aus SEC-70 trägt slice-522. Weitere Kompositionen, Einschränkungsprotokoll und
Reparaturport bleiben bei slice-512, slice-534 und slice-590. Eine Aussage zur gemessenen
Wiederherstellungsdauer oder zum Betrieb mit uneinheitlicher Konfiguration enthält das Urteil nicht.

### Nachgerechnete Fälle und rote Gegenproben

- Bei fehlender Bindung im aktiven Profil gewinnt der Portfehler. Bei Abschaltung bleiben die
  Suchschlüssel Pflicht. Beide Eingänge prüfen jeweils 1 und 128 Zeichen als zulässig sowie fehlende,
  leere, 129 Zeichen lange und alphabetfremde Verweise. Die Proben `f6config` und `f6policy` treffen
  genau den Grenzfall beim Kürzen der Konfiguration beziehungsweise beim Abweisen von 128 Zeichen im Code.
  `u1` bis `u4` belegen unter anderem die einzelnen Bindungen und den Vergleich beider Angaben.
- A, A, B erzeugen drei Installationsereignisse und drei Warnungen. Die eine Zeile führt zuletzt B.
  Pro Mandant bleibt eine 301 Sekunden alte Löschung ausstehend. Die Proben `u11`, `u12`, `u14`
  und `u15` treffen Akteur, Geltungsraum, Objektkennung und zusätzliche Rückstandsmeldung.
  Bei getrennten Transaktionen liest der Rückrollfall in `u16b` nach dem Auditfehler eine Zeile statt null.
- E2E-029 zählt in zwei Mandanten eine Löschung, SET und CLEAR der ersten Sperre und ein weiteres SET.
  Ohne CLEAR zählt `b1` drei statt vier. Nach Rücksetzen auf die Sicherung ist der Rückstand null.
  Erneutes Löschen und Setzen ergeben zwei. Nach der Übertragung steht jeder Eintrag einmal in der
  getrennten Ablage. Das erneute Zurücksetzen führt beim aktiven Start zur Löschung und zur Sperre.
  Die wieder angewandte Löschung erzeugt einen ausstehenden Eintrag. Bei `w2` fehlt die Löschung
  bereits in der Ablage. Der Zeitablauf des separaten Ausfallfalls unter dieser Mutation zählt nicht.
- Mit Restore-Angabe stehen `AUDIT_RESTORE` und Prüfpunkt zwischen den beiden Abschaltungen.
  Die Kettenprüfung erfasst das letzte Ereignis. Dieselbe Angabe beim Wiederanschluss erzeugt kein zweites
  Restore-Ereignis. Ohne Restore-Schritt fehlen in `u14` beide mittleren Ereignisse.
- Nach einem Lesefehler ist der Abschaltzustand bereits entfernt. Der Rückstand bleibt erhalten.
  Ein vorzeitiger Transport trifft in `u14` die verbotene Anmeldung, das vorzeitige Bestätigen in
  `u15` das Feld `archived`. Im Vorzustand `f1red` fehlt die Abweisung der anderen Kennung sowohl
  nach Lesefehler als auch nach Erfolg. In `f1green` bestehen beide Folgen mit anschließendem regulärem Start.
- Beide parallelen Starts warten am gleichen Schlüssel. Beim Abschalten bleiben eine Zeile und zwei
  Ereignisse, beim Einschalten genau ein Bericht mit `reenabled` und Warnung. Ohne Sperre führen
  `s134` und `s1b` zu Primärschlüsselverletzung beziehungsweise Konflikt.
- S1 erhält in `s134` und `s1b` bei automatischer Abschaltung beziehungsweise Ersatzbegründung
  einen unerwartet erfolgreichen Start. S2 findet in `s2disable` nach dem Ausfall ein Installationsereignis
  und in `s134` die abgemeldete Altersmetrik. S3 vermisst in `s134` bei geänderter Katalogabfrage
  die Abweisung der gemeinsamen Datenbank. S4 findet ohne Wiederanwendung in `s134` das gelöschte
  Objekt und in `s4mark` die beendete Sperre. Ohne Beachtung von `ClosedMark` lebt die Sperre bereits
  beim Wiederanschluss in `s1b` wieder auf.

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| BLF-Port, Engine, Kettenrolle und Identity | Die Eingangsprüfung, das atomare Schreiben und der gemeinsame vollständige Zähler entsprechen [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) und [ADR-0153](../plan/adr/0153-vollstaendige-anzahl-ausstehender-loeschprotokolleintraege.md). |
| PostgreSQL und Migration | Das Paar `archive-state-upgrade` legt die Tabelle mit Primärschlüssel und Pflichtspalten an und entfernt sie auf dem Rückweg. Der Katalogvergleich erkennt das entfernte `NOT NULL` an `justification`. Die unmutierte Upgrade-Klasse besteht. |
| Referenzanwendung und Testkit | Reihenfolge, Schranken für den Transport und E2E-Zuordnung stimmen mit dem beschriebenen Teilumfang überein. Das gebundene Double prüft die Vertragsfälle mit gezielten Verletzungen. |
| Sensoren, Stempel und Anleitungen | Die Zeilen und Beschreibungen sind angepasst. Das gemeinsame Protokoll bestätigt 637 Vertragsfälle, die fünf Integrations- und DDL-Einheiten mit übernommenem PASS und 3968 geprüfte Formen je JDK ohne Befund. |

Eigener Archivabzug des festen Prüfbaums und `git diff --check` ohne Befund. Geprüft wurden die
übergebenen Originalprotokolle, Mutationsdiffs, Fehlerauszüge, Fallliste, Laufnachweis und JUnit-Berichte.
Zwischen dem zusätzlichen Embedded-Lauf und dem Prüfbaum ändern sich ausschließlich Matrix, Stempel,
Planungs- und Dokumentationsdateien sowie die JVM-Sollform. Die Verifikation startete keine eigenen JVM-,
Docker- oder E2E-Läufe.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. Die drei Lieferpunkte sind im vereinbarten Umfang bestätigt.

**Übergabe:** An Planung und Closure. Die Abschlussläufe, der Stempelabgleich auf dem endgültigen Stand
und die Dokumentation der Closure bleiben separat zu belegen.
