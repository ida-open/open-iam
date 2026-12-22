# Review-Report: slice-559 — ADR und Spec R1 — 2026-12-22

**Review-Art:** Gemeinsames ADR-/Spec-Review gemäß [MR-005](../../harness/conventions/MR-005-spec-review.md)
gegen Lastenheft, geltende ADR, Plan und Architektursicht.

**Gegenstand:** `2f0691ed5..39a5bcf8f`, sechs Dokumente; Entwurf R1 mit ADR im Status `Proposed`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · <!-- d-check:ignore (Adopter-spezifischer Skill-Pfad) -->
**Modell:** Codex · **Datum:** 2026-12-22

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

- Slice 559 §§1–3 und §6, beide dort vollständig wiedergegebenen Eingänge von Open NET; Slice 541 §§1–5.
- [ADR-0154](../plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md), Entwurf und Index;
  [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md) Nr. 1–6, insbesondere Nr. 4–6.
- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) a)–l) und Kriterien,
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) i), k), m), p),
  [LH-FA-17](../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) b), c), f), h).
- SPEC-674 bis SPEC-682, Anforderungsmatrix, SPEC-119, SPEC-139, ARC-222 und ARC-223 einschließlich Sequenz und
  Vertrauensgrenze, sowie die Bezüge auf die geltende IAM-Restore-Regel im Normtext.
- AGENTS.md, Harness-Einstieg, Konventionen und Reviewer-Skill; v7.0.0 · `regelwerk/modul-10-review-harness.md`
  §§Finding-Kategorien und Negativbefunde. Vorabfestlegungs-Planreview vom 2026-12-22.
- Patch SHA-256 `95046b14b34f53283eb9e06436b9a80f615716084729cfb11b617f25655e5966`; identischer Diff-Umfang
  laut `git diff --name-only`, `git diff --check` Exit 0. Der Architect meldet Doku-Prüfung mit 0 Befunden.
  Der Review liest feste Git-Stände und führt keine Produkt- oder Gate-Prüfung aus. Arbeitsbaum unverändert.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die Versionsneuvorlage erhält nach a) nicht unabhängig behobene Sperrgründe. b) verlangt bei der Freigabe weder die Behebung eines eigenständigen Sperrgrundes als ausdrücklich notwendige Bedingung noch definiert es dessen fortbestehenden Ausgang, setzt bei Erfüllung der aufgezählten Bedingungen jedoch `ACTIVE` und löscht `blockedCode` vollständig. Die geschuldete Sollfolge aus ADR und `PRV-CT-31` ist damit nicht eindeutig im Produktvertrag gebunden. | [ADR-0154](../plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md) Nr. 3; [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i) | `spec/specification.md`, SPEC-675 Nr. 5 a) „Die Bibliothek erhält vorhandene Sperrgründe, solange deren Behebung nicht unabhängig nachgewiesen ist.“ gegen b) „Bei Erfolg setzt es `ACTIVE`, `approvedBy` und `blockedCode = null`.“; SPEC-682 `PRV-CT-31` „aus anderem Grund gesperrte Bindung bleibt ohne Freigabe“ | nein, zuerst eindeutige Sollfolge im Spec-Vertrag; später `make test` mit `PRV-CT-31` | Zwei Stellen derselben Festlegung ohne Abgleich |
| F-2 | HIGH | Die erste Abweisung beendet laut Prüfreihenfolge den Versuch; die Anforderung `ACTIVE` weist eine Versionssperre bereits als `BINDING_NOT_ACTIVE` ab, während derselbe Absatz für dieselbe Versionssperre `CONNECTOR_VERSION_CHANGED`, Quarantäne und eine Meldung verlangt. Die Codes in SPEC-681 überlappen genau hier. Die verpflichtende Meldung einschließlich Fehlerfolge bei nicht ausführbarer Schutzmaßnahme erhält daher keinen eindeutigen Entscheidungsausgang. | [ADR-0154](../plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md) Nr. 5; [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i) | `spec/specification.md`, SPEC-677 Nr. 2 „die erste Abweisung beendet den Versuch“ und a) „sonst `TENANT_BINDING_MISMATCH` bzw. `BINDING_NOT_ACTIVE`“ gegen „Bei fehlender Übereinstimmung oder einer Bindung mit Versionssperre gilt `CONNECTOR_VERSION_CHANGED`“; SPEC-681 beide Code-Zeilen | nein, erst widerspruchsfreie Rangfolge und Folge, dann `PRV-CT-29/35` in `make test` | Überlappende Zustandsregeln ohne eindeutiges Orakel |
| F-3 | MEDIUM | Die neue Festlegung bindet die Autorisierung an die aktuelle Bindungsrevision je einzelnem Schreibaufruf. Der neue Fall `PRV-CT-29` beobachtet die Versionsabweichung beim Auftragsversuch und dessen Versuchszählung; `PRV-CT-30/31` betreffen die Freigabe selbst. Keine dieser Prüfformen verlangt die Beobachtung einer inzwischen geänderten Freigabe im laufenden mehrteiligen Auftrag am nächsten regulären Aufruf. Der bestehende `PRV-CT-21` bezieht sich auf die fachliche Freigabe mit `RELEASE_WITHDRAWN`, `PRV-CT-05` auf verschiedene Sollversionen; die neue technische Bindungsrevision hat keine kausale Prüfform. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e); [ADR-0154](../plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md) Nr. 3 und 5 | `spec/specification.md`, SPEC-677 Nr. 2 a) „Die Bibliothek prüft die aktuelle Bindungsrevision ... je einzelnem Schreibaufruf“; SPEC-682 `PRV-CT-29`; Slice 541 §3 Bau-Zelle zu 677 Nr. 2 a) | nein, die zugesagte zeitliche Bindung braucht einen konkreten regulären Pflichtfall mit dem beobachteten Ergebnis, bevor `make test` sie bestätigen kann | Zusage ohne Prüfform |
| F-4 | MEDIUM | Der neu freigegebene Stand verlangt vor dem nächsten Schreibaufruf den tatsächlichen Vorab-Abgleich mit der freigegebenen Umsetzung. `PRV-CT-30` prüft allein ID-/Referenzerhalt und den Freigabeausgang, `PRV-CT-36` den Nachweis beim unbekannten Ausgang. Für die neu freigegebene Version bei einem regulären, zuvor offenen Auftrag ist der Abgleich vor dem ersten Schreiben ohne unbekannten Ausgang im Fall und der Bau-Zelle nicht enthalten. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f); [ADR-0154](../plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md) Nr. 6; Slice 559 §1 Open-NET-Eingang | `spec/specification.md`, SPEC-675 Nr. 5 b) „Vor dem nächsten Schreibaufruf ist der reguläre Vorab-Abgleich mit der freigegebenen Umsetzung erforderlich“; SPEC-682 `PRV-CT-30/36`; Slice 541 §3 | nein, erst muss die Prüfform den tatsächlichen Abgleich der nun gültigen Umsetzung beobachten | Zusage ohne Prüfform |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| ADR-Kontext, Rang und Alternativen; Index | Drei tatsächlich verglichene Alternativen, Proposed und neuer Indexeintrag vorhanden; Ergänzung der geltenden Architekturentscheidung ohne Überschreiben des Accepted-Dokuments. Der Entwurf enthält noch keine Historie-Zeile in der Spec. Die inhaltlichen Widersprüche stehen in F-1/F-2. |
| Open-NET-Eingänge, Festlegungen Nr. 1–8 | Stabile Identität, vollständige exakte SemVer-Textgleichheit auch mit Build-Metadaten und Downgrade, eindeutige Einbindung je Fachdomäne und Zielart, Start-/Versuchsprüfung, Vier-Augen-Neuvorlage, Nachweiskontext getrennt von Zielprodukt/-version, IAM-Betreiberbindung und Grenzen zur Build-Kompatibilität erfasst. Kein weiterer Befund außer F-1 bis F-4. |
| SPEC-675 Nr. 3 a), Bereichsabgrenzung | Mandanten-/Fachdomänengrenzen, bekannte Aliasbeziehungen, konservative nicht nachweisbare Zuordnung, Nachweis der Koordination und Betreiberpflicht bei getrennten Installationen tragen die Zusage. Bestehende IAM-Grenze ohne Klassenvergleich bleibt. Die Annahme der bloßen Zielart als Trennungsbeleg entfällt. `PRV-CT-34` trägt positive und negative Ausgänge. |
| SPEC-674 Nr. 4, IAM-Kompatibilität und Betrieb | Gültig gebundener IAM-Wechsel erhält Identitäts- und Auftragsbezüge, technisch belegte Operationen laufen ohne Principal-Wechsel; der Betreiber allein bindet, andere Gründe und entfernte Bindungen bleiben. Die vorhandene IAM-Entzugspflicht umfasst technisch zulässige Entzüge, auch wenn ein anderer Teil fehlschlägt. Die neue Regel erteilt keine technische Freigabe aus einem bloßen Deskriptor. F-1/F-2 betreffen die gemeinsamen Bindungs-/Prüfregeln. |
| Festlegungen 9 und 11, SPEC-677 Nr. 2 f), 3–5; SPEC-680 | Die Restore-Sperre bleibt allein für erlaubende Änderungen wirksam; technisch gültige Entzüge laufen weiter. Der vorgeschlagene automatische Entzug bei unfreigegebener technischer Bindung widerspräche der bestehenden technischen Prüfung. Die frühere Ausführungsgrundlage und Sperre bleiben beim Wechsel gebunden; sicherer Folgezustand wird durch frühere und aktuelle Nachweise getragen, mit Meldung und Quarantäne bei fehlender Grundlage. Manuelle Wiederaufnahme unterliegt den bestehenden Schutzgrenzen. Kein zusätzlicher Normwiderspruch. |
| Festlegung 10, SPEC-675 Nr. 5 | Dieselbe Bindung behält ID, Mandant, Ziel, Umfang und Klassen; neue Ziel-/Bereichsbindung gesondert. Revisionsprüfung und Aufnahme der belegten Freigabepersonen sind ausdrücklich vorgesehen, zusammen mit den regulären Fällen zur Fortgeltung der Referenzen. F-1/F-4 betreffen die Freigabevoraussetzungen und Abgleichprüfung. |
| SPEC-678 Nr. 1 und 2, Nachweisbindung | Beschriebene Fähigkeiten gelten allein im belegten Connector- und Zielkontext, nicht allein auf Grundlage der Beschreibung oder fremder Versionsnachweise. Das ist durch die bestehende technische Zusage getragen; keine zusätzlichen IAM-Portsignaturen. Die Fälle `PTC-CT-06/07` trennen Beschreibung und dokumentierte tatsächliche Vertragsnachweise. |
| Abgrenzung zur neuen Situationsklassifikation | Der neue Lastenheft-Draft verlangt unveränderte vorhandene Portverträge und belegbare Bestands-/Eigentumsfakten. R1 legt die bisher noch nicht ausgelieferte generische Portform fest; öffentliche IAM-Schnittstellen bleiben erhalten. Die vollständige technische Klassifikation ist ein eigenständiger Gegenstand. Der Normlückenabgleich und die Vorbereitung des separaten Spec-Slice laufen unabhängig. Keine vollständige Abnahme des neuen Lastenheft-Gegenstands in 559 behauptet. |
| ARC-222, ARC-223 und Vertrauensgrenze | Neue Binderolle und gespeicherter Sperrkontext folgen der Spezifikation. Keine neue unabhängige Anforderung in der Architektursicht, keine Schichtung oder zeitliche Planung in der Sicht. Keine zusätzlichen offenen Bedrohungsausgänge über die obigen Befunde hinaus. |
| SPEC-681/682, Schärft-Feld, Anforderungsmatrix und Slice 541 §3 | Der neue Fehlercode, die anderen bereits vorhandenen Codes, alle bisherigen Fälle und neue Reihenbereiche PRV-CT-28–37 und PTC-CT-06–07 sind referenziert. Die drei Lieferpunkte des Bau-Slice bleiben. Die konkret fehlenden Prüfformen und die Fehlerpriorität stehen in F-2 bis F-4; kein vorweg behaupteter Produktnachweis. |
| Hard Rules, Diff und formale Gestalt | Entwurf wirklich sechs Doku-Dateien, kein Code, kein Gate- oder Signatur-Baseline-Eingriff, keine Änderung geltender ADR; `git diff --check` erfolgreich. Bericht des Architects nennt dokumentierte Doku-Prüfung, hier keine Wiederholung. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zwei Stellen derselben Festlegung ohne Abgleich · Überlappende Zustandsregeln ohne
 eindeutiges Orakel · Zusage ohne Prüfform

## Verdikt

**Merge-blockierend:** ja. F-1 und F-2 sind Widersprüche zwischen zugesagtem Schutz und der festgelegten Ausführung.
F-3 und F-4 betreffen neue verbindliche Schutz-/Abgleichzusagen ohne hinreichende Prüfform. Nach den Spec-Review-Regeln
blockieren beide Befundarten die Vorlage zur Annahme. Der Architect korrigiert die betroffenen Normstellen, die
betroffenen Fallorakel und deren Bau-Zellen gemeinsam im selben Slice; danach erfolgt die gezielte Nachschau über
alle vier Befunde. Die bereits benannten Entzugs-, Wiederaufnahme- und IAM-Grenzen bleiben Bestandteil der Prüfung.

**Übergabe:** Dieser Bericht geht an Architect und Operator. Er belegt die gemeinsame Prüfung der Festlegung R1;
Produktverifikation, Fallausführung und Annahme der ADR sind spätere Schritte. Die neue Situationsklassifikation
hat den getrennten Planungsträger und ist außerhalb dieser Festlegung.
