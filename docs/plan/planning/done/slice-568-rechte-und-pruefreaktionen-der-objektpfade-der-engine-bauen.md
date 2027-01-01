# Slice slice-568: Rechte und Prüfreaktionen der Objektpfade der Engine bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) ·
[ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) ·
[ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md).

**Berührte Spec-Stellen:** `SPEC-388` Nr. 1 a) · `SPEC-386` Nr. 4 f), Nr. 5 und Nr. 9 a) (2) und (3) ·
`SPEC-382` Nr. 7 · `SPEC-004` d) und h) · `SPEC-361` Nr. 2 ·
`SPEC-440` Nr. 5 l) und Nr. 6 b) · `SPEC-366` Nr. 1 a) · `SPEC-356` Nr. 7.

**Verantwortlich:** Claude (slice-568)

**Autor:** Claude (Planner, Schnitt aus
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md)). **Datum:**
2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: die Stellen **Nr. 6, 8, 9, 11 und 18** der Tabelle in §1 von
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md), geschnitten bei
der
Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md), Teil 434b). Frage, Ist bei Aufnahme
und Erwartung für den Bau stehen dort unter derselben Nummer; dieser Plan wiederholt sie nicht.

**Ziel:** Eine unbekannte Antwort der Rechteprüfung wirkt wie eine nicht erreichbare Policy, und `ObjectWriter` nimmt
mehrere Handelnde an, wie es sein Vertrag sagt. Für die übrigen Stellen steht der Code; ein Fall belegt
sie, wo noch keiner es tut.

**Ist bei der Planung** — die Nummern sind die der Tabelle in
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md):

- Nr. 6, **gebaut, Nachweis offen.** Seit
  [slice-789](../done/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md)
  behandeln `ObjectMutationRights`, `RecalculationRightCheck` und `AssignmentGate` einen unbekannten
  Code über `RightsCheck.Reject.reason()` wie `POLICY_UNAVAILABLE`. Der
  [Nachweis von 789](../../../reviews/2026-12-30-slice-789-uebergabe.md) trägt die Abbildung des Codes.
  `RecalculationRightCheckTest` prüft `ACCESS_DENIED` ohne Vermerk direkt an der Prüfung.
  `RecalculationBlockJobsTest` und `RecalculationRunnerClaimTest` prüfen den Ausfall mit dem bekannten
  Code am Läufer. RC-2 verbindet die unbekannte Antwort mit dem gespeicherten Auftrag, auch beim
  erneuten Prüfen eines Vermerks. RC-1 gleicht in B alle Befehlswege mit den Nachweisen von 789 ab.
- Nr. 8, gebaut: `RecalculationRightCheck.checkBlocked` lässt die `causes` eines Vermerks allein bei der Prüfung weg,
  die ihn beendet; `checkFree` nimmt die aller Vermerke. Seit
  [slice-582](../done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) gehen auch
  unbekannte Urheber ein. VU-1 belegt, dass die Urheber
  eines anderen Vermerks mitzählen. Welche Urheber der endende Vermerk selbst beiträgt, regelt
  [slice-628](../open/slice-628-vermerk-beenden-und-beitraege-abloesen.md) neu (P1 dort).
- Nr. 9, gebaut: Ohne gebundene Prüfung weist `ObjectComponent.checkActiveModel` bei aktivem Modell ab;
  `EngineObjectWriter` weist eine rechterelevante Eingabe ohne Prüfung mit `POLICY_UNAVAILABLE` und Audit ab.
  `ObjectWriteBack` geht einen eigenen Weg ohne diese Prüfung.
- Nr. 11, gebaut in B: `EngineObjectWriter` nimmt mehrere Handelnde an und weist eine verletzte Vorbedingung mit
  `IllegalArgumentException` ab. Grenze des Baustands: genau eine Änderung je Aufruf und allein `APPLY` (Träger unten).
- Nr. 18, gebaut: `EngineObjectWriter.comparePseudonyms` nennt die verglichenen Attribute, `IdentityMutationGuard`
  unterscheidet die drei Zustände. Belegt in `EngineObjectWriterTest`, `MutationGuardTest` (`open-iam-identity`) und
  `ObjectMutationCommandRightsTest`; dem letzten fehlt der Tag.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die übrigen Stellen der Tabelle —
  [slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) (Nr. 3, 4, 5,
  7, 17)
  und
  [slice-569](../open/slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md)
  (Nr. 1, 2, 10, 12 bis 16).
- Fälle zu Wegen, die der Hauptquelltext noch nicht führt (etwa der Lauf einer führenden Quelle in Nr. 9 oder der
  fällige Austritt mit `lifecycle-scheduler` in Nr. 11) — der Slice, der den Weg baut, trägt den Fall, für den
  Quellenlauf [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md), für den
  Austritt [slice-623](../open/slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md).
  §3 nennt vor dem Code, welche Wege der Bestand führt.
- `jobs` mit den Urhebern je Auftrag und die Prüfung unbekannter Urheber gegen jede Identität (`SPEC-386` Nr. 3 und
  Nr. 9 a), Fassung nach Lastenheft 0.115.0) —
  [slice-582](../done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md). Stelle
  Nr. 8 wird
  vor dem Start gegen den geltenden Wortlaut gelesen.
- `validations = NONE` und Beziehungen als Änderung des `ObjectWriter` (Nr. 11) —
  [slice-705](../open/slice-705-entzug-ohne-validierung-im-objectwriter.md)
  lässt beides zu. Hier bleibt `NONE` abgewiesen; der Fall belegt die Reaktion.
- Mehrere Änderungen je Aufruf (Nr. 11) —
  [slice-770](../open/slice-770-mehrere-aenderungen-je-aufruf-des-objectwriter.md) in
  `wave-005-iam`, unmittelbar vor
  [slice-705](../open/slice-705-entzug-ohne-validierung-im-objectwriter.md): Kein Aufrufer in
  dieser Welle nutzt sie, und sie brauchen eine gemeinsame Rechteprüfung. Bis dahin weist `ObjectWriter` sie mit
  `IllegalArgumentException` ab; der KDoc am Vertrag nennt diese Grenze.
- Keine Änderung der Spezifikation — eine Lücke geht als Frage an die Spezifikation (Rückführung in §4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Unbekannte Antwort (Nr. 6): Ein `Reject` mit einem anderen Code wirkt am Befehl und in der Neuberechnung wie
      `POLICY_UNAVAILABLE` (RC-1, RC-2). A belegt RC-2 am Läufer. B belegt RC-1 und wiederholt RC-2
      am integrierten Stand. Jede Zelle hat ihren Unit-Fall und ihre rote Mutation.
- [x] Vertrag von `ObjectWriter` (Nr. 11): Mehrere Handelnde sind zulässig, der erste Handelnde steht im
      Audit, und eine verletzte Vorbedingung ist `IllegalArgumentException` vor jedem Datenzugriff (SV-1, SV-3, SV-4).
- [x] Belege (Nr. 8, 9, 18): Jede übrige Zelle aus §3 hat ihren Fall mit seiner Spezifikationsstelle im KDoc und einer
      roten Mutation, die in einem eigenen Arbeitsbaum läuft (`AGENTS.md` §6). Ein vorhandener Fall, der eine Zelle ganz
      trägt, bekommt allein den Tag. Der Hauptcode bleibt dort; ein roter Fall ist eine
      Planänderung. Ausgenommen ist RE-1, aufgenommen am 2026-12-25 aus
      [slice-785](../done/slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md): Dort
      ändert sich der Hauptcode der drei Relationswege.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form.
- [x] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

### A. Unbekannte Abweisung am Auftrag der Neuberechnung

| Datei | Art | Aufgabe |
|---|---|---|
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/RecalculationUnknownRejectionTest.kt` | neu | RC-2 am echten Läufer, mit dem gebundenen Speicher des Testkits |
| `BlockBaselineWorld.kt` und `EngineWorld.kt` im Testkit | lesen | Vorbereitung, Prüfung und gespeicherter Stand |
| `RightsChangeGuard.kt` in `blf-api`, `RecalculationRightCheck.kt` und `RecalculationRunner.kt` in `blf-engine` | lesen | Abbildung des Antwortcodes und Rücknahme der Versuchszählung |
| `harness/README.md` §Sensors und `harness/sensors/test.md` | ergänzen | Nur die eigenen Fälle von `make test` im Fall-Commit |

`BlockBaselineWorld.calculate` setzt den Auftrag fällig und ruft `claim` und `process` auf.
Den Versuchszähler liest der Fall anschließend über `world.memoryUnitOfWork` und `world.jobs.find`
in einer neuen Transaktion. Er ruft den Stand der Urheber nur über `position()` ab.
Für den letzten zulässigen Versuch legt der Fall den Auftrag vor `calculate` im Testkit an.
Der Fall liest nach jedem Durchlauf vor einem weiteren Aufruf. Das erneute Fälligsetzen durch den
Aufbau belegt keine automatische Wiederaufnahme durch den Worker.

**Zustandsraum RC-2.** Jeweils dieselbe Berechnung mit geändertem Ergebnis und einem prüfpflichtigen
Attribut. Die Antwort ist ein `RightsCheck.Reject` mit `ACCESS_DENIED` bzw. als Vergleich
`POLICY_UNAVAILABLE`. Der Auftrag startet mit `attempts = 0` bzw. mit `MAX_RECALC_ATTEMPTS - 1`.
Bei einem Vermerk weicht das Ergebnis von `baseline` ab. Der Guard muss in jedem Durchlauf
tatsächlich antworten. Jeder Ausgang wird je Kombination mit und ohne gemeldeten Modellstand geprüft.

Für RC-2b setzt `seedBlock` die Eingabe `src` mit `rewritten` einmal auf falsch und einmal auf wahr.
Der Fall übergibt in `jobs` zwei `RecalculationBlockJob` mit verschiedenen Kennungen und
unterschiedlichen Urhebermengen. Der Vermerk trägt deren Vereinigung. Der zu prüfende Auftrag
hat eine dritte Kennung. Vor der ersten Berechnung und nach jeder Abweisung liest der Fall
`block()` neu und vergleicht den gespeicherten Stand mit dem vorgegebenen Vermerk.
Die Beiträge mit `revision` und `rejected` stehen außerhalb dieses Nachweises. Ihre Speicherung
übernimmt [slice-625](../open/slice-625-beitraege-eines-vermerks-speichern.md), das Eintragen und Ablösen
übernehmen 627 und 628.

| Zelle | Unit-Fall | Erwartung | Rote Mutation |
|---|---|---|---|
| RC-2a | Kein Vermerk, vorher bestimmter Wert | Wert bleibt bestimmt und unverändert. Kein Vermerk entsteht. | Fremden Code wie einen Vorteil behandeln oder den Wert unbestimmt schreiben. |
| RC-2b | Bestehender Vermerk mit beiden Aufträgen und beiden Ständen von `rewritten`, vorher unbestimmter Wert | Wert und alle Felder des `PortableRecalculationBlock` bleiben gleich. Insbesondere bleiben `inputs`, beide Zuordnungen von `jobId` zu `causes` in `jobs`, die gemeinsame Urhebermenge und die Version erhalten. | Nach der Abweisung einen vorhandenen Auftrag aus `jobs` entfernen, seine Urheber vertauschen oder `rewritten` umkehren, je bei sonst unverändertem Vermerk. Bei fremdem Code die Freigabe erteilen oder den Vermerk fortschreiben. |
| RC-2c | Beide Lagen aus RC-2a und RC-2b, jeweils auch ein zweiter Durchlauf mit derselben Auftragskennung | Je Durchlauf eine Prüfung, `RETRY` und dauerhaft `PENDING`, `attempts` wie vor der Übernahme, Lease freigegeben und nächste Ausführung in der Zukunft. Keine weitere Objektversion, keine Änderung an Urhebermenge und Berechnungsstand, kein neues Audit- oder Outbox-Ereignis. | In der Rechteprüfung den fremden Code weitergeben, die Erhöhung beim Fehler behalten oder auf null setzen, am letzten Versuch in Quarantäne schicken oder die Wiederholung sofort fällig machen. |
| RC-2d | Nach der Abweisung denselben Auftrag mit `Allow` erneut fällig setzen, einmal frei und einmal mit vollständig neu geschriebener Eingabe | `COMPLETED`, der neue Wert steht, ein bestehender Vermerk endet. | Prüfung umgehen, den Vermerk trotz Freigabe behalten oder den alten Wert beibehalten. |

Für jede Mutation muss ein Fall der neuen Klasse selbst rot werden. Die Proben laufen getrennt
in Wegwerfkopien des committeten Stands. Die Erzeugnisse bleiben dort. Der reguläre Nachweis in A
ist der Bericht von `blf-testing` aus `make test`. Stellt der Fall einen Produktfehler fest, ruht
der Bau bis zur Klärung und erneuten Planung. A erwirbt damit keinen Schreibzugriff auf Hauptcode.

### B. Befehlswege, Schreibvertrag und gemeinsame Nachweise nach Übergabe

Die Pfade sind übergeben (§4, „Übergabe am 2027-01-01“). Vorhandene Belege für RC-1 zählen, wenn der Satz am
jeweiligen Eingang samt Gegenprobe vollständig gedeckt ist.

**Bestand am übernommenen Stand.** slice-820 und slice-776 decken keine Zelle. 820 ändert die Aufbauten: Ein Principal
braucht `object.read`. 776 setzt Bereitschaft, Sperre und Formprüfung eines Aufrufs am Objektport in `ObjectCallForm`
vor jede Transaktion; `EngineObjectWriter` ist ein interner Vertrag und hat diese Folge nicht. Die Erwartungen der
Matrix bleiben. Vorhandene Fälle:

- RC-1: `ObjectMutationRightsOrderTest` für `update` und `AssignmentGateTest` für `END_ASSIGNMENT`, beide mit
  gemeldeten Auswertungen. Offen sind die leere Liste, die übrigen Befehle des Objektports, die Objekt- und
  Relationsbefehle des Prozesses und `ProcessStepDeferralTest` mit Auswertungen bei `PREPARE` und `APPLY`.
- BE-1: Die Ablehnung bei aktivem Modell ohne gebundene Prüfung steht je Prozessbefehl; die rechterelevante Eingabe
  eines berechneten Attributs ohne Prüfung prüft kein Fall am Kern.
- MG-1: `EngineObjectWriterTest` und `MutationGuardTest` tragen die drei Lagen ohne Tag zu `SPEC-366` Nr. 1 a). Die
  Form, die der Wächter je Lage am Prozessbefehl erhält, prüft kein Fall.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; der Slice ändert sie nicht |
| `EngineObjectWriter.kt` in `blf-engine` | update | Mehrere Handelnde, Vorbedingungen, `actor` (Nr. 11) |
| `ObjectComponent.kt` (Anlegen und Löschen einer Relation), `ObjectProcessRelationCommands.kt` · `write`, beide in `blf-engine` | update | die Ereignisse anhängen, bevor `applied` die Paare sperrt (`SPEC-440` Nr. 5 l); RE-1) |
| `ObjectWriter.kt` in `blf-api` | update | KDoc nennt die Grenzen des Baustands: eine Änderung je Aufruf, allein `APPLY` |
| `ObjectMutationRights.kt`, `ObjectProcessObjectCommands.kt`, `RecalculationRightCheck.kt`, `ObjectWriteBack.kt` in `blf-engine`, `AssignmentGate.kt` in `open-iam-access` | lesen | Abbildung des Codes, Urheber und Handelnde je Weg |
| `ObjectUnknownRightsAnswerTest.kt`, `RelationUnknownRightsAnswerTest.kt` mit `UnknownRightsAnswer.kt`, `ObjectWriterPreconditionsTest.kt`, `ObjectWriterActorsTest.kt`, `UncheckedModelInputTest.kt`, `RelationEventsBeforeParticipantTest.kt`, `GuardedPseudonymTest.kt` in den Tests von `blf-engine` | neu | RC-1 / SV-1 / SV-3, SV-4 / BE-1, BE-2 / RE-1 / MG-1 |
| `ObjectCommandsFixture.kt`, `RelationCommandsFixture.kt` in den Tests von `blf-engine` | update | wählbare Antwort der Rechteprüfung, Stand der Outbox beim Aufruf des Teilnehmers, Principal am Port |
| `RecalculationRightCheckTest.kt`, `EngineObjectWriterTest.kt`, `ObjectMutationCommandRightsTest.kt`, `ObjectProcessRelationCommandsTest.kt` in den Tests von `blf-engine` | update | VU-1, Tags zu MG-1 und SV-4 |
| `ProcessStepDeferralTest.kt`, `ArchiveDeletionReplayTest.kt` in `blf-testing`, `AssignmentGateTest.kt` in `open-iam-access`, `MutationGuardTest.kt` in `open-iam-identity` | update | RC-1 am Prozessschritt und bei `END_ASSIGNMENT` mit leerer Liste, Tags zu SV-4 und MG-1 |
| `harness/README.md` §Sensors, `harness/sensors/test.md`, `docs/developer/spec-abdeckung.md` | ergänzen | Fälle im jeweiligen Commit und neu erzeugte Matrix |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

**RC-1 am Prozess.** Am Objektbefehl prüft der Fall die Abbildung der fremden Antwort auf
`CommandRejected(ErrorCode.POLICY_UNAVAILABLE.name, event)` samt Auswertungen im Ereignis.
`ProcessStepDeferralTest` übernimmt diese Abweisung je bei `PREPARE` und `APPLY`.
Bei jeder Wiederholung bleibt `stepAttempts` gleich, `stepDeferrals` steigt um eins und
das Audit erhält genau einmal das Ereignis mit den gemeldeten Auswertungen.
Ein gezählter Versuch, eine fehlende Verschiebung oder der Verlust einer Auswertung
muss den jeweiligen Fall brechen.

**Matrix:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| RC-1 | Nr. 6. `RightsCheck.Reject(ACCESS_DENIED)` mit leerer Liste und mit gemeldeten Auswertungen am Objektport, bei einem Relationsbefehl, am Objektbefehl eines Prozesses und bei `END_ASSIGNMENT` | `POLICY_UNAVAILABLE`, Audit übernimmt die gemeldeten Auswertungen, ergänzt kein ungenanntes Modell. Keine Fachänderung. Beim Prozess Wiederholung ohne Versuch. | Unit | Je Stelle den fremden Code weiterreichen, eine Auswertung verlieren oder ein Modell erfinden. |
| RC-2 | Nr. 6. Dieselbe Antwort in der Neuberechnung mit und ohne Vermerk | Wie bei Ausfall der Policy ohne fachliche Wirkung wiederholen. | Unit | RC-2a bis RC-2d in A |
| VU-1 | Nr. 8: zwei Vermerke mit verschiedenen Urhebern; je eine Prüfung, die den einen beendet, und eine, die keinen beendet | die Urheber des anderen Vermerks werden mitgeprüft | Unit | allein die Urheber des geprüften Vermerks zählen |
| BE-1 | Nr. 9: rechterelevante Eingabe eines berechneten Attributs ohne gelaufene Prüfung, je im Befehl eines Principals und eines Prozesses | `POLICY_UNAVAILABLE`, auditiert, nichts geschrieben | Unit | Schreiben ohne Prüfung |
| BE-2 | Nr. 9: dieselbe Eingabe durch das Zurückschreiben einer Berechnung; bei nicht auswertbarer Policy | geschrieben bzw. nach `SPEC-386` Nr. 9 a) (3) wiederholt; keine Abweisung aus Nr. 5 | Unit | Zurückschreiben abgewiesen |
| SV-1 | Nr. 11: Vorbedingungen: leere Änderungsmenge; leeres `actors`; `NONE` außerhalb seiner Wege; fremdes und schon verwendetes Handle. Grenze des Baustands (§1): mehr als eine Änderung (Träger slice-770); `NONE` auch auf seinen Wegen (Träger slice-705) | je `IllegalArgumentException` vor jedem Datenzugriff, ohne Kennung, Code und Audit | Unit | je Prüfung entfällt; andere Ausnahme |
| SV-3 | Nr. 11: zwei Handelnde | `actor` jedes Audit-Ereignisses ist der erste; beide gehen in Wächter und Prüfung ein | Unit | letzter im Audit; allein der erste geprüft |
| SV-4 | Nr. 11: `actor` je Weg, den der Hauptquelltext führt: Principal, Prozess, Neuberechnung, Anwenden des Löschprotokolls | der Eintrag, den `SPEC-440` Nr. 6 b) je Weg nennt; die Urheber allein in `causes` | Unit | Urheber als `actor` |
| MG-1 | Nr. 18: genanntes pseudonymisiertes Attribut: Vergleich gleich, verschieden, fehlt; geführtes Attribut ohne Pseudonymisierung | Gleich: genannt, gespeicherte Form. Verschieden: genannt, `ATTRIBUTE_SOURCE_MANAGED`, am Prozessbefehl die neue Form im Nachher. Fehlt: nicht genannt, `PSEUDONYMIZATION_UNAVAILABLE`. Ohne Pseudonymisierung: `ATTRIBUTE_SOURCE_MANAGED`. Am Objektport belegt der Fall das Vergleichsergebnis und dass die gespeicherte Form allein bei Gleichheit steht. Form im Nachher am Objektport: Folge-Slice | Unit | nicht verglichenes Attribut genannt |
| RE-1 | Anlegen und Löschen einer Relation über den Objektport, Relationsbefehl eines Prozesses, je mit einem Teilnehmer, der den Stand der Outbox aufzeichnet | die Ereignisse sind angehängt, bevor der Teilnehmer läuft (`SPEC-440` Nr. 5 l)) | Unit | Teilnehmer zuerst, je Weg |

**Gegenproben.** Je Zelle einzeln in einem Klon von `833673e95`, jede mit Treffer des Musters und rotem Fall:

- RC-1 je an Objektpfaden und `END_ASSIGNMENT`: fremder Code, erfundenes Modell; an den Objektpfaden verlorene
  Auswertung; am Prozessschritt gezählter Versuch, verlorene Auswertung und verlorenes Ereignis.
- RC-2: fremder Code gehalten, weitergereicht oder als Freigabe gelesen; Versuch gezählt; Vermerk trotz Freigabe
  behalten.
- VU-1: Urheber des anderen Vermerks fehlen bei endender, haltender und gemeinsamer Prüfung.
- BE-1: Prüfung entfällt, je am Port und am Prozess; Abhängigkeit zählt nicht. BE-2: Zurückschreiben abgewiesen.
- SV-1: jede der sechs Prüfungen entfällt oder wirft `IllegalStateException`; Kennung im Text; Katalog vorher gelesen.
- SV-3: letzter Handelnder im Audit; allein der erste in Wächter und Vergleich. SV-4: anderer `actor` je Weg.
- MG-1: nicht Verglichenes genannt, Verschiedenes verschwiegen, falsche Form bei Gleichheit, am Prozessbefehl auch bei
  Abweichung.
- RE-1: Teilnehmer zuerst, je beim Anlegen, beim Löschen und am Prozessbefehl.

**Aufrufe von Driven Ports.** Drei Stellen hängen die Ereignisse jetzt vor `MutationParticipant.applied` an
(`EventWriter.append`, darunter `OutboxStore.append`). Geändert ist allein die Folge der beiden Aufrufe; kein Fang und
kein Ausgang ändert sich. Scheitert einer der beiden, entfallen Ereignisse, Aufträge und Relationen mit der Transaktion.

| Stelle | Art der Ausnahme | Satz | Ausgang | Fall |
|---|---|---|---|---|
| `ObjectComponent.kt` · `createRelation` | `TransactionFailed` | `SPEC-441` Nr. 2 a), e) | unveränderte Weitergabe an die Transaktion; `CONFLICT` wiederholt, sonst `PERSISTENCE_UNAVAILABLE` | keiner geschuldet, Ausgang unverändert; die Folge der Aufrufe trägt RE-1 |
| `ObjectComponent.kt` · `createRelation` | jede andere, auch `BlfException` | `SPEC-441` Nr. 2 a) | Zurückrollen und unveränderte Weitergabe; kein Fang um den Aufruf | wie oben |
| `ObjectComponent.kt` · `deleteRelation` | `TransactionFailed` | `SPEC-441` Nr. 2 a), e) | wie `createRelation` | wie oben |
| `ObjectComponent.kt` · `deleteRelation` | jede andere, auch `BlfException` | `SPEC-441` Nr. 2 a) | wie `createRelation` | wie oben |
| `ObjectProcessRelationCommands.kt` · `write` | `TransactionFailed` | `SPEC-441` Nr. 2 a), e) | unveränderte Weitergabe; `rejected` fängt sie nicht | wie oben |
| `ObjectProcessRelationCommands.kt` · `write` | `BlfException` | `SPEC-401` Nr. 3 e) | `rejected` umschließt beide Aufrufe: `CommandRejected` ohne Ereignis bei einem Code aus `WITHOUT_EVENT`, sonst unveränderte Weitergabe | wie oben |
| `ObjectProcessRelationCommands.kt` · `write` | jede andere | `SPEC-441` Nr. 2 a) | Zurückrollen und unveränderte Weitergabe | wie oben |

`EngineObjectWriter.prepare`, `open` und `apply` weisen mit `IllegalArgumentException` ab, bevor sie einen Port aufrufen
(SV-1).

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-388` Nr. 1 a) unbekannte Antwort und gemeldete Auswertungen | RC-1 und RC-2a bis RC-2c |
| `SPEC-386` Nr. 9 a) (2) und (3) Wirkung am Wert und am Vermerk | RC-2a, RC-2b, RC-2d |
| `SPEC-382` Nr. 7 und `SPEC-004` d) und h) Wiederholung ohne Versuch und ohne Wirkung | RC-2c. Zähler und Log der Verschiebung gehören zu W7 von [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md). |
| `SPEC-386` Nr. 9 a) (2): Urheber eines anderen Vermerks | VU-1; Beiträge und Urheber des endenden: Ausnahme, [slice-627](../open/slice-627-aenderungen-gefuehrter-stellen-in-vermerke-eintragen.md) und [slice-628](../open/slice-628-vermerk-beenden-und-beitraege-abloesen.md) |
| `SPEC-386` Nr. 4 f) und Nr. 5: Eingabe ohne Prüfung | BE-1, BE-2; Lauf einer führenden Quelle und `SPEC-361` Nr. 2: Ausnahme, [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) |
| `SPEC-440` Nr. 6 b): Vorbedingungen, Mengen, `actor` | SV-1, SV-3, SV-4; mehrere Änderungen: Grenze des Baustands, [slice-770](../open/slice-770-mehrere-aenderungen-je-aufruf-des-objectwriter.md); Rollenänderung, Angebot, Anfrage und Kampagne: Ausnahme, die Slices in `wave-005-iam`; fälliger Austritt: [slice-623](../open/slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md); Einschränkungsprotokoll: [slice-534](../open/slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md); erlaubtes `NONE`: Grenze des Baustands, [slice-705](../open/slice-705-entzug-ohne-validierung-im-objectwriter.md) |
| `SPEC-366` Nr. 1 a), `SPEC-356` Nr. 7: Vergleichsinformation | MG-1; Form im Nachher am Objektport: Folge-Slice |
| `SPEC-440` Nr. 5 l): Ereignisse vor dem Teilnehmer | RE-1 an den Relationswegen |
| [ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md), Fitness Function | Modulgrenze durch `make architecture-check`. Ausnahme für Identitäts-E2E, Security-Fälle und Portverträge zu Organisation und Dienstidentitäten. SV-3 prüft den Writer, keine Fachentscheidungen dieser Module. |
| [ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md), Fitness Function | Ausnahme für Quellen- und Bestands-E2E, Emulation, Security-Fälle, Portverträge und Leistungsmessung. MG-1 prüft die Vergleichsinformation am Objektpfad. Quellenlauf und Bestandsaufnahme liegen außerhalb von §1. |
| DoD Unbekannte Antwort / Vertrag von `ObjectWriter` / Belege | RC-1, RC-2 / SV-1, SV-3, SV-4 / VU-1, BE-1, BE-2, MG-1, RE-1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) und
[slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md)
liegen in `done/`. Das [Planreview](../../../reviews/2026-12-25-slice-568-569-plan-review.md)
ist bestanden und eingearbeitet. Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25
freigegeben, nach slice-434 und slice-561.

**Start von A.** Auch
[slice-789](../done/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md)
ist auf `main` in `done/`. Vor dem Anspruch müssen das unabhängige Planreview zum Parallelstart
ohne offenen blockierenden Befund und die Klarstellungen in §4 von 699 und 799 vorliegen.
Der Planner prüft erneut §3 und §4 aller laufenden Pläne auf `main` und in den Arbeitsbäumen,
`git diff --name-only main...<zweig>` und `git status --short --untracked-files=all` einschließlich
der Prüfbäume. Er hält hier Stand und Ergebnis fest. Die eigene Testdatei ist frei und die für A
benutzten Verträge sind unverändert. Nach dem Anspruch auf `main` übernimmt ein eigener Implementer
den Slice im eigenen Zweig und Arbeitsbaum. Er wiederholt den Abgleich vor dem ersten Code.

**Vorprüfung bei `dd7a404b7`.** In den Plänen, Zweigdiffs und Arbeitsbäumen von 562, 567, 572, 699,
776, 791, 799 und 816 einschließlich des Prüfbaums von 816 ist der neue Kotlin-Pfad frei.
562 ergänzt beim Lesen der Position in `BlockBaselineWorld` die Versionsangabe `null`.
Der Aufruf von `position()` bleibt gleich. A greift weder unmittelbar auf den Urheberspeicher
zu noch ändert es den Aufbau. Die späteren Änderungen am Läufer bleiben bei 567, 791 und 776.

**Anspruch für A am 2026-12-30.** Die [Nachschau](../../../reviews/2026-12-30-slice-568-plan-review-A-r2.md)
schließt F-1 aus dem [Planreview](../../../reviews/2026-12-30-slice-568-plan-review-A.md).
Bei `ed4773c22` hat der Planner §§3 und 4 auf `main` und in den Arbeitsbäumen von 562, 567, 572,
699, 776, 791, 799 und 816, die Zweigdiffs, Arbeitsstände einschließlich neuer Dateien,
die Prüfkopien und den Prüfbaum von 816 erneut abgeglichen. Der Pfad von
`RecalculationUnknownRejectionTest.kt` ist frei. Die in A verwendeten Verträge bleiben unverändert,
auch `position()` in 562. Die beiden Sensoren teilen sich die Läufe allein für die eigenen Angaben.
Beim nächsten Abgleich von 699 und 799 gelten die Klarstellungen in ihrem jeweiligen §4 auf `main`.
Die Nennungen der Prozessbefehle und der Objektkomponente in §3 B begründen keinen Anspruch.

**Sperre bis B.** Außer dem eigenen Plan darf A nur die neue Testklasse und im Fall-Commit die
eigenen Angaben in den beiden Sensoren ändern. Kein Anspruch auf Hauptcode, Portverträge, gemeinsame
Tests und Fixtures, Signaturen, Deskriptoren, Sensorzusammenführung, Matrix oder Stempel.
Insbesondere bleiben die in B genannten Dateien der Prozessbefehle und Objektkomponente bei
699 und 799, die Prüfung der Zuweisung und ihre Fälle bei 562. Kein Teil geht vorab auf `main`.

**Übergabe für B.** 562, 699, 572, 799, 567, 791 und 776 liegen auf `main` in `done/`. Kein anderer
Slice in `in-progress/` ändert den Hauptquelltext von `blf-engine`. Einzige Ausnahme ist
[slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) mit
`ActiveCalculationInputs.kt`, `ProcessStepEvaluation.kt`, `RecalculationRunner.kt` und der neuen Klasse
für dessen Signale. 642 beansprucht und ändert bis 568 in `done/` keinen Kotlin-Pfad, den 568 B ändert.
Wer als Zweiter nach `main` geht, übernimmt den Stand des Ersten und testet neu.
Kein anderer Lauf beansprucht oder ändert einen der betroffenen Pfade.
[slice-820](../done/slice-820-attributfragen-an-jede-policy-und-leserecht-vor-dem-aendern.md)
liegt ebenfalls auf `main` in `done/`. B übernimmt daraus:

- den Stand von `ObjectComponent.kt` und `ObjectRelationWriter.kt`; `RE-1` ordnet dort allein Ereignisse und Teilnehmer,
- `object.read` und `attribute.read` für die Principals der Fälle über den Objektport (`RC-1`, `BE-1`, `SV-3`, `SV-4`,
  `RE-1`); ohne sie enden die Fälle vor der gemeinten Prüfung mit `ACCESS_DENIED`,
- den Rang des Leserechts vor `ATTRIBUTE_SOURCE_MANAGED`, falls `MG-1` über den Port läuft,
- keine Leserechtsfrage auf den Wegen eines Prozesses.

Aus [slice-776](../done/slice-776-driving-ports-im-kontext-einer-activity-sperren.md) übernimmt B:

- an jeder ändernden Operation die Folge Bereitschaft, Sperre aus einer Activity, Form der Eingabe, Rechte; die
  Formprüfungen des Objektports stehen in `ObjectCallForm.kt`,
- die Einordnung in `DrivingPorts` und die Aufrufe in `ActivityPorts` der Referenzanwendung: Eine neue Operation oder
  Umsetzung eines Driving Ports ohne Eintrag macht `DrivingPortInventoryTest` rot.

Die Koordination übergibt den integrierten Stand der
Urheberlesungen, der Prozessbefehle, der Objektkomponente mit Mandantenprüfung und Activity-Sperre,
des Writers mit den geprüften Lesungen und des Läufers nach allen Übergaben. Die Übergabe umfasst
die Fälle der Zuweisung, Testaufbauten und gemeinsamen Nachweise. Der Implementer nennt hier
Hauptzweig-Commit und übergebene Pfade, übernimmt den Stand in den eigenen Zweig und wiederholt
den Abgleich für alle betroffenen Pfade. RC-2 samt Mutationen läuft auf dem übernommenen Stand
erneut. Die Sensorangaben, Matrix und Stempel werden auf diesem Stand zusammengeführt.

**Übergabe am 2027-01-01.** Die Koordination hat den Stand `aa4592151` von `main` mit 820 und den eingefrorenen Stand
`24a8f809b` von 776 übergeben; 776 geht unverändert nach `main`, danach folgen dort nur Dateien unter `docs/`.
Beide liegen in diesem Zweig als Merges (`7b3876ff0`, `67e3691d1`). Übergeben sind alle Pfade der Tabelle in §3 B.
Beim Abgleich ändert kein anderer Lauf `blf-engine`.

Bei fehlender Übergabe, geändertem Vertrag oder weiterer Überschneidung ruht die betroffene Arbeit.
Der Implementer meldet sie vor der Änderung und wartet auf Klärung und erneuten Abgleich.
[slice-569](../open/slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md)
wartet auf den vollständigen Abschluss von 568.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): `END_ASSIGNMENT` in `open-iam-access` (Nr. 6) geht in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Der Bau findet eine Lücke an einer der Stellen; sie geht als Frage an die
  Spezifikation.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fall verwechselt die Antwort des Guards mit einem Fehler der Vorbereitung. RC-2 prüft die
  tatsächlich erfolgte Prüfung und den gespeicherten Stand vor dem erneuten Fälligsetzen.
  — **Ausgang:** entfallen. Jeder Durchlauf in RC-2 belegt genau eine Prüfung und liest danach Auftrag, Wert und
  Vermerk neu. Mit weitergereichtem Code werden alle drei Fälle rot (Verifikation, Mutation 5).
- Ein anderer Aufrufer erwartet einen rohen Fehlercode. RC-1 gleicht jede Aufrufstelle mit
  `RightsCheck.Reject.reason()` ab. — **Ausgang:** entfallen. Alle drei Aufrufer, die ein `Reject` auswerten, gehen
  über `reason()`; die Verifikation hat es am Code bestätigt und je Aufrufer den Bruch rot gesehen (Mutationen 1 bis
  5).

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

**2027-01-01** · Alle Zellen aus §3 sind gebaut oder belegt. Das
[Review](../../../reviews/2027-01-01-slice-568-review-B.md)
nennt vier LOW und ein INFO, die [Verifikation](../../../reviews/2027-01-01-slice-568-verifikation.md) ist bestanden.

**Geliefert:**

- Eine Antwort der Rechteprüfung außerhalb ihres Vertrags wirkt an Befehl, Prozess und Neuberechnung wie eine nicht
  erreichbare Policy. Der Code stand, die Fälle sind neu (RC-1, RC-2).
- `ObjectWriter` nimmt mehrere Handelnde an, der erste steht im Audit. Eine verletzte Vorbedingung endet vor jedem
  Datenzugriff mit `IllegalArgumentException`.
- An den drei Relationswegen stehen die Ereignisse in der Outbox, bevor der Teilnehmer mitschreibt (RE-1).
- Fälle zu den Urhebern anderer Vermerke, zur Eingabe ohne Prüfung und zum Vergleich pseudonymisierter Werte.

**Was hat funktioniert:** Teil A lief neben den Slices, die die Engine änderten, mit einer einzigen neuen Testklasse.
Teil B begann nach der Übergabe auf einem festen Stand, und keine Zelle der Matrix musste sich ändern.

**Was ging anders als geplant:** Der Plan sah in den meisten Stellen nur fehlende Fälle; mit RE-1 kam eine Änderung des
Hauptcodes hinzu. Das Review fand Wortlaut, der mehr oder anderes sagte als Code und Vertrag (F-1 bis F-3), und eine
fehlende Zuordnung der Ausnahmen in §3 (F-4). Alle vier sind behoben.

**Lerneintrag — neuer Sensor:** `ObjectWriterPreconditionsTest`, `ObjectWriterActorsTest` und
`RelationEventsBeforeParticipantTest` halten den Vertrag des Schreibers und die Folge der Aufrufe in `make test`.

- liegt in: `harness/sensors/test.md` `§Rechteprüfung und Schreiber an den Objektpfaden` · seit slice-568

**Gelernt:**

- Weist der Code etwas ab, das der Vertrag erlaubt, ist das eine Grenze des Baustands mit Träger, keine verletzte
  Vorbedingung. KDoc, Fall und Tag trennen beides; sonst liest der Slice, der die Grenze aufhebt, den Fall als Zusage.
- Auch wer nur die Folge zweier Aufrufe tauscht, ordnet in §3 die Ausnahmen beider zu. Erst die Tabelle zeigt, dass
  sich kein Ausgang ändert.

**Beobachtungs-Register:** wieder aufgetreten, je mit Beleg:

- `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest` (F-1)
- `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-2, F-3)
- `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` (F-4)

Alle drei sind schon verkörpert. Zu `BEO-ALL/tragende-stelle-ohne-fall` gibt es keinen neuen Beleg: Jede der 13
Mutationen der Verifikation ist rot.

**Folge-Slices:** [slice-770](../open/slice-770-mehrere-aenderungen-je-aufruf-des-objectwriter.md) und
[slice-705](../open/slice-705-entzug-ohne-validierung-im-objectwriter.md) heben die beiden Grenzen des Baustands auf.
Form im Nachher am Objektport (MG-1): Folge-Slice. Von den Nachfolgern kann
[slice-569](../open/slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md) beginnen, sobald
kein Slice in `in-progress/` den Hauptquelltext von `blf-engine` ändert; das tut noch
[slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md).
[slice-825](../open/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md) wartet noch auf slice-642
und die Prüfung durch den Architect.

**Läufe:**

- `make gates` grün auf dem Inhalt von `cf0bbca2d`, `make integration-test` mit drei gefahrenen Einheiten,
  `make stempel-check` Exit 0 ohne genannte Integrations- oder Generator-Einheit, `make spec-abdeckung` ohne Befund
  (Verifikation). Danach ändern sich allein Dateien unter `docs/`. `make gates` läuft nach dem Übergang nach `done/`
  noch einmal auf dem letzten Stand des Zweigs.
- **Kein E2E-Lauf geschuldet.** Gelesen ist `SPEC-542` Anm. 10 Nr. 7 gegen `git diff --name-only origin/main...HEAD`
  auf `f14034d30` mit `origin/main` auf `b928d8791`. Der Diff ändert Quellen und Tests unter `blf/` und Tests unter
  `iam/`, `docs/`, `harness/README.md`, `harness/sensors/test.md` und `stempel/`. Keine Datei liegt unter
  `referenzanwendung/` oder `referenzanwendung-typen/`, keine gehört zum Rahmen nach `SPEC-513` Anm. 6 Satz 3 (Build-
  Dateien der Wurzel, `build-logic/`, `gradle/`, `Makefile`, `*.mk`), keine ist ein Skript eines E2E-Targets. Die Liste
  dort ist geschlossen; nach Nr. 6 b) fährt ein Diff ohne Auslöser keines.
- **Grenze:** RE-1 ist an Doubles belegt, die nicht sperren. Dass im Review von E2E-Läufen an dieser Closure die Rede
  ist, trifft nach Nr. 7 nicht zu; die Fälle mit Relationen laufen beim nächsten Auslöser und an der Closure der Welle.

**Paarungen:** Der Zielort trägt `seit slice-568`, jede Kennung des Registers hat ihren Beleg, und die mit Kennung
genannten Slices liegen in `open/` und `in-progress/`. Das Kästchen in §2 setzt die Closure der Welle.

**Übernahme:** als Merge, ohne Rebase und ohne Squash, damit die genannten Commits auf `main` liegen (F-5).

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` — jede Zelle der Matrix in §3 trägt eine Mutation.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
