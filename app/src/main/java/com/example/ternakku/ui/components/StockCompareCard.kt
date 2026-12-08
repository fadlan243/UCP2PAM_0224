package com.example.ternakku.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.ui.theme.Amber
import com.example.ternakku.ui.theme.Blue
import com.example.ternakku.ui.theme.Green
import com.example.ternakku.ui.theme.Red
import com.example.ternakku.ui.theme.Slate
import com.example.ternakku.ui.theme.TextSub
import com.example.ternakku.ui.theme.neuInset
import com.example.ternakku.ui.theme.neuRaised

@Composable
fun StockCompareCard(data: Map<String, Int>, modifier: Modifier = Modifier) {
    val max = (data.values.maxOrNull() ?: 1).coerceAtLeast(1)
    val colors = listOf(Green, Amber, Blue, Red, TextSub)

    Column(
        modifier
            .fillMaxWidth()
            .neuRaised(radius = 22.dp, offset = 6.dp, blur = 12.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Perbandingan Stok", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text("ekor tersedia", fontSize = 12.sp, color = TextSub)
        }
        if (data.isEmpty()) {
            Text("Belum ada hewan tersedia.", fontSize = 13.sp, color = TextSub)
        }
        data.entries.forEachIndexed { i, (jenis, jumlah) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    jenis, Modifier.width(64.dp), fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Box(
                    Modifier.weight(1f).height(14.dp).neuInset(radius = 8.dp, fill = Slate)
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(jumlah / max.toFloat())
                            .padding(2.dp)
                            .background(colors[i % colors.size], RoundedCornerShape(6.dp))
                    )
                }
                Text(
                    "$jumlah", Modifier.width(26.dp), fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End
                )
            }
        }
    }
}