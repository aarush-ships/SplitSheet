package com.splitsheet.app.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.splitsheet.app.model.ExpenseCategory
import com.splitsheet.app.model.ExpenseStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface LedgerDao {
    @Query("SELECT * FROM ledgers ORDER BY isArchived ASC, updatedAtMs DESC")
    fun observeAll(): Flow<List<LedgerEntity>>

    @Query("SELECT * FROM ledgers WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): LedgerEntity?

    @Query("SELECT COUNT(*) FROM ledgers")
    suspend fun count(): Int

    @Upsert suspend fun upsert(ledger: LedgerEntity)
    @Query("DELETE FROM ledgers WHERE id = :id") suspend fun deleteById(id: String)
    @Query("DELETE FROM ledgers") suspend fun clearAll()
}

@Dao
interface MemberDao {
    @Query("SELECT * FROM members WHERE ledgerId = :ledgerId ORDER BY isCurrentUser DESC, name ASC")
    fun observeByLedger(ledgerId: String): Flow<List<MemberEntity>>

    @Query("SELECT * FROM members WHERE ledgerId = :ledgerId ORDER BY isCurrentUser DESC, name ASC")
    suspend fun getByLedger(ledgerId: String): List<MemberEntity>

    @Upsert suspend fun upsert(member: MemberEntity)
    @Upsert suspend fun upsertAll(members: List<MemberEntity>)
    @Query("DELETE FROM members WHERE id = :id") suspend fun deleteById(id: String)
    @Query("DELETE FROM members WHERE ledgerId = :ledgerId") suspend fun clearForLedger(ledgerId: String)
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE ledgerId = :ledgerId ORDER BY isPinned DESC, dateEpochDay DESC, updatedAtMs DESC")
    fun observeByLedger(ledgerId: String): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE ledgerId = :ledgerId ORDER BY isPinned DESC, dateEpochDay DESC, updatedAtMs DESC")
    suspend fun getByLedger(ledgerId: String): List<ExpenseEntity>

    @Query("SELECT * FROM expenses WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ExpenseEntity?

    @Upsert suspend fun upsert(expense: ExpenseEntity)
    @Upsert suspend fun upsertAll(expenses: List<ExpenseEntity>)

    @Query("UPDATE expenses SET status = :status, updatedAtMs = :updatedAtMs WHERE id IN (:ids)")
    suspend fun updateStatusBulk(ids: List<String>, status: ExpenseStatus, updatedAtMs: Long = System.currentTimeMillis())

    @Query("UPDATE expenses SET category = :category, updatedAtMs = :updatedAtMs WHERE id IN (:ids)")
    suspend fun updateCategoryBulk(ids: List<String>, category: ExpenseCategory, updatedAtMs: Long = System.currentTimeMillis())

    @Query("DELETE FROM expenses WHERE id = :id") suspend fun deleteById(id: String)
    @Query("DELETE FROM expenses WHERE id IN (:ids)") suspend fun deleteByIds(ids: List<String>)
    @Query("DELETE FROM expenses WHERE ledgerId = :ledgerId") suspend fun clearForLedger(ledgerId: String)
}

@Dao
interface SettlementDao {
    @Query("SELECT * FROM settlements WHERE ledgerId = :ledgerId ORDER BY dateEpochDay DESC")
    fun observeByLedger(ledgerId: String): Flow<List<SettlementEntity>>

    @Query("SELECT * FROM settlements WHERE ledgerId = :ledgerId ORDER BY dateEpochDay DESC")
    suspend fun getByLedger(ledgerId: String): List<SettlementEntity>

    @Upsert suspend fun upsert(settlement: SettlementEntity)
    @Upsert suspend fun upsertAll(settlements: List<SettlementEntity>)
    @Query("DELETE FROM settlements WHERE id = :id") suspend fun deleteById(id: String)
    @Query("DELETE FROM settlements WHERE ledgerId = :ledgerId") suspend fun clearForLedger(ledgerId: String)
}
