package com.navvis.takehome.domain

data class DataReading(
    val section: Section?,
    val item: SectionItem?,
    val result: Int?,
    val showResult: Boolean
) {

    enum class Section {
        SECTION_1,
        SECTION_2,
        SECTION_3,
        SECTION_4
    }

    enum class SectionItem {
        ITEM_1,
        ITEM_2,
        ITEM_3,
        ITEM_4,
        ITEM_5,
        ITEM_6
    }
}