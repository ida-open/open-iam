# P6: Optionen der zweiten Teilentscheidung, Datei gegen Datei (d-migrate 1.12.0)

Image: `ghcr.io/pt9912/d-migrate@sha256:308f27753036c9cc423f716b9fc4c9e68016543a8003ecd2f8282e05a2ee6491` (1.12.0,
JVM); `--network none`. Die Berichte nennen als Erzeuger `d-migrate 1.12.0`, die Rücknahme-Skripte als
`createdByVersion` den Platzhalter `d-migrate (dev)`. Es lief `schema generate` für den Anfangsstand und
`schema migrate --source <Soll> --target file:<Ist>` für die Differenz, ohne und mit `--generate-rollback`. Ein Lauf in
PostgreSQL gehört nicht dazu. Abgelegt sind nur die Eingaben; die Ausgaben der Läufe und die Berichte liegen nicht
mehr bei, die folgenden Ergebnisse sind aus ihnen gelesen. Ein Lauf mit 1.13.0 liegt für keine der Optionen vor.

`Soll` ist die Datei hinter `--source`, `Ist` die hinter `--target file:`.

## Option A: `text` mit benanntem CHECK (`c1.yaml`, `c2.yaml`, `d2.yaml`)

| Soll | Ist | Ergebnis |
|---|---|---|
| `c2` (Wert `LOCKED` dazu) | `c1` | Exit 0; Up: `DROP CONSTRAINT IF EXISTS "ck_0123456789abcdef"` und `ALTER COLUMN "a_state" TYPE TEXT`, kein `ADD CONSTRAINT`; mit `--generate-rollback` ein Rücknahme-Skript mit `ADD CONSTRAINT "ck_0123456789abcdef"` (alte Liste) |
| `d2` (anderer Name des CHECK) | `c1` | wie oben: der CHECK wird gelöst, kein neuer angelegt |

Das ist der Fehler [d-migrate#76](https://github.com/pt9912/d-migrate/issues/76), den 1.12.1 behebt.

## Option B: `type: enum` und Katalogform mit dem Namen des CHECK (`a1x.yaml`, `a2x.yaml`)

| Soll | Ist | Ergebnis |
|---|---|---|
| `a2` (Inline-`enum`, `LOCKED` dazu) | `a1x` | Exit 0; Up: `DROP CONSTRAINT IF EXISTS "obj_account_a_state_check"` und `ADD CHECK` mit der neuen Liste; Rücknahme-Skript (`downBlocked` false): `DROP CONSTRAINT` und `ADD CONSTRAINT "obj_account_a_state_check"` mit der alten Liste |
| `a1` (`LOCKED` entfernt) | `a2x` | Exit 0; Up wie oben mit der kürzeren Liste; Rücknahme-Skript spiegelbildlich |
| `a2x` | `a1x` | Exit 0; wie die erste Zeile |
| `col2` | `col.cat` (zwei Tabellen, beide mit dem CHECK `obj_foo_a_a_bar_check`) | Up Exit 0: `DROP CONSTRAINT IF EXISTS "obj_foo_a_a_bar_check"` und `ADD CHECK ("a_bar" IN ('X', 'Y'))`; mit `--generate-rollback` Exit 8, `ROLLBACK_NOT_POSSIBLE` mit `POSTGRES_ENUM_CHECK_ROLLBACK_NAME_UNKNOWN` |

`col.cat.yaml` führt für `obj_foo.a_a_bar` und `obj_foo_a.a_bar` denselben Namen `obj_foo_a_a_bar_check`. Dass
PostgreSQL den zweiten CHECK unter diesem Namen nummeriert und das Up-Skript dann einen zweiten CHECK anlegt, zeigt
kein abgelegter Lauf.

## Option C: `type: enum` ohne Namen des CHECK in der Ist-Datei (`a1.yaml`, `a2.yaml`)

| Soll | Ist | Ergebnis |
|---|---|---|
| `a2` (`LOCKED` dazu) | `a1` | Exit 0; Up: nur `ALTER TABLE "obj_account" ADD CHECK ("a_state" IN ('ACTIVE', 'DISABLED', 'LOCKED'))`, kein Lösen des alten CHECK; keine Diagnose |
| `a2` | `a1`, mit `--generate-rollback` | Exit 8; `status: blocked`, `primaryBlockedReason` `ROLLBACK_NOT_POSSIBLE`, Diagnose `POSTGRES_ENUM_CHECK_ROLLBACK_NAME_UNKNOWN`, `downBlocked` true |
| `a1` (`LOCKED` entfernt) | `a2`, mit `--generate-rollback` | Exit 8; dasselbe |

`schema generate` legt für `a1.yaml` `"a_state" TEXT CHECK ("a_state" IN ('ACTIVE', 'DISABLED'))` an, der CHECK ist
unbenannt.

## Option D: benannter Typ (`b1.yaml`, `b2.yaml`, `f1.yaml`, `f2.yaml`)

| Soll | Ist | Ergebnis |
|---|---|---|
| `b2` (`custom_types` mit `kind: enum`, `LOCKED` dazu) | `b1` | Exit 8; `status: blocked`, `primaryBlockedReason` `DIALECT_UNSUPPORTED_OPERATION`, Diagnose `POSTGRES_RENDER_SKIP` („Operation AlterCustomType is not in the first PostgreSQL matrix“), kein Skript; mit `--generate-rollback` dasselbe mit `downBlocked` true |
| `f2` (Typname mit anderer Kennung, `LOCKED` dazu) | `f1` | Exit 8; Blocker `MANUAL_ACTION_REQUIRED`, `DESTRUCTIVE_OPERATION_REQUIRES_CONFIRMATION` (`DropCustomType`) und `ROLLBACK_NOT_POSSIBLE`; Diagnosen `PG_USING_OVERLAY_MISSING` („AlterColumnType obj_account.a_state from TEXT to TEXT requires a valid using-expression migration overlay“) und `POSTGRES_RENDER_SKIP` (Operation `NOT_REVERSIBLE`); `destructiveCount` 1 |
| `f1` | `f2` | Exit 8; dieselben Blocker und Diagnosen |

Ein Lauf mit `--allow-destructive` ist nicht abgelegt.
