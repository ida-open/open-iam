# Review-Report: Planreview slice-073 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, Entscheidungen und den Code, auf dem der Slice aufsetzt.

**Gegenstand:** `slice-073-ausgelieferte-policy-statt-fester-zuteilung`, Plan auf `main` `742ab2c59`; Code auf dem Zweig
slice-296, `7987d9216`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- SPEC-083 bis SPEC-085 (E2E-042), SPEC-382, SPEC-384 bis SPEC-386, SPEC-388
- [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md)
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
- Pläne slice-280, 316, 512, 514, 523, 572, 608 bis 610, 615, 742; `wave-004-kern`, Roadmap, CO-008 R-32
- `AGENTS.md` (Hard Rules)

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf. Die Zahlen zu Aufrufen und Fällen stammen aus einer Textsuche
auf `7987d9216`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | DoD 2 verlangt Zuweisung und Entzug unter der ausgelieferten Policy bis Keycloak. Das ist in Welle 004 nicht baubar: Die Policy startet allein mit registriertem `identity` und `role`, der verifizierte Auftrag schreibt ein `account`, und mit registriertem `account` endet der Start mit `PORT_NOT_CONFIGURED` für `DerivedEffectGuard`. Den baut slice-523 in Welle 005, und die öffnet erst nach Welle 004. | SPEC-388 Nr. 1; SPEC-341 Nr. 1 i); Startbedingung von `wave-005-iam` | Plan §2 · „am Ziel Keycloak sichtbar“; `Basiskomposition.kt` · `requireBaseStartupPorts`, `requireProvisioningStart`; `Accounts.kt` · `verified`; `PostgresRegisteredObjectStore.kt` · „nicht registrierter Objekttyp“ | ja — Start mit `account` | Lieferpunkt hängt an einer späteren Welle |
| F-2 | HIGH | „`GrantPolicy` steht in keiner Komposition mehr“ ist aus demselben Grund nicht baubar. Ohne übergebene Registry führt die Komposition nur `identity`, und mit der Policy endet der Start mit `EffectiveRoleSource`; ein bestehender Fall verlangt genau das. So laufen 36 von 84 Aufrufen im Quellsatz `durchstich` (12 Dateien mit 96 Fällen), 14 von 35 in `src/test` und die Messung. Die Ablösung dieses Aufbaus trägt slice-610, nach slice-609. | SPEC-388 Nr. 1 | Plan §2 · „`GrantPolicy` steht in keiner Komposition mehr“; `BasiskompositionTest.kt` · „Modellpolicy in Bestandsprofil und Identity-Profil ohne Rolle meldet EffectiveRoleSource“ | ja — `make test` | Lieferpunkt hängt an einer späteren Welle |
| F-3 | MEDIUM | „Die Referenzanwendung liefert ein Modell … und aktiviert es“ lässt eine Aktivierung beim Start zu. Das wäre ein Startweg, der Rechte zuteilt, und verlangte einen mitgelieferten Freigabeschlüssel. Der Plan nennt auch nicht, wer das erste Modell aktiviert. | [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) Nr. 4; SPEC-384 Nr. 6 und Nr. 7 | Plan §2 · „und aktiviert es“ | nein — Review | Startweg mit Rechten nicht ausgeschlossen |
| F-4 | MEDIUM | §3 hat weder Zellen noch Satztabelle noch rote Mutationen. Der Bau kann grün enden, obwohl eine Komposition mit Rolle still auf `GrantPolicy` zurückfällt: Kein geplanter Fall prüft das. | Reviewer-Skill, „Tragende Stelle ohne Fall“ | Plan §3 | ja — Zellen Z-1 bis Z-9 | Tragende Stelle ohne Fall |
| F-5 | MEDIUM | Zwei Fixtures säen ihren Bestand über eine zweite Komposition mit abgeschalteter Policy (`composition(false)`). Mit dem Schalter entfällt dieser Weg; ein Modell vor dem Säen verschiebt in `MutationRightsFixture` die Modellversionen der Fälle. Der Plan nennt den Umbau nicht. | Plan §3 vollständig | `MutationRightsFixture.kt`, `ProzessRechteFixture.kt` · „composition(false).use { setup“ | ja — `make e2e-embedded` | Umbau der Fixtures nicht geplant |
| F-6 | MEDIUM | DoD 3 verlangt ein Fixture nach SPEC-083, das in diesem Slice kein Lauf ausführt: `tests/e2e/`, sein Schema und ein Runner fehlen, und E2E-042 läuft allein in `distributed`. Ein falsches Orakel fiele erst in Welle 007 auf. | SPEC-083, SPEC-084, SPEC-085 | Plan §2, dritter Liefer-Punkt; §3 · „`tests/e2e/`“ | nein — kein Lauf | Artefakt ohne Lauf |
| F-7 | MEDIUM | `blf-policy` verlangt `CursorKeyProvider`, sonst scheitert die Initialisierung. Der Code prüft ihn nicht, und kein offener Slice nennt ihn. DoD 1 sagt „die beim Kompositionsstart erforderlichen Verträge“ zu. | SPEC-388 Nr. 1; SPEC-387 Nr. 7 c) | Plan §2 · „erforderlichen Verträge“; `EngineInitializationPorts.kt` | ja — Fall in `make test` | DoD sagt mehr zu als der Plan baut |
| F-8 | LOW | Ist-Angaben überholt oder unvollständig: Die Gegenprobe zum Zielattribut fehlt, der gebaute Fall prüft nur `ALLOW`; der Rechtevergleich, der Prozessweg bis zur Rolle und das Nachholen mit und ohne entfernte Zeile sind dagegen gebaut. „Berührte Spec-Stellen“ nennt SPEC-382, 385, 386 und 388 nicht. | Plan §1 | `TenantPolicyGraphDurchstichTest.kt` · „app.decide("relation.create", target)“; `ProzessUrheberDurchstichTest.kt`; `RecalculationCatchupDurchstichTest.kt` | nein — Review | Ist-Stand im Plan überholt |
| F-9 | LOW | Berührungen fehlen in §3 und §4: slice-280, 316, 572 und 615 ändern `Basiskomposition.kt` und meist `soll.tsv`; slice-742 ändert `NeuberechnungTest.kt`, `ProzessTest.kt` und `docs/user/komposition.md`. | Plan §4 | Plan §3 und §4 | nein — Review | Gemeinsame Dateien nicht benannt |

## Schnittvorschlag

| Teil | Inhalt | Ort |
|---|---|---|
| A = slice-073 | Jede Komposition mit registrierter Rolle bindet die ausgelieferte Policy; Modell der Referenzanwendung; Gegenprobe zum Ziel; Relationswechsel → Wert → Rolle → Entscheid in PostgreSQL | Welle 004 |
| B = neuer Slice „E2E-042 am Kern und als Fixture“ | Fall mit Broker, Modell und Prozess in `make e2e-embedded`; daraus Fixture und Schema unter `tests/e2e/` | Welle 004, nach A; der Closure-Trigger der Welle nennt dann B statt slice-073 |
| C = neuer Slice „`GrantPolicy` ablösen und den Keycloak-Weg unter der Policy fahren“ | Umstellung der Kompositionen ohne Rolle, Keycloak unter der Policy, Entfernen von `GrantPolicy` und `grants`; löst CO-008 R-32 auf | Welle 005, nach slice-608, 609 und 610 |

A ist damit klein genug für einen Slice: Mit registrierter Rolle und ohne Policy laufen heute nur
`AccessReadDurchstichTest`, `AccessSourcesContractDurchstichTest`, `ModuleRegistryPostgresTest` und die zwei
Säwege aus F-5. Die ersten drei rufen keinen Befehl, der eine Erlaubnis braucht. Welle 004 bleibt schließbar: Ihr
Closure-Trigger verlangt Rolle und Entzug in Keycloak, nicht die Policy auf diesem Weg.

## Wortlaute

### §1, Ziel (F-1, F-2, F-8)

> **Ziel:** Jede `Basiskomposition` mit registriertem `role` entscheidet über die ausgelieferte Policy. Der Schalter
> `tenantPolicyEnabled` entfällt; maßgeblich ist allein, ob die Registry `role` führt. Ohne aktives Modell verweigert
> sie alles, worüber die Policy entscheidet, und `grants` haben dort keine Wirkung. Die Referenzanwendung führt ein
> Berechtigungsmodell für ihren Weg.
>
> **Schon gebaut:** Bindung, Rechtevergleich und Modellprüfung (hinter dem Schalter), Zuweisung und Abweisung im
> Prozess unter aktivem Modell, Nachholen mit und ohne entfernte Outbox-Zeile. **Fehlt:** die Bindung als Regelfall, das
> Modell als Datei, der `DENY`-Teil der Gegenprobe zum Ziel und der gemeinsame Weg vom Relationswechsel bis zum
> Entscheid.

Berührte Spec-Stellen: `SPEC-382` · `SPEC-384` · `SPEC-385` · `SPEC-386` · `SPEC-388` · `SPEC-126` — gelesen, nicht
geändert.

### §1, Ausschlüsse (F-1, F-2, F-3, F-6, F-7)

> - `GrantPolicy` in Kompositionen ohne registrierte Rolle und der Keycloak-Weg unter der Policy — sie brauchen `role`
>   und `account` im Betrieb und `DerivedEffectGuard` (slice-608, slice-609, slice-523) und das Ende des Aufbaus ohne
>   Typregister (slice-610). Träger: Slice C. CO-008 R-32 bleibt bis dahin offen und nennt C.
> - E2E-042 — Träger: Slice B.
> - Kein Startweg mit Rechten: Der Start der Komposition übergibt, unterschreibt und aktiviert kein Modell, und das
>   Repository führt keinen Freigabeschlüssel außerhalb der Tests.
> - `CursorKeyProvider` samt Prüfung beim Start — er dient allein den Berechtigungsabfragen. Träger: slice-514 mit
>   `PolicyQueryPort`.

In slice-514, erster Satz zu `PolicyQueryPort`, ergänzen:

> Die Komposition bindet `CursorKeyProvider`; fehlt er mit `blf-policy`, scheitert der Start mit `PORT_NOT_CONFIGURED`
> (`SPEC-388` Nr. 1).

### §2, Liefer-Punkte

> - [ ] **Bindung:** Eine Komposition mit registriertem `role` bindet die ausgelieferte Policy ohne Schalter. Ohne
>       aktives Modell ist jede Entscheidung der Policy eine Verweigerung, auch mit übergebenen `grants`. Ein fehlender
>       Pflichtvertrag aus `SPEC-388` Nr. 1 hält den Start an, außer `CursorKeyProvider` (§1).
> - [ ] **Modell:** Die Referenzanwendung führt ein Berechtigungsmodell mit Prüffällen als Datei. Es knüpft die ersten
>       Rechte an `call.permissions` und nennt die Rolle des Wegs über `permission`. Ein Principal ohne zugeordnete
>       Identität übergibt es mit zwei Unterschriften und aktiviert es über `RuleCatalogPort`, ohne Erlaubnis.
> - [ ] **Weg:** Ein Relationswechsel ändert in PostgreSQL den berechneten Wert. Der Prozess weist die Rolle zu und
>       beendet sie nach dem nächsten Wechsel. Der Entscheid der Policy folgt beiden Übergängen. Dieselbe Frage nach
>       einer Relation ergibt `ALLOW` bei passendem und `DENY` bei abweichendem Zielattribut.

### §3, Zellen (F-4)

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| Z-1 | Registry mit `role`, `grants` erlauben `object.create`, kein Modell; Principal mit `iam-admin` legt an | `ACCESS_DENIED`, kein Objekt, kein Ereignis | Bindung fällt auf `GrantPolicy` zurück | E2E |
| Z-2 | Registry ohne `role` | Start wie bisher mit `GrantPolicy` | Bedingung umgekehrt | Unit |
| Z-3 | Registry mit `role`, je ein Pflichtvertrag fehlt | `PORT_NOT_CONFIGURED` mit dem Namen des Ports, vor der ersten Verbindung | Prüfung für einen Port entfernt | Unit |
| Z-4 | Kein Modell; Principal ohne Identität übergibt und aktiviert das Modell der Referenzanwendung mit zwei Unterschriften | aktiv; danach gelingt die Anlage aus Z-1 | Aktivierung fragt die Policy | E2E |
| Z-5 | wie Z-4 mit einer Unterschrift; ferner mit zugeordneter, nicht aktiver Identität | abgewiesen und auditiert; es ist weiter kein Modell aktiv | Zahl der Unterschriften bzw. Zustand der Identität nicht geprüft | E2E, soweit nicht in `TenantModelPostgresTest` belegt |
| Z-6 | Start der Komposition mit leerem Katalog | kein aktives Modell, kein Ereignis der Aktivierung | Start aktiviert die Datei | E2E |
| Z-7 | `relation.create` bei gleicher Rolle, gleichem Zieltyp und Pfad; Zielattribut passt bzw. weicht ab; Quelle neutral | `ALLOW` bzw. `DENY` | `condition` des `target` nicht ausgewertet | E2E (`TenantPolicyGraphDurchstichTest`) |
| Z-8 | Relation der Identität wechselt auf eine Einheit mit passendem Wert, danach zurück; auslösend ist eine andere Person | Wert, Zuweisung und Entscheid `ALLOW`; danach Zuweisung beendet und `DENY` | Entzug nicht ausgeführt; Policy liest beendete Zuweisungen | E2E |
| Z-9 | wie Z-8, auslösend ist die begünstigte Person | keine Zuweisung, `OWN_ADVANTAGE_REJECTED` im Audit | Urheber der Relation fehlt im Vergleich | E2E, soweit nicht in `ProzessUrheberDurchstichTest` belegt |

### §3, Satztabelle (F-4)

| Satz | Zelle oder Ausnahme |
|---|---|
| SPEC-384 Nr. 2 a) und f): Rolle, Ziel | Z-7, Z-8 |
| SPEC-384 Nr. 5 und Nr. 6 a), c): Aktivierung ohne Erlaubnis, zwei Unterschriften, Identität | Z-4, Z-5 |
| SPEC-384 Nr. 7: ohne Modell `DENY`, kein Startweg | Z-1, Z-6 |
| SPEC-384 Nr. 8: Modell der Installation | Ausnahme: `wave-005-iam`, slice-712 |
| SPEC-385 Nr. 2: Reihenfolge der Entscheidung | Ausnahme: belegt in `blf-policy` |
| SPEC-386 Nr. 8: Urheber der gelesenen Kanten | Z-9 |
| SPEC-388 Nr. 1: Pflichtverträge | Z-3; Ausnahme `CursorKeyProvider`: slice-514 |

### §3, Umbau der Fixtures (F-5)

> `MutationRightsFixture` und `ProzessRechteFixture` säen heute mit abgeschalteter Policy. Sie legen ihren Bestand
> künftig wie `TenantPolicyGraphFixture` über `insertFixture` samt Datensätzen des Lebenszyklus an, nicht über Befehle.
> Kein Fall ändert dabei seine Erwartung oder die Version seines Modells. `GleichheitsformenStartTest` und
> `BasiskompositionTest` wählen die Policy über die Registry statt über den Schalter.

Umfang für A: Z-1, Z-4 bis Z-6, Z-8 und Z-9 in einer neuen Klasse des Quellsatzes `durchstich`, Z-7 als Ergänzung des
bestehenden Falls, zwei Fixtures im Umbau. Kein Fall aus `make keycloak-e2e-embedded` ändert sich.

### §4, Start und Berührungen (F-9)

> **Start:** slice-296 liegt auf `main`, und kein Slice in `in-progress/` hat offene Änderungen an `Basiskomposition.kt`
> außerhalb seines Zweigs.
>
> **Berührungen — wer als Zweiter auf `main` geht, zieht nach:** slice-280, 316, 572 und 615 in `Basiskomposition.kt`
> und, soweit dort genannt, `tools/repo/process-proof/soll.tsv`; slice-615 außerdem bei `PolicyQuellen.kt`. slice-742
> berührt dieser Slice nur in `harness/` und der Matrix, solange er `docs/user/komposition.md` nicht ändert.

### Slice B, Liefer-Punkte (F-6)

> - [ ] Ein Fall in `make e2e-embedded` führt mit gebundenem Broker, aktivem Modell und einem Prozess auf
>       `ObjectChanged.v2` beide Ausgangszustände aus: Outbox-Zeile vorhanden und vorher entfernt. Er belegt je Ursache
>       genau eine Aufgabe, den neuen Wert, den Wegfall des Rechts, `CAUSES_MISSING` für das späte Ereignis und keine
>       Prozessinstanz.
> - [ ] `tests/e2e/` führt Schema und Fixture E2E-042 nach `SPEC-083`. Ein Fall in `make test` prüft das Fixture gegen
>       das Schema, und der Fall oben liest Schritte und Orakel aus dem Fixture. Typen stammen aus der Beispieldomäne;
>       das Recht hängt an `call.permissions` und einer Bedingung über das berechnete Attribut, nicht an einer Rolle.

### Anwenderdokumentation

Für A ist keine Änderung nötig: `docs/user/autorisierung-einrichten.md` nennt schon das erste Modell, die zwei
Unterschriften, die Rechte über den Sicherheitskontext und die Verweigerung ohne Modell. Für die Datei des Modells
genügt ein Satz unter „Das erste Berechtigungsmodell erstellen“:

> Ein vollständiges Beispiel mit Prüffällen führt die Referenzanwendung unter `regelpakete/`. Unterschreiben Sie Ihr
> Modell mit Ihren eigenen Schlüsseln.

## Kein Rechte-Loch beim Umschalten

| Frage | Ergebnis |
|---|---|
| Ohne aktives Modell | `TenantModelPolicy` liefert `DENY`, auch bei `mutationModel` ohne Stand; für die Installation ebenso |
| Schalter falsch oder vergessen | heute möglich und still: Die Komposition läuft mit `GrantPolicy` ohne Rechtevergleich. Mit der Bindung über die Registry entfällt das; Z-1 hält es |
| Rechtevergleich ohne Modell | lässt Änderungen zu, wie SPEC-386 Nr. 1 es vorsieht; die Autorisierung davor verweigert |
| Aussperrung | keine: Übergabe mit zwei Unterschriften und Aktivierung brauchen keine Erlaubnis; die Liste der Schlüssel übergibt der Betreiber |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Vorgänger 291, 294, 298 bis 301, 321, 543 bis 545 | liegen in `done/` |
| [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md), [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) | geprüft; Widerspruch allein über F-3 möglich |
| Ausschlüsse zu Installation, IAM-Datensatzpfaden und Vertragsfällen | geprüft, ohne Befund |
| slice-616 | keine Berührung in Welle 004; er startet nach slice-508 und slice-509 |
| Bezug zu slice-512 | geprüft; bei Annahme des Schnitts nennt er B statt slice-073 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 5 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Lieferpunkt hängt an einer späteren Welle · Startweg mit Rechten nicht ausgeschlossen
· Tragende Stelle ohne Fall · Umbau der Fixtures nicht geplant · Artefakt ohne Lauf · DoD sagt mehr zu als der Plan baut
· Ist-Stand im Plan überholt · Gemeinsame Dateien nicht benannt

## Verdikt

**Baubar:** nein, in der vorliegenden Fassung. Mit dem Schnitt und den Wortlauten oben ist A baubar, sobald
slice-296 auf `main` liegt. Eine kurze Nachschau auf §1 bis §4 genügt.

**Übergabe:** an den Planner. Er zieht mit dem Schnitt auch `wave-004-kern` (Closure-Trigger und den Satz zum
gemeinsamen Rollenweg in PostgreSQL und Keycloak), die Roadmap, slice-512, slice-514 und CO-008 R-32 nach.

## Nachtrag: Nachschau

**Review-Art:** Plan, Nachschau auf §1 bis §4 · **Gegenstand:** slice-073 auf `plan-start` `9df6f07e6`; Code auf
slice-296 `a58d6f805` · **Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6

Nur gelesen: kein Gate, kein Testlauf. Grundlage ist der Bericht `2026-12-25-slice-073-plan-review.md`.

| Befund | Ausgang |
|---|---|
| F-1, F-2 (Keycloak-Weg, Entfernen von `GrantPolicy`) | behoben; Träger ist slice-769 nach slice-608 bis 610 und 523 |
| F-3 (Startweg mit Rechten) | behoben; Ausschluss in §1, Zellen Z-4 bis Z-6 |
| F-4 (Zellen, Satztabelle, Mutationen) | behoben |
| F-5 (Umbau der Fixtures) | behoben |
| F-6 (E2E-042) | behoben; Träger ist slice-768 |
| F-7 (`CursorKeyProvider`) | behoben; Träger ist slice-514 |
| F-8, F-9 (Ist-Angaben, Berührungen) | behoben |

Neue Befunde: keine.

**Verdikt:** baubar, sobald slice-296 auf `main` liegt und der Nutzer den Bau freigibt.
