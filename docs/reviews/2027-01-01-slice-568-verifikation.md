# Verifikation von slice-568 am Stand cf0bbca2d — 2027-01-01

**Review-Art:** Unabhängige Verifikation von DoD, Entscheidungen und Plan gegen Code vor der Closure.

**Gegenstand:** `b928d8791...cf0bbca2d` auf dem Zweig `slice-568`, Teile A und B.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-568; Review zu Teil B vom 2027-01-01 (F-1 bis F-5)
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)
- `SPEC-388` Nr. 1 a), `SPEC-386` Nr. 5 und Nr. 9 a), `SPEC-440` Nr. 5 l) und Nr. 6 b), `SPEC-542` Anm. 10
- `harness/conventions.md` §Kritikalität von DoD-Punkten, `AGENTS.md`

**Selbst gefahren:** ein Lauf der betroffenen Testklassen ohne Änderung und 13 Mutationen in einer Wegwerfkopie,
`make stempel-check`, `make spec-abdeckung` (Skript, in der Kopie). `make gates`, Integration und E2E fuhr die
Verifikation nicht.

---

## Verdikt

**Bestanden.** Die drei Liefer-Punkte und die Tags sind bestätigt, kein Befund blockiert. Offen sind allein Pflichten
der Closure.

| DoD | Einstufung | Verdikt | Beleg |
|---|---|---|---|
| Unbekannte Antwort (RC-1, RC-2) | sicherheitskritisch | bestätigt | Alle drei Aufrufer, die ein `Reject` auswerten, gehen über `reason()`; Mutationen 1 bis 5 rot |
| Vertrag von `ObjectWriter` (SV-1, SV-3, SV-4) | sicherheitskritisch | bestätigt | Code und Fälle gelesen; Mutationen 8 und 9 rot |
| Belege VU-1, BE-1, BE-2 | sicherheitskritisch | bestätigt | Mutationen 6, 7 und 10 rot; BE-2 gelesen |
| Beleg MG-1 | korrektheitskritisch | bestätigt im Umfang der Zelle | Fälle gelesen |
| Beleg RE-1 | korrektheitskritisch | bestätigt | Mutationen 11 bis 13 rot, eine je Weg |
| Tags und Matrix | unkritisch | bestätigt | Exit 0, 0 Befunde; die neu erzeugte Matrix gleicht der eingecheckten |
| `make gates` grün | — | bestätigt | siehe „Stempel und Läufe“ |
| `make stempel-check` | — | bestätigt | Exit 0, keine Integrations- oder Generator-Einheit genannt |
| Review liegt vor | — | bestätigt | F-1 bis F-4 behoben |
| Doku-Update | unkritisch | bestätigt | KDoc des Vertrags, `harness/README.md` §Sensors und `harness/sensors/test.md` nachgezogen |
| Closure-Notiz, Register, Risiken, Paarungen | — | offen | Closure |

**Begründung der Einstufung.**

- RC-1, RC-2, VU-1, BE-1 und BE-2 schützen die Prüfung auf eigene Vorteile. Bricht eine Zusage, wirkt eine Änderung
  ohne Prüfung, oder ein Urheber fehlt in ihr; das kann eine unzulässige Berechtigung ermöglichen.
- SV-3 und SV-4 halten, wer geprüft wird und wer im Audit steht. SV-1 hält die Abweisung vor dem ersten Zugriff.
- MG-1 hält die Unterscheidung, mit der der Wächter geführte Attribute schützt. Ein Bruch verfälscht Daten der
  führenden Quelle oder weist zu Unrecht ab.
- RE-1 hält die Folge von Ereignis und Teilnehmer in einer Transaktion. Ein Bruch ändert die Sperrfolge, keine
  Berechtigung.

**Abgrenzung.** Keine Zeile der DoD sagt zu, was unter „Ausdrücklich NICHT“ steht. Mehrere Änderungen je Aufruf und
erlaubtes `NONE` stehen in §1, Matrix, KDoc und Sensor-Beschreibung als Grenze des Baustands. Die Pläne von slice-770
und slice-705 führen beides in ihrer DoD oder Matrix.

## Befunde des Reviews

| ID | Stand | Beleg |
|---|---|---|
| F-1 | behoben | KDoc von `ObjectWriter` und `requireSingle`, Klasse und Fälle von `ObjectWriterPreconditionsTest` trennen Vorbedingung und Grenze des Baustands mit Träger |
| F-2 | behoben | KDoc von `RelationEventsBeforeParticipantTest` und Sensor-Beschreibung: Das Double zeichnet auf und sperrt nicht |
| F-3 | behoben | KDoc und Tag in `ProcessStepDeferralTest` nennen die fertige Abweisung mit `POLICY_UNAVAILABLE` |
| F-4 | behoben | §3 B führt je Stelle und Art der Ausnahme eine Zeile; gegen den Code gelesen, ohne Abweichung |
| F-5 (INFO) | offen bis zur Übernahme | Die drei Commits sind Vorfahren von `cf0bbca2d`; auf `main` lösen sie nur nach einem Merge auf |

**Leere Änderungsmenge.** Der Implementer hat recht. `SPEC-440` Nr. 6 b) zählt die Vorbedingungen auf: „`NONE`
außerhalb dieser Wege, leere Änderungsmenge, leeres `actors`, fremdes oder schon verwendetes Handle, doppelte Nennung“.
Keine Verletzung sind dort allein mehrere Änderungen und mehrere Handelnde. F-1 betraf nur diese und das erlaubte
`NONE`.

## Eigene Mutationen

Wegwerfkopie von `cf0bbca2d`, je Lauf eine Änderung im Hauptquelltext und die genannten Testklassen auf JDK 21. Ohne
Änderung ist kein Fall rot. Jede Änderung traf, übersetzte und machte die Fälle rot:

| Nr. | Zelle | Mutation | Roter Fall, Grund |
|---|---|---|---|
| 1 | RC-1 | `ObjectMutationRights`: fremder Code weitergereicht | je zwei Fälle in `ObjectUnknownRightsAnswerTest` und `RelationUnknownRightsAnswerTest`: `ACCESS_DENIED` |
| 2 | RC-1 | dort: zweite gemeldete Auswertung entfällt | dieselben vier Fälle |
| 3 | RC-1, Zuweisung | `AssignmentGate`: fremder Code weitergereicht | zwei Fälle in `AssignmentGateTest`, mit und ohne Auswertung |
| 4 | RC-1, Zuweisung | dort: bei leerer Liste ein Modell ergänzt | zwei Fälle in `AssignmentGateTest` |
| 5 | RC-2 | `RecalculationRightCheck`: fremder Code weitergereicht | alle drei Fälle in `RecalculationUnknownRejectionTest`: Versuch gezählt |
| 6 | VU-1 | `checkBlocked` zählt allein den eigenen Vermerk | neuer Fall in `RecalculationRightCheckTest`: `dritter` fehlt |
| 7 | VU-1 | `checkFree` zählt allein den ersten Vermerk | derselbe Fall: `dritter` fehlt |
| 8 | SV-4, SV-3 | `auditActor` nimmt den ersten Urheber | zwei Fälle in `ObjectWriterActorsTest`, Schreiber und Prozessbefehl |
| 9 | SV-4 | Zurückschreiben nennt den Urheber als `actor` | `UncheckedModelInputTest`, Zurückschreiben |
| 10 | BE-1 | Abweisung ohne Prüfung entfällt | `UncheckedModelInputTest`, je Principal und Prozess: nichts abgewiesen |
| 11 | RE-1 | `createRelation`: Teilnehmer zuerst | `RelationEventsBeforeParticipantTest` am Objektport |
| 12 | RE-1 | `deleteRelation`: Teilnehmer zuerst | derselbe Fall bei `deleteRelation` |
| 13 | RE-1 | Relationsbefehl des Prozesses: Teilnehmer zuerst | `RelationEventsBeforeParticipantTest` am Prozess |

Die Gegenproben zu SV-1, BE-2 und MG-1 und die übrigen in §3 des Plans sind Angaben des Implementers; die Verifikation
hat dort die Fälle gegen den Code gelesen, nicht mutiert.

## Stempel und Läufe

- **Gates.** Der Nachweis unter `.harness/state/` nennt `19a88eb6e` und einen Prüfwert des Arbeitsbaums. `cf0bbca2d` mit
  den drei Integrationsstempeln aus `19a88eb6e` ergibt genau diesen Wert. Der Lauf galt also dem Endstand; danach
  kamen allein die drei Integrationsstempel hinzu.
- **Integration.** Die Eingangs-Hashes der drei Integrationseinheiten, am Endstand neu gerechnet, gleichen ihren
  Stempeln.
- **Testeinheiten.** `make stempel-check` rechnet alle 53 Einheiten von `make test` neu und übernimmt alle.
- **Matrix.** Die Fallliste entstand nach dem Integrationslauf; die Matrix ändert sich am Endstand nicht.

## Geschuldete Läufe der Closure

Maßstab ist `SPEC-542` Anm. 10 Nr. 6 und Nr. 7 am Diff gegen `origin/main` (`b928d8791`).

| Lauf | Geschuldet | Grund |
|---|---|---|
| E2E-Targets (Nr. 6 b), Nr. 7) | **nein** | Der Diff ändert keine Datei unter `referenzanwendung/` oder `referenzanwendung-typen/`, keine des Rahmens und kein Skript eines E2E-Targets. „Ein Diff ohne Auslöser fährt keines.“ |
| `make e2e-embedded` vor dem Review | nein | Start und Verdrahtung der Komposition sind unverändert |
| `make integration-test` (Nr. 6 a)) | nicht am jetzigen Stand | Alle Integrations- und Generator-Stempel sind gültig |
| `make gates` | nicht für reine Doku-Commits | Der belegte Stand gilt weiter, solange sich nur Dateien der Ausnahme ändern |

Übernimmt der Zweig vor dem Merge einen neuen Stand von `main`, prüft die Closure neu: `make gates`,
`make stempel-check` und `make integration-test`, falls ein Stempel nicht mehr passt. Die Auslöser nach Nr. 7 liest sie
dann am Diff des Slice gegen das neue `main`.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine/src/main`, `blf/ports/blf-api/src/main` | gegen Plan und Spezifikation gelesen, ohne Befund |
| Übrige Stellen mit genau einem Handelnden im Hauptquelltext | gesucht; im Schreiber keine mehr |
| `actor` beim Anwenden des Löschprotokolls | `bootstrap` in `ArchiveDeletionReplayTest` geprüft, wie `SPEC-125` g) (1) es nennt |
| `spec/` | vom Slice nicht geändert, wie §1 es verlangt |
| Inline-Suppression, Struktur-Kennungen in Commit-Nachrichten | keine |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Übergabe:** an die Closure; F-5 entscheidet sich mit der Form der Übernahme nach `main`.
