# ADR-0200: Eine Übernahme beendet die Löschfreigabe; wer für die Bibliothek dieselbe Person ist

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) a), c), e), h), i),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c), e),
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k),
[ADR-0180](0180-wirkung-und-ende-der-loeschfreigabe.md),
[ADR-0194](0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md),
[ADR-0197](0197-abwesenheit-einer-ressource-bestaetigen.md) — bleiben, werden ergänzt

**Supersedes:** —

**Schärft:**
[SPEC-341](../../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze) Nr. 1 h),
[SPEC-348](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 3, Nr. 8
und Nr. 13,
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 2 c) und Nr. 5,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 3,
[SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

**Teil A.** Eine Löschfreigabe gilt einer Ressource. Wird unter dieser Ressource später ein anderes Objekt übernommen,
sagt kein Satz, dass die Freigabe endet. Beispiel: Die Bibliothek löscht ein Konto, unter dem gleichen Namen entsteht
von fremder Hand ein neues, und der Löschauftrag bleibt in `QUARANTINED` stehen. Übernimmt jemand das neue Konto, ohne
den Auftrag zu verwerfen, trägt die alte Freigabe ein `DELETE` am neuen Konto, etwa nach `RESUME`. Für
`releaseOwnership` schließt ADR-0194 das aus, für die übrigen Wege nicht:

| Weg zur Übernahme bei geltender Freigabe | Endet sie heute? |
|---|---|
| Nach `releaseOwnership` (`SPEC-675` Nr. 4 e)) | Ja |
| Nach dem eigenen `DELETE`, Auftrag verworfen (Nr. 4 a)) | Ja |
| Nach dem eigenen `DELETE`, Auftrag offen | Nein |
| Merkmalsbefund, das Objekt zeigt später kein eigenes Merkmal (Nr. 4 d)) | Nein |
| Erneute Übernahme einer eigenen Ressource nach einer Ablösung (Nr. 7 c)) | Nein |
| Neuer Bedarf mit `PRESENT` vor der Übernahme (Nr. 2 c) (2)) | Ja, außer ein genannter Bedarf mit `ABSENT` lebt |

**Teil B.** Die Bibliothek verlangt bei `approveBinding`, bei `adopt` nach dem Aufgeben und bei `confirmAbsence` zwei
Personen. Woran sie dieselbe Person erkennt, steht nicht da; gespeichert wird ein Principal. Ein Mensch mit zwei
Principals könnte seine eigene Vorlage freigeben. Was feststellbar ist:

| Fall | Was das Framework weiß |
|---|---|
| Fachdomäne `iam` | Kein offener Fall: Bindungen legt der Betreiber fest, `releaseOwnership` und `confirmAbsence` sind abgewiesen, das Zuordnen eines Kontos vergleicht Personen (`SPEC-364`, `SPEC-348`) |
| Externe Fachdomäne, Identitätsverwaltung in derselben Anwendung | Zuordnung von Principals zu Identitäten und Personen über `PrincipalIdentity` aus `blf-api` |
| Externe Fachdomäne ohne Identitätsverwaltung | Allein Aussteller und Kennung des Principals |

**Technik oder Zusage:** Technik.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c) verlangt eine autorisierte
Entfernung, h) eine Übernahme, die ihre Wirkung vorher zeigt.
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) und das Glossar („Dieselbe
Person“) geben den Maßstab vor. Die zwei Personen an der Bindung verlangt die Spezifikation, nicht das Lastenheft.

## Entscheidung

**Teil A — Mit der Aufnahme einer Übernahme endet eine geltende Löschfreigabe.**

1. **Jede Übernahme,** gleich auf welchem Weg. Maßgeblich ist die Transaktion, die die Übernahmeabsicht erfasst. Ein
   abgewiesenes `adopt` lässt die Freigabe bestehen.
2. **`KEEP` bleibt.** Es verlangt, nichts zu löschen, und gefährdet das übernommene Objekt nicht.
3. **Bedarf mit `ABSENT`:** Er bleibt und verlangt weiter das Löschen. Es braucht nach der Übernahme eine neue Freigabe
   für das übernommene Objekt; bis dahin ist eine Schutzmaßnahme gemeldet wie sonst ohne Freigabe.
4. **Löschauftrag:** Läuft er oder ist der Ausgang eines seiner Aufrufe unbekannt, ist `adopt` `WRITE_LOCKED`: Das
   späte `DELETE` könnte das neue Objekt treffen. Ein offener, der nicht läuft, ist mit der Aufnahme überholt; sonst
   hielte er den Auftrag der Übernahme auf.
5. **Keine neue Freigabe während der Übernahme.** Bis die Absicht endet, ist `RELEASE` `WRITE_LOCKED`. So nennt jede
   Freigabe ein Objekt, dessen Zuordnung feststeht.
6. **Keine Rückkehr.** Scheitert die Übernahme, lebt die Freigabe nicht auf. Eine Wiederholung desselben `adopt` nach
   dem Abschluss beendet keine inzwischen erteilte.

**Teil B — Mit Identitätsverwaltung vergleicht die Bibliothek Personen, ohne sie Principals.**

7. **Maßstab** ist die vorhandene Regel in `SPEC-348` Nr. 5. Er gilt für jede Regel der Bibliothek, die zwei Personen
   verlangt, auch für künftige. Vorbild ist die Vertrauenskonfiguration (`SPEC-554` Nr. 4 b)).
8. **Früherer Stand:** Die Bibliothek hält intern fest, welcher Person der Principal bei der ersten Handlung zugeordnet
   war. So hilft es nicht, die Zuordnung zwischendurch zu ändern. Die öffentlichen Sichten bleiben unverändert.
9. **Grenze:** Zwei nicht zugeordnete Principals eines Menschen erkennt die Bibliothek nicht. Kennt die Fachdomäne die
   Personen selbst, prüft sie vor dem Aufruf; `expectedVersion` bindet ihre Prüfung an die gesehene Vorlage.

**`iam`** bleibt in beiden Teilen unverändert: Die Löschfreigabe nach `SPEC-675` Nr. 2 c) gibt es dort nicht.

## Frage an den Operator

**Anforderung:** Keine. Das Lastenheft bleibt, wie es ist.

**Technik, Teil A:** Jemand hat das Löschen eines Kontos freigegeben. Danach wird unter demselben Namen ein anderes
Konto übernommen. Soll die alte Löschfreigabe damit enden?

- **Ja (Empfehlung):** Das übernommene Konto wird erst gelöscht, wenn jemand das neu freigibt. Nachteil: Soll es
  wirklich weg, ist eine zweite Freigabe nötig, und bis dahin bleibt es bestehen und gemeldet.
- **Nein:** Die alte Freigabe kann das neue Konto löschen, obwohl niemand das für dieses Konto entschieden hat.

**Technik, Teil B:** Zwei verschiedene Personen müssen eine Zielbindung vorlegen und freigeben, einen Eigentumsnachweis
aufgeben und das neue Objekt übernehmen sowie bestätigen, dass ein Objekt fehlt. Soll die Bibliothek Personen
vergleichen, wenn die Identitätsverwaltung eingebunden ist, und sonst nur die Anmeldekonten?

- **Ja (Empfehlung):** Wer zwei zugeordnete Anmeldekonten hat, kann seine eigene Vorlage nicht freigeben. Ohne
  Identitätsverwaltung bleibt diese Lücke; dann muss die Fachdomäne selbst prüfen, etwa Open PAM oder Open NET.
- **Nein:** Verglichen werden immer nur Anmeldekonten, auch wenn das Framework die Person kennt.

Beide Teile lassen sich einzeln annehmen.

## Verglichene Alternativen

**Teil A**

| Option | Pro | Contra |
|---|---|---|
| A1 — Bleibt so; die Fachdomäne verwirft den Auftrag vorher | Nichts zu bauen | Ein vergessener Schritt löscht ein fremdes Konto |
| **A2 — Endet mit der Aufnahme der Übernahme (gewählt)** | Gilt auf jedem Weg; ein Zeitpunkt, eine Transaktion | Bei gewolltem Löschen eine zweite Freigabe |
| A3 — Endet erst mit `ADOPTED` | Eine gescheiterte Übernahme lässt sie bestehen | Während der Übernahme kann der alte Auftrag senden |
| A4 — `adopt` ist abgewiesen, solange eine Freigabe gilt | Kein stiller Nebeneffekt | Beenden kann sie allein `KEEP` oder ein verworfener Auftrag; bei `ABSENT` ist `KEEP` abgewiesen |
| A5 — Freigabe nennt die stabile Kennung | Genaueste Bindung | Neues Feld im Vertrag; nicht jede Klasse belegt eine Kennung |

**Teil B**

| Option | Pro | Contra |
|---|---|---|
| B1 — Immer allein Principals | Überall gleich | Umgehbar, obwohl das Framework die Person kennt; widerspricht dem Maßstab des Glossars |
| **B2 — Personen, wenn die Identitätsverwaltung eingebunden ist, sonst Principals (gewählt)** | Vorhandener Vertrag und vorhandene Regel; kein neuer Port | Zwei Stärken je nach Komposition |
| B3 — Eigener Port, über den die Fachdomäne Personen vergleicht | Auch ohne Identitätsverwaltung möglich | Neuer Vertrag für etwas, das sie vor dem Aufruf selbst prüfen kann |
| B4 — Identitätsverwaltung ist Pflicht | Eine Stärke | [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) a) sagt die Nutzung ohne IAM zu |

## Konsequenzen

- Positiv: Keine Löschfreigabe wirkt an einem übernommenen Objekt, für das sie nicht erteilt wurde, außer nach einem
  Restore.
- Positiv: Der Personenvergleich ist im ganzen Framework derselbe.
- Aufwand: zwei Abweisungen, ein Ende der Freigabe, ein internes Feld je Vorlage, je Aufgeben und je erster Bestätigung
  eines Fehlens. Der öffentliche Vertrag erhält kein Feld, keine Operation und keinen Fehlercode.
- Folge für die Fachdomäne: Sie übergibt weiter die handelnde Person, nicht einen technischen Principal.
- Negativ, akzeptiert: Lässt sich ein `DELETE` mit unbekanntem Ausgang nicht klären, ist auch die Übernahme gesperrt.
  Schreiben könnte sie nach `SPEC-677` Nr. 3 ohnehin nicht.
- Negativ, akzeptiert: Ein Restore auf einen Stand vor der Übernahme stellt auch die alte Löschfreigabe wieder her.
  Trägt das übernommene Objekt das eigene Merkmal, kann sie es löschen. Die Fachdomäne prüft nach einem Restore
  geltende Löschfreigaben und beendet sie mit `KEEP` oder durch Verwerfen des Auftrags. Bei einem lebenden Bedarf mit
  `ABSENT` lässt sie zuerst diesen entfallen.

## Fitness Function

| Zusage | Prüfung |
|---|---|
| Freigabe endet auf jedem Weg, `KEEP` bleibt, `ABSENT` braucht eine neue | `PRV-CT-174` in `make contract-test` |
| Laufendes oder ungeklärtes Löschen, Freigabe während der Übernahme, Abweisungen, Wiederholung | `PRV-CT-175` in `make contract-test` |
| Personenvergleich mit und ohne Identitätsverwaltung | `PRV-CT-176` in `make contract-test` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text.

Der Entwurf setzt den Text nach Annahme von ADR-0193 bis ADR-0198 voraus. `PRV-CT-177` bis `PRV-CT-179` bleiben frei.

### Teil A

**SPEC-675 Nr. 2 c),** die Aufzählung der Abweisungen erhält am Ende:

> - bei `RELEASE` `WRITE_LOCKED`, solange eine Übernahmeabsicht der Ressource offen ist.

**SPEC-675 Nr. 2 c) (2),** statt „und wo eine andere Stelle es sagt“:

> mit der Aufnahme einer Übernahme (Nr. 5 d)) und wo eine andere Stelle es sagt

**SPEC-675 Nr. 5 d),** nach „Ein Aufruf mit anderer `targetIdentity` ist ein abweichender.“:

> **Löschfreigabe,** außer für `iam`: Mit der Erfassung der Übernahmeabsicht endet in derselben Transaktion eine
> geltende `RemovalRelease` mit `RELEASE`; sie ist nicht für den übernommenen Stand erteilt. Das gilt auch für die
> erneute Übernahme einer eigenen Ressource (Nr. 7 c)). `KEEP` bleibt. Sie lebt nicht auf, auch wenn die Übernahme
> scheitert, und eine Wiederholung der abgeschlossenen Übernahme beendet keine später erteilte. Ein offener Auftrag, der
> diese Freigabe braucht, ist in dieser Transaktion `DISCARDED` mit `ORDER_SUPERSEDED`. Was allein wegen dieses Löschens
> zu entfernen war, ist es danach nicht mehr; was unabhängig davon zu entfernen ist, bleibt, und die Vorschau weist es
> aus. Steht dieser Auftrag in `IN_PROGRESS` oder `RECONCILING` oder ist ein Aufruf eines löschenden, deaktivierenden
> oder dafür leerenden Auftrags noch in `calls`, gleich ob dessen Freigabe noch gilt, ist ein neues `adopt`
> `WRITE_LOCKED`, ohne Auftrag und ohne Übernahmeabsicht, und eine geltende Freigabe bleibt. Die Wiederholung einer
> abgeschlossenen Übernahme ist kein neues. Ein lebender Bedarf mit `ABSENT` bleibt; sein Löschen verlangt nach
> `ADOPTED` eine neue Freigabe, und eine Schutzmaßnahme ist bis dahin `PROTECTIVE_MEASURE_BLOCKED`. Die Vorschau weist
> einen solchen Bedarf und das Ende einer geltenden Löschfreigabe aus.

**SPEC-681,** `WRITE_LOCKED` nennt zusätzlich:

> `adopt` bei laufendem oder ungeklärtem Löschen und `releaseRemoval` mit `RELEASE` bei offener Übernahme (SPEC-675
> Nr. 2 c), Nr. 5 d))

### Teil B

**SPEC-675 Nr. 5,** nach „sonst `FOUR_EYES_VIOLATION`.“ im Absatz vor a):

> **Dieselbe Person,** außer für `iam`: Verlangt eine Regel der Bibliothek zwei Personen, vergleicht sie bei
> eingebundener Identitätsverwaltung (SPEC-348 Nr. 3) nach SPEC-348 Nr. 5 über `PrincipalIdentity`, sonst allein die
> Principals aus `issuer` und `principalId`. Sie hält dafür zur ersten Handlung den `ActorRecord` (SPEC-348 Nr. 4)
> intern fest: je Vorlage, auch einer neuen Fassung und einer Nachfolgerin, je Vermerk nach Nr. 4 e) (1) und je erster
> Bestätigung einer Abwesenheit. Ohne eingebundene Identitätsverwaltung führt er allein den Principal. Die Sichten
> zeigen weiter `PrincipalRef`. Die Transaktion einer solchen ersten Handlung und die des Vergleichs nehmen bei
> eingebundener Identitätsverwaltung zuvor den Zähler der Zuordnungen (SPEC-346 Nr. 10), vor jeder Sperre einer Bindung
> oder Ressource. Die Handlungen sind keine entscheidenden nach SPEC-348 Nr. 1; ein Principal ohne Identität ist
> zulässig. Kennt allein die Fachdomäne die Personen, weist sie dieselbe vor dem Aufruf ab; bei
> `approveBinding` bindet `expectedVersion` ihre Prüfung an die gelesene Vorlage.

**SPEC-679 Nr. 3,** nach „Er führt außerdem Abwesenheitszweifel, erste Bestätigung und Vermerk nach SPEC-675 Nr. 6.“:

> Den `ActorRecord` nach SPEC-675 Nr. 5 führen je Fassung `blf_prov_binding` und `blf_prov_binding_version` neben
> `proposedBy`, für den Vermerk und die erste Bestätigung einer Abwesenheit der Ressourcenbestand. Er entfällt mit der
> Fassung, dem Vermerk bzw. der Bestätigung.

**SPEC-341 Nr. 1 h),** statt „`open-iam-provisioning` und die Rückführung in `blf-security` verwenden ihn“:

> `open-iam-provisioning`, `blf-provisioning` und die Rückführung in `blf-security` verwenden ihn

**SPEC-348 Nr. 3,** am Ende:

> Dasselbe gilt für die Regeln der Bibliothek der Provisionierung, die zwei Personen verlangen (SPEC-675 Nr. 5).

**SPEC-348 Nr. 8,** neue Zeile:

| Regel | Verglichen | Früherer Stand | Abweisung |
|---|---|---|---|
| Bibliothek der Provisionierung, Fachdomäne außer `iam` (SPEC-675 Nr. 5) | Freigebender mit Vorlegendem einer Zielbindung; Übernehmender mit dem, der den Eigentumsnachweis aufgab; zweiter Bestätigender einer Abwesenheit mit erstem | `ActorRecord` der ersten Handlung | `FOUR_EYES_VIOLATION` |

**SPEC-348 Nr. 13,** in der Aufzählung nach „(SPEC-408 Nr. 6)“:

> , Zielbindung einer Fachdomäne vorlegen und freigeben, einen Eigentumsnachweis aufgeben und das Objekt übernehmen,
> eine Abwesenheit zweimal bestätigen (SPEC-675 Nr. 5)

### Vertragsfälle

**SPEC-682 Nr. 1:** `PRV-CT-174` und `PRV-CT-175` gehören zu Teil A, `PRV-CT-176` zu Teil B.

| Fall | Kriterium | Ablauf und Erwartung |
|---|---|---|
| `PRV-CT-174` | c), e), h), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c), e) | Fachdomäne außer `iam`, Klasse mit `REMOVE`, Vollständigkeitsbeleg. **Nach dem eigenen `DELETE`:** Löschen freigegeben und `APPLIED`, der Test legt ein Objekt gleichen Namens mit anderer Kennung an, Auftrag in `QUARANTINED`. `adopt` nach Vorschau und Freigabe: `removalRelease` leer, ein Audit-Ereignis zum Ende, alter Auftrag `DISCARDED` mit `ORDER_SUPERSEDED`, `ADOPTED`; `RESUME` des alten Auftrags sendet nichts, das Objekt steht, ebenso ein Mitglied, das altes und neues Objekt führen, auch nach einer weiteren Ableitung. Erneutes `releaseRemoval`: genau ein `DELETE`, `VERIFIED`. **Merkmalsbefund:** Bedarf `ABSENT`, Freigabe, danach zeigt das Objekt kein eigenes Merkmal: ebenso. **Schutzmaßnahme mit `ABSENT`:** nach `ADOPTED` kein `DELETE`, `PROTECTIVE_MEASURE_BLOCKED`; nach neuer Freigabe gelöscht. **`KEEP`:** überdauert die Übernahme, danach kein `DELETE` |
| `PRV-CT-175` | c), e), f) | Fremdes Objekt nach dem eigenen `DELETE`, geltende Freigabe. Je einzeln: Löschauftrag in `IN_PROGRESS`, in `RECONCILING`, Aufruf eines überholten Löschauftrags in `calls`: `adopt` ist `WRITE_LOCKED`, keine Übernahmeabsicht, Freigabe in der Sicht unverändert; nach der Klärung gelingt es. `adopt` ohne Berechtigung und mit anderer `targetIdentity` als der freigegebenen: abgewiesen, Freigabe unverändert. Offene Übernahme: `releaseRemoval` mit `RELEASE` `WRITE_LOCKED`. Übernahme scheitert, weil der Test das Objekt erneut ersetzt: keine Freigabe. Nach `ADOPTED` neue Freigabe bei lebendem Bedarf, dann Wiederholung desselben `adopt`: die neue Freigabe besteht. Freigabe durch `KEEP` beendet, Aufruf noch in `calls`: `adopt` `WRITE_LOCKED`. Nach `ADOPTED` und neuer Freigabe steht das Löschen in `IN_PROGRESS`: Die Wiederholung desselben `adopt` liefert den vorhandenen Beleg. Abbruch vor dem Commit der Aufnahme: Freigabe und Auftrag unverändert |
| `PRV-CT-176` | a), i), [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) | **Mit Identitätsverwaltung:** P1 und P2 derselben Identität, P3 einer von ihr verantworteten Dienstidentität, P4 einer anderen Person, P5 ohne Identität. Vorlage durch P1: Freigabe durch P1, P2 und P3 je `FOUR_EYES_VIOLATION` ohne Wirkung, durch P4 und in einem eigenen Lauf durch P5 gelingt sie. P2 wird nach seiner Vorlage einer anderen Identität zugeordnet: Freigabe durch P1 `FOUR_EYES_VIOLATION`. P4 wird nach der Vorlage durch P1 dessen Identität zugeordnet: `FOUR_EYES_VIOLATION`. Vorlage durch P5, danach wird P5 der Identität von P4 zugeordnet: Freigabe durch P4 `FOUR_EYES_VIOLATION`. Dasselbe mit einer neuen Fassung und einer Nachfolgerin, mit `releaseOwnership` durch P1 und `adopt` durch P2 sowie mit `confirmAbsence` durch P1 und P2. Zuordnung und Freigabe gleichzeitig: nacheinander, nie eine Freigabe durch dieselbe Person. **Ohne:** P1 und P1 `FOUR_EYES_VIOLATION`, P1 und P2 gelingt, gleiche `principalId` mit anderem `issuer` gelingt. In beiden Läufen zeigen die Sichten `PrincipalRef` |

**Rückverfolgbarkeit:**
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) nennt zusätzlich `PRV-CT-174`
bis `PRV-CT-176`,
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) `PRV-CT-174`,
[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) `PRV-CT-176`.

**Bedrohungsregister:** Keine neue Zeile. `THR-512` („ein fremdes Konto zu übernehmen“) nennt als Gegenmaßnahme und
`SEC-533` als Beleg zusätzlich `PRV-CT-174` bis `PRV-CT-176`. Allein zu Teil B: `THR-513` nennt als Gegenmaßnahme und
`SEC-534` als Beleg zusätzlich `PRV-CT-176`.

**Historie:** Die Zeile kommt mit der Annahme.

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Freigabe überdauert die Übernahme nach dem eigenen `DELETE`; nach einem Merkmalsbefund (je eine) | `PRV-CT-174` |
| Sie endet erst mit `ADOPTED` | `PRV-CT-175`, gescheiterte Übernahme |
| `KEEP` endet mit | `PRV-CT-174` |
| Der alte Löschauftrag bleibt offen | `PRV-CT-174` |
| Was wegen des Löschens zu entfernen war, bleibt geschuldet | `PRV-CT-174` |
| `ABSENT` löscht nach der Übernahme ohne neue Freigabe; gilt als entfallen (je eine) | `PRV-CT-174` |
| Das Ende wird nicht auditiert | `PRV-CT-174` |
| `adopt` gelingt bei laufendem Löschen; bei Aufruf in `calls` (je eine) | `PRV-CT-175` |
| Sperre nur bei geltender Freigabe | `PRV-CT-175`, `KEEP` (Teil A) |
| Wiederholung wird gesperrt | `PRV-CT-175`, laufendes neues Löschen (Teil A) |
| Ein abgewiesenes `adopt` beendet die Freigabe | `PRV-CT-175` |
| `RELEASE` gelingt während offener Übernahme | `PRV-CT-175` |
| Die Wiederholung von `adopt` beendet eine neue Freigabe | `PRV-CT-175` |
| Ende der Freigabe in eigener Transaktion | `PRV-CT-175`, Abbruch |
| Mit Identitätsverwaltung nur Principals verglichen; Dienstidentität nicht mitgezählt (je eine) | `PRV-CT-176` |
| Allein der heutige Stand zählt; allein der Stand der ersten Handlung (je eine) | `PRV-CT-176` |
| Vergleich ohne Zähler der Zuordnungen | `PRV-CT-176`, gleichzeitige Zuordnung |
| Ein Principal ohne Identität wird abgewiesen | `PRV-CT-176`, P5 |
| Allein `principalId` ohne `issuer` verglichen | `PRV-CT-176` |
| Fehlende Identitätsverwaltung verhindert die Freigabe | `PRV-CT-176` |

## Sicht

Die Sicht ändert sich nicht: `blf-provisioning` nutzt `blf-api` schon, und es kommt keine Vertrauensgrenze hinzu.

## Gesucht nach

`RemovalRelease`, „Löschfreigabe“, „Übernahmeabsicht“, `releaseRemoval`, `KEEP`, `adopt`, `REMOVAL_NOT_AUTHORIZED`,
`WRITE_LOCKED`, `FOUR_EYES_VIOLATION`, „andere Person“, „dieselbe Person“, `PrincipalIdentity`, `ActorRecord`,
`proposedBy`, `PRV-CT-17`, `THR-51` in Lastenheft, Spezifikation und ADRs.
Gelesen: `SPEC-341` Nr. 1 und 9, `SPEC-346` Nr. 10, `SPEC-348` Nr. 1 bis 8 und 13, `SPEC-364` Nr. 4, `SPEC-483` Nr. 9,
`SPEC-554` Nr. 4, `SPEC-646`, `SPEC-674` Nr. 1 bis 4, `SPEC-675` Nr. 2, 4, 5 und 7, `SPEC-676` Nr. 1 und 3, `SPEC-677`
Nr. 1 bis 5 und 7, `SPEC-679` Nr. 2 und 3, ADR-0180, ADR-0194, ADR-0197, ADR-0198 und ADR-0205.

Ergänzte Listen: Vergleichsstellen und Grenze (`SPEC-348` Nr. 8 und 13), Verwender von `PrincipalIdentity` (`SPEC-341`
Nr. 1 h)), Auslöser der Fehlercodes (`SPEC-681`). Das Audit nennt das Ende einer Löschfreigabe schon (`SPEC-679` Nr. 2).

**Verhältnis zu ADR-0205** (`Proposed`): Sie verlangt für das Bestätigen eines Löschens eine andere Person als die der
Löschfreigabe. Werden beide angenommen, gilt Teil B auch dort, und die Aufzählung der ersten Handlungen sowie die Zeile
in `SPEC-348` Nr. 8 nennen zusätzlich die Löschfreigabe.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass sie nach einer Übernahme regelmäßig sofort neu zum Löschen freigibt.
- Eine Fachdomäne ohne Identitätsverwaltung meldet eine Freigabe durch denselben Menschen mit zwei Principals.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`. Anlass zu Teil A ist ein Befund im Review der Übernahme von ADR-0194 in die
  Spezifikation, zu Teil B eine Lücke, die beim Lesen derselben Stellen auffiel.
- 2026-12-23: Befunde des Reviews gemeinsam mit dem Entwurf der Spezifikation eingearbeitet.
- 2026-12-23: `Accepted` durch den Operator.

*Nach `Accepted` ist diese ADR immutable; Änderungen entstehen als neue ADR mit `Supersedes ADR-0200`.*
