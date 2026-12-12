package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.Unique

/** Testtypen `schema_device` und `schema_target` des Systemfalls der Schemaableitung der Persistenz. */
object SchemaAbleitungTestTypes : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(SchemaDevice::class.java, SchemaTarget::class.java)
}

@ObjectType("schema_device")
@Relation(id = "schema_device_target", target = "schema_target")
private data class SchemaDevice(@Unique val code: String, val state: SchemaDeviceState)

private enum class SchemaDeviceState { LOCKED, ACTIVE }

@ObjectType("schema_target")
private class SchemaTarget
