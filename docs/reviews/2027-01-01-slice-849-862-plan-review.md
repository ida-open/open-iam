# Review-Report: slice-849 bis slice-862 (Pläne) — 2027-01-01

**Review-Art:** Plan — Prüfung gegen Spezifikation, ADRs, Hard Rules und den Code, den die Pläne verschieben.

**Gegenstand:** Patch mit den Plänen `slice-849` bis `slice-862`, dem Wellendokument, der Roadmap und den Nachträgen in
`slice-458` und `slice-507` gegen `a8c61db83`.

**Skill:** `.harness/skills/reviewer.md` @ Version 19 (`6116ac154`) · **Modell:** claude-opus-5-6 · **Datum:**
2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen — es zitiert den Stand des Laufs und darf ihn festhalten.

**Eingangs-Kontext:**

- Die 14 Pläne, der Plan `slice-848`, Wellendokument und Roadmap
- Entwurf ADR 0253, [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md); `SPEC-283`, `SPEC-362`
  Nr. 6, `SPEC-386` Nr. 6, `SPEC-428`, `SPEC-542`
- [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme); `AGENTS.md` §3 und §4
- Code: `Basiskomposition.kt`, `ObjectComponent`, `AdoptOperatorBindings`, `Freigabe.kt`, `Referenzschema.kt`, die
  Testklassen des Quellsatzes `durchstich` und ihre Fixtures

**Tiefe:** `slice-850`, `slice-861` und `slice-862` vollständig. Die übrigen elf auf Schnitt, Abhängigkeiten,
Vollständigkeit und verlorene Aussagen. Gelaufen ist allein das Doku-Werkzeug auf dem angewendeten Patch (Exit 0, kein
Befund), direkt aufgerufen; der reguläre Lauf von `make docs-check-host` steht aus. Kein Testlauf, kein Gradle, keine
Mutation: Aussagen dazu beruhen auf Lesen.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | W4 verlangt eine übergebene Registry, W3 und W5 laufen heute ohne. Mit einer Registry ohne `role_assignment` schreibt der Sollzustand keine Zuweisung, und der Objektspeicher kennt den Typ `role` nicht. Sobald W4 im selben Aufbau steht, sind W3 und W5 rot; mit registrierter Rolle scheitern sie bis `slice-246`. | DoD A von `slice-861` | `slice-861` §3 · „Das pseudonymisierte Attribut kommt mit einem eigenen Typ, den der Test zusätzlich registriert. Die Rolle bleibt auf dem heutigen Weg“; `Basiskomposition.kt` · `readsRoleAssignments` | ja — `make keycloak-e2e-embedded` | Testaufbau am heutigen Code nicht baubar |
| F-2 | MEDIUM | W2 ist an der vollen Anwendung nicht baubar: Der Konstruktor kehrt erst nach `READY` zurück, vorher hat der Test keinen Port. Erreichbar ist nur die vorab übergebene `RuntimeBinding`; an ihr bleibt die genannte Mutation grün. | DoD C von `slice-861` | `slice-861` §3 · „Befehl vor `READY` und gleich danach“, „Bereitschaft vor der Initialisierung freigeben“ | ja — Mutation | Rote Mutation trifft den Fall nicht |
| F-3 | MEDIUM | Die Mutation „Betreiberbindung nicht an den Restore-Schritt geben“ ändert keine Erwartung von W9. Der Restore-Schritt setzt die übernommenen Bindungen zurück, W9 prüft das nicht. Die DoD-Zeile „jede Mutation ist rot“ ist so nicht erfüllbar. | `SPEC-386` Nr. 6 | `slice-861` §3 · „Löscheinträge nicht anwenden; Betreiberbindung nicht an den Restore-Schritt geben“ | ja — Mutation | Rote Mutation trifft den Fall nicht |
| F-4 | LOW | W8 schaltet „mit laufenden Workern“ ab und erwartet keine Verbindung. Nach der Zusage von `close` beendet der Aufrufer alle Worker außer denen der Prozesse vorher selbst. | KDoc von `close` | `slice-861` §3 · „Abschalten mit laufenden Workern“ | ja — `make keycloak-e2e-embedded` | Erwartung widerspricht der Zusage des Ports |
| F-5 | LOW | W7 löscht über `recordStores` und erwartet „keine Zeile“. Objekte, Beziehungen, Outbox und Audit liegen außerhalb dieser Speicher und behalten Zeilen. | `SPEC-441` | `slice-861` §3 · „keine Zeile von ihm, der erste unverändert“ | ja — `make keycloak-e2e-embedded` | Erwartung weiter als der geprüfte Weg |
| F-6 | MEDIUM | Die Regelstände liegen im Baustein Objekte, mehrere seiner Beiträge brauchen sie schon beim Bau: Rechtevorschau, Rechteprüfung der Änderung, Prozessauswertung. Der Plan nennt keine Baureihenfolge. Legt ein Beitrag eigene Regelstände an, prüft die Rechtevorschau gegen einen anderen Stand als die Objektkomponente. | DoD A von `slice-850` | `slice-850` §3 · „Beiträge anderer Teile, jeder darf fehlen“; `Basiskomposition.kt` · `RuleGraphCalculationPreview(stands` | ja — Unit-Fall | Eingang eines herausgelösten Bausteins fehlt im Plan |
| F-7 | MEDIUM | Der Tresor für die Löschung (`deletionVault`) und der Schlüsselport fehlen unter den Eingängen. Der Ausschnitt „Datenhaltung, Katalog, Objekte“ bekommt dann keinen Tresor; `ObjectDeletionCleanupDurchstichTest` prüft aber die Freigabe der Tresorverweise, und vier weitere Klassen übergeben einen Schlüsselport. | DoD C von `slice-850` | `slice-850` §3 · „Eingang: Datenhaltung, Regelkatalog, Autorisierung, Typen, Grenzen, Beobachtung, Korrelation“ | ja — `make e2e-embedded` | Eingang eines herausgelösten Bausteins fehlt im Plan |
| F-8 | MEDIUM | Der Ersatzbeleg für die Bindung des Aktivierungsports trägt nicht. In `GanzerWegTest` liegt die Aktivierung vor der Anlage; der Anzeigename entsteht aus dem Auftrag der Anlage. Fehlte die Bindung, bliebe der Test grün, und bestehende Objekte würden nach einer Aktivierung nie neu berechnet. | [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | `slice-850` §3 · „dass die volle Anwendung ihn bindet, belegt `GanzerWegTest` mit dem berechneten Anzeigenamen“ | ja — Mutation | Verdrahtungsbeleg geht bei Verkleinerung eines Tests verloren |
| F-9 | LOW | Die Fixtures sollen wahlweise die volle Anwendung oder den Ausschnitt bauen; einen gemeinsamen Typ dafür nennt der Plan nicht. `app.processes` ist an der einen ein Mitglied, am anderen eine Erweiterung. | DoD B von `slice-850` | `slice-850` §2 · „ohne Angabe baut sie bis zu ihrer Umstellung die volle Anwendung“ | ja — Übersetzung | Gemeinsamer Typ zweier Aufbauten fehlt |
| F-10 | LOW | Sechs der genannten Klassen nennen `Basiskomposition` im Quelltext nicht, zwei hängen nur über den Vorgabewert von `Freigabe` daran. `Freigabe.kt` und `Referenzschema.kt` fehlen in der Dateiliste; ohne sie ist C1 nicht erfüllbar. | DoD B und C1 von `slice-862` | `slice-862` §1 · „Die 13 Klassen rufen feste Werte an `Basiskomposition` ab“ | ja — C1 | Abhängigkeit über Vorgabewert übersehen |
| F-11 | MEDIUM | `ProzessTest` ist ohne Provisionierung eingeplant, prüft sie aber: Ziele je Mandant, Zahl der Aufträge in mehreren Fällen, Reihenfolge von Auftragsüberholung und Audit über einen Trigger. Nach dem Plan startet die Klasse vor `slice-856` und ist rot, oder ihre Auftragsprüfungen entfallen. | `slice-857`, „kein Fall und keine Prüfung entfällt“ | `slice-857` §3 · „`ProzessTest` \| Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse“; `ProzessTest.kt` · `iam_provisioning_order` | ja — `make e2e-embedded` | Testklasse einem zu kleinen Ausschnitt zugeordnet |
| F-12 | LOW | `slice-854` lässt offen, ob `ReplayStartupPostgresTest` die Provisionierung braucht. Der Code beantwortet es: Die Tabelle der Ausnehmungen und ihre Wiederanwendung gehören zu `open-iam-provisioning`. | `SPEC-362` Nr. 6 d) | `slice-854` §6 · „Gehört ihr Speicher zur Provisionierung, startet die Klasse erst mit dem Baustein aus slice-856“ | ja — Schemadatei des Moduls | Testklasse einem zu kleinen Ausschnitt zugeordnet |
| F-13 | LOW | `slice-860` und `slice-853` ändern beide `ReadBeforeChangePostgresTest.kt`, `slice-860` und `slice-855` beide `TenantContextPostgresTest.kt`. Weder Dateiliste noch §4 nennen das. | `AGENTS.md` §6 | `slice-860` §3 · „Beide übergeben bis zu ihrer Umstellung den vollen Aufbau ausdrücklich“ | nein — Review | Kollision paralleler Slices nicht genannt |
| F-14 | INFO | `slice-846` und `slice-847` sind in drei Plänen als Nachbarn genannt; auf dem geprüften Stand gibt es keine Dateien dazu. | Maintainability | `slice-854`, `slice-858`, `slice-862` §4 | nein | Verweis auf nicht vorhandenen Slice |

**Klassenweise Abdeckung.** F-7 und F-10 wiederholen Klassen aus dem Review zu `slice-848`. Gefordert ist deshalb nicht
nur die Einzelkorrektur: Jeder Baustein-Plan (`slice-850` bis `slice-856`, `slice-862`) führt die Konstruktorargumente
seiner heutigen Teile vollständig als Eingang oder Beitrag auf. F-11 und F-12 habe ich über alle Klassentabellen
gesucht; weitere Fehlzuordnungen habe ich nicht gefunden.

### Ersatztexte

**F-1, F-4, F-5, F-3** in `slice-861` §3 statt des Absatzes „Typen“:

> **Zwei Fälle.** `GanzerWegTest` hat zwei Fälle, beide an der vollen Anwendung. Der vorhandene Fall behält seinen
> Aufbau ohne Registry und deckt W3 und W5. Der zweite Fall läuft auf einer eigenen, leeren Datenbank
> (`installDerivedSchema`) mit einer Registry, die zusätzlich einen eigenen Typ mit pseudonymisiertem Attribut führt,
> ohne Rolle und ohne Keycloak; er deckt W1, W2, W4 und W6 bis W9. Beide Fälle gehen zusammen, sobald `slice-246` die
> registrierte Rolle trägt. Der Slice wartet darauf nicht.

W7, Spalte „Geprüft“:

> in keiner Modultabelle eine Zeile von ihm, der erste Mandant unverändert

W8, Spalten „Inhalt“ und „Geprüft“:

> Die übrigen Worker beendet der Test vorher, die Prozess-Worker laufen beim Abschalten noch | `close` meldet null
> laufende Aufrufe; ein neuer Aufruf endet mit `NOT_INITIALIZED`; keine Verbindung der Anwendung an PostgreSQL

W9, Ergänzung:

> Vor dem Restore übernimmt der Fall eine Betreiberbindung. Geprüft zusätzlich: Sie ist nach dem Wiederanlauf
> zurückgesetzt.

**F-2**, W2 in beiden Tabellen:

| W2 Bereitschaft | Aufruf an der vorab übergebenen `RuntimeBinding` vor dem Start und nach dem Start | vorher `NOT_INITIALIZED`, danach arbeiten Befehl, Abfrage und jeder Worker | Laufzeit nach dem Start nicht veröffentlichen | E2E |

Dazu: „Die Abweisung während des Starts belegen die Zellen S2 und K2 aus `slice-848`.“

**F-6**, `slice-850` §3 „Baustein Objekte“, Ergänzung:

> **Baureihenfolge.** Der Baustein legt zuerst Speicher, Regelstände und Auslöser an. Beiträge, die sie brauchen, sind
> Funktionen darüber; er wertet sie aus, bevor er die Objektkomponente baut. Es bleibt bei den zwei heutigen Instanzen
> der Regelstände: eine über dem Katalog der Worker, eine für die Laufzeit. Kein Beitrag legt eine eigene an.

**F-7**, `slice-850` §3, Satz „Eingang“:

> Eingang: Datenhaltung, Regelkatalog, Autorisierung, Typen, Grenzen, Beobachtung, Korrelation, der Tresorspeicher für
> die Löschung und wahlweise der Schlüsselport. Der Tresor ist auch am Ausschnitt erreichbar. Formen, Gleichheit und
> Läufe der Pseudonyme bleiben ein Beitrag und kommen mit `slice-851`.

**F-8**, `slice-850` §3 statt „belegt `GanzerWegTest` …“, dazu eine Zelle:

| U2 Aktivierungsport | volle Anwendung in `GeschuetzteBerechnungTest`: Objekt anlegen, danach Paket aktivieren, fällige Arbeit ausführen; dann beenden | das vorhandene Objekt ist neu berechnet; nach dem Ende `NOT_INITIALIZED` | Aktivierungsport nicht an den Worker binden; Bindung an die Initialisierung weglassen | Unit |

**F-9**, `slice-850` §3 „Ausschnitt“, Ergänzung:

> Die Fixtures sprechen gegen eine Schnittstelle im Testquellsatz mit den Ports, die sie nutzen. Der Ausschnitt erfüllt
> sie; für die volle Anwendung führt ein Adapter dieselben Teile unter denselben Schlüsseln. Der Adapter entfällt mit
> der letzten Umstellung.

**F-10**, `slice-862` §1 und §3:

> Betroffen sind die Klassen, deren aufgezeichneter Eingang `Basiskomposition` enthält. Direkt rufen sie
> `BrokerIntakePostgresTest`, `PostgresPseudonymVaultDurchstichTest`, `PseudonymKeyStoreDurchstichTest` und über
> `TenantPolicyGraphFixture` die beiden `TenantPolicy`-Klassen; über den Vorgabewert von `Freigabe`
> `ModelRecalculationPostgresTest` und `TenantModelPostgresTest`. Die sechs übrigen ändert der Slice nur, wenn die
> Aufzeichnung die Klasse bei ihnen zeigt.

Dateiliste dazu: `Freigabe.kt` (Vorgaben aus `Referenzwerte`) und, falls die Aufzeichnung es zeigt, `Referenzschema.kt`.

**F-11**: `ProzessTest` aus der Tabelle von `slice-857` in die von `slice-859` (DoD C, Dateiliste), dort mit:

| `ProzessTest` | Datenhaltung, Katalog, Objekte, Identität, Zugriff, Prozesse, Provisionierung |

`slice-859` wartet schon auf alle nötigen Bausteine; `slice-856` und `slice-857` behalten ihre Trigger und laufen weiter
nebeneinander.

**F-12**: `ReplayStartupPostgresTest` aus `slice-854` ebenso nach `slice-859`, mit dem zusätzlichen Teil
„Provisionierung“. Das Risiko in `slice-854` §6 entfällt.

**F-13**, `slice-850` §3, Zeile der Fixtures:

> `ReadBeforeChangePostgresTest` und `TenantContextPostgresTest` übergeben ab hier den vollen Aufbau ausdrücklich.
> `slice-860` ändert beide Dateien danach nicht.

## Antworten auf die Schwerpunkte

1. **Reihenfolge und Schnitt.** Der Schnitt trägt am heutigen Code. Kein Plan verschiebt Aufbau, Start, Bereitschaft
   oder Abschalten; offen ist allein die Baureihenfolge im Baustein Objekte (F-6).
2. **Aussagen und Ausschnitte.** Jede E2E-Testklasse steht in genau einer Tabelle. Zu klein sind zwei Ausschnitte (F-11,
   F-12), ein Ersatzbeleg trägt nicht (F-8). Pauschal mitgenommene Teile habe ich nicht gefunden.
3. **Nebeneinander.** Stimmt bis auf F-13. `slice-851`, `slice-852` und `slice-853` ändern in `Basiskomposition.kt`
   benachbarte Stellen; das ist Zusammenführungsaufwand, kein Hindernis. Mehr Parallelität ist bei `slice-862` möglich:
   Nur `IssuerRejectionPostgresTest` braucht ADR 0253, der Baustein und die festen Werte nicht.
4. **Zahl der Slices.** 14 sind nicht nötig. Ohne Nachteil zusammenlegen lassen sich `slice-857` mit `slice-858` (beide
   nur Testcode, gleiche Art der Änderung; der gemeinsame Slice wartet zusätzlich auf `slice-851`) und `slice-862` mit
   `slice-860` (beide klein; `slice-862` wartet dann auf `slice-850`). Das spart zweimal Review, Verifikation und
   E2E-Lauf. Die Bausteine selbst würde ich getrennt lassen, sonst wird das Review zu groß. Vorschlag, kein Befund.
5. **`slice-861`** wartet weder auf `slice-507` noch auf Welle 5, auch nicht mit den Ersatztexten.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Trennung von Objekten und Prozessen (O4 in `slice-850`) | geprüft, ohne Befund; die von den Objekten genutzten Auswertungs- und Ereignisklassen liegen in `blf.engine` |
| Die zwölf Klassen aus `slice-850` | geprüft, ohne Befund zur Zuordnung; keine nutzt Prozesse, Zugriff oder Provisionierung, Archiv und Nachschlageschlüssel sind dort reine Startangaben |
| Schnitt des Bausteins in `slice-862` | geprüft, ohne Befund |
| Umgebung für den zweiten Fall in `GanzerWegTest` | geprüft; `make keycloak-e2e-embedded` stellt den Schemagenerator schon bereit |
| `slice-849` gegen ADR 0253 | gelesen, ohne eigenen Befund; die Befunde zum ADR-Entwurf gelten auch für ihn |
| `slice-851`, `slice-852`, `slice-853`, `slice-855`, `slice-858`, `slice-859` | auf Schnitt, Abhängigkeit und Zuordnung gelesen, ohne Befund |
| Übrige Klassen aus `slice-857` | auf Aufträge und Ziele durchsucht, ohne Befund |
| Nachträge in `slice-458` und `slice-507`, Wellendokument, Roadmap | gelesen, ohne Befund |
| [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md), Referenzrichtung, Zeilenlänge, Verweise | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 7 |
| LOW | 6 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Testaufbau am heutigen Code nicht baubar · Rote Mutation trifft den Fall nicht ·
Erwartung widerspricht der Zusage des Ports · Erwartung weiter als der geprüfte Weg · Eingang eines herausgelösten
Bausteins fehlt im Plan · Verdrahtungsbeleg geht bei Verkleinerung eines Tests verloren · Gemeinsamer Typ zweier
Aufbauten fehlt · Abhängigkeit über Vorgabewert übersehen · Testklasse einem zu kleinen Ausschnitt zugeordnet ·
Kollision
paralleler Slices nicht genannt · Verweis auf nicht vorhandenen Slice

## Verdikt

| Slice | Verdikt |
|---|---|
| `slice-850` | blockiert, bis F-6, F-7 und F-8 eingearbeitet sind |
| `slice-861` | blockiert, bis F-1, F-2 und F-3 eingearbeitet sind |
| `slice-862` | baufertig, sobald `slice-848` in `done/` liegt und ADR 0253 angenommen ist; F-10 im selben Zug einsetzen |
| `slice-857` | blockiert, bis F-11 eingearbeitet ist |
| `slice-849`, `slice-851` bis `slice-856`, `slice-858` bis `slice-860` | kein blockierender Befund; F-12 und F-13 im selben Zug einsetzen |

**Merge-blockierend:** ja, für `slice-850`, `slice-857` und `slice-861`. Mit den Ersatztexten sind die
Befunde erledigt; eine weitere
Reviewrunde ist nicht nötig, wenn sie sinngleich übernommen werden.

**Übergabe:** Findings gehen an den Planner; die Finding-Klassen gehen zusätzlich in die Slice-Closure §7. Der Report
ersetzt keine Verifikation.

## Nachschau zum zusammengeführten Patch

**Gegenstand:** `02-final.patch` gegen `a8c61db83`; nur die fünf neuen Punkte in `slice-850`, `slice-854`, `slice-856`
und `slice-860`, gelesen gegen `Basiskomposition.kt`, `BlfModelComposition.kt`, `WorkerBinding.kt`,
`ArchiveTransport.kt`, `IdentityArchiveStartup.kt`, `SPEC-362` Nr. 6 und `SPEC-428` Nr. 8. Kein Testlauf, kein Gradle,
kein Lauf des Doku-Werkzeugs auf diesem Stand.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-15 | MEDIUM | Der Beziehungsspeicher entsteht laut Plan im Baustein Objekte, wird aber schon vor dem Regelkatalog gebraucht: Die Autorisierung bindet beim Bau die Principal-Sicht, diese liest das Verzeichnis, und das Verzeichnis bekommt die Beziehungen. Autorisierung und Regelkatalog sind zugleich Eingänge des Bausteins. In dieser Reihenfolge lässt sich die volle Anwendung nicht bauen. Der Tresorspeicher steht dazu einmal als Eingang und einmal unter „entstehen im Baustein“. | DoD A von `slice-850` | `slice-850` §3 · „übergebene Registry oder keine; sie entstehen im Baustein“; `Basiskomposition.kt` · `IdentityReadAuthorization(base, it.principals::resolveActor)` | ja — Übersetzung, Startfälle in `make test` | Eingang eines herausgelösten Bausteins fehlt im Plan |
| F-16 | LOW | `BlfModelComposition` ruft `WorkerBinding.bind` mit dem Worker der Neuberechnung. Mit der neuen Form übersetzt sie nicht mehr; der Plan schließt sie aus und nennt die Datei nicht. Ungenannt ist auch der eigene Loggername der Provisionierung, den heute allein die Überladung setzt. | `slice-850` §3 | `slice-850` §1 · „`BlfModelComposition` bleibt“; `WorkerBinding.kt` · `bind(it.errors, "open-iam.provisioning")` | ja — Übersetzung; Loggername nur im Review | Betroffene Datei fehlt im Plan |
| F-17 | LOW | Ohne Identität soll die Ablage „allein für Löschungen“ anwenden. Nach der Spezifikation bleiben Vermerke eines nicht gebundenen Moduls liegen, und die Initialisierung meldet sie. Der Plan lässt die Meldung aus und hat keine Zelle für den Ausschnitt ohne Identität. Betroffen ist allein der Ausschnitt. | `SPEC-362` Nr. 6 d), `SPEC-428` Nr. 8 | `slice-854` §3 · „Transport, Anwenden und Rückstand laufen dann allein für Löschungen“ | ja — Unit-Fall | Zusage ohne Zelle |

### Ersatztexte

**F-15**, `slice-850` §3, erste Zeile der Argumenttabelle:

| `ObjectPersistence`, `PostgresRelationStore`, `PostgresStandCauseStore`, `PostgresOutboxStore`, `PostgresPseudonymVault` | übergebene Registry oder keine; eigene Klasse `Objektspeicher`, die die Zusammensetzung nach der Datenhaltung und vor Autorisierung und Regelkatalog anlegt; Eingang des Bausteins |

„Baureihenfolge“, erster Satz:

> Die Speicher stehen vor Autorisierung und Regelkatalog, weil die Autorisierung mit Identität die Beziehungen liest.
> Der Baustein legt zuerst Regelstände und Ereignisschreiber an.

Dateiliste: `K/Objektspeicher.kt`, create. Ausgang des Bausteins zusätzlich: Regelstände der Worker,
Ereignisschreiber, Planung der Neuberechnung; `slice-852`, `slice-853` und `slice-855` nehmen sie entgegen.

**F-16**, `slice-850` §1 statt „`BlfModelComposition` bleibt“:

> `BlfModelComposition` bleibt bis auf den Aufruf von `WorkerBinding` unverändert

Dazu `K/BlfModelComposition.kt` in die Dateiliste und im Absatz zu `WorkerBinding`:

> Sie nimmt danach die Fehlerbehandlung eines Workers und den Namen seines Loggers entgegen; für die Provisionierung
> bleibt er `open-iam.provisioning`, sonst `blf.worker`. `WorkerErrorCompositionTest` hält jede Worker-Fabrik.

**F-17**, `slice-854` §3, letzter Satz zum Baustein Ablage:

> Ohne Identität gibt es kein Vermerkbuch: Transport und Rückstand laufen dann allein für Löschungen. Vermerke in der
> Ablage bleiben liegen, und die Initialisierung meldet jede gefundene Kategorie wie bei einem nicht gebundenen Modul.
> Lieferung, Rückstand und Anwenden der Vermerke gibt das jeweilige Modul als fertigen Beitrag; der Baustein nennt
> keinen Typ aus `iam.identity` oder `iam.provisioning`.

Neue Zelle:

| A5 Ohne Identität | Ausschnitt mit Ablage ohne Identität; in der Ablage liegen ein Löscheintrag und ein Vermerk | Löschung angewendet; Vermerk unverändert, seine Kategorie einmal gemeldet | Vermerke nicht abfragen | Unit |

### Ohne Befund

| Punkt | Ergebnis |
|---|---|
| Auswertung der Prozessschritte im Baustein Objekte (`slice-850`) | trägt: Die Klasse liegt in `blf.engine`, der Objektport braucht ihre Validierungen auch ohne Prozesse, und die Prozesse nehmen sie entgegen |
| `WorkerBinding` ohne Typen der Worker | trägt, außer F-16; eine Instanz je Anwendung bleibt, damit auch die gemeinsame Sperre |
| Betreiberbindung als eigene Klasse (`slice-856`) | trägt: Sie braucht allein Datenhaltung, den Speicher von `blf-security` und Betreiberangaben, und sie gehört auch ohne Provisionierung zum Restore-Schritt |
| Nachweis der Ausstellerschlüssel (`slice-860`) | trägt: Er braucht nur Arbeitstransaktion, Audit-Kette und beide Bereitschaften; der vorhandene Fall in `KompositionsStartTest` prüft beide an der vollen Anwendung |
| Zusammenlegung von 857 mit 858 und 862 mit 860 | Trigger und Klassen in den gelesenen Plänen stimmig |

### Verdikt der Nachschau

`slice-850` ist blockiert, bis F-15 eingearbeitet ist; mit dem Ersatztext ist er baufertig, eine weitere Runde ist
nicht nötig. `slice-854`, `slice-856` und `slice-860` haben keinen blockierenden Befund. F-16 und F-17 im selben Zug
einsetzen. Nachschau: 0 HIGH, 1 MEDIUM, 2 LOW.

**Klasse zum dritten Mal:** „Eingang eines herausgelösten Bausteins fehlt im Plan“. Die neuen Argumenttabellen decken
die Argumente ab, nicht den Zeitpunkt. Gefordert ist deshalb je Baustein-Plan zusätzlich die Angabe, welche Teile
schon vor ihm stehen müssen. In den hier gelesenen Plänen habe ich nur den Fall aus F-15 gefunden.
