package ir.miare.androidcodechallenge.core.tooling.extension.local

import ir.miare.androidcodechallenge.core.data.local.file.FileDataProvider
import kotlinx.serialization.json.Json

// Extension functions using Kotlinx Serialization
suspend inline fun <reified T> FileDataProvider.readJsonAsKotlinx(
    fileName: String,
    json: Json
): Result<T> {
    return readJsonFile(fileName).mapCatching { jsonString ->
        json.decodeFromString<T>(jsonString)
    }
}