# Review-Report: Verbindungsquelle der Persistenz in der Spezifikation — 2026-12-02

**Review-Art:** Spec-Review einer Spec-Änderung nach [MR-005](../../harness/conventions/MR-005-spec-review.md)
(`.harness/skills/reviewer.md` §Spec-Review), angewandt auf einen Diff statt eines Gebiets. Geprüft gegen die
Spezifikation selbst, das Lastenheft, die Sicht, die Hard Rules in `AGENTS.md` §3 und die Belege des Anlasses; nicht
gegen eine DoD.

**Gegenstand:** Commit `d8d3603` (Änderung an `spec/specification.md`, geschrieben von w1): neuer Punkt `SPEC-441`
Nr. 2 h), Defaults `SPEC-514` und `SPEC-515`, `SPEC-203` Nr. 1 und Nr. 2 e), eine Historie-Zeile. Geprüft im
Arbeitsbaum `open-iam-review-spec-vq`, Zweig `review-spec-vq`, Stand `7dff87b` (mit dem Folge-Slice
`docs/plan/planning/in-progress/slice-050-vorrat-der-verbindungen.md`).

**Skill:** `.harness/skills/reviewer.md` @ Version 6 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-02 · Rechner
open-iam-w2.

**Vorbehalt:** w2 hat `slice-043` gebaut und die Spec-Lücke im Messbericht aufgeworfen. Die Spec-Änderung hat w2 nicht
geschrieben. Die Einschätzung des Messberichts, ein Vorrat fester Größe schließe die Lücke, ist hier nicht übernommen,
sondern gegen die Spezifikation neu gelesen.

**Eingangs-Kontext:**

- `git show d8d3603`; `spec/specification.md` auf `7dff87b`: `SPEC-441` ganz, `SPEC-442`, `SPEC-026`, `SPEC-004` a)
  bis j), `SPEC-119` Nr. 2, `SPEC-095` f), `SPEC-267` Nr. 7, `SPEC-127`, `SPEC-203` Nr. 1, Nr. 2 und Nr. 8,
  `SPEC-300` Nr. 11, `SPEC-428` Nr. 3 und Nr. 7, `SPEC-299` Nr. 1 und Nr. 2, `SPEC-432`, Fehler-Codes (`SPEC-120`,
  `SPEC-129`), Metriken (§5), Defaults-Tabelle, Historie
- [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance),
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)
- `spec/architecture.md`: `ARC-009`, `ARC-072`, `ARC-102`
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) (schärft `SPEC-441`, `SPEC-442`),
  [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [ADR-0062](../plan/adr/0062-zugangsdaten-ueber-secretprovider.md)
- [Messbericht slice-043](../plan/adr/belege/0023/messbericht-slice-043.md) §3, §4, §5, §9;
  [Verifikation slice-043](../plan/planning/done/wave-010-durchstich/archive.zip) V-5
- `AGENTS.md` §3 (Hard Rules)

---

## Findings

F-1 MEDIUM | quelle: [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) (eigener
Adapter),
[LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
Prüffrage 5 (Eigener Weg) | verifizierbar: nein
klasse: Festlegung des mitgelieferten Adapters im allgemeinen Port-Vertrag

- Pfad: `spec/specification.md` · „Der Adapter führt je Replikat einen Vorrat von `PERSISTENCE_CONNECTIONS`“
  (`SPEC-441` Nr. 2 h)).
- Befund: h) steht im Vertrag des Ports `UnitOfWork`, den nach `SPEC-299` jeder eigene Adapter erfüllt und den
  `SPEC-441` Nr. 1 allgemein „derselbe Adapter“ nennt. Die Sicht (`ARC-009`) und der Folge-Slice meinen den
  mitgelieferten `blf-persistence-postgresql`. Offen bleibt, ob jede Umsetzung einen eigenen Vorrat führen muss und ob
  eine Komposition die Verbindungen selbst liefern darf, etwa eine Anwendung mit Spring-Integration (`SPEC-432`) aus
  ihrer vorhandenen Verbindungsquelle. Kein Vertragsfall (`PERS-CT`) entscheidet das.
- Szenario: Ein Anwender schreibt einen eigenen Persistenzadapter für ein anderes Produkt und nimmt die Verbindungen
  aus der Quelle seiner Anwendung. Nach der einen Lesart ist er nicht konform, nach der anderen schon, und
  `make contract-test` sagt nichts. Umgekehrt öffnet der mitgelieferte Adapter in einer eingebetteten Anwendung je
  Replikat zehn Verbindungen neben denen der Anwendung, ohne dass eine zugesagte Eigenschaft diesen eigenen Weg
  verlangt.

F-2 MEDIUM | quelle: `SPEC-442` Nr. 2 gegen `SPEC-441` Nr. 2 b) und h), `SPEC-119` Nr. 2 | verifizierbar: nein
klasse: Regel gegen Selbstblockade gilt nur auf einem Pfad

- Pfad: `spec/specification.md` · „Eine Operation hält nie zwei Transaktionen oder Verbindungen zugleich“ (`SPEC-442`
  Nr. 2) und „Ist keine frei, wartet `execute` höchstens `PERSISTENCE_CONNECTION_WAIT`“ (`SPEC-441` Nr. 2 h)).
- Befund: `SPEC-442` gilt nach seinem Einleitungssatz nur, „wenn eine Abweisung die Transaktion abbricht“. Allgemein
  verbietet `SPEC-441` Nr. 2 b) allein verschachtelte Aufrufe von `execute`. Nicht ausgeschlossen ist, dass eine
  Transaktion ihre Verbindung hält und dabei auf prozessinterne Arbeit wartet, die selbst eine Verbindung braucht.
  `SPEC-119` Nr. 2 lädt einen Snapshot „bei Aktivierung bzw. erstem Bedarf“ aus dem Katalog, und die Regelprüfung läuft
  nach `SPEC-026` in der `UnitOfWork`. Ob dieser Abruf in `tx` läuft oder eigene Verbindungen nimmt, sagt keine Stelle.
  Mit einer Verbindung je Transaktion blieb das folgenlos, mit einem Vorrat fester Größe wird es zur Blockade.
- Szenario: Nach der Aktivierung eines Stands rufen zehn Fäden eines Replikats gleichzeitig eine Mutation auf, jeder
  hält eine Verbindung und wartet auf das einmalige Laden des Snapshots. Der Lader wartet auf eine elfte Verbindung.
  Nach 30 s enden alle mit `UNAVAILABLE`, obwohl die Datenhaltung erreichbar ist; Outbox-Versand und Worker hängen
  dabei mit. Outbox (`SPEC-441` Nr. 5), Audit-Kette (Nr. 7, `SPEC-442` Nr. 1 c)) und Worker (`SPEC-004` j)) sind
  geprüft: Dort braucht keine Transaktion eine zweite Verbindung.

F-3 MEDIUM | quelle: [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance),
[LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) (Gegenprobe des Gates),
`SPEC-127` Nr. 2, `SPEC-203` Nr. 8 | verifizierbar: ja — `PERF-GATE-03`/`PERF-GATE-04`, sobald ein Fall dafür besteht
klasse: Grundeinstellung der Messung ohne Pflichtfall

- Pfad: `spec/specification.md` · „stehen auf der ausgelieferten Grundeinstellung; der Bericht nennt alle drei“
  (`SPEC-203` Nr. 2 e)) und „Der Vorrat der Verbindungen (SPEC-441 Nr. 2 h)) steht auf der ausgelieferten
  Grundeinstellung; der Bericht nennt ihn“ (Nr. 1).
- Befund: `SPEC-514` und `SPEC-515` sind konfigurierbar. `SPEC-127` Nr. 2 zählt sie nicht zu den festen Werten,
  `PERF-GATE-03` prüft Lastprofil, Bestand und Zuteilung, `PERF-GATE-04` die Werte nach `SPEC-127` Nr. 2. Ein
  Gate-Lauf mit anderem Vorrat endet deshalb nicht mit `ERROR`, er steht nur im Bericht. Offen ist auch, ob „nennt ihn“
  die Größe meint oder Größe und Wartegrenze. Dieselbe Lücke hatte Nr. 2 e) schon für Fäden und Übernahme, der Diff
  setzt sie fort.
- Szenario: Der Release-Lauf setzt `PERSISTENCE_CONNECTIONS` auf 1 oder auf 100. Die Messung nach Nr. 1 bei
  gleichzeitigen Anfragen wird dadurch eine andere, das Gate meldet `PASS` oder `FAIL` auf einem Aufbau, den die
  Spezifikation ausschließt. Genau die Abhängigkeit von der Verdrahtung, die der Diff schließen soll (46 bis 288
  Aufträge je Sekunde), bleibt über die Konfiguration offen. Zu Prüfpunkt 4: Die Größe muss nicht als Zahl in
  `SPEC-203` stehen, der Verweis auf `SPEC-514` trägt sie. Es fehlt der Fall, der die Abweichung abweist.

F-4 MEDIUM | quelle: `SPEC-095` f) (1), `SPEC-267` Nr. 7 und Nr. 7 a),
[ADR-0062](../plan/adr/0062-zugangsdaten-ueber-secretprovider.md) Nr. 2 | verifizierbar: nein
klasse: Lebensdauer einer Verbindung des Vorrats unbestimmt

- Pfad: `spec/specification.md` · „geöffnet bei der Initialisierung“ und „eine unbrauchbare Verbindung ersetzt der
  Adapter durch eine neue“ (`SPEC-441` Nr. 2 h)).
- Befund: Eine Verbindung des Vorrats endet nach h) nur, wenn sie unbrauchbar ist. `SPEC-095` f) (1) sagt, eine
  Rotation hinter `SecretProvider` wirke „ab der nächsten Verbindung“, und `SPEC-267` Nr. 7 prüft Gültigkeitszeitraum
  und Rückrufstatus beim Aufbau. Mit einer Verbindung je Transaktion war die nächste Verbindung Millisekunden entfernt,
  mit h) kann sie bis zum Neustart des Replikats ausbleiben. Eine Höchstdauer nennt die Änderung nicht.
- Szenario: Der Betreiber rotiert das Client-Zertifikat der Verbindung `persistence`, oder das Zertifikat der
  Datenbank wird widerrufen. Jedes Replikat arbeitet mit den bestehenden Verbindungen weiter, ohne erneut `resolve`
  aufzurufen oder den Rückrufstatus zu prüfen, bis eine Verbindung bricht oder der Prozess neu startet. Wortlaut von
  `SPEC-095` f) (1) und Wirkung fallen auseinander.

F-5 MEDIUM | quelle: `SPEC-441` Nr. 2 d), e) und h), `SPEC-004` b), d), h), j),
[LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) | verifizierbar: nein
klasse: Örtlicher Engpass zählt wie Ausfall der Datenhaltung

- Pfad: `spec/specification.md` · „danach ist das `UNAVAILABLE`“ (`SPEC-441` Nr. 2 h)) und „Ein Fehler setzt den
  Auftrag nach d) bzw. e) zurück“ (`SPEC-004` j)).
- Befund: Zu Prüfpunkt 1: Die Semantik passt. `UNAVAILABLE` heißt nach d) „nichts ist festgeschrieben“, das gilt beim
  Warten vor der ersten Anweisung. Nach e) wiederholt weder der Adapter noch der Anwendungsfall, das Ergebnis ist
  `PERSISTENCE_UNAVAILABLE`, und `SPEC-120` rät dem Aufrufer zur Wiederholung mit derselben `commandId`. Offen sind
  zwei Folgen. Erstens zählt ein Neuberechnungsauftrag, dessen Zurückschreiben am Vorrat scheitert, einen Versuch:
  `SPEC-004` b) zählt ihn bei der Übernahme, h) nimmt nur `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED` aus.
  Zweitens sagt h) nicht, wann eine Verbindung als unbrauchbar gilt, vor dem Verleihen oder erst nach einem Fehler in
  der Transaktion.
- Szenario: Nach einem Neustart von PostgreSQL ist die Datenhaltung wieder erreichbar, aber alle zehn Verbindungen
  jedes Replikats sind tot. Nach der zweiten Lesart scheitert die nächste Transaktion auf jeder davon mit
  `UNAVAILABLE`: bis zu zehn Aufrufe je Replikat mit 503 und je Worker ein verbrauchter Versuch von acht
  (`MAX_RECALC_ATTEMPTS`). Unter Dauerlast mit Wartezeiten über 30 s laufen Aufträge so in `QUARANTINED`, ohne dass die
  Datenhaltung ausfiel.

F-6 LOW | quelle: Reviewer-Skill §Spec-Review, Vollständige Zuordnung | verifizierbar: nein
klasse: Auslöser eines Fehlercodes nicht nachgezogen

- Pfad: `spec/specification.md` · „Datenhaltung nicht erreichbar, Konflikte erschöpft oder Ausgang des Commits
  unbekannt (SPEC-441 Nr. 2 e))“ (`SPEC-120`, Zeile `PERSISTENCE_UNAVAILABLE`).
- Befund: Die Zeile zählt die Auslöser auf; der neue Auslöser, keine freie Verbindung im Vorrat binnen
  `PERSISTENCE_CONNECTION_WAIT`, fehlt dort. Das Verhalten (503, Wiederholung mit derselben `commandId`) bleibt
  gleich, nur die Diagnose „Datenhaltung nicht erreichbar“ führt den Betreiber an die falsche Stelle.

F-7 LOW | quelle: Reviewer-Skill §Spec-Review, Prüffrage 4; Vergleich `SPEC-445` | verifizierbar: nein
klasse: Ungültiger Wert eines Defaults ohne Fehlerbild

- Pfad: `spec/specification.md` · „10 (ganze Zahl, mindestens 1), konfigurierbar“ (`SPEC-514`) und „30 s (mehr als
  0), konfigurierbar“ (`SPEC-515`).
- Befund: Die Grenzen stehen da, das Fehlerbild eines Werts außerhalb nicht. `SPEC-445` nennt dafür
  `INSTALLATION_CONFIGURATION_INVALID`, `SPEC-510` bis `SPEC-512` schweigen wie die neuen Zeilen. Ein Wert 0 ließe ohne
  Abweisung bei der Initialisierung jede Transaktion 30 s warten und mit `UNAVAILABLE` enden.

F-8 INFO | quelle: [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance),
[LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung), `SPEC-300` Nr. 11 |
verifizierbar: nein
klasse: Tragfähigkeit der Grundeinstellung

- Pfad: `spec/specification.md` · Zeilen `SPEC-514` und `SPEC-515` der Defaults-Tabelle.
- Befund zu Prüfpunkt 3: `slice-043` maß mit zwei Verbindungen und einem Faden je Replikat; ein Faden nutzt nie mehr
  als eine Verbindung (Messbericht §3, §5). Für Nr. 2 bindet 10 also nicht. Für Nr. 1 ergeben 100 Anfragen je Sekunde
  bei wenigen Millisekunden je Transaktion im Mittel weit unter einer belegten Verbindung, auch mit Worker und
  Outbox-Versand; 10 lässt Reserve. Die Wartegrenze von 30 s liegt über jedem Zielwert (200 ms, 500 ms): Wer am Vorrat
  wartet, verfehlt das p95 längst, die Grenze bestimmt nur, wann der Fehler kommt. 30 s entspricht
  `FRAMEWORK_SHUTDOWN_TIMEOUT` und `TARGET_REQUEST_TIMEOUT`. Nach `CONFLICT` wartet jeder der bis zu fünf Versuche
  erneut (bis 150 s), und eine Übernahme von 16 Aufträgen kann am Vorrat länger warten als die Lease von 300 s. Keine
  Stelle setzt `PERSISTENCE_CONNECTIONS` × Replikate ins Verhältnis zu `max_connections` der Datenhaltung (in den
  Belegen 100, abzüglich der reservierten); ab etwa zehn Replikaten scheitert die Initialisierung oder das Ersetzen.
  Ob die Initialisierung alle Verbindungen öffnen muss, wie bei `PORT_UNAVAILABLE` nach `SPEC-428` Nr. 3 c), und ob
  `shutdown` den Vorrat schließt, sagt h) nicht. Das gehört in die Betreiberdokumentation, nicht zwingend in die
  Spezifikation.

F-9 INFO | quelle: [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz), `SPEC-203` Nr. 1 und
Nr. 2 d), `SPEC-441` Nr. 9 | verifizierbar: nein
klasse: Warten am Vorrat ohne Signal und ohne Vertragsfall

- Pfad: `spec/specification.md` · §5 Metriken; `SPEC-441` Nr. 9 (`PERS-CT-01` bis `PERS-CT-13`).
- Befund zu Prüfpunkt 6: Weder Metrik noch Berichtsfeld weist Belegung oder Wartezeit des Vorrats aus. `SPEC-203`
  Nr. 1 nennt Commit-Latenz und Warten am Kettenkopf, Nr. 2 d) die Zeit außerhalb der schreibenden Transaktion, in der
  das Warten am Vorrat unerkannt aufgeht. Das Risiko „misst das Warten am Vorrat statt der Arbeit“ im Folge-Slice
  (§6) hat damit keinen festgelegten Messwert.
  [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) verlangt kein solches Signal; ein
  Pflichtfall fehlt nicht. Ein Vertragsfall zu h) fehlt in Nr. 9; der Folge-Slice plant Fälle im Code, die nicht Teil
  von `make contract-test` wären.

## Prüfpunkte des Auftrags

| Nr. | Frage | Ergebnis |
|---|---|---|
| 1 | h) gegen `SPEC-441` Nr. 2 d), e); Semantik von `UNAVAILABLE` | passt: nichts festgeschrieben, keine Wiederholung im Adapter und im Anwendungsfall; Folgen am Worker und Zeitpunkt „unbrauchbar“ offen (F-5) |
| 2 | h) gegen `SPEC-442` Nr. 2 | Outbox, Audit-Kette, Abweisungs-Audit und Worker ohne zweite Verbindung; Regel gilt nicht allgemein (F-2) |
| 3 | Werte 10 und 30 s | für die Gates tragfähig; `max_connections`, Lease, Wiederholungen nicht ins Verhältnis gesetzt (F-8) |
| 4 | Vorrat ausdrücklich in `PERF-GATE-03`/`SPEC-203` | Größe über `SPEC-514` ausreichend benannt; Abweichung nicht abgewiesen (F-3) |
| 5 | Straten, Kennungen, Form | ohne Befund (Negativbefunde) |
| 6 | Defaults, Schlüssel, Fehler-Codes, Metriken | F-6, F-7, F-9 |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel (`AGENTS.md` §3.4, Skill HIGH): Diff in `spec/` samt Historie ohne ADR, Slice, Welle, Commit-Hash oder Datei außerhalb von `spec/`, auch umschrieben (kein „Messung“ oder „Messbericht“ als Anlass) | geprüft, ohne Befund |
| Anforderung am falschen Ort: h) legt fest, wie der Adapter Verbindungen hält; keine neue Zusage gegenüber dem Lastenheft, [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance) und [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) unverändert | geprüft, ohne Befund |
| Kennungen: `SPEC-514` und `SPEC-515` vorher nirgends vergeben, folgen auf `SPEC-513` (höchste bisher, Gate-Tabelle); keine Struktur-ID im Lastenheft | geprüft, ohne Befund |
| Form der Defaults-Zeilen gegen `SPEC-510` bis `SPEC-512` (Wert, Grenze, „konfigurierbar“, Rückverweis); Historie-Zeile mit Datum und Verweisen | geprüft, ohne Befund (Fehlerbild F-7) |
| `UNAVAILABLE` als Art von `TransactionFailed` definiert (`SPEC-441` Nr. 2), Abbildung auf `PERSISTENCE_UNAVAILABLE` und 503 (`SPEC-120`, `SPEC-129`) | geprüft, ohne Befund (Auslöser F-6) |
| Outbox (`SPEC-441` Nr. 5, `SPEC-026` Versand nach Commit), Audit-Kette (Nr. 7, Sperre am Kopf in `tx`), Abweisungs-Audit (`SPEC-442` Nr. 1 b), c)), Worker (`SPEC-004` j), eine Transaktion je Übernahme und je Auftrag), Ablage (eigene Datenbank, `SPEC-411` Nr. 7, nicht aus dem Vorrat) | geprüft, keine Transaktion mit zweiter Verbindung |
| Initialisierung (`SPEC-428` Nr. 3 c)) und Abschalten (Nr. 7) gegen „geöffnet bei der Initialisierung“ | widerspruchsfrei (Lücken in F-8) |
| [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) (Proposed, schärft `SPEC-441`/`SPEC-442`): Alternative C nennt die Selbstblockade bei knappem Verbindungsbestand; h) widerspricht der Entscheidung nicht | geprüft, ohne Befund |
| `spec/architecture.md`: keine Aussage über Verbindungen, Diff berührt sie nicht | geprüft, ohne Befund |
| Anlass gegen Beleg: 46 und 288 Aufträge je Sekunde (Messbericht §4), V-5 (Lücke trägt auch Nr. 1) im Diff berücksichtigt | geprüft, ohne Befund |
| `make docs-check` auf `7dff87b` plus diesem Report | Exit 0, 0 Befunde |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Festlegung des mitgelieferten Adapters im allgemeinen Port-Vertrag · Regel gegen
Selbstblockade gilt nur auf einem Pfad · Grundeinstellung der Messung ohne Pflichtfall · Lebensdauer einer Verbindung
des Vorrats unbestimmt · Örtlicher Engpass zählt wie Ausfall der Datenhaltung · Auslöser eines Fehlercodes nicht
nachgezogen · Ungültiger Wert eines Defaults ohne Fehlerbild · Tragfähigkeit der Grundeinstellung · Warten am Vorrat
ohne Signal und ohne Vertragsfall

## Verdikt

**Kein HIGH; die Änderung präzisiert, ohne das Lastenheft zu erweitern, und bleibt innerhalb der Straten.** Die Lücke
aus dem Messbericht ist geschlossen, soweit sie die Verbindungsquelle betrifft.

**Vor dem Start von `slice-050` zu klären:** F-1, F-2 und F-5, weil sie bestimmen, was der Slice baut. Das sind: wer
den Vorrat führt, ob ein Faden mit Verbindung auf Arbeit warten darf, die selbst eine braucht, und wann eine Verbindung
als unbrauchbar gilt. F-3 und F-4 sind Folgeänderungen der Spezifikation, die der Slice nicht blockieren. F-6 bis F-9
bleiben im Bericht.
