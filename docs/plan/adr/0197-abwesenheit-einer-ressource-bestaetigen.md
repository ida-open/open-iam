# ADR-0197: Zwei Personen bestätigen, dass eine Ressource im Ziel fehlt

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), f), i), j),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a), c), f),
[ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md),
[ADR-0170](0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md),
[ADR-0177](0177-vertragsmodul-und-konfiguration-des-connectors.md),
[ADR-0185](0185-pruefwert-nach-dem-restore.md),
[ADR-0191](0191-entzug-ohne-lebenden-bedarf-aufgeben.md),
[ADR-0194](0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md),
[ADR-0196](0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) — bleiben, werden ergänzt

**Supersedes:** — (ADR-0170 und ADR-0177 nehmen in Kauf, dass eine von Hand gelöschte Ressource nach einem Wechsel
mehrdeutig bleibt. Sie bleibt es weiter von selbst; hinzu kommt ein Ausweg.)

**Schärft:**
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 3 und Nr. 4,
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 5 und Nr. 6,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 2 und
Nr. 3, [SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek) und das Bedrohungsregister

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Jemand löscht eine verwaltete Ressource von Hand im Ziel. Danach wechselt die Konfiguration, der Zugang oder, mit
ADR-0196, die Version des Connectors. Das Lesen liefert `ABSENT`. Das ist mehrdeutig: Das Objekt kann fehlen, oder der
neue Weg findet es nicht. Ein Entzug wird deshalb nie `VERIFIED`, und angelegt wird auch nichts. Die externe Fachdomäne
Open PAM fragt nach einem Ausweg. Die heutigen Wege:

| Weg | Ergebnis |
|---|---|
| Zurück zum früheren Zugang | Hilft, wenn die Ressource unter ihm schon vorgefunden wurde und sonst nichts gewechselt hat (`SPEC-675` Nr. 6). Oft ist er gesperrt oder abgelaufen |
| Zurück zur früheren Konfiguration | Hilft nicht; die Rückkehr ist selbst eine abweichende Freigabe (`SPEC-675` Nr. 5 b)) |
| `DISCARD` | Gibt den Entzug auf, bestätigt ihn nicht, und nur ohne Bedarf außer Schutzmaßnahmen. Eine Schutzmaßnahme bleibt blockiert gemeldet |
| `retireBinding` | Geht, sobald nichts mehr offen ist, trifft aber die ganze Bindung |
| `releaseOwnership` (ADR-0194) | Nur, wenn unter dem Namen ein anderes Objekt steht; hier steht keines |
| Objekt von Hand wieder anlegen | Neue Kennung, also ein ersetztes Objekt; gefährlich und umständlich |

Ist Anwesenheit verlangt, gibt es außer der Rückkehr keinen Weg.

**Jetzt entscheiden:** `DomainProvisioningPort` setzt auch die Fachdomäne um. Eine Operation nach dem ersten
Signaturstand von `blf-provisioning-api` bräche sie.

**Bedrohung:** Jemand bestätigt ein Fehlen, das es nicht gibt. Der Zugang besteht weiter und gilt als entzogen.

## Entscheidung

Wir wählen: **Zwei berechtigte Personen bestätigen für eine einzelne Ressource, dass sie im Ziel fehlt. Danach liest die
Bibliothek noch einmal, und ihr Ergebnis zählt.**

1. **Nur bei Zweifel.** Möglich ist es allein, wenn das letzte Lesen `ABSENT` ergab und allein der Wechsel es mehrdeutig
   macht. Zeigt das Ziel etwas oder ist es nicht lesbar, ist der Aufruf abgewiesen.
2. **Eine Operation, zweimal.** `confirmAbsence` durch die erste Person hält ihre Aussage fest. Der gleiche Aufruf durch
   eine andere wirkt. Beide haben die eigene Berechtigung `ABSENCE_CONFIRM`.
3. **Was sie aussagen:** Sie haben unabhängig vom Connector im Ziel nachgesehen, auch unter anderem Namen.
4. **Wirkung:** Der Zweifel endet. Die Bibliothek leitet neu ab und liest erneut. Zeigt das Lesen weiter nichts, ist der
   Entzug `VERIFIED`. Verlangte Anwesenheit geht den normalen Weg einer fehlenden Ressource: Die Fachdomäne entscheidet
   mit `RESTORE`, ob sie neu angelegt wird. Die Bestätigung selbst schreibt nichts.
5. **Widerlegt:** Zeigt ein späteres Lesen das Objekt mit der bisherigen Kennung, gilt die Bestätigung nicht mehr, und
   die Bibliothek meldet es. Galt durch sie ein Entzug als erledigt und braucht noch jemand das Objekt, entfernt sie
   sofort alles, was niemand verlangt. Eine Schutzmaßnahme wirkt ebenfalls sofort. Braucht niemand das Objekt mehr, ist
   es verwaist: Sein Entfernen braucht eine neue Freigabe. Alles andere legt sie der Fachdomäne vor.
6. **Grenzen bleiben.** Solange ein Aufruf ungeklärt ist, ein Auftrag läuft oder die Bindung nach einem Restore wartet,
   ist der Aufruf abgewiesen. Eine verspätete Anlage könnte das Objekt noch erzeugen.
7. **Umbenannt:** Hat ein Bestandslauf das alte Objekt unter anderem Namen gezeigt, ist der Aufruf abgewiesen;
   zeigt er es erst danach, ist die Bestätigung widerlegt.

**Warum kein Nachweis aus dem Ziel allein genügt:** Der Zweifel gilt dem Weg, auf dem gelesen wird. Ein zweites Lesen
und ein vollständiger Bestandslauf gehen denselben Weg: Fehlt dem neuen Konto ein Recht oder zeigt die neue
Konfiguration auf einen anderen Bereich, fehlt das Objekt auch dort. `PTC-CT-08` belegt die Umsetzung an einem Testziel,
nicht die Einrichtung dieses Ziels; nach einer neuen Konfiguration ist er schon bestanden, und der Zweifel besteht
trotzdem. Es braucht einen Blick von außen.

**Verhältnis zu `releaseOwnership`:** Dort sieht die Bibliothek selbst, dass das Objekt ein anderes ist; eine Person
genügt, weil danach eine zweite übernehmen muss. Hier sieht sie nichts, und die Aussage lässt einen Entzug als erledigt
gelten. Deshalb eigene Berechtigung und zwei Personen für dieselbe Aussage. Erscheint später ein Objekt mit anderer
Kennung, gilt ADR-0194.

**Lastenheft:** Es trägt das ohne Änderung, mit dieser Lesart: Abwesenheit meldet weiter allein der Connector, und
`VERIFIED` folgt weiter allein aus einem Lesen
([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f)). Die beiden Personen
räumen den Zweifel aus, den die Spezifikation nach einem Wechsel selbst setzt. Die Sperre bei unbekanntem Ausgang, die
Schreibprüfungen und die Löschfreigabe bleiben; keine Schutzgrenze wird umgangen. Das Vorbild steht schon in der
Spezifikation: Nach einem Restore bestätigen zwei Personen mit einer Freigabe, dass kein unauffindbares Objekt besteht
(ADR-0185).

**`iam`** bleibt unverändert: Dort entsteht dieser Zweifel nicht, und die Operation ist abgewiesen.

## Geprüfte Abläufe

| Ablauf | Ergebnis |
|---|---|
| Gelöscht, Konfiguration gewechselt, Entzug offen, zwei Bestätigungen | Lesen, `VERIFIED`, kein Aufruf |
| Schutzmaßnahme `ABSENT` | Ebenso; die Meldung endet |
| Anwesenheit verlangt | Erst nach `RESTORE` genau eine Anlage |
| Zwischen erster und zweiter Bestätigung ändert sich ein Bedarf, die Bindung oder der Zugang | Die erste entfällt und ist zu wiederholen |
| Nach der Bestätigung wechselt der Zugang erneut | Kein neuer Zweifel: Die Aussage gilt dem Ziel, nicht dem Leseweg. `VERIFIED` folgt erst aus dem Lesen unter dem neuen Zugang |
| Restore auf den Stand vor der Bestätigung | Der Zweifel ist wieder da; wartet die Bindung, erst danach |
| Quellobjekt gelöscht, Entzug hing am Zweifel | Mit `VERIFIED` entfällt auch die Ressource samt Angaben |

## Akzeptierte Grenzen

- Die Bibliothek prüft die Aussage nicht. Irren sich beide, gilt ein bestehender Zugang als entzogen, bis ein Lesen ihn
  zeigt. Findet der Connector das Objekt nie, bleibt es unbemerkt.
- Ist mit der Bestätigung auch die Ressource entfallen, weil ihr Quellobjekt gelöscht ist, gibt es keine Widerlegung.
  Ein Bestandslauf nennt das Objekt dann als nicht geführt.
- Ein umbenanntes Objekt erkennt allein ein Bestandslauf im Umfang der Bindung. Die Anwenderdokumentation empfiehlt
  einen vor der Bestätigung.
- Fehlt nur ein Mitglied oder Feldwert, gilt diese Operation nicht. Dort sendet die Bibliothek den Entzug ohnehin.
- Bleibt der Ausgang eines Aufrufs unbekannt, bleibt auch dieser Weg zu. Das verlangt das Lastenheft.

## Frage an den Operator

**Anforderung:** Keine. Das Lastenheft bleibt, wie es ist; ADR und Entwurf nennen die Lesart, auf der das beruht.

**Technik:** Ein Objekt wurde von Hand im Ziel gelöscht, und danach wurde die Konfiguration, das Konto oder die Version
des Connectors gewechselt. Die Bibliothek kann dann nicht sicher sagen, ob das Objekt fehlt oder nur nicht gefunden
wird. Sollen zwei berechtigte Personen bestätigen dürfen, dass es fehlt?

- **Ja (Empfehlung):** Ein Entzug lässt sich danach abschließen, und ein weiter benötigtes Objekt kann neu angelegt
  werden. Die Bibliothek liest vorher noch einmal. Taucht das Objekt später auf, meldet sie es und holt den
  Entzug nach. Braucht es niemand mehr, muss das Löschen neu freigegeben werden.
  Nachteil: Irren sich beide Personen, gilt ein bestehender Zugang als entfernt.
- **Nein:** Solche Entzüge bleiben dauerhaft offen und gemeldet, und ein benötigtes Objekt wird nicht neu angelegt.
  Später nachzurüsten bräche die Schnittstelle für Open PAM und Open NET.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Bleibt so | Nichts zu bauen; nie ein falsches „erledigt“ | Kein Weg bei Schutzmaßnahme und verlangter Anwesenheit; mit ADR-0196 häufiger |
| **B — Zwei Personen bestätigen, danach liest die Bibliothek (gewählt)** | Blick von außen; auditiert; widerlegbar; einzelne Ressource | Eine Operation und eine Berechtigung mehr; ruht auf einer Aussage |
| C — Nachweis aus dem Ziel: vollständiger Bestandslauf und `PTC-CT-08` | Keine Handarbeit | Liest auf demselben zweifelhaften Weg; belegt gerade nicht, was fraglich ist. Nicht jedes Ziel liefert vollständige Läufe |
| D — B, aber C zusätzlich als Pflicht | Findet manche Umbenennung | Schließt Ziele ohne vollständige Läufe aus; der Befund zur Umbenennung wirkt auch ohne Pflicht |
| E — Eine Person genügt | Einfacher | Eine einzelne Falschaussage ließe einen Entzug als erledigt gelten |

## Konsequenzen

- Positiv: ADR-0196 lässt keine Ressource ohne Ausweg zurück.
- Aufwand: eine Operation, ein Wert in `AuthorityOperation`, zwei Felder in `ResourceView`, drei Vertragsfälle. Alles
  gehört in den ersten Signaturstand von `blf-provisioning-api`.
- Folge für die Fachdomäne: Sie bietet die Operation zwei Personen an und übergibt jeweils die handelnde. Ruft sie immer
  unter demselben technischen Principal auf, ist jeder zweite Aufruf `FOUR_EYES_VIOLATION`.

## Fitness Function

| Zusage | Prüfung |
|---|---|
| Zwei Personen, Lesen, Abschluss oder Neuanlage | `PRV-CT-171` in `make contract-test` |
| Abweisungen ohne Wirkung | `PRV-CT-172` in `make contract-test` |
| Widerlegung durch ein späteres Lesen, Restore | `PRV-CT-173` in `make contract-test` |
| Signatur vor dem ersten Stand | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text.

- Eigene Ergänzung: Die Zeile `FOUR_EYES_VIOLATION` der Fehlercodes nennt die zweite Bestätigung durch dieselbe Person.
- Eigene Ergänzung: „Eine Bestätigung, die nichts beendet, erfasst kein Ereignis“ (`SPEC-679` Nr. 2) meint die
  Bestätigung der Umgebung und sagt das jetzt; die erste Bestätigung einer Abwesenheit wird erfasst.
- Der Sicherheitstest zu `THR-513` ist `SEC-534`.
- Nachtrag zu Entscheidung Nr. 4: `SPEC-677` Nr. 4 und Nr. 7 a) nehmen die bestätigte Abwesenheit von der Regel zum
  Wechsel des Zugangs aus; sonst ginge der Entzug eines zuvor bestätigten Mitglieds oder Feldwerts noch einmal hinaus.
- Weitere rote Mutation: „Der Entzug wird trotz bestätigter Abwesenheit gesendet“, rot in `PRV-CT-171`.

**SPEC-674 Nr. 3,** `AuthorityOperation` erhält nach `OWNERSHIP_RELEASE` den Wert `ABSENCE_CONFIRM`. **Nr. 4,** im Satz
zu `OWNERSHIP_RELEASE`: Auch auf `ABSENCE_CONFIRM` antwortet `ProvisioningAuthority` für `iam` mit `DENY` und
`ACCESS_DENIED`.

**SPEC-675 Nr. 5,** `DomainProvisioningPort` erhält nach `releaseOwnership`:

```text
confirmAbsence(context, commandId, resourceId: UUID, expectedVersion: Long, causeCode: Text): Boolean
```

`ResourceView` erhält nach `previousFoundElsewhere` die Felder `absenceUnconfirmed: Boolean` und
`absenceStatedBy: PrincipalRef?`. **Nr. 5 f)** dazu:

> `absenceUnconfirmed` ist wahr, solange der Abwesenheitszweifel nach Nr. 6 besteht; `absenceStatedBy` nennt die Person
> der ersten Bestätigung, solange sie gilt.

**SPEC-675 Nr. 6,** nach „Abwesenheit unter dem aktuellen Zugang“:

> **Abwesenheit bestätigen,** außer für `iam`: Ein **Abwesenheitszweifel** besteht, wenn das letzte Lesen einer
> Ressource unter der geltenden Fassung und dem aktuellen Zugang `ABSENT` ergab und allein Nr. 5 b), Nr. 7 c), der
> vorige Absatz oder eine Widerlegung durch einen Umbenennungsbefund es als mehrdeutig werten. `confirmAbsence`
> fragt `ABSENCE_CONFIRM`; `causeCode` hat die Form nach SPEC-677 Nr. 6 a), `expectedVersion` ist die `desiredVersion`.
> Mit dem Aufruf sagt die Person aus, dass sie unabhängig
> vom Connector festgestellt hat, dass das Objekt im Ziel fehlt, auch unter anderem Namen. Nach der Autorisierung ist
> er, auditiert und ohne Wirkung,
> - `BINDING_NOT_ACTIVE`, wenn die Bindung nicht `ACTIVE` ist,
> - `CAPABILITY_MISSING`, solange sie nach einem Restore wartet (Nr. 3 b)),
> - `WRITE_LOCKED`, solange `calls` nicht leer ist, ein Auftrag der Ressource in `IN_PROGRESS` oder `RECONCILING` steht
>   oder eine Übernahmeabsicht offen ist,
> - `OBJECT_VERSION_CONFLICT` ohne Abwesenheitszweifel, bei anderer `desiredVersion` oder solange ein
>   Umbenennungsbefund besteht (Nr. 4 e)),
> - `FOUR_EYES_VIOLATION`, wenn die geltende erste Bestätigung von derselben Person stammt.
>
> Eine unbekannte `resourceId` und eine eines anderen Mandanten sind `ACCESS_DENIED`. Der Aufruf greift nicht auf das
> Ziel zu. Ohne geltende erste Bestätigung hält er sie mit der Person fest und liefert `false`. Sie entfällt mit einer
> neuen `desiredVersion`, einer Freigabe, einer Ablösung, einem Wechsel des Zugangs und dem Ende des
> Abwesenheitszweifels. Der Aufruf einer anderen Person liefert `true` und wirkt in einer Transaktion unter der Sperre
> der Ressource: Ihre Abwesenheit steht einer zuletzt verifizierten gleich (Nr. 5 b), voriger Absatz, Nr. 7 c)), bis ein
> Schreibaufruf gesendet wird oder ein Lesen das Objekt zeigt, und die Bibliothek leitet mit neuer `desiredVersion` neu
> ab und vermerkt die Bestätigung. Die Aufträge lesen erneut; erst dieses Lesen erfüllt einen Entzug, und eine Anlage
> folgt SPEC-677 Nr. 7 e).
>
> **Widerlegung:** Zeigt ein späteres Lesen oder ein Bestandslauf unter der `ResourceRef` ein Objekt mit der bisherigen
> stabilen Kennung, ohne belegte Kennung einen eindeutig eigenen Treffer, entfällt der Vermerk, auditiert und gemeldet.
> Die Bibliothek leitet mit neuer `desiredVersion` neu ab. Lebt ein Bedarf ohne `protective` und galt seit der
> Bestätigung ein Entzug auf ein `ABSENT` hin als erledigt, ist jeder gezeigte Inhalt des verwalteten Umfangs, den der
> Sollzustand nicht verlangt, ohne Vorlage nach SPEC-677 Nr. 7 c) zu entfernen; dass es einen solchen Entzug gab, hält
> der Vermerk ohne Namen und Werte fest. In jedem anderen Fall ist ein nicht verlangter Inhalt eine Abweichung nach dort
> c). Was eine Schutzmaßnahme oder ein Bedarf mit `DISABLED` ausschließt, ist immer zu entfernen. Ohne Bedarf ohne
> `protective` gilt Nr. 2 b): Die Ressource ist verwaist und gemeldet, und die Bibliothek entfernt an ihr sonst nichts.
> Eine beendete Löschfreigabe lebt nicht auf. Der Vermerk entfällt auch mit einer eigenen Anlage in
> `APPLIED` und mit der Ressource; bei einer Ablösung geht er über.
>
> Entsteht, solange der Vermerk besteht, ein Umbenennungsbefund (Nr. 4 e)), ist die Bestätigung ebenso widerlegt: Der
> Vermerk entfällt, auditiert und gemeldet, und die Ressource ist wieder mehrdeutig, bis ein Lesen sie unter ihrer
> `ResourceRef` zeigt oder ihre Abwesenheit nach dem Ende des Befunds neu bestätigt ist. Die Bibliothek leitet mit
> neuer `desiredVersion` neu ab; galt seit der Bestätigung ein Entzug auf ein `ABSENT` hin als erledigt, steht er
> wieder aus und wird gemeldet. Es wird nichts angelegt.
>
> Lesart zu [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) und
> [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a) und c):
> Abwesenheit meldet allein der Connector, und verifiziert wird durch Lesen. Die Bestätigung beseitigt allein den
> Zweifel am Leseweg. Die Tatsache `ABSENT` kommt aus dem Connector-Vertrag; die Personen fügen keine hinzu.

**SPEC-679 Nr. 2,** in der Aufzählung der erfassten Vorgänge:

> die erste und die zweite Bestätigung einer Abwesenheit und ihre Widerlegung mit `transition = ABSENCE_STATED`,
> `ABSENCE_CONFIRMED` und `ABSENCE_REFUTED`, die beiden ersten mit dem `causeCode` als `cause`,

**SPEC-679 Nr. 3,** nach dem Satz zu Ersatzbefund, Umbenennungsbefund und Vermerk:

> Er führt außerdem Abwesenheitszweifel, erste Bestätigung und Vermerk nach SPEC-675 Nr. 6.

**SPEC-681,** Auslöser ergänzt: `WRITE_LOCKED` und `CAPABILITY_MISSING` je um „oder `confirmAbsence` (SPEC-675 Nr. 6)“.
`OBJECT_VERSION_CONFLICT`, `FOUR_EYES_VIOLATION`, `BINDING_NOT_ACTIVE` und `ACCESS_DENIED` gelten schon.

**SPEC-682 Nr. 1:**

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-171` | c), e), f), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a), f) | Der Test löscht das Objekt im Ziel; danach je eigener Lauf: anderer `configurationDigest`, anderer Zugang, Ablösung, andere `connectorVersion`. Abgleich: mehrdeutig, `absenceUnconfirmed` wahr. Person P: `false`, `absenceStatedBy` ist P, kein Lesen, Entzug weiter offen. Person Q: `true`; der Auftrag liest erneut und ist `VERIFIED`, kein Schreibaufruf. Ebenso `DELETE` mit Löschfreigabe und Schutzmaßnahme `ABSENT`; deren Meldung endet. **Anwesenheit verlangt:** nach Q keine Anlage, nach `RESTORE` genau eine. Zeigt schon das Lesen nach Q das Objekt: Entzug wird gesendet. Ist es nicht lesbar: nicht `VERIFIED`. Danach erneuter Zugangswechsel: kein neuer Zweifel. Audit: `ABSENCE_STATED` und `ABSENCE_CONFIRMED` mit Person und Code, ohne `externalKey` und Kennung |
| `PRV-CT-172` | e), i), j) | Je einzeln: ohne Berechtigung; zweimal P; Ressource gezeigt; nicht lesbar; `ABSENT` ohne Zweifel; andere `desiredVersion`; Aufruf mit unbekanntem Ausgang; Auftrag in `IN_PROGRESS`; offene Übernahmeabsicht; Bindung in `BLOCKED`; Bindung wartet nach einem Restore; Objekt umbenannt und vom Bestandslauf gezeigt; anderer Mandant; Fachdomäne `iam`. Jeweils der Code nach SPEC-675 Nr. 6, Aufträge und Sperren unverändert, kein Zugriff auf das Ziel. Nach P ändert sich ein Bedarf, die Fassung bzw. der Zugang: `absenceStatedBy` leer, Q liefert `false` |
| `PRV-CT-173` | e), f), j) | Nach der Wirkung zeigt ein Auftrag und in eigenem Lauf ein Bestandslauf das Objekt mit bisheriger Kennung, einem verlangten und einem nicht mehr verlangten Mitglied: `ABSENCE_REFUTED`, gemeldet, ohne Vorlage genau ein Entzug des zweiten. Schutzmaßnahme `DISABLED`: wieder deaktiviert. War es nach dem letzten Bedarf gelöscht verlangt: kein Aufruf, auch kein Entzug eines Mitglieds, ohne neue Freigabe; `ORPHANED` gemeldet. War allein Anwesenheit verlangt und kein Entzug offen: Ein nicht verlangtes Mitglied wird dem `DriftHandler` vorgelegt und bleibt bei `REPORT_ONLY`. Zeigt ein Bestandslauf nach der Wirkung die bisherige Kennung unter anderem Namen: `ABSENCE_REFUTED`, gemeldet, Entzug nicht mehr erledigt, nach `RESTORE` keine Anlage; endet der Befund, ist eine neue Bestätigung möglich. Objekt mit anderer Kennung: mehrdeutig, `identityChanged` wahr, kein Aufruf. Restore auf den Stand vor Q: Zweifel besteht wieder, Entzug nicht `VERIFIED` |

**Bedrohungsregister,** neue Zeile; Kennung des Sicherheitstests bei der Übernahme vergeben:

| Kennung | Klasse | Bedrohung | Maßnahme |
|---|---|---|---|
| `THR-513` | T/R/E | Jemand bestätigt das Fehlen eines bestehenden Kontos, damit sein Entzug als erledigt gilt, bei DF-135; A-123 | Nur bei gelesenem `ABSENT`, eigene Berechtigung, zwei Personen, Audit mit Grund, erneutes Lesen, Widerlegung mit Meldung; ein als erledigt geltender Entzug steht wieder aus, an einer verwaisten Ressource erst nach neuer Freigabe (SPEC-675 Nr. 6) |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Die erste Bestätigung wirkt | `PRV-CT-171` |
| `VERIFIED` ohne erneutes Lesen | `PRV-CT-171` |
| Nach der Bestätigung entsteht ohne `RESTORE` eine Anlage | `PRV-CT-171` |
| Ein erneuter Zugangswechsel setzt den Zweifel wieder | `PRV-CT-171` |
| Audit fehlt oder nennt den `externalKey` (je eine) | `PRV-CT-171` |
| Dieselbe Person genügt | `PRV-CT-172` |
| Wirkt trotz unbekanntem Ausgang, laufendem Auftrag, Warten nach Restore, Umbenennungsbefund (je eine) | `PRV-CT-172` |
| Wirkt ohne Zweifel oder bei nicht lesbarem Ziel (je eine) | `PRV-CT-172` |
| Die erste Bestätigung überdauert eine neue `desiredVersion`; eine neue Fassung; einen Zugangswechsel (je eine) | `PRV-CT-172` |
| Ein späteres Vorfinden ändert nichts; wird nur als Abweichung vorgelegt (je eine) | `PRV-CT-173` |
| Allein ein Auftrag, nicht ein Bestandslauf widerlegt | `PRV-CT-173` |
| Die frühere Löschfreigabe lebt wieder auf | `PRV-CT-173` |
| An der verwaisten Ressource werden Mitglieder ohne Freigabe entfernt | `PRV-CT-173` |
| Ohne erledigten Entzug wird ein nicht verlangter Inhalt ohne Vorlage entfernt | `PRV-CT-173` |
| Ein Umbenennungsbefund nach der Bestätigung ändert nichts | `PRV-CT-173` |

## Sicht

Die Sicht ändert sich nicht: Weder Komponente noch Vertrauensgrenze kommen hinzu.

## Gesucht nach

`ABSENT`, „mehrdeutig“, „nie vorgefunden“, „zuletzt verifiziert“, „Rückkehr“, `DISCARD`, `REMOVAL_ABANDONED`,
`retireBinding`, `releaseOwnership`, `AuthorityOperation`, `ResourceView`, `FOUR_EYES_VIOLATION`, `transition`,
„Umbenennungsbefund“, `PRV-CT-81`, `PRV-CT-86`, `PRV-CT-105`, `THR-51` in Lastenheft, Spezifikation, ADRs und Plänen.
Gelesen: `SPEC-674` Nr. 3, `SPEC-675` Nr. 3 bis 7, `SPEC-677` Nr. 3 bis 5 und 7, `SPEC-678` Nr. 1 und 2, `SPEC-679`
Nr. 1 bis 4, `SPEC-680`, `SPEC-681`, `SPEC-682`, ADR-0170, ADR-0177, ADR-0185 und ADR-0194.

Ergänzte Listen: `AuthorityOperation` (`SPEC-674` Nr. 3), Vorgänge des Audits (`SPEC-679` Nr. 2), Auslöser der
Fehlercodes (`SPEC-681`), Bedrohungsregister. Neue Fehlercodes gibt es nicht.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet eine Bestätigung, die ein späteres Lesen widerlegt hat.
- Eine Fachdomäne meldet, dass Bestätigungen in großer Zahl anfallen und der Weg je Ressource nicht trägt.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`, Anlass ist eine Frage von Open PAM. Der Entwurf setzt den Text aus ADR-0194
  voraus. Befunde des Reviews gemeinsam mit dem Entwurf der Spezifikation eingearbeitet.
- 2026-12-23: `Accepted` durch den Operator.
