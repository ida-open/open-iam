# Belege zu ADR-0068

Proben vom 2026-12-01, ohne Netz; das Image muss lokal unter dem Digest liegen.

| Probe | Image | Verzeichnis | Inhalt |
|---|---|---|---|
| P1 | `ghcr.io/pt9912/a-check@sha256:188ae45c307b1fe56e4c5373c0f103eb7088ce062aa9eee8bce3625bc18777d7` (`v0.24.0`) | [`p1-rolle-domain/`](p1-rolle-domain/) | `ausgabe.out`: Befunde von a-check für eine Schicht `kern` mit der Rolle `domain`, die einen Port über eine erlaubte Kante importiert (`core-impurity`), dazu ein IAM-Modul (`core-impurity`), und mit der Rolle `app` (`wrong-direction` allein für das IAM-Modul); Aufruf `run.sh` |
| P2 | wie P1 | [`p2-kante-in-typmodul/`](p2-kante-in-typmodul/) | `ausgabe.out`: Befunde von a-check für den Import einer Schicht `typen` (Rolle `app`) aus `kern`, `fach` (beide `app`) und `driven` (`adapter`), ohne Kante zu `typen` (drei Befunde `wrong-direction`) und mit Kanten aus `fach` und `driven` (allein `kern -> typen`); Aufruf `run.sh` |

Den Baum jeder Probe legt ihr `run.sh` in einem temporären Verzeichnis an und räumt ihn wieder ab; er liegt nicht
bei. Die Reihenfolge von Befundzeilen und Zusammenfassung in `ausgabe.out` folgt der Mischung von stdout und stderr
und kann zwischen Läufen wechseln.

## P2 am Gate

Ergebnis von `tools/repo/architecture-check.sh` in Kopien des Arbeitsbaums mit einer Datenklasse in
`open-iam-identity-types`, je einmal am Stand vor dem Nachzug und mit einem Prototyp der Folgepflichten (Kanten in
`iam-types` aus allen Schichten außer `kern-port`, `kern-domain` und `kern`; `HEX-05` für Kern → Deklaration in beiden
Ableitungen). Der Prototyp liegt nicht bei; die Folgepflichten nennt die ADR.

| Kante | vor dem Nachzug | mit Prototyp |
|---|---|---|
| `blf-engine` → Typmodul, nur Import (Form von `ARCH-NEG-09`) | Exit 2: Befund ohne Zuordnung (`wrong-direction: kern -> iam-types`) | Exit 1: `HEX-05` aus a-check |
| `blf-engine` → Typmodul, Projektkante und Import | Exit 2: Befund ohne Zuordnung, dazu `SPEC-061` (Modulgraph) | Exit 1: `HEX-05` aus Modulgraph und a-check |
| `blf-api` → Typmodul, nur Import | — | Exit 1: `HEX-05` aus a-check |
| `blf-engine`, Paket `adapter.driving` → Typmodul, Projektkante und Import | — | Exit 1: `HEX-05` aus dem Modulgraph; a-check still |
| dasselbe, nur Import | — | Exit 2: Übersetzung scheitert, kein Bericht |
| `open-iam-connector-scim` → Typmodul, Projektkante und Import | Exit 2: Befund ohne Zuordnung, dazu `HEX-04` | Exit 1: `HEX-04` aus dem Modulgraph |
| `open-iam-identity` → Typmodul, Projektkante und Import | Exit 2: Befund ohne Zuordnung, dazu `SPEC-061` | Exit 1: `SPEC-061` aus dem Modulgraph |

Mit dem Prototyp liefen dazu die beiden Fixtures der Fitness Function (`ARCH-NEG-09-typmodul`, `TYPMODUL-ALS-ZIEL`) und
die Nachbarn `ARCH-NEG-09`, `ARCH-NEG-14`, `ARCH-NEG-15`, `ARCH-NEG-16`, `ARCH-NEG-22`, `TYPMODUL-JDK` und
`GEGENPROBE-TYPMODUL` wie erwartet; der volle Satz der Fixtures und `make gates` liefen nicht.

## Was nicht belegt ist

- Die übrigen Annahmen aus [ADR-0014](../../0014-solid-und-architecture-fitness-functions.md) (Ausgabeform, Exit-Codes,
  Regelnamen, Lauf ohne Netz) am selben Stand; sie prüft der Lauf von `make architecture-check` und
  `make architecture-fixtures`, eine eigene Probe liegt hier nicht bei.
- Das Verhalten der Rollen `port` und `adapter` beim Import aus einer Schicht mit der Rolle `domain`.
