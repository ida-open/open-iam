# Verifikation slice-020: Eigener Weg bei Verbrauchern und Neuberechnung — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6),
[LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) und
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), dazu die Listen
„Ausdrücklich NICHT“ (§1) und die Grenzen von `slice-019`. Gegenstand sind die Commits von `9544f6b3` bis `c9df2f2a`
zu diesem Slice, im Besonderen die Einarbeitung des Reviews w3 (`docs/reviews/2026-12-03-slice-020.md`): `af39fb72`,
`97af7828`, `770d2d11`, `fcf9bdee` (Spezifikation), `31d53ec2` und `26ffd0c2`
([ADR-0082](../plan/adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md),
[ADR-0083](../plan/adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md)), `51cddef6`
und
`7aa13a6d` (Anwenderdoku), `9883f6b9` und `c9df2f2a` (Plan), dazu `slice-127` und `slice-128` als Träger.

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Es lag kein Sensor-Beleg des Implementers vor; keine Aussage
der Commit-Nachrichten ist ohne eigenes Lesen übernommen. Gefahren ist `make docs-check-host`. Kein Code im Slice, die
Fälle `E2E-049`, `E2E-050`, `SEC-99`, `SEC-100` laufen nicht (kein Code, `SPEC-136` nennt sie als Soll).

**Stand:** `c9df2f2a`, zugleich `origin/main`. Arbeitsbaum detached, nach den Läufen sauber.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Beide Wege sind festgelegt, gespeichert in Spezifikation, Sicht und Anwenderdoku, und die Bedrohungen
tragen ihren Ausgang. Die Befunde F-1 und F-3 bis F-10 des Reviews sind im Stand geschlossen, F-2 ist wie geplant bei
`slice-128` Punkt D offen. Ein MEDIUM bleibt: Der Vergleich der Regelversion beim überholten Wert hat keine
Ordnungsrelation (M-1). Offen sind außerdem die Zeilen, die erst mit Annahme der ADRs, Freigabe von Punkt D und Closure
wahr werden.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 1 | 3 | 4 |

Nachgezählt: `THR-001` bis `THR-078` lückenlos, keine Doppelten, `THR-075` bis `THR-078` je mit sieben Zellen;
`SEC-99` und `SEC-100` je eine Zeile (die Lücke bei `SEC-28` besteht seit vor diesem Slice); 50 E2E-Zeilen
(`E2E-001` bis `E2E-050`, keine Doppelten, die Zählzeile sagt „E2E-001 bis E2E-050“); die Historie der Spezifikation
trägt zu diesem Slice sieben Zeilen mit je zwei Zellen; ADR-Index führt `0082` und `0083` je einmal.

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung.

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | Form der Erklärung | `SPEC-492` Nr. 8 a) und `SPEC-428` Nr. 1: `InitializationRequest.brokerConsumers { consumerIds[] }`, Bericht nennt sie; Liste nicht leer, jede Kennung nach Nr. 1; Abweisung in `SPEC-428` Nr. 3 a) vor jedem Zugriff auf die Datenhaltung | ja |
| (1) | Fehlerfälle | angemeldeter, den sie nicht nennt; Kennung ohne Verbraucher; ungültige Angabe: `EVENT_CONFIGURATION_INVALID`, nichts angelegt; `SPEC-120`-Tabelle nennt den Anlass | ja |
| (1) | Was der Verbraucher erhält | Nr. 8 b), c), e): Rolle `consumer` (`SPEC-429` Nr. 5 d) führt sie als dritte), Hülle nach Nr. 2, mindestens einmal nach der Bestätigung des Brokers, Prüfung von Frist, Zeile und Prüfwert | ja |
| (1) | Was er nicht zugesagt bekommt | Nr. 8 f): Reihenfolge, Ereignis ohne Broker oder Prüfung, Ereignis vor der Erklärung, gegenseitiges Aufhalten | ja |
| (1) | `sentAt` nur durch die Bestätigung des Brokers | Nr. 8 b) „nie durch einen Verbraucher“; `E2E-049` prüft „`sentAt` entsteht mit der Bestätigung des Brokers, auch während V `RETRY` liefert“ | ja |
| (1) | Gesperrter Mandant | Nr. 8 g) nennt jetzt den Inhalt (`SPEC-301` Nr. 6 a): „bereits bestätigte Ereignisse der Outbox werden weiter zugestellt“, gelesen in Zeile 2039); Fall in `E2E-049` („Nachricht des gesperrten Mandanten erreicht V und W, die Rolle wird nicht angehalten, Aufruf `TENANT_SUSPENDED`“) | ja |
| (1) | Kein Audit-Ereignis | Weder `SPEC-492` Nr. 8 noch `SPEC-123` nennt es; die Zusage steht in Plan §3 und in der ADR (Nr. 5), die Liste der Ereignisse ist abschließend, und `E2E-049` prüft die Abwesenheit nicht (L-1) | ja, mit LOW |
| (1) | Pflichtfall für Erklärung und Abweisung | `E2E-049`: sechs Abweisungen, gültig mit V und W, Zustellung, verändertes Byte, zweite Instanz, Ausfall des Brokers, gesperrter Mandant, Prozess P ohne Adapter in beiden Installationen | ja |
| (1) | Entscheid F-1 (Prozess ohne Adapter) | `SPEC-492` Nr. 8 a): „ohne gebundenen Messaging-Adapter keine Wirkung; für die Zustellung gilt Nr. 3 in einer Installation ohne Broker, in einer mit Broker Nr. 7 b)“; `E2E-049` hat beide Fälle („P in der Installation mit Broker ruft keinen Verbraucher … in der ohne Broker stellt P nach Nr. 3 zu“); `MSG-E2E-009` um das Abonnement `…_consumer` ergänzt; Anwenderdoku sagt dasselbe; kein Widerspruch mehr zu Nr. 7 b), `E2E-048`, [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) | ja |
| (2) | Berechtigung | `SPEC-004` l), `SPEC-489` Nr. 1 und Nr. 3: `recalculation.resume` am Objekt des Auftrags plus `object.read`, Deny-by-default; `SPEC-383` führt `discard` in der Aktion; Fremdmandant und unbekannte Kennung `ACCESS_DENIED`, bei einem vorhandenen als `REJECTED` erfasst | ja |
| (2) | Audit-Ereignis | `RECALCULATION_DECISION` mit `DISCARDED` (`SPEC-123` d)); die Kette des Mandanten (Zeile 2338 führt das Ereignis unter den Ereignissen des Mandanten) | ja |
| (2) | Nur `QUARANTINED → DISCARDED`, Abweisung sonst | `SPEC-004` l), `SPEC-489` Nr. 3: jeder andere Zustand, auch `DISCARDED`, `RECALCULATION_JOB_STATE_INVALID` ohne Änderung; `resume` nach `discard` ebenso; `E2E-050` und `SEC-100` führen es | ja |
| (2) | Atomar mit dem Ereignis | `SPEC-004` l) „Alles gelingt oder nichts“ mit `PERSISTENCE_UNAVAILABLE`, Wiederholung mit `commandId`; `E2E-050` mit Fehlerinjektion (Anhängen, vor dem Commit, unbekannter Ausgang) | ja |
| (2) | Stand des Werts danach, Rechte | Vermerk nach `SPEC-386` Nr. 9 a) (4) und `UndeterminedValue` für Werte, die noch aus dem verworfenen Stand stammen; Rückweg in c); `SPEC-386` Nr. 8 e) entfernt den Auftrag aus den offenen Urhebern; `E2E-050` prüft Rolle, Verbot, Konto, Zuordnung | ja, mit M-1 |
| (2) | Entscheid F-4 (überholter Wert) | `SPEC-004` l) „Überholter Wert“: gleiches Objekt, gleiche `causeId`, `causeVersion` nicht unter, `ruleVersion` desselben Pakets nicht unter, `COMPLETED`; „Eine `jobId` geht nicht in den Vergleich ein“; `E2E-050` führt J0 (überholt, `jobId` von J2 kleiner als die von J0), J3 (nicht überholt, ältere `ruleVersion`) | ja, mit M-1 |
| (3) | Spezifikation sagt beides | `SPEC-004`, `SPEC-489`, `SPEC-383`, `SPEC-123`, `SPEC-386`, `SPEC-120`, `SPEC-492`, `SPEC-428`, `SPEC-429`, `SPEC-307`, `SPEC-053`, `SPEC-280`, `DF-09`; die Zählstellen sind nachgezogen | ja |
| (3) | Sicht | `ARC-003` (Zustandsmaschine mit `DISCARDED`, Kante `QUARANTINED → DISCARDED`), `ARC-057`, Zeile „Zustellung der Ereignisse“, Rollen des Empfangs; kein ADR, Slice, Welle oder Hash im Diff (0 Treffer) | ja, mit L-2 |
| (3) | `docs/user/` | `komposition.md` (Aufgabe „Verbraucher neben dem Broker ausdrücklich erklären“, Verwerfen mit Wirkung auf den Wert, Fehlertabelle), `betrieb-messaging.md` (Rolle `consumer`), `autorisierung-einrichten.md` (Aktion); Prozess ohne Adapter, gesperrter Mandant, Preisgabe, überholter Wert stehen darin | ja |
| (3) | `THR-077`, `THR-078` tragen ihren Ausgang | beide „gemindert“ mit `SEC-99`/`E2E-049` bzw. `SEC-100`/`E2E-050`, je mit „Nicht verhindert:“ (Preisgabe der Ereignisse aller Mandanten, abweichende Erklärungen der Instanzen, aufhaltender Verbraucher; Verwerfen eines Berechtigten zu Unrecht); `THR-077` führt `I` in der Spalte Threat; `SEC-100` steht in `SPEC-053` a), `SEC-99` in c) | ja |
| (3) | Hinnahmen **nicht abgehakt** (ADR `Proposed`) | beide ADRs `Proposed`; Plan §2 und §6 führen die Hinnahmen nicht als gültig; „hingenommen“ gilt erst mit der Annahme durch den Operator | nein (offen, wie geplant) |
| (3) | Lastenheft unberührt | `git diff` von `34ecbe43` bis `c9df2f2a` für `spec/lastenheft.md` leer | ja |
| (3) | [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen): „ein dennoch angemeldeter Verbraucher lässt die Initialisierung scheitern“ ohne Ausnahme | Der Satz steht unverändert; die Ausnahme steht allein in `SPEC-492` Nr. 8. Träger der Änderung: `slice-128` Punkt D (D1 mit Wortlaut-Vorschlag, D2 mit Rücknahme, Empfehlung D1); Plan §6 führt das Risiko „weiter offen“ und lässt die Closure auf die Freigabe warten | nein (offen, wie geplant; blockiert die Closure, nicht diesen Stand) |
| (4) | `make gates` grün | nicht gefahren; nur Markdown unter `spec/` und `docs/` geändert ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a): Durchstiche nicht verlangt); `make docs-check-host` Exit 0, 844 Dateien, 0 Befunde, `linelength` ohne Befund | teils |
| (5) | Review durchgeführt | `docs/reviews/2026-12-03-slice-020.md` liegt vor (Review w3); Architect-Urteile zu F-1, F-2, F-4 stehen in Plan §6, ein eigenes Artefakt dazu liegt nicht im Repo (I-1) | ja |
| (6) | Closure-Notiz mit Lerneintrag | §7 „offen bis zur Closure“ | nein (offen) |
| (7) | Beobachtungs-Register | §7 „offen“ | nein (offen) |
| (8) | Risiken aus §6 mit Ausgang | sieben mit Ausgang, einer „weiter offen“ (Punkt D); jeder Ausgang trägt eine Stelle, die die Verifikation gelesen hat, ausgenommen die Aussage „Der Wert nach dem Verwerfen ist `UndeterminedValue`, soweit er noch aus dem verworfenen Stand stammt“, die an M-1 hängt | teils |
| (9) | Drei Paarungen | der nächsten Welle-Closure überlassen | nein (offen) |

## Plan gegen Diff

- §3: geändert sind `spec/specification.md`, `spec/architecture.md`, die zwei ADRs mit `0055` und Index, die drei
  Anwenderdokumente (`docs/user/komposition.md`, `betrieb-messaging.md`, `autorisierung-einrichten.md`), dazu
  `slice-127` und `slice-128` (§3 führt `slice-128` als „gelesen“; `slice-127` ist seit `38665ebf` nicht mehr berührt).
  Alle Hunks der Spezifikation fallen unter die Stellen, die der Plan-Kopf nennt (`SPEC-004`, `SPEC-489`, `SPEC-123`,
  `SPEC-383`, `SPEC-386`, `SPEC-120`, `SPEC-429`, `SPEC-492`, `SPEC-280`, `SPEC-053`, `SPEC-057`, `SPEC-085`,
  `SPEC-307`, `SPEC-428`, `DF-09`, `SPEC-113`, Historie); Treffer in `SPEC-128`, `SPEC-146`, `SPEC-153` und
  `betrieb-audit.md` gehören zu `slice-018` und anderen Läufen.
- Kein Code, keine Testdatei, keine Stempel: entspricht dem Plan.
- „Ausdrücklich NICHT“ (§1): Der Rückweg zur Zustellung bleibt bei `slice-019` (`SPEC-492` Nr. 7 e) unberührt); kein
  selbsttätiges Verwerfen (`SPEC-004` l) „Keine Frist, kein Worker“); das Lastenheft ist unberührt, die Änderung steht
  in `slice-128`. Keine DoD-Zeile sagt zu, was §1 ausschließt.
- Grenzen von `slice-019`: `SPEC-492` Nr. 7 e) und `MESSAGING_DELIVERY_RETURN` unverändert; Nr. 8 a) verweist für den
  Prozess ohne Adapter auf Nr. 7 b) und widerspricht der Rückkehr nicht.
- Plan-Kopf gegen den Stand der Dateien: Nummern (`THR-077`, `THR-078`, `SEC-99`, `SEC-100`, `E2E-049`, `E2E-050`,
  `0082`, `0083`) stimmen mit dem Bestand; die Aussage „kein Doppelter“ ist bestätigt.

## Zweitlesen der vier Spec-Commits

- `af39fb72`: `SPEC-492` Nr. 8 a) sagt für den Prozess ohne Adapter jetzt „Nr. 3 in einer Installation ohne Broker,
  in einer mit Broker Nr. 7 b)“ und Nr. 8 g) nennt den Inhalt der Sperre („bereits bestätigte Ereignisse werden weiter
  zugestellt“, `TENANT_SUSPENDED` für den Aufruf eines Driving Ports), womit `E2E-049` und `MSG-E2E-009` zum Text
  stimmen und der Widerspruch zu Nr. 7 b) entfällt.
- `97af7828`: Das Verwerfen setzt `UndeterminedValue` nur, wenn der Wert noch aus dem verworfenen Stand stammt, und
  `E2E-050` führt beide Fälle; der Vergleich über `jobId` ist mit `fcf9bdee` ersetzt.
- `770d2d11`: `THR-077` und `THR-078` nennen den hingenommenen Rest in „Nicht verhindert“ (Preisgabe an den erklärten
  Verbraucher, abweichende Erklärungen, aufhaltender Verbraucher, Verwerfen zu Unrecht), `THR-077` führt `I`, und
  `SEC-100` steht in der Zuordnung nach `SPEC-053` a).
- `fcf9bdee`: Der überholte Wert wird nach `causeId`, `causeVersion` und `ruleVersion` bestimmt statt nach `jobId`, was
  den Fall mit kleinerer `jobId` des überholenden Auftrags trägt (`E2E-050`: J2 mit kleinerer `jobId` als J0); die
  Begründung „beide Größen steigen je Ursache bzw. je Paket nur (Nr. 1, SPEC-027)“ trägt für `ruleVersion` nicht (M-1).

## Befunde

**HIGH:** keine.

**MEDIUM**

- **M-1 `ruleVersion` hat keine Ordnung, auf der „nicht unter“ beruht.** `SPEC-004` l) vergleicht die `ruleVersion`
  desselben Pakets mit „einer Version nicht unter der des verworfenen“ und begründet es mit „beide Größen steigen je
  Ursache bzw. je Paket nur (Nr. 1, SPEC-027)“. Gelesen: Für `causeVersion` trägt `SPEC-440` Nr. 2 a) (jede Änderung
  erhöht die `version` um 1, die Löschung die letzte plus 1), nicht die zitierten Stellen; das „Nr. 1“ in `SPEC-004` hat
  keinen Bezug (die Nummer gehört zu [LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation), und die sagt
  nur „`version` nach der Änderung“). Für `ruleVersion` steht in `SPEC-027` nichts über eine steigende Version; die
  Version eines Pakets ist eine Zeichenkette `[A-Za-z0-9._-]{1,64}` (`SPEC-463` Nr. 1 a); `SPEC-123`, Wertformen des
  Ereignisses: „Paketversionen … als Zeichenkette“) ohne Ordnung, die Reihenfolge der Stände bestimmt allein die
  `sequence` bei der Entgegennahme (`SPEC-041` f), g) (1)), und `SPEC-004` i) führt in `ruleVersion` `packageId` und
  `version`, nicht die `sequence`. Auch der Schlüssel der Deduplizierung `(objectId, ruleVersion, causeId,
  causeVersion)` ([LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation)) kennt nur Gleichheit. Folge:
  „nicht unter“, „älter“ und „nicht älter“ (`SPEC-004` l), `E2E-050` mit J3,
  [ADR-0083](../plan/adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md), Entscheidung
  Nr. 4, Anwenderdoku) sind für `ruleVersion` nicht prüfbar; zwei Umsetzungen können einen aktuellen Wert
  entgegengesetzt behandeln. Das ist der Fall von F-4 des Reviews, nur eine Ebene tiefer. Der Fehlerfall ist fail-closed
  für die Rechte, aber der Pflichtfall J3 hat ohne Ordnung keinen Soll-Ausgang. Träger der Abhilfe: Der Vergleich nach
  der `sequence` des Stands (`SPEC-041` g) (1)), oder die Festlegung der Ordnung beim Ausfüllen der Spezifikation; nicht
  Gegenstand dieser Verifikation, die nichts ändert.

**LOW**

- **L-1 „Kein Audit-Ereignis“ des Weges 1 steht nicht in der Spezifikation.** Plan §3 („kein Audit-Ereignis“) und Nr. 5
  von [ADR-0082](../plan/adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md) sagen
  es; `SPEC-492` Nr. 8 nennt es nicht, und `E2E-049` prüft keine Abwesenheit eines Ereignisses in der Kette. Die
  abschließende Liste in [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und
  `SPEC-123` schließt es für die Installation aus; ein Test, der „kein Ereignis“ erwartet, fehlt.
- **L-2 Die Sicht sagt den Wert nach dem Verwerfen unbedingt.** `spec/architecture.md` (Zustandsmaschine, Absatz zum
  Verwerfen) sagt „Der Wert der berechneten Attribute des Auftrags ist danach unbestimmt“; `SPEC-004` l) nimmt seit
  `97af7828` den überholten Wert aus. Keine der vier Nachschärfungen berührt die Sicht. Die Spezifikation sticht, aber
  die Sicht steht ohne die Einschränkung.
- **L-3 Die ADR zum Verbraucher begründet das Verbot mit einem Zweck, den die Belege nicht tragen.** Der Kontext sagt
  „Das Verbot schützt davor, dass ein Verbraucher stillschweigend nie gerufen wird“ und belegt es mit
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) und
  [ADR-0055](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md); beide sagen, dass die Initialisierung scheitert,
  nicht wozu. Dieselbe Klasse wie F-8 des Reviews (Beleg trägt die Aussage nicht), an anderer Stelle.

**INFO**

- **I-1 Urteile des Architect ohne Artefakt.** Plan §6 nennt den „Entscheid von w1 am 2026-12-03“ (F-1) und die
  Architect-Urteile zu F-2 und F-4; ein eigenes Dokument liegt nicht vor, die Übergabe ist der Review-Report und die
  Plan-Änderung selbst.
- **I-2 `E2E-050` führt zu `causeVersion` nur einen Fall.** J2 mit höherer `causeVersion` und gleicher `ruleVersion`
  (überholt) und J3 mit älterer `ruleVersion`; eine niedrigere `causeVersion` und eine andere `causeId` (beide
  „nicht überholt“ nach `SPEC-004` l)) laufen nicht.
- **I-3 „zurückgeschrieben hat“ gegen „schreibt kein Objekt“.** `SPEC-004` j) sagt, ändert die Neuberechnung keinen
  Wert, schreibt sie kein Objekt; l) setzt für „überholt“ ein Zurückschreiben voraus. Ob ein `COMPLETED`-Auftrag ohne
  Wertänderung den Wert überholt, sagt der Text nicht; der Fehlerfall ist fail-closed.
- **I-4 Lücke `SEC-28`.** Besteht auf dem Stand vor diesem Slice und ist nicht Gegenstand.

## Straten, Form, Zeilenlänge

- Hinzugefügte Zeilen der acht Spec-Commits: keine Kennung eines ADR, Slice, einer Welle oder ein Hash;
  `spec/lastenheft.md` unberührt; die Historie-Zeilen tragen zwei Zellen. Commit-Nachrichten der Einarbeitung tragen
  keine `SPEC-`/`ARC-`-Kennung und je eine `LH-*`-Kennung.
- [ADR-0082](../plan/adr/0082-verbraucher-neben-dem-messaging-adapter-nur-mit-ausdruecklicher-erklaerung.md) und
  [ADR-0083](../plan/adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md): MADR-Form
  mit Kopf (`Status: Proposed`, `Bezug:`, `Schärft:`), fünf Alternativen mit Pro und Contra, Fitness Function
  (`E2E-049`/`SEC-99` bzw. `E2E-050`/`SEC-100`), beobachtbare Trigger, Hinnahme-Tabelle mit „Erneut prüfen, wenn“.
  [ADR-0083](../plan/adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md) belegt jetzt
  allein mit `SPEC-004` e) und `SPEC-386` Nr. 4 g) (Wortlaut gelesen: ein Auftrag „in `QUARANTINED`“ lässt die
  Neuberechnung ausstehen) und mit [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l). Der Nachzug in
  [ADR-0055](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md) ändert eine Zelle der verworfenen Option D und die
  Geschichte der noch `Proposed`-ADR, keine Entscheidung (Hard Rule §3.5 unberührt).
- `slice-127`: zwei Liefer-Punkte (A, B), Zählworte nachgezogen; `slice-128`: zwei Liefer-Punkte (C, D), D mit beiden
  Optionen, Wortlaut-Vorschlag, Empfehlung D1 und Rückführung bei D2; beide verweisen aufwärts auf Lastenheft und ADR.
- `make docs-check-host`: Exit 0, 844 Dateien, 0 Befunde, `linelength` 834 Dateien ohne Befund.

## Grenzen dieser Verifikation

- `make gates` und die drei Durchstich-Targets nicht gefahren: Der Slice ändert allein Markdown unter `docs/` und
  `spec/`, keine Datei außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/` und `.harness/`, die keine Markdown-Datei
  ist ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)); der Beleg der
  Durchstiche ist nicht verlangt.
- Die Pflichtfälle laufen nicht; bestätigt ist ihr Wortlaut gegen die Zusagen, nicht ihr Ausgang.
- Das Lastenheft ist nicht neu bewertet; die Lesart von
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (Ausnahme nicht gedeckt)
  ist die des Reviews und des Plans.
- Keine DoD-Kästchen gesetzt, nichts nach `done/` bewegt.

