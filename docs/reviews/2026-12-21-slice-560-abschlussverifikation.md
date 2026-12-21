# Verifikation slice-560 — integrierte Festlegung und Übergabe an 572

**Datum:** 2026-12-21 · **Rolle:** Verifier (OpenAI Codex)

**Normstand:** `e6582ee75209f51dcea74f44a21e577029631d23`, Basis `daa7c4fa0`.

**Gate-Prüfstand:** `d1f92f0a3f5e62774fd46b2e308d1ef540eb974f` (sauber).

## Vertragsgrundlage

- DoD §2, Erwartungsmatrix §3, Closure-Trigger §5 sowie Risiken §6 des Festlegungsslice 560.
- [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md),
  [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) und
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md).
- SPEC-256 Nr. 1, SPEC-428 Nr. 3, 7 und 8, SPEC-441 Nr. 2 i) und 9, SPEC-446 Nr. 5,
  SPEC-279 Nr. 1, SPEC-299 Nr. 6, SPEC-101 und SPEC-514.
- [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- Baseline v7.0.0 · `regelwerk/modul-11-verification.md` und `regelwerk/modul-05-planning-harness.md`
  §Closure- und Lerneintrag-Regeln; [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4.

## Unabhängiger Abgleich der beiden Lieferpunkte

Der Diff `daa7c4fa0..e6582ee75` umfasst genau zwölf Dokumente unter `docs/` und `spec/`. Der bereits
angenommene Entscheidungsstand `367d32777` wurde gegengehalten. Der ADR-Text selbst unterscheidet sich
allein durch den Lifecycle-Link seiner Proposed-Historienzeile. Die Accepted-Historienzeile und der
ADR-Index belegen die Annahme. Der ursprüngliche gemeinsame
[Design- und Planreview](2026-12-20-slice-560-architektur-review.md) und die
[Nachschau R2](2026-12-20-slice-560-architektur-nachschau.md) liegen am Prüfstand vor. Die neue unabhängige
[Integrationsprüfung](2026-12-21-slice-560-normintegration-review.md) und ihre positive
[Nachschau](2026-12-21-slice-560-normintegration-nachschau.md) belegen den Abgleich beider Normstände.

Der gemeinsame Vertrag hält den laufzeitbezogenen Ausschluss und die vollständige historische Herkunft
zusammen mit dem bereits gelieferten vollständigen konstruktiven Modulnachweis. SPEC-428 Nr. 8 b) verlangt
beide Nachweise einschließlich der aktiven gemeinsamen Sperre aus c) und der aktuellen Leerheitsrelation
nach f). Die sechs konstruktiven Kausalaussagen sowie ihre regulären Adapter-, Struktur- und
Wirkungsbelege in g) sind erhalten. Die präzisierte Registrierungsfreigabe nach e) gilt für die
nichtleere Modulmenge. Bei leerer Menge gelten die übrigen normalen Initialisierungsschritte nach a)
und Nr. 3 c). Der Text der bereits angenommenen Entscheidung über den konstruktiven Modulnachweis ist
unverändert. Die Vertragslisten führen PERS-CT-30 zusammen mit den bisherigen PERS-CT-31 bis -33.
Lastenheft, produktive Quell-, Test- und Build-Dateien wurden vom Festlegungsslice nicht geändert.

| Zusage aus §3 von 560 | Verbindlicher künftiger Beleg in §2/§3 von 572 |
| --- | --- |
| Unabhängige Modulbindungen | Öffentlicher Portvertrag mit getrennten Bindungen, eigenem Anteil der Freigabe und unabhängigen Geltungsräumen. PERS-CT-30 am Double und am PostgreSQL-Adapter. |
| Geschützter Transaktionseinstieg | Reguläre schreibfähige Einstiege beider Kompositionen, Schutz bis zum Ende aufgenommener Arbeit, Registrierung und bestätigter Commit. |
| Bindungsverlust und Wiederanlauf | PostgreSQL-Fälle, reguläres Neustart- und Abschaltverhalten sowie Werkzeuglauf bei noch geschützter Arbeit. Fehlgeschlagene Aufnahme erhält ihren fachlichen Fehlerausgang. |
| Eigentümer- und Layoutnachweis | Installation, Schemawechsel und Restore mit belegter Herkunft, einschließlich gemeinsam getragener, früherer und Historientabellen. Fehlende Zuordnung lässt die Austragung gesperrt. |
| Lebenszyklus und Portpflicht | Leere/nichtleere Modulmenge, Fehler während der Initialisierung und nach READY, erneuter Start und reguläre Freigabe des eigenen Anteils. |
| Betrieb und Adapter | Versionierter neuer Port samt Signaturstand, Testkit, Adaptermigration, Beschreibung des Verbindungsbudgets, reguläre Umstiegsanleitung und vergleichbare Leistungsmessung. |
| Kausale Gegenbelege und Abschluss | Die bestehenden expliziten Orakel, reguläre Integration und tatsächliche Kompositionsfälle bleiben im Bauplan §3 sowie §5 zugeordnet. Die produktbezogenen Gate-, Mess-, Verifikations- und E2E-Pflichten sind dort verbindlich. |

Die sieben Zeilen der Entscheidungsmatrix sind durch diese konkreten Träger vollständig abgedeckt.
Der Bauplan besitzt drei Lieferpunkte, ist offen, führt beide Startvoraussetzungen 564 und 560 in
`done/` sowie den angenommenen Folgeentscheid auf main. Wellenplan und Roadmap führen denselben
Gegenstand. Die reguläre Implementierungs- und Abnahmearbeit gehört mit allen Belegen zu 572.

## Beobachteter Sensor- und DoD-Stand

Das tatsächliche Log `/tmp/560-normintegration-docs-r2.log` auf dem anschließenden unveränderten
Normstand zeigt 3294 geprüfte Dateien und 0 Befunde. Der Diff enthält ausschließlich Dokumente der
Ausnahme nach SPEC-542 Anm. 10 Nr. 6, keinen E2E-Auslöser nach Nr. 7. Die vorhandenen
Integrations- und Generatorstempel bleiben trotzdem an der Closure prüfpflichtig.

| DoD | Unabhängiger Stand |
| --- | --- |
| Gemeinsame Festlegung und Annahme | Bestätigt durch die eigene Norm- und Historienlesung. |
| Vollständige Übergabe der Bauorakel | Bestätigt durch direkten §3-vs.-§2/§3/§5-Abgleich mit 572. |
| `make gates` und gültige Integrations-/Generatorstempel | Bestätigt durch den tatsächlich erfolgreichen Schlusslauf auf `d1f92f0a3`. |
| Unabhängiges Review | Beide Reviewpaare vorhanden, Befunde geschlossen. |
| Closure-Notiz, Register, Risiken | Offen bis zur dokumentierten Auflösung. Der Messaufwand und die empirische Herkunftsverifikation bleiben Baupflichten in 572. |
| Wellenpaarungen | Prüfung bei Wellen-Closure nach Plan. |

## Tatsächlicher Gate- und Stempelabschluss

Der erste Vollgate auf `e6582ee75` endete bei `coverage-check` nach drei fremden Klassenkennungen in
wiederverwendeten Abdeckungsbelegen (`/tmp/560-normintegration-final-gates.log`). Die betroffenen
JDK21-Testeinheiten wurden über die reguläre festgelegte Stichprobe erneuert. Das dabei entstandene
Log `/tmp/560-coverage-resample.log` belegt `BUILD SUCCESSFUL in 58s` und je einen tatsächlichen
`stichprobe PASS` für `test-blf-engine-jdk21`, `test-blf-testing-jdk21` und
`test-referenzanwendung-jdk21`. Die erneute Coverage-Prüfung meldet 23 Module, davon 0 unter der
Untergrenze. Der nachgeführte Commit `d1f92f0a3` ändert gegenüber `e6582ee75` ausschließlich die
drei tatsächlich neu erzeugten Abdeckungsbelege. Der normative Inhalt und die übrigen Nachweise sind
unverändert erhalten.

Der tatsächliche vollständige Schlusslauf `/tmp/560-normintegration-final-gates-r2.log` auf
`d1f92f0a3f5e62774fd46b2e308d1ef540eb974f` meldet:

| Prüfeinheit | Tatsächliche Beobachtung |
| --- | --- |
| Doku-Gate | 3294 Dateien, 0 Befunde. |
| Architektur und SOLID | 0 Architektur-Befunde, 0 SOLID-FAIL. |
| Vertragsreport | 592/592 PASS, 0 FAIL. |
| Coverage | 23 Module, 0 unter der Untergrenze, 22 Messdateien. |
| E2E-Berichtssensor-Selbsttest | 60 Beispiele, 76 Mutationen PASS. |
| Stempelcheck | Selbstprobe und Stempel gültig, keine Integrations- oder Generator-Einheit ohne gültigen Stempel genannt. |
| Vollgate | `gates-passed.head` entspricht bytegleich dem tatsächlichen geprüften HEAD. Der Arbeitsbaum ist sauber. |

Der Schlusslauf bestätigt die gültigen Stempel gemäß SPEC-542 Anm. 10 Nr. 6 a). Der gesamte Diff
betrifft Dokumente und tatsächlich erzeugte Abdeckungsbelege. Dadurch wird kein E2E-Target ausgelöst.

## Verdikt

Die beiden Lieferpunkte des Festlegungsslice 560 sind vollständig bestätigt. Der verbindliche
Normstand, die Übergabe der regulären Bau- und Nachweispflichten an 572, die unabhängigen Reviewpaare
und der tatsächliche vollständige Gate-/Stempelnachweis liegen vor. Keine offenen fachlichen oder
technischen Verifikationsbefunde. Die Lifecycle-Closure kann nach Vervollständigung der §7-Notiz,
Risikoausgänge und Beobachtungsbelege durchgeführt werden. Der Planner trägt diese Ergebnisse ein,
anschließend gilt das vorgeschriebene Gate auf dem integrierten main-Stand. Bau und Produktnachweis
von 572 bleiben vollständig geschuldet.
