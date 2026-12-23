# Review-Report: ADR-0200, Übernahme beendet die Löschfreigabe, Personenvergleich der Bibliothek — 2026-12-23

**Review-Art:** Design-Review einer vorgelegten ADR mit Spezifikationsentwurf — gegen Lastenheft, Spezifikation und
angenommene ADRs.

**Gegenstand:** [ADR-0200](../plan/adr/0200-uebernahme-beendet-die-loeschfreigabe.md) (`Proposed`) am Commit
`3ce88211fb92d0df78849477f5d71bb913dce253` auf `plan-start`, seither unverändert.
Spezifikation und Lastenheft am selben Commit.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), c), e), h), i), j),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k), Glossar „Dieselbe Person“
- SPEC-341 Nr. 1 h), SPEC-346 Nr. 10, SPEC-348, SPEC-386 Nr. 6, SPEC-674 Nr. 1, SPEC-675, SPEC-677, SPEC-679 Nr. 3 und
  Nr. 4, SPEC-680
- [ADR-0194](../plan/adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md),
  [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md) (`Accepted`)
- Report `2026-12-23-uebernahme-adr-0193-0194-review` (F-2 und F-8)

**Vorgehen:** gelesen und Abläufe am Text durchgespielt. Ausgeführt ist kein Fall; „rot“ und „grün“ folgen aus dem Text.

---

## Findings

| ID | Teil | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|---|
| F-1 | A | MEDIUM, blockiert Teil A | Das Ende der Löschfreigabe lässt stehen, was wegen des Löschens zu entfernen ist. Mit dem Löschen ist jeder Inhalt des verwalteten Umfangs „zu entfernen“, bis ein Auftrag `VERIFIED` ist oder eine Entscheidung ihn aufgibt. `DISCARDED` mit `ORDER_SUPERSEDED` ist keines von beidem. Nach der Übernahme entfernt der nächste einschränkende Auftrag deshalb Mitglieder und Feldwerte des übernommenen Objekts, ohne neue Freigabe. `KEEP` und `DISCARD` regeln das, der Entwurf nicht. Die Fälle prüfen allein, dass das Objekt steht. | SPEC-677 Nr. 5, Nr. 7 a) und b), SPEC-675 Nr. 2 c) (5) | Entwurf zu SPEC-675 Nr. 5 d); `PRV-CT-174` | ja, `PRV-CT-174` | Freigabe wirkt am neuen Objekt weiter |
| F-2 | B | MEDIUM, blockiert Teil B | Kein Ablauf prüft, dass die heutige Zuordnung der **ersten** Person zählt. In beiden Abläufen mit geänderter Zuordnung stimmt der Freigebende schon mit der gespeicherten Person überein. Vergleicht der Bau allein mit dem gespeicherten Stand, bleiben sie grün; die Mutation „allein der Stand der ersten Handlung“ wird nicht rot. | SPEC-348 Nr. 5, [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) | `PRV-CT-176`, Rote Mutationen | ja, `PRV-CT-176` | Zusage ohne Prüfform |
| F-3 | A | MEDIUM, blockiert nicht | Restore fehlt. Auf dem Stand nach dem eigenen `DELETE` und vor der Übernahme gilt die alte Freigabe wieder. Hat die Übernahme das eigene Merkmal gesetzt, ist das Objekt daran eigen, und `RESUME` oder eine neue Sollversion löscht es. Ohne Merkmal bleibt es fremd und unverändert. Es ist die allgemeine Grenze eines Restore, aber die Konsequenz „Keine Löschfreigabe wirkt an einem übernommenen Objekt“ stimmt so nicht. | SPEC-675 Nr. 4 a) und d), SPEC-680 Nr. 2 | Konsequenzen | ja, `PRV-CT-175` | Grenze nicht genannt |
| F-4 | A | LOW | Die Entscheidung Nr. 4 sperrt `adopt` bei jedem ungeklärten Aufruf eines Löschauftrags. Der Entwurf sagt es allein für einen Auftrag, „der diese Freigabe braucht“. Endete sie vorher durch `DISCARD`, `KEEP` oder einen neuen Bedarf, wird die Absicht erfasst. Schreiben kann sie wegen der Schreibsperre nicht. | Entscheidung Nr. 4 | Entwurf zu SPEC-675 Nr. 5 d) | ja, `PRV-CT-175` | Entwurf enger als Entscheidung |
| F-5 | A | LOW | Nach `ADOPTED`, neuer Freigabe und laufendem Löschen ist die Wiederholung desselben `adopt` nach dem Wortlaut `WRITE_LOCKED`. Sie soll den vorhandenen Beleg liefern. | SPEC-675 Nr. 5 d), SPEC-443 | wie F-4 | ja, `PRV-CT-175` | Wiederholung nicht ausgenommen |
| F-6 | A | LOW | „sie galt nicht dem übernommenen Objekt“ stimmt nicht, wenn eine schon eigene Ressource nach einer Ablösung zur Erweiterung des Umfangs erneut übernommen wird. Dort endet die Freigabe für dasselbe Objekt. Das ist sicher und in der Vorschau sichtbar, aber der Weg fehlt in der Tabelle. | SPEC-675 Nr. 7 c) | Kontext und Entwurf | nein, Review | Weg nicht genannt |
| F-7 | B | LOW | Der `ActorRecord` führt `identityId` und `personId`. Ort und Dauer stehen nirgends. Das ist dieselbe Klasse wie F-8 im Report `2026-12-23-uebernahme-adr-0193-0194-review`; verlangt ist deshalb die Angabe für alle drei Stellen. | SPEC-679 Nr. 3 | Entwurf Teil B | nein, Review | Ort und Dauer eines internen Felds offen |
| F-8 | B | LOW | „`expectedVersion` bindet ihre Prüfung an den gelesenen Stand“ gilt nicht für `adopt`; der Aufruf hat keinen. | SPEC-675 Nr. 5 | wie F-7 | nein, Review | Aussage zu weit |
| F-9 | B | LOW | Die Operatorfrage nennt allein die Zielbindung. Der Vergleich gilt auch für die Übernahme nach dem Aufgeben und für die Bestätigung, dass ein Objekt fehlt. | Entscheidung Nr. 7 | Frage an den Operator | nein, Review | Frage unvollständig |

## Wortlaut zu den Befunden

**F-1,** Entwurf zu SPEC-675 Nr. 5 d), nach „`DISCARDED` mit `ORDER_SUPERSEDED`.“:

> Was allein wegen dieses Löschens zu entfernen war, ist es danach nicht mehr; was unabhängig davon zu entfernen ist,
> bleibt, und die Vorschau weist es aus.

`PRV-CT-174`, erster Ablauf, nach „das Objekt steht“:

> , ebenso ein Mitglied, das altes und neues Objekt führen, auch nach einer weiteren Ableitung

Mutation: „Was wegen des Löschens zu entfernen war, bleibt geschuldet“, rot in `PRV-CT-174`.

**F-2,** `PRV-CT-176`, nach dem Satz zur Zuordnung von P4:

> Vorlage durch P5, danach wird P5 der Identität von P4 zugeordnet: Freigabe durch P4 `FOUR_EYES_VIOLATION`.

**F-3,** Konsequenzen, als akzeptierte Grenze; der Satz „Positiv: Keine Löschfreigabe …“ erhält „außer nach einem
Restore“:

> - Negativ, akzeptiert: Ein Restore auf einen Stand vor der Übernahme stellt auch die alte Löschfreigabe wieder her.
>   Trägt das übernommene Objekt das eigene Merkmal, kann sie es löschen. Die Fachdomäne prüft nach einem Restore
>   geltende Löschfreigaben und beendet sie mit `KEEP` oder durch Verwerfen des Auftrags.

Bei einem lebenden Bedarf mit `ABSENT` lässt sie zuerst diesen entfallen. Soll ein Restore solche Freigaben selbst
beenden, ist das eine neue Entscheidung.

**F-4 und F-5,** Entwurf zu SPEC-675 Nr. 5 d), statt „Steht er in `IN_PROGRESS` … und die Freigabe bleibt.“:

> Steht er in `IN_PROGRESS` oder `RECONCILING` oder ist ein Aufruf eines löschenden, deaktivierenden oder dafür
> leerenden Auftrags noch in `calls`, gleich ob dessen Freigabe noch gilt, ist ein neues `adopt` `WRITE_LOCKED`, ohne
> Auftrag und ohne Übernahmeabsicht, und eine geltende Freigabe bleibt. Die Wiederholung einer abgeschlossenen
> Übernahme ist kein neues.

**F-6,** Entwurf zu SPEC-675 Nr. 5 d), statt „sie galt nicht dem übernommenen Objekt“:

> sie ist nicht für den übernommenen Stand erteilt. Das gilt auch für die erneute Übernahme einer eigenen Ressource
> (Nr. 7 c))

**F-7,** neu im Entwurf, SPEC-679 Nr. 3:

> Den `ActorRecord` nach SPEC-675 Nr. 5 führen je Fassung `blf_prov_binding` und `blf_prov_binding_version` neben
> `proposedBy`, für den Vermerk und die erste Bestätigung einer Abwesenheit der Ressourcenbestand. Er entfällt mit der
> Fassung, dem Vermerk bzw. der Bestätigung.

SPEC-679 kommt damit in das Feld „Schärft“.

**F-8,** Entwurf zu SPEC-675 Nr. 5, letzter Satz:

> …; bei `approveBinding` bindet `expectedVersion` ihre Prüfung an die gelesene Vorlage.

**F-9,** Teil B, erster Satz der Frage:

> Zwei verschiedene Personen müssen eine Zielbindung vorlegen und freigeben, einen Eigentumsnachweis aufgeben und das
> neue Objekt übernehmen sowie bestätigen, dass ein Objekt fehlt.

## Antworten auf die Schwerpunkte

**1. Trifft das Ende jeden Weg, und geht ein Entzug still verloren?** Der Zeitpunkt ist richtig: Jede Übernahme außer
bei `iam` erfasst eine Absicht. Offen sind F-1 und F-3.

| Lage | Ergebnis |
|---|---|
| `KEEP` | Bleibt, richtig |
| Lebender Bedarf mit `ABSENT` | Bleibt geschuldet; `inSync` ist falsch, `bindingResources` mit `openOnly` nennt die Ressource, eine Schutzmaßnahme ist gemeldet |
| Verwaist, `REMOVE` | Nach `ADOPTED` als `ORPHANED` gemeldet, Behandlung steht aus |
| Löschauftrag läuft oder ungeklärt | `WRITE_LOCKED`; nach der Klärung möglich |
| Übernahme scheitert | Keine Freigabe mehr; der Bedarf bleibt sichtbar wie oben |
| Restore | F-3 |

Kein gewollter Entzug geht still verloren. Er braucht eine zweite Freigabe, und die Vorschau sagt es vorher.

**2. Personenvergleich.** Für `iam` gilt SPEC-348 mit der geschlossenen Liste der Handlungen; daran ändert sich nichts.
Bei einer externen Fachdomäne kennt das Framework Personen allein mit eingebundener Identitätsverwaltung, sonst
Aussteller und Kennung. Zwei nicht zugeordnete Principals eines Menschen erkennt es nie; ADR, Entwurf zu SPEC-348 Nr. 13
und Operatorfrage sagen das offen. Zu `confirmAbsence` passt es: Dessen ADR verlangt
„dieselbe Person“ ohne Maßstab, und
Teil B liefert ihn, ohne deren Text zu ändern.

**3. Lastenheft und Trennbarkeit.** Ohne Änderung tragfähig. Die Personenregel des Lastenhefts bindet jede
Regel „dieses Lastenhefts“; die
zwei Personen an der Bindung stehen dort nicht. Die Teile sind einzeln annehmbar: keine gemeinsame Regel, kein
gemeinsamer Fall. Wird nur einer angenommen, nennen Rückverfolgbarkeit, `THR-512` und `SEC-533` nur dessen Fälle.

**4. Fälle, Mutationen, Frage.** Bis auf F-1 und F-2 treffen sie. Die Frage zu Teil A ist verständlich und vollständig,
die zu Teil B mit F-9.

## Grenze

- [ADR-0205](../plan/adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md) ist nur für das Verhältnis
  gelesen; der Hinweis der ADR dazu stimmt.
- Uncommittete Änderungen anderer im Arbeitsbaum sind nicht geprüft.

## Negativbefunde

- **Modulgrenze:** `blf-provisioning` darf `blf-api` nutzen, und `PrincipalIdentity` liegt dort. Kein neuer Port.
- **Fehlende Umsetzung:** Ist `identity` registriert, ist `PrincipalIdentity` Pflicht; ein stiller Rückfall auf
  Principals entsteht nicht.
- **Sperrreihenfolge:** Der Zähler der Zuordnungen steht in SPEC-386 Nr. 6 vor Zielbindungen und Ressourcen; der Entwurf
  hält das ein.
- **Später eingebundene Identitätsverwaltung:** Ein Stand ohne Identität wird über die heutige
  Zuordnung seines Principals verglichen.
- **Dauersperre:** `RELEASE` ist bei offener Übernahme abgewiesen; deren Auftrag lässt sich verwerfen.
- **Übrige Enden der Freigabe:** `releaseOwnership`, entfallender Teil und neuer Bedarf bleiben unverändert.
- **Decken-Regel:** Kein Entwurfstext nennt eine ADR oder einen Slice.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 6 |
| INFO | 0 |

## Verdikt

- **Teil A: noch nicht vorlagereif.** Nach F-1 ja.
- **Teil B: noch nicht vorlagereif.** Nach F-2 ja; F-9 gehört vor die Vorlage, weil es die Frage betrifft.

Beide Richtungen sind richtig gewählt. Die Korrekturen stehen im Wortlaut oben; werden sie so übernommen, braucht es
kein weiteres Review. F-3 bis F-8 passen in denselben Commit.
