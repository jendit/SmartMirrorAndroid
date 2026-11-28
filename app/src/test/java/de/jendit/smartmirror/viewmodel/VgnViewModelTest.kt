package de.jendit.smartmirror.viewmodel

import de.jendit.smartmirror.data.settings.InMemorySettingsRepository
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.TransitProvider
import de.jendit.smartmirror.data.vgn.Abfahrt
import de.jendit.smartmirror.data.vgn.VgnData
import de.jendit.smartmirror.data.vgn.VgnRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class VgnViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `fetchDepartures loads departures and keeps last valid data on error`() = runTest(testDispatcher) {
        val sampleDeparture = Abfahrt(
            Linienname = "U1",
            Haltepunkt = "HBF:1",
            Richtung = "Richtung1",
            Richtungstext = "Fürth Hardhöhe",
            AbfahrtszeitSoll = "2026-10-24T08:45:00+02:00",
            AbfahrtszeitIst = "2026-10-24T08:46:00+02:00",
            Produkt = "UBahn"
        )
        val sampleIncidents = listOf("Wartungsarbeiten Hauptbahnhof: Linie U1 Verspätungen.")
        var shouldThrow = false

        val fakeRepository = object : VgnRepository() {
            override suspend fun getVgnData(stopId: Int, timespanMinutes: Int): VgnData {
                if (shouldThrow) throw IOException("Timeout")
                return VgnData(departures = listOf(sampleDeparture), incidents = sampleIncidents)
            }
        }

        val viewModel = object : VgnViewModel(fakeRepository) {
            override fun startPeriodicUpdates() {}
        }
        runCurrent()

        assertFalse(viewModel.isLoading.value)
        assertNull(viewModel.error.value)
        assertEquals(listOf(sampleDeparture), viewModel.departures.value)
        assertEquals(sampleIncidents, viewModel.incidents.value)

        // Simulate temporary network drop -> error is recorded, but previous departures remain
        shouldThrow = true
        viewModel.fetchDepartures()
        runCurrent()

        assertFalse(viewModel.isLoading.value)
        assertNotNull(viewModel.error.value)
        assertEquals(listOf(sampleDeparture), viewModel.departures.value)
        assertEquals(sampleIncidents, viewModel.incidents.value)
    }

    @Test
    fun `changing stop or selected lines dynamically filters and reloads departures`() = runTest(testDispatcher) {
        val u1 = Abfahrt(
            Linienname = "U1",
            Richtung = "Richtung1",
            Richtungstext = "Fürth Hardhöhe",
            AbfahrtszeitSoll = "2026-10-24T08:45:00+02:00",
            AbfahrtszeitIst = "2026-10-24T08:46:00+02:00",
            Produkt = "UBahn"
        )
        val u2 = Abfahrt(
            Linienname = "U2",
            Richtung = "Richtung2",
            Richtungstext = "Flughafen",
            AbfahrtszeitSoll = "2026-10-24T08:48:00+02:00",
            AbfahrtszeitIst = "2026-10-24T08:48:00+02:00",
            Produkt = "UBahn"
        )

        val settingsRepo = InMemorySettingsRepository(
            MirrorSettings(
                isConfigured = true,
                showVgn = true,
                transitProvider = TransitProvider.VGN,
                vgnStopId = 510,
                vgnStopName = "Hauptbahnhof",
                vgnSelectedLines = emptySet() // All lines
            )
        )

        val fakeRepository = object : VgnRepository() {
            override suspend fun getVgnData(stopId: Int, timespanMinutes: Int): VgnData {
                return VgnData(stopName = "Hauptbahnhof", departures = listOf(u1, u2))
            }
        }

        val viewModel = object : VgnViewModel(fakeRepository, settingsRepo) {
            override fun startPeriodicUpdates() {}
        }
        runCurrent()
        assertEquals(listOf(u1, u2), viewModel.departures.value)

        // Filter to U2 only -> immediately filters cached departures
        settingsRepo.updateSettings(
            settingsRepo.state.value.copy(vgnSelectedLines = setOf("U2"))
        )
        runCurrent()
        assertEquals(listOf(u2), viewModel.departures.value)
    }
}
