package com.yadea.screenhelper.v2.data

import android.content.Context
import com.yadea.screenhelper.v2.model.AppThemeKey
import com.yadea.screenhelper.v2.model.FillMode
import com.yadea.screenhelper.v2.model.SupportedModels
import com.yadea.screenhelper.v2.model.VehicleModel
import com.yadea.screenhelper.v2.model.WallpaperRecord
import org.json.JSONArray
import org.json.JSONObject

class PrefsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("yadea_v2_prefs", Context.MODE_PRIVATE)

    fun loadTheme(): AppThemeKey {
        val name = prefs.getString("theme_key", AppThemeKey.TITANIUM.name) ?: AppThemeKey.TITANIUM.name
        return runCatching { AppThemeKey.valueOf(name) }.getOrDefault(AppThemeKey.TITANIUM)
    }

    fun saveTheme(theme: AppThemeKey) {
        prefs.edit().putString("theme_key", theme.name).apply()
    }

    fun loadModel(): VehicleModel {
        val id = prefs.getString("selected_model_id", "yd5") ?: "yd5"
        return SupportedModels.byId(id)
    }

    fun saveModelId(modelId: String) {
        prefs.edit().putString("selected_model_id", modelId).apply()
    }

    fun loadCustomIp(model: VehicleModel): String {
        return prefs.getString("ip_${model.id}", null)?.takeIf { it.isNotBlank() } ?: model.defaultIp
    }

    fun saveCustomIp(modelId: String, ip: String) {
        prefs.edit().putString("ip_$modelId", ip.trim()).apply()
    }

    fun loadFillMode(): FillMode {
        val raw = prefs.getString("fill_mode", FillMode.CROP.name) ?: FillMode.CROP.name
        return runCatching { FillMode.valueOf(raw) }.getOrDefault(FillMode.CROP)
    }

    fun saveFillMode(mode: FillMode) {
        prefs.edit().putString("fill_mode", mode.name).apply()
    }

    fun loadRotation(): Int = prefs.getInt("rotation_deg", 0)
    fun saveRotation(deg: Int) = prefs.edit().putInt("rotation_deg", deg).apply()

    fun loadPocketMode(): Boolean = prefs.getBoolean("pocket_mode", true)
    fun savePocketMode(enabled: Boolean) = prefs.edit().putBoolean("pocket_mode", enabled).apply()

    fun loadWallpaperHistory(): List<WallpaperRecord> {
        val raw = prefs.getString("wallpaper_history_json", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        WallpaperRecord(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            filePath = obj.getString("filePath"),
                            tierName = obj.optString("tierName", "5寸 800×480"),
                            timestamp = obj.optLong("timestamp", 0L),
                            pinned = obj.optBoolean("pinned", false)
                        )
                    )
                }
            }.sortedByDescending { it.pinned }
        }.getOrDefault(emptyList())
    }

    fun saveWallpaperHistory(items: List<WallpaperRecord>) {
        val sorted = items.sortedWith(compareByDescending<WallpaperRecord> { it.pinned }.thenByDescending { it.timestamp }).take(12)
        val arr = JSONArray()
        sorted.forEach { rec ->
            arr.put(
                JSONObject().apply {
                    put("id", rec.id)
                    put("title", rec.title)
                    put("filePath", rec.filePath)
                    put("tierName", rec.tierName)
                    put("timestamp", rec.timestamp)
                    put("pinned", rec.pinned)
                }
            )
        }
        prefs.edit().putString("wallpaper_history_json", arr.toString()).apply()
    }
}
