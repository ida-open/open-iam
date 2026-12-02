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
Regel der Anwendung entscheidet, ein Prozess desselben Pakets weist ihr danach eine Rolle zu, und die Rolle wird in
Keycloak angelegt und wieder entzogen. Daran zeigt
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
- Die Folge aus dem Messbericht von `slice-043` für die Skalierungszusage ist auf `main` entschieden: Lastenheft oder
  Spezifikation geändert, Folge-ADR oder Folge-Slice. Verlässt `slice-043` die Welle nach §5, entfällt dieser Punkt.
- Closure-Notiz `wave-010-durchstich-results.md` liegt in `done/`.

## 4. Slices in dieser Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine — der Zustand eines Slice ist sein
Lifecycle-Verzeichnis und wird hier **nicht** gespiegelt.

| Slice | Titel | Bezug |
|---|---|---|
| [slice-039](slice-039-identitaet-bis-zur-datenbank.md) | Identität anlegen und ändern bis zur Datenbank | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |
| [slice-040](slice-040-eigene-regel-weist-rolle-zu.md) | Eigene Regel berechnet ein Attribut; dauerhafte Neuberechnung | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) |
| [slice-041](slice-041-rolle-in-keycloak.md) | Rolle in Keycloak anlegen und entziehen | [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) |
| [slice-042](slice-042-prozess-weist-rolle-zu-und-entzieht.md) | Ein Prozess der Anwendung weist die Rolle zu und entzieht sie | [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) |
| [slice-043](slice-043-skalierungsmessung-der-neuberechnung.md) | Skalierungsmessung der Neuberechnung | [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) |
| [slice-044](slice-044-ganzer-weg-als-ein-target.md) | Der ganze Weg der Referenzanwendung als ein Target | [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) |

Reihenfolge und Nebeneinander:

- `slice-039` zuerst; danach laufen `slice-040` und `slice-041` nebeneinander.
- Nach `slice-040` laufen `slice-042` und `slice-043` nebeneinander, und `slice-041` läuft weiter daneben; es wartet
  auf keinen der drei, die Naht zu `slice-042` ist der Vertrag `DesiredStateParticipant`.
- `slice-044` kommt nach `slice-040`, `slice-041` und `slice-042`; auf `slice-043` wartet er nicht.

## 5. Abhängigkeiten

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

- Blockiert: `wave-002-ports` und `wave-003-persistenz`; ihre Ports und ihr Schema bauen auf dem auf, was der Durchstich
  gezeigt hat.
- Wird blockiert von: `slice-003` aus `wave-001-geruest-und-gates`. Die übrigen Slices von `wave-001` laufen daneben.
- `slice-043` wird zusätzlich blockiert von einer Entscheidung des Menschen: `spec/specification.md` legt für die
  Skalierungsmessung Zahl der Mandanten, Arbeit je Auftrag, Rechterelevanz und Fäden je Replikat fest (`slice-043` §4).
  Liegt das nicht auf `main`, wenn alle übrigen Slices aus §4 in `done/` liegen, verlässt `slice-043` die Welle nach
  `open/` ohne Welle, mit Zeile im Drift-Log, und der vierte Closure-Punkt entfällt mit ihm.

## 6. Out-of-Scope für diese Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Eröffnung Schritt 1 — Out-of-Scope gehört zur
Zielsetzung: Was nicht ausdrücklich ausgeschlossen ist, dehnt die Welle, bis
der Closure-Trigger unerreichbar wird.

- Weitere Connectoren und führende Quellen, Messaging-Broker und Prozess-Adapter (Workflow-Engine).
- Governance über die Zuweisungsschranke hinaus: Zugriffsanfragen und Genehmigung, Funktionstrennung, Rezertifizierung,
  Vorlage und Freigabe von Rollen und die direkte Zuweisung. Aus `open-iam-access` entsteht allein die Schranke im
  Umfang des Wegs (`slice-042`).
- Prozesse über einen dünnen Weg hinaus. Zugelassen ist allein: Auslöser `ObjectChanged.v2`, die Schritte
  `EVALUATE_RULE`, `BRANCH` und `APPLY_COMMAND` mit `ASSIGN_ROLE` und `END_ASSIGNMENT`, der Zustand der Instanz in der
  Datenhaltung und ihre Ausführung durch den Worker des Kerns. Ohne diesen Weg erreicht die Welle ihren Closure-Trigger
  nicht: Eine Zuweisung aus dem Regelkatalog entsteht nach der Spezifikation allein über einen Prozess (`SPEC-225`
  Nr. 7 a), `SPEC-309` Nr. 4, `SPEC-401`), und eine Regel führt keine Folgeaktion aus (`SPEC-186` Nr. 4). Engine und
  Broker braucht er nicht: Ohne Prozess-Adapter führt das Framework Prozesse selbst aus
  ([ADR-0021](../../adr/0021-workflow-engine.md) Nr. 1), und ohne Messaging-Adapter entsteht die Instanz im Commit der
  Mutation (`SPEC-454` Nr. 7, `SPEC-492` Nr. 3).
- Weitere Kompositionen; gefahren wird allein die Basiskomposition.
- Vollständige Ports: Es entsteht, was der Weg aufruft; `wave-002-ports` vervollständigt sie.
- Release-Gates, Publikation und die Latenzmessung bei großem Bestand (`slice-036`).
- Werkzeuge für Schema-Migrationen.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-traceability.md`
§Herkunfts-Anker für Steering-Loop-Regeln — dort die **Ruheort-Regel**: Die
beiden Zeiger unten sind so zu schreiben, wie sie vom Ruheort `done/` auflösen,
nicht vom Schreibort.

Ergebnis: [wave-010-durchstich-results.md](wave-010-durchstich-results.md).
Zähler: [Beobachtungs-Register](../observations/README.md).
