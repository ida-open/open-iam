# Slice slice-315: Aktive Archivwiederanwendung vor Freigabe anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) ·
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md).
· Träger der Position [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) nach
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4), hier
allein für a), erneut angewendete Löschung; die Träger der übrigen Teile nennt §1.

**Berührte Spec-Stellen:** SPEC-125 · SPEC-301 · SPEC-362 · SPEC-411 · SPEC-428 · SPEC-441 · SPEC-082
(`ARCH-NEG-41` und `ARCH-NEG-42`) · SPEC-364 Nr. 7 · SPEC-366 Nr. 11 d) · SPEC-341 Nr. 1 c) ·
SPEC-440 Nr. 5 l) · SPEC-451 Nr. 6 (Korrelation und Folgeübergabe) · SPEC-138 Nr. 7 ·
SPEC-450 Nr. 1, 2, 5, 6 und 10 (gebundene Vergleichsform und Schreibprüfung) · SPEC-364 Nr. 5 · SPEC-365 Nr. 2
(Ausnehmung, Ausgang je Schreibart) · SPEC-137 Nr. 11 d) · SPEC-139 (`OPERATION_UNSUPPORTED`,
`MATCH_VALUE_UNDETERMINED`).

**Verantwortlich:** Codex (Implementer), Zweig slice-315.

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine Referenzinstallation mit aktiver Ablage verarbeitet auch vorhandene Archivdaten, bevor
sie Aufrufe annimmt. Gelöschte oder beendete Daten kehren bei Wiederherstellung nicht zurück.

**Abgrenzung**

- Slice 301 trägt die Bindung der Identity-Komposition und die Validierung der bereitgestellten Archivports.
  Die vollständige Wiederanwendung mit gespeicherten Löschungen und Vermerken gehört hierher.
- Die PostgreSQL-Ablage aus Slice 260 ist die I/O-Bindung. Dieser Slice verbindet die produktiven
  Teilnehmer der in W4 registrierten Module. W5 verbindet seine weiteren fachlichen Teilnehmer mit demselben
  Initialisierungsvertrag.
- Das Einschränkungsprotokoll nach
  [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) a) bis f) (Lastenheft
  0.102.0) und sein Anwenden in der Initialisierung trägt
  [slice-534](../open/slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md), die
  Wiederanlaufsperre g) bis i)
  [slice-535](../open/slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md).
  Dieser
  Slice baut die Wiederanwendung von Löschprotokoll und Vermerken so, dass slice-534 einen weiteren Schritt vor
  `READY` anfügen kann; slice-534 startet erst nach diesem Slice.
- Beim Anwenden einer Löschung aus dem Löschprotokoll läuft `MutationParticipant.removing` nicht (`SPEC-440` Nr. 6
  i)); Umfang und Folgen stehen in `SPEC-125` g) (1) bis (6). Über welchen Vertrag `open-iam-access`,
  `open-iam-governance` und `open-iam-provisioning` dort g) (2), (3) und (5) ausführen, steht im folgenden Absatz
  (F77).

- Die reguläre Löschung einer Identität trägt
  [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) mit
  `IdentityRemovalParticipant` und der Bereinigung der Aufträge nach `SPEC-125` e). `ObjectComponent.delete` weist
  einen teilnehmerpflichtigen Typ mit `POLICY_UNAVAILABLE` ab, und Aufträge entstehen allein zu Identitäten: Regulär
  erreicht heute keine Löschung einen Auftrag (Zelle L-13). Dieser Slice bereinigt beim Anwenden des Löschprotokolls;
  slice-460 ruft dieselbe Bereinigung.
- Zuordnungen eines Auftrags als Stelle der Abbildungsversion (`SPEC-451` Nr. 8) baut dieser Slice nicht: Aufträge
  führen weiter die Namen. Den Bau trägt
  [slice-577](../open/slice-577-zuordnungen-der-auftraege-als-stellen-der-abbildungsversion-fuehren.md).
- Das Entfernen offener und vollzogener Zuordnungen von Konten (`SPEC-363` Nr. 9) baut dieser Slice nicht:
  `AccountAdoption` gibt es produktiv noch nicht. Der Bau liegt bei
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).
- Eine Zurückhaltung derselben Angabe unter anderer Kennung (`SPEC-362` Nr. 6 f)) führt dieser Slice nicht zusammen:
  Kein Hauptcode legt heute eine Zurückhaltung an. Träger ist
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) mit den führenden Quellen.
- Von [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) belegt dieser Slice
  allein den Satz aus a), dass eine Löschung nach dem Stand der Sicherung erneut angewendet wird. Die übrigen Teile
  baut er nicht; die folgende Tabelle nennt je Teil den Träger.
- Die Textform von `principalKey` gleicht dieser Slice nicht an: Der Code speichert Hexadezimaltext, `SPEC-446` Nr. 3 c)
  verlangt Base64url. Eine Änderung beträfe jede
  gespeicherte Zuordnung und jeden Ruheeintrag, nicht die Wiederanwendung. Träger ist
  [slice-579](../open/slice-579-textform-des-suchschluessels-der-principals-angleichen.md).
- Die Folgen der Lastenhefte 0.115.0 bis 0.117.0 baut dieser Slice nicht. Es sind eigene Zusagen, zu denen hier keine
  Spec-Stelle und kein Liefer-Punkt gehört:
  - 0.115.0: Werte berechneter Attribute anderer Objekte, in die ein Attribut des gelöschten einging
    ([LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)), und der Kontosuchwert im
    Audit ([LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e)). Das Entfernen
    braucht die Herkunft berechneter Werte, die kein Datensatz führt.
  - 0.116.0: das Werkzeug des Betreibers für fehlerhafte Vermerke
    ([LH-FA-64](../../../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage)). Bis dahin verhindert ein
    ungültiger oder widersprüchlicher Vermerk den Start.
  - 0.117.0 (freigegeben, noch nicht auf `main`): berechnete Werte im Bericht der Bestandsaufnahme
    ([LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e)).
    Den Bericht baut erst slice-510.

  Träger sind eigene Slices, die noch nicht angelegt sind; §7 nennt ihre Kennungen.

**Träger der übrigen Teile von [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)**

| Teil | Träger | Stand in dessen Plan am 2026-12-22 |
|---|---|---|
| a) Restore als Audit-Ereignis je Mandant, ausgewiesene Lücke, Restore-Angabe | [slice-578](../open/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md); [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) führt die Angabe über `FrameworkLifecycle` | zugesagt |
| a) Einschränkung erneut angewendet, Restore-Fall mit vier Einschränkungen | [slice-534](../open/slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md), Wiederanlaufsperre [slice-535](../open/slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md), Restore-Test [slice-580](../open/slice-580-wiederherstellung-der-datenhaltung-messen.md) | zugesagt |
| b) und c) Messung von Recovery Point Objective und Recovery Time Objective, Konsistenzprüfung mit Datenumfang | [slice-580](../open/slice-580-wiederherstellung-der-datenhaltung-messen.md) | zugesagt |
| d) Ausfall und Rückkehr je weiterer Komposition | [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) | zugesagt: `RCV-E2E-001` bis `RCV-E2E-007` mit beiden Gegenproben |
| Messmethode: entfernter Vertrauensanker, gesperrter Nachweis | [slice-538](../open/slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md) | zugesagt |
| Messmethode: dynamische Policy | [slice-540](../open/slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md) | zugesagt |
| Messmethode: Provisionierung ohne IAM | [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) | zugesagt |

**Angenommen, Spec-Sätze geschrieben** (slice-558 §3, F77, 2026-12-19): Der Weg steht in
[ADR-0129](../../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) (`Accepted`):
`MutationParticipant.replayDeletion` je Eintrag in der Transaktion, die die Löschung anwendet, für jeden Typ, mit
den Urhebern `unknown` und der Bindung der Module nach Objekten des Mandanten; die Fälle mit roten Mutationen stehen
in der Zeile F77 von slice-558 §3. Die Spec-Sätze stehen an `SPEC-125` g) (1) bis (9). Die Bindung der Module
folgt dem Modulverzeichnis nach
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3
(`SPEC-125` g) (8)), nicht den Objekten des Mandanten; das Verzeichnis und die Prüfung der Bindung baut
[slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md),
564 liefert auch DurableMarkLedger und UnapprovedAssignments samt produktiver Bindung.
Dieser Slice wendet danach bis READY an.

**Umplanung nach dem Grundlagenabgleich:** Der produktive StandCauseStore mit den verpflichtenden
Store-Verträgen und der Bestandseinrichtung kommt aus
[slice-061](../done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md). Die wirkliche Anwendung
benötigt die beiden in [slice-561](../open/slice-561-einzelschreiber-angebotslage-und-verknuepfungslage-bauen.md)
gesondert geplanten Fachschreiber. 315 übernimmt ihren für W4 tatsächlich benötigten Unterbau und
die verbindlichen Einzelschreiberprüfungen. 561 erweitert denselben Unterbau und trägt seine verbleibenden
Offers-/Link-Leser-, Policy- und übrigen Fachwegergebnisse. Für die drei bereits gebundenen Mark-Arten
baut 315 die tatsächlichen Speicher- und Anwendungswege (Identity und Provisioning). Die vollständigen
Quellen- und Bestandsaufnahme-Entstehungswege verbleiben bei 460 und 510. Die bereits benannten
pflichtigen Schutz- und Angebotsfolgen aus 563 und Bestätigung aus 562 behalten ihre vollständigen
Fachbelege nach den vorhandenen Triggern. Die F77-Zusagen und alle W4-Wirkungen bleiben verbindlich.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die aktive Komposition bindet Löschprotokoll und Vermerkarchiv. Vor `READY` wendet sie je Mandant
      Löschungen und danach Vermerke über die Modulteilnehmer an. Fehlende oder unlesbare Bindung verhindert
      die Freigabe. Die Fälle beobachten die Ergebnisse auch bei vorhandenen Archivdaten. Für die positive Gegenprobe
      aus 564 §2 nennt das Modulverzeichnis das nicht gebundene Modul nicht; alle verlangten Module und Teilnehmer
      sind gebunden. Bei anzuwendendem Eintrag läuft die fachliche Wiederanwendung vor READY. Die Initialisierung
      derselben Komposition gelingt nach der Anwendung. Ein Fall in `make test` belegt am produktiven
      Initialisierungseinstieg die Wirkung des Eintrags und die anschließende Freigabe als `READY`.
- [x] Die echte Zuweisungsschranke und die vorhandenen Cleanup-Wege folgen SPEC-125 g). Der gespeicherte
      Beleg einer beendeten Markierung verhindert beim Replay ihr erneutes Auftreten. PostgreSQL belegt
      Wiederholung, unveränderte Fachinvarianten und die Mandantengrenze. Der tatsächliche einzige
      Schreiber für `iam_access_grant` und der für `iam_source_link` binden die geschuldete Herkunft
      (SPEC-424 Nr. 1 g), SPEC-362 Nr. 4 e)); `Link` steht in beiden Persistenzadaptern einschließlich
      `PERS-CT-29`-Fällen mit und ohne vorhandenen Träger und Einrichtung sowie zwei Mandanten.
      Der gemeinsame tatsächliche Port-Vertragsbericht wird in beiden Adapterläufen um den Link-Anteil
      ergänzt; sein Teil-Vermerk nach SPEC-081 nennt weiterhin die noch ausstehenden Offers-,
      Protection- und Bestätigungsanteile.
      Beide normierten Lesezonen und vollständig gebundenen Schreiber werden mit `ARCH-NEG-41`/
      `ARCH-NEG-42` und allen aus 561 übernommenen Sensorbeispielen und Grenzbelegen nach SPEC-082
      geprüft. Die vollständigen Beispiele je Randform und die Schreibpaket-/Schema-Positivfälle, die
      Sensorbindung und ihre Reviewgrenze nach SPEC-082,
      [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)
      Nr. 3 a) und [ADR-0155](../../adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md) liegen
      in diesem Slice. Die vollständige Prüfung läuft immer ungestempelt in `make test`.
      Der reguläre `applied`-Vertrag erhält die tatsächliche Korrelation zusätzlich zum vollständigen Delta und
      seinen Urhebern. Die Wiederanwendung übergibt das geschriebene Delta nach allen tatsächlichen Entfernungen.
      Die darauf beruhende Sollzustandsfolge liest diesen Bestand in derselben Transaktion und trägt die
      Korrelation des Eintrags. Die regulären Objekt-, Relations-, Prozess- und Rückschreibwege übergeben ihre
      jeweilige tatsächliche Korrelation. Die regulären Abbruch-, Wiederholungs- und Mandantenfälle gelten fort.
      Die realen W4-Fach- und PG-Archivfälle unterscheiden die Beendigung eines bestehenden Zugriffs
      mit Relation (Endgrund, genau ein eigener Zugriffsaudit, genau ein `RelationChanged.v2`,
      eigene Auditwirkung nach `ownAudit` und Herkunft) und
      eines vorgemerkten Zugriffs ohne Relation gemäß F77 (j): `TARGET_DELETED`, genau ein
      `ACCESS_GRANT_CHANGE` mit Bootstrap-Actor und gemeinsamer Korrelation, keine
      Relationswirkung und die geschuldete persistierte Kantenmenge mit `unknown`. Der reguläre
      Link-Fall belegt die Herkunftsübermittlung bei Wiederanwendung der Löschung bzw. eines
      Vermerks. Die ursprünglichen besonderen Kausalbelege je tatsächlich übernommener
      Access- und Link-Schreibweg aus 561 §2 Nr. 1/2 einschließlich der F77-Belege sind in 315
      vor Closure eigenständig nachzuweisen (
      [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 2/4,
      zugehörige Fitness und F77).
      Die Zuordnung benennt jeden tatsächlich in W4 gelieferten Weg und seine regulären und
      bereits geforderten besonderen Nachweise. 561 belegt ihren Erhalt am erweiterten Stand.
      Die tatsächlichen vorhandenen Leser verbleiben in den normierten Paketzonen.
- [x] Die neutral erzeugte Schemapflege und der ausstehende `SET`-/`CLEAR`-Pfad halten Zustand und Audit
      bei Wiederanlauf konsistent. Die Tests belegen die einschlägigen Teile aus E2E-025, E2E-026 und E2E-028
      für die registrierten W4-Module. Die drei fachlichen Speicher für `SOURCE_BLOCK`,
      `SOURCE_HOLDBACK` und `ACCOUNT_EXEMPTION` belegen die wirkliche SET-/CLEAR-Wirkung. Die Ausnehmung besitzt
      eine optionale ursprüngliche Handelnden-Angabe nach SPEC-364 Nr. 7. Die wiederangelegte Ausnehmung trägt
      die fehlende Angabe und `OPERATION` mit `unknown`; der nachweisbar erhaltene ursprüngliche Handelnde bleibt
      erhalten. Wiederanwendung, Fristende, ClosedMark, Schutzwirkung, gespeicherte Mandantenzuordnung und READY
      werden am echten Anwendungspfad belegt. Die zielgebundene Vergleichsform nach
      [ADR-0157](../../adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md) wird im bereits vorhandenen
      Produktpfad der Schreibfreigabe verwendet (SPEC-450 Nr. 1 und 6, SPEC-364 Nr. 5, SPEC-365 Nr. 2).
      Die beiden vorhandenen Umsetzungen Keycloak und Memory tragen den gemeinsamen Fall `TGT-CT-16`. Die
      tatsächlichen wiederangewandten Suchwerte und ihre vorhandene `matchComparisonId` bleiben unverändert.
      Der echte Restore-/PG-Nachweis hält die Herkunft der Vergleichsform und deren unbekannten Altbestand nach
      SPEC-364 Nr. 5 und 7 (einschließlich ID-only, Alt-SET ohne Kennung und fehlender historischer Angabe).
      Die reguläre Schutzprüfung liest den geltenden
      Bestand, die tatsächlichen ID-/MATCH-Fakten und prüfbaren Schlüssel am Produktpfad und bei Fencing.
      Der ID-/MATCH-Schutz, der Ausgang je Schreibart nach SPEC-365 Nr. 2 g) und die ordnungsgemäße Wirkung eines
      nicht betroffenen Auftrags werden belegt. Entzüge an nachweislich verwalteten, nicht ausgenommenen Konten
      wirken auch bei ungeklärter Ausnehmung und bei einem Treffer allein über den Abgleichswert (SPEC-365 Nr. 2 f) bis
      h)); Träger ist `AusnehmungsschutzTest` in `make test` mit den Zellen und roten Mutationen aus §3.
      `docs/user/ziele-und-quellen.md` nennt `MATCH_VALUE_UNDETERMINED` bei den Ursachencodes eines Auftrags. Die
      öffentliche Lesesicht und Signatur erhalten die optionale Form, der normale Entstehungs- und Lesepfad der
      Bestandsaufnahme in [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md)
      übernimmt diesen Speichervertrag und seine vollständigen regulären Vertragsfälle. Der wiederholbare produktive
      Transport der ausstehenden Lösch- und Vermerkarchivdaten liegt bei diesem Lieferpunkt (SPEC-411 Nr. 2): erst nach
      Anlass-Commit senden, bestätigter `append` vor der Ausbuchung, Rückstand bei fehlender Bestätigung auch bei
      Restart erhalten; regulärer nachholender Lauf nach Wiederverfügbarkeit, Backoff nach SPEC-166 ohne Höchstzahl,
      echte beobachtete Idempotenz mehrerer regulärer Instanzen. Rückstands-Metrik, ausstehende Anzahl für den
      Initialisierungsbericht und inhaltsfreie fällige Rückstandsmeldung nach SPEC-411 Nr. 2 werden am gebundenen
      Produktpfad beobachtet. 522 bindet den vollständigen Initialisierungsbericht auf diesem vorhandenen Bestandswert.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a), erneut
      angewendete Löschung: Mindestens ein bestandener Fall trägt den `@spec`-Tag mit Kennung und diesem Teil und prüft,
      dass eine Löschung nach dem Stand der Sicherung vor der Freigabe wirkt. Die mit `make spec-abdeckung` erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt die Position dann nicht mehr unter „Ohne
      Nachweis“; sie unterscheidet die Teile nicht und belegt die übrigen nicht. Je übrigem Teil sagt der Plan des in §1
      genannten Trägers die Lieferung mit eigenem Fall und Tag zu.
- [x] `make gates` grün.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; bei Bedarf
      `make integration-test` und die erzeugten Stempel.
- [x] `make e2e-embedded` und `make keycloak-e2e-embedded` an der Closure seriell auf dem endgültigen
      integrierten Stand (SPEC-542 Anm. 10 Nr. 7,
      [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)); Exit, Commit und Dauer in §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Die Pfade in der Tabelle sind relativ zu den jeweils genannten Modulwurzeln. Die Träger bauen die in §2
genannten produktiven Fachwirkungen und prüfen sie am regulären Einstieg der Komposition.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api`: `Catalog.kt`, `Lifecycle.kt`, `Mutation.kt`, `PlannedChange.kt`, der von 061 gelieferte `StandCauseStore.kt` und `Persistence.kt` unter `src/main/kotlin/io/github/pt9912/openiam/blf/api/` | update | Bereits festgelegter Teilnehmervertrag `MutationParticipant.replayDeletion` mit `RemovalEffect` und `RemovedRelation` (SPEC-125 g), SPEC-341 Nr. 1 c)); Anwenden der archivierten Vermerke durch die gebundenen Fachteilnehmer. |
| `blf/core/blf-engine`: `ObjectComponent.kt`, `ObjectMutationHooks.kt`, `ObjectDeletionCleanup.kt`, `EngineObjectWriter.kt`, `ArchiveDeletionReplay.kt`, `ArchivedObjectDeletion.kt` unter `src/main/kotlin/io/github/pt9912/openiam/blf/engine/` | update, eigener Replay-Träger bei Bedarf neu | Transaktionaler Löschlauf nach SPEC-125 g), unter Wiederverwendung des bestehenden lokalen Cleanup, der regulären Änderungs-, Audit- und Outbox-Schreiber. Die Object-Komponente verarbeitet die Teilnehmerwirkungen je Eintrag nach SPEC-125 g) (7) und SPEC-440 Nr. 6 i), einschließlich der vereinbarten eigenen Audit-Ereignisse. |
| `iam/application/open-iam-identity`: `IdentityMutationParticipant.kt`, `IdentityArchiveCleanup.kt`, `IdentityLifecycleRecorder.kt`, `RecordDormancy.kt`, `DormantRelationWriter.kt`, `RecordDurableMarkLedger.kt`, `RecordSourceMarks.kt`, `SourceMarkArchiveReplay.kt`, `IdentityInitializationPorts.kt` unter `src/main/kotlin/io/github/pt9912/openiam/iam/identity/` | update | Fachliche Löschfolgen, Vermerke, bestehende Revisionsführung, dauerhafte ClosedMark-Wirkung und ausstehende SET-/CLEAR-Einträge. |
| `iam/application/open-iam-access`: `AssignmentGate.kt`, `AccessMutationParticipant.kt`, `RecordEffectiveRoles.kt`, `grant/RecordPlannedAccess.kt`, `grant/RecordAccessGrants.kt`, `AccessInitializationPorts.kt` unter `src/main/kotlin/io/github/pt9912/openiam/iam/access/` | update; Mutationsteilnehmer neu | Die registrierte Access-Bindung führt die tatsächliche Zuweisungsschranke und die vorhandenen W4-Datensätze in denselben Fachvertrag. |
| `iam/application/open-iam-provisioning`: `Accounts.kt`, `OrderWriter.kt`, `DesiredStateRecorder.kt`, `ProvisioningMutationParticipant.kt`, `RecordAccountExemptions.kt`, `AccountExemptionArchiveReplay.kt`, `ProvisioningInitializationPorts.kt` unter `src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/` | update; Mutationsteilnehmer neu | Wirkung auf die vorhandenen Konto- und Auftragsaufzeichnungen im Mandanten, auch ohne Kontodatensatz; Vermerke über den bestehenden DurableMarkLedger. |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/`: `IdentityArchiveStartup.kt`, `ReplaySubjectBinding.kt`, `Basiskomposition.kt`, `ReferenceModuleRegistry.kt`; `ModuleRegistry.kt` in `blf-engine` (bestehender Vertrag) | update | Vollständige Bindung nach 564, bestätigte Modulregistrierung vor Fachschreiben. Der tatsächliche Eintrags-Wirkvorgang verlangt `ModuleRegistry.requireReplayBinding(tx, tenantId)` in seiner aktiven Anwendungstransaktion; danach Vermerke und `ModuleRegistry.start` derselben Komposition. Die Wege der normal bedienten Aufrufe und der weiteren Kompositionen erhalten ihre vorhandenen Schutzverträge. |
| `blf/testing/blf-testing`: `LifecycleParticipantScenarios.kt`, `ReplaySubjectContract.kt`, `ObjectPortDeletionReplayTest.kt`, `MemoryLifecycleEffects.kt`, `MemoryLifecycleParticipation.kt` | update | Vertragsfälle und gemeinsamer Testbestand folgen dem tatsächlichen Teilnehmervertrag. Die Fälle beobachten die ausgeführten Wirkungen. |
| `ArchiveDeletionReplayTest.kt` (neu) und `ObjectPortKernelFixture.kt` unter `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/`; `ArchivedObjectDeletion.kt` in `blf-engine` | neu / update | Ablauf je Eintrag nach SPEC-125 g) (7) an der Objektkomponente: genannte Relationen und Objekte vor den übrigen Relationen und dem Objekt, genaue Audit- und Outboxfolge, vollständiges Zurückrollen bei Ausnahme, Vertragsrand, `applied` und Audit, Wiederholung bei `CONFLICT`, zweite Initialisierung nach der Vorablesung, bestätigter Protokolleintrag, gleiche Kennung in zwei Mandanten. |
| `ObjectDeletionCleanupTest.kt`, `ObjectMutationHooksTest.kt` (Engine); `MutationParticipantTest.kt`, `RecordDurableMarkLedgerTest.kt` (Identity); `AssignmentGateTest.kt` (Access); `ProvisioningTest.kt`, `KontoTest.kt` (Provisioning) | update, weitere konkrete Fachfälle bei Bedarf neu | Unit-Fälle für die Fachwirkungen, Bestandserhalt, Ausnahme- und Wiederanlauffälle. |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/`: `ProvisioningModuleStartTest.kt`, `AccountExemptionArchiveStartTest.kt`, `BasiskompositionTest.kt`, `ModulstartDatenbank.kt`, `komposition/IdentityArchiveStartupTest.kt`, `komposition/ReplaySubjectBindingTest.kt` | update | Bindungsfälle; positiver READY-Fall über die wirkliche Basiskomposition mit fachlichem Bestand und regulärem ersten Driving-Port-Aufruf. Die vorhandene JDBC-Fixture wird für die tatsächlich benutzten Speicheroperationen erweitert. |
| `TabellenDatenbank.kt`, `TabellenSql.kt` (neu) und `BasiskompositionTest.kt` unter `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/`; `ArchiveProbe.kt` in den Testquellen von `blf-archive-postgresql` | neu / update | Tabellenbestand aus dem abgeleiteten Schema hinter dem JDBC-Vertrag der Speicher, statt die Startprobe `ModulstartDatenbank.kt` zu erweitern. Zwei Fälle: Der archivierte Eintrag wirkt vor der Freigabe genau einmal, der erste reguläre Aufruf sieht den angewandten Bestand; ein Fehler der Anwendung verhindert die Freigabe, der nächste Start gelingt. |
| `DesiredStateRecorder.kt`, `SollzustandTest.kt` (Provisioning), `Basiskomposition.kt`, `BasiskompositionTest.kt` | update | Der neue Mutationsteilnehmer leitet den Sollzustand bei jeder Objektänderung ab. Ist `role_assignment` nicht registriert, ist die Menge der Zuordnungen leer; das reguläre Anlegen einer Identität gelingt im Profil ohne Access-Typen. Je ein Fall für die leere Menge am Recorder und für beide Richtungen der Bindung. |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/`: `ReplayStartupPostgresTest.kt`, `ObjectDeletionCleanupDurchstichTest.kt`, `ModuleRegistryPostgresTest.kt`, `PrincipalIdentityDurchstichTest.kt`, `ArchivePostgresFixture.kt` | update; zusammenhängender Restore-Durchstich bei Bedarf neu | Reale getrennte PostgreSQL-Ablage und Datenhaltung, regulärer Restart/Restore, Fachwirkung und READY, Audit/Outbox, Wiederholung, Mandantengrenze und Transaktionskonsistenz. |
| `blf/adapters/driven/blf-persistence-postgresql`: `PostgresObjectDeletionLog.kt`, `PostgresReplayInventory.kt`, `PostgresRegisteredObjectStore.kt` und der Bestandsadapter `PostgresStores.kt` | Abgleich, update bei fachlich nötiger Portanpassung | Tatsächliche vorhandene Repository-Bindungen und vollständige Lesung des nach SPEC-125 g) maßgeblichen Bestands. |
| `iam/application/open-iam-access`: neues normiertes Paket `io.github.pt9912.openiam.iam.access.grant`, `grant/RecordPlannedAccess.kt`, `grant/RecordAccessGrants.kt`, `OpenAccessRequests.kt`; `iam/application/open-iam-identity`: neues normiertes Paket `io.github.pt9912.openiam.iam.identity.sourcelink`, `sourcelink/RecordSourceAttributes.kt`, `sourcelink/RecordSourceLinks.kt` | neu / update | Echte einzelne Fachschreiber und über diese Pakete gebundene Lesepfade; die W4-Archivwirkung nutzt ihre regulären Verträge. Spätere 561/460/510 erweitern dieselben Schreiber. |
| Tatsächliche StandCauseStore-Implementierungen aus 061 in PostgreSQL und Memory, Katalog/Kompositionsbindung | update | `Link` einschließlich vollständiger zugehöriger PERS-CT-29-Fälle; bestehender Basisvertrag bleibt gemeinsame Grundlage. |
| `blf/testing/blf-testing/src/test/`, dessen `build.gradle.kts` und `.a-check.yml` | neu / update | Ungestempelter eigener Test-Task an `jvmMatrixTest` für die geschlossene Prüfung beider Schreiberregeln. Tatsächliche Hauptquell-/Ressourcenverzeichnisse sämtlicher Module als explizite Eingänge, alle neutralen Zonen- und Befundfälle; genaue zulässige Build-Anweisungen in der bestehenden Sollformregel. Keine zusätzliche Produktionsabhängigkeit. |
| `tools/repo/architecture/beispiele/baum/blf/testing/blf-testing/build.gradle.kts` | update | Das Beispiel zu `ARCH-NEG-35` trägt die Anweisungen der Schreiberprüfung wie die Build-Datei des Moduls; allein die Herausnahme der Varianten fehlt ihm. |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der beiden Konstruktorzugänge der `Basiskomposition`: neuer Parameter `archiveObservability` und die Anbindung von Archiven, Wiederanwendung und Teilnehmern. Zahl und Kreis der geprüften Formen bleiben. Das Review liest den Rumpf gegen die Relationen aus [ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md). |
| `SourceMarkArchiveReplayTest.kt`, `ArchivedIdentityDeletionTest.kt` unter `iam/application/open-iam-identity/src/test/kotlin/io/github/pt9912/openiam/iam/identity/` | neu | Wiederanwendung der Quellenvermerke mit Nachweis, Mandant, Wiederholung und Fehlerausgängen; Folgen einer archivierten Löschung für Principal, Lebenszyklus, erste Person, Ruheeinträge und Sperrvermerke. |
| `.harness/skills/reviewer.md`, `harness/README.md`, `harness/sensors/architecture-check.md`, `harness/sensors/test.md` | update | Sensorbindung und Reviewgrenzen nach SPEC-082 und [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 a). Bestehende a-check-Regeln und ihre Belegpflicht gelten fort. |
| `blf/core/blf-engine` tatsächliche Aufrufer von `ObjectMutationHooks.applied` sowie `MutationParticipant` und gebundene Umsetzungen und Vertragsfälle | update | Verpflichtende Übergabe derselben Korrelation bei sämtlichen regulären und wiederangewandten Mutationen. Fachliche Sollzustandsfolge am nach der Entfernung vorhandenen Bestand. |
| `ObjectPortMutationBoundaryTest.kt` in `blf-testing`; `ObjectProcessObjectCommandsTest.kt`, `ObjectProcessRelationCommandsTest.kt`, `ObjectWriteBackTest.kt` und die zugehörigen Teilnehmer-Fixtures in `blf-engine` | update | Reguläre Korrelation am tatsächlich aufgerufenen Teilnehmer für Objektanlage/-änderung/-löschung einschließlich eingebetteter Relationswirkung, eigenständige Relationsbefehle, Prozessbefehle und Rückschreiben. |
| `iam/ports/open-iam-api/src/main/kotlin/io/github/pt9912/openiam/iam/api/Inventory.kt`; gemeinsame Bestandsaufnahme-Vertragsquellen und -Doubles in `iam/testing/open-iam-testing` | update | Optionale ursprüngliche Handelnden-Angabe der Lesesicht sowie reguläre Vertragsfälle des vollständigen Bestandsaufnahme-Trägers; bestehende Fälle halten den obligatorischen tatsächlichen ursprünglichen Handelnden der regulären Anlage. |
| `iam/ports/open-iam-api/src/main/kotlin/io/github/pt9912/openiam/iam/api/Provisioning.kt`, `KeycloakTarget.kt`, gemeinsame `ProvisioningTargetContract.kt`-Fälle und Ziel-Fixtures im Testkit, vorhandene Keycloak-Vertragstestdateien | update | Zielgebundene `matchKey`-Form und gemeinsamer `TGT-CT-16` in beiden vorhandenen Umsetzungen. Der gebaute Connector und der tatsächliche Vertrag verwenden dieselbe Vergleichsregel. |
| `DesiredStateRecorder.kt`, `ProvisioningFixture.kt`, `KontoTest.kt`, `FehlerwegeKontoTest.kt` (Provisioning); `komposition/LegacyRoleObjectStore.kt` (neu), `Basiskomposition.kt`, `LegacyRoleObjectStoreTest.kt` (neu), `BasiskompositionTest.kt`, `TabellenDatenbank.kt`, `MutationRightsFixture.kt`, `LegacyRoleFixture.kt` (Referenzanwendung) | update / neu | Der Recorder liest `permissions` als Liste von Texten (SPEC-308 Nr. 1 a)). Der Bestandsaufbau ohne Typregister führt die Spalte als Text eines JSON-Arrays; die Umhüllung seines Objektspeichers setzt sie an der Schnittstelle um. Fälle: Änderung und Wiederanwendung einer Identität mit bestehender Rolle über die Komposition. |
| `AccountReferences.kt` (neu), `OrderProcessor.kt`, `OrderWriter.kt`, `AccountExemptionCheck.kt`, `Doubles.kt`, `AusnehmungsschutzTest.kt`, `KontoEigentumTest.kt` (Provisioning) | neu / update | Ein verschwundenes verwaltetes Konto meldet der Auftrag mit `DISABLED` oder `DELETED` in der Transaktion von `VERIFIED` als `ACCOUNT_MISSING` (SPEC-450 Nr. 2 g) (1), SPEC-123 g)), mit den Suchwerten beider Konten; `ACCOUNT_REPLACED` nennt den Suchwert der Kennung des Paars. Im offenen Sichtbarkeitsfenster beendet kein dauerhafter Grund den Auftrag (SPEC-138 Nr. 5, SPEC-365 Nr. 2); Rest und Verlängerung der Lease misst `beforeWrite` nach der Ausnehmungsprüfung (SPEC-119 Nr. 3). Die Prüfung vergleicht die Form des Ziels, gehalten mit zwei Kodierungen desselben Werts. |
| `MacText.kt` (`blf-model`, neu), `MacTextTest.kt` (neu); `IdentityParticipants.kt` (`open-iam-api`), `tools/repo/ports/signaturstand.txt`; `RecordDurableMarkLedger.kt`, `RecordSourceMarks.kt`, `SourceMarkRecords.kt` (Identity); `RecordAccountExemptions.kt`, `AccountExemptionArchiveReplay.kt`, `AccountExemptionCheck.kt`, `OrderWriter.kt`, `OrderProcessor.kt` (Provisioning); `IdentityArchiveStartup.kt` (Referenzanwendung) samt Fällen | neu / update | Zellen M-1 bis M-11, W-1 bis W-6 und P-1: `close` am Vertrag `DurableMarkLedger`, Vorrang des beendeten Vermerks, eine Textform der Suchwerte, Frist auf Mikrosekunden, Herkunft und `correlationId` des verworfenen Auftrags, gültige Lease an der `leaseVersion`. Das Anwenden der Vermerke ist am Start ein Pflichtparameter |
| `RecordSourceMarks.kt`, `SourceMarkRecords.kt`, `RecordSourceMarksTest.kt` (Identity) | update | Ein archivierter `SET` mit einem unter anderem Schlüssel fortgeschriebenen Suchwert (SPEC-362 Nr. 2) ist derselbe Vermerk; er ändert den vorhandenen allein verschärfend, dessen Suchform bleibt (Nr. 6). Ein anderer Bezug und ein anderer Suchwert desselben Schlüssels bleiben ein Widerspruch. Die Suchwerte einer Ausnehmung schreibt kein Weg fort (SPEC-364 Nr. 5); ihr Vergleich bleibt. |
| `komposition/ArchiveTransport.kt`, `ArchiveTransportTest.kt` (Referenzanwendung) | update | Der Transportworker läuft nach einem Fehler der Ablage und nach einem des Fachspeichers weiter und liefert den Rückstand nach dem Backoff (SPEC-411 Nr. 2). Das Warten ist ein Parameter, der Fall kommt ohne Wanduhr aus. |
| `Provisioning.kt` (`open-iam-api`), `open-iam-provisioning.yaml`, `Accounts.kt`, `OrderProcessor.kt`, `ProvisioningOrder.kt`, `Doubles.kt`, `RevocationsTest.kt`, `GelieferteKennungTest.kt` (neu) in der Provisionierung | update / neu | Die vom Ziel gelieferte Kennung steht am Paar, gleich welcher Auftrag die Lease führt, und das ausstehende erste Aktivieren beginnt mit ihr (SPEC-365 Nr. 3 a), SPEC-319 Nr. 6). Zellen K-1 bis K-8. |
| `ProvisioningMutationParticipant.kt`, `OrderWriter.kt`, `ProvisioningOrder.kt`, `Accounts.kt`, `OrderProcessor.kt`, `open-iam-provisioning.yaml`, `AuftragLoeschungTest.kt` (neu), `GelieferteKennungTest.kt`, `EigentumsnachweisTest.kt`, `FehlerwegeKontoTest.kt`, `Doubles.kt` (Provisionierung); `ProvisioningModuleStartTest.kt`, `ProvisionierungsauftragKopplungTest.kt`, `KeycloakDurchstichTest.kt` (Referenzanwendung); `test.md` | update / neu | Löschen des Quellobjekts bereinigt Aufträge jedes Zustands, und der Worker schreibt allein mit gültiger `leaseVersion` (SPEC-125 e), SPEC-119 Nr. 3). Zellen L-1 bis L-15. |
| Migrationspaar `ddl/account-creation-upgrade/`, `account-creation-upgrade-before.yaml`, `DdlFixtureQuellen.kt`, `PostgresRecordMigrationIntegrationTest.kt`, `registry-text-upgrade.md`, `integration-test.md` | neu / update | Der Bestand bekommt die Tabelle der Ausnehmungen und die Spalten der Zelle K-8; `activation_pending` ist nullbar, damit der Hinweg ohne Vorgabewert läuft. `desired` des Auftrags wird optional (Zelle L-15). |
| `AuditSourceAndTargetChanges.kt` mit Test (`blf-api`); `RecordAccountExemptions.kt`, `AccountExemptionArchiveReplay.kt` (Provisionierung); `RecordSourceMarks.kt`, `SourceMarkArchiveReplay.kt` (Identity); `komposition/ArchiveRetries.kt` mit `ArchiveRetriesTest.kt` (neu), `ArchiveTransport.kt`, `IdentityArchiveStartup.kt`, `Basiskomposition.kt` und die Testdateien der Zellen | update / neu | Anwenden der Vermerke nach den Zellen N-1 bis N-17. |
| `komposition/LegacyRoleObjectStore.kt`, `LegacyRoleObjectStoreTest.kt` | update | Die Wahl des Objektspeichers ist eine eigene Funktion; ein Fall belegt, dass allein der Aufbau ohne Typregister den Speicher des Bestandsaufbaus führt. |
| `iam/application/open-iam-provisioning` tatsächlicher Ausnehmungsspeicher, `OrderProcessor.kt`, dessen Kompositionsbindung und bestehende reguläre Provisionierungs-/Fencing-Fälle | update | Wirkliche ID-/MATCH-Ausnehmungsprüfung mit dem geltenden Schlüssel- und Zielvergleichsvertrag vor der Schreibfreigabe und bei Fencing, Erhalt des tatsächlichen Fehlergrunds. Bei ungeklärter Ausnehmung Zielvorgabe allein der Entzüge. Keine neue Bestandsaufnahme- oder Entstehungsfunktion. |
| `OrderWriter.kt` (Menge `PERMANENT`) und `AuditTest.kt` in `iam/application/open-iam-provisioning` | update | Die geschlossene Menge der Ursachencodes steht hier ein zweites Mal; ein fehlender Code wird im Audit zu `OPERATION_REJECTED`. `MATCH_VALUE_UNDETERMINED` kommt hinzu (SPEC-139). Fall in `AuditTest`: endet als `PERMANENT_FAILURE` mit seinem Code; rote Mutation: Code fehlt in `PERMANENT`. |
| `AusnehmungsschutzTest.kt`, `VerschwundenesKontoTest.kt` und der gemeinsame Aufbau `ExemptionWorld.kt` unter `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/` | neu | Zellen A-1 bis A-19 unten, A-15 in `VerschwundenesKontoTest.kt`, am tatsächlichen `OrderProcessor` mit Memory-Ziel und Fachspeicher der Ausnehmungen. |
| `AccountExemptionCheck.kt` (neu, Hauptquelle der Provisionierung), `OrderStateMachine.kt`, `Doubles.kt` und `UsernameComparison.kt` (neu) mit `KeycloakTargetVergleichTest.kt` im Keycloak-Connector | neu / update | Prüfung der Ausnehmung mit ihren Ausgängen nach SPEC-364 Nr. 5; Vergleichsform des Benutzernamens samt fester Vergleichskennung. Fall `MATCH_VALUE_UNDETERMINED` im Audit steht in Zelle A-8 statt in `AuditTest`. |
| `ProvisioningTargetContract.kt`, `TargetCatalog.kt`, `MemoryContracts.kt`, `MemoryProvisioningTarget.kt`, `ContractGateTest.kt` in `open-iam-testing`; `KeycloakIntegrationTest.kt`, `KeycloakZiel.kt` | update | `TGT-CT-16` mit der unabhängig bestimmten Regel des Ziels im Aufbau (`MatchComparison`), je Abweichung ein Defekt am Memory-Ziel. |
| Identity und Provisioning Hauptquellen, neue `RecordSourceMarks.kt`, `SourceMarkRecords.kt` und `RecordAccountExemptions.kt` in den tatsächlichen Fachmodulen, vorhandener `RecordDurableMarkLedger.kt`; die drei neutralen Fachspeicher in den Modulschemata | update / neu | Tatsächliche Verarbeitung und Bestandserhalt der drei gebundenen Archivvermerkarten in ihren fachlichen Eigentümermodulen. |
| Neue `DeletionArchiveDelivery.kt` unter `blf/core/blf-engine`, `MarkArchiveDelivery.kt` im Identity-Modul; `Basiskomposition.kt`, `komposition/ArchiveTransport.kt` und `komposition/IdentityArchiveStartup.kt` | neu / update | Regulärer interner Transport der persistent ausstehenden Einträge mit bestehendem ObjectStore-/Ledger-Vertrag, bestätigtem Archive-Append, Rückstandsbeobachtung und Wiederanlauf. Die tatsächlich laufende Komposition startet die wiederholbare Arbeit bei ihrem erfolgreichen Start und schließt sie beim normalen lokalen Abschalten. |
| `ObjectDeletionCleanupDurchstichTest.kt`, `ReplayStartupPostgresTest.kt`, `ArchivePostgresFixture.kt`; `ReferenzschemaTest.kt`, `IdentityArchiveStartupTest.kt`, `RecordDurableMarkLedgerTest.kt`, `RecordSourceMarksTest.kt`, `RecordAccessGrantsTest.kt`, `RecordSourceLinksTest.kt`, `ArchiveTransportTest.kt`, `KompositionsStartTest.kt` und neue gezielte Transportfälle an den regulären Modul-Transportträgern | update / neu | Die bestehende getrennte Archivdatenbank und tatsächliche Komposition belegen Anwendungs- und Versandpfad einschließlich bestätigter Ausbuchung, Störung und Nachholung, Lauf-/Rückstandsmetriken und Idempotenz. |
| Modulschemata der betroffenen Module unter `src/main/resources/META-INF/open-iam/schema/`; `blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/referenzschema/` | update bei Schemaänderung; Generatorlauf | Neutrale Deklarationen und zugehörige DDL-/Schema-Paare regulär durch `make integration-ddl-schreiben-blf-persistence-postgresql` erzeugen und prüfen. Archivschema bei tatsächlicher Änderung analog mit `make integration-ddl-schreiben-blf-archive-postgresql`. |
| `tools/repo/ports/signaturstand.txt`, `docs/user/betrieb-restore.md`, `harness/README.md`, betroffene Sensorbeschreibungen, `docs/developer/spec-abdeckung.md` | update | Vertragssignatur mit `make port-signaturen-schreiben`, Betriebsweg, Teststufenbindung, nach letztem Merge erzeugte Matrix. |

**Nachweisweg je Liefer-Punkt**

- §2 Nr. 1: `make test` trägt den regulären positiven Fall in `BasiskompositionTest.kt` mit anzuwendendem
  Eintrag und vollständig gebundenen Teilnehmern. Beobachtet werden die gespeicherte Fachwirkung, die
  Freigabe über `Basiskomposition` und `ModuleRegistry.start` mit dem produktiven `initialized`-Signal und
  der erfolgreiche erste reguläre Driving-Port-Aufruf (etwa `app.queries` mit erlaubtem Aufruf im
  Mandanten). Die initialisierten Aufrufe sehen ausschließlich den angewandten, konsistenten Bestand.
  `ProvisioningModuleStartTest.kt` und `IdentityArchiveStartupTest.kt` prüfen zusätzlich den engeren
  Bindungsvertrag. Der vollständige FrameworkLifecycle-Port bleibt Gegenstand von slice-522.
  Fehlende Bindung, unlesbare Ablage und Fehler einer Anwendung lassen die Freigabe aus; die reguläre
  Wiederholung nach behobenem Fehler gelingt. `ReplayStartupPostgresTest.kt` trägt denselben
  Anwendungs- und Freigabeweg gegen die wirkliche Datenhaltung und getrennte Ablage.
- §2 Nr. 2: Die vorgelagerte Probe der Anwendbarkeit eines Löschprotokolleintrags bleibt erhalten. Der tatsächliche
  Eintrags-Wirkvorgang prüft den vollständigen Modulentscheid über
  `ModuleRegistry.requireReplayBinding(tx, tenantId)` innerhalb der aktiven Anwendungstransaktion
  und die registrierten Typen und Relationsarten gemäß SPEC-125 g) (7) und (8). Die Fach- und PG-Fälle
  belegen die konsistente Anwendung bei vollständiger Bindung und den Fehlerausgang ohne Eintragswirkung
  bei fehlender oder unlesbarer Bindung. Die Teilnehmer je betroffenem Typ liefern die vereinbarten
  `RemovalEffect`-Wirkungen, einschließlich der zu entfernenden Objekte und Relationen sowie eigenen
  Audit-Ereignisse. Die Object-Komponente verarbeitet die gemeinsame Wirkung gemäß dem Vertrag;
  die bestehenden F77-Fälle und der Scope-Abgleich halten die fachlichen Pflichten je Teilnehmer.
  Beobachtet werden die gespeicherten W4-Folgen für Identität, Rolle, Zuweisung und Konten bzw. Aufträge,
  übrige Relationen, Audit samt Korrelation und Urhebernachweis, Ereignisse und Aufträge, Wiederholung
  und Bestandserhalt, atomarer Abbruch, konkurrierende Initialisierungen sowie die Mandantengrenze.
  Das Teilnehmerergebnis stammt aus den tatsächlich registrierten W4-Fachmodulen; die weiteren
  W5-Fachwirkungen folgen deren bereits benannten Trägern.
  Die vollständigen betroffenen Festlegungen und zugeordneten F77-Nachweise aus slice-558 §3 bleiben
  verbindlich. Schutz- und Angebotslage nach slice-563 folgen diesem gemeinsam benutzten Vertrag.
- §2 Nr. 3: Der produktive Start verbindet die nachgelagerte reguläre Transportarbeit mit dem tatsächlichen
  Lebenszyklus der Basiskomposition (`ModuleRegistry.start`, lokales Startsignal und `close`). Der bestehende
  lokale Anlass-Commit der Objektlöschung bzw. des Vermerks speichert den ausstehenden Eintrag. Der
  persistente Weitertransport läuft beim Wiederanlauf und im normalen Betrieb ohne Warten des bestätigten
  Fachanlasses auf das Archiv. Die regulären Fach- und PG-Fälle belegen mit separater Archivdatenbank
  beobachtete Ausbuchung erst nach bestätigtem Append, erhaltenen Rückstand und dessen reguläre
  Nachholung nach Ausfall/Restart, Backoff, Wiederholung, parallele Instanzen und richtige Rückstandsanzeige.
  PostgreSQL-Durchstich und Fachfälle beobachten die wirklichen drei W4-Vermerkarten, den dauerhaften
  ClosedMark, ausstehende Einträge und konsistente Wiederholung einschließlich Seitenwechsel. Der
  reguläre Restore-Weg belegt die einschlägigen Teile aus E2E-025, E2E-026 und E2E-028 mit tatsächlich
  gebundenen Archiven. Die Releases behalten ihre vollständigen SLO- und Abnahme-Nachweise.
- Für [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a) zählt der reguläre
  Nachweis der erneut angewendeten Löschung am Start der Referenzanwendung. Die übrigen Teile, darunter
  Restore-Angabe, Messung sowie Ausfall und Rückkehr, liegen bei den Trägern aus §1; der Abgleich
  der Tag-Matrix dokumentiert den tatsächlichen
  Umfang. Die unabhängige Verifikation ordnet den erreichten Nachweis jeder betroffenen Zusage zu.

- §2 Nr. 2: Der vollständige neutrale Satz nach SPEC-082 und
  [ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 a) umfasst
  sämtliche vorgeschriebenen positiven und negativen Regelbeispiele einschließlich der ursprünglichen
  Randformen in neutralen Testdateien (Literale, Konstanten, SQL-Text und Groß-/Kleinschreibung,
  die zusätzlich für ARCH-NEG-41 geforderten Java-, SQL-/YAML-Ressourcen und Paketnachbarformen,
  zulässige Schreiberpakete und genaue Schemaressourcen) und die konkrete Regel-ID je Befund.
  Die Reviewgrenze für den Bezug auf interne Konstanten bleibt gebunden. Der eigene ungestempelte Test-Task
  in `make test` prüft die tatsächlichen Hauptquellen einschließlich Ressourcen auf Befundfreiheit und
  den vollständigen neutralen Satz gegen seine erwartete Befundmultimenge. Beide Prüfungen verwenden denselben
  Prüfer. Die Regelbelege und die Eingabebindung unterscheiden die normierten Zonen exakt. Die vollständige
  Auswahl der tatsächlichen Module, Quellarten, Verzeichnisse und Dateien folgt den wirksamen Deklarationen
  der Hauptquellsätze. Der reale Lauf vergleicht seine tatsächlich geprüfte Dateimenge mit dieser Bau-Eingabe.
  Ein neutraler Quellsatzfall beobachtet die baugebundene Ermittlung und Prüfung mit einer zusätzlich deklarierten
  Hauptquellwurzel, Ressourcen, einem leeren Quellsatz und einem Testquellsatz. Seine unabhängig vorgegebene
  Sollmenge aus Modulen, Quellarten, Wurzeln und Dateien stimmt mit den dargestellten Hauptquellsätzen überein;
  die tatsächlich geprüften Dateien stimmen mit deren Soll-Dateimenge überein. Die Fehlerfälle für die
  Ermittlung, eine in der übergebenen Dateimenge geführte fehlende Datei und einen deterministisch
  ausgelösten Lesefehler des Prüfers ergeben jeweils einen Fehler, auch bei sonst leerer Befundmenge.
  Die bestehenden `make architecture-check` und `make architecture-fixtures` halten alle ihre bisherigen
  Regeln, einschließlich der Build-Form des neuen Test-Tasks.
- §2 Nr. 2: Die tatsächliche Folgeübergabe beobachtet nach allen Löschwirkungen den abgeschlossenen Fachstand
  und hält vollständiges Delta, Ursachenträger und Korrelation. Ein verbleibender Sollzustand erhält die daraus
  geschuldete Folge; der gespeicherte Auftrag, Audit und Outbox gehören zur selben Anwendungstransaktion.
  Ein Fehler in der Folge lässt die gesamte Wirkung zurückrollen; Wiederholung nach Commit erzeugt keine neue.
  Die regulären Aufrufe beobachten am gebundenen Teilnehmer desselben Fachpfads die tatsächlich übergebene
  Korrelation zusammen mit Mandant, ausgeführtem Delta und `causes`:
  - `ObjectPortMutationBoundaryTest.kt`: reguläre Anlage (auch gebundene Wurzelanlage), Aktualisierung (auch
    eingebettete Relationswirkung), Löschung mit entfallenden Relationen sowie eigenständiges Anlegen und
    Entfernen einer Relation. Der Teilnehmer beobachtet jeweils die Korrelation des wirksamen Befehls.
  - `ObjectProcessObjectCommandsTest.kt`: wirksames `CREATE_OBJECT` und `UPDATE_OBJECT`;
    `ObjectProcessRelationCommandsTest.kt`: wirksames `CREATE_RELATION`, `DELETE_RELATION` und
    `REPLACE_RELATION`. Der Teilnehmer beobachtet jeweils die Korrelation des wirksamen Prozessbefehls.
  - `ObjectWriteBackTest.kt`: Zurückschreiben einer geänderten Version über den regulären Rückschreibpfad.
    Der Teilnehmer beobachtet die Korrelation des tatsächlichen Rückschreibauftrags.
  Je Fall wird die beobachtete Korrelation mit dem tatsächlich aufgerufenen Schreibkontext und den
  zugehörigen Audit-/Outbox-Ereignissen abgeglichen. Die jeweils erwartete Korrelation wird aus dem
  konkreten Aufruf bzw. Auftrag bestimmt. Die bestehenden Fallorakel für vollständiges Delta,
  transaktionsgebundene Wirkung und Aufrufanzahl einschließlich der bisherigen NO_EFFECT-Fälle bleiben gültig.
- §2 Nr. 3: Die reguläre Wiederanwendung einer neuen geltenden und einer abgelaufenen Ausnehmung beobachtet
  fehlende ursprüngliche Angaben und die geschuldeten `causes` im Fachspeicher. Eine bestehende Ausnehmung mit
  belegter handelnder Person behält diese Angabe. Der echte SET-/CLEAR- und Initialisierungsnachweis erhält
  Frist, Schutz, Audit, Mandantengrenze und wiederholbare Freigabe. Die gemeinsame Lesesicht akzeptiert die
  fehlende Angabe; für reguläre Anlage, Liste und Aufheben übernimmt 510 die gemeinsamen Vertragsfälle.
  Der gemeinsame neue Ziel-Vertragsfall `TGT-CT-16` beobachtet bei Keycloak und Memory die Vergleichsform gegen
  deren tatsächliche, unabhängig bestimmte Regel (NFC, gleiche und verschiedene Werte, bestimmbarer und nicht
  bestimmbarer Vergleich). Er beobachtet Kennung, tatsächliche Feld-/Mappingbindung ohne zusätzliche Zielaufrufe
  oder Zugangsdatenauflösung sowie die regulären readState-Fakten (bekannter Wert, belegte optionale Abwesenheit
  bzw. fehlender zwingender Wert, nicht bestimmbare Angabe). Der reguläre Produktfall mit wiederangewandtem ID- und
  MATCH-Suchwert beobachtet
  die geltende Ausnehmung am gebundenen Fachspeicher und den geschuldeten Schutzentscheid des Workers vor
  `apply` bzw. in seinem wirklichen Fencing. Ein nicht betroffener zulässiger Auftrag wirkt regulär. Die
  legitimen Fälle mit vorübergehend fehlender Vergleichsgrundlage und nicht verfügbarem benötigten Schlüssel
  beobachten den Ausgang je Schreibart nach SPEC-365 Nr. 2 g) und Wiederaufnahme nach den geltenden Regeln; eine
  dauerhaft fehlende Vergleichsfähigkeit trägt ihren eigenen dauerhaften Fehlergrund. Ein nachgewiesener Treffer hat den
  Ausgang nach SPEC-365 Nr. 2 g). Die Archiv- und PostgreSQL-Fälle halten dieselbe Suchwertform, Mandantengrenze, Audit,
  Wiederholung und Freigabe erst nach Wiederanwendung. Ein nach der tatsächlichen Vergleichsform neutral erzeugter SET
  enthält sowohl MATCH-Suchwert als auch die Kennung aus demselben `matchKey`; der reguläre Restore erhält genau beide.
  Bei unveränderter belegter Form beobachtet der Produktfall Gleichheit und wirkliche zulässige Ungleichheit
  einschließlich regulärem Fachschreiben. Der neutrale Memory-Testaufbau mit zwei belegten Vergleichsregeln beobachtet
  eine abweichende aktuelle Kennung und den Ausgang `ungeklärt` nach den Zellen unten, obwohl der aktuelle Vergleich
  bestimmbar ist. Ein Alt-SET bzw. vorhandener Altdatensatz mit fehlender Kennung bleibt unbekannt und liefert denselben
  Ausgang; der ID-only-Fall behält seine Wirkung. Wiederholte Anwendung bewahrt eine vorhandene historische Kennung, ein
  nachweisbarer SET derselben Ausnehmung und derselben Suchwerte ergänzt sie, widersprüchliche belegte Kennungen beenden
  den Lauf vor READY. Das optionale Kennungsfeld im neutralen Schema und seine DDL-Fixtures halten auch vorher
  vorhandene Datensätze mit fehlender Angabe. TGT-CT-17 ist der regulären listAccounts-Umsetzung in 510 zugeordnet.
  Testwerte und Ausgangszustände folgen den geltenden Fachregeln. Der Nachweis fordert keine neue reguläre Anlage- oder
  Bestandsaufnahme-Operation. Der 510-Träger führt diese Operationsfälle samt `TGT-CT-17`; die neuen Zielträger führen
  beide Vertragsfälle beim tatsächlichen Bau.

  **Zellen von `AusnehmungsschutzTest`** (SPEC-364 Nr. 5, SPEC-365 Nr. 2 f) bis h)). „Fremde Ausnehmung“ ist eine
  geltende Ausnehmung eines anderen Kontos mit `MATCH`-Suchwert; „nicht vergleichbar“ heißt: je ein Lauf ohne und mit
  abweichender Vergleichskennung; „Wert-Treffer“: gleiche Vergleichskennung, gleicher Abgleichswert, andere Kennung.
  Jede Mutation macht mindestens ihre Zelle rot. Jede Zelle mit `QUARANTINED` oder `SCOPE_VIOLATION` prüft den Code am
  Auftrag und den `reasonCode` des Audit-Ereignisses `PROVISIONING_RESULT`.

  | Zelle | Aufbau | Erwartung | Rote Mutation |
  |---|---|---|---|
  | A-1 | nicht vergleichbar; verwaltetes Konto; je ein Auftrag allein mit Deaktivieren, Entzug einer Zuordnung, Entfernen eines freigeschalteten Werts, Löschen | je Entzug im Ziel wirksam, `VERIFIED` | `beforeWrite` liefert bei `ungeklärt` immer `STOP` |
  | A-2 | nicht vergleichbar; verwaltetes Konto; je ein Auftrag mit Entzug und neuer Zuordnung, mit Entzug und geändertem Attribut, allein mit Aktivieren | Entzug wirksam, alles andere nicht geschrieben, danach `QUARANTINED` mit `OPERATION_UNSUPPORTED` | bei `ungeklärt` volle Zielvorgabe übergeben |
  | A-3 | nicht vergleichbar; Anlage; Fund über das Abgleichsmerkmal bei eingeschalteter Erstübernahme; Fund mit bestätigter Zuordnung | kein schreibender Aufruf, `QUARANTINED` mit `OPERATION_UNSUPPORTED` | `ungeklärt` als `trifft nicht` gewertet |
  | A-4 | je nicht vergleichbar und Wert-Treffer; Konto mit nachgewiesener, nicht verifizierter Anlage; danach Sperre | Konto deaktiviert | f) (1) allein an der Kennung des Paars geprüft bzw. SPEC-365 Nr. 2 a) für den Abgleichswert vor b) geprüft |
  | A-5 | Ausnehmung mit der Kennung des verwalteten Kontos, je ohne Vergleichskennung und mit zugleich gleichem Abgleichswert; je ein Auftrag mit jedem der vier Entzüge, mit Änderung und mit neuer Zuordnung | kein schreibender Aufruf, `SCOPE_VIOLATION` | Vergleich der Kennung entfällt, wenn die Vergleichskennung fehlt, bzw. Treffer der Kennung als Wert-Treffer behandelt |
  | A-6 | `LookupKeyProvider` nicht verfügbar; fremde Ausnehmung mit und ohne `externalId`; Austritt; dazu ohne `externalId` neben einem Wert-Treffer, dessen Schlüssel vorliegt | mit: Konto deaktiviert; ohne, auch neben dem Wert-Treffer: kein schreibender Aufruf, `RETRYABLE`, nach Rückkehr des Schlüssels deaktiviert | Kennung immer über `accountMac` verglichen bzw. f) (2) weggelassen bzw. Wert-Treffer vor der offenen Kennung als `SCOPE_VIOLATION` beendet |
  | A-7 | Wert-Treffer am verwalteten Konto; je ein Auftrag allein mit Deaktivieren, Entzug einer Zuordnung, Entfernen eines freigeschalteten Werts, Löschen | je Entzug im Ziel wirksam, `VERIFIED`; das ausgenommene Konto unverändert | Wert-Treffer hält Entzüge auf |
  | A-8 | `matchValueUndetermined` am verwalteten Konto bei fremder Ausnehmung mit gleicher Vergleichskennung; Austritt; Attributänderung | Konto deaktiviert; Änderung ohne schreibenden Aufruf, `QUARANTINED` mit `MATCH_VALUE_UNDETERMINED`, im Audit `PERMANENT_FAILURE` mit demselben Code | nicht bestimmbarer Wert als Lesefehler bzw. als nachweislich fehlend gewertet; Code fehlt in `PERMANENT` von `OrderWriter.kt` |
  | A-9 | Wert-Treffer am verwalteten Konto; Aufträge wie A-2 | Entzug wirksam, alles andere nicht geschrieben, danach `QUARANTINED` mit `SCOPE_VIOLATION`, Wiederaufnahme abgewiesen | bei Wert-Treffer volle Zielvorgabe übergeben |
  | A-10 | Wert-Treffer; Anlage; Fund über das Abgleichsmerkmal mit und ohne eingeschaltete Erstübernahme und mit bestätigter Zuordnung | kein schreibender Aufruf, kein zweites Konto, `SCOPE_VIOLATION` | Wert-Treffer an nicht verwaltetem Konto als `trifft nicht` gewertet |
  | A-11 | nicht vergleichbar bzw. vergleichbar ohne Treffer; nicht verwalteter Fund ohne Erstübernahme und ohne Zuordnung; Sollzustand `ACTIVE` und `DISABLED` | kein schreibender Aufruf, `SCOPE_VIOLATION` | e) an nicht verwaltetem Fund bei `DISABLED` übergangen |
  | A-12 | Ausnehmung wird zwischen Vorprüfung und erstem Schreiben eines Auftrags mit Entzug und neuer Zuordnung am verwalteten Konto nicht vergleichbar bzw. zum Wert-Treffer | `STOP`, der nächste Versuch führt allein den Entzug aus | `STOP` als dauerhafter Ausgang |
  | A-13 | Ausnehmung mit der Kennung des Kontos entsteht zwischen Vorprüfung und erstem Schreiben einer automatischen Erstübernahme | kein schreibender Aufruf, `SCOPE_VIOLATION` | Ausnehmung allein in der Vorprüfung geprüft |
  | A-14 | vergleichbare fremde Ausnehmung ohne Treffer; je Schreibart ein Auftrag | jeder regulär wirksam, `VERIFIED` | jede geltende Ausnehmung sperrt |
  | A-15 | verwaltetes Konto im Ziel verschwunden, an seiner Stelle ein anderes mit demselben Abgleichswert, das ausgenommen ist; `DISABLED` und `DELETED`; dazu ohne ein anderes Konto | kein schreibender Aufruf, `VERIFIED` (SPEC-450 Nr. 2 g) (1)), in derselben Transaktion `DRIFT_REPORTED` mit beiden Suchwerten, ohne ein anderes Konto allein bei `DISABLED` | Ausnehmungsprüfung vor SPEC-450 Nr. 2 g) (1) entschieden bzw. Meldung fehlt oder steht in eigener Transaktion |
  | A-16 | `LookupKeyProvider` nicht verfügbar; fremde Ausnehmung ohne `externalId`; Anlage | kein schreibender Aufruf, `RETRYABLE`, nach Rückkehr des Schlüssels angelegt | fehlender Schlüssel als verneint gewertet |
  | A-17 | `matchValueUndetermined` an einem nicht verwalteten Fund bei fremder Ausnehmung mit gleicher Vergleichskennung; automatische Erstübernahme bzw. bestätigte Zuordnung | kein schreibender Aufruf, keine Übernahme, `QUARANTINED` mit `MATCH_VALUE_UNDETERMINED`, im Audit derselbe Code | nicht bestimmbarer Wert als nachweislich fehlend gewertet |
  | A-18 | `matchKey` liefert `UNAVAILABLE`, je mit `OPERATION_UNSUPPORTED`, `MAPPING_VIOLATION` und `RETRYABLE`; fremde Ausnehmung mit und ohne Vergleichskennung; Austritt, Attributänderung, Anlage | Konto deaktiviert; Änderung und Anlage ohne schreibenden Aufruf: `QUARANTINED` mit dem gelieferten dauerhaften Code; liefert `matchKey` `RETRYABLE`, bei vorhandener Vergleichskennung Zustand `RETRYABLE`, bei fehlender `QUARANTINED` mit `OPERATION_UNSUPPORTED` (dauerhafter Fehler geht vor) | `UNAVAILABLE` als `trifft nicht` gewertet bzw. jeder Fehler als `OPERATION_UNSUPPORTED` |
  | A-19 | geltende Ausnehmung allein mit Suchwert der Kennung, ohne `MATCH`-Suchwert, je aus dem Fachbestand und aus einem wiederangewandten `SET`; `matchKey` liefert `UNAVAILABLE`; Auftrag, dessen Abgleichsmerkmal das ausgenommene Konto trifft, bei eingeschalteter Erstübernahme und bei bestätigter Zuordnung; Änderung und Anlage an anderen Konten | am ausgenommenen Konto kein schreibender Aufruf, kein zweites Konto, `SCOPE_VIOLATION`; die anderen regulär `VERIFIED` | fehlender `MATCH`-Suchwert als `ungeklärt` gewertet bzw. Ausnehmung ohne `MATCH`-Suchwert übergangen |

  **Grenzen der gebauten Zellen** (2026-12-22, Implementer):

  - Der Schreibpfad führt weder die automatische Erstübernahme noch die bestätigte Zuordnung (SPEC-365 Nr. 1, Nr. 2 c)
    und d)); Träger sind slice-507 und slice-510. Ein nicht verwalteter Fund endet deshalb nach SPEC-365 Nr. 2 e) mit
    `SCOPE_VIOLATION`. Betroffen sind die Anteile „Erstübernahme“ und „bestätigte Zuordnung“ von A-3, A-10, A-13, A-17
    und A-19. A-13 prüft den Wechsel statt dessen am verwalteten Konto und an der Anlage, A-19 am verwalteten Konto und
    am Fund, A-17 den Ausgang ohne Übernahme.
  - Die Zielvorgabe führt keine Felder (Träger slice-554): Das Entfernen eines freigeschalteten Werts in A-1, A-5 und
    A-7 ist nicht gefahren; eine Attributänderung steht in A-2, A-5, A-8, A-9 und A-18 als gelesene Differenz.
  - Über die Zellen hinaus hält `AusnehmungsschutzTest.kt` das Lesen nach dem Schreiben (SPEC-365 Nr. 2 h)): Ein
    angenommener, noch sichtbarer Entzug beendet den Auftrag neben einer Ausnehmung nicht.
  - A-9 beobachtet, dass der beendete Auftrag keinen weiteren Aufruf auslöst; eine Wiederaufnahme führt das Modul nicht.
  - A-15: Bei `DELETED` entfernt der Auftrag das `account` nicht (SPEC-225 Nr. 6), auch nicht nach einem verifizierten
    Löschen im Ziel. Der Recorder erzeugt keinen Auftrag mit `DELETED`; einen Träger führt dieser Plan nicht.
  - Die Tabelle der Ausnehmungen entsteht in diesem Slice. Die Fixtures `*-vorher` der Upgrade-Werkzeuge leiten sich aus
    dem Referenzschema ab und wandern mit dem Generatorlauf.
  - Der Kompositionsfall in `BasiskompositionTest.kt` hält Wiederanwendung, Freigabe und Schutz im gebundenen Worker. Er
    registriert `account` nicht; das Ende des Auftrags für das nicht ausgenommene Konto prüft er nicht. Ohne
    Provisionierungsmodul weist die Komposition Vermerke zu Ausnehmungen beim Start ab; dafür steht kein eigener Fall.

Alle neuen Fälle laufen in den vorhandenen Teststufen. Der Nachweis der Positionen aus §2 und die
unabhängige Prüfung der Fachwirkungen am wirklichen Kompositionspfad sind Closure-Bedingungen. Die Closure fährt danach
die E2E-Targets auf dem endgültigen integrierten Stand.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.
- **Planpräzisierung 2026-12-21** (Planner): Datei-Tabelle und reguläre Nachweisstellen vor Anspruch ergänzt.
  Die drei Liefer-Punkte und die bereits freigegebene READY-Zusage bleiben bestehen. Die expliziten
  Closure-Läufe folgen den vorhandenen Regeln nach SPEC-542,
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) und
  [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- **Nachschärfung R2 2026-12-21** (Planner): F-1 und F-2 aus dem
  [Planreview](../../../reviews/2026-12-21-slice-315-plan-review.md) präzisieren den tatsächlichen READY-Empfänger
  sowie den transaktionsgebundenen Modulentscheid und die zugehörigen regulären Wirkungsfälle in §3.
- **Gemeinsame Umplanung R2 2026-12-21 (Planner):** F-1 bis F-5 aus dem
  [Umplanungsreview](../../../reviews/2026-12-21-wave-004-061-315-561-umplanung-review.md)
  verankern die tatsächliche Vertragsfortschreibung, die beiden Access-Zustandsfälle, die vollständigen
  übernommenen Kausalpflichten, den regulären Archivtransport und die tatsächlichen Architektur-Gates.
  Der Operator hat am 2026-12-21 die gemeinsam
  [nachgeprüfte Fassung R2](../../../reviews/2026-12-21-wave-004-061-315-561-umplanung-nachschau.md) freigegeben.

- **Vollständiger Rückstandsbestand (freigegeben 2026-12-22):** der nach SPEC-441 Nr. 4 e) (4) festgelegte
  Vertrag `countPendingDeletions(tx, tenantId): Long` gehört zum bestehenden `ObjectStoreDeletions`. Die
  produktive Zählung liegt in `PostgresObjectDeletionLog.kt` mit der vorhandenen `blf_deletion_log`-Ressource
  und der tatsächlichen `PostgresRegisteredObjectStore`-Delegation. Sie zählt den mandantenbezogenen
  offenen Bestand als skalaren `Long`-Wert. `MemoryObjectAndRelationStores.kt` zählt dieselbe gespeicherte
  Menge im Transaktionskontext. Die bestehende älteste Seite von `pendingDeletions` und der bestätigte
  `confirmArchived`-Pfad bleiben die Transportgrundlage. In `ObjectStoreContract`, `ObjectStoreRules`
  und `ObjectStoreIsolation` prüfen PERS-CT-22, PERS-CT-18 und ISO-06 die tatsächlichen Rückstandszahlen:
  leere Menge, mehr Einträge als eine begrenzte Seite, Mandanteneintrag ohne `objectId`, wiederholte
  Aufnahme/Bestätigung, bestätigte Einträge, Geltungsraum, getrennte Mandanten, eigene Transaktionsschreibungen,
  Rollback und `eraseTenant`. Beide regulären Vertragsläufe (`MemoryContracts`,
  `PersistenzVertragsfaelleTest`) halten diese Orakel. Der PG-Einheitsbeleg an `PostgresObjectDeletionLogTest`
  hält zusätzlich die verlustfreie skalare Long-Rückgabe, auch oberhalb des Int-Wertebereichs mit neutralem
  Test-Adapter. Der PG-Produktadapter ermittelt die Anzahl durch eine Aggregatabfrage ohne vollständige
  Listenmaterialisierung. Portsignaturstand, zugehörige Sensorbeschreibung, Matrix und bestehende reguläre
  Integrations- und Closure-Läufe werden nachgezogen.
- Der produktive Rückstandsbeleg am Initialisierungseinstieg von `Basiskomposition`/`IdentityArchiveStartup`
  und am gemeinsamen Archivtransport verwendet diese vollständige Löschzahl und `RecordStore.count` für
  tatsächlich ausstehende Vermerke (`RecordDurableMarkLedger`, `iam_mark_pending`). Der Bestandswert summiert
  nach SPEC-411 Nr. 2 alle maßgeblichen Mandanten einschließlich `DELETED` und tatsächlich gebundene weitere
  Arten der Ablage. Die gültigen Testdaten umfassen mehrere ausstehende Einträge über die begrenzte Seite
  hinaus, die ausstehenden Vermerke und zwei Mandanten. Der reguläre Produkt-/PostgreSQL-Beleg beobachtet
  die vollständige Zahl bei gespeichertem Rückstand nach Restart und nach bestätigter Nachholung sowie
  die geschuldete Fachwirkung und den anschließenden `READY`-Zustand. Die Bestandslesung bleibt von der
  Erreichbarkeit der Ablage unabhängig. Das vollständige `InitializationReport` bindet 522 an diesen vorhandenen
  Bestandswert. Der gesonderte `pendingTenantDeletions`-Bericht zählt Mandantenzustände nach SPEC-301 Nr. 7 c).
- **Mandanteneintrag vor Freigabe:** `ReplaySubjectBinding.applicable` erkennt einen Löschprotokolleintrag ohne
  `objectId` als eigenen Fall nach SPEC-301 Nr. 7. Der Startpfad trennt ihn von der Objekt-Teilnehmerlogik nach
  SPEC-125 g) (1)–(9). Ein anwendbarer Mandanteneintrag benötigt den tatsächlich gebundenen
  Mandantenwiederanwendungsweg.
  Solange dieser aus der zugeordneten Mandantenverwaltung (510) fehlt, erhält die Initialisierung den vorhandenen
  `PORT_NOT_CONFIGURED`-Ausgang für fehlende Wiederanwendungsbindung (`ArchiveRestore`) und keine Freigabe.
  Der reguläre Startfall in `IdentityArchiveStartupTest`/`ReplayStartupPostgresTest` beobachtet diesen Ausgang
  und fehlendes READY bei anwendbarem Mandanteneintrag. Der positive READY-Beleg der gelieferten Objekt- und
  Vermerkwege bleibt vollständig. 510 liefert die ausdrücklich geschuldete Mandantensperrwirkung vor Freigabe
  und den anschließenden Löschlauf, 522 dessen vollständigen Bericht und Lifecycle. Die Startphase betrachtet seine
  Wiederanwendung erst nach der tatsächlichen fachlichen Wirkung als abgeschlossen.

**Zellen zum Anwenden der Vermerke** (SPEC-362 Nr. 6, SPEC-364 Nr. 7, SPEC-411 Nr. 2, SPEC-428 Nr. 8). Die Erwartung
steht vor dem Code; die Mutation läuft je Zelle in einer Wegwerfkopie.

| Zelle | Stand und Eintrag | Erwartung | Testfall | Rote Mutation |
|---|---|---|---|---|
| N-1 | Ausnehmung: `SET`, kein Datensatz, Frist offen oder ohne | `RESTORED`/`bootstrap`, `ACTIVE`, `version` 1, `causes` `OPERATION`+`unknown`, ein `CAUSES_UNKNOWN`, eine Zählung | `AccountExemptionArchiveStartTest` | Übergang `EXEMPTED` |
| N-2 | wie N-1, Frist abgelaufen | dazu `EXPIRED`/`exemption-scheduler` mit `version` 2, Stand `ENDED`, ein `CAUSES_UNKNOWN` | `AccountExemptionArchiveStartTest` | `EXPIRED` unterbleibt; Akteur `bootstrap` |
| N-3 | `SET` mit Vergleichskennung, geltender Datensatz ohne sie, Frist offen | `SUPPLEMENTED`/`bootstrap`, allein Kennung und `version` geändert, kein `CAUSES_UNKNOWN` | `AccountExemptionArchiveStartTest` | `causes` überschrieben; `unknown` gemeldet |
| N-4 | `SET`, geltender Datensatz, Frist abgelaufen | allein `EXPIRED`/`exemption-scheduler`, belegte `causes` und `exemptedBy` bleiben | `AccountExemptionArchiveStartTest` | `causes` durch die der Ablage ersetzt |
| N-5 | `CLEAR`, geltender Datensatz | `END_RESTORED`/`bootstrap`, `causes` `OPERATION`+`unknown`, Begründung entfällt, ein `CAUSES_UNKNOWN` | `AccountExemptionArchiveStartTest` | Übergang `LIFTED` |
| N-6 | jeder andere Fall, auch die zweite Initialisierung | kein Ereignis, Datensatz unverändert | `AccountExemptionArchiveStartTest` | zweites Anwenden schreibt |
| N-7 | gesperrter Mandant, Frist abgelaufen, ohne und mit Datensatz; danach `RESUME` | kein `EXPIRED`, `ACTIVE` mit `until`; nach dem Aufheben endet sie mit `EXPIRED` | `AccountExemptionArchiveStartTest` | Mandantenzustand unbeachtet |
| N-8 | Nutzlast außerhalb der Form, Widerspruch der Vergleichskennung oder der Suchwerte, je Kategorie | `ARCHIVE_CONFIGURATION_INVALID` mit `tenantId` und Kategorie, ohne Wert und ohne Ursache, keine Wirkung | `AccountExemptionArchiveStartTest`, `SourceMarkArchiveReplayTest`, `BasiskompositionTest` | Fehler als `PERSISTENCE_UNAVAILABLE` |
| N-9 | Start ohne Provisionierungsmodul, Ablage führt eine Ausnehmung; danach Start mit Modul | `READY`, Eintrag bleibt, ein `INFO` mit Kategorie ohne Kennung; danach angewandt | `IdentityArchiveStartupTest`, `BasiskompositionTest` | Start bricht ab; Logeintrag je Mandant |
| N-10 | ohne `DurableMarkArchive` | Vermerke werden nicht gelesen, kein Logeintrag, `READY` | `IdentityArchiveStartupTest` | Lesen trotz fehlender Ablage |
| N-11 | Sperrvermerk `SET` mit Verknüpfung | ein `SOURCE_LINK_CHANGE` und ein `CAUSES_UNKNOWN`, gemeinsame `correlationId` | `SourceMarkArchiveReplayTest` | zweites `SOURCE_LINK_CHANGE`; `CAUSES_UNKNOWN` fehlt |
| N-12 | Sperrvermerk `SET` ohne Verknüpfung, Zurückhaltung am Objekt und an `create`, `CLEAR` mit Vermerk | je ein `SOURCE_LINK_CHANGE`, bei `create` am Lauf `runId`, kein `CAUSES_UNKNOWN` | `SourceMarkArchiveReplayTest` | `CAUSES_UNKNOWN` je Eintrag; Bezug `TENANT` |
| N-13 | `CLEAR` ohne Fachdatensatz | allein `ClosedMark`, kein Ereignis | `SourceMarkArchiveReplayTest` | Ereignis bei `CLOSED` |
| N-14 | Mandant A scheitert dauerhaft, B führt mehr als eine Seite | B wird ganz übertragen, A wartet nach eigenem Backoff | `ArchiveTransportTest` | gemeinsamer Backoff |
| N-15 | Löschprotokoll von A scheitert, Vermerke von A nicht | Vermerke werden übertragen; ein Erfolg setzt allein den eigenen Backoff zurück | `ArchiveTransportTest` | Schlüssel ohne Art |
| N-16 | Rückstand der Installation scheitert | verschiebt keinen Mandanten und umgekehrt | `ArchiveRetriesTest` | Installation und Mandant unter einem Schlüssel |
| N-17 | Übergang und Akteur in `INVENTORY_ACTION` | `RESTORED`, `SUPPLEMENTED`, `END_RESTORED` allein `system` und `EXECUTED`; `EXEMPTED`, `LIFTED` nie `system` | `AuditSourceAndTargetChangesTest` | Prüfung entfällt |

Vermerke der Installation führt der Port `DurableMarkArchive` noch nicht (`slice-538`); N-16 prüft allein die Zählung.

**Zellen zur gelieferten Kennung** (SPEC-365 Nr. 3 a), SPEC-319 Nr. 6). Der Worker, der anlegte, hat die Lease verloren,
bevor die Antwort des Ziels eintrifft; das Ziel trägt kein Kennzeichen, der Nachweis ist allein die Kennung.

| Zelle | Zeitpunkt der Antwort | Erwartung | Testfall | Rote Mutation |
|---|---|---|---|---|
| K-1 | nach der Übernahme, vor dem ersten Lesen des zweiten Workers | ein Konto, der zweite Worker endet `VERIFIED` | `GelieferteKennungTest` | Speichern an die `leaseVersion` gebunden |
| K-2 | während des ersten Lesens | wie K-1 | `GelieferteKennungTest` | Nachweis nur bei der Übernahme gelesen |
| K-3 | nach dem Ende des zweiten Auftrags, danach Sicherheitssperre | der Auftrag der Sperre deaktiviert das eigene Konto und endet `VERIFIED` | `GelieferteKennungTest` | wie K-1 |
| K-4 | Active Directory, vor dem ersten Lesen des zweiten Workers | das Paar trägt `activationPending`, die Zielvorgabe nennt es ab dem ersten Lesen des zweiten Workers, das Konto bleibt deaktiviert, `VERIFIED` | `GelieferteKennungTest` | `activationPending` entsteht erst mit `VERIFIED`; Nachweis nicht vor dem ersten Lesen gelesen |
| K-5 | Active Directory, `DISABLED` umgesetzt und verifiziert, dann die späte Antwort | `activationPending` ist beendet und entsteht nicht neu | `GelieferteKennungTest` | Beenden oder Bewahren entfällt |
| K-6 | anderes Ziel | kein `activationPending` am Paar, in der Vorgabe und am `account` | `GelieferteKennungTest` | Zielart unbeachtet |
| K-7 | eine andere Kennung als die gelieferte trägt den Abgleichswert | nicht verwaltet, `SCOPE_VIOLATION` | `GelieferteKennungTest` | jeder Treffer gilt als geliefert |
| K-8 | Bestand ohne die Spalten der gelieferten Kennung und des ausstehenden Aktivierens | Anlagenachweis und Paar unverändert, neue Spalten leer, `activationPending` gilt als falsch; der Katalog gleicht der Neuinstallation | `PostgresRecordMigrationIntegrationTest`, `GelieferteKennungTest` | leere Spalte gilt als ausstehend; Spalte im Hinweg entfällt |

`iam_account_creation` erhält `delivered_id` und ein optionales `marker`, `iam_target_pair` `activation_pending`.

**Zellen zum Löschen des Quellobjekts und zum Fencing** (SPEC-125 e), SPEC-119 Nr. 3, SPEC-319 Nr. 6, SPEC-365 Nr. 3).
Bereinigt heißt: ohne `desired`, `externalId`, `verification.externalId`, `verification.stableId` und Einträge von
`verification.assignments`, `leaseVersion` und `version` um eins erhöht.

| Zelle | Stand und Ereignis | Erwartung | Testfall | Rote Mutation |
|---|---|---|---|---|
| L-1 | Auftrag in `PENDING`, `RETRYABLE`, `RECONCILING`, `QUARANTINED`; Löschung angewandt | `DISCARDED` mit `SOURCE_OBJECT_DELETED`, bereinigt, je ein `PROVISIONING_DECISION` | `AuftragLoeschungTest` | `externalId` bleibt; `leaseVersion` nicht erhöht |
| L-2 | Auftrag in `IN_PROGRESS` | wie L-1, die Lease ist beendet | `AuftragLoeschungTest` | `leaseUntil` bleibt |
| L-3 | Auftrag in `VERIFIED` und `DISCARDED` | bereinigt; Zustand, `causes`, `correlationId`, Codes, `verifiedAt` und `verification.state` bleiben, kein Ereignis | `AuftragLoeschungTest` | frühe Rückkehr; `causes` ersetzt; Nachweis nicht bereinigt |
| L-4 | dieselbe Löschung noch einmal | kein Schreiben, kein Ereignis | `AuftragLoeschungTest` | Bereinigung ohne Vergleich |
| L-5 | Quellobjekt eines anderen Typs als Identität | Aufträge, Paar und `AccountCreation` wie bei der Identität; gleiche Kennung unter anderem Typ bleibt | `AuftragLoeschungTest` | Rückkehr vor dem Entfernen des Paars |
| L-6 | Worker nach der Antwort auf die Anlage angehalten, dann gelöscht, dann fortgesetzt | zweiter Aufruf unterbleibt; kein `VERIFIED`, keine Kennung, kein Paar, kein `account`, keine `AccountCreation`; Suche nach Personendaten ohne Treffer | `AuftragLoeschungTest` | `AccountCreation` oder Paar bleibt beim Löschen stehen |
| L-7 | Restore mit Auftrag im Archivstart | wie L-1, danach `READY`; der zweite Start ändert nichts | `ProvisioningModuleStartTest` | wie L-1 |
| L-8 | PROV-E2E-004, dritter Fall (a) und (b) | K-1 und K-3 | `GelieferteKennungTest` | Speichern an die `leaseVersion` gebunden |
| L-9 | späte Antwort ohne Lease, eine andere gelieferte Kennung ist seit dem Aufruf eingetragen; dieselbe Lage mit Lease | ohne Lease bleibt die eingetragene, mit Lease gilt die neue | `GelieferteKennungTest` | Vergleich entfällt; Vergleich auch mit Lease |
| L-10 | `recordCreation` nach Verlust der Lease | kein Kennzeichen gespeichert, kein anlegender Aufruf | `GelieferteKennungTest` | Prüfung der `leaseVersion` entfällt |
| L-11 | Active Directory, Antwort verloren, Fund über das Kennzeichen; auch wenn der findende Auftrag überholt ist | `activationPending` steht vor dem nächsten schreibenden Aufruf und vor dem Abschluss | `GelieferteKennungTest` | Festhalten entfällt; erst nach der Überholprüfung |
| L-12 | wie L-11, der findende Worker verliert die Lease vor dem Festhalten | kein `activationPending`, kein weiterer Aufruf | `GelieferteKennungTest` | Prüfung der `leaseVersion` entfällt |
| L-13 | regulärer Löschbefehl für eine Identität mit Auftrag | `POLICY_UNAVAILABLE`, Auftrag unverändert | `ProvisioningModuleStartTest` | Abweisung entfällt |
| L-14 | Auftrag wird `VERIFIED` mit `account`; Auftrag endet ohne `account` | der Satz `AccountCreation` entfällt, und eine späte Antwort legt ihn nicht neu an; er bleibt | `EigentumsnachweisTest`, `GelieferteKennungTest` | Entfernen entfällt; die Antwort legt den Satz an |
| L-15 | Bestand mit `desired` als Pflichtspalte | der Hinweg macht die Spalte optional, Werte bleiben | `PostgresRecordMigrationIntegrationTest` | Spalte im Hinweg bleibt Pflicht |
| L-16 | späte Antwort ohne Lease, der Satz trug schon vor dem anlegenden Aufruf eine Kennung und trägt sie noch | die gelieferte ersetzt sie; das eigene Konto bleibt verwaltet | `GelieferteKennungTest` | die beim Aufruf eingetragene nicht gemerkt |
| L-17 | `VERIFIED` an einem anderen Objekt als dem mit der gelieferten Kennung | der Satz `AccountCreation` bleibt | `GelieferteKennungTest` | er entfällt mit jedem verifizierten Objekt |
| L-18 | Active Directory, das eigene Konto erst in der Antwort „besteht schon“ gefunden | `activationPending` steht am Ende des Laufs | `GelieferteKennungTest` | Festhalten entfällt |
| L-19 | schreibender Aufruf am bestehenden Konto, der dauerhaft scheitert | kein Satz `AccountCreation` | `GelieferteKennungTest` | der Satz entsteht vor jedem ersten Aufruf |
| L-20 | Active Directory, Konto zur Kennung des Paars mit dem Kennzeichen des noch vorhandenen Satzes | kein `activationPending` | `GelieferteKennungTest` | Vergleich mit der Kennung des Paars entfällt |
| L-21 | Active Directory, Fund ohne Kennzeichen des Paars | `SCOPE_VIOLATION`, kein `activationPending` | `GelieferteKennungTest` | Kennzeichen nicht verglichen |
| L-22 | gelieferte Kennung, das Objekt trägt eine andere `stableId` als das Paar | `SCOPE_VIOLATION`, kein Schreiben | `GelieferteKennungTest` | `stableId` nicht verglichen |
| L-23 | eigenes Konto nach später Antwort im Ziel umbenannt | das Lesen findet es mit der gelieferten Kennung, kein zweites Konto | `GelieferteKennungTest` | gelieferte Kennung nicht gelesen |
| L-24 | Ausnehmung des Kontos mit der gelieferten Kennung, die Ausnehmung ohne Suchwert des Abgleichswerts | `SCOPE_VIOLATION`, kein Schreiben | `AusnehmungsschutzTest` | gelieferte Kennung nicht geprüft |
| L-25 | Active Directory, Anlage beantwortet, Lesen danach | die Vorgabe nennt `activationPending` | `GelieferteKennungTest` | Nachweis nach der Antwort nicht neu gelesen |
| L-26 | Auftrag endet `VERIFIED` ohne Objekt, der Satz der Anlage ist unbeantwortet | der Satz bleibt | `GelieferteKennungTest` | Entfernen auch ohne Objekt in der Verifikation |

Vor dem ersten anlegenden Aufruf entsteht der Satz `AccountCreation` in der Transaktion von `beforeWrite`, auch ohne
Kennzeichen; die gelieferte Kennung ergänzt ihn und legt keinen an.

Vermerke der Ablage und Auftragsherkunft (SPEC-125 e) (2) und g) (9), SPEC-362 Nr. 5 und Nr. 6 b) und c), SPEC-364
Nr. 5 und Nr. 7 f), SPEC-365 Nr. 3 a)). Die Kategorien sind `SOURCE_BLOCK`, `SOURCE_HOLDBACK` und `ACCOUNT_EXEMPTION`;
„ungültig“ heißt `ARCHIVE_CONFIGURATION_INVALID` mit Mandant und Kategorie, ohne Wert, ohne Änderung.

| Zelle | Stand | Erwartung | Fall | Mutation |
|---|---|---|---|---|
| M-1 | offener Auftrag mit Handelnder A und `correlationId` X, regulär durch B mit Y gelöscht | `causes` tragen A und B samt beiden Ursprüngen, der Satz X, das Ereignis Y | `AuftragLoeschungTest` | `causes` ersetzt; `correlationId` im Satz überschrieben |
| M-2 | wie M-1, über das Löschprotokoll | A samt Ursprung bleibt, dazu Herkunft der Löschung und `unknown`; Satz X, Ereignis Y | `AuftragLoeschungTest`, `ProvisioningModuleStartTest` | wie M-1 |
| M-3 | A legt an, ein früherer Worker trägt verspätet eine andere Kennung ein, die Lease von A läuft ab, `leaseVersion` gleich | die Kennung von A steht im Satz | `GelieferteKennungTest` | Ablauf mitgeprüft |
| M-4 | wie M-3, vor der Antwort übernimmt B | die andere Kennung bleibt, das weitere Ergebnis von A entfällt | `GelieferteKennungTest` | `leaseVersion` nicht geprüft |
| M-5 | `CLEAR` aus der Ablage, je Kategorie ohne und mit Datensatz | ein `ClosedMark` mit dem `recordedAt` des Eintrags, nichts in `iam_mark_pending`; `close` ohne Wirkung, wenn er besteht | `RecordDurableMarkLedgerTest`, `SourceMarkArchiveReplayTest`, `AccountExemptionArchiveStartTest` | `record` statt `close` |
| M-6 | Ende durch Frist beim Anwenden | genau ein `CLEAR` ausstehend, ein `ClosedMark` | `AccountExemptionArchiveStartTest` | `close` statt `record` |
| M-7 | `SET` außerhalb der Form, je Kategorie: mit `ClosedMark`; ohne | ohne Wirkung, der Start gelingt; ungültig | `SourceMarkArchiveReplayTest`, `AccountExemptionArchiveStartTest` | Nutzlast vor `closed` gelesen; ungültige immer übergangen |
| M-8 | `CLEAR` mit Nutzlast, je Kategorie: ohne Vermerk; mit bestehendem; dazu ein gültiges `SET` derselben `markId` | ungültig; kein `ClosedMark`, kein Ereignis, der Vermerk bleibt | `SourceMarkArchiveReplayTest`, `AccountExemptionArchiveStartTest` | Nutzlast am `CLEAR` nicht geprüft; `ClosedMark` davor geschrieben |
| M-9 | Suchwert je Feld (`mac`, `correlationMac`, `accountMac`, `matchMac`): 43 kanonische Zeichen; Hex, 42 Zeichen, Füllzeichen, letztes Zeichen mit Restbits | angenommen; ungültig | `MacTextTest`, `SourceMarkArchiveReplayTest`, `AccountExemptionArchiveStartTest` | allein nicht leer geprüft; allein die Länge |
| M-10 | berechneter Suchwert der Ausnehmungsprüfung | gleicht dem gespeicherten in Base64url ohne Füllzeichen | `AusnehmungsschutzTest` | Hex statt Base64url |
| M-11 | Eintrag, dessen `markId` keine kanonische UUID ist, je Kategorie: `SET`; `CLEAR` | ungültig, kein Abschluss | `SourceMarkArchiveReplayTest`, `AccountExemptionArchiveStartTest` | Schreibweise nicht geprüft, je Prüfung einzeln |
| W-1 | geltende Ausnehmung; je ein `SET` mit anderem `targetId`, `keyId`, `accountMac`, `matchMac`, `until`, anderer Vergleichskennung; `matchMac` bzw. `until` allein auf einer Seite | je ungültig | `AccountExemptionArchiveStartTest` | je Angabe der Vergleich entfernt; Widerspruch immer übergangen |
| W-2 | wie W-1, die Frist des Datensatzes ist abgelaufen | ungültig, kein `EXPIRED` | `AccountExemptionArchiveStartTest` | Ablauf vor dem Vergleich |
| W-3 | Ausnehmung unter einem Schlüssel, der nicht mehr aktiv ist, und ihr `SET` | ohne Wirkung; `keyId` und Suchwerte bleiben | vorhanden: `AccountExemptionArchiveStartTest` „eine fehlende Vergleichskennung ergänzt der Vermerk und eine vorhandene bleibt“; das Anwenden kennt keinen Port der Schlüssel | `keyId` gegen einen anderen als den gespeicherten Wert verglichen |
| W-4 | bisherige Ausnehmung beendet, neue desselben Kontos mit anderer Frist und eigener `exemptionId` | allein die neue gilt | `AccountExemptionArchiveStartTest` | gleiches Konto unter anderer Kennung gilt als Widerspruch |
| W-5 | beendete Ausnehmung, mit und ohne `ClosedMark`; `SET` mit anderer Frist, anderen Suchwerten, anderer Vergleichskennung | ohne Wirkung, kein Ereignis | `AccountExemptionArchiveStartTest` | Vergleich vor `closed` bzw. vor `ENDED` |
| W-6 | Datensatz weicht allein in `externalId`, Begründung, `exemptedBy`, `causes`, `version` ab | ohne Wirkung | vorhanden: `AccountExemptionArchiveStartTest` „eine fehlende Vergleichskennung ergänzt der Vermerk und eine vorhandene bleibt“, `version` 2 im zweiten Anwenden | je Angabe mitverglichen |
| P-1 | `SET` mit einer Frist mit 999 ns Rest, zweimal angewandt | `RESTORED` mit gekürzter Frist, danach ohne Wirkung und Fehler | `AccountExemptionArchiveStartTest` | nicht gekürzt; gerundet |
| Q-1 | `SET` zur vorhandenen Sperre oder Zurückhaltung mit anderer `keyId` | kein Widerspruch, vorhandene `keyId` und Suchwert bleiben | vorhanden: `RecordSourceMarksTest` „Ein Suchwert unter anderem Schlüssel widerspricht dem vorhandenen Vermerk nicht“ | Suchwert auch bei anderem Schlüssel verglichen |
| Q-2 | Sperre: gleicher Schlüssel mit anderem Suchwert, andere `sourceId`, andere `identityId` | ungültig | vorhanden: `RecordSourceMarksTest` „Ein widersprechender Vermerk wird abgewiesen“; Fehlercode in `SourceMarkArchiveReplayTest` | je Angabe der Vergleich entfernt |
| Q-3 | Zurückhaltung: anderes `objectId`, anderer `name`, andere `sourceId`; gleicher Schlüssel mit anderem Suchwert | ungültig | `RecordSourceMarksTest`; der Suchwert vorhanden wie Q-2 | je Angabe der Vergleich entfernt |
| Q-4 | `SET` mit anderer `runId` und anderem Zeitpunkt; andere Personen | ohne Widerspruch, der vorhandene Wert bleibt; Personen vereinigt | `RecordSourceMarksTest`; die Personen vorhanden: „Zurückhaltung vereint begünstigte Personen und endet dauerhaft“ | `runId` verglichen; Zeitpunkt verglichen |
| Q-5 | Sperre zu einer Verknüpfung mit anderer `linkId`, `keyId` und anderem Suchwert | die Verknüpfung entfällt ohne Fehler | `RecordSourceMarksTest` | Verknüpfung nach `linkId` gesucht |

Nachweise am Start und am Transport, dazu die Vermerke auf PostgreSQL (SPEC-301 Nr. 7, SPEC-362, SPEC-364, SPEC-411):

| Zelle | Stand und Ereignis | Erwartung | Testfall | Rote Mutation |
|---|---|---|---|---|
| S-1 | drei ausstehende Löschungen, eine in einem Mandanten `DELETED`; Start | `pendingArchiveEntries` 3 | `BasiskompositionTest` | Anzahl immer null |
| S-2 | Ablage scheitert dauerhaft, Rückstand 300 s bzw. 301 s alt | kein Logeintrag; einer, `WARN`, ohne Kennung und Mandant | `ArchiveTransportTest` | Rückstand nie gemeldet |
| S-3 | zwei Instanzen senden denselben Eintrag zugleich | ein Eintrag in der Ablage, Rückstand 0 | `ArchiveTransportTest` | Ausbuchen ohne Wirkung |
| S-4 | Löschprotokolleintrag ohne `objectId`; Start | `PORT_NOT_CONFIGURED` mit `ArchiveRestore`, Bestand unverändert | `BasiskompositionTest` | Eintrag übergangen |
| S-5 | PostgreSQL: Zielobjekt mit aktivem und vorgemerktem Zugriff archiviert gelöscht | `assignmentRevision` beider Identitäten gestiegen | `ArchivwiederanwendungPostgresTest` | Erhöhung beim vorgemerkten entfällt |
| S-6 | PostgreSQL: `SET` zu `ACCOUNT_EXEMPTION` mit Vergleichskennung, ohne sie, allein mit Kennung, Frist mit Nanosekunden, Frist abgelaufen; zweiter Start | vier `ACTIVE`, eine `ENDED`; Vergleichskennung allein beim ersten, kein Handelnder, Urheber `unknown`; ein `CLEAR` in der Ablage, Rückstand 0; danach unverändert | `ReplayStartupPostgresTest` | fehlende Vergleichskennung ersetzt |
| S-7 | PostgreSQL: `SET` zu `SOURCE_HOLDBACK`; zweiter Start | Datensatz vollständig, ein Ereignis; danach unverändert | `ArchivwiederanwendungPostgresTest` | Personen ohne Vergleich neu geschrieben |
| S-8 | PostgreSQL: `CLEAR` zu bestehendem `SOURCE_BLOCK`; zweiter Start mit weiter archiviertem `SET` | Vermerk entfernt und geschlossen, bleibt es; der andere Mandant behält seinen | `ArchivwiederanwendungPostgresTest` | Datensatz bleibt beim `CLEAR` |
| S-9 | Aufbau ohne Typregister, Mandant vorhanden, Schema ohne bzw. mit `blf_deletion_log`; Start | Start gelingt; mit Löschprotokoll endet er mit einer Ausnahme, nie mit null | `BasiskompositionTest`, `PostgresObjectStoreTest` | Prüfung auf die Tabelle entfällt |

Welche nicht umgesetzten Operationen des Bestandsspeichers der Slice erreicht: `countPendingDeletions` bei jedem Start
mit Mandant und `pendingDeletions` bei jeder Übergabe (S-9). `confirmArchived` folgt allein auf einen gelesenen Eintrag,
den es dort nicht gibt. `recordDeletion` folgt auf eine archivierte Löschung zu einem vorhandenen Objekt; der Start
endet dann mit `PERSISTENCE_UNAVAILABLE`, die Transaktion rollt zurück. Mit Typregister sind alle vier umgesetzt. Ohne
Ablage gibt die Komposition mit dem Identity-Modul nicht frei; Übergabe und Wiederanwendung laufen nicht.

Das Kürzen in `exempt` gehört zum Slice, der `exempt` baut.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `PrincipalIdentityDurchstichTest` „vorhandene archivierte Löschung hält den Start bis zur Wiederanwendung geschlossen“ | `PrincipalIdentityDurchstichTest` „vorhandene archivierte Löschung wirkt vor der Freigabe genau einmal“ | `IdentityArchiveStartupTest` „Vorhandene Löschung hält den Start bis zur Wiederanwendung geschlossen“ |
| `FehlerwegeKontoTest` „ein permissions-Text, der kein JSON-Array aus Texten ist, bricht die Zuweisung, nichts wird abgeschnitten“ | `FehlerwegeKontoTest` „permissions, das keine Liste von Texten ist, bricht die Zuweisung, nichts wird abgeschnitten“ | `LegacyRoleObjectStoreTest` „Ein Spaltentext ohne JSON-Array aus Texten bleibt ein Text“ |
| `IdentityArchiveStartupTest` „Jede Vermerkkategorie eines gesperrten Mandanten hält die Freigabe geschlossen“ | `IdentityArchiveStartupTest` „Jede Vermerkkategorie eines gesperrten Mandanten wird vor der Freigabe angewandt“ | `IdentityArchiveStartupTest` „Vermerke ohne ihr Modul melden je Kategorie einmal und halten den Start nicht an“ |
| `RevocationsTest` „die Zielvorgabe übernimmt Subjekt, Klasse, Abgleichsmerkmal und Kennung, und TargetObject hat sieben Felder“ | `RevocationsTest` „die Zielvorgabe übernimmt Subjekt, Klasse, Abgleichsmerkmal und Kennung, und TargetObject hat acht Felder“ | Ziel hält alles |
| `FehlerwegeKontoTest` „ein überholter Lauf speichert höchstens einen Nachweis ohne Objekt, der nächste Lauf legt das Objekt mit ihm an“ | `FehlerwegeKontoTest` „ein überholter Lauf speichert keinen Nachweis, der nächste Lauf legt das Objekt mit eigenem an“ | `GelieferteKennungTest` „L-10 nach Verlust der Lease speichert recordCreation kein Kennzeichen und es folgt keine Anlage“ |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der bestehende PostgreSQL-Archivadapter und der lokale Lösch-Cleanup
sind verfügbar. Die Bindung der Identity-Pflichtports aus Slice 301 und die echte Zuweisungsschranke aus
Slice 300 stehen für den gemeinsamen Restore-Durchstich bereit.
[slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md) und
[slice-061](../done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md) liegen in `done/`. Mit 061
stehen der gemeinsame tatsächliche Herkunftsträger, die verpflichtenden Store-Verträge und der eingerichtete
Altbestand zur Verfügung. 315 übernimmt die Schreibpfade des gemeinsamen Port- und Fachbestands nach 061.
Die in §1 und §2 zugeordneten vollständigen W4-Lieferpunkte und regulären Abnahmepfade sind vor Anspruch
gemeinsam geprüft. 566 und 561 folgen diesem Teil in der neuen Baufolge.

**Rückführungen**

- `in-progress` → `next`: Ein für das W4-Profil notwendiger fachlicher Teilnehmer benötigt einen eigenen Träger.
  Bei einem Schnitt übernimmt der Teil mit der produktiven Wiederanwendung auch den Nachweis aus §2, dass
  die Initialisierung mit offenem Löschprotokolleintrag erst nach dessen Anwendung `READY` erreicht.
- `in-progress` → `open`: Die aktive Archivbindung oder der produktive Löschpfad fehlt.

## 5. Closure-Trigger

Der produktive Pfad und sein PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. Die §2-Läufe einschließlich beider serieller E2E
und vollständiger Stempel sind belegt. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Aufruf könnte einen teilweise wiederhergestellten Stand sehen. **Ausgang:** entfallen, Beleg in §7.
- Ein fremder oder unbehandelter Archivbestand könnte unbemerkt übersprungen werden. **Ausgang:** entfallen, Beleg in
  §7.
- Eine Zurückhaltung derselben Angabe unter anderer Kennung (`SPEC-362` Nr. 6 f)) weist der eindeutige Index beim
  Anwenden ab, und der Start scheitert. Heute nicht erreichbar, weil kein Hauptcode eine Zurückhaltung anlegt.
  **Ausgang:** weiter offen, Träger
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).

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

**Läufe an der Closure** (letzter Merge von `main` ist `ca06922a5`; E2E nach `SPEC-542` Anm. 10 Nr. 7,
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)):

| Lauf | Commit | Exit | Ergebnis und Dauer |
|---|---|---|---|
| `make contract-test`, `make integration-test` | `40efad430` | 0, 0 | 597 Fälle; 5 Einheiten |
| `make test`, `make spec-abdeckung` | `2a17d26b1` | 0, 0 | 0 Befunde der Form; Matrix in `b6fc369f0` |
| `make gates` mit `make stempel-check` | `b6fc369f0` | 0 | keine Integrations- oder Generator-Einheit ohne gültigen Stempel |
| `make e2e-embedded`, erster Lauf | `b51e9506b` | 2 | 30 von 169 Fällen rot, 535 s |
| `make e2e-embedded` | `b6fc369f0` | 0 | 213 Fälle, 659 s |
| `make keycloak-e2e-embedded` | `b6fc369f0` | 0 | 14 Fälle und 1 Fall über den ganzen Weg, 194 s |

Nach `40efad430` änderten sich zwei Testklassen im Quellsatz `durchstich`, der Plan, die Matrix und Stempel. Nach
`b6fc369f0` ändern sich allein Dokumente, darunter `.claude/agents/planner.md`.

- **Was hat funktioniert:** Löschprotokoll und Vermerke haben am Start einen gemeinsamen Weg, je Mandant und in fester
  Reihenfolge. Die Zellen mit roter Mutation in §3 machten Abweichungen vor dem Review sichtbar. Die
  [Verifikation](../../../reviews/2026-12-22-slice-315-verifikation.md) fand keinen Fehler im Verhalten.
  Die [Nachschau D](../../../reviews/2026-12-22-slice-315-code-nachschau-d.md) schließt V-1 und V-3 bis V-6; V-2
  schließen die in §1 genannten Trägerpläne.
- **Was ging anders als geplant:** Die Vergleichsform der Ausnehmungen verlangte
  [ADR-0157](../../adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md), der Löschumfang das Lastenheft 0.114.0;
  beides entstand während des Slice. Die Verifikation hielt den Merge auf: Der zugesagte Nachweis der Ausnehmungen auf
  PostgreSQL fehlte (V-1), und die DoD-Zeile zu
  [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) sagte den ganzen Wortlaut zu
  (V-2). Die Zeile gilt seither allein für die erneut angewendete Löschung, §1 nennt die Träger der übrigen Teile.
- **Fehler erst an der Closure:** Der erste E2E-Lauf war rot, nachdem Review, Verifikation und `make gates` durch
  waren; bis dahin waren die geänderten Durchstichfälle nur übersetzt. Ein Fehler lag im Hauptcode: Der Aufbau ohne
  Typregister startete mit einem Mandanten nicht mehr, weil der Bestandsspeicher den Archivrückstand nicht lesen konnte
  (behoben in `0761eb242`, Zelle S-9 in `make test`). Die übrigen lagen in Testaufbauten: Identitäten ohne Datensatz
  des Lebenszyklus, eine Probe ohne die neue Momentmetrik und ein Fall, der einen Rollback aus dem Start mitzählte
  (`40efad430`). Der Hauptcodefehler war in `make test` prüfbar, es fehlte die Zelle. Der letzte entsteht erst, wenn
  mehrere Testklassen dieselbe Ablage benutzen. Auf Vorgabe des Operators fahren
  [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md),
  [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) und
  [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md)
  `make e2e-embedded` einmal zusätzlich vor dem Review, wenn sie Start oder Verdrahtung ändern.
- **Steering-Loop-Eintrag:** Geschärfte Regel. „Tragende Stelle ohne Fall“ kehrte in den Code-Reviews (F-3 zum
  Transport, N-1, NC-1) und in der Verifikation (V-4 bis V-6) wieder, obwohl §3 Zellen mit roter Mutation führte. Die
  Lücken der Verifikation lagen bei Sätzen aus DoD und Nachweisweg, zu denen §3 keine Zelle hatte: Transport, Start,
  Nachweis auf PostgreSQL. Mutiert wird, was eine Zelle hat. Die vorhandene Regel zur Satztabelle galt nur für
  Test-Slices; sie gilt jetzt auch für Bau-Slices: §3 führt vor `next → in-progress` je Satz der DoD eine Zelle mit
  Teststufe und roter Mutation. Laufende Pläne und Pläne in `next/` werden nicht umgebaut; die Tabelle entsteht beim
  nächsten Übergang nach `in-progress/`.
  liegt in: `.claude/agents/planner.md §In diesem Repo` · seit slice-315
- **Grenze der Matrix:** Die [Abdeckungsmatrix](../../../developer/spec-abdeckung.md) kennt keine Teile einer Position.
  Mit dem Tag aus diesem Slice fällt
  [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) aus „Ohne Nachweis“, obwohl
  allein die erneut angewendete Löschung aus a) belegt ist. Was offen ist, sagt die Tabelle in §1, nicht die Matrix.
- **Beobachtungs-Register:**
  [Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-315.md),
  [DoD sagt Ungebautes zu](../observations/BEO-ALL/dod-sagt-ungebautes-zu/evidence/slice-315.md),
  [benannter Nachweis ohne Träger](../observations/BEO-ALL/benannt-statt-gebaut-ohne-traeger/evidence/slice-315.md),
  [Durchstichfall mit altem
  Zustand](../observations/BEO-ALL/durchstich-fall-ausserhalb-des-schnitts-lehrt-alten-zustand/evidence/slice-315.md),
  [Verhalten erst im ganzen Weg](../observations/BEO-ALL/verhalten-erst-im-ganzen-weg/evidence/slice-315.md),
  [Dauer der Durchstiche](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-315.md).
- **Folge-Slices:** Die Träger der übrigen Teile von
  [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) stehen in der Tabelle in §1.
  Neu angelegt sind davon
  [slice-578](../open/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md) (Restore-Angabe) und
  [slice-580](../open/slice-580-wiederherstellung-der-datenhaltung-messen.md) (RPO, RTO und Restore-Test). Das
  Angleichen von `principalKey` an Base64url trägt
  [slice-579](../open/slice-579-textform-des-suchschluessels-der-principals-angleichen.md), den Aufruf der
  Auftragsbereinigung aus der produktiven Löschung
  [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md).
  Dazu [slice-577](../open/slice-577-zuordnungen-der-auftraege-als-stellen-der-abbildungsversion-fuehren.md),
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md), auch für Identitäten ohne
  Datensatz des Lebenszyklus, und
  [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) für ND-1 und ND-3 der
  Nachschau D. ND-1 heißt: Der in §3 nach S-9 beschriebene Ausgang `PERSISTENCE_UNAVAILABLE` hat noch keinen Fall.
  Die Slices zu den Lastenheften 0.115.0 bis 0.117.0 sind nicht angelegt; der Planner legt sie an, wenn die zugehörige
  Spezifikation auf `main` liegt.
- **Risiken aus §6:**
  1. Aufruf sieht teilweise wiederhergestellten Stand: *entfallen*. Die Freigabe folgt erst auf die
     vollständige Anwendung, ein Fehler verhindert sie. Belege: `BasiskompositionTest` „Ein archivierter Löscheintrag
     wirkt vor der Freigabe genau einmal“ und „Ein Fehler der Wiederanwendung verhindert den Start …“, auf PostgreSQL
     `PrincipalIdentityDurchstichTest` „vorhandene archivierte Löschung wirkt vor der Freigabe genau einmal“.
  2. Fremder oder unbehandelter Archivbestand unbemerkt übersprungen: *entfallen*. Ein Löscheintrag ohne
     anwendbaren Weg bricht den Start ab (S-4). Vermerke eines nicht gebundenen Moduls halten den Start nicht an,
     werden aber je Kategorie gemeldet (`SPEC-362` Nr. 6 d)): `IdentityArchiveStartupTest` „Vermerke ohne ihr
     Modul melden je Kategorie einmal und halten den Start nicht an“.
  3. Zurückhaltung derselben Angabe unter anderer Kennung: *weiter offen*, Träger
     [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md)
     (Zellen Q-7 bis Q-10). Kein Hauptcode legt heute eine Zurückhaltung an.
- **Paarungen:** Die Closure von `wave-004-kern` prüft sie und setzt den Haken.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die regulären Initialisierungs- und Durchstichfälle prüfen Anwendung, Fachwirkung und Freigabe.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
