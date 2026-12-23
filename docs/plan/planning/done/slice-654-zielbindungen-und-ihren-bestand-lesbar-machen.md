# Slice slice-654: Zielbindungen und ihren Bestand lesbar machen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Zuordnung, vorgeschlagen für
[wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md). Spec-Slice vor
[slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), der den Signaturstand von
`blf-provisioning-api` festlegt und den Bau trägt.

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i), k) ·
[ADR-0154](../../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md) ·
[ADR-0168](../../adr/0168-fehlender-connector-einer-nicht-iam-bindung.md) (angenommen) und
[ADR-0169](../../adr/0169-abloesung-und-stilllegung-einer-zielbindung.md) (vorgeschlagen; dieser Text gilt auch ohne
sie)

**Berührte Spec-Stellen:** `SPEC-428` Nr. 1 und Nr. 3 e) · `SPEC-674` Nr. 3, Nr. 4 c), d) und e) · `SPEC-675` Nr. 3 b)
und Nr. 5 · `SPEC-681` (Einleitung) · `SPEC-682` · `SPEC-288` · `ARC-103`, `ARC-223`

**Verantwortlich:** Claude (Architect, Zweig plan-start)

**Autor:** Claude (Architect). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Eine Fachdomäne kann ihre Zielbindungen lesen und auflisten, mit Zustand, Sperrgründen und Revision, und je
Bindung die Ressourcen mit Schreibsperre, Eigentum und offenen Aufträgen. Der Bericht der Initialisierung nennt
gesperrte Bindungen aller Fachdomänen, auch `iam`.

**Anlass:** Anliegen der externen Fachdomäne Open NET vom 2026-12-23, Material eines Dritten. Nach einer Versionssperre
braucht die erneute Vorlage die aktuelle `version` der Bindung (`SPEC-675` Nr. 5 a)), und keine Operation liefert sie.
Die Person, die freigibt, sieht weder offene Aufträge noch Schreibsperren.

**Vorrang:** Die Lücke betrifft jede Aktualisierung eines Connectors, auch die Rückkehr zur alten Version, nicht nur den
Wechsel auf einen anderen. Bis zur erneuten Freigabe stehen auch die Entzüge der Bindung still. Dieser Slice geht
deshalb den beiden ADRs und jeder weiteren Ergänzung der Zielbindungen vor; keine davon ist Voraussetzung.

**Einordnung:** Technik, ohne ADR. Das Lastenheft verlangt autorisierte und auditierte manuelle Entscheidungen
([LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f)) und eine Bibliothek
„mit dokumentierten öffentlichen Ports“ (k)). `SPEC-675` Nr. 3 b) und `SPEC-674` Nr. 4 d) und e) verlangen die
Sichtbarkeit im Bericht schon; `SPEC-428` Nr. 1 führt dafür kein Feld. Der Entwurf schließt diese Lücke und wählt keine
Architektur: Er ändert keine Schutzprüfung und keinen Zustand.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Bau und keine Signatur in Kotlin —
  [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) legt die Typen an.
- Keine neue Sicht für `iam`: Dort lesen die bestehenden Ports Aufträge und Bestand; eine zweite Sicht umginge deren
  Aktionen.
- Keine Entscheidung zu fehlendem Connector, Ablösung oder Stilllegung — die beiden ADRs.
- Kein Feld für die Situationssperre einer Ressource (`SPEC-675` Nr. 6): Der betroffene Auftrag nennt sie mit
  `WRITE_LOCKED`, und die Meldung nennt die Situation.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

### Liefer-Punkte

- [x] Der Entwurf aus §3 steht nach Annahme in `spec/specification.md` und `spec/architecture.md`, mit Historie-Zeile.
- [x] §3 von [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) führt
      die Zellen aus §3.

### Abnahme- und Closure-Pflichten

- [x] Annahme durch den Operator nach dem Review von Entwurf und beiden ADRs gegeneinander.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag; Beobachtungs-Register fortgeschrieben.
- [x] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update | Text unten |
| `spec/architecture.md` | update | Text unten |
| `slice-541` §3 | update | Bau-Zellen |

### Entwurf der Spezifikation

Vom Operator angenommen am 2026-12-23 und in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text.

**`SPEC-675` Nr. 5,** `DomainProvisioningPort` und Typen zusätzlich:

```text
DomainProvisioningPort {
  binding(context, domainId: Text, bindingId: Text): BindingView?
  bindings(context, domainId: Text, cursor: Text?, limit: Int?): Page<BindingView>
  bindingResources(context, domainId: Text, bindingId: Text, openOnly: Boolean, cursor: Text?, limit: Int?):
      Page<ResourceView>
}
Page<T> { items: List<T>, nextCursor: Text? }
BindingView { binding: TargetBinding, findings: List<ErrorCode> }
ResourceView { …, removalWithheld: Boolean, openOrders: List<OrderSummary> }
OrderSummary { orderId: UUID, desiredVersion: Long, kind: RESTRICTING | EXTENDING | NEUTRAL, state: OrderState,
               code: ErrorCode?, version: Long }
```

**`SPEC-675` Nr. 5,** neuer Buchstabe f):

> f) **Lesen:** `binding`, `bindings` und `bindingResources` fragen zuerst `ProvisioningAuthority` mit `READ` für die
> genannte Fachdomäne, `bindings` ohne `bindingId`; ohne Erlaubnis ist jede Kennung `ACCESS_DENIED`, auch eine
> unbekannte. Danach wird `limit` nach SPEC-288 geprüft. Eine unbekannte Bindung und eine eines anderen Mandanten oder
> einer anderen Fachdomäne ergeben gleichermaßen kein Ergebnis bzw. eine leere Seite. `resource` fragt `READ` für die
> Fachdomäne der Ressource; eine unbekannte `resourceId` und eine eines anderen Mandanten sind `ACCESS_DENIED`. Die
> Operationen ändern nichts, greifen nicht auf das Ziel zu und legen weder Feldwerte noch Zugangsdaten oder deren
> Referenz offen. `bindings` ist nach `bindingId`, `bindingResources` nach `resourceId` geordnet. `findings` nennt jeden
> geführten Sperrgrund in der Reihenfolge nach b) und danach den Befund der lesenden Instanz zur eingebundenen Umsetzung
> (`PORT_NOT_CONFIGURED` oder `CONNECTOR_VERSION_CHANGED`), jeden Code einmal; `binding.blockedCode` bleibt der
> maßgebliche Grund. `conflict` ist wahr unter der Konfliktsperre und unter der Erweiterungssperre (SPEC-676 Nr. 2 und
> Nr. 3), `removalWithheld`, solange eine Entfernung oder Schutzmaßnahme nach SPEC-676 Nr. 1 e) zurückgehalten ist.
> `openOrders` nennt jeden Auftrag der Ressource, der weder `VERIFIED` noch `DISCARDED` ist, nach `desiredVersion` und
> `orderId`; sein `version` ist der erwartete Stand für SPEC-677 Nr. 5. Mit `openOnly` stehen allein Ressourcen in der
> Liste, die einen offenen Auftrag oder eine Schreibsperre tragen, bei denen `conflict` oder `removalWithheld` wahr ist
> oder die verwaist sind und deren Behandlung nach `DISABLE` oder `REMOVE` aussteht. Eine Seite ist ein Lesestand;
> zwischen zwei Seiten kann sich der Bestand ändern, und maßgeblich bleibt die Prüfung der ausgeführten Operation.

**`SPEC-674` Nr. 3,** `AuthorityOperation` zusätzlich `READ`. Der Satz „Die Verfahren der Ports nach SPEC-675 Nr. 5
fragen ihn vor jeder Wirkung“ wird ergänzt um „und vor jedem Lesen“. **Nr. 4 c),** Zusatz:

> `READ` ist `DENY` mit `ACCESS_DENIED`; Bindungen, Bestand und Aufträge liest `iam` über ihre eigenen Ports.

**`SPEC-428` Nr. 1,** `InitializationReport` zusätzlich:

```text
bindingFindings[]: BindingFinding
BindingFinding { tenantId, domainId: String, bindingId: String, state: String, version: Long, codes[]: ErrorCode }
```

`InitializationParticipant` zusätzlich `checkBindings(): List<BindingFinding>`. Dazu:

> - `checkBindings` ruft die Initialisierung in Nr. 3 e) nach `recordInstallationSettings` auf. `blf-provisioning` prüft
>   darin jede Zielbindung nach SPEC-675 Nr. 3 b), für `iam` nach SPEC-674 Nr. 4 d) und e), schreibt Sperren mit ihrem
>   Audit und liefert jede Bindung mit Sperrgrund oder Befund. Andere Teilnehmer liefern eine leere Liste.
>
> `bindingFindings` nennt je Mandant und Fachdomäne, auch `iam`, jede solche Bindung mit Zustand, Revision und allen
> Codes in der Reihenfolge nach SPEC-675 Nr. 5 b), bei jeder Initialisierung erneut, auch wenn sie schon vorher gesperrt
> war. Es nennt weder Ziel noch Zugangsdaten. Eine fehlende technische Grundlage nach SPEC-674 Nr. 4 e) steht als
> `CAPABILITY_MISSING`.

**`SPEC-428` Nr. 3 e),** Zusatz am Ende: „ sowie Prüfung der Zielbindungen (`checkBindings`)“. Die Prüfung liegt nach
dem Restore (Nr. 3 d)), weil sie schreibt und den wiederhergestellten Stand beurteilt, und nicht in
`checkStoredConfiguration`, das allein liest.

**`SPEC-675` Nr. 3 b)** und **`SPEC-674` Nr. 4 d)** und **e):** „im Initialisierungsbericht“ erhält jeweils den Verweis
„(`bindingFindings`, SPEC-428 Nr. 1)“. **`SPEC-288`:** zu den Listen treten die nach `SPEC-675` Nr. 5 f).

**`SPEC-682`,** neue Fälle:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-69` | e), i) | Bindungen in `PROPOSED`, `ACTIVE`, `BLOCKED` mit zwei Sperrgründen, je eine eines anderen Mandanten und einer anderen Fachdomäne: `bindings` nennt über mehrere Seiten jede eigene genau einmal, mit `state`, `blockedCode`, `version` und beiden Gründen in Rangfolge; mit `READ` sind `binding` und `bindingResources` zu beiden fremden wie zur unbekannten ohne Ergebnis. Mit der gelesenen `version` gelingt die erneute Vorlage nach einer Versionssperre |
| `PRV-CT-70` | e), f), i) | Ressourcen ohne Offenes, mit Schreibsperre, mit Konflikt, mit Erweiterungssperre, mit zurückgehaltener Entfernung, verwaist mit `REMOVE` ohne Freigabe, verwaist mit `RETAIN` und mit je einem Auftrag jedes Zustands: `bindingResources` nennt Sperre, Eigentum, `conflict`, `removalWithheld` und genau die nicht abgeschlossenen Aufträge, `openOnly` lässt allein die ohne Offenes und die mit `RETAIN` weg; `decide` gelingt mit der gelesenen `version`; kein Zugriff auf Ziel oder Zugangsdaten, kein Feldwert in der Sicht; ohne `READ` und für `iam` `ACCESS_DENIED`, dieselbe Antwort für vorhandene und unbekannte Kennung und auch bei `limit` 0; mit `READ` `limit` 0 und 1001 `SCHEMA_VALIDATION_FAILED` |
| `PRV-CT-71` | e), i), l) | Initialisierung mit Versionssperre, vorher bestehender manueller Sperre, IAM-Überschneidung und IAM-Versionsbefund bei `ACTIVE`: `bindingFindings` nennt genau diese mit Zustand, Revision und Codes, eine unauffällige nicht; die zweite Initialisierung nennt die weiter gesperrten erneut, ohne neues Audit-Ereignis der Sperre; mit `RestoreNotice` steht `AUDIT_RESTORE` vor dem Ereignis der Sperre |

### Sicht

[ARC-103](../../../../spec/architecture.md#arc-103): „der Bericht nennt Zielbindungen mit Sperrgrund oder Befund“.
[ARC-223](../../../../spec/architecture.md#arc-223): „`DomainProvisioningPort`“ wird zu „`DomainProvisioningPort`, auch
mit den Lesesichten auf Zielbindungen und ihren Bestand“.

### Bau-Zellen

| Zelle | Mutation | rot |
|---|---|---|
| Sperrgründe vollständig | allein `blockedCode` | `PRV-CT-69` |
| Mandant des Kontexts | Filter fehlt | `PRV-CT-69` |
| Offene Aufträge | `HELD` oder `QUARANTINED` fehlt | `PRV-CT-70` |
| Zurückgehaltenes und Verwaistes sichtbar | `openOnly` lässt sie weg; `removalWithheld` stets falsch | `PRV-CT-70` |
| Autorisierung | `READ` nicht gefragt, je Operation | `PRV-CT-70` |
| Keine Existenzaussage | Suche der Kennung vor `READ`; Prüfung von `limit` vor `READ` | `PRV-CT-70` |
| Fachdomäne | `domainId` nicht gegen die Bindung geprüft | `PRV-CT-69` |
| Bericht für `iam` | `iam` ausgelassen | `PRV-CT-71` |
| Fortbestehende Sperre | allein neue Sperren gemeldet | `PRV-CT-71` |
| Reihenfolge | Prüfung vor dem Restore | `PRV-CT-71` |

### Abgleich

Gesucht nach `ResourceView`, `DomainProvisioningPort`, `AuthorityOperation`, `Page<`, `InitializationReport`,
„Bericht der Initialisierung“, „Initialisierungsbericht“, `TargetBinding`. Ausgang je Stelle:

- `SPEC-674` Nr. 3: `OrderStore.held` nutzt `Page` ohne Definition; der Entwurf definiert sie. `OrderStore` bleibt:
  `byResource` liefert die offenen Aufträge.
- `SPEC-675` Nr. 5: „Jede Operation fragt `ProvisioningAuthority`“ gilt schon für `resource`, ohne passenden Wert;
  `READ` schließt das. Eine Abweisung wird nach `SPEC-674` Nr. 3 auditiert, ein erfolgreiches Lesen nicht.
- `SPEC-679` Nr. 3: „Die bestehenden öffentlichen Sicht- und Connector-Typen ändern sich dadurch nicht“ meint die dort
  genannten internen Aufzeichnungen und bleibt.
- Zustand `RETIRED` aus [ADR-0169](../../adr/0169-abloesung-und-stilllegung-einer-zielbindung.md): Wird sie
  angenommen, trägt eine solche Bindung keinen Sperrgrund, `findings` ist leer, und `bindingFindings` nennt sie nicht;
  der Satz steht dort.
- `SPEC-301` Nr. 8 (`IamPage`): gleiche Form in `open-iam-api`; das BLF darf sie nicht verwenden.
- `SPEC-989` (`listHeld`): eigene Sicht der Fachdomäne `iam`, bleibt.

## 4. Trigger

**Start** (`next` → `in-progress`): Der Operator hat den Entwurf angenommen.

**Bindung nach außen:** in `done/`, bevor
[slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) den Signaturstand anlegt.

## 5. Closure-Trigger

Beide Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- `bindingResources` liest je Seite bis zu 1000 Ressourcen und deren Aufträge über `byResource`. Der Aufwand ist nicht
  gemessen; [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) baut die
  Abfrage —
  **Ausgang:** weiter offen. Träger ist §6 von
  [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), der die Abfrage baut.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

- **Ergebnis:** Der Operator hat den Entwurf am 2026-12-23 angenommen. Spezifikation und Sicht tragen ihn mit
  Historie-Zeile seit `0fadcacdf`; die Bau-Zellen stehen seit `0b2abe6e9` in
  [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md).
- **Was hat funktioniert:** Das [Review](../../../reviews/2026-12-23-adr-0168-adr-0169-slice-654-review.md) las
  den Entwurf zusammen mit [ADR-0168](../../adr/0168-fehlender-connector-einer-nicht-iam-bindung.md) und
  [ADR-0169](../../adr/0169-abloesung-und-stilllegung-einer-zielbindung.md). Der einzige blockierende Befund am Entwurf
  (F-7: Ohne Leserecht verriet die Antwort, ob es eine Bindung gibt) war vor der Annahme behoben.
- **Was ging anders als geplant:** Die Nachschau zur Übernahme fand vier weitere Befunde, keinen blockierend: ein
  Audit-Ereignis, das sich mit den Pflichtfeldern nicht bilden ließ (F-21), eine fehlende Testdatei (F-22), Zusagen
  ohne Bau-Zelle (F-23) und einen Satz ohne Bezugswort (F-24). Alle vier sind mit `b4ffd17b5` und `288668706`
  eingearbeitet; `be7259c59` ergänzt die zweite abschließende Liste, die der auditierten Abweisungen.
- **Weg durch den Lifecycle:** Der Text entstand, während der Plan noch in `open/` lag; die Übergänge nach `next/` und
  `in-progress/` sind erst bei der Closure nachgeholt.
- **Gates:** `make gates` ist auf `main` grün gelaufen, Stand `384d36160`. Dieser Slice ändert seitdem allein
  Markdown-Dateien unter `docs/` und `spec/`; dafür läuft `make docs-check-host`. Einen Auslöser der E2E-Läufe nach
  `SPEC-542` Anm. 10 Nr. 7 berührt er nicht.
- **Steering-Loop-Eintrag (Lerneintrag, geschärfte Regel):** Ein neues Audit-Ereignis oder ein neuer Code wird vor der
  Vorlage gegen die abschließenden Listen gehalten: die Liste der erfassten Vorgänge, die Pflichtfelder des Ereignisses
  und die Codes der Operation. Anlass ist F-21: `READ` machte jedes abgewiesene Lesen zum Audit-Ereignis, die Liste der
  Vorgänge und die Pflichtfelder kannten es nicht. Die Regel steht bisher allein hier und im Register.
- **Beobachtungs-Register:** neuer Beleg zu `BEO-ALL/abschliessende-liste-unvollstaendig` (F-21) und zu
  `BEO-ALL/zusage-ohne-prueffall` (F-5, F-23).
- **Folge:** Bau und Abnahme der Fälle `PRV-CT-69` bis `PRV-CT-73` liegen in
  [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md).

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert allein Dokumente.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist bei der Closure gesichtet.
Einschlägig sind `BEO-ALL/abschliessende-liste-unvollstaendig` und `BEO-ALL/zusage-ohne-prueffall`, beide mit neuem
Beleg.

Alle berührten Sub-Areas GF.
