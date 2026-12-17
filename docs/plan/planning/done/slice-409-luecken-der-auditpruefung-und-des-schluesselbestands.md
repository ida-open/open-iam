# Slice slice-409: Lücken der Auditprüfung und des Schlüsselbestands

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).

**Berührte Spec-Stellen:** `SPEC-193` · `SPEC-222` Nr. 2 c), Nr. 4 b), e), f), h), Nr. 5 · `SPEC-236` Nr. 4 b), c),
Nr. 5, Nr. 7 a), b), d) · Fehlercode `AUDIT_CONFIGURATION_INVALID`.

**Verantwortlich:** Claude (Zweig `slice-409`).

**Autor:** Claude (Implementer, aus
[slice-344](../done/slice-344-auditpruefung-und-schluesselbestand-belegen.md) §3). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Spezifikation legt fest, was die Prüfoperation und der Schlüsselbestand in `blf-security` heute ohne
Festlegung tun. Die Punkte stammen aus der Satztabelle von slice-344 (E1 bis E18, Lesarten L1 bis L8); kein Fall dort
hält ein Ist zu ihnen fest. Jeder Punkt bekommt einen Satz in `SPEC-193`, `SPEC-222` oder `SPEC-236` und danach einen
Fall. Die Sätze präzisieren, was dort schon steht, gegen
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
b), c), f),
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) gelesen; keiner verlangt
eine Änderung am Hauptcode (Entscheidung je Punkt in §3).

- E1: Ein Signaturintervall von null oder darunter weist `StoredAuditVerifier` mit `AUDIT_CONFIGURATION_INVALID` ab;
  `SPEC-193` nennt allein die Obergrenze.
- E2: Bei einem Mandanten in `DELETED` endet das Fenster von `CHECKPOINT_OVERDUE` mit der Löschung, wenn sie zwischen
  zwei Prüfpunkten liegt; `SPEC-222` Nr. 3 und Nr. 4 b), f) sagen nicht, wie der Abstand dann gemessen wird.
- E3: Ist das jüngste Glied strukturell beschädigt, prüft die Prüfung am Kettenkopf allein die `auditId`; `SPEC-222`
  Nr. 4 b), e) sagt nicht, ob dort neben `HASH_MISMATCH` ein weiterer Befund steht.
- E4: Ein Prüfpunkt, dessen Kopf fehlt, ohne dass das Aufbewahrungsverfahren ihn entfernt haben kann (nach einem
  Prüfpunkt mit Position oder als jüngster), ergibt `CHECKPOINT_HEAD_MISMATCH`; zwei Prüfpunkte an derselben Position
  gelten als in Ordnung. `SPEC-222` Nr. 4 b) regelt allein den Kopf, den die Aufbewahrung entfernt hat.
- E5: Eine Signaturzeit außerhalb von RFC 3339 (Jahr über 9999 oder vor 0) ergibt `CHECKPOINT_SIGNATURE_INVALID`, ein
  lesbares Ereignis, dessen Hash sich nicht bilden lässt, `HASH_MISMATCH`; `SPEC-222` Nr. 4 e) nennt den strukturell
  beschädigten Eintrag, nicht diese.
- E6: Ein Ausweis mit `from` nach `to`, ein Prüfpunkt mit `sequence` von null oder darunter und eine `keyId`, die der
  Bestand eines Mandanten zweimal führt, ergeben `CHECKPOINT_SEQUENCE_GAP` bzw. `CHECKPOINT_SIGNATURE_INVALID`;
  `SPEC-222` Nr. 2 a), Nr. 5 und Nr. 6 legen die Form fest, nicht den Befund.
- E7: Nennt der Provider für `VAULT` einen Schlüssel anderen Zwecks oder führt der erfasste Stand die Kennung mit
  anderem Zweck, endet die Bindung des Siegels mit `PSEUDONYMIZATION_UNAVAILABLE`, und der Abgleich ersetzt die Zeile
  nicht; `SPEC-236` Nr. 5 und Nr. 7 a), d) nennen den Zweck nicht.
- E8: Der Abgleich ersetzt eine vorhandene Siegelzeile nicht durch einen Schlüssel ohne erfassten Stand; `SPEC-236`
  Nr. 7 d) verlangt allein „ohne erfasstes“ `retiredAt`, `revokedAt`, `compromisedFrom` oder `destroyedAt`.
- E9: Ein Rückschritt des erfassten Stands oder der Siegelzeile endet teils mit `IllegalArgumentException`, teils mit
  `false`; `SPEC-236` Nr. 4 b), c) und Nr. 7 d) nennen die Form der Abweisung nicht.
- E10: Die Bindung fragt `activeKeyId` nach `keys` ein zweites Mal und weist eine abweichende Antwort ab; `SPEC-236`
  Nr. 5 verlangt `retiredAt` „aus derselben Provider-Sicht“, ohne zu sagen, wann zwei Aufrufe dieselbe Sicht sind.
- E11: Eine `keyId` außerhalb der Form nach `SPEC-236` Nr. 3 vom Provider macht die Bindung unmöglich; Nr. 5 nennt
  diesen Fall nicht als „nicht bestimmbar“.
- E12: Der erfasste Stand verlangt `version` 1 beim Anlegen und genau eins mehr je Fortschreibung; `SPEC-236` Nr. 4 c)
  nennt Compare-and-Set auf `version` ohne Schritt.
- E13: Das Fortschreiben eines `VAULT`-Schlüssels sperrt die Siegelzeile ausschließlich; `SPEC-236` Nr. 7 d) sagt das
  für die Änderung der Zeile, nicht für den Schlüssel.
- E14: Ein Wechsel von Zweck oder Kennung zwischen erwartetem und neuem Stand und das Erfassen von Aktivierung und Marke
  in einem Schritt werden abgewiesen; `SPEC-236` Nr. 4 b) nennt beides nicht.
- E15: Der Schlüsselbestand weist den Geltungsraum `INSTALLATION` mit `ScopeViolation` ab; `SPEC-441` Nr. 2 g)
  schränkt dort den Mandanten nicht ein.
- E16: Ein beschädigter jüngster Prüfpunkt zählt mit seiner `sequence` als vorhanden für `CHECKPOINT_NEWEST_MISSING`;
  `SPEC-222` Nr. 4 e) sagt nicht, ob er „vorhanden“ ist.
- E17: Der Abgleich ersetzt die Siegelzeile nicht durch dieselbe `keyId` mit späterem `validFrom`; `SPEC-236` Nr. 7 d)
  verlangt allein das spätere `validFrom` und nennt nicht, ob ein Schlüssel zwei Gültigkeitsbeginne haben kann.
- E18: Die unterlegene Erstbindung des Siegels wird einmal wiederholt und endet bei erneutem Scheitern mit
  `PSEUDONYMIZATION_UNAVAILABLE`; `SPEC-236` Nr. 7 b) verweist dafür auf `SPEC-237` Nr. 4, `SPEC-441` Nr. 2 e) lässt
  den Anwendungsfall bis `TRANSACTION_MAX_ATTEMPTS` wiederholen. Die Bindung endet mit `CONFLICT` (Lesart L8); kein
  Anwendungsfall in `blf-security` ruft sie, und keiner legt fest, wer die Grenze auf eine Wiederholung hält.
- E19 (beim Lesen der Bindung gefunden): Die Bindung fährt unter einer vorhandenen Zeile nur fort, wenn der Provider
  deren `keyId` mit deren `validFrom` nennt; `SPEC-236` Nr. 7 a) sagt „den Schlüssel der Zeile“ ohne `validFrom`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Änderung des Lastenhefts — die Punkte schärfen die Spezifikation; eine Lesart, die das Lastenheft berührt,
  geht als Frage an den Operator.
- Keine Änderung am Hauptcode — jeder Satz in §3 bestätigt, was `blf-security` tut; ein Satz, der eine Änderung
  verlangte, wäre eine neue Zusage und ginge zurück an den Planner.
- Fälle zu den Zusagen, die slice-344 belegt — sie liegen dort; dieser Slice ändert dort allein KDoc und, wo eine
  Lesart einem Satz weicht, die Zusicherung (L4).
- Der Abgleich selbst (`SPEC-236` Nr. 4, Nr. 7 d)) und die Grenze der Wiederholung im Anwendungsfall der Mutation —
  [slice-280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) bzw.
  [slice-317](../open/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) tragen sie (§3, benannt statt
  gebaut).
- Die Sicht des Providers auf dem Weg der `MAC`-Schlüssel (`PseudonymEqualityForms`) — sie gehört nicht zum
  Gegenstand von slice-344; E10 gilt für die Bindung des Siegels.
- Keine E2E-Läufe im Lauf — der Diff ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7
  ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b)).

## 2. Definition of Done

- [x] Spezifikation: Je E1 bis E19 und L1 bis L8 steht ein Satz in `SPEC-193`, `SPEC-222` oder `SPEC-236` (Tabelle
      „Entscheidung je Punkt“ in §3), mit einer Zeile in der Historie ohne ADR und Slice; keiner enthält eine neue
      Zusage oder widerspricht dem Lastenheft. Was ein Satz einem anderen Träger zuweist, steht in dessen Ziel oder DoD.
- [x] Fälle: Je Satz ein Fall in den Testquellen von `blf-testing` über den gebundenen Doubles, oder ein vorhandener
      Fall, dessen KDoc den Satz statt der Lesart nennt und dessen Zusicherung ihm folgt; die Matrix in §3 steht vor dem
      ersten Fall. Je tragender Bedingung eine rot gesehene Mutation im Wegwerf-Arbeitsbaum des committeten Stands,
      Tabelle in §3; eine grüne trägt ihren Grund.
- [x] Reiner Spec- und Test-Slice: Außer Dokumenten unter `docs/` ändern sich nur `spec/specification.md`,
      `blf/testing/blf-testing/src/test/` und `stempel/`.
- [x] `make test` und `make gates` grün; `make stempel-check` nennt keine Integrationseinheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). E2E-Targets laufen nicht: Der Diff
      ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (Nr. 6 b)).
- [x] Review und Verifikation, Closure-Notiz mit Steering-Loop-Lerneintrag, Beobachtungs-Register fortgeschrieben.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-193`, `SPEC-222`, `SPEC-236`, Fehlercode `AUDIT_CONFIGURATION_INVALID`, Historie) | update | Sätze zu E1 bis E19, L1 bis L8 |
| `blf/testing/blf-testing/src/test/` (`AuditPruefoperationTest`, `AuditPruefBestand`, `PseudonymSiegelTest`, `PseudonymSchluesselstandTest`) | update | Fälle zu den neuen Sätzen, KDoc der Fälle aus slice-344 |
| [slice-280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md), [slice-317](../open/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) | update | übernommene Sätze in der DoD |
| `stempel/` | update | Stempel, die `make test` und `make integration-test` schreiben (`AGENTS.md` §3.8) |

**Gelesen wurden:** `SPEC-193`, `SPEC-222` Nr. 2 bis 6, `SPEC-236` Nr. 1 bis 5 und 7, `SPEC-237` Nr. 4, `SPEC-441`
Nr. 2 d), e), g), `SPEC-301` Nr. 5 b), c), `SPEC-207`, `SPEC-244`, `SPEC-480` Nr. 6 f);
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md).

**Stufe:** alle Fälle Unit nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 a). **Doubles:**
allein die gebundenen (`MemoryAuditKeys`, `MemoryPseudonymKeys`, `MemoryRecordStore`, `MemoryAuditChainStore`); Sichten
reichen jeden Aufruf weiter und spielen allein Fehler ein: `PruefSchluesselSicht` eine doppelt geführte `keyId` (E6),
eine Sicht über `MemoryPseudonymKeys` einen Schlüssel mit anderem Zweck in `keys` (E7) und eine Aktivierung durch den
Betreiber zwischen zwei Aufrufen (E10). **Testnähte:** eine — T6 hält die Liste in `governance.before` als Referenz,
und das Speicher-Double kopiert sie beim Schreiben und Lesen nicht; kopiert es künftig, wird T6 rot, nicht still grün.
**Fall → Ziel:** kein Fall entfällt oder zieht um.

**Benannt statt gebaut:** der Abgleich, der `compareAndSetKey` und `compareAndSetSeal` ruft, mit dem, was er beim ersten
Erfassen eines Schlüssels festhält (Träger slice-280); die Grenze auf eine Wiederholung der unterlegenen Erstbindung und
`PSEUDONYMIZATION_UNAVAILABLE` danach im Anwendungsfall der Mutation (Träger slice-317).

#### Entscheidung je Punkt

Jeder Satz bestätigt das Verhalten der Umsetzung; „Stelle“ ist der Ort des Satzes in der Spezifikation.

| Punkt | Stelle | Satz (Kurzform) | Fall |
|---|---|---|---|
| E1, L7 | `SPEC-193`, Fehlercode | Intervall über null bis 24 h; die Prüfoperation prüft den Wert bei ihrer Einrichtung | neu T1 |
| E2 | `SPEC-222` Nr. 4 f) | bei `DELETED` endet der Abstand spätestens mit dem Übergang (`since`) | neu T2 |
| E3 | `SPEC-222` Nr. 4 b) | beschädigtes letztes Ereignis: Kopf allein über die `auditId` | neu T3 |
| E4, L2 | `SPEC-222` Nr. 4 b) | fehlender Kopf des jüngsten oder nach einem geschützten: `CHECKPOINT_HEAD_MISMATCH`; vor dem älteren ebenso; derselbe Kopf kein Befund | neu T4; L2: vorhandener Fall |
| L1 | `SPEC-222` Nr. 4 b) | Kopf mit anderem Ereignis oder Hash: `CHAIN_BROKEN` | vorhandener Fall |
| E5 | `SPEC-222` Nr. 2 c), Nr. 4 e) | Zeit außerhalb 0000 bis 9999 unzulässig; Hash nicht bildbar: `HASH_MISMATCH` | neu T5, T6 |
| L3 | `SPEC-222` Nr. 2 c) | Hash außerhalb der Form ist unzulässige Zeichenkette | vorhandener Fall |
| L4 | `SPEC-222` Nr. 4 e) | Ereignis fremder Kette: `CHAIN_BROKEN` an seiner `auditId` | vorhandener Fall, Zusicherung auf den Code |
| L6 | `SPEC-222` Nr. 4 e) | Stelle: `sequence` bzw. `auditId` | vorhandene Fälle |
| E16 | `SPEC-222` Nr. 4 e) | beschädigter Prüfpunkt zählt mit seiner `sequence` als vorhanden | neu T7 |
| E6 | `SPEC-222` Nr. 4 h), Nr. 5 | doppelte `keyId`: Signatur ungültig; `from` nach `to` und `sequence` ≤ 0: `CHECKPOINT_SEQUENCE_GAP` | neu T8 |
| E12, L5 | `SPEC-236` Nr. 4 c) | `version` 1, je Fortschreibung genau eins mehr | neu T9; L5: vorhandener Fall |
| E9 | `SPEC-236` Nr. 4 c) | abgewiesen: nichts geändert; Form keine Festlegung | KDoc der vorhandenen Fälle |
| E14 | `SPEC-236` Nr. 4 b) | Kennung und Zweck bleiben; keine Aktivierung bei Marke im fortgeschriebenen Stand | neu T10 |
| E15 | `SPEC-236` Nr. 4 d) | Stand und Zeile allein im Geltungsraum `TENANT` ihres Mandanten | neu T11 |
| E7, E10, E11 | `SPEC-236` Nr. 5 | für den `VAULT`-Schlüssel nicht bestimmbar: Form, anderer Zweck, nicht in `keys`, zwei verschiedene Antworten | neu T12, T13, T14 |
| E7, E19 | `SPEC-236` Nr. 7 a) | Schlüssel der Zeile mit `validFrom`; erfasster Stand mit Zweck `VAULT` | neu T12, T15 |
| E18, L8 | `SPEC-236` Nr. 7 b) | unterlegene endet mit `CONFLICT`; eine Wiederholung durch den Anwendungsfall | vorhandener Fall; Rest slice-317 |
| E7, E8, E13, E17 | `SPEC-236` Nr. 7 d) | was der erfasste Bestand beim Wechsel und Anlegen der Zeile abweist (andere `keyId`, erfasster Stand mit Zweck `VAULT`, ohne Marke); Sicht, Läufe und Zweck des ersten Datensatzes hält der Abgleich, Übergabe slice-280; Stand eines `VAULT`-Schlüssels unter ausschließlicher Sperre | neu T12, T16, T17 |

#### Matrix der Stände

| Zelle | Stand | Erwartung | Stelle |
|---|---|---|---|
| T1 | Intervall 0, −1 ns, 1 ns | `AUDIT_CONFIGURATION_INVALID`, ebenso, eingerichtet | `SPEC-193` |
| T2 | Intervall 1 h, Prüfpunkte im Abstand 10 h; Übergang nach `DELETED` 1 h und 1 h + 1 ns nach dem älteren, vor beiden | kein Befund; genau `CHECKPOINT_OVERDUE`, Fenster vom älteren bis zum Übergang; kein Befund | `SPEC-222` Nr. 4 f) |
| T3 | letztes Ereignis beschädigt, Kopf mit seiner `auditId`; mit fremder `auditId` | genau `HASH_MISMATCH` an ihm; dazu `CHAIN_BROKEN` | Nr. 4 b) |
| T4 | Kopf fehlt nach einem geschützten; beim jüngsten; beim ältesten vor einem geschützten; zwei Prüfpunkte mit demselben Kopf; beim ältesten vor einem beschädigten jüngeren | `CHECKPOINT_HEAD_MISMATCH` an der `sequence`; ebenso; kein Befund; kein Befund; `CHECKPOINT_SIGNATURE_INVALID` am beschädigten und `CHECKPOINT_HEAD_MISMATCH` am ältesten (jüngster lesbarer) | Nr. 4 b) |
| T5 | `signedAt` im Jahr 10000, −1; 0000-01-01, 9999-12-31T23:59:59.999999999Z; `gap.to` im Jahr 10000 | `CHECKPOINT_SIGNATURE_INVALID`; kein Befund; genau `CHECKPOINT_SIGNATURE_INVALID` und `CHECKPOINT_SEQUENCE_GAP` an der `sequence` | Nr. 2 c), Nr. 5 |
| T6 | lesbares Ereignis, dessen Inhalt keinen Hash ergibt | genau `HASH_MISMATCH` an ihm | Nr. 4 e) |
| T7 | jüngster Prüfpunkt beschädigt, `lastKnownSequence` gleich und eins darüber | allein `CHECKPOINT_SIGNATURE_INVALID`; dazu `CHECKPOINT_NEWEST_MISSING` | Nr. 4 e) |
| T8 | `keyId` doppelt im Bestand; `gap.from` 1 ns nach und gleich `gap.to`; Prüfpunkte −1, 0, 1, auch mit beschädigtem 0 | `CHECKPOINT_SIGNATURE_INVALID`; `CHECKPOINT_SEQUENCE_GAP` bzw. `RESTORE_GAP`; `CHECKPOINT_SEQUENCE_GAP` an −1 und 0, beim beschädigten dazu `CHECKPOINT_SIGNATURE_INVALID` an 0 | Nr. 4 h), Nr. 5 |
| T9 | Anlegen mit `version` 0 und 2; Fortschreibung um zwei | abgewiesen, nichts angelegt bzw. geändert | `SPEC-236` Nr. 4 c) |
| T10 | Fortschreibung mit anderem Zweck; auf eine andere `keyId` gleichen Inhalts; Aktivierung zugleich mit je einer der vier Marken | abgewiesen, beide Datensätze unverändert | Nr. 4 b) |
| T11 | Lesen und Schreiben von Stand und Zeile, Bindung im Geltungsraum `INSTALLATION` | `ScopeViolation`, nichts geändert | Nr. 4 d) |
| T12 | Provider nennt für `VAULT` einen Schlüssel, den `keys` mit Zweck `MAC` führt; erfasster Stand des Schlüssels der Zeile mit Zweck `MAC`; Abgleich auf einen als `MAC` erfassten | `PSEUDONYMIZATION_UNAVAILABLE` ohne Zeile; ebenso; abgewiesen | Nr. 5, Nr. 7 a), d) |
| T13 | zwischen `keys` und zweitem `activeKeyId` aktiviert der Betreiber einen späteren Schlüssel | `PSEUDONYMIZATION_UNAVAILABLE`, ohne Zeile; danach bindet die Instanz den späteren | Nr. 5 |
| T14 | aktive `keyId` mit 64 und 65 Zeichen, mit Leerzeichen | bindet; `PSEUDONYMIZATION_UNAVAILABLE`; ebenso | Nr. 3, Nr. 5 |
| T15 | Provider nennt die `keyId` der Zeile mit anderem `validFrom` | `PSEUDONYMIZATION_UNAVAILABLE` | Nr. 7 a) |
| T16 | Abgleich auf einen Schlüssel ohne erfassten Stand; auf dieselbe `keyId` mit späterem `validFrom` | abgewiesen, Zeile bleibt | Nr. 7 d) |
| T17 | Fortschreiben eines `VAULT`- und eines `MAC`-Schlüssels | Siegelzeile `EXCLUSIVE` gelesen; Siegelzeile nicht gelesen | Nr. 7 d) |

#### Mutationen

Je Mutation ein Lauf von `:blf-testing:test` mit der Testklasse im Wegwerf-Arbeitsbaum des committeten Stands; die
Quelle liegt unter `blf/core/blf-security/src/main/kotlin/…/security/`. „Rot“ nennt den Fall, der fiel.

| Mutation | Stelle | Änderung | Ergebnis |
|---|---|---|---|
| M-E1a | `StoredAuditVerifier` | Glied `signingInterval <= Duration.ZERO` entfernt | rot: T1 |
| M-E1b | ebenda | `<=` zu `<` | rot: T1 |
| M-E2a | `AuditCheckpointChecks.checkOverdue` | Ende ohne Löschzeit | rot: T2 |
| M-E2b | ebenda | `minOf` zu `maxOf` | rot: T2 und der Fall „aktiv und gelöscht“ |
| M-E3 | `AuditRecordChecks.finish` | Hash immer verglichen | rot: T3 |
| M-E4a | `AuditRecordChecks.protectedHead` | Glied `lastPosition > 0` entfernt | rot: T4 |
| M-E4b | ebenda | Glied `entry === latest` entfernt | rot: T4, auch allein die Zelle mit beschädigtem jüngeren |
| M-E4c | ebenda | `<` zu `<=` | rot: T4, T8 |
| M-E5a | `AuditCheckpointSignatures` | Prüfung der Länge 30 entfernt | rot: T5 |
| M-F3 | `AuditCheckpointChecks.checkSequence` | Ausweis mit ungültiger Signatur erklärt den Sprung | rot: T5 (`gap.to` im Jahr 10000) |
| M-E5b | `AuditRecordChecks.eventHashMatches` | nicht bildbarer Hash gilt als passend | rot: T6 |
| M-E6a | `AuditCheckpointChecks.checkSequence` | Glied `gap.from <= gap.to` entfernt | rot: T8 |
| M-E6b | `AuditCheckpointChecks.nextSequence` | Glied `sequence > 0` entfernt | rot: T8 mit beschädigtem 0; ohne diese Zelle grün, weil `checkSequence` lesbare Prüfpunkte selbst prüft |
| M-E6c | `AuditCheckpointChecks.checkSignature` | `singleOrNull` zu `firstOrNull` | rot: T8 |
| M-E16 | `AuditCheckpointChecks.check` | beschädigter Prüfpunkt setzt die Sequenz nicht | rot: T7 und der Fall „ohne Sprung“ |
| M-L4 | `AuditRecordChecks.acceptReadable` | Glied `!inScope` entfernt | rot: Fall der fremden Kette |
| M-E7a | `PseudonymSealBinding.providerActive` | Zweck-Glied entfernt | rot: T12 |
| M-E7b | `PseudonymSealBinding.providerSeal` | Zweck-Glied entfernt | rot: T12 |
| M-E7c | `RecordPseudonymKeyStore.compareAndSetSeal` | Zweck-Glied entfernt | rot: T12 |
| M-E10 | `PseudonymSealBinding.providerActive` | zweiter Aufruf von `activeKeyId` entfernt | rot: T13 |
| M-E11a | ebenda | `validKeyId` entfernt | rot: T14 |
| M-E11b | `validKeyId` | Form mit Leerzeichen und 65 Zeichen | rot: T14 |
| M-E12a | `RecordPseudonymKeyStore.compareAndSetKey` | `version == 1` beim Anlegen entfernt | rot: T9 |
| M-E12b | `RecordPseudonymKeyStore.checkProgress` | genau eins zu größer | rot: T9 |
| M-E13 | `RecordPseudonymKeyStore.compareAndSetKey` | Sperre der Zeile entfernt | rot: T17 |
| M-E13b | ebenda | Sperre auch beim `MAC`-Schlüssel | rot: T17 |
| M-E14a | `RecordPseudonymKeyStore.checkProgress` | Glied der `keyId` entfernt | rot: T10 |
| M-E14b | ebenda | Glied des Zwecks entfernt | rot: T10 |
| M-E14c | ebenda | `next.canBeActive` zu `old.canBeActive` | rot: T10 |
| M-E15 | `requireKeyScope` | `INSTALLATION` zugelassen | rot: T11 |
| M-E16b | `RecordPseudonymKeyStore.compareAndSetSeal` | Abweisung ohne erfassten Stand entfernt | rot: T16 |
| M-E17 | ebenda | Glied der anderen `keyId` entfernt | rot: T16 |
| M-E19 | `PseudonymSealBinding.acquire` | nur die `keyId` verglichen | rot: T15 |

Die vorhandenen Fälle zu L1, L2, L3, L5 und L8 ändern allein ihr KDoc; ihre Zusicherung und die Mutationen dazu
stehen in [slice-344](../done/slice-344-auditpruefung-und-schluesselbestand-belegen.md) §3. Der Fall zu L4 sichert jetzt
den Code zu (M-L4). Die dort grünen Mutationen M43, M47, M63 und M64 sind hier M-E17, M-E16b, M-E13 und M-E12a, rot.

## 4. Trigger

**Start** (`open` → `next`): Die Closure von slice-344 liegt vor, und kein Slice, der `blf-security` ändert, liegt in
`in-progress/`.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün. E2E-Targets laufen an der Closure nicht: Der Diff
ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, und nach Nr. 6 b) fährt ein Diff ohne Auslöser keines.

## 6. Risiken und offene Punkte

- Eine Festlegung zu E2 berührt `SPEC-301` Nr. 5 (Löschlauf) — **Ausgang:** entfallen. Der Satz in `SPEC-222` Nr. 4 f)
  stützt sich auf Nr. 3, die für `DELETED` wörtlich sagt, dass kein Prüfpunkt im Intervall mehr entsteht; `since` ist
  der Zeitpunkt im letzten Schritt des Löschlaufs. `SPEC-301` Nr. 5 bleibt unverändert, der Hauptcode ebenso, und
  M-E2a und M-E2b sind rot (Review I-2, Verifikation V-3).

## 7. Closure-Notiz

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

- **Was hat funktioniert:** Jeder Punkt E1 bis E19 und L1 bis L8 hat einen Satz in `SPEC-193`, `SPEC-222` oder
  `SPEC-236` und einen Fall (T1 bis T17) oder einen vorhandenen Fall, dessen KDoc den Satz nennt; der Hauptcode blieb
  unverändert. Die Matrix stand vor dem ersten Fall (`9db90d72c` vor `531da4dd1`), und jede tragende Bedingung hat eine
  rote Mutation; die in slice-344 grünen M43, M47, M63 und M64 sind hier als M-E17, M-E16b, M-E13 und M-E12a rot.
  `blf-security` steht bei 97,3 % der Zeilen, die Untergrenze 95 bleibt nach
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.
- **Was ging anders als geplant:** Dreimal sagte ein präzisierender Satz einem anderen Träger mehr zu, als dieser trägt:
  zweimal dem Bestand in `SPEC-236` Nr. 4 c) und Nr. 7 d) (F-1, MEDIUM, merge-blockierend) und nach der Nacharbeit dem
  Aufbewahrungsverfahren in `SPEC-222` Nr. 4 b) (1) (N-1, V-1). F-1 wurde in der Nacharbeit auf die Abweisungen des
  Bestands zurückgeschnitten, V-1 an dieser Closure als Regel der Kopfprüfung gefasst (`cfaa2397f`). §5 nannte
  Durchstiche, obwohl der Diff keinen Auslöser hat (V-2); berichtigt.
- **Review:** [Review](../../../reviews/2026-12-13-slice-409-review.md) samt Nachschau, nachgearbeitet in `d370a5acf`,
  `2abbf3f89`, `43a4f2731` und `e50d48809`.
  - F-1 (MEDIUM, Zusage des Bestands ohne Prüfform): behoben, Nr. 4 c) und Nr. 7 d) zählen allein die Abweisungen von
    `compareAndSetKey`, `checkProgress` und `compareAndSetSeal` auf; Ereignis, Sicht, `REKEY_VAULT` und der erste
    Datensatz anderen Zwecks stehen in der DoD von
    [slice-280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md).
  - F-2 (LOW, beschädigter jüngster Prüfpunkt in der Kopfprüfung): behoben, neue Zelle in T4; die Folge N-1 ist V-1.
  - F-3 (LOW, Enthaltensein statt Befundmenge in T5): behoben, M-F3 rot.
  - F-4 (LOW, T6 hängt am Aliasing des Doubles): als Testnaht in §3 geführt.
  - F-5 (LOW, Satz in Nr. 5 weiter als seine Fälle): behoben, er gilt allein für den `VAULT`-Schlüssel.
  - I-1 (Welle): behoben. I-2: Ausgang in §6. I-3: behoben.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-13-slice-409-verifikation.md), DoD bis zur Closure erfüllt,
  kein blockierender Befund.
  - V-1 (LOW): behoben in `cfaa2397f`. `SPEC-222` Nr. 4 b) (1) sagt jetzt, welchen fehlenden Kopf die Kopfprüfung als
    vom Aufbewahrungsverfahren entfernt hinnimmt, und schreibt dem Verfahren nichts über `SPEC-123` c) hinaus zu; Fall
    und Code unverändert. Historienzeile ohne ADR und Slice.
  - V-2 (LOW): §5 und DoD nennen keine E2E-Läufe mehr; die Closure fährt keine, `SPEC-542` Anm. 10 Nr. 6 b).
  - V-3 (INFO): Ausgang in §6, entfallen.
  - V-4 (INFO): Evidence im Register (unten); im Lauf der Closure kippte kein Bit, `stempel/` blieb unverändert.
- **Benannt statt gebaut, mit Träger:** der Abgleich mit dem ersten Erfassen eines Schlüssels (E14) in
  [slice-280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md); die Grenze auf eine Wiederholung der
  unterlegenen Erstbindung und `PSEUDONYMIZATION_UNAVAILABLE` danach (E18, L8) in
  [slice-317](../open/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md), je mit Fall in der DoD.
- **Belege mit Commit:** `git merge main` ohne Änderung, `main` (`f667c39ad`) ist Basis des Zweigs. Auf `cfaa2397f`
  nacheinander: `make docs-check-host` (4G) Exit 0; `make gates` (12G) Exit 0 in 127 s (contract-test 556 Fälle
  `PASS`, `blf-security` 97,3 % bei Untergrenze 95, umzugsbilanz bilanzpflichtig 0, Stichprobe
  `test-blf-api-jdk21` und `fixtures-umzugsbilanz` `PASS`); `make contract-test` (8G) Exit 0 in 21 s (556 Fälle
  `PASS`, übernommen); `make stempel-check` (8G) Exit 0 in 34 s, „Selbstprobe und Stempel gueltig“, keine
  Integrations- oder Generator-Einheit ohne gültigen Stempel, daher kein `make integration-test`
  ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Kein Lauf änderte `stempel/`. Keine
  E2E-Targets, kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7.
- **Risiken aus §6:** E2 berührt `SPEC-301` Nr. 5: **entfallen**, Beleg in §6.
- **Lerneintrag (geschärfte Regel, benannt, nicht verkörpert):** Ein Satz der Spezifikation, der beim Präzisieren
  einem anderen Träger ein Verhalten beilegt („entfernt nur“, „weist ab“, „hält“), wird vor dem Commit gegen die Stelle
  gelesen, die diesen Träger festlegt; trägt sie es nicht, wird er als Regel des präzisierten Prüfers gefasst oder mit
  Fall an den Träger übergeben. Im Review dieses Slice ist die Klasse dreimal aufgetreten, im Register einmal gezählt.
- **Beobachtungs-Register:**
  - `BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger`
    ([Eintrag](../observations/BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger/observation.md)) neu
    angelegt, Beleg `evidence/slice-409.md`; ein Beleg, unter der Schwelle. Nahe bei
    `BEO-ALL/spec-zeile-sagt-mehr-als-ihre-tragende-stelle`, dort begründet eine Zeile mit einer Stelle.
  - `evidence/slice-409.md` in `BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing`
    ([Eintrag](../observations/BEO-ALL/abdeckungsbit-schwankt-mit-dem-timing/observation.md)) ergänzt
    (`MemoryProcessEngine`, `blf-testing-jdk21`); vier Belege, über der Schwelle, der Ausgang gehört in den Lese-Schritt
    der Closure von wave-011.
- **Drei Paarungen:** prüft die Closure von wave-011.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
