package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.data.model.CropSaleBill
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseTargetType
import com.example.data.model.Farmer
import com.example.data.model.FarmerPayment
import com.example.data.model.Season
import com.example.data.model.UserAccount

class Converters {
    @TypeConverter
    fun fromTargetType(type: ExpenseTargetType): String = type.name

    @TypeConverter
    fun toTargetType(value: String): ExpenseTargetType = try {
        ExpenseTargetType.valueOf(value)
    } catch (e: Exception) {
        ExpenseTargetType.FARMER
    }

    @TypeConverter
    fun fromCategory(cat: ExpenseCategory): String = cat.name

    @TypeConverter
    fun toCategory(value: String): ExpenseCategory = try {
        ExpenseCategory.valueOf(value)
    } catch (e: Exception) {
        ExpenseCategory.OTHER
    }
}

@Database(
    entities = [
        Farmer::class,
        Season::class,
        CropSaleBill::class,
        Expense::class,
        FarmerPayment::class,
        UserAccount::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun farmerDao(): FarmerDao
    abstract fun seasonDao(): SeasonDao
    abstract fun cropSaleBillDao(): CropSaleBillDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun farmerPaymentDao(): FarmerPaymentDao
    abstract fun userAccountDao(): UserAccountDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "zamindar_khata.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
