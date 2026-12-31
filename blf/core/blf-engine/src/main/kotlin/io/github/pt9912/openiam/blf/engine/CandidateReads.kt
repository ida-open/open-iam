package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.lang.ref.ReferenceQueue
import java.lang.ref.WeakReference
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** Speicher, aus denen eine Auswertung Zielobjekte, Kanten und Urhebermengen liest. */
internal class EvaluationSources(
    val objects: ObjectStoreReads,
    val relations: RelationStore,
    val standCauses: StandCauseStore,
) {
    /**
     * Dieselben Speicher mit einem leeren Lesestand: Zielobjekt, Kantenseite und Urhebermenge kommen je Mandant beim
     * ersten Lesen aus dem Speicher und danach unverändert aus dem Lesestand, auch ein fehlendes Objekt. Eine Lesung,
     * die mit einem Fehler endet, hinterlässt nichts. Eine Lesung mit Sperre geht immer an den Speicher.
     */
    fun remembering(): EvaluationSources {
        val targets = Remembered<TargetKey, ObjectInstance?>()
        val pages = Remembered<PageKey, List<RelationInstance>>()
        val causes = Remembered<Triple<TenantId, StandKey, Long?>, CauseSet>()
        return EvaluationSources(
            object : ObjectStoreReads by objects {
                override fun find(
                    tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
                ): ObjectInstance? {
                    if (forUpdate) return objects.find(tx, tenantId, typeId, objectId, true)
                    return targets.of(TargetKey(tenantId, typeId, objectId)) {
                        objects.find(tx, tenantId, typeId, objectId, false)
                    }
                }
            },
            object : RelationStore by relations {
                override fun bySource(
                    tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?,
                    limit: Int,
                ): List<RelationInstance> = pages.of(PageKey(tenantId, relationTypeId, sourceId, after, limit)) {
                    relations.bySource(tx, tenantId, relationTypeId, sourceId, after, limit)
                }
            },
            object : StandCauseStore by standCauses {
                override fun read(
                    tx: Transaction, tenantId: TenantId, stand: StandKey, usedVersion: Long?,
                ): CauseSet =
                    causes.of(Triple(tenantId, stand, usedVersion)) {
                        standCauses.read(tx, tenantId, stand, usedVersion)
                    }
            },
        )
    }

    private data class TargetKey(val tenantId: TenantId, val typeId: String, val objectId: UUID)

    private data class PageKey(
        val tenantId: TenantId, val relationTypeId: String, val sourceId: UUID, val after: UUID?, val limit: Int,
    )

    /** Ergebnisse je Schlüssel, `null` eingeschlossen; eine Ausnahme aus `read` hinterlässt keinen Eintrag. */
    private class Remembered<K, V> {
        private val values = mutableMapOf<K, V>()

        fun of(key: K, read: () -> V): V {
            if (!values.containsKey(key)) values[key] = read()
            return values.getValue(key)
        }
    }
}

/**
 * Gemeinsamer Lesestand aller Kandidatenauswertungen einer Transaktion (SPEC-457 Nr. 5 a)). Er gehört dem Objekt der
 * Transaktion, nicht einem gleichen. Der Verweis auf die Transaktion ist schwach, und der Lesestand selbst führt sie
 * nicht. Nach dem Ende der Transaktion bleibt der Lesestand gehalten, bis die Speicherbereinigung ihr Objekt freigibt;
 * der nächste Aufruf von [of] danach entfernt ihn.
 */
internal class CandidateReads(private val sources: EvaluationSources) {
    private val ended = ReferenceQueue<Transaction>()
    private val stands = ConcurrentHashMap<Owner, EvaluationSources>()

    fun of(tx: Transaction): EvaluationSources {
        generateSequence { ended.poll() }.forEach { stands.remove(it) }
        return stands.computeIfAbsent(Owner(tx, ended)) { sources.remembering() }
    }

    /** Schlüssel nach Identität der Transaktion; ein freigegebener ist allein sich selbst gleich. */
    private class Owner(tx: Transaction, ended: ReferenceQueue<Transaction>) : WeakReference<Transaction>(tx, ended) {
        private val hash = System.identityHashCode(tx)

        override fun hashCode() = hash

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            val tx = get()
            return tx != null && other is Owner && other.get() === tx
        }
    }
}
