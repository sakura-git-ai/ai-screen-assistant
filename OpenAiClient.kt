package com.example.aiscreenassistant

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object OpenAiClient {
    fun ask(apiKey:String, question:String):String {
        var c:HttpURLConnection?=null
        return try {
            val content=JSONArray().put(JSONObject().put("type","input_text").put("text","Поясни українською це запитання та допоможи визначити відповідь: $question"))
            val input=JSONArray().put(JSONObject().put("role","user").put("content",content))
            val body=JSONObject().put("model","gpt-4.1-mini").put("input",input)
            c=URL("https://api.openai.com/v1/responses").openConnection() as HttpURLConnection
            c.requestMethod="POST"; c.connectTimeout=20000; c.readTimeout=30000; c.doOutput=true
            c.setRequestProperty("Authorization","Bearer $apiKey"); c.setRequestProperty("Content-Type","application/json")
            c.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code=c.responseCode
            val stream=if(code in 200..299)c.inputStream else c.errorStream
            val raw=stream.bufferedReader().use{it.readText()}
            val json=JSONObject(raw)
            if(code !in 200..299) "Помилка API: "+(json.optJSONObject("error")?.optString("message")?:raw.take(250))
            else {
                val out=json.optJSONArray("output") ?: return "Порожня відповідь API"
                val texts=mutableListOf<String>()
                for(i in 0 until out.length()) {
                    val parts=out.optJSONObject(i)?.optJSONArray("content")?:continue
                    for(j in 0 until parts.length()) { val p=parts.optJSONObject(j)?:continue; if(p.optString("type")=="output_text") texts.add(p.optString("text")) }
                }
                texts.joinToString("\n").ifBlank{"ШІ не повернув текст."}
            }
        } catch(e:Exception) { "Помилка з’єднання: ${e.message}" } finally { c?.disconnect() }
    }
}
