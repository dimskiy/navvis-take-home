package com.navvis.takehome.domain

import com.navvis.takehome.domain.model.DataReadingModel
import com.navvis.takehome.domain.model.DataReadingModel.Section
import com.navvis.takehome.domain.model.DataReadingModel.SectionItem
import com.navvis.takehome.repository.DataRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject

class GetSectionsCase @Inject constructor(
    private val repository: DataRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<Result<DataReadingModel?>> = repository.observeNumbers()
        .flatMapConcat { result ->
            if (result.isSuccess) {
                result.getOrNull()?.asFlow()?.map { number ->
                    val model = number?.let {
                        val section = getSection(it)
                        val itemWithShow = getItemWithShowFlag(it)

                        DataReadingModel(
                            section = section,
                            item = itemWithShow?.first,
                            showInput = itemWithShow?.second ?: false
                        )
                    }
                    Result.success(model)
                } ?: flowOf(Result.success(null))
            } else {
                flowOf(Result.failure(Exception(result.exceptionOrNull())))
            }
        }

    private fun getSection(number: Int): Section? {
        if (number > 255) {
            Timber.w("Invalid number [$number] received")
            return null
        }
        val sectionIndex = number and 0b11

        return sectionIndex.takeIf {
            it < Section.entries.size
        }?.let { Section.entries[it] }
    }

    private fun getItemWithShowFlag(number: Int): Pair<SectionItem, Boolean>? {
        val showInput = number and 0b10000000 > 0
        val itemIndex = (number ushr 2) and 0b11111

        return itemIndex.takeIf {
            it < SectionItem.entries.size
        }?.let { itemIndex ->
            val item = SectionItem.entries[itemIndex]
            item to showInput
        }
    }
}