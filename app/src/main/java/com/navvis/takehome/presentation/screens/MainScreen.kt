package com.navvis.takehome.presentation.screens

import android.R.attr.contentDescription
import android.R.attr.tint
import android.graphics.drawable.Icon
import android.widget.Space
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.VerticalAlignmentLine
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.navvis.takehome.R
import com.navvis.takehome.domain.model.DataReadingModel
import com.navvis.takehome.presentation.model.UiStateModel
import com.navvis.takehome.presentation.model.UserAction
import com.navvis.takehome.presentation.viewmodel.MainScreenViewModel

//region Compose previews
@Preview
@Composable
fun ListWithSections() {
    ScreenContent(
        model = UiStateModel.Ready(
            listOf(
                DataReadingModel.Section.SECTION_1 to listOf(
                    DataReadingModel.ItemAndValue(
                        item = DataReadingModel.SectionItem.ITEM_4,
                        value = 1,
                        show = false
                    ),
                    DataReadingModel.ItemAndValue(
                        item = DataReadingModel.SectionItem.ITEM_4,
                        value = 3,
                        show = true
                    ),
                    DataReadingModel.ItemAndValue(
                        item = DataReadingModel.SectionItem.ITEM_4,
                        value = null,
                        show = true
                    )
                ),
                DataReadingModel.Section.SECTION_2 to listOf(
                    DataReadingModel.ItemAndValue(
                        item = DataReadingModel.SectionItem.ITEM_1,
                        value = 59,
                        show = true
                    ),
                    DataReadingModel.ItemAndValue(
                        item = DataReadingModel.SectionItem.ITEM_2,
                        value = 45,
                        show = true
                    )
                ),
            )
        ),
        onUserAction = {}
    )
}

@Preview
@Composable
fun EmptyState() {
    ScreenContent(
        model = UiStateModel.Empty,
        onUserAction = {}
    )
}

@Preview
@Composable
fun LoadingState() {
    ScreenContent(
        model = UiStateModel.Loading,
        onUserAction = {}
    )
}

@Preview
@Composable
fun ErrorState() {
    ScreenContent(
        model = UiStateModel.Error("Error details here"),
        onUserAction = {}
    )
}
//endregion

@Composable
fun MainScreen(viewModel: MainScreenViewModel = hiltViewModel()) {
    val viewState by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenContent(
        model = viewState,
        onUserAction = viewModel::onUserAction,
    )
}

@Composable
fun ScreenContent(
    model: UiStateModel,
    onUserAction: (UserAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.padding(16.dp)) {
        when (model) {
            is UiStateModel.Ready -> StateReady(model, onUserAction)
            is UiStateModel.Loading -> StateLoading()
            is UiStateModel.Error -> StateWithImage(
                message = stringResource(
                    R.string.list_state_error_text,
                    model.errorMessage.orEmpty()
                ),
                icon = Icons.Default.Warning
            )

            is UiStateModel.Empty -> StateWithImage(
                message = stringResource(R.string.list_state_empty_text),
                icon = Icons.Default.Info
            )
        }
    }
}

@Composable
fun StateReady(
    model: UiStateModel.Ready, onUserAction: (UserAction) -> Unit,
    modifier: Modifier = Modifier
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
                key = { num -> section.number + items[num].hashCode() }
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
}

@Composable
fun StateLoading(modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.SpaceAround,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(top = 100.dp)
    ) {
        CircularProgressIndicator(
            modifier = modifier.size(100.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeWidth = 16.dp
        )

        Spacer(modifier = Modifier.size(16.dp))

        Text(
            text = stringResource(R.string.list_state_loading_text),
            style = MaterialTheme.typography.titleLarge
        )
    }
}

@Composable
fun StateWithImage(message: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.SpaceAround,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(top = 100.dp)
    ) {

        Icon(
            imageVector = icon,
            contentDescription = message,
            modifier = modifier.size(100.dp)
        )

        Spacer(modifier = Modifier.size(16.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.titleLarge
        )
    }
}