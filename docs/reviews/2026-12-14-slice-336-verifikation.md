# Verifikation für slice-336 — 2026-12-14

**Gegenstand:** `f41a772de` auf `verify-slice-336`. Slice-Diff gegen `565b9e0c4`, Korrekturtestdiff
`9896c6e6c..ff6bdaed7`, Merge `09a47519d`.

**Rolle:** Verifier · **Modell:** Codex (GPT-6).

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

- Slice-Plan §1 bis §7, insbesondere Zustandsmatrix, Satztabelle und „Benannt statt gebaut“ in §3.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  die im Plan genannten Festlegungen und `AGENTS.md` §§3, 4 und 6.
- [ADR-0055](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  `v7.0.0` · `regelwerk/modul-11-verification.md`.
- Review `01080af4b` und Nachschau `0661d53c1` aus getrennten Rollenkontexten. Implementer-Belege aus
  `review-gemeinsam-*`, `review-xml` und den Mutationsverzeichnissen unter `.harness/state/runs/slice-336/`.

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die zugesagte inhaltsfreie WARN-Meldung ist im Freitext nur gegen den vollständigen Body abgesichert. Ein einzelner Payload-Wert im Meldungstext bleibt bei unveränderten strukturierten Feldern grün. | §2 Nachrichten und Signale, §3 Erklärte Verbraucher, `SPEC-492` Nr. 8 e) mit Nr. 3 e) | `BrokerConsumerIntakeTest.kt` · `warning.message.contains(message.body.decodeToString())` | Ja. Stufe, Anzahl, strukturierte Felder und Ausnahme bleiben bei der Gegenprobe unverändert. Der Test muss auf den ausschließlich im Freitext wiedergegebenen Payload-Wert reagieren. | Tragende Zusage ohne Gegenprobe |

Die rote Probe `verbraucher-warnung` wechselt zu `INFO`, `verbraucher-doppelte-warnung` verdoppelt den Eintrag.
`verbraucher-korrelation` entfernt das strukturierte Feld. Keine dieser Proben ändert allein den Freitext.
Der Durchstich `BrokerIntakePostgresTest` prüft den strukturierten `correlation_id`. Das heutige Produkt schreibt
in `BrokerIntakeSignals.deliveryFailed` einen festen Text. V-1 betrifft das Testorakel für diese Zusage.

## Laufbelege

- **Vollgate am gemeinsamen Stand.** `review-gemeinsam-gates.log` und `gates-passed.head` gehören zu `f41a772de`.
  Der unabhängig berechnete Inhaltshash ist `1fa0afc89314d0df94271c0f44c079eb1e71a0014ad5914645ceb38aa170ef58`.
  Er stimmt mit `gates-passed.diffsha` des sauberen Implementer-Worktrees überein. Das Gate meldet 558 Portverträge
  mit `PASS`, 22 Module oberhalb oder auf ihrer Untergrenze und gültige Stempel.
- **Unit-Fälle.** Die Roh-XML aus `review-xml` weist je JDK 21 Fälle in vier Klassen aus (3/5/8/5), mit null Fehlern
  und null Auslassungen. Derselbe Testquellstand liegt am Kopf. Die 20 getaggten Fälle dieser Klassen stehen als
  `Unit` und `PASS` in der Fallliste. Der 21. Fall zur gleichzeitigen Brokerprüfung gehört zum ungetaggten Bestand.
- **Stempel und Integration.** Eigenes `make stempel-check` nach Übernahme der Laufmetadaten aus `build/stempel/`.
  Mit `make -o` blieben Tests und Fixture-Sätze beim bereits belegten Gate-Lauf. Exit 0, „Selbstprobe und Stempel
  gueltig“, ohne Warnung für Integration oder Generatoren. Auf `148f9039f` bestanden Archiv, Persistenz und
  Keycloak frisch, Persistenz-DDL als Stichprobe und Archiv-DDL als übernommener Beleg. Die fünf Hashes des Logs
  stimmen mit den Stempeln in `f41a772de` überein.
- **Matrix.** Eigenes `make -o test spec-abdeckung` aus derselben Laufherkunft und den Vertragsberichten lieferte
  Exit 0 und 0 Formbefunde. Matrix und Fallliste sind bytegleich zum eingecheckten Stand bzw. zum archivierten
  `review-gemeinsam-faelle.tsv` mit 1.902 getaggten Fällen.
- **Mutationsbelege.** In den drei ursprünglichen Ergebnislisten stehen 87 unterschiedliche rote Mutationen.
  Nach der zusätzlichen Relationslöschprobe wurde `calculation-keine-offene-eingabe` auf `c7745062d` rot. Die
  13 gezielten Nachläufe auf `9cbaf411c` endeten jeweils mit Exit 2 und zugeordnetem roten Fall. Der Nachlauf zur
  fehlenden offenen Eingabe bestätigt denselben fachlichen Ast mit der korrigierten Hülle. Die feste Zuordnung
  der Zähler-/WARN-Vielfachheit und der ACK-Commit-Grenze ist an den Assertionsfehlern sichtbar.
- **Doku.** `make docs-check-host` auf dem Prüfbaum mit diesem Bericht und `git diff --check` auf dem Slice-Diff.

## Definition of Done

| DoD-Zeile | Abgleich mit Plan, Diff und Belegen |
|---|---|
| Bindung und Aufnahme | `BrokerIntakeBindingTest` misst Name und Typmenge je Rolle und kombiniert ungültige Konfigurationen. `BrokerMessageIntakeTest` beobachtet `READY`, den Worker-Start, die Brokerfreigabe und das Aufnahmeverbot beim Abschalten. Im Abschaltfall liest ein getrennter Aufruf vor dem Freigabesignal null und sieht beim frühen ACK den festgeschriebenen Zähler eins. Die Rollback-Gegenprobe wird genau bei dieser Festschreibungs-Assertion rot. |
| Nachrichten und Signale | Die Intake-Fälle stellen Typ-/Header-/Spur-/Frist-/Prüfwertpaare und prüfen Abweisungen vor fachlicher Wirkung. Die Verbraucherfälle prüfen Hüllengleichheit, Typauswahl, Mandantensperre, zwei Fehlschläge, Wiederholung, Quittung und exakte Häufigkeiten der strukturierten Signale. V-1 bleibt offen. |
| Neuberechnung | `CalculationBrokerRoleTest` liest die persistierte Objektversion und offene Eingabe. Das Auftragsorakel vergleicht Mandant, Wurzel, Ursachenkennung, Version, Regelstand und Urheber. Wiederholung nach neuem Relationspfad hält den Auftragsbestand, Rollback erhält die Eingabe, und die Sperre lässt Aufträge offen. |
| Zustandsmatrix und Satztabelle | Zustände, Rangfolgepaare und Bereichsgrenzen stehen in §3. `f7db0f459` enthält den Plan vor dem ersten Testcommit `7f7700b57`. Korrekturregeln für Testhüllen liegen vor dem Testdiff in `ce9084dd8`. |
| Untergrenze | Der Endlauf zeigt 3.016/3.201 Zeilen (94,2 %) und 2.103/2.584 Zweige (81,3 %). Für die geltende Zeilenuntergrenze 90 meldet `make coverage-check` bei `blf-engine` keinen Anhebungshinweis. |
| Mutationsproben | 87 verschiedene rote Proben und 13 rote Nachläufe belegt. Für die Textgrenze der WARN-Meldung fehlt die isolierte Gegenprobe aus V-1. |
| Schnitt und Tags | Die einzige Java-/Kotlin-Änderung besteht aus fünf Dateien in `blf-testing/src/test`. Dazu kommen Plan, generierte Matrix, Stempel und die beiden Sensor-Dokumente. Die Matrix ist nach dem letzten Main-Merge regeneriert. §7 übernimmt den Schnittbeleg an der Closure. |
| Vollgate und Pflichtläufe | Vollgate auf `f41a772de` belegt, Integrationsstempel gültig. Der Slice-Diff berührt keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. E2E laufen an dieser Slice-Closure daher nicht. §7 hält den Auslöserabgleich fest. |
| Review und Doku | `01080af4b` und `0661d53c1` belegen Erstprüfung und Nachschau. Gate-Index und Sensor nennen die geänderte Testbindung. Kein öffentlicher Vertrag wurde geändert. |
| Closure-Notiz, Register, Risiken | Schnittbeleg, Lerneintrag, Registerverweis und genau ein Ausgang je Risiko bleiben Übergabepflichten der Closure. |
| Drei Paarungen | Die Prüfung von Anker, Folgeslice und Register liegt bei der Wellen-Closure. |

## Plan gegen Diff und Entscheidungen

- Die Testkante entspricht Nr. 2 b) von
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md).
  `blf-testing` führt die Kernel-Fälle im Unit-Task gegen gebundene Doubles. Der Diff enthält keine Hauptquelle,
  Gradle-Kante, Broker-Umgebung oder Durchstichdatei.
- Die DoD hält die Grenzen aus §1 und „Benannt statt gebaut“. Prozessstart, reale Brokerkopien, Broker-Backoff und
  Wiederanlauf nach Prozessabbruch bleiben bei Adapter-, Vertrags- und Durchstichbelegen. Der Slice prüft
  Wiederholung am Eingang und atomare Auftragsanlage, der Worker-Beleg liegt in slice-346.
- `BrokerEventRow` erzeugt die vollständige Eingabehülle und einen eigenen Prüfwert. Das Objekt-Orakel beobachtet
  separat die gespeicherte Mutation und deren offene Ursache. `OutboxEventWriter` und die fehlende `schemaVersion`
  beim echten Produktversand bleiben in `wave-004-kern` §4 mit Anschlussbedingung aus slice-145 verankert.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) ist durch den Stempelabgleich gehalten.
  Nach [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) prüft §7 den endgültigen
  Slice-Diff erneut auf E2E-Auslöser.

## Verdikt

**Merge-blockierend:** ja, V-1. Die übrigen technischen Lieferpunkte sind auf `f41a772de` belegt. Die Nacharbeit
muss den WARN-Text gegen eine isolierte Wiedergabe von Nachrichteninhalt absichern und die zugeordnete rote
Gegenprobe beobachten. Danach übernimmt der Planner die Report- und Laufbelege in die Closure.
