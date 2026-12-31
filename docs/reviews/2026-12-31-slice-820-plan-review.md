# Review zu slice-820 und den nachgezogenen Spec-Texten am 31.12.2026

**Review-Art:** Design (Teil A) und Plan (Teil B)

**Gegenstand:** Stand `81e7a6fbc`. Teil A: Spezifikation in `7220b3787`, `019a6dc41`, `e493268b3` und `fd9cbd260`.
Teil B: `docs/plan/planning/in-progress/slice-820-attributfragen-an-jede-policy-und-leserecht-vor-dem-aendern.md` und die
seit `68a443c8b` geänderten Pläne.

**Skill:** `.harness/skills/reviewer.md` Version 18 · **Modell:** Claude Opus 5.6 · **Datum:** 2026-12-31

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

- Angenommen: Lastenheft 0.138.0 mit
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) o),
  [ADR-0243](../plan/adr/0243-attributfragen-an-jede-policy.md) und
  [ADR-0244](../plan/adr/0244-leserecht-vor-dem-aendern.md).
- [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), SPEC-057, SPEC-126, SPEC-203, SPEC-382 bis
  SPEC-386, SPEC-440, SPEC-443.
- Vorgänger: `2026-12-31-adr-0243-0244-review-r2.md`, Befunde N-1 bis N-7 und F-12.

**Stand der Nachschau:** N-1 bis N-6 sind im angenommenen Lastenheft behoben, N-7 durch die Folge in SPEC-383 Nr. 4
a) und SEC-131 (e) und (f). F-12 ist mit der Annahme gegenstandslos.

## Teil A: Spezifikation

### Findings A

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| A-1 | LOW | Der Bericht nennt die Dauer aller Entscheidungen der Policy je Aufruf, nicht den Anteil der Attributfragen. Ob ein Zielwert „wegen der Fragen je Attribut“ verfehlt ist, folgt daraus nur mit der Zahl der Fragen als Schätzung. | [ADR-0243](../plan/adr/0243-attributfragen-an-jede-policy.md) §Re-Evaluierungs-Trigger | `spec/specification.md` SPEC-203 Nr. 1 | ja | Trigger nur mittelbar messbar |

### Negativbefunde A

| Bereich | Ergebnis |
|---|---|
| Folge der Leserechte | SPEC-383 Nr. 4 a), SPEC-385 Nr. 7 d), SPEC-440 Nr. 5 e) und SPEC-443 Nr. 4 stimmen überein und mit [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) o) und [ADR-0244](../plan/adr/0244-leserecht-vor-dem-aendern.md) Nr. 2. `FAILED` und der Vergleich der `commandId` sind eingeordnet. |
| Nicht deklarierte Relationsart | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) o) trägt die Regel: Ohne Leserecht bleibt es die Zugriffsverweigerung, und es gibt keine Beziehung und keine Typen, über die `SCHEMA_VALIDATION_FAILED` etwas sagt. Die Auskunft betrifft allein das Schema der Installation. Vereinbar mit SPEC-126, SPEC-382 Nr. 1 h), SPEC-384 Nr. 2 und 3 und SPEC-440 Nr. 3; die Frage lässt sich bilden, `get` und `list` stellen sie für einen unbekannten Typ schon. |
| `createRelation` mit vorhandener Quelle | Kein Widerspruch in der Spezifikation: SPEC-382 Nr. 1 h) ergibt `ACCESS_DENIED`. Abweichend ist allein das Testkit, siehe B-3. |
| Leistungsmessung | SPEC-203 Nr. 1 und `PERF-GATE-03` ändern keinen Zielwert aus [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance) und passen zu dessen Messmethode. `PERF-GATE-03` ist die Prüfform. Der Trigger wird über V9 und slice-513 auslösbar, vorher nicht; siehe B-5. |
| Decken-Regel | Die neuen Texte nennen weder ADR noch Slice. Ohne Befund. |

### Verdikt A

**Blockierend:** nein. Kein Widerspruch zu ADR oder Lastenheft, kein Verstoß gegen die Decken-Regel, keine Zusage
ohne Prüfform. A-1 geht an den Verfasser.

## Teil B: Plan slice-820

### Findings B

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| B-1 | MEDIUM | Der Bestand beschreibt `modelAttributeChecks` allein als Schalter der Attributfragen. Er steuert auch die geteilte Sperre des Rechtezählers beim Lesen und in `get` das Lesen des Objekts mit `forUpdate`. Der Plan sagt nicht, was davon ohne den Schalter für welche Umsetzung gilt, und keine Zelle prüft es. Szenario: Eigene Policy, `READ COMMITTED`, `get` liest O mit Status „geheim“ und Wert A; vor der Frage zu A schreibt eine zweite Transaktion Status „offen“ und einen neuen Wert fest. Die Policy liest den neuen Stand und erlaubt A, die Antwort trägt den alten Wert. Entfällt `forUpdate` für alle, bleiben alle Zellen grün. | [ADR-0243](../plan/adr/0243-attributfragen-an-jede-policy.md); [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) | `blf/core/blf-engine/…/engine/` `ObjectComponent.kt` (`get`, `readTransaction`), `AttributeSelection.kt`, `RuleRuntime.kt`; `Basiskomposition.kt` (`rightsReads`); Plan §1 Bestand, §3 | ja | Behauptung über den Bestand unvollständig |
| B-2 | MEDIUM | Das Haltekriterium der Messung „wächst die Zahl der SQL-Anweisungen je Attribut“ trifft immer zu. `TenantModelPolicy` lädt je Frage den aktiven Stand und liest das Objekt über die Sicht, ohne Zwischenspeicher; das gilt für `get` schon auf `main`. Die im selben Plan verlangten Einzelfragen beim Ändern bilden dazu je Frage eine Sicht. Szenario: Der Implementer misst `get` mit 10 und mit 50 Attributen, die Zahl wächst, der Slice hält nach §3 an und geht nach §4 zurück nach `open`, ohne dass etwas verfehlt ist. | Plan §4 Rückführungen | Plan §3 Messung; `TenantModelPolicy.kt` (`decideFromActive`, `checkedActive`), `ModelEvaluation.kt` (`resourceValues`), `DefaultAuthorizationStep.kt` (`authorize`) | ja | Kriterium trennt nicht |
| B-3 | LOW | `OCP-SC-12` verlangt für `create` und `createRelation` mit nicht deklarierter Relationsart `SCHEMA_VALIDATION_FAILED`. Nach der Spezifikation verweigert jede Umsetzung `relation.create` für eine solche Art, die Antwort ist `ACCESS_DENIED`. Der Fall besteht, weil Double und Kern-Fixture das Recht aus einer Liste ohne diese Prüfung ableiten; mit einer vertragstreuen Policy scheitert er. Der Widerspruch bestand vorher. Der Plan ändert dieselbe Datei und nennt ihn nicht. | SPEC-382 Nr. 1 h), SPEC-383 Nr. 4 b) (3) | `ObjectCommandRuleScenarios.kt` (`checksTheSchema`); `ObjectPortKernelFixture.kt` (`authorize`) | ja | Testkit gegen Spezifikation |
| B-4 | LOW | Der Halbsatz, dass `attribute.write` bei den Merkmalen nach SPEC-365 Nr. 4 `explicit` trägt, hat in der Satztabelle keine Zeile. Der Kern setzt `explicit` heute nirgends; die Sache liegt der Zelle F-4 in slice-510 nahe, der Plan nennt sie nicht. | SPEC-383 Nr. 4 d) | Plan §3 Satztabelle | ja | Festlegung ohne Träger |
| B-5 | LOW | V9 ordnet die Leistungsmessung der Beschreibung `skalierungsmessung.md` zu. slice-513 baut sie, nennt dort aber weder die neuen Angaben des Berichts noch diese Datei. Elf andere Pläne sind nachgezogen, dieser nicht. Legt slice-513 eine eigene Beschreibung an, zeigt der Trigger auf eine Datei ohne die Messung. | [ADR-0243](../plan/adr/0243-attributfragen-an-jede-policy.md) §Re-Evaluierungs-Trigger; SPEC-203 Nr. 1, `PERF-GATE-03` | slice-513 §3; Plan §3 V9 | ja | Trigger ohne Träger |
| B-6 | LOW | Kein Vertragsfall prüft, dass `get` ein mit `HIDE` beantwortetes Attribut weglässt und das Setzen ohne `attribute.write` abweist; `ObjectQueryScenarios.kt` nimmt den Attributschutz ausdrücklich aus. Eine andere Umsetzung der Objektports, die nie nach dem Lesen fragt, besteht beim Lesen. Das Feld für nicht lesbare Attribute entsteht mit V4 ohnehin. | SPEC-440 Nr. 4 a), SPEC-382 Nr. 9 | Plan §3 V4, V5; `ObjectQueryScenarios.kt` | ja | Vertrag ohne Fall |
| B-7 | INFO | Der Anspruch steht abweichend vom Regelwerk allein auf dem lokalen Zweig. Grund und Ende sind genannt; die Zustimmung des Nutzers nennt der Plan nicht. | `v7.0.0` · `regelwerk/modul-09-implementierung.md` §Hard Rules | Plan §4 Ort des Anspruchs | ja | deklarierte Abweichung |

### Negativbefunde B

| Bereich | Ergebnis |
|---|---|
| Abdeckung | Jede Zeile der Fitness Function beider ADRs und jeder Satz aus [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) o) hat eine Zelle oder einen genannten Träger. Jede dort genannte rote Mutation steht an einer Zelle. |
| Ein Slice | Gerechtfertigt: gemeinsame Fragefolge an denselben Stellen, SEC-130 prüft beides, die Texte gehen in einem Push. Drei Liefer-Punkte, eine Rückführung für den zu großen Diff ist benannt. |
| Übrige Aussagen zum Bestand | An der Stelle bestätigt: Fragen in `update`, `delete`, `createRelation` und `deleteRelation`, `RELATION_INVALID` beim Entfernen, Typfrage allein zur Quelle, Wiederholung, `DENY` des Doubles, Verdrahtung in `Basiskomposition`, `GrantPolicy`, `ModelEvaluation`, `GrantRights`, 159 Dateien am Stand `6ede1d4dd`. |
| Weitere Wege mit Attributen | `ProcessInstanceQueries` liefert keine. Prozessbefehle stellen keine Frage. Anlagen über ein führendes Modul tragen eine eigene Aktion. `DependencyAnalysis` und die Archivwiederanwendung liefern keine Werte. Kein fehlender Weg gefunden. |
| S2 und S5 aus slice-798 | L14 und L15 folgen SPEC-057 Anm. 7 und Anm. 8, auch für (3) mit nicht lesbarer Quelle und (5) mit dem Attribut B. |
| Zuordnung der übrigen Fälle | slice-297, 461, 510, 512, 583, 710, 757, 758, 760, 761 und 792 tragen ihre Teile. Ungeprüft auf `main` bleibt nur, was noch nicht gebaut ist; die Rangfolge geführter Attribute belegt L13 vorab. |
| Reihenfolge | Teil B von slice-568 wartet nach seinem Plan auf 567, 791 und 776. Der Vorrang dieses Slice widerspricht dem nicht. Trigger und Out-of-Scope sind beobachtbar und begründet. |

**Abgleich.** Suchausdrücke: `modelAttributeChecks`, `attribute.read`, `attribute.write`, `explicit =`, `forUpdate`,
`rightsSnapshot`, `activeModel`, `ObjectRights`, `OCP-SC-12`, `performance-test`, `PERF-GATE`,
`MANAGED_TYPE_WRITE_REJECTED`, „Objektport“. Gelesen: `ObjectComponent`, `ObjectRelationWriter`,
`ObjectCommandLedger`, `ObjectListings`, `RuntimeAccess`, `AttributeSelection`, `RuleRuntime`,
`DefaultAuthorizationStep`, `GrantPolicy`, `TenantModelPolicy`, `ModelEvaluation`, `MemoryPolicy`, die Kern-Fixture
der Objektports und die Verdrahtung beider Kompositionen, je in den betroffenen Teilen.

**Prüfgrenze.** Kein Test- und kein Messlauf; B-1 und B-2 folgen aus dem Lesen des Codes. Die Klassen aus slice-798
liegen nicht auf dem Zweig; L14 und L15 sind gegen dessen Plan geprüft.

### Verdikt B

**Blockierend:** ja, bis B-1 und B-2 im Plan geklärt sind. Der Schnitt und die Matrix tragen. B-3 bis B-6 gehen an
den Verfasser.

## Summary

| Kategorie | Teil A | Teil B |
|---|---|---|
| HIGH | 0 | 0 |
| MEDIUM | 0 | 2 |
| LOW | 1 | 4 |
| INFO | 0 | 1 |

**Finding-Klassen dieses Laufs:** Trigger nur mittelbar messbar, Behauptung über den Bestand unvollständig,
Kriterium trennt nicht, Testkit gegen Spezifikation, Festlegung ohne Träger, Trigger ohne Träger, Vertrag ohne Fall,
deklarierte Abweichung.

## Verdikt

**Merge-blockierend:** Teil A nein, Teil B ja (B-1, B-2).

**Übergabe:** Plan an den Planner zur Berichtigung, danach eine Nachschau auf B-1 und B-2.
