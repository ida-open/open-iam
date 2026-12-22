# ADR-0153: Vollständige Anzahl ausstehender Löschprotokolleinträge

**Status:** Accepted

**Datum:** 2026-12-22

**Autor:** Codex (Architect)

**Bezug:** [LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0136](0136-registrierungsunabhaengige-bestandslesung-beim-loeschprotokoll.md).

**Schärft:** [SPEC-441](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler)
Nr. 4 und 9,
[SPEC-411](../../../spec/specification.md#spec-411--ablage-außerhalb-der-datenhaltung-ports-und-postgresql-adapter)
Nr. 2, [SPEC-428](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 1,
[ARC-097](../../../spec/architecture.md#arc-097).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Der Initialisierungsbericht meldet nach SPEC-411 Nr. 2 und SPEC-428 Nr. 1 die vollständige Anzahl
`pendingArchiveEntries` als `Long`. Der bestätigte Versand entfernt den ausstehenden Eintrag. Der Bestand bleibt
auch während einer Abschaltung der Ablage nach SPEC-411 Nr. 10 d) gespeichert und wird gezählt.
Der bestehende Objektpersistenzport führt ausstehende Löschprotokolleinträge einschließlich des Mandanteneintrags
ohne Objektkennung, und `pendingDeletions` liefert eine mit `limit: Int` begrenzte, nach Alter geordnete Seite ohne
Fortsetzungsgrenze. Mehrere Seitenaufrufe der gleichen gespeicherten Menge liefern jeweils die ältesten Einträge.
Ein vollständiger Rückstand ist durch die begrenzte Listenschnittstelle weder als `Long` noch mit begrenztem
Materialisierungsaufwand garantiert. Der Mark-Bestand kann über `RecordStore.count` gezählt werden. Die Sicht auf
das Löschprotokoll gehört zum Objektpersistenzport (SPEC-441 Nr. 4 a) (4)).

## Entscheidung

Wir wählen **eine zusätzliche mandantenbezogene Zähloperation `countPendingDeletions` im vorhandenen Teilport
`ObjectStoreDeletions`**. Sie liefert die vollständige aktuelle Anzahl ausstehender Einträge im Geltungsraum der
Transaktion als `Long`, bei leerem Bestand 0. Die Datensicht umfasst die tatsächlich offenen Einträge einschließlich
des Mandanteneintrags ohne Objektkennung. Eigene Schreibungen sind sichtbar, und Abbruch, bestätigter Versand,
idempotente Aufnahme und das Löschen von Objekten behalten ihren bestehenden Vertrag. Die Anzahl stammt aus dem
zuständigen Persistenzadapter ohne vollständige Listenmaterialisierung. `pendingDeletions` behält seine bestehende
Aufgabe beim begrenzten Transport. Der Bericht summiert die Löschprotokollzahl je Mandant und die tatsächlichen
Bestände der übrigen ausstehenden Einträge nach ihren Speicherverträgen. Der Bericht zählt auch bei abgeschalteter
Ablage und berücksichtigt die ausstehenden Einträge der Installation sowie der Mandanten in `DELETED`.

## Verglichene Alternativen

Regeln dieser Sektion: Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

| Option | Pro | Contra |
|---|---|---|
| A — Begrenzte Liste unverändert für die Bestandsanzeige verwenden | Keine weitere Portsignatur | Liefert nur die gewählte Seite oder fordert die Materialisierung einer großen Liste. Der vollständige Long-Bestand ist für die Listenschnittstelle nicht zugesagt. |
| B — Seitenschnittstelle um Fortsetzungsgrenze ergänzen und alle Seiten zählen | Begrenzte Größe je Seite | Eine vollständige Durchsicht und zusätzlicher stabiler Seitendurchlauf werden für eine skalare Anzahl gebraucht. Der vorhandene Transport braucht diese neue Seitensemantik nicht. |
| **C — Mandantenbezogene skalare Zählung auf dem vorhandenen Teilport (gewählt)** | Vollständige Anzahl innerhalb der Zuständigkeit des Persistenzadapters, gleiche Transaktion und bestehender Datenbestand | Der öffentliche Teilport, die Adapter, der Signaturstand und die gemeinsamen Vertragsfälle werden ergänzt. |

## Konsequenzen

- Der gemeinsame Objektpersistenzport besteht weiterhin aus `ObjectStoreReads`, `ObjectStoreWrites` und
  `ObjectStoreDeletions`. Die fünf Operationen des ergänzten Teilports halten die Interface-Breite nach SPEC-181.
- Das Löschprotokoll, die Transportseite, die Geltungsraum- und Transaktionsbindung sowie die Bestätigungsregeln
  behalten ihre gespeicherten Formen und Zusagen. Die vorhandene Datenhaltung liefert den skalaren Wert.
- PostgreSQL und Memory binden die gleiche öffentliche Zählung und erweitern den bereits gemeinsamen Portvertrag
  PERS-CT-22. Die reguläre Initialisierung und der Archivtransport liefern den tatsächlichen Bestand als Grundlage
  der Berichtbindung. Die bestehende Freigabe nach erfolgreicher Wiederanwendung und die vorhandenen
  Initialisierungsfehler gelten fort. Die vollständige Berichtsbindung verwendet diesen Bestandswert.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| `ObjectStoreContract` auf Memory und PostgreSQL | PERS-CT-22 und die bestehenden Geltungsraum-/Isolationsfälle halten die vereinbarte vollständige Anzahl einschließlich Mandanteneintrag, begrenzter Transportseite, bestätigter und wiederholter Aufnahme, eigener Schreibungen, Rücknahme, mandantenbezogener Trennung und erhaltener Löschprotokolle nach `eraseTenant`. | `make contract-test`, `make integration-test-blf-persistence-postgresql` |
| Reguläre Produkt-/PostgreSQL-Fälle und Adapter-Einheitsbeleg | Vollständige Long-Rückgabe ohne vollständige Listenmaterialisierung. Der Initialisierungseinstieg und der Archivtransport beobachten den tatsächlichen Lösch- und Vermerk-Rückstand, die Bestätigung und Wiederholung sowie die reguläre Freigabe nach Archivwiederanwendung. Der gebundene Lifecycle-Bericht übernimmt den vollständigen Bestandswert. | `make test`, `make integration-test` |
| Portsignaturen, Spec-Matrix und Gates | Zusätzliche Signatur und gebundene Vertrags-/Integrationseinheiten entsprechen der Festlegung. | `make gates`, `make spec-abdeckung` |

## Re-Evaluierungs-Trigger

Wird die Darstellung der ausstehenden Einträge in der Datenhaltung geändert oder erhält der Bericht eine andere
Bestandssemantik, wird die vollständige Zählung aller betroffenen Arten, Mandanten und Transaktionsausgänge erneut
am öffentlichen Speichervertrag geprüft.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-22 | Proposed | slice-315 |
| 2026-12-22 | Accepted. Operatorfreigabe der gemeinsam geprüften R1-Fassung. | [Review](../../reviews/2026-12-22-slice-315-adr-0153-r1-review.md) |
