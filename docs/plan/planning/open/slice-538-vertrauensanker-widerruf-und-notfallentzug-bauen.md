# Slice slice-538: Vertrauensanker, Widerruf und Notfallentzug bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) a) bis h),
Happy, Boundary, Negative · aus Lastenheft 0.107.0 (Antrag „Reichweite des Notfallentzugs“): h) Reichweite je Mandant
und Notfallentzug des Betreibers in mehreren Mandanten, „Happy Path (Reichweite)“, „Boundary (Reichweite)“, „Negative
(Reichweite)“, aus Lastenheft 0.107.1 „Negative (Reichweite des Betreibers)“, dazu
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a)
(Übergabe des Betreibers) und
[LH-FA-23](../../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e)
(Mandantengrenze) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g)
(Audit-Integrität und Privilegientrennung für die Vertrauenskonfiguration, ohne getrennte Freigabe des Notfallentzugs) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) und j),
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und g) (Notfallentzug neben der
Schutzoperation) ·
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
(Bestätigung bei der Initialisierung mit Restore-Angabe) ·
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) (Regelpaket-Anker
sind keine Vertrauensanker) · [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) ·
[LH-QA-03](../../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) ·
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) (mit der Folge-ADR aus
[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md)),
[ADR-0118](../../adr/0118-pruefung-der-nachweisprofile-mit-der-kryptographie-des-jdk.md)

**Berührte Spec-Stellen:** `SPEC-554` (Eintrag, zwei Herkünfte, `TrustConfigurationPort`, Rotation, Tabellen) ·
`SPEC-555` Nr. 2 bis Nr. 6 (Ebenen, `TrustBlock`, `trustRevision`, Ereignis `blf.trust.status-changed`, Neubewertung
langlebiger Verbindungen) · `SPEC-556` (Notfallentzug des Security Officers und des Betreibers) · `SPEC-557` (Ablage und
Bestätigung nach Restore, Nr. 2 a) Audit der Übernahme) · `SPEC-558` · `SPEC-569`, `SPEC-572` · `SPEC-573`
(`TCF-SC-01` bis `TCF-SC-11`, `EMR-SC-01` bis `EMR-SC-11`) · `SPEC-549` Nr. 1 (Umsetzung von `TrustStatePort` samt
`recordAssertion`) · `SPEC-553` Nr. 1 c) und c') (Replay-Schutz in der Datenhaltung und seine Bereinigung) · `SPEC-091`
Nr. 6, `SPEC-480` Nr. 1 d)
(OIDC-Aussteller als Einträge) · `SPEC-383` · `SPEC-348` Nr. 1 · `SPEC-382` Nr. 5 h) (allein der Notfallentzug) ·
`SPEC-300` Nr. 3 f) · `SPEC-123` · `SPEC-352` Nr. 6 · `SPEC-362` · `SPEC-411` Nr. 1, Nr. 2 a), Nr. 4 bis Nr. 9 (Tabelle
`blf_archive_installation_mark`, `DMA-CT-04`) · `SPEC-428` · `SPEC-446` Nr. 5 ·
`SPEC-129` · `SEC-122`, `SEC-124` bis `SEC-126`, `SEC-129` · `E2E-061`, `E2E-062` · `ARC-116`, `ARC-117`. Die
Spezifikation legt alles fest,
was dieser Slice baut; er ändert sie nicht.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — Schnitt nach Lieferwert,
nicht nach Schichten; jeder Slice ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin des
Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des Ausschlusses stehen in **eben diesem Abschnitt** des
Baseline-Regelwerks, zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Vertrauensanker, Aussteller, Vertrauensdomänen und zugelassene Profile sind versioniert, autorisiert und
auditiert verwaltet; Widerruf und Rotation wirken nach Profil, der Security Officer entzieht kompromittierte Schlüssel
per Notfallentzug auch bei nicht auswertbarer Policy, und nach einem Restore mit Restore-Angabe bestätigt die
Initialisierung Vertrauens- und Sperrstände aus der Ablage, bevor ein betroffener Nachweis angenommen wird, nach
`SPEC-554` bis `SPEC-557`.

**Herkunft:** Lastenheft 0.103.0 und 0.105.1, angenommener Antrag [CR — Providerneutrale kryptografische
Identitätsnachweise](../../cr/CR-kryptografische-identitaetsnachweise.md); dritter Slice nach
[slice-536](slice-536-verifizierte-nachweismerkmale-in-sicherheitskontext-und-policy-fuehren.md) und
[slice-537](slice-537-nachweisprofile-x509-mtls-und-spiffe-bauen.md). Die Nachschau des Annahme-Reviews vom 2026-12-17
ließ M1 teilweise offen: die Reichweite eines Notfallentzugs über die Mandanten des Security Officers hinaus. Der
Operator hat sie am 2026-12-17 entschieden; Lastenheft 0.107.0 trägt sie (angenommener Antrag [CR — Reichweite des
Notfallentzugs](../../cr/CR-reichweite-des-notfallentzugs.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Schutzoperation ([LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung)
  k)) und die Sperre externer Freigaben
  ([LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) f)) —
  [slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md); Notfallentzug und
  Schutzoperation stehen nach Lastenheft 0.105.1 nebeneinander, mit je eigener Autorisierung.
- Übergabe von Änderungen des Vertrauensstatus als Sicherheitsereignisse an die dynamische Policy
  ([LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) d)) —
  [slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md), der die Signale übernimmt;
  dieser Slice erzeugt das Ereignis.
- Prüfregeln der Profile und die Statusabfrage mit CRL und OCSP (`SPEC-555` Nr. 1) —
  [slice-537](slice-537-nachweisprofile-x509-mtls-und-spiffe-bauen.md) und
  [slice-511](slice-511-providerneutrale-authentisierung-bauen.md).
- Einschränkungsprotokoll und Schutzoperation in `SPEC-382` Nr. 5 h) und `SPEC-348` Nr. 1 —
  [slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md) und
  [slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md).
- Ein Notfallentzug an einem Eintrag eines Mandanten ohne Identitätsverwaltung — Bestand nach `SPEC-556` Nr. 2 a'):
  Der Wortlaut von [LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h)
  verlangt die Bedingung nach [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
  j); der Mandant entzieht dann mit einer neuen Fassung. Dieser Slice baut
  `EMR-SC-10` als Abweisung, keinen Ersatzweg.
- Zielwerte für Statusalter, Uhrtoleranz und Rotationsfenster — setzt nach
  [LH-QA-42](../../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) eine Änderung des Lastenhefts.

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als einer mit vier erfundenen; die vier
Klassen sind ein Suchraster, keine Ausfüll-Liste. Suchreihenfolge: Was übernimmt ein **Folge-Slice** (mit Kennung — und
die Kennung muss den Punkt auch annehmen)? Was bleibt als **Bestand** bewusst stehen (mit Begründung)? Was wäre ein
**anderer Vorgang**? Welche **Schicht** rührt der Slice nicht an?

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt: Wer später etwas mitnimmt, das hier
ausgeschlossen war, hat den Plan **geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr
heißt: der Slice ist zu groß und gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Vertrauenskonfiguration, Sperren und Rotation:** Einträge der Installation mit Freigabesignatur und der
      Mandanten über `TrustConfigurationPort` (`SPEC-554`), `TrustStatePort` in `blf-security`, `TrustBlock`,
      `trustRevision` und Ereignis (`SPEC-555` Nr. 2 bis Nr. 5), Ende langlebiger Verbindungen nach Sperre
      ([LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) g), `SPEC-555`
      Nr. 6, mit der Prüfung jedes Kontexts mit `proof` am Driving Port), Freigabe der Konfiguration der Installation
      nach `SPEC-554` Nr. 2 a) samt ausstehender Freigabe, Replay-Schutz über Instanzen (`SPEC-553` Nr. 1 c)), Tabellen
      nach `SPEC-446` Nr. 5, Bereinigung festgehaltener Assertionen nach `SPEC-553` Nr. 1 c'); Fälle in `make test`,
      `TCF-SC-01` bis `TCF-SC-11` im Testkit, `SEC-122`, `SEC-126`, `SEC-129`.
- [ ] **Notfallentzug und Bestätigung nach dem Restore** nach `SPEC-556` und `SPEC-557`: Notfallentzug durch den
      Security Officer, auch bei nicht
      auswertbarer Policy, Reichweite allein im Mandanten des Security Officers, Eingang des Betreibers für einen
      Notfallentzug in mehreren Mandanten mit Audit in jedem betroffenen Mandanten, Fälle „Happy Path (Reichweite)“,
      „Boundary (Reichweite)“, „Negative (Reichweite)“ und „Negative (Reichweite des Betreibers)“ zu
      [LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h), Ablage der
      Stände vor der Transaktion mit `archivedAt` der Sperre, Tabelle `blf_archive_installation_mark` im Adapter
      `blf-archive-postgresql` samt Schemadatei, `list` ohne Mandant und `DMA-CT-04` (`SPEC-411` Nr. 1, Nr. 2 a),
      Nr. 4 bis Nr. 9), Bestätigung bei der Initialisierung mit Audit jeder Übernahme (`SPEC-557` Nr. 2 a)); Gegenprobe
      nach
      [LH-QA-42](../../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) c): ein nach dem Restore
      wieder angenommener entfernter Anker lässt den Nachweis fehlschlagen; `EMR-SC-01` bis `EMR-SC-11`, `SEC-124`,
      `SEC-125`, `E2E-061` und `E2E-062`.
- [ ] **Bestehende OIDC-Konfigurationen auf die Freigabe umgestellt** (`SPEC-554` Nr. 2 a), `SPEC-480` Nr. 1 d)): Jede
      Konfiguration der Installation mit `oidc.issuers` führt `version`, `createdBy` und `approval`, und die Allowlist
      der Installation führt den Freigabeschlüssel mit `principal` ungleich `createdBy` — in der Referenzanwendung, in
      den Testkonfigurationen der OIDC-Fälle, in `make keycloak-e2e-embedded`, soweit er den OIDC-Adapter bindet, und in
      der Anwender- und Betriebsdokumentation (`docs/user/komposition.md` §Konfiguration des OIDC-Adapters, die
      Betreiberanleitung der Referenzanwendung); die Schlüssel der Tests entstehen im Testprozess (`SPEC-573` Nr. 1).
      Die OIDC-Regressionstests nach
      [LH-QA-42](../../../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) e) laufen mit freigegebener
      Konfiguration unverändert grün, und ohne Freigabe nimmt der Adapter kein Token an (`TCF-SC-10`). Liegt
      [slice-511](slice-511-providerneutrale-authentisierung-bauen.md) beim Start dieses Slice noch nicht in `done/`,
      gilt der Punkt für die Konfigurationen, die bis dahin bestehen, und §7 nennt den Rest mit seinem Träger.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor dem ersten Code-Commit die Matrix und jeden Satz der zitierten Kriterien
      und der berührten Stellen der Spezifikation mit Fall, Probe mit Träger oder Ausnahme mit Grund.
- [ ] Mutationen auf committetem Stand in einer Wegwerfkopie: Bestätigung nach dem Restore entfernt, Notfallentzug über
      die Policy statt an ihr vorbei, Änderung durch die zu prüfende Quelle zugelassen, Sperre nach der Datenhaltung
      statt zuerst in die Ablage geschrieben, Sperre der Installation je Mandant statt ohne Mandant abgelegt,
      Vier-Augen-Vergleich über den Principal statt die Person, Prüfung des Kontexts am Driving Port übersprungen,
      `recordAssertion` je Instanz im Speicher, Übernahme aus der Ablage ohne Audit-Ereignis, Eintrag ohne Mandant in
      `blf_archive_mark` statt `blf_archive_installation_mark`, `purge` entfernt Einträge der Installation, Bereinigung
      vor `expiresAt`; je mit dem Fall, der rot wird, in §3.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5); `make
      spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main`
      in den Zweig.
- [ ] Signaturstand der Ports nachgezogen, wenn `blf-api` oder `open-iam-api` sich ändern
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); `SPEC-554` bis `SPEC-557`
      haben vor dem Code ein Spec-Review nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md);
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area? — diese Liste liefert die
**Pfad-Kandidaten** für §8, nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine Aussagen-Berührung steht
hier gar nicht.

Reihenfolge: Spec-Review der berührten Festlegungen, dann Matrix und Satztabelle hier, dann Code.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/` | neu / update | `TrustConfigurationPort`, `EmergencyRevocationPort`, `OperatorEmergencyRevocationPort`, `TrustBlock` (`SPEC-554`, `SPEC-556`) |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Archives.kt` | update | Kategorien `TRUST_CONFIGURATION` und `TRUST_BLOCK` (`SPEC-362`, `SPEC-557`) |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `blf/core/blf-security/` | update | Verwaltung, Widerruf, Notfallentzug |
| `blf/adapters/driving/blf-security-proof/` und `blf/adapters/driving/blf-security-oidc/` | update | Konfiguration der Installation mit Freigabe, Abfrage über `TrustStatePort` |
| `blf/adapters/driven/blf-archive-postgresql/` | update | Ablage der Vertrauens- und Sperrstände: Tabelle `blf_archive_installation_mark`, `list` und Anweisungen ohne `tenant_id`, `purge` ohne Wirkung auf sie, Prüfung der drei Tabellen bei der Initialisierung (`SPEC-411` Nr. 4 bis Nr. 9) |
| `blf/adapters/driven/blf-archive-postgresql/src/main/resources/META-INF/open-iam/archive/open-iam-archive.yaml` | update | dritte Tabelle; `version` bleibt `1.0.0` (`SPEC-411` Nr. 4 a)) |
| `referenzanwendung/` und die Testkonfigurationen der OIDC-Fälle | update | Konfiguration der Installation mit Freigabe und Allowlist (OIDC-Umstellung) |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ArchivePostgresFixture.kt` | update | legt `blf_archive_installation_mark` und ihre Rechte an |
| `docs/user/komposition.md`, `docs/user/betrieb-restore.md`, `docs/referenzanwendung/` | update | Freigabe der OIDC-Konfiguration, Umstellung einer bestehenden Ablage, Grenze des Notfallentzugs ohne Identitätsverwaltung |
| `blf/adapters/driven/blf-persistence-postgresql/` | update | Tabellen der Vertrauenskonfiguration, Sperren und Notfallentzüge |
| `blf/testing/blf-testing/` | update | Vertragsfälle |
| Testdateien der berührten Module | neu / update | Kriterien in **Bezug** |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Anker | aktiv · im Überlappungsfenster · entfernt · per Notfallentzug entzogen |
| Sperre | keine · `TENANT` · `INSTALLATION` (auch für einen später angelegten Mandanten) · Ablage nicht erreichbar (ausstehend) |
| Kontext | jünger als die Grenze der Neubewertung · älter · nach einer Sperre |
| Freigabe der Installation | gültig · ausstehend vor der Übernahme der Allowlist · ungültig · Schlüssel ohne `principal` |
| Zeit | innerhalb · auf der Uhrtoleranz · darüber |
| Initialisierung | mit Restore-Angabe und lesbarer Ablage · ohne lesbare Ablage · ohne Restore-Angabe · Eintrag der Ablage ohne Commit in der Datenhaltung (Übernahme mit Audit) |
| Ablage-Tabelle | Eintrag eines Mandanten · Eintrag der Installation ohne Mandant · bestehende Ablage ohne `blf_archive_installation_mark` |
| Assertion festgehalten | vor `expiresAt` · danach (bereinigt beim nächsten Aufruf bzw. bei der Initialisierung) |
| Policy | auswertbar · nicht auswertbar (Notfallentzug läuft) |
| Auslöser | Security Officer des Mandanten · ohne Systemrolle · Mandant außerhalb (`EMERGENCY_SCOPE_EXCEEDED`) · Betreiber der Installation |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die [Welle](../wave-016-fachdomaenenunabhaengiges-blf.md) ist eröffnet,
[wave-004-kern](../wave-004-kern.md) liegt in `done/` (mit vollständigen Closure-Belegen), und
[slice-537](slice-537-nachweisprofile-x509-mtls-und-spiffe-bauen.md) liegt in
`done/`, ebenso
[slice-578](../in-progress/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md) (Restore-Angabe), und
die Folge-ADR
[ADR-0121](../../adr/0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md)
zu
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) aus
[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md) steht auf
`Accepted`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Liefer-Punkte überschreiten zusammen den Umfang eines
  Slice; dann trägt ein eigener Slice die Verwaltung nach `SPEC-554`, und dieser behält Sperren, Notfallentzug und
  Restore.
- `in-progress` → `open` (blockiert): Eine Festlegung braucht eine Zusage, die das Lastenheft nicht trägt; ein Antrag
  nach [MR-006](../../../../harness/conventions/MR-006-change-requests-im-repository.md) liegt unter
  `docs/plan/cr/` und ist nicht angenommen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln — zwei
beobachtbare Kriterien **und** ein Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz verankert
Spec-Review, Code-Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst —
**jedes** Risiko bekommt genau **einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang dasteht.

- Frage an den Operator zur Reichweite des Notfallentzugs über die Mandanten des Security Officers hinaus: *entfallen*.
  Entschieden am 2026-12-17 und ab Lastenheft 0.107.0 in
  [LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h): allein im
  Mandanten des Security Officers; in mehreren Mandanten allein durch den Betreiber der Installation.
- Die Bestätigung nach dem Restore verlängert die Initialisierung; das Recovery Time Objective von
  [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) b) gilt unverändert.

- `BEO-ALL/freigabeweg-an-der-ausnahme-vorbei` (ein Beleg): Die Satztabelle und regulären Notfall-/Restore-Fälle
  halten die normierten Ausgänge, Autorisierung, Reichweite und die ausdrücklich geregelte Ausnahme vollständig.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register (vorhandene
`BEO-<KUERZEL>/<slug>` **zitieren** statt neu formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das Feld `liegt in` steht **nur**, wenn mit
diesem Slice wirklich etwas verkörpert wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt diese Sektion die Zeile `Gegenstand:` mit
Kennung oder Grund und jedes Risiko aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer übernimmt).

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Sub-Area-Modus-Begründung — dort
die **zwei vorgelagerten Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und Slice-Typ) und die **vier
Pflichtkriterien** (Konventionen-Dichte · Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen in **jedem** Slice-Plan — sie hängen
weder am Modus noch am Slice-Typ. Bedingt ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice berührt die
Module `blf-api` und `blf-security`, die Driving Adapter der Profile, die Persistenz und die Ablage.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am 2026-12-17
gesichtet. Treffer: `BEO-ALL/freigabeweg-an-der-ausnahme-vorbei` — der Notfallentzug ist eine Ausnahme von der Frage an
die Policy, die Matrix führt den Auslöser ohne Systemrolle;
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (verkörpert) — die Festlegungen stehen vor dem Code. Beim
Start
erneut zu sichten.

Alle berührten Sub-Areas GF.
