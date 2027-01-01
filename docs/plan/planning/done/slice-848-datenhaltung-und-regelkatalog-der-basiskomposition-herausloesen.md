# Slice slice-848: Datenhaltung und Regelkatalog der Basiskomposition herauslösen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-020-basiskomposition-in-bausteinen](../wave-020-basiskomposition-in-bausteinen.md).

**Bezug:**
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md)

**Berührte Spec-Stellen:** `SPEC-283` Nr. 2 und Nr. 7 a) · `SPEC-336` · `SPEC-428` Nr. 3, Nr. 4, Nr. 7 und Nr. 8 ·
`SPEC-382` Nr. 10. Der Slice ändert keinen dieser Texte.

**Verantwortlich:** pt9912, Zweig `slice-848`

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Datenhaltung und Regelkatalog der Basiskomposition sind eigene Klassen. Die Basiskomposition setzt sie
zusammen und verhält sich wie vorher. Drei E2E-Klassen starten danach allein diese beiden Teile.

**Anlass.** `Basiskomposition` verdrahtet und startet immer alles. Eine E2E-Klasse, die nur die Schlüsselliste prüft,
baut deshalb auch Identität, Zugriff, Prozesse, Provisionierung und Ablage auf. Mit Ergebnissen je Testklasse gehört
der Aufbau jeder benutzten Klasse zum Eingang; eine Änderung an einem dieser Teile trifft dann auch diese Testklasse.

**Ziel der Welle.** Am Ende besteht die Basiskomposition allein aus Bausteinen, und jede E2E-Klasse startet nur, was
ihre Aussage fachlich braucht. Die volle Anwendung startet genau eine Testklasse, `GanzerWegTest`. Der Nutzer hat beides
am 2027-01-01 festgelegt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die übrigen Bausteine (Zugriff und Identität, Regeln und Neuberechnung, Objekte, Prozesse, Provisionierung, Ablage
  und Restore, Pseudonyme, Messaging): Sie hängen von diesen beiden ab und folgen in eigenen Slices der Welle.
- E2E-Klassen mit Szenariokennung, etwa `IssuerRejectionPostgresTest`: `SPEC-283` Nr. 2 verlangt für Szenarien die
  Basiskomposition. Der nächste Slice der Welle klärt den Satz und stellt sie danach um.
- Liste und Gate zum vollen Start: Sie setzen dieselbe Klärung und eine eigene ADR voraus, weil das Gate eine neue
  Fehlerklasse prüft. Auch das liefert der nächste Slice der Welle.
- Die Speicher je Modul (`resources`, `recordStores`) bleiben in der Basiskomposition:
  [slice-661](../in-progress/slice-661-eigene-datensaetze-externer-module.md) ändert genau diese Stelle.
- Kein Projekt `referenzanwendung-bausteine`: Das baut
  [slice-607](../open/slice-607-gemeinsame-bausteine-der-referenzanwendung-als-eigenes-projekt.md) aus
  anderen Teilen. Beide
  Klassen hier liegen im Projekt `referenzanwendung`.
- Kein geänderter Parameter am Konstruktor der Basiskomposition und kein entfallenes öffentliches Mitglied: Rund
  60 Testdateien bauen sie.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [x] **A. Datenhaltung.** Vorrat, Arbeitstransaktion, Lesestand der Rechte, Mandanten, Audit, Zähler und der Zustand
      der Bereitschaft liegen in einer eigenen Klasse. Prüfungen vor der ersten Verbindung, Startfolge, Fehlercodes und
      Abschaltfolge der Basiskomposition sind unverändert.
- [x] **B. Regelkatalog.** Schlüsselliste, Katalog und Schemaabfrage liegen in einer eigenen Klasse. Sie nennt weder
      Identität, Zugriff, Prozesse, Provisionierung noch Ablage. Jede Übergabe der Basiskomposition an beide Klassen hat
      einen Fall in der vollen Anwendung.
- [x] **C. Schmaler Start.** `TenantAllowlistPostgresTest`, `TenantAllowlistInstallationPostgresTest` und
      `SchemaRestartDurchstichTest` starten allein A und B. Jeder ihrer Fälle und jede ihrer Prüfungen bleibt; ein
      Unit-Fall belegt, dass der schmale Start keine Klasse der übrigen Teile lädt. Den Start der vollen Anwendung am
      Altschema belegt danach `GanzerWegTest`.

### Pflichtläufe und Abschluss

- [x] `make gates` grün. Jede Mutation aus §3 ist in einer Wegwerfkopie rot, §7 nennt ihre Meldung.
- [ ] Der Slice ändert die Verdrahtung: Je ein zusätzlicher Lauf von `make e2e-embedded` über den Runner und von
      `make keycloak-e2e-embedded` (Zelle V2) ist vor dem Review grün. **Nicht erfüllt:** Der Lauf fand nicht statt; §7
      nennt, warum die Läufe an der Closure genügen.
- [x] Der Diff ändert keinen Eingang der Freigabe für zwei Gruppen (§3).
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, läuft
      `make integration-test`, und die Stempel sind committet (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Jedes bestehende E2E-Target läuft an der Closure einmal nacheinander mit Exit 0 (`SPEC-542` Anm. 10 Nr. 6 b) und
      Nr. 7), nach dem letzten Merge von `main` in den Zweig und vor dem Merge nach `main`. `make e2e-embedded` startet
      über den Runner im Modus `auto` mit `--closure`. §7 nennt Exit, Commit, Rechnerprofil, Limits, zeitgleiche
      Targets, Wartezeit, Laufzeit, Betriebsart und deren Grund.
- [x] Die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] Unabhängiges Review unter `docs/reviews/` und Verifikation der DoD liegen vor. Das
      [Code-Review](../../../reviews/2027-01-01-slice-848-review.md) hat keinen blockierenden Befund, die
      [Verifikation](../../../reviews/2027-01-02-slice-848-verifikation.md) ist bestanden.
- [x] §7 mit Lerneintrag, Beobachtungs-Register und einem Ausgang je Risiko aus §6.
- [ ] Die nächste Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

`K` steht für `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/`, `T` und `D`
für dasselbe Paket ohne `komposition/` unter `src/test/` und `src/durchstich/`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `K/Datenhaltung.kt` | create | A |
| `K/Regelkatalog.kt` | create | B |
| `K/Referenzwerte.kt` | create | B, C: `registry()` und `anzeigename()` ohne die Klasse `Basiskomposition` |
| `K/Basiskomposition.kt` | update | A, B: setzt beide zusammen; öffentliche Mitglieder reichen durch |
| `K/ReferenceModuleRegistry.kt` | update | C: zwei Klassenlader ohne `Basiskomposition`; die Teilnehmertypen der drei IAM-Module nennt der Aufrufer |
| `T/komposition/KatalogAusschnitt.kt` | create | C: der schmale Start, für Unit und E2E |
| `T/komposition/KatalogAusschnittTest.kt` | create | C: Zellen K1 und K2 |
| `T/KompositionsStartTest.kt` | update | A: Zelle S4 |
| `T/komposition/BausteinUebergabenTest.kt` | create | B: Zelle V1, neue Fälle |
| `K/BlfModelComposition.kt`, `T/ReferenceModuleBindingTest.kt`, `T/SperrfolgeAmPortTest.kt`, `T/ProvisioningModuleStartTest.kt`, `T/komposition/RestoreStartReihenfolgeTest.kt` | update | C: Aufrufer des Modulverzeichnisses nennen die Teilnehmertypen |
| `D/TenantAllowlistPostgresTest.kt`, `D/TenantAllowlistInstallationPostgresTest.kt`, `D/SchemaRestartDurchstichTest.kt` | update | C: bauen den Ausschnitt |
| `D/GanzerWegTest.kt` | update | C: Zelle V2 |
| `D/Altschema.kt` | create | C: Typstände und Abfrage des physischen Katalogs für V2 und K4 |
| `tools/repo/process-proof/JvmProofPolicy.java`, `tools/repo/process-proof/AuthorityRules.java`, `tools/repo/process-proof/soll.tsv` | update | A, B: gehaltene Körper am neuen Ort (unten) |
| `harness/sensors/process-proof-check.md` | update | nennt die Orte der gehaltenen Körper |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/durchstich.md` | update | neue Fälle, auch der Zeile von `make keycloak-e2e-embedded`; die drei Klassen starten Datenhaltung und Regelkatalog statt der Basiskomposition |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Baustein Datenhaltung.** Eingang: Verbindungen, `PersistenceSettings`, `lease`, Kennung der Installation, Uhr.
Ausgang sind Arbeitstransaktion (`ModuleWriteSession`), Lesestand der Rechte, schreibfreies Lesebild, Mandanten,
Audit-Kette, Audit-Schreiber, Zähler. Er führt den Zustand der Bereitschaft: `READY` und keine verlorene Bindung.
Neben diesem Wahrheitswert gibt er den Zustand selbst heraus; nach `READY` mit verlorener Bindung ist das
`SHUTTING_DOWN`, wie ihn der Prozesskern heute erhält. Der Konstruktor öffnet den Vorrat und schreibt nichts. Die
Basiskomposition erzeugt ihn an der Stelle, an der heute der Vorrat entsteht, also nach allen Prüfungen ohne
Verbindung. Freigeben, Abschalten und der Startfehler bei verlorener Bindung sind Aufrufe an ihm; die Reihenfolge, in
der alle Teile enden, bestimmt weiter die Basiskomposition.

**Baustein Regelkatalog.** Eingang: Datenhaltung, Speicher von `blf-catalog`, `AuthorizationStep`, `TypeRegistry` und
getrennt davon die Typstände des Katalogs; ohne übergebene Registry ist das wie heute allein `identity`, obwohl die
Registry auch `org_unit` führt. Dazu Auftragsspeicher, Kennung der Installation, Altschlüssel, Form der Korrelation,
größte Tiefe. Kennung und Uhr gibt die Datenhaltung weiter, damit beide Bausteine nicht verschiedene erhalten. Zwei
Eingänge dürfen fehlen: der Modellübersetzer (ohne Typ `role`) und der `ActivationParticipant`
(ohne Prozesse). Ausgang: `AllowlistPort`, `RulePackageCatalog`, `SchemaQueryPort`. Kein Start, kein Ende. Der
Teilnehmer, der an den Prozesskern weitergibt, bleibt ein eigenes Objekt in der Basiskomposition und wird übergeben.

**Schmaler Start.** `KatalogAusschnitt` setzt beide Bausteine mit `DefaultAuthorizationStep`, `GrantPolicy` und
`NoPolicyData` zusammen und trägt `blf-catalog`, `blf-engine` und die Artefakte seiner Typen im Modulverzeichnis ein.
Danach gibt er die Bereitschaft frei. Er enthält keine zweite Fassung der Verdrahtung: Was er über die Autorisierung
und das Modulverzeichnis hinaus braucht, kommt aus den Bausteinen. Beim Ende gelten dieselben Schritte wie in der
Basiskomposition, soweit es die Teile gibt.

**Datenbank.** `TenantAllowlistPostgresTest` nutzt heute die gemeinsame Datenbank des Laufs. Dort liest jeder spätere
volle Start alle Mandanten und verlangt ihre Suchschlüssel. Die Klasse bekommt deshalb eine eigene Datenbank über
`installDerivedSchema` und braucht `LegacyIdentityFixture` nicht mehr, ebenso wenig wie
`TenantAllowlistInstallationPostgresTest`.

**Feste Werte.** `Basiskomposition.registry()` und `anzeigename()` bleiben und reichen an `Referenzwerte` durch; die
umgestellten Klassen rufen `Referenzwerte`. `Freigabe` bekommt in ihnen beide Argumente, die Kennung der Installation
und die leeren `ProcessDeclarations`: Der Konstruktor mit Vorgaben nennt `Basiskomposition`. Außer `const`-Werten
verweisen die drei Klassen auf kein Mitglied von `Basiskomposition`.

**Prozessnachweis.** `make process-proof-check` hält heute im Konstruktor der Basiskomposition, dass Schreibsitzung,
Lesestand der Rechte und schreibfreies Lesebild aus einer Transaktionsführung entstehen. Diese Bindung wandert in
`Datenhaltung`. Die Auswahl hält danach die Konstruktoren beider Bausteine zusätzlich zu dem der Basiskomposition. Die
Einträge mit `$catalog$` und die Kante vom Teilnehmer zum Prozesskern (`AuthorityRules`) folgen den neuen Namen. Kein
gehaltener Körper fällt weg; das Review vergleicht die Einträge vorher und nachher.

**Freigabe für zwei Gruppen.** Keine Datei der Tabelle steht in `BOUND` des
[Runners](../../adr/belege/0241/embedded.py); `referenzanwendung/build.gradle.kts` bleibt unverändert. Keine neue Datei
enthält ein Merkmal aus `MARKS` (`"docker"` mit Anführungszeichen, `openiam.embedded`).

| Zelle | Aufbau | Erwartung | Rote Mutation | Teststufe |
|---|---|---|---|---|
| S1 Prüfung vor Verbindung | volle Anwendung, je eine fehlende Pflichtangabe (vorhandene Fälle) | bisheriger Fehler, keine Verbindung geöffnet | `Datenhaltung` vor `requireBaseStartupPorts` erzeugen | Unit |
| S2 Bereitschaft | vor `READY`, mit `READY`, nach verlorener Bindung, nach dem Ende | allein mit `READY` und bestehender Bindung bereit; der Prozesskern erhält nach verlorener Bindung `SHUTTING_DOWN` | Bindungsverlust in `Datenhaltung` nicht abfragen; dem Prozesskern weiter `READY` geben | Unit |
| S3 Startfehler | Bindung geht beim Eintragen und in der folgenden Startarbeit verloren (vorhandener Fall) | `PORT_UNAVAILABLE`, Vorrat und Bindung zu | Startfehler ohne den Blick auf die Bindung weitergeben | Unit |
| S4 Abschaltfolge | Ende der vollen Anwendung, ein Teil scheitert | Modulverzeichnis vor Vorrat; beide zu, erster Fehler geworfen | Vorrat vor dem Modulverzeichnis schließen | Unit |
| S5 Eine Transaktionsführung | gebaute Klassen | Sollform erfüllt | Lesestand der Rechte aus einem zweiten `PostgresUnitOfWork` | `make process-proof-check` |
| S6 Weitergabe an Prozesse | gebaute Klassen; Aktivierung eines Pakets mit Prozess in der vollen Anwendung | Kante zum Prozesskern gehalten; Prozessstand aktiviert | Basiskomposition übergibt keinen Teilnehmer | `make process-proof-check`, E2E (`ProzessAktivierungDurchstichTest`) |
| V1 Übergaben | volle Anwendung, je Eingang der beiden Bausteine ein Wert, der von der Vorgabe abweicht | der Wert wirkt am Port | je Eingang: Vorgabe statt des übergebenen Werts | Unit oder der vorhandene E2E-Fall, je Eingang in §7 genannt |
| V2 Start am Altschema | `GanzerWegTest`, eigener Fall: volle Anwendung mit inkompatiblem Typstand auf einer Datenbank mit Altschema | Start gelingt, physischer Katalog unverändert | `Basiskomposition` weist beim Start einen Typstand ab, der vom Schema der Datenbank abweicht | E2E |
| K1 Nichts Weiteres geladen | schmaler Start, Übernahme einer leeren Liste am `AllowlistPort`, Ende und `referenceModuleInventory` in einem Klassenlader, der `Basiskomposition` und die Pakete `blf.process`, `blf.archive`, `iam.identity`, `iam.access`, `iam.provisioning` abweist; dazu: die Klassendateien von `Datenhaltung`, `Regelkatalog` und ihren inneren Klassen nennen keinen dieser Namen | kein abgewiesener Name | Klassenlader des Modulverzeichnisses wieder über `Basiskomposition`; ein Feld vom Typ `IdentityPort` in `Regelkatalog` | Unit |
| K2 Schmaler Lebenslauf | Übernahme einer leeren Liste am `AllowlistPort` und Schemaabfrage vor der Freigabe, danach, nach dem Ende | `NOT_INITIALIZED`, Ergebnis, `NOT_INITIALIZED`; Vorrat zu | Bereitschaft fest auf wahr; Schemaabfrage ohne Blick auf die Bereitschaft | Unit |
| K3 Schlüsselliste | 7 und 5 vorhandene Fälle | unverändert | nach gescheiterter Übernahme nicht sperren; Altschlüssel nicht übergeben; Übernahme der Installation ohne Ereignis | E2E |
| K4 Schemaabfrage | 2 vorhandene Fälle | unverändert | Snapshot aus dem alten Typstand liefern | E2E |
| M1 Geladene Hauptklassen | jede umgestellte Klasse, vor und nach der Umstellung | Zahl sinkt; keine Klasse eines Teils, den sie nicht startet | Klasse baut wieder die `Basiskomposition` | Messung |

**V1 im Einzelnen.** Zu den Altschlüsseln (`allowlist`) gibt es heute allein in `TenantAllowlistPostgresTest` einen
Fall. Mit seiner Umstellung fehlt der Beleg, dass die volle Anwendung sie weitergibt; er entsteht neu als Unit-Fall.
Für jeden anderen Eingang sucht der Bau den vorhandenen Fall und ergänzt einen, wo keiner rot wird. Ein Unit-Fall
startet die volle Anwendung ohne übergebene Registry und übergibt ein Regelpaket auf `org_unit`; es wird abgewiesen
wie vorher. Rote Mutation: Typstände aus der Registry ableiten.

**V2, Ort.** `SchemaRestartDurchstichTest` belegt den Start am Altschema nebenbei an der vollen Anwendung, samt Ablage
und Modulteilnehmern. Ein Ausschnitt zeigt das nicht, weil ihm diese Teile fehlen. Der Beleg geht deshalb in
`GanzerWegTest`, die einzige Klasse, die am Ende der Welle die volle Anwendung startet. Der Fall legt eine eigene
Datenbank mit `installDerivedSchema` an; `make keycloak-e2e-embedded` stellt den Schema-Generator dafür schon bereit.
Keycloak braucht er nicht.

**M1, Messung.** Jede Klasse läuft allein in einer eigenen Test-JVM, auf beiden Ständen mit demselben Aufruf. Gezählt
werden alle Klassen aus den Hauptquellen dieses Repos im Klassenladeprotokoll vom Start bis zum Ende der JVM. Der Aufbau
zählt damit auf beiden Seiten voll mit, vorher der der `Basiskomposition`, nachher der des Ausschnitts. Gemessen wird in
einer Wegwerfkopie; das Repo bekommt dafür keinen Schalter. Die Zahlen aus `slice-845` gelten hier nicht als Messwert:
Dort zählt allein `Basiskomposition.<init>` als Aufbau.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD A, erster Satz | S2, S5 |
| DoD A, zweiter Satz; `SPEC-428` Nr. 3, Nr. 4, Nr. 7, Nr. 8 | S1, S2, S3, S4 |
| `SPEC-382` Nr. 10, ein Lesestand je lesendem Aufruf | S5, dazu die vorhandenen E2E-Fälle zum Lesestand |
| DoD B, erster und dritter Satz | S6, V1 |
| DoD B, zweiter Satz | K1 |
| DoD C, erster und zweiter Satz; `SPEC-336` | K1, K2, K3, K4, M1 |
| DoD C, dritter Satz; [LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) Negative an der vollen Anwendung | V2 |
| `SPEC-283` Nr. 2, Szenarien in der Basiskomposition | unberührt: Keine der drei Klassen trägt eine Szenariokennung |
| Fitness Function der [ADR-0145](../../adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) | S5, S6 |
| Fitness Function der [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) und [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) | unverändert: eine Wurzel, kein Fall wechselt die Stufe |

## 4. Trigger

**Freigabe:** Der Nutzer hat die Unterteilung der Basiskomposition und ihren Bau am 2027-01-01 angeordnet.

**Start** (`next` → `in-progress`): Das [Planreview](../../../reviews/2027-01-01-slice-848-plan-review.md) ist ohne
offenen blockierenden Befund.

**Neben laufenden Arbeiten:**

- [slice-842](../in-progress/slice-842-eingang-je-testklasse-aufzeichnen.md),
  [slice-843](../in-progress/slice-843-unveraenderte-testklassen-uebernehmen.md) und
  [slice-845](../in-progress/slice-845-eingang-je-e2e-testklasse-aufzeichnen.md) ändern keine Hauptquelle aus §3.
  Gemeinsam sind allein Stempel; der spätere Zweig fährt die Läufe neu. `slice-845` zählt den Aufbau über eine Liste mit
  `Basiskomposition.<init>` (`tools/repo/aufzeichnung/einmalig-e2e.tsv`). Der spätere der beiden Zweige ergänzt dort den
  Aufbau von `KatalogAusschnitt`; sonst zählt er vorher zum Aufbau und nachher zum Fall.
- [slice-661](../in-progress/slice-661-eigene-datensaetze-externer-module.md) ändert in `Basiskomposition.kt` einen
  Parameter, den Bau von `resources`, eine `init`-Zeile und den Restore-Teil, dazu `ReferenceModuleRegistry.kt`. Der
  spätere der beiden Zweige führt zusammen: Die `init`-Zeile nimmt Arbeitstransaktion, Mandanten, Zähler, Audit und
  Bereitschaft dann aus `Datenhaltung`.
- [slice-833](../in-progress/slice-833-ausnahmen-an-den-ports-des-kerns-vollstaendig-einordnen.md) und `slice-661`
  ändern `soll.tsv`. Der spätere Zweig leitet die Datei aus dem zusammengeführten Stand neu ab und führt sie nicht von
  Hand zusammen.

**Reihenfolge zu `wave-018-aufteilung-der-referenzanwendung`:** Dieser Slice geht
[slice-605](../open/slice-605-typmodul-der-referenzanwendung-als-eigene-bibliothek.md),
[slice-607](../open/slice-607-gemeinsame-bausteine-der-referenzanwendung-als-eigenes-projekt.md) und
[slice-606](../open/slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md) vor. Sie
verschieben
danach kleinere Dateien.

**Rückführungen:**

- `in-progress` → `next`: A bleibt allein, wenn B eine Abhängigkeit zeigt, die eine Änderung am Katalog selbst verlangt.
- `in-progress` → `open`: Eine der Zellen S1 bis S4 lässt sich nur mit geändertem Verhalten der vollen Anwendung
  erfüllen.

## 5. Closure-Trigger

Alle Zellen aus §3 sind belegt, jedes E2E-Target ist auf dem Stand für `main` grün, Review und Verifikation liegen vor,
und §7 hält den Lerneintrag fest.

## 6. Risiken und offene Punkte

- Ein verschobener Konstruktoraufruf ändert die Startfolge, ohne dass ein Fall es zeigt. S1 bis S4 halten die Folge,
  soweit sie heute zugesagt ist; die E2E-Läufe an der Closure fahren alle Klassen. **Ausgang:** entfallen:
  S1 bis S4 sind unter Mutation rot, und alle E2E-Klassen sind auf `dd569e5d1` grün.
- Der Ausschnitt läuft mit weniger Teilen als jede Anwendung im Betrieb. Ein Fehler, der allein im Zusammenspiel
  entsteht, fällt in den drei Klassen nicht mehr auf. V1 und S6 halten die Übergaben in der vollen Anwendung.
  **Ausgang:** entfallen: Jede Übergabe mit abweichendem Wert ist unter Mutation rot, den Start der vollen Anwendung am
  Altschema hält V2.
- K1 prüft geladene Klassen. Eine Klasse, die eine ausgeführte Methode nur nennt, lädt die JVM nicht immer; nach der
  Regel der Stempel je Testklasse zählt sie zum Eingang. Sobald die Aufzeichnung aus `slice-845` auf `main` liegt, liest
  der nächste Slice der Welle den Eingang der drei Klassen dort ab. **Ausgang:** weiter offen, Träger ist
  [slice-850](../in-progress/slice-850-objekte-und-regeln-der-basiskomposition-herausloesen.md) (§2). Beim Ausführen laden die
  drei Klassen keine Klasse der übrigen Teile (M1).

## 7. Closure-Notiz

**Mutationen der Unit-Zellen.** Jede lief für sich in einer Wegwerfkopie gegen die Kompositionsklassen und wurde rot.

| Zelle | Mutation | Roter Fall | Meldung |
|---|---|---|---|
| S1 | Datenhaltung vor den Prüfungen | `BasiskompositionTest`, `ArchivstartTest`, `GleichheitsformenStartTest` | Verbindung geöffnet statt `InitializationFailed` |
| S2 | Bindungsverlust nicht abgefragt | `KompositionsStartTest`, ausgefallene Bestätigung | keine Ausnahme statt `NOT_INITIALIZED` |
| S2 | Prozesskern erhält fest `READY` | derselbe Fall | `PERSISTENCE_UNAVAILABLE` statt `NOT_INITIALIZED` |
| S3 | Startfehler ohne Blick auf die Bindung | `KompositionsStartTest`, ausgefallene Bestätigung im Start | `PERSISTENCE_UNAVAILABLE` statt `PORT_UNAVAILABLE` |
| S4 | Vorrat vor dem Modulverzeichnis | `KompositionsStartTest`, Folge des Endes | `[1, 2]` statt `[2, 1]` |
| S6 | kein Teilnehmer übergeben | `GeschuetzteBerechnungTest`, Regel und Befehlsfeld | `$.processes: Aktivierungsteilnehmer fehlt` |
| K1 | Klassenlader über `Basiskomposition` | `KatalogAusschnittTest`, geladene Klassen | `[…Basiskomposition]` statt `[]` |
| K1 | `referenceModuleInventory` über `Basiskomposition` | `KatalogAusschnittTest`, geladene Klassen | `[…Basiskomposition]` statt `[]` |
| K1 | Feld vom Typ `IdentityPort` im Regelkatalog | `KatalogAusschnittTest`, Klassendateien | `[…/iam/api/]` statt `[]` |
| K2 | Bereitschaft fest auf wahr | `KatalogAusschnittTest`, Lebenslauf | `PERSISTENCE_UNAVAILABLE` statt `NOT_INITIALIZED` |
| K2 | Schemaabfrage ohne Blick auf die Bereitschaft | `KatalogAusschnittTest`, Lebenslauf und geladene Klassen | `PERSISTENCE_UNAVAILABLE` statt `NOT_INITIALIZED` |

**Mutationen der E2E-Zellen.** Sie liefen in Wegwerfkopien von `4e28b65f5`.

| Zelle | Mutation | Rote Fälle | Meldung |
|---|---|---|---|
| S6 | kein Teilnehmer übergeben | `ProzessAktivierungDurchstichTest`, alle 8 | `$.processes: Aktivierungsteilnehmer fehlt` |
| V2 | Start weist abweichenden Typstand ab | `GanzerWegTest`, Start am Altschema | `Typstand weicht vom Schema ab` |
| K3 | Altschlüssel nicht übergeben | `TenantAllowlistPostgresTest`, gemischter Altbeleg | `Schlüssel oder Signatur unbestätigt` |
| K3 | nach gescheiterter Übernahme nicht gesperrt | `TenantAllowlistPostgresTest`, Auditfehler und ungültiger Auditwert | keine Ausnahme beim Aktivieren |
| K3 | Übernahme der Installation ohne Ereignis | `TenantAllowlistInstallationPostgresTest`, alle 5 | leere Kette; keine Ausnahme beim gescheiterten Erfassen |
| K4 | Registry und Snapshot aus dem ersten Typstand der JVM | `SchemaRestartDurchstichTest`, beide | gleicher Digest statt eines anderen |

Die beiden geplanten Mutationen zu K3 treffen allein die Liste eines Mandanten. Unter ihnen blieb
`TenantAllowlistInstallationPostgresTest` grün. Die dritte kam deshalb hinzu. Ein erster Lauf zu K3 und K4 zählt
nicht: Die Mutation zu K4 tauschte allein die Registry, und jeder Fall scheiterte schon
beim Bau des Katalogs mit `PORT_NOT_CONFIGURED`.

Die Einzelläufe zu M1, K3, K4 und S6 meldeten Exit 1, auch bei grünen Fällen. Im Klon ist die Prüfung des
Fallbestands abgeschaltet, weil sie jede Auswahl einzelner Klassen abweist; `tools/repo/durchstich.sh` endet danach mit
„Prüfung des Fallbestands fehlt“. Maßgeblich sind hier die JUnit-Berichte. Ohne Mutation sind sie auf beiden Ständen
grün, mit 7, 5 und 2 Fällen.

**Fall je Eingang zu V1.** Die Mutation setzt die Vorgabe statt des übergebenen Werts ein; jeder genannte Fall wurde
rot.

| Baustein | Eingang | Fall in der vollen Anwendung |
|---|---|---|
| Datenhaltung | `PersistenceSettings`, `lease` | `KompositionsStartTest`, Zahl der geöffneten und geliehenen Verbindungen |
| Datenhaltung | Kennung der Installation, Uhr | `BausteinUebergabenTest`, Ereignis der Schlüsselübernahme |
| Regelkatalog | Speicher von `blf-catalog` | `BausteinUebergabenTest`, Ereignis der Schlüsselübernahme |
| Regelkatalog | `AuthorizationStep` | `BausteinUebergabenTest`, Berechtigungen |
| Regelkatalog | `TypeRegistry` | `BausteinUebergabenTest`, Schemaabfrage |
| Regelkatalog | Typstände | `BausteinUebergabenTest`, Regelpaket auf `org_unit` |
| Regelkatalog | Altschlüssel | `BausteinUebergabenTest`, unversionierter Beleg |
| Regelkatalog | Form der Korrelation | `BausteinUebergabenTest`, Katalog und Schemaabfrage |
| Regelkatalog | größte Tiefe | `BausteinUebergabenTest`, Ausdruckstiefe |
| Regelkatalog | Modellübersetzer, `ActivationParticipant` | `GeschuetzteBerechnungTest` |

Zwei Eingänge haben keine Mutation dieser Art. Die Verbindungen haben keine Vorgabe, die sich einsetzen ließe; jeder
Fall der vollen Anwendung läuft über die übergebenen Verbindungen. Der Auftragsspeicher hat keinen Wert, der von der
Vorgabe abweicht: Er trägt keinen Zustand und keine Angabe.

**Gehaltene Körper.** Die 13 Körper unter `Basiskomposition$catalog$` stehen mit gleichen Prüfwerten unter
`Basiskomposition$processActivation$` (4) und `Regelkatalog$catalog$` (9). Hinzu kommen die Konstruktoren beider
Bausteine. Geändert sind der Konstruktor der Basiskomposition und `processBrokerHandler$1.beforeTrace`, weil
der Zählerspeicher dort den Typ des Ports trägt. Der Lauf meldet
je einen Befund, wenn der Lesestand der Rechte aus einem zweiten `PostgresUnitOfWork` kommt (S5, Konstruktor von
`Datenhaltung`) und wenn die Basiskomposition keinen Teilnehmer übergibt (S6, ihr Konstruktor).

**Fälle je umgestellter Klasse.** Vorher und nachher gleich: `TenantAllowlistPostgresTest` 7,
`TenantAllowlistInstallationPostgresTest` 5, `SchemaRestartDurchstichTest` 2, mit unveränderter Zahl der Prüfungen.

**Geladene Hauptklassen (M1).** Je Testklasse eine eigene Test-JVM, vorher auf `5228ca2a4`, nachher auf `4e28b65f5`.
Seither ändern sich an den Kotlin-Quellen allein `KatalogAusschnittTest` und `BausteinUebergabenTest`.

| Testklasse | gesamt vorher | nachher | beim Ausführen vorher | nachher | davon fremde Teile vorher | nachher |
|---|---|---|---|---|---|---|
| `TenantAllowlistPostgresTest` | 1171 | 721 | 866 | 416 | 209 | 0 |
| `TenantAllowlistInstallationPostgresTest` | 1049 | 609 | 744 | 304 | 198 | 0 |
| `SchemaRestartDurchstichTest` | 1029 | 571 | 724 | 266 | 199 | 0 |

Fremde Teile sind `Basiskomposition` mit ihren inneren Klassen und die Pakete aus Zelle K1, dazu `iam.api` und
`iam.connector`. In jeder JVM lädt JUnit vor dem ersten Fall alle Testklassen des Quellsatzes und damit 305
Hauptklassen, darunter 28 fremder Teile. Diese Zahl ist vorher und nachher gleich; sie hängt an den Signaturen der
übrigen Testklassen. Die Ausführung beginnt im Protokoll mit `JupiterEngineExecutionContext`. Die Tabellenzuordnung
für die Bereitstellung (`referenceModuleInventory`) läuft in keiner der drei Klassen; sie prüft K1.

### E2E-Läufe an der Closure

Ausgelöst durch die geänderte Verdrahtung (§2). Beide Targets liefen nacheinander auf `dd569e5d1`; der Stand enthält
`main` bis `38b9d8010`. Danach änderte der Zweig allein Markdown-Dateien.

| Target | Commit | Zeit | Exit | Fälle | Wartezeit | Laufzeit |
|---|---|---|---|---|---|---|
| `make e2e-embedded` | `dd569e5d1` | 2027-01-01, 23:18 bis 2027-01-02, 00:05 | 0 | 518 | 0,002 s | 2835 s |
| `make keycloak-e2e-embedded` | `dd569e5d1` | 2027-01-02, 00:05 bis 00:09 | 0 | 16 | nicht erfasst | 235 s |

- **Betriebsart:** `make e2e-embedded` lief über den Runner (`auto --closure`) in einer Gruppe mit 99 Klassen und 509
  Methoden. Grund nach seiner Ausgabe: „keine Freigabe: kein Freigabelauf“.
- **Limits:** Build höchstens 300 % CPU und 3 GiB, PostgreSQL 200 % und 1 GiB, sechs weitere Grenzen mit je 100 % und
  256 oder 384 MiB. `make keycloak-e2e-embedded` lief mit höchstens 300 % CPU und 6 GiB für den aufrufenden Prozess
  und seine Kinder; die Container fallen nicht darunter.
- **Rechner:** 20 CPU-Kerne, 31 GiB RAM, davon beim Start 10,3 GiB verfügbar.
- **Zeitgleich:** Andere Slices arbeiteten in eigenen Arbeitsbäumen. Ihre Targets und Zeiten sind nicht erfasst.

`make gates` lief mit Exit 0 auf dem Inhalt von `c63e6aa88`. Danach kamen allein Markdown-Dateien hinzu, darunter eine
Sensor-Beschreibung und die Regel aus dem Lerneintrag. Deshalb läuft es nach dem Übergang nach `done/` noch einmal auf
dem Endstand.

### Verlauf und Lerneintrag

- **Was hat funktioniert:** Beide Bausteine lösten sich ohne Änderung am Kern. Der Ausschnitt braucht außer ihnen
  allein Autorisierung und Modulverzeichnis.
- **Was ging anders als geplant:**
  - Das Modulverzeichnis nannte die Teilnehmertypen der drei IAM-Module selbst und lud damit deren Klassen. Jetzt nennt
    sie der Aufrufer (§3).
  - Die Verifikation fand zwei Lücken in `KatalogAusschnittTest`: Die Schemaabfrage ließ sich von der Bereitschaft
    lösen, ohne dass ein Fall rot wurde, und die Tabellenzuordnung für die Bereitstellung prüfte kein Fall. Beide sind
    mit Fall und Mutation geschlossen.
  - Der in §2 verlangte zusätzliche Lauf je Target vor dem Review fand nicht statt. Jedes Target lief einmal voll, an
    der Closure. Das genügt: Die Hauptquellen sind seit dem Code-Review (`4e28b65f5`) unverändert, und beide Läufe sind
    auf ihnen grün. Ein Nachholen brächte keinen weiteren Beleg.
- **Lerneintrag, geschärfte Regel:** Eine gemeinsame Mutation für mehrere Klassen belegt allein die Klassen, deren
  Fälle sie an der benannten Prüfung trifft. Bei K3 blieb eine Klasse grün, bei K4 scheiterte der Aufbau.
  liegt in: `.claude/commands/implement-slice.md` `§Schritt 19` · seit slice-848
- **Finding-Klassen des Code-Reviews:** Grund einer Testwahl nicht genannt (behoben) · Startfolge je Ausschnitt
  wiederholt (Hinweis in `slice-850` §3).
- **Beobachtungs-Register:** `evidence/slice-848.md` in
  [fall-rot-an-anderer-stelle](../observations/BEO-ALL/fall-rot-an-anderer-stelle/observation.md) ergänzt; der Zähler
  steht damit bei 8.
- **Folge-Slices:** [slice-850](../in-progress/slice-850-objekte-und-regeln-der-basiskomposition-herausloesen.md) liest den
  Eingang der drei Klassen aus der Aufzeichnung ab. Die übrigen Bausteine plant die
  [Welle](../wave-020-basiskomposition-in-bausteinen.md).
- **Risiken aus §6:** jedes mit Ausgang in §6. Die drei Paarungen prüft die nächste Welle-Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Am 2027-01-01 im [Register](../observations/README.md) gesichtet, beim
Start zu wiederholen:

- [test-belegt-nicht-was-sein-name-sagt](../observations/BEO-ALL/test-belegt-nicht-was-sein-name-sagt/observation.md),
  verkörpert: Die Beschreibung der drei Klassen nennt heute die Referenzkomposition. Der Bau passt sie an, weil sie
  danach allein Datenhaltung und Regelkatalog starten.

**Modus-Begründungsblock:** Alle berührten Sub-Areas GF.