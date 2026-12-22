# Review-Report: slice-559 — gemeinsame Nachschau ADR und Spec R2 — 2026-12-22

**Review-Art:** Gezielte Nachschau des gemeinsamen ADR-/Spec-Reviews nach
[MR-005](../../harness/conventions/MR-005-spec-review.md).

**Gegenstand:** R1 `39a5bcf8f`, R2 `ec92bcbf2`, gemeinsamer Ausgang `2f0691ed5`.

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

- [Gemeinsamer R1-Bericht](2026-12-22-slice-559-adr-0154-spec-r1-review.md), F-1 bis F-4.
- R2-Korrekturdiff SHA-256 `f562ebf883a3ce474ca700761fb3c98cd29e6e2de2c8e4ecc2a673a1d0feb694`;
  Gesamtdiff SHA-256 `7c8f277e7d7be6fa94c397da0f44f51fdbc6784030274735293ce05411686345`.
- [ADR-0154](../plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md) Nr. 3, 5 und 6,
  [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md) Nr. 3–6;
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i), j), l),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) i), p),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) b), c), f).
- SPEC-674 Nr. 3/4, SPEC-675 Nr. 3/5, SPEC-677 Nr. 2/3/4, SPEC-681, SPEC-682, Anforderungsmatrix,
  die nachgezogenen Planstellen in Slice 559 und Slice 541 §3. Reviewer-Skill und Regelwerk wie im R1-Bericht.
- Beide Patch-Hashes stimmen. Fester Git-Stand, vier Dokumente in der Korrektur, sechs im Gesamtdiff.
  `git diff --check` Exit 0; sauberer Worktree. Dokumentenprüfung durch Architect endet mit 0 Befunden,
  gelesen aus dem Protokoll des R2-Laufs. Die Nachschau führt keine Produkt- oder Gate-Prüfung aus.

---

## Findings

Keine offenen Befunde. Die vier Befunde aus R1 sind geschlossen.

## Gezielte Nachschau

| R1 | Geprüfte Korrektur und Ergebnis | Ausgang |
|---|---|---|
| F-1 (HIGH) | SPEC-675 Nr. 5 a) führt sämtliche Sperrgründe dauerhaft, auch im Zustand `PROPOSED`; `blockedCode` ist der vorrangige Grund. Nr. 5 b) bindet die Freigabe zusätzlich an die nachgewiesene Behebung sämtlicher unabhängiger Gründe. Überlappung verlangt die tatsächliche Abgrenzungs-/Koordinationsprüfung. SPEC-674 Nr. 3 ergänzt `BINDING_REOPEN` zum bestehenden Authority-Port mit der ausdrücklichen Voraussetzung, dass Berechtigung und unabhängig durch die Fachdomäne festgestellte Behebung des manuellen Grundes beide vorliegen. SPEC-675 Nr. 5 b) verlangt die konkrete gesonderte Entscheidung für Freigabeperson und Bindung. Ablehnung erhält Vorlage, Revision und Gründe; gewöhnliche Vier-Augen-Freigabe allein genügt nicht. Die konkrete Sollfolge in `PRV-CT-31` enthält die abgewiesene und die entsprechend berechtigte Freigabe sowie Erhalt der Gründe/Referenzen. ADR Nr. 3 und Bau-Zelle stimmen überein. | geschlossen |
| F-2 (HIGH) | SPEC-677 Nr. 2 a) enthält jetzt die eindeutige Rangfolge von Mandanten-/Fachdomänenbindung, unabhängigen Sperrgründen, Versionssperre, sonstiger Inaktivität und lokaler Connector-Zuordnung. Bei alleiniger Versionssperre gilt `CONNECTOR_VERSION_CHANGED` mit Quarantäne und Meldung, bei allein lokal abweichender Umsetzung der wiederaufnehmbare Ausgang. Die allgemeine Inaktivitätsabweichung hat ihren eigenen Fall; SPEC-681 und ADR Nr. 5 folgen der Rangfolge. Ein Abbruch allein vor dem Schreiben durch Versionsabweichung verbraucht keinen Versuch. Sicherheitsmeldung und maßgebliche Auftragsursache bleiben unterscheidbar. `PRV-CT-29/35` sowie die Bau-Zellen prüfen Code, Meldung, Versuch, Zustand und Entzugsbehandlung. | geschlossen |
| F-3 (MEDIUM) | SPEC-682 `PRV-CT-38` fordert nun den regulären mehrteiligen Auftrag, den tatsächlich bestätigten ersten Aufruf, die danach vorgenommene berechtigte Bindungssperre mit neuer Revision und den Befund der nächsten Ausführungsprüfung. Der Fall beobachtet erhaltene Teilwirkung, Audit und ausbleibende weitere Zielwirkung sowie ausbleibendes `VERIFIED`. Das ist genau die zeitliche Bindung der Zusage aus SPEC-677 Nr. 2 a); ADR Nr. 5 und die 541-Bau-Zelle tragen denselben Gegenstand. | geschlossen |
| F-4 (MEDIUM) | SPEC-682 `PRV-CT-39` verlangt einen regulären offenen Auftrag ohne unbekannten Ausgang bei derselben erneut freigegebenen Bindung. Er beobachtet den tatsächlichen Vorab-Abgleich durch die neue freigegebene Umsetzung vor dem ersten Schreiben, die Berücksichtigung des aktuellen Befunds, vollständige Verifikation und Referenzerhalt. ADR Nr. 6 und 541-Bau-Zelle enthalten die Nachweispflicht; der gesonderte Fall `PRV-CT-36` für unbekannten Ausgang bleibt erhalten. | geschlossen |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| IAM-Betreiberbindung und Portgrenze | SPEC-674 Nr. 4 b)–e) hält allein die Betreiberbindung wirksam. Nr. 4 c) verweigert `BINDING_REOPEN` ausdrücklich für jeden Principal, zusätzlich zu den bisherigen drei Bindungsoperationen. `PRV-CT-27` enthält diese Verweigerung. Gültig belegter Betreiberwechsel übernimmt die vorhandenen Bindungen ohne zusätzliche Principal-Freigabe; andere Sperrgründe und entfernte Bindungen bleiben. Die vorhandenen öffentlichen IAM-Portsignaturen sind gewahrt. |
| Nachweis-/Schutzgrenzen | Neu auftretende Auftragsursache, Audit, Outbox und Metrik für nicht ausführbare Schutzmaßnahme, gültiger Entzug unter Restore-Sperre und erhaltene Schreibsperre sind weiterhin gemeinsam festgelegt. Die Abgrenzung zur technischen Festlegung der Situationsklassifikation bleibt. |
| Vollständiger Bauanschluss | ADR-Schärft-Feld erfasst SPEC-674 Nr. 3/4. Plan-Satztabelle, Anforderungsmatrix mit `PRV-CT-01` bis `PRV-CT-39` und `PTC-CT-01` bis `PTC-CT-07`, ADR-Fitness Function und 541-Bau-Zellen sind abgeglichen. Der Entwurf enthält die Prüfform, die spätere Produktabnahme liegt weiterhin bei Slice 541. |
| Form und Rang | ADR bleibt Proposed, vorhandene Accepted-ADR unverändert; kein Produktcode, keine Spec-Historienzeile vor Annahme. Der R2-Änderungsumfang ist auf die Befundkorrekturen begrenzt. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen Befunde.

## Verdikt

**Merge-blockierend:** nein. Die vier Befunde aus dem gemeinsamen R1-Bericht sind fachlich geschlossen. Der
Operator kann die geprüfte gemeinsame Festlegung R2 zur Annahme erhalten. Anschließende Annahme, Spec-Historie,
Slice-Closure und reguläre Produkt-/Vertragsnachweise bleiben den vorgesehenen Rollen und Bau-Slices zugeordnet.

**Übergabe:** Architect und Operator erhalten die gezielte Nachschau auf dem festen Entwurfscommit R2.
