# Review-Report: slice-315 — 2026-12-22

**Review-Art:** gemeinsames Design-/Planreview der vorgeschlagenen ADR und Spezifikation, Normabgleich nach
[MR-005](../../harness/conventions/MR-005-spec-review.md).

**Gegenstand:** slice-315, [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md)
R1,
Basis `c3586da00dbe769548f1f167b9a23e035525ff90`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · <!-- d-check:ignore (Adopter-spezifischer Skill-Pfad) -->
**Modell:** Codex · **Datum:** 2026-12-22

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein Ausfüll-Hinweis).* Verweise auf den
> Gegenstand halten den Stand des Laufs fest. Baseline-Stellen stehen als Tag und Pfad in Inline-Code.
> Der Bericht zitiert die kanonische Kennung des Regelwerks.

**Eingangs-Kontext**

- Fixierter Patch `315-adr0155-r1.patch`, SHA-256 `808aa5406a8ec6da5f4443837e8ad3ba43d2ed6574d5acc1b3e5819a4c3571da`
  und Prüfübergabe in `/tmp/315-adr0155-entwurf.iZtwPk/`.
- `AGENTS.md`, `harness/README.md`, `harness/conventions.md`, `v7.0.0` · `regelwerk/modul-10-review-harness.md`,
  Reviewer-Skill und Report-Vorlage.
- [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
  [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md),
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md),
  [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md); der neue Entscheidungsentwurf.
- [LH-FA-20](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  SPEC-063, SPEC-076, SPEC-081/082, SPEC-125 Nr. g), SPEC-341 Nr. 1 c), SPEC-348 Nr. 4,
  SPEC-362 Nr. 5/6, SPEC-364 Nr. 1/5/6/7, SPEC-366 Nr. 11, SPEC-402 Nr. 7, SPEC-440,
  SPEC-451 Nr. 6, SPEC-513 Anm. 6 Nr. 9, SPEC-653 Nr. 2 b), ARC-097 und ARC-218.
- Pläne slice-315, slice-510, slice-561, slice-563 sowie der tatsächliche öffentliche Vertrag
  `MutationParticipant` in `Catalog.kt`, `AccountExemptionView` in `Inventory.kt` und die regulären
  Objekt-/Prozesspfade und vorhandenen Vertragsfälle. Der aktive 315-Bau läuft auf einem späteren Stand.

Die Prüfsumme stimmt. Der Vergleich der fünf vorhandenen Ausgangsdokumente mit `git show` auf der
Prüfbasis ist bytegleich. `git apply --check --whitespace=error-all` besteht in der privaten Ausgangskopie.
Die Prüfung ist rein lesend. Der Produktbau und die Gate-Läufe sind Gegenstände der späteren Abnahme.

---

## Findings

Die Findings folgen §Output-Schema des Reviewer-Skills.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | SPEC-440 Nr. 6 i) (3) verlangt für die gesamte tatsächlich entfernte Objekt- und Relationsmenge weiterhin die Übergabe an jeden Teilnehmer in `apply`, während Nr. 5 l) und SPEC-341 Nr. 1 c) nun `applied` mit Korrelation und vollständigem ausgeführtem Delta vorsehen und `apply` auf Anlage und Änderung eines Objekts beschränken; ARC-218 nennt für die Invalidierung ebenfalls weiterhin `MutationParticipant.apply`. Zwei Umsetzungen nach diesen Stellen hätten verschiedene Übergabeverträge für die gewöhnliche Löschung und die Invalidierung. | SPEC-440 Nr. 5 l), Nr. 6 i) (3); SPEC-341 Nr. 1 c); SPEC-653 Nr. 2 b) | `spec/specification.md` · „Änderung, die jeder `MutationParticipant` in `apply` erhält“; `spec/architecture.md` · ARC-218 Sequenz „MutationParticipant.apply bzw. DecisionInvalidation“ | nein — widersprüchlicher Normtext, vor Bau auflösen | zwei Stellen derselben Festlegung ohne Abgleich |
| F-2 | MEDIUM | Die neue Prüfung verspricht die vollständige Eingabebindung einschließlich zusätzlicher deklarierter Hauptquellverzeichnisse und einen Fehler bei fehlender oder unlesbarer geschuldeter Quelle, doch die neutralen Beispiele und §3 prüfen nur die Regel-/Zonenbefunde und Befundfreiheit des ermittelten Quellsatzes. Ein fehlerhaft unvollständig ermittelter Hauptquellsatz oder ein Eingabefehler ohne Meldung lässt diese zugesagte Eingabebindung unbelegt. | SPEC-082 „Für beide Fälle“; [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 a) | `spec/specification.md` · „zusätzliche tatsächliche Hauptquellverzeichnisse“ und „fehlende oder unlesbare geschuldete Quelle“; 315 §3 · „prüft die tatsächlichen Hauptquellen einschließlich Ressourcen auf Befundfreiheit und den vollständigen neutralen Satz“ | nein — Prüfform für die neu geschuldete Eingabeermittlung und deren Fehlerfolge fehlt, später `make test` | Zusage ohne Prüfform |
| F-3 | MEDIUM | Der neue Teilnehmervertrag verpflichtet auch jeden regulären Prozess- und Rückschreibweg zur tatsächlichen Korrelation im ausgeführten Callback. Der konkret ausgeschriebene §3-Nachweis gilt der Archiv-Folgeübergabe und nennt bisher keinen je regulärem Weg am Callback beobachteten Korrelationsabgleich; die bisherigen regulären Fälle zur Ereigniskorrelation prüfen diese neue Teilnehmerangabe noch nicht. | SPEC-341 Nr. 1 c), SPEC-440 Nr. 5 l); [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md) Nr. 3 | 315 §2 Nr. 2 · „Die regulären Objekt-, Relations-, Prozess- und Rückschreibwege übergeben ihre jeweilige tatsächliche Korrelation“; §3 · „Die tatsächliche Folgeübergabe beobachtet nach allen Löschwirkungen“; `ObjectProcessObjectCommandsTest.kt` und `ObjectProcessRelationCommandsTest.kt` | nein — konkrete Fallbindung der neuen regulären Callback-Angabe fehlt, später `make test` | Zusage ohne Prüfform |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Werkzeugwahl und Schutzumfang | Geprüft, ohne weiteren Befund. [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 a) erlaubt die unabhängige Prüfung in `make test`, SPEC-513 Anm. 6 Nr. 9 bindet die niemals gestempelte Form. Die Regelgegenstände, die bisherigen Beispielmengen und die geltende exakte Schreiber-/Schema-Zone bleiben erhalten. Die Build-Sollform und Sensorbeschreibungen sind im Plan enthalten. |
| Ausnehmung: ursprüngliche Handelnden-Angabe, Archivdatenschutz | Geprüft, ohne Befund. SPEC-362 Nr. 5 enthält diese Angabe bewusst nicht. R1 führt die öffentliche und interne Form optional, bindet bei regulärer Anlage die tatsächliche Person und erhält belegte bestehende Angaben. Die fehlende Ursprungsangabe bleibt beim Ende fehlend; der wirkliche Audit-Akteur folgt den geltenden Regeln. |
| Wiederanwendung: Ursachen, Frist, fachliche Schutzwirkung, Speicher und Lesesicht | Geprüft, ohne Befund. SPEC-364 Nr. 7 und SPEC-366 Nr. 11 d), ARC-097, bestehende SET-/CLEAR-/ClosedMark-Bindung und regulärer Frist-/Endzustand tragen die fachliche Entscheidung. Die Tests für den tatsächlichen Archivspeicher liegen in 315, für die reguläre Bestandsaufnahme in 510. |
| Öffentliche Signatur und Kompatibilität | Geprüft, ohne Befund. Die anfänglich obligatorische Lesesicht und der konkrete Teilnehmervertrag sind tatsächlich betroffen. Der Entwurf nennt die Aktualisierung des Signaturstands vor Erstveröffentlichung und hält die bestehenden ABI-/Freigaberegeln bei Release. |
| Replay-Folgeübergabe | Geprüft, ohne weiteren Befund. Die tatsächliche Entfernung, die einmalige Folgebestimmung je fortbestehendem Subjekt, derselbe `CauseSet` und die Korrelation, das bestehende vorherige `replayDeletion`, Audit, Outbox, Fehler-/Rollback- und Wiederholungsfolge sind im Entwurf und im 315-Nachweis gemeinsam gebunden. Die gültigen Regeln zur gelöschten Identität aus SPEC-125 g) (5) bleiben bestehen. |
| Architektur-/Plan-Schnitt und Übergabe an 510 | Geprüft, ohne weiteren Befund. Die drei Lieferpunkte des 315-Plans samt regulären PG-, Abnahme-, READY- und E2E-Pflichten sind erhalten. Die normale Anlage, Liste und Ende sind im tatsächlichen Bauplan 510 verankert. Die vorhandenen unabhängigen Aufträge über `DesiredStateParticipant.changed` bleiben bestehen. |
| Decken-Regel, Historie, Abgrenzung | Geprüft, ohne Befund. Der Entwurf bleibt Proposed, das Lastenheft bleibt unverändert. Die Spec-Historie wird bei Annahme geführt. |

Suchausdrücke über beide vollständigen Normdokumente waren `MutationParticipant`, `MutationParticipant.apply`,
`MutationParticipant.applied`, `applied`, `DesiredStateParticipant`, `correlationId`, `AccountExemption`,
`AccountExemptionView`, `exemptedBy`, `Ausnehmung`, `ARCH-NEG-41`, `ARCH-NEG-42`, `architecture-fixtures`,
`architecture-check`, `ungestempelt` und `Test-Task`. Die Gegenprüfung umfasst insbesondere SPEC-440 Nr. 6 i) (3),
SPEC-653 Nr. 2 b) und ARC-218, die in R1 außer der Teilstelle SPEC-653 unberührt blieben. Die Schärft-Liste der
ADR nennt zu dieser tatsächlich geänderten Invalidierungsfestlegung SPEC-646 statt SPEC-653. Dieser
Rang-Zeiger gehört beim Abgleich von F-1 zur richtigen Festlegung.

Der Planpatch ist auf dem fixierten Basisstand geprüft. Seine Einpassung in die aktive 315-Planfassung
nach dem Leserumzug `ca96fcba4` muss seriell erfolgen. Der vorliegende Review behauptet keine Prüfung einer
noch nicht erfolgten Integration.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** zwei Stellen derselben Festlegung ohne Abgleich · Zusage ohne Prüfform

## Verdikt

**Merge-blockierend:** ja. Ein widersprüchlicher Übergabevertrag und zwei fehlende Prüfformen sind vor
Operatorfreigabe am gemeinsamen Entscheidungssatz zu beheben. Die drei Lückenlösungen als solche sind tragfähig.
Die vorhandenen Schutz-, Speicher-, Audit-, Gate- und E2E-Pflichten gelten fort.

**Übergabe:** Architect und Planner erhalten die drei Befunde in diesem Slice, anschließend gezielte unabhängige
Nachschau. Verifikation des gebauten Produkts bleibt eine eigene Rolle.
