package upca.example.gamedeals.models

import com.google.firebase.firestore.IgnoreExtraProperties
import org.json.JSONObject

@IgnoreExtraProperties
data class Deal(
    val dealID: String = "",
    val title: String = "",
    val salePrice: String = "",
    val normalPrice: String = "",
    val savings: String = "",
    val thumb: String = ""
) {
    companion object {
        fun fromJson(json: JSONObject): Deal {
            return Deal(
                dealID = json.optString("dealID"),
                title = json.optString("title"),
                salePrice = json.optString("salePrice"),
                normalPrice = json.optString("normalPrice"),
                savings = json.optString("savings"),
                thumb = json.optString("thumb")
            )
        }
    }
}