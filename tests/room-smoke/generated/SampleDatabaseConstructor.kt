package androidx.room3.integration.multiplatformtestapp.test

import androidx.room3.RoomDatabaseConstructor

public actual object SampleDatabaseConstructor : RoomDatabaseConstructor<SampleDatabase> {
  actual override fun initialize(): SampleDatabase = androidx.room3.integration.multiplatformtestapp.test.SampleDatabase_Impl()
}
