package com.navvis.takehome.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import com.navvis.takehome.presentation.model.UiErrorsModel
import com.navvis.takehome.presentation.model.UiStateModel
import com.navvis.takehome.presentation.model.UserAction
import com.navvis.takehome.presentation.viewmodel.MainScreenViewModel

//region Compose previews
@Preview
@Composable
fun ListWithSections() {
    ScreenContent(
        model = UiStateModel(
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
        onUserAction = {}
    )
}

@Preview
@Composable
fun ListWithSectionAndError() {
    ScreenContent(
        model = UiStateModel(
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
        onUserAction = {}
    )
}

@Preview
@Composable
fun EmptyState() {
    ScreenContent(
        model = UiStateModel(emptyList()),
        errorModel = null,
        onUserAction = {}
    )
}

@Preview
@Composable
fun EmptyStateWithError() {
    ScreenContent(
        model = UiStateModel(emptyList()),
        errorModel = UiErrorsModel("Some error message"),
        onUserAction = {}
    )
}
//endregion

@Composable
fun MainScreen(viewModel: MainScreenViewModel = hiltViewModel()) {
    val viewState by viewModel.uiState.collectAsStateWithLifecycle()
    val errorState by viewModel.uiErrorState.collectAsStateWithLifecycle(null)

    ScreenContent(
        model = viewState,
        errorModel = errorState,
        onUserAction = viewModel::onUserAction,
    )
}

@Composable
fun ScreenContent(
    model: UiStateModel,
    errorModel: UiErrorsModel?,
    onUserAction: (UserAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackHostState = remember { SnackbarHostState() }
    LaunchedEffect(errorModel) {
        errorModel?.errorMessage?.let { text ->
            snackHostState.showSnackbar(text, null, true, SnackbarDuration.Short)
        }
    }

    Box(
        modifier = modifier
            .padding(16.dp)
            .fillMaxSize()
    ) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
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