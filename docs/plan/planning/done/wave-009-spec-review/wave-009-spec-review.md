# Welle wave-009-spec-review: Review der Spec-Dokumente

**Lifecycle:** Diese Datei entsteht bei der **Eröffnung** der Welle und liegt
flach unter `docs/plan/planning/`; bei Closure wandert sie per `git mv` nach
`done/` (neben ihre `wave-<Kennung>-results.md`). Der Zustand ist die
Verzeichnis-Position — kein Status-Feld. **Geplante Wellen bekommen noch keine
Datei:** Sie stehen in der Roadmap unter *Nächste Wellen* und nirgends sonst —
zwei Positionen, nicht drei.

**Zielmeilenstein:** kein Meilenstein-Bezug.

**Verantwortlich:** — (noch nicht benannt). **Datum:** 2026-11-29.

---

## 1. Welle-Ziel

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht.

Nach dieser Welle ist jede Anforderung, Qualitätsanforderung und Randbedingung des Lastenhefts samt den ihr
zugeordneten Stellen der Spezifikation und der Sicht einmal geprüft: Widersprechen sich die drei Dokumente? Verspricht
ein Satz mehr, als belegt ist? Steht im Lastenheft etwas, das keine Zusage ist? Prüft ein Kriterium oder Pflichtfall
jede Zusage? Kein HIGH ist offen, das nicht ein Slice in `open/` führt.

## 2. Trigger (Welle startet)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Regeln — ein Trigger ist **beobachtbar** dann, wenn ein *anderer*
Mensch ohne Rückfrage sagen kann, ob er eingetreten ist; ein Datum darf erwähnt
werden, aber nie Trigger sein. Und der **Start**-Trigger ist **kein Ergebnis
dieser Welle**: Steht er in der Slice-Liste unten, ist er falsch platziert.

- Auf `main` trägt [`spec/lastenheft.md`](../../../../spec/lastenheft.md) mindestens die Version 0.84.0; Spezifikation
  und Sicht gehören zu diesem Stand.

## 3. Closure-Trigger (Welle schließt)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht — der Trigger muss das *Mehr* gegenüber den
einzelnen Slice-DoDs benennen; kann er das nicht, liegt keine Welle vor.

- Alle Slices aus §4 liegen in `done/`.
- `make gates` ist grün.
- Je Review-Slice liegt ein Bericht unter `docs/reviews/`, und die Berichte decken zusammen jede Kennung `LH-FA-*`,
  `LH-QA-*` und `LH-RB-*` des Lastenhefts mit Befund oder Negativbefund.
- Kein Bericht führt ein offenes HIGH, das nicht ein Slice in `open/` führt. MEDIUM aus `slice-014` bis `slice-017`
  stehen in den Berichten; die Closure-Notiz der Welle nennt, was davon ein Slice wird.
- Closure-Notiz in `wave-009-spec-review-results.md`; sie entscheidet, ob der Abschnitt „Spec-Review“ des
  Reviewer-Leitfadens bleibt.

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
| [slice-011-review-leitfaden-spec](slice-011-review-leitfaden-spec.md) | Reviewer-Leitfaden für die Prüfung der Spec | Reviewer-Leitfaden |
| [slice-012-review-objektmodell-prozesse](slice-012-review-objektmodell-prozesse.md) | Review: Objektmodell, Regeln und Prozesse | [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich), [LH-FA-08](../../../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung), [LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [LH-FA-11](../../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen), [LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik), [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) |
| [slice-013-review-autorisierung-audit-mandanten](slice-013-review-autorisierung-audit-mandanten.md) | Review: Autorisierung, Audit, Mandanten und Pseudonymisierung | [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung), [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung), [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) |
| [slice-014-review-identitaeten-governance](slice-014-review-identitaeten-governance.md) | Review: Identitäten und Governance | [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität), [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung), [LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod), [LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen), [LH-FA-42](../../../../spec/lastenheft.md#lh-fa-42--rezertifizierung), [LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte), [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen), [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten), [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte), [LH-FA-48](../../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt), [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten), [LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) |
| [slice-015-review-provisionierung](slice-015-review-provisionierung.md) | Review: Provisionierung und Zielsysteme | [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), [LH-FA-28](../../../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel), [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel), [LH-FA-30](../../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele), [LH-FA-31](../../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel), [LH-FA-44](../../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) |
| [slice-016-review-lieferung-nachweis](slice-016-review-lieferung-nachweis.md) | Review: Lieferung und Nachweis | [LH-FA-13](../../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling), [LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom), [LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases), [LH-FA-18](../../../../spec/lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release), [LH-FA-19](../../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft), [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises), [LH-FA-23](../../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e), [LH-FA-26](../../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries), [LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen), [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) |
| [slice-017-review-qualitaet-randbedingungen](slice-017-review-qualitaet-randbedingungen.md) | Review: Qualitätsanforderungen, Randbedingungen und Rahmen | alle `LH-QA-*` und `LH-RB-*` |
| [slice-031-korrekturen-spec-review](slice-031-korrekturen-spec-review.md) | Korrekturen aus den Spec-Reviews | die Berichte von `slice-014` bis `slice-017` |

## 5. Abhängigkeiten

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

- Blockiert: keine Welle.
- Wird blockiert von: keiner Welle. Innerhalb der Welle liegt `slice-011` vor allen übrigen in `done/`;
  `slice-014` bis `slice-017` laufen gleichzeitig, `slice-031` danach.

## 6. Out-of-Scope für diese Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Eröffnung Schritt 1 — Out-of-Scope gehört zur
Zielsetzung: Was nicht ausdrücklich ausgeschlossen ist, dehnt die Welle, bis
der Closure-Trigger unerreichbar wird.

- Neue Messungen an Zielsystemen, Brokern oder Fremdwerkzeugen: Sie gehören in den Slice, der das Teil baut.
- Neue Zusagen und Funktionen, soweit sie nicht aus Befunden der Berichte oder aus Entscheidungen des Nutzers folgen:
  Ein Review prüft den Bestand.
- Die Gegenstände von `slice-006` bis `slice-010`: Sie bleiben in `open/`.
- Code, Build und Gates.
- Ein Folgelauf oder zweites volles Review: Die Nachschau gilt allein den behobenen Findings.
- Weitere Slices nach dem Start: Was außerhalb eines Gebiets liegt, geht an dessen Slice oder, ist er in `done/`, nach
  `open/` ohne Welle.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-traceability.md`
§Herkunfts-Anker für Steering-Loop-Regeln — dort die **Ruheort-Regel**: Die
beiden Zeiger unten sind so zu schreiben, wie sie vom Ruheort `done/` auflösen,
nicht vom Schreibort.

Ergebnis: [wave-009-spec-review-results.md](wave-009-spec-review-results.md).
Zähler: [Beobachtungs-Register](../observations/README.md).
