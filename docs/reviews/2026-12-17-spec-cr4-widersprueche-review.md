# Review-Report: Widersprüche der Spezifikation zum Lastenheft 0.105.1 — 2026-12-17

**Review-Art:** Spec-Review nach [MR-005](../../harness/conventions/MR-005-spec-review.md), beschränkt auf die
geänderten Stellen und die Stellen, die dem neuen Lastenheft widersprechen könnten

**Gegenstand:** Zweig `spec-cr4-widersprueche`, Basis `ec1127b03` auf `main`, ein Commit: `59e0fce9e`
(`spec/specification.md`: `SPEC-226` Nr. 6 d), `SPEC-346` Nr. 8, Orakel von `GOV-E2E-019` in `SPEC-317`, `SPEC-315` Nr.
7, `SPEC-424` Nr. 7, `SPEC-412` Nr. 8, `SPEC-301` Nr. 6 a), `SPEC-091`, Historie-Zeile; `spec/architecture.md`:
`ARC-097` c), Kopf-Datum). Der Commit liegt bisher nur auf dem Zweig.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

- Lastenheft 0.105.1 und `git diff cea7853c6 ec1127b03 -- spec/lastenheft.md`, wörtlich gelesen:
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) (ganz),
  [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) (ganz),
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) Beschreibung, a) bis j),
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) (`LEFT`, `SECURITY_HOLD`, Löschfrist),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) und c),
  [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) e), dazu die geänderten Hunks von
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), 05, 06, 09, 14, 15, 21, 36, 38, 50 und
  51
- Spezifikation: die geänderten Abschnitte, dazu `SPEC-042`, `SPEC-119` Nr. 3, `SPEC-224`, `SPEC-226` Nr. 5, `SPEC-337`
  Nr. 8, `SPEC-382` Nr. 1, 4 und 5, `SPEC-411` Nr. 1, 2 und 8, `SPEC-428` Nr. 1, 3 und 6; Suche nach Restore,
  Verlustfenster, Stand der Sicherung, Sicherheitssperre, Access Token, OIDC, Bearer, mTLS, SPIFFE
- Sicht: `ARC-097` (Prosa und Ablauf-Diagramm), Zustandsdiagramm der Provisionierungsaufträge, `ARC-055`, `ARC-016`,
  Garantien-Tabelle; Suche nach Restore
- `AGENTS.md` §3 (Hard Rules), `modul-03-spec.md` (Decken-Regel), vorheriger Report
  `2026-12-17-spec-personen-widersprueche-review.md`

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die Wiederanlaufsperre hat in der Spezifikation keinen zulässigen Ort. [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) sagt jetzt: „Ein nach einem Restore zurückgehaltener Auftrag ([LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g)) ist ein eigener Zustand neben dauerhaftem Fehlerstatus und Quarantäne“; ein gemischter Auftrag führt die einschränkenden Operationen aus und ist erst nach den erlaubenden erfolgreich. `SPEC-119` Nr. 3 sagt „genau einen Zustand aus der geschlossenen Menge“ von sieben Zuständen ohne diesen, und ihre Übergänge lassen keinen Halt zu: `PENDING → IN_PROGRESS` übernimmt jeder Worker, ein teilweise ausgeführter Auftrag geht über `RECONCILING` zum erneuten `apply` oder nach erschöpften Versuchen nach `QUARANTINED`. `SPEC-428` Nr. 3 d) führt die Restore-Schritte ohne die Sperre, h) nimmt danach „Provisionierungsaufträge“ wieder auf; die Sicht spiegelt beides (Zustandsdiagramm, Ablauf R1 bis R9). Folge: Wer nach der Spezifikation baut, führt nach einem angegebenen Restore einen erlaubenden Auftrag aus oder quarantäniert ihn; beides bricht [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) und „Boundary (Wiederanlaufsperre und Freigabe)“. Anders als beim Anwenden der Ablage trägt keine dieser Stellen den Vermerk, dass die Spezifikation das noch nicht festlegt. | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g), [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | `spec/specification.md` · „Ein Auftrag trägt genau einen Zustand aus der geschlossenen Menge `PENDING`, `IN_PROGRESS`, `RETRYABLE`“; dazu „Neuableitungen, nicht versandte Ereignisse“ (`SPEC-428` Nr. 3 h)); `spec/architecture.md` · „PENDING --> IN_PROGRESS : Worker übernimmt den Auftrag mit Lease“ | nein — kein Gate liest die Spezifikation gegen das Lastenheft | Geschlossene Liste schließt aus, was das neue Lastenheft zusagt |
| F-2 | HIGH | Der Sicherheitskontext des Pflichtprofils widerspricht [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) e). Nach der neuen Beschreibung von [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) erhält der Anwendungsfall „einen providerneutralen Sicherheitskontext mit den verifizierten Merkmalen nach [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) e)“: Nachweisprofil, Gültigkeitsgrenze, Bindungs- bzw. Assurance-Merkmale. `SPEC-042` legt `SecurityContext` mit einer festen Feldliste ohne diese Merkmale fest und nennt sich „die einzige Definition des Sicherheitskontexts“. Der Policy-Port (`SPEC-382` Nr. 1, `Call { time, permissions[], correlationId }`) kann sie auch nicht tragen, obwohl [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b) 3. Bedingungen über sie zulässt und [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) sie in jede Entscheidung eingehen lässt. `SPEC-091` grenzt jetzt auf das Profil OIDC ein, und dieses Profil erzeugt einen `SecurityContext` nach `SPEC-042`. Folge: Eine Umsetzung nach der Spezifikation liefert auch für OIDC einen Kontext ohne Nachweisprofil, Gültigkeitsgrenze und Bearer-Kennzeichnung; „Boundary“ von [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) („Ein Bearer-Nachweis bleibt als solcher gekennzeichnet“) und eine Bedingung des Modells auf diese Merkmale sind nicht erfüllbar. | [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) Beschreibung, [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) e), [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b) 3., [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) | `spec/specification.md` · „`SecurityContext { principalId, principalType, issuer, tenantId?, identityId?, permissions, authenticatedAt,`“ und „`Call { time, permissions[], correlationId }`“ | nein | Geschlossene Liste schließt aus, was das neue Lastenheft zusagt |
| F-3 | MEDIUM | Der Beginn der Löschfrist eines angewendeten Austritts hat zwei Lesarten. [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) „Löschfrist“ und [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) lassen sie mit dem Zeitpunkt des Eintrags beginnen. `SPEC-226` Nr. 5 lässt sie „mit `since` des Übergangs nach `DISABLED` mit `LEFT`“ beginnen und zählt die Wege abschließend auf; der Anwenden-Weg fehlt. `SPEC-224` definiert `since` als „Zeitpunkt (UTC) des letzten Übergangs“ und `deletionDueAt` als `since` plus Frist. Folge: Setzt eine Umsetzung `since` auf den Zeitpunkt des Anwendens, beginnt die Frist um das Verlustfenster später, und „Happy Path“ von [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) (Löschfrist ab dem Zeitpunkt des Eintrags) bricht. Der Vermerk „Wie das Framework sie anwendet, legt diese Spezifikation noch nicht fest“ steht in Nr. 6 d), nicht bei Nr. 5. | [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) „Löschfrist“, [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) | `spec/specification.md` · „(`DEACTIVATE`, `CHANGE_REASON`, `EXIT_DUE` oder das Aufheben“ | nein | Geschlossene Liste schließt aus, was das neue Lastenheft zusagt |
| F-4 | MEDIUM | Die Initialisierung nennt das Einschränkungsprotokoll an keiner Stelle ihres Ablaufs. [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) sagt jetzt „wendet … die Ablage … einschließlich des Einschränkungsprotokolls an“, bevor Anfragen, Aufträge, Läufe und Übergänge beginnen. `SPEC-411` Nr. 8 „wendet Löschungen … und Vermerke … an“, `SPEC-428` Nr. 3 f) verweist darauf, `ARC-097` c) sagt „erst das Löschprotokoll, dann die Vermerke“, und der Ablauf R1 bis R9 („in dieser Reihenfolge“) kennt nur diese beiden. Den Vermerk „noch nicht festgelegt“ tragen allein die vier Folgestellen (`SPEC-226`, `SPEC-346`, `SPEC-412`, `SPEC-315`). Folge: Wer den Ablauf liest, findet keine Stelle vor `READY`, an der das Protokoll angewendet wird; der neue Satz in `ARC-097` c) direkt nach der Aufzählung lässt sich als Teil der „Vermerke“ lesen (`DurableMarkArchive` führt „Sperrvermerke und Sperren“). | [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) d) | `spec/architecture.md` · „wendet je Mandant erst das Löschprotokoll, dann die“ und „dauerhafte Vermerke anwenden (ARC-097)“ | nein | Vermerk „noch nicht festgelegt“ nur an Folgestellen |
| F-5 | MEDIUM | `SPEC-226` Nr. 6 d) übernimmt den Satz aus [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) („Eine im Verlustfenster gesetzte Sicherheitssperre … gelten nach dem Restore“; „ein Aufheben im Verlustfenster setzt keine Sperre“). Für eine Sperre, die im Verlustfenster gesetzt und wieder aufgehoben wurde, sagt der erste Halbsatz „gilt“. Nach [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) entscheidet der letzte Eintrag, und „Boundary (Aufheben einer Sperre)“ verlangt J „nicht gesperrt“. Der Verweis auf e) trägt die richtige Lesart, der Text selbst nicht. Wirkung: fail-closed (J bliebe gesperrt), keine Schutzwirkung fällt aus. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e), „Boundary (Aufheben einer Sperre)“ | `spec/specification.md` · „ein Aufheben im Verlustfenster setzt keine Sperre und hebt eine im Stand“ | nein | Zwei Lesarten ohne Schutzwirkung |
| F-6 | MEDIUM | Außerhalb des Commits, im Lastenheft: Ein Eintrag nach [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) trägt keinen Auslöser, und d) lässt „die Bedingungen des ursprünglichen Übergangs“ als erfüllt gelten. Das Aufheben einer Sicherheitssperre ist nach [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) weder dem Principal erlaubt, der sie ausgelöst hat, noch einem anderen derselben Person; `SPEC-224` hält ihn in `holdTriggeredBy`, Pflicht bei `SECURITY_HOLD`. Für eine angewendete Sperre fehlt diese Angabe. Folge: Nach einem Restore kann die Person, die gesperrt hat, die angewendete Sperre selbst aufheben, oder die Prüfung scheitert an einem leeren Feld; welches, sagt keine Stelle. Zuständig: Verfasser des Lastenhefts (Change Request nach MR-006) oder eine ausgewiesene Lesart der Spezifikation. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b), d), [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) `SECURITY_HOLD` | `spec/lastenheft.md` · „Mandant, Kennung des Objekts, Art der Einschränkung, Zeitpunkt und gegebenenfalls der“ | nein | Vier-Augen-Bedingung ohne Datum nach dem Restore |
| F-7 | LOW | In `SPEC-346` Nr. 8 bindet „wenn ihr Eintrag in der Ablage steht“ grammatisch nur die geänderte Zuordnung; für die gelöste fehlt die Bedingung. [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) machen sie für beide verbindlich. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) c) | `spec/specification.md` · „Abweichend davon bleibt eine nach der Sicherung gelöste Zuordnung gelöst, und eine“ | nein | Bedingung bindet nur ein Glied der Aufzählung |
| F-8 | LOW | Die Sicht nennt in `ARC-097` c) von den fünf Arten des Protokolls nur Sicherheitssperre und Austritt. Gelöste und geänderte Zuordnungen, beendete Zuweisungen und Zugriffe fehlen; der Link auf [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) trägt sie. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) a) | `spec/architecture.md` · „gesetzte Sicherheitssperre und ein dort liegender Austritt gelten nach dem Restore“ | nein | Teilaufzählung in der Sicht |
| F-9 | INFO | Orakel `GOV-E2E-019`: „eine danach gelöste Zuordnung bleibt gelöst“ folgt [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d) wörtlich. Im Aufbau ist die Identität gelöscht, und die Löschung wird erneut angewendet. [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) („Eine erneut angewendete Löschung … geht jedem Eintrag zu demselben Objekt vor“; „Boundary (Löschung und fehlendes Objekt)“: kein Austritt) lässt die Lesart zu, dass ein Eintrag zur gelöschten Identität entfällt. Außerdem hält die Zeile nach `SPEC-346` Nr. 7 Aussteller und Kennung nicht mehr. Daran soll das Anwenden den Principal nach b) wiedererkennen. Die Wahl ist tragfähig, aber nicht als Lesart ausgewiesen; „Wie das Framework das anwendet“ ist offen. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b), e), [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d) | `spec/specification.md` · „eine danach gelöste Zuordnung bleibt gelöst (SPEC-346 Nr. 8)“ | nein | Lesart nicht ausgewiesen |
| F-10 | INFO | `SPEC-315` Nr. 7 und `SPEC-226` Nr. 6 nennen als Vorbedingung der zeitgesteuerten Übergänge nach einem Restore nur die Wiederanwendung des Löschprotokolls. [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) e) stellt das Anwenden des Einschränkungsprotokolls davor. Kein Widerspruch: Die Worker starten erst nach `READY` (`SPEC-428` Nr. 3 h)), und das Anwenden gehört zur Initialisierung. Der Zusammenhang hängt an F-4. | [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) e) | `spec/specification.md` · „Nach einem Restore (SPEC-222 Nr. 5) und der Wiederanwendung des Löschprotokolls“ | nein | Vorbedingung nur teilweise genannt |

## Antworten auf die Prüffragen

1. **Jede Änderung gegen das Lastenheft.**
   - `SPEC-226` Nr. 6 d): Der alte Satz („gilt … nach dem Restore nicht“, „Der Betreiber setzt die Sperre erneut“)
     widersprach [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
     [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore). Die neue Fassung folgt dem
     Wortlaut von [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und ist auf „wenn ihr
     Eintrag in der Ablage steht“ eingeengt, wie
     [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und
     [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) c) es verlangen. Sie ist
     minimal. Die Lesart beim Aufheben im Verlustfenster bleibt offen (F-5).
   - `SPEC-346` Nr. 8 und `GOV-E2E-019`: Das Wiederaufleben gelöster und geänderter Zuordnungen widersprach
     [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d). Die neue Fassung übernimmt d)
     fast wörtlich und erweitert nichts. Die Bedingung bindet nur ein Glied (F-7); zum Orakel siehe F-9.
   - `SPEC-315` Nr. 7 und `SPEC-424` Nr. 7: „verlorene Entzüge … wiederholt der Betreiber“ bzw. „gilt der Stand der
     Sicherung“ widersprach [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) a) für
     beendete Zuweisungen und Zugriffe. Die Wege „Entzug, Fristende oder Rezertifizierung“ sind aus a) übernommen;
     „übrige“ Entzüge bleiben beim Betreiber. Das ist richtig, denn Ausnahmen und Beziehungen stehen nach dem
     Out-of-Scope von [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) nicht im
     Protokoll.
   - `SPEC-412` Nr. 8: Eine Vertretung, die eine Sperre im Verlustfenster beendet hatte, lebte nach der alten Fassung
     wieder auf. [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) gibt der
     angewendeten Sperre und dem Austritt alle Folgen nach
     [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität), also auch das Ende der Vertretungen
     ([LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) l)). Andere beendete Vertretungen
     stehen nicht im Protokoll, deshalb bleibt „wirkt wieder“ für sie richtig. Minimal.
   - `SPEC-301` Nr. 6 a): „Aufträge und Fristen bleiben unverändert“ widersprach
     [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b). Die neue Fassung folgt dem Wortlaut („außer
     durch das Anwenden der Ablage bei der Initialisierung, und die daraus entstehenden Aufträge ruhen“). Sie löst auch
     die ältere Spannung zur erneut angewendeten Löschung, die Aufträge verwirft. Minimal.
   - `SPEC-091`: „Nur validierte Access Tokens dürfen einen `SecurityContext` erzeugen“ widersprach
     [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) und
     [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) a). Die
     Eingrenzung auf das Profil OIDC mit dem Vermerk zu den übrigen Profilen ist minimal. Der Sicherheitskontext selbst
     widerspricht aber weiter (F-2).
   - `ARC-097` c): Der alte Satz („gilt in keinem Fall; der Betreiber setzt sie erneut“) widersprach
     [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore). Der neue Satz verweist auf
     [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) und führt keine eigene
     Anforderung ein. Er ist eine Teilaufzählung (F-8) und steht neben einem Ablauf ohne das Protokoll (F-4).
2. **Übersehene Stellen.** Zwei echte Widersprüche: die Wiederanlaufsperre gegen `SPEC-119` Nr. 3, `SPEC-428` Nr. 3 d)
   und h) und das Zustandsdiagramm der Sicht (F-1) sowie der Sicherheitskontext und die Eingabe des Policy-Ports gegen
   [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung), 50, 51 und 56 e) (F-2). Dazu der
   Beginn der Löschfrist (F-3) und das Protokoll im Ablauf der Initialisierung (F-4). Ohne Widerspruch, gelesen:
   `SPEC-337` Nr. 8 (Vorgesetzte und Verantwortliche leben wieder auf; Beziehungen stehen nach dem Out-of-Scope von
   [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) nicht im Protokoll), `SPEC-411`
   Nr. 1 und 2 (auf Löschprotokoll und Vermerke beschränkt, keine geschlossene Menge der Ablage), `ARC-055`, `ARC-016`
   und `SPEC-091` Nr. 5 (kein Ausschluss anderer Profile), die Restore-Sätze in `SPEC-312`, `SPEC-347` und `SPEC-366`
   (Gegenstände außerhalb des Protokolls), `LC-E2E-010` und `IDN-E2E-017`. Zu
   [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), 14, 15, 21, 36 und 38 legt der
   Diff neue Pflichten fest (Audit des Anwendens, Freigabe als entscheidende Handlung, Grenzen der Nachweisprüfung, Port
   der Ablage, Mandanten je Vertrauensdomäne, eigene Berechtigungen). Für sie hat die Spezifikation noch keine Stelle,
   aber keine, die ihnen widerspricht.
3. **Geschlossene Listen.** `SPEC-382` Nr. 5 ist vertretbar als neue Festlegung. Das Anwenden läuft im Systemkontext,
   und nach Nr. 4 fragt ein Systemkontext den Port „allein“ für die Auflösung und die Merkmale eines Prozesses.
   Schutzoperation und Notfallentzug haben in der Spezifikation noch keinen Anwendungsfall; erst ihre Festlegung muss
   Nr. 5 ergänzen. `SPEC-119` Nr. 3 ist nicht vertretbar. [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung)
   nennt den zurückgehaltenen Auftrag ausdrücklich „einen eigenen Zustand neben dauerhaftem Fehlerstatus und
   Quarantäne“. Die geschlossene Menge mit „genau einen Zustand“ und ihren Übergängen schließt ihn heute aus, auch für
   den gemischten Auftrag (F-1). Dieselbe Klasse trifft `SPEC-042` und `Call` von `SPEC-382` Nr. 1 (F-2) sowie die
   Aufzählung in `SPEC-226` Nr. 5 (F-3).
4. **Decken-Regel und Historie.** Im Diff von Spezifikation und Sicht steht keine ADR, kein Slice, keine Welle und kein
   Commit. Die Sicht nennt nur `[LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore)`,
   Kopf-Datum ist 2026-12-17. Die Historie-Zeile nennt jede geänderte Stelle der Spezifikation mit Lastenheft-Version
   und betroffenen Anforderungen. Die Kurzform „beendete Zuweisungen und Zugriffe bleiben beendet“ lässt die Bedingung
   des Eintrags weg; die Stelle selbst trägt sie. Die Commit-Nachricht nennt nur `LH-*`-Kennungen.

**Klasse und verlangte Abdeckung.** F-1, F-2 und F-3 sind eine Klasse: „Geschlossene Liste schließt aus, was das neue
Lastenheft zusagt“. Der Commit hat zwei Glieder dieser Klasse als neue Festlegung eingeordnet und drei nicht gesehen.
Verlangt ist die vollständige Abdeckung. Die Korrektur liest jede geschlossene Menge, jede abschließende Aufzählung und
jeden Ablauf „in dieser Reihenfolge“ in Spezifikation und Sicht gegen die neuen Inhalte von
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), 09, 24, 32, 50, 51, 55 und 56. Je Fund weist sie den
Widerspruch aus oder den Vermerk „noch nicht festgelegt“, nicht nur an den drei Stellen dieses Reports.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/specification.md` `SPEC-226` Nr. 6 d) | geprüft; Befund F-5, sonst ohne Widerspruch |
| `spec/specification.md` `SPEC-346` Nr. 8 | geprüft; Befund F-7 |
| `spec/specification.md` `SPEC-317` `GOV-E2E-019` | geprüft; Befund F-9 (INFO) |
| `spec/specification.md` `SPEC-315` Nr. 7, `SPEC-424` Nr. 7 | geprüft, ohne Widerspruch; Befund F-10 (INFO) |
| `spec/specification.md` `SPEC-412` Nr. 8 | geprüft, ohne Befund |
| `spec/specification.md` `SPEC-301` Nr. 6 a) | geprüft, ohne Befund |
| `spec/specification.md` `SPEC-091` | geprüft, ohne Befund an der Stelle; Folgebefund F-2 |
| `spec/specification.md` Historie-Zeile | geprüft, ohne Befund (Decken-Regel eingehalten) |
| `spec/architecture.md` `ARC-097` c), Kopf-Datum | geprüft; Befunde F-4, F-8 |
| `spec/specification.md` `SPEC-119`, `SPEC-428`, `SPEC-042`, `SPEC-382`, `SPEC-224`, `SPEC-226` Nr. 5, `SPEC-411` | geprüft; Befunde F-1 bis F-4 |
| `spec/specification.md`, `spec/architecture.md` übrige Restore-, OIDC- und Bearer-Stellen | geprüft, ohne Widerspruch |
| `spec/lastenheft.md` [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) und d) | geprüft; Befund F-6 (außerhalb des Commits) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 4 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Geschlossene Liste schließt aus, was das neue Lastenheft zusagt · Vermerk „noch nicht
festgelegt“ nur an Folgestellen · Zwei Lesarten ohne Schutzwirkung · Vier-Augen-Bedingung ohne Datum nach dem Restore ·
Bedingung bindet nur ein Glied der Aufzählung · Teilaufzählung in der Sicht · Lesart nicht ausgewiesen · Vorbedingung
nur teilweise genannt

## Verdikt

**Merge-blockierend:** ja, F-1 und F-2. Beide sind Widersprüche zum Lastenheft. Wer nach der Spezifikation baut, bricht
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und
[LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) bzw.
[LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) und
[LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) e). Ein Widerspruch
zum Lastenheft blockiert ein Review an einer Spezifikation (Reviewer-Typ, seit slice-382). Die Decken-Regel ist
eingehalten. Eine Zusage ohne Prüfform führt der Commit nicht ein. Alle acht geänderten Stellen heben ihren früheren
Widerspruch auf.

**Nicht blockierend:** F-3, F-4, F-5, F-7, F-8 gehen an den Verfasser der Spezifikation, F-9 und F-10 bleiben im
Bericht. F-6 liegt außerhalb des Commits und geht an den Verfasser des Lastenhefts.

**Übergabe:** F-1 und F-2 gehen mit der verlangten Abdeckung der Klasse an den Verfasser der Spezifikation. Danach folgt
eine Nachschau, die allein die Korrekturen prüft. Dieser Report ersetzt keine Verifikation.

---

## Nachschau

**Gegenstand:** `git diff 87090270c..7583ff75f` auf dem Zweig `spec-cr4-widersprueche`, ein Commit: `7583ff75f`
(`spec/specification.md`: `SPEC-042`, `SPEC-092`, `SPEC-119` Nr. 3, `SPEC-224` Nr. 3, `SPEC-226` Nr. 5 und 6, `SPEC-315`
Nr. 7, `SPEC-346` Nr. 8, `SPEC-348` Nr. 1, `SPEC-382` Nr. 1 d) und Nr. 5 h), `SPEC-383`, `SPEC-384` Nr. 2 d), `SPEC-411`
Nr. 8, `SPEC-428` Nr. 3 d), f), h) und Nr. 6, Orakel von `GOV-E2E-019`, Historie-Zeile; `spec/architecture.md`:
Zustandsdiagramm und Absatz von `ARC-043`, `ARC-097` c), Ablauf mit R4b, R7 und R9). Der Commit liegt bisher nur auf dem
Zweig.

**Lauf:** einzige Nachschau nach Skill §Spec-Review, Budget und Ende Nr. 4; geprüft sind die Korrekturen zu F-1 bis F-10
und die ganze Klasse „Geschlossene Liste schließt aus, was das neue Lastenheft zusagt“. Danach wird nicht mehr
korrigiert.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

### Ausgang je Befund

| ID | Geschlossen | Stelle |
|---|---|---|
| F-1 | ja | `SPEC-119` Nr. 3 · „`DISCARDED` und *zurückgehalten*“, mit „Ihn übernimmt kein Worker“, ohne Quarantäne und Versuch, gemischter Auftrag, Freigabe; `PENDING → IN_PROGRESS` „wenn er nicht zurückgehalten ist“; `SPEC-428` Nr. 3 d) „Von da an hält das Framework …“, h) „außer den zurückgehaltenen“, Nr. 6 „hält keinen Auftrag zurück“; Sicht: Diagramm, Absatz darunter, R4b, R9. Zum Wortlaut siehe N-1 und N-2. |
| F-2 | ja | `SPEC-042` · „Die Feldliste ist insoweit nicht abschließend“ mit den Merkmalen nach [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) e) und der Bearer-Kennzeichnung; `SPEC-382` Nr. 1 d) („Ebenso trägt `call` die verifizierten Merkmale“); `SPEC-384` Nr. 2 d) (Quellen von Bedingungen); `SPEC-092` auf das Profil OIDC begrenzt. |
| F-3 | ja | `SPEC-226` Nr. 5 · „beginnt sie mit dem Zeitpunkt des Eintrags, nicht mit dem des Anwendens“; `SPEC-224` Nr. 3 mit `deletionDueAt` aus dem Zeitpunkt des Eintrags, als Lesart ausgewiesen. Rest siehe N-3. |
| F-4 | ja | `SPEC-411` Nr. 8, `SPEC-428` Nr. 3 f), `SPEC-226` Nr. 6, `SPEC-315` Nr. 7 nennen das Einschränkungsprotokoll; `ARC-097` c) und R7 ebenso. |
| F-5 | ja | `SPEC-226` Nr. 6 d) · „Maßgeblich ist der letzte Eintrag zu der Identität“; deckt H und J aus „Boundary (Aufheben einer Sperre)“. |
| F-6 | nein, außerhalb des Gegenstands | `SPEC-224` Nr. 3 weist `holdTriggeredBy` einer angewendeten Sperre als „noch nicht fest“ aus. Die Lücke liegt im Lastenheft ([LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b)) und geht als Change Request nach MR-006 an dessen Verfasser. |
| F-7 | ja | `SPEC-346` Nr. 8 · „jeweils wenn ihr Eintrag in der Ablage steht“. |
| F-8 | ja | `ARC-097` c) nennt alle fünf Arten des Protokolls. |
| F-9 | ja, Lesart ausgewiesen | `GOV-E2E-019` · „Lesart nach dem Wortlaut von [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d)“; zur Begründung siehe N-4. |
| F-10 | ja | `SPEC-226` Nr. 6 und `SPEC-315` Nr. 7 nennen das Anwenden der Ablage einschließlich des Einschränkungsprotokolls als Vorbedingung. |

### Antworten auf die Prüffragen

1. **Befunde und Klasse.** F-1 bis F-5 und F-7 bis F-10 sind geschlossen; F-6 liegt im Lastenheft. Die Klasse ist
   vollständig abgedeckt. Gelesen wurden die Zustandsmenge der Aufträge (`SPEC-119` Nr. 3), der Ablauf der
   Initialisierung (`SPEC-428` Nr. 3 und Nr. 6, Sicht R1 bis R9), die Feldlisten von Sicherheitskontext, `Call` und
   Bedingungsquellen (`SPEC-042`, `SPEC-382` Nr. 1, `SPEC-384` Nr. 2), die Ausnahmen von der Frage an die Policy
   (`SPEC-382` Nr. 5), die Menge der Aktionen (`SPEC-383`), die Liste der entscheidenden Handlungen (`SPEC-348` Nr. 1)
   und die Wege der Löschfrist (`SPEC-226` Nr. 5). Jede trägt jetzt die neue Zusage oder den Vermerk „noch nicht
   festgelegt“. Eine weitere geschlossene Menge, die das neue Lastenheft ausschließt, habe ich nicht gefunden.
2. **Neue Technik ohne Lastenheft.** Die Öffnungen legen bis auf zwei Stellen nur fest, was
   [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und
   [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) und h) wörtlich sagen.
   Kennung, Felder, Übergänge und Port bleiben offen. Zwei Sätze in `SPEC-119` Nr. 3 gehen darüber hinaus bzw. sind
   doppeldeutig: „Ihn übernimmt kein Worker“ gegen den gemischten Auftrag (N-1) und „allein die Freigabe löst ihn“
   (N-2). Die übrigen Öffnungen erweitern nichts: Die Merkmale in `SPEC-042` sind die Liste aus
   [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) e), `Call` und die
   Bedingungsquellen folgen [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b) 3. und
   [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen), die neuen Aktionen und Handlungen folgen
   [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) und j) und
   [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) c) und g), `SPEC-382` Nr. 5 h) folgt
   [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und g).
3. **Neue Widersprüche, Sicht.** Kein neuer Widerspruch zum Lastenheft. Die Sicht folgt der Spezifikation: Der Absatz
   unter dem Zustandsdiagramm von `ARC-043` nennt den zurückgehaltenen Zustand und sagt, warum das Diagramm ihn nicht
   zeigt; R4b steht nach R4 wie `SPEC-428` Nr. 3 d) („Von da an“); R7 und `ARC-097` c) nennen das
   Einschränkungsprotokoll; R9 hält erlaubende Aufträge bis zur Freigabe. N-1 betrifft auch den Satz der Sicht „Einen
   zurückgehaltenen Auftrag übernimmt kein Worker“. Innerhalb der Spezifikation bleibt eine Spannung zur
   Feldbeschreibung von `deletionDueAt` (N-3) und eine unzutreffende Begründung im Orakel (N-4).
4. **Decken-Regel und Historie.** In den hinzugefügten Zeilen von Spezifikation und Sicht steht keine ADR, kein Slice,
   keine Welle und kein Commit. Die neue Historie-Zeile nennt jede geänderte Stelle, die Lastenheft-Version und die
   betroffenen Anforderungen; sie ist eine eigene Zeile, die vorige bleibt unverändert. Das Kopf-Datum der Sicht ist
   2026-12-17.

### Neue Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | „Zurückgehalten ist ein erlaubender Auftrag … Ihn übernimmt kein Worker“, und ein gemischter Auftrag ist nach [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) erlaubend. Der nächste Satz verlangt, dass seine einschränkenden Operationen „ausgeführt“ werden, und das kann nur ein Worker. Wann er zurückgehalten wird (nach den einschränkenden Operationen), sagt die Stelle nicht; die Sicht wiederholt den Satz. Folge: Wer der ersten Lesart folgt, hält den ganzen gemischten Auftrag zurück, und der Entzug wartet bis zur Freigabe; das bräche „Entziehen … laufen sofort“ und „Boundary (gemischter Auftrag und Felder)“. Der besondere Satz trägt die richtige Lesart, nicht blockierend. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) | `spec/specification.md` · „Ihn übernimmt kein Worker,“; `spec/architecture.md` · „Einen zurückgehaltenen Auftrag übernimmt kein“ | nein | Zwei Lesarten eines neuen Zustands |
| N-2 | MEDIUM | „allein die Freigabe löst ihn“ legt mehr fest, als [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) h) sagen, und lässt offen, ob ein zurückgehaltener Auftrag verworfen wird, wenn seine Identität gelöscht wird ([LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Boundary (Löschumfang)“: offene Aufträge mit ihren Werten werden verworfen), wenn der Mandant gelöscht wird ([LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c)) oder wenn sein Ziel entfernt wird. Folge: Liest eine Umsetzung „allein“ wörtlich, bleiben Attributwerte einer gelöschten Identität in einem zurückgehaltenen Auftrag stehen. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) h) | `spec/specification.md` · „und allein die Freigabe löst“ | nein | Ausschließlichkeit ohne Lastenheft-Grundlage |
| N-3 | LOW | `SPEC-224` Nr. 3 setzt bei angewendetem Austritt `deletionDueAt` auf den Zeitpunkt des Eintrags plus Frist und lässt `since` offen. Die Feldbeschreibung in `SPEC-224` sagt weiter „`since` plus `LIFECYCLE_DELETION_PERIOD` … berechnet beim Übergang“. Mit `since` gleich dem Zeitpunkt des Anwendens widersprechen sich die beiden Stellen; mit `since` gleich dem Zeitpunkt des Eintrags nicht. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) | `spec/specification.md` · „ist nur bei `DISABLED` mit `LEFT` gesetzt: `since` plus `LIFECYCLE_DELETION_PERIOD`“ | nein | Feldbeschreibung nach Lesart nicht nachgezogen |
| N-4 | LOW | Die Lesart in `GOV-E2E-019` begründet den gleichen Ausgang damit, dass „die Zeile nach SPEC-346 Nr. 7 keinen Principal mehr nennt“. Die Zeile bleibt aber über den Schlüssel des Ports `LookupKeyProvider` erkennbar (`SPEC-346` Nr. 2); dasselbe Orakel erwartet für den Principal `IDENTITY_CONTEXT_REJECTED`. Tritt der Eintrag zurück, bleibt die Zeile und der Principal wird abgewiesen; wird er angewendet, ist der Principal ohne Identität. Die Ausgänge sind verschieden; die Lesart selbst folgt dem Wortlaut von [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d). | [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d), [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) | `spec/specification.md` · „ist der Ausgang derselbe, weil die Zeile nach SPEC-346 Nr. 7 keinen Principal mehr nennt“ | nein | Begründung einer Lesart trägt nicht |

### Negativbefunde der Nachschau

| Bereich | Ergebnis |
|---|---|
| `spec/specification.md` `SPEC-119` Nr. 3 | geprüft; Befunde N-1, N-2 |
| `spec/specification.md` `SPEC-042`, `SPEC-092`, `SPEC-382` Nr. 1 d) und Nr. 5 h), `SPEC-383`, `SPEC-384` Nr. 2 d), `SPEC-348` Nr. 1 | geprüft, ohne Befund |
| `spec/specification.md` `SPEC-428` Nr. 3 d), f), h), Nr. 6, `SPEC-411` Nr. 8 | geprüft, ohne Befund |
| `spec/specification.md` `SPEC-224` Nr. 3, `SPEC-226` Nr. 5 und 6 | geprüft; Befund N-3 |
| `spec/specification.md` `SPEC-315` Nr. 7, `SPEC-346` Nr. 8 | geprüft, ohne Befund |
| `spec/specification.md` `GOV-E2E-019` | geprüft; Befund N-4 |
| `spec/specification.md` Historie-Zeile | geprüft, ohne Befund (Decken-Regel eingehalten) |
| `spec/architecture.md` `ARC-043` (Diagramm und Absatz), `ARC-097` c), R4b, R7, R9 | geprüft; Befund N-1 (Satz der Sicht) |

### Verdikt der Nachschau

**Merge-blockierend:** nein. F-1 und F-2 sind geschlossen, ebenso alle übrigen Befunde des Commits; F-6 liegt im
Lastenheft und geht als Change Request nach MR-006 an dessen Verfasser. Es gibt keinen Widerspruch zum Lastenheft oder
zu einer ADR, keinen Verstoß gegen die Decken-Regel und keine Zusage ohne Prüfform; kein HIGH ist offen, ein Slice in
`open/` ist daher nicht nötig. N-1 und N-2 gehen an den Slice, der den zurückgehaltenen Zustand festlegt; N-3 und N-4
bleiben im Bericht. Code, der den geöffneten Mengen noch nicht folgt, stellt die Spezifikation nicht falsch dar; ihn
tragen die umsetzenden Slices. Nach dieser Nachschau wird nicht mehr korrigiert.
