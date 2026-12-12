package cl.figonzal.lastquakechile.quake_feature.data.local

import cl.figonzal.lastquakechile.quake_feature.data.local.entity.CoordinateEntity
import cl.figonzal.lastquakechile.quake_feature.data.local.entity.QuakeEntity
import cl.figonzal.lastquakechile.quake_feature.data.local.entity.relation.QuakeAndCoordinate
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class QuakeLocalDataSourceTest {

    private class FakeQuakeDAO(var rows: List<QuakeAndCoordinate>) : QuakeDAO {
        override suspend fun insertCoordinate(coordinateEntity: CoordinateEntity) = 0L
        override suspend fun insertQuake(quakeEntity: QuakeEntity) = 0L
        override suspend fun getAll() = rows
        override suspend fun deleteAllQuakes() {
            rows = emptyList()
        }

        override suspend fun deleteAllCoordinates() = Unit
    }

    private fun row(utcDate: String) = QuakeAndCoordinate(
        QuakeEntity(
            id = 1,
            quakeCode = 1,
            utcDate = utcDate,
            city = "Santiago",
            reference = "ref",
            magnitude = 4.5,
            depth = 10.0,
            scale = "Ml",
            isSensitive = false,
            isVerified = true
        ),
        CoordinateEntity(id = 1, latitude = -33.0, longitude = -70.0, quakeId = 1)
    )

    @Test
    fun `valid cache is mapped to domain`() = runTest {
        val dao = FakeQuakeDAO(listOf(row("2026-12-12 18:27:59")))

        assertThat(QuakeLocalDataSource(dao).getQuakes()).hasSize(1)
        assertThat(dao.rows).hasSize(1)
    }

    @Test
    fun `unparseable cached date clears the cache instead of throwing`() = runTest {
        val dao = FakeQuakeDAO(listOf(row("2026-12-12T18:27:59.000Z")))

        assertThat(QuakeLocalDataSource(dao).getQuakes()).isEmpty()
        assertThat(dao.rows).isEmpty()
    }
}
