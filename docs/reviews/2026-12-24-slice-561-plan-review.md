# Review-Report: slice-561 — 2026-12-24

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-561 (Einzelschreiber, Angebotslage und Verknüpfungslage), Commit `a50212474`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)
- SPEC-366 Nr. 1, SPEC-382 Nr. 5 f), SPEC-401 Nr. 1 und Nr. 2, SPEC-402 Nr. 7, SPEC-423 Nr. 4, SPEC-424 Nr. 1 bis 6,
  SPEC-441 Nr. 4 g) und Nr. 9 (`PERS-CT-29`), `SEC-53`
- [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md),
  [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md)
- `AGENTS.md` §3, wave-004-kern, Roadmap (Zeile `wave-005-iam`)
- Pläne zu slice-315, slice-460, slice-508, slice-510, slice-528, slice-562, slice-563, slice-566, slice-616
- Zweige slice-735, slice-296, slice-280, slice-602 (geänderte Dateien gegen die gemeinsame Basis)
- Code: `StandCauseStore.kt`, `Mutation.kt`, `JdbcStandCauses.kt`, `postgresql-base.yaml`, `ObjectValidations.kt`,
  `ObjectProcessObjectCommands.kt`, `ProcessCommandChecks.kt`, `ObjectMutationHooks.kt`, `RecordAccessGrants.kt`,
  `AccessMutationParticipant.kt`, `RecordSourceLinks.kt`, `IdentityMutationGuard.kt`,
  `IdentityMutationParticipant.kt`, `StandCauseUpgrade.kt`, `StandCauseStoreContract.kt`

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation. Aussagen zu Mutationen und Nebenläufigkeit folgen
aus dem gelesenen Code.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der erste Liefer-Punkt setzt Wege voraus, die es nicht gibt. Im Hauptquelltext ändert allein `RecordAccessGrants.endOfObject` (Löschung eines Objekts, aus slice-315) einen Zugriffsdatensatz. Vormerken, `DIRECT`, Beginn, Verlängerung, `revoke`, Ablauf, Rezertifizierung und `REVOKED` sind nicht gebaut; `AccessGrantPort` und `AccessRequestPort` haben nur Doubles. Damit fehlt auch `revoke` für `SEC-53` (h). §6 nennt den Bestand dagegen „breit“. | SPEC-424 Nr. 1; [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 2 | Plan §2, erster Punkt, und §6; `AccessMutationParticipant.kt`; `RecordAccessGrants.kt` | ja — Suche im Hauptquelltext | Plan setzt ungebauten Bestand voraus |
| F-2 | MEDIUM | „Die Zugriffsschranke liest `Offers`“ ist nicht baubar: `open-iam-access` hat keinen `MutationGuard`, kein Code liest Angebote, und die Tabelle `iam_access_offer_change` fehlt. Deshalb findet auch die Einrichtung keine genannte Art. Kein offener Slice nennt die Zugriffsschranke; slice-508 setzt sie für `SEC-53` (j) stillschweigend voraus. | SPEC-424 Nr. 2; SPEC-402 Nr. 7 f) und j) | Plan §1 Ziel, §2 zweiter Punkt, §3 Zeile `open-iam-access`; Plan zu slice-508 | ja — Suche im Hauptquelltext und in den Plänen | Plan setzt ungebauten Bestand voraus |
| F-3 | MEDIUM | Der dritte Liefer-Punkt setzt die Frage an die Policy bei einem geschützten Merkmal voraus. Kein Prozessbefehl stellt sie; das KDoc der Handler nennt das als Grenze. Die Roadmap gibt sie an `wave-005-iam`, mit Start beim ersten Slice, der ein Merkmal schützt. `SEC-53` (i) hat in 561 also keine Entscheidung, deren Bedingung gelesen würde. Auch die „bestehenden Fälle“ `SEC-43` und `SEC-77` gibt es im Testbestand nicht. | SPEC-382 Nr. 5 f); Roadmap, Zeile `wave-005-iam` | Plan §2, dritter Punkt; `ObjectProcessObjectCommands.kt`, `ObjectProcessRelationCommands.kt` (Grenze) | ja — Suche im Quelltext | Plan setzt ungebauten Bestand voraus |
| F-4 | MEDIUM | Der Plan nennt keinen Weg, auf dem ein vom Wächter gelesener Stand in die Urheber des Befehls kommt. `MutationGuard.check` liefert nur `Allow` oder `Reject`; die Engine kennt den Typ der Identität nicht. Die Handler liegen in `blf-engine`, das die Dateitabelle nicht nennt; genannt sind `blf-process` und `blf-policy`. Die Änderung trifft einen öffentlichen Port und den Signaturstand. | SPEC-366 Nr. 1 a); SPEC-402 Nr. 7 f) | Plan §3; `Mutation.kt` · `MutationGuard`; `ProcessCommandChecks.kt` · `reading` | ja — `make port-signaturen-check` | Plan lässt Schnittstelle offen |
| F-5 | MEDIUM | `Offers` passt nicht in die Tabelle: `blf_stand_cause.object_id` und `object_type_id` sind Pflichtspalten, eine Angebotslage hat kein Objekt. Nötig ist eine Änderung von `postgresql-base.yaml` und aller daraus abgeleiteten DDL-Stände. Der Plan nennt sie nicht. slice-280 ändert mehrere derselben DDL-Stände. | SPEC-441 Nr. 4 g); SPEC-542 | Plan §3, Zeile der Persistenz; `postgresql-base.yaml` · `blf_stand_cause`; `JdbcStandCauses.kt` · `write` | ja — `make integration-test-blf-persistence-postgresql` | DDL-Folge fehlt im Plan |
| F-6 | MEDIUM | Es gibt keine Matrix: keine Zellen mit Mutation und Teststufe, keine Satztabelle, kein nebenläufiger Fall, kein Fall unter `REPEATABLE READ`, kein Fall mit mindestens zwei Elementen. Dass `Link` erst unter der Sperre des Quellstands gelesen werden darf, prüft so niemand. | wave-004-kern §4 | Plan §2 und §3 | nein — Review | Matrix fehlt |
| F-7 | LOW | Mehrere Punkte beschreiben fertige Arbeit aus slice-315: beide Architekturregeln mit Beispielen, die Zeile im Reviewer-Skill, die Grenze in der Sensor-Beschreibung. §5 verlangt den Beleg von `make architecture-fixtures`; beide Regeln laufen seit [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md) in `make test`. | [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md); SPEC-082 | Plan §2 erster Punkt und „Grenze der Einzelschreiber“, §3, §5 | nein — Review | Erledigtes als Lieferung geführt |

## Schnittvorschlag

561 behält, was heute baubar ist und was slice-563 und slice-562 brauchen. Zwei Teile gehen nach `wave-005-iam`.

| Teil | Inhalt | Träger |
|---|---|---|
| A | Stand `Offers` in Port, beiden Adaptern und `PERS-CT-29`; Prozessbefehl liest `Link` der Identität (Angriff A1); Weg der Wächterstände in die Urheber | slice-561, `wave-004-kern` |
| B | Zugriffsschranke mit Lesen von `Offers`, Angebotsfeldern und Kantenmenge; `DIRECT`, `REVOKED` und `revoke` am Schreiber; `SEC-53` (h) (Angriff A2) | neuer Slice in `wave-005-iam`, nach 561, vor slice-508 |
| C | Frage an die Policy bei geschütztem Merkmal, mit Mengen der Bedingung, `target.path`, eigener Umsetzung als `unknown` und `SEC-53` (i) | Eintrag der Roadmap in `wave-005-iam`, der die Frage schon führt |
| übrige Wege | Vormerken, Beginn, Verlängerung, Ablauf, Schreiben von `Offers` bei `APPLIED`, Einrichtung je genannter Art, `SEC-53` (j) (Angriff A3) | slice-508 |
| übrige Wege | Rezertifizierung; `LEFT`; Löschen der Identität | slice-509; slice-623; slice-460 |

Die Folge 561 → 563 → 562 bleibt. 563 braucht aus 561 allein `Offers` als Stand und den Weg aus F-4; 562 braucht die
Stände. Teil A ist in einem Review tragbar.

## Wortlaut

Die Blöcke ersetzen den Plan an der genannten Stelle.

**F-1, F-2, F-3, F-7: §1 Ziel ersetzen (ab „Die Bedingungen eines Prozessbefehls lesen …“ bis vor „Ausdrücklich
NICHT“):**

> Ein Prozessbefehl, der ein Attribut einer Identität schreibt, liest die Verknüpfungslage `Link` der Identität; der
> Stand `Offers { relationTypeId }` besteht in Port und beiden Persistenzadaptern. Die beiden Einzelschreiber, der Stand
> `Link` und die Architekturregeln `ARCH-NEG-41` und `ARCH-NEG-42` stehen aus slice-315.
>
> - `Offers` mit `unite`, `read` und der Ersatzmenge `OPERATION` (`SPEC-402` Nr. 7 h) (4)).
> - Ein `MutationGuard` nennt die Stände, die seine Prüfung liest; der Prozessbefehl vereinigt ihre Urheber vor der
>   Prüfung auf eigene Vorteile. Der Wächter der Identitäten nennt `Link`.

**In §1 „Ausdrücklich NICHT“ ergänzen:**

> - Die Zugriffsschranke, `DIRECT`, `REVOKED` und `revoke` am Schreiber der Zugriffsdatensätze mit `SEC-53` (h) —
>   neuer Slice in `wave-005-iam`, vor slice-508: `open-iam-access` hat noch keinen `MutationGuard`.
> - Vormerken, Beginn, Verlängerung und Ablauf eines Zugriffs, die Vereinigung in `Offers` bei `APPLIED`, die
>   Einrichtung von `Offers` je genannter Art und `SEC-53` (j) — slice-508, das Angebote und Anfragen baut.
> - Die übrigen Wege der Zugriffsdatensätze: Rezertifizierung in slice-509, `LEFT` in slice-623, Löschen der Identität
>   in slice-460.
> - Die Frage an die Policy bei einem geschützten Merkmal mit `SEC-53` (i) — `wave-005-iam` (Roadmap): Kein Modul
>   schützt heute ein Merkmal.
> - `SEC-43`, `SEC-77` und die Fälle zu `SPEC-408` Nr. 6 — die Slices, die diese Freigaben bauen.

**§2, die drei Liefer-Punkte und „Grenze der Einzelschreiber“ ersetzen:**

> - [ ] Angebotslage: `Offers` in `StandCauseStore` und beiden Adaptern (§3, Zellen O1 bis O6). Der Teil-Vermerk von
>       `PERS-CT-29` nennt danach allein `Protection` (slice-563) und die Bestätigung (slice-562).
> - [ ] Verknüpfungslage: Ein Prozessbefehl vereinigt die Stände, die ein Wächter nennt; der Wächter der Identitäten
>       nennt `Link` (§3, Zellen L1 bis L9).
> - [ ] Befehlsmenge: Die in der Basiskomposition gebundenen Befehlsarten liegen in der Menge nach `SPEC-401` Nr. 1
>       (§3, Zelle B1).

**§5, ersten Absatz ersetzen:**

> Die Zellen L1 bis L9 und O1 bis O6 sind grün und unter ihren Mutationen rot, `make test` hält `ARCH-NEG-41` und
> `ARCH-NEG-42` am geänderten Stand, und §7 enthält den Lerneintrag.

**§6, Risiko ersetzen:**

> - Ein Wächter eines Anwenders, der einen Stand liest und ihn nicht nennt, umgeht die Prüfung. Der Vertrag sagt die
>   Pflicht zu; kein Lauf findet einen Verstoß in fremdem Code. **Ausgang:** bei Closure.

**F-4, Satz für `SPEC-366` Nr. 1 a), nach „Der Wächter liest eigene Datensätze ohne Sperre.“ (vor dem Bau über den
Architect):**

> `stands(change): List<StandKey>` nennt die Stände nach SPEC-402 Nr. 7 a), die `check` für diese Änderung liest, auch
> wenn der Stand leer ist; Voreinstellung ist die leere Liste. Bei einem Befehl eines Prozesses liest die
> Objektkomponente sie nach `MutationParticipant.lock` in derselben Transaktion und vereinigt ihre Mengen in die Urheber
> des Befehls, bevor sie auf eigene Vorteile prüft (SPEC-402 Nr. 7 f)), auch wenn der Befehl nichts ändert.

**F-4 und F-5, §3, Dateitabelle ab Zeile 2 ersetzen:**

> | Datei / Komponente | Änderungs-Art | Begründung |
> |---|---|---|
> | `blf/ports/blf-api` (`StandCauseStore.kt`, `Mutation.kt`) | update | `StandKey.Offers`; `MutationGuard.stands` |
> | `tools/repo/ports/signaturstand.txt` | update | mit `make port-signaturen-schreiben` |
> | `blf/core/blf-engine` (`ObjectMutationHooks.kt`) | update | Stände aller Wächter |
> | `blf/core/blf-engine` (`ObjectProcessObjectCommands.kt`) | update | Lesung in `prepare`, auch bei `NO_EFFECT` |
> | `blf/core/blf-engine` (`ObjectProcessRelationCommands.kt`) | update | dieselbe Lesung |
> | `blf/core/blf-engine` (`ObjectValidations.kt`) | update | `when` über `StandKey` |
> | `postgresql-base.yaml` in `blf-persistence-postgresql` | update | siehe „Spalten“ unter der Tabelle |
> | DDL-Stände der Persistenz | erzeugt | `make integration-ddl-schreiben-blf-persistence-postgresql` |
> | `JdbcStandCauses.kt`, `MemoryStandCauseStore.kt` | update | Schlüssel und Ersatzmenge von `Offers` |
> | `StandCauseStoreContract.kt` und seine Probe | update | Zellen O1 bis O5, Teil-Vermerk |
> | `iam/application/open-iam-identity` (`IdentityMutationGuard.kt`) | update | nennt `Link` |
> | Testquellen der Module, `referenzanwendung/src/durchstich/` | neu | Zellen aus der Matrix |
> | `harness/README.md`, `harness/sensors/` | update | Zeilen der geänderten Läufe |
>
> **Spalten:** In `blf_stand_cause` werden `object_id` und `object_type_id` optional; bei `Offers` sind beide leer.
> `removeObject` trifft solche Zeilen nicht, `eraseTenant` schon. Entwicklungsdatenbanken werden neu angelegt.

**F-6, §3, nach der Dateitabelle einfügen (Matrix, Satztabelle und Berührungen):**

**Matrix.** U ist die Person der Identität I, V löst den Prozess aus, X ist unbeteiligt.

| Zelle | Lage | Erwartung | Stufe | Rote Mutation |
|---|---|---|---|---|
| O1 | `unite` zu zwei Arten R und R2 mit verschiedenen Urhebern | je Art genau ihre Menge | Vertrag, beide Adapter | Schlüssel ohne `relationTypeId` |
| O2 | Lesen ohne Träger, Mandant mit und ohne Einrichtung | `OPERATION` ohne Handelnde | Vertrag, beide Adapter | Ersatzmenge `unknown` |
| O3 | dieselbe Art in zwei Mandanten; `eraseTenant` in einem | Mengen getrennt; der andere bleibt | Vertrag, beide Adapter | Abfrage ohne Mandant |
| O4 | zwei `unite` nacheinander, eines mit `unknown`; danach Abbruch eines dritten | beide Mengen vereinigt, `unknown` bleibt, der dritte fehlt | Vertrag, beide Adapter | `unite` ersetzt |
| O5 | Löschen eines Objekts, dessen Typ wie die Art heißt | `Offers` bleibt | Vertrag, beide Adapter | Löschen nach Typnamen |
| O6 | zwei Transaktionen vereinigen gleichzeitig in dieselbe Art ohne Träger | beide Urheber stehen | Integration | Sperre des Schlüssels entfernt |
| L1 | U steht in `Link` von I; Prozess aus Vs Ereignis setzt ein Attribut von I, aus dem ein Recht folgt | `FAILED`, `OWN_ADVANTAGE_REJECTED`, Wert unverändert | E2E | Wächter nennt `Link` nicht |
| L2 | wie L1, in `Link` steht X | Wert geschrieben | E2E | — (Gegenprobe) |
| L3 | Vermerk `UNLINKED` aus der Ablage angewandt, danach derselbe Prozess | `FAILED`, `CAUSES_MISSING` | E2E | Engine übergeht Stände der Wächter |
| L4 | je am Objekt- und am Relationsbefehl: zwei Wächter nennen je einen Stand mit verschiedenen Urhebern | beide in den Urhebern des Befehls | Unit | nur der erste Wächter zählt |
| L5 | Befehl setzt zwei Attribute; Werte gleichen den gespeicherten (`NO_EFFECT`) | Urheber aus `Link` in beiden Positionen | Unit | Lesung nur bei Änderung |
| L6 | Wächter weist ab | sein Code, kein Schreiben | Unit | Stände ersetzen die Abweisung |
| L7 | Identität ohne Verknüpfung und ohne Träger | Menge von `$id` der Identität | Unit | leere Menge |
| L8 | `READ COMMITTED`: Eine Transaktion hält den Quellstand, entfernt die Verknüpfung und vereinigt U; der Prozess wartet; dann Commit | `OWN_ADVANTAGE_REJECTED` | E2E | `Link` vor der Sperre gelesen |
| L9 | wie L8 unter `REPEATABLE READ`, Quellstand fortgeschrieben | Konflikt ohne Wirkung; im neuen Versuch `OWN_ADVANTAGE_REJECTED` | Integration | Lesung ohne Sperre des Quellstands |
| B1 | alle gebundenen Befehlsarten der Basiskomposition | Teilmenge von `SPEC-401` Nr. 1 | Unit | Handler für eine Anfrage auf einen Zugriff angemeldet |

L1, L2, L8 und L9 vereinigen U bzw. X über `StandCauseStore.unite`: Der Aufruf `source.unlink` entsteht in
slice-460, das `SEC-53` (k) damit führt. L8 und L9 warten auf die Sperre in der Datenbank, nicht auf eine Zeit.

**Satztabelle.**

| Satz | Zellen |
|---|---|
| `SPEC-402` Nr. 7 f), Prüfung geführter Attribute | L1, L2, L4, L5, L8, L9 |
| `SPEC-402` Nr. 7 h) (2) und (4) | L7; O2 |
| `SPEC-402` Nr. 7 i), Weitergabe von `unknown` | L3, O4 |
| `SPEC-441` Nr. 4 g) und `PERS-CT-29`, Anteil `Offers` | O1 bis O6 |
| `SPEC-366` Nr. 1 a), `stands` | L4, L6 |
| `SPEC-401` Nr. 1 | B1 |

**Berührungen.** slice-280 ändert DDL-Stände und den Signaturstand; slice-735 und slice-602 ändern den Signaturstand.
Wer später integriert, erzeugt beide Stände nach dem Zusammenführen neu, statt Konflikte von Hand zu lösen. Mit
slice-296 und slice-735 teilt dieser Slice die Sensor-Beschreibungen. `soll.tsv` nennt von den hier geänderten
Klassen allein `JdbcStandCauses.eraseTenant`, das unverändert bleibt; `make process-proof-check` prüft es.

**§4 Start ergänzen:**

> Der Satz zu `stands` in `SPEC-366` Nr. 1 a) steht auf `main`. slice-280 liegt in `done/`, weil beide dieselben
> DDL-Stände erzeugen.

**Folge-Slices und Welle nachziehen:**

> - **Neuer Slice in `wave-005-iam`:** „Zugriffsschranke und Datensätze der Zugriffe bauen“. Inhalt: Teil B. Start:
>   slice-561 in `done/`. Zur Zugriffsschranke gehört je Abweisung nach `SPEC-424` Nr. 2 ein Fall, zu `SEC-53` (h) beide
>   Richtungen mit `revoke`.
> - **slice-508, erster Liefer-Punkt ergänzen:** „`APPLIED` vereinigt Vorschlagende und Freigebende in `Offers` jeder
>   Art, die das Angebot vorher oder nachher nennt. Vormerken, Beginn, Verlängerung und Ablauf schreiben über den
>   Einzelschreiber von `iam_access_grant` mit `CauseSet`, je Weg ein Fall, rot unter ‚Weg vereinigt nicht‘. Die
>   Einrichtung vereinigt `unknown` in `Offers` jeder genannten Art (`SEC-53` (g)).“ Start zusätzlich: der neue Slice.
> - **slice-509, slice-623, slice-460:** je ein Satz „Der Weg schreibt über den Einzelschreiber von `iam_access_grant`
>   mit `CauseSet`; ein Fall ist rot unter ‚Weg vereinigt nicht‘.“ für Rezertifizierung, `LEFT` und Löschen der
>   Identität.
> - **slice-460 und slice-510:** Der Verweis auf 561 lautet „die Lesung von `Link` im Prozessbefehl steht aus
>   slice-561“; den Schreiber erweitern beide selbst.
> - **slice-616:** `Offers` in `SEC-53` (g) trägt slice-508 statt slice-561.
> - **Roadmap, `wave-005-iam`, am Satz zur Frage an den Port:** „mit `SEC-53` (i): Die Mengen der Positionen und der
>   `target.path`-Kanten der Bedingung gehen in die Urheber ein; eine eigene Umsetzung des `PolicyPort` ergibt
>   `CAUSES_MISSING` und zählt `blf.causes.unknown` um eins“.
> - **wave-004-kern:** An der Kette und im Satz zu den Einzelschreibern steht bei slice-561 „Angebotslage als Stand und
>   Lesung der Verknüpfungslage im Prozessbefehl“ statt „übrige reguläre Schreibwege und Offers-/Prozesslesungen“.

## Antworten zu den Fragen des Auftrags

- **Ist-Angaben:** Klassen und Pakete der beiden Einzelschreiber stimmen. Falsch sind der „breite“ Bestand an Wegen
  (F-1), die Zugriffsschranke als Bestand (F-2), die bestehenden Fälle `SEC-43` und `SEC-77` (F-3), die Module der
  Prozessbefehle (F-4) und der Lauf der Architekturregeln (F-7).
- **Schon gebaut:** `Link` samt Einzelschreiber, `TARGET_DELETED` und Lebenszyklusende bei Löschung, beide
  Architekturregeln mit Beispielen, die Grenze im Reviewer-Skill. Alles aus slice-315.
- **Zellen und Mutationen:** reichen nicht (F-6). A1 deckt die neue Matrix ab; A2 liegt in Teil B, A3 in slice-508,
  (i) in Teil C.
- **Größe:** als Ganzes nicht tragbar; Schnitt siehe oben.
- **Berührungen:** hart allein mit slice-280 (DDL-Stände). Signaturstand mit slice-735, slice-280 und slice-602, durch
  Neuerzeugen lösbar. `soll.tsv` ist nicht betroffen,
  solange `JdbcStandCauses.eraseTenant` unverändert bleibt.
- **Folge-Slices:** slice-563 und slice-562 sind richtig angeschlossen und brauchen Teil A. slice-563 nutzt für
  `Protection` dieselben optionalen Spalten und baut auf der Lesung von `Link` auf.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| Startbedingungen slice-061, slice-566, slice-315 | alle in `done/` |
| Sperre beim Lesen der Quellführung | `UPDATE_OBJECT` an einer Identität hält den Quellstand geteilt, bevor der Wächter liest; `Link` danach zu lesen genügt |
| `SEC-53` (j), (k), (m) | je ein Träger: slice-508, slice-460, slice-510 |
| Widerspruch zwischen Schnitt und [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) oder [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) | keiner; die Wege bleiben abschließend, nur ihre Träger wechseln |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 6 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Plan setzt ungebauten Bestand voraus (3) · Plan lässt Schnittstelle offen (1) · DDL-Folge fehlt im
Plan (1) · Matrix fehlt (1) · Erledigtes als Lieferung geführt (1)

## Verdikt

**So nicht baubar.** Nach dem Schnitt ist Teil A als slice-561 baubar, sobald der Satz zu `SPEC-366` Nr. 1 a) steht und
slice-280 auf `main` liegt.

**Übergabe:** Planner arbeitet Schnitt und Wortlaut ein; der Architect entscheidet den Satz zu `SPEC-366` Nr. 1 a).
