package io.github.pt9912.openiam.referenzanwendung.beispiele

import io.github.pt9912.openiam.blf.api.AuditKeyProvider
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import io.github.pt9912.openiam.referenzanwendung.ZielKonfiguration
import java.sql.Connection

/** Beispiel: gibt der Referenzkomposition, was sie braucht. Der Aufruf initialisiert sie und liefert sie bereit. */
fun verdrahten(
    datenhaltung: () -> Connection,
    ablage: PostgresArchive,
    typen: TypeRegistry,
    zugangsdaten: SecretProvider,
    suchschluessel: LookupKeyProvider,
    auditschluessel: AuditKeyProvider,
    ziele: List<ZielKonfiguration> = emptyList(),
    restore: RestoreNotice? = null,
): Basiskomposition = Basiskomposition(
    connections = datenhaltung,
    registry = typen,
    identityDeletionArchive = ablage,
    identityMarkArchive = ablage,
    secrets = zugangsdaten,
    identityLookupKeys = suchschluessel,
    auditKeys = auditschluessel,
    targets = ziele,
    correlationIdTokenMaxLength = "64",
    restore = restore,
)
