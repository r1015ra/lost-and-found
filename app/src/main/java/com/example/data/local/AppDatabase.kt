package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.Claim
import com.example.data.model.LostItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [LostItem::class, Claim::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun campusDao(): CampusDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "campus_found_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDb(database.campusDao())
                }
            }
        }

        suspend fun populateDb(dao: CampusDao) {
            // Seed Lost and Found Items
            val items = listOf(
                LostItem(
                    title = "Leather Bi-fold Wallet",
                    description = "A classic navy blue leather wallet. High-quality stitching with worn edges and a dedicated coin pocket.",
                    category = "Accessories / Wallet",
                    location = "Main Library, 2nd Floor",
                    dateString = "2 hours ago",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBnobYrSu3cgzw2RNiIk-BJT07Eclmv0JjNhJQonOTlmMKneeYaRZBIGVEDDDQ0fhQi5HBY3NKs6L_4rPChdnXtGvxTNN1YeidZnnXKaKHzXA0MRASyZv3JBnY9-Dh7gQEbpYx3k1BNYUcz_uIo_WIg10e1l7jDTqO2l8kMEmEJ0XZmCS8TGG7x5LLwzWfU3KCp07zZLsPi8ihlw46QsoEQektpj581J1iT0_RMD-GBjcHAuPaQDAfpGvkZLAYud60klPulo7t1YG4",
                    status = "FOUND",
                    claimStatus = "Claimed",
                    timestamp = System.currentTimeMillis() - 2 * 60 * 60 * 1000
                ),
                LostItem(
                    title = "Silver Honda Keys",
                    description = "Set of car keys with a distinctive blue lanyard laying on a walkway. Features a smart key fob with round lock/unlock buttons.",
                    category = "Personal Effects / Keys",
                    location = "North Gate Parking",
                    dateString = "5 hours ago",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCBTLZzzTaFAq5wne_YTkE53J2BQ0F4W3MLby1ZXDA_xr60jfCc0sUGPdaWT9Jd96AzMu505qXcMOY1rT7sncXaeX4KKqQUaKI1Nhm4wSjdbqDcaa1rha5PzD4clGADIXp-XQqMyDJ5Dt2-etmQUmCP0qVmHQSHUxuReSSAMCAOVX9UNlceyjquuqSAF-OArTQXkrgEIKKdovcKcNRaOqHHfAQCxazAseGhj08B_V-x9vR4_kxzfny8pxq-PhvECoRYoijUH5DYEqc",
                    status = "LOST",
                    claimStatus = "Pending",
                    timestamp = System.currentTimeMillis() - 5 * 60 * 60 * 1000
                ),
                LostItem(
                    title = "MacBook Air M2",
                    description = "Sleek, modern silver laptop sitting in a protective grey sleeve. Contains coursework labels on the back and minor scratch on bottom left.",
                    category = "Electronics / Laptop",
                    location = "Student Union Lounge",
                    dateString = "Just now",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBshfvI5QwrXViAj9MQOopNIMPs67i3FpJQMAjT6Bu9L_sZIqrTOAySdj3FL_7zP5FrXGtxbTNrg0ZIMVpEDQ59UgnNH8kg9goMRrJxda1I-a1tsM9P4xiNXhV527fQ7Q0wvikV8K2H16DKIaNOlSp09L2-TuUxt9ZVErIl82rBbOb2XFpRzgfQ6U6yxPWxYtH2GzVmKXFOHwjeoGg6YUBigPW7GiRiDUz-rzlzAcIFWyUJ0hw-p8GlmcqYRKSMLO1JtSSzfGkXgmg",
                    status = "FOUND",
                    claimStatus = "Available",
                    timestamp = System.currentTimeMillis()
                ),
                LostItem(
                    title = "Ray-Ban Wayfarers",
                    description = "Stylish black designer sunglasses with polarization. Left arm contains the brand stamp, sitting on a white marble cafe table.",
                    category = "Accessories / Eyewear",
                    location = "Coffee House Patio",
                    dateString = "Yesterday",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAeh_JB2mBxH6r8pWYjyTm5fVUqBpA6OdJJGUj-8BnMroIxVJsYNEpuRS8KgkW3bLaOlsNLEIqO95Xg3KwI9l7AGGSvwhSizTNhQwnpH6dvUxGL2Gmd9hjLdi25Bf-aIwM7UkMRdwbwaupAYzFlKqZ0hjI4RvmptSmHfFPHFLmWbt1gsOf5XqU-xx-03SZ3jUTyX4SO21W_RkODrGHsx6fE2WGVJZ6xxR9GIqGwE3Y_n2iRE8IWfUwmSX7wZ1VTDbJA8eUoARQCiOQ",
                    status = "FOUND",
                    claimStatus = "Resolved",
                    timestamp = System.currentTimeMillis() - 24 * 60 * 60 * 1000
                ),
                LostItem(
                    title = "AirPods Pro Gen 2",
                    description = "A small white charging case containing both left and right earbuds. Has a small engraving or scratch on the front lid.",
                    category = "Electronics / Audio",
                    location = "Science Bldg, Room 402",
                    dateString = "1 day ago",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBNGy9pyXfg_kktvYNKjTzfAy3vI-z7hCeU2M4QOBpHncOYzAKb38kAnJn8qc6eO8q5c8e8xNsa5DShlQUveR4spRi54sbys0_F40Tpyj1IbwsNXqv3eoq4kQyMewMg3LD5F-ykSxbUsCx5ePi2LExBBjRTP5ekAxpexuyiZggYUbnrGdodLnEdmjFSMjA2gEuKokKaK4K_rY88Nug84--BvhqP0H2TahXj_gqEcSJG9FAWRozhV-1RyovP4KiQ6OTQppZ4pC3-k80",
                    status = "LOST",
                    claimStatus = "Available",
                    timestamp = System.currentTimeMillis() - 28 * 60 * 60 * 1000
                ),
                LostItem(
                    title = "Black Golf Umbrella",
                    description = "A large black golf umbrella standing in an umbrella rack next to a rainy glass door. Features a curved wooden handle.",
                    category = "Other / Personal",
                    location = "Humanities Entrance",
                    dateString = "3 days ago",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCbY7ksNH7rOL9kTW2x-7zQvbdJ4qt9d2epbD50NaLrmZKhSajlRnAePcfXs5ZFG4eM_0XMnW8pWlWCasonF3lR1jnDnNTxy6ujlHeXwsBp1BdabYkhGPBTH2-0AMSzO0vTcsb97Bntd0ipar6-9GDG8PG_HAOeAXX8owZtJ_f6CO0dDor9BjdT-Cjrz2S3o0Yz7OxlXUKOXERu7mMuSaFcfVGtqWL-Iq4cfBALl_asHadndZ9yc2JM6SeYqktfteATBfd1k4WuaBs",
                    status = "FOUND",
                    claimStatus = "Available",
                    timestamp = System.currentTimeMillis() - 3 * 24 * 60 * 60 * 1000
                )
            )

            // Seed Initial Claims
            val claims = listOf(
                Claim(
                    claimId = "CLM-2024-0812",
                    itemName = "MacBook Pro 14\"",
                    itemDetails = "Silver, Space Gray Sleeve. Left corner contains a scratch, user login name matches 'Jordan'.",
                    claimantName = "Jordan Lee",
                    dateSubmitted = "Oct 24, 2024",
                    status = "Pending",
                    location = "Science Bldg - Rm 302",
                    valueType = "High Value",
                    timestamp = System.currentTimeMillis() - 100000
                ),
                Claim(
                    claimId = "CLM-2024-0809",
                    itemName = "HydroFlask Water Bottle",
                    itemDetails = "Blue water bottle, 32oz, containing NASA and National Parks stickers. Name engraved faintly on bottom.",
                    claimantName = "Taylor Smith",
                    dateSubmitted = "Oct 23, 2024",
                    status = "Approved",
                    location = "Main Library - 2nd Floor",
                    valueType = "Standard",
                    timestamp = System.currentTimeMillis() - 200000
                ),
                Claim(
                    claimId = "CLM-2024-0795",
                    itemName = "Library Books (3)",
                    itemDetails = "Calculus textbook, Organic Chemistry, and a notebook with leather cover.",
                    claimantName = "Sam Chen",
                    dateSubmitted = "Oct 21, 2024",
                    status = "Rejected",
                    location = "Main Library Desk",
                    valueType = "Standard",
                    timestamp = System.currentTimeMillis() - 300000
                )
            )

            // Insert records
            for (item in items) {
                dao.insertItem(item)
            }
            for (claim in claims) {
                dao.insertClaim(claim)
            }
        }
    }
}
