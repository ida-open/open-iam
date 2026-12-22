# Review-Report: slice-308 — ADR-0149 und Spezifikation R1 — 2026-12-21

**Review-Art:** Design- und Plan-Vorreview (gemeinsamer Normabgleich).

**Gegenstand:** [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) Proposed und
SPEC-460 Nr. 12 im Entwurf R1,
Patch SHA-256 `e3c71bfd747443c6cc65ec573bde42793e150c82ac33d5ddf82abce0d81efd8d`.
Der Hash ist am übergebenen Patch nachgerechnet. Der tatsächliche Formvorlauf ist ein isoliertes
Artefakt, der abschließende integrierte Lauf steht aus.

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

- slice-308 §§1–3 und §5, bestehende sechs besonders benannte Kausalbelegpflichten im ersten Lieferpunkt.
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
  [ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md) sowie die Prozessformbindung.
- AGENTS.md §§3–6, harness/conventions.md §Kritikalität von DoD-Punkten, v7.0.0 ·
  `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation und `regelwerk/modul-11-verification.md`
  §Bewusstes Brechen für DoD-Testbehauptungen.
- Unabhängige Zwischenverifikation, Nachschau und Formvorlauf vom 2026-12-21.
  Letzterer erfasst die tatsächlich gebauten Hauptartefakte des isolierten kombinierten Vorlaufs.

## Findings

Im vorbereitenden Normabgleich keine HIGH-, MEDIUM-, LOW- oder INFO-Findings.

## Normabgleich

| Ursprünglicher besonderer Kausalbeleg | Normative Zuordnung R1 | Tatsächlich unabhängig beurteilte lokale Prüfform |
|---|---|---|
| Quellenabhängige Attributnamensform | Nr. 12 a), [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) Nr. 1 N1 und Nr. 3 | Reguläre zulässige/abgewiesene Namen, Quellen- und Kontextzuordnung, Grenzen und tatsächlicher Reader bis zum gebildeten und konsumierten Ausdruck. |
| Namensform des Wirkungsziels | Nr. 12 b), N2 | Reguläre Namensfälle, gebildete Wirkung, tatsächliches Attributziel in der Typprüfung. |
| Konkrete Enum-Domäne | Nr. 12 c), D | Vollständige endliche Wertelistenrelation je betroffener Art/Feld-Kombination, konkrete typisierte Feldquelle und reguläre Typannahme/-abweisung. |
| Datensatzwert `state` | Nr. 12 d), F1 | Regulärer konkreter ACCESS_REQUEST-Fall, tatsächliche Art/Kennung, Feldsatz, typisierte Wertlesung, wirklich beobachtetes Prüfergebnis. |
| Datensatzwert `offerId` | Nr. 12 e), F2 | Dieselbe tatsächlich geschlossene Relation für das konkrete UUID-Feld. |
| Datensatzwert `relationTypeId` | Nr. 12 f), F3 | Dieselbe tatsächlich geschlossene Relation für das konkrete TEXT-Feld. |

Die Norm nennt die vollständige Bindung aller Erzeuger, Verbraucher und wirksamen Brücken, einschließlich
Initialisierung, Datenprojektion und Ergebnisverbrauch. Der unabhängige Formvorlauf bestätigt die konkrete
Formabdeckung in diesem materiellen Umfang. Die vier zusätzlichen neutralen technischen Formbefunde sind
Teil des vollständigen lokal beurteilten Nachweises. Die gewöhnlichen Namens-, Domänen- und drei Wertorakel
sind gesondert geschuldet; insbesondere passende, andere und fehlende Werte je Feld sowie die getrennte
Bindung der Prüffallerwartung und des tatsächlichen Ausgangs. Die konstruktive Teilablösung betrifft die
sechs besonderen Kausalbelege; die konkreten regulären Fälle in §2 und die weiteren Anforderungen des
Plans behalten ihren Umfang. Formbindung und fachliche Verifikation bleiben beide abnahmebindend.

Die bisherige gemeinsame DSL-Entscheidung, die Positivliste, Fehlerform, Auswertungs- und Ressourcenregeln
sowie die Sicherheits-, Port-, Mandanten-, Audit-, Speicher- und Freigabezusagen bleiben normativ erhalten.
[ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) Nr. 4 und die Fitness-Zeilen
behalten die früheren Relations-, historischen Schutz- und
Prozessnachweiskreise sowie sämtliche sonstigen Kausal-, Security-, PG-, E2E-, Gate- und Release-Pflichten.
Die Belegform gilt allein im konkret nachgewiesenen Umfang. Die allgemeinen Regelwerks- und
Fitness-Anforderungen behalten ihre Geltung; die tatsächliche technische Formprüfung und ihr unabhängig
bestätigter fachlicher Bezug sind untrennbare neue Prüfglieder. Daraus entsteht keine generelle Ausnahme
für unbestätigte Testbehauptungen oder andere DoD-Punkte.

Abgleich der gleichlautenden Festlegungen über die Suchbegriffe `SPEC-460`, `SPEC-253`, `SPEC-383`,
`SPEC-384`, `SPEC-385`, `SPEC-461`, `attr`, `attributeId`, `state`, `offerId`, `relationTypeId`,
`SPEC-082`, `SPEC-005`, `SPEC-542`. Die Sachregeln in Nr. 3 und 5 von SPEC-460, die
Datensatzdeklaration und Modellfall-/Auswertungsfestlegungen sowie die bisherigen Gate-/Prozessbindungen
bleiben durch die Ergänzung bestehen. Der Spec-Diff enthält nur den zusätzlichen Absatz Nr. 12;
kein Normverweis auf ADR, Slice, Welle oder Commit und noch keine Historienzeile. Das `Schärft:`-Feld
bestimmt den geänderten Abschnitt und seinen fachlichen Bezug. Die einschlägigen geplanten Lieferpunkte
zur weiteren Bindung von Validierungen, Entscheidungswirkungen, Prozessausdrücken und Principal-Quellen
behalten ihre fachlichen Zusagen (302, 303, 312, 366); der neue Nachweis betrifft die abgegrenzten
Namens- und Datensatzrelationen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md`, referenzierte Anforderungen | geprüft, ohne Befund |
| `spec/specification.md`, Diff und berührte weitere Festlegungen | geprüft, ohne Befund |
| `spec/architecture.md`, betroffene Vertragsgrenzen | geprüft, ohne Befund |
| `docs/plan/adr/`, [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md), ADR-Index und berührte Entscheidungen | geprüft, ohne Befund |
| slice-308 §§1–3 und §5 / betroffene weitere offene Planpflichten | geprüft, ohne Befund |
| `docs/reviews/`, übergebene unabhängige Belege gegen die beanspruchte Reichweite | geprüft, ohne Befund im dokumentierten Vorlaufumfang |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

Vorbereitender gemeinsamer Normabgleich ohne blockierenden Sachbefund. Das ist eine Vorprüfung des
Entwurfs. Der tatsächliche Formvorlauf meldete die zusätzlichen Sollformen mit Werkzeug-Exit 1.
Er belegt die Erhaltung aller 2625 alten Formzeilen je JDK, 896 zusätzliche Formen je JDK und die
beobachteten zwölf früheren sowie vier ergänzenden neutralen Befunde. Er trägt noch keinen bestandenen
vollständigen Sensor. Der endgültige integrierte Sensorlauf, der unabhängige Abgleich des tatsächlichen
gemeinsamen Lieferstands und die ausdrückliche Annahme der gemeinsamen Entscheidung und Spezifikation
stehen aus. Bis dahin gelten alle bisherigen besonderen Belegpflichten. Die Nachprüfung hat den finalen
Sollvergleich, die integrierten Nachweisbezüge und die tatsächlich geschuldeten regulären Gates zu erfassen.
Die späteren Abschlussbelege werden auf den tatsächlich integrierten Lieferstand bezogen, mit auf main
auflösbaren Ankern gemäß AGENTS.md §6. Kein Abschlussverdikt und keine Operatorvorlage auf diesem Stand.

**Übergabe:** Architect und Planner, danach gezielte abschließende Prüfung am tatsächlich beobachteten
integrierten PASS-Stand. Eigene Ausführung schwerer Prüfungen oder Repo-Änderung gehörten diesem
Vorreview nicht an.
