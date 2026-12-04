package com.livego.app.services.vap

import org.json.JSONArray
import org.json.JSONObject

// Réplica de services/vap/vapFrameParser.ts — parser do config JSON do VAP.
// Web usa canvas p/ rasterizar texto de fusão; Android: o VAP SDK nativo
// resolve a fusão — aqui ficam a resolução de src/headData e o parse JSON.

class VapFrameParser(
    private val config: VapConfig,
    private val headData: Map<String, String> = emptyMap(),
) {
    var srcData: Map<String, VapSrcItem> = emptyMap()
        private set
    private var frames: List<VapFrameData> = emptyList()

    fun init(): VapFrameParser {
        parseSrc()
        frames = config.frame ?: emptyList()
        return this
    }

    /** Resolve os recursos de fusão declarados em `src` com headData. */
    private fun parseSrc() {
        val src = mutableMapOf<String, VapSrcItem>()
        for (item in config.src ?: emptyList()) {
            val tagKey = item.srcTag.removeSurrounding("[", "]")
            val value = headData[item.srcTag] ?: headData[tagKey]
            if (value == null) {
                android.util.Log.w("VapParser", "vap: fusão sem headData: ${item.srcTag}")
                continue
            }
            val resolved = item.copy(
                imgUrl = if (item.srcType == "img") value else item.imgUrl,
                textStr = if (item.srcType == "txt") value else item.textStr,
            )
            src[item.srcId] = resolved
        }
        srcData = src
    }

    fun getFrame(frame: Int): VapFrameData? = frames.find { it.i == frame }
}

/** Parse de VapConfig a partir de JSONObject (vapc.json do pacote). */
fun parseVapConfig(json: JSONObject): VapConfig {
    val infoObj = json.getJSONObject("info")
    fun arr(key: String) = infoObj.getJSONArray(key).let { a ->
        floatArrayOf(a.getDouble(0).toFloat(), a.getDouble(1).toFloat(),
            a.getDouble(2).toFloat(), a.getDouble(3).toFloat())
    }
    val info = VapInfo(
        v = infoObj.optInt("v", 2),
        w = infoObj.getInt("w"), h = infoObj.getInt("h"),
        videoW = infoObj.optInt("videoW", infoObj.getInt("w")),
        videoH = infoObj.optInt("videoH", infoObj.getInt("h")),
        orien = if (infoObj.has("orien")) infoObj.getInt("orien") else null,
        fps = infoObj.getInt("fps"),
        aFrame = arr("aFrame"), rgbFrame = arr("rgbFrame"),
    )
    val srcList = mutableListOf<VapSrcItem>()
    json.optJSONArray("src")?.let { arr ->
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            srcList += VapSrcItem(
                srcId = o.optString("srcId"),
                srcType = o.optString("srcType", "img"),
                srcTag = o.optString("srcTag"),
                w = o.optInt("w"), h = o.optInt("h"),
                color = o.optString("color").ifEmpty { null },
                style = o.optString("style").ifEmpty { null },
                fitType = o.optString("fitType").ifEmpty { null },
                imgUrl = o.optString("imgUrl").ifEmpty { null },
                textStr = o.optString("textStr").ifEmpty { null },
            )
        }
    }
    val frameList = mutableListOf<VapFrameData>()
    json.optJSONArray("frame")?.let { arr ->
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val regions = mutableListOf<VapFrameRegion>()
            o.optJSONArray("obj")?.let { objs ->
                for (j in 0 until objs.length()) {
                    val r = objs.getJSONObject(j)
                    fun farr(k: String): FloatArray {
                        val a = r.getJSONArray(k)
                        return FloatArray(4) { a.getDouble(it).toFloat() }
                    }
                    regions += VapFrameRegion(
                        srcId = r.optString("srcId"),
                        z = r.optInt("z"),
                        frame = farr("frame"), mFrame = farr("mFrame"),
                        mt = if (r.has("mt")) r.getDouble("mt").toFloat() else null,
                    )
                }
            }
            frameList += VapFrameData(o.optInt("i"), regions.ifEmpty { null })
        }
    }
    return VapConfig(info, srcList, frameList)
}
