# Review-Report: slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken — 2026-12-16

**Review-Art:** Code-Review gegen Slice-Plan §3 und Repo-Konventionen mit gezielten Nachschauen.

**Gegenstand:** `slice-340`, technischer Lieferdiff `ce27940fc..a868fa845` (25 Dateien).
Audit-Schreiben `11e268df9`, Audit-Lesen `9b2324dfc`, Herkunft `6b39e7355`, Tresor `764005bc5`,
Fehlerorakel `0414cef30`, Architektur-Nacharbeit `9fb4ed104` und abschließender Fall- und Laufbezug
`a868fa845`.

**Skill:** `.harness/skills/reviewer.md` @ `3ec2742b8` · <!-- d-check:ignore (Repo-spezifischer Skill) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16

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

- `slice-340` §1 bis §3 und `wave-011-testabdeckung` §5. `SPEC-123`, `SPEC-222`, `SPEC-236`, `SPEC-352`,
  `SPEC-441`, `SPEC-537`, `SPEC-539` und `SPEC-542`. [Spezifikation](../../spec/specification.md)
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance) und
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität).
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 6,
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5,
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) und
  [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md).
- `AGENTS.md` §3.7 bis §3.9 und §4. `slice-448` §1 Abweichung 1 (Entwurf aus `seal`).

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Audit-Unit beansprucht Sperre und Folge. | `SPEC-441` Nr. 7 | Schreibtest unten | ja | Tag-Reichweite |
| F-2 | MEDIUM | Leseorakel verfehlt die Fehlergrenze. | `SPEC-441` Nr. 7 | Lesetest unten | ja | Trägerzuordnung |
| F-3 | LOW | Fachorakel bindet interne Ausnahmetypen. | `SPEC-236`, `SPEC-441` | Tests | ja | Fall schreibt Ist fest |
| F-4 | LOW | Präfix-Fachzelle bindet Java-Ausnahmetyp. | `SPEC-441` Nr. 7 d) | §3 unten | ja | Fall schreibt Ist fest |
| F-5 | MEDIUM | Matrix weist den nativen Lauf als unbewertet aus. | [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) | Matrix unten | ja | Trägerzuordnung |
| F-6 | MEDIUM | Interner Zugriffstyp trägt den Portpräfix. | [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) | Audit-Speicher unten | ja | Portname |

**F-1.** `PostgresAuditLogTest.kt` auf `11e268df9` nennt „Anhängen sperrt den Kopf …“ und ordnet die Folgenummer
`SPEC-441` Nr. 7 zu. Der Fake beobachtet Aufträge und einen technischen Zähler. §3 gruppiert vier der sieben
Altmethoden unter „Die Fälle zu Governance-Rundlauf … behalten ihre Methode“, ohne ihre vollständigen Namen.

**F-2.** `PostgresAuditChainStoreTest.kt` auf `9b2324dfc` verwendet `probe.readError = error`. Die Ausnahme
entsteht vor dem Zeilen-Callback. `SPEC-441` Nr. 7 unterscheidet den Zugriffsfehler nach Identifikation einer
Zeile vom Fehler beim Dekodieren ihrer Struktur.

**F-3.** `PostgresPseudonymVaultTest.kt` und `PostgresObjectVersionProvenanceTest.kt` erwarten auf `37dc86cab`
`IllegalStateException`, `IllegalArgumentException` und bei der Referenzoperation den exakten Meldungstext.
`SPEC-236` Nr. 8 d) und `SPEC-441` Nr. 4 f) (2) geben Fehlerausgang und Wirkung vor. `SPEC-236` Nr. 8 verlangt
eine Meldung ohne Klartext und Schlüsselmaterial.

**F-4.** Die Zeile „Unpassendes Audit-Präfix“ in §3 auf `4d5e29fba` führt `IllegalArgumentException` im
Fachorakel. Der Fall in `PostgresAuditChainStoreTest.kt` prüft diesen Typ für `archive` und `remove`.
`SPEC-441` Nr. 7 d) verlangt eine Aufruferausnahme ohne Fehlercode, Teilwirkung oder Hinweis auf eine andere Kette.

**F-5.** `docs/developer/spec-abdeckung.md` auf `4d5e29fba` zeigt für die Persistenzeinheit „nicht bewertet“
und „Eingangshash weicht ab“. Der §3-Satz „Die PostgreSQL-Spalte bindet die nativen Fälle an diesen Prüfstand“
beschreibt bereits den Zustand nach Übernahme des erzeugten Stempels und Neugenerierung der Matrix.

**F-6.** `make architecture-check` beanstandete beim Vollgate auf `4d5e29fba` die interne Deklaration
`AuditChainStoreAccess` als `construct-leak`. Sie beginnt mit der Kennung des öffentlichen Ports `AuditChainStore`.

## Nachschau

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 | Behoben in `472eff901`. | Lokale Auftragsform, Zählergrenze, vier Methodennamen und native Spaltenorakel. |
| F-2 | Behoben in `6b39e7355`. | JDBC-Feldfehler nach `audit_id` oder `sequence` erreicht unverändert den Aufrufer. |
| F-3 | Behoben in `0414cef30`. | Ausnahme und Wirkung bleiben geprüft. Normative Meldungsprobe prüft Neutralität. |
| F-4 | Planner-Closure. | Die Typprüfung gehört als technische Adapterform in §3. |
| F-5 | Behoben in `a868fa845`. | Die nach dem Stempel erzeugte Matrix führt `Einheit PASS`. |
| F-6 | Behoben in `9fb4ed104`. | Zugriff heißt `AuditStoreAccess`. Architekturprüfung mit 0 Befunden. |

Der Tresortag in `cc871260d` nennt Nr. 8 d) für Fehlen und f) für Neusiegelung und Eindeutigkeit. Die
Herkunftswächter in `0414cef30` schlagen bei unerwartetem Pfad- oder Schreibzugriff als Assertionsfehler an.

## Geltung der Belege

- **Audit-Schreiben.** Der produktive JDBC-Pfad bleibt an die aufrufende Transaktion und an den geprüften Raum
  gebunden. Kopfoperation, `seal`, Ereignisauftrag und Kopffortschreibung folgen in dieser Reihenfolge.
  Die sieben bisherigen Methoden sind in §3 fallgenau zugeordnet. `AuditSchreibpfadIntegrationTest`
  trägt echte Kopfsperre, Wurzelbindung, Rohfelder und Rollback. `KetteMitDriftIntegrationTest` liest die
  optionalen Spaltenwerte einschließlich SQL-NULL. `PERS-CT-18` beobachtet den tatsächlichen Geltungsraum.
- **Audit-Lesen.** Cursor und Seite stammen weiter aus derselben Abfrage. Prüfpunkt und Installationsbindung
  teilen ein Lesebild. Die Unit-Probe unterscheidet vollständige Zeilen, `Damaged` mit Kennung oder Sequenz
  und einen Fehler des bereits identifizierten Feldzugriffs. `AuditPruefLesebildIntegrationTest` trägt die
  schreibfreie Sicht und den Datenhaltungsfehler. `AuditLesepfadIntegrationTest` und `PERS-CT-16` tragen Archiv,
  Cursor- und Präfixgrenzen, Rollbacks und Kopfbindung.
- **Versionsherkunft.** Mandant, Typ, Objekt und Version binden den transaktionalen Nachweis. Das Orakel
  unterscheidet Versionslücke, Altversion ohne Beleg, Belegzuordnung und Schreibwirkung 0 oder 1. Die SQL-Abfrage
  behält beide inklusiven Grenzen, die Fortschreibung ihre Beschränkung auf den unbelegten Stand. Die
  Registrierung wird erst nach genau einer ergänzten Zeile verbraucht. `ObjectVersionProvenanceIntegrationTest`
  beobachtet den tatsächlichen Bestand, den Rollback und die Grenze geschützter Fachwerte. Codec-Rundläufe
  tragen Urheber, Zeit, Entscheidungs- und Wegbezüge sowie abwesende optionale Werte.
- **Tresor.** Funktionsnamen, Parameter, Kontext- und Transaktionsbindung entsprechen dem ursprünglichen
  JDBC-Pfad. Funde behalten Bytewerte, Suchschlüssel und Zähler. Fehlende Einträge, Duplikat und zulässige
  Freigabe führen zu getrennten Ausgängen. Der Neusiegelungsauftrag trägt Schlüssel und Siegelung. `VLT-CT-04`
  bestätigt den gespeicherten Zähler und neuen Schlüsselbestand. `VLT-CT-01` bis `VLT-CT-06` tragen
  Referenzwirkung, beschränkte Tilgung und Rückrollen. `PostgresPseudonymVaultIntegrationTest` prüft die
  tatsächliche Rollen- und Funktionsgrenze sowie den Bestand nach einer Kollision.

## Laufbelege

- Architektur, 33 Unit-Methoden je JDK 21 und 25, `make contract-test` (558 PASS) und Messung endeten auf
  `9fb4ed104` um 07:47:36 MEZ mit Exit 0. `make spec-abdeckung` meldet 2264 Fallkennungen,
  508 Festlegungen ohne Nachweis und 0 Formbefunde. Alle drei Integrationseinheiten stehen auf `Einheit PASS`.
- `make integration-test` endete auf `9fb4ed104` um 07:49:42 MEZ mit Exit 0. Die frische
  PostgreSQL-Stichprobe meldet 143 von 143 Fällen in 30 Suiten ohne Fehler, Fehlschläge oder übersprungene
  Fälle. Alle fünf Einheiten meldeten PASS. Der in `a868fa845` übernommene Eingangshash lautet
  `10e270be271493fce0d8de96d10b25594246c8abdc24fda7a8faa9b61d09f292`. Seit dem Prüfstand änderten sich
  Slice-Plan, erzeugte Matrix und beobachtete Stempel.
- `make coverage-check` misst 65,9 % Zeilen (2130/3230) und 65,4 % Zweige (1302/1990) im vollständigen
  Persistenznenner. `SPEC-539`, Historie und `tools/repo/coverage/untergrenzen.txt` führen die nach
  der Sperrklinke erreichten 65 %. Die Archivuntergrenze beträgt 80 %.
- `make gates` endete am 2026-12-16 um 08:01:24 MEZ mit dem beobachteten Exit 0. Die Doku-Prüfung meldet
  2751 Dateien und 0 Befunde. Architektur, Vertragsbericht und Stempelprüfung sind grün. Der
  Gate-HEAD ist `a868fa845693a91bc6b019adb7dafabd35f85e6f`, der aufgezeichnete Inhalts-Hash lautet
  `bc7bec7e279eb4573ca5aaac2c8ed13dd1c05e2a950e0b96840061594f2bfb1c`.
- Die rotierende Stichprobe schrieb bei gleichem Eingang und PASS ein einzelnes abweichendes Zeilenmessbit
  zu `WallContractClock` in `stempel/test-blf-testing-jdk21.abdeckung`. Der Implementer sicherte den Lauf
  und nahm dieses Messbit nach Exit 0 zurück. Der saubere Arbeitsbaum hat den Inhalts-Hash
  `a511122a5c93a2ecf6209a7564b1631f63f67b04af5abe7b89d4acfff408828a`. Der durch das Gate gebundene Hash
  enthält das Messbit. Der Implementer-Handoff führt beide Zustände. Vor dem Push gilt der eigene Vollgate-Lauf
  auf dem sauberen endgültigen Liefercommit.

Der Lieferdiff berührt keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. `git diff --check` ist grün.

## Planbezug für die Closure

§3 führt den unpassenden Rückgabewert von `seal` als technische Probe auf. Die noch offene Lesart zu
`SPEC-441` Nr. 2 g) bleibt bei `slice-448` §1 Abweichung 1 „Mandant des Entwurfs aus `seal`“. Sie gehört als
Träger in §7. `PERS-CT-18` prüft die tatsächliche fachliche Geltungsraumbindung. F-4 braucht zusätzlich
in §3 die Grenze zwischen der fachlichen Aufruferausnahme ohne Code und der technischen Adapterform.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Produktionspfade · Audit, Herkunft und Tresor | Geprüft, ohne offenen Befund. |
| Transaktion, JDBC, Scope und Rollenbindung | Geprüft, ohne offenen Befund. |
| Unit- und Integrationsquellen | Nachgesehen, offene Dokumentation in F-4. |
| Sensoren, Stempel und Coverage-Konfiguration | Geprüft, Nachschau F-5 und F-6 bestanden. |

## Summary

| Kategorie | Gefunden | Offen in der Planner-Closure |
|---|---|---|
| HIGH | 0 | 0 |
| MEDIUM | 3 | 0 |
| LOW | 3 | 1 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Trägerzuordnung · Tag-Reichweite · Fall schreibt Ist fest · Portname.

## Verdikt

**Merge-blockierend:** nein. Die fachliche und technische Änderung auf `a868fa845` ist konform.

**Übergabe:** Der Planner verankert F-4 in §3 und `slice-448` in §7. Vor Veröffentlichung wird der exakte
Liefercommit geprüft. Der Verifier bestätigt unabhängig die DoD und die Reichweite der Nachweise.
