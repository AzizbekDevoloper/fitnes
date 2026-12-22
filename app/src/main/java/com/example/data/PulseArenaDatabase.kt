package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "members")
data class MemberEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val gender: String,
    val plan: String,
    val price: Long,
    val startDate: String,
    val expiryDate: String,
    val isPendingPayment: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "receipts")
data class ReceiptEntity(
    @PrimaryKey(autoGenerate = true) val rowId: Long = 0,
    val checkId: String,
    val memberId: String,
    val memberName: String,
    val method: String,
    val amount: Long,
    val timestampLabel: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface MemberDao {
    @Query("SELECT * FROM members ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<MemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(member: MemberEntity)

    @Update
    suspend fun update(member: MemberEntity)

    @Query("DELETE FROM members WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT MAX(CAST(SUBSTR(id, 4) AS INTEGER)) FROM members WHERE id LIKE 'PA-%'")
    suspend fun getMaxMemberNumber(): Int?
}

@Dao
interface ReceiptDao {
    @Query("SELECT * FROM receipts ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ReceiptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(receipt: ReceiptEntity)
}

@Database(
    entities = [MemberEntity::class, ReceiptEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PulseArenaDatabase : RoomDatabase() {
    abstract fun memberDao(): MemberDao
    abstract fun receiptDao(): ReceiptDao

    companion object {
        @Volatile
        private var INSTANCE: PulseArenaDatabase? = null

        fun getInstance(context: Context): PulseArenaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PulseArenaDatabase::class.java,
                    "pulse_arena.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
