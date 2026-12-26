package com.webtoapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.webtoapp.R
import com.webtoapp.core.i18n.Strings
import com.webtoapp.ui.design.*
import com.webtoapp.ui.theme.InstagramColors
import com.webtoapp.ui.theme.LocalIsDarkTheme

internal enum class StudioTab(val icon: ImageVector) {
    APPS(Icons.Rounded.GridView),
    CREATE(Icons.Rounded.AddBox),
    WORKSHOP(Icons.Rounded.Handyman),
    STUDIO(Icons.Rounded.AutoAwesomeMosaic);

    fun label(): String = when (this) {
        APPS -> Strings.myApps
        CREATE -> Strings.createApp
        WORKSHOP -> Strings.homeToolbox
        STUDIO -> Strings.about
    }
}

@Composable
internal fun StudioBottomNavBar(
    selected: StudioTab,
    onSelect: (StudioTab) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = colors.surfaceContainerLow,
        tonalElevation = 4.dp,
        shadowElevation = 8.dp
    ) {
        Column {
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            NavigationBar(
                containerColor = Color.Transparent,
                tonalElevation = 0.dp
            ) {
                StudioTab.entries.forEach { tab ->
                    val isSelected = tab == selected
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { onSelect(tab) },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label(),
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = tab.label(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colors.onPrimaryContainer,
                            selectedTextColor = colors.primary,
                            indicatorColor = colors.primaryContainer,
                            unselectedIconColor = colors.onSurfaceVariant,
                            unselectedTextColor = colors.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}

@Composable
internal fun StudioQuickCreateStrip(
    advanced: Boolean,
    onSelect: (CreateRoute) -> Unit
) {
    val routes = remember(advanced) { HomeCreateCatalog(advanced).routes }
    val colors = MaterialTheme.colorScheme
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = WtaSpacing.ScreenHorizontal, vertical = WtaSpacing.Tiny),
        horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small)
    ) {
        items(routes, key = { it.name }) { route ->
            Surface(
                onClick = { onSelect(route) },
                shape = MaterialTheme.shapes.medium,
                color = colors.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = WtaSpacing.Medium, vertical = WtaSpacing.Small),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small)
                ) {
                    if (route == CreateRoute.Widget) {
                        Icon(Icons.Rounded.Widgets, null, Modifier.size(18.dp), tint = colors.primary)
                    } else {
                        HomeTypeIcon(route.type, Modifier.size(20.dp), Modifier.size(18.dp))
                    }
                    Text(
                        text = route.title(),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurface,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun StudioCreateTab(
    advanced: Boolean,
    onSelect: (CreateRoute) -> Unit,
    onOpenRuntimes: () -> Unit
) {
    val catalog = remember(advanced) { HomeCreateCatalog(advanced) }
    val groups = remember(catalog) { CreateGroup.entries.mapNotNull { g -> catalog.routes.filter { it.group == g }.takeIf { it.isNotEmpty() }?.let { g to it } } }
    val colors = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = WtaSpacing.ScreenHorizontal, vertical = WtaSpacing.Medium),
        verticalArrangement = Arrangement.spacedBy(WtaSpacing.Large)
    ) {
        item(key = "createHeader") {
            WtaCard(
                tone = WtaCardTone.Elevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Medium)
                ) {
                    WtaIconPlate(
                        containerColor = colors.primaryContainer,
                        modifier = Modifier.size(WtaSize.IconPlateLarge)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RocketLaunch,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = Strings.createApp,
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            color = colors.onSurface
                        )
                        Text(
                            text = "WebToApp Studio · $CreatorMadeInIndia",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary
                        )
                    }
                }
            }
        }

        groups.forEach { (group, routes) ->
            item(key = "group_${group.name}") {
                Column(verticalArrangement = Arrangement.spacedBy(WtaSpacing.Small)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = group.heading(),
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = colors.primary
                        )
                        if (group == CreateGroup.Server) {
                            TextButton(onClick = onOpenRuntimes) {
                                Text(Strings.menuRuntimeDeps, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    routes.chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(WtaSpacing.CardGap)
                        ) {
                            row.forEach { route ->
                                WtaCard(
                                    onClick = { onSelect(route) },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(WtaSpacing.Medium)
                                ) {
                                    if (route == CreateRoute.Widget) {
                                        WtaIconPlate(
                                            containerColor = colors.primaryContainer,
                                            modifier = Modifier.size(WtaSize.IconPlate)
                                        ) {
                                            Icon(Icons.Rounded.Widgets, null, Modifier.size(22.dp), tint = colors.onPrimaryContainer)
                                        }
                                    } else {
                                        HomeTypeIcon(route.type, Modifier.size(WtaSize.IconPlate), Modifier.size(22.dp))
                                    }
                                    Spacer(Modifier.height(WtaSpacing.Small))
                                    Text(
                                        text = route.title(),
                                        style = MaterialTheme.typography.titleSmallEmphasized,
                                        color = colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = route.description(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                            if (row.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun StudioWorkshopTab(
    toolGroups: List<Pair<String?, List<HomeTool>>>,
    onOpenLocalEnv: () -> Unit,
    onOpenRuntimes: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val colors = MaterialTheme.colorScheme
    val heroBrush = remember(isDark) {
        Brush.horizontalGradient(
            colors = if (isDark) InstagramColors.StudioHeroDark else InstagramColors.StudioHeroLight
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = WtaSpacing.ScreenHorizontal, vertical = WtaSpacing.Medium),
        verticalArrangement = Arrangement.spacedBy(WtaSpacing.Large)
    ) {
        item(key = "localEnvHero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .background(heroBrush)
                    .border(1.dp, colors.primary.copy(alpha = 0.35f), MaterialTheme.shapes.large)
                    .padding(WtaSpacing.Large)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(WtaSpacing.Medium)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Medium)
                    ) {
                        WtaIconPlate(
                            containerColor = colors.primaryContainer,
                            modifier = Modifier.size(WtaSize.IconPlateLarge)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Terminal,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = Strings.menuLinuxEnvironment,
                                style = MaterialTheme.typography.titleMediumEmphasized,
                                color = colors.onSurface
                            )
                            Text(
                                text = "Node.js · npm · PHP 8.4 · Python 3.14 · Go 1.26",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small)
                    ) {
                        WtaButton(
                            onClick = onOpenLocalEnv,
                            text = Strings.menuLinuxEnvironment,
                            leadingIcon = Icons.Rounded.Download,
                            size = WtaButtonSize.Small,
                            modifier = Modifier.weight(1f)
                        )
                        WtaButton(
                            onClick = onOpenRuntimes,
                            text = Strings.menuRuntimeDeps,
                            leadingIcon = Icons.Rounded.Memory,
                            variant = WtaButtonVariant.Tonal,
                            size = WtaButtonSize.Small,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        toolGroups.forEachIndexed { idx, (title, tools) ->
            item(key = "tools_$idx") {
                Column(verticalArrangement = Arrangement.spacedBy(WtaSpacing.Small)) {
                    if (title != null) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = colors.primary
                        )
                    }
                    tools.chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(WtaSpacing.CardGap)
                        ) {
                            row.forEach { tool ->
                                WtaCard(
                                    onClick = tool.onClick,
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(WtaSpacing.Medium)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small)
                                    ) {
                                        WtaIconPlate(
                                            containerColor = colors.secondaryContainer,
                                            modifier = Modifier.size(WtaSize.AvatarMedium)
                                        ) {
                                            Icon(
                                                imageVector = tool.icon,
                                                contentDescription = null,
                                                tint = colors.secondary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Text(
                                            text = tool.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                            if (row.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun StudioProfileTab(
    projectCount: Int,
    onOpenAppearance: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenFileManager: () -> Unit
) {
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current
    val colors = MaterialTheme.colorScheme
    val version = remember(context) { com.webtoapp.core.host.AppVersionInfo.read(context) }
    val heroBrush = remember(isDark) {
        Brush.linearGradient(
            colors = if (isDark) InstagramColors.StudioHeroDark else InstagramColors.StudioHeroLight
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = WtaSpacing.ScreenHorizontal, vertical = WtaSpacing.Medium),
        verticalArrangement = Arrangement.spacedBy(WtaSpacing.Large)
    ) {
        item(key = "creatorHero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(heroBrush)
                    .border(1.dp, colors.primary.copy(alpha = 0.4f), MaterialTheme.shapes.extraLarge)
                    .padding(WtaSpacing.Large)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(WtaSpacing.Small)
                ) {
                    Image(
                        painter = painterResource(R.drawable.about_avatar),
                        contentDescription = null,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(MaterialTheme.shapes.large)
                            .border(2.dp, colors.primary.copy(alpha = 0.6f), MaterialTheme.shapes.large),
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        text = "WebToApp Studio",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.onSurface
                    )
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryContainer
                    ) {
                        Text(
                            text = "$CreatorMadeInIndia  ·  v${version.name}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = WtaSpacing.Medium, vertical = WtaSpacing.Tiny)
                        )
                    }
                    Text(
                        text = "${aboutAuthorByLine()}  ·  $CreatorInstagramHandle",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = WtaSpacing.Small),
                        horizontalArrangement = Arrangement.spacedBy(WtaSpacing.Small)
                    ) {
                        WtaButton(
                            onClick = { context.openInstagramProfile() },
                            text = CreatorInstagramHandle,
                            leadingIcon = Icons.Rounded.NorthEast,
                            size = WtaButtonSize.Small,
                            modifier = Modifier.weight(1f)
                        )
                        WtaButton(
                            onClick = onOpenAbout,
                            text = Strings.updateCheckTitle,
                            leadingIcon = Icons.Rounded.SystemUpdate,
                            variant = WtaButtonVariant.Tonal,
                            size = WtaButtonSize.Small,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item(key = "instagramFeatured") {
            InstagramCreatorCard(
                subtitle = "$CreatorMadeInIndia · ${aboutAuthorByLine()}",
                onClick = { context.openInstagramProfile() }
            )
        }

        item(key = "studioActions") {
            WtaSettingCard {
                AboutAction(Icons.Rounded.Palette, Strings.multiWebAppearance, "Studio Saffron · Dark & Light", onClick = onOpenAppearance)
                WtaSectionDivider()
                AboutAction(Icons.Rounded.Info, Strings.menuAbout, "v${version.name} (${version.code}) · $projectCount ${Strings.myApps}", onClick = onOpenAbout)
                WtaSectionDivider()
                AboutAction(Icons.Rounded.Folder, Strings.menuFileManager, onClick = onOpenFileManager)
                WtaSectionDivider()
                AboutAction(Icons.Rounded.Backup, Strings.dataBackupTitle, onClick = onOpenBackup)
                WtaSectionDivider()
                AboutAction(Icons.Rounded.Code, "babooshnitin / webtoapp-studio", "github.com/babooshnitin/webtoapp-studio", external = true) {
                    context.openUrl(AboutProjectUrl)
                }
            }
        }
    }
}
