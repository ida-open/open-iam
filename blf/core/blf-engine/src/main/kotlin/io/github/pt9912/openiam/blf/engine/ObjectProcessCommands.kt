package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObjectStore
import java.util.UUID

/**
 * Relations- und Objektbefehle eines Prozesses (SPEC-401 Nr. 1 und Nr. 3 b)) mit Sperrwahl, über die Ports, Hooks und
 * Writer der Objektkomponente; die Komposition bindet beide.
 */
class ObjectProcessCommands internal constructor(
    objects: ObjectStore,
    catalog: CatalogView,
    relationWriter: ObjectRelationWriter,
    writer: EngineObjectWriter,
    mutations: ObjectMutationHooks,
    rights: ObjectMutationRights?,
    validation: CommandValidation,
    isManagedType: (String) -> Boolean,
    audit: AuditWriter,
    clock: Clock,
    effectIds: () -> UUID,
) {
    /** `CREATE_RELATION`, `DELETE_RELATION` und `REPLACE_RELATION`. */
    val relations = ObjectProcessRelationCommands(
        objects, catalog, relationWriter, writer, mutations, rights, validation, isManagedType, audit, clock, effectIds,
    )

    /** `CREATE_OBJECT` und `UPDATE_OBJECT`. */
    val objects = ObjectProcessObjectCommands(
        objects, catalog, writer, mutations, rights, validation, isManagedType, audit, clock, effectIds,
    )
}
