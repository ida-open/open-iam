# Review-Report: slice-289 — Integrationsabgleich mit slice-564 — 2026-12-21

**Review-Art:** Gezielter Code- und Formabgleich der gemeinsamen Integrationsänderung.

**Gegenstand:** Tatsächlicher Merge `e5d54dc59a46766600038e04e585648d949c2dc0` der festen Produktstände
`9a638aba3` und `e401bfce2`; kombinierte Hauptartefaktberichte und ergänzende Fixture-Lesung auf `f87059724`
samt gezielter Korrektur `294c099a45a3929088bfb9c085863d27269899ba`.
Merge-Plan SHA-256 `4956243ce1c98775459f0fcc2acd6cdf825e84d5dc5065a3a33442e8c918aa99`,
Strukturerweiterung SHA-256 `231f06922a9c42b22ea1fb8ed983fcf29d25e203d0e3319a580ac9daef8b963d`.
Die tatsächliche Vereinigung stimmt mit den eingefrorenen Auflösungen und dem Strukturpatch überein.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** GPT-6 · **Datum:** 2026-12-21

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

- `slice-289` und `slice-564`,
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0144](../plan/adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md),
  [ADR-0147](../plan/adr/0147-vollstaendiger-konstruktiver-modulnachweis.md).
- SPEC-005, SPEC-082, SPEC-282 Nr. 4, SPEC-428, SPEC-440 Nr. 6 g), SPEC-446 Nr. 3 i) und SPEC-301 Nr. 5 b).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung), AGENTS.md §§3–6.
- [Vorangegangene Code-Nachschau](2026-12-21-slice-289-adr-0145-code-review-nachschau.md) und unabhängige
  Verifikation der beiden Produktstände. Gelesen wurden feste Git-Stände, eingefrorene Konfliktauflösungen,
  Strukturpatch und tatsächliche Formberichte. Keine eigenen Testläufe.

---

## Findings

Keine neuen fachlichen Findings im Gegenstand des Produktmerge. Die ergänzende Fixture-Lesung ergibt einen
konkreten Aufbau-Befund.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Prozess-Durchstichklasse bindet die regulären Referenzarchivports, registriert aber auf `f87059724` die bestehende Startup-Extension nicht. Der Archiv-Ressourceneigner des Einzellaufs ist damit nicht aus der Klasse selbst gebunden. | SPEC-282, [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | `ProzessAktivierungDurchstichTest`, `ReferenzStartarchiv.beforeAll` | ja — Klassenanschluss und regulärer Durchstich | Fehlende eigenständige Fixture-Bindung |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Fixture-Nachzug | Der tatsächliche Testdiff `f87059724` fügt den vorhandenen Referenzartefaktnamen und die drei regulären Archiv- und Schlüsselports hinzu. Alle fachlichen PG-, Audit-, Wirkbeginn-, Abbruch- und Restore-Orakel sind unverändert. Der eigenständige Extension-Anschluss ist in `294c099a4` ergänzt. |
| Konfliktauflösungen | Die acht vorbereiteten Auflösungen erhalten beide freigegebenen Spezifikations- und ADR-Änderungen einschließlich der Historienzeilen, die Sensorbindungen, die Redirects in Schema-/CLI-Dispatch und die regulären Graph-Durchstichparameter für Betreiberports und optionalen Prozessadapter. Die generierte Abdeckungsmatrix gehört zum nachfolgenden tatsächlichen gemeinsamen Integrationslauf. |
| Schema- und Installerbindung | Der zusätzliche CLI-Zweig verwendet den vorhandenen Installer für die Prozessaktivierung; die Registry- und Replay-Zweige bleiben erhalten. Die zwei Prozessaktivierungstabellen und ihr Index entsprechen in der kombinierten tatsächlichen Ableitung denselben neutralen Spalten- und Schlüsseldefinitionen. Die aus gemeinsamem Bestand neu erzeugten DDL-Paare und die Portsignaturen sind im regulären Prüflauf zu halten. |
| Modulquelle und Erasure | `ReferenceModuleRegistryKt.referenceModuleStores` konsumiert die tatsächliche Modulliste, mit der bisherigen Profilentscheidung ausschließlich für Provisioning. `Basiskomposition` verwendet den aus dieser Quelle gebauten Katalog- und Prozessstore und die Werte derselben Map als Löschspeicher. Die Adapterkörper erhalten die tatsächlichen Modulressourcen- und Erasure-Bindungen. Der bereits geprüfte Prozess-Teilnehmer und die Broker-Rechtebindung sind weiterhin im konkreten Körperkreis. |
| Formabgleich beider JDKs | Je JDK 2625 tatsächliche Formen. Die zwölf erwarteten Formdifferenzen sind sieben zusätzliche, zwei geänderte und drei entfallene JVM-Einträge. Sie betreffen die zwei 564-Adapterkörper und die neue tatsächliche Modulressourcenbindung einschließlich des geänderten Konstruktors der Basiskomposition. Die jeweils kombinierte Sollform entspricht vollständig den echten Berichten. Java-Quellberichte unverändert, JVM-Körperberichte beider JDKs bytegleich. |
| Neutrale Formen und Ortsinventar | Kein direkter Autoritäts- oder Wirkungsortbefund in beiden tatsächlichen Berichten. Die zwölf erwarteten neutralen Befundformen sind mit dem vorherigen geprüften Stand identisch. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fehlende eigenständige Fixture-Bindung.

## Gezielte Nachschau

F-1 ist auf `294c099a4` behoben. Der tatsächliche Diff ergänzt ausschließlich den JUnit-Import und die
Klassenannotation `@ExtendWith(ReferenzStartarchiv::class)`. Die reguläre BeforeAll-Ressourcenbindung entspricht
der vorhandenen Referenzfixture in `RuleActivationPostgresTest`; Referenzartefaktname, Ports und fachliche
Orakel bleiben in ihrem geprüften Zusammenhang. Kein neuer fachlicher Befund.

## Verdikt

Kein neues fachliches Mergehindernis aus dem gezielten statischen Code- und Formabgleich. Die konkrete
Modulressourcenanpassung ist bestätigt. F-1 ist behoben. Die bereits geprüften Produktbefunde bleiben geschlossen.
Die tatsächlichen
zusammengeführten Produkt-, Adapter- und E2E-Abnahmen sowie die Closure-Verifikation bleiben maßgeblich.
