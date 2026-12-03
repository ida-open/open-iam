# ADR-0066: SAP SuccessFactors als führende Quelle und Zielsystem

**Status:** Proposed

**Datum:** 2026-12-01

**Autor:** Claude Code

**Bezug:**
[`LH-FA-53`](../../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle),
[`LH-FA-54`](../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel),
[`LH-RB-17`](../../../spec/lastenheft.md#lh-rb-17--sap-successfactors-schnittstelle),
[`LH-QA-41`](../../../spec/lastenheft.md#lh-qa-41--reproduzierbare-sap-successfactors-integrations-e2e),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-45`](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md),
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md),
[ADR-0024](0024-testumgebungen-der-cloud-ziele.md),
[ADR-0051](0051-fuehrende-quellen-und-bestandsaufnahme.md)

**Schärft:**
[`SPEC-505`](../../../spec/specification.md#spec-505--sap-successfactors-zugang-feldadressen-abruf-und-grenzen),
[`SPEC-506`](../../../spec/specification.md#spec-506--quell-adapter-für-sap-successfactors),
[`SPEC-507`](../../../spec/specification.md#spec-507--connector-für-sap-successfactors),
[`SPEC-508`](../../../spec/specification.md#spec-508--sap-successfactors-testumgebung-pflichtfälle-und-gates),
[`SPEC-509`](../../../spec/specification.md#spec-509--kein-kreislauf-zwischen-führender-quelle-und-ziel),
[`SPEC-358`](../../../spec/specification.md#spec-358--port-der-führenden-quelle-und-csv-adapter),
[`SPEC-225`](../../../spec/specification.md#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund),
[`SPEC-452`](../../../spec/specification.md#spec-452--abbildung-eines-ziels-schema),
[`SPEC-450`](../../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen)
(Nr. 1 Typ von `writtenFields`, Nr. 2 `runDate`, Nr. 3 Bedeutung von `writtenFields`),
[`SPEC-359`](../../../spec/specification.md#spec-359--lauf-einer-führenden-quelle) (Nr. 8 `runDate` des Laufs),
[`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen) i) (4),
[`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) (Nr. 10, Zeile SuccessFactors),
[`SPEC-451`](../../../spec/specification.md#spec-451--provisionierungsauftrag-datensatz-und-persistenz)
(Nr. 4, `targetType` des Paars),
[`SPEC-212`](../../../spec/specification.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers)
(Zeile SuccessFactors, Pflichtkonfiguration des OAuth-Clients),
`ARC-113`, `ARC-114`

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

SAP SuccessFactors soll führende Quelle und Zielsystem sein. Es ist ein Personalsystem: Ein falsches Schreiben ändert
Stammdaten, aus denen andere Systeme Beschäftigung, Anmeldung und Rechte ableiten. Welche Objekte und Felder die
dienstliche E-Mail-Adresse, den Benutzernamen oder eigene Angaben tragen, ist je Anwender verschieden. Einen
Test-Mandanten gibt es nicht; Grundlage ist allein das API-Handbuch (Belege unten).

Zwei Befunde prägen die Wahl. `upsert` legt an, was fehlt, meldet Fehler je Satz bei erfolgreicher Antwort und löscht
mit `purgeType=full` Zeitscheiben. Und die Regeln für Zielsysteme kennen ein Ziel, das allein ändert, nur zum Teil:
Dass dort nur die genannten Operationen Gegenstand sind, ist schon möglich; Lebenszyklus, Löschen einer Identität und
der Entzug eines Werts setzen aber voraus, dass ein Ziel deaktivieren, entziehen oder löschen kann.

## Entscheidung

Wir wählen **zwei eigene Artefakte über die OData-Schnittstelle, mit Feldadressen aus der Abbildung statt fester
Felder, einem Connector, der allein ändert, und einer produktneutralen Kreislaufsperre**.

1. **Artefakte:** `open-iam-source-successfactors` hinter `IdentitySource` und
   `open-iam-connector-successfactors` hinter `ProvisioningTarget`.
2. **Anmeldung:** ausgeliefert OAuth 2.0 mit SAML-Assertion, die das Artefakt mit einem Schlüssel aus dem
   `SecretProvider` signiert; jede andere Tokenquelle, auch ein Identity Provider oder OpenID Connect, bindet die
   Anwendung. Das Handbuch empfiehlt die Assertion eines Identity Providers; ein ausgelieferter Weg dorthin setzte ein
   bestimmtes Produkt voraus. Der beschriebene OpenID-Connect-Weg braucht Benutzername und Passwort eines Benutzers und
   wird deshalb nicht ausgeliefert.
   Pflichtkonfiguration und Voraussetzung: Je Quelle und Ziel ein eigener OAuth-Client, mit „Bind to Users“ allein an
   die technische Identität gebunden, ohne „technical user“ im Sinn des Handbuchs. Ohne diese Bindung kann, wer den
   privaten Schlüssel hat, eine Assertion für jeden Business-Benutzer signieren; die Rechtebegrenzung der Identität
   wirkte dann nicht. Das System prüft die Bindung nicht.
3. **Felder:** Die Abbildung nennt Entität, Eigenschaft und Auswahl. Fest sind allein die Schutzregeln. Voreinstellungen
   gibt es nur für Belegtes (Beschäftigungsklassen `ST` und `GA`, Personenkennung als übliches Abgleichsmerkmal).
   Geprüft wird gegen die Metadaten beim Lauf bzw. Auftrag, nicht beim Vorlegen: `checkMapping` bleibt rein.
4. **Allein ändern:** keine Anlage, Deaktivierung oder Löschung von Beschäftigten und Benutzern, kein Entfernen eines
   Werts. `User` wird mit `MERGE` geschrieben, alles andere mit `upsert` ohne `purgeType`. Zeitlich gestaffelte Objekte
   und die Objekte, die Person und Beschäftigung begründen, sind nicht schreibbar: Ein Schreiben dort legte Zeitscheiben
   oder Beschäftigungen an.
5. **Ausnahmen in den Zusagen:** Der Lebenszyklus wirkt in diesem Ziel nicht, seine Konten hindern das Löschen einer
   Identität nicht, und ein Attribut ohne Wert ändert nichts. Sie gelten eng für dieses Ziel: Sie hängen am
   vorbehaltenen `targetType` `successfactors`, den das Paar festhält. Eine Meldung eines Connectors, aus der sie
   folgten, gibt es nicht; ein allgemeines Merkmal hielte bei einem eigenen Connector Entzüge an und höbe Löschsperren
   auf. Grundmenge und Schreiben schließen Bewerber (`hiringNotCompleted`) und inaktive Benutzer aus; ein Mandant ohne
   erkennbare Beschäftigungsverhältnisse führt zum Fehler, nie zu einem leeren Erfolg.
6. **Kreislauf:** Adapter und Connector nennen Feldschlüssel; das Framework weist Überschneidungen bei Vorschlag und
   Freigabe auf beiden Seiten ab. Was nicht nachweislich verschieden ist, gilt als gleich.
7. **Testumgebung:** eine eigene Emulation (Attrappe), bis es einen Test-Mandanten gibt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun: Anwender schreiben Adapter und Connector selbst | Keine Zusage über ein System ohne Test-Mandanten | Die Entscheidung, SuccessFactors zu liefern, bliebe unerfüllt; jeder Anwender trüge die Schutzregeln selbst |
| B — Allein Quelle, kein Zurückschreiben | Kein Schreibweg ins Personalsystem, keine Ausnahmen in Lebenszyklus und Löschen | Dienstliche Adresse und Benutzername blieben Handarbeit; entschieden ist anders |
| C — Fester Feldsatz (dienstliche E-Mail, Benutzername, Name, Eintritt, Austritt) | Wenig zu konfigurieren, jeder Fall prüfbar | Auswahlwerte und eigene Felder sind je Mandant verschieden; ein fester Wert wäre geraten |
| D — Generischer HR-REST-Connector mit deklarativer Beschreibung | Weitere Produkte ohne Code | Seitenfolge, Zeitbezug, `upsert`-Verhalten und Sperren sind produktspezifisch und sicherheitswirksam; weitere HR-Systeme sind nicht entschieden |
| E — SCIM-Schnittstelle des Anbieters für Benutzer | Standard, vorhandener Connector | Trägt Beschäftigungs- und Personendaten der Quelle nicht; legt Benutzer an |
| **F — Eigene Artefakte, Feldadressen, nur Ändern (gewählt)** | Folgt dem Mandanten des Anwenders; Schutzregeln an einer Stelle | Fehler in der Abbildung zeigen sich teils erst beim Auftrag; Auswahl und Metadaten machen Adapter und Emulation aufwendiger |

## Konsequenzen

- Positiv: Quelle und Rückschreiben ohne Annahme über die Konfiguration eines Mandanten; ohne `purgeType`, ohne
  `operation` und ohne die gesperrten Objekte legt ein Schreiben nach dem dokumentierten Verhalten weder
  Beschäftigungen an noch löscht es Zeitscheiben. Ob ein `upsert` zu einer fehlenden Person scheitert, sagt das
  Handbuch nicht; der Connector liest vorher.
- Negativ, Preis der Attrappe: Sie belegt allein, was das Handbuch sagt, und nimmt für Nicht-Dokumentiertes Fälle an
  ([`SPEC-505`](../../../spec/specification.md#spec-505--sap-successfactors-zugang-feldadressen-abruf-und-grenzen)
  Nr. 8). Trifft eine Annahme nicht zu, kann beim Lesen ein Austritt ausbleiben oder eine Person als verschwunden
  erscheinen und beim Schreiben ein Wert im Personalsystem falsch stehen; begrenzt wird das durch Schutzschwellen,
  Übernahme nach Bestätigung, Freigabe durch eine zweite Person und die gesperrten Objekte. Vor dem produktiven Einsatz
  prüft der Anwender die Fälle an einem eigenen Test-Mandanten (Anwenderdokumentation).
- Negativ: Mandanten ohne Employee Central werden nicht bedient. Grundmenge, Eintritt und Austritt und der Ausschluss
  von Angehörigen stützen sich auf dessen Objekte; ein zweiter Weg allein über `User` hätte für Austritt und Zeitbezug
  keinen Beleg.
- Negativ: Die Kreislaufsperre ist vorsichtig und weist auch Fälle ab, in denen keine Schleife entstünde (etwa die
  Auswahl nach `isPrimary` gegen eine Art). Übertragungen innerhalb des Zielsystems erkennt sie nicht.
- Negativ: Drei Stellen des Frameworks ändern sich für alle: `IdentitySource` bekommt `fieldKeys`, die Spalten bei
  `open` (`SourceRequest` mit der Austrittsspalte und dem Tag des Laufs) und `defect`; `MappingCheck` bekommt
  `writtenFields`, `TargetPair` `targetType`, `TargetRef` den Tag des Versuchs (`runDate`).
- Negativ: Die Bindung des OAuth-Clients, die Rechte der Identität und das Ansichtsrecht auf `hiringNotCompleted`
  bleiben Sache des Betreibers. Eine eigene Implementierung unter dem vorbehaltenen `targetType` erkennt das Framework
  nicht. Ein vollständig leerer Mandant ist für den Adapter von einem ohne Employee Central nicht zu unterscheiden.
- Folgepflicht: Adapter, Connector, Emulation und die Targets `successfactors-e2e-embedded` und
  `successfactors-e2e-distributed` entstehen im Adapter-Slice.
- Folgepflicht gegenüber [ADR-0018](0018-provisionierungsziele-connector-vertrag.md) und
  [ADR-0026](0026-lebenszyklus-der-identitaet.md): Nr. 4 und die Ausnahmen aus Nr. 5 qualifizieren für das Ziel
  `successfactors`
  - ADR-0018 Nr. 1 (ein Vertrag für alle Familien: Dieses Ziel ändert allein, ohne Anlage, Deaktivierung und Löschung;
    Grundlage ist Nr. 4),
  - ADR-0018 Nr. 31 (die Rücknahme eines Werts ist ein Entzug: Dieses Ziel entfernt keinen Wert),
  - ADR-0026 Nr. 2 und Nr. 4 (Übergänge und Ableitung: Der Lebenszyklus wirkt in diesem Ziel nicht),
  - ADR-0026 Nr. 8 (Löschen mit verwalteten Konten: Die Konten dieses Ziels hindern das Löschen nicht).

  Beide ADRs nennen die Pflicht von ihrer Seite und treffen die Ausnahmen nicht. Wird ADR-0066 vor ihnen angenommen,
  trägt sie die Qualifikation. Ist eine von ihnen vorher angenommen, geschieht die Qualifikation ihrer Nummern durch
  eine Folge-ADR mit `Supersedes` auf die Vorgängerin; sie führt die Nummern auf, die sie für das Ziel
  `successfactors` qualifiziert. Eine angenommene ADR wird nicht überschrieben. Die Qualifikation von ADR-0018 Nr. 1
  beruht auf Nr. 4, die von ADR-0018 Nr. 31 auf Nr. 4 und Nr. 5 und die der übrigen Nummern auf Nr. 5. Entfallen die
  Ausnahmen aus Nr. 5, bleibt allein die Qualifikation von ADR-0018 Nr. 1 bestehen.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| E2E gegen die Emulation | `SF-E2E-001` bis `SF-E2E-019`, Journal aller Aufrufe ([`SPEC-508`](../../../spec/specification.md#spec-508--sap-successfactors-testumgebung-pflichtfälle-und-gates)) | `make successfactors-e2e-embedded`, `make successfactors-e2e-distributed` (noch nicht vorhanden) <!-- d-check:ignore (geplante Targets) --> |

## Re-Evaluierungs-Trigger

- Ein Test-Mandant steht bereit: die Annahmen aus `SPEC-505` Nr. 8 prüfen und die Emulation angleichen.
- Ein neuer Stand des Handbuchs ändert Anmeldung, Seitenfolge, `upsert`, `MERGE` oder Grenzen, oder kündigt die
  OData-Schnittstelle Version 2 ab.
- Ein Weg zu einem Zugriffstoken ohne Passwort und ohne signierende Anwendung ist dokumentiert (etwa
  Client-Credentials).
- Ein weiteres Personalsystem wird entschieden (Alternative D neu prüfen).

## Belege

[`belege/0066/`](belege/0066/): Auszüge aus dem API-Handbuch je zitierter Seite.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-01 | Proposed | — |
| 2026-12-03 | Nachzug, weiter Proposed: Folgepflicht gegenüber ADR-0018 und ADR-0026 mit Nummern; `Schärft:` um SPEC-450, SPEC-359, SPEC-125, SPEC-137, SPEC-451, SPEC-212 | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
