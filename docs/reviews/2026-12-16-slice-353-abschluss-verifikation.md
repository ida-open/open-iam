# Verifikation zu Slice 353 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done und der Liefergrenzen.

**Gegenstand:** `slice-353`, veröffentlichte Anspruchsbasis `8d2ae51dc96687385a90ff8dfdacfdf98dd21b4c`,
technischer Prüfstand `72c73f7be9ee73fb7f27711c90792abb5c977a58`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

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

- Slice 353 §1–3 und §5–7, Welle 011 §3 und §5 sowie die Operatorfreigabe vom 16. Dezember für
  die Etappe mit gemessenem Rest. `SPEC-222`, `SPEC-256`, `SPEC-282`, `SPEC-352`, `SPEC-441`,
  `SPEC-458`, `SPEC-482`, `SPEC-538`, `SPEC-539` und `SPEC-542` Anm. 10.
- Audit, Integrität und Schemaableitung.
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung).
- Referenzkomposition, Messung und E2E-Träger.
  [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Unabhängiger Code-Review auf `72c73f7be`, `AGENTS.md` §4 und §6 sowie
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Kernidee. Die Verifikation liest feste
  Git-Objekte, Test-XML und beobachtete Laufquittungen im Slice-Worktree.

## Abgleich mit der Definition of Done

- **Versionswechsel.** Der gültige Plan bindet Quelle, Ziel, DDL und Bericht über unabhängig
  berechnete Digests und erreicht genau den ersten Verbindungsbezug. Jede einzeln abweichende
  Dateibindung und der fehlende Konvertierungsbeleg enden vor der Datenhaltung. Die Projektion
  vergleicht Quell- und Zielhistorien vollständig und hält die nullable Herkunftsspalte
  ausschließlich im Ziel. Abweichender Historienprimärschlüssel sowie eine verpflichtende
  Herkunft führen zur Abweisung ohne geschriebene Projektion.
- **Schemaeingänge.** Die zehn vorhandenen DDL-Kopplungsfälle halten die Bytevergleiche der
  Fixture-Artefakte. Die neue Legacy-Probe vergleicht Modulmenge und erwartete neutrale
  Tabellen. Bei fehlender DDL benennt die Ausnahme die Datei, der Verbindungslieferant wird
  nicht aufgerufen. Reale Tabellen, Indizes und das Verhalten des Berechnungsstand-Workers
  haben ihre benannten PostgreSQL-Träger.
- **Offline-Audit.** Die Unit-Probe übergibt je Mandant und Installation die dort bekannte
  Sequenz und liest die JSON-Ausgabe nach Geltungsraum. Ein Hinweis allein hält Status 0.
  `NOT_EXECUTED` und gewöhnlicher Datenhaltungsausfall ergeben Status 2, leere Befunde und
  fehlende Prüfgrenzen. Ein vom Prüfport gemeldeter `MANIPULATION`-Befund hat Status 1
  mit der gelieferten Auditkennung. Der Schlüsseldateifall hält geladen-leer und ungeladen
  getrennt. Gültige öffentliche Schlüssel bleiben je Bereich gebunden. Ein ungültiger
  Sequenzwert verhindert die teilweise Übernahme des ansonsten gültigen Bestands.
- **Physische Nachweisgrenze.** `RegistryTextUpgradeDurchstichTest` beobachtet beide
  Kataloge, Rücknahme und den übernommenen Altbestand. `ObjectVersionProvenancePostgresTest`
  trägt die erfolgreiche Herkunft und den erhaltenen Bestand bei Katalogabweichung.
  Die unmittelbare SQL-NULL-Beobachtung nach erfolgreichem Upgrade und die tatsächliche
  exklusive Sperrwirkung bleiben beim PostgreSQL-Produktträger offen.
  `AuditVerifierDurchstichTest` und der Persistenzadapter tragen die echte Kette und
  tatsächliche Betreiberaufrufe. Die Unit-Proben lesen regulär gelieferte Portberichte.
- **Nachschau.** Die Tags bleiben an den beobachteten normativen Teilzusagen. Ein rein technischer
  Prüfpfad ist im zugehörigen KDoc bezeichnet. Berichte mit bekannter Sequenz verwenden
  eigene Prüfgrenzen und den jeweils gebundenen Schlüsselbestand. Beide Reviewbefunde sind geschlossen.
- **Umfang.** Der technische Nettodiff umfasst 13 Dateien (+654/−21). `git diff --check`
  meldet keine Befunde. Die einzige Änderung produktiver Quellen ist die schmale
  Auswertungsnaht von `AuditChainVerification`. Ihr öffentlicher Einstieg bindet dieselbe
  Mandantenliste, denselben Prüfport und denselben Schlüsselbestand. Der Diff enthält
  drei neue Testsuiten, die zugehörige Sensorbeschreibung, Matrix, Stempel und Untergrenze.
  Die Etappe führt keine Klassenausnahme ein.

## Messung und Laufbelege

- Der fachliche Prüfstand `f05149fae` endete am 16. Dezember um 10:28:54 MEZ im Lauf
  `lieferkandidat/` mit Exit 0. Die XML-Suiten unter `final/` belegen je JDK 21 und 25
  sieben Upgrade-, zwei Schema-, sieben Offline-Audit- und zehn vorhandene DDL-Fälle
  ohne Fehler, Fehlschläge oder Auslassungen. `72c73f7be` übernimmt nur Matrix und Stempel.
- `make coverage-check` misst 597/1.187 Zeilen (50,2 %) und 331/749 Zweige (44,1 %).
  Gegenüber 422/1.187 sind 175 zusätzliche Zeilen abgedeckt. Die Sperrklinke ergibt 50 %
  statt 35 %. Gate-Konfiguration, `SPEC-539` und Historieneintrag stimmen überein. Das
  Wellenziel von 80 % benötigt beim vollständigen Nenner 950 gedeckte Zeilen. Der Rest
  von 353 Zeilen geht in die weitere Modulplanung.
- Die Matrix weist 2.338 Fälle mit Kennung, 505 Festlegungen ohne Nachweis und 0 Formbefunde
  aus. Die Integrationseinheiten zeigen dreimal `Einheit PASS`; deren Stempel und beide
  DDL-Stempel sind gegenüber der veröffentlichten Basis bytegleich.
- Das Vollgate auf `72c73f7be` lief von 10:29:18 bis 10:34:25 MEZ und endete mit Exit 0. Die
  Quittungen unter `final/` belegen 2.767 Doku-Dateien ohne Befund, 558 bestandene Vertragsfälle,
  22 bestandene Modulprüfungen, fünf gültige Integrations- und DDL-Einheiten und bestandene
  Sensor-Selbsttests. Die Umzugsbilanz zählt 2.709 Methoden an der Basis und 2.725 am Ziel, null
  Umzüge und null Befunde. Der unabhängig nachgerechnete Inhalts-Hash
  `a93f0afdde4ef699c210e85158a6676e5de3d129b6ee5725e46ed0b0b0c2a0d2` stimmt mit dem
  Gate-Stempel des sauberen Arbeitsbaums überein.

## Befund am Plan und Verdikt

Die fachlichen Zusagen, die Nachweisregel und die technischen Laufbelege sind verifiziert.
In §3 „Gelaufene Gegenproben“ und §7 „Implementer-Befund“ nennt der technische Plan noch
`126a600e3`. Der belegte Schlusslauf ist `f05149fae`. Die Planner-Closure verankert den
Schlusslauf, die offene physische Nachweisgrenze, die Risikoausgänge und den Register-/Lerneintrag.

Der Diff unter `referenzanwendung/` löst die beiden bestehenden E2E-Targets aus. Nach dem letzten
Main-Abgleich führt der Planner `make e2e-embedded` und anschließend `make keycloak-e2e-embedded`
auf dem festen Lieferstand aus. §7 verankert je Target den echten Commit und Exit 0. Vor
Veröffentlichung ist das Vollgate auf dem tatsächlichen sauberen Lifecycle-Liefercommit nachzuweisen.
