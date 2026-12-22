# ADR-0154: Connector-Identität und Version in der Zielbindung

**Status:** Accepted

**Datum:** 2026-12-22

**Autor:** Codex (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), i), l),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs),
[LH-FA-17](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) i), p),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md) (ergänzt).

**Schärft:** [LH-FA-62.a](../../../spec/specification.md#lh-fa-62a--fachdomänenunabhängige-provisionierung),
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 3 und 4,
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3 und 5,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 a), 3,
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1 und 2,
[SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
[ARC-222](../../../spec/architecture.md#arc-222), [ARC-223](../../../spec/architecture.md#arc-223).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Fachdomäne kann ihren eigenen Connector unabhängig vom Framework veröffentlichen. Die freigegebene Zielbindung
enthält bisher Zielart und Verwaltungsbereich, aber keine Identität der tatsächlich eingebundenen Umsetzung.
Die bestehende Zusage verlangt eine freigegebene technische Ausführung und belegte Garantien im konkreten
Zielprodukt- und Konfigurationskontext. Die versionsgebundene Freigabe schützt die Grenze der Provisionierungsbibliothek
zum Connector ([ARC-223](../../../spec/architecture.md#arc-223)). Bei einem Wechsel könnten offene Aufträge und
unbekannte Ausgänge ihre technische Grundlage verlieren. Die IAM-Ziele werden weiterhin allein vom Betreiber gebunden.
Die neue Klassifikationsanforderung setzt nachweisbare Bestands- und Eigentumsfakten voraus und erhält bestehende
öffentliche Schnittstellen. Die generische API befindet sich vor ihrer ersten Signaturfestlegung.

## Entscheidung

Wir wählen **die Bindung der freigegebenen Connector-Identität und -Version an die Zielbindung, geprüft vor jeder
Schreiboperation sowie beim Start, mit erneuter Freigabe derselben Bindung und Erhalt aller Ressourcensperren**.

1. `ConnectorDescriptor` nennt stabile `connectorId` und vollständige `connectorVersion` (SemVer 2.0). Die vollständige
   Textgleichheit gilt auch beim Downgrade. Die technische Grundlage umfasst bestandene Vertragsfälle für genau diese
   Umsetzung, Zielprodukt, Zielproduktversion und Konfiguration. Die Komposition bindet die nachgewiesenen Fähigkeiten
   an diesen Kontext. Eine bloße Deskriptorbehauptung genügt keiner Ausführungsberechtigung.
2. Die Komposition bindet je `(domainId, targetKind)` genau die eine benötigte Umsetzung. Die gemeinsame
   Bereichsprüfung berücksichtigt gleiche Ziele und bekannte Adressaliasse unabhängig von Zielart- oder
   Fachdomänennamen. Nachweislich getrennte Teilbäume oder gemeinsame Klassenräume mit getrennten Zielobjektmengen
   können abgrenzen. Nicht sicher abgrenzbare Bereiche ohne nachgewiesene Koordination bleiben gesperrt.
   Für IAM gilt die konservative Prüfung ohne Klassenvergleich. Das Framework setzt keine neue normierte Zielart
   und keine neue globale Zielerkennung voraus.
3. Bei nicht übereinstimmender Umsetzung sperrt die Initialisierung die betroffene freigegebene Nicht-IAM-Bindung
   mit `CONNECTOR_VERSION_CHANGED`. Die Prüfung je Versuch stellt die tatsächlich freigegebene aktuelle Bindung fest.
   Die neue Vorlage und Vier-Augen-Freigabe behalten `bindingId` und unveränderte Verwaltungsmerkmale. Eine Änderung
   von Ziel oder Bereich braucht eine neue Bindung und ihre reguläre Abgrenzungsprüfung. Sämtliche gleichzeitig
   bestehenden Sperrgründe bleiben bis zu ihrer jeweils belegten Behebung bestehen. Bei Überlappung verlangt
   die Freigabe den tatsächlichen Abgrenzungs- oder Koordinationsnachweis, bei manueller Sperre die gesondert
   erlaubte Aufhebungsentscheidung `BINDING_REOPEN` der Fachdomäne mit Berechtigung und unabhängig belegter
   Behebung des manuellen Sperrgrundes über den vorhandenen Authority-Port.
   Die bloße Versionsvorlage, gewöhnliche Freigabe und gleiche Versionsangabe reichen hierfür nicht.
   Solange ein unabhängiger Grund besteht, bleiben Vorlage, Revision und Sperrgründe bei abgewiesener Freigabe
   erhalten. Unabhängige Sperrgründe gehen der Versionssperre vor.
4. Die Bindung eines gültigen neuen IAM-Releases ist die ausdrückliche Betreiberkomposition, wie in
   [ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md) Nr. 6 entschieden. Der Betreiber beendet alte
   Instanzen vor dem Wechsel. Ohne zusätzliche Principal-Freigabe wird die neue belegte Connector-Version übernommen,
   mit Versionsbefund in Bericht und Audit. Technisch gültig gebundene Ziele bleiben `ACTIVE` und Entzüge laufen über
   die freigegebene Umsetzung. Überlappungen, entfernte Bindungen, fachliche Freigaben und alle übrigen Schutzgrenzen
   gelten fort. Der öffentliche IAM-Vertrag bleibt kompatibel.
5. Eine technische Freigabe ist Voraussetzung jeder Auftragart. Auch bei einem einschränkenden Auftrag kann eine
   unfreigegebene Nicht-IAM-Version keine technische Berechtigung erteilen. Der Auftrag bleibt unerledigt, mit
   Quarantäne und Meldung bei Versionssperre; eine allein lokale Abweichung bleibt für eine Instanz mit
   freigegebenem Stand wiederaufnehmbar. Der Mandanten-/Fachdomänenabgleich geht vor, darauf folgen unabhängige
   Sperrgründe, die Versionssperre sowie die Prüfung des tatsächlich gebundenen Connectors. Nicht ausführbare
   Schutzmaßnahmen sind zusätzlich als Sicherheitsproblem gemeldet. Der Auftragsursachencode bleibt erhalten.
   Die Freigabe gilt für jeden regulären Schreibaufruf eines mehrteiligen Auftrags und dessen aktuell geprüfte
   Bindungsrevision. Eine zwischenzeitliche reguläre Sperrung lässt die erfasste erste Teilwirkung bestehen und
   beendet die weiteren Schreibaufrufe. Damit bleiben Entzüge auf gültig gebundenen Ressourcen unter Restore-Sperre und
   die IAM-Entzugspflicht bei gültigem Betreiber-Release unverändert. Die bloße Versionseignung eines Connectors ist
   keine Freigabe seiner Bindung.
6. Eine Versionsneufreigabe bewahrt den Kontext jedes unbekannten Aufrufausgangs und die zugehörige Schreibsperre.
   Erst belegte sichere Fortsetzung im früheren und im neuen Aufrufkontext unter einer aktiven technischen Bindung
   hebt sie auf. Gleiche Garantienamen allein tragen dies nicht. Bis dahin bleibt jeder Auftrag der Ressource ohne
   Schreibaufruf. Auch eine fachliche manuelle Entscheidung setzt die Schutzgrenze nicht außer Kraft. Die reguläre
   Vorab-Abgleichs- und Verifikationspflicht sowie die Tragfähigkeit vorhandener Eigentumsbelege gelten auch nach
   der Neufreigabe. Ein regulärer bisher offener Auftrag belegt den tatsächlich vor dem ersten Schreiben mit der
   neu freigegebenen Umsetzung ausgeführten Vorab-Abgleich und die danach erfolgende Verifikation.
   Die technische Ausführung der Situationsklassifikation nach
   [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) ist ein eigener
   Gegenstand. Dafür werden keine neuen Connector-Aufrufe oder öffentlichen Signaturen eingeführt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Bestand, jedes Fachmodell verfolgt seine Adapterversion selbst | Kein zusätzlicher Bibliotheksvertrag | Versionsgebundener Schutz und Nachweis hängen von jeder einzelnen Anwendung ab |
| B — Versionswechsel nur aufgrund der Selbstauskunft des eingebundenen Connectors | Geringe Betriebslast beim Wechsel | Keine Bindung an die freigegebene technische Umsetzung und ihre tatsächlich belegten Garantien |
| **C — Freigegebene Version in der gemeinsamen Bindung (gewählt)** | Bibliotheksweiter Schutz, unveränderte Referenzen und gemeinsame Bereichsprüfung; gültiges IAM-Release über Betreiberkomposition | Neue Nicht-IAM-Freigabe nach jedem Wechsel, notwendige Nachweise im konkreten Kontext und koordinierter Instanzwechsel |

## Konsequenzen

- Positiv: Die fachliche Freigabe und die technische Freigabe sind getrennt und prüfbar. Die Bibliothek führt die
  technisch freigegebene Identität in allen Fachdomänen und erhält bestehende Auftragsbezüge.
- Negativ: Bei abweichendem oder unbelegtem technischem Stand stehen betroffene Schreiboperationen bis zur gültigen
  Freigabe aus. Ein Versionswechsel verlangt den Nachweis der sicheren Fortsetzung alter unklarer Aufrufe.
- Folgepflicht: Die Bibliotheks- und Connector-Vertragsfälle sowie der erste neue Signaturstand belegen die Festlegung.
  Die öffentlichen IAM-Ports behalten ihren Vertrag. Die Betreiberanleitung dokumentiert die Versionsübernahme,
  Prüfung der Abgrenzung und die Befundbehandlung.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-28` bis `PRV-CT-39`, `PTC-CT-06` bis `PTC-CT-07`; bestehende `PRV-CT`/`PTC-CT` bleiben erhalten | `make test` |
| Signaturstand | Neuer Textstand von `blf-provisioning-api` einschließlich Connector-Identität; keine Änderung von `open-iam-api` durch diese Festlegung | `make port-signaturen-check` |

## Re-Evaluierungs-Trigger

Eine Fachdomäne weist in ihrem regulären Vertragslauf nach, dass ein gültig freigegebener Connector-Wechsel bei
unverändertem Ziel und freigegebenem Verwaltungsbereich eine weiterhin gültige fachliche Zusage nicht erfüllen kann,
oder ein belegtes Koordinationsmodell braucht eine gemeinsame normierte Zielart jenseits der vorhandenen Bindungsform.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-22 | Proposed | [slice-559](../planning/in-progress/slice-559-connector-identitaet-und-version-in-der-zielbindung-festlegen.md) |
| 2026-12-22 | Accepted durch den Menschen nach gemeinsamer Prüfung von ADR und Spezifikation R2 | [Nachschau](../../reviews/2026-12-22-slice-559-adr-0154-spec-nachschau-r2.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
