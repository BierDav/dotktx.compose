package quay.api.generated.models

import kotlinx.serialization.json.JsonObject

class SyncOperationDTO(val id: String, val op: Op, val opId: String, val table: String, val data: JsonObject?) { enum class Op { PUT } }
class UploadSyncInputBody(val operations: List<SyncOperationDTO>)
class PutProfileSettingsInputBody(val enabled: Boolean)
