package com.navvis.takehome.presentation.screens

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navvis.takehome.R
import com.navvis.takehome.domain.model.DataReadingModel
import com.navvis.takehome.presentation.model.UiContentModel
import com.navvis.takehome.presentation.model.UiErrorsModel
import com.navvis.takehome.presentation.model.UserAction
import com.navvis.takehome.presentation.viewmodel.MainScreenViewModel

//region Compose previews
@Preview
@Composable
fun ListWithSections() {
    ScreenContent(
        model = UiContentModel(
            listOf(
                DataReadingModel.Section.SECTION_1 to listOf(
                    DataReadingModel.ItemAndValue(
                        id = 0,
                        item = DataReadingModel.SectionItem.ITEM_4,
                        value = 1,
                        show = false
                    ),
                    DataReadingModel.ItemAndValue(
                        id = 1,
                        item = DataReadingModel.SectionItem.ITEM_4,
                        value = 3,
                        show = true
                    ),
                    DataReadingModel.ItemAndValue(
                        id = 2,
                        item = DataReadingModel.SectionItem.ITEM_4,
                        value = null,
                        show = true
                    )
                ),
                DataReadingModel.Section.SECTION_2 to listOf(
                    DataReadingModel.ItemAndValue(
                        id = 3,
                        item = DataReadingModel.SectionItem.ITEM_1,
                        value = 59,
                        show = true
                    ),
                    DataReadingModel.ItemAndValue(
                        id = 4,
                        item = DataReadingModel.SectionItem.ITEM_2,
                        value = 45,
                        show = true
                    )
                ),
            )
        ),
        errorModel = null,
        isRefreshing = false,
        onUserAction = {}
    )
}

@Preview
@Composable
fun ListWithSectionAndError() {
    ScreenContent(
        model = UiContentModel(
            listOf(
                DataReadingModel.Section.SECTION_1 to listOf(
                    DataReadingModel.ItemAndValue(
                        id = 0,
                        item = DataReadingModel.SectionItem.ITEM_4,
                        value = 1,
                        show = false
                    ),
                    DataReadingModel.ItemAndValue(
                        id = 1,
                        item = DataReadingModel.SectionItem.ITEM_4,
                        value = 3,
                        show = true
                    ),
                    DataReadingModel.ItemAndValue(
                        id = 2,
                        item = DataReadingModel.SectionItem.ITEM_4,
                        value = null,
                        show = true
                    )
                )
            )
        ),
        errorModel = UiErrorsModel("Some error message"),
        isRefreshing = false,
        onUserAction = {}
    )
}

@Preview
@Composable
fun EmptyStateRefreshing() {
    ScreenContent(
        model = UiContentModel(emptyList()),
        errorModel = null,
        isRefreshing = true,
        onUserAction = {}
    )
}

@Preview
@Composable
fun EmptyStateWithError() {
    ScreenContent(
        model = UiContentModel(emptyList()),
        errorModel = UiErrorsModel("Some error message"),
        isRefreshing = false,
        onUserAction = {}
    )
}
//endregion

@Composable
fun MainScreen(viewModel: MainScreenViewModel = hiltViewModel()) {
    val viewState by viewModel.uiContent.collectAsStateWithLifecycle()
    val refreshState by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val errorState by viewModel.uiErrorState.collectAsStateWithLifecycle(null)

    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Lets stream some streams.") },
            navigationIcon = {
                IconButton(onClick = { backDispatcher?.onBackPressed() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate back"
                    )
                }
            }
        )

        ScreenContent(
            model = viewState,
            errorModel = errorState,
            isRefreshing = refreshState,
            onUserAction = viewModel::onUserAction,
        )
    }

    // Having it in 'init' block of viewModel makes tests trickier and overall looks like a crutch
    LaunchedEffect(Unit) {
        viewModel.onUserAction(UserAction.Refresh)
    }
}

@Composable
fun ScreenContent(
    model: UiContentModel,
    errorModel: UiErrorsModel?,
    isRefreshing: Boolean,
    onUserAction: (UserAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackHostState = remember { SnackbarHostState() }

    LaunchedEffect(errorModel) {
        errorModel?.errorMessage?.let { text ->
            snackHostState.showSnackbar(text, null, true, SnackbarDuration.Short)
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { onUserAction(UserAction.Refresh) },
        modifier = modifier
            .fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize()
        ) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                model.items.forEach { (section, items) ->
                    stickyHeader {
                        Text(
                            text = stringResource(
                                R.string.list_section_name,
                                section.number
                            ),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    items(
                        count = items.size,
                        key = { num -> items[num].id }
                    ) { num ->
                        val item = items[num].item
                        val value = items[num].value
                        val showValue = items[num].show

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.list_section_item_name, item.number),
                                style = MaterialTheme.typography.titleMedium
                            )

                            if (showValue) {
                                val valueText = value?.let {
                                    stringResource(R.string.list_section_item_value, it)
                                } ?: stringResource(R.string.list_section_item_value_err)

                                Text(
                                    text = valueText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Spacer(Modifier.size(4.dp))
                        }
                    }
                }
            }

            SnackbarHost(
                hostState = snackHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }
    }
}
