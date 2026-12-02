# Review-Report: ADR-Nachzüge Persistenz-Paket (0006, 0022, 0060) — 2026-12-02

**Review-Art:** Design — Nachzüge von drei `Proposed`-ADRs gegen die Pflichtpunkte der Entscheidungsvorlage
[`2026-12-02-adr-annahme-wave-002.md`](2026-12-02-adr-annahme-wave-002.md) §3.2, gegen Spezifikation, Lastenheft, Sicht
und die ADRs [0010](../plan/adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md),
[0020](../plan/adr/0020-persistenz-und-messagingprodukt.md),
[0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
[0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) und
[0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md), und gegen die Form nach `v7.0.0` ·
`regelwerk/modul-04-adrs.md`. Nicht geprüft wird gegen die DoD (Verifier).

**Gegenstand:** `3151f46` ([ADR-0006](../plan/adr/0006-transaktionale-outbox.md)), `05c1056`
([ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md)), `5bbbd18`
([ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md)); Stand `5bbbd18`. Gelesen zum Maßstab: der
Bericht zum Kern-Paket (`docs/reviews/2026-12-02-adr-paket-kern.md`, `origin/main` `7fc6ff0`) und der Bericht
`docs/reviews/2026-12-02-adr-0073.md`, besonders F-9.

**Skill:** `.harness/skills/reviewer.md` @ Version 7 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Vorbehalt:** Der Auftraggeber (w3) hat keine der drei ADRs und keinen der Nachzüge geschrieben. Er hat
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) geschrieben und mit seinem architect
die Nr. 7 in [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) verfasst. **Nr. 7 von 0060 hat sich
nicht geändert:** Der Diff `5bbbd18` berührt allein Kopf-Datum, `Schärft:`, die Trigger-Liste und die Geschichte. In
der Trigger-Liste ändert sich an der Zeile zu Nr. 7 ein Zeichen (Punkt zu Semikolon, weil ein Punkt für Nr. 6
folgt); ihr Wortlaut bleibt. Nr. 7 und ihre Folgepflichten sind nicht Gegenstand dieses Berichts. Die Findings F-1 bis
F-8 betreffen sie nicht.

**Eingangs-Kontext:**

- die drei Diffs (`git show <hash>`), die Vorlage §3.2 und §5 Querbefunde
- `Schärft:` je ADR; die Abschnitte der Spezifikation `SPEC-026`, `SPEC-441`, `SPEC-465`, `SPEC-492`, `SPEC-300`,
  `SPEC-304`, `SPEC-078`, `SPEC-085` (E2E-005, E2E-011), `SPEC-486`, `SPEC-531`, `SPEC-279`;
  [`LH-QA-02`](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [`LH-FA-36`](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [`LH-QA-07`](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  [`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen);
  `ARC-071`, `ARC-072`
- die ADRs [0010](../plan/adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) (Accepted),
  [0020](../plan/adr/0020-persistenz-und-messagingprodukt.md),
  [0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [0021](../plan/adr/0021-workflow-engine.md) Nr. 5,
  [0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) und
  [0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
- `AGENTS.md` §3; Skill Version 7

---

## Maßstab und Ergebnis je Frage

1. **Präzisiert oder verschiebt?** Keiner der drei Nachzüge verschiebt eine Entscheidung. 0006 gleicht einen zu weiten
   Satz an `SPEC-026` und an das Accepted
   [0010](../plan/adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) an; die Wahl „Objektänderung, Audit
   und Outbox in einer lokalen Transaktion“ bleibt. 0022 ändert ein Make-Target und fügt Trigger und eine
   hingenommene Folge hinzu, die `SPEC-300` Nr. 2 e) schon sagt. 0060 fügt eine Kante und einen Trigger hinzu.
2. **Pflichtpunkte der Vorlage:**

| ADR | Pflichtpunkt der Vorlage | Stand |
|---|---|---|
| 0006 | Satz zu den Recalculation-Aufträgen auf „ohne Messaging-Adapter“ einschränken | geschlossen im Entscheidungstext; die Option D der Alternativen sagt weiter das Gegenteil (F-1) |
| 0006 | [ADR-0010](../plan/adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) nennen | geschlossen |
| 0006 | Trigger für den Inhalt der Ereignisse | geschlossen, mit Messgröße |
| 0006 | Form-Spalte: Zweite Entscheidung „ohne Fitness Function“ | offen (F-3) |
| 0022 | Make-Target der Port-Contract-Fixtures `make contract-test` | geschlossen (stimmt mit `SPEC-304` Nr. 1 überein: „Die Fälle laufen mit `make contract-test`“) |
| 0022 | Trigger für Nr. 2 (Bindung an Authentisierung und Aussteller) | geschlossen, mit Messgröße |
| 0022 | Grenze zu Aufrufen ohne Mandanten (F2-I-2) nicht nur unter Konsequenzen | geschlossen als Zeile der Tabelle; Querverweis und Wortlaut fehlerhaft (F-4, F-5) |
| 0060 | `SPEC-531` in `Schärft:` | geschlossen (Section `SPEC-531 — Driving Port der Hintergrundarbeit der IAM-Module` besteht) |
| 0060 | Trigger für Nr. 6 (`BackgroundWorkPort`) | geschlossen, deckt die drei Sätze von Nr. 6 |

3. **Neue Fehler:** keiner gegen Spezifikation oder Lastenheft. Gegen andere ADRs: 0006 ist jetzt enger als zwei
   Proposed-ADRs, die es für denselben Satz anführen (F-2). Alle `Schärft:`-Einträge der drei ADRs lösen auf eine
   vorhandene Section oder Zeile auf (Überschriften `SPEC-*` und `LH-*`, Zeilen `ARC-*`; `make docs-check` grün).
   Behauptungen zu Prüfungen, Sperren und Transaktionen: siehe die Negativbefunde und F-7.
4. **Form nach Modul 4:** Historie-Zeile mit Verfallsvermerk bei allen drei; Kopf-Datum gleich dem der letzten
   Historie-Zeile; kein `slice-`/`wave-`-Kennzeichen im ADR-Text (der Dateiname des verfallenden Berichts trägt
   `wave`, das ist der Vermerk-Verweis, kein Bezug im Text); Trigger je neuer Teilentscheidung vorhanden.
5. **Fitness Function:** Keine der drei ADRs führt „Review“ als Fitness Function; F-9 aus dem Bericht zu 0073 greift
   hier nicht. Die Grenze in der Architektur-Zeile von 0060 („prüft keine Regel“) steht im Diff nicht.
6. **Mandantenfilter und Atomarität:** Beide sind in der Entscheidung ehrlich benannt (siehe Negativbefunde). Offen
   sind die Zeile zur Option D von 0006 (F-1) und die Gegenstücke in zwei Nachbar-ADRs (F-2).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Option D nennt als Pro „Zustand, Audit, Outbox-Eintrag und Aufträge teilen eine lokale ACID-Transaktion“, ohne Einschränkung. Der Nachzug schränkt genau diesen Satz in der Entscheidung ein: Mit Messaging-Adapter legt der Calculation-Consumer die Aufträge nach dem Commit an, sie liegen nicht in der Transaktion. Ein Leser der Alternativen entnimmt der gewählten Option eine Atomarität, die `SPEC-026` für die Komposition mit Adapter nicht zusagt. | `SPEC-026`; [`LH-QA-02`](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) | `docs/plan/adr/0006-transaktionale-outbox.md` · „Zustand, Audit, Outbox-Eintrag und Aufträge teilen eine lokale ACID-Transaktion“ | nein | Begründung widerspricht der eingeschränkten Entscheidung |
| F-2 | MEDIUM | [ADR-0020](../plan/adr/0020-persistenz-und-messagingprodukt.md) Nr. 1 und [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md) Nr. 2 (beide `Proposed`) führen 0006 für „Objektzustand, Audit, Outbox und Aufträge in einer lokalen Transaktion“ an. Das sagt 0006 nun nur ohne Messaging-Adapter; 0020 gilt für beide Kompositionen der Referenzanwendung. Wird 0020 so angenommen, erwartet der Test der verteilten Komposition die Aufträge im Commit der Mutation, den `SPEC-026` dort nicht verlangt. Die Abweichung zur Spezifikation bestand vor dem Nachzug; sichtbar wird sie jetzt. | `SPEC-026`; [ADR-0006](../plan/adr/0006-transaktionale-outbox.md) (Nachzug) | `docs/plan/adr/0020-persistenz-und-messagingprodukt.md` · „Audit, Outbox und Aufträge liegen in einer lokalen Transaktion“; `docs/plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md` · „Objektzustand, Audit, Outbox und Aufträge in einer lokalen Transaktion“ | nein | Nachbar-ADR führt eine Quelle für mehr an, als sie sagt |
| F-3 | LOW | Der Nachzug fügt den Trigger zum Inhalt der Ereignisse hinzu. Die Tabelle der Fitness Functions führt für diese Entscheidung weiter keine Prüfung, obwohl `E2E-011` („Ereignis ist unverändert und trägt keine Attributwerte“) und `REG-E2E-011` (Payload-Scanner) sie in der Spezifikation tragen. Die Vorlage nannte „ohne Trigger und Fitness Function“ in der Form-Spalte, im Nachzug-Text nur den Trigger. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Kernidee | `docs/plan/adr/0006-transaktionale-outbox.md` · „Smoke der Basiskomposition \| Crash nach Commit verliert kein Event“ | nein | Teilentscheidung ohne Fitness Function |
| F-4 | LOW | Die neue Zeile verweist auf „Konsequenzen, vierter Punkt“. Der Punkt zur Bindung der Aussteller, der den Aufruf ohne Mandanten nennt, ist der fünfte Aufzählungspunkt; der vierte handelt vom Claim und vom Aussteller des Tokens. | Maintainability | `docs/plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md` · „(Konsequenzen, vierter Punkt)“ | nein | Verweis auf Zählung statt auf Kennung, trifft den falschen Punkt |
| F-5 | LOW | Der Trigger der neuen Zeile ist grammatisch gebrochen: „ein Lauf von `SEC-80` oder `ISO-09` … einen Aufruf ohne Mandanten zulässt“. Ein Lauf lässt nichts zu; er zeigt es. Die Spalte „Warum tragbar“ wiederholt die Ausnahme (die Liste der Mandanten), sie nennt nicht, warum die übrigen Aufrufe ohne Mandanten tragbar sind (`SPEC-300` Nr. 3 f): Aufrufe der Installation oder mit Mandant als Parameter). | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Bedrohung, Grenze, Ausgang | `docs/plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md` · „bei ordnungsgemäß ausgeführtem Lauf einen Aufruf ohne Mandanten zulässt“ | nein | Trigger lesbar nur mit Absicht; Warum wiederholt die Ausnahme |
| F-6 | LOW | Nach dem Nachzug nennt `Schärft:` den bestehenden Abschnitt `SPEC-531`, und die Folgepflicht (Spezifikation) verlangt weiter „ein Abschnitt für den Port der IAM-Module nach Nr. 7“; `SPEC-279` Nr. 1 und Nr. 2 d) führen `IamBackgroundWorkPort` schon. Die Folgepflicht (Code) zu `ProvisioningWorkPort` bleibt richtig: Die Spezifikation führt den Namen nicht. | Maintainability | `docs/plan/adr/0060-kern-ports-und-transaktionsfuehrung.md` · „ein Abschnitt für den Port der IAM-Module nach Nr. 7“ | nein | Folgepflicht erfüllt, nicht nachgeführt |
| F-7 | INFO | Alle Prüfungen, auf die sich die neuen Trigger und die hingenommene Folge stützen, laufen heute nicht: `E2E-005`, `SEC-74`, `SEC-80`, `ISO-08`, `ISO-09` und die Fälle `ISO-01` bis `ISO-07` haben keinen Code, die Make-Targets sind Soll (`SPEC-136`; Spaltenkopf der Tabellen), und nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) läuft keines davon in `make gates`. Die Trigger „rot bei ordnungsgemäß ausgeführtem Lauf“ können erst feuern, wenn der Lauf besteht. Die Kopfzeile bekennt das Soll; in der Zeile „Warum tragbar“ von 0022 („`ISO-09` belegt das je Driving Adapter“) steht es im Indikativ. Zuständig ist der Architect. | `SPEC-136`; `SPEC-304` | `docs/plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md` · „`ISO-09` belegt das je Driving Adapter“ | nein | Trigger und Warum stützen sich auf Prüfungen im Soll |
| F-8 | INFO | Zwei Form-Reste außerhalb der Pflichtpunkte: (a) 0006 nennt [ADR-0010](../plan/adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) im Entscheidungstext, `Bezug:` führt es nicht (0060 führt es). (b) 0060 Nr. 3 (Verträge zwischen den Modulen) hat weiter keinen Trigger; die Vorlage nannte ihn nicht. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Kernidee | `docs/plan/adr/0006-transaktionale-outbox.md` · „wer die Recalculation-Aufträge dauerhaft macht“ | nein | Teilentscheidung ohne Trigger; Bezug nicht nachgeführt |

## Zu den Fragen des Auftrags

**0006, Atomarität ehrlich benannt?** Der Entscheidungstext ja: Objekt- und Relationsmutation, Audit und Outbox-Eintrag
in einer Transaktion, die Aufträge nur ohne Adapter, mit Adapter durch den Consumer nach dem Commit. Das deckt sich
Satz für Satz mit `SPEC-026` und `SPEC-492` Nr. 3. Die Zeile zur Option D (F-1) und zwei Nachbar-ADRs (F-2) tragen noch
die weite Fassung. Eine Prüfung, die es nicht gibt, behauptet der Text nicht über das Soll der Tabelle hinaus (F-7).

**0022, Mandantenfilter ehrlich benannt?** Ja. Die Entscheidung legt den Filter auf den Adapter („jede Abfrage und
jede Mutation“), die Konsequenzen nennen den Preis (ein Fehler im Adapter betrifft alle Mandanten, `THR-012`), und die
Alternativen E und A halten fest, dass die Isolation vom Adapter abhängt. Die Fitness Functions tragen die Aussage auf
zwei Ebenen: Verhalten am Port (`ISO-01` bis `ISO-07` über `make contract-test`) und Schema (`tenant_id` an jeder
Tabelle, `make test`); keine Regel prüft die einzelne Abfrage, die Fälle prüfen je Port die Arten des Zugriffs. Das
benennen die Konsequenzen der ADR mit „ein Fehler eines Adapters betrifft alle Mandanten“. Die neue Zeile benennt die
Lücke bei Aufrufen ohne Mandanten richtig und deckt sich mit `SPEC-300` Nr. 2 e)
(F-4, F-5 sind Wortlaut).

**0060, Nr. 7:** unverändert (siehe Vorbehalt).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| [ADR-0006](../plan/adr/0006-transaktionale-outbox.md): Entscheidungstext gegen `SPEC-026` (Atomarität, Aufträge je Komposition, Rollback aller Teile) und `SPEC-492` Nr. 3 | geprüft, ohne Befund |
| [ADR-0006](../plan/adr/0006-transaktionale-outbox.md): Trigger zum Inhalt der Ereignisse gegen `SPEC-465` Nr. 3 (Datensparsamkeit) und die Alternativen A bis C | geprüft, ohne Befund |
| [ADR-0006](../plan/adr/0006-transaktionale-outbox.md): `E2E-005` (Spalte „beide“), `SPEC-037` (`make embedded-smoke`), `SPEC-087` (Crash-Punkte) | geprüft, ohne Befund |
| [ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md): `make contract-test` gegen `SPEC-304` Nr. 1; Trigger zu Nr. 2 gegen `SPEC-300` Nr. 2 c) und e), `ISO-08`, `ISO-09`, `SEC-74`, `SEC-80` | geprüft, ohne Befund |
| [ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md): hingenommene Folge gegen `SPEC-300` Nr. 2 e) („Ein Aufruf, der keinen Mandanten nennt, unterliegt ihr nicht, außer der Liste der Mandanten“) | geprüft, ohne Befund (Wortlaut F-5) |
| [ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md): Grenze `ARC-071` (Mandantenkontext) und Schärft-Einträge `ARC-071` bis `ARC-073` | geprüft, ohne Befund |
| [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md): `SPEC-531` in `Schärft:` gegen die Section; Trigger Nr. 6 gegen den Wortlaut von Nr. 6 und `SPEC-486` | geprüft, ohne Befund |
| [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md): Nr. 7 im Diff | unverändert |
| Bezug zu [ADR-0021](../plan/adr/0021-workflow-engine.md) Nr. 5 (`EventWriter`) und [ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md): keiner der Diffs ändert Text, der Nr. 5 oder die Serialisierung berührt | geprüft, ohne Befund |
| Decken-Regel: `spec/` im Diff unverändert, kein Spec-Dokument nennt eine ADR | geprüft, ohne Befund |
| Hard Rule `AGENTS.md` §3.5: alle drei `Proposed`, keine Accepted-ADR im Diff berührt (0010 bleibt unverändert) | geprüft, ohne Befund |
| Zeilen und Verweise: `make docs-check` auf `5bbbd18` mit diesem Bericht | grün, Exit 0 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Begründung widerspricht der eingeschränkten Entscheidung · Nachbar-ADR führt eine
Quelle für mehr an, als sie sagt · Teilentscheidung ohne Fitness Function · Verweis auf Zählung statt auf Kennung,
trifft den falschen Punkt · Trigger lesbar nur mit Absicht; Warum wiederholt die Ausnahme · Folgepflicht erfüllt, nicht
nachgeführt · Trigger und Warum stützen sich auf Prüfungen im Soll · Teilentscheidung ohne Trigger; Bezug nicht
nachgeführt

## Verdikt je ADR

| ADR | Verdikt |
|---|---|
| 0006 | mit Nachzug: die Zeile „Pro“ der Option D auf die Fassung der Entscheidung bringen (F-1); mit F-2 in 0020 und 0038, bevor diese angenommen werden; F-3 empfohlen |
| 0022 | annehmbar; F-4 und F-5 sind Wortlaut und blockieren nicht |
| 0060 | annehmbar; F-6 ist Pflege und blockiert nicht |

**HIGH:** keines. **Annahme-blockierend:** F-1 (in 0006) und F-2 (in 0020 und 0038, nicht im Paket); F-3 bis F-8
blockieren nicht.

**Übergabe:** Die Findings gehen an den Architect. Dieser Report ersetzt keine Verifikation.
