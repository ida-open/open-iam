# Review-Report: slice-202, Teilstand — 2026-12-07

**Review-Art:** Code.

**Gegenstand:** `slice-202`, Quellstand `7696f55d`, Diff `0ccac15b..7696f55d`.
Der Vorgänger `0ccac15b` liegt auf `main`.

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

- `slice-202` §1 und §3, [AGENTS.md](../../AGENTS.md).
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
  [LH-FA-41](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen) und
  [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte).
- [SPEC-299, SPEC-300, SPEC-314, SPEC-315, SPEC-424, SPEC-465 und SPEC-531](../../spec/specification.md).
- [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) Nr. 1–3 und
  [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Audit-Prüfung lässt eine Rolle oder ein Angebot ohne Felder der vorgeschlagenen Definition bestehen. Bei fehlenden `before`- und `after`-Sichten bleibt die verwendete Feldliste leer, und die Negativliste erkennt weder den Ausfall noch fremde, nicht ausdrücklich aufgelistete Felder. | [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), SPEC-314 Nr. 4 c) | [CatalogEvidenceScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/CatalogEvidenceScenarios.kt) · `listOfNotNull(governance.before, governance.after)` | nein, der Katalog deckt fehlendes Audit und einen falschen Gegenstand ab | Audit-Orakel ohne Pflichtfeldnachweis |
| F-2 | MEDIUM | Der Vergleich zwischen fremdem und unbekanntem Zugriff in Mandant B verlangt nur denselben Fehlercode. Ein Adapter kann bei der fremden Kennung zusätzlich ihre Existenz im Fehlertext nennen und den Test bestehen. | [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), SPEC-300 Nr. 6 | [AccessGrantContract.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/AccessGrantContract.kt) · `expectCode(unknown.code, "fremder Zugriff verhält sich wie unbekannt")` | nein, `FOREIGN_GRANT_REVEALED` liefert einen anderen Code | Fehlergleichheit blendet Fehlertext aus |
| F-3 | MEDIUM | Bei einer Erlaubnis an der falschen Quelle, Art oder dem falschen Ziel liest der Fall nach `ACCESS_DENIED` nur den Grant-Datensatz. Ein Adapter kann die Relation oder die Outbox bereits ändern, den Datensatz unverändert lassen und diesen Fall bestehen. | [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte), SPEC-424 Nr. 4 a), SPEC-299 Nr. 2 c) | [AccessGrantContract.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/AccessGrantContract.kt) · `mit einem abweichenden Relationsfeld` und `run.record(grant) == before` | nein, die Gegenproben der drei Koordinaten lassen die abgewiesene Operation erfolgreich zurückkehren | Abweisungsorakel beobachtet nur einen Teilzustand |
| F-4 | MEDIUM | Die Event-Prüfung setzt die erwartete `correlationId` aus demselben Umschlag zusammen, den sie prüft. Ein Änderungsereignis mit einer beliebigen fremden Korrelations-ID besteht dadurch auch nach einem Port-Aufruf mit bekannter ID. | SPEC-465 Nr. 1, SPEC-299 Nr. 2 c) | [AccessObservations.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/AccessObservations.kt) · `"correlationId" to body["correlationId"]` | nein, die Outbox-Gegenprobe ändert den Mandanten des Umschlags | Event-Orakel übernimmt Sollwert aus Istwert |
| F-5 | MEDIUM | Beide Zeitsteuerungsfälle führen den ersten wirksamen Beginn und das erste wirksame Ende exakt zum Fälligkeitszeitpunkt aus. Ein Worker, der Übergänge nur bei zeitlicher Gleichheit verarbeitet, besteht die Fälle und verliert nach einem ausgelassenen Lauf alle inzwischen fälligen Übergänge. | [LH-FA-41](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen), SPEC-315 Nr. 4 | [AccessDueScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/AccessDueScenarios.kt) · `fixture.setNow(expiry.plusSeconds(1))` nach verarbeitetem Ende | nein, die Grenzproben prüfen zu frühe oder zu späte Wirkung an der Grenze | Fälligkeit am Rand ohne Nachholprobe |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `GRT-SC-03` · Bindung der Erlaubnis | Geprüft, ohne weiteren Befund. Drei Kontrollen ändern je eine Koordinate. Die Positivkontrolle verwendet die exakte Relation bei fehlender `relation.delete` im Kontext. |
| `GRT-SC-02` · Mandant und Datenwirkung | Geprüft, ohne weiteren Befund. Mandant B enthält einen eigenen Zugriff. Der Aufrufer trägt keine Identitätsbehauptung aus A. Der Fall prüft Zustände und Relationen auf beiden Seiten sowie die Outbox in A und B nach den fremden Aufrufen. |
| `ASG-SC-08` und `GRT-SC-06` · Beginn, Ende und Reihenfolge | Geprüft, ohne weiteren Befund. Die Fälle beobachten getrennt Zustand, physische Relation, Version, Endgrund und Effektprotokolle. Sie unterscheiden die Uhrverstellung vom Aufruf des Hintergrundarbeitsports und vergleichen die Reihenfolge der Audit-Einträge. |
| Aufbauten, Fixture und Aufrufwege | Geprüft, ohne Befund im Teilstand. Jeder Worker-Aufruf kommt vom `IamBackgroundWorkPort` desselben Aufbaus. Die Uhr und die Ressourcenerlaubnis nutzen vorhandene Teil-Interfaces. |
| Noch offene Lieferung | Der Rollen-Neuberechnungsauftrag und `ROLE_RECALCULATION` bleiben für die angekündigte Entscheidung zur Lesesicht offen. Die fehlenden exakten Fehlercodes und die im Bericht gesetzten Teil-Vermerke bleiben als Grenzen des Teilstands sichtbar. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Audit-Orakel ohne Pflichtfeldnachweis · Fehlergleichheit blendet Fehlertext aus ·
Abweisungsorakel beobachtet nur einen Teilzustand · Event-Orakel übernimmt Sollwert aus Istwert ·
Fälligkeit am Rand ohne Nachholprobe.

## Verdikt

**Merge-blockierend:** ja, aufgrund der Befunde an den bereits gelieferten Vertragsfällen. Die angekündigte
Entscheidung zur Lesesicht des Rollen-Neuberechnungsauftrags ist getrennt von diesen Befunden offen.

**Übergabe:** Lokal an den Implementer per Review-Report. Der Review war statisch. Gate-Ausführung und Verifikation
sind getrennte Nachweise.
