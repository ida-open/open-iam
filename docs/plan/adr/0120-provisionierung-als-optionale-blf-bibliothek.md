# ADR-0120: Provisionierung als optionale BLF-Bibliothek, die IAM-Provisionierung als ihre Fachdomäne

**Status:** Accepted

**Datum:** 2026-12-17

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0018](0018-provisionierungsziele-connector-vertrag.md) Entscheidung Nr. 1 allein im Satz „Die
Zustandsmaschine ist für alle Familien dieselbe: Sie liegt im IAM-Modul `open-iam-provisioning`, der Port im
Port-Modul `open-iam-api`, beide nicht im BLF-Kern“, soweit er den Ort der Zustandsmaschine festlegt. Der gemeinsame
Connector-Vertrag am Port `ProvisioningTarget`, die Zielfamilien, der Port in `open-iam-api` und alle übrigen Zusagen
der ADR-0018 gelten fort.

**Bezug:** [`LH-FA-62`](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-17`](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-25`](../../../spec/lastenheft.md#lh-qa-25--wartbarkeit-library-first-minimale-laufzeitkopplung),
[`LH-FA-55`](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) (Restore-Sperre der
Fachdomäne `iam`);
Rahmen: [ADR-0018](0018-provisionierungsziele-connector-vertrag.md),
[ADR-0121](0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md) (Wiederanlaufsperre),
[ADR-0067](0067-port-module-und-domain-modelle.md) (Port-Module),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) (Fitness Functions)

**Schärft:** [`SPEC-674`](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
bis [`SPEC-680`](../../../spec/specification.md#spec-680--restore-sperre-je-fachdomäne),
[`SPEC-682`](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis) (Aktion `DOMAIN_PROVISIONING`),
[`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen)
Nr. 3 erster Satz,
[`LH-FA-62.a`](../../../spec/specification.md#lh-fa-62a--fachdomänenunabhängige-provisionierung), die Zeilen
`blf-provisioning-api` und `blf-provisioning` in
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix),
[`ARC-222`](../../../spec/architecture.md#arc-222), [`ARC-223`](../../../spec/architecture.md#arc-223),
[`SPEC-357`](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber)
Nr. 1 und Nr. 2 (Leser von
`settings`),
[`ARC-043`](../../../spec/architecture.md#arc-043--provisionierungszustandsmaschine)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Das Lastenheft sagt eine Provisionierung für Anwendungen ohne IAM-Fachtypen zu: eigene Ressourcenklassen, mehrere
Ressourcen je Quellobjekt, gemeinsame Ressourcen, Konflikt- und Schreibsperre, Verifikation durch Lesen,
Restore-Sperre je Fachdomäne, ohne dass die IAM-Provisionierung ihre Zusagen verliert. Nach
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md) liegt die Zustandsmaschine im IAM-Modul
`open-iam-provisioning` und ausdrücklich nicht im BLF-Kern; ihr Connector-Vertrag kennt Konten, Gruppen und
Zuordnungen einer Identität. Eine Anwendung ohne IAM-Module kann sie nicht nutzen.

Annahmen: Die Zustände und Übergänge nach `SPEC-119` Nr. 3 tragen auch ohne Identitäten; die Zielfamilien der IAM
behalten ihren Vertrag `ProvisioningTarget`.

## Entscheidung

Wir wählen **eine optionale Bibliothek `blf-provisioning` im BLF-Kern mit einem eigenen Port-Modul
`blf-provisioning-api`, die die Zustandsmaschine, die Sperren, die Prüfungen vor jedem Schreibaufruf, die Verifikation,
den Bestand und die Restore-Sperre trägt; die IAM-Provisionierung ist ihre Fachdomäne `iam` und bindet ihre
Connectoren über einen Adapter an den generischen Vertrag**.

1. `blf-provisioning-api` hängt allein von `blf-api` ab und führt den Driven Port `TargetConnector` und die Verträge
   zwischen Bibliothek und Fachdomäne. Connectoren einer Fachdomäne hängen allein davon ab.
2. `blf-provisioning` hängt von `blf-api`, `blf-model`, `blf-rules`, `blf-engine` und `blf-provisioning-api` ab, nicht
   von IAM-Modulen, Adaptern, Netzwerk- und Client-Bibliotheken. Kein Modul des Kerns hängt von einem der beiden ab.
3. Durch die Bibliothek bleibt `open-iam-api` quellen- und binärkompatibel; `ProvisioningTarget` und
   `ProvisioningOrderPort` ändern sich durch sie nicht. Die Aufträge der Fachdomäne `iam` bleiben in ihren
   Datensätzen. Die Restore-Sperre der Fachdomäne `iam` und ihre Erweiterung von `open-iam-api` um `HELD` und die
   Freigabe trägt [ADR-0121](0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md)
   (`SPEC-680` Nr. 4).
4. Garantien eines Connectors (Wiederholbarkeit, verspätete Wirkung, Lesen nach dem Schreiben, Bestand, Eigentum)
   gelten erst mit bestandenen Vertragsfällen; ohne Garantie sperrt ein unbekannter Ausgang die Ressource bis zur
   manuellen Entscheidung.
5. Alle Zielbindungen der Installation, auch die Ziele der Fachdomäne `iam`, stehen in einem Bestand; nur so greift
   die Prüfung auf überschneidende Verwaltungsbereiche über alle Fachdomänen.
6. Die Zielbindungen der Fachdomäne `iam` sind die Bindungen des Betreibers; ihre Vorlage und Freigabe ist dessen
   Übergabe, kein Principal legt sie vor. Beim Upgrade werden die bestehenden Ziele ohne weitere Freigabe übertragen und
   provisionieren weiter; allein überschneidende Ziele werden gesperrt und im Bericht der Initialisierung genannt. So
   bleibt die Zusage, dass allein der Betreiber Ort und Zugang eines Ziels festlegt, unverändert, und kein bestehendes
   Ziel hält ohne Befund an.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts ändern, die Anwendung baut ihre Provisionierung selbst | Kein Umbau, keine Migration | Die Zusage hätte keinen Träger; jede Anwendung wiederholte Lease, Fencing, Schreibsperre und Verifikation |
| B — Generische Klassen in `open-iam-provisioning` | Kein neues Modul; vorhandener Code bleibt am Ort | Eine Anwendung müsste IAM-Module einbinden; bricht die Zusage ohne IAM-Fachtypen und die Modulgrenze des Kerns |
| C — Neues eigenständiges Modul neben IAM, das die IAM-Provisionierung nicht nutzt | Kein Eingriff in die geprüfte IAM-Provisionierung | Zwei Zustandsmaschinen mit denselben Regeln driften; Fehler würden doppelt behoben oder nur einmal |
| **D — Bibliothek im BLF-Kern mit eigenem Port-Modul, IAM als Fachdomäne (gewählt)** | Eine Zustandsmaschine für beide; der Kern bleibt ohne Netzwerk nutzbar; Port-Module wie in ADR-0067 | Migration der IAM-Provisionierung auf die Bibliothek; ein Adapter übersetzt zwischen `ProvisioningTarget` und `TargetConnector`; neuer Signaturstand |

## Konsequenzen

- Positiv: Eine Anwendung ohne IAM-Module provisioniert eigene Ressourcen mit denselben Schutzgrenzen; Fehler der
  Zustandsmaschine werden an einer Stelle behoben.
- Negativ: Die Herauslösung berührt die geprüfte IAM-Provisionierung; ihre Vertrags- und E2E-Fälle müssen nach der
  Migration unverändert bestehen.
- Folgepflicht: Fitness Functions nach dem Abschnitt unten; Fälle `PRV-CT` und `PTC-CT` im Testkit; Untergrenzen der
  Abdeckung der neuen Module aus dem ersten Lauf; Signaturstand von `blf-provisioning-api`.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| a-check | `ARCH-NEG-38`: Import aus `io.github.pt9912.openiam.iam` in Haupt- oder Build-Quellen von `blf-provisioning-api` oder `blf-provisioning`, oder eine Projektkante außerhalb der Matrix | `make architecture-check` |
| a-check | `ARCH-NEG-39`: Projektkante eines Kern-Moduls (`blf-api`, `blf-model`, `blf-rules`, `blf-engine`, `blf-process`, `blf-catalog`, `blf-security`, `blf-policy`, `blf-decision`) auf eines der beiden | `make architecture-check` |
| Testkit | `PRV-CT-01` bis `PRV-CT-27`, `PTC-CT-01` bis `PTC-CT-05` | `make test` |
| Signaturstand | Textstand von `blf-provisioning-api`; `open-iam-api` durch die Bibliothek unverändert | `make port-signaturen-check` |

Die Beispiele der beiden Regeln entstehen mit den Modulen (`make architecture-fixtures`); bis dahin hält das Review
die Grenze.

## Re-Evaluierungs-Trigger

- Ein Vertrags- oder E2E-Fall der IAM-Provisionierung scheitert nach der Migration allein wegen der Bibliothek, und
  kein Adapter kann ihn ohne Änderung von `open-iam-api` halten.
- Eine Fachdomäne braucht eine Zustandsmaschine mit anderen Zuständen als `SPEC-119` Nr. 3 und `HELD`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-17 | Proposed | Festlegungen zur fachdomänenunabhängigen Provisionierung |
| 2026-12-18 | Accepted durch den Menschen; Index führt ADR-0018 als teils abgelöst | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
