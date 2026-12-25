# Review-Report: Planreview slice-563 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-563 auf `main` `2e2a37650`; Zweig slice-434 `9a57481d9`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-365 Nr. 4, SPEC-402 Nr. 2 und 7, `CAU-E2E-21`, SEC-53 (l) und (m);
[ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 1 und 2,
[ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 2 und 3; Pläne slice-507,
slice-510, slice-561, slice-562, slice-603, slice-750; `AGENTS.md` (Hard Rules).

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:** der Stand `Link`, `replayDeletion` in den drei IAM-Modulen und die Metrik mit `CAUSES_UNKNOWN`.
`Offers` kommt mit slice-561. **Nicht gebaut** und ohne Träger: eine Umsetzung von `MatchAttributeDirectory` (es gibt
allein den Port), gespeicherte Abbildungsversionen, die Freigabe einer Abbildung, die Quellenverwaltung und ein Wächter,
der ein Merkmal schützt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der erste Liefer-Punkt ist in Welle 4 nicht baubar. Die Abbildung steht fest in der Komposition mit Version 1; ein Auftrag speichert allein die Nummer. „Vorher“ und „nachher“ unterscheiden sich so nie, und kein Auftrag schützt ein Merkmal, das die aktuelle Abbildung nicht mehr nennt. Die Freigabe der Abbildung baut slice-507, die Quellen slice-510. Es drängt auch nicht: Noch schützt kein Modul ein Merkmal, also endet kein Schutz. | SPEC-365 Nr. 4 b) und g) | `Basiskomposition.kt` · „mappingVersion = 1“; `ProvisioningOrder.kt` · „mapping_version“ | ja — Suche nach `MatchAttributeDirectory` | Voraussetzung fehlt |
| F-2 | MEDIUM | `CAU-E2E-21` e) verlangt den Beitrag vor der Initialisierung. Nach dem Start mit neuem Schema kennt ihn niemand mehr; weder Plan noch Spezifikation sagt, woher er stammt. | SPEC-365 Nr. 4 g) „vergleicht dafür seinen Beitrag vor und nach der Transaktion“ | Plan §2, zweiter Punkt | ja — Fall e) | Festlegung fehlt |
| F-3 | MEDIUM | `SEC-53` (l) kann im E2E nicht rot werden. Die Angebotslage liest beim Anlegen einer Beziehung allein die Zugriffsschranke, und die baut slice-750 in Welle 5. Bis dahin gelingt der Befehl auch mit `unknown`. slice-750 nennt (l) nicht. | SPEC-402 Nr. 7 f) „die Zugriffsschranke im `MutationGuard`“ | Plan §2, dritter Punkt; slice-561 §1 · „`open-iam-access` hat noch keinen `MutationGuard`“ | ja — E2E | Nachweis ohne Leser |
| F-4 | MEDIUM | Der Weg „Freigabe einer Abbildung“ hat keinen Träger. slice-563 kann ihn nicht bauen, slice-507 nennt die Schutzlage nicht. Er bliebe fail-open. | [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 2 a) „Die Wege, abschließend“ | slice-507 §1, §3 | ja — Suche nach „Schutzlage“ | Zusage ohne Träger |
| F-5 | MEDIUM | Der Plan führt weder Matrix noch Satztabelle; Fälle und Mutationen stehen als Fließtext in §2. Für den Relationsbefehl fehlt, wann der Typ der Quelle bekannt ist: slice-434 liest ihn erst nach den Sperren der Teilnehmer. Wer ihn dafür vorher liest, ändert die Sperrfolge. | `AGENTS.md` §6; SPEC-440 Nr. 5 d) | `ObjectProcessRelationCommands.kt` (slice-434) · „mutations.lock(tx, tenantId, MutationTargets(null“ | ja — Matrix | Zusagen ohne Fall |
| F-6 | LOW | `replayDeletion` erhält nur Typ und Kennung. Um die Arten des Angebots zu nennen, muss `open-iam-access` das Objekt lesen; Speicher und Verdrahtung fehlen in §3. | [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 1 b) | `AccessMutationParticipant.kt`; `Basiskomposition.kt` | ja — Übersetzung | Datei nicht genannt |

## Entscheidung zum Schnitt

**Vor dem Start schneiden.** slice-563 behält, was in Welle 4 einen Leser oder Schreiber hat; ein neuer Slice in
`wave-005-iam` trägt die Schreibwege.

| Teil | slice-563 (`wave-004-kern`) | neuer Slice „Ende des Schutzes eines Merkmals festhalten“ (`wave-005-iam`) |
|---|---|---|
| Inhalt | Stand `Protection` in Port und beiden Speichern; Lesung im Prozessbefehl; `Link` und Sperre am Relationsbefehl; `Offers` beim Löschprotokoll | `MatchAttributeDirectory`; Vergleich beider Beiträge in `open-iam-provisioning`: Freigabe der Abbildung, Abschluss, Verwerfen und Überholen, Aktivierung, Initialisierung; `CAU-E2E-21` e) samt Bestätigung; Anleitung zur Reihenfolge der Releases |
| Start | slice-561 in `done/` | slice-563, slice-660 und slice-507 in `done/` |
| Folge | slice-562 | slice-603 |

slice-562 braucht allein den Stand; `CNF-02` stellt `unknown` über `StandCauseStore.unite` her. Die Quellenwege bleiben
bei slice-510.

## Frage an den Architect (für den neuen Slice)

Woher nimmt `open-iam-provisioning` bei der Initialisierung den Beitrag vorher? Empfehlung: Es speichert je Mandant die
Mitglieder seines Beitrags und des Konfigurationsteils mit jeder Transaktion, die sie ändert, und die Initialisierung
vergleicht mit diesem Stand. Fehlt er, entsteht keine Schutzlage, wie bei der Einrichtung (SPEC-402 Nr. 7 h) (5)).

## Wortlaute

### slice-563

**§1, Ziel:**

> - Neuer Stand `Protection { typeId, memberId }` mit Ersatzmenge `OPERATION` in Port und beiden Persistenzadaptern.
> - Ein Prozessbefehl, der ein Attribut oder eine Beziehung schreibt, liest `Protection` jedes Mitglieds, das er
>   verlangt, auch bei `NO_EFFECT`, vor der ersten Prüfung eines Wächters.
> - Ein Relationsbefehl mit einer Identität als Quelle liest deren `Link` und hält den Quellstand geteilt.
> - `replayDeletion` von `open-iam-access` vereinigt die `causes` des Eintrags in die Angebotslage jeder Art, die das
>   gelöschte Angebot als `relationTypeId` oder `responsibleRelationTypeId` nennt.

**§1, Ausschlüsse:** ergänzen

> - Kein Schreibweg der Schutzlage und kein `CAU-E2E-21` e) — der neue Slice in `wave-005-iam`: Abbildungen lassen sich
>   vorher nicht ändern, und kein Modul schützt ein Merkmal. Bis dahin schreibt kein Weg `Protection`.
> - Kein `SEC-53` (l) im E2E — slice-750 baut die Zugriffsschranke, die die Angebotslage liest.

**§2, Liefer-Punkte:** „**Stand** (S1 bis S4)“, „**Lesung** (P1 bis P7)“, „**Löschprotokoll** (A1 bis A3)“. Die Sätze zu
Schreibwegen, `CAU-E2E-21` e) und der Reihenfolge vor einem Release gehen an den neuen Slice.

**§3, Matrix** (U ist die Person der Identität I, V löst den Prozess aus, X ist unbeteiligt):

| Zelle | Lage | Erwartung | Stufe | Rote Mutation |
|---|---|---|---|---|
| S1 | `unite` zu zwei Mitgliedern eines Typs und zum gleichnamigen Mitglied eines anderen Typs | je Mitglied genau seine Menge | Vertrag, beide Adapter | Schlüssel ohne `typeId`; ohne `memberId` |
| S2 | Lesen ohne Träger, mit und ohne Einrichtung | `OPERATION` ohne Handelnde | Vertrag, beide Adapter | Ersatzmenge `unknown` |
| S3 | dasselbe Mitglied in zwei Mandanten; `eraseTenant` in einem; Löschen eines Objekts des Typs | Mengen getrennt; der andere bleibt; das Löschen des Objekts lässt sie stehen | Vertrag, beide Adapter | Abfrage ohne Mandant; `removeObject` trifft den Stand |
| S4 | zwei Transaktionen vereinigen gleichzeitig in dasselbe Mitglied ohne Träger | beide Urheber stehen | Integration | Sperre des Schlüssels entfernt |
| P1 | U steht in `Protection` eines Attributs; der Prozess setzt es a) an I, b) an der Identität von X; je bei Anlage und Änderung, geschützt oder nicht | a) `OWN_ADVANTAGE_REJECTED`; b) geschrieben, die Position enthält U | Unit; a) und b) auch E2E | Stand nicht gelesen; allein am geschützten Mitglied gelesen |
| P2 | wie P1 mit einer Relationsart, je `CREATE_RELATION`, `REPLACE_RELATION` und `DELETE_RELATION` | wie P1; ein Entzug ohne Vorteil gelingt | Unit | allein Attribute gelesen |
| P3 | zwei Attribute, U steht allein beim zweiten; Wert gleicht dem gespeicherten (`NO_EFFECT`) | U zählt; beide Positionen enthalten U | Unit | allein das erste Mitglied; Lesung nur bei Änderung |
| P4 | `unknown` in `Protection`: Schreiben; Entfernen einer Beziehung | `CAUSES_MISSING`; entfernt, die Kantenmenge trägt `unknown` | Unit | `unknown` nicht weitergegeben; auch der Entzug abgewiesen |
| P5 | Relationsbefehl mit I als Quelle, U allein in `Link` von I; Gegenprobe: I ist allein das Ziel | U zählt; Gegenprobe: `Link` nicht gelesen | Unit | `Link` allein bei Attributen |
| P6 | gleichzeitiges Entknüpfen: a) hält den Quellstand zuerst, b) kommt nach der Sperre des Befehls | a) der Befehl wartet, U zählt; b) das Entknüpfen wartet | E2E | ohne Sperre des Quellstands; `Link` vor der Sperre gelesen |
| P7 | zwischen erster Lesung und letztem Wächter kommt U in `Protection` | `CONFLICT` ohne Wirkung, in der Wiederholung zählt U | Unit | zweite Lesung lässt `Protection` aus |
| A1 | Löschprotokoll löscht ein Angebot mit zwei verschiedenen Arten; ein anderes Angebot nennt eine davon weiter | beide Lagen tragen `DELETION` und `unknown` | Unit; E2E gegen PostgreSQL, am Stand gelesen | allein `relationTypeId`; Anwenden vereinigt nicht |
| A2 | Eintrag eines Objekts anderen Typs; Angebot ohne verantwortliche Art | keine bzw. genau eine Lage | Unit | jeder Eintrag schreibt |
| A3 | Eintrag erneut angewandt; Schreiben der Lage scheitert | keine zweite Wirkung; das Objekt bleibt, der Start endet mit Fehler | Unit | Lage in eigener Transaktion |

A1 im E2E registriert `access_offer` über ein eigenes Typverzeichnis und legt das Angebot am Objektspeicher an.

**§3, Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-441` Nr. 4 g), `PERS-CT-29`, Anteil `Protection`; `SPEC-402` Nr. 7 h) (5) | S1 bis S4 |
| `SPEC-402` Nr. 7 f): Schutzlage jedes geschriebenen Mitglieds, geschützt oder nicht | P1 bis P3 |
| `SPEC-402` Nr. 7 f): an einer Identität ihre Verknüpfungslage | P5, P6; bei Attributen slice-561 |
| `SPEC-402` Nr. 7 i) und Nr. 8: `unknown` | P4 |
| `SPEC-366` Nr. 1 a): Mengen vor der Prüfung, zweite Lesung | P7 |
| `SPEC-423` Nr. 4 b), [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 1 b) | A1 bis A3; Wirkung am Prozess: Ausnahme, slice-750 |
| `SPEC-365` Nr. 4 g); [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 2 und 3: Schreibwege | Ausnahme: neuer Slice; Entfernen eines Ziels slice-603; Quellen slice-510 |

**§3, nach der Matrix:**

> **Sperre am Relationsbefehl:** `MutationTargets` nennt als Objekttyp den Quelltyp aus der Deklaration der
> Relationsart, nicht den gelesenen Typ des Objekts; `mutations.lock` bleibt so vor jeder Lesung eines Objekts. Weicht
> der gelesene Typ ab, bleibt es bei `RELATION_INVALID`. `Protection` und `Link` liest der Befehl nach der Sperre der
> Objekte, zusammen mit den Ständen der Wächter aus slice-561.

**§3, Dateitabelle:** die Zeile zu `open-iam-provisioning` und „Aktivierung eines Regelpakets“ streichen; ergänzen:
`AccessMutationParticipant.kt` und `Basiskomposition.kt` (Objektspeicher für das Lesen des Angebots, F-6),
`StandCauseStoreContract.kt`, `signaturstand.txt` und die DDL-Stände, soweit sich `blf_stand_cause` ändert.

**§4, Start:**

> slice-561 liegt in `done/`, damit auch slice-434. Kein Slice in `in-progress/` nennt in §3
> `ObjectProcessObjectCommands.kt` oder `ObjectProcessRelationCommands.kt` (Ort: Pläne in `in-progress/`). Der Nutzer
> gibt den Bau frei.

### Andere Pläne

- **slice-750,** neue Zelle: „`SEC-53` (l): Restore, dessen Löschprotokoll ein Angebot zu R löscht; danach legt ein
  Prozess aus Vs Ereignis R für U an. Erwartung: `FAILED` mit `CAUSES_MISSING`. Stufe: E2E. Rote Mutationen: Anwenden
  vereinigt nicht in die Angebotslage; `stands` nennt sie nicht.“ Start zusätzlich nach slice-563.
- **slice-507,** Ausschluss: „Keine Schutzlage bei der Freigabe einer Abbildung — der neue Slice direkt danach; vorher
  kein Release.“
- **slice-603,** Start: der neue Slice statt slice-563.
- **slice-562:** `CAU-E2E-21` e) nach der Bestätigung geht an den neuen Slice; `CNF-02` bleibt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| slice-434 ohne `checkEnds` | verträglich: `prepare` prüft die Enden an den gesperrten Objekten, die neuen Lesungen stehen danach |
| Sperrfolge | der Quellstand steht im Teilnehmer der Identitäten schon vor den Objekten; der Quelltyp aus der Deklaration ändert sie nicht |
| Abgrenzung zu slice-564, slice-565, slice-602 | stimmt |
| Größe | geschnitten etwa 8 Kotlin-Dateien im Hauptquelltext, ein Lauf |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Voraussetzung fehlt · Festlegung fehlt · Nachweis ohne Leser · Zusage ohne Träger · Zusagen ohne
Fall · Datei nicht genannt

## Verdikt

**Baubar:** in der heutigen Fassung nein. Geschnitten ja, sobald die Wortlaute eingearbeitet sind, slice-561 in `done/`
liegt und der Nutzer den Bau freigibt; eine Nachschau ist nicht nötig, wenn sie unverändert übernommen werden. Die Frage
an den Architect betrifft allein den neuen Slice in `wave-005-iam`; dessen Plan braucht ein eigenes Review.
