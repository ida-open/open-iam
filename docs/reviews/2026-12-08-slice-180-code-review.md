# Review-Report: slice-180 — 2026-12-08

**Review-Art:** Code-Review gegen Plan, Spezifikation und Konventionen.

**Gegenstand:** `slice-180`, `814cd93f..20ddcbea`, mit dem vorstehenden Plan in `7d5a4478`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- `slice-180` §§1–3 und §8, `slice-170` §3, `slice-181` §1 und `slice-180` Spec-Review zu G-8/G-9.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).
- `SPEC-126`, `SPEC-128`, `SPEC-253` Nr. 2, `SPEC-383` Nr. 3, `SPEC-440`, `SPEC-441` Nr. 4,
  `SPEC-299` Nr. 7, `ARC-002` und `ARC-082`.
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md), `AGENTS.md` §§3 und 6.
- Erstreviews von `slice-170` (Portformen und Trägerschaft), `slice-163` (fehlerneutrale Isolation) und
  `slice-218` (Prüfreihenfolge der Objektbefehle).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Das Testdouble fragt beim ausdrücklichen Entfernen die Relationserlaubnis vor der Lesbarkeit des Ziels. OCP-SC-05 und OCP-SC-09 erkennen deshalb keinen Adapter, der bei einer lokalisierbaren Relation mit unlesbarem Ziel und gleichzeitig fehlendem `relation.delete` schon `ACCESS_DENIED` statt `RELATION_INVALID` meldet. | `SPEC-383` Nr. 3, `SPEC-440` Nr. 5 e), G-5 im Slice-Plan | `MemoryObjectCommands.kt` · `requireRelationDeleteRight` und `doDeleteRelation`; `ObjectWriteScenarios.kt` · `refusesRemovingRelationToHiddenTarget`; `ObjectRelationWriteScenarios.kt` · `refusesToDeleteANonReadableTarget` | ja · kombinierte Abweisung am unlesbaren Ziel unter weiter erlaubtem Objekt-Update bzw. lesbarer Quelle | Fehlende Kombinationsprobe der Schutzreihenfolge |
| F-2 | MEDIUM | OCP-SC-05 vergleicht den vollständigen Fehlertext verschiedener Anfragekennungen. Ein Adapter, dessen Meldung immer allein die mitgeschickte Kennung wiedergibt, fällt durch, obwohl seine Antwort die Existenz der Kennung in anderer Quelle oder anderem Mandanten verdeckt. | `SPEC-126` „Existenzaussagen“ und „Mandantengrenze“, `SPEC-128`, `SPEC-440` Nr. 2 c) und Nr. 4 e) | `ObjectWriteScenarios.kt` · `refusesUnknownRemovals` und `errors.distinct().size == 1` | ja · Meldung mit konstantem Text und jeweiliger Anfragekennung, in allen drei Zuständen unabhängig von der Existenz geliefert | Orakel enger als die Spezifikation |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| G-1 · Quell- und Zieltyp | Getrennte Aufrufe mit vorhandenen lesbaren Objekten, jeweils nur ein Ende falsch. Beide Ursachen verlangen `RELATION_INVALID` und unveränderte Relationsmengen. Der Fall zur fehlenden Quelle bleibt getrennt. |
| G-2 und G-3 · Abfrage, Berechtigung und Seite | `OQP-SC-04` und `OQP-SC-06` trennen lexikalische Form, Berechtigung, Deklaration und Seiteneingaben mit Kombinationen und Gegenkontrollen. Die 40-Zeichen-Grenze folgt `SPEC-262`. Bei beiden Suchrichtungen stehen gefilterte Einträge vor bzw. hinter sichtbaren Treffern. `limit` und Cursor werden getrennt beobachtet. |
| G-4 und G-5 · Neutralität und ausdrückliche Relationsänderungen | Code und Seiteneffekte bei fehlender, fremder und nicht zur Quelle gehörender Kennung werden beobachtet. Die Grenzen betreffen ausschließlich die Textinvarianz in F-2 und die konkurrierende Abweisung in F-1. Die ressourcengenaue Frage nach Quelle, Art und Ziel verbleibt beim produktiven Autorisierungspfad. |
| G-5 und G-6 · Automatische Objektlöschung | Die Löschung hat nur Objekt-Lese- und Löschrecht an der Quelle. Die ausgehende Relation wird trotzdem entfernt. Die getrennte Ergebnisprobe prüft eine leere `relations`-Liste. Der Teil-Vermerk zu nicht vorbereitbarer Regelauswertung in `decisions` bleibt an `wave-004-kern` gebunden. |
| G-7 · Vertragssicht | Kataloge und Adapterdoku nennen `object-command` sowie `object-query` mit unveränderten Kennungen und folgen `SPEC-299` Nr. 7. |
| G-8 und G-9 · Speicher, Fremdschlüssel und Startposition | `PERS-CT-04` isoliert die ausgehende Relation und die fehlende Quelle. Nach der Abweisung stehen der betroffene Objektstand, seine Historie und die Relation fest. Der Relationsspeicher prüft nach unbelegtem `after` separat je Leserichtung. Die produktiven Speicheradapter sind in diesem Diff unverändert. |
| Hard Rules und API | Keine neue oder geänderte öffentliche Signatur, keine Suppression oder Gate-Lockerung. Die KDoc folgt den beobachteten Portformen. `git diff --check 814cd93f HEAD` endet mit Exit 0. Der R3-Diff kapselt lediglich die bestehenden Gegenproben im Testdouble. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fehlende Kombinationsprobe der Schutzreihenfolge · Orakel enger als die Spezifikation.

## Verdikt

**Merge-blockierend:** ja. F-1 und F-2 betreffen zugesagte Orakel der Objekt-Verträge.

**Übergabe:** Statischer Review am festen Stand. F-1 und F-2 gehen an den Implementer.
Der laufende JVM-Vertragslauf auf dem Vorgänger und die vollständige Gate- und DoD-Verifikation sind getrennte Belege.
