package com.lana.wifecare.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AnniversaryMergeTest {
    @Test
    fun mergeAnniversariesWithProfile_preservesCustomItemsAndUpdatesProfileItems() {
        val profile = WifeProfile(
            fullName = "Ngọc Anh",
            nickname = "Bé Bông",
            birthday = "2000-03-08",
            weddingDate = "2025-10-20",
            datingStartDate = "2020-01-14"
        )
        val existing = listOf(
            AnniversaryItem(
                title = "Chuyến đi Đà Lạt đầu tiên",
                date = "2021-06-01",
                category = "Du lịch",
                source = AnniversarySource.CUSTOM
            )
        )

        val merged = DataManager.mergeAnniversariesWithProfile(profile, existing)
        assertEquals(4, merged.size)
        assertTrue(merged.any { it.title == "Chuyến đi Đà Lạt đầu tiên" && it.source == AnniversarySource.CUSTOM })
        assertTrue(merged.any { it.date == "2000-03-08" && it.source == AnniversarySource.PROFILE })
        assertTrue(merged.any { it.date == "2025-10-20" && it.source == AnniversarySource.PROFILE })
        assertTrue(merged.any { it.date == "2020-01-14" && it.source == AnniversarySource.PROFILE })
    }
}
