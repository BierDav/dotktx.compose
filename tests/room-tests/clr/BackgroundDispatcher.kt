package androidx.room3.integration.multiplatformtestapp

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

actual val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
