# Verifikation slice-032: Zusätzliche Objektklassen für LDAP-Einträge — 2026-12-03

**Rolle und Kontext:** gleiche Maschine (open-iam-w1), anderer Kontext. Verifier (Baseline-Regelwerk
`modul-11-verification.md`): Geprüft wird gegen DoD (§2), Plan (§1, §3, §6), den Report des Reviews
(`docs/reviews/2026-12-03-slice-032.md`, F-1 bis F-7) und
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel).

**Gegenstand:** Spezifikation `420cf073`, `14bba9d3`, Anwenderdoku `e389a186`, `85b76645`, Plan und Register
`00cc03cc`, `4c9d5cc5`
([ADR-0088](../plan/adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md)),
Review `f976fa1c`, Nacharbeit `a9520d14`, `755c55ec`, `9f741ef0`, `f671243d`
(`git log --grep=slice-032`); alle liegen auf `origin/main`.

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt, und es gibt keinen Produktcode im Slice. Kein Beleg des
Implementers lag vor; gefahren sind `make docs-check-host` und `make gates` selbst. Keine Aussage des Reviews oder des
Plans ist übernommen: Spezifikation, Anwenderdoku, Register, ADR und Roadmap sind im Stand gelesen, die Kennungen
mit `grep`, `sort` und `uniq -d` gezählt.

**Stand:** `7d8c594c`, zugleich `origin/main`. Arbeitsbaum detached, nach den Läufen sauber; Lastenheft und Sicht
sind seit dem Beginn des Slice unverändert.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Die Liefer-Punkte der DoD stehen im Stand, mit **einem Vorbehalt**: Die erste DoD-Zeile (Spezifikation,
Prüfung, Pflichtfälle) ist inhaltlich erfüllt, bleibt aber **offen**, weil sie nach Plan §3 an der Annahme von
[ADR-0088](../plan/adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md)
(`Proposed`) hängt und [F-1](2026-12-03-slice-032.md) (Lesart von
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) beim Operator liegt. Die Review-Befunde F-2 bis F-7
sind
eingearbeitet und im Stand bestätigt; in `LDAP-E2E-019` bleibt ein Aufbau-Rest von F-4 (LOW).
Kein HIGH.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 1 (F-1, offen beim Operator) | 1 | 5 |

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung. Kein Kästchen gesetzt,
nichts nach `done/` bewegt.

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | Zulässige Hilfsklassen und ihre Prüfung in `spec/`, samt Pflichtfällen; eine Klasse mit Wirkung auf Rechte oder Anmeldung bleibt gesperrt oder verlangt dieselbe Freischaltung wie ein Feld | Inhalt ja: Tabelle und Verstöße in `SPEC-452` Nr. 2 m) (1) bis (4); Sperre aller anderen Klassen, `extensibleObject` und `objectClass` als Feld (m) (2), (3), l) (1)); Freischaltung `objectClass:<Name>` wie ein Feld (m) (1), l) (2), `SPEC-408` Nr. 2 e)); Verhalten `SPEC-144` Nr. 10 a) bis d); Pflichtfälle `SEC-118` bis `SEC-120`, `LDAP-E2E-016` bis `LDAP-E2E-020`, `TGT-CT-08`. **Aber:** Der Ausgang von `THR-098` („akzeptiert“) gilt nach Plan §3 erst mit der Annahme von [ADR-0088](../plan/adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md) (`Proposed`), und die Lesart des Lastenhefts (F-1) ist nicht entschieden | **nein, offen** — Vermerk: hängt an Annahme von [ADR-0088](../plan/adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md) und an F-1 |
| (2) | `make gates` grün | selbst gefahren auf `7d8c594c`: Exit 0, `docs-check` 928 Dateien 0 Befunde, `gesamt: 0 Befund(e)`, `solid-check` 0 FAIL, `stempel-check` gültig; 28 von 30 Stempeln übernommen. Slice-032 ändert nur Markdown unter `docs/` und `spec/` | ja |
| (3) | Review durchgeführt, Report unter `docs/reviews/` | `docs/reviews/2026-12-03-slice-032.md` liegt; anderer Kontext, Skill-Version 9; 0 HIGH, 5 MEDIUM, 2 INFO. Die Nacharbeit (F-2 bis F-7) ist nicht erneut reviewt (INFO V-4); F-1 liegt beim Operator | ja (Report); F-1 offen |
| (4) | Doku-Update in `docs/user/` | `docs/user/ziele-und-quellen.md` (Abschnitt, Schema, Tabellen der Ziele und der freischaltbaren Felder, Hinweis zu `THR-098` vor den Schritten) und `docs/user/README.md` (Index); gegen die Spezifikation gelesen, siehe unten | ja |
| (5) | Closure-Notiz mit Lerneintrag | Plan §7: alle Zeilen „offen bis zur Closure“ | nein (Closure) |
| (6) | Beobachtungs-Register fortgeschrieben oder „keine“ in §7 | §7 „offen bis zur Closure“; §8 sichtet „keine Treffer“, das ist die Sichtung, nicht die Antwort | nein (Closure) |
| (7) | Jedes Risiko aus §6 trägt einen Ausgang | Risiko 1 „weiter offen“ mit Träger (`wave-006-adapter`); Risiko 2 „bei Closure“ ist noch kein Ausgang | nein (Closure) |
| (8) | Drei Paarungen getragen | Anker: Kennungen in Spezifikation und Roadmap (`wave-006-adapter`, `wave-008-release`); Folge-Slice: keiner zugesagt, Träger sind Wellen; Register: keine Eintragung. Geprüft wird bei Closure | nein (Closure) |

Die Zeilen (5) bis (8) sind „ohne zu zählen“ oder Closure-Pflichten; sie sind nicht verletzt, sondern nicht fällig.

## Gegen „Benannt statt gebaut“ und „Ausdrücklich NICHT“

| Plan-Zeile | Vergleich mit der DoD und dem Stand | Ergebnis |
|---|---|---|
| Code des Connectors und der Fälle: kein Fall gelaufen | Keine DoD-Zeile sagt Code, Lauf oder Rot-Sehen zu; (1) sagt Pflichtfälle als Spezifikation | konform |
| Hilfsklassen an Gruppen und weitere Klassen | `SPEC-452` m): `groupOfNames` ist Verstoß, die Tabelle führt zwei Klassen | konform |
| Pflichtattribute am Verzeichnis nicht gemessen | Plan §6 Risiko 1 „weiter offen“; `LDAP-E2E-017` (a) hängt daran (INFO V-5) | konform |
| Wert eines freigeschalteten Felds (`THR-098`) | Register „Nicht verhindert“, kein Fall prüft den Wert, Anwenderdoku warnt | konform |
| Ändern der Klassen bestehender Einträge nicht in diesem Slice | `SPEC-144` Nr. 10 b), `THR-099`, `LDAP-E2E-018`: kein Modify von `objectClass`; die Doku sagt „im Verzeichnis selbst“ | konform |
| Active Directory nicht in diesem Slice | `SPEC-452` m): allein `ldap`, anderes Ziel ist Verstoß; die Tabelle der Klassen führt AD nicht | konform |

Keine DoD-Zeile sagt zu, was die Listen ausschließen; kein Befund an der DoD.

## Spezifikation im Stand

| Gegenstand | Befund |
|---|---|
| `SPEC-452` Nr. 2 l) und m) | l) (1) „auch nicht der Eintrag `objectClass:<Name>`“ und l) (2) „zweiter zulässiger Eintrag“ nennen den Namensraum der Klassen; m) (1) trennt ihn („Feldname ohne Doppelpunkt“); `TGT-CT-08` führt Eintrag mit zulässiger und mit unbekannter Klasse. F-2 behoben. `homeDirectory` und `loginShell` stehen in der Tabelle der freischaltbaren Felder, in der Anwenderdoku gleich |
| `SPEC-144` Nr. 10 | a) bis d) vollständig; d) (2) hat jetzt den Pflichtfall `LDAP-E2E-020` (a) und (b). F-3 behoben. Verifikation vergleicht „nur die Attribute der Abbildung“ (`SPEC-138` Nr. 7), also nie `objectClass`: stimmt mit Nr. 10 a) |
| `SPEC-139` Anm. 1 | nennt „Hilfsklasse“ im Positivlisten-Verstoß, `MAPPING_VIOLATION` ohne Add: deckt Nr. 10 d) (2) |
| `SPEC-145` | `objectClassViolation`, `undefinedAttributeType` und Verwandte führen zu `OPERATION_REJECTED`; Schlusssatz verweist auf Nr. 10 d) |
| `SPEC-450` Nr. 3, `SPEC-408` Nr. 2 e) | `checkMapping` prüft Hilfsklassen, `releasedFields[].field` trägt `objectClass:<Name>`; Anm. dort gelesen |
| `SEC-118` bis `SEC-120` | lückenlos nach `SEC-117`, im Index von `SPEC-057` (Zeile der Basiskomposition), je Orakel aus Abbildung und Verstoß ableitbar; `SEC-119` verweist auf `LDAP-E2E-018` (nachgezogen) |
| `THR-097` bis `THR-099` | Register: Stufe „Hoch“, „Nicht verhindert“ in `THR-097` (über `THR-052`), `THR-098`, `THR-099`; Pflichtfälle in der letzten Spalte |
| Decken-Regel | `git diff` der Spezifikation seit `00cc03cc~1`: in den hinzugefügten Zeilen keine ADR-, Slice-, Wellen- oder Hash-Kennung (0 Treffer); `spec/lastenheft.md` und `spec/architecture.md` unverändert |
| Historie | fünf neue Zeilen dieses Slice, keine nennt ADR oder Slice; die Zeile zu `LDAP-E2E-057` bis `-060` bleibt als Protokoll und wird von der Folgezeile erklärt |

## Fallreihe `LDAP-E2E`, Kennungen

- `LDAP-E2E` führt `001` bis `020` lückenlos; `uniq -d` über die Kopfzellen von `LDAP-E2E`, `TGT-CT`, `PROV-E2E`,
  `THR` und `SEC` ohne
  echten Treffer (`SEC-07` meldet nur mein Muster; die Zeile steht einmal, `grep -n`).
- Außerhalb von Spezifikation (Protokollzeile), Review-Report und dieser Datei nennt nichts im Repo `LDAP-E2E-057`
  bis `-060` (`grep` über `*.md`, `*.kt`, `*.sh`, `*.txt`).
- Die Roadmap führt `LDAP-E2E-016` bis `LDAP-E2E-020` bei `wave-006-adapter`.

## Aufbau trägt jedes Orakel

| Fall | Aufbau, den der Text nennt | Orakel ableitbar? |
|---|---|---|
| `LDAP-E2E-016` | Abbildung mit zwei Klassen, Freischaltungen, `attributes` mit Feldern und `uid`; zweite Abbildung ohne `ldapPublicKey` und `sshPublicKey` | ja; nach m) (3) ist die zweite Abbildung gültig (Klasse und Feld beide fort) |
| `LDAP-E2E-017` (a) | Testinstanz mit dem Schema (Kopf von `SPEC-152`), Quellobjekt ohne Wert für `sshPublicKey` | ja, sofern das Schema `sshPublicKey` verlangt (INFO V-5) |
| `LDAP-E2E-017` (b) | `uidNumber` in `attributes` und `releasedFields`, ohne `posixAccount`; nach m) ein gültiger Eintrag | ja: `objectClassViolation` am Verzeichnis führt zu `OPERATION_REJECTED` |
| `LDAP-E2E-018` (a) bis (c) | Eintrag vorab im Verzeichnis angelegt bzw. vom System ohne Klasse angelegt, danach Abbildung vorgelegt und nach `SEC-120` freigegeben; in (c) alle vier Pflichtattribute | ja; F-4 (a), (b) behoben. In (c) nennt „ein Feld, das die Abbildung nennt“ das Feld nicht, ableitbar: ein freigeschaltetes Feld der Klasse |
| `LDAP-E2E-019` | wie `LDAP-E2E-002` mit `posixAccount`; Eintrag mit und ohne Klasse; „ändert kein Feld der Klasse“ | Orakel ja, Aufbau mit Rest (LOW V-2) |
| `LDAP-E2E-020` | wirksamer Stand mit `extensibleObject` direkt gesetzt; (a) anlegen, (b) Eintrag vorab und ein `mail`-Auftrag | ja; Gegenprobe (b) trägt `d) (2)` zweiter Halbsatz |
| `SEC-118` | je Verstoß eine Abbildung, Gegenprobe gültig | ja, jede Zeile der Verstoß-Liste in m) (3) kommt vor |
| `SEC-119` | (a) bis (c) wie `LDAP-E2E-018` | ja |
| `SEC-120` | drei Abbildungsfolgen, `openChange` und Audit | ja; `added` nach `SPEC-408` Nr. 2 e) „wahr, wenn die wirksame Abbildung sie nicht führt“ |

## Anwenderdoku gegen die Spezifikation

`docs/user/ziele-und-quellen.md`, Abschnitt „Neuen LDAP-Einträgen Hilfsklassen mitgeben“, Schema der Abbildung,
Tabelle der Ziele, Tabelle der freischaltbaren Felder, Nachsatz zu `objectClass`; `docs/user/README.md` Index; die
Wurzel-`README.md` nennt Hilfsklassen nicht und braucht es nicht (nur Überblick).

| Aussage der Doku | Spezifikation | Ergebnis |
|---|---|---|
| zwei Klassen, Felder der Tabelle, `loginShell` darf dazukommen | `SPEC-452` m) (1), l) Tabelle (`loginShell` freischaltbar) | stimmt |
| `shadowAccount`, `sambaSamAccount`, `krbPrincipalAux`, `simpleSecurityObject`, `extensibleObject` gesperrt; OID nie | m) (2), (1) | stimmt |
| Verstöße beim Vorlegen und Freigeben mit Feldpfad, Liste | m) (3) | stimmt, vollständig |
| `OPERATION_REJECTED` am Verzeichnis; kein Eintrag | `SPEC-144` Nr. 10 d) (3) | stimmt |
| `MAPPING_VIOLATION`: Anlegen ohne Eintrag, Änderungen laufen | Nr. 10 d) (2) | stimmt |
| Vorhandene Einträge: keine Klasse hinzu, keine entfernt, `objectClass` nie verglichen; `QUARANTINED` | Nr. 10 b), `LDAP-E2E-018` | stimmt |
| Technische Identität darf `objectClass` im Teilbaum der Benutzer schreiben | `SPEC-212` (Zeile LDAP), `betrieb-rechte-im-ziel.md` | stimmt |
| Warnung zu `THR-098` vor den Schritten; Wert nicht geprüft | Register `THR-098` | stimmt |
| `objectClass` bleibt fest gesperrt | l) (1), m) | stimmt; keine andere Stelle der Doku sagt „allein `inetOrgPerson`“ |

Kein Widerspruch zwischen Doku und Spezifikation gefunden.

## Ausgang je Bedrohung gegen das Register

| Bedrohung | Ausgang im Plan §3 | Register und Träger im Stand | Ergebnis |
|---|---|---|---|
| `THR-097` | gemindert | Positivliste, Verstoß, Freischaltung (`SPEC-452`, `SPEC-408`), Pflichtfälle `SEC-118`, `SEC-120`; Rest über `THR-052` benannt | trägt |
| `THR-098` | akzeptiert, [ADR-0088](../plan/adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md) `Proposed` | Register „Nicht verhindert“, „Hoch“; kein Fall prüft den Wert; ADR hat Abschnitt „Stufe und Weg“, setzt weder Stufe noch Person; Roadmap `wave-008-release` trägt die Entscheidung des Security Owners, Drift-Log nennt den Anlass | Register trägt; **Ausgang erst mit Annahme der ADR** |
| `THR-099` | gemindert | `SPEC-144` Nr. 10 b), `SEC-119`, `LDAP-E2E-018`; „Nicht verhindert“ (Servicekonto schreibt `objectClass`) benannt | trägt |

## [ADR-0088](../plan/adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md)
(`Proposed`)

- Datei, Index (`docs/plan/adr/README.md`) und Kopf stimmen; Status `Proposed`, `Bezug` aufwärts, `Schärft` auf
  `ARC-052`, `SPEC-452`, `SPEC-144`, `SPEC-113`; fünf Alternativen mit Trade-off; Re-Evaluierungs-Trigger vorhanden;
  Fitness Function: keine neue, `SEC-118`/`SEC-120` und das akzeptierte Negativ benannt.
- Hard Rule „Accepted wird nicht überschrieben“: nicht berührt; die Nacharbeit `f671243d` ändert eine `Proposed`-ADR.
  [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) ist in diesem Slice unverändert; ihre Nr. 22
  sagt, was die ADR zitiert.
- **Folge für die DoD:** Der Plan sagt selbst, die erste DoD-Zeile sei bis zur Annahme „nicht abgeschlossen“. Sie bleibt
  deshalb offen (siehe Tabelle). Die ADR nennt Option B (Change Request) als Weg, falls der Operator die Zusage im
  Lastenheft verlangt; das ist der Stand von F-1, nicht dieses Reports.
- F-7: Die Marker `d-check:ignore` im Plan sind fort, die Nummer ist vergeben und im Index.

## Einarbeitung des Reviews

| Befund | Stand | im Stand bestätigt |
|---|---|---|
| F-1 MEDIUM Lesart [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) | Operator entscheidet; Stand Option A (Lesart im Wortlaut, ADR trägt sie) | **offen** (Entscheidung, kein Code) |
| F-2 MEDIUM Namensraum `objectClass:<Name>` in l) und `TGT-CT-08` | `9f741ef0` | ja |
| F-3 MEDIUM Pflichtfall zur gestrichenen Klasse | `755c55ec`: `LDAP-E2E-020` | ja |
| F-4 MEDIUM Aufbau und Orakel von 058 bis 060 | `755c55ec`: 017 bis 019 umgeschrieben | ja, mit Rest in 019 (V-2) |
| F-5 MEDIUM `THR-098` ohne Weg ins Release-Gate | `4c9d5cc5`, `f671243d`: ADR geschrieben, „Stufe und Weg“, Roadmap | ja |
| F-6 INFO Nummernlücke | `a9520d14`: Umbenennung auf 016 bis 019 | ja |
| F-7 INFO Platzhalter-ADR | ADR geschrieben, Marker entfernt | ja |

## Befunde

| ID | Kategorie | Befund | Beleg | Pfad | Verifizierbar |
|---|---|---|---|---|---|
| F-1 (Review) | MEDIUM | Lesart von [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e): Die Spezifikation führt mit `auxiliaryClasses` eine geschlossene Form ein, die Werte in das nach dem Lastenheft gesperrte Strukturfeld `objectClass` schreibt; der Wortlaut trägt die Lesart, der Zweck steht in Spannung. Nicht eingearbeitet, weil es beim Operator liegt (Frage gestellt, Stand Option A); nach Option B Change Request mit Version-Bump. Hängt (1) | Review F-1; [ADR-0088](../plan/adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md) Konsequenzen | `spec/specification.md` · „Das Feld `objectClass` bleibt nach l) fest gesperrt“ | nein, Entscheidung |
| V-2 | LOW | `LDAP-E2E-019`: Der Fall verlangt „wie `LDAP-E2E-002`“ (Wiederholung nach Timeout mit Zielwirkung) mit `posixAccount` und „ändert kein Feld der Klasse“. Die Abbildung muss nach `SPEC-452` m) (1) die Felder nennen; trägt das Quellobjekt Werte, schreibt das erste Add sie, und die Wiederholung gegen den Eintrag ohne Klasse müsste `uidNumber` ändern (`LDAP-E2E-018` (a): `QUARANTINED`). Trägt es keine, lehnt schon das Add das Pflichtattribut ab. Nur der Zweig „vorhandener Eintrag über das Abgleichsmerkmal“ mit Quellobjekt ohne Werte der Klasse ist widerspruchsfrei; der Text sagt nicht, dass der Timeout-Zweig entfällt oder wie das Quellobjekt aussieht | `spec/specification.md` Zeile `LDAP-E2E-019` gegen m) (1) und `SPEC-138` Nr. 7 | `spec/specification.md` · „LDAP-E2E-019 \| Wiederholung und Abgleich mit Hilfsklassen“ | ja, am Connector in `wave-006-adapter`; ein Satz im Fall genügt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| DoD gegen die Listen „Benannt statt gebaut“, „Ausdrücklich NICHT“ und die Grenzen der Vorgänger-Slices (`slice-031` und Vorgänger, die `objectClass` als fest gesperrt führen) | geprüft, ohne Befund: keine Zeile sagt zu, was dort steht; die Vorgängergrenze „`objectClass` fest gesperrt“ bleibt als Feld bestehen |
| Decken-Regel in `spec/` | geprüft, ohne Befund (0 Kennungen von ADR, Slice, Welle, Hash in den hinzugefügten Zeilen; Lastenheft und Sicht unverändert) |
| Wiederholte Kennungen | geprüft, ohne Befund bei `LDAP-E2E`, `TGT-CT`, `PROV-E2E`, `THR`; keine Reste von `LDAP-E2E-057` bis `-060` außer Protokollzeile, Review und dieser Datei |
| Anwenderdoku gegen Spezifikation | geprüft, ohne Befund, neun Aussagen einzeln |
| Commit-Messages aller Commits aus `git log --grep=slice-032` | geprüft, ohne Befund: je `LH-*`, keine `SPEC-`- oder `ARC-`-Kennung (`git log --grep=slice-032`) |
| Hard Rule „Accepted unveränderlich“ (`AGENTS.md` 3.5) | geprüft, ohne Befund: [ADR-0088](../plan/adr/0088-wert-freigeschalteter-ldap-felder-ungeprueft-hilfsklassen-als-geschlossene-form.md) ist `Proposed`, [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) unberührt |
| Stempel von Hand (`AGENTS.md` 3.8) | geprüft, ohne Befund: der Slice berührt `stempel/` nicht |
| [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), Durchstiche | **entfallen**: Die Commits des Slice ändern ausschließlich Markdown unter `docs/` und `spec/`; `git show --name-only` über alle `slice-032`-Commits ohne eine Datei außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/` oder ohne `.md`. `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` sind nicht gefahren und nicht verlangt |

## Weitere Hinweise

| ID | Kategorie | Befund |
|---|---|---|
| V-3 | INFO | `make gates` fuhr auf `origin/main` `7d8c594c`; der Stand trägt Code anderer Slices (etwa `slice-118`) mit. Slice-032 ändert keinen Code; die Grünheit sagt für diesen Slice allein: Doku-Referenzen, Zeilenlänge, gepinnte Werte, Review-Zusagen halten |
| V-4 | INFO | Die Nacharbeit (`a9520d14`, `755c55ec`, `9f741ef0`, `f671243d`) ist nicht von einer Review-Rolle gelesen; die Verifikation hat sie gelesen (siehe „Einarbeitung“), ersetzt aber kein Review. Neuer Text: `LDAP-E2E-020`, l) (1) und (2), Aufbau von 017 bis 019, ADR-Abschnitt „Stufe und Weg“ |
| V-5 | INFO | `LDAP-E2E-016` und `-017` (a) setzen voraus, dass das Schema von `ldapPublicKey` in der Testinstanz `uid` und `sshPublicKey` verlangt, wie die Tabelle sagt; das ist nicht gemessen (Plan §6 Risiko 1, weiter offen, Träger `wave-006-adapter`). Kein neuer Befund, ein Vermerk |
| V-6 | INFO | Der Satz der Basiskomposition in `SPEC-057` (Aufzählung `SEC-…`) schiebt `SEC-118` bis `SEC-120` mit „und“ vor `SEC-100` ein; die Aufzählung liest sich mit „sowie“ und „und“ gemischt. Stil, keine Aussage verändert |
| V-7 | INFO | `make gates` fährt keinen Durchstich und keinen Test mit Testumgebung (Sensor-Index); für diesen Slice gilt das ohnehin, siehe Negativbefund [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) |

## Grenzen dieser Verifikation

- Verhalten am Verzeichnis ist nicht geprüft: kein Connector, kein OpenLDAP; die Pflichtfälle sind Zeilen der Register
  ohne Lauf, und kein Fall ist rot gesehen.
- Die Lesart von [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) (F-1) ist eine Entscheidung des
  Operators; diese Verifikation bestätigt nicht, dass die
  Spezifikation das Lastenheft nur präzisiert.
- Die Eigenschaft „keine Hilfsklasse mit Wirkung auf Rechte“ stützt sich auf die Tabelle der Klassen und das Register,
  nicht auf eine Prüfung gegen die Schemata von OpenLDAP, Samba oder Kerberos (`SPEC-452` Nr. 2 l) (4), m) (4)).
- Plan §7 (Closure-Notiz), §6 (Ausgänge) und das Register der Beobachtungen sind nicht geprüft, weil nicht fällig.
