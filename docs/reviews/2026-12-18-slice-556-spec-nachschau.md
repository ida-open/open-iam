# Review-Report: slice-556 (Nachschau Spec und ADR) — 2026-12-18

**Review-Art:** Design — Nachschau des Spec-Reviews nach MR-005 (ein Lauf, gegen Lastenheft, ADRs und Nachbarstellen
der Spezifikation; dazu Lesbarkeit des Plans für den Implementer). Prüft allein die Korrektur der Befunde.

**Gegenstand:** Commit `27ffb1b32` auf Zweig `slice-556` (Architect nach dem Spec-Review
`docs/reviews/2026-12-18-slice-556-spec.md`, Befunde F-1 bis F-10). Geprüft: `spec/specification.md`,
`spec/architecture.md`, [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md)
(Proposed), Plan von slice-556. Kein Code im Diff.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`)
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-18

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

- slice-556 (Plan am Stand `27ffb1b32`, §1 Ausschlüsse, §2 DoD, §3 Dateitabelle, Matrix P1 bis P7v, §6 Risiken)
- Befunde F-1 bis F-10 des Spec-Reviews
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Wirkungsbereich,
  Reihenfolge, Negative „Wert für die Policy“; [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
  b), c), h); [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
  [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität)
- Spezifikation: `SPEC-388` Nr. 1 (Tabelle, b)), Nr. 7 b), e), `PDS-CT-06`; `SPEC-386` Kopf, Nr. 4 a), Nr. 5;
  `SPEC-385` Nr. 6; `SPEC-235` Nr. 4, Nr. 7; `SPEC-079` (Erstversion); `SPEC-532`; `SPEC-082` `ARCH-NEG-11`,
  `ARCH-NEG-40` a); `SPEC-057` `SEC-530`; `SPEC-113` `THR-028`; RTM-Zeilen
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute); Historie
- Sicht: `ARC-061`, `ARC-082`, `ARC-083`
- ADRs: [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md),
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) Nr. 2 und Konsequenzen,
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md)
- Bestand, lesend: `PlannedChange.kt`, `Mutation.kt`, `PseudonymKeys.kt`, `PseudonymVault.kt`
  (`PseudonymValueEquality`), `EngineObjectWriter`, `ObjectComponent.applyWrite`, `MutationReadView`,
  `SystemRolesAtDecision` (Paket `frist`), `TenantModelPolicy`; `git grep "PlannedObjectChange("` und
  `git grep "override fun relations("`; `git tag` (leer); slice-317 in `open/`
- `AGENTS.md` (Hard Rules)

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | **Klasse von F-1 erneut.** Der Träger steht jetzt im Typ, der Erzeuger hat keinen. `SPEC-388` Nr. 1 b) verlangt, dass der Anwendungsfall vor `check` pseudonymisiert und `afterEqualityForms` füllt. Der Schreibweg der Engine pseudonymisiert nicht: `EngineObjectWriter.afterObjectWrite` weist jeden neuen pseudonymisierten Wert mit `PSEUDONYMIZATION_UNAVAILABLE` ab (`unresolved`), und die Engine erhält allein `PseudonymValueEquality.matches`, keinen Port für die Gleichheitsformen eines Klartexts. Den produktiven Writer führt slice-317 (`open/`), den §1 ausschließt; slice-317 nennt `afterEqualityForms` nicht und ordnet nach „vorhandener Prüfreihenfolge“. Die Annahme in §6 („`check` läuft nach der Pseudonymisierung“) trifft im Bestand nicht zu. Dazu nennt das Nachherbild für ein gesetztes, in `afterEqualityForms` fehlendes Attribut „sonst die der Lesesicht“, also die Formen des vorherigen Werts, entgegen „nie die des vorherigen Werts“ (`SPEC-386` Nr. 4 a)). Nichts weist ab, wenn `after` einen neuen Wert trägt und die Abbildung ihn nicht nennt. Scheitern: slice-317 baut den Writer, ohne `afterEqualityForms` zu füllen; eine Änderung von X auf den Klartext der eigenen Identität vergleicht nachher über die Formen von X, `eq` bleibt falsch, der Vorteil entgeht dem Guard. Verlangt ist die Abdeckung der Klasse: jeder Erzeuger einer `PlannedObjectChange` mit gesetztem stabilem Wert, heute und in slice-317, mit Formenquelle und Fall, und das Nachherbild bei einem gesetzten, nicht genannten Attribut. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h); Reviewer-Skill „Handlung ohne Port“ | `spec/specification.md` · „pseudonymisiert ihn deshalb vor dem Aufruf von `check`“ und „sonst die der Lesesicht“; slice-556 §3 · „pseudonymisieren vor `check`, Formen in `afterEqualityForms`“ | teils — P7v am Guard mit gebildeter Änderung; über den Objektport erst mit dem Writer aus slice-317 | Spec verlangt Daten, für die kein Port einen Träger hat |
| N-2 | LOW | **Klasse von F-4 erneut**, jetzt am Typ der Änderung. Die Dateitabelle nennt als Erzeuger von `PlannedObjectChange` vier Anwendungsfälle der Engine. Es fehlen die Hauptquellen des veröffentlichten Testkits (`RightsChangeGuardContract`, `CalculatedValuePreviewContract`) und die Fälle in `blf-policy`, `blf-engine`, `blf-testing` und `open-iam-identity`. Ob `afterEqualityForms` einen Standardwert hat, legt `SPEC-388` Nr. 1 b) nicht fest. Ohne ihn bricht jede Stelle am Compiler; mit ihm übersetzt ein Erzeuger ohne Formen still (N-1). | [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität); Reviewer-Skill „Vollständige Zuordnung“ | slice-556 §3 · „Bildende Anwendungsfälle von `PlannedObjectChange`“ | ja — Compiler in `make test`, `make port-signaturen-check` | Dateitabelle hält die Umsetzungen eines erweiterten Ports nicht vollständig |
| N-3 | LOW | **Klasse von F-2 erneut, in kleinerer Form.** `ARCH-NEG-40` a) sagt: „Das Paket `frist` ruft … `keys` des `PseudonymKeyProvider`“. Die Ausnahme in `ARCH-NEG-11` nennt allein den Dekorator, und `ARC-061` nennt ihn „die einzige Stelle des Lesepfads der Policy, die den Port der Schlüssel liest“. `frist` ist das Paket der Frist des Autorisierungsschritts (`ARC-082`) und wird `ARC-061` nicht zugeordnet. Das Verhalten ist in beiden Lesarten gleich; das Review des Codes muss entscheiden, ob der Aufruf in `frist` die Regel bricht. | `ARCH-NEG-11`; MR-005 Prüffrage 1 | `spec/specification.md` · „und `keys` des `PseudonymKeyProvider` für die Frist nach SPEC-388 Nr. 7 b)“ | nein — `architecture-check` weist `ARCH-NEG-11` nicht ab | Festlegung widerspricht einer Architekturregel derselben Spezifikation |
| N-4 | LOW | `SPEC-388` Nr. 7 b) ruft `keys` „mit der Restfrist der Entscheidung bzw. des Vergleichs (`POLICY_MAX_DURATION`)“. Für den Vergleich vorher und nachher legt `SPEC-386` nur `POLICY_CHANGE_CHECK_EFFORT` fest, keine Dauer und keinen Beginn einer Frist; im Bestand läuft allein `TenantModelPolicy` unter `withinPolicyBudget`. Beide Lesarten (volle Frist je Aufruf, Rest ab Beginn des Vergleichs) sind begrenzt und enden mit `POLICY_UNAVAILABLE`; der Fall aus F-3 (hängende Verwahrung) ist geschlossen. | Maintainability | `spec/specification.md` · „Restfrist der Entscheidung bzw. des Vergleichs“ | nein | Frist ohne festgelegten Beginn |
| N-5 | LOW | **Klasse von F-5 erneut.** `Schärft:` von [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) nennt jetzt `SPEC-237`, `SPEC-081`, `SPEC-082`, `ARC-061` und `ARC-083`. Es fehlen `SPEC-057` (neue Zeile `SEC-530`) und `SPEC-113` (`THR-028`, Minderung und Prüfung), die die Spec-Commits dieses Slice ändern. Verlangt ist die Abdeckung der Klasse: jede Stelle, die die Spec-Commits zu a) ändern; ausgenommen `SPEC-460` (b)) und die RTM. | Maintainability; `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation | `docs/plan/adr/0123-…md` · `**Schärft:**` | nein | ADR-Wortlaut nach Nachzug nicht nachgezogen |
| N-6 | INFO | Die RTM-Zeile [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) nennt `PDS-CT-01` bis `PDS-CT-05`, nicht `PDS-CT-06`; die Zeile [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) nennt ihn. Die Zeile stammt aus einem früheren Commit dieses Slice, nicht aus `27ffb1b32`. An den Verifier. | `SPEC-280` | `spec/specification.md` · „`PDS-CT-01` bis `PDS-CT-05` (SPEC-388 Nr. 7)“ | nein | — |
| N-7 | INFO | Lesart zu [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) „Fragt das Framework die Policy zu einem noch nicht gespeicherten Wert …“: Der Guard erhält mit `afterEqualityForms` Gleichheitsformen eines noch nicht gespeicherten Werts und behandelt ihn als bekannt. Die Lesart trägt. [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h) trennt „unterliegt der Policy“ vom Verbot eigener Gunsten. `RightsChangeGuard` setzt allein `blf-policy` um (`SPEC-388` Nr. 1), und keine Form verlässt den Guard ([ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) Nr. 5). [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) hält diese Lesart nicht fest. An den Architect. | [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | `docs/plan/adr/0123-…md` · „Die vorgesehene Änderung trägt je gesetztem stabilem Wert die Gleichheitsformen“ | nein | — |

## Ausgang der Befunde des Spec-Reviews

| Befund | Ausgang |
|---|---|
| F-1 | Teilweise geschlossen. Der Träger steht im Typ (`afterEqualityForms`, `SPEC-388` Nr. 1 b)); Vorher- und Nachherbild sind festgelegt; P7v prüft am Guard „Formen von X“ und „Formen fehlen“. Offen: der Erzeuger und der Rückfall auf die Lesesicht (N-1). |
| F-2 | Geschlossen. `ARC-061` nennt den Dekorator, `ARC-083` verweist darauf, `ARCH-NEG-11` nimmt ihn aus; Rest an `frist` (N-3). |
| F-3 | Geschlossen. Ausgang `POLICY_UNAVAILABLE` in Entscheidung, Abfrage und Vergleich, nie unbekannt; eigener Faden mit Frist; nächste Sicht liest neu; P3v und `SEC-530` (d) prüfen es. Rest: Beginn der Frist im Vergleich (N-4). |
| F-4 | Geschlossen für `PolicyReadView`: Die Liste deckt `git grep "override fun relations("` vollständig; Signaturstand und Anwenderdoku stehen in der DoD. Neue Lücke am Typ der Änderung (N-2). |
| F-5 | Geschlossen. Kopf der Entscheidung, Annahme und Nr. 2 nachgezogen, `SPEC-237` in `Schärft:`; Rest N-5. |
| F-6 | Geschlossen. §6 nennt Entscheidung, Erklärung, Audit-Ereignis und Fehlermeldung; der Restausdruck ist intern. |
| F-7 | Geschlossen. `PDS-CT-06` prüft unbekannte Kennung und Attribut ohne `DETERMINISTIC` mit leerer Liste. |
| F-8 | Geschlossen. Der Ausschluss nennt slice-308. |
| F-10 | Geschlossen. `SEC-530` steht in der Prüfspalte von `THR-028`, in `SPEC-057` und in der RTM-Zeile [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute). |

## Prüfung der gestellten Fragen

| Frage | Urteil |
|---|---|
| (1) `afterEqualityForms` gegen [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität), `SPEC-532`, [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) | **Additiv für Leser, brechend für Erzeuger.** Leser sind Guard, Vorschau und über `MutationChange.objects` jeder `MutationGuard`. Für Kotlin-Quellen ist die Änderung ohne Standardwert brechend, mit Standardwert nicht; binär ist sie in beiden Fällen brechend, weil Konstruktor und `copy` der Datenklasse eine andere Signatur bekommen. Ein Java-Aufrufer sieht ohne Überladung nur den vollen Konstruktor. Eine Versionsangabe braucht sie nicht. Es gibt kein Release (`git tag` leer), und nach `SPEC-079` hat eine Erstversion keine fiktive Referenz; die Versionsentscheidung nach [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) greift erst ab einer freigegebenen Version. Bis dahin hält der Signaturstand die Änderung sichtbar ([ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) Nr. 4/5): Die DoD verlangt `make port-signaturen-schreiben` und `make port-signaturen-check`, und [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) führt ihn als Fitness Function. Die Doku nennt `afterEqualityForms` in `docs/user/eigenen-adapter-schreiben.md` (DoD); ein eigener Adapter der Lesesicht ist davon nicht betroffen, nur wer selbst eine Änderung bildet. Lücken: N-2. |
| (2) „Pseudonymisiert vor `check`“ gegen `SPEC-235` Nr. 4, [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) „Reihenfolge“, Code | **Reihenfolge ohne Widerspruch.** Die Berechtigung in `SPEC-235` Nr. 4 ist die Entscheidung des Ports nach `SPEC-126`, nicht die Prüfung auf eigene Vorteile. Schema-Prüfung am Klartext, dann Pseudonymisierung, dann Guard verletzt weder `SPEC-235` Nr. 4 noch [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) Nr. 2 noch die Reihenfolge in [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute). Im Code von `ObjectComponent.applyWrite` folgen `writer.validate` (Schema), `checkMutation`, `rightsMutation.check` und `afterObjectWrite` aufeinander. **Eine Pseudonymisierung gibt es in diesem Weg nicht**, und `afterObjectWrite` weist einen neuen pseudonymisierten Wert ab. Heute kann deshalb kein Anwendungsfall vor `check` pseudonymisieren (N-1). `ObjectWriteBack` und `RecalculationRightCheck` setzen nur berechnete Werte und bilden mit Recht keine Formen; `AssignmentGate` bildet keine Objektänderung. |
| (3) Dekorator in `ARC-061`, `ARCH-NEG-11`, `ARCH-NEG-40` a) | **Konsistent bis auf N-3.** `ARC-061`, `ARC-083`, `SPEC-388` Nr. 7 b) und die Ausnahme in `ARCH-NEG-11` sagen dasselbe. `keys(tenantId)` nimmt keine `Transaction` und passt zu „Port ohne `Transaction`“ in `ARCH-NEG-40` a), wie `SystemRolesAtDecision`. „`ARCH-NEG-11` hält das Review“ ist ein ehrlicher Stand. `SPEC-082` führt `-11` unter den Fällen, die `architecture-check` nicht abweist, der Reviewer-Skill führt sie unter „Regel, die kein Gate hält“, und [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) führt die a-check-Zeile als „Soll, nicht gebaut“. Der neue Trigger von [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) nennt den Übergang. |
| (4) `SEC-530` (a) bis (d) gegen `THR-028`, [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) | **Ohne Widerspruch aufbaubar.** (a) entspricht [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Wirkungsbereich und [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) c): Der vorgeschlagene Wert ist unbekannt, das Verbot greift, keine Form nach außen. (b) und (c) entsprechen [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h) und `SPEC-386` Nr. 4 a); am Guard mit gebildeter Änderung sind sie aufbaubar, über den Objektport erst mit dem Writer aus slice-317 (N-1). (d) entspricht `SPEC-388` Nr. 7 b) und `SPEC-385` Nr. 6. `THR-028` ist eine Bedrohung der Art I; (b) und (c) prüfen den Vorteil, den die Minderung in `THR-028` ausdrücklich nennt, die Bindung ist damit gedeckt. Lesart [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) zum Guard: N-7. |
| (5) [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) | **Trägt als Schärfung ohne Supersedes.** Die ADR ist `Proposed`, ein Nachzug ist zulässig (die Hard Rule gilt ab `Accepted`). Nr. 3 schärft [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) (Reihenfolge Nr. 2 unberührt, `ARCH-NEG-11` erhält einen benannten Teil von `ARC-061`), Nr. 4 setzt [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) fort, Nr. 1 schärft [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) Nr. 8. Alternative F trägt einen Trade-off; es sind sechs Alternativen. Die Fitness Function hat vier Zeilen mit Target; der Satz zu `ARCH-NEG-11` nennt den Prüfer. Die Trigger sind messbar, der neue nennt das Ereignis. Rest: N-5, N-7. |
| Lastenheft sticht, Decken-Regel, Historie | `spec/lastenheft.md` ist unverändert. Spezifikation und Sicht nennen im Diff keine ADR, keinen Slice, keine Welle und keinen Commit, auch nicht in der Historie. Die Historienzeile vom 2026-12-18 nennt die geänderten Stellen ohne ADR. Die Sicht trägt `Letzte Änderung` 2026-12-18 und keine Historie. Ein Widerspruch zum Lastenheft besteht nicht (N-7 zur Lesart). Jede neue Zusage hat eine Prüfform: P3v, P7v, `SEC-530`, `PDS-CT-06`, Review für `ARCH-NEG-11`. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel `spec/specification.md`, `spec/architecture.md` im Diff (auch Historie) | geprüft, ohne Befund |
| `spec/lastenheft.md` | nicht geändert, geprüft als Maßstab |
| `PDS-CT-06` gegen die Randformen von `SPEC-388` Nr. 7 b) | geprüft, ohne Befund |
| Umsetzungen von `PolicyReadView` gegen die Dateitabelle | geprüft, ohne Befund |
| `SPEC-388` Nr. 7 b) Ausfallausgang gegen `SPEC-385` Nr. 6, `SPEC-386` Nr. 5, `SPEC-382` | geprüft, ohne Befund außer N-4 |
| Plan §1 gegen §2 DoD (neue Zeilen Doku und Signaturstand) | geprüft, ohne Befund |
| Plan §1 gegen §3 Dateitabelle | Befund N-1 (Erzeuger gegen Ausschluss slice-317) |
| ADR-Index `docs/plan/adr/README.md` | nicht geändert, kein Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Spec verlangt Daten, für die kein Port einen Träger hat (zum zweiten Mal) ·
Dateitabelle hält die Umsetzungen eines erweiterten Ports nicht vollständig (zum zweiten Mal) · Festlegung widerspricht
einer Architekturregel derselben Spezifikation (zum zweiten Mal) · ADR-Wortlaut nach Nachzug nicht nachgezogen (zum
zweiten Mal) · Frist ohne festgelegten Beginn

## Verdikt

**Merge-blockierend:** nein für den Spec-Commit. Es gibt kein HIGH und keinen Widerspruch zu Lastenheft oder ADR. Die
Decken-Regel ist gewahrt, und jede neue Zusage hat eine Prüfform. N-1 betrifft allein die Zeile der Erzeuger in §3:
Ohne Entscheidung müsste der Implementer einen Port für Gleichheitsformen erfinden oder den Writer aus slice-317
vorziehen. Diese Entscheidung gehört vor den Code der Erzeuger, das Übrige von a) und b) kann beginnen. Vier Klassen
kehren aus dem Spec-Review wieder; für N-1, N-2 und N-5 verlangt dieser Bericht die Abdeckung der Klasse, nicht eine
Einzelkorrektur.

**Übergabe:** N-1, N-3, N-4, N-5 und N-7 an den Architect; N-2 an den Implementer; N-6 an den Verifier. Klassen in die
Closure §7. Eine weitere Nachschau gibt es nicht; was offen bleibt, führt ein Folge-Slice oder slice-317.
