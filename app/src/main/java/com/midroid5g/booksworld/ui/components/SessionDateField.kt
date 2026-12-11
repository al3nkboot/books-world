package com.midroid5g.booksworld.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.domain.CalendarType
import java.time.LocalDate

private const val MILLIS_PER_DAY = 86_400_000L

/**
 * Date field for a reading session. The picker works in UTC midnights, so the
 * epoch day converts by exact division and never shifts with the time zone.
 * Future days are not selectable; the shown date follows the user's calendar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionDateField(
    epochDay: Long,
    calendar: CalendarType,
    onDateChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPicker by remember { mutableStateOf(false) }
    val todayEpochDay = LocalDate.now().toEpochDay()

    OutlinedButton(
        onClick = { showPicker = true },
        modifier = modifier.fillMaxWidth(),
    ) {
        Icon(
            Icons.Filled.DateRange,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = stringResource(R.string.session_date_value, formatDay(epochDay, calendar)),
            modifier = Modifier.padding(start = 8.dp),
        )
    }

    if (showPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = epochDay * MILLIS_PER_DAY,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= todayEpochDay * MILLIS_PER_DAY

                override fun isSelectableYear(year: Int): Boolean =
                    year <= LocalDate.now().year
            },
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { millis ->
                            onDateChange(Math.floorDiv(millis, MILLIS_PER_DAY))
                        }
                        showPicker = false
                    },
                ) { Text(stringResource(R.string.action_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        ) {
            DatePicker(state = state, showModeToggle = false)
        }
    }
}
