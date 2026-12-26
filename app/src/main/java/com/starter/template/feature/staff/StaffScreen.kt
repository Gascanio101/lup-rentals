package com.starter.template.feature.staff

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.starter.template.R
import com.starter.template.feature.bookings.BookingCard
import com.starter.template.styles.components.AppScaffold
import com.starter.template.styles.components.EmptyView
import com.starter.template.styles.components.LoadingView
import com.starter.template.styles.previews.ScreenPreview
import com.starter.template.styles.previews.ScreenPreviews
import com.starter.template.styles.theme.AppTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun StaffScreen(
    onBookingClick: (String) -> Unit,
    viewModel: StaffViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    StaffContent(uiState = uiState, onBookingClick = onBookingClick)
}

@Composable
fun StaffContent(
    uiState: StaffUiState,
    onBookingClick: (String) -> Unit,
) {
    AppScaffold(title = stringResource(R.string.nav_staff)) { padding ->
        val modifier = Modifier.padding(padding)
        when (uiState) {
            StaffUiState.Loading -> LoadingView(modifier)
            is StaffUiState.Success ->
                if (uiState.pickups.isEmpty() && uiState.returns.isEmpty()) {
                    EmptyView(stringResource(R.string.staff_empty), modifier)
                } else {
                    LazyColumn(
                        modifier = modifier,
                        contentPadding = PaddingValues(AppTheme.spacing.screenPadding),
                        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemSpacing),
                    ) {
                        if (uiState.pickups.isNotEmpty()) {
                            item {
                                Text(
                                    stringResource(R.string.staff_pickups),
                                    style = AppTheme.typography.label,
                                    color = AppTheme.color.onSurfaceVariant,
                                )
                            }
                            items(uiState.pickups, key = { it.id }) { booking ->
                                BookingCard(booking, onClick = { onBookingClick(booking.id) })
                            }
                        }
                        if (uiState.returns.isNotEmpty()) {
                            item {
                                Text(
                                    stringResource(R.string.staff_returns),
                                    style = AppTheme.typography.label,
                                    color = AppTheme.color.onSurfaceVariant,
                                )
                            }
                            items(uiState.returns, key = { "return-${it.id}" }) { booking ->
                                BookingCard(booking, onClick = { onBookingClick(booking.id) })
                            }
                        }
                    }
                }
        }
    }
}

@ScreenPreviews
@Composable
private fun StaffContentPreview() = ScreenPreview {
    StaffContent(uiState = StaffUiState.Success(emptyList(), emptyList()), onBookingClick = {})
}
