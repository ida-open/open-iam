# Review-Report: slice-315 — 2026-12-22 (Nachschau R3 zu ADR-0157 und Spezifikation) <!-- d-check:ignore -->

**Review-Art:** gezielte unabhängige Nachschau des ADR-/Spec-/Plan-Entwurfs (MR-005, Modul 10).

**Gegenstand:** ADR-0157 Proposed, Entwurf R3 auf `54e632c16`. <!-- d-check:ignore -->
Patch `315-adr0157-r3.patch`, SHA-256 `468532d25451ae8fe858d29ded768bb5f309e27cc87640433ff823709efd8871`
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

- [R2-Bericht](2026-12-22-slice-315-adr-0157-spec-r2-nachschau.md) (N-1 bis N-5), `r2-r3.diff`, Übergabe des Verfassers
  (als Behauptung gelesen).
- Lastenheft [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) d), e), j), k), m), o), p) samt Kriterien,
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a) bis e) samt
  Kriterien, [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) d), Glossar „Verwaltetes
  Zielobjekt“ und „Rechtegrenze“.
- Spezifikation mit angewandtem R3: SPEC-119 Nr. 3, SPEC-137 Nr. 11, SPEC-138, SPEC-139, SPEC-144 Nr. 3, SPEC-220 Nr. 3,
  SPEC-239 Nr. 2, SPEC-319 Nr. 3, SPEC-346 Nr. 2, SPEC-362 Nr. 5/6, SPEC-363, SPEC-364, SPEC-365, SPEC-366 Nr. 11,
  SPEC-367 (`BES-E2E-007`), SPEC-450 Nr. 1, 2, 5, 6, 10, SPEC-451.
- [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md) (Accepted), die Form der
  teilweisen Ablösung in den angenommenen ADRs und im ADR-Index.
- Pläne slice-315, slice-510, slice-501 bis slice-506, soweit R3 sie ändert.
- `AGENTS.md` (Hard Rules, besonders §3.5).
- Suchausdrücke über Lastenheft und Spezifikation: `Ausnehmung`, `ausgenommen`, `ACCOUNT_EXEMPTION`,
  `matchVerifiable`, `matchValueUndetermined`, `EXEMPTION_INVALID`, `MATCH_AMBIGUOUS`, `PRINCIPAL_KEY_UNAVAILABLE`,
  `verwaltetes Konto`.
- Keine Gates, keine Testläufe. Der Patch wurde nur in Wegwerfkopien angewandt.

---

## Ausgang der R2-Findings

| [R2](2026-12-22-slice-315-adr-0157-spec-r2-nachschau.md) | Ausgang | Fundstelle |
|---|---|---|
| N-1 HIGH (Entzüge gesperrt) | **behoben, wie gemeldet** | SPEC-364 Nr. 5 a) bis c) trennt `trifft`, `trifft nicht`, `ungeklärt`. SPEC-365 Nr. 2 f) bis h): Bei `ungeklärt` wird ein Entzug an einem nachweislich verwalteten Zielobjekt „ausgeführt (h))“. SPEC-450 Nr. 5 macht den nicht bestimmbaren Wert zur Angabe am Treffer statt zum Lesefehler. Dieselbe Klasse besteht im Ausgang `trifft` fort (R3-1). |
| N-2 MEDIUM (Abweichung von angenommener ADR) | **behoben** | Kopf der ADR, `Supersedes`: allein der Satz „Die Archivnutzlast wird nicht erweitert.“ und dort allein für `matchComparisonId`; ADR-Index mit „Supersedes teils“. |
| N-3 MEDIUM (Ausweg nicht erkennbar) | **behoben für die gemeldete Ursache** | SPEC-364 Nr. 8 (neu ausnehmen, dann aufheben), SPEC-366 Nr. 11 d) (`matchVerifiable`), SPEC-139, SPEC-363 Nr. 7, `BES-E2E-007`; Träger slice-510. Für `matchValueUndetermined` bleibt eine Lücke (R3-2). |
| N-4 LOW (`Schärft:`) | **behoben** | Jeder geänderte Abschnitt der Spezifikation steht im Feld `Schärft:`, auch SPEC-362, SPEC-363, SPEC-364 Nr. 1, 7 und 8, SPEC-366 bis SPEC-368. |
| N-5 INFO (SPEC-362 Nr. 6) | **behoben** | SPEC-362 Nr. 6: „ergänzt bei einer Ausnehmung allein eine fehlende `matchComparisonId` (SPEC-364 Nr. 7)“. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R3-1 | HIGH | Trifft der Abgleichswert eines nachweislich verwalteten Kontos die Ausnehmung eines anderen Kontos, sperrt R3 auch jeden Entzug an ihm, dauerhaft und ohne mögliche Wiederaufnahme. Das Lastenheft nimmt nur das nicht verwaltete Objekt vom Entzug aus; die ADR nennt dessen Aufzählung selbst abschließend und führt den Fall nicht als Grenze. | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) und „Negative (Rechtegrenze)“; [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a), b) | `spec/specification.md`, SPEC-365 Nr. 2 g), Zeile „Deaktivieren, Entziehen einer Zuordnung, Entfernen eines Werts und Löschen“, Spalte `trifft`: „a)“; SPEC-137 Nr. 11 d): „und ein ausgenommenes“; Plan slice-315, Zelle A-7 | nein — A-7 schreibt das beanstandete Verhalten fest | Schutzsperre hält Entzüge auf |
| R3-2 | MEDIUM | Ist die Ursache `matchValueUndetermined`, endet der Auftrag mit `OPERATION_UNSUPPORTED`, aber `matchVerifiable` ist an jeder Ausnehmung wahr, weil es allein die Vergleichskennungen vergleicht. SPEC-139 verspricht, `exemptions` nenne die Ausnehmung; hier nennt es keine, und das neue Ausnehmen nach SPEC-364 Nr. 8 löst den Fall nicht. | SPEC-139; SPEC-364 Nr. 5 c) und Nr. 8; SPEC-366 Nr. 11 d) | `spec/specification.md`, SPEC-139: „welche Ausnehmung das ist, nennt `exemptions` (`matchVerifiable`, SPEC-366 Nr. 11 d))“ | nein | Fehlerausgang ohne benannten Ausweg |
| R3-3 | MEDIUM | Solange eine einzige Ausnehmung des Ziels ungeklärt ist, stuft die Bestandsaufnahme jedes nicht verwaltete, nicht nachweislich ausgenommene Konto als `AMBIGUOUS` ein, auch eines, das keine Identität trifft. Das Lastenheft nennt ein solches Konto verwaist und beschreibt „mehrdeutig“ anders; der Bericht sagt nicht, dass die Einstufung vorläufig ist. | [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a) | `spec/specification.md`, SPEC-363 Nr. 7: „Das Konto ist `AMBIGUOUS`, wenn es weder `MANAGED` noch `TECHNICAL` ist“ | nein | Sammeleinstufung ohne ausgewiesenen Grund |
| R3-4 | LOW | Drei Zeilen der Tabelle haben bei `ungeklärt` keine Zelle: Änderung und Aktivieren (A-2 prüft allein die neue Zuordnung), die Übernahme über eine bestätigte Zuordnung (A-3 prüft allein die automatische) und „jede andere an einem nicht verwalteten Zielobjekt“ mit Ausgang e). | Reviewer-Skill, „Tragende Stelle ohne Fall“ | Plan slice-315 §3, Zellen A-2 und A-3; SPEC-365 Nr. 2 g) | nein | Tabellenzeile ohne Fall |
| R3-5 | INFO | Beide akzeptierten Grenzen stehen in der ADR, aber nur die erste auch in der Spezifikation als „Grenze“; die zweite folgt dort aus SPEC-365 Nr. 2 f) (2), ohne dass Entzüge genannt sind. | SPEC-365 Nr. 2 f) (2) | `spec/specification.md`: „Ist der Vergleich nicht ausführbar, ist (2) nicht erfüllt“ | nein | Grenze nur in der ADR ausgesprochen |

**Failure-Szenario R3-1:** Ein LDAP-Ziel gleicht über `employeeNumber` ab (SPEC-144 Nr. 3). Person Y hat ein verwaltetes
Konto und daneben ein von Hand angelegtes Administrationskonto mit derselben Nummer. Die Bestandsaufnahme nennt das
zweite „mehrdeutig“, weil „die getroffene Identität … schon ein verwaltetes Konto“ hat, und ein Berechtigter nimmt es
aus. Sein Suchwert ist die Nummer von Y. Y tritt aus. Der Auftrag findet das verwaltete Konto über seine Kennung, also
genau einen Treffer (SPEC-450 Nr. 5). Dessen Abgleichswert gleicht dem Suchwert: `trifft`, `SCOPE_VIOLATION`, kein
Schreiben. Das verwaltete Konto bleibt aktiv, und die Wiederaufnahme ist nach SPEC-119 Nr. 3 c) ausgeschlossen. Dasselbe
gilt bei Active Directory mit `employeeID`. Der Ausfall ist nicht still, der Auftrag steht in `QUARANTINED`.

**Einordnung R3-1:**

- Die Basis enthielt die Regel schon mittelbar („Ausgenommen ist ein Konto, dessen `externalId` oder Abgleichswert dem
  Suchwert gleicht“ und die Prüfung vor jedem schreibenden Aufruf). R3 legt sie erstmals ausdrücklich für Entzüge an
  verwalteten Konten fest, in Tabelle, ADR und Zelle.
- Der Ausweg nach SPEC-364 Nr. 8 verschlechtert die Lage: Vor dem neuen Ausnehmen ist die Prüfung `ungeklärt`, und der
  Entzug läuft; danach ist sie `trifft`, und er ist gesperrt.
- SPEC-363 Nr. 7 stuft dasselbe Konto als `MANAGED` ein, weil `MANAGED` vor `EXEMPT` steht. Bestandsaufnahme und
  Schreibpfad sagen damit Verschiedenes.
- Kein Befund ist der Treffer über die Kennung (Zelle A-5): Dort ist das Konto selbst das ausgenommene, und
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b) führt es als
  nicht verwaltet.
- Die Klasse ist die von N-1. Verlangt ist ihre vollständige Abdeckung: jeder Ausgang der Prüfung gegen jede
  Schreibart, gemessen an [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p).

**Failure-Szenario R3-2:** Der Connector kann den Abgleichswert eines verwalteten Kontos nicht sicher lesen. Eine
Änderung endet mit `OPERATION_UNSUPPORTED`. Der Betreiber folgt SPEC-139 zu `exemptions`, findet überall
`matchVerifiable` wahr und hat keinen Hinweis, dass der Wert am gelesenen Konto die Ursache ist.

**Failure-Szenario R3-3:** Ein Release ändert die Vergleichsform. Der nächste Bericht führt alle verwaisten Konten als
mehrdeutig; wer nach verwaisten Konten filtert, sieht keines. Das endet mit dem neuen Ausnehmen. Es blockiert nicht: Es
entsteht keine Wirkung im Ziel, das Lastenheft regelt den ungeklärten Fall nicht, und SPEC-363 Nr. 6 stuft bei
unbestimmtem Merkmal schon heute ebenso ein.

## Antworten auf die Prüfaufträge

| Frage | Ergebnis |
|---|---|
| 1. Tabelle der Ausgänge | `ungeklärt`: Entzüge laufen, nichts Erlaubendes wirkt. `trifft` über die Kennung: Schutz richtig. `trifft` allein über den Abgleichswert an einem verwalteten Konto: widerspricht dem Lastenheft (R3-1). |
| 2. Neue Fakten | `matchValueUndetermined` ist im Typ, in SPEC-450 Nr. 5 und in `TGT-CT-16` gleich festgelegt; `listAccounts` meldet den Fall als Fehler (`TGT-CT-17`). `matchVerifiable` ist ein Wahrheitswert ohne Suchwert, Kennung oder Zielwert und wird ohne Zielaufruf bestimmt; keine Offenlegung gefunden. Die Aussagekraft reicht nicht für jede Ursache (R3-2). |
| 3. Teilweises `Supersedes` | Zulässig. Die Form „allein in den Stellen …“ ist geübt, etwa in [ADR-0100](../plan/adr/0100-jacoco-artefakte-allein-agent-und-core.md) und [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md); der Text der abgelösten ADR bleibt unverändert (AGENTS.md §3.5). Der Indexeintrag der abgelösten ADR folgt mit der Annahme. |
| 4. Benannte Grenzen | Nicht blockierend, siehe unten. |
| 5. Operatorfragen | Siehe unten. |
| 6. Zellen A-1 bis A-8 | Träger ist `AusnehmungsschutzTest` in `make test`, der Prüfling `OrderProcessor` besteht. Die Zellen decken die Entzüge und die Trennung von Kennung und Abgleichswert; Lücken in R3-4. A-7 hält ein Verhalten fest, das R3-1 beanstandet. |

### Zu 4: Benannte Grenzen

- **Restore mit umbenanntem Konto:** Vereinbar, aber eine bewusste Annahme. Ein Entzug kann ein ausgenommenes Konto
  treffen, wenn eine ältere Sicherung es als verwaltet führt, seine Kennung seither wechselte und der Abgleichswert
  nicht vergleichbar ist. Der Fall ist enger als in der ADR beschrieben: SPEC-364 Nr. 5 a) vergleicht die gelesene
  Kennung und die des Auftragspaars. Aus dem wiederhergestellten Stand ist er nicht erkennbar.
- **Fehlender Suchschlüssel:** Vereinbar. Ohne Schlüssel steht nicht fest, ob gerade dieses Konto das ausgenommene und
  damit nicht verwaltete ist. Das trifft den Entzug selbst. Der Ausgang ist vorübergehend, wird wiederholt und folgt der
  geltenden Regel in SPEC-346 Nr. 2 b) („fail-closed“). Betroffen sind allein Ausnehmungen ohne `externalId`.

### Zu 5: Operatorfragen

**(1) Warten Änderungen und neue Rechte bei ungeklärter Ausnehmung? — Der Operator entscheidet.** Weder Lastenheft noch
geltende Spezifikation legen es fest.

- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) sichert allein Entzüge: „Die Entzüge, die ein
  Auftrag verlangt, führt das System auch dann aus, wenn ein anderer Teil desselben Auftrags … abgewiesen wird oder
  scheitert“.
- Den Schutz der Ausnehmung bezieht es auf die Übernahme, in j): „Ein in der Bestandsaufnahme ausgenommenes Konto
  wird auch dann nicht über die Erstübernahme verwaltet“, und in
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b): „Solange sie
  gilt, übernimmt auch kein Provisionierungsauftrag das Konto“.
- Die Basis der Spezifikation sagt nur: „Die Prüfung vor jedem schreibenden Aufruf (SPEC-119 Nr. 3) prüft auch die
  Ausnehmung“; den Ausgang `ungeklärt` kennt sie nicht.

Warten (R3) ist mit dem Lastenheft vereinbar. Es hält nach einer geänderten Vergleichsform jede Änderung am Ziel auf,
bis der Betreiber handelt.

**(2) Sperrt ein Treffer allein über den Abgleichswert auch Entzüge an einem verwalteten Konto mit anderer Kennung? —
Das Lastenheft beantwortet es: nein.**

- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p): Entzug ist das Deaktivieren, Löschen, Entziehen und
  Entfernen „eines verwalteten Objekts“; „Nicht erfasst ist, was den Entzug selbst trifft: ein nicht verwaltetes Objekt,
  ein Objekt außerhalb des Geltungsbereichs oder der Abbildung, …“. Die Ausnehmung eines anderen Kontos fehlt in der
  Aufzählung.
- Glossar „Verwaltetes Zielobjekt“: ein Objekt, „die ein Auftrag des Systems nachweislich angelegt hat … oder die das
  System nach der Erstübernahme … eindeutig einem Objekt des Systems zugeordnet und bestätigt hat“. Ein gleicher
  Abgleichswert eines fremden Kontos nimmt diese Eigenschaft nicht.
- [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b): „Handlungen
  an einem nicht verwalteten Konto: … *Ausnehmen* (als bekannt und nicht verwaltet führen …)“.
- Selbst wenn der Auftrag nach j) die Rechtegrenze verletzt („Ein Auftrag, dessen Abgleichsmerkmal es trifft, verletzt
  die Rechtegrenze“), gilt das Kriterium „Negative (Rechtegrenze)“: „allein zugleich verlangte zulässige Entzüge sind
  ausgeführt (p))“.
- Gegenstelle: Das Kriterium „Negative (Rechtegrenze und Ausnehmung)“ in
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) verlangt „ohne
  Wirkung im Ziel, und es entsteht kein zweites Konto“. Es beschreibt den Auftrag, der auf das ausgenommene Konto selbst
  trifft, nicht einen Entzug an einem schon verwalteten.
- Die geltende Spezifikation sagt es anders herum (SPEC-364 Nr. 5); das Lastenheft geht vor.

Will der Operator die Sperre trotzdem, ist das eine Änderung des Lastenhefts. Ob Änderungen und neue Rechte an einem
solchen Konto bei `trifft` gesperrt bleiben, legt p) nicht fest.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| ADR-0157: Kontext, Alternativen, Trigger, Geschichte | geprüft, ohne weiteren Befund | <!-- d-check:ignore (ADR liegt in diesem Stand nicht vor) -->
| ADR-Index | geprüft, ohne Befund |
| [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md) und [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) zur Archivnutzlast | geprüft, ohne Befund: Die Vergleichskennung ist eine technische Kennung, kein Attributwert |
| SPEC-365 Nr. 2 h) gegen SPEC-137 Nr. 11 a), c), e) und SPEC-239 Nr. 2 c) | geprüft, ohne Befund |
| SPEC-450 Nr. 1, 2, 5, 6 b), 10 | geprüft, ohne Befund |
| SPEC-362 Nr. 5 und 6, SPEC-364 Nr. 7 | geprüft, ohne Befund |
| SPEC-364 Nr. 5 und 8: durchgehender Schutz beim neuen Ausnehmen | geprüft, ohne Befund am ausgenommenen Konto selbst |
| Decken-Regel in `spec/specification.md` | geprüft, ohne Befund: keine ADR und kein Slice genannt |
| Lastenheft, `spec/architecture.md` | vom Patch nicht geändert |
| Pläne slice-510 und slice-501 bis slice-506 | geprüft, ohne Befund |
| Anwendbarkeit des Patches | auf der Basis und auf dem heutigen Stand von `slice-315` ohne Befund; angewandt gleicht er der Arbeitskopie |
| Unveränderte Teile aus R1 und R2, Code | nicht erneut geprüft |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Schutzsperre hält Entzüge auf · Fehlerausgang ohne benannten Ausweg · Sammeleinstufung
ohne ausgewiesenen Grund · Tabellenzeile ohne Fall · Grenze nur in der ADR ausgesprochen

## Verdikt

**Freigabe-blockierend:** ja, allein wegen R3-1 (Widerspruch zum Lastenheft). N-1 bis N-5 sind in dem gemeldeten Umfang
behoben, der Mechanismus trägt. R3-2 bis R3-5 blockieren nicht (Regel für Reviews an der Spezifikation) und gehen an den
Verfasser oder einen Folge-Slice.

**Übergabe:** an den Architect, mit R3-1 als Gegenstand der Korrektur. Betroffen sind SPEC-365 Nr. 2 g), SPEC-137 Nr. 11
d), der Absatz „Drei Ausgänge der Prüfung“ der ADR und Zelle A-7. Frage (1) geht an den Operator.
