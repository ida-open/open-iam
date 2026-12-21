# Review-Report: slice-308 — ADR-0149 und Spezifikation R2 — 2026-12-21

**Review-Art:** gemeinsames Design- und Plan-Review der präzisen technischen Entscheidung und Spezifikation.

**Gegenstand:** [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) Proposed und
SPEC-460 Nr. 12 im auf `89efaf251` anwendbaren Entwurf R2.
Patch SHA-256 `9531ed480c997bcb26dc82664e29c055c5c198444fb8b095fb61be35a00e1f2e` persönlich
nachgerechnet. `git apply --check` auf dem angegebenen Stand war erfolgreich.
Vorreview R1 ohne Befunde; R2 enthält die abschließenden tatsächlichen Verifikationsbezüge.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · <!-- d-check:ignore (Adopter-spezifischer Skill-Pfad) -->
**Modell:** OpenAI Codex · **Datum:** 2026-12-21

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- slice-308 §§1–3 und §5 mit den sechs besonders bezeichneten Kausalbelegpflichten im ersten Lieferpunkt.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-01](../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
  [LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme).
- SPEC-005, SPEC-082, SPEC-186, SPEC-253, SPEC-383, SPEC-384, SPEC-385, SPEC-460, SPEC-461,
  SPEC-054 bis SPEC-057, SPEC-542. ARC-019, ARC-082, ARC-083. Die Produktverträge von
  [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md)
  und die vorherigen angenommenen Nachweisketten, insbesondere
  [ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md) und
  [ADR-0148](../plan/adr/0148-vollstaendiger-konstruktiver-prozessnachweis.md).
- AGENTS.md §§3–6, harness/conventions.md §Kritikalität von DoD-Punkten, v7.0.0 ·
  `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation und `regelwerk/modul-11-verification.md`
  §Bewusstes Brechen für DoD-Testbehauptungen.
- Unabhängige Zwischenverifikation, Nachschau, Formvorlauf und Gesamtbericht vom 2026-12-21;
  der Gesamtbericht erfasst den tatsächlich gebauten integrierten Produktstand mit bestandenem Gate-,
  Integrations- und Matrixlauf. Vorreview des gemeinsamen Normtexts R1.

## Findings

Keine HIGH-, MEDIUM-, LOW- oder INFO-Findings.

## Gemeinsamer Norm- und Belegabgleich

SPEC-460 Nr. 12 ist gegenüber dem vorgeprüften R1 wörtlich unverändert.
[ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) R2 ergänzt die tatsächliche
abschließende technische Evidence, den integrierten Stand und die Referenz auf den angenommenen Prozessnachweis.
Der Entwurf betrifft in den sechs Tabellenzeilen weiterhin genau die besonderen Kausalbeleggegenstände des ersten
Lieferpunkts. Der Gesamtbericht bestätigt die vollständigen lokalen Ketten auf dem tatsächlich gebauten
integrierten Stand und die wiederholten regulären fachlichen Orakel, je Gegenstand:

| Gegenstand | Normative Zuordnung | Abgleich mit unabhängig bestätigtem tatsächlichen Umfang |
|---|---|---|
| Quellenabhängige Attributnamensform | SPEC-460 Nr. 12 a), [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) Nr. 1 N1 | Quellen-, Namens- und Kontextbindung zum wirklichen Ausdrucksknoten, zulässige/abgewiesene Werte und konkreter Fehlerort, tatsächliche reguläre Reader-Einstiege und Konsumformen. |
| Namensform des Wirkungsziels | Nr. 12 b), N2 | Tatsächlich gelesene und geprüfte Kennung bis zum gebildeten Wirkungs- und Paketwert und zur im Typregister gelesenen Deklaration. Reguläre Namens- und Formfälle. |
| Konkrete Enum-Domäne | Nr. 12 c), D | Eine konkrete Feldquelle mit Art und Feld, vollständige endliche Wertelistenrelation und wirksame Mitgliedschaftsbindung in der normalen Typprüfung; reguläre Annahme und verortete Abweisung. |
| Datensatzwert `state` | Nr. 12 d), F1 | Konkreter regulärer ACCESS_REQUEST-Falldatensatz mit tatsächlicher Art, Kennung, Feldsatz, typisierter Lesung und ausgewertetem Ergebnis. |
| Datensatzwert `offerId` | Nr. 12 e), F2 | Dieselbe tatsächlich gebaute und beobachtete Feldwertkette mit eigener UUID-Wertrelation. |
| Datensatzwert `relationTypeId` | Nr. 12 f), F3 | Dieselbe tatsächlich gebaute und beobachtete Feldwertkette mit eigener TEXT-Wertrelation. |

Die drei lokalen Feldwertbelege enthalten passende, andere und fehlende Werte und den separat beobachteten
fachlichen Ausgang bei unzutreffender Prüffallerwartung. Die neue Festlegung hält genau diese konkrete
Wert-/Ergebnisbindung und die tatsächliche reguläre Policy-Feldquelle. Die tatsächliche Formprüfung bindet
alle betreffenden Quellen, Erzeuger, Verbraucher, Wertträger und wirksamen Brücken. Die vier zusätzlichen
neutralen technischen Formbefunde belegen die trennende Formprüfung. Die unabhängige fachliche Relation und
regulären Orakel sind zusätzlich verpflichtend. Die sechs konkret bezeichneten Zusagen und der tatsächliche
Umfang der jeweiligen Belegform entsprechen einander vollständig.

Die im ADR-Kontext aktualisierten Zahlen und Stände stimmen mit dem unabhängigen Gesamtbericht überein.
Der frühere Formvorlauf mit zusätzlichem Sollbefund ist korrekt vom nun tatsächlich erfolgreichen Sensor
abgegrenzt. Der integrierte Lauf bestätigt je JDK 3521 Formen ohne Befund, 2625 frühere Formen exakt
unverändert und 896 zusätzliche Formen, zwölf bisherige und vier zusätzliche neutrale Befunde wie erwartet.
Das gesicherte Manifest mit SHA-256 `e792938c2024feb9b66d1e70c645cdb5990e4e618c4b8e083831acf06f6aad83`
wurde im Review selbst nachgerechnet. Alle 16 gesicherten Berichtdateien stimmen mit ihrem jeweiligen
Prüfsummeneintrag überein. Das tatsächliche Lauf-Log bestätigt beide Formprüfungen, 592 bestandene
Vertragsfälle, fünf gelaufene Generator-/Integrationseinheiten und 3011 Fälle mit Kennung ohne Formbefund.
Der Gesamtbericht hält außerdem 119/119 PostgreSQL-Vertragsfälle fest. Die regulären belegten Unit-Matrizen,
Sensorausgänge, tatsächlich ausgeführten Integrationseinheiten und Matrixlage sind im aktualisierten ADR
als solche ausgewiesen. Der unabhängige Gesamtbericht im Patch stimmt bytegleich mit dem übergebenen
Bericht überein. Der tatsächlich vorliegende Diff von `3a871f01a` bis `89efaf251` enthält ausschließlich
Planning- und Review-Dokumente. Die Produkt-, Test- und Durchstichquellen bleiben damit identisch zum
unabhängig beurteilten integrierten Stand.

## Erhaltung des normativen Umfangs

Die bisherige gemeinsame DSL-Entscheidung, Positivliste, Fehlerform, Auswertungs- und Ressourcenregeln sowie
alle Sicherheits-, Port-, Mandanten-, Audit-, Speicher- und Freigabezusagen bleiben normativ erhalten.
Der gemeinsame Entwurf enthält die vollständige ausdrücklich abgegrenzte Nachweisform für genau die sechs
oben zugeordneten besonderen Belegpflichten. Die übrigen konkreten regulären Typ-, Namens-, Sammlungs-,
Datumsauswertungs-, Handler- und Datensatzfälle bleiben vollständig geschuldet. Die unabhängige Verifikation
und technische Formprüfung bleiben gemeinsam verpflichtend, mit dem vollständigen früheren Prozessformkreis
und seinen bestehenden Ortsregeln.
[ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) Nr. 4 wahrt die Verträge der
vorherigen Relationsauswertung
(slice-377), historischen Schutzwirkung
([ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md), slice-545) und des
vollständigen Prozessnachweises
([ADR-0148](../plan/adr/0148-vollstaendiger-konstruktiver-prozessnachweis.md), slice-289). Die regulären Vorläufe
dieser früheren Belegketten sind am neuen kombinierten Stand
wiederholt, ihre weitere Abschlussabnahme bleibt verbindlich. Die übrigen Kausal-, Rotbeleg-, Security-,
Datenschutz-, Port-, PG-, E2E-, Gate-, Stempel-, Matrix-, Release- und sonstigen DoD-Pflichten gelten fort.
Das Lastenheft, die allgemeinen Harness-Regeln und die angenommenen Entscheidungen werden durch den Patch
inhaltlich nicht verändert. Der neue Normtext ist eine technische Konkretisierung der bestehenden Zusagen
und ihrer konkreten Prüfform. Die Baseline-Module 11 und 13 bleiben ausdrücklich maßgeblich. Eine allgemeine
Ausnahme für unbestätigte Testbehauptungen oder andere DoD-Punkte entsteht dadurch nicht.

Der wörtlich unveränderte Spec-Normtext enthält keine Deckenverletzung. Der Querverweisabgleich aus R1
(`SPEC-460`, `SPEC-253`, `SPEC-383`, `SPEC-384`, `SPEC-385`, `SPEC-461`, `attr`, `attributeId`, `state`,
`offerId`, `relationTypeId`, `SPEC-082`, `SPEC-005`, `SPEC-542`) gilt weiter. Die neuen integrierten Verträge
SPEC-005 Nr. 7 und SPEC-082 sowie [ADR-0148](../plan/adr/0148-vollstaendiger-konstruktiver-prozessnachweis.md)
tragen den ausdrücklich erhaltenen Prozessnachweis. Das Feld
`Schärft:` führt den tatsächlichen Zusatz und dessen fachliche Bezüge. R2 führt den Status Proposed im
ADR und Index, die Entscheidungs-, Berichts- und Spezifikationsbezüge lösen im Entwurf auf. Die Historie
enthält noch keine Annahmezeile. Der Patch ändert keine Produkt- oder Testdatei, keinen Sensorvertrag und
keine andere normative Spec-Stelle. Die regulären fachlichen Grenz- und Folgeslice-Verträge gelten fort.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md`, referenzierte Anforderungen | geprüft, ohne Befund |
| `spec/specification.md`, Diff und berührte weitere Festlegungen | geprüft, ohne Befund |
| `spec/architecture.md`, betroffene Vertragsgrenzen | geprüft, ohne Befund |
| `docs/plan/adr/`, [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md), ADR-Index und berührte Entscheidungen | geprüft, ohne Befund |
| slice-308 §§1–3 und §5 / zuvor betroffene weitere offene Planpflichten | geprüft, ohne Befund |
| `docs/reviews/`, übergebene unabhängige Belege gegen die beanspruchte Reichweite | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

Gemeinsamer abschließender Review des technischen Entwurfs R2 ohne blockierenden Sachbefund. Die tatsächliche
unabhängige Bestätigung der konkret abgegrenzten sechs vollständigen konstruktiven Nachweisketten liegt vor.
[ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) und die zugehörige
Spezifikation R2 können gemeinsam zur ausdrücklichen Annahme vorgelegt werden.
Bis zu dieser Annahme gilt die vorherige besondere Belegform. Der reguläre PG-/Keycloak-E2E-Durchstich am
endgültigen Lieferstand, dessen exakter Gate-Nachweis und die vollständige unabhängige Lifecycle-Closure
bleiben geschuldete Abnahmebedingungen. Dieser Bericht erteilt keine Slice-Closure.

**Übergabe:** Operatorentscheidung über den gemeinsam reviewten R2-Entwurf; anschließend Umsetzung der
angenommenen technischen Entscheidung in Plan und Normen sowie Abschluss des regulären Nachweiswegs.
Der unabhängige Verifier führt den Abschlussabgleich. Eigene schwere Läufe oder Repo-Änderungen waren
für das Normreview nicht erforderlich.
