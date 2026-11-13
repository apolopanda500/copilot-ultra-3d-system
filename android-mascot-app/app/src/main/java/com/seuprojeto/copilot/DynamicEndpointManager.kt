package com.seuprojeto.copilot
import android.content.Context
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
object DynamicEndpointManager {
    private const val PREFS = "copilot_cloud_prefs"
    private const val GIST_RAW_URL = "githubusercontent.com"
    fun getUrl(ctx: Context): String = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("url", "koyeb.app")!!
    fun getToken(ctx: Context): String = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("token", "TOKEN_SECRETO_123")!!
    fun syncFromCloud(ctx: Context) {
        OkHttpClient().newCall(Request.Builder().url(GIST_RAW_URL).build()).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string() ?: return
                val json = JSONObject(body)
                ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putString("url", json.optString("hub_url", getUrl(ctx)))
                    .putString("token", json.optString("api_token", getToken(ctx))).apply()
            }
        })
    }
}