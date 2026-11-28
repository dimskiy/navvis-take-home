//package com.navvis.takehome.domain
//
//import com.navvis.takehome.domain.model.DataReadingModel
//import com.navvis.takehome.repository.DataRepository
//import kotlinx.coroutines.channels.Channel
//import kotlinx.coroutines.flow.Flow
//import javax.inject.Inject
//
//class GetSectionsDataCase @Inject constructor(
//    private val repository: DataRepository
//) {
//
//    private val numbersChannel = Channel<Int?>(capacity = Channel.UNLIMITED)
//    private val inputsChannel = Channel<Int?>(capacity = Channel.UNLIMITED)
//
//    operator suspend fun invoke() : Flow<Pair<DataReadingModel.Section, DataReadingModel.ItemAndValue>> {
//
//    }
//}