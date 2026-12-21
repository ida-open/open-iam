# Verifikation slice-545 · Speicherkompositionsprobe — 2026-12-21

**Gegenstand:** Dritter freigegebener Baustein des zusätzlichen Herkunftsnachweises aus §3 von `slice-545`.
Produktstand `73055ffc1`, ergänzter Prüfstand `c90905b1`, Hauptzweigbasis `3fa8b1deb`.

**Rolle:** Verifier gemäß `.claude/agents/verifier.md` · **Modell:** GPT-6.2-sol · **Datum:** 2026-12-21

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

- `slice-545` §3, dritter Baustein der unabhängigen Herkunftsprüfung, Planstand `27f53f0c4`.
- [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md) und spezifizierte Testbindung,
  Annahmestand `2ea52567a`, [R2-Nachschau](2026-12-21-slice-545-adr-0140-nachschau.md).
- [ADR-0139](../plan/adr/0139-tatsaechliche-direkte-positionsbeobachtung.md),
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  SPEC-061, SPEC-076, SPEC-082, SPEC-107, SPEC-110, SPEC-401 Nr. 3, SPEC-441 Nr. 4 f),
  SPEC-456 Nr. 5, SPEC-457 Nr. 5 d), SPEC-513 Anm. 6 Nr. 3 und SPEC-542 Anm. 10 Nr. 1, 6 und 7.
- `AGENTS.md`, Harness-Konventionen, Regelwerk `v7.0.0` · `regelwerk/modul-11-verification.md`,
  [Code-Review](2026-12-21-slice-545-stufe3-code-review.md),
  [Code-Nachschau](2026-12-21-slice-545-stufe3-code-nachschau.md) und
  [vorige Verifikation](2026-12-21-slice-545-stufe2-verifikation.md).

---

## Findings

Keine neuen fachlichen Befunde am geprüften dritten Baustein. Für die gesamte DoD bleibt F-1 gemäß
[bisheriger Verifikation](2026-12-20-slice-545-verifikation.md) offen.

## Plan- und Entscheidungskonformität

- Der Diff `27f53f0c4..c90905b1` enthält die im Plan bezeichnete zusätzliche Test-Fixtures-Kante der
  Referenzanwendung, die Build-Sollform und den Architekturbeleg, zwei neue Testquellen, Sensor- und
  Matrixanpassungen sowie die erzeugten Stempel. Die Produktquellen, bisherigen Portsignaturen,
  fachlichen Schutz- und Persistenzpfade wurden im dritten Baustein nicht verändert.
- Die zugelassene Build-Kante liegt allein in `testImplementation`. Die tatsächliche Datei ist bytegleich der
  eigenen versionierten Sollform in `tools/repo/architecture-referenzanwendung.gradle.kts`; die neue `shapes`-
  Regel prüft sie in `mode: exact`. Der bestehende Fixture-Eingang enthält jetzt beide Sollformen, Skripte und
  Beispielbaum. B41 unterscheidet sich nach Prüfung des Diffs genau an der Konfiguration der zusätzlichen
  Testkante. Der Fixture-Lauf hält diesen Einzeldiff per Bytevergleich gegen die Sollform. Der beobachtete
  Befundanker ist Zeile 13. Die aktualisierten Sensorzeilen und Sensorbeschreibungen verankern die neue Prüfung.
- Der reguläre legitime Fall von `ProzessHerkunftSpeicherTest` führt tatsächliche Paketfreigabe und Katalog,
  Objektanlage und Engine und Prozesskern bis zum realen Rollenhandler aus. Die fachliche Policy-Bindung
  entspricht dem regulären Basiskompositionsprofil. Die vorhandenen Fachkomponenten werden über ihre
  regulären Konstruktoren gebunden; der gemeinsame Speicher und seine vertragstreuen Ports stammen aus dem
  Testkit. Gegenüber `73055ffc1` korrigiert `c90905b1` die Uhrbindung auf `MemoryClock` mit gleichem Zeitpunkt.
  Der Vertrag `CLK-CT-01` bindet diese Fixture-Klasse im Testkit und steht als PASS im Vertragsbericht bzw.
  Fallkatalog. Der testlokale Sollzustandsempfänger beobachtet die reguläre Benachrichtigung.
- Der tatsächlich aufgerufene unabhängige `ProzessHerkunftPruefer` hält die per Pass-through beobachteten
  Auswertungen und Versionslesungen gegen die neutralen Sollbezüge des regulären Falls. Er prüft die
  korrelierte Position und gebundene Version, den Herkunfts-/Ereignisbeleg und die tatsächlich ausgewählte
  Entscheidung. Vorbereitung und Anwendung verwenden denselben beobachteten Befehls- und Transaktionsbezug.
  Der unabhängige Prüfer wird nach Abschluss der Anwendung in der regulären Probe aufgerufen.
- Der gespeicherte Rollenbestand wird in einer weiteren Lesetransaktion zusammen mit den Versions-, Prozess-,
  Befehls-, Revisions-, Relations- und Auditdaten erneut gelesen. Der Prüfer gleicht die wirklichen
  technischen Schreib- und Befehlsbezüge mit dem unabhängigen Soll ab und bestätigt die beobachtete Aufzeichnung
  samt Transaktion. Damit trägt der ausgeführte legitime Fall die tatsächliche fachliche Speicherwirkung,
  einschließlich der Korrelation zwischen der beobachteten Position und der festgeschriebenen Rollenvergabe.
  Die Probe verwendet ausschließlich die neu angelegte, regulär belegte Version; Aussagen zu zurückliegenden
  Auswertungen werden daraus nicht abgeleitet. Die bestehenden historischen Vertragsbelege gelten weiter.
- Drei getrennte, neutrale Formfälle erwarten Bestätigung bei eindeutiger Zuordnung sowie eine fehlende
  Bestätigung bei fehlender oder mehrdeutiger Zuordnung technischer Daten. Sie benutzen denselben unabhängigen
  Prüfer. Die neuen Tests sind als Unit-Fälle in der Matrix erfasst. Der Probeaufbau benötigt weder Docker,
  Netz noch einen laufenden externen Dienst. Die bisherigen E2E- und Adapterpflichten des Slice bestehen weiter.

## Beobachtete Laufbelege

| Sensor bzw. Träger | Beobachteter Ausgang |
|---|---|
| `make architecture-check` | 0 Befunde am regulären Build. |
| `make architecture-fixtures` | 41 Beispiele, 60 Befunde wie erwartet, sechs Schlüsselproben Exit 2; B41 Zeile 13. |
| `make test` | Exit 0; `ProzessHerkunftSpeicherTest` auf JDK 21 und 25 je 4/4 PASS. |
| `make contract-test` | 589/589 PASS, davon blf-testing 437 und open-iam-testing 152. |
| `make integration-test` | Fünf Einheiten neu PASS, drei reguläre Integrationen und zwei Generator-Einheiten. |
| `make spec-abdeckung stempel-check` | Exit 0; 2888 Fälle mit Kennung, 592 Festlegungen ohne Beleg, 0 Befunde. |
| Neutrale Testprüfer-Gegenprobe | Exit 2; je JDK 1/165 rot, erwartete Mehrdeutigkeitsassertion. |

Die archivierten finalen XMLs enthalten je vier tatsächlich ausgeführte Fälle, ohne Fehler, Fehlschläge oder
Skip. Sie belegen die legitime gemeinsame Speicherprobe und die drei neutralen Belegformfälle auf dem
korrigierten Teststand. Die Hashes der beiden regulären Referenz-Teststempel stimmen mit den beobachteten
PASS-Ausgaben überein. Das Integrationstestprotokoll nennt alle fünf tatsächlichen PASS-Läufe mit den
entsprechenden fünf Hashes in den committeten Stempeln. Der auf der korrigierten Testbindung ausgeführte
Stempelcheck verzeichnet keine ungültige Integrationseinheit. Die Abdeckungsmatrix ordnet den vier Unit-Fällen
ihre Spec-Tags zu. Die lange Matrix-Selbstprobe wurde unter dem geänderten Eingang tatsächlich erneut ausgeführt
und meldet 75 Beispiele/118 Mutationen PASS. Der Diff `73055ffc1..c90905b1` ändert die Uhrbindung im Test sowie
erzeugte Stempel, Abdeckung und Matrix.

Die archivierte isolierte neutrale Gegenprobe endet mit `make test` Exit 2. Der einzige Diff betrifft die
Eindeutigkeitsprüfung technischer Belegdaten im neuen Testorakel. Beide tatsächlich ausgeführten Referenz-
Testsuiten melden je 165 Fälle und genau einen Fehlschlag zum Formfall der Mehrdeutigkeit. Die XMLs der neuen
Suite bestätigen je 4 Fälle, 1 Fehlschlag, 0 Fehler und 0 Auslassungen; die erwartete Assertion blieb beim
mehrdeutigen technischen Beleg aus. Der tatsächlich legitime Speicherprozess sowie die eindeutige und fehlende
technische Belegform bleiben je JDK grün. Dieser Rot-Beleg trägt die neutrale Formprüfung des unabhängigen
Testprüfers und ist kein Rot-Beleg der fachlichen Schutzabnahme. Der isolierte Klon hat eine eigene Gradle-Ablage.

`make gates` auf sauberem `c90905b1` endete um 08:04:58 UTC mit Exit 0. Der Gate-HEAD-Stempel trägt exakt
`c90905b1d5d7c15f277b34a9d12856d9d958cfa5`. Das Vollgate meldet null Doku-, Architektur- und SOLID-FAIL-Befunde.
Die Coverage-Grenzen werden eingehalten, 589 reguläre Vertragsfälle sowie der E2E-Berichtsselbsttest bestehen.
Die Einheiten der Integrations-/Generatorstufe bleiben gültig. Der E2E-Berichtsselbsttest prüft allein
Berichtsfixtures; E2E-Prüfungen des gesamten Slice bleiben Sache der Closure. Alle 19 archivierten Dateien
wurden mit den dortigen `SHA256SUMS` abgeglichen.


## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Plan und Entscheidungskonformität des Bausteins | geprüft, ohne Befund |
| Referenz-Buildform, tatsächlicher Fixture-Beleg und Stempel-Eingang | geprüft, ohne Befund |
| Tatsächliche reguläre Speicherkomposition und vertragliche Ports | geprüft, korrigierte Uhr, ohne neuen Befund |
| Unabhängiger Prüfer und konkrete Beobachtungs-/Wirkungskorrelation | geprüft, ohne Befund |
| Produktiver Schutzpfad, Persistenz- und Auditimplementierung im Diff | unverändert |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Verdikt:** Die zusätzlichen Zusagen des dritten Bausteins nach §3 sind für die tatsächlich ausgeführte
reguläre Speicherkomposition bestätigt. Die drei Zusatzbausteine tragen gemeinsam einen durchgängigen,
korrelierten Beleg der konkret zulässigen Rollenwirkung. Die allgemeine Schutzgarantie über sämtliche zulässigen
historischen Zustände und der ausdrücklich verlangte gemeinsame Schutzdurchstich nach SPEC-401 und
[ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) bleiben offen (F-1).

**Übergabe:** Der freigegebene zusätzliche Entwicklungsauftrag Stufen 1 bis 3 ist nachgewiesen. Die Slice-Closure
setzt weiterhin die vollständige bestehende DoD voraus. Der Verifier hat keine eigenen Tests ausgeführt.
