package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.util.UUID

/** Kennung der Fälle: deterministisch, damit der Aufbau eines Falls in einem zweiten Lauf gleich ist. */
internal fun contractId(number: Long): UUID = UUID(0L, number)

internal const val OBJECT_TYPE = "contract-object"

/** Version des Snapshots von [OBJECT_TYPE] in den Fällen der Objektspeicher. */
internal const val OBJECT_SCHEMA = "contract-schema"

internal fun contractObject(id: UUID, version: Long, name: String, tenantId: TenantId = ContractTenants.A) =
    ObjectInstance(tenantId, id, OBJECT_TYPE, OBJECT_SCHEMA, version, mapOf("name" to TypedValue.Text(name)))

/** Liest in einer eigenen Transaktion des Mandanten, wie ein Aufrufer den Zustand nach dem Aufruf liest. */
internal fun <T> UnitOfWork.read(tenantId: TenantId, work: (Transaction) -> T): T =
    execute(TransactionScope.Tenant(tenantId), work)
