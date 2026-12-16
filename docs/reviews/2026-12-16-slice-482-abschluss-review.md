# Review-Report: Slice 482 — 2026-12-16

**Review-Art:** Code und Sensorbeschreibungen gegen Slice-Plan, Entscheidungen und Konventionen.

**Gegenstand:** `slice-482`, Quell-Diff
`9091f549de671718da62dab48f2214c47db2f086..291336841e6d053f43ac57df7055fc27ccb93eb1`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · <!-- d-check:ignore (Repo-spezifischer Skill-Pfad) -->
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

- `slice-482` §1 und §3, `slice-350` für die offene Persistenzabdeckung, `AGENTS.md` §3, §4 und §6.
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- `SPEC-441` Nr. 2, Nr. 3 a), Nr. 4 d) und Nr. 7, `SPEC-385` Nr. 10, `SPEC-352` Nr. 1,
  `SPEC-537` Anm. 8 Nr. 5 a) und `SPEC-542` Anm. 10 Nr. 6 und 7.
- [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Persistenz-Reviews zu `slice-474`, `slice-478`, `slice-479`, `slice-480` und `slice-340`.

---

## Findings

Keine offenen Code-Review-Befunde im geprüften Quell-Diff.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Zählersitzung · Verbindung, Schlüssel und SQL | Geprüft, ohne Befund. `PostgresUnitOfWork` reicht dieselbe Verbindung an die Sitzung und die Lesetransaktion. `JdbcCounterSession` bindet einen `CounterSlot` für Rechte auf dieser Verbindung. Berechnung, Sperranweisungen, Messmarke und Prüfung des Freigabeergebnisses entsprechen dem Ausgang. Der native Fall vergleicht den sichtbaren PostgreSQL-Schlüssel mit dem regulären transaktionsgebundenen Rechtesschlüssel, liest ihn nach einem Rollback derselben Verbindung und beobachtet nach Rückkehr Autocommit und Freigabe. |
| Zählersitzung · Aufräumen und Fehler | Geprüft, ohne Befund. Die Eingangsprüfung liegt vor dem Sperraufruf. Nach erfolgreicher Sperre läuft die Arbeit. Bei offener Transaktion folgt im Ausgang zuerst Rollback, dann Autocommit, dann die Freigabe. Der Fehler beim Sperrerwerb oder in der Arbeit bleibt dasselbe Objekt. Scheitert die Aufräumfolge, wird die Verbindung verworfen. Ein Fehler dabei hängt am Aufräumfehler und dieser am ursprünglichen Arbeitsfehler, sofern er vorliegt. Die Fakes beobachten Aufrufreihenfolge und Ausnahmeidentität. |
| Zählertilgung · `JdbcCounterErasure` | Geprüft, ohne Befund. `eraseTenant` bindet vor der Limitprüfung. Rechte kommen vor Paketen. Mandantenbindung auf beiden Seiten der Paket-Teilabfrage, aufsteigende Paketordnung, Restlimit und Aktualisierungszahlen entsprechen dem Ausgang. Der vorhandene Unit-Fall beobachtet die Weitergabe des Restlimits und die Summe. Der native Fall liest die Zustandswirkung bei fortgesetzter batchweiser Löschung mit einem zweiten Mandanten. |
| Audit-Kopf · Auswahl, Sperre und Nullwerte | Geprüft, ohne Befund. Die Verbindung und die aus dem Geltungsraum gewählten Tabellen, Mandantenparameter beziehungsweise Singleton-Bedingung bleiben an der Transaktion. `FOR UPDATE` und die Messmarke sind an den sperrenden Leseweg gebunden. Anlage und Leseaufruf behalten ihre Reihenfolge. Die Projektion läuft innerhalb der Ressourcenklammer und reicht SQL-NULL bei Auditkennung und Ereignishash durch. Der leere Resultatsatz liefert null. Die Installationsbindung prüft Kennung und Wurzel vor der Projektion. Die gespeicherten Bindungsspalten sind Pflichtspalten. |
| Portgrenzen und öffentliche Sicht | Geprüft, ohne offenen Quellbefund. `CounterSession`, `CounterErasure` und `AuditHeadAccess` übergeben nur die für ihre Ablaufgrenze nötigen Operationen. Die bestehenden öffentlichen Store-Konstruktoren und Portmethoden behalten ihre Signaturen im Quell-Diff. `JdbcAuditRow` behält ihren Paket- und Klassennamen. Der kompilierte ABI-Vergleich gehört zum Verifikationsbeleg. |
| Testtags und Sensoren | Geprüft, ohne Befund. Die neuen Tests benennen ihre konkreten Adapterwirkungen und fügen der Abdeckungsmatrix keine Vollzuordnung hinzu. Sensorindex und Beschreibung der Unit- sowie Integrationseinheit nennen die neuen Fallbindungen im selben Diff. Die zwölf Diff-Pfade liegen außerhalb der geschlossenen Auslöserliste der E2E-Pflicht nach `SPEC-542` Anm. 10 Nr. 7. |
| Coverage-Grenze | Geprüft, ohne Befund. Auf diesem Quellstand zählt der gesamte Umbau im Modul. Eine spätere Ausnahme je Klasse setzt null JaCoCo-Zweige und native Wirkungsbelege voraus. `JdbcAuditRow` wird auch von Ereignis- und Prüfpunktpfaden genutzt. Der Beleg für ihre gesamte Klasse muss daher auch Rohwert- und Flag-Zugriffe dieser Pfade erfassen. |

Der Quellreview umfasst den fest benannten Commit und den statischen Pfadvergleich. Der Verifier prüft
Laufergebnisse, Stempel, kompilierte ABI und Messwerte des Lieferstands.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein im Quellreview auf `291336841`.

**Übergabe:** Verifikation nach Unit- und nativen Läufen einschließlich Liefergate, ABI und Messnachweis.

## Nachreview auf `feeef211bb74c48f43f0b9776e1d96e302ff0aee`

Geprüft ist der Folgediff ab `291336841e6d053f43ac57df7055fc27ccb93eb1`. Er ändert den nativen Sitzungsfall, den
Plan und die Integrationssensorbeschreibung.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der erste Quellreview übersah zwei modulinterne Aufrufe im separat kompilierten Integrationsquellsatz. Der erste Lauf meldete für beide Aufrufe einen Kotlin-Sichtbarkeitsfehler. | [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) · `SPEC-542` Anm. 10 Nr. 2 | `PostgresCounterStoreIntegrationTest.kt` · `tx.jdbc(tenant)` und `PostgresCounterStore.withSharedRights` auf `291336841` | Ja, Kompilierung des Integrationsquellsatzes über `make test` | Modulinterne Aufrufe im Integrationsquellsatz |

**F-1 im Quellreview geschlossen.** Der korrigierte Fall verwendet öffentliche `PostgresUnitOfWork`-Einstiege und
`PostgresCounterStore.lock`. Derselbe Mandant, derselbe öffentliche Rights-Zähler und ein Pool mit einer
physischen Verbindung begrenzen beide Sperrwege. Ein getrennter PostgreSQL-Zugang prüft `pg_locks` für den
ermittelten Backend-PID. Nach dem gewöhnlichen Transaktionsweg ist der Schlüssel freigegeben. Der
`rightsSnapshot` hält ihn während der Arbeit und unmittelbar nach dem echten Rollback. Nach Rückgabe des
Leihobjekts prüft der Fall Autocommit und Freigabe auf diesem Backend. Der Autocommit-Wert ist der beobachtete
Endzustand nach der Poolrückgabe. Die Reihenfolge vor der Rückgabe trägt das Unit-Orakel der Sitzung.

Der Fall erbt den Klassen-KDoc-Tag `SPEC-441 Nr. 3`. Die Matrix zählt unter `SPEC-441`. Der Fall trägt zur
Sperraussage in Nr. 3 a) bei und sein Prüfumfang umfasst Schlüssel, Sitzung und Freigabe. Die Sensorbeschreibung
stimmt mit diesen Beobachtungen überein. Alle drei Pfade des Folgediffs liegen außerhalb der E2E-Auslöserliste
nach `SPEC-542` Anm. 10 Nr. 7.

**Merge-blockierend:** nein im Nachreview auf `feeef211`. F-1 ist quellseitig geschlossen
(**Finding-Klasse:** Modulinterne Aufrufe im Integrationsquellsatz). Kompilierung und native Ausführung auf
dem neuen Stand verifiziert der getrennte Lauf.
