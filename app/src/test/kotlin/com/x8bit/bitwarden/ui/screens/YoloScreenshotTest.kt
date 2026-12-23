package com.x8bit.bitwarden.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.onRoot
import androidx.core.graphics.createBitmap
import androidx.test.core.app.ApplicationProvider
import com.bitwarden.ui.platform.components.appbar.BitwardenMediumTopAppBar
import com.bitwarden.ui.platform.components.fab.BitwardenFloatingActionButton
import com.bitwarden.ui.platform.components.scaffold.BitwardenScaffold
import com.bitwarden.ui.platform.components.scaffold.model.ScaffoldNavigationData
import com.bitwarden.ui.platform.components.util.rememberVectorPainter
import com.bitwarden.ui.platform.feature.settings.appearance.model.AppLanguage
import com.bitwarden.ui.platform.feature.settings.appearance.model.AppTheme
import com.bitwarden.ui.platform.resource.BitwardenDrawable
import com.bitwarden.ui.platform.resource.BitwardenString
import com.bitwarden.ui.platform.theme.yolo.YoloStyle
import com.bitwarden.ui.platform.theme.yolo.YoloStyleStore
import com.bitwarden.ui.util.asText
import com.x8bit.bitwarden.data.vault.manager.health.VaultHealthIssue
import com.x8bit.bitwarden.data.vault.manager.health.VaultHealthItem
import com.x8bit.bitwarden.data.vault.manager.health.VaultHealthReport
import com.x8bit.bitwarden.ui.platform.base.BitwardenComposeTest
import com.x8bit.bitwarden.ui.platform.feature.settings.SettingsScreen
import com.x8bit.bitwarden.ui.platform.feature.settings.SettingsState
import com.x8bit.bitwarden.ui.platform.feature.settings.SettingsViewModel
import com.x8bit.bitwarden.ui.platform.feature.settings.appearance.AppearanceScreen
import com.x8bit.bitwarden.ui.platform.feature.settings.appearance.AppearanceState
import com.x8bit.bitwarden.ui.platform.feature.settings.appearance.AppearanceViewModel
import com.x8bit.bitwarden.ui.platform.feature.settings.health.VaultHealthScreen
import com.x8bit.bitwarden.ui.platform.feature.settings.health.VaultHealthState
import com.x8bit.bitwarden.ui.platform.feature.settings.health.VaultHealthViewModel
import com.x8bit.bitwarden.ui.platform.feature.vaultunlockednavbar.model.VaultUnlockedNavBarTab
import com.x8bit.bitwarden.ui.vault.feature.vault.VaultContent
import com.x8bit.bitwarden.ui.vault.feature.vault.VaultState
import io.mockk.every
import io.mockk.mockk
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowBuild
import java.io.File

/**
 * Draws the main screens to `build/screens`, so that the look can be reviewed without a device.
 */
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "ru-rRU-w411dp-h891dp-night-420dpi")
class YoloScreenshotTest : BitwardenComposeTest() {
    private val originalFingerprint = Build.FINGERPRINT

    @Before
    fun setup() {
        // Rounded cards are replaced with rectangles in ordinary Robolectric tests.
        ShadowBuild.setFingerprint("screenshots")
        setStyle(YoloStyle())
    }

    @After
    fun tearDown() {
        ShadowBuild.setFingerprint(originalFingerprint)
        setStyle(YoloStyle())
    }

    @Test
    fun vaultDark() = capture(name = "vault-dark", theme = AppTheme.DARK) { VaultSample() }

    @Test
    fun vaultLight() = capture(name = "vault-light", theme = AppTheme.LIGHT) { VaultSample() }

    @Test
    fun vaultCustom() {
        setStyle(
            YoloStyle(seed = YoloStyle.PRESET_SEEDS[3], isAmoled = true, cornerScale = 1.6f),
        )
        capture(name = "vault-green-amoled", theme = AppTheme.DARK) { VaultSample() }
    }

    @Test
    fun settings() = capture(name = "settings", theme = AppTheme.DARK) {
        WithNavigation(selected = VaultUnlockedNavBarTab.Settings()) {
            SettingsScreen(
                onNavigateBack = {},
                onNavigateToAbout = {},
                onNavigateToAccountSecurity = {},
                onNavigateToAppearance = {},
                onNavigateToAutoFill = {},
                onNavigateToOther = {},
                onNavigateToVault = {},
                onNavigateToPlan = {},
                viewModel = mockk<SettingsViewModel> {
                    every { stateFlow } returns MutableStateFlow(
                        SettingsState(
                            isPreAuth = false,
                            autoFillCount = 0,
                            securityCount = 0,
                            vaultCount = 0,
                            showPlanBadge = false,
                            isPlanRowEligible = false,
                        ),
                    )
                    every { eventFlow } returns emptyFlow()
                },
            )
        }
    }

    @Test
    @Config(qualifiers = "ru-rRU-w411dp-h1500dp-night-420dpi")
    fun appearance() = capture(name = "appearance", theme = AppTheme.DARK) {
        AppearanceScreen(
            onNavigateBack = {},
            viewModel = mockk<AppearanceViewModel> {
                every { stateFlow } returns MutableStateFlow(
                    AppearanceState(
                        language = AppLanguage.DEFAULT,
                        showWebsiteIcons = false,
                        theme = AppTheme.DARK,
                        isDynamicColorsSupported = true,
                        isDynamicColorsEnabled = false,
                        dialogState = null,
                    ),
                )
                every { eventFlow } returns emptyFlow()
            },
        )
    }

    @Test
    fun health() = capture(name = "health", theme = AppTheme.DARK) {
        VaultHealthScreen(
            onNavigateBack = {},
            onNavigateToLogin = {},
            viewModel = mockk<VaultHealthViewModel>(relaxUnitFun = true) {
                every { stateFlow } returns MutableStateFlow(
                    VaultHealthState(report = SAMPLE_REPORT),
                )
                every { eventFlow } returns emptyFlow()
            },
        )
    }

    private fun setStyle(style: YoloStyle) {
        YoloStyleStore.update(context = ApplicationProvider.getApplicationContext()) { style }
    }

    private fun capture(name: String, theme: AppTheme, content: @Composable () -> Unit) {
        setContent(theme = theme, test = content)
        composeTestRule.waitForIdle()
        val file = File("build/screens/$name.png").apply { parentFile?.mkdirs() }
        // captureToImage waits for a frame that never comes here, so the view draws itself.
        val view = (composeTestRule.onRoot().fetchSemanticsNode().root as ViewRootForTest).view
        val bitmap = composeTestRule.runOnIdle {
            createBitmap(width = view.width, height = view.height)
                .also { view.draw(Canvas(it)) }
        }
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Composable
    private fun WithNavigation(
        selected: VaultUnlockedNavBarTab,
        content: @Composable () -> Unit,
    ) {
        BitwardenScaffold(
            navigationData = ScaffoldNavigationData(
                navigationItems = persistentListOf(
                    VaultUnlockedNavBarTab.Vault(labelRes = BitwardenString.my_vault),
                    VaultUnlockedNavBarTab.Send,
                    VaultUnlockedNavBarTab.Generator,
                    VaultUnlockedNavBarTab.Settings(),
                ),
                selectedNavigationItem = selected,
                onNavigationClick = {},
                shouldDimNavigation = false,
            ),
            content = content,
        )
    }

    @Composable
    private fun VaultSample() {
        WithNavigation(
            selected = VaultUnlockedNavBarTab.Vault(labelRes = BitwardenString.my_vault),
        ) {
            BitwardenScaffold(
                topBar = {
                    BitwardenMediumTopAppBar(
                        title = stringResource(id = BitwardenString.my_vault),
                        scrollBehavior = TopAppBarDefaults
                            .pinnedScrollBehavior(rememberTopAppBarState()),
                    )
                },
                floatingActionButton = {
                    BitwardenFloatingActionButton(
                        onClick = {},
                        painter = rememberVectorPainter(id = BitwardenDrawable.ic_plus_large),
                        contentDescription = "",
                    )
                },
            ) {
                VaultContent(
                    state = SAMPLE_VAULT,
                    actionCardState = null,
                    collapsedSections = persistentSetOf(),
                    vaultHandlers = mockk(relaxed = true),
                )
            }
        }
    }
}

private fun login(name: String, username: String) = VaultState.ViewState.VaultItem.Login(
    id = name,
    name = name.asText(),
    overflowOptions = persistentListOf(),
    shouldShowMasterPasswordReprompt = false,
    hasDecryptionError = false,
    username = username.asText(),
)

private val SAMPLE_VAULT = VaultState.ViewState.Content(
    itemTypesCount = 6,
    totpItemsCount = 3,
    loginItemsCount = 42,
    cardItemsCount = 2,
    identityItemsCount = 1,
    secureNoteItemsCount = 5,
    sshKeyItemsCount = 1,
    bankAccountItemsCount = 0,
    licenseItemsCount = 0,
    passportItemsCount = 0,
    favoriteItems = listOf(
        login(name = "GitHub", username = "octocat"),
        login(name = "Почта", username = "me@example.com"),
        login(name = "Wikipedia", username = "reader"),
        login(name = "Домашний сервер", username = "admin"),
    ),
    folderItems = emptyList(),
    noFolderItems = emptyList(),
    collectionItems = emptyList(),
    trashItemsCount = 0,
    archivedItemsCount = null,
    archiveSubText = null,
    archiveEndIcon = null,
    showCardGroup = true,
    showBankAccountGroup = false,
    showLicenseGroup = false,
    showPassportGroup = false,
)

private val SAMPLE_REPORT = VaultHealthReport(
    checkedCount = 42,
    items = listOf(
        VaultHealthItem(
            id = "1",
            name = "Старый форум",
            username = "user",
            issues = setOf(VaultHealthIssue.REUSED, VaultHealthIssue.WEAK),
        ),
        VaultHealthItem(
            id = "2",
            name = "Shop",
            username = "me@example.com",
            issues = setOf(VaultHealthIssue.REUSED),
        ),
        VaultHealthItem(
            id = "3",
            name = "Роутер",
            username = "admin",
            issues = setOf(VaultHealthIssue.INSECURE_URL, VaultHealthIssue.OLD),
        ),
    ),
)
