# Review-Report: slice-416, Nachschau — 2026-12-14

**Review-Art:** Unabhängige Nachschau von Code, Spezifikation und Plan gegen die sechs Review-Befunde.

**Gegenstand:** `slice-416`, Nacharbeits-Diff `543109d17..a5063b3927b936ebcfa860fe9ad022399c8f5164`.
Der fachliche Gesamtdiff beginnt bei `feb527fe6`. `9cb3de14b` übernimmt drei offene Pläne aus dem Hauptzweig.
Die Nachschau des Test- und Spec-Stands auf `52da825f2` schließt die Planpräzisierung `a5063b392` ein.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** GPT-6 (Codex, unabhängiger Reviewer) · **Datum:** 2026-12-14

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

- Ursprünglicher Review-Bericht `2026-12-14-slice-416-review.md` (`202b5eedf`, geprüfter Stand `543109d17`),
  §1 und §3 von `slice-416` und die Produktträger `slice-460`, `slice-461` und `slice-462`.
- `2b1bca051` für Plan und Spec, `4eabb71b2`, `9e914dd16` und `c087f87ef` für Fälle und Orakel,
  `591d03ce4` und `bf17bc568` für die erneuerten Unit-Belege, `ebac2eed9` für die drei Integrationsstempel
  und `52da825f2` für die Umzugsbilanz. `a5063b392` ändert ausschließlich den Plantext.
- Lastenheft [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [LH-FA-47](../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) und
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen).
  Sicht `ARC-002`, `ARC-061`, `ARC-071`, `ARC-084` und `ARC-091` bis `ARC-093`.
- [ADR-0049](../plan/adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) Nr. 1,
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5 und 6 und
  [ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0040](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md) und
  [ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md).
  `AGENTS.md` §3, Welle 011 §5 und die Befundklassen aus `slice-321`, `slice-333`, `slice-345`, `slice-407`
  und `slice-413`.
- Gelesene Laufbelege `review-gegenproben/resultate.tsv` samt Patch und JUnit-Ausgabe, `review-integration.log`,
  `review-vollgate-final.log` und der Inhalt von `gates-passed.head` im Implementer-Arbeitsbaum. Die neun
  Gegenproben haben den gemeinsamen Stand `c087f87ef`. Danach änderten sich Stempel und Umzugsbilanz.

---

## Findings

Das Schema folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Die Wurzel-Passagen nennen eine Fachlesephase und schreiben der Objektport-Probe die IAM-Zählerwirkung zu. Der Objektportfall beobachtet den Teilnehmerzeugen vor dem Einfügen. Der echte Zähler, das isolierte Lösch-Replay, die konkrete Endpunktsperre, die geänderte Quellenkonfiguration und die aus einem Anfrageport gelieferten Beiträge haben jeweils getrennte Prüforte. | Welle 011 §5 Nr. 2 und 3, `AGENTS.md` §3.7 und `slice-416` §3 | `slice-416` · „G3 und tatsächliche Phase“ · „das erste fachliche Lesen danach“ · „Quellenwechsel unter demselben Zähler“ · „bindet wahlweise Governance“ | nein, Vergleich der Aussage mit Aufruf und Orakel | Nachweis reicht über den beobachteten Prüfpfad hinaus |
| N-2 | INFO | Im getrennten Lauf mit einem zusätzlichen leeren Callback blieb der neue Objektportfall grün. Der vorhandene ältere `createRelation`-Fall verlangt die exakte Phasenliste und wurde in beiden JDK-Läufen rot. `slice-437` führt die Datei in §3, den Altfall aus `slice-321` nennt dessen Begrenzung auf die Fälle aus `slice-334` bisher nicht. | `SPEC-440` Nr. 2 e), Welle 011 §5 Nr. 2 | `ObjectMutationCommandRightsTest.kt` · „eine bestehende Relation anzulegen prüft nicht“ · `assertEquals(opening + listOf("Lesen", "MutationGuard"), phases)` | ja, getrennte JUnit-Ausgaben des Nachlaufs F-5 | Fall schreibt Ist fest, wo die Spezifikation schweigt |

`a5063b392` schließt N-1 in §1, §2, §3, §4 und §6. Der Plan verankert die Wurzelspur bis zum Einfügen,
Zählerschreibung und Referenzkomposition an ihren einzelnen Fällen. Für den Relations-No-op trennt er den
beobachteten Endpunkthook von den beiden IAM-Proben für Sperrart und unveränderte Zähler. Der Lösch-Replay
steht beim isolierten Testskript. Die zweite Quellenabfrage liest die geänderte Konfiguration derselben Quelle
unter erhöhter Revision des Mandanten. Der Anfrageport liefert die offenen Beiträge als Testeingang.
N-2 bleibt als Bestandsbefund mit `slice-437` als Träger der Einordnung der Phasenlisten.

### Ausgang der sechs Befunde

| ID | Ausgang im geprüften Stand | Beleg |
|---|---|---|
| F-1 | Behoben. Die fünf Tags und die Planbelege nach N-1 entsprechen ihren Trägern. | Die generische Wurzel trägt `SPEC-440` Nr. 5 a), c) und d), der Relations-No-op Nr. 2 d) und e). Der isolierte Lösch-Replay trägt `SPEC-362` Nr. 4 und `SPEC-441` Nr. 2 a), das vorgegebene leere Teilnehmerdelta `SPEC-341` Nr. 1 c). Die Vergleichsport-Probe trägt Abbruch und wertfreie Fehlerantwort nach `SPEC-235` Nr. 4 und 5. Die getaggten IAM-Wächter- und Zählerfälle beobachten die jeweils gebundenen Operationen. Die Produktträger 460 bis 462 bleiben in §3 benannt. |
| F-2 | Behoben. | Der neue Satz in `SPEC-341` Nr. 1 c) adressiert `IdentityMutationParticipant.rejected`. Die implementierte Scope-Prüfung steht vor der Unterscheidung des Typs und vor der frühesten Entwurfsrückgabe. [ADR-0049](../plan/adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) Nr. 1 beschreibt den generischen Teilnehmervertrag. Die Eingangsgrenze präzisiert die Mandantentrennung und verwendet den Fehlertyp aus `SPEC-441` Nr. 2 g). Die Änderung an der Historienzeile trägt dieselbe Reichweite. Die getrennte Probe ohne Eingangskontrolle meldet die erwartete fehlende `ScopeViolation` am benannten Fall. |
| F-3 | Behoben. | `SPEC-341` Nr. 3 b) bindet die Felder an den bekannten Audit-Anlass. Der korrigierte Fall lässt eine abwesende `relationTypeId` für bekannte Relationen und einen zum Objektbezug passenden optionalen `unitId` für `org_unit` zu. Beide getrennten Läufe sind grün. Die Probe mit Relationsfeld an einer Einheit endet an der Feldprüfung des Audit-Entwurfs rot. |
| F-4 | Behoben. | Je defektem Owner-Zustand gibt es einen eigenen Mandanten, eigenen Rollenbestand und eigenen Identity-Datensatz. Der gezielte Versuch, leere Owner nur in `rolesOf` zu übergehen, fällt am `rolesOf`-Orakel. Die vorangehende Prüfung für `ownersOf` ist in diesem Lauf weiterhin wirksam. |
| F-5 | Behoben im geänderten Objektportfall. | Das Orakel vergleicht die Endpunkte als Menge vor dem ersten Relationslesen und hält den bestehenden Speicherstand. Eine vertauschte Liste bleibt grün. Beim zusätzlichen leeren Callback bleibt der Zielfall grün. Der gesamte Mutationslauf scheitert an N-2. Ein fälschlich als wirksam gemeldetes Delta macht den Zielfall rot. |
| F-6 | Behoben. | Name und Tag nennen die neu hinzukommende Relation einer bereits ausgetretenen Identität. Der Aufbau setzt `DISABLED/LEFT` vor dem Delta. Die gezielt als verwaltet behandelte Probe-Relation lässt den erwarteten Ruheeintrag fehlen. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/specification.md` | Technische Reichweite, Lastenheftbezug, Portzuständigkeit und Historienzeile von `2b1bca051` geprüft, ohne Befund. |
| `blf/testing/blf-testing/src/test/` | Gebundene Objektkomponente, synthetischer Teilnehmerzeuge, No-op und Ausfall des Vergleichsports gegen Kriterien und Tags geprüft, ohne Befund. |
| `iam/application/open-iam-identity/src/test/` | Bindung der Teilnehmer- und Wächterfälle, Tenant-Ausgänge, Auditfelder, Zustand beim Ruhefall und die Umbenennung samt Zuordnung geprüft, ohne Befund. |
| `iam/application/open-iam-access/src/test/` | Getrennte Owner-Zustände und Orakel am gelieferten Rollen- bzw. Anfragebestand geprüft, ohne Befund. |
| `src/main/`, `stempel/` und Matrix | Die Nacharbeit ändert keine Hauptquellen. `git diff --check` ist sauber. Die drei Integrationsbelege und die Header der geänderten Messdateien passen zu ihren Stempeln. Der Implementer-Lauf auf `52da825f2` meldet gültige Stempel und null Bilanzbefunde. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Nachweis reicht über den beobachteten Prüfpfad hinaus ·
Fall schreibt Ist fest, wo die Spezifikation schweigt.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-6 und der Planbefund N-1 sind behoben.

**Übergabe:** Der unabhängige Verifier übernimmt die DoD am korrigierten Stand. Der Planner ordnet N-2 dem
Fallbestand von `slice-437` zu und übernimmt die Finding-Klassen in die Closure.
