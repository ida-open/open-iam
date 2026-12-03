# Slice slice-050: Vorrat der Verbindungen im Persistenzadapter

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance),
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) (Scope);
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-441` · `SPEC-514` · `SPEC-515` · `SPEC-530` · `SPEC-203` · `SPEC-004`

**Verantwortlich:** Claude Code (Maschine w1, Zweig `slice-050`)

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `blf-persistence-postgresql` nimmt die Verbindung einer Transaktion aus einem Vorrat fester Größe je
Replikat mit Wartegrenze (`SPEC-441` Nr. 2 h), `SPEC-514`, `SPEC-515`). Die Referenzanwendung und die
Skalierungsmessung laufen auf dieser Grundeinstellung statt auf einer Verbindung je Transaktion.

Anlass ist die Spec-Lücke aus der Skalierungsmessung (`docs/plan/adr/belege/0023/messbericht-slice-043.md` §9, Review
`2026-12-01-slice-043-verifikation.md` V-5, Archiv von `wave-010-durchstich`): Bei gleicher Quote lag der Durchsatz
zwischen 46 und 288 Aufträgen je Sekunde, je nachdem, wie die Komposition die Verbindungen verdrahtet. Die Spezifikation
legt die Quelle jetzt fest; dieser Slice zieht den Code nach.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Messung des Release-Gates in der Umgebung nach `SPEC-188` — `wave-008-release`; dieser Slice stellt nur die
  Grundeinstellung her, unter der gemessen wird.
- Lauf mit rechterelevanten Werten nach `SPEC-203` Nr. 2 b) — der Folge-Slice aus der Closure von `slice-043`; er misst
  einen anderen Bestand.
- Übriger Umfang von `blf-persistence-postgresql` (Speicher, Schemadatei, Mandantentrennung) — `wave-003-persistenz`.
- Verbindungen der Datenbank der Ablage (`SPEC-411` Nr. 7) — eigener Adapter, im Durchstich nicht verdrahtet.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `PostgresUnitOfWork` leiht je Transaktion eine Verbindung aus einem Vorrat von `PERSISTENCE_CONNECTIONS`
      (`SPEC-514`) oder aus der Verbindungsquelle der Komposition, prüft sie vor dem Verleihen, ersetzt eine
      unbrauchbare oder eine über `PERSISTENCE_CONNECTION_MAX_LIFETIME` (`SPEC-530`) und endet ohne freie Verbindung
      nach `PERSISTENCE_CONNECTION_WAIT` (`SPEC-515`) mit `UNAVAILABLE`; ein ungültiger Wert ist
      `INSTALLATION_CONFIGURATION_INVALID` (`SPEC-441` Nr. 2 h)); je Zusage ein Fall, rot unter Mutation.
- [x] Die Basiskomposition der Referenzanwendung verdrahtet den Vorrat in der Grundeinstellung; `make durchstich`,
      `make durchstich-keycloak` und `make durchstich-ganzer-weg` laufen grün.
- `make skalierungsmessung` läuft auf der Grundeinstellung und nennt die Größe des Vorrats im Protokoll
  (`SPEC-203` Nr. 2 e)): **entfallen als Liefer-Punkt, siehe §7** (Planänderung vom 2026-12-02, kein Kästchen).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist — keiner berührt: Der Slice ändert keine Datei unter
      `docs/developer` und nicht `harness/README.md`; die Zeile von `make skalierungsmessung` bleibt zutreffend.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-persistence-postgresql`: `PostgresConnectionPool`, `PersistenceSettings` | neu | Vorrat im Adapter selbst, ohne neue Abhängigkeit: feste Zahl Verbindungen bei der Initialisierung, Prüfung und Höchstalter vor dem Verleihen, Wartegrenze; ungültige Werte als `INSTALLATION_CONFIGURATION_INVALID` (`SPEC-441` Nr. 2 h)) |
| `blf-persistence-postgresql`: `PostgresUnitOfWork` | update | nur der Kommentar: Verbindung aus dem Vorrat oder der Quelle der Komposition |
| `blf-persistence-postgresql`: Tests (`PostgresConnectionPoolTest`, `PersistenceSettingsTest`, `PostgresUnitOfWorkTest`) | neu / update | je Zusage ein Fall, ohne Datenbank (Verbindungen als Attrappen) |
| `referenzanwendung`: `Basiskomposition` | update | baut den Vorrat in der Grundeinstellung aus dem Öffner, bietet `close()` und lässt die Leihe umhüllen (Messung) |
| `referenzanwendung`: Durchstich-Tests | update | schließen ihre Komposition, damit die Vorräte nicht über Testfälle anwachsen |
| `referenzanwendung`: Messaufbau (`Replikat`, `Steuerung`, `Verbindungen`) | update | die Variante `JE_TRANSAKTION` und der Vorrat der Messung entfallen; die Messung umhüllt die Leihe des Adaptervorrats; das Protokoll nennt Vorrat, Wartegrenze, Höchstalter, Fäden und Übernahme (`SPEC-203` Nr. 2 e)) |
| `tools/repo/skalierungsmessung.sh`, `repo.mk` | update | der Parameter der Varianten entfällt |

Je Zusage aus `SPEC-441` Nr. 2 h) der Fall, der unter ihrem Bruch rot wird (`PostgresConnectionPoolTest`,
`PersistenceSettingsTest`):

| Zusage | Fall | Bruch |
|---|---|---|
| (1) feste Größe, bei der Initialisierung geöffnet | nach dem Bau sind genau `n` Verbindungen geöffnet; `n` Leihen gleichzeitig gelingen, die `n+1`-te endet nach der Wartegrenze | Vorrat öffnet eine mehr oder erst bei der ersten Leihe |
| (1) Quelle der Komposition | `PostgresUnitOfWork` mit eigener Quelle nimmt die Verbindung aus ihr | Adapter öffnet eigene |
| (2) Rückgabe nach Commit und Rollback | Vorrat der Größe 1 bedient zwei Transaktionen nacheinander, eine endet mit Rollback, ohne weiteres Öffnen | Verbindung kehrt nicht zurück |
| (2) Prüfung vor dem Verleihen | `isValid` falsch: geschlossen, neu geöffnet | Prüfung entfällt |
| (2) Fehler der Verbindung bei letzter Verwendung | Fehler `08006` an der Verbindung, `isValid` wahr: ersetzt | Merker entfällt |
| (2) Höchstalter | Verbindung älter als der Höchstalter bei gültiger Prüfung: ersetzt, jüngere nicht | Altersprüfung entfällt oder `>=` statt `>` bei Gleichheit |
| (3) Wartegrenze | keine frei: `UNAVAILABLE` frühestens nach der Wartegrenze, nicht unbegrenzt | `poll` ohne Frist |
| Ungültige Werte | je Wert 0, negativ: `INSTALLATION_CONFIGURATION_INVALID` | Grenze `>= 1` / `> 0` verschoben |

Ansatz:

- Der Vorrat entsteht im Adapter selbst (kein Hikari o. ä.): keine neue Abhängigkeit, keine Prüfsumme nötig. Gründe:
  Die Zusagen sind klein, und die Prüfsumme einer Bibliothek würde keine der Zusagen belegen.
- Quelle der Komposition: `PostgresUnitOfWork(connections)` nimmt weiter eine beliebige Quelle; Prüfung und Höchstalter
  gelten im Vorrat des Adapters, Größe und Wartegrenze einer fremden Quelle legt die Komposition fest (`SPEC-441` Nr. 2
  h) (1)).
- Der Vorrat ist nicht threadgebunden und braucht keinen Hintergrundfaden; Prüfung und Ersatz geschehen beim Verleihen.

Nicht in diesem Slice (Plan-Ausgabe, Schritt 4): Änderung an `UnitOfWork` oder einer Port-Deklaration in `blf-api`;
Konfiguration der Werte aus Umgebung oder Datei (die Komposition reicht sie als Konstruktor-Parameter durch); Messung
des Release-Gates und Lauf mit rechterelevanten Werten (§1).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Closure von `wave-010-durchstich` liegt vor (`wave-010-durchstich-results.md`
in `done/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Vorrat verlangt eine Änderung an `UnitOfWork` oder einer
  anderen Port-Deklaration in `blf-api`; die gehört dann in einen eigenen Slice davor.
- `in-progress` → `open` (blockiert — Carveout?): `wave-003-persistenz` legt den Adapter anders an, als dieser Slice ihn
  braucht.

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

- Die Grundeinstellung von `PERSISTENCE_CONNECTIONS` ist kleiner als die Zahl der Fäden, die ein Replikat gleichzeitig
  Transaktionen führen lässt; dann misst die Skalierung das Warten am Vorrat statt der Arbeit — **Ausgang: weiter
  offen**, Register `BEO-ALL/vorrat-ohne-bindung-an-fadenzahl`, Träger
  [slice-049](../in-progress/slice-049-skalierungsmessung-mit-rechterelevanten-werten.md)
  (Fäden je Replikat im Protokoll).
  Die Grundeinstellung hat zehn Verbindungen und einen Faden je Replikat; das Risiko tritt bei dieser Zahl nicht auf,
  ein Messwert mit Protokoll im Repo liegt nicht vor.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang: eingetreten, geschlossen im Slice**: Der Review fand vier Stellen (F-1 bis F-3, F-5), die Fälle stehen
  (`c90f858`, `683b0a2`), die Verifikation hat 17 Mutationen rot gefahren; Evidenz in der Klasse.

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

- **Was hat funktioniert:** Bau (w1), Review (w2) und Verifikation (w3) liefen auf drei Maschinen. Die 33 Mutationen
  des Reviews fanden F-1 bis F-5; die Verifikation fuhr alle acht verlangten und neun weitere Mutationen, alle rot.
  Die drei Durchstich-Targets enden mit Exit 0 und `make gates` mit Exit 0 auf dem Stand der Verifikation.
- **Was ging anders als geplant:**
  - Planänderung 2026-12-02 (Architect): Der Liefer-Punkt „`make skalierungsmessung` läuft auf der Grundeinstellung und
    nennt die Größe des Vorrats im Protokoll“ entfällt aus §2. Der Messbericht mit Protokoll im Repo entfällt hier,
    weil die Messung mit rechterelevanten Werten und dem Vorrat als Größe in
    [slice-049](../in-progress/slice-049-skalierungsmessung-mit-rechterelevanten-werten.md) liegt; slice-050 liefert die
    Größe und die Grundeinstellung im Protokollkopf, die Zahlen des Bauers sind nicht belegt.
  - F-1 bis F-3 (MEDIUM): Obergrenze der Wartegrenze, Ersatz im Platz, doppelte Rückgabe, Rollback-Fehler der Rückgabe,
    Ausnahme von `isValid`, Abweisung nach `close` und Interrupt-Flag hatten keinen Fall; die Fälle stehen.
  - F-4 (MEDIUM) und F-5 (LOW): Die Frist der Prüfung vor dem Verleihen und die Geltung der Wartegrenze standen in
    keiner Spec-Stelle; `SPEC-441` Nr. 2 h) legt sie jetzt fest (`fe6a67e`), `CHECK_TIMEOUT_SECONDS` hält ein Fall.
  - Liefer-Punkt 3: Die Messung läuft laut Bauer auf der Grundeinstellung (262,6 gegen 353,3 Aufträge/s im Median,
    Quote 1,345 gegen 1,6). Das sind **Zahlen des Bauers ohne Protokoll im Repo**; Review und Verifikation haben sie
    nicht nachgemessen, und sie gelten hier nicht als belegt. Der Liefer-Punkt liegt bei `slice-049` (s. o.).
- **Berichte:** [Review](../../../reviews/2026-12-02-slice-050.md),
  [Verifikation](../../../reviews/2026-12-02-slice-050-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Eine Zusage der
  Form „höchstens X“ hat zwei Fälle, einen für die Untergrenze und einen mit oberer Schranke
  (`assertTimeoutPreemptively`); ohne sie hängt der Lauf unter einer verlängerten Frist statt rot zu werden (F-1, V-2).
  Eine Frist nennt den Weg, den sie begrenzt, in der Spezifikation (F-4); ein Wert des Verhaltens steht dort mit
  Kennung (F-5). **Benannte Spec-Lücke, geschlossen:** Frist der Prüfung und Geltung der Wartegrenze stehen in
  `SPEC-441` Nr. 2 h) (2) und (3); kein offener Punkt. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Benannte Grenzen (je mit Trigger):**
  - Prüfung und Öffnen zählen nicht in die Wartegrenze (`SPEC-441` Nr. 2 h) (3) in der Fassung von 2026-12-02); kein
    eingechecktes Fall hält das (V-1), ein Umbau auf eine Gesamtfrist bliebe grün. Trigger: ein Review findet einen
    solchen Umbau (ein Fall).
  - Einige Fälle warten ohne obere Schranke (Wartegrenze 50 ms ohne `assertTimeoutPreemptively`, V-2). Trigger: ein
    Lauf von `make test` bleibt an einem dieser Fälle hängen (ein Fall).
  - `closed` des Vorrats ist nicht `@Volatile` (M28 grün), und kein Fall führt mehrere Fäden durch den Vorrat. Trigger:
    ein Lauf führt mehr als einen Faden je Replikat durch den Vorrat (Fadenzahl, `slice-049`) oder ein Review findet
    einen Fehler am Vorrat unter Last (ein Fall).
  - Die Werte von `PersistenceSettings` entstehen allein über den Konstruktor (Review INFO-1); die Quelle (Umgebung,
    Datei) ist nicht gebaut. Träger: die Komposition der Anwendung in `wave-007-kompositionen`; die Zeile der Roadmap
    nennt „Referenzanwendung mit Basiskomposition und weiterer Komposition“, die Konfiguration von `SPEC-514`,
    `SPEC-515` und `SPEC-530` nennt sie nicht ausdrücklich. Trigger: die Eröffnung von `wave-007-kompositionen`.
  - INFO-4 (Ränder der Leihe nach `close`, Fehler an `Statement`, nicht zurückgesetzte Sitzungswerte, `Duration` über
    rund 292 Jahre) und INFO-5 (Schließen der Komposition ohne `finally` in zwei Durchstich-Tests) bleiben Hinweise
    ohne Aktion; sie wirken nur im roten Fall oder bei Werten, die niemand setzt.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-050.md`, kein Zähler gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-1 bis F-3, F-5, V-1; die Klasse ist verkörpert, siehe ihren `state.md`)
  - `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (Messzahlen ohne abgelegtes Protokoll; verkörpert)
  - `BEO-ALL/frist-deckt-nur-einen-teil-des-weges` (F-4; neu)
  - `BEO-ALL/vorrat-ohne-bindung-an-fadenzahl` (Risiko aus §6, V-4; neu)
  - Keine Klasse trifft: F-5 als eigene Klasse (die Konstante ohne Spec-Stelle ist mit F-4 geschlossen).
    `BEO-ALL/messaufbau-legt-offene-entscheidung-fest` ist der Anlass dieses Slice, kein neues Auftreten.
- **Folge-Slices:** Kein neuer Slice. Träger:
  [slice-049](../in-progress/slice-049-skalierungsmessung-mit-rechterelevanten-werten.md)
  (Messung mit Protokoll im Repo, Fäden je Replikat gegen die Größe des Vorrats), `wave-007-kompositionen` (Quelle der
  Konfiguration).
- **Validation:** nicht nötig. Der Slice ändert die Verbindungsführung des Adapters; ein End-Nutzer-Wert entsteht nicht.
- **Risiken aus §6:** beide mit Ausgang (siehe §6): weiter offen mit Register
  `BEO-ALL/vorrat-ohne-bindung-an-fadenzahl` und Träger `slice-049`; eingetreten und geschlossen (Fälle).
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig. Folge-Slice: `slice-049` liegt als Datei in
  `open/`; `wave-007-kompositionen` ist eine Wellenzeile. Register: die Dateien oben.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6;
`BEO-ALL/messaufbau-legt-offene-entscheidung-fest` ist der Anlass dieses Slice.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
