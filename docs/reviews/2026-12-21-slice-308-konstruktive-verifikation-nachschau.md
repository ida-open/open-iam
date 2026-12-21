# Verifikation der sechs regulären Belegketten · slice-308 · 2026-12-21

**Prüf-Art:** unabhängiger Verifier gemäß `v7.0.0` · `regelwerk/modul-11-verification.md`.

**Prüfstand:** `b3711ade44ff3e28377d7efdfbde729f8100ab30`, vorangehende Produktbasis `43a88e2c2`.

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

**Maßstab:** slice-308 §§2 und 5, SPEC-460 Nr. 3–6, SPEC-253 Nr. 2, SPEC-383 Nr. 2 a), SPEC-384 Nr. 3–4,
SPEC-385 Nr. 1 und 4, SPEC-310 Nr. 1 und 2, SPEC-312 Nr. 1,
[ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md).
Die unabhängige Zwischenverifikation hält sechs konkrete Kausalaussagen zu den besonders bezeichneten
Belegpflichten und die Erhaltung der früheren fachlichen Prüfbindungen fest. Am jetzt geprüften Stand
enthält der Diff gegenüber `599612565` allein Testorakel, Plan-/Sensordokumentation und erzeugte Belege.
Der Hauptquellstand der tatsächlichen Readers, der Felddomänen, der Modellanfrage und der Wertlesung
entspricht dem eingefrorenen Produktdelta der Zwischenprüfung.

## Tatsächlich beobachtete reguläre Fälle

`/tmp/308-causal-oracles-r2.log` meldet 3290 geprüfte Dateien ohne Befund, SOLID null FAIL,
Regeltest-Matrix erfolgreich, 2968 Fälle mit Kennung und null Formbefunde. Beide Testaufgaben tragen die
jetzt konkret ergänzten Tests, XML persönlich gelesen und mit den im Commit enthaltenen Methoden verglichen.

| Testklasse | `test` | `testJdk25` |
|---|---:|---:|
| CollectionDateExpressionsTest | 5/5 | 5/5 |
| RulePackageReaderTest | 16/16 | 16/16 |
| ModelCaseRecordsTest | 14/14 | 14/14 |

Alle genannten XML enthalten null Fehler und null übersprungene Fälle. Die fünf Quelle-/Namensbeispiele
beobachten den tatsächlich gebildeten Knoten der Reader-Form und verortete reguläre Formfehler. Der neue
reine Klassifikationswert hält für dieselben fünf zulässigen Namen den Unterschied zur engen, weiterhin
existierenden Kennungssprache. Der Pakettest des Wirkungsziels beobachtet den real gelesenen Namen und
seinen verorteten Formfehler; der kontrastive reine Namenswert ist für dieselbe gültige Kennung belegt.

Die endliche Datensatzdomänentabelle prüft die tatsächliche, deklarierte Menge unabhängig gegen die
festgelegte Menge. Alle im Bestand spezifizierten Enum-Konstanten werden mit jedem betroffenen Datensatzfeld
über die echte Modellprüfung typgeprüft. Je Art/Feld bestätigt die tatsächliche Vergleichsprüfung die Zulässigkeit
oder den Verstoß am Vergleichsknoten. Der reguläre Datensatzvergleich beobachtet für jedes der drei Felder
seinen passenden Wert, den anderen Wert, die fehlende normale Angabe und den tatsächlichen fachlichen
Ausgang bei einer gewöhnlichen falschen Prüffallerwartung (`actual=ALLOW`, `passed=false`). Diese Fälle
verwenden die normalen Prüffallressourcen und den tatsächlich gebundenen Modellcompiler.

## Technische Aussage und Stand

Die sechs lokalen fachlichen Beleggegenstände sind inhaltlich positiv bestätigt. Die vorherige Lesung
der realen Klassen und Quellen ergab je Name die tatsächlich konsumierte Prüfung, für die Domäne die konkrete
Art/Feldbindung und für jedes der drei Felder den vollständigen Konsum der tatsächlich gebundenen Request-Werte.
Die Belegketten entsprechen dem geplanten konstruktiven technischen Umfang, ohne Änderung ihrer jeweiligen
fachlichen Zusage. Die unmittelbar benötigten regulären Orakel sind jetzt tatsächlich beobachtet und
positiv. Der noch zu bauende und zu prüfende lokale JVM-Struktursensor muss die geschlossenen tatsächlichen
Reader-/Domänen-/Projektionsformen und seine eigenen neutralen Sensorfälle bestätigen. Seine beobachtete
Eigenschaft ist notwendiger Bestandteil der geplanten vollständigen konstruktiven Nachweisform.
Die ausgesprochen speziellen Nachweisbedingungen aus §2 gelten bis zur positiven unabhängigen
Beurteilung und erforderlichen ausdrücklichen Annahme der präzisen technischen Entscheidung unverändert.

Die bereits in der Zwischenverifikation gelesenen tatsächlichen 377-/545-Prüfglieder bleiben am aktuellen
Produktstand erhalten. Die realen gemeinsamen Gate-/Integrations-/E2E-Läufe und der erneute Abgleich mit dem
zu integrierenden 289-Reader-Bezug sind vollständige Closure-Pflichten. Kein weiterer fachlicher
Produktbefund in diesem Delta.
