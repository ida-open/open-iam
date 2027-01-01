# Slice slice-835: Übernahmen, Arbeitsfäden und Start nach jeder Ausnahme geregelt beenden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md). Die Übernahmen des Betreibers und die Worker
gehören zum gemeinsamen Stand des Kerns, mit dem die Welle schließt.

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)

**Berührte Spec-Stellen:** `SPEC-336` Nr. 1 und Nr. 5 · `SPEC-357` Nr. 2, Nr. 3 und Nr. 5 ·
`SPEC-486` Nr. 1 b) · `SPEC-428` Nr. 4 und Nr. 8 a) · `SPEC-441` Nr. 2 e).
Der Slice baut die Texte und ändert sie nicht.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Nach einer gescheiterten Übernahme der Freigeberschlüssel oder der Betreiberbindungen gilt deren Sperre,
gleich welche Ausnahme sie beendet hat. Ein Worker setzt seine Arbeit nach jeder Ausnahme fort und endet beim Abbruch.
Scheitert der Start einer Komposition, gibt sie ihre Ressourcen frei. Ein Konflikt beim Eintragen der Module, etwa wenn
zwei Instanzen zugleich starten, beendet den Start erst nach den Wiederholungen.

**Begriffe:** *Geprüfte Ausnahme* ist eine `Exception`, die keine `RuntimeException` ist, in den Zellen vertreten durch
`IOException`. *Abbruch* ist eine `InterruptedException`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Prüfung auf Vorteile, Vorschau, Vergleich und das Buchen je Auftrag, Schritt, Ereignis und Aufruf —
  [slice-833](../in-progress/slice-833-ausnahmen-an-den-ports-des-kerns-vollstaendig-einordnen.md).
- `java.lang.Error` im Worker — `SPEC-486` Nr. 5 ist gebaut. Allein die Sperren der beiden Übernahmen gelten hier auch
  nach einem `Error`.
- `java.lang.Error` beim Start und das Herunterfahren — der Prozess endet dann; `closeAll` beendet schon jeden Teil.
- Die Form des Fehlers beim Start — Abweichung von `SPEC-428` Nr. 4: Dort meldet `InitializationFailed` Code und
  Gegenstand eines gescheiterten Schritts. Die Komposition gibt eine Ausnahme ohne diese Form unverändert weiter, auch
  eine `RuntimeException`. Die Zuordnung von Code und Gegenstand je Schritt betrifft jeden Schritt des Starts und hat
  mit der Freigabe der Ressourcen nichts zu tun.
- Austragen eines Moduls (`ModuleRegistry.deregister`) — ein Werkzeuglauf des Betreibers, kein Teil des Starts.
- ADR und Schema — keine Entscheidung zur Architektur, kein neuer Fehlercode und kein neues Feld.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Übernahmen:** Nach einer gescheiterten Übernahme in `TenantAllowlist.adopt` oder `AdoptOperatorBindings` gilt
      die Sperre, bis eine Übergabe gelingt (AE-15 bis AE-18, AE-24).
- [ ] **Arbeitsfäden:** Ein Worker setzt seine Arbeit nach einer Ausnahme fort und endet beim Abbruch (AE-19, AE-20).
- [ ] **Start:** Scheitert der Start mit einer geprüften Ausnahme, gibt die Komposition dieselben Ressourcen frei wie
      nach einer `RuntimeException` (AE-21). Das Eintragen der Module wiederholt nach `CONFLICT` (AE-33).

### Abnahme- und Closure-Pflichten

- [ ] §3 nennt je Zelle den Ausgang am Stand vor dem Bau (rot oder grün), aufgenommen vor der Änderung am Hauptcode.
- [ ] Jede Zelle aus §3 wird unter ihrer Mutation rot; die Satztabelle stimmt mit dem gebauten Stand überein.
- [ ] §3 führt die Zuordnung je Aufrufstelle und Art der Ausnahme nach `implement-slice` Schritt 18.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] `make e2e-embedded` ist nach dem Bau und vor dem Review einmal grün gefahren, weil der Slice den Start ändert;
      der Lauf startet über den Budget-Runner.
- [ ] `referenzanwendung/` ist Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
      `make e2e-embedded` startet dafür über den Budget-Runner im Modus `auto` mit `--closure`; §7 nennt auch
      Betriebsart und Grund.
- [ ] `make gates` grün.
- [ ] Unabhängiges Review und unabhängige Verifikation mit Berichten unter `docs/reviews/`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben, oder §7 nennt, dass keine Beobachtung anfiel.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-catalog/src/main/` (`TenantAllowlist.kt`) | update | Sperre nach gescheiterter Übernahme |
| `blf/core/blf-security/src/main/` (`AdoptOperatorBindings.kt`) | update | Sperre nach gescheiterter Übernahme und nach nicht erfasster Abweisung, gleich nach welcher Ausnahme |
| `RecalculationWorker.kt` (`blf-engine`), `WorkThreads.kt` (`blf-process`), `IssuerRejectionWorker.kt`, `PseudonymizationRunWorker.kt` (`blf-security`), `ProvisioningWorker.kt` (`open-iam-provisioning`) | update | Schleife der Fäden bzw. Lauf |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/ArchiveTransport.kt` | update | Schleife des Fadens; Fang je Rückstand |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/` (`Basiskomposition.kt`, `BlfModelComposition.kt`, `ReferenceModuleRegistry.kt`) | update | Freigabe nach gescheitertem Start; Parametertyp von `startFailure` |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ModuleRegistry.kt` | update | `register` wiederholt die Transaktion nach `CONFLICT` unter derselben Modulbindung, insgesamt höchstens `TRANSACTION_MAX_ATTEMPTS` mal. Die Schleife steht in `register` selbst, mit einer einzigen Aufrufstelle von `execute` darin (`ManifestWiringTest`), und folgt Grenze und Zählweise der vorhandenen in `requireReplayBinding`; deren Ausgang ist ein anderer, `register` gibt den letzten `TransactionFailed` weiter |
| `ModuleRegistryTest.kt` (`blf-testing`), `ReferenceModuleBindingTest.kt` (`referenzanwendung`) | update | AE-33; „erst die bestaetigte Registrierung gibt die einmalige Startwirkung frei“ erwartet heute nach einem einzelnen `CONFLICT` das Scheitern, künftig das Gelingen; `OUTCOME_UNKNOWN` bleibt wie bisher; `OUTCOME_UNKNOWN` und `CONFLICT` laufen je mit eigener Registry |
| Testquellen von `blf-engine`, `blf-process`, `blf-security`, `blf-testing`, `open-iam-provisioning`, `referenzanwendung` | create, update | AE-15 bis AE-21, AE-24, in eigenen Klassen neben den vorhandenen (AE-33: Zeile darüber); Ports über die gebundenen Doubles des Testkits |
| `tools/repo/process-proof/soll.tsv` | update, wenn nötig | Sollform neu abgeleitet, falls sich Aufrufe ändern |
| `harness/README.md`, `harness/sensors/` | update | Zeilen der geänderten Targets |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Gelesen werden:** `spec/specification.md` (Stellen im Kopf), `TenantRun.kt`, `WorkerErrors.kt`,
`BetreibergebundenesZiel.kt`, `Abschalten.kt`; `OperatorBindingActorTest.kt` und `OperatorBindingOperationsTest.kt`
(ihre Fälle zur nicht erfassbaren Abweisung bleiben unverändert).

**Zuordnung je Aufrufstelle und Art der Ausnahme.** Wo die Tabelle nichts anderes sagt, behält eine
`RuntimeException` oder ein `Error` den bisherigen Weg. Die Spalte „Abbruch“ gilt für `InterruptedException`.

| Aufrufstelle | Satz | Geprüfte Ausnahme | Abbruch | Fall |
|---|---|---|---|---|
| `TenantAllowlist.adopt` | `SPEC-336` Nr. 5 | `PERSISTENCE_UNAVAILABLE`, Aktivierungen gesperrt; ein `Error` sperrt und geht unverändert weiter | `PERSISTENCE_UNAVAILABLE`, gesperrt, Unterbrechungszeichen gesetzt | AE-15, AE-16 |
| `AdoptOperatorBindings`: Lesen des Mandanten, Prüfen, Übernehmen | `SPEC-357` Nr. 3 | `PERSISTENCE_UNAVAILABLE`, keine Zielbindung herausgegeben; ein `Error` sperrt und geht unverändert weiter | wie `TenantAllowlist` | AE-17, AE-18 |
| `AdoptOperatorBindings.reject`: Erfassen der Abweisung | `SPEC-357` Nr. 5 | `PERSISTENCE_UNAVAILABLE`, gesperrt wie nach einer `RuntimeException`; ein `Error` sperrt und geht unverändert weiter | ebenso, Unterbrechungszeichen gesetzt | AE-24 |
| Schleifen der sechs Worker | `SPEC-486` Nr. 1 b) | Faden bleibt, Wartezeit wie nach einer `RuntimeException` | Faden endet, kein Nachfolger | AE-19, AE-20 |
| `ArchiveTransport.cycle`: Lieferung je Rückstand | `SPEC-486` Nr. 1 b) | Wiederholung dieses Rückstands (Bestand) | Faden endet, kein weiterer Rückstand beginnt | AE-19, AE-20 |
| `Basiskomposition` (Initialisierung), `BlfModelComposition.starting` | `SPEC-428` Nr. 4 | Freigabe wie nach einer `RuntimeException`, danach unverändert beim Aufrufer; nach Bindungsverlust `PORT_UNAVAILABLE` mit dieser Ursache | ebenso, Unterbrechungszeichen gesetzt | AE-21 |
| `ModuleRegistry.register`: Eintragen der Module | `SPEC-441` Nr. 2 e), `SPEC-428` Nr. 8 a) | keine Wiederholung, Modulbindung beendet; Freigabe beim Aufrufer nach der Zeile darüber | ebenso | AE-21, AE-33 |

`TransactionFailed` aus dem Eintragen: `CONFLICT` führt die Transaktion neu aus; nach dem letzten Versuch, bei
`UNAVAILABLE` und bei `OUTCOME_UNKNOWN` ist die Modulbindung beendet, und `registerForInitialization` meldet
`PERSISTENCE_UNAVAILABLE` wie im Bestand. Ein `TransactionFailed` beim Lesen des Verzeichnisses geht seit slice-825
unverändert weiter und folgt denselben Regeln. Ein Verlust der Bindung bleibt `PORT_UNAVAILABLE`, ein nicht lesbares
Verzeichnis (`ManifestUnreadable`) bleibt ohne Wiederholung (AE-33). Dass beide Verzeichnisspeicher den Fehler mit
seiner Art melden und `requireReplayBinding` wiederholt, belegt slice-825 mit RF-10 a) bis c); AE-33 prüft allein
`register`.

AE-21 belegt mit `@spec` allein, dass nach einem gescheiterten Start kein Worker läuft und nichts bedient wird. Die Form
der Ausnahme ist kein Beleg zu `SPEC-428` Nr. 4 (§1).

**Zellen:**

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| AE-15 | Übergabe einer Liste ohne einen bisher zugelassenen Schlüssel; die Transaktion endet vor, in und nach ihrer Arbeit mit `IOException`, `IllegalStateException` und `Error`; je Mandant und Installation | `PERSISTENCE_UNAVAILABLE`, der `Error` unverändert; jede Aktivierung in diesem Geltungsraum endet mit `RULE_PACKAGE_NOT_APPROVED`, bis eine Übergabe gelingt; ein anderer Mandant aktiviert weiter | Sperre allein nach `TransactionFailed` | Unit |
| AE-16 | a) Abweisung einer ungültigen Liste nicht erfassbar (`IOException`); b) `CONFLICT`, danach Erfolg; c) Mandant nicht `ACTIVE` | a) `PERSISTENCE_UNAVAILABLE`, b) übernommen, c) Code wie im Bestand; je ohne neue Sperre | a) sperrt | Unit |
| AE-17 | gelungene Übergabe mit Ziel Z, danach eine ohne Z mit Kennung; sie endet je beim Lesen des Mandanten, beim Prüfen und beim Übernehmen mit `IOException` und `Error` | `PERSISTENCE_UNAVAILABLE`, der `Error` unverändert; kein Zielaufruf und kein Quellenlauf im Mandanten, bis eine Übergabe gelingt; danach wirkt allein ihr Stand | allein `RuntimeException` sperrt | Unit |
| AE-18 | erfasste Abweisung einer ungültigen Bindung, gleichbleibende Übergabe | Bestand: früherer Stand bleibt wirksam | jede Abweisung sperrt | Unit |
| AE-19 | je Worker: der Aufruf endet einmal mit `IOException`, danach gelingt er | derselbe Worker ruft nach seiner Wartezeit erneut auf und bearbeitet die Arbeit; seine anderen Arbeiten laufen weiter; `ProvisioningWorker.runOnce` liefert 0 und der nächste Lauf arbeitet | je Worker: allein `RuntimeException` gefangen | Unit |
| AE-20 | je Worker mit eigenem Faden: der Aufruf endet mit einem Abbruch; beim `ArchiveTransport` auch die Lieferung des ersten von zwei Rückständen | der Faden endet mit gesetztem Zeichen, kein Nachfolger, `close` kehrt zurück | Abbruch wie eine andere Ausnahme behandelt | Unit |
| AE-21 | Start mit einer Umsetzung, die `IOException` wirft, je Komposition a) vor und b) nach dem Anlegen der Modulbindung, c) Abbruch wie a), d) nach Bindungsverlust; Gegenfälle: `RuntimeException`, gelungener Start | Ressourcen frei: Modulbindung beendet; bei `Basiskomposition` auch Verbindungen, Worker und Archivtransport; die Ausnahme erreicht den Aufrufer wie im Bestand, c) Ressourcen frei wie in a), danach Zeichen gesetzt, d) `PORT_UNAVAILABLE`; ein zweiter Start am selben Bestand gelingt; Gegenfälle wie im Bestand | je Komposition: allein `RuntimeException` gefangen | Unit |
| AE-24 | gelungene Übergabe mit Ziel Z, danach eine ungültige; das Erfassen der Abweisung endet mit `TransactionFailed` je Art, `IllegalStateException`, `IOException` und Abbruch, je für `OPERATOR_BINDING_INVALID` und `OPERATOR_BINDING_ACTOR_MISSING`; Gegenfall: Mandant beim Erfassen nicht mehr `ACTIVE` | `PERSISTENCE_UNAVAILABLE`, bei `CONFLICT` nach den Wiederholungen; der übernommene Stand bleibt gespeichert, diese Instanz gibt keine Zielbindung heraus, bis eine Übergabe gelingt; beim Abbruch Zeichen gesetzt; Gegenfall: Code des Mandanten und Sperre | allein `RuntimeException` sperrt | Unit |
| AE-33 | Eintragen der Module, am Zugang zum Verzeichnis, beim Lesen nach dem Eintragen und am Commit je eigener Lauf: a) `CONFLICT` einmal; b) `CONFLICT` bei jedem Versuch; c) `UNAVAILABLE`; d) `OUTCOME_UNKNOWN` (allein am Commit); e) die Bindung geht zwischen zwei Versuchen verloren; f) Verzeichnis nicht lesbar (am Zugang und beim Lesen) | a) der Start gelingt, zwei Durchläufe, eine Modulbindung, jedes Artefakt steht einmal im Verzeichnis; b) `PERSISTENCE_UNAVAILABLE` nach genau `TRANSACTION_MAX_ATTEMPTS` Durchläufen, kein Eintrag, Modulbindung beendet, ein späterer Start gelingt; c), d) und f) derselbe Code nach einem Durchlauf; e) `PORT_UNAVAILABLE`, kein weiterer Zugriff auf das Verzeichnis. Vor dem bestätigten Commit gibt `register` keinen Schreibweg frei | `register` wiederholt nicht; Grenze um eins verschoben; jede Art von `TransactionFailed` wiederholt; neue Bindung je Versuch; `CONFLICT` beim Lesen wird zu `ManifestUnreadable` | Unit |

**Beleglage vor dem Bau.** Bis zur Aufnahme nach der DoD ist kein Ablauf gefahren.

| Art | Zellen |
|---|---|
| Fangstelle am Code gelesen: gefangene Typen und Reihenfolge der Zweige | AE-15, AE-17, AE-19, AE-20 (`ArchiveTransport`), AE-21, AE-24, AE-33 a), b) und e) |
| Aus den gelesenen Stellen hergeleitet: Wirkung auf spätere Aktivierungen und Zielaufrufe, Ende des Fadens, verbleibende Ressourcen | die Folgen in AE-15, AE-17, AE-19, AE-20 und AE-21 |
| Bestand, voraussichtlich schon grün | AE-16 b) und c), AE-18, Gegenfälle in AE-21, AE-33 c), d) und f) |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-486` Nr. 1 b): Abbruch des Fadens, Wartezeit des Workers | AE-20, AE-19; Scheitern eines Mandanten: Bestand in `TenantRun` |
| `SPEC-336` Nr. 5 und Nr. 1: Sperre nach Fehlschlag, keine Sperre nach nicht erfasster Abweisung | AE-15; AE-16 |
| `SPEC-357` Nr. 3: gescheiterte Übergabe | AE-17, AE-18 |
| `SPEC-357` Nr. 5: keine Zielbindung nach einer Übergabe, die mit `PERSISTENCE_UNAVAILABLE` endete | AE-24 |
| `SPEC-428` Nr. 4: kein Worker läuft, nichts wird bedient | AE-21 |
| `SPEC-441` Nr. 2 e): bei `CONFLICT` neu ausführen, höchstens `TRANSACTION_MAX_ATTEMPTS` mal, danach und bei `UNAVAILABLE` oder `OUTCOME_UNKNOWN` `PERSISTENCE_UNAVAILABLE` | AE-33 a) bis d), für das Eintragen der Module |
| `SPEC-428` Nr. 8 a): Eintragen unter der Modulbindung, weitere Schreibvorgänge erst nach bestätigtem Commit | AE-33 |
| `SPEC-428` Nr. 4: `InitializationFailed` nennt Code und Gegenstand | Ausnahme: nicht Gegenstand (§1) |
| DoD Übernahmen / Arbeitsfäden / Start | AE-15 bis AE-18, AE-24 / AE-19 und AE-20 / AE-21 und AE-33 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat den Bau am 2027-01-01 erlaubt.

**Start** (`next` → `in-progress`), alle Bedingungen:

- [slice-833](../in-progress/slice-833-ausnahmen-an-den-ports-des-kerns-vollstaendig-einordnen.md) liegt in `done/`.
- Das unabhängige Planreview ist bestanden ([Nachschau](../../../reviews/2027-01-01-slice-833-834-835-nachschau.md),
  erfüllt). AE-33 kam danach aus slice-825 hinzu und ist gegen `SPEC-441` Nr. 2 e) und
  `SPEC-428` Nr. 8 a) gegengelesen (erfüllt).
- Kein anderer laufender Slice ändert eine der genannten Hauptdateien.

**Reihenfolge:** Die Folge ist
[slice-825](../done/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md),
slice-833, danach dieser Slice und daneben [slice-774](slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md)
und [slice-837](slice-837-pruefung-nach-dem-letzten-versuch.md).
[slice-569](slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md) folgt auf diesen Slice und
auf 774. 774 und 837 teilen mit ihm keine Hauptdatei. slice-833 ist fachlich keine Voraussetzung
und teilt keine Hauptdatei; gemeinsam sind
`soll.tsv`, Matrix und Stempel. Wer als Zweiter nach `main` geht, leitet sie neu ab; die Reihenfolge erspart das.

**Bindung nach außen:** Dieser Slice liegt vor dem ersten Release in `done/`
([Roadmap](../in-progress/roadmap.md#nächste-wellen), `wave-008-release`).

**Rückführungen:**

- `in-progress` → `next`: Die Übernahmen sind fertig, und Arbeitsfäden oder Start verlangen mehr als den Fang an den
  genannten Stellen, etwa einen Umbau der Worker. Dieser Teil geht dann als eigener Slice.
- `in-progress` → `open`: Eine Stelle der Zuordnung verlangt einen Ausgang, den kein Satz der Spezifikation nennt; der
  Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist grün, Review und Verifikation liegen vor, und die Closure-Notiz nennt
den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein weiter Fang am Worker verdeckt einen Programmfehler, der bisher den Faden beendete. AE-19 prüft die Wartezeit und
  den nächsten Aufruf; die Arbeit selbst meldet ihren Ausgang. — **Ausgang:** bei der Closure.
- Die Freigabe nach gescheitertem Start trifft Teile, die noch nicht angelegt sind. AE-21 prüft den Start vor und nach
  dem Anlegen der Modulbindung. — **Ausgang:** bei der Closure.
- Nach einem Abbruch während der Übernahme wiederholt niemand die Übergabe, und der Mandant bleibt gesperrt. Das ist
  der Ausgang nach `SPEC-336` Nr. 5 und `SPEC-357` Nr. 3; die nächste Übergabe hebt ihn auf. — **Ausgang:** bei der
  Closure.
- Nach einer nicht erfassten Abweisung warten auch Entzüge an Zielen in dieser Instanz bis zur nächsten gelungenen
  Übergabe. Das verlangt `SPEC-357` Nr. 5; wer es ändern will, ändert Nr. 2, Nr. 3 und Nr. 5 in einer eigenen
  Entscheidung. — **Ausgang:** bei der Closure.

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

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
`blf-engine`, `blf-process`, `blf-catalog`, `blf-security`, `open-iam-provisioning` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Einschlägig sind
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` und `BEO-ALL/weitere-einheit-nach-fadenabbruch`. Die übrigen
Einträge sichtet der Übergang nach `next/`.

Alle berührten Sub-Areas GF.
