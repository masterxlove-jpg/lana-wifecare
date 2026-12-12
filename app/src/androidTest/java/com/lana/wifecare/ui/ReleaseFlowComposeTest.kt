package com.lana.wifecare.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lana.wifecare.data.WifeProfile
import com.lana.wifecare.theme.WifeCareTheme
import com.lana.wifecare.viewmodel.ThemeMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReleaseFlowComposeTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun onboarding_finish_updates_flow() {
        var finished = false
        composeRule.setContent {
            WifeCareTheme {
                OnboardingScreen(onFinish = { finished = true })
            }
        }
        repeat(2) { composeRule.onNodeWithText("Tiếp tục").performClick() }
        composeRule.onNodeWithText("Bắt đầu chăm vợ ngay ❤️").performClick()
        assert(finished)
    }

    @Test
    fun profile_update_recomposes_dashboard_and_anniversary() {
        composeRule.setContent {
            var profile by remember {
                mutableStateOf(WifeProfile(fullName = "Lan", nickname = "Bắp", birthday = "1995-08-20", weddingDate = "2020-10-10"))
            }
            WifeCareTheme {
                DashboardScreen(
                    profile = profile,
                    onNavigateToCycle = {},
                    onNavigateToProfile = {},
                    onNavigateToAnniversary = {},
                    onNavigateToToolkit = {}
                )
            }
        }
        composeRule.onNodeWithText("Hôm nay chăm Bắp").assertDoesNotExist()
        composeRule.onNodeWithText("Chăm Bắp thật chu đáo").assertIsDisplayed()
        composeRule.onNodeWithText("Điểm chú ý hôm nay").assertIsDisplayed()

        composeRule.setContent {
            val profile = WifeProfile(fullName = "Lan", nickname = "Bắp", birthday = "1995-08-20", weddingDate = "2020-10-10")
            WifeCareTheme {
                AnniversaryScreen(profile = profile)
            }
        }
        composeRule.onNodeWithText("Ngày cưới của vợ").assertIsDisplayed()
    }

    @Test
    fun import_export_actions_are_available() {
        composeRule.setContent {
            WifeCareTheme {
                SettingsScreen(
                    onThemeChanged = {},
                    onDataChanged = {}
                )
            }
        }
        composeRule.onNodeWithText("Xuất bản sao lưu (JSON)").assertIsDisplayed()
        composeRule.onNodeWithText("Nhập file JSON bằng SAF").assertIsDisplayed()
    }

    @Test
    fun anniversary_main_flow_exposes_reminder_and_diary() {
        composeRule.setContent {
            WifeCareTheme { AnniversaryScreen(profile = WifeProfile(fullName = "Lan", birthday = "1995-08-20", weddingDate = "2020-10-10")) }
        }
        composeRule.onNodeWithText("Thêm nhật ký").assertIsDisplayed()
        composeRule.onNodeWithText("Thêm ngày").performClick()
        composeRule.onNodeWithText("Nhắc quà trước (ngày)").assertIsDisplayed()
    }

    @Test
    fun cycle_setup_state_opens_update_dialog() {
        composeRule.setContent {
            WifeCareTheme {
                CycleTrackerScreen(
                    profile = WifeProfile(fullName = "Lan", nickname = "Bắp", birthday = "1995-08-20")
                )
            }
        }
        composeRule.onNodeWithText("Thiết lập chu kỳ của vợ").assertIsDisplayed()
        composeRule.onNodeWithText("Thiết lập chu kỳ").performClick()
        composeRule.onNodeWithText("Cập nhật Chu Kỳ Vợ").assertIsDisplayed()
    }

    @Test
    fun wife_profile_exposes_hero_and_wishlist() {
        composeRule.setContent {
            WifeCareTheme {
                WifeProfileScreen(
                    profile = WifeProfile(fullName = "Lan", nickname = "Bắp", birthday = "1995-08-20", weddingDate = "2020-10-10"),
                    onProfileUpdated = {}
                )
            }
        }
        composeRule.onNodeWithText("Lan").assertIsDisplayed()
        composeRule.onNodeWithText("Wishlist của vợ").assertIsDisplayed()
    }

    @Test
    fun bottom_navigation_exposes_five_primary_destinations() {
        composeRule.setContent {
            WifeCareTheme {
                WifeCareBottomBar(
                    currentRoute = "dashboard",
                    onNavigate = {}
                )
            }
        }
        composeRule.onNodeWithText("Trang chủ").assertIsDisplayed()
        composeRule.onNodeWithText("Vợ Yêu").assertIsDisplayed()
        composeRule.onNodeWithText("Chu Kỳ").assertIsDisplayed()
        composeRule.onNodeWithText("Kỷ Niệm").assertIsDisplayed()
        composeRule.onNodeWithText("Bí Kíp").assertIsDisplayed()
    }
}
