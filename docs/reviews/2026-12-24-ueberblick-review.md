# Review-Report: Anwenderseite „Überblick“ (Entwurf) — 2026-12-24

**Review-Art:** Code — Aussagen und Schaubilder des Entwurfs gegen den gebauten Code.

**Gegenstand:** Entwurf für `docs/user/ueberblick.md`, noch nicht committet; verglichen mit `main` bei `6d89b3191`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Auftrag: einfache Sprache, in den Schaubildern nur Gebautes; ein Slice-Plan liegt nicht vor
- `Basiskomposition`, Regelpaket `anzeigename-1.1.0.json`, `GanzerWegTest`
- Hauptquellen unter `blf/core`, `blf/ports`, `blf/adapters`, `iam/application`, `iam/ports`, `iam/adapters`
- `AGENTS.md` (Hard Rules), [MR-002](../../harness/conventions/MR-002-dokumentation-nach-zielgruppe.md)

Der Vergleich ist Lesen des Codes; kein Test und kein Gate lief. Die Ersatzwortlaute gingen mit der Übergabe an den
Verfasser.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | „Was noch fehlt“ nennt fehlende Module, Anfragen und Rezertifizierung. Es fehlt, dass viele Ports der Verwaltung keine Umsetzung haben, etwa `RoleCatalogPort`, `RoleAssignmentPort`, `IdentityLifecyclePort`, `TenantAdministrationPort`, `ProvisioningOrderPort`, `AuditQueryPort` und `PolicyQueryPort`. | Auftrag „nur Gebautes“ | Entwurf Z. 118–121; `iam/ports`, `blf/ports` | ja — Suche nach den Portnamen in den Hauptquellen außerhalb der Ports und Testkits | Stand unvollständig genannt |
| F-2 | MEDIUM | Im ersten Schaubild erreicht nur der Kern Datenhaltung und Ablage. Die IAM-Module rufen beide Ports auch selbst. | Auftrag „jeder Pfeil“ | Entwurf Z. 43–44; `MarkArchiveDelivery`, `AccountExemptionArchiveReplay`, `AssignmentGate`, `OrderProcessor` | ja — Importe dieser Klassen | Pfeil weicht vom Code ab |
| F-3 | MEDIUM | „bleibt der Auftrag stehen und wird wiederholt“ nennt keine Grenze. Nach acht lesenden Wiederholungen geht der Auftrag nach `QUARANTINED` und läuft nicht mehr selbst weiter. | Auftrag „jede Aussage“ | Entwurf Z. 96–97; `OrderStateMachine` · `MAX_READ_RETRIES = 8`, `retryRead` | ja — Lesen von `retryRead` | Zusage ohne ihre Grenze |
| F-4 | MEDIUM | „die Rolle kommt in Keycloak an“, „Rolle eintragen“, „Rolle ist da“: Übertragen werden die abgebildeten Rechte der Rolle, nicht die Rolle. Aus der Rolle `berichte` wird im Test die Realm-Rolle `viewer`; ein fehlendes Konto entsteht dabei. | Auftrag „jeder Pfeil“ | Entwurf Z. 62, 86, 88; `DesiredStateRecorder` · `desired`, `Basiskomposition` · `keycloakBinding`, `GanzerWegTest` · `walk` | ja — `make keycloak-e2e-embedded` | Pfeil weicht vom Code ab |
| F-5 | LOW | Die Notiz stellt die Berechtigungsprüfung vor die Transaktion; sie läuft in ihr. | Auftrag „jeder Pfeil“ | Entwurf Z. 76; `ObjectComponent` · `step.authorize(tx, caller, questions)` | ja — Lesen von `update` | Pfeil weicht vom Code ab |
| F-6 | LOW | „die Ausgänge der Aufträge stehen im Audit“ gilt allgemein nur für die Provisionierung. Eine Prozessinstanz, die nach `FAILED` geht, schreibt außer bei fehlender Herkunft kein Ereignis. | Auftrag „Was steht im Audit?“ | Entwurf Z. 99; `OrderWriter`, KDoc `ProcessKernel` „Grenze“ | ja — Lesen der Stellen | Zusage ohne ihre Grenze |
| F-7 | LOW | „läuft sie nach dem Neustart weiter“ verschweigt, dass die Anwendung die Worker selbst startet. Ohne sie bleibt die Folgearbeit liegen. | Auftrag „versteht es jemand Fremdes?“ | Entwurf Z. 92–95; `Basiskomposition` · `worker`, `processWorker`, `provisioningWorker` | ja — KDoc „gestartet wird er vom Aufrufer“ | Zusage ohne ihre Grenze |
| F-8 | LOW | „Rolle zuweisen“ zeigt auf „Objekte“. Die Zuweisung schreibt `open-iam-access`, im ersten Schaubild „Rollen und Zuweisungen“. | Auftrag „jeder Pfeil“ | Entwurf Z. 69, 82; `AssignmentGate` | ja — Lesen von `write` | Pfeil weicht vom Code ab |
| F-9 | INFO | Die nummerierten Schritte 3 bis 7 lesen sich als feste Folge. Neuberechnung und Prozess laufen in getrennten Workern ohne Reihenfolge. | Auftrag „Reihenfolge“ | Entwurf Z. 78–82; `RecalculationWorker`, `ProcessWorker` | ja — Lesen | Pfeil weicht vom Code ab |
| F-10 | INFO | „Typen für Identität, Rolle und Konto“ lässt die mitgelieferten Typen `org_unit` und `access_offer` weg. | Auftrag „Mitgeliefert“ | Entwurf Z. 111; `IdentityTypes`, `AccessTypes` | ja — `@ObjectType` | Stand unvollständig genannt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Folgearbeit der Objektänderung | bestätigt: `ObjectWriteEffects.write` legt Ereignis und Neuberechnungsauftrag in derselben Transaktion an, `OutboxEventWriter.append` ruft darin `ProcessStarter`. Bei Zustellung über einen Broker, die die Anwendung eigens bindet, entstehen beide erst beim Empfang |
| Auslöser des Prozesses | bestätigt: `rolle_bei_aenderung` hört auf `ObjectChanged.v2` mit `UPDATED` an `identity`, nicht auf die Neuberechnung |
| Auftrag für das Ziel | bestätigt: `AssignmentGate` ruft `DesiredStateParticipant.changed` mit der Transaktion der Zuweisung; `DesiredStateRecorder` fügt den Auftrag darin ein |
| Lesen, Schreiben, Lesen am Ziel | bestätigt: `OrderProcessor` liest, ruft bei Abweichung `apply` und liest erneut; `VERIFIED` erst danach |
| Audit | bestätigt für Objektänderung, zurückgeschriebenen Wert, Zuweisung und Ausgang der Provisionierung |
| Module ohne Quellcode | bestätigt: jedes genannte Modul hat keine Kotlin- oder Java-Datei im Hauptquellsatz; kein weiteres Adaptermodul ohne Code fehlt in der Liste |
| Übrige Zeilen der Tabelle „Mitgeliefert / Von Ihnen“ | geprüft, ohne Befund |
| „noch kein Release“ | bestätigt: kein Tag im Repository, M5 der Roadmap ist offen |
| Links und Anker | alle lösen relativ zu `docs/user/` auf |
| Mermaid | beide Schaubilder mit dem lokal vorhandenen Mermaid 11.16.0 geparst und gezeichnet, ohne Fehler; die Fassung von GitHub ist nicht geprüft |
| Zeilenlänge | nur Tabellenzeilen über 120 Zeichen |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Stand unvollständig genannt · Pfeil weicht vom Code ab · Zusage ohne ihre Grenze

## Verdikt

**Merge-blockierend:** ja — F-1 bis F-4 sind sachlich falsche oder irreführend unvollständige Aussagen auf einer Seite,
die den gebauten Stand zeigen soll. Alle sind mit Textänderungen behebbar. F-5 bis F-10 blockieren nicht.

**Übergabe:** Befunde und Ersatzwortlaute gehen an den Verfasser. Der Report ersetzt keine Verifikation.
