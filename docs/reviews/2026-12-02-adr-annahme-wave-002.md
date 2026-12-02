# Entscheidungsvorlage: ADR-Annahme für die Eröffnung von `wave-002-ports`

**Review-Art:** Durchsicht der ADRs im Trigger von `wave-002-ports` in getrenntem Kontext (Subagent auf w1, der
keine der ADRs geschrieben hat); Entscheidungsvorlage für den Operator, keine Annahme.

Stand: `main` @ `18eff96`, 2026-12-02. Nur gelesen, im Repo nichts geändert.

**Grundlage:**

- Trigger der Zeile `wave-002-ports` in `docs/plan/planning/in-progress/roadmap.md` (Tabelle „Nächste Wellen“)
- Drift-Log derselben Datei
- ADR-Dateien und Index `docs/plan/adr/README.md`
- Reviews unter `docs/reviews/` und in den drei `archive.zip` unter `docs/plan/planning/done/`, entpackt zum Lesen
- `spec/`, Carveouts `CO-002` bis `CO-008`, offene Slices, grob der Code
- Maßstab: Baseline `v7.0.0` · `regelwerk/modul-04-adrs.md` und AGENTS.md §3.5: nach `Accepted` unveränderlich, jeder
  spätere Mangel braucht eine Folge-ADR

## 1. Zusammenfassung

**Umfang: 36 ADRs, alle `Proposed`.** Kopf-Feld und Index stimmen überein. Der Trigger von `wave-002-ports` nennt 36
ADRs. Ich habe das Drift-Log gegen den Trigger abgeglichen: Jede ADR, deren Annahme dort auf den Start von wave-002
verlegt wurde, steht schon in der Liste.

- **2026-11-28:** „ADRs, die Ports entscheiden“, ergibt die Liste von Commit `e4e61bd`.
- **2026-11-29:** 0003, 0009, 0045, 0029 und 0030 kamen dazu. [ADR-0008](../plan/adr/0008-generischer-framework-kern.md)
  ging an wave-001 und ist Accepted.

[ADR-0021](../plan/adr/0021-workflow-engine.md) Nr. 5 und
[ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 7 sind Teil der ADRs 0021 und 0060.
[ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) gehört nicht dazu.

| Empfehlung | Zahl | ADRs |
|---|---|---|
| **annehmen** | 10 | 0010, 0017, 0047, 0048, 0049, 0052, 0053, 0056, 0058, 0062 |
| **annehmen mit Nachzug**, nur Form (Trigger, Datum, `Schärft:`-Kante) | 4 | 0003, 0016, 0050, 0060 |
| **annehmen mit Nachzug**, mit Pflichtpunkt (Text widerspricht Spec, Lastenheft oder einer anderen ADR, behauptet eine Prüfung, die es nicht gibt, oder nimmt eine Bedrohung ohne Trigger hin) | 20 | 0002, 0005, 0006, 0007, 0009, 0018, 0021, 0022, 0023, 0026, 0027, 0030, 0040, 0043, 0044, 0045, 0046, 0051, 0054, 0059 |
| **ändern** | 2 | 0029 (offenes HIGH NS5-H-1, `slice-030` ändert den Mechanismus), 0055 (bekannt falscher Satz in Nr. 5, U-1, `slice-022`) |

**Kein Paket ist ohne Vorarbeit ganz annehmbar.** Jedes Paket enthält mindestens eine ADR mit Nachzug. Ohne Vorarbeit
annehmbar sind die zehn ADRs der ersten Zeile, als Teilpakete:

- Persistenz: 0010, 0052
- IAM-Module: 0047
- Governance: 0048, 0053
- Sicherheit: 0062
- Adapter: 0058
- Sonstiges: 0017, 0056
- Kern: 0049

Keine dieser zehn stützt sich tragend auf eine ADR, die noch geändert werden muss (Abschnitt 4). Mit nur
Form-Nachzug wäre danach das Paket Sonstiges als Ganzes vorn: Dort fehlt allein der Satz in 0007 (Pflicht).

**Voraussetzung nach Hausbrauch:** Die bisherigen Annahmen tragen den Vermerk „Accepted nach Durchsicht in getrenntem
Kontext ohne HIGH und Freigabe des Operators“ ([ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md), Commit
`33a96bc`). Eine eigene ADR-Durchsicht mit Report
unter `docs/reviews/` gab es nur für [ADR-0021](../plan/adr/0021-workflow-engine.md) Nr. 5 und
[ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 7. Die übrigen 34 ADRs (und die anderen Teile
von
0021 und 0060) kommen nur in Spec- und Slice-Reviews vor, oft als „nicht gelesen“ oder „durchsucht“. Diese Vorlage ist
kein Review-Report der Reviewer-Rolle. Ob sie die Durchsicht ersetzt, entscheidet der Operator.

## 2. Wie geprüft wurde

Für alle 36 ADRs habe ich selbst und maschinell geprüft:

- **Abschnitte:** Kontext, Entscheidung, Verglichene Alternativen, Konsequenzen, Fitness Function,
  Re-Evaluierungs-Trigger und Geschichte sind vorhanden.
- **Alternativen:** je mindestens drei Optionen mit Pro und Contra.
- **`Schärft:`:** Alle Kennungen lösen in Spezifikation bzw. Sicht auf.
- **Decken-Regel:** Die Spec-Dateien nennen keine ADR.
- **Verweise:** keine Abwärtsverweise. Ausnahme sind die Review-Verweise in 0021 und 0060, und die tragen den Vermerk
  „verfällt“.

Bei dieser Prüfung gab es **keinen Befund**. Die Spalte „Form“ unten nennt deshalb nur Mängel, die darüber hinausgehen.

Den Inhalt haben sieben Prüfläufe in getrenntem Kontext geprüft, je ADR mit denselben Fragen:

- Form im Einzelnen
- Befunde in Reviews und ihr Stand
- Stichprobe der Kernaussagen gegen die Spec
- Carveouts und offene Slices
- Abhängigkeiten zwischen ADRs

Die tragenden Aussagen dieser Läufe habe ich am Text nachgeprüft: 0002/`access_offer`, 0005/`E2E-015`,
0006/`SPEC-026`, 0007 gegen 0021 Nr. 2, 0018 Nr. 27, 0021/`ARCH-NEG-20` und N-9, 0022 Make-Target, 0029/NS5-H-1,
0030 Z. 189–191, 0043/0044 `POL-CT-19`, 0044 Nr. 1, 0050/`ARC-025`, 0051 Kernsatz, 0054 Z. 135, 0059 Nr. 4,
[ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) zu `ARCH-NEG-11`/`-19`/`-20` und der Code von
`AssignmentGate`. Einzelaussagen, die ich nicht selbst gesehen
habe, stehen als „laut Prüflauf“ da; was auch der Prüflauf offenließ, steht als „ungeprüft“.

**Spalte „Form“:** ✓ = über die Pflichtabschnitte hinaus kein wesentlicher Mangel; sonst der Mangel in Kurzform.
**Spalte „offene Befunde“:** Befunde aus Reviews, die die ADR selbst treffen und nicht geschlossen sind.

## 3. Pakete

### 3.1 Kern (Modell, Regeln, Prozesse, Katalog)

| ADR | Titel | Form | offene Befunde | Empfehlung |
|---|---|---|---|---|
| 0002 | Code-first-Objektmodell | Fitness Function behauptet Prüfung „Logik“ (`ARCH-NEG-12`), die kein Gate macht | slice-012-folgelauf F2-X-4 INFO (`access_offer` fehlt) | mit Nachzug (P) |
| 0003 | Deklarative Ausdruckssprache | Trigger nur für die Positivliste; fünf Teilentscheidungen ohne Trigger; Geschichte/Datum | keine | mit Nachzug (F) |
| 0009 | Zentraler Business Logic Catalog | Fitness Function: `ARCH-NEG-07` unter `make architecture-check`, läuft nicht | keine | mit Nachzug (P) |
| 0046 | Auslösende Personen über Verarbeitungsschritte und Befehle von Prozessen | `ARCH-NEG-19` läuft nicht; Nr. 6, Nr. 7 ohne Trigger; Datum | slice-013-folgelauf F2-I-1 INFO (Grenze eigene Policy) | mit Nachzug (P) |
| 0049 | Verträge des Kerns für mitwirkende Module, ruhende Beziehungen, Organisation und Dienstidentitäten | ✓ | keine gegen die ADR (slice-014 I-1 ist eine Spec-Lücke; ob Nr. 4 Zugriffe aus Angeboten mit meint: ungeprüft) | **annehmen** |
| 0050 | Regelpakete: zwei Unterschriften, Bindung, Reihenfolge der Stände und Audit der Installation | `ARC-025` fehlt in `Schärft:`; Nr. 3, Nr. 5 ohne Trigger | slice-012 L-2 LOW trifft die Sicht, nicht die ADR | mit Nachzug (F) |

**Nachzüge:**

- **0002** (P):
  - „genau `identity`, `role`, `account` und `access_offer`“ übernehmen. Die ADR nennt nur drei Typen (Z. 106, 114,
    138); `spec/specification.md:17451-17452` führt vier als geschlossene Menge.
  - Z. 69 und die Fitness-Function-Zeile Z. 155 auf das tatsächlich Geprüfte einschränken: Allowlist und Sperrliste. Den
    Teil Logik von `ARCH-NEG-12` prüft nach [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md)
    (`0069:372-374`) kein Gate; er gehört als Review oder Soll ausgewiesen.
- **0003** (F): je Teilentscheidung einen Trigger oder „permanent“: JSON-Baum, fehlende Werte, Entzug ohne Validierung,
  Zurückschreiben ohne Validierung, keine berechneten Attribute in Validierungen. Kopf-Datum und Geschichte angleichen.
- **0009** (P): Die Zeile `ARCH-NEG-07` der Fitness Function (Z. 129) als Review oder Soll führen. Die eigene Konsequenz
  Z. 109-111 („nur zum Teil automatisierbar“) passt schon dazu. Optional einen Trigger für die Teilentscheidung zum
  Audit (Z. 69-73).
- **0046** (P):
  - In der Bedrohungszeile Z. 200 („bleiben abgewiesen“) die Grenze nennen: Mit eigener Policy entfällt die
    Rechteprüfung (`spec/specification.md:3604`,
    [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md):98).
  - `ARCH-NEG-19` als Soll oder Review führen.
  - Trigger für Nr. 6 und Nr. 7 ergänzen.
  - Optional die Lücke aus `slice-061` als Grenze nennen: Urheber gelesener Objekte und anderer Auslöser fehlen.
- **0050** (F): `ARC-025` „Rule Package Approval Boundary“ in `Schärft:` aufnehmen. Die ADR entscheidet deren Inhalt;
  ohne die Kante zieht niemand die abweichende Sicht nach (slice-012 L-2: Sicht sagt „verschiedene Personen“, die ADR
  „verschiedene Schlüssel und Principals“). Optional einen Trigger für Nr. 5.

### 3.2 Persistenz und Outbox

| ADR | Titel | Form | offene Befunde | Empfehlung |
|---|---|---|---|---|
| 0006 | Transaktionale Outbox | Zweite Entscheidung (Inhalt der Ereignisse) ohne Trigger und Fitness Function; verweist für Aufträge auf 0060 statt 0010 | keine | mit Nachzug (P) |
| 0010 | Transaktionaler Betrieb mit lokaler Auftragsverarbeitung | ✓ (`SPEC-489` im Text, nicht in `Schärft:`; optional) | slice-040 F-8 INFO betrifft Code, durch CO-004/slice-053 getragen | **annehmen** |
| 0022 | Mandantenfähigkeit: gemeinsame Tabellen mit Mandantenkennung | Fitness Function nennt falsches Target; Nr. 2 ohne Trigger | slice-013-folgelauf F2-I-2 INFO (Grenze nur unter Konsequenzen) | mit Nachzug (P) |
| 0052 | Ablage außerhalb der Datenhaltung, Reihenfolge des Restores und Betreiber-Eingänge | ✓ (Nr. 7 ohne Trigger, geringfügig) | keine | **annehmen** |
| 0060 | Kern-Ports: der Anwendungsfall führt die Transaktion | `SPEC-531` fehlt in `Schärft:`; Nr. 6 ohne Trigger | keine (Nr. 7: F-4, F-5, F-8 und N-1 bis N-3 geschlossen, cd0d277) | mit Nachzug (F) |

**Nachzüge:**

- **0006** (P): Z. 56-58 („Recalculation-Aufträge werden in einer lokalen Transaktion … committet“) gilt so nur ohne
  Messaging-Adapter. `SPEC-026` (`spec/specification.md:679-681`) und
  [ADR-0010](../plan/adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) sagen: Mit Adapter legt der
  Calculation-Consumer die Aufträge aus den Ereignissen an. Dazu den Satz auf „ohne Messaging-Adapter“ einschränken,
  [ADR-0010](../plan/adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) nennen (Z. 76-79) und einen
  Trigger für den Inhalt der Ereignisse ergänzen.
- **0022** (P): Die Port-Contract-Fixtures laufen nach Spec über `make contract-test`. Z. 212 nennt
  `make conformance-check`, das ist die Parität der Kompositionen (`SPEC-036`). Dazu einen Trigger für Nr. 2 (Bindung
  an Authentisierung und Aussteller), etwa ein roter Lauf von `SEC-74`, `SEC-80`, `ISO-08` oder `ISO-09`.
- **0060** (F): `SPEC-531` in `Schärft:` aufnehmen. Nr. 7 verweist Name und Menge des Ports dorthin, und keine ADR
  schärft `SPEC-531`. Einen Trigger für Nr. 6 (`BackgroundWorkPort`) ergänzen.
  - Zu CO-003 und CO-004: Das sind Abweichungen des Codes von den Signaturen der Spec, kein Hinweis gegen die
    Entscheidung. Der Durchstich stützt Nr. 2; laut Prüflauf gibt es kein `java.sql` in `iam/`.

### 3.3 IAM-Module

| ADR | Titel | Form | offene Befunde | Empfehlung |
|---|---|---|---|---|
| 0016 | Identity Provider und Provisioning Connector Integration | Nr. 6, Nr. 8 ohne Trigger; Datum | keine an der ADR | mit Nachzug (F) |
| 0018 | Provisionierungsziele: gemeinsamer Connector-Vertrag und Zielfamilien | Nr. 27 widerspricht Spec und [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md); SuccessFactors fehlt; Werkzeugverweis auf abgelösten Teil von 0014; mehrere Nr. ohne Trigger; Geschichte | keine an der ADR | mit Nachzug (P) |
| 0026 | Lebenszyklus der Identität, Gründe und Löschfrist | Zweck-Satz Nr. 2 weicht vom Lastenheft ab; Nr. 3, Nr. 8 ohne Trigger | keine | mit Nachzug (P) |
| 0047 | Zieländerungen mit zweiter Person und Neuableitung | ✓ ([ADR-0040](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md) fehlt im `Bezug:`, optional) | keine | **annehmen** |
| 0051 | Führende Quellen und Bestandsaufnahme: Port, CSV-Adapter und Übernahme in zwei Phasen | Titel und Kernsatz sagen *ein* Adapter, Nr. 1 sagt *zwei*; Nr. 5, Nr. 6 ohne Trigger | keine | mit Nachzug (P) |

**Nachzüge:**

- **0016** (F): Trigger oder „permanent“ für Nr. 6 (Zuschnitt der Artefakte, BOM) und Nr. 8 (Testinstanz, Proxy,
  testeigener Issuer). Kopf-Datum und Geschichte angleichen. Mit
  [ADR-0048](../plan/adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md) zusammen annehmen, die Nr. 1
  trägt.
- **0018** (P):
  - Nr. 27 (Z. 444, „Der Port liegt in der Anwendungsschicht“) auf „deklariert in `open-iam-api`, umgesetzt in
    `open-iam-provisioning`“ fassen, wie `spec/specification.md:11120` (`TargetReferencePort … Driving Port,
    open-iam-api`) und [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) Nr. 1.
  - SAP SuccessFactors als Ziel nennen. Kontext Z. 111 und Z. 139 zählen die Familien ohne es;
    [`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung) f) führt es.
  - Werkzeugverweis [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) →
    [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) (Z. 283-284, Z. 812).
  - Sammeltrigger für Nr. 8, 9, 11, 12, 22, 27, 28, 30 und 31 (laut Prüflauf ohne eigenen Trigger).
  - Geschichte um die Nachträge vom 30.11. (Nr. 20–31) ergänzen.
- **0026** (P): Z. 110-111 hängt den Zweck „damit zwischen Sperre und Austritt kein Konto aktiv wird“ an die
  Reaktivierung. Im Lastenheft (`lastenheft.md:2554-2556`) begründet er den direkten Wechsel `SECURITY_HOLD`→`LEFT`.
  Dazu Trigger für Nr. 3 (Mitwirkung in der Transaktion) und Nr. 8 über den Restore-Fall hinaus.
- **0051** (P): Titel, Kernsatz (Z. 72-73), Option A (Z. 117), positive Konsequenz (Z. 143) und erster Trigger (Z. 174)
  auf „CSV und SAP SuccessFactors“ umstellen. Nr. 1 und
  [`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) sagen schon „genau
  zwei Adapter“. Der Trigger „ein
  weiterer ausgelieferter Adapter“ ist damit schon eingetreten.

### 3.4 Governance (Rollen, Anfragen, Funktionstrennung, Autorisierung)

| ADR | Titel | Form | offene Befunde | Empfehlung |
|---|---|---|---|---|
| 0040 | Governance: Rollenkatalog, Zugriffsanfragen, Funktionstrennung und Rezertifizierung | Fitness Function nennt abgelöste Prüftechnik von [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md); hingenommene Folgen des `AllowlistPort` und Zeitsteuerung ohne Trigger | slice-014 M-10 MEDIUM (Ausnahme der Funktionstrennung nicht widerrufbar), „für den Bau“, blockiert die ADR nicht | mit Nachzug (P) |
| 0043 | Eigene Autorisierung im Framework mit ausgelieferter Policy | Fitness Function `POL-CT-01` bis `-18` (Spec führt `-19`); Nr. 4 und hingenommene Folge der Freigeberschlüssel ohne Trigger | keine | mit Nachzug (P) |
| 0044 | Vertrag des Policy-Ports | `POL-CT-19` fehlt; Wortlaut Nr. 1 gegen `SPEC-382` Nr. 1 b); Nr. 4, Nr. 8 ohne Trigger | keine (H-8 geschlossen) | mit Nachzug (P) |
| 0045 | Änderungen zu eigenen Gunsten: Vergleich vorher und nachher, Serialisierung über den Rechtezähler | drei hingenommene Folgen nur unter Konsequenzen, ohne Trigger | keine | mit Nachzug (P) |
| 0048 | Zuordnung der Principals im Framework mit zweiter Person und Startzustand | ✓ | keine | **annehmen** |
| 0053 | Genehmigungsstufen und Vertretung | ✓ (Nebenfolgen von Nr. 3 ohne Trigger, geringfügig) | keine | **annehmen** |
| 0054 | Zugriffsangebote auf einzelne Objekte und Bestellkatalog | Hinnahme der Offenlegung über den Bestellkatalog ohne Zeile und Trigger; Aussage gilt nur mit ausgelieferter Policy | keine | mit Nachzug (P) |
| 0059 | Sammelanfrage als gemeinsam eingereichte Einzelanfragen | Nr. 4 „nur Zuweisungen“ widerspricht in naheliegender Lesart dem Lastenheft | keine | mit Nachzug (P) |

**Nachzüge:**

- **0040** (P): In Zeile 1 der Fitness Function (Z. 488)
  [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md)/a-check als Werkzeug nennen und angeben, welche
  der
  drei Regeln a-check prüft. „Keine Kante access→governance“ und „keine Workflow-/Connector-Bibliothek“ hält
  `.a-check.yml:296-297`. „Nur `open-iam-access` schreibt Rollen und Zuweisungen“ hält keine Regel (laut Prüflauf).
  Dazu ein Trigger für die hingenommenen Folgen des `AllowlistPort` (Z. 449-453) und für die Zeitsteuerung.
- **0043** (P): `POL-CT-01` bis `-19` (Z. 116). Trigger für Nr. 4 („ohne Modell verweigert“) und für die hingenommene
  Folge zur Liste der Freigeberschlüssel (Z. 102).
- **0044** (P):
  - `POL-CT-01` bis `-19` (Z. 149). `POL-CT-19` prüft genau `proposedProtected` aus Nr. 8.
  - Nr. 1 (Z. 63-64, „eine Ausnahme … gilt als Scheitern“) auf „Ausnahme des Adapters“ fassen und den Abbruch bei
    einem Fehler der Laufzeit nennen. `SPEC-382` Nr. 1 b) ist seit `dcffb58`/`1f6cf10` präziser.
  - Trigger für Nr. 4 und Nr. 8.
- **0045** (P): Für die drei hingenommenen Folgen (Z. 105-109) Tabellenzeilen mit Trigger ergänzen. Modul 4
  §Bedrohung verlangt das für „akzeptiert“:
  - zwei Principals einer Person,
  - vom Ziel abgeleitete Rechte,
  - Freigebende begünstigen sich selbst.
  - Hinweis: Der Trigger „Serialisierung verfehlt
    [`LH-QA-06`](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)“ liegt nach dem Messbericht
    von `slice-001` nahe;
    entscheiden soll `slice-049`. Nimmt der Operator die ADR davor an, kann gleich danach eine Folge-ADR fällig werden.
- **0054** (P): Eine Zeile „Offenlegung über den Bestellkatalog“ unter den hingenommenen Bedrohungen, mit Trigger
  (`THR-054`, Grenze `ARC-110`); `slice-008` stützt sich auf diese Hinnahme. In Z. 104 und Z. 135 „bei der
  ausgelieferten Policy“ einfügen. Mit eigener Policy entfällt die Rechteprüfung (`SPEC-386`,
  [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md):98); das ist
  dieselbe Klasse wie 0046.
- **0059** (P): Nr. 4 (Z. 47, „Eine Identität, nur Zuweisungen“) auf „nur Anfragen der Art Zuweisung (keine Entzüge),
  auf Rollen und Zugriffe“ fassen. [`LH-FA-39`](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) n)
  verlangt Rollen *und* Zugriffe auf einzelne Objekte, `SPEC-436` Nr. 2
  lässt `offerId` zu.

### 3.5 Sicherheit und Kryptografie

| ADR | Titel | Form | offene Befunde | Empfehlung |
|---|---|---|---|---|
| 0023 | Audit-Aufbewahrung und Manipulationserkennung | Belege und „Annahme zum Prüfen“ veraltet; THR-003-Restfälle ohne Zeile und Trigger; Nr. 10 ohne Trigger; Fitness-Regel AuditLog/AuditChainStore steht nicht in `.a-check.yml` | keine (H-1 bis H-3 geschlossen; slice-013 I-1 INFO gilt weiter) | mit Nachzug (P) |
| 0027 | Pseudonymisierung im Framework | `ARCH-NEG-11` läuft nicht; Alternative F begründet mit abgelöstem Modulgraph-Gate (0014); Nr. 6, 9, 10 ohne Trigger | keine | mit Nachzug (P) |
| 0029 | Zulassung von RS256 trotz TR-02102-1 | Trigger decken den Mechanismus „fail-closed bis erfasst“ nicht | **slice-013-nachschau-5 NS5-H-1 HIGH** (Audit eines neuen Mandanten bei mehreren Prozessen), an `slice-030` übergeben; NS5-L-1 LOW (Wortlaut Z. 62) | **ändern** |
| 0030 | PKCS#1 v1.5 in Zertifikatsketten trotz TR-02102-2 und einstellbare Zertifikatsanforderungen | Z. 189-191 widerspricht [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) und `SPEC-497` | F2-L-2 LOW trifft nur die Spec | mit Nachzug (P) |
| 0062 | Zugangsdaten allein über den Port SecretProvider | ✓ | keine (carveouts-nachtrag F-18 geschlossen: CO-007 hängt an [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md) Nr. 9; spec-verbindungsquelle F-4 trifft nur die Spec) | **annehmen** |

**Nachzüge und Änderungen:**

- **0023** (P):
  - Den Abschnitt Belege (Z. 244-247) und die „Annahme zum Prüfen“ (Z. 177: 100–500 Appends/s) auf den Messstand
    bringen. Laut slice-043-nachschau F-2 sind es rund 880–960/s; die Berichte liegen in `belege/0023/`.
  - Die THR-003-Restfälle als Zeile mit Trigger: `lastKnownSequence`, Betreiber mit Datenhaltung und Schlüssel.
  - Trigger für Nr. 10.
  - Die Fitness-Zeile Z. 218 nennt eine Regel unter `make architecture-check`, die es nicht gibt; sie gehört als Soll
    gekennzeichnet.
- **0027** (P):
  - `ARCH-NEG-11` (Z. 333) als Soll oder Review führen;
    [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) (`0069:372-374`) sagt ausdrücklich, dass er
    nicht
    geprüft wird.
  - Alternative F (Z. 252) auf [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) umstellen.
  - Nr. 8 sagt „jede Abweisung“ wird auditiert (Z. 189-191). Die Ausnahmen von `SPEC-238` Nr. 3 e)
    (`spec/specification.md:16786-16788`) zulassen: ohne Wirkung vor dem Datenzugriff, Ausfall der Datenhaltung.
- **0029** (ändern): Vor der Annahme NS5-H-1 entscheiden. Bei mehreren Prozessen mit verschiedener Mindestlänge
  entfernt die Initialisierung des Prozesses ohne Abweichung den Eintrag der Installation; ein danach angelegter
  Mandant fehlt im Audit. Der Bericht steht im Archiv `wave-009-spec-review`, `2026-11-30-slice-013-nachschau-5.md:54`;
  dort ist er als „Merge-blockierend: ja“ markiert. `slice-030` bevorzugt einen anderen Mechanismus: Annahme erst,
  wenn das Audit des Mandanten das Ereignis trägt. Das ändert Z. 62-66. Zwei Wege:
  - `slice-030` vor der Annahme ziehen, oder
  - die Lücke als hingenommene Folge mit Trigger aufnehmen.
  
  Dabei NS5-L-1 nachziehen: „ohne erfasste Abweichung“ hat eine zweite Lesart, die jeden Aussteller sperrte.
- **0030** (P): Z. 189-191 („Für die Schlüssellänge der Zugriffstokens selbst gibt es keine Einstellung
  ([ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md))“)
  widerspricht [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) (je Aussteller 2048–4096 Bit),
  `SPEC-497` und dem eigenen Text Z. 116-118. Wird [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md)
  geändert, die Verweise mitprüfen.

### 3.6 Adapter, Messaging, Workflow

| ADR | Titel | Form | offene Befunde | Empfehlung |
|---|---|---|---|---|
| 0005 | OpenTelemetry Collector | Nachweis auf falschem Prüffall (`E2E-009` statt `E2E-015`); `ARC-058` fehlt in `Schärft:`; Port ohne Trigger | keine (in keinem Review erwähnt) | mit Nachzug (P) |
| 0021 | Workflow-Engine | Fitness-Zeile 2 stützt das Importverbot für `ProcessStepPort` auf `ARCH-NEG-20` (läuft nicht) | ergaenzung F-9 INFO (offen, N-5); slice-012-nachschau N-9 LOW (Ausnahme „außer dem Worker“ ohne Nutzer, laut Prüflauf) | mit Nachzug (P) |
| 0055 | Messaging-Port ohne Produktvorgabe mit Adaptern für Kafka und NATS | Nr. 5 bis Nr. 7 ohne Trigger | **slice-012-nachschau-3 U-1 MEDIUM**: Satz Z. 78-80 trifft nach einem Restore nicht zu; getragen von `slice-022`, ungelöst | **ändern** |
| 0058 | Dauerhaftigkeit versandter Ereignisse im Messaging-Broker | ✓ | keine (I-2 an `slice-007` übergeben) | **annehmen** |

**Nachzüge und Änderungen:**

- **0005** (P): `E2E-015` in Folgepflicht (Z. 103-105), Fitness Function (Z. 113) und Trigger (Z. 117) aufnehmen.
  `E2E-015` (`spec/specification.md:7837`) prüft Collector, Trace-Kontext und Payload-Scanner. `E2E-009` (`:7831`)
  prüft nur „Audit vollständig, keine Secrets“. Dazu `ARC-058` (Observability-Port) in `Schärft:` und ein Trigger für
  den Port.
- **0021** (P):
  - Die Fitness-Zeile Z. 202 wie bei Nr. 5 a) als akzeptiertes Negativ mit Trigger kennzeichnen. `ARCH-NEG-20` gehört
    nicht zu den neunzehn Beispielen von [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4;
    ein zwanzigstes bräuchte eine Folge-ADR zu [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md).
  - Die Ausnahme „außer dem Worker in `blf-process`“ (Z. 88, Z. 202) nach N-9 prüfen und bereinigen.
  - Nr. 5 ist durchgesehen; F-1 bis F-8 sind geschlossen.
- **0055** (ändern): Den Satz in Nr. 5 (Z. 78-80, „der Prozess schreibt nichts fest, während andere noch im Prozess
  zustellen dürfen“) nach U-1 berichtigen. Zwei Wege:
  - die Reihenfolge von Anwenden der Ablage und Broker-Merkmal vor der Annahme entscheiden (`slice-022`), oder
  - den Fall als hingenommene Folge mit Trigger aufnehmen.
  
  Zusätzlich bewusst entscheiden: `slice-019` (Rückweg, den Nr. 5 ausschließt) und `slice-020` (eigener Verbraucher,
  Option D verworfen) erzwängen nach der Annahme je eine Folge-ADR. Trigger für Nr. 5 bis Nr. 7.
- 0058 hängt allein an [ADR-0055](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md) Nr. 3, nicht an Nr. 5, und
  lässt sich vor 0055 annehmen.

### 3.7 Sonstiges (Betriebsform, Produktzuschnitt, Initialisierung)

| ADR | Titel | Form | offene Befunde | Empfehlung |
|---|---|---|---|---|
| 0007 | Deploymentunabhängiges Framework | Z. 85-86 widerspricht [ADR-0021](../plan/adr/0021-workflow-engine.md) Nr. 2; kein Trigger für „keine Komposition“; Datum | keine | mit Nachzug (P) |
| 0017 | Open IAM als Library-First IAM-/IGA-Framework | ✓ (Datum) | keine | **annehmen** |
| 0056 | Ausdrückliche Initialisierung und Integrationen für Anwendungsframeworks | ✓ (Nr. 3, Nr. 5 ohne Trigger, geringfügig) | keine | **annehmen** (ob `slice-022` Nr. 2 berührt: ungeprüft) |

**Nachzug:**

- **0007** (P): Z. 85-86 („mit Prozess-Adapter die Workflow-Engine“) an [ADR-0021](../plan/adr/0021-workflow-engine.md)
  Nr. 2 angleichen: „Die Engine weckt,
  das Framework führt jeden Schritt.“ Sonst stehen zwei unveränderliche ADRs mit gegensätzlicher Aussage zur
  Prozessausführung nebeneinander. Kopf-Datum angleichen.

## 4. Abhängigkeiten und Reihenfolge

- **Zusammen annehmen:**
  - 0006, 0010, 0022 und 0060 verweisen gegenseitig aufeinander.
  - 0040, 0053, 0054 und 0059 überschneiden sich, mit 0048 davor oder zugleich. 0040 und 0053 entscheiden zwei Punkte
    gleichlautend: Entfall der Zustimmung, Lesen in Vertretung.
  - 0016 mit 0048, die Nr. 1 trägt.
  - 0062 und 0030 stützen sich tragend auf 0052 (Name `archive`, Ablage).
- **ADRs außerhalb der Liste**, die bei der Annahme noch `Proposed` sind:
  - [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) (wave-004) in 0010, 0046 und 0055:
    jeweils nicht tragend.
  - [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) (wave-006): in 0051 halb nachgezogen, in 0018 gar
    nicht. Ihre Ausnahmen für SuccessFactors stehen gegen
    0018 Nr. 1 und Nr. 31. Bei der Annahme von 0066 muss sie deklarieren, was sie an 0018 ablöst.
  - [ADR-0024](../plan/adr/0024-testumgebungen-der-cloud-ziele.md) (wave-006) in 0018 Nr. 18: nicht tragend.
  - [ADR-0064](../plan/adr/0064-betriebsart-der-genehmigungen.md) berührt keine der 36. Sie steht in keinem
    Wellen-Trigger; das liegt außerhalb dieses Auftrags.
- **[ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md)** (bleibt Proposed) baut auf 0021 auf
  (`Bezug:`). Mit ihrer Nr. 4 (Fortsetzen an einem früheren Schritt)
  berührt sie 0046 Nr. 7, ohne 0046 zu nennen. Die Befunde F-3 und M-3 sind laut Nachschau-3 dort geregelt. 0046 kann
  vorher angenommen werden; bei ihrer eigenen Annahme muss
  [ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) das Verhältnis zu 0046 deklarieren.
- **Teils abgelöste Accepted-ADRs:**
  - Auf den Werkzeug-Teil von [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) (abgelöst durch
    0068 und 0069) stützen sich 0018, 0023, 0027, 0040, 0043, 0046
    und 0060. Tragend falsch wird es nur dort, wo ein Mechanismus behauptet wird, den es nicht mehr gibt (0027
    Alternative F, 0040 Fitness Function); die übrigen sind reine Verweise.
  - [ADR-0017](../plan/adr/0017-open-iam-library-first.md) nennt
    [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) und
    [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) nur als Zeiger.

## 5. Querbefunde

1. **Fitness Functions mit Prüfungen, die kein Gate macht:** 0002 (`ARCH-NEG-12` Logik), 0009 (`-07`), 0021 (`-20`),
   0027 (`-11`), 0046 (`-19`) und 0023 (Regel AuditLog).
   [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4 (Accepted) legt den Satz auf neunzehn
   Beispiele fest. Der Umfang von `wave-002-ports` nennt „die Architektur-Fixtures und -Prüfungen, die Ports und Typen
   brauchen“. Jedes weitere Beispiel braucht eine Folge-ADR zu
   [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md). Das sollte vor der Eröffnung entschieden
   sein,
   sonst erbt die Welle eine Prüfung, die sie nicht bauen darf.
2. **Teilentscheidungen und hingenommene Bedrohungen ohne Trigger:** Das ist der häufigste Mangel.
   - Hingenommene Bedrohungen nur unter Konsequenzen: 0023, 0043, 0045, 0054, 0022 (F2-I-2), 0046.
   - Modul 4 §Bedrohung verlangt für „akzeptiert“ einen Trigger. Deshalb ist das hier als Pflichtpunkt (P) gezählt.
3. **Kopf-Datum gegen Geschichte:** Bei den meisten ADRs ist das Kopf-Datum weder Anlage- noch letztes
   Änderungsdatum, und Sammel-Commits (`1d05285`, `c280464`, `d6cd0e8`) stehen nicht in der Geschichte. Die
   angenommenen [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md) und
   [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) haben dasselbe Muster; es ist Hausbrauch und blockiert
   nicht. Die Zeile
   „Accepted“ fällt beim Annahme-Commit ohnehin an.
4. **Offene Bedrohungs-Slices planen ein „update“ an ADRs:**
   - `slice-006` (0016)
   - `slice-007` (0030, 0055, 0056, 0058)
   - `slice-030` (0029)
   - `slice-019`, `slice-020`, `slice-022` (0055)
   - `slice-008`, `slice-009` (0009, 0023, 0026, 0027, 0040, 0044, 0047, 0048, 0050, 0051, 0054)
   
   Nach der Annahme geht das nur als Folge-ADR; die Planzeilen sollten das vorher sagen.
5. **Code-Abweichungen ohne Carveout:**
   - `iam/application/open-iam-access/…/AssignmentGate.kt:13` importiert `OutboxStore` direkt, gegen
     [ADR-0021](../plan/adr/0021-workflow-engine.md) Nr. 5 und
     `SPEC-440` Nr. 6 h). Es gibt keinen Carveout und keinen tragenden Slice; `slice-057` verweist auf einen „eigenen
     Slice“, den es nicht gibt.
   - `GrantPolicy.kt` erlaubt ohne Modell, gegen 0043 Nr. 4 und 0044 Nr. 1. Geführt nur als wave-010-results F-14 INFO,
     ohne Carveout.
   - Die Code-Folgepflicht aus 0060 Nr. 7 (`ProvisioningWorkPort` → Arbeit des Ports der IAM-Module) hat keinen
     tragenden Slice.
   
   Das hindert die Annahme nicht, gehört aber vor die Eröffnung der Welle in einen Carveout oder einen Slice.
6. **Durchsicht:** Siehe Zusammenfassung. Wenn der Hausbrauch gelten soll, ist eine Durchsicht der 34 übrigen ADRs in
   getrenntem Kontext mit Report unter `docs/reviews/` die Vorarbeit für jedes Paket. Diese Vorlage kann ihr als
   Eingang dienen.

## 6. Grenzen dieser Prüfung

- Spec-Abgleich als Stichprobe von zwei bis vier Kernaussagen je ADR, nicht vollständig.
- Code nur grob, über Carveouts, offene Slices und gezielte `grep`.
- „Ungeprüft“ sind:
  - ob [ADR-0049](../plan/adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) Nr. 4
    Zugriffe aus Angeboten mit meint
  - ob `slice-022` [ADR-0056](../plan/adr/0056-ausdrueckliche-initialisierung-und-integrationen.md) Nr. 2 berührt
  - ob eine geprüfte Java-Ausnahme an `DefaultAuthorizationStep.kt:63` relevant wird (0044)
  - der Stand von slice-031-nachschau N-M-10 (betrifft die Anleitung, nicht
    [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md))
- Die Zählung „ohne Trigger“ je Teilentscheidung stammt von den Prüfläufen. Für 0018 ist sie die Zuordnung des
  Prüflaufs, nicht einzeln nachgezählt.
