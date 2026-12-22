# ADR-0155: Vollständige Schreiberprüfung, korrelierte Folgeübergabe und Ursprung der Ausnehmung

**Status:** Accepted

**Datum:** 2026-12-22

**Autor:** Codex (Architect)

**Bezug:** [LH-FA-20](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-46](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-QA-04](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
[ADR-0132](0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md),
[ADR-0150](0150-gebundene-schreibmenge-der-objektpersistenz.md)

**Schärft:** [SPEC-082](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[SPEC-125](../../../spec/specification.md#spec-125--relationen-und-löschen),
[SPEC-341](../../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze),
[SPEC-440](../../../spec/specification.md#spec-440--objekt--und-relationsports),
[SPEC-451](../../../spec/specification.md#spec-451--provisionierungsauftrag-datensatz-und-persistenz),
[SPEC-653](../../../spec/specification.md#spec-653--invalidierung-neubewertung-und-maßnahmen),
[SPEC-362](../../../spec/specification.md#spec-362--verknüpfungen-sperren-und-vermerke-außerhalb-der-datenhaltung),
[SPEC-364](../../../spec/specification.md#spec-364--zuordnen-ausnehmen-und-aufheben),
[SPEC-366](../../../spec/specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze),
[ARC-097](../../../spec/architecture.md#arc-097), [ARC-218](../../../spec/architecture.md#arc-218)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Die Wiederanwendung der Ablage nach SPEC-362 braucht die beiden geschlossenen Schreiberzonen und die aus der Ablage
wiederhergestellte Ausnehmung. Die vollständige technische Prüfung der Zonen ist in SPEC-082 als `ARCH-NEG-41`
und `ARCH-NEG-42` festgelegt. Der gepinnte a-check v0.26.0 führt `constructs` für unterstützte
Quellsprachen, die SQL-/YAML-Ressourcen sind keine solchen Quellsprachen. `adapter` prüft einen Teilstring des
Pfads. Ein exakter Schemaressourcenpfad ist damit nicht ausdrückbar. Die Entscheidung nach
[ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 a) sieht eine Prüfung in
`make test` für solche Regeln vor. SPEC-082 bindet diese beiden Regeln derzeit ausdrücklich an a-check.

Die Archivnutzlast einer Ausnehmung enthält keine Handelnden (SPEC-362 Nr. 5,
[ADR-0132](0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 5).
SPEC-364 Nr. 7 verlangt ihre Wiederanwendung mit unbekannten Urhebern. Der Datensatz und die öffentliche Lesesicht
führen jedoch ein obligatorisches `exemptedBy`. Ein vor der Sicherung nicht vorhandener Datensatz hat nach
Wiederanwendung keine belegbare Person in diesem Feld. Der Handelnde der Wiederanwendung im Audit ist das System.

Die Objektkomponente ruft nach jeder ausgeführten Objekt-/Relationsänderung die Teilnehmer mit `MutationChange`
und dem `CauseSet` auf. Die gemeinsame Korrelation fehlt am bisherigen öffentlichen Übergabepunkt. SPEC-125 g)
(7) und (9) binden beim Anwenden eines Löscheintrags die Fachwirkungen, das tatsächliche Entfernen und die
nachfolgende Änderung an die Anwendungstransaktion. SPEC-451 Nr. 6 verlangt die tatsächliche Korrelation
auch bei entstehenden Provisionierungsaufträgen. Der Empfänger für Sollzustandsänderungen liest den wirksamen
Fachbestand und benötigt daher die nach der Entfernung ausgeführte Übergabe.

## Entscheidung

1. Die vollständige Prüfung der Regeln `ARCH-NEG-41` und `ARCH-NEG-42` erfolgt als immer ausgeführter,
   ungestempelter Test in `make test`, über die tatsächlichen Hauptquell- und Ressourcenverzeichnisse und
   die neutralen Regelbeispiele. Der Prüfer hält den Geltungsbereich der beiden Regeln, die Groß-/Kleinschreibung,
   die Schreiberpakete als Pfadsegmente und die zwei exakten Schemaressourcen nach SPEC-082. Jede Fundstelle
   außerhalb des normierten Bereichs liefert Datei, Zeile und Regelkennung. Die Quellermittlung folgt den
   tatsächlichen Deklarationen der Hauptquellsätze. Die geprüfte Dateimenge stimmt mit der baugebundenen
   Dateimenge überein. Die neutralen Fälle nach SPEC-082 belegen auch die Ermittlung samt zusätzlicher
   Hauptquellverzeichnisse, die vollständige Eingabe und Fehler bei geschuldeten Dateien. Die vorhandenen
   a-check-Regeln, deren Beispiele und
   Gate-Bindungen gelten fort. Für diese beiden Regeln ist der vollständige Test die Fitness Function nach
   [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 a).
2. `AccountExemption.exemptedBy` und `AccountExemptionView.exemptedBy` sind optionale `ActorRecord`-Felder.
   Die reguläre autorisierte Entstehung setzt zwingend den tatsächlichen ursprünglichen Handelnden ein.
   Bei der Wiederanwendung einer ausschließlich in der Ablage vorhandenen Ausnehmung fehlen `exemptedBy`,
   `externalId` und `justification`. Die `causes` sind `OPERATION` ohne Handelnde mit `unknown = true`
   nach SPEC-402 Nr. 7 i). Ein bereits nachweisbar gespeicherter ursprünglicher Handelnder bleibt erhalten.
   Das Ende der Ausnehmung, einschließlich einer abgelaufenen Wiederanwendung, ersetzt den ursprünglichen
   Handelnden nicht. Die autorisierte Handlung bzw. der tatsächliche Systemakteur des Endes oder der
   Wiederanwendung steht im Audit nach den geltenden Regeln. Der Schutz der noch geltenden Ausnehmung,
   die Frist, Wiederanwendung, die `ClosedMark`-Sperre und die Transaktionsgrenzen gelten vollständig.
   Die Archivnutzlast wird nicht erweitert. Die öffentliche Lesesicht gibt die fehlende Angabe als fehlend aus.
3. Die bestehende Übergabe `MutationParticipant.applied` erhält zusätzlich die obligatorische `correlationId`
   der wirksamen Schreibtransaktion neben `CauseSet` und tatsächlich ausgeführtem `MutationChange`. Die regulären
   Schreib-, Prozess- und Rückschreibwege und die Archivwiederanwendung reichen ihre tatsächliche Korrelation durch.
   Die Fachfolgen des Löscheintrags gehen wie bisher über `replayDeletion` vor der Entfernung und die
   nachgelagerte Übergabe über `applied` an alle gebundenen Teilnehmer. Der Provisioning-Teilnehmer bestimmt die
   daraus folgenden Sollzustandsänderungen erst aus dem tatsächlichen Nachzustand nach der Entfernung, je
   betroffener fortbestehender Identität einmal, mit denselben Urhebern und derselben Korrelation. Der bestehende
   Vertrag `DesiredStateParticipant.changed` für Änderungen ohne Objektschreiben behält seine Aufgabe. Die
   Transaktions-, Sperr-, Abbruch-, Initialisierungs- und Wiederholungsregeln bleiben gültig.

## Verglichene Alternativen

| Gegenstand | Option | Pro | Contra |
|---|---|---|---|
| Schreiberprüfung | A — unveränderte a-check-Bindung | Bestehendes Werkzeug | Die vollständige zugesagte Ressourcen- und Pfadprüfung ist am gepinnten Stand nicht ausdrückbar. |
| Schreiberprüfung | B — a-check zunächst erweitern, integrieren und neu pinnen | Ein technischer Prüfer für alle Regeln | Zusätzlicher Werkzeugrelease und Requalifizierung vor der Produktlieferung erforderlich. |
| Schreiberprüfung | **C — vollständiger Test nach der bestehenden [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 a) (gewählt)** | Vollständige Regeln und neutrale Belege in der vorhandenen Teststufe, bestehender Architekturprüfer unverändert | Ein kleiner, immer geprüfter Quelltest und seine explizite Eingabebindung kommen hinzu. |
| Ausnehmung | A — Pflicht-ActorRecord beibehalten | Öffentliche Form unverändert | Der frühere Handelnde ist in der betrachteten Wiederanwendung nicht belegbar. |
| Ausnehmung | B — Handelnden in der Archivnutzlast zusätzlich speichern | Nach künftigen Schreibungen verfügbar | Verändert den vereinbarten Archivdatenschutz; bisherige Ablageeinträge bleiben unvollständig. |
| Ausnehmung | **C — optionale ursprüngliche Angabe bei nachgewiesenem Fehlen (gewählt)** | Wahrheitsgemäße Wiederanwendung bisheriger Ablageeinträge, dieselbe Schutzwirkung | Interner Datensatz und öffentliche Lesesicht erhalten eine optionale Angabe mit Vertragsnachweis. |
| Folgeübergabe | A — unveränderte Teilnehmerübergabe | Bestehende Signatur | Die tatsächliche Korrelation fehlt am Empfänger. |
| Folgeübergabe | B — eigener Replay-Folge-Callback | Zusätzlicher Übergabepunkt nach der Löschung | Zwei nachgelagerte Verträge für dieselbe ausgeführte Änderung und derselbe Bedarf im regulären Sollzustandspfad. |
| Folgeübergabe | **C — obligatorische Korrelation am vorhandenen Delta-Callback (gewählt)** | Eine gemeinsame transaktionsgebundene Meldung an alle Teilnehmer | Öffentlicher Teilnehmervertrag und seine tatsächlichen Aufrufe werden um die Pflichtangabe ergänzt. |

## Konsequenzen

- Alle bisher in SPEC-082 verlangten Beispiele einschließlich der positiven Zonenfälle bleiben Teil der Abnahme.
  Der Stempelmechanismus übernimmt keinen Lauf des neuen Quelltests. `make architecture-check` und
  `make architecture-fixtures` behalten den vollständigen Umfang ihrer übrigen Regeln und die bestehende Form.
- Der Speicher einer Ausnehmung akzeptiert den fehlenden ursprünglichen Handelnden bei der Wiederanwendung.
  Bestehende Datensätze mit nachgewiesenem Handelnden werden unverändert gelesen. Eine bestehende
  nichtoptionale Speicherspalte würde bei einer Schemaänderung ohne Verlust bestehender Werte optional; der
  Ausgangsstand führt die Ausnehmungstabelle bislang allein in der Spezifikation. Die neue neutrale
  Schemadeklaration und der reguläre DDL-Nachweis halten die optionale Form.
- Die nachgelagerte Teilnehmerübergabe erfolgt in derselben Anwendungstransaktion wie die Fachwirkungen und das
  tatsächliche Entfernen. Die Korrelation von Audit, Outbox und neuen Aufträgen bleibt die des Eintrags.
  Ein Fehler der Folgeableitung unterliegt demselben Abbruch und Wiederanlauf wie die vorausgehenden Wirkungen.
- Die öffentliche Signatur wird vor dem ersten Release nach dem geltenden Port- und Signaturvertrag aktualisiert.
  Der Releasetrain hält unverändert die Freigabe- und Kompatibilitätsanforderungen nach
  [LH-FA-17](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases).
  Die regulären Entstehungs-, Aufhebungs- und Lesefälle der Bestandsaufnahme verwenden den gleichen Speichervertrag.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Ungestempelter Test-Task mit neutralen Quelldateien und tatsächlichen Hauptquellen | Vollständige Soll-Befundmenge aus SPEC-082 für 41 und 42 einschließlich Ressourcen und Groß-/Kleinschreibung; erlaubte Bereiche ohne Befund; neutrale Quellsatzprobe mit zusätzlichem Hauptquellverzeichnis, erwarteter vollständiger Modul-/Wurzel-/Dateimenge und Fehlerproben zur Ermittlung, fehlenden Datei und Lesefehlern | `make test` |
| Reale Produkt- und PostgreSQL-Fälle der Archivwiederanwendung | Wiederangelegte geltende und abgelaufene Ausnehmung, fehlende ursprüngliche Angabe und unveränderte Ursachenbindung, vorher vorhandener belegter Handelnder, erhaltene ClosedMark-/Wiederholungs-/Mandanten- und Schutzwirkung, READY erst nach Anwendung | `make test`, `make integration-test` |
| Reguläre Bestandsaufnahme-Vertragsfälle | Normale Entstehung führt den tatsächlichen ursprünglichen Handelnden; autorisierte Liste und Ende einer wiederangewandten Ausnehmung halten die fehlende Angabe, Ursache und Zustandsfolge; bestehende Fälle gelten vollständig | `make test`, `make contract-test` |
| Reguläre Objekt-/Relations-, Prozess- und Rückschreibübergabe | Für jeden der tatsächlichen Übergabewege beobachtet ein Teilnehmer die Korrelation, den Mandanten, das ausgeführte Delta und die Urheber. Die beobachtete Korrelation stimmt mit der des Befehls, Prozesses bzw. Rückschreibauftrags und den zugehörigen Audit-/Outbox-Ereignissen überein; die regulären Delta- und Aufrufanzahl-Zusagen gelten. | `make test` |
| Archiv-Folgeübergabe | Tatsächliche Korrelation und Ursachen am vollständigen ausgeführten Delta; verbleibender Sollzustand, Audit, Outbox und Auftrag in der Anwendungstransaktion; Rücknahme bei Fehler, Wiederholung nach Commit ohne doppelte Wirkung | `make test`, `make integration-test` |
| Gemeinsame Gates und Signatur | Öffentliche optionale Angabe, obligatorische Korrelation des Teilnehmervertrags, deklarierte Speicherform und zugehörige DDL-/Abdeckungsevidenz | `make gates`, `make spec-abdeckung` |

## Re-Evaluierungs-Trigger

Sobald der gepinnte a-check die vollständigen Quellen- und Ressourcenarten und die normierten exakten Pfadgrenzen
prüfen kann, wird die Bindung der beiden Regeln erneut gegen ihre vollständige neutrale Befundmenge bewertet. Eine
Änderung der Archivnutzlast oder der Repräsentation des ursprünglichen Handelnden erfordert den erneuten Abgleich
der Lesesicht und des Wiederanwendungsvertrags am bestehenden Speicherbestand. Ändert sich die Übergabe des
wirksamen Deltas oder die Transaktionsgrenze der Sollzustandsableitung, wird deren Korrelation erneut gegen die
regulären und wiederangewandten Änderungen geprüft.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-22 | Proposed | slice-315, gemeinsame Spec-/Plan-Prüfung |
| 2026-12-22 | Accepted. Operatorfreigabe der gemeinsam nachgeprüften R2-Fassung. | [Nachschau](../../reviews/2026-12-22-slice-315-adr-0155-spec-nachschau-r2.md) |
