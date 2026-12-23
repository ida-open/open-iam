# ADR-0178: Der Typ der Stellvertretungen als eigenes Typartefakt von `blf-decision`

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-58](../../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung) b),
[LH-FA-01](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[LH-QA-15](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[ADR-0002](0002-code-first-objektmodell.md), [ADR-0119](0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) —
ergänzt, nichts davon abgelöst

**Schärft:** [SPEC-253](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung) Nr. 1, 10 bis 12,
[SPEC-646](../../../spec/specification.md#spec-646--modul-blf-decision-ports-und-abhängigkeiten) Nr. 1,
[SPEC-648](../../../spec/specification.md#spec-648--entscheidungsmodell-und-auswertung) Nr. 1,
[SPEC-107](../../../spec/specification.md#spec-107--blf-modulmatrix),
[SPEC-059](../../../spec/specification.md#spec-059--maven-artefaktkatalog-und-publikationsstatus),
[SPEC-279](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 2,
[SPEC-283](../../../spec/specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 6; Sicht:
`ARC-063`, `ARC-215`

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Das optionale Modul `blf-decision` führt Stellvertretungen als Objekte des verwalteten Typs `decision_delegation`. Die
Spezifikation widerspricht sich dabei an zwei Stellen:

- `SPEC-646` Nr. 1 e) und `SPEC-648` Nr. 1 e) nennen den Typ verwaltet. `SPEC-253` Nr. 12 d) zählt die verwalteten Typen
  abschließend auf und nennt ihn nicht. Nach dem Wortlaut endet jede Initialisierung mit diesem Typ mit
  `TYPE_REGISTRATION_INVALID`.
- `SPEC-646` Nr. 1 e) legt das Typmodul als Paket in `blf-decision`. `SPEC-253` Nr. 1 verlangt für ein Typmodul eine
  eigene Bibliothek mit eigenem Artefakt, die allein von den Annotationen in `blf-api` abhängt; `blf-decision` hängt
  auch von `blf-model`, `blf-rules` und `blf-engine` ab.

Noch gibt es weder das Modul noch den Typ im Code. Die Korrektur kostet jetzt keine Migration.

## Entscheidung

Wir wählen **ein eigenes Typartefakt `blf-decision-types` und die Aufnahme von `decision_delegation` in die Liste der
verwalteten Typen**, weil damit die Regeln für Typmodule und verwaltete Typen ohne Ausnahme gelten.

1. `blf-decision-types` deklariert allein `decision_delegation`, hängt allein von `blf-api` ab und gehört zum BLF:
   Version, BOM und Modulmatrix folgen dem BLF.
2. `decision_delegation` ist mit `@Managed` gekennzeichnet. Schreiben kann ihn allein `DecisionAdminPort`.
3. `blf-decision` verlangt den Typ. Fehlt das Artefakt, endet die Initialisierung mit `TYPE_REGISTRATION_INVALID`, wie
   bei den IAM-Modulen. `blf-decision` hat keine Projektkante auf das Artefakt; die Anwendung bindet beide ein.

Attribute, Rechte und Verhalten der Stellvertretungen bleiben, wie `SPEC-648` Nr. 1 e) sie festlegt. Kein Port, kein
Zustand und kein Fehlercode kommt hinzu. Das Lastenheft bleibt unverändert.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| Paket in `blf-decision` mit einer Ausnahme in `SPEC-253` Nr. 1 | Ein Artefakt weniger | Die Prüfung der Build-Datei greift je Modul; für dieses Typmodul hielte sie die Abhängigkeiten nicht mehr |
| Stellvertretungen als Datensatz im `RecordStore` | Kein Typ, keine Kennzeichnung | Lesen nach `SPEC-126`, Historie und Löschen eines Objekts müsste das Modul selbst nachbilden |
| Typ ohne `@Managed` | Liste bleibt unverändert | Jeder mit Schreibrecht an Objekten legte Stellvertretungen an, an der Prüfung auf eigene Gunst vorbei |
| **Eigenes Artefakt und Aufnahme in die Liste (gewählt)** | Beide Regeln gelten ohne Ausnahme; gleiche Form wie bei den IAM-Modulen | Ein weiteres veröffentlichtes Artefakt, das die Anwendung einbinden muss |

## Konsequenzen

- Positiv: Eine Installation mit `blf-decision` kann nach dem Wortlaut der Spezifikation starten.
- Negativ: Wer `blf-decision` einbindet, bindet ein zweites Artefakt ein. Vergisst er es, nennt der Startfehler den
  fehlenden Typ.
- Folgepflicht: Der Slice, der `blf-decision` baut, legt das Artefakt mit an.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| a-check | Allowlist der Build-Datei von `blf-decision-types`: allein `blf-api`; Regeln des Typmoduls (`ARCH-NEG-12`); keine Kante von `blf-decision` dorthin (`ARCH-NEG-09`) | `make architecture-check` |
| Unit-Test des Typartefakts | Der Typ trägt `@Managed` und die Attribute nach `SPEC-648` Nr. 1 e) | `make test` |
| E2E | `E2E-066` | `make e2e-embedded` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text. Stellen, die der Entwurf nicht nennt,
sind dabei nachgezogen:
[`LH-FA-01.a`](../../../spec/specification.md#lh-fa-01a--typregistrierung-und-snapshot-ableitung) Nr. 1, `SPEC-085`
(verbindliche Szenarien), `SPEC-110` (Typartefakte im `open-iam-bom`), die Zuordnung zu
[LH-FA-01](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) und
[LH-FA-58](../../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung) und in der Sicht die
Beschriftung von `ARC-063` in zwei Diagrammen.

- **SPEC-253 Nr. 1, Vorspann, zweiter Halbsatz:** „die Typartefakte der IAM-Module folgen Nr. 7, das Typartefakt
  `blf-decision-types` folgt SPEC-646 Nr. 1 e).“
- **SPEC-253 Nr. 10 d):** Der erste Satz beginnt „`role`, `account`, `org_unit`, `access_offer` und
  `decision_delegation` (SPEC-648 Nr. 1 e)) und die Relationen …“. Die Klammer der schreibenden Use Cases nennt
  zusätzlich „SPEC-648 Nr. 1 e)“.
- **SPEC-253 Nr. 11, Vorspann:** „Jedes eingebundene IAM-Modul, das an der Initialisierung teilnimmt, und `blf-decision`
  verlangen ihre Typen:“; neue Tabellenzeile: `blf-decision` mit `decision_delegation` (`blf-decision-types`).
- **SPEC-253 Nr. 12 d):** Die Aufzählung zu `@Managed` lautet „`role`, `account`, `org_unit`, `access_offer`,
  `decision_delegation`.“ Der Verweis auf den Test des Typartefakts lautet „(Nr. 7, SPEC-646 Nr. 1 e))“.
- **SPEC-646 Nr. 1 e):** „Das Artefakt `blf-decision-types` ist das Typmodul zu `blf-decision` (SPEC-253 Nr. 1), im
  Paket `io.github.pt9912.openiam.blf.decision.types`. Es hängt allein von `blf-api` ab und deklariert allein den
  verwalteten Typ `decision_delegation` (SPEC-648 Nr. 1 e)); es folgt den Regeln eines Typmoduls (`ARCH-NEG-12`). Seine
  Version folgt dem BLF (SPEC-108 Nr. 1). `blf-decision` hängt nicht von ihm ab; die Anwendung bindet beide in derselben
  Version ein. Fehlt es, gilt SPEC-253 Nr. 11 b).“ Der bisherige Satz zum Laden entfällt, weil die Initialisierung jedes
  Typmodul des Classpath lädt (`SPEC-253` Nr. 4).
- **SPEC-648 Nr. 1 e):** „aus dem Typartefakt `blf-decision-types`“ statt „aus dem Typmodul von `blf-decision`“.
- **SPEC-107:** neue Zeile nach `blf-decision`: `blf-decision-types`, Rolle „Typartefakt (Typmodul, SPEC-253 Nr. 1): Typ
  `decision_delegation` (SPEC-646 Nr. 1 e))“, erlaubt „`blf-api` (Annotationen)“, verboten „Jede andere Abhängigkeit;
  Logik“. In der Zeile `blf-decision` entfällt „Typmodul mit `decision_delegation` (SPEC-646 Nr. 1 e));“. Der Absatz
  nach der Tabelle beginnt: „Außer `blf-decision-types` stehen Typmodule (SPEC-253 Nr. 1) nicht in dieser Matrix:“.
- **SPEC-059:** „Die Matrix SPEC-107 führt die funktionalen Artefakte des BLF, darunter …, und ein BOM“. Die Zahl
  entfällt; genannt sind 19, die Matrix führt ohne BOM 23.
- **SPEC-279 Nr. 2:** Die Zeile „Deklaration ohne Rolle im Hexagon“ nennt zusätzlich `blf-decision-types` (SPEC-646 Nr.
  1 e)). Der Paketname folgt der Regel in f) und ist dort keine Abweichung.
- **SPEC-283 Nr. 6 d):** „die Typartefakte, die ihre eingebundenen Module verlangen (SPEC-253 Nr. 11)“ statt
  „IAM-Module“.

Unverändert bleiben `SPEC-060` (das BOM führt jedes JAR der Matrix), `SPEC-061` (das Typartefakt gehört nicht zum Kern)
und die Verfahren in `SPEC-076`. Die Sollformen, die `SPEC-076` und `SPEC-279` Nr. 2 für ein neues Modul verlangen, und
die Untergrenze der Abdeckung nach `SPEC-539` ergänzt der bauende Slice.

## Fälle

| Fall | Inhalt |
|---|---|
| `E2E-066` | (a) Eine Installation mit `blf-decision` und `blf-decision-types` endet `READY`. (b) Anlegen, Ändern und Löschen einer Stellvertretung über den Objektport: `MANAGED_TYPE_WRITE_REJECTED` ohne Mutation; Anlegen über `DecisionAdminPort.delegate` gelingt. (c) Ohne `blf-decision-types`: `TYPE_REGISTRATION_INVALID` mit `decision_delegation` in `parameter` |
| `E2E-060` | Unverändert: Ein Typmodul der Anwendung mit `@Managed` wird abgewiesen |
| Test des Typartefakts | Kennzeichnung `@Managed` und genau die Attribute nach `SPEC-648` Nr. 1 e) |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| `decision_delegation` fehlt in der Liste der verwalteten Typen | `E2E-066` (a) |
| Der Typ trägt kein `@Managed` | `E2E-066` (b), Test des Typartefakts |
| `blf-decision` verlangt den Typ nicht | `E2E-066` (c) |
| Die Build-Datei von `blf-decision-types` nennt `blf-model` | `make architecture-check` |

## Sicht

- `ARC-063`: „je eines der Anwendung, der IAM-Module mit Typen und der Entscheidungskomponente (Typartefakte)“.
- `ARC-215`: zusätzlich „den Typ der Stellvertretungen führt ein eigenes Typartefakt
  ([`ARC-063`](../../../spec/architecture.md#arc-063))“.
- Abschnitt „Typregistrierung und Persistenzschema“, erster Satz: „in den Typmodulen der IAM-Module und der
  Entscheidungskomponente“.

## Gesucht nach

`decision_delegation`, `decision.types`, `Typartefakt`, `Typmodul`, `-types`, `blf-decision`, `Artefakte`, in
Spezifikation, Sicht, ADRs und Plänen. Gelesen: `SPEC-059` bis `SPEC-062`, `SPEC-076`, `SPEC-107`, `SPEC-108`,
`SPEC-110`, `SPEC-200`, `SPEC-201`, `SPEC-253` Nr. 1, 7, 10 bis 12, `SPEC-256` Nr. 1, `SPEC-279` Nr. 1, 2 und 5,
`SPEC-283` Nr. 6, `SPEC-428` Nr. 3, `SPEC-646` Nr. 1, `SPEC-647`, `SPEC-648` Nr. 1, die Fälle `E2E-060` und
`LIB-E2E-003`, `ARC-063`, `ARC-215`.

## Trigger für Re-Evaluierung

- Ein weiteres Modul des BLF braucht einen eigenen verwalteten Typ. Dann ist zu prüfen, ob die Liste der verwalteten
  Typen je Modul geführt wird. Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`.
- 2026-12-23: `Accepted` durch den Operator.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
- Die Make-Targets der Fitness-Function-Tabellen nennen den Soll-Zustand der Gates
  ([`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)); ob ein Target existiert, sagt
  `make help`, und seine Bindung steht in [`harness/README.md`](../../../harness/README.md#sensors-feedback-gates)
  §Sensors.
