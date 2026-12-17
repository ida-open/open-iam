# Review-Report: Zielbild von Restore, Einschränkungsprotokoll und Wiederanlaufsperre — 2026-12-17

**Review-Art:** Spec-Review nach [MR-005](../../harness/conventions/MR-005-spec-review.md) der Festlegungen, die
slice-534 und slice-535 vor dem Code brauchen; dazu die Folge-ADR und die Pläne, soweit die Prüffragen sie nennen

**Gegenstand:** Zweig `zb-restore`, Basis `5ef13f637` auf `main`, fünf Commits: `933d136c7` (Spezifikation),
`cc15f03f0` (Sicht), `72c7b70eb` (ADR), `3de469c57` (`GOV-E2E-064`), `67effb15c` (Pläne slice-534, slice-535,
slice-510). Die Commits liegen bisher nur auf dem Zweig. Abgleich mit `main` auf Stand `61143a25a`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

- Lastenheft bis 0.109.1, wörtlich gelesen:
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) (ganz, alle Kriterien und
  Out-of-Scope), [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) (Beschreibung, `LEFT`,
  `SECURITY_HOLD`), [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) a) bis e),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) Beschreibung, d), i), j), k),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) (ganz, mit Messmethode),
  [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e),
  [LH-QA-37](../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) (Pflichtfall der Freigabe),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Abschnitt „Ablage außerhalb der
  Datenhaltung“
- Spezifikation: die neuen Abschnitte zu Einschränkungsprotokoll, Angabe zum Auslöser, gemeinsamem Aufheben,
  Wiederanlaufsperre, Abfrage und Freigabe samt Konstante, Metrik und Schnittstelle; die geänderten Stellen in den
  Abschnitten zu Lebenszyklus, Ablage, Initialisierung, Provisionierungszustand, Port der Aufträge, Audit,
  entscheidenden Handlungen, Restore-Test, Vertragsfällen, Bedrohungsregister und Rückverfolgbarkeit; gelesen dazu
  die Zuweisungs- und Zugriffsdatensätze (`endReason`) und die Löschung (Löschprotokoll)
- Sicht: die neuen Komponenten mit Diagrammen, das Komponentendiagramm, Schichtentabelle, Austauschtabelle, Ablauf
  R1 bis R9, Sequenz der Initialisierung, Zustandsdiagramm der Aufträge, Invarianten
- [ADR-0121](../plan/adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) (Proposed) und
  die teilweise abgelösten
  [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
  [ADR-0048](../plan/adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
  [ADR-0053](../plan/adr/0053-genehmigungsstufen-und-vertretung.md)
- Pläne slice-534, slice-535, slice-510 (Abschnitt 1), Roadmap
- `main` auf `61143a25a`: Spezifikation (Ablage samt `blf_archive_installation_mark`, Vertrauensstände in der
  Ablage, Initialisierung), Sicht, ADR-Index; Probe-Merge mit `git merge-tree`
- `AGENTS.md` §3 (Hard Rules)

Die zwölf Lesarten des Architects sind die Stellen, die im Text mit „Lesart“ beginnen; der Bericht nummeriert sie in
der Reihenfolge der Abschnitte als L1 bis L12.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Endet die Wiederanlaufsperre mit der Freigabe durch S1, bleibt der Auftrag seiner eigenen Person `HELD`; jede spätere Änderung des Sollzustands desselben Paars erzeugt einen überholenden Auftrag, der ohne aktive Sperre nicht nach Nr. 4 läuft, den gehaltenen nach `DISCARDED` stellt und die erlaubende Operation ohne zweite Person ausführt. Kein Fall (`LC-E2E-017`, `GOV-E2E-064`, `SEC-528` (d)) prüft einen überholenden Auftrag nach der Freigabe. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) h) („Sie bleiben zurückgehalten, bis eine andere Person … sie freigibt“), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) | `spec/specification.md` · „Ein überholender Auftrag desselben Paars läuft nach Nr. 4“ (Wiederanlaufsperre, Nr. 5) | nein — erst ein Fall mit Änderung am Paar nach der Freigabe durch S1 | Ausnahme der eigenen Person über Folgeauftrag umgangen |
| F-2 | HIGH | Ein Eintrag `LEFT` überführt eine Identität aus `DISABLED` mit `SECURITY_HOLD` nach `LEFT`, auch wenn die Sperre aus dem Sicherungsstand stammt und der Eintrag aus dem Wechsel nach `LEFT` im Verlustfenster (Paar `HOLD_RELEASE`, `LEFT`). Damit hebt das Anwenden eine Sperre des wiederhergestellten Stands ohne Security Officer auf, danach reaktiviert jeder mit `identity.lifecycle.reactivate`; das Lastenheft sagt, ein Aufheben im Verlustfenster, auch durch den Wechsel nach `LEFT`, hebt eine im Sicherungsstand bestehende Sperre nicht auf. Die Stelle nennt keine Lesart für den Zielkonflikt mit „Ein angewendeter Austritt hat alle Folgen“, und kein Fall deckt ihn („Boundary (Aufheben einer Sperre)“ prüft nur das Aufheben nach `ACTIVE`). | [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) `SECURITY_HOLD`, [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) | `spec/specification.md` · „Sonst der Übergang nach `DISABLED` mit `LEFT` mit den“ (Anwenden, Nr. 3 c)) | nein — Fall: Sperre in S, Wechsel nach `LEFT` im Verlustfenster, Restore | Angewendeter Eintrag hebt Sperre des Sicherungsstands auf |
| F-3 | MEDIUM | Die Ablage ordnet nach `(occurred_at, entry_id)` mit einer neuen, zufälligen `entryId`; bei gleichem `occurredAt` ist weder „schreibt `HOLD_RELEASE` und danach `LEFT`“ noch „ein späterer Eintrag `HOLD_RELEASE`“ für `SUPERSEDED` bestimmt. Mit der steuerbaren Uhr der Lebenszyklus-E2E (J: Sperre und Aufheben in `LC-E2E-015`) fallen gleiche Zeitpunkte an; je nach `entryId` bleibt J gesperrt oder nicht, und der Bau-Slice muss die Regel raten. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) d) („in der Reihenfolge ihrer Zeitpunkte“), e) (letzter Eintrag) | `spec/specification.md` · „Steht im Protokoll ein späterer Eintrag `HOLD_RELEASE` zu derselben Identität“ und „geordnet nach `(occurred_at, entry_id)`“ | ja — `LC-E2E-015` mit fester Uhr wird nicht deterministisch | Tie-Break in sortierender Operation nicht dokumentiert |
| F-4 | MEDIUM | Der Restore-Fall nach `SPEC-203` Nr. 4 d) (e) ist enger als die Messmethode: Es fehlen „ein Entzug läuft sofort“, „beides durch Lesen im Ziel verifiziert“, „kein offener Auftrag aus dem Sicherungsstand aktiviert ein Konto“, die drei Gegenproben (fehlender Eintrag als Rückstand gemeldet, Freigabe ohne Systemrolle abgewiesen, abgewiesener Austritt nicht vollzogen) und „ein entfernter Fall lässt das Gate fehlschlagen“. Ebenso nennt die Messung der Antwortzeiten nicht die zusätzliche Dauer einer Einschränkung durch das Warten auf die Ablage, die das Lastenheft dorthin legt. | [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) Messmethode, [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance) | `spec/specification.md` · „Nach dem Restore gelten alle vier vor der ersten bedienten Anfrage“ | nein — Abgleich Satz für Satz gegen die Messmethode | Prüfform enger als Messmethode des Lastenhefts |
| F-5 | MEDIUM | Kritische Festlegungen ohne Pflichtfall: (a) L5, die angewendete Sperre aus `LEFT` und `DELETED` (Schutz gegen die gewöhnliche Reaktivierung); (b) die geänderte Zuordnung (`RELINK`) als Eintrag und ihr Anwenden, `LC-E2E-015` nennt nur `UNLINK`; (c) fail-closed bei unbekanntem `reasonCode` und bei ungültiger Nutzlast von `PRINCIPAL_LINK_END`, `SEC-528` (b) prüft nur eine unbekannte `kind`; (d) `LC-E2E-015` trägt nicht „je Ziel“, obwohl die Lebenszyklus-E2E die Wirkung im Ziel nach dem Restore je Ziel durch Lesen verlangt. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) a), e), [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) | `spec/specification.md` · „Die Sperre gilt auch aus `DISABLED` mit `LEFT` und“; Zeile `LC-E2E-015`; Zeile `SEC-528` | ja — je Mutation der Stelle bleibt jeder Fall grün | Kritische Festlegung ohne Pflichtfall |
| F-6 | MEDIUM | Gegen `main` (`61143a25a`): Der Probe-Merge ergibt 15 Konflikt-Stellen in der Spezifikation, 5 in der Sicht und eine im ADR-Index. Ohne Konflikt verschmelzen „auf den drei Tabellen“ (Rechte der schreibenden Rolle) und „liest die drei Tabellen“ (Initialisierung), obwohl es danach vier Tabellen sind; die Mandantenregel der Ablage nennt `blf_archive_restriction` nicht, und eine Umstellung bestehender Ablagen samt Version der Schemadatei steht allein für `blf_archive_installation_mark`. Die Folge-ADR ordnet in Nr. 3 Schritte zu Vertrauensankern „nach den Vermerken“ ein, `main` liest die Einträge ohne Mandant zuerst. Inhaltlich kollidieren dritter Port, `purge` und Rollen nicht; doppelte Kennungen gibt es nicht. | [ADR-0121](../plan/adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) Nr. 3, [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | `spec/specification.md` · „hat allein `SELECT` und `INSERT` auf den drei Tabellen“; Folge-ADR · „ordnen sich nach den Vermerken und vor der Prüfoperation ein“ | ja — `git merge-tree --write-tree HEAD 61143a25a` | Zählwort und Reihenfolge gegen parallelen Stand nicht nachgezogen |
| F-7 | MEDIUM | „Weder die Dauer eines Ausfalls der Schlüsselverwaltung … beendet sie“ steht neben der Höchstdauer von 7 Tagen ab `consentedAt`; ob die Frist während eines Ausfalls läuft, lässt sich zweifach lesen. Die Prüfreihenfolge (Fall d) vor dem Ablauf in f)) spricht für die absolute Frist. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) | `spec/specification.md` · „Weder die Dauer eines Ausfalls der Schlüsselverwaltung noch die Zahl gescheiterter Aufrufe beendet sie“ | nein | Zwei Lesarten einer Frist |
| F-8 | LOW | L3 setzt „bestätigt“ gleich der Antwort auf den Befehl; das Lastenheft bestimmt „bestätigt“ als Zustand (Eintrag in der Ablage oder gemeldeter Rückstand). Das Verhalten stimmt, weil die Antwort erst danach kommt; der Begriff ist umdefiniert, und ein Eintrag, der vor einer abgebrochenen Antwort in der Ablage steht, ist nach dem Lastenheft bestätigt. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) c) | `spec/specification.md` · „Lesart: „bestätigt“ ist die Antwort auf den Befehl“ | nein | Lesart definiert Begriff des Lastenhefts um |
| F-9 | LOW | Rückverfolgbarkeit unvollständig: Die Zeile zum Einschränkungsprotokoll nennt `GOV-E2E-064` nicht; die Zeilen zu [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität), [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) und [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) nennen weder die neuen Abschnitte zu Angabe und gemeinsamem Aufheben noch `LC-E2E-015` bis `LC-E2E-017`. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) | `spec/specification.md` · Zeilen der Rückverfolgbarkeitstabelle | ja — Suche nach den Kennungen in den Zeilen | Rückverfolgbarkeit nicht vollständig nachgezogen |
| F-10 | LOW | In der Sequenz der Initialisierung liest jetzt der Teilnehmer auch das Löschprotokoll (`A->>T`); die Spezifikation lässt das Framework das Löschprotokoll anwenden und ruft die Teilnehmer erst danach. | Maintainability (Sicht derivativ) | `spec/architecture.md` · „A->>T: f) je Mandant Löschprotokoll, Einschränkungsprotokoll und Vermerke lesen“ | nein | Mermaid-Kante weicht von der Spezifikation ab |
| F-11 | LOW | Die Roadmap trägt die Entscheidung A-3 nicht: Die Zeile `wave-005-iam` sagt „`slice-534` startet nach `slice-315`“, nicht nach slice-510; die Zeile der Welle 016 verlangt weiter die Folge-ADR zur Ablage „aus `slice-534`“, die jetzt vor dem Slice liegt. slice-534 (Abschnitte 1 und 4) und slice-510 (Abschnitt 1) sind untereinander stimmig. | Maintainability | `docs/plan/planning/in-progress/roadmap.md` · „`slice-534` startet nach `slice-315`“ | nein | Planstand nicht nachgezogen |
| F-12 | INFO | Die Spezifikation nennt Targets der Lebenszyklus- und Governance-E2E und der Sicherheitsfälle, die `make help` nicht führt; der Abschnitt „Zielbild der Gates“ erklärt Targets ausdrücklich als Soll, und beide Pläne fahren die Fälle bis dahin in `make e2e-embedded`. Keine Behauptung eines Lauf-Status. | — | `spec/specification.md` · Zeile „Gates:“ der Lebenszyklus-E2E | — | — |
| F-13 | INFO | Bei einem Restore ohne Angabe bleiben erfasste erste Zustimmungen aus dem Sicherungsstand bis zur Höchstdauer bestehen; das folgt aus „der Restore gilt dann als Neustart“ und ist durch zwei verschiedene Personen und die Frist begrenzt. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) | `spec/specification.md` · „mit jeder Initialisierung mit `RestoreNotice`“ | — | — |

### Lesarten L1 bis L12

| Lesart | Stelle | Urteil |
|---|---|---|
| L1 | eigener Port statt Kategorie der Vermerke | nächstliegend; „über Ports“ trägt es |
| L2 | kein Eintrag für `endReason` `LIFECYCLE` und `TARGET_DELETED` | nächstliegend: Das erneut angewendete `LEFT` beendet dieselben Zuweisungen, und jede Löschung eines Objekts steht im Löschprotokoll |
| L3 | „bestätigt“ = Antwort nach Versuch oder `WARN` | Verhalten treu, Wortlaut F-8 |
| L4 | Zeitordnung je Teilnehmer | trägt; welcher `endReason` bei Austritt und Entzug derselben Zuweisung stehen bleibt, folgt der Bindungsreihenfolge der Komposition und ist je Komposition fest |
| L5 | Sperre wirkt auch aus `LEFT` und `DELETED` | nächstliegend („alle Folgen“, sonst umginge die Reaktivierung die Sperre), aber ohne Fall (F-5); die Gegenrichtung ist F-2 |
| L6 | Rückkehr im Verlustfenster bleibt verloren | vom Out-of-Scope getragen |
| L7 | Ende der Zuweisung zum Zeitpunkt des Eintrags | nächstliegend, gleichlaufend mit der Löschfrist in e); kein Fall prüft den Zeitpunkt |
| L8 | Länge von `keyId` | trägt |
| L9 | erste Zustimmung 7 Tage fest, entfällt mit `RestoreNotice` | kein Widerspruch zu `SPEC-224` Nr. 3 e): Dort steht ein Endgrund, kein abschließender; d) vor f) hält „die erste bleibt erfasst“ beim Ausfall. Schränkt ein, erweitert nicht; Prüfform `SEC-529` (b), (c); Wortlaut F-7 |
| L10 | gemischter Auftrag: andere Attribute warten mit den erlaubenden | innerhalb von g) („allein andere Attribute“ läuft, ein gemischter ist nicht „allein“); `LC-E2E-017` prüft es |
| L11 | `ACCESS_DENIED` bzw. `FOUR_EYES_VIOLATION` als Zugriffsverweigerung | trägt, beide 403 |
| L12 | Abfrage mandantenweit über Ressource `T` | innerhalb von i): Deny-by-default bleibt, die Sicht trägt keine Attributwerte; Vorbild sind die Listen über `T` |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel in Spezifikation und Sicht (ADR, Slice, Welle, Antrag, Commit-Hash in den hinzugefügten Zeilen) | geprüft, ohne Befund |
| Kennungen `SPEC-982` bis `SPEC-991`, `ARC-523`, `ARC-524`, `THR-508`, `THR-509`, `SEC-528`, `SEC-529`, `RLA-CT`, `LC-E2E-015` bis `LC-E2E-017`, `GOV-E2E-064` und die ADR-Nummer 0121 gegen `main` und alle lokalen Zweige | geprüft, keine doppelte Vergabe |
| Port-Signaturen, Datensätze, Tabellen, Fehlerkennungen, Audit-Felder, Konstante, Metrik und Schnittstelle für slice-534 und slice-535 | geprüft, ohne Befund außer F-3 und F-6; offen bleibt allein das RTO nach der Messung |
| Fall der Angabe, Vergleich, Prüfreihenfolge und Nebenläufigkeit des gemeinsamen Aufhebens gegen [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) und [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j), k) | geprüft, ohne Befund außer F-7 |
| Fälliger Austritt unter der Sperre, Wechsel nach `LEFT` über die zweite Zustimmung ([LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c)) | geprüft, ohne Befund |
| Zustand `HELD`, Compare-and-Set gegen das Ende der Sperre, Übergänge und Zustandsdiagramm | geprüft, ohne Befund außer F-1 |
| Mermaid-Kanten der neuen Komponenten, Ablauf R1 bis R9 und Zustandsdiagramm gegen die Spezifikation | geprüft, ohne Befund außer F-10 |
| [ADR-0121](../plan/adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md): je Frage mindestens drei Alternativen, Re-Evaluierungs-Trigger, Fitness Function, hingenommene Bedrohungen mit Grenze | geprüft, ohne Befund außer F-6 |
| Hard Rule 3.5: Die drei teilweise abgelösten ADRs ([ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md), [ADR-0048](../plan/adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md), [ADR-0053](../plan/adr/0053-genehmigungsstufen-und-vertretung.md)) sind im Diff unverändert; die Ablösung steht allein in der neuen ADR | geprüft, ohne Befund |
| Schnitt A-3 in slice-534, slice-535 und slice-510 | geprüft, ohne Befund außer F-11 (Roadmap) |
| Bedrohungsregister: Ausgänge von `THR-508` und `THR-509` | geprüft, ohne Befund außer F-1 und F-2, die dort als gemindert stehen |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 5 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Ausnahme der eigenen Person über Folgeauftrag umgangen · Angewendeter Eintrag hebt
Sperre des Sicherungsstands auf · Tie-Break in sortierender Operation nicht dokumentiert · Prüfform enger als
Messmethode des Lastenhefts · Kritische Festlegung ohne Pflichtfall · Zählwort und Reihenfolge gegen parallelen Stand
nicht nachgezogen · Zwei Lesarten einer Frist · Lesart definiert Begriff des Lastenhefts um · Rückverfolgbarkeit nicht
vollständig nachgezogen · Mermaid-Kante weicht von der Spezifikation ab · Planstand nicht nachgezogen

## Verdikt

**Merge-blockierend:** ja. Blockierend nach dem Auftrag dieses Reviews sind F-1 und F-2 (Widerspruch zum Lastenheft,
Schutzwirkung fehlt still), F-3 (Lücke, die der Bau-Slice raten müsste), F-4 und F-5 (Zusage bzw. kritische
Festlegung ohne Prüfform) und F-6 (Widerspruch der Folge-ADR zum Stand auf `main`, vor ihrer Annahme zu bereinigen).
F-7 bis F-11 blockieren nicht; sie gehen an den Verfasser oder einen Folge-Slice. Eine Nachschau prüft allein die
Korrekturen zu F-1 bis F-6.

**Übergabe:** Findings gehen an den Architect (Spezifikation, Sicht, ADR) und für F-11 an den Planner; die
Finding-Klassen gehen in die Closure von slice-534 und slice-535. Dieser Report ersetzt keine Verifikation.
