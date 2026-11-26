package com.example.taoyuangutter.map

data class GutterSearchOption(
    val code: String,
    val label: String
)

/** The reviewed option order, labels, codes and result-chip colors for feat-1124. */
object GutterSearchOptions {
    val states = listOf(
        GutterSearchOption("1", "已完成"),
        GutterSearchOption("2", "待修正"),
        GutterSearchOption("3", "待匯入側溝座標"),
        GutterSearchOption("4", "待繪製")
    )

    val types = listOf(
        GutterSearchOption("1", "U型溝（明溝）"),
        GutterSearchOption("2", "U型溝（加蓋）"),
        GutterSearchOption("3", "L型溝與暗溝渠併用"),
        GutterSearchOption("4", "其他")
    )

    val districts = listOf(
        GutterSearchOption("3201", "桃園區"),
        GutterSearchOption("3202", "中壢區"),
        GutterSearchOption("3203", "大溪區"),
        GutterSearchOption("3204", "楊梅區"),
        GutterSearchOption("3205", "蘆竹區"),
        GutterSearchOption("3206", "大園區"),
        GutterSearchOption("3207", "龜山區"),
        GutterSearchOption("3208", "八德區"),
        GutterSearchOption("3209", "龍潭區"),
        GutterSearchOption("3210", "平鎮區"),
        GutterSearchOption("3211", "新屋區"),
        GutterSearchOption("3212", "觀音區"),
        GutterSearchOption("3213", "復興區")
    )

    fun districtCodesForNames(names: Set<String>): List<String> =
        districts.filter { it.label in names }.map { it.code }

    fun districtNamesForCodes(codes: Collection<String>): Set<String> =
        districts.filter { it.code in codes }.mapTo(linkedSetOf()) { it.label }

    val urbanPlanningAreas = listOf(
        GutterSearchOption("AI", "八德(八德地區)都市計畫"),
        GutterSearchOption("AJ", "八德(大湳地區)都市計畫"),
        GutterSearchOption("AA", "大園(果林地區)都市計畫"),
        GutterSearchOption("AB", "大園都市計畫"),
        GutterSearchOption("AK", "大溪都市計畫"),
        GutterSearchOption("AL", "大溪鎮(埔頂地區)都市計畫"),
        GutterSearchOption("AW", "小烏來風景特定區計畫"),
        GutterSearchOption("AR", "中壢(龍岡地區)都市計畫"),
        GutterSearchOption("AS", "中壢市(過嶺地區)楊梅鎮(高榮地區)新屋鄉(頭洲地區)觀音鄉(富源地區)都市計畫"),
        GutterSearchOption("AQ", "中壢平鎮都市計畫"),
        GutterSearchOption("AX", "巴陵拉拉山計畫"),
        GutterSearchOption("AH", "平鎮(山子頂地區)都市計畫"),
        GutterSearchOption("AY", "石門水庫水源特定區計畫"),
        GutterSearchOption("AM", "石門都市計畫"),
        GutterSearchOption("AT", "林口特定區計畫"),
        GutterSearchOption("AO", "南崁地區都市計畫"),
        GutterSearchOption("BA", "桃園市都市計畫"),
        GutterSearchOption("BB", "桃園航空貨運園區暨客運園區(大園南港地區)特定區計畫"),
        GutterSearchOption("BC", "桃園國際機場園區及附近地區特定區計畫"),
        GutterSearchOption("AU", "高速公路中壢及內壢交流道附近特定區計畫"),
        GutterSearchOption("AZ", "高速鐵路桃園車站特定區計畫"),
        GutterSearchOption("AN", "復興都市計畫"),
        GutterSearchOption("AC", "新屋都市計畫"),
        GutterSearchOption("AV", "楊梅都市計畫"),
        GutterSearchOption("AD", "楊梅鎮(富岡、豐野地區)都市計畫"),
        GutterSearchOption("BD", "龍壽、迴龍地區都市計畫"),
        GutterSearchOption("AP", "龍潭都市計畫"),
        GutterSearchOption("BE", "龜山都市計畫"),
        GutterSearchOption("BF", "縱貫公路桃園內壢間都市計畫"),
        GutterSearchOption("BG", "蘆竹鄉(大竹地區)都市計畫"),
        GutterSearchOption("AE", "觀音(草漯地區)都市計畫"),
        GutterSearchOption("AF", "觀音(新坡地區)都市計畫"),
        GutterSearchOption("AG", "觀音都市計畫"),
        GutterSearchOption("ZZ", "非都市計畫區")
    )

    val materials = listOf(
        GutterSearchOption("1", "混凝土"),
        GutterSearchOption("2", "卵礫石"),
        GutterSearchOption("3", "紅磚")
    )

    val silt = listOf(
        GutterSearchOption("0", "無"),
        GutterSearchOption("1", "輕度"),
        GutterSearchOption("2", "嚴重")
    )

    val isBroken = listOf(
        GutterSearchOption("0", "否"),
        GutterSearchOption("1", "是")
    )

    val hanging = listOf(
        GutterSearchOption("0", "無"),
        GutterSearchOption("1", "有")
    )

    fun stateLabel(state: Int?): String =
        states.firstOrNull { it.code.toIntOrNull() == state }?.label ?: "狀態不明"

    fun summary(codes: List<String>, options: List<GutterSearchOption>): String {
        val labels = codes.distinct().mapNotNull { code ->
            options.firstOrNull { it.code == code }?.label
        }
        return when {
            labels.isEmpty() -> "不限"
            labels.size <= 2 -> labels.joinToString("、")
            else -> "${labels.take(2).joinToString("、")} +${labels.size - 2}"
        }
    }
}
