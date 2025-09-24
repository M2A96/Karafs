package ir.miare.androidcodechallenge.core.data.local.file

import android.content.Context
import com.squareup.anvil.annotations.ContributesBinding
import ir.miare.androidcodechallenge.core.di.scope.AppScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

interface FileDataProvider {
    suspend fun readJsonFile(fileName: String): Result<String>
}

@ContributesBinding(AppScope::class)
class FileDataProviderImpl @Inject constructor(
    private val context: Context
): FileDataProvider {
    override suspend fun readJsonFile(fileName: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val jsonFileName = if (fileName.endsWith(".json")) fileName else "$fileName.json"
            val content = context.assets.open(jsonFileName).bufferedReader().use { it.readText() }
            Result.success(content)
        } catch (e: IOException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
