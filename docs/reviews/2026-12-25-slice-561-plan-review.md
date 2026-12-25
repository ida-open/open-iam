# Review-Report: slice-561, neuer Schnitt — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-561 (Angebotslage und Stände der Wächter), Commit `564c41d0f`. slice-750 allein darauf,
ob beim Schnitt etwas verloren ging.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Unabhängigkeit.** Eingeschränkt: Schnitt, Vertrag `stands` in seiner ersten Form und die Zellen O1 bis O6, L1 bis L9
und B1 stammen aus dem [Planreview vom 2026-12-24](2026-12-24-slice-561-plan-review.md) desselben Reviewers. Ob der
Schnitt richtig ist, beurteilt dieser Bericht daher nicht unabhängig. Neu geprüft sind die Spezifikation, L10 bis L14
und der Plan gegen den Code.

**Eingangs-Kontext:**

- SPEC-366 Nr. 1 a), SPEC-365 Nr. 4, SPEC-401 Nr. 4 d), SPEC-402 Nr. 7 d) bis i) und Nr. 8, SPEC-440 Nr. 5,
  SPEC-441 Nr. 4 g), `SEC-53` (q)
- [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
- [Review der Sätze zu `stands`](2026-12-24-spec-366-staende-des-waechters-review.md)
- Pläne zu slice-460, slice-508, slice-509, slice-562, slice-563, slice-623, slice-750; Roadmap; wave-004-kern
- Code: `Mutation.kt`, `ObjectMutationHooks.kt`, `ObjectProcessObjectCommands.kt`, `ObjectProcessRelationCommands.kt`,
  `ObjectValidations.kt`, `ProcessCommandChecks.kt`, `EngineObjectWriter.kt`, `CandidateReads.kt`,
  `IdentityMutationGuard.kt`, `IdentityMutationParticipant.kt`, `PostgresStandCauseUpgrade.kt`, `Basiskomposition.kt`

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation; Aussagen dazu folgen aus dem gelesenen Code.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `ObjectValidations.read` hält Fehler der Auswertung nur zum Teil zurück: `PSEUDONYMIZATION_UNAVAILABLE` und jeder Fehler beim Lesen der Sichten enden sofort, ebenso `PORT_NOT_CONFIGURED` ohne Bindung. Heute läuft `read` nach den Wächtern. Zieht der Bau es davor, geht `PSEUDONYMIZATION_UNAVAILABLE` dem Code des Wächters vor; verlangt ist es umgekehrt. Der Plan nennt an der Datei allein das `when`, und L14 c) sagt nicht, welcher Fehler gemeint ist; mit einem schon zurückgehaltenen Fehler bleibt der Fall grün. | SPEC-366 Nr. 1 a) (Fehler der Auswertung erst nach den Wächtern); SPEC-401 Nr. 4 d) | Plan §3, Zeile `ObjectValidations.kt` und Zelle L14; `ObjectValidations.kt` · `read`, `CommandValidation.read` | ja — Fall unten | Randform ungenannt |
| F-2 | LOW | Mit `unknown` führt ein Prozess `DELETE_RELATION` weiter aus. Ein Fall in `ObjectProcessRelationCommandsTest` prüft das für Kantenmenge und Enden; keine Zelle prüft das für `unknown` aus einem Stand, den ein Wächter oder eine Validierung nennt. L10 b) verlangt `CAUSES_MISSING` ohne Einschränkung; am entziehenden Befehl ist das falsch. | SPEC-402 Nr. 8 | Plan §3, Zellen L3, L10, Satztabelle; `ObjectProcessRelationCommands.kt` · `checkKnown` | ja — Fall unten | Randform ungenannt |
| F-3 | MEDIUM | Beim Schnitt ging eine Lesung verloren: Auch ein Relationsbefehl an einer Identität liest `Link`. 561 nennt `Link` allein bei verlangten Attributen; slice-563 hat den eigenen Satz gestrichen und verweist auf 561. Ein Relationsbefehl hält außerdem die Sperre des Quellstands nicht, weil `MutationTargets` dort keinen Objekttyp nennt. | [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2 b); SPEC-402 Nr. 7 f) (Schutz geschützter Merkmale) | Plan §3, Zeile `IdentityMutationGuard.kt`; Plan zu slice-563 §1 Ziel; `IdentityMutationParticipant.kt` · `lock` | ja — Fall unten | Anforderung ohne Träger |
| F-4 | LOW | L9 steht auf Stufe „Integration“. Die Integrationseinheit der Persistenz bindet weder `open-iam-identity` noch dessen Wächter. Die Prozesse der Basiskomposition laufen unter `READ COMMITTED`; `REPEATABLE READ` muss der Fall selbst herstellen. | SPEC-542 | Plan §3, Zelle L9; `build.gradle.kts` von `blf-persistence-postgresql`; `Basiskomposition.kt` · `processes` | ja — `make e2e-embedded` | Zelle auf falscher Teststufe |

## Wortlaut

**F-1, §3, Zeile `ObjectValidations.kt` ersetzen:**

> `when` über `StandKey`; `read` hält auch `PSEUDONYMIZATION_UNAVAILABLE`, einen anderen fachlichen Fehler beim Lesen
> der Sichten und `PORT_NOT_CONFIGURED` ohne Bindung fest, samt der bis dahin gelesenen Stände. Nach den Wächtern
> meldet der Befehl `PSEUDONYMIZATION_UNAVAILABLE` und `PORT_NOT_CONFIGURED` vor der Prüfung auf eigene Vorteile, die
> übrigen danach (`SPEC-401` Nr. 4 d)). `PERSISTENCE_UNAVAILABLE` und `TransactionFailed` enden weiter sofort.

**F-1, Zelle L14, Teil c) der Lage und das Ende der Erwartung ersetzen:**

> Lage: „c) endet mit `PSEUDONYMIZATION_UNAVAILABLE` beim Lesen eines Ziels, d) endet mit einem anderen Fehler der
> Auswertung“. Erwartung: „Code des Wächters in a) bis d); ohne diesen Wächter in b) `VALIDATION_RULE_REJECTED`, in c)
> `PSEUDONYMIZATION_UNAVAILABLE`, auch wenn der Befehl zugleich zum eigenen Vorteil wäre, in d) der Fehler der
> Auswertung“. Rote Mutation ergänzen: „`PSEUDONYMIZATION_UNAVAILABLE` endet beim Lesen“.

**F-2, Zelle L10, Lage beginnen mit:**

> am Objektbefehl und an `CREATE_RELATION`:

**F-2, neue Zelle nach L14:**

| Zelle | Lage | Erwartung | Stufe | Rote Mutation |
|---|---|---|---|---|
| L15 | `DELETE_RELATION` für eine bestehende Beziehung ohne Vorteil; `unknown` steht allein in der Menge eines Stands, den a) ein Wächter, b) eine Validierung nennt; Gegenprobe `CREATE_RELATION` | a) und b) Beziehung entfernt, die Kantenmenge trägt `unknown`; Gegenprobe `CAUSES_MISSING` | Unit | `unknown` aus genannten Ständen weist jeden Befehl ab; `unknown` nicht weitergegeben |

In der Satztabelle ergänzen (und in §2 und §5 „L1 bis L15“):

| Satz | Zellen |
|---|---|
| `SPEC-402` Nr. 8, entziehender Befehl mit `unknown` | L15 |

**F-3, slice-561 §1 „Ausdrücklich NICHT“ ergänzen:**

> - `Link` bei einem Relationsbefehl, dessen Quelle eine Identität ist — slice-563, mit der Schutzlage: Allein der
>   Schutz des Korrelationsmerkmals braucht diese Lesung.

**F-3, slice-563 §1 Ziel, Satz „Die Lesung von `Link { I }` an einer Identität, der Weg über …“ ersetzen:**

> Bei einem Attribut einer Identität steht die Lesung von `Link { I }` aus slice-561, ebenso der Weg über
> `MutationGuard.stands` und die optionalen Spalten des Trägers ohne Objekt. Dieser Slice ergänzt `Link { I }` bei
> einem Relationsbefehl, dessen Quelle die Identität I ist; der Befehl hält dabei den Quellstand geteilt gesperrt, wie
> `UPDATE_OBJECT` an einer Identität.

**F-3, slice-563 §2, Liefer-Punkt „Lesen und unbekannte Urheber“ ergänzen:**

> Ein Relationsbefehl mit einer Identität als Quelle liest deren `Link`: Steht U allein dort, zählt U; rot unter
> „`Link` allein bei Attributen“. Ein gleichzeitiges Entknüpfen wartet auf den Befehl oder zählt mit; rot unter „ohne
> Sperre des Quellstands“.

**F-4, Zelle L9, Stufe ersetzen durch „E2E“, und unter der Matrix ergänzen:**

> L9 ruft den Handler der Basiskomposition in einer Transaktion von `PostgresUnitOfWork.rightsSnapshot`, weil die
> Prozesse selbst unter `READ COMMITTED` laufen.

## Stand der Befunde vom 2026-12-24

| Befund | Stand |
|---|---|
| F-1 Wege der Zugriffsdatensätze | erledigt; Träger slice-750, slice-508, slice-509, slice-623, slice-460 mit eigenem Satz |
| F-2 Zugriffsschranke | erledigt; slice-750, Einrichtung je Art in slice-508 |
| F-3 Policy-Bedingung | erledigt; Roadmap, Zeile `wave-005-iam`, mit `SEC-53` (i) und dem Anteil an (q) |
| F-4 Weg der Stände zum Befehl | erledigt; SPEC-366 Nr. 1 a) steht, Dateien in `blf-engine` genannt |
| F-5 Spalten und DDL | erledigt |
| F-6 Matrix | erledigt bis auf F-1, F-2 und F-4 dieses Berichts |
| F-7 Fertiges als Arbeit | erledigt |

## Antworten zu den Fragen des Auftrags

- **Zellen gegen den neuen Text:** Vereinigung vor `check`, Verlangtes ohne Änderung, zweite Lesung und Anlage sind
  gedeckt. Es fehlen der Fehlerfall aus F-1 und der Entzug aus F-2.
- **Dateien und Testpfade:** stimmen. Der Schreiber der Befehle liest die Mengen am gemerkten Lesestand der Kandidaten
  vorbei; die zweite Lesung sieht also neue Einträge.
- **`Mutation.kt`:** Die neuen Angaben in `MutationChange` brauchen eine leere Voreinstellung. Dann bleiben die
  übrigen Erzeuger und die Teilnehmer unverändert. Beim Relationsbefehl muss die Angabe aus dem Befehl kommen; der Plan
  sagt das.
- **Größe:** in einem Review tragbar.
- **Start nach slice-280:** richtig. slice-280 liegt noch in `in-progress/`.
- **Anschluss:** slice-562 stimmt. slice-563 stimmt nach F-3. slice-750 übernimmt Teil B vollständig; übrige Wege und
  `SEC-53` (j) tragen die dort genannten Slices.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| Wartezeit und Sperre in L8 | `UPDATE_OBJECT` an einer Identität sperrt den Quellstand geteilt vor jeder Lesung |
| Validierung vor den Wächtern am Objektbefehl | der vorgesehene Stand liegt nach `proposeVersion` vor; keine Änderung am Schreiber nötig |
| `fun interface` entfällt | betroffen sind allein Testumsetzungen in `blf-engine` und `blf-testing`; die Zeile im Plan deckt sie |
| Einrichtung der Urheberträger | bindet das Ziel aus dem erzeugten Schema; die optionalen Spalten brauchen dort keine eigene Änderung |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Randform ungenannt (2) · Anforderung ohne Träger (1) · Zelle auf falscher Teststufe (1)

## Verdikt

**Baubar, sobald F-1 eingearbeitet ist** und slice-280 in `done/` liegt. Schnitt, Reihenfolge und
Spezifikation bleiben, wie sie sind. F-3 ändert vor allem slice-563 und muss vor dessen Start stehen; F-2 und F-4
blockieren nicht, ihr Wortlaut passt in denselben Nachzug.

**Übergabe:** Planner arbeitet den Wortlaut in slice-561 und slice-563 ein.
