# Review-Report: slice-061 — ADR-0150, Spezifikation und Plan R2 — gezielte Nachschau

**Review-Art:** Design und Plan, unabhängige gezielte Nachschau des gemeinsamen vorläufigen Normentwurfs.

**Gegenstand:** R2, `norm-und-folgeplaene.patch` mit SHA-256
`6ecd448ef5c1b7db48418eb69cc05810d0f84e0d25749bca8e66ce53e42d89e4` und `plan-061.patch` mit SHA-256
`e57c76ad118f91e99a4d05e0ac5ab7753a90b7684a591d5db9702b7b3ea9bade`. Die Bezugsfassung für die
Norm und die offenen Folgepläne ist Hauptzweig `730265957`. Die Planergänzung ist auf Grundlage des
konkret ergänzten in-progress-Plans entstanden. Prüfsummen selbst nachgerechnet, beide Patches mit
`git apply --check --whitespace=error-all` erfolgreich geprüft. Erststand R1 im Bericht
`2026-12-21-slice-061-adr-0150-spec-plan-review.md`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Rolle:** Codex (Reviewer) · **Datum:** 2026-12-21.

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

**Eingangs-Kontext:** Beide R2-Patches und die vollständigen Lesefassungen, der R1-Bericht mit seinen vier
Befunden, die geltenden
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md)/0130/0135/0143/0146 sowie
die kanonischen Quellen und tatsächlichen
Produkt-/Vertragswege des Erstlaufs. Erneut gelesen wurden insbesondere SPEC-001, SPEC-004 j)/l),
SPEC-253 Nr. 10 c), SPEC-386 Nr. 9 a), SPEC-402 Nr. 2/7, SPEC-403 Nr. 4, SPEC-441 Nr. 4 g) (2) und
PERS-CT-29, SEC-103 h) sowie die in den korrigierten Trägerplänen 522, 417, 512 und 174 benannten
Produkt- und Entscheidungsgrenzen.

## Findings der Vorrunde

### F-1 — HIGH — geschlossen

Die Neufassung von SPEC-004 j) bindet ausdrücklich die geschuldete jeweilige Berechnungswirkung an den
zutreffenden Auftrags-CAS. Sie unterscheidet regulären Abschluss, ausgelassene und allein zurückgehaltene
Ergebnisse, Vermerkwirkung, `POLICY_LIMIT_EXCEEDED` mit Wiederholung und geschuldeter Wirkung sowie
`POLICY_UNAVAILABLE` ohne diese Wirkung. Die notwendige Urheberfortschreibung gehört zu demselben Commit wie
Wert, Vermerk, Audit und der jeweils geschuldete Auftragszustand. Die Abweisung des ursprünglich verlangten
Werts bleibt nach SPEC-402 Nr. 7 b) ohne entsprechende Schreibwirkung. Die nach SPEC-386 Nr. 9 a) ausdrücklich
vorgeschriebene Setz-/Vermerkwirkung hat nach Nr. 7 c) (2) ihre eigene geschuldete Urheberfortschreibung.
Die Änderung steht abgestimmt in [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md) Nr. 3,
SPEC-004 j)/l), SPEC-402 Nr. 7 c)/g), SPEC-386 Nr. 9 a)
und SPEC-403 Nr. 4. Die Plan-Prüftabelle und die Fitness verlangen die regulären Beobachtungen auch ohne neue
Version, mit tatsächlich gefordertem Retry und den unveränderten Ausgängen. Die noch nicht gebauten
Verwerfens- und Bestätigungsoperationen haben ihre konkreten Träger 522 und 512. 417 hält das Ende des
Verwerfensvermerks samt beobachteter Herkunft. 174 behält die Entscheidung über den überholten Wert und
wendet auf deren tatsächliche Attributwirkungen den verbindlichen Vertrag an. Der Bau der gegenwärtigen
produktiven Berechnung bleibt bei 061.

### F-2 — MEDIUM — geschlossen

Die vorgelagerte Gültigkeit und beide Vergleiche folgen derselben Wertsemantik nach SPEC-001, SPEC-254 und
den festgelegten Speicherformen nach SPEC-235/236. Der vollständige Nachzustand wird auf der gespeicherten
passenden Version bestimmt. PERS-CT-29 nennt zwei zulässige numerisch gleiche Dezimallisten-Kodierungen für
beide Vergleiche und die Unterscheidung fehlender Eigenschaft, leerer Liste und `UndeterminedValue`. Es fordert
fehlende und zusätzliche Zuordnungen je Operation, widersprüchliche benannte gültige Werte und widersprüchlichen
vollständigen Nachzustand, sowie die Versions- und Geltungsraumausgänge mit unverändertem Bestand und
Urhebermengen. Der frühe reine Eingabefehler, der Fehler vor Schreiben nach Bestandslesung und der Versionsrücklauf
sind getrennt. ADR und Plan nennen dieselben konkreten Beobachtungen an den real gebundenen Adaptern. Die
bestehende fachliche Gültigkeitsprüfung und das Programmfehlerregime bleiben maßgeblich.

### F-3 — MEDIUM — geschlossen

SPEC-402 Nr. 7 c) (2) bindet die Eingangspositionen und Kantenmengen einschließlich leerer Mengen sowie benannter
Zweige je einzelner berechneter Position. Die neue verbindliche Zuordnung verlangt die Lesung in derselben
Transaktion nach Nr. 7 d), auch bei der Bestätigung gleicher Ergebnisse. Der Plan benennt konkret
`RecalculationPreparation`, `RelationExpressionReads`, die gepinnten `RuleDependency.readPaths`,
`RecalculationRunner`, `RecalculationRightCheck` und die regulären Fach- und PostgreSQL-Fälle. Zwei Ergebnisse mit
verschiedenen Eingangsständen, benannte Zweige und leere Kantenmengen gehören zur Fallbeschreibung; beide
gespeicherten Urhebermengen sind nach Commit bei neuer Version und Gleichwert-Bestätigung zu beobachten. Die
bisherigen Regeln für Berechtigungsprüfung, Auftrags- und Ereignisursachen gelten vollständig. Die
Prozessschrittlesungen bleiben fachlich und zeitlich bei 566.

### F-4 — MEDIUM — geschlossen

SPEC-253 Nr. 10 c), SPEC-402 Nr. 2/7 und [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md)
Nr. 4 bestimmen die wirklich verlangten Konto-Eigenschaften
und ihre Urheber aus dem verifizierten Auftrag. Die bestehende geschuldete Erhaltung von Erweiterungsattributen,
Führerschaft des Paars und SEC-103 h) gelten. Bei verlangtem Gleichwertschreiben wächst die Standmenge ohne
neue Version. Eine reine Verifikation ohne verlangtes Kontoschreiben führt diese Wirkung nicht aus. ADR und
Plan fordern konkrete Fachfälle zu Anlage, Nachführung, optionaler Entfernung, Gleichwertfortschreibung und
reiner Verifikation, unter beobachteter Nachbarposition, tatsächlicher Auftrag-Herkunft und Versionssemantik.
Der real vorhandene Pfad `OrderProcessor.writeTransition` bindet `Accounts.verified` in derselben
`VERIFIED`-Transaktion. Die Prüfungen sind bei diesem regulären Träger und `KontoTest` verankert.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md`, `spec/architecture.md`, `docs/plan/adr/` | Technische Präzisierung der bestehenden Bindung, drei Alternativen, konkrete Fitness und Folgen für die öffentliche Schnittstelle. Lastenheft und Architektur unverändert; ältere Accepted-ADRs gelten vollständig. Geprüft, ohne weiteren Fachbefund. |
| Norm R2 gegen Norm R1 | Ausschließlich F-1 bis F-4 und dazugehörige Querverweise präzisiert. Vollständige Version, Versionspositions- und Feldbeleg, Gleichheitsformen, Geltungsraum, Ersatzmengen, Objekt- und Mandantenentfernung, Relation und die bisherigen Schutz-, Audit-, Outbox-, Transaktions- und Wiederholungsanforderungen bleiben verbindlich. Geprüft, ohne weiteren Fachbefund. |
| PERS-CT-29 / öffentlicher Storevertrag | Gemeinsamer Bestand, beide tatsächlich gebundenen Speicher, reale Teilberichte, ISO-/Erasure-Fälle, öffentlicher Katalog/Signaturstand und Releasevertrag erhalten. Alle bestehenden Gegenproben und regulären E2E-Fälle bleiben bindend. Geprüft, ohne weiteren Fachbefund. |
| Slice-Pläne 061, 522, 417, 512, 174 und geprüfte Umplanung | Die aktuell vorhandenen Produktwege sind konkret in 061 gebunden. Die noch zu bauenden Folgeoperationen bleiben vollständig ihren bisherigen Trägern zugeordnet; 174 behält seine eigenständige offene Entscheidung. Die freigegebene W4-Folge und W5-Aufrufstellen sind unberührt. Keine neu ausgelagerte 061-Abnahmeverpflichtung. Geprüft, ohne weiteren Fachbefund. |

## Summary

| Kategorie | Anzahl neu |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Verdikt:** Die vier Befunde der Vorrunde sind geschlossen. Die gemeinsame R2-Fassung von
[ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md),
Spezifikation und Planergänzungen ist fachlich freigabefähig. Die Entscheidung bleibt Proposed bis zur
Operatorfreigabe. Die üblichen redaktionellen Annahmefelder, Referenzumbrüche und der zum Zeitpunkt der
Übernahme gültige ADR-Index sind mechanisch nachzuführen. Die fachliche Prüfform und ihre regulären
Abnahme- und Gatepflichten gelten vollständig. Die statische Nachschau hat keinen Produkt-Build, keine
Verifikation der erst zu bauenden Implementierung und keine Änderung im Repository ausgeführt.
