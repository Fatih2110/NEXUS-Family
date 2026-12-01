package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: HomeNexusDatabase
    private lateinit var repository: HomeNexusRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, HomeNexusDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = HomeNexusRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name matches Home Nexus`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Home Nexus", appName)
    }

    @Test
    fun `room repository persists profile tasks transactions and savings`() = runTest {
        repository.saveProfile(
            FamilyProfileEntity(familyName = "Pratama", city = "Bandung", onboardingCompleted = true)
        )
        val profile = repository.profile.first()
        assertEquals("Pratama", profile?.familyName)
        assertTrue(profile?.onboardingCompleted == true)

        val taskId = repository.upsertHouseTask(
            HouseTaskEntity(title = "Menyapu Ruang Tamu", category = "Menyapu & Mengepel", frequency = "Harian", assignee = "Ayah")
        )
        val task = repository.houseTasks.first().first { it.id == taskId }
        repository.toggleHouseTask(task, "Ayah")
        assertTrue(repository.houseTasks.first().first().isCompleted)
        assertEquals(1, repository.taskHistory.first().size)

        repository.upsertTransaction(
            FinanceTransactionEntity(type = "INCOME", category = "Gaji suami", amountIdr = 8_000_000L, dateMillis = 1_700_000_000_000L, paymentMethod = "Transfer Bank")
        )
        repository.upsertTransaction(
            FinanceTransactionEntity(type = "EXPENSE", category = "Belanja dapur", amountIdr = 1_500_000L, dateMillis = 1_700_000_000_000L, paymentMethod = "QRIS")
        )
        val txs = repository.transactions.first()
        assertEquals(2, txs.size)

        val goalId = repository.upsertSavingsGoal(
            SavingsGoalEntity(name = "Dana Darurat", category = "Dana darurat", targetAmountIdr = 10_000_000L)
        )
        val goal = repository.savingsGoals.first().first { it.id == goalId }
        repository.addSavingsDeposit(goal, 2_500_000L, "Setoran awal")
        assertEquals(2_500_000L, repository.savingsGoals.first().first().currentAmountIdr)
    }
}
