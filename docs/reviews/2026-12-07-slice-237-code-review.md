# Review-Report: slice-237, Code — 2026-12-07

**Review-Art:** Code.

**Gegenstand:** `4f14cc1348dbf517fceb3c7cf3f44f94dd60d26d`, Basis `c91f3c93`, Plan `c39efad7`.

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

- `slice-237` §3, Bereitschaftsmatrix und [AGENTS.md](../../AGENTS.md).
- [SPEC-123, SPEC-239, SPEC-241, SPEC-341, SPEC-349, SPEC-382, SPEC-388 und SPEC-501](../../spec/specification.md).
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|
| F-1 | MEDIUM | Die technischen Rückführungsphasen erlauben jeden Akteur. Die positiven Testentwürfe für `TARGET_APPLY` und `MIGRATION` verwenden den fachlichen Principal des Basiseintrags. Die Spezifikation bindet die technischen Pfade an `system/provisioning-worker` beziehungsweise `system/pseudonymization-run`. Ein am Antrag orientierter Entwurf kann außerdem seine `grantId` in beide technischen Phasen übernehmen, obwohl die technische Auflösung außerhalb der Freigabe je Objekt läuft. | `SPEC-239` Nr. 1–3, 5 und 7, `SPEC-382` Nr. 4 | `AuditIdentityChanges.kt` · `checkReidentification`; `AuditIdentityChangesTest.kt` · `val target`, `val migration` | Ja, beide Systempfade mit den vorgesehenen Akteuren bilden, pro Pfad nur den Akteur im Negativfall tauschen. Einen sonst gültigen Migrationsentwurf mit übernommener Antragskennung separat prüfen. | Technische Audit-Phase mit fachlichem Akteur |
| F-2 | MEDIUM | `IDENTITY_CONTEXT_REJECTED` akzeptiert den System-Aussteller als Akteur. Ein externer System-Sicherheitskontext wird vor der Identitätsauflösung abgewiesen. Das Ereignis nach `SPEC-349` erfasst den Principal bei der Identitätsprüfung. Die Writer-Gegenprobe benutzt für diesen Entwurf derzeit den vom Provisionierungs-Entwurf übernommenen Systemakteur. | `SPEC-349` Nr. 3 c), `SPEC-346` Nr. 3, `SPEC-382` Nr. 4 | `AuditIdentityChanges.kt` · `is AuditPrincipalLink.ContextRejected`; `SecurityTest.kt` · `action = "IDENTITY_CONTEXT_REJECTED"` | Ja, in einem gültigen Kontextabweisungsentwurf nur den Akteur auf einen Systemakteur setzen. | Kontextabweisung nennt unzulässigen Akteur |
| F-3 | MEDIUM | `REFERENCE_REMOVAL` kann einen erfolgreich ausgeführten Start oder Abschluss mit einem Systemakteur tragen, obwohl der Port Systemkontexte abweist. Der Phasenentwurf erlaubt zudem einen positiven Zähler bei einer leeren Ergebnisliste oder einen Abschluss, dessen Zähler von der Zahl der `REMOVED`-Einträge abweicht. Die Abweisung eines Systemaufrufs ist davon zu unterscheiden: Nr. 7 d) erfasst jede Abweisung. | `SPEC-501` Nr. 3 und Nr. 7 a) bis d) | `AuditIdentityChanges.kt` · `checkDataProtectionChanges`, `AuditReferenceRemoval` | Ja, beim gültigen STARTED-Entwurf den Akteur tauschen und die Ablehnung eines Systemaufrufs als Positivkontrolle erhalten. In zwei separaten Fällen allein den Zähler von STARTED beziehungsweise COMPLETED ändern. | Unzulässiger Erfolg und widersprüchlicher Phasenzähler |
| F-4 | MEDIUM | `PRINCIPAL_LINK_CHANGE`, `PRINCIPAL_BOOTSTRAP_OPENING` und `PSEUDONYMIZATION_RUN` akzeptieren etwa `VERIFIED`, obwohl dieser Ergebniswert in `SPEC-123` für die Provisionierung steht. Die Wiederaufnahme eines Pseudonymisierungslaufs nennt `RESUMED` beziehungsweise `REJECTED` bei `ACCESS_DENIED`; der derzeitige positive Abweisungsfall baut allein die Variante ohne Fortschrittsgruppe. Die genaue Ergebnisform eines Laufendes in Quarantäne ist aus diesen Stellen nicht entschieden. | `SPEC-123` d) und e), `SPEC-349` Nr. 3 a) und b), `SPEC-241` Nr. 2 c), `SPEC-484` Nr. 4 | `AuditIdentityChanges.kt` · `checkPrincipalLink`, `checkPrincipalOpening`, `pseudonymizationRun?.let` | Ja, je einen gültigen Feldentwurf mit ausschließlich geändertem `outcome = "VERIFIED"` prüfen. Die bestehende Referenz und die legitimen Abweisungs- und Wiederaufnahmevarianten beibehalten. | Audit-Ergebnis einer fachfremden Aktion |
| F-5 | MEDIUM | `AuditOrganisationChange.sourceId` nimmt jeden Text an. `SPEC-341` Nr. 10 nennt die UUID-Textform, und die vorhandene Darstellung der Quelle nach `SPEC-356` verwendet eine UUID. Eine Organisationserfassung kann so einen freien Namen statt einer Quellenkennung tragen. Die offene `transition`- und `linkRef`-Matrix deckt diesen Typentscheid im Trägertext nicht ab. | `SPEC-341` Nr. 3 und 10, `SPEC-356` Nr. 1 a) | `AuditIdentityChanges.kt` · `val sourceId: String? = null` | Ja, UUID einer vorhandenen Quelle als Positivwert und einen Namen als isolierte Gegenform prüfen, falls der Austauschtyp Text bleibt. | Quellenkennung ohne UUID-Grenze |
| F-6 | MEDIUM | `rightsChange` ist für drei Kettenwartungsaktionen gesperrt, aber bei `AUDIT_RESTORE` zulässig. Dieses Ereignis bezeichnet die wiederhergestellte Audit-Kette und ihre Lücke. Die rechtebezogenen Folgeschritte laufen gesondert. Ein Restore-Marker kann dadurch unzutreffende rechtebezogene Änderungskennungen tragen. | `SPEC-388` Nr. 3, `SPEC-222` Nr. 5, `slice-237` §3 | `AuditIdentityChanges.kt` · `NON_MUTATION_ACTIONS` | Ja, in einen gültigen Audit-Restore-Entwurf ausschließlich eine Rechteänderungsgruppe einfügen. | Kettenwartungsaktion akzeptiert Rechteänderungsgruppe |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Organisation und offene Entscheidungen | Der Restauftrag an `slice-187` benennt alle vier Organisationsaktionen, die Fallformen bei verwalteten Schreibabweisungen, das Bezugsobjekt des Ruheeintrags und `linkRef` für Relation oder die vier Stellungen. Die Änderung erfindet keine exakten `transition`-Codes. |
| Abwesenheit und alte Aufrufe | Die neuen Felder sind optional. Die Prüfungen für gruppenbezogene Felder greifen bei gefüllten Feldern. Die bisherige Reihenfolge und die bisherigen 13-, 17- und 26-Parameter-Konstruktoren werden im Quellpfad erhalten. Der Formtest ruft die alten Konstruktoren sowie die alten Masken und die neue Konstruktorform mit beiden Masken auf. |
| Writer-Schutz | Die gemeinsame Vorprüfung weist alle acht neuen gefüllten Gruppen vor der Hashbildung und vor dem ersten Append eines Stapels ab. Die Sicherheitsprobe setzt jede Gruppe separat hinter einen zulässigen Eintrag und prüft zusätzlich die direkte Hash-Funktion. Die Gruppenentwürfe müssen nach Korrektur von F-2 weiterhin die gültige Form verwenden. |
| Gebundene Typen | Die neue Datei trennt Kontextabweisung und Zustandsübergang der Principal-Zuordnung, typisiert die Zeitzonen und vermeidet Abhängigkeiten nach IAM. Die Listen der Referenz- und Rechtefelder führen Kennungen. Die Erzeugung und Herkunft der Suchwerte bleiben Sache des Schreibers und werden durch diese Tests nicht behauptet. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 6 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Technische Audit-Phase mit fachlichem Akteur · Kontextabweisung nennt
unzulässigen Akteur · Unzulässiger Erfolg und widersprüchlicher Phasenzähler · Audit-Ergebnis einer fachfremden
Aktion · Quellenkennung ohne UUID-Grenze · Kettenwartungsaktion akzeptiert Rechteänderungsgruppe.

## Verdikt

**Merge-blockierend:** ja. Die Befunde betreffen belegte Feld- und Aktionsgrenzen der neuen Audit-Formen.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Prüfung war statisch.
Das bereitgestellte Protokoll des engen statischen Gates endet mit Exit 0.
