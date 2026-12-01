package com.alirahimi.shirazmetro.feature.about.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroColors
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroRadius
import com.alirahimi.shirazmetro.core.designsystem.ShirazMetroTheme
import com.alirahimi.shirazmetro.core.designsystem.components.AmbientBackground
import com.alirahimi.shirazmetro.core.designsystem.components.GlassCard
import com.alirahimi.shirazmetro.resources.Res
import com.alirahimi.shirazmetro.resources.cd_shiraz_linux_logo
import com.alirahimi.shirazmetro.resources.contributors_empty
import com.alirahimi.shirazmetro.resources.contributors_error
import com.alirahimi.shirazmetro.resources.contributors_loading
import com.alirahimi.shirazmetro.resources.contributors_title
import com.alirahimi.shirazmetro.resources.donate_subtitle
import com.alirahimi.shirazmetro.resources.donate_title
import com.alirahimi.shirazmetro.resources.footer_free_software
import com.alirahimi.shirazmetro.resources.footer_made_with_love
import com.alirahimi.shirazmetro.resources.github_label
import com.alirahimi.shirazmetro.resources.logo_shirazlinux
import com.alirahimi.shirazmetro.resources.powered_by
import com.alirahimi.shirazmetro.resources.retry
import com.alirahimi.shirazmetro.resources.shiraz_linux
import com.alirahimi.shirazmetro.resources.telegram_label
import com.alirahimi.shirazmetro.resources.view_on_github
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val DONATE_URL = "https://donate.sudoshz.ir/embed/widget.php?slug=shirazmetro&theme=dark&lang=fa"
private const val GITHUB_REPO_URL = "https://github.com/MaxEdison/ShirazMetro"
private const val FREE_SOFTWARE_URL = "https://sudoshz.ir/what-is-free-software/"
private const val SHIRAZ_LINUX_URL = "https://sudoshz.ir/"
private const val TELEGRAM_URL = "https://t.me/MaxEdison"

@Composable
fun AboutFooterRoot(
    viewModel: AboutViewModel = koinViewModel(),
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    AboutFooterSection(
        state = state,
        onAction = viewModel::onAction,
        onOpenUrl = { url -> runCatching { uriHandler.openUri(url) } },
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutFooterSection(
    state: AboutState,
    onAction: (AboutAction) -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DonationCard(
            onClick = { onOpenUrl(DONATE_URL) },
        )

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(18.dp),
        ) {
            Text(
                text = stringResource(Res.string.contributors_title),
                style = MaterialTheme.typography.titleMedium,
                color = ShirazMetroColors.TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(14.dp))

            when {
                state.isLoading -> {
                    Text(
                        text = stringResource(Res.string.contributors_loading),
                        style = MaterialTheme.typography.bodySmall,
                        color = ShirazMetroColors.TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                state.hasError -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.contributors_error),
                            style = MaterialTheme.typography.bodySmall,
                            color = ShirazMetroColors.Danger,
                            textAlign = TextAlign.Center,
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(lineColor.copy(alpha = 0.22f))
                                .border(1.dp, lineColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                .clickable(role = Role.Button) {
                                    onAction(AboutAction.OnRetryContributors)
                                }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.retry),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                            )
                        }
                    }
                }
                state.contributors.isEmpty() -> {
                    Text(
                        text = stringResource(Res.string.contributors_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = ShirazMetroColors.TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                else -> {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        state.contributors.forEach { contributor ->
                            ContributorChip(
                                contributor = contributor,
                                onClick = { onOpenUrl(contributor.profileUrl) },
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(Res.string.view_on_github),
                style = MaterialTheme.typography.labelLarge,
                color = ShirazMetroColors.Brand,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button) { onOpenUrl(GITHUB_REPO_URL) }
                    .padding(vertical = 6.dp),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(Res.string.footer_made_with_love),
                style = MaterialTheme.typography.bodyMedium,
                color = ShirazMetroColors.TextMuted,
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(Res.string.footer_free_software),
                style = MaterialTheme.typography.bodySmall,
                color = ShirazMetroColors.Brand,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button) { onOpenUrl(FREE_SOFTWARE_URL) }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = stringResource(Res.string.powered_by),
                style = MaterialTheme.typography.labelMedium,
                color = ShirazMetroColors.TextMuted,
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(ShirazMetroColors.Surface)
                    .border(1.dp, ShirazMetroColors.Border, RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button) { onOpenUrl(SHIRAZ_LINUX_URL) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Image(
                    painter = painterResource(Res.drawable.logo_shirazlinux),
                    contentDescription = stringResource(Res.string.cd_shiraz_linux_logo),
                    modifier = Modifier.size(36.dp),
                )
                Text(
                    text = stringResource(Res.string.shiraz_linux),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = ShirazMetroColors.ShirazLinuxOrange,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SocialLinkPill(
                    label = stringResource(Res.string.github_label),
                    onClick = { onOpenUrl(GITHUB_REPO_URL) },
                )
                SocialLinkPill(
                    label = stringResource(Res.string.telegram_label),
                    onClick = { onOpenUrl(TELEGRAM_URL) },
                )
            }
        }
    }
}

@Composable
private fun DonationCard(
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(ShirazMetroRadius.Medium)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ShirazMetroColors.Surface)
            .border(1.dp, ShirazMetroColors.Border, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HeartIcon(
            color = ShirazMetroColors.HeartPink,
            modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.donate_title),
                style = MaterialTheme.typography.titleSmall,
                color = ShirazMetroColors.TextPrimary,
            )
            Text(
                text = stringResource(Res.string.donate_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = ShirazMetroColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = "←",
            style = MaterialTheme.typography.titleMedium,
            color = ShirazMetroColors.Brand,
        )
    }
}

@Composable
private fun ContributorChip(
    contributor: ContributorUi,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(76.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = ShirazMetroColors.Brand.copy(alpha = 0.4f),
                    spotColor = ShirazMetroColors.Brand.copy(alpha = 0.4f),
                )
                .clip(CircleShape)
                .background(ShirazMetroColors.SurfaceElevated)
                .border(2.dp, ShirazMetroColors.Brand, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = contributor.initial,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = ShirazMetroColors.Brand,
            )
            if (contributor.avatarUrl.isNotEmpty()) {
                AsyncImage(
                    model = contributor.avatarUrl,
                    contentDescription = contributor.login,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape),
                )
            }
        }
        Text(
            text = contributor.login,
            style = MaterialTheme.typography.labelSmall,
            color = ShirazMetroColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SocialLinkPill(
    label: String,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(ShirazMetroRadius.Pill)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(ShirazMetroColors.SurfaceElevated)
            .border(1.dp, ShirazMetroColors.BorderStrong, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = ShirazMetroColors.TextPrimary,
        )
    }
}

@Composable
private fun HeartIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.88f)
            cubicTo(w * 0.12f, h * 0.64f, w * 0.04f, h * 0.36f, w * 0.24f, h * 0.20f)
            cubicTo(w * 0.36f, h * 0.10f, w * 0.46f, h * 0.18f, w * 0.50f, h * 0.28f)
            cubicTo(w * 0.54f, h * 0.18f, w * 0.64f, h * 0.10f, w * 0.76f, h * 0.20f)
            cubicTo(w * 0.96f, h * 0.36f, w * 0.88f, h * 0.64f, w * 0.5f, h * 0.88f)
            close()
        }
        drawPath(path = path, color = color)
    }
}

@Preview
@Composable
private fun AboutFooterSectionPreview() {
    ShirazMetroTheme {
        AmbientBackground {
            AboutFooterSection(
                state = AboutState(
                    contributors = listOf(
                        ContributorUi("MaxEdison", "M", "", "https://github.com/MaxEdison", "۴۲"),
                        ContributorUi("AliRahimi", "A", "", "https://github.com/AliRahimi", "۱۸"),
                    ),
                    isLoading = false,
                ),
                onAction = {},
                onOpenUrl = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
