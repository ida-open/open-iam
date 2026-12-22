# Review-Report: slice-573 — 2026-12-22

**Review-Art:** gemeinsames Spec-Review nach MR-005, Entscheidungs-, Norm- und Planabgleich.

**Gegenstand:** R1 `8430b1c443124f3377713fd87fcefd825f09b1ff`, Basis `0ab251826`,
Satztabelle `f1da45651`. Patch SHA-256 `32e0d12e39f2c8c0c6c5cd51b1815a939f1f777bfe643ee18b4207c33f5a3381`.

**Skill:** `.harness/skills/reviewer.md` @ 12 · **Modell:** Codex · **Datum:** 2026-12-22.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis)*. Dieser Report friert ein. Kennungen bezeichnen die
> Artefakte, der konkrete Prüfstand die eingefrorenen Gegenstände. Die Baseline
> wird mit Tag, Regelwerk-Datei und Abschnitt zitiert.

**Eingangs-Kontext**

- Lastenheft-Draft 0.113.0, [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
  a)–i), 29 Kriterien, Out-of-Scope;
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
  [LH-QA-01](../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik).
- [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md),
  [ADR-0154](../plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md),
  [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md) (Proposed),
  genehmigter Plan 573, 541-Bauanschluss, Handoff R1 und Vorbereitung `/tmp/573-architect-startabgleich.md`.
- SPEC-443, SPEC-119, SPEC-137/138/139, SPEC-363/364/365, SPEC-450/451, SPEC-674–682, SPEC-280,
  Schnitt- und Ablaufdarstellung ARC-222/223. AGENTS.md, Harness, MR-005 und Baseline v7.0.0 Modul 10.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die fachliche Freigabe der individuellen Übernahme wird zugleich an den konkreten Verwaltungsumfang, die stabile Zielidentität und die ausgewiesenen Änderungen gebunden, es fehlt aber ein eindeutig normierter tatsächlich verfügbarer Beleg dieser Bindung über die vorhandenen Schnittstellen. Die generische Authority erhält lediglich Kontext, Fachdomäne, Operation, Bindungs- und Ressourcenkennung; der Release-Vertrag erhält nur Mandant, Ressource und Sollversion. Ohne verbindlichen Bezug des tatsächlichen Freigabebelegs auf die erlaubte Übernahme kann der Worker deren exakten Umfang und die freigegebene Zielidentität nicht sicher bestätigen. | [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d), [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i), [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md) Nr. 3 | `spec/specification.md` SPEC-674 Nr. 3 `ProvisioningAuthority`/`ReleaseCheck`; SPEC-675 Nr. 5 c/d „bezieht sich auf diese Ressource, Zielbindung, fachliche Sollversion, die im Aufruf genannten `managedFields` und `managedMembers` und die belegte Identität“; SPEC-682 `PRV-CT-58`; 541 entsprechende Zelle. | nein – zunächst konkrete verbindliche Belegbindung und reguläres Prüforakel; der geltende Prüfplan weist die fehlende konkrete Deckung einer Freigabe nicht einzeln nach. | Zugesagte Entscheidung ohne gesicherten Eingangsbeleg |
| F-2 | HIGH | Die vollständige autoritative Bedarfserfassung wird als intern verfügbarer Beleg normiert, aber der unveränderte inkrementelle Eingangsvertrag enthält keinen definierten Nachweis, welche fachliche Grundlage initial vollständig aufgebaut bzw. wann ein Wiederaufbau abgeschlossen ist. Die Norm unterscheidet den vollständigen fachlichen Bestand richtigerweise von einer vollständigen lokalen Seitenlesung, legt aber deren tatsächlichen regulären Belegfluss nicht fest; damit ist die entscheidende Voraussetzung der Verwaist-Einstufung und Entfernungsprüfung nicht verbindlich bestimmbar. Die Prüfzelle testet den angenommenen positiven oder negativen Befund, aber noch nicht die konkrete autoritative Grundlage, aus der er hervorgeht. | [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e), [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), g), [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md) Nr. 2 | SPEC-676 Nr. 1 „Bei Übernahme oder Wiederaufbau eines Bestands ist eine vollständige Ermittlung aus dem autoritativen fachlichen Bestand erforderlich“; `DesiredStateRecorder.record(tx, tenantId, domainId, demands, removed)`; SPEC-675 Nr. 2; `PRV-CT-48`, 541 entsprechende Zelle. | nein – der konkrete reguläre Beleg der Vollständigkeit bzw. ihrer fehlenden Grundlage ist erst zu normieren. | Zugesagte Entscheidung ohne gesicherten Eingangsbeleg |
| F-3 | HIGH | Der gemeinsame Worker gilt ausdrücklich auch für IAM und seine neue allgemeine Situationsprüfung nennt für mehrdeutig `WRITE_LOCKED`, für fremd `OWNERSHIP_MISSING` und für außerhalb `FIELD_NOT_MANAGED` mit Quarantäne. Die unveränderten IAM-Zielregeln verlangen auf ihren jeweiligen fachlichen Pfaden `MATCH_AMBIGUOUS` mit nicht dauerhafter Quarantäne sowie `SCOPE_VIOLATION` als dauerhaftes Ende außerhalb des Geltungsbereichs oder der zulässigen Erstübernahme; die konkrete Abbildung und Priorität der IAM-Ausgänge ist im neuen gemeinsamen Prüfpfad nicht bestimmt. | [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c), d), letzter Absatz und Out-of-Scope; [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l), [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md) Nr. 3 | SPEC-674 Nr. 2 „auch für `iam`“; SPEC-677 Nr. 2 e) „Für mehrdeutig gilt `WRITE_LOCKED` mit Quarantäne“; SPEC-138 Nr. 3/8, SPEC-137 Nr. 8, SPEC-139, SPEC-675 Nr. 5 e). | ja – reguläre bestehende IAM-Mehrdeutigkeits-, Geltungsbereichs- und Ursachencode-Fälle; gemeinsame korrekte Zuordnung muss vor dem Bau widerspruchsfrei feststehen. | Zwei Stellen derselben Festlegung ohne Abgleich |
| F-4 | MEDIUM | Die neue Klassifikation kann auch eine fachlich autorisierte Schutzmaßnahme blockieren. [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md) Nr. 4 und [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) verlangen hierfür die zusätzliche Sicherheitsmeldung; die neu zugeordneten regulären Fälle prüfen aber nur Situationsmeldung/Sperre und keine zusätzliche Sicherheitsmeldung bei diesem neu eingeführten Sperrgrund. SPEC-676 Nr. 3 und die bereits vorhandenen Prüfungen nennen Schreibsperre wegen unbekanntem Ausgang beziehungsweise Bindungssperre; der konkrete Nachweis des situationsbedingten nicht ausführbaren Schutzauftrags samt Audit, Outbox und Metrik bleibt offen. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c), e), h), [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md) Nr. 4 | SPEC-677 Nr. 2 d/e, SPEC-676 Nr. 3, SPEC-679 Nr. 2, SPEC-682 `PRV-CT-19`, `PRV-CT-35`, `PRV-CT-42`, `PRV-CT-62`, 541 neue Fallzellen. | ja – regulärer Bibliotheksfall einer durch aktuelle Situationsfakten nicht ausführbaren Schutzmaßnahme mit beobachtbarer zusätzlicher geschuldeter Sicherheitsmeldung. | Zusage ohne Prüffall |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Sechs Situationen, Vorrang, Scope und aktuelle Fakten, [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a–c | Geprüft, ohne weiteren Befund. Eindeutige Verwaltungsüberschreitung und bestätigte Abwesenheit behalten Vorrang; bisherige Einstufung ersetzt keine aktuelle Tatsache. Die Klassifikation benötigt keinen eigenen Connector-Aufruf und nimmt keine Treffermenge an. |
| Eigentums-/Identitäts- und Markersemantik | Geprüft, ohne weiteren Befund. Tatsächlich nachgewiesene bestehende Fakten, lokale stabile Bindung und Markerunterstützung werden getrennt. Unbestimmbarkeit bleibt eigener Sperrbefund, fehlende Markerfähigkeit allein begründet keinen zusätzlichen Zielvertrag. |
| Bedarf, letzter und geteilter Bedarf, unvollständiger Bestand | Geprüft. F-2 betrifft allein den noch nicht festgelegten regulären Vollständigkeitsbeleg. Übrige Rangfolge, Verwaistmeldung unabhängig von Behandlung, Erhalt verbleibender Bedarfe, Löschfreigabe und sichere negative Inventuraussage sind abgedeckt. |
| Individuelle und vorab freigegebene automatische IAM-Erstübernahme | Geprüft. F-1/F-3 betreffen die konkrete Freigabe- bzw. Fehlerfolgenbindung. Bereits gültige IAM-Konfigurationsfreigabe, individuelle IAM-Vorschau/Digest, bestehende Zielausschlüsse und Rechte-/Positivlisten sind ausdrücklich erhalten. |
| `adopt`-Rückgabe und SPEC-443 | Geprüft, ohne weiteren Befund. Verifizierte Ownership ist Voraussetzung eines Erfolgs. Offene dauerhafte Absicht und erfolgreiche Command-Aufzeichnung sind ausdrücklich getrennt; SPEC-443 Nr. 5 kennt keinen Erfolgsnachweis bei Fehlercode. SPEC-681 benennt die konkret entschiedene offene Absicht gesondert. |
| Wiederaufnahme, SPEC-677 Nr. 3/4, SPEC-678 Nr. 2, 559-Normstand | Geprüft, ohne weiteren Befund. Konkrete frühere Auftragswirkung von allgemeinem Eigentum getrennt; die drei sicheren Wiederaufnahmewege einschließlich früherer/aktueller technischer Vertragsbindung, neuer Lesung nach Wirkungsfrist, Sperre und vollständiger Verifikation bleiben erhalten. |
| Bestehende IAM- und Restore-Schutzverträge, Ausführung und Audit | Geprüft. F-3/F-4 betreffen konkrete Übergänge und verpflichtende Sicherheitsmeldung. Keine weitere Schutzabsenkung in Freigabe-, Restore-, Versions-, Bindungs- oder Wiederaufnahmevoraussetzungen gefunden. Redaction und keine zusätzlichen Kundenhooks erhalten. |
| Öffentliche Port-/Connector-Deklarationen, bestehende Fallkennungen und Prüfträger | Geprüft, ohne weiteren Befund. Die extrahierten alten/neuen öffentlichen Deklarationsblöcke sind bytegleich, ebenso alle 46 PRV-/PTC-Altfallzeilen. Neue Fallkennungen `PRV-CT-40`–`PRV-CT-68` umfassen 29 Fälle in der Lastenheft-Reihenfolge und 541 führt 29 entsprechende Zeilen. F-1, F-2 und F-4 betreffen die konkrete Prüfform innerhalb dieser Zuordnung. |
| SPEC-280, [LH-FA-63.a](../../spec/specification.md#lh-fa-63a--situationsklassifikation-des-vorab-abgleichs), ARC-222/223, ADR und Planstand | Geprüft, ohne weiteren Befund. Technischer Mapping-Eintrag, Sicht und Bauanschluss sind vorhanden, Spec-Straten tragen keine unzulässigen ADR-/Slice-Zeiger, akzeptierte ADRs unangetastet, neue ADR Proposed und noch nicht fachlich freigegeben. |

## Such- und Prüfbelege

- Fester Diff `0ab251826..8430b1c`, `git diff --check` Exit 0, Patch-Hash unabhängig bestätigt.
- `cmp` der extrahierten öffentlichen Deklarationsblöcke und Altfallzeilen Exit 0, 46 Zeilen je Altfallliste.
- Normsuche über die vollständige Spec nach `adopt`, `ADOPT`, `managedFields`, `managedMembers`,
  `ReleaseCheck`, `ProvisioningAuthority`, `DesiredStateRecorder`, `Vollständigkeit`, `Ownership`,
  `MATCH_AMBIGUOUS`, `SCOPE_VIOLATION`, `WRITE_LOCKED`, `PROTECTIVE_MEASURE_BLOCKED`, `SPEC-443`,
  `CONVERGENT_SET`, `lateEffectBound`, `READ`/`FOUND`/`ABSENT`, danach Abgleich der zugehörigen Abschnitte und 541.
- Vorhandenen Doku-Lauf R1 nach formaler Korrektur aus Handoff gelesen; keine eigenen Produktläufe,
  keine Lauf- oder Closure-Behauptung. Der Review hat keine Repository-Dateien geändert.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 3 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zugesagte Entscheidung ohne gesicherten Eingangsbeleg · Zwei Stellen derselben
Festlegung ohne Abgleich · Zusage ohne Prüffall.

**Verdikt:** Die gemeinsame Freigabe wartet auf die fachliche Korrektur und gezielte unabhängige Nachschau dieser
vier konkreten Befunde. Die übrigen Teile der neuen Situationsklassifikation tragen die vorhandene technische
Portform und die zugesagten Schutz- und Abnahmegrenzen. Keine Produktimplementierung in diesem Spec-Slice.
