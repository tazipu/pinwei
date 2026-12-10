package com.cookman.app.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cookman.app.data.model.Dish
import com.cookman.app.ui.common.CategoryTag
import com.cookman.app.ui.common.MessageView
import com.cookman.app.ui.common.SectionHeader

@Composable
fun DetailScreen(
    viewModel: DetailViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val favorite by viewModel.isFavorite.collectAsStateWithLifecycle()
    val ingredientStyle by viewModel.ingredientStyle.collectAsStateWithLifecycle()
    val dish = state.dish

    Box(modifier = modifier.fillMaxSize()) {
        if (dish == null) {
            if (!state.loading) MessageView(title = "菜谱不存在")
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 32.dp),
            ) {
                item { DetailHeader(dish = dish, favorite = favorite, onBack = onBack, onFavorite = viewModel::toggleFavorite) }

                if (dish.description.isNotBlank()) {
                    item {
                        Text(
                            text = dish.description,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 2.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 21.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                item { SectionHeader(title = "原料") }
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            dish.ingredients.forEachIndexed { index, name ->
                                IngredientRow(
                                    name = name,
                                    amount = dish.amounts.getOrNull(index).orEmpty(),
                                    stacked = ingredientStyle ==
                                        com.cookman.app.data.settings.IngredientStyle.STACKED,
                                )
                                if (index != dish.ingredients.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                    )
                                }
                            }
                        }
                    }
                }

                item { SectionHeader(title = "做法") }
                itemsIndexed(dish.steps) { index, step ->
                    StepRow(index = index + 1, text = step)
                }

                if (dish.tips.isNotEmpty()) {
                    item { SectionHeader(title = "小贴士") }
                    items(dish.tips) { tip ->
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            // 用 24dp 的占位盒居中圆点，让贴士文字与步骤文字落在同一条左边界（20+24+12=56dp）
                            Box(
                                modifier = Modifier
                                    .size(width = 24.dp, height = 20.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                )
                            }
                            Text(
                                text = tip,
                                modifier = Modifier.padding(start = 12.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 21.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailHeader(
    dish: Dish,
    favorite: Boolean,
    onBack: () -> Unit,
    onFavorite: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(bottom = 20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            IconButton(onClick = onFavorite) {
                Icon(
                    imageVector = if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (favorite) "取消收藏" else "收藏",
                    tint = if (favorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        Text(
            text = dish.name,
            modifier = Modifier.padding(horizontal = 20.dp),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Row(
            modifier = Modifier.padding(start = 20.dp, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryTag(text = dish.categoryLabel)
            Spacer(Modifier.width(10.dp))
            Text(
                text = buildString {
                    append("难度 ")
                    append(dish.difficultyStars.ifBlank { "—" })
                    if (dish.calories.isNotBlank()) {
                        append("   ")
                        append(dish.calories)
                    }
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
private fun IngredientRow(name: String, amount: String, stacked: Boolean) {
    // 只有用户主动选「名称在上」才改成两行；默认始终两栏，用量再长也在右侧换行，
    // 保证所有行的名称起点、用量右边缘在同一条竖线上
    if (stacked) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 11.dp),
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = amount.ifBlank { "适量" },
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = name,
                modifier = Modifier.weight(0.85f),
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 20.sp,
            )
            Text(
                text = amount.ifBlank { "适量" },
                modifier = Modifier
                    .weight(1.15f)
                    .padding(start = 12.dp, top = 1.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun StepRow(index: Int, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        // 圆与首行文字等高（22dp / 22sp），序号居中对齐第一行文字
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = index.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
        HighlightedStepText(
            text = text,
            modifier = Modifier.padding(start = 12.dp, top = 2.dp),
        )
    }
}

/** 步骤里的数字+单位（20ml、3 分钟、60 度…）加深加粗，扫一眼就能对上用量 */
private val STEP_QUANTITY = Regex(
    """\d+(?:\.\d+)?\s*(?:kg|Kg|KG|g|G|ml|mL|ML|L|cm|mm|克|千克|毫升|升|厘米|毫米|分钟|小时|秒|度|℃|颗|根|片|条|只|个|勺|汤匙|茶匙|瓣|斤|两|把|撮|格)"""
)

@Composable
private fun HighlightedStepText(text: String, modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    val annotated = remember(text, accent) {
        buildAnnotatedString {
            var last = 0
            STEP_QUANTITY.findAll(text).forEach { match ->
                if (match.range.first > last) {
                    append(text.substring(last, match.range.first))
                }
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = accent)) {
                    append(match.value)
                }
                last = match.range.last + 1
            }
            if (last < text.length) append(text.substring(last))
        }
    }
    Text(
        text = annotated,
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium,
        lineHeight = 22.sp,
    )
}