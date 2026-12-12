package cl.figonzal.lastquakechile.quake_feature.data.local

import cl.figonzal.lastquakechile.quake_feature.data.local.entity.relation.QuakeAndCoordinate
import cl.figonzal.lastquakechile.quake_feature.data.mapper.toQuakeListDomain
import cl.figonzal.lastquakechile.quake_feature.domain.model.Quake
import timber.log.Timber
import java.time.DateTimeException

class QuakeLocalDataSource(private val quakeDAO: QuakeDAO) {

    /**
     * Rows with an unparseable date (e.g. a backend date-format regression) would throw on every
     * launch, before the network refresh gets a chance to replace them. Drop the cache instead,
     * so the next fetch repopulates it.
     */
    suspend fun getQuakes(): List<Quake> = try {
        quakeDAO.getAll().toQuakeListDomain()
    } catch (e: DateTimeException) {
        Timber.w(e, "Unparseable quake cache, clearing it")
        quakeDAO.deleteAll()
        emptyList()
    }

    suspend fun replaceAll(quakes: List<QuakeAndCoordinate>) = quakeDAO.replaceAll(quakes)
}
