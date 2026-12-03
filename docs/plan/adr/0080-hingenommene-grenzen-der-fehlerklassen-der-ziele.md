# ADR-0080: Hingenommene Grenzen der Fehlerklassen: Eskalationsschutz, ersetzte Definition, Mitglied ohne Benutzer

**Status:** Proposed

**Datum:** 2026-12-03

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-28`](../../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel),
[`LH-FA-30`](../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele),
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md),
[ADR-0024](0024-testumgebungen-der-cloud-ziele.md)

**Schärft:** [`ARC-051`](../../../spec/architecture.md#arc-051),
[`ARC-053`](../../../spec/architecture.md#arc-053),
[`SPEC-139`](../../../spec/specification.md#spec-139--fehlerklassen-und-ursachencodes-der-connectoren),
[`SPEC-142`](../../../spec/specification.md#spec-142--scim-operationen-abgleich-und-paginierung),
[`SPEC-146`](../../../spec/specification.md#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich),
[`SPEC-147`](../../../spec/specification.md#spec-147--cloud--und-infrastruktur-ziele-fehlerklassen)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Bedrohung, Grenze, Ausgang.

---

## Kontext

Der Connector ordnet jede Antwort des Ziels einer Fehlerklasse zu und liest nach dem Schreiben den Zustand zurück
([`SPEC-147`](../../../spec/specification.md#spec-147--cloud--und-infrastruktur-ziele-fehlerklassen),
[`SPEC-142`](../../../spec/specification.md#spec-142--scim-operationen-abgleich-und-paginierung)). Drei Bedrohungen an
der Grenze zum Zielsystem bleiben, weil die Antwort oder der Zustand des Ziels die Unterscheidung nicht trägt; diese ADR
nimmt sie hin. Grenze ist je Zeile die Komponente aus `Schärft:`. Die Proben stehen unter
[`belege/0018/`](belege/0018/README.md) und [`belege/0024/`](belege/0024/README.md).

- **Eskalationsversuch als fehlendes Recht (`THR-020`).** Verweigert ein Ziel eine Zuordnung, weil sie über die Rechte
  der technischen Identität hinausgeht, meldet der Connector `INSUFFICIENT_RIGHTS`, nicht `PRIVILEGE_EXCEEDED`. Vault
  antwortet auf einen verweigerten Eskalationsversuch und auf ein fehlendes Recht gleich mit 403 `permission denied`
  (`vault-rechte-2.2.2/run.out`, V-a6 und V-b1 bis V-b3). Kubernetes unterscheidet beide allein im Meldungstext: Der
  eine nennt den Versuch zu vergeben (`is attempting to grant RBAC permissions`), der andere das fehlende Recht
  (`is forbidden`; `kubernetes-rechte-1.37.3/run.out`, K-b1, K-b2 und K-a10).
- **Ersetzte Definition (`THR-020`).** Ersetzt der Betreiber eine Rolle oder Policy der Positivliste durch eine
  gleichnamige, gilt die Zuordnung für die neue, auch mit anderem Inhalt. In der Emulation behalten ersetzte Rollen und
  Policies ihre ARN (`p2-moto-lauf-5.2.6/run.out`, R-role und R-policy); bei Kubernetes und Vault führt
  [`SPEC-212`](../../../spec/specification.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers)
  dasselbe unter „Nicht begrenzt“.
- **Mitglied ohne Benutzer (`THR-020`).** Angriffsweg: Vergibt ein Dienst die `id` eines gelöschten Benutzers erneut,
  erhält ein neuer Benutzer, auch einer, den ein Angreifer anlegt, die Mitgliedschaft in den Gruppen. Beide
  SCIM-Testinstanzen nehmen eine `id` als Mitglied an, die es nicht gibt, und führen die `id` eines gelöschten
  Benutzers weiter (`scim-kennungen/run.out`, M2 und M5). Der Connector entfernt keine `id`, die er nicht als
  Zuordnung führt ([`SPEC-142`](../../../spec/specification.md#spec-142--scim-operationen-abgleich-und-paginierung)
  Nr. 2).

Annahmen, die die Entscheidung tragen: Der Betreiber verantwortet die Definitionen und die Rechte der technischen
Identität im Ziel; die Antwort von Vault und Kubernetes unterscheidet beide Fälle nicht in einer Form, die ein
Connector auswerten kann; ein SCIM-Dienst vergibt die `id` eines gelöschten Benutzers nicht erneut.

**Lesart von [`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) e) (Entscheidung vom 2026-12-03).**
Das Negativ-Kriterium verlangt, dass ein Auftrag, der im Zielsystem Rechte erweitern würde, das Ziel nicht erreicht
und nicht wiederaufnehmbar endet. Diese ADR liest e) so, und der Architect hat sie so entschieden: Beides hält der Bau
für den Verstoß gegen die Positivliste, den die Software vor dem Aufruf feststellt (`PRIVILEGE_EXCEEDED`, nie am Ziel,
keine Wiederaufnahme). Verweigert das Ziel die Operation selbst (`INSUFFICIENT_RIGHTS`), hat das Ziel nichts
erweitert: Das Kriterium ist erfüllt, weil nichts erreicht wurde, und die Wiederaufnahme nach der Behebung der Rechte
der technischen Identität ist zulässig, weil kein Eskalationsversuch vorliegt. Der Fall einer Rolle der Positivliste,
die das Ziel der Identität nicht zu vergeben erlaubt, ist danach keine Verletzung der Rechtegrenze. Liest das
Lastenheft e) anders, trägt Alternative D nicht: Der Fall wäre eine Verletzung, die das Ziel erreicht, und die
Hinnahme bräuchte eine Lastenheft-Änderung oder Alternative B oder C.

**Nicht Gegenstand, offen:** die Codes des Identity Store bei ungültigen Zugangsdaten und das Anlegen einer Bindung in
einem fehlenden Namespace. Beide brauchen eine Erprobung gegen das Ziel; die Roadmap trägt sie. Bis dahin gilt für
einen 403 des Identity Store mit nicht zugeordnetem Code `OPERATION_REJECTED`
([`SPEC-146`](../../../spec/specification.md#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich)):
dauerhaft und ohne falsche Zusage, aber im Ursachencode ungenau. Ob Gruppennamen im
Identity Store eindeutig sind und Benutzernamen die Groß-/Kleinschreibung unterscheiden, ändert keine Festlegung:
[`SPEC-206`](../../../spec/specification.md#spec-206--aws-genutzte-operationen-und-abdeckung-der-testumgebung) Nr. 3 a)
gilt zeichengenau und führt mehrere Treffer in die Quarantäne.

## Entscheidung

Wir wählen **hinzunehmen, dass der Connector aus Antwort und Zustand des Ziels nur ableitet, was sie tragen**. Eine
Verweigerung des Ziels ist `INSUFFICIENT_RIGHTS`; `PRIVILEGE_EXCEEDED` steht für den Verstoß gegen die Positivliste, den
die Software vor dem Aufruf feststellt. Eine Zuordnung gilt für die Definition unter ihrem Namen bzw. ihrer ARN. Ein
Mitglied ohne Benutzer bleibt stehen und zählt nicht.

**Hingenommene Bedrohungen.**

| Bedrohung | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Eskalationsversuch erscheint als `INSUFFICIENT_RIGHTS` (`THR-020`) | `ARC-053` | Das Ziel verweigert in beiden Fällen, im Ziel ändert sich nichts, und der Auftrag endet in der Quarantäne; allein der Ursachencode bleibt ungenau, und die Betreiberanleitung nennt beide Ursachen | ein Betreiber meldet, dass er einen Eskalationsversuch am Auftrag nicht vom fehlenden Recht unterscheiden konnte (Messgröße: ein Fall), oder eine Version von Vault oder Kubernetes liefert ein maschinenlesbares Merkmal, das beide unterscheidet |
| Zuordnung gilt für eine ersetzte Definition mit neuem Inhalt (`THR-020`) | `ARC-053` | Definitionen gehören dem Betreiber; der Connector legt und ändert keine ([`SPEC-146`](../../../spec/specification.md#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich) Nr. 1) und hat kein Recht, ihren Inhalt zu lesen; wer sie ersetzt, hat das Recht dazu im Konto | ein Betreiber meldet, dass eine ersetzte Definition über eine Zuordnung Rechte vergab, die er nicht wollte (Messgröße: ein Fall), oder das Lastenheft sagt für AWS eine Begrenzung zu |
| Mitglied ohne Benutzer bleibt in der SCIM-Gruppe; erneute Vergabe der `id` gäbe einem neuen Benutzer die Mitgliedschaft (`THR-020`) | `ARC-051` | Ohne erneute Vergabe der `id` erhält kein Benutzer über das Mitglied Rechte; der Connector entfernt keine fremde `id` ([`SPEC-138`](../../../spec/specification.md#spec-138--externe-kennung-abgleichsmerkmal-vorab-abgleich-und-verifikation) Nr. 6); die Verifikation zählt es nicht als Zuordnung | ein Dienst vergibt die `id` eines gelöschten Benutzers erneut, oder ein Benutzer erhält über ein Mitglied ohne Benutzer ein Recht (Messgröße: ein Fall) |

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts festschreiben | Kein Aufwand | Die Spezifikation sagt `PRIVILEGE_EXCEEDED` für etwas zu, das kein Connector aus der Antwort erkennt; der nächste Lauf liest die Grenze als Lücke |
| B — Mindern: Meldungstext auswerten, Inhalt der Definition vergleichen, fremde `id` aus der Gruppe entfernen | Schließt jede der drei Zeilen | Der Meldungstext von Kubernetes ist kein Vertrag der API und Vault unterscheidet gar nicht; der Inhaltsvergleich braucht Leserechte auf Definitionen, die [`SPEC-146`](../../../spec/specification.md#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich) Nr. 4 ausschließt; das Entfernen fremder `id` bricht [`SPEC-138`](../../../spec/specification.md#spec-138--externe-kennung-abgleichsmerkmal-vorab-abgleich-und-verifikation) Nr. 6 |
| C — Vorab prüfen: Rechte der Identität und Zustand der Gruppe je Ziel zusätzlich lesen | Unterscheidet, bevor geschrieben wird | Ein zusätzlicher Aufruf je Ziel außerhalb der geschlossenen Menge der Operationen; die Prüfung kann sich zwischen Lesen und Schreiben ändern; sie liefert nicht den Grund der Verweigerung |
| **D — Hinnehmen und festschreiben** | Folgt dem Lastenheft ohne Änderung, nach der Lesart von e) oben (das Ziel erweitert bei seiner Verweigerung nichts); die Spezifikation sagt zu, was der Connector erkennt; jeder Fall hat einen Pflichtfall | Der Ursachencode eines Eskalationsversuchs ist `INSUFFICIENT_RIGHTS`, und die Wiederaufnahme ist anders als bei `PRIVILEGE_EXCEEDED` möglich; das Ziel verweigert sie dann erneut |

## Konsequenzen

- Positiv: Kein neuer Aufruf und kein neues Recht der technischen Identität; die Fehlerklassen nennen allein, was die
  Antwort trägt.
- Negativ: Wer in Kubernetes oder Vault einen Eskalationsversuch auslöst, sieht `INSUFFICIENT_RIGHTS` und kann den
  Auftrag wiederaufnehmen; das Ziel verweigert erneut. Eine ersetzte Definition wirkt mit neuem Inhalt, ein Mitglied
  ohne Benutzer bleibt in der Gruppe stehen.
- Folgepflicht: Die Anwenderdokumentation nennt dem Betreiber die drei Grenzen
  ([`ziele-und-quellen.md`](../../user/ziele-und-quellen.md) bei den Ursachencodes,
  [`betrieb-rechte-im-ziel.md`](../../user/betrieb-rechte-im-ziel.md) bei AWS IAM und SCIM).

## Fitness Function (falls maschinell prüfbar)

Geprüft ist, was der Connector erkennt; die hingenommene Lücke selbst hat keine Prüfung.

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Cloud-E2E | `CLOUD-E2E-006`: Verstoß gegen die Positivliste endet mit `PRIVILEGE_EXCEEDED` vor dem Aufruf, die Verweigerung durch Kubernetes und Vault mit `INSUFFICIENT_RIGHTS`, nie `PRIVILEGE_EXCEEDED` | `make cloud-e2e-embedded` |
| SCIM-E2E | `SCIM-E2E-011` (c): Ein Mitglied ohne Benutzer ist nicht `VERIFIED`, und die `id` bleibt unberührt | `make scim-e2e-embedded` |

Für die ersetzte Definition gibt es keinen Pflichtfall: Ein Test belegte nur, dass der Connector den Inhalt nicht liest,
nicht, dass die Grenze trägt; `CLOUD-E2E-014` belegt die Rechtegrenze der Identität im Ziel.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Betreiber meldet, dass er einen Eskalationsversuch am Auftrag nicht vom fehlenden Recht unterscheiden konnte
  (Messgröße: ein Fall);
- eine Version von Vault oder Kubernetes ein maschinenlesbares Merkmal liefert, das Eskalationsschutz und fehlendes
  Recht unterscheidet (der Endpunkt-Abgleich je Release,
  [`SPEC-205`](../../../spec/specification.md#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele), zeigt die
  Abweichung der Fehlerform);
- ein Betreiber meldet, dass eine ersetzte Definition über eine Zuordnung Rechte vergab, die er nicht wollte
  (Messgröße: ein Fall), oder das Lastenheft für AWS eine Begrenzung zusagt;
- das Lastenheft e) so fasst, dass die Verweigerung durch das Ziel einen Eskalationsversuch trifft, den die Software
  verhindern muss, oder e) anders liest als die Lesart oben;
- ein SCIM-Dienst die `id` eines gelöschten Benutzers erneut vergibt oder ein Benutzer über ein Mitglied ohne Benutzer
  ein Recht erhält (Messgröße: ein Fall).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-03 | Proposed | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
