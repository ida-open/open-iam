# Review-Report: slice-349-auftraege-der-neuberechnung-in-der-postgresql-persistenz-abdecken — 2026-12-16

**Review-Art:** Code-Review mit gezielter Nachschau.

**Gegenstand:** Erstprüfung `c773308a7..fbe6f0f7b`. Nachschau auf `fe87fc518` und `6b44ff642`.
Lieferdiff `3e48d79a5..68b81c25c` nach dem Merge `78e0cc7ed`.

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

- `slice-349` §1 und §3, [Spezifikation](../../spec/specification.md) mit `SPEC-004`, `SPEC-386`, `SPEC-402`,
  `SPEC-441`, `SPEC-539` und `SPEC-542`. [Architektur](../../spec/architecture.md) `ARC-009` und `ARC-072`.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 6,
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) und
  [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md).
- `AGENTS.md` §3.7, §3.8 und §4. Vorherige Review-Befunde aus `slice-338` und `slice-348`.

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Paketkennung blieb bei der Konfliktprobe gleich | §3 | Auftragstest | ja | Tragende Stelle ohne Fall |
| F-2 | LOW | KDoc sagte Atomarität zu | `AGENTS.md` §3.7 | Urhebertest | ja | Tag nennt mehr als der Fall prüft |
| F-3 | MEDIUM | Versuchszähler wurde still verengt | JDBC-Vertrag | Auftragszeile | ja | Lesefehler geht verloren |
| F-4 | LOW | §3 weist echte Geltungsräume den Unit-Fällen zu | §3 | Satz- und Zustandstabelle | ja | Trägerzuordnung |

**F-1.** `PostgresRecalculationStoreTest`, „Belegte Auftragskennung meldet Konflikt je abweichendem Teil der
Ursachenzuordnung“, variierte von `RuleVersion` die Version. Die Paketkennung war eine eigene Zusage in §3.

**F-2.** `PostgresRecalculationInputsTest`, „atomarer Abschluss eines Auftrags an Urheberzeilen“, bezeichnete
im KDoc die Datenbankwirkung. Der Fake beobachtete die Übergabe des einzelnen Auftrags und seiner Schlüssel.

**F-3.** `PostgresRecalculationStore`, `attempts = rows.recalculationLong("attempts").toInt()`, verengte ein
`BIGINT` aus dem gültigen DDL ohne Bereichsprüfung. Das frühere JDBC-`getInt` liefert bei übergroßem Wert einen
Lesefehler. Die Verengung konnte einen anderen Versuchszähler zurückgeben.

**F-4.** In §3 schreibt die Unit-Spalte zu `SPEC-441` Nr. 2 g) den Zugriff in `INSTALLATION`, die Abweisung
eines fremden Transaktionsgeltungsraums und die neutrale Meldung den Fakes zu. Die neuen Unit-Fälle beobachten
die Weitergabe des passenden Mandanten und die Abweisung eines abweichenden Argumentmandanten.

## Nachschau

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 | Behoben in `fe87fc518`. | Paketkennung und Paketversion variieren getrennt. Der Ausgang ist `CONFLICT`. |
| F-2 | Behoben in `fe87fc518`. | Der KDoc benennt den Auftrag und die Kennung. §3 weist die Wirkung PostgreSQL zu. |
| F-3 | Behoben in `fe87fc518`. | `RecordRows.int32` bindet das bisherige JDBC-`getInt`. PostgreSQL belegt den Fehler. |
| F-4 | Offen zur Planner-Closure. | §3 ordnet Geltungsraum und neutrale Meldung den PostgreSQL-Trägern zu. |

Die Integration liest einen synthetischen Zähler außerhalb des Int-Bereichs über den öffentlichen Speicherport.
Die Transaktion meldet `UNAVAILABLE` mit SQLSTATE `22003`. Zulässige Zähler bleiben im vorhandenen Rundweg erhalten.
Die Mergenachschau auf `78e0cc7ed` bestätigt, dass die Korrekturen vollständig übernommen wurden. Die Suite
`PersistenzVertragsfaelleTest` führt das Bereichsorakel und die präzise Fälligkeit im selben Vertragsfall aus.

**Auflage zu F-4.** Die Unit-Spalte führt Weitergabe des passenden Mandanten und Argumentabweisung. Die
PostgreSQL-Spalte nennt `PERS-CT-18` aus `RecalculationStoreScope.scopeIsChecked`. Der Fall führt B regulär in
`INSTALLATION` und A regulär in `TENANT(A)` aus. In `TENANT(A)` weist er Aufrufe für B ab, in beiden
Geltungsräumen abweichende Datensätze. `expectScopeViolation` prüft, dass die Meldung B nicht nennt. Die
PostgreSQL-Methode `Seitenanker gehören in beiden Transaktionsgeltungsräumen zum angefragten Mandanten` hält
passende und fremde Anker für Eingänge und Vermerke bei Aufruf A in `TENANT(A)` und `INSTALLATION`. Der Fall
`die Neuberechnungsoperationen weisen einen fremden Transaktionsbereich ab` prüft den Typ der Abweisung für
seine einzeln aufgerufenen Operationen. Die bestehenden Fälle tragen diese Zuordnung.

## Prüfungen und Scope

- 23 neue Unit-Methoden auf JDK 21 und 25. Die Funktionsgruppen decken Aufträge und Lease-CAS, Aktivierung und
  Urheber sowie skalare und portable Vermerke ab. Die Probes halten die beobachteten Aufträge und Rückgaben fest.
- Die nativen PostgreSQL-Fälle halten Fälligkeit, das Warten und Überspringen gehaltener Zeilen, das atomare
  Änderungsergebnis und den Bereichsfehler. Der neue Zeitpunkt eine Nanosekunde nach Lease-Ablauf bleibt fällig.
  Ein gespeicherter `DISCARDED`-Auftrag bleibt außerhalb der Fälligkeitsauswahl.
- `make integration-test` lief auf `694026180` und endete um 06:04:43 MEZ mit Exit 0. PostgreSQL meldet in
  der Stichprobe 142 Tests in 30 Suiten ohne Fehler, Fehlschläge oder übersprungene Tests.
  Der Laufhash stimmt mit dem übernommenen Integrationsstempel überein. Alle fünf Integrations- und DDL-Einheiten
  waren gültig.
- `make contract-test` meldet 558 PASS. `make spec-abdeckung` meldet 0 Befunde. Die Matrix führt den gültigen
  PostgreSQL-Nachweis je Einheit. `make coverage-check` misst 61,9 % Zeilen (1925/3106) bei 60 % Untergrenze.
  Spezifikation und Konfiguration stimmen überein. Für die Persistenz zählt der volle Klassennenner.
- Der Lieferdiff berührt keinen der E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7. `git diff --check` ist grün.

**Risikoabgleich zu §6.** Die gemeinsam verwendete Zeilennaht ergänzt genau den bisherigen Zugriff auf den
Versuchszähler. Öffentliche Portsignaturen, Transaktion, SQL-Sperrwirkung, Lease-Vergleich und Datenform sind
im statischen Vergleich erhalten. Physische Konkurrenz, Sperren und JDBC tragen die nativen Fälle. Die
Abbildung des Ausgangswerts nutzt den bestehenden Kodek. Die erste JDBC-Ausnahme betrifft ausschließlich
das Archiv aus der öffentlichen Basis. Slice 349 meldet keine eigene Klassenausnahme.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| PostgreSQL-Adapter · Hauptcode und Nähte | Geprüft, ohne offenen Befund. |
| Unit- und Integrationsquellen | Geprüft, ohne offenen Befund. |
| Sensoren, Matrix und Abdeckungsuntergrenze | Geprüft, ohne offenen Befund. |
| Öffentliche Port- und Zusammensetzungsgrenzen | Geprüft, ohne Befund. |

## Summary

| Kategorie | Gefunden | Offen |
|---|---|---|
| HIGH | 0 | 0 |
| MEDIUM | 2 | 0 |
| LOW | 2 | 1 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall · Tag nennt mehr als der Fall prüft ·
Lesefehler geht verloren · Trägerzuordnung.

**Review-Urteil:** Der technische Lieferstand `68b81c25c` ist konform. `make gates` endete um 06:14:28 MEZ
mit Exit 0. Der Gate-HEAD-Stempel und der Inhalts-Hash decken den sauberen Stand. Die Doku-Prüfung meldet
2742 Dateien und 0 Befunde. Die Stempelprüfung ist grün.

F-4 ist die dokumentarische Auflage für die Planner-Closure. Der Plan ordnet die oben genannten PostgreSQL-
Träger in §3 zu. Aus dem geprüften Verhalten ergibt sich keine offene Vertragsabweichung. Die Bestätigung
der DoD liegt beim unabhängigen Verifier.
