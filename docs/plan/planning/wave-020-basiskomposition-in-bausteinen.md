# Welle wave-020-basiskomposition-in-bausteinen: Basiskomposition in Bausteinen

**Lifecycle:** Diese Datei entsteht bei der **Eröffnung** der Welle und liegt
flach unter `docs/plan/planning/`; bei Closure wandert sie per `git mv` nach
`done/` (neben ihre `wave-<Kennung>-results.md`). Der Zustand ist die
Verzeichnis-Position — kein Status-Feld. **Geplante Wellen bekommen noch keine
Datei:** Sie stehen in der Roadmap unter *Nächste Wellen* und nirgends sonst —
zwei Positionen, nicht drei.

**Zielmeilenstein:** kein Meilenstein-Bezug.

**Verantwortlich:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Welle-Ziel

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht.

Die Basiskomposition besteht allein aus Bausteinen und verhält sich wie vorher. Jede E2E-Klasse startet nur, was ihre
Aussage fachlich braucht; die volle Anwendung startet genau eine Testklasse, `GanzerWegTest`. Eine Änderung trifft
danach nur die Testklassen, die den geänderten Teil starten. Bezug:
[LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[LH-QA-04](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[ADR-0037](../adr/0037-aufbau-der-referenzanwendung.md),
[ADR-0102](../adr/0102-teststufen-unit-integration-e2e.md).

## 2. Trigger (Welle startet)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Regeln — ein Trigger ist **beobachtbar** dann, wenn ein *anderer*
Mensch ohne Rückfrage sagen kann, ob er eingetreten ist; ein Datum darf erwähnt
werden, aber nie Trigger sein. Und der **Start**-Trigger ist **kein Ergebnis
dieser Welle**: Steht er in der Slice-Liste unten, ist er falsch platziert.

- Der Nutzer hat die Unterteilung am 2027-01-01 angeordnet.
- Der Plan des ersten Slice ist unabhängig geprüft:
  [Planreview](../../reviews/2027-01-01-slice-848-plan-review.md).

Die Welle wartet auf keine andere.

## 3. Closure-Trigger (Welle schließt)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht — der Trigger muss das *Mehr* gegenüber den
einzelnen Slice-DoDs benennen; kann er das nicht, liegt keine Welle vor.

- Alle Slices aus §4 liegen in `done/`.
- `Basiskomposition.kt` enthält nur Prüfungen ohne Verbindung, Zusammensetzung, Startfolge und Abschaltfolge.
- Auf dem zusammengeführten Stand startet allein `GanzerWegTest` die volle Anwendung, und kein E2E-Fall ist entfallen:
  Jeder Fall vom Beginn der Welle steht im letzten Lauf oder mit seinem Ziel in einem Plan.
- `make gates` und `make integration-test` sind auf diesem Stand grün, ebenso jedes E2E-Target, das die Closure nach
  `SPEC-542` Anm. 10 Nr. 6 c) schuldet.
- Die Ergebnisnotiz stellt je umgestellter Testklasse die Zahl der geladenen Hauptklassen vorher und nachher zusammen.

## 4. Slices in dieser Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine — der Zustand eines Slice ist sein
Lifecycle-Verzeichnis und wird hier **nicht** gespiegelt.

Die Kennung ist ein **Link auf die Slice-Datei**; `<lifecycle>` ist das
Verzeichnis, in dem sie gerade liegt (`open`, `next`, `in-progress` oder `done`).
Der Pfad nennt den Ort, keinen Status — er wird beim Übergang des Slice wie jeder
andere Link nachgezogen, und ein Link-Check meldet das fehlende Ziel, wenn es
vergessen wird.

| Slice | Titel | Bezug |
|---|---|---|
| [slice-848](done/slice-848-datenhaltung-und-regelkatalog-der-basiskomposition-herausloesen.md) | Datenhaltung und Regelkatalog der Basiskomposition herauslösen | [LH-QA-04](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) |
| [slice-849](open/slice-849-test-am-ganzen-als-regel-halten.md) | Einen Test am Ganzen als Regel halten | [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), [LH-QA-19](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) |
| [slice-850](in-progress/slice-850-objekte-und-regeln-der-basiskomposition-herausloesen.md) | Objekte und Regeln der Basiskomposition herauslösen | [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-03](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-QA-04](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) |
| [slice-851](open/slice-851-pseudonyme-der-basiskomposition-herausloesen.md) | Pseudonyme der Basiskomposition herauslösen | [LH-FA-33](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) |
| [slice-852](open/slice-852-identitaet-und-zugriff-der-basiskomposition-herausloesen.md) | Identität und Zugriff der Basiskomposition herauslösen | [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) |
| [slice-853](open/slice-853-prozesse-der-basiskomposition-herausloesen.md) | Prozesse der Basiskomposition herauslösen | [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) |
| [slice-854](open/slice-854-ablage-und-restore-der-basiskomposition-herausloesen.md) | Ablage und Restore der Basiskomposition herauslösen | [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit), [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) |
| [slice-855](open/slice-855-messaging-der-basiskomposition-herausloesen.md) | Messaging der Basiskomposition herauslösen | [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-03](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) |
| [slice-856](open/slice-856-provisionierung-der-basiskomposition-herausloesen.md) | Provisionierung der Basiskomposition herauslösen | [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung), [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) |
| [slice-857](open/slice-857-prozess-und-zugriffsklassen-schmal-starten.md) | Prozess- und Zugriffsklassen schmal starten | [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-33](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) |
| [slice-859](open/slice-859-test-am-ganzen-abschliessen.md) | Test am Ganzen abschließen | [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), [LH-QA-24](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e), [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) |
| [slice-860](open/slice-860-aussteller-abweisungen-herausloesen-und-szenarioklassen-schmal-starten.md) | Aussteller-Abweisungen herauslösen und Szenarioklassen schmal starten | [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-03](../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-07](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) |
| [slice-861](in-progress/slice-861-weg-des-tests-am-ganzen-vervollstaendigen.md) | Weg des Tests am Ganzen vervollständigen | [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit), [LH-FA-33](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) |

**Folge.** Slices einer Zeile laufen nebeneinander. Jede der 101 E2E-Testklassen steht in genau einem Plan.

| Nach | Slices |
|---|---|
| — | slice-848, slice-849 (nach Annahme von ADR 0253) |
| slice-848 | slice-850, slice-861 |
| slice-850 | slice-851, slice-852, slice-853, slice-860 |
| slice-852 | slice-856 |
| slice-852 und slice-853 | slice-855 |
| slice-851, slice-852 und slice-853 | slice-857; mit slice-861 auch slice-854 |
| alle übrigen | slice-859 |

slice-850 und slice-861 brauchen die Regeländerung zu `SPEC-283` Nr. 2 nicht. Alle Slices, die eine Klasse mit
Szenariokennung umstellen, brauchen sie.

**Ein Test am Ganzen, mehrere Fälle.** `GanzerWegTest` bleibt die einzige Testklasse an der vollen Anwendung. Ihr Weg
verteilt sich auf zwei Fälle, weil ein geschützter Wert eine übergebene Registry braucht und der Sollzustand mit ihr bis
`slice-246` keine Zuweisung schreibt; dazu kommt der Start am Altschema. Begründung:
[slice-861](in-progress/slice-861-weg-des-tests-am-ganzen-vervollstaendigen.md) §3.

## 5. Abhängigkeiten

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

- Blockiert: `wave-018-aufteilung-der-referenzanwendung`, soweit sie `Basiskomposition.kt` verschiebt (`slice-605`,
  `slice-606`, `slice-607`).
- Wird blockiert von: keiner Welle. Slices anderer Wellen, die dieselbe Datei ändern, nennt §4 des jeweiligen Plans.

## 6. Out-of-Scope für diese Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Eröffnung Schritt 1 — Out-of-Scope gehört zur
Zielsetzung: Was nicht ausdrücklich ausgeschlossen ist, dehnt die Welle, bis
der Closure-Trigger unerreichbar wird.

- Eigene Projekte für die Bausteine und getrennte Klassenpfade: `wave-018-aufteilung-der-referenzanwendung`.
- Ergebnisse unveränderter Testklassen übernehmen: `slice-843` und `slice-844`. Diese Welle verkleinert nur, was eine
  Klasse startet.
- Die Referenzanwendung als eigenständiger Dienst mit REST-Zugang: `slice-812` bis `slice-814`.
- Geändertes Verhalten der vollen Anwendung. Zeigt eine Umstellung einen Produktfehler, bekommt er einen eigenen Slice.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-traceability.md`
§Herkunfts-Anker für Steering-Loop-Regeln — dort die **Ruheort-Regel**: Die
beiden Zeiger unten sind so zu schreiben, wie sie vom Ruheort `done/` auflösen,
nicht vom Schreibort.

Offen bis zur Closure. Ergebnis: `wave-020-results.md`, Geschwister im Ruheort `done/`.
Zähler: Beobachtungs-Register unter `observations/`, eine Ebene über dem Ruheort.
