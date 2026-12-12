package com.rocketpay.mandate.common.basemodule.common.presentation.utils

import android.app.DatePickerDialog
import android.content.Context
import android.content.DialogInterface
import com.rocketpay.mandate.R
import com.rocketpay.mandate.common.resourcemanager.ResourceManager
import java.util.*

internal object DatePickerUtils {

    private const val DATE_OF_BIRTH_START_YEARS_BACK = 18

    /**
     * A date-of-birth picker: no day after today can be picked. [selectedDate] and the date
     * handed to [action] are yyyy-MM-dd.
     */
    fun showDateOfBirthPicker(context: Context, selectedDate: String = "", title: String? = null, action: (String) -> Unit) {
        // Nothing picked yet: open on an adult's birth year rather than on today, so the year
        // wanted is a short scroll away
        val startDate = selectedDate.ifEmpty {
            Calendar.getInstance().apply { add(Calendar.YEAR, -DATE_OF_BIRTH_START_YEARS_BACK) }.toPickerDate()
        }
        showDatePicker(
            context,
            maxDate = Calendar.getInstance().toPickerDate(),
            date = startDate,
            addRemoveButton = false,
            title = title
        ) { date, _ ->
            date?.let { action(it) }
        }
    }

    // Dates are re-ordered as text, never parsed: parsing a bare date drags a time zone in,
    // and near midnight that can move it to the day before

    /** dd/MM/yyyy to the picker's yyyy-MM-dd; empty when there is no usable date. */
    fun toPickerDate(value: String?): String {
        val parts = value.orEmpty().split("/")
        return if (parts.size == 3 && parts[2].length == 4) {
            "${parts[2]}-${parts[1].padStart(2, '0')}-${parts[0].padStart(2, '0')}"
        } else {
            ""
        }
    }

    /** The picker's yyyy-MM-dd to dd/MM/yyyy. */
    fun fromPickerDate(pickedDate: String): String {
        val parts = pickedDate.split("-")
        return if (parts.size == 3) {
            "${parts[2]}/${parts[1]}/${parts[0]}"
        } else {
            ""
        }
    }

    /** The picker's yyyy-MM-dd as the merchant reads it, dd-MM-yyyy; empty when there is no date. */
    fun toDisplayDate(pickedDate: String?): String {
        val parts = pickedDate.orEmpty().split("-")
        return if (parts.size == 3 && parts[0].length == 4) {
            "${parts[2]}-${parts[1]}-${parts[0]}"
        } else {
            ""
        }
    }

    private fun Calendar.toPickerDate(): String {
        return DateUtils.getDate(get(Calendar.YEAR), get(Calendar.MONTH) + 1, get(Calendar.DAY_OF_MONTH))
    }


    fun showDatePicker(context: Context, maxDate: String = "", date: String = "", minDate: String = "", addRemoveButton: Boolean = true, title: String? = null, onCancel: (() -> Unit)? = null, action: (String?, Long?) -> Unit) {
        val calendar = Calendar.getInstance()
        var maxDateInMiles = 0L
        var minDateInMiles = 0L

        if (maxDate.isNotEmpty()) {
            calendar.set(maxDate.subSequence(0, 4).toString().toInt(), maxDate.subSequence(5, 7).toString().toInt() - 1, maxDate.subSequence(8, 10).toString().toInt())
            maxDateInMiles = calendar.timeInMillis
        }

        if (date.isNotEmpty()) {
            calendar.set(date.subSequence(0, 4).toString().toInt(), date.subSequence(5, 7).toString().toInt() - 1, date.subSequence(8, 10).toString().toInt())
        }

        val mDatePicker = DatePickerDialog(
            context, R.style.RpMyCalendar, { _, year, month, dayOfMonth ->
                action(DateUtils.getDate(year, month + 1, dayOfMonth), DateUtils.getMilliSecondsFromYearMonthDate(year, month, dayOfMonth))
            },
            calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
        )
        if (addRemoveButton) {
            mDatePicker.setButton(DialogInterface.BUTTON_NEUTRAL, ResourceManager.getInstance().getString(R.string.rp_remove)) { _, _ -> action(null, null) }
        }

        mDatePicker.setOnCancelListener { onCancel?.invoke() }

        if (!title.isNullOrEmpty()) {
            mDatePicker.setTitle(title)
        }

        if (maxDate.isNotEmpty()) {
            mDatePicker.datePicker.maxDate = maxDateInMiles
        }

        if (minDate.isNotEmpty()) {
            calendar.set(minDate.subSequence(0, 4).toString().toInt(), minDate.subSequence(5, 7).toString().toInt() - 1, minDate.subSequence(8, 10).toString().toInt())
            minDateInMiles = calendar.timeInMillis
        }

        if (minDate.isNotEmpty()) {
            mDatePicker.datePicker.minDate = minDateInMiles
        }

        mDatePicker.show()
    }
}