package com.navvis.takehome.domain.model

data class DataReadingModel(
    val section: Section?,
    val item: SectionItem?,
    val showInput: Boolean
) {

    data class ItemAndValue(
        val id: Int,
        val item: SectionItem,
        val value: Int?,
        val show: Boolean
    )

    enum class Section(val number: Int) {
        SECTION_1(1),
        SECTION_2(2),
        SECTION_3(3),
        SECTION_4(4)
    }

    enum class SectionItem(val number: Int) {
        ITEM_1(1),
        ITEM_2(2),
        ITEM_3(3),
        ITEM_4(4),
        ITEM_5(5),
        ITEM_6(6)
    }
}