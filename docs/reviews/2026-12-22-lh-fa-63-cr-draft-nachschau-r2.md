# Review-Report: Lastenheft-Draft zur Situationsklassifikation (Nachschau R2) — 2026-12-22

**Review-Art:** Design — gezielte Nachschau der drei HIGH-Befunde aus dem
[Review R1](2026-12-22-lh-fa-63-cr-draft-review-r1.md).

**Gegenstand:** Patch auf `00ed7c1be683bb7202983edf95cccf028c2fe0ce`, Lastenheft 0.112.0 → 0.113.0 (Draft).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · <!-- d-check:ignore (Adopter-spezifischer Skill-Pfad) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-22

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde):

- R2 `lastenheft.patch` SHA-256 `b3c925360ecf806638e5d907fd61eac819ca20b35e1181d95bd4e0d072fe718d`,
  isolierte neue Anforderung SHA-256 `944afe8180dcdb1999955b4bfa01d432ee7926e0575d11965fb85dfa550f0af3`,
  vollständiges Entwurfsdokument SHA-256 `783877288db8813a0dcb67c4789cd34dca699d0545dfaae69bd8191d5649af26`.
- [CR](../plan/cr/CR-situationsklassifikation-des-vorab-abgleichs-antrag-entwurf.md),
  §§ 2–6, unverändert mit SHA-256 `0120e28cd2a8d4a4db6002023197956e73147a44bc1df83b7b2a3af5d262648b`.
- [Abschließender Entscheidungsabgleich](2026-12-20-cr-situationsklassifikation-entscheidungsabgleich.md).
- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), f), h), i), l),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e), i)–l),
  [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) Erstübernahme,
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) und
  [LH-QA-01](../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik).
- SPEC-675 Nr. 4, SPEC-677 Nr. 2–5, SPEC-678 Nr. 1–2, SPEC-679 Nr. 1, SPEC-682, ARC-222 und ARC-223,
  [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md), `AGENTS.md`, Harness-Konventionen
  und Reviewer-Skill wie im R1-Bericht.

---

## Findings

Keine offenen Befunde. Die Nachschau ist auf die zuvor benannten Befundklassen und ihre unmittelbar berührten
vertraglichen Zusagen begrenzt.

### Ausgang je R1-Finding

| ID | Ergebnis | Geprüfte Änderung und vertragliche Folge |
|---|---|---|
| F-1 | geschlossen | a) (1)–(5) und e) entscheiden deterministisch nach aktuellen Bestands-, Verwaltungs- und Eigentumsfakten vor Bedarf. Aktuelle unlesbare oder widersprüchliche Fakten ergeben mehrdeutig; eindeutiger Bereichsaustritt geht vor Fremdbestand. Nachgewiesene Zielabwesenheit gilt auch nach Entfall des letzten Bedarfs als ziel-fehlend, bei freigegebenem Abwesenheitssoll ohne Schreiben. Für vorhandene verwaltete Ressourcen gilt bei vollständiger Bedarfsfeststellung der Bedarfsvorrang (verwaist vor bestätigt). Bei unvollständiger Bedarfsermittlung ergibt belegter lebender Bedarf bestätigt und fehlender Nachweis mehrdeutig; das gilt unabhängig von der früheren Einstufung. Entfernungen bleiben gesperrt. Die neuen Kriterien benennen erstmalige und frühere Zustände, aktuelle Schutzfakten und die Kombination aus Zielabwesenheit und letztem Bedarf. |
| F-2 | geschlossen | c) verlangt bei unterstützten Markern und lokalem Eigentumsbeleg eine tatsächlich nachweisbare Unterscheidung fehlender und widersprechender fremder Marker. Ist diese nicht möglich, folgt mehrdeutig mit Sperre, Meldung und ohne Schreibzugriff. Eigenständige Identitätsbindung und lokaler Eigentumsbeleg tragen bei fehlender Markerunterstützung weiterhin die Einstufung. Nachzug bleibt dokumentiert und auf nachweislich fehlende, unterstützte und freigegebene Felder begrenzt. f) verlangt einen belegbaren Bezug zur tatsächlichen Wirkung des Auftrags. Allgemeiner Eigentumsnachweis reicht dafür allein nicht. Der unbekannte Ausgang bleibt bis zur nachgewiesenen sicheren Fortsetzung bestehen, die drei Wiederaufnahmewege und die geltenden Schreib-/Freigabeprüfungen bleiben gültig. R2 nennt beide zusätzlichen Negativkriterien und setzt keine neue Connector-Fähigkeit voraus. |
| F-3 | geschlossen | d) legt die konkrete Vorschau vor der individuellen generischen Freigabe und vor der bestätigten IAM-Zuordnung gemäß geltendem Inventurvertrag fest. Die bereits ausdrücklich eingeschaltete und durch eine zweite Person freigegebene IAM-Automatik gilt weiterhin für ihre zukünftig auftretenden zulässigen Fälle. Sämtliche bestehenden fachlichen, mandanten-/zielbezogenen und eigentumsbezogenen Schutzgrenzen sind weiterhin verbindlich. Die Schreiboperation setzt unterstützte und freigegebene Merkmale, führt die erforderliche zulässige Felddifferenz aus und verifiziert den Zustand durch Lesen. Die neue Boundary zur bestehenden Automatik erhält die Abweisungsfolgen und den unveränderten Freigabeweg. |

Die Prüfung unterscheidet fachlich eindeutige Schutzfakten von der noch unvollständigen Bedarfsinformation. Die
Übergänge der Tabelle wurden gegen den Reihenfolgenwortlaut und die jeweiligen Kriterien gelesen. Der zusätzliche
Markerfall setzt gerade die Unterscheidbarkeitsgrenze des vorhandenen Leseresultats voraus, die Wiederaufnahme den
nachgewiesenen Wirkungstatbestand und die unveränderten Connector-Garantien. Die Altverträge der IAM-Automatik und
der individuellen Bestandszuordnung bleiben getrennt durch ihre geltenden Voraussetzungen bestimmt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| R1 → R2, F-1 | geprüft, ohne weiteren Befund |
| R1 → R2, F-2 | geprüft, ohne weiteren Befund |
| R1 → R2, F-3 | geprüft, ohne weiteren Befund |
| Unmittelbar berührte weitere Zusagen des Antrags §§ 3–6 | geprüft, ohne weiteren Befund. Alle sechs Situationen, Pflichtaktionen, deklarative Behandlung, Schutzgrenzen, Abnahmekriterien, dokumentierte Mindestaktionen, unveränderte Vertrags- und Signaturgrenze und Unabhängigkeit von weiteren Fachdomänen bleiben enthalten. |
| Bestehende IAM- und generische Provisionierungsanforderungen, Inventur und deklarative Kundenlogik | geprüft, ohne Befund. Unveränderte bestehende Normtexte. |
| Feste Kopie, SHA-256, Diff und Draft-Form | geprüft, ohne Befund. Alle angegebenen Eingangs-Hashes bestätigt; privater Checkout der Basisdatei per `git show`, `git apply --check --whitespace=error-all` und Patchanwendung bestanden, vollständige Lesefassung byteidentisch. Drei Hunks ändern ausschließlich den Draft-Kopf, fügen die neue Anforderung ein und ergänzen die Historie mit dem externen Antrag. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen; alle drei R1-Findings geschlossen.

## Verdikt

**Merge-blockierend:** nein, nach fachlicher Bestätigung des konkreten Entwurfs. Die R2-Präzisierungen treffen drei
Entscheidungen, für welche die unveränderte Antragsfassung noch kein vollständig eindeutiges Orakel vorgegeben hat.
Die Einführung dieser Regelungen bedarf der ausdrücklichen fachlichen Zustimmung des Operators bzw. Antragstellers.
Die Nachschau bestätigt die Konsistenz des vorgelegten Vorschlags und die Erhaltung bestehender Anforderungen; eine
solche Zustimmung wird durch das Review nicht vorweggenommen.

**Übergabe:** Operator erhält R2 samt R1-Review und diesem Nachschaubericht als zusammengehörigen Freigabegegenstand.
Der externe CR bleibt in seiner unveränderten Fassung erhalten. Die nach Freigabe aufzunehmende neue Anforderung
ist Vertragsgrundlage für die technische Spezifikation und die regulären Produkt- und Vertragsnachweise.

Prüfart: gezielte unabhängige statische Nachschau und reproduzierter Patch auf privater Kopie. Kein Produktbau,
keine Testausführung und kein Gate-Lauf.
