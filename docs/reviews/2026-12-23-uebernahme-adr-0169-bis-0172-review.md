# Review-Report: Übernahme von ADR-0169 bis ADR-0172 in Spezifikation, Sicht und slice-541 — 2026-12-23

**Review-Art:** Design — Nachschau der Übernahme gegen die angenommenen Entscheidungen, das Lastenheft und den Bauplan.

**Gegenstand:** fester Stand `54450d994` auf dem Zweig `plan-start` (nicht auf `main`): `ead1a8198`, `f56639a03`,
`2aea39668`, `818b13233` (Spezifikation und Sicht), `54450d994` (slice-541), `665505e00`, `79210d80f`, `0e5a4ca95`,
`5cea7d4c2` (Annahme und Index).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) mit Kriterien im Lastenheft
  0.119.0, [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
- [ADR-0168](../plan/adr/0168-fehlender-connector-einer-nicht-iam-bindung.md),
  [ADR-0169](../plan/adr/0169-abloesung-und-stilllegung-einer-zielbindung.md),
  [ADR-0170](../plan/adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md),
  [ADR-0171](../plan/adr/0171-entfernen-das-einen-zugang-erweitert.md),
  [ADR-0172](../plan/adr/0172-erweiterungen-je-zielbindung-zurueckhalten.md)
- SPEC-357, SPEC-428, SPEC-446, SPEC-674 bis SPEC-682; slice-541 §3

**Vorgehen:** Ein Skript hat jeden Satz der vier Entwürfe im Text des Stands gesucht und umgekehrt jeden neuen Satz der
Spezifikation in den vier ADRs. Jede Abweichung ist gelesen. Widersprüche und Mutationen sind am Text hergeleitet,
nichts ist ausgeführt.

---

## Findings

„Blockiert“ folgt der Regel für Spezifikations-Reviews: Widerspruch zu ADR oder Lastenheft, Verstoß gegen die
Decken-Regel, Zusage ohne Prüfform. Hier greift allein das Dritte.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, blockiert | Vier Gruppen neuer Regeln haben weder Fall noch Mutation. (a) Zurückhalten: unbekannte Bindung und Bindung eines anderen Mandanten, Form von `causeCode`, `confirmationMaxAge` größer als null. (b) Vorlage der Ablösung: veraltete `replaces.version`, anderer `endpoint`, andere `coordinationRef`, doppelte Zuordnung einer Klasse, geänderter Feldtyp, ausführbarer Code in `key`. (c) Grund (6) für `absenceGrants`, `memberRemovalGrants`, `removalGrants` und `narrowToWide`; `PRV-CT-80` prüft allein `membersGrant`. (d) Bei `LAST` bleibt vorzugsweise ein Eintrag stehen, den keine Schutzmaßnahme entfernt; `PRV-CT-90` lässt jeden zu. Folge: Eine Umsetzung, die die Erweiterungen einer Bindung eines anderen Mandanten freigibt oder unter der Restore-Sperre `absenceGrants` zurücknehmen und dann sofort löschen lässt, besteht alle Fälle. | Regel „Zusage ohne Prüfform“; [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i) und j) | `spec/specification.md` · SPEC-677 Nr. 6 a), SPEC-675 Nr. 3 und Nr. 7 a), b) (6), SPEC-677 Nr. 1 f) | ja, Teilfälle unten | Regel ohne Fall |
| F-2 | MEDIUM, blockiert | Die Mutation „ohne `FOR SHARE`“ macht `PRV-CT-94` nicht rot. Der Fall setzt die Sperre zwischen zwei Aufrufen; dort sieht auch ein einfaches Lesen sie. Die Zusage, dass nach der Antwort von `holdExtensions` kein erweiternder Aufruf mehr freigegeben wird, ist für den gleichzeitigen Fall ungeprüft. | SPEC-677 Nr. 6 b); [ADR-0172](../plan/adr/0172-erweiterungen-je-zielbindung-zurueckhalten.md) | slice-541 §3 · Zelle „Prüfung je Aufruf“ | ja, Teilfall unten | Mutation bleibt grün |
| F-3 | MEDIUM, blockiert | Die Mutation „Ausnahme fehlt für geklärte Anlage“ macht `PRV-CT-86` nicht rot. Der Fall bleibt unter demselben Zugang, und dort erlaubt schon die andere Regel (jeder Schreibaufruf unter dem aktuellen Zugang) die Anlage. Umgekehrt kann die Ausnahme die Mutation „Schreibaufruf genügt auch für die Anlage nicht“ verdecken. Jede der beiden Regeln braucht einen Teilfall, in dem allein sie trägt. | SPEC-675 Nr. 6; [ADR-0170](../plan/adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md) | slice-541 §3 · Zelle „Kein dauerhafter Stillstand“ | ja, Teilfälle unten | Mutation bleibt grün |
| F-4 | MEDIUM, vor dem Bau | `make port-signaturen-check` liest nur `blf-api` und `open-iam-api`; die Modulliste steht fest im Skript. slice-541 nennt den Textstand, das Skript aber nicht. Eine Voreinstellung für `absenceGrants` in `blf-provisioning-api` bliebe unbemerkt, die Mutation grün. | SPEC-674 Nr. 4, SPEC-532 | slice-541 §3 · Zelle „Andere Klassen“ | ja, `tools/repo/ports/port-signaturen.sh`, Funktion `manifest` | Sensor sieht den Gegenstand nicht |
| F-5 | LOW | In der Aufzählung der Audit-Ereignisse fehlt ein Komma: „Läufe der Bestandsaufnahme der Befund einer fehlenden Umsetzung“. | Lesbarkeit einer abschließenden Liste | `spec/specification.md` · SPEC-679 Nr. 2 | ja | Übernahmefehler |
| F-6 | LOW | Zeile 11 der Tabelle in SPEC-676 Nr. 1 g) (Ablösung behält den Vollständigkeitsbeleg) steht im Orakel von `PRV-CT-74`, hat aber keine Mutation. | SPEC-676 Nr. 1 d) | slice-541 §3 · Zelle „Übernahme samt Eigentum“ | ja | Regel ohne Mutation |

## Wortlaut zu den Befunden

**F-1**, an die Fälle in SPEC-682 anfügen:

- `PRV-CT-95`: „Jede der drei Operationen zu einer unbekannten Bindung und zu einer eines anderen Mandanten:
  `ACCESS_DENIED`, auditiert, der Datensatz des anderen unverändert. `causeCode` leer, mit Kleinbuchstaben und mit 65
  Zeichen: `SCHEMA_VALIDATION_FAILED`“
- `PRV-CT-96`: „Vorlage mit `confirmationMaxAge` null Sekunden: `SCHEMA_VALIDATION_FAILED`“
- `PRV-CT-77`: „Vorlage mit anderem `endpoint`, anderer `coordinationRef`, zwei Klassen auf dieselbe neue oder
  geändertem Typ eines übernommenen Felds: `SCHEMA_VALIDATION_FAILED`; ausführbarer Code in `key`:
  `PROVISIONING_MAPPING_REJECTED`; veraltete `replaces.version`, je bei Vorlage und Freigabe: `OBJECT_VERSION_CONFLICT`;
  die Vorgängerin bleibt unverändert“
- `PRV-CT-80`: „Ebenso je Angabe aus SPEC-675 Nr. 7 b) (6): `absenceGrants` von `true` auf `false`,
  `memberRemovalGrants` und `removalGrants` von `LAST` auf `NEVER`, geänderte Folge in `narrowToWide`“
- `PRV-CT-93`: „Mitglieder mit `LAST`, Ist `{a, b}`, Soll leer, Schutzmaßnahme gegen a, unter der Restore-Sperre: a wird
  sofort entfernt, b bleibt“

In slice-541 je Zeile eine Zelle:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Fremde Bindung | B, `PRV-CT-95` | Jede Operation zu einer unbekannten oder fremden Bindung ist `ACCESS_DENIED` | je Operation: Mandant nicht geprüft |
| Form der Angaben | B, `PRV-CT-95`, `PRV-CT-96` | Unzulässiger `causeCode` und Höchstalter null sind `SCHEMA_VALIDATION_FAILED` | je Regel: Prüfung fehlt |
| Regeln der Vorlage einer Ablösung | B, `PRV-CT-77` | Je Regel aus `SPEC-675` Nr. 7 a) der dort genannte Code | je Regel: Prüfung fehlt |
| Verbleibender Eintrag | B, `PRV-CT-93` | Bei `LAST` bleibt der Eintrag ohne Schutzmaßnahme stehen | Stets der kleinste Eintrag bleibt |

Die Zelle „Zurückgenommene Wirkung unter der Restore-Sperre“ erhält als weitere Mutation: „je Angabe aus Grund (6):
nicht verglichen“.

**F-2**, an `PRV-CT-94` anfügen: „`holdExtensions`, während die Transaktion, die einen Aufruf freigibt, noch offen ist:
Es antwortet erst nach deren Ende, und danach wird kein erweiternder Aufruf freigegeben“. Die Erwartung der Zelle
„Prüfung je Aufruf“ nennt denselben Satz.

**F-3**, an `PRV-CT-86` anfügen: „Eine unter A abgebrochene Anlage, deren Ausgang unter A als nicht gewirkt geklärt ist,
legt ihr Auftrag unter B an. Eine Anlage in `APPLIED`, die nie gelesen wurde und im Ziel fehlt, wird bei weiter
verlangter Anwesenheit unter demselben Zugang fortgesetzt“. Die Zelle „Kein dauerhafter Stillstand“ nennt beide
Teilfälle.

**F-4**, neue Zeile in der Dateitabelle von slice-541 §3:

| Datei | Art | Inhalt |
|---|---|---|
| `tools/repo/ports/port-signaturen.sh`, `tools/repo/ports/signaturprobe.sh` | update | `blf-provisioning-api` in Modulliste und Selbstprobe (`SPEC-532`) |

**F-5:** „Läufe der Bestandsaufnahme, der Befund einer fehlenden Umsetzung bei der Initialisierung (SPEC-675 Nr. 3 b)),“

**F-6**, weitere Mutation der Zelle „Übernahme samt Eigentum“: „Vollständigkeitsbeleg verworfen“.

## Antworten auf die vier Fragen

- **Vollständig und ohne Zusatzregel?** Ja. Jeder Satz der vier Entwürfe steht in der Spezifikation oder der Sicht,
  wörtlich oder in einer Fassung, die ein späterer der vier Entwürfe ersetzt. Was die Spezifikation zusätzlich sagt,
  steht in den Vermerken der ADRs oder folgt aus den Entwürfen: `BINDING_NOT_ACTIVE` für Vorlage, Freigabe, Sperre und
  Stilllegung einer stillgelegten Bindung, leere `findings` und `reasons` in `RETIRED`, Zeile 11 in SPEC-676 Nr. 1 g),
  Geltung von `PTC-CT-08` allein für das Paar einer Ablösung und allein einschränkende Aufträge unter der
  Erweiterungssperre. Das Letzte verlangt schon SPEC-676 Nr. 3 b).
- **Widersprüche?** Keine gefunden, siehe Negativbefunde.
- **Fälle und Mutationen?** Neben F-1 bis F-4 und F-6 habe ich keine Zusage ohne Fall und keine Mutation gefunden, die
  grün bliebe, auch nicht unter den abgeleiteten. F-2 und F-3 stammen aus den Tabellen der ADRs, nicht aus slice-541;
  meine früheren Reviews haben sie dort ebenso wenig bemerkt wie die Lücken aus F-1.
- **Straten und Unveränderlichkeit?** Eingehalten. Spezifikation und Sicht nennen weder ADR noch Slice noch Welle. Seit
  dem jeweiligen Annahme-Commit ist keine der vier ADR-Dateien geändert. Vermerke, `Schärft:` und Historie kamen im
  Annahme-Commit selbst hinzu, die Abschnitte „Entscheidung“ und die Entwürfe blieben dabei wortgleich; in
  [ADR-0171](../plan/adr/0171-entfernen-das-einen-zugang-erweitert.md) nennt „Fragen an den Operator“ seitdem die
  erteilte Freigabe. Das ist zulässig. Die Teilfälle aus F-1 bis F-3 gehören deshalb in Spezifikation und slice-541,
  nicht in die ADRs.

## Negativbefunde

- **Zustände:** `RETIRED` ist in Zustandsliste, Überschneidung, Prüfung vor dem Schreiben, Bestandslauf, Lesesicht,
  Bericht und für `iam` gleich behandelt.
- **Codes:** `BINDING_IN_USE`, `BINDING_VIOLATION`, `BINDING_NOT_ACTIVE`, `CAPABILITY_MISSING`, `REMOVAL_NOT_AUTHORIZED`
  und `SCHEMA_VALIDATION_FAILED` stimmen zwischen SPEC-675, SPEC-677 und SPEC-681 überein. `BINDING_VIOLATION` ist gegen
  den dauerhaften Fehler von `iam` abgegrenzt.
- **Abschließende Listen:** `AuthorityOperation` und ihre Abbildung für `iam`, Datensätze, Fallnummern in der
  Zuordnungstabelle und die Tabelle in SPEC-676 Nr. 1 g) sind vollständig. `PRV-CT-88` und `PRV-CT-91` fehlen überall
  gleich.
- **Audit:** Beide Bindungen einer Ablösung, Setzen und Beenden der Sperre und die beendende Bestätigung sind genannt;
  Referenz, Wert und Feldwerte bleiben ausgeschlossen.
- **Ablösung mit den übrigen drei:** Zuordnung der Nachfolgerin, neue Klassenangaben, Übergang der Ursachen und Wegfall
  der Bestätigung stehen in SPEC-675 Nr. 7 und widersprechen sich nicht.
- **Erweiterungssperre:** SPEC-676 Nr. 3, SPEC-677 Nr. 1 f) und SPEC-679 Nr. 1 sagen dasselbe. Die Sperre je Ressource
  und das Zurückhalten je Bindung bleiben getrennt; Letzteres lässt neutrale Aufträge laufen.
- **[ADR-0168](../plan/adr/0168-fehlender-connector-einer-nicht-iam-bindung.md):** Fehlende Umsetzung wird vor fehlender
  Zuordnung geprüft; beide Fälle verbrauchen keinen Versuch und melden einmal.
- **Lastenheft 0.119.0:** Leeren sofort und Löschen nach der Freigabe entsprechen
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) und dem Kriterium „Löschen,
  das einen Zugang öffnet“.

## Verdikt

**Noch nicht vorlagereif für `main`.** F-1 bis F-3 blockieren als Zusagen ohne Prüfform. Es fehlen allein Teilfälle und
Zellen; keine Regel der Spezifikation und keine Entscheidung ändert sich. Mit wörtlicher Übernahme der Fassungen oben
ist der Stand vorlagereif; eine weitere Nachschau verlange ich dann nicht. F-4 gehört in slice-541, bevor er nach
`next/` geht; F-5 und F-6 kann der Verfasser mitnehmen.
