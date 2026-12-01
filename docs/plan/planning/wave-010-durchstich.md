# Welle wave-010-durchstich: Dünner Durchstich der Referenzanwendung

**Lifecycle:** Diese Datei entsteht bei der **Eröffnung** der Welle und liegt flach unter `docs/plan/planning/`; bei
Closure wandert sie per `git mv` nach `done/` (neben ihre `wave-<Kennung>-results.md`). Der Zustand ist die
Verzeichnis-Position — kein Status-Feld.

**Zielmeilenstein:** M3.

**Verantwortlich:** Claude Code (Zweig `main`). **Datum:** 2026-12-01.

---

## 1. Welle-Ziel

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht.

Die Referenzanwendung führt einen dünnen Weg von vorn bis hinten aus: Eine Identität anlegen und ändern, eine eigene
Regel der Anwendung weist ihr eine Rolle zu, und die Rolle wird in Keycloak angelegt und wieder entzogen. Daran zeigt
sich, ob die Spezifikation stimmig ist; was nicht trägt, ändert sich im selben Slice zusammen mit dem Code. Je Slice
gibt es ein Review, eine zweite Runde nur bei HIGH.

Beobachtungs-Register bei der Eröffnung gesichtet: Alle Einträge mit mindestens drei Belegen sind verkörpert. Unter der
Schwelle berühren `BEO-ALL/zugesagte-handlung-ohne-port` (2×) und `BEO-ALL/zugesagte-grenze-als-verstellbarer-default`
(2×) den Gegenstand; sie stehen in den Slices als Risiko.

## 2. Trigger (Welle startet)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Regeln — ein Trigger ist **beobachtbar** dann, wenn ein *anderer*
Mensch ohne Rückfrage sagen kann, ob er eingetreten ist; ein Datum darf erwähnt
werden, aber nie Trigger sein. Und der **Start**-Trigger ist **kein Ergebnis
dieser Welle**: Steht er in der Slice-Liste unten, ist er falsch platziert.

- `slice-003` liegt in `done/`.

## 3. Closure-Trigger (Welle schließt)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht — der Trigger muss das *Mehr* gegenüber den
einzelnen Slice-DoDs benennen; kann er das nicht, liegt keine Welle vor.

- Alle Slices aus §4 liegen in `done/`.
- Ein `make`-Target, das in dieser Welle entsteht, fährt den ganzen Weg auf einem frischen Klon gegen PostgreSQL und
  Keycloak aus Docker Compose mit per Digest gepinnten Images: anlegen, Regel, Rolle, provisionieren, entziehen.
- Jede Abweichung zwischen Code und Spezifikation, die der Weg gezeigt hat, ist auf `main` entschieden: Spezifikation
  geändert, Folge-ADR oder Carveout.
- Der Messbericht mit mehreren Mandanten aus `slice-040` liegt vor, und die Folge für die Skalierungszusage ist
  entschieden.
- Closure-Notiz `wave-010-durchstich-results.md` liegt in `done/`.

## 4. Slices in dieser Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine — der Zustand eines Slice ist sein
Lifecycle-Verzeichnis und wird hier **nicht** gespiegelt.

| Slice | Titel | Bezug |
|---|---|---|
| [slice-039](done/slice-039-identitaet-bis-zur-datenbank.md) | Identität anlegen und ändern bis zur Datenbank | [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |
| [slice-040](in-progress/slice-040-eigene-regel-weist-rolle-zu.md) | Eigene Regel weist eine Rolle zu; Messung mit mehreren Mandanten | [LH-FA-03](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-QA-06](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) |
| [slice-041](in-progress/slice-041-rolle-in-keycloak.md) | Rolle in Keycloak anlegen und entziehen | [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-25](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) |

Reihenfolge: `slice-039`, dann `slice-040` und `slice-041` nebeneinander; `slice-041` schließt erst nach `slice-040`.

## 5. Abhängigkeiten

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

- Blockiert: `wave-002-ports` und `wave-003-persistenz`; ihre Ports und ihr Schema bauen auf dem auf, was der Durchstich
  gezeigt hat.
- Wird blockiert von: `slice-003` aus `wave-001-geruest-und-gates`. Die übrigen Slices von `wave-001` laufen daneben.

## 6. Out-of-Scope für diese Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Eröffnung Schritt 1 — Out-of-Scope gehört zur
Zielsetzung: Was nicht ausdrücklich ausgeschlossen ist, dehnt die Welle, bis
der Closure-Trigger unerreichbar wird.

- Weitere Connectoren und führende Quellen, Governance, Prozesse und Messaging-Broker.
- Weitere Kompositionen; gefahren wird allein die Basiskomposition.
- Vollständige Ports: Es entsteht, was der Weg aufruft; `wave-002-ports` vervollständigt sie.
- Release-Gates, Publikation und die Latenzmessung bei großem Bestand (`slice-036`).
- Werkzeuge für Schema-Migrationen.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-traceability.md`
§Herkunfts-Anker für Steering-Loop-Regeln — dort die **Ruheort-Regel**: Die
beiden Zeiger unten sind so zu schreiben, wie sie vom Ruheort `done/` auflösen,
nicht vom Schreibort.

Offen; Ergebnis und Zeiger auf das Beobachtungs-Register entstehen bei der Closure.
