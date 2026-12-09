package com.cookman.app.ui.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cookman.app.ui.common.DishCard
import com.cookman.app.ui.common.MessageView
import kotlinx.coroutines.launch

@Composable
fun CategoryScreen(
    viewModel: CategoryViewModel,
    onOpenDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "分类",
            modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 4.dp),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        if (state.categories.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize()) {
                MessageView(title = "正在加载菜谱…")
            }
            return@Column
        }

        val pagerState = rememberPagerState(initialPage = viewModel.startIndex()) {
            state.categories.size
        }
        val scope = rememberCoroutineScope()
        val chipListState = rememberLazyListState()

        // 翻页 → 加载当前页与相邻页的数据 + 顶部标签自动滑到可见
        LaunchedEffect(pagerState.currentPage) {
            val page = pagerState.currentPage
            viewModel.onPageShown(page)
            viewModel.onPageShown(page - 1)
            viewModel.onPageShown(page + 1)
            chipListState.animateScrollToItem(page)
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            state = chipListState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(state.categories.size) { index ->
                val category = state.categories[index]
                val selected = index == pagerState.currentPage
                FilterChip(
                    selected = selected,
                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                    label = { Text("${category.label} ${category.count}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            // 页与页之间留一条缝，左右滑动的手感更明确
            pageSpacing = 12.dp,
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) { page ->
            val category = state.categories[page]
            val dishes = state.dishesByLabel[category.label]

            when {
                dishes == null -> Box(modifier = Modifier.fillMaxSize()) {
                    MessageView(title = "加载中…")
                }

                dishes.isEmpty() -> Box(modifier = Modifier.fillMaxSize()) {
                    MessageView(title = "这个分类还没有菜谱")
                }

                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(dishes, key = { it.id }) { dish ->
                        DishCard(dish = dish, onClick = { onOpenDetail(dish.id) })
                    }
                }
            }
        }
    }
}