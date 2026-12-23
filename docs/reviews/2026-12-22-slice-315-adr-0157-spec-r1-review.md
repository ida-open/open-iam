# Review-Report: slice-315 — 2026-12-22

**Review-Art:** gemeinsames ADR-/Spec- und Plan-Review nach MR-005 und Modul 10.

**Gegenstand:** ADR-0157 Proposed, Entwurf R1 auf `1cfc5ec7b0e8cb54e07d70a2a993916f0d102306`. <!-- d-check:ignore -->
Patch `315-adr0157-r1.patch`, SHA-256 `636d51f67ca30fd27a85305dd69c8b0f5e8ffe7582de29658575b640d9dbae20`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** Codex · **Datum:** 2026-12-22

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

**Eingangs-Kontext:**

- Fixierter R1-Patch und tatsächliche vollständige Dokumente unter `/tmp/315-adr0157-entwurf.Az9ekL/`.
  Basisdateien im privaten `old/` stimmen bytegleich mit den jeweiligen Git-Blobs von `1cfc5ec7b` überein.
  Der SHA-256 und `git apply --check --whitespace=error-all` in dieser privaten Ausgangskopie sind bestätigt.
- `slice-315`, `slice-510`, `slice-501` bis `slice-506`; gemeinsamer R1/R2-Review zur ursprünglichen
  Handelnden-Angabe, Korrelation und Schreiberprüfung aus
  [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md).
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
  [LH-FA-17](../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit).
- [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md),
  [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
  [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md).
- `AGENTS.md`, `.claude/agents/reviewer.md`, Reviewer-Skill, [MR-005](../../harness/conventions/MR-005-spec-review.md),
  `v7.0.0` · `regelwerk/modul-10-review-harness.md`.
- Suchausdrücke über die vollständige Spezifikation: `matchKey`, `matchMac`, `accountMac`, `ACCOUNT_EXEMPTION`,
  `matchValue`, `Ausnehmung`, `SCOPE_VIOLATION`, `PRINCIPAL_KEY_UNAVAILABLE`, `beforeWrite`, `STOPPED`,
  `TGT-CT-`, `bindingId`, `MAPPING_CHANGE`, `caseExact`, `sameGrant`.
  Gelesene tragende Stellen: SPEC-125 g), SPEC-119 Nr. 3, SPEC-138 Nr. 2/3/7/8, SPEC-139,
  SPEC-137 Nr. 11, SPEC-220 Nr. 2/3, SPEC-346 Nr. 2, SPEC-357 Nr. 2–6, SPEC-362 Nr. 5–7,
  SPEC-363 Nr. 1/3/6/7, SPEC-364 Nr. 1–7, SPEC-365 Nr. 1–3, SPEC-408 Nr. 3–5/7,
  SPEC-450 Nr. 1/2/5/6/7/10, SPEC-452, SPEC-501 Nr. 7; ARC-049, ARC-095, ARC-098, ARC-097/102/103.
- Tatsächlich vorhandener Port und Adapter der fixierten Basis: `ProvisioningTarget` in `Provisioning.kt`,
  `KeycloakTarget.kt`, `MemoryProvisioningTarget.kt`, reguläre `OrderProcessor`-Bindung, die vorhandenen
  neutralen Vertragsfälle. R1 enthält ausschließlich Dokumentänderungen. Kein Codebetrieb oder Gate wurde beansprucht.

---

## Findings

Jedes Finding folgt §Output-Schema des Reviewer-Skills.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | R1 verlangt einen Nachweis des ursprünglichen unveränderten oder gleichwertigen Vergleichsvertrags für die negative Prüfung eines aktiven MATCH-Vermerks. Der neue Port liefert nur die aktuelle Vergleichsform, der erhaltene Ausnehmungsdatensatz und die wiederangewandten Archivsuchwerte enthalten keine Herkunft der Vergleichsregel: Nach Restore oder einer zulässigen Änderung der Abbildung beziehungsweise Bindung ist weder der autoritative Belegeingang noch der konkrete Fehlerausgang einer fehlenden historischen Vergleichsgrundlage bei erfolgreich bestimmbarer aktueller Form festgelegt, und der zugesagte reguläre Schutzentscheid eines nicht betroffenen Auftrags bleibt ohne vollständigen Belegfluss. | [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b), Boundary (Aufbewahrung), Negative (Rechtegrenze und Ausnehmung); SPEC-362 Nr. 5/6, SPEC-364 Nr. 1/5/7, SPEC-357 Nr. 3–5, SPEC-408 Nr. 5/7, R1 ADR-0157 | `spec/specification.md`, SPEC-364 Nr. 5: „Der wirksame Vergleichsvertrag muss daher für aktive MATCH-Ausnehmungen als unverändert oder gleichwertig belegt sein“; SPEC-450 Nr. 1: `MatchKeyResult = KNOWN { value: TypedValue }` und `UNAVAILABLE`; SPEC-362 Nr. 5: „payload trägt nur Kennungen, Attributkennungen, keyId, Suchwerte, Art und Fristen“; R1 `slice-315` §3 „Die tatsächlichen wiederangewandten Suchwerte bleiben unverändert“, neuer `TGT-CT-16` und 315/510-Fallzellen ohne tatsächliche historische Belegbindung. | nein – die autoritative Vertragsgrundlage für den für beide Altbestandsausgänge maßgeblichen Nachweis fehlt; die vorhandenen Fälle beobachten die aktuelle Vergleichsfunktion und den allgemeinen Fehlerfall. | Nicht festgelegter Belegfluss einer Schutzentscheidung | <!-- d-check:ignore (ADR liegt in diesem Stand nicht vor) -->
| F-2 | MEDIUM | Die neue Zusage über nachweislich vorhandene bzw. fehlende und nicht sicher lesbare tatsächliche Abgleichswerte in SPEC-450 Nr. 5 ist für den MATCH-Schutz und die Bestandsaufnahme tragend; die neuen Fallzellen prüfen im Wesentlichen `matchKey` am übergebenen Wert und den allgemeinen Fehler des Vergleichs, nicht die tatsächliche Lesegrundlage von `ObservedObject` und `TargetAccount` oder die gebundene, aufruffreie Formermittlung. Damit bleibt bei der regulären Port-Konformitätsprüfung die Grenze zwischen belegter Abwesenheit und nicht bestimmbaren Fakten sowie die tatsächliche Verwendung der je Merkmal geltenden Vergleichsregel ohne konkretes Prüforakel; SPEC-363 Nr. 7 wertet fehlende `matchValue` im Bericht weiterhin als Abwesenheit. | [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität); [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a/b), SPEC-450 Nr. 1/5/10, SPEC-363 Nr. 1/3/7, SPEC-364 Nr. 5 | `spec/specification.md`, R1 SPEC-450 Nr. 5: „eine fehlende Angabe trägt eine Abwesenheitsaussage allein bei nachweislich fehlendem Wert“; Nr. 1: „benötigt keine zusätzlichen Zielaufrufe“, `TGT-CT-16`: „keine Zielschreibung“; bestehende `TGT-CT-01`, `TGT-CT-09` prüfen Treffer-/Aufzählung bzw. `foundBy`, keine wirkliche Lese-/Abwesenheitsgrenze des Abgleichsmerkmals; SPEC-363 Nr. 7 „I leer oder ohne matchValue: ORPHANED“. `slice-315` §3 „tatsächlichen ID-/MATCH-Fakten“; `slice-510` §2 „ein erforderlicher nicht bestimmbarer Vergleich lässt die Bestandserfassung ... scheitern“. | nein – kein konkreter gemeinsamer Vertragsfall prüft die tatsächliche Wertgewinnung und Abwesenheits-/Fehlersemantik an beiden Leseträgern, und der neue Fall beobachtet keinen journalbelegten Ausschluss zusätzlicher Zielaufrufe bzw. den Unterschied tatsächlich verschiedener Feldregeln. | Zusage ohne Prüffall |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Bedarf und lieferbarer Schnitt | Der tatsächlich vorhandene Port hat `sameGrant` für Zuordnungen, aber keine Vergleichsrepräsentation skalarer MATCH-Werte. Die einzelne zusätzliche schreibfreie Operation trägt eine bereits geltende Zielvergleichsanforderung. Sie erzeugt keinen weiteren allgemeinen Connector-Mechanismus. |
| Wertsemantik Keycloak und Memory | Die Basis in `KeycloakTarget.kt` verwendet den Benutzernamenvergleich ohne Beachtung der Groß-/Kleinschreibung, das Memory-Testziel in `MemoryProvisioningTarget.kt` die Typwertgleichheit. R1 bindet die Gleichheit ausdrücklich an NFC und die geltende tatsächliche Zielregel. Eine generische Normalisierung wird nicht zugesagt. Die noch ausstehenden gebundenen Belege sind F-1/F-2. |
| Fehler, Fencing, Wiederaufnahme, Fachgrenzen | Tatsächliche Übereinstimmung behält `SCOPE_VIOLATION`; fehlende Schlüssel behalten `PRINCIPAL_KEY_UNAVAILABLE`, vorübergehende Fehler folgen den geltenden Vorprüf-/Wiederaufnahmebedingungen. Bestehende terminale Fehler, unbekannte Ausgänge, Entzüge und Verifikation bleiben normativ erhalten. Keine weitere abweichende Fehlerfestlegung im Diff gefunden. |
| Unveränderte Archiv-/Schutzgrenze | Keine Übernahme von Klartext, Begründung oder originalem Handelnden in den Archiveintrag. MAC-Zweck und Array, Mandant, Ziel, keyId, SET/CLEAR, Fristende, tatsächlicher Audit-Akteur und unabhängige Ablage bleiben erhalten; F-1 betrifft die noch fehlende beweisbare Vertragsbindung des unveränderten Suchwerts. |
| Plan 315/510 | 315 trägt tatsächliche Wiederanwendung, Schutzentscheid beim regulären Aufruf, Fencing und READY. 510 trägt reguläre Entstehung, Liste, Ende und Bestandsaufnahme und übernimmt denselben Zielvergleich. Keine doppelte Speicherung oder neue fachliche Entstehungsoperation in 315 vorgeschrieben. |
| Weitere Zielträger | 501 SCIM, 502 LDAP, 503 die sechs Cloud-/Infrastruktur-Zielmodule, 504 JDBC, 505 AD und 506 SuccessFactors-Ziel enthalten den gemeinsamen `TGT-CT-16` in ihren jeweiligen tatsächlichen Ziel-DoDs. Der bisherige gemeinsame Fallbereich bis `TGT-CT-15` ist erhalten, die neue Kennung war frei. |
| Sicht, ADR und Index | ARC-049, ARC-095, ARC-098 sowie ARC-097/102/103 beschreiben die weiterhin zutreffenden Modul-/Portgrenzen und die Lese-/Schreibverantwortungen. Keine neue Komponente oder fachliche Zustandsmaschine. ADR-0157 Proposed mit begründetem Alternativenvergleich, Index ergänzt; die angenommenen Entscheidungen sind unverändert. | <!-- d-check:ignore (ADR liegt in diesem Stand nicht vor) -->
| Patchmechanik | SHA-256 stimmt. Vergleich aller privaten Ausgangsdokumente gegen die fixierten Git-Blobs bytegleich; `git apply --check --whitespace=error-all` besteht in privater Ausgangskopie. Keine Code- oder Signaturänderung als bereits umgesetzt behauptet. Die tatsächliche Einpassung in den laufenden 315-Baustand bleibt seriell zu prüfen. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Nicht festgelegter Belegfluss einer Schutzentscheidung · Zusage ohne Prüffall

## Verdikt

**Merge-blockierend:** ja. R1 enthält einen grundsätzlich tragfähigen engen Zielvergleichsvertrag. Die historische
Belegbindung aktiver wiederangewandter Ausnehmungen (F-1) und der konkrete gemeinsame Port-Fall für die neue
Lese-/Vergleichsbelegpflicht (F-2) müssen vor gemeinsamer Freigabe eindeutig festliegen. Der bestehende Fail-closed-
Ausgang bleibt verbindlich. Keine eigenständige Einpassung, Annahme oder produktive Umsetzung durch den Reviewer.

**Übergabe:** Architect erhält die zwei zusammengefassten konkreten Befunde zur gezielten Norm-/Plan-Nacharbeit.
Die anschließende unabhängige Nachschau prüft die fachlich geschlossenen Belege im fixierten neuen Entwurf.
Die Findings betreffen tatsächliche vertragsrelevante Dokumentlücken, keine Ergebnisse eines Prüflaufs.
