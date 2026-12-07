# Review-Report: slice-176, vorläufiger Code-Review — 2026-12-07

**Review-Art:** Code.

**Gegenstand:** `slice-176`, Diff `cc8373c4..d1a17f06`, Stand `d1a17f06be403da202c337fc5ee5a8ab6793857a`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

- `slice-176` §1 und §3, Spec-Nachschau zu `d4df5e9a`, [AGENTS.md](../../AGENTS.md).
- [SPEC-081, SPEC-239, SPEC-299, SPEC-411, SPEC-441 und SPEC-484](../../spec/specification.md).
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute).
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die neue Rückstellprobe stellt den Ablauf zuerst mit `read` fest. `PSEUDO-E2E-006.3` liest nach einer abgelaufenen Entscheidung oder Ausführung noch bei abgelaufener Uhr und kann den Übergang selbst auslösen. Eine Umsetzung, bei der `decide` oder `execute` die Fristverletzung korrekt meldet, `EXPIRED` aber erst beim Lesen festhält, besteht und kann die Freigabe bei einer zuvor zurückgestellten Uhr wieder verwenden. | [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), `SPEC-239` Nr. 3 g) und 4, `slice-176` G-166-2 | `ReidentificationScenarios.kt` · `observedExpiryStaysFinal`, `expiredAfterRejection` | ja — `make contract-test` mit autorisierter Fristabweisung und zurückgestellter Uhr vor dem ersten `read`; Mutation, die `EXPIRED` allein in `read` festhält | Terminaler Fristablauf nur über einen von mehreren Pfaden geprüft |
| F-2 | LOW | Die Entwickleranleitung beschreibt alle abgewiesenen Aufrufe als Aufrufe ohne Fristfeststellung. Die Fallgrenze gilt für die dem Fristtest vorgelagerten Abweisungen. | AGENTS.md §3.7, `SPEC-239` Nr. 4 | [`docs/developer/bauen-und-testen.md`](../developer/bauen-und-testen.md) · „abgewiesene Aufrufe den Ablauf nicht feststellen“ | nein — Text gegen Vertragsfall und Spezifikation lesbar | Betriebsdoku verallgemeinert die Prüfgrenze |
| F-3 | LOW | Die Sensorzeile behauptet mit „Adapterfehler: Exit 2“ eine einheitliche Behandlung. Der Fallablauf wertet gewöhnliche Adapterausnahmen als `FAIL` und ausgewiesene Nichtverfügbarkeit als `ERROR` aus. | AGENTS.md §4, `SPEC-081` und `SPEC-299` Nr. 2 c) | [`harness/README.md`](../../harness/README.md) · „Adapterfehler: Exit 2“; `ContractCases.kt` · `isUnreachable(failure)` | ja — `make contract-test` unterscheidet Fehlerklassen | Sensorbeschreibung verwischt FAIL und ERROR |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Archivordnung und Cursor | Die Doubles vergleichen UTF-8-Bytes vorzeichenlos und vergleichen denselben fachlichen Schlüssel nach einem Cursor. `DMA-CT-01` unterscheidet UTF-16, signierte Bytes und Normalisierung mit gültigen Unicode-Werten. Einzelseiten führen auch über `CLEAR`/`SET` und zwei Payload-Digests mit unabhängig nachgerechneter Reihenfolge. `DLA-CT-01` deckt den leeren Schlüssel und UUID-Text bei Zeitgleichstand ab. |
| Berechtigung vor Frist | `.23` deckt abgewiesenes `read`, `APPROVE`, `REJECT` und `execute` am Fristende ab. Die Ausführungsfälle unterscheiden fehlende Berechtigung, fehlendes Leserecht und einen anderen Anfordernden. Nach zurückgestellter Uhr vergleichen sie den vollständigen Grant. Die Gegenproben verändern den Fristzustand vor der jeweiligen Prüfung und sind der dafür zuständigen Fixture-Kennung zugeordnet. |
| Scope und Audit | Die produktiven Änderungen sind KDoc an drei Ports. Die Audit-Phasen und die Zählregel stehen weiterhin in `SPEC-239` Nr. 5. Der bestehende Teil-Vermerk der Rückführungsfälle benennt Audit-Ereignisse und Scanner als außerhalb der beobachteten Port-Ausgabe. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Terminaler Fristablauf nur über einen von mehreren Pfaden geprüft ·
Betriebsdoku verallgemeinert die Prüfgrenze · Sensorbeschreibung verwischt FAIL und ERROR.

## Verdikt

**Merge-blockierend:** ja. F-1 betrifft den dauerhaft beobachtbaren Fristablauf nach einer autorisierten Operation.

**Übergabe:** Lokal an den Implementer per Review-Report. Die statische Prüfung gilt für den vorläufigen Quellstand.
