# Verifikation von slice-570 am 2026-12-20

**Prüfstand:** Hauptzweig-Vorgänger `ff91ed37f` mit dem Diff des Slice bis `aa7290750` und der
Nachschau in `7a8d1f3ce`. Rolle Verifier, GPT-6. Geprüft sind Plan §§1–8, Quellstand und Laufprotokolle.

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

## Fachliche Lieferpunkte

Die vier Festlegungen aus slice-558 betreffen Audit und Autorisierung nach
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) und
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).

- **F58.** Der Fall zu SPEC-222 Nr. 2 c) vergleicht die Prüfsummen der Formatbytes für 2⁵³,
  2⁵³ + 1 und `Long.MAX_VALUE` mit festen Sollwerten. Ein einzelnes Surrogat im Schlüsselbezeichner
  führt beim Bilden der Bytes zu einer Ausnahme. Der Tag nennt die Darstellung der Folgenummer.
  Der Aufruf des Signierers und die persistierten Wirkungen bei der Erzeugung gehören zu slice-514.
- **F59.** Beide Schreiber prüfen alle Entwürfe vor dem ersten `AuditLog.append`. Die Kopplungsfälle verlangen
  am öffentlichen Einstieg für ein fremdes zweites Ereignis in beiden Ketten genau `ScopeViolation`,
  für 2⁵³ genau `IllegalArgumentException`. Schon ein Aufruf des Speicherports lässt diese Fälle scheitern.
  Der Core-Fall prüft auch beide zulässigen Zahlgrenzen, ungültigen Unicode und die zuvor angefügten Ereignisse.
  Die Tags entsprechen SPEC-440 Nr. 6 d) und SPEC-441 Nr. 2 g). Der Fall zu SPEC-314 Nr. 4 c) prüft
  zulässige verschachtelte Werte und die Abweisung unzulässiger Werte beim Bilden der Governance-Daten.
- **F60.** Bei einem Abbruch in Lesesicht oder Policy erhält der Aufrufer denselben Fehler. Der Fall prüft
  die vollständige Lognachricht mit `ABORTED` in beiden Ergebnisfeldern, leerem Code, ohne Parameterwerte und
  ohne angehängten Fehler. Er trägt SPEC-382 Nr. 1 b) und SPEC-128. Das Orakel beobachtet den Autorisierungsschritt.
- **F61.** Bei normalem und bei werfendem Handler bleibt der Code für die inaktive Identität `ACCESS_DENIED`,
  beim Providerausfall `POLICY_UNAVAILABLE`. Der Handler erfasst jeweils den Schreibversuch. Beide Fälle
  tragen SPEC-382 Nr. 2 f). Der DENY-Fall umfasst den Aufruf mit und ohne Policyfrage.

## Plan, Diff und Laufnachweise

- Der fachliche Diff entspricht §3 samt Nacharbeit. Der Testschreiber von PostgreSQL und der gemeinsame Portfall
  decken F-1 des [Erstberichts](2026-12-20-slice-570-abweichungen-von-blf-security-angleichen.md#findings).
  Die [Nachschau](2026-12-20-slice-570-nachschau.md#findings) schließt F-1. Beide Schreiber melden
  denselben Ausnahmetyp vor dem Schreiben. Die Spezifikation und die öffentlichen Portsignaturen sind unverändert.
  Sensorindex und Beschreibung von `make test` nennen die hinzugekommenen Prüfungen. `git diff --check` ist sauber.
- Die JUnit-Berichte beider Rotproben weisen auf JDK 21 und 25 den falschen Ausnahmetyp aus.
  Beim Core nennt der Stack `ChainedAuditWriter.validate`, beim Testschreiber `Kettenglieder.append`.
  Der jeweils erste fremde Mandant genügt für den beobachteten Abbruch des Falls.
- `make spec-abdeckung` meldet 2828 Fälle mit Kennung, 592 Festlegungen ohne Nachweis und null Formbefunde.
  Die Fallliste führt die geprüften Zuordnungen mit PASS. Die eingecheckte Matrix zählt für SPEC-440
  79 Unit-Fälle und für SPEC-441 242 Unit-Fälle sowie 88 Integrationsfälle.
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
- Das Gate-Protokoll des integrierten Stands endet mit gültiger Stempel-Selbstprobe. `make stempel-check`
  nennt keine Integrations- oder Generatoreinheit ohne gültigen Stempel. Das Integrationsprotokoll weist
  `integration-blf-persistence-postgresql-jdk21` als gelaufen mit PASS aus. Sein Hash stimmt mit dem
  eingecheckten Stempel überein. Diese Bestätigung stützt sich auf die Originalprotokolle des Laufs.
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md)

## Verdikt und Übergabe

Beide fachlichen Lieferpunkte sind bestätigt. Kein offener Verifikationsbefund an der Implementierung.
Die Änderung unter `referenzanwendung/src/test/` erfüllt den E2E-Auslöser nach SPEC-542 Anm. 10 Nr. 7.
Die Slice-Closure fährt die Targets seriell am integrierten Stand und trägt je Target Exit und Commit in §7 ein.
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)

Für die Closure sind außerdem Fallname, Vertragsstelle und Ergebnis je Nummer, Lerneintrag,
Registerentscheidung und Ausgang des Klassenpfad-Risikos in §§6–7 offen. Die geänderten Stempel
belegen den Eintritt dieses Risikos. Die drei Paarungen prüft die Wellen-Closure.
