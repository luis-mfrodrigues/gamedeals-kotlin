package upca.example.gamedeals.data

import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONArray
import upca.example.gamedeals.models.Deal
import java.io.IOException
import java.util.concurrent.TimeUnit

class DealsApi {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "GameDealsApp/1.0")
                .build()
            chain.proceed(request)
        }
        .build()

    fun getDeals(
        onSuccess: (List<Deal>) -> Unit,
        onError: (String) -> Unit
    ) {
        val request = Request.Builder()
            .url("https://www.cheapshark.com/api/1.0/deals?storeID=1&upperPrice=15")
            .build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                android.util.Log.e("DealsApi", "Falha: ${e::class.simpleName} - ${e.message}")
                onError("Sem ligação à internet ou servidor indisponível")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (!it.isSuccessful) {
                        onError("Erro do servidor: ${it.code}")
                        return
                    }

                    val body = it.body?.string()
                    if (body.isNullOrEmpty()) {
                        onError("Resposta vazia do servidor")
                        return
                    }

                    try {
                        val jsonArray = JSONArray(body)
                        val deals = mutableListOf<Deal>()
                        for (i in 0 until jsonArray.length()) {
                            deals.add(Deal.fromJson(jsonArray.getJSONObject(i)))
                        }
                        onSuccess(deals)
                    } catch (e: Exception) {
                        onError("Erro ao processar os dados")
                    }
                }
            }
        })
    }
}