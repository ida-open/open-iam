# Verifikation für Slice 454 vom 2026-12-15

**Gegenstand:** `d6a975e58` auf Basis `266e85fe7`. Der geprüfte Produktstand ist `1e2bc207c`.
**Rolle:** Verifier · **Modell:** Codex.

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

## Prüfgrundlage

- Slice 454 §1 bis §7, die Grenzen aus Slice 346 und der unabhängige Code-Review.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) und
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), `SPEC-004` j), `SPEC-486`
  Nr. 1 und 1 a), `SPEC-510`, `SPEC-512` und `SPEC-542` Anm. 10.
- [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md), `AGENTS.md` und
  `v7.0.0` · `regelwerk/modul-11-verification.md`.

## Laufbelege

- **Rot am Ausgangsstand.** Die archivierten JUnit-Dateien auf dem veröffentlichten `c34ee8924` zeigen auf
  JDK 21 und 25 den falschen Restwert nach zwei Aufträgen und beim Worker 0 ns statt 999.999 ns. Der Lauf endete
  mit Exit 2 nach 328 s. Der Diff der Startprobe ändert allein die Testfälle und stellt so die alten Fehler fest.
- **Grün auf dem Fix.** Die archivierten JUnit-Dateien bestätigen je JDK 7 bestandene Runner- und 4 bestandene
  Worker-Fälle mit null Fehlern und Auslassungen. Der Vollgate-Beleg gehört zu `1e2bc207c` mit 558 bestandenen
  Vertragsfällen. Die fünf Integrations- und Generatorhashes im protokollierten Integrationslauf stimmen mit den
  Stempeln überein. `d6a975e58` ergänzt den Code-Review-Bericht.
- **Integrationsbeleg.** Das archivierte Vollgate meldet gültige Stempel. Den eigenen Nachlauf ohne Docker
  habe ich nach V-1 während `make test` beendet (Exit 143). Die nächste Verifikation rechnet die Stempel
  am korrigierten Stand nach.
- `git diff --check` ist auf dem geprüften Diff grün. Die Doku-Prüfung liest den Verifikationsbericht.

## Definition of Done

| DoD-Zeile | Stand und Beleg |
|---|---|
| Rest | V-1 bleibt offen. Gruppengröße, fälliger Rest nach einem übersprungenen Kandidaten und Abschlusszustände sind belegt. |
| Scope und Parallelität | Die Runner-Fälle prüfen später fällige, gültig geleaste, ruhende und fremde Aufträge sowie zwei gleichzeitige Aufrufe. |
| Wartezeit | JFR hält 1 ns, 999.999 ns und 1 ms am jeweiligen Worker fest. Null und negative Werte werden abgewiesen. |
| Fortsetzung und Schließen | Der Test beobachtet den nächsten Durchlauf bei Rest jeder Arbeitsart. `close` unterbricht einen Faden in seiner einminütigen Pause. |
| Gates und Integration | Der Implementer-Stand hat einen grünen Gate-Beleg. Die Verifikation am korrigierten Stand rechnet die Stempel nach. |
| E2E-Auslöser | Der Diff berührt keinen Pfad nach `SPEC-542` Anm. 10 Nr. 7. Die Slice-Closure hat daher keine E2E-Pflicht. |
| Rollen | Code-Review und Verifikation sind getrennt dokumentiert. |
| Öffentlicher Vertrag | Runner und Worker präzisieren die Umsetzung der vorhandenen Zusagen. Sensorbeschreibung und Abdeckungsmatrix sind nachgezogen. |
| Lerneintrag, Register und Risiken | §7 wartet auf V-1 und den Abschlussstand. Die beiden Risiken aus §6 brauchen jeweils einen dokumentierten Ausgang. |
| Paarungen | Anker, Folge-Slice und Register prüft die Wellen-Closure. |

## Befunde und Übergabe

**V-1 · Fälligkeit allein belegt keine Bearbeitbarkeit nach erfolgloser Übernahme.** `SPEC-486` Nr. 1 verlangt
für `more` weitere fällige und bearbeitbare Einheiten. Der bestehende Fall in `RecalculationLoadAuditTest.kt`
(„abgelaufene letzte Lease wiederholt ein Modell-Ladeaudit ohne Verbrauch des Versuchs“) zeigt, dass ein
vorübergehend nicht verfügbarer Modellstand die abgelaufene Lease unverändert lässt. Die Übernahme ergibt eine
leere Liste. Nach dem neuen `runTenant` genügt in `hasDueJobs` dieselbe fällige Zeile für `more=true`. Der Worker
überspringt dadurch in diesem Zustand die Pause, obwohl der Aufruf keine bearbeitbare Einheit gefunden hat.
Der neue Fall einer kürzeren Gruppe prüft einen tatsächlich bearbeitbaren Nachfolger. Der unverändert
zurückgestellte Auftrag erscheint dort nicht. Der Befund folgt aus dem vorhandenen Fall und dem Kontrollfluss.

**Plan gegen Diff.** Die Produktänderungen bleiben in Runner und Worker. Der vorhandene Speicherport hält die
Abfrage im jeweiligen Mandanten. Der Diff ändert weder SQL-Schema noch Arbeitslogik von Aktivierung und
Nachholen. OS-Wartegenauigkeit und Durchsatz bleiben außerhalb der DoD. Der Doku- und Stempel-Diff liegt im
geplanten Schnitt.

**Verdikt:** Wartezeit verifiziert. Die Restmeldung bleibt wegen V-1 offen. Der Planner übergibt den Befund vor
der Closure. Der finale Gate-Beleg gehört zum zusammengeführten Lieferstand.
