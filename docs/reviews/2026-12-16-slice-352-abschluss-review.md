# Review-Report: slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken — 2026-12-16

**Review-Art:** Code-Review gegen Slice-Plan §3 und Repo-Konventionen mit gezielten Nachschauen.

**Gegenstand:** `slice-352`, Lieferdiff `b48212c2a..5708ad8ce` (16 Dateien). Zielbindung `77d14f949`,
Freigabe `c17b7b12d`, Modell und Lesesicht `16f0f1076`, Brokeraufnahme `2d9fcd548` und
fallgenaue Abschlussbelege `7fd3d760b`.

**Skill:** `.harness/skills/reviewer.md` @ `3ec2742b8` · <!-- d-check:ignore (Repo-spezifischer Skill) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16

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

- `slice-352` §1 bis §3 und `wave-011-testabdeckung` §5. `SPEC-041`, `SPEC-256`, `SPEC-300`, `SPEC-346`,
  `SPEC-349`, `SPEC-357`, `SPEC-388`, `SPEC-428`, `SPEC-429`, `SPEC-450`, `SPEC-463`, `SPEC-494` und
  `SPEC-539`. [Spezifikation](../../spec/specification.md)
- `ARC-049` und `ARC-104` für Connector- und Nachrichtenports. [Architektur](../../spec/architecture.md)
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).
- [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7,
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5 und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.7 bis §3.9 und §4. `slice-250` trägt die Prüfung der tatsächlichen Gegenstelle.

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Zielproben verwenden unzutreffende Zustände. | SPEC-357/450 | Zieltest | ja | Ausgangszustand |
| F-2 | LOW | Normbezüge reichen über die Unit-Orakel hinaus. | [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) | §3 und Lesesicht | ja | Tag-Reichweite |
| F-3 | LOW | Der Signaturtest bindet die Größe der Allowlist. | SPEC-041 c) | Freigabetest | ja | Ist-Form |
| F-4 | MEDIUM | Digest- und Schemaorakel erwarten falsche Formen. | SPEC-256/463 | Freigabe und Modell | ja | Orakel |
| F-5 | LOW | Mengenorakel lässt doppelte Abonnements zu. | SPEC-429 Nr. 5 | Brokertest | ja | Mengenorakel |

**F-1.** `BetreibergebundenesZielTest.kt` auf `77d14f949` erwartet `ALREADY_PRESENT` bei gesetzter externer
Kennung, obwohl `SPEC-450` Nr. 6 a) diesen Ausgang der Anlage zuordnet. Der Lookup-Fake liefert
`BlfException(PERSISTENCE_UNAVAILABLE)`, während `AdoptOperatorBindings.activeTarget` den regulären Fehler der
Transaktionsklammer weiterreicht. Die reduzierte Endpunktliste liegt weiterhin innerhalb der übernommenen
Adressen. Die konkrete Aufrufbindung vergleicht den vollständigen konfigurierten Auftrag.

**F-2.** §3 auf `77d14f949` bindet die Mandantenprüfung des Zielaufrufs an `SPEC-300` Nr. 5 zur Persistenz.
Der Auftragsvertrag steht in Nr. 9 b) und `SPEC-137` Nr. 8. `PolicyLesesichtTest.kt` auf `16f0f1076`
verwendet `SPEC-388` Nr. 7 für die eingeschränkte Objekt-Lesesicht ohne Relation und die leere Sicht der
festen Policy. Die allgemeine Installationssicht aus Nr. 7 d) ist leer, der betrachtete Objekthilfsadapter
weist ihren Geltungsraum ab. Die Sensorbeschreibung unterbrach an demselben Stand den Freigabesatz.

**F-3.** `FreigabeTest.kt` auf `c17b7b12d` vergleicht Schlüssel und Principals mit `first()` und `last()` und
bindet ihre Gesamtzahl an 2. Die Zusage `SPEC-041` c) bezieht sich auf die Einträge der beiden Signierenden.

**F-4.** Die Handfolge des Freigabe-Sollpakets auf `c17b7b12d` ordnet `metadata` nach `packageId` ein,
obwohl die kanonische Schlüsselordnung in `SPEC-463` Nr. 3 das Gegenteil ergibt. Das Modellorakel auf
`47417fe2c` erwartet die Attributnamen ohne `a_` in der abgeleiteten Schemadatei. `SPEC-256` Nr. 2 gibt
dieses Präfix vor.

**F-5.** `ReferenceBrokerReceptionTest.kt` auf `2d9fcd548` vergleicht nur `subscriptions.toSet()`. Doppelte
Abonnements bleiben im Mengenvergleich unsichtbar. Der KDoc spricht von Nachholen, während der Test den
erneuten Aufruf selbst an `verifyBroker()` richtet.

## Nachschau

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 | Behoben in `931af9d41`. | Regulärer Apply, echte Fehlerklasse der Bindungsabfrage und Adresse außerhalb. |
| F-2 | Behoben in `931af9d41` und `2d9fcd548`. | Mandantentags, technische Lesesichten und gefasste Sensorprosa. |
| F-3 | Behoben in `16f0f1076`. | Vergleich der über die Signaturen bestimmten Allowlist-Einträge. |
| F-4 | Behoben in `c28c7397e` und `2d9fcd548`. | Sortiertes Sollpaket und vorgegebene Spaltenform. |
| F-5 | Behoben bis `7fd3d760b`. | Anzahl und Menge gemeinsam geprüft, erneuter Prüfaufruf benannt. |

Der Nachlauf auf `310a4ced8` verwendet am Telemetrie-Port die tatsächliche Rückgabesignatur für `gauge`.
Er beobachtet den regulären Empfang einer aus der Outbox erzeugten Nachricht ohne Transportnachweis.

## Geltung der Belege

- **Zielbindung.** Der produktive Konstruktor bindet weiter `AdoptOperatorBindings.activeTarget`. Die Unit-Probe
  beobachtet den Lookup mit Mandant, Ziel, Bindungskennung und Adaptertyp. Übergabe von Auftrag, Sitzung,
  Endpunkten und wirksamen Referenzen sowie die getrennten Fehlerausgänge sind beobachtbar. Der bestehende
  `BetreibergebundenesKeycloakZielTest` trägt die tatsächliche Referenzauflösung. `slice-250` trägt die
  Prüfung der tatsächlich angesprochenen Gegenstelle nach `SPEC-357` Nr. 5.
- **Freigabe.** Die vier Unit-Fälle verwenden reguläre Regel- und Modellpakete im `TENANT`-Scope. Ihre
  unabhängig gebildeten Sollbytes tragen Digest, Zeitform und Prüfung der echten Ed25519-Signaturen.
  Die Gegenproben gelten den gebundenen Rollen, Mandanten und Installationen. Der reine Erstellernachweis
  lässt `approver` fehlen. `TenantModelPostgresTest` beobachtet die Katalogannahme und Aktivierung.
- **Modell und Policy.** Der Supplier markiert nach Standardform und gültigem Grenzwert die erste
  Konstruktionsgrenze. Das neutrale Profil leitet die registrierten Attributspalten ab. Der schmale
  `IdentityFreeAuthorization`-Zugang behält den Produktionsaufruf bei, beobachtet die Mandantengeltung,
  den Caller ohne Identität und den Auditentwurf bei genannter Identität. `BlfObjectPolicyData` erhält dieselbe
  Objekttransaktion, Typ, Kennung, Anker und Limit. Die eingeschränkten Referenzsichten sind technische
  Bestandsproben. `TenantModelPostgresTest` trägt die echte Modellpolicy und deren Lesestand.
- **Broker.** Die bestehenden Kompositionsports binden Abonnements, Rollen und Dauerhaftigkeit. Nach dem
  expliziten Prüferfolg erhält die Rolle die reguläre Nachricht `RelationChanged.v2` mit Transaktion,
  Ereigniswerten und Urhebern. Vor Freigabe und nach Stopp erfolgt keine weitere Aufnahme. Die §3-Träger
  der Produktläufe belegen Brokertransport, Wiederanlauf und die produktiven Empfänger.

## Laufbelege

- Auf `7fd3d760b` endete die fachliche Prüfung um 09:24:02 MEZ mit Exit 0. Je JDK 21 und 25 bestanden
  21 neue Unit-Fälle. Die Matrix enthält 2306 Fallkennungen, 506 Festlegungen ohne Nachweis und 0 Formbefunde.
  Alle drei Integrationseinheiten zeigen `Einheit PASS`.
- `make coverage-check` misst 35,5 % Zeilen (422/1187) im vollständigen Nenner. Der Ausgang nach Slice 351
  lag bei 25,3 % (301/1186). Nach der Sperrklinke führen `SPEC-539`, seine Historie und
  `tools/repo/coverage/untergrenzen.txt` 35 % für `referenzanwendung`. Der Abstand zum 80-%-Ziel
  beträgt im gemessenen Nenner 528 Zeilen.
- `make gates` endete auf `5708ad8ce4306b153d1cb8c42c885e2941a954e7` am 2026-12-16 um 09:29:44 MEZ
  mit beobachtetem Exit 0. Der Arbeitsbaum war danach sauber. Gate-HEAD und der erneut gelesene Inhalts-Hash
  `14c6e2254f82a549461a526ab606e4deda49474c953732e781827b733bf8423f` stimmen. Doku 2760/0,
  Architektur 0 Befunde, 558 Vertragsfälle PASS und gültige Stempel.

Dateien unter `referenzanwendung/` lösen nach `SPEC-542` Anm. 10 Nr. 7 beide seriellen Closure-E2E aus.
§7 verankert `make e2e-embedded` und `make keycloak-e2e-embedded` je mit Exit und geprüftem Liefercommit.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Produktionspfade · Ziel, Freigabe, Modell, Policy und Broker | Geprüft, ohne offenen Produktbefund. |
| Öffentliche Signaturen, Mandantengeltung und Portbindung | Geprüft, ohne offenen Produktbefund. |
| Sensoren, Stempel und Coverage-Konfiguration | Geprüft, Laufbelege siehe oben. |

## Summary

| Kategorie | Gefunden | Offen |
|---|---|---|
| HIGH | 0 | 0 |
| MEDIUM | 2 | 0 |
| LOW | 3 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Unzulässiger Ausgangszustand · Tag-Reichweite · Fall schreibt Ist fest ·
Unzutreffende Sollform · Mengenorakel.

## Verdikt

**Merge-blockierend:** nein. Der technische Stand `5708ad8ce` ist konform.

**Übergabe:** Der Planner verankert die beiden E2E-Läufe und die offene Gegenstellenprüfung bei `slice-250`.
Der Verifier bestätigt unabhängig die DoD und die Reichweite der Belege. Vor dem Push gilt das Vollgate auf dem
endgültigen sauberen Liefercommit.
