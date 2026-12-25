package io.github.pt9912.openiam.referenzanwendung.beispiele

import io.github.pt9912.openiam.blf.api.Indexed
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.Size
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.Unique
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition

/** Beispiel: ein eigener Objekttyp mit einer Relation auf die Person, die das Gerät nutzt. */
@ObjectType("device")
@Relation(id = "device_user", target = "identity", max = 1)
data class Geraet(
    @Unique @Size(min = 1, max = 64) val serial_number: String,
    @Indexed val location: String?,
)

/** Nennt die Typen des Typmoduls. */
class GeraeteTypen : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(Geraet::class.java)
}

/** Die Typen der Referenzkomposition mit dem eigenen Typ; das Artefakt nennt, wem er gehört. */
fun typenMitGeraet(): TypeRegistry =
    Basiskomposition.registry(additionalTypes = listOf(GeraeteTypen()), additionalArtifact = "referenzanwendung")
