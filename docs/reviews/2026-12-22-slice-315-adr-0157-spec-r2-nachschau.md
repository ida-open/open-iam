# Review-Report: slice-315 — 2026-12-22 (Nachschau R2 zu ADR-0157 und Spezifikation) <!-- d-check:ignore -->

**Review-Art:** gezielte unabhängige Nachschau des ADR-/Spec-/Plan-Entwurfs (MR-005, Modul 10).

**Gegenstand:** ADR-0157 Proposed, Entwurf R2 auf `1cfc5ec7b0e8cb54e07d70a2a993916f0d102306`. <!-- d-check:ignore -->
Patch `315-adr0157-r2.patch`, SHA-256 `775dc37200bf5bc5854639806e228fc715998d8204988fc8907bda88c8398f47`
(nachgerechnet).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** Claude Opus 5.6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext:**

- [R1-Bericht](2026-12-22-slice-315-adr-0157-spec-r1-review.md) (F-1 HIGH, F-2 MEDIUM), `r1-r2.diff`, Übergabe des
  Verfassers (als Behauptung gelesen).
- Lastenheft [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j) und p),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a), b), e) samt
  Kriterien.
- Spezifikation mit angewandtem R2: SPEC-119 Nr. 3, SPEC-137 Nr. 11, SPEC-138, SPEC-139, SPEC-140, SPEC-220 Nr. 3,
  SPEC-346 Nr. 2, SPEC-362 Nr. 5/6, SPEC-363, SPEC-364, SPEC-365 Nr. 2, SPEC-366 Nr. 5/11, SPEC-450 Nr. 1–8/10.
- [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md) (Accepted)
- ADR-0156 und die Spezifikation auf `slice-573`; ADR-0154 auf `main`. <!-- d-check:ignore -->
- Pläne slice-315, slice-510, slice-501 bis slice-506, dazu slice-517, slice-247, slice-554 zu `listAccounts`.
- Suchausdrücke über die ganze Spezifikation: `matchKey`, `matchMac`, `accountMac`, `matchComparisonId`,
  `comparisonId`, `ACCOUNT_EXEMPTION`, `Ausnehmung`, `OPERATION_UNSUPPORTED`, `PRINCIPAL_KEY_UNAVAILABLE`,
  `sameGrant`, `matchValue`, `TGT-CT-15`.
- Keine Gates, keine Testläufe. Angewandt wurde der Patch nur in Kopien unter `/tmp`.

---

## Ausgang der R1-Findings

| [R1](2026-12-22-slice-315-adr-0157-spec-r1-review.md) | Ausgang | Fundstelle |
|---|---|---|
| F-1 HIGH (Vergleichsursprung) | **behoben** | SPEC-450 Nr. 1 a): `comparisonId` als SHA-256 der technischen Beschreibung. SPEC-364 Nr. 5: Kennung und Suchwert aus demselben `matchKey`-Aufruf, in derselben Transaktion, auch im `SET`; fehlende oder andere Kennung ergibt `PERMANENT` mit `OPERATION_UNSUPPORTED`, keine negative Feststellung. SPEC-364 Nr. 7: Erhalt, Ergänzung nur aus belegtem `SET`, Widerspruch vor READY. SPEC-362 Nr. 5: Alt-`SET` gilt weiter mit unbekannter Herkunft. Fälle in slice-315 §2/§3. Die Reichweite des Fehlerausgangs ist ein neuer Befund (N-1). |
| F-2 MEDIUM (Lesefakten, Portfälle) | **behoben** | SPEC-450 Nr. 5 und SPEC-363 Nr. 3: fehlende Angabe heißt nachgewiesene Abwesenheit, sonst Fehler; damit trägt auch „ohne `matchValue`: `ORPHANED`“ in SPEC-363 Nr. 7. SPEC-450 Nr. 10: `TGT-CT-16` (1) Wertgleichheit und Kennung, (2) fremde Bindung, (3) `readState`; Aufruffreiheit über die Aufzeichnung der Ziel- und Zugangsdatenaufrufe. `TGT-CT-17` prüft `listAccounts`. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | HIGH | Eine einzige geltende MATCH-Ausnehmung mit fehlender oder abweichender Kennung sperrt jeden schreibenden Aufruf am ganzen Ziel dauerhaft, auch Deaktivieren und Entziehen an nachweislich verwalteten, nicht ausgenommenen Konten. [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) nennt die nicht erfassten Fälle eines Entzugs einzeln, SPEC-137 Nr. 11 d) ebenso; eine unbelegte Vergleichsherkunft der Ausnehmung eines anderen Kontos steht in keiner der beiden Listen. | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p); SPEC-137 Nr. 11 d) | `spec/specification.md`, SPEC-365 Nr. 2: „Eine nicht bestimmbare Vergleichslage oder fehlende Schlüsselgrundlage erlaubt keinen Schreibaufruf.“ mit SPEC-364 Nr. 5: „`PERMANENT` mit `OPERATION_UNSUPPORTED` (SPEC-139) ohne negative MATCH-Feststellung und ohne Schreibfreigabe“ | nein — kein Fall in slice-315 oder slice-510 prüft einen Entzug an einem verwalteten Konto bei unbelegter Kennung | Schutzsperre hält Entzüge auf |
| N-2 | MEDIUM | [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md) (Accepted) entscheidet ohne Einschränkung, dass die Archivnutzlast nicht erweitert wird; R2 nimmt `matchComparisonId` in die `SET`-Nutzlast auf. ADR-0157 nennt [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md) nur unter `Bezug:` und sagt, die „allgemeine Archivform“ bleibe erhalten, ohne die Abweichung oder den ausgelösten Re-Evaluierungs-Trigger zu nennen. | [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md) Nr. 2 und Re-Evaluierungs-Trigger; AGENTS.md §3.5 | ADR-0157: „MAC-Array, Suchwerte und allgemeine Archivform bleiben erhalten“ gegen [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md): „Die Archivnutzlast wird nicht erweitert.“ | nein | Neue ADR weicht unbenannt von angenommener ab | <!-- d-check:ignore (ADR liegt in diesem Stand nicht vor) -->
| N-3 | MEDIUM | Der Weg aus der Sperre ist nicht festgelegt und für den Betreiber nicht erkennbar. `OPERATION_UNSUPPORTED` heißt in SPEC-139 weiter „Das Ziel unterstützt die Operation … nicht“, die Lesesicht blendet die Kennung aus, und kein Feld nennt die sperrende Ausnehmung. Eine allein aus der Ablage angelegte Ausnehmung führt auch keine `externalId`. Die Konsequenzen der ADR nennen weder den Umfang noch den Ausweg (Aufheben, danach neu Ausnehmen). | [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b); ADR-0157 §Konsequenzen; SPEC-139; SPEC-366 Nr. 11 | `spec/specification.md`, SPEC-366 Nr. 11: „`AccountExemption` ohne `tenantId`, `keyId`, `accountMac`, `matchMac`, `matchComparisonId`“ | nein | Fehlerausgang ohne benannten Ausweg | <!-- d-check:ignore (ADR liegt in diesem Stand nicht vor) -->
| N-4 | LOW | `Schärft:` nennt nicht alle Stellen, die der Entwurf ändert: Es fehlen SPEC-362 Nr. 5, SPEC-363 Nr. 3, SPEC-364 Nr. 1 und Nr. 7 und SPEC-366 Nr. 11. | Reviewer-Skill §ADR mit Spec-Entwurf | ADR-0157, Feld `Schärft:` | nein | `Schärft:` unvollständig gegen den Diff | <!-- d-check:ignore (ADR liegt in diesem Stand nicht vor) -->
| N-5 | INFO | SPEC-362 Nr. 6 sagt weiter, die Wiederanwendung ändere einen vorhandenen Vermerk „allein verschärfend“; das Ergänzen einer fehlenden Kennung steht nur in SPEC-364 Nr. 7. | SPEC-362 Nr. 6 | `spec/specification.md`: „ändert einen vorhandenen allein verschärfend nach Nr. 5“ | nein | Zwei Stellen derselben Festlegung ohne Abgleich |

**Failure-Szenario N-1:** Konto X ist mit MATCH-Suchwert ausgenommen. Eine freigegebene Abbildung legt das
Abgleichsmerkmal auf ein anderes Feld, oder ein Release hebt die Regelversion des Connectors an; die aktuelle Kennung
weicht damit ab. Danach tritt Person Y aus. Ihr Konto ist nachweislich verwaltet, und seine `externalId` trifft keine
Ausnehmung. `beforeWrite` kann „MATCH trifft nicht“ nicht feststellen, der Auftrag endet in `QUARANTINED`, und das Konto
von Y bleibt aktiv. Das gilt für jeden Austritt und jede Sicherheitssperre an diesem Ziel, bis jede betroffene
Ausnehmung aufgehoben und jeder Auftrag wieder aufgenommen ist. Ausnehmen lässt sich nach
[LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b) nur ein nicht
verwaltetes Konto. Der Ausfall ist nicht still: Auftrag und Audit zeigen den Fehler.

**Einordnung N-1:** Die Prüfung der Ausnehmung vor jedem schreibenden Aufruf stand schon in der Basis. Neu ist der
dauerhafte Ausgang für alle Schreibungen, sobald eine Kennung fehlt oder abweicht. Für das Übernehmen, Anlegen und
Erteilen neuer Rechte ist die Sperre folgerichtig und kein Befund.

**Failure-Szenario N-2:** Wer nach der angenommenen
[ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md) baut, lässt die Kennung aus
dem `SET` weg. Nach einem
Restore ist die Herkunft jeder allein aus der Ablage angelegten Ausnehmung unbekannt, und die Sperre aus N-1 tritt ein.

**Failure-Szenario N-3:** Nach einer Regeländerung stehen alle Aufträge eines Ziels mit `OPERATION_UNSUPPORTED`. Der
Betreiber sucht den Fehler am Zielsystem; dass alte Ausnehmungen der Grund sind und welche, sagt keine Ausgabe.

## Antworten auf die Prüfaufträge

| Frage | Ergebnis |
|---|---|
| Schutz bei unbekannter Herkunft | Wirksam. Ein positiver ID-Treffer gilt weiter, eine unbelegte MATCH-Lage erlaubt nie ein Schreiben, und die heutige Konfiguration ersetzt die Herkunft nicht. Der Schutz reicht zu weit (N-1). |
| Offenlegung durch die Kennung | Keine Zielwerte und keine Zugangsdaten: Gehasht werden Zielart, Objektklasse, Feldkennung, Regel, Version und Parameter. Gleiche Kennungen verraten höchstens gleiche technische Vergleichsform. Die öffentliche Lesesicht gibt sie nicht aus. |
| Aufteilung | Lückenlos für `TGT-CT-16` und `TGT-CT-17`: slice-315 `TGT-CT-16` für Keycloak und Memory; slice-510 Entstehung, Liste, Ende, Bestandsaufnahme und `TGT-CT-17`; slice-501 bis slice-506 beide Fälle je Ziel. `listAccounts` für Keycloak baut slice-510. Ohne Träger ist allein das Verhalten der Entzüge aus N-1. |
| ADR-Nummer 0157 | Frei auf allen lokalen und entfernten Zweigen und in allen Arbeitsbäumen. `main` führt 0154, `slice-315` 0155, `slice-573` 0154 und 0156. |
| Neue Kennungen | `TGT-CT-16`, `TGT-CT-17`, `matchComparisonId` und `MatchKeyResult` sind frei. Eine interne Testhilfe `matchKey(text)` in `MemoryTargetReferences.kt` heißt gleich, kollidiert aber nicht mit dem Port. |
| Patch auf HEAD `54e632c16` | Passt: `git apply --check --whitespace=error-all` ohne Befund, ebenso auf der Basis. |
| Patch auf `main` und `slice-573` | Passt dort nicht direkt, weil [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md) und ihre Spec-Änderung noch fehlen: ADR-Index, Plan slice-315, Plan slice-510, zwei Stellen in SPEC-364. |
| Späterer Merge von `slice-315` | Konflikte mit `main` in ADR-Index, Spec-Historie und den Plänen slice-541, slice-559, slice-561; mit `slice-573` zusätzlich `stempel/test-blf-testing-jdk21.abdeckung`. Dieselben Dateien stehen auch ohne R2 im Konflikt. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| ADR-0157, Alternativen, Fitness Function, Trigger | geprüft, ohne weiteren Befund | <!-- d-check:ignore (ADR liegt in diesem Stand nicht vor) -->
| ADR-Index | geprüft, ohne Befund |
| [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md) Nr. 1 und Nr. 3 (Schreiberprüfung, Korrelation), `exemptedBy` | geprüft, ohne Befund |
| ADR-0154 und ADR-0156 | geprüft, ohne Befund: keine gemeinsame Festlegung mit `matchKey` gefunden | <!-- d-check:ignore (ADR liegt in diesem Stand nicht vor) -->
| SPEC-450 Nr. 1, 5, 6 und 10 gegen SPEC-138, SPEC-140, SPEC-220 | geprüft, ohne Befund |
| Decken-Regel in `spec/specification.md` | geprüft, ohne Befund: keine ADR und kein Slice genannt |
| Lastenheft, `spec/architecture.md` | vom Patch nicht geändert; Sicht zu Vermerken und Restore bleibt zutreffend |
| Pläne slice-501 bis slice-506 | geprüft, ohne Befund |
| Unveränderte Teile aus R1, Code auf `54e632c16` | nicht erneut geprüft |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Schutzsperre hält Entzüge auf · Neue ADR weicht unbenannt von angenommener ab ·
Fehlerausgang ohne benannten Ausweg · `Schärft:` unvollständig gegen den Diff · Zwei Stellen derselben Festlegung ohne
Abgleich

## Verdikt

**Freigabe-blockierend:** ja, wegen N-1 (Widerspruch zum Lastenheft) und N-2 (Widerspruch zu einer angenommenen ADR).
F-1 und F-2 aus R1 sind behoben, der gewählte Mechanismus trägt. N-3 bis N-5 blockieren nicht und gehen an den Verfasser
oder einen Folge-Slice.

**Übergabe:** an den Architect, mit N-1 und N-2 als Gegenstand der Korrektur.
