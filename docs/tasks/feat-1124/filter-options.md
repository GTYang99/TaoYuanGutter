# Filter Options and Result Style

Provenance: user-provided `/Users/a10362/Desktop/markdown file/TY/ty_feat_1124.md`, read on 2026-11-24. Its nearby `條件篩選頁面_參考.jpg` and `搜尋結果頁面.png` are visual references. The user confirmed that the Markdown controls fields and images guide style. The user's later OQ decisions and correction to `IS_SILT`/`IS_BROKEN` supersede inconsistent lines in the Markdown.

## Administrative districts

`filters[town_code][i]` uses the code; the UI displays the name, in source order.

| Name | Code | Name | Code |
|---|---|---|---|
| 桃園區 | 3201 | 中壢區 | 3202 |
| 大溪區 | 3203 | 楊梅區 | 3204 |
| 蘆竹區 | 3205 | 大園區 | 3206 |
| 龜山區 | 3207 | 八德區 | 3208 |
| 龍潭區 | 3209 | 平鎮區 | 3210 |
| 新屋區 | 3211 | 觀音區 | 3212 |
| 復興區 | 3213 | | |

## Urban planning areas

`filters[urban_planning_code][i]` uses `value`; the UI displays `label`, in source order.

| Value | Label |
|---|---|
| AI | 八德(八德地區)都市計畫 |
| AJ | 八德(大湳地區)都市計畫 |
| AA | 大園(果林地區)都市計畫 |
| AB | 大園都市計畫 |
| AK | 大溪都市計畫 |
| AL | 大溪鎮(埔頂地區)都市計畫 |
| AW | 小烏來風景特定區計畫 |
| AR | 中壢(龍岡地區)都市計畫 |
| AS | 中壢市(過嶺地區)楊梅鎮(高榮地區)新屋鄉(頭洲地區)觀音鄉(富源地區)都市計畫 |
| AQ | 中壢平鎮都市計畫 |
| AX | 巴陵拉拉山計畫 |
| AH | 平鎮(山子頂地區)都市計畫 |
| AY | 石門水庫水源特定區計畫 |
| AM | 石門都市計畫 |
| AT | 林口特定區計畫 |
| AO | 南崁地區都市計畫 |
| BA | 桃園市都市計畫 |
| BB | 桃園航空貨運園區暨客運園區(大園南港地區)特定區計畫 |
| BC | 桃園國際機場園區及附近地區特定區計畫 |
| AU | 高速公路中壢及內壢交流道附近特定區計畫 |
| AZ | 高速鐵路桃園車站特定區計畫 |
| AN | 復興都市計畫 |
| AC | 新屋都市計畫 |
| AV | 楊梅都市計畫 |
| AD | 楊梅鎮(富岡、豐野地區)都市計畫 |
| BD | 龍壽、迴龍地區都市計畫 |
| AP | 龍潭都市計畫 |
| BE | 龜山都市計畫 |
| BF | 縱貫公路桃園內壢間都市計畫 |
| BG | 蘆竹鄉(大竹地區)都市計畫 |
| AE | 觀音(草漯地區)都市計畫 |
| AF | 觀音(新坡地區)都市計畫 |
| AG | 觀音都市計畫 |
| ZZ | 非都市計畫區 |

## Other option mappings

| Query key | UI labels and values | Selection |
|---|---|---|
| `SPI_STATE` | 已完成 1; 待修正 2; 待匯入側溝座標 3; 待繪製 4 | Multiple |
| `SPI_TYP` | U型溝（明溝） 1; U型溝（加蓋） 2; L型溝與暗溝渠併用 3; 其他 4 | Multiple |
| `MAT_TYP` | 混凝土 1; 卵礫石 2; 紅磚 3 | Multiple |
| `IS_SILT` | 淤積程度：無 0; 輕度 1; 嚴重 2 | Single; `filters[IS_SILT][0]`; latest user correction |
| `IS_BROKEN` | 溝體結構受損：否 0; 是 1 | Single; `filters[IS_BROKEN][0]`; latest user correction |
| `IS_HANGING` | 附掛或過路管線：無 0; 有 1 | Single |

## Style decisions available to review

- Conditions heading `條件篩選` and results heading `搜尋結果` use larger bold type; both sections have tap-to-collapse headers.
- Search button uses theme-colored fill/white text; Clear uses white fill, dark border and dark text.
- Results show count and columns `側溝編號｜側溝狀態｜操作`; status is a rounded outline chip with matching border/text color.
- Status colors from Markdown: 已完成 black; 待修正 `#FF58E0`; 待匯入側溝座標 `#FFC300`; 待繪製 `#562ECB`.
- Main-map active-filter count badge uses red fill and white text, as the user specified. Exact spacing and component geometry follow the supplied reference images rather than adding new fields.
