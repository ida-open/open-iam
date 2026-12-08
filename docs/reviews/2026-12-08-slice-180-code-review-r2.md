# Review-Report: slice-180, Nachschau — 2026-12-08

**Review-Art:** Code-Nachschau gegen Slice-Plan, Spezifikation und Repository-Konventionen.

**Gegenstand:** `slice-180`, `20ddcbea..d749cc7f`, mit Vor-Code-Plan `5955d6a9`. Nachschau zu F-1 und F-2.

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

- `slice-180` §3 und [Erstreview](2026-12-08-slice-180-code-review.md), F-1 und F-2.
- `SPEC-126` „Existenzaussagen“ und „Mandantengrenze“, `SPEC-128`, `SPEC-383` Nr. 3,
  `SPEC-440` Nr. 2 c), f), Nr. 4 e) und Nr. 5 e), `ARC-002` und `ARC-082`.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) und `AGENTS.md` §3 und §4.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| — | — | Keine offenen Befunde. | — | — | — | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-testing` · Ziel-Lesbarkeit und Löschrecht | F-1 behoben. `OCP-SC-05` und `OCP-SC-09` verwenden je eine vorhandene Relation, deren Quelle lesbar ist. Beim eingebetteten Entfernen bleibt das Objekt-Änderungsrecht gesetzt. Beide Fälle verlangen `RELATION_INVALID` bei verborgenem Ziel mit und ohne Löschrecht und `ACCESS_DENIED` bei sichtbarem Ziel ohne Löschrecht. Beide lesen den unveränderten Relationsbestand, der eingebettete Fall zusätzlich die Quellversion. |
| `blf-testing` · isolierte Reihenfolgemutanten | Jeder neue Vorrangmutant verschiebt das Löschrecht allein beim eigenen expliziten Löschpfad. Die Gegenproben mit gänzlich unbekannter Relation behalten den Zugriffsvorrang. Der Katalog ergänzt die Gegenprobe für gänzlich ausgelassenes Löschrecht um `.05`. |
| `blf-testing` · Fehlertext bei verdeckter Existenz | F-2 behoben. Die Form und der Fehlercode werden je Abweisung geprüft. Aus dem Fehlertext wird allein das Literal der jeweils mitgeschickten Relationskennung ersetzt. Der konforme Aufbau kann die Anfragekennung wiedergeben. Der Mutant hängt nur bei einer anderen tatsächlichen Quelle deren Kennung an, die der Textvergleich weiter erfasst. |
| Doku, Plan und Hard Rules | Beide Unterlagen beschreiben die sichtbaren Kombinationen und die Textprüfung. Die automatische Objektlöschung erhält keinen neuen Relationsrechtepfad. Schnittstellen und Fallkennungen sind unverändert. Keine Inline-Suppression, Gate-Lockerung oder Stempeländerung im Diff. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. F-1 und F-2 des Erstreviews sind behoben.

**Übergabe:** `git diff --check 20ddcbea d749cc7f` endete mit Exit 0. Die Nachschau erfolgte statisch.
Die JVM-Matrix belegt die erwarteten Mutantenmengen im gebündelten Gate.
