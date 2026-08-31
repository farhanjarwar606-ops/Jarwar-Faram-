package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CropSaleBill
import com.example.data.model.Expense
import com.example.data.model.Farmer
import com.example.data.model.FarmerPayment
import com.example.data.model.Season
import com.example.data.model.UserAccount
import kotlinx.coroutines.flow.Flow

@Dao
interface FarmerDao {
    @Query("SELECT * FROM farmers WHERE userId = :userId ORDER BY name ASC")
    fun getFarmers(userId: String): Flow<List<Farmer>>

    @Query("SELECT * FROM farmers WHERE id = :id LIMIT 1")
    suspend fun getFarmerById(id: String): Farmer?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFarmer(farmer: Farmer)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFarmers(farmers: List<Farmer>)

    @Update
    suspend fun updateFarmer(farmer: Farmer)

    @Delete
    suspend fun deleteFarmer(farmer: Farmer)

    @Query("DELETE FROM farmers WHERE id = :id")
    suspend fun deleteFarmerById(id: String)
}

@Dao
interface SeasonDao {
    @Query("SELECT * FROM seasons WHERE userId = :userId ORDER BY year DESC, createdAt DESC")
    fun getSeasons(userId: String): Flow<List<Season>>

    @Query("SELECT * FROM seasons WHERE id = :id LIMIT 1")
    suspend fun getSeasonById(id: String): Season?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeason(season: Season)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeasons(seasons: List<Season>)

    @Update
    suspend fun updateSeason(season: Season)

    @Delete
    suspend fun deleteSeason(season: Season)

    @Query("DELETE FROM seasons WHERE id = :id")
    suspend fun deleteSeasonById(id: String)
}

@Dao
interface CropSaleBillDao {
    @Query("SELECT * FROM crop_sale_bills WHERE userId = :userId ORDER BY date DESC, createdAt DESC")
    fun getBills(userId: String): Flow<List<CropSaleBill>>

    @Query("SELECT * FROM crop_sale_bills WHERE userId = :userId AND seasonId = :seasonId ORDER BY date DESC")
    fun getBillsBySeason(userId: String, seasonId: String): Flow<List<CropSaleBill>>

    @Query("SELECT * FROM crop_sale_bills WHERE userId = :userId AND farmerId = :farmerId ORDER BY date DESC")
    fun getBillsByFarmer(userId: String, farmerId: String): Flow<List<CropSaleBill>>

    @Query("SELECT * FROM crop_sale_bills WHERE id = :id LIMIT 1")
    suspend fun getBillById(id: String): CropSaleBill?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: CropSaleBill)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBills(bills: List<CropSaleBill>)

    @Update
    suspend fun updateBill(bill: CropSaleBill)

    @Delete
    suspend fun deleteBill(bill: CropSaleBill)

    @Query("DELETE FROM crop_sale_bills WHERE id = :id")
    suspend fun deleteBillById(id: String)
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY date DESC, createdAt DESC")
    fun getExpenses(userId: String): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE userId = :userId AND targetType = 'FARMER' AND farmerId = :farmerId ORDER BY date DESC")
    fun getExpensesByFarmer(userId: String, farmerId: String): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE userId = :userId AND targetType = 'ZAMINDAR' ORDER BY date DESC")
    fun getZamindarExpenses(userId: String): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE id = :id LIMIT 1")
    suspend fun getExpenseById(id: String): Expense?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<Expense>)

    @Update
    suspend fun updateExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: String)

    @Query("DELETE FROM expenses WHERE cropSaleBillId = :billId")
    suspend fun deleteExpensesByBillId(billId: String)
}

@Dao
interface FarmerPaymentDao {
    @Query("SELECT * FROM farmer_payments WHERE userId = :userId ORDER BY date DESC, createdAt DESC")
    fun getPayments(userId: String): Flow<List<FarmerPayment>>

    @Query("SELECT * FROM farmer_payments WHERE userId = :userId AND farmerId = :farmerId ORDER BY date DESC")
    fun getPaymentsByFarmer(userId: String, farmerId: String): Flow<List<FarmerPayment>>

    @Query("SELECT * FROM farmer_payments WHERE id = :id LIMIT 1")
    suspend fun getPaymentById(id: String): FarmerPayment?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: FarmerPayment)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayments(payments: List<FarmerPayment>)

    @Update
    suspend fun updatePayment(payment: FarmerPayment)

    @Delete
    suspend fun deletePayment(payment: FarmerPayment)

    @Query("DELETE FROM farmer_payments WHERE id = :id")
    suspend fun deletePaymentById(id: String)
}

@Dao
interface UserAccountDao {
    @Query("SELECT * FROM user_accounts WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserAccount?

    @Query("SELECT * FROM user_accounts WHERE userId = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserAccount?

    @Query("SELECT * FROM user_accounts LIMIT 1")
    suspend fun getLastUser(): UserAccount?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserAccount)

    @Update
    suspend fun updateUser(user: UserAccount)
}
