# Review-Report: slice-238 — 2026-12-07

**Review-Art:** Code. Audit-Entwürfe für Quellen und Ziele und Vorprüfung der Kettenkodierung.

**Gegenstand:** `slice-238`, `0dd0a2d8..baeade50a76505b04f9b329e582f10f52024cc5a`, Plan `ec8d7cf4`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

- `slice-238` §1 und §3, offene Feldkombinationen bei `slice-187`, Nachschau von `slice-237`.
- `SPEC-123` a), c) und d), `SPEC-357` Nr. 1–3 und 7, `SPEC-364` Nr. 5, `SPEC-365` Nr. 5 f), `SPEC-366` Nr. 3,
  `SPEC-382` Nr. 4, `SPEC-408` Nr. 3, 4, 7 d) und 9, `SPEC-483` Nr. 9.
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) und `AGENTS.md` §3.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Gruppen für Quellenläufe, Inventar, Zieleinstellungen, Zieländerung und Bindung akzeptieren `VERIFIED` und `PERMANENT_FAILURE`. Die betreffenden Prüfpfade binden nur `REJECTED` an den Fehlercode, sodass fachfremde und unbekannte Ergebnisse durchgehen. | `SPEC-123` d), `SPEC-366` Nr. 3, `SPEC-408` Nr. 9 | `AuditSourceAndTargetChanges.kt` · `requireRejectedReason()` | ja · je gültigen Entwurf isoliert mit fachfremdem `outcome` prüfen, zulässige Quarantäne und Wiederaufnahme separat beobachten | Audit-Ergebnis einer fachfremden Aktion |
| F-2 | MEDIUM | Eine erfolgreich als `APPROVE` erfasste Freigabe kann die `derivationId` auslassen. `DERIVATION_FAILED` kann trotz gültiger Laufkennung und Quarantäne ohne `subjectId` im Entwurf stehen, obwohl das Ereignis laut Spezifikation den Fehleintrag eines einzelnen Paars erfasst. | `SPEC-408` Nr. 4, 7 d) (5), Nr. 9 | `AuditSourceAndTargetChanges.kt` · `private fun AuditEventDraft.checkDerivation` | ja · je eine vollständige erfolgreiche Freigabe und einen Fehleintrag um das jeweils erforderliche Feld verkürzen | Audit-Feld für belegten Übergang fehlt |
| F-3 | MEDIUM | Eine ausgeführte Abbildungsänderung akzeptiert einen `MAPPING`-Bezug ohne wirksame Versionsangabe. Damit nennt ein ansonsten gültiger Entwurf den von `SPEC-408` ausdrücklich geforderten Stand nicht. | `SPEC-123` c), `SPEC-408` Nr. 9 | `AuditSourceAndTargetChanges.kt` · `TARGET_CHANGE_REFERENCES[action] == objectRef.kind` | ja · erfolgreiche Abbildungsänderung mit ausschließlich entfernter `objectRef.version` | Audit-Referenz ohne gültigen Stand |
| F-4 | MEDIUM | Der festgelegte Inventarübergang `REPLACED` akzeptiert eine Lauf- oder Kontoausnahme-Referenz, eine fehlende `accountRef` und einen Systemakteur. Die Spezifikation benennt die Identität, den Suchwert des bisherigen Kontos und den bestätigenden Principal. | `SPEC-365` Nr. 5 f), `SPEC-366` Nr. 3 | `AuditSourceAndTargetChanges.kt` · `private fun AuditEventDraft.checkInventory` | ja · Referenz, Suchwert und Akteur einzeln in einem gültigen `REPLACED`-Entwurf verändern | Feste Inventarform bleibt ungebunden |
| F-5 | MEDIUM | `accountRef` akzeptiert Klartext einschließlich Distinguished Names. Die Spezifikation verlangt einen Suchwert, und §3 beansprucht die Typgrenze bereits am Port. Die genaue Textkodierung bleibt offen und ist von der 256-Bit-Suchwertform zu unterscheiden. | `SPEC-364` Nr. 5, `SPEC-366` Nr. 3 b), `slice-238` §3 | `AuditSourceAndTargetChanges.kt` · `val accountRef: String? = null` | ja · klartextförmigen Eingabewert von einem fachlichen Suchwert unterscheiden oder die Grenze ausdrücklich zum Produzenten legen | Audit-Suchwert ohne Formgrenze |
| F-6 | MEDIUM | `ACCOUNT_RELEASE` mit `EXECUTED` akzeptiert `issuer = system`. Damit kann ein Entwurf eine ausgeführte Freigabe durch den Systemkontext abbilden, den der aufrufbare Port bereits vor der Identitätsprüfung abweist. | `SPEC-382` Nr. 4, `SPEC-483` Nr. 9 | `AuditSourceAndTargetChanges.kt` · `private fun AuditEventDraft.checkAccountRelease` | ja · Systemakteur bei sonst vollständigem EXECUTED ablehnen und REJECTED mit Fehlercode weiter darstellbar halten | Audit-Erfolg mit ausgeschlossenem Akteur |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Audit-Draft und Konstruktoren | Die neue Primärsignatur ergänzt sieben optionale Parameter. Der frühere 34er-Konstruktor delegiert mit `source = null`, die frühere Zweimaskenform ist weiterhin im Reflection-Test adressiert. Der neue Test adressiert 41 Parameter plus zwei Masken und Marker. Die generierte Kopierform ist laut Plan lokal geändert. Die Prüfung dieses Laufs ist statisch. |
| Audit-Ketten-Writer | `content` ruft vor jeder Hash-Kodierung die gemeinsame Vorprüfung auf. `append` prüft alle Entwürfe vor seiner separaten Append-Schleife. Die sieben Entwürfe tragen jeweils nur eine neue Audit-Gruppe. Im Stapel steht ein zulässiger Vorgänger vor dem abzulehnenden Entwurf, und der Append-Zähler muss null bleiben. |
| Quellenherkunft und Bindungs-Teilform | Quelle in Lebenszyklus und Organisation wird separat verglichen. Ein anderer Systemakteur als `source-scheduler` für die Herkunft wird isoliert abgewiesen. Bindungskennungen, Klassen und Referenz bei einer Eindeutigkeitserklärung erhalten getrennte Typ- und Formproben. `changedBy` ist ein frei übergebener `Actor` im vorhandenen Port. |
| Planung und Dokumentation | `slice-187` trägt die offene Textkodierung, die nicht abschließend definierten Übergangscodes und die Feldkombinationen. Eine Neuableitung kann `MAPPING` oder `AUTO_ADOPT` sein. Die Kettenkodierung enthält in beiden Fällen weiterhin keine provisorischen Felder. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 6 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Audit-Ergebnis einer fachfremden Aktion · Audit-Feld für belegten Übergang fehlt ·
Audit-Referenz ohne gültigen Stand · Feste Inventarform bleibt ungebunden · Audit-Suchwert ohne Formgrenze ·
Audit-Erfolg mit ausgeschlossenem Akteur.

## Verdikt

**Merge-blockierend:** ja. Die Befunde betreffen bereits belegte Feld- oder Ergebnisbedingungen im Umfang des Slice.

**Übergabe:** F-1 bis F-6 an den Implementer. Der Review war statisch, `git diff --check` meldete keinen Befund.
