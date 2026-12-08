package io.github.pt9912.openiam.referenzanwendung.beispiel

fun auditAdapters() = io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditChainStore() to io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog()
