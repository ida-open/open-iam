# Review-Report: Merge der Zielbilder Restore und Policy/Provisionierung — 2026-12-17

**Review-Art:** Spec-Review nach [MR-005](../../harness/conventions/MR-005-spec-review.md), beschränkt auf die
inhaltlichen Abgleiche des Merge; das übrige Zielbild beider Seiten ist in `2026-12-17-zielbild-restore-review*.md` und
`2026-12-17-zielbild-policy-prov-review*.md` reviewt und hier nicht Gegenstand.

**Gegenstand:** Zweig `zb-restore`, Merge-Commit `a28a299a5` mit den Eltern `c0a0cbd7a` (Zielbild Restore) und
`2fce734ee` (`main`, Zielbild Policy/Provisionierung), Merge-Basis `ee8e28ce8`. Der Merge liegt bisher nur auf dem
Zweig.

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

- Lastenheft, wörtlich gelesen:
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) bis i),
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) und l),
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d)
- Kombinierter Diff `git show --cc a28a299a5 -- spec/ docs/plan/adr/` ganz; dazu je Datei die von jeder Seite gegenüber
  der Merge-Basis hinzugefügten und entfernten Zeilen gegen das Ergebnis gehalten (Prüfung auf verlorenen Text)
- Spezifikation nach dem Merge: Abschnitte zu Modulen und Verträgen der Bibliothek (Nr. 2 bis Nr. 4), Prüfungen vor
  dem Schreiben, Restore-Sperre je Fachdomäne, Wiederanlaufsperre, Abfrage und Freigabe, Initialisierung Nr. 3 d)
  und f), Ablage und Sperre externer Freigaben, Vertrag `IamRestrictionLedger`, Vertragsfälle der Bibliothek,
  Rückverfolgung der beiden Anforderungen, Historie
- Sicht: Komponentenkanten um `ARC-222`, `ARC-223`, `ARC-523`, `ARC-524`, Ablauf der Initialisierung mit Restore,
  Sequenz `ARC-524`, Zeilen `ARC-005`, `ARC-523`, `ARC-524`
- [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md) und
  [ADR-0121](../plan/adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md), beide `Proposed`
- Slices in `open/`: `slice-534`, `slice-535`, `slice-541` (Abgrenzung der Wiederanlaufsperre zur Bibliothek)
- `AGENTS.md` §3.4, §3.5

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die Naht zwischen der Zustandsmaschine der Bibliothek und der Wiederanlaufsperre hat keinen Vertrag: Nach SPEC-674 Nr. 2 führt `blf-provisioning` Zustände und Prüfungen, und SPEC-674 Nr. 3 kennt keinen Vertrag, über den die Bibliothek `RestartHold` und `retainedHold` liest oder einen Auftrag nach den Entzügen per Compare-and-Set nach `HELD` stellt. SPEC-677 Nr. 2 beendet einen Versuch bei der ersten Abweisung ohne Schreibaufruf, die gleichgesetzte Prüfung nach SPEC-988 Nr. 4 b) sendet dagegen erst die Entzüge. SPEC-988 und die Sequenz zu `ARC-524` verorten die Bearbeitung beim Worker von `ARC-005`, und keine Kante verbindet `ARC-524` mit `ARC-222`. Damit muss der Bau-Slice raten. `slice-535` schließt die Bibliothek aus, `slice-541` die Wiederanlaufsperre. Fehlerbild: Baut `slice-541` die Prüfung f) als Vorprüfung, geht ein gemischter Auftrag ohne seinen Entzug nach `HELD`. Liest sie die Sperre nach SPEC-680 Nr. 2, findet sie für `iam` keine `ProvisioningRestoreLock` und lässt jeden erlaubenden Auftrag durch. Beides bricht [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g). | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g), [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) | `spec/specification.md` · „die Prüfung nach SPEC-677 Nr. 2 f) ist die nach SPEC-988 Nr. 4 samt `retainedHold`“ | nein — kein Gate; `LC-E2E-017` und `PRV-CT-08` gegen `open-iam-provisioning` würden es erst nach dem Bau zeigen | Handlung ohne Port an der Naht zweier Zielbilder |
| F-2 | MEDIUM | Die neue Lesart ist nicht die nächstliegende. [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) nennt eine Zuordnung nach [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d). Nach dem letzten Satz dort trägt jede wiederhergestellte Zuordnung vor der Auflösung der Sperre keine Änderung, die ein Recht herstellt. „Grundlage“ ist in j) das, was die Sperre eines Auftrags aufhebt. Die Lesart verengt den Satz auf Zuordnungen, deren Ende das Protokoll führt, und bezieht ihn auf die Personen der Freigebenden. Am Verhalten ändert das nichts, weil SPEC-680 Nr. 4 und SPEC-988 jeden erlaubenden Auftrag ohne Ausnahme bis zur Freigabe halten. Es bleiben zwei Lesarten desselben Satzes. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l), [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d) | `spec/specification.md` · „ist eine, deren Ende das Protokoll führt; sie ist damit entfernt“ | nein | Lesart verengt den Wortlaut der Anforderung |
| F-3 | LOW | [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md) Nr. 3 verweist für Restore-Sperre und Erweiterung von `open-iam-api` auf [ADR-0121](../plan/adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md). Ihr `Bezug:` nennt weder [ADR-0121](../plan/adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) noch [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore). | Maintainability | `docs/plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md` · „ihre Erweiterung von `open-iam-api` um `HELD`“ | nein | Verweis im Text ohne Kopf-Bezug |
| F-4 | LOW | SPEC-680 Nr. 1 und die Kante `INI → ARC-222` der Sicht sagen „für jede Fachdomäne“ bzw. „Restore-Sperre je Fachdomäne“ ohne die Ausnahme `iam`. Allein SPEC-680 Nr. 4 und SPEC-428 Nr. 3 d) nennen sie; Nr. 4 hebt Nr. 1 ausdrücklich auf. | Maintainability | `spec/specification.md` · „setzt `applyRestore` (SPEC-428 Nr. 3 d)) für jede Fachdomäne und jeden Mandanten“; `spec/architecture.md` · `INI -->\|"Restore-Sperre je Fachdomäne"\| PLB` | nein | Ausnahme nur an einer von drei Stellen |
| F-5 | INFO | Abgleich 5 braucht in [ADR-0121](../plan/adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) Nr. 3 und SPEC-655 keine Änderung, und der Merge ändert dort nichts. Die Reihenfolge Löschprotokoll, Einschränkungsprotokoll, Vermerke mit `applyArchivedMarks` von `blf-decision` unter den Vermerken steht widerspruchsfrei in SPEC-428 Nr. 3 f), SPEC-984 Nr. 1 und SPEC-655 Nr. 2. | — | `spec/specification.md` · „Mit `blf-decision` wendet der Schritt unter den Vermerken die nach SPEC-655 Nr. 1 an“ | nein | — |
| F-6 | INFO | Außerhalb des Merge, Gebiet Policy/Provisionierung: `ARC-005` führt die Zustandsmaschine weiter in `open-iam-provisioning`, SPEC-674 Nr. 2 und SPEC-119 Nr. 3 legen sie in `blf-provisioning`. Das verschärft F-1. Die Zeile zu [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) in SPEC-280 nennt SPEC-988 und SPEC-989 nicht; erreichbar sind sie nur über SPEC-680 Nr. 4. | — | `spec/architecture.md` · „Soll-/Ist-Abgleich, Connector-Steuerung und Zustandsmaschine; IAM-Modul `open-iam-provisioning`“ | nein | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Abgleich 1, Reste der Doppelregel: `grep` nach `ProvisioningRestoreLock`, `RESTORE_RELEASE`, `RestrictionLedger` in `spec/` und `docs/plan/adr/`, jede Fundstelle gelesen | geprüft, ohne Befund außer F-1 und F-4. Jede Nennung gilt der Bibliothek oder grenzt `iam` aus: SPEC-674 Nr. 3 c), Nr. 4 c), SPEC-680 Nr. 1 bis Nr. 4, `ARC-223`, [ADR-0121](../plan/adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) Nr. 6. Die Ausnahme über `RestrictionLedger.confirmed` entfällt für `iam` auch strukturell, weil `iam` den Vertrag nicht umsetzt und daher `false` gilt. |
| Abgleich 1 gegen [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) bis i) und [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j)/l) | geprüft, ohne Befund außer F-1. Jeder erlaubende Auftrag ist gehalten, Entzüge laufen sofort, Freigabe allein über `releaseHeld` mit Selbstausschluss, Abfrage nach i). Das Entfernen ohne Eigentumsnachweis bleibt für `iam` abgewiesen, weil SPEC-677 Nr. 2 e) vor f) prüft und Nr. 4 allein f) ersetzt. |
| Prüfform der Festlegungen für `iam` (`ProvisioningRestorePort` und `RESTORE_RELEASE` mit `ACCESS_DENIED`) | geprüft, ohne Befund. `PRV-CT-27` prüft „jede andere Operation nur mit der Aktion nach SPEC-674 Nr. 4 c)“, und 4 c) setzt `RESTORE_RELEASE` auf `DENY` mit `ACCESS_DENIED`. |
| Abgleich 2, Zustand `HELD` in SPEC-119 Nr. 3, SPEC-674 (`OrderState`), SPEC-677 Nr. 1, SPEC-680, SPEC-988 Nr. 5 | geprüft, ohne Befund; kein „*zurückgehalten*“ als Zustandsname übrig |
| Abgleich 3, [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md) Nr. 3 und Fitness Function | geprüft, ohne Befund außer F-3. Die Änderung ist zulässig, weil [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md) `Proposed` ist (AGENTS.md §3.5 gilt erst ab `Accepted`). Sie ist auch sachlich richtig: Die Bibliothek ändert den Signaturstand von `open-iam-api` nicht, `HELD`, `listHeld` und `releaseHeld` ändern ihn, so auch SPEC-674 Nr. 4 und [ADR-0121](../plan/adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) Nr. 6. |
| Abgleich 4, Umbenennung `IamRestrictionLedger` in SPEC-983 Nr. 1, `ARC-523`, [ADR-0121](../plan/adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) Nr. 2 und Fitness Function, `slice-534` | geprüft, ohne Befund |
| Abgleich 6, geschlossene Listen: Aktionen und Objektbezüge in SPEC-123, SPEC-382 h), Satz vor der Tabelle und Zeilen `provisioning.order.read-held`/`release-held` in SPEC-383, Tabelle in SPEC-348 Nr. 1 | geprüft, ohne Befund; beide Seiten vollständig, „noch nicht festgelegt“ beider Seiten durch die Festlegung der jeweils anderen ersetzt |
| Abgleich 7, Lesart in SPEC-989 Nr. 3 b) | F-2 |
| Verlorener Text: jede von einer Seite gegenüber der Merge-Basis hinzugefügte Zeile in `spec/specification.md`, `spec/architecture.md`, `spec/lastenheft.md`, [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md), [ADR-0121](../plan/adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) gegen das Ergebnis; jede von einer Seite entfernte Zeile auf Wiederkehr | geprüft, ohne Befund. Jede fehlende Zeile ist eine der gelesenen Auflösungen (Umbruch, Umbenennung oder bewusste Ersetzung von „noch nicht festgelegt“), keine geht ohne Ersatz verloren. Wieder auftauchende Zeilen sind die Fassung von `main` im Satz vor der Tabelle in SPEC-383. Das Lastenheft ist unverändert. |
| Decken-Regel: hinzugefügte Zeilen in `spec/` gegenüber beiden Eltern auf ADR-, Slice-, Wellen-Kennung und Commit-Hash | geprüft, ohne Befund |
| Kanten der Sicht: Komponentenkanten, Zeilen der Schichtentabelle zu `ARC-523` und `ARC-524`, Ablauf der Initialisierung | geprüft, ohne Befund außer F-1 (fehlende Verbindung `ARC-524` zu `ARC-222`) und F-4; keine Kante zu einer ADR oder einem Slice |
| Historie der Spezifikation, Zeile des Merge | geprüft, ohne Befund |

## Summary

Verdikt: **blockiert durch F-1.** Fünf der sieben Abgleiche sind widerspruchsfrei. Es gibt keinen Rest der alten
Doppelregel, keinen verlorenen Text und keinen Bruch der Decken-Regel; die Änderung an
[ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md) ist zulässig und richtig.
Offen ist, wie die Bibliothek für `iam` die Wiederanlaufsperre ausführt: Die Regel ist eine, aber zwischen
Zustandsmaschine und Sperre fehlt der Vertrag, und `slice-535` wie `slice-541` schließen die Naht aus. F-2 bis F-6
blockieren nicht.
