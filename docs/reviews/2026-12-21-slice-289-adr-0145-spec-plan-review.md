# Review-Report: slice-289 — ADR-0145, Spezifikation und Plan — 2026-12-21

**Review-Art:** Gemeinsames ADR-/Spec-/Planreview.

**Gegenstand:** Einfrierdokument `adr-0145-spec-plan.patch` auf `b9542bf77`, SHA-256
`8751a8e9172d92ad311f0cdeccf76f750ed828790dbcf11bf65a22f4d827e644`, fünf Dateien einschließlich
vorgeschlagenem ADR-Text, Spec-/Sichtentwurf, Index und Slice-Plan.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** GPT-6 · **Datum:** 2026-12-21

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

- `slice-289` §§1–3, [Verifikationsbericht](2026-12-21-slice-289-verifikation.md),
  [Vor-Bau-Machbarkeitsprüfung](2026-12-21-slice-289-konstruktiver-nachweis-planreview.md) und ihr geprüfter
  Entwurf `289-konstruktiver-nachweis-entwurf-r2.md`, SHA-256
  `3c8e81f9b4bbcdd3b2b96157ef32176e3504f59a1b842eb9beb95a1ab2f68e08`.
- SPEC-005, SPEC-041, SPEC-082, SPEC-124, SPEC-282, SPEC-386, SPEC-401, SPEC-402, SPEC-429,
  SPEC-440, SPEC-441, SPEC-446, SPEC-454, SPEC-457, SPEC-462, SPEC-463, SPEC-486, ARC-004, ARC-025.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  [ADR-0021](../plan/adr/0021-workflow-engine.md) und
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- AGENTS.md §§3–6, vendored ADR-Vorlage, `v7.0.0` · `regelwerk/modul-11-verification.md`
  §Bewusstes Brechen für DoD-Testbehauptungen, `regelwerk/modul-13-quality-gates.md`
  §Fitness Function aus einem ADR-Satz.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Der neue `RegularPublication`-Porttyp führt Stand, Ursprung und Sperre, enthält aber die in der ADR und im geprüften Bauweg geschuldete konkrete Teilnehmer-/Deklarationsbindung nicht. Die vorhandene reguläre Teilnahme verarbeitet auch Stände mit leerer Prozessmenge bei gebundenem Teilnehmer; genau diese Bindung gehört zum Übergang bei Wegfall des Wirkbeginns. | Entwurf [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) Nr. 1, SPEC-005 Nr. 7 a) und b), SPEC-440 Nr. 6 g), geprüfter konstruktiver Weg §2.1 | `specification.md` · `RegularPublication`, `vollständig geprüften Stand und der tatsächlichen Teilnehmerdeklaration` | ja, tatsächliche Teilnehmerbindung, reguläre Aktivierung einschließlich leerem Folgestand und Instanz-/Wirkbeginnbeleg | Fehlende autoritative Eingabebindung |
| F-2 | MEDIUM | Die neue Wirkbeginnrelation nennt E als Zuordnung, verwendet E zugleich im Mitgliedschaftsprädikat; wiederholt angegebene Abbruchkennungen sind im geprüften Bauweg als Menge behandelt, die Norm nennt diesen entscheidenden Übergang von Liste zu Wirkung nicht ausdrücklich. | Entwurf SPEC-005 Nr. 7 b), geprüfter konstruktiver Weg §2.2 | `specification.md` · `bei i in D und E`, `Je genannter Abbruch-ID` | ja, vollständige lokale Relation und regulärer Wirkbeginn-/Abbruchfall | Mehrdeutige lokale Zustandsrelation |
| F-3 | MEDIUM | Die neue Einrichtungsnorm bezeichnet die vollständige Quelle als „regulär aktiven Prozessbestand“. Der freigegebene Einrichtungsweg prüft den vollständigen Bestand aktiver regulärer Paketstände einschließlich unlesbarer Inhalte, bevor er die Abwesenheit aktiver Definitionen feststellt. | Einrichtungsweg R5, Entwurf SPEC-282 Nr. 4, geprüfter konstruktiver Weg §4 | `specification.md` · „vollständigen tatsächlichen regulär aktiven Prozessbestand“ | ja, reguläre vollständige Altbestandsquelle und bestehende Stopplagen | Vollständigkeit des autoritativen Quellbereichs nicht exakt bestimmt |
| F-4 | LOW | Der Proposed-ADR fehlt die Zeile der Geschichte, und drei neue Prosazeilen von Reentry, unbekanntem Commit und Planüberschrift überschreiten die Zeilengrenze. | Vendored ADR-Vorlage, SPEC-286 | [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) · nach `Re-Evaluierungs-Trigger`; `specification.md` · `fehlenden expected`, `unbekanntem Commit`; Slice-Plan · `Konstruktiver Nachweis` | ja, Dokumentationsprüfung | Formabweichung des Plan-/ADR-Artefakts |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| ADR-Grundentscheidung | Die Entscheidung konkretisiert die bestehenden internen Kernverträge aus [ADR-0021](../plan/adr/0021-workflow-engine.md) und [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) um autoritative Kontext- und Wirkungskanten. Die Alternativen tragen tatsächliche Trade-offs. Der Trigger benennt die Fortschreibung bei neuen Wirkungsschnittstellen oder Adapter-/Schemaform. Der vorgeschlagene Status ist durchgängig im Index gebunden. |
| Kontext, Betrieb und Broker | SPEC-005 Nr. 7 d)–g) führt tatsächliche Schlüssel, Scope, Sperre und Transaktion bei Start, Fortsetzung, Abbruch, Fehlerbuchung sowie Wartungsfeldern. Die Kandidatenwirkung und Folgeinstanz und die eigene bestehende Löschkante sind im Plan enthalten. Broker-Rights-Vorbindung in derselben Tx vor unveränderter Prüfung sowie der spätere Reentry sind im Spec, in der ADR und in den konkreten Planträgern verankert. |
| Port-Vertrag und lokale technische Fitness | SPEC-441 Nr. 3 a) (2) präzisiert den Wiedererwerb des gleichen Halters einschließlich bereits exklusiv gehaltener Sperre, unveränderten Zählerstands und Vorrang anderer wartender Ausschließlichkeit. Die vorhandenen PERS-CT-02 und PERS-CT-10 erhalten gezielte neue Fälle. SPEC-082 definiert tatsächliche Hauptquellen/-artefakte, Symbol-/Instruktionsbindung und neutrale technische Struktur-Fitness samt den konkreten fünf Fallkennungen. Plan und ADR halten die gepinnten JDKs und reale Hauptartefaktbindung. |
| Daten, Audit und Restore | Markierungsursprung, vollständiges Nachzustandsorakel, erste maßgebliche Festlegung, vollständiger Actor und tatsächlicher späterer Auditzeitpunkt sind normativ getrennt. Die Aktivierung und der externe Create-only-Installer haben die tatsächliche geschlossene Transaktionsbindung. Die bestehende Restore-Grenze und konkrete physische PG-Template-Kopie bleiben im Plan. Die noch nötige Präzisierung der Altbestandsquelle nennt F-3. |
| V-1 bis V-4, alte Pflichten | Die vier Bereiche sind vollständig im Plan auf die konkret zu bauenden Konstruktionen, realen Prüffälle und kausale technische Fitness abgebildet. Der ursprüngliche enge WorkResult-Beleg, die bestehenden Portbelege bei bestätigter aktueller Bindung und die normalen tatsächlichen Fach-/E2E-Belege bleiben fällig. Die drei Lieferpunkte bleiben erhalten. Die Annahme der neuen ADR setzt weder die Gleichwertigkeit noch eine Closure voraus. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fehlende autoritative Eingabebindung · Mehrdeutige lokale Zustandsrelation ·
Vollständigkeit des autoritativen Quellbereichs nicht exakt bestimmt · Formabweichung des Plan-/ADR-Artefakts.

## Verdikt

**Freigabeblockierend:** ja, bis zum konkreten Nachzug der normativen Teilnehmer-/Datenquellenbindung.
Die übrigen konstruktiven Pflichten sind in der gemeinsamen Fassung enthalten. Die Befunde sind eng begrenzte
Präzisierungen des bereits freigabefähigen Bauwegs. Kein neuer Testlauf, keine Produkt-/Repository-Änderung.
Die R2-Korrekturen gehören zur gezielten Nachschau vor Operatorfreigabe.
