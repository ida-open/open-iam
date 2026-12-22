# Review-Report: slice-317 — 2026-12-22

**Review-Art:** Code-Review des disjunkten Formbildungsabschnitts gegen Plan, Entscheidungen und Konventionen.

**Gegenstand:** `slice-317`, Diff `00ed7c1be..36fa096bc`, Planstand `8f13873e0`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex · **Datum:** 2026-12-22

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

- Freigegebener Plan `slice-317` R3, §3 und §4, Nachtrag zur Formbildung und Implementer-Übergabe zu `36fa096bc`.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md),
  [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md).
- SPEC-235 Nr. 1–7, SPEC-236 Nr. 1–8, SPEC-237 Nr. 1–6, SPEC-240 Nr. 1–3, SPEC-241 Nr. 2 b), SPEC-246,
  SPEC-441 Nr. 2, ARC-061/062. Abgleich mit den vorgesehenen Anschlussaufgaben in `slice-279` und `slice-280`.
- `AGENTS.md` §3/4/6, `harness/README.md`, `harness/conventions.md`, Reviewer-Skill und
  v7.0.0 · `regelwerk/modul-10-review-harness.md`.
- Vorherige Berichte zu `slice-318`, `slice-556` und zum freigegebenen Starttrigger von `slice-317`.
- Architect-Auslegung zum vollständigen Attributkontext und Token in der gemeinsamen AAD-Formatquelle sowie
  zur weiteren verbindlichen Tresorbindung bis zum Commit. Gelesen wurden dazu §3 und die Implementer-Übergabe.

Der Quellstand wurde anhand der festgeschriebenen Git-Objekte gelesen. Die drei Spec-Straten der lesbaren Hauptkopie
sind bytegleich mit den Git-Objekten von `36fa096bc`. Die Normsuche umfasste `SPEC-235`, `SPEC-236`, `SPEC-237`,
`SPEC-240`, `SPEC-241`, `SPEC-246`, `PseudonymVault`, `PseudonymKeyProvider`, `equalityForms`, `afterEqualityForms`,
`TransactionFailed` und `PSEUDONYMIZATION_UNAVAILABLE`. Die für diesen Bauabschnitt einschlägigen Stellen wurden
mit der Planbindung und dem bestehenden Portvertrag abgeglichen. Der Nachweis der gemeinsamen Schreibwege folgt §4.

---

## Findings

Keine fachlichen Befunde am geprüften disjunkten Bauabschnitt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-security/src/main/.../pseudonym/PseudonymEqualityForms.kt` | geprüft, ohne Befund. Die aktive Speicherform stammt aus derselben Lesung und Formbildung wie die Gleichheitsformen aller lesbaren MAC-Schlüssel. Die vorhandene lesende Gleichheitsoperation nutzt dieselbe NFC- und Formkodierung. |
| `blf/core/blf-security/src/main/.../pseudonym/PseudonymWriteForms.kt` | geprüft, ohne Befund. Die reguläre Neuanlage und Wiedererfassung verwenden die Siegelzeile, die bestehenden Ports und die Transaktion des Aufrufers. Neuanlage zählt den ersten Versionsverweis und Wiedererfassung den weiteren. Unveränderte Fortführung zählt den Verweis ohne Schlüsselzugriff. Die bei Schlüsselwechsel geschuldete Siegelung nutzt den aktuellen Schlüssel und erhält die geschuldeten Suchschlüssel im Ersetzungsaufruf. |
| `blf/core/blf-security/src/main/.../pseudonym/PseudonymEncoding.kt` | geprüft, ohne Befund. Die MAC-Eingabekodierung bleibt bytegleich. Die gemeinsame AAD-Quelle umfasst den vollständigen Kontext und Token und verwendet die vom Architect bestätigte stabile interne Feldkodierung. Die späteren Öffnungs- und Laufpfade müssen dieselbe Quelle verwenden. |
| Bestehende Port- und Siegelbindung (`PseudonymVault`, `RecordPseudonymKeyStore`, `PseudonymSealBinding`) | geprüft, ohne Befund für den Abschnitt. Die tatsächlichen Portaufrufe laufen in derselben Mandantentransaktion. Die Siegelzeile wird vor Tresoroperationen gebunden; bei Erstbindung und anderen normierten Transaktionsfehlern bleiben die Transaktionssignale erhalten. Die transaktionale Wiederholung und der vollständige Rollback folgen im Anwendungsfall. |
| `blf/core/blf-security/src/test/.../pseudonym/PseudonymEqualityFormsTest.kt` und `PseudonymWriteFormsTest.kt` | geprüft, ohne Befund für die reguläre Formbildung. Die D1-Erwartungen stammen aus getrennt gebildeten Sollformen. Die T1-Fälle beobachten Referenzen, Form, Kontext, Aufrufreihenfolge und Suchschlüssel. Die synthetische Provider-Fixture öffnet die tatsächliche Siegelung mit separat gebildetem AAD. Der Rotationstest beobachtet den erhaltenen Token, die bisherigen und neuen Suchschlüssel sowie die zusätzliche Referenz. Die lokalen Port-Fixtures tragen Aufrufbelege. |
| Normierte Fehler- und Transaktionsbindung | geprüft. `TransactionFailed` bleibt an der Formbildungsgrenze erhalten, die erforderlichen Tresoroperationen finden in der Aufrufertransaktion statt. Die verpflichtenden Wiederholungs- und Rollback-Fälle an vollständiger Memory-/PG-Bindung sind in §3/4 des Slice-Plans ausgewiesen. |
| Architektur und Hard Rules | geprüft, ohne Befund. Die neuen Aufrufe der Schlüssel- und Tresorports bleiben in der generischen Pseudonymkomponente. Keine neue Modulabhängigkeit, keine Suppression oder Regelabsenkung. Die geänderten Hauptquellzeilen halten die 120-Zeichen-Grenze. `git diff --check` ist ohne Ausgabe. |
| Laufbelege | Die Implementer-Unit-R2 meldet `BUILD SUCCESSFUL in 1m 27s`. Je JDK21/JDK25 meldet der XML-Bericht 9 Equality-Fälle und 5 WriteForms-Fälle, jeweils 0 Fehler, 0 Fehlschläge und 0 übersprungene Fälle. Das Laufprotokoll nennt sechs tatsächlich gelaufene und bestandene Testeinheiten, je JDK `blf-security`, `blf-testing` und `referenzanwendung`. Der vollständige Gate-Lauf läuft zum Zeitpunkt des Reviews. |

Die gemeinsamen Anschlussarbeiten bleiben nach §3/4 verpflichtend. Der gesetzte T1-Wert besitzt einen
Versionsverweis, dessen Festschreibung mit der geschriebenen Version im Anwendungsfall zu koppeln ist. Beim
späteren gemeinsamen Writeranschluss muss der Tresorvertrag die aktuelle Eintragsbindung bis zum Commit und den
vollständigen Suchschlüsselbestand auch bei gleichzeitigen regulären Wiedererfassungen halten. Dazu gehört die
normierte Behandlung der Persistenz- und Wiederholungsfälle. Der Plan benennt diese konkrete noch zu bauende
Bindung. Die regulären Memory-/PG-, Writer-, Prozess-, Eindeutigkeits-, Audit-/Outbox-, Historien- und E2E-Belege
stehen zur integrierten Closure aus. Die gemeinsam beanspruchte Sensorbeschreibung und die Abdeckungsmatrix
folgen der festgelegten Dateiübergabe.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein für den geprüften Formbildungsabschnitt. Der Slice verbleibt gemäß R3 bis zur
vollständigen Produktintegration in seinem Zweig. Der Reviewbefund trägt den Abschnitt auf dem festgeschriebenen
Stand; die Integration und die unabhängige Verifikation des vollständigen Liefergegenstands folgen §4/5.
Die Prüfung erfolgte lesend, ohne eigene Testläufe oder Änderungen am Repository.

**Übergabe:** Implementer und Koordinator erhalten diesen Bericht. Der vollständige Review und Verifier-Handoff
über den integrierten Liefergegenstand stehen im selben Slice zur Closure an.
