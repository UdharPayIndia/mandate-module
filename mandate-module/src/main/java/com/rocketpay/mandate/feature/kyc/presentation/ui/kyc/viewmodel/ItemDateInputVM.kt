package com.rocketpay.mandate.feature.kyc.presentation.ui.kyc.viewmodel

import com.rocketpay.mandate.feature.kyc.presentation.ui.kyc.statemachine.KycStateMachine
import com.rocketpay.mandate.feature.kyc.domain.entities.KycInputTypeEnum
import com.rocketpay.mandate.common.basemodule.common.presentation.utils.DatePickerUtils
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import com.rocketpay.mandate.R
import com.rocketpay.mandate.common.basemodule.common.presentation.adapter.RecyclerViewAdapter
import com.rocketpay.mandate.feature.kyc.domain.entities.KycItemInputMeta
import com.rocketpay.mandate.feature.kyc.presentation.ui.kyc.statemachine.KycEvent
import com.rocketpay.mandate.common.resourcemanager.ResourceManager

/**
 * A date the merchant picks from a calendar. The input's value is kept the way it is submitted:
 * yyyy-MM-dd when the server's `format` asks for "YYYY-MM-DD", dd/MM/yyyy otherwise. It is always
 * shown as dd-MM-yyyy.
 */
internal class ItemDateInputVM(
    private val kycItemInputMeta: KycItemInputMeta,
    private val itemClick: (KycEvent) -> Unit,
    private val onInputVerified: () -> Unit
): RecyclerViewAdapter.RecyclerViewItemViewModel {

    private val inputMeta = kycItemInputMeta.meta
    private val submitsIsoDate = inputMeta?.format.equals(ISO_DATE_FORMAT, ignoreCase = true)

    private val title = inputMeta?.title?.takeIf { it.isNotEmpty() }
    private val typedDate = kycItemInputMeta.type != KycInputTypeEnum.Date.value

    // A picked date replaces the text inside the field, so the field's name goes above it. The
    // server may send that name as the hint alone ("Select Date of Birth"). For a date it sends
    // as a text input the hint describes typing ("Date of Birth (YYYY-MM-DD)"), which a picker
    // must not show: the date of birth takes the design's name, any other loses the "(…)" part
    private val label = title ?: when {
        !typedDate -> inputMeta?.hint.orEmpty()
        kycItemInputMeta.name == KycStateMachine.DOB_KEY ->
            ResourceManager.getInstance().getString(R.string.rp_select_date_of_birth)
        else -> inputMeta?.hint.orEmpty().substringBefore(" (")
    }
    private val placeholder = inputMeta?.hint?.takeIf { title != null && !typedDate && it.isNotEmpty() }
        ?: ResourceManager.getInstance().getString(R.string.rp_select_a_date)

    val inputLabel = ObservableField<String>(label)
    val labelVisibility = ObservableBoolean(label.isNotEmpty())
    val dateText = ObservableField<String>()

    init {
        showValue()
    }

    fun onDateClick() {
        itemClick(KycEvent.DateInputClick(label.ifEmpty { null }, pickerDate()) { pickedDate ->
            kycItemInputMeta.value = if (submitsIsoDate) pickedDate else DatePickerUtils.fromPickerDate(pickedDate)
            showValue()
            onInputVerified.invoke()
        })
    }

    /** The value as the picker's yyyy-MM-dd; empty when nothing is picked yet. */
    private fun pickerDate(): String = pickerDateOf(kycItemInputMeta, kycItemInputMeta.value)

    private fun showValue() {
        dateText.set(DatePickerUtils.toDisplayDate(pickerDate()).ifEmpty { placeholder })
    }

    companion object {
        private const val ISO_DATE_FORMAT = "YYYY-MM-DD"

        /**
         * A date input, or a text input the server gives a date format: the server sends the date
         * of birth as text, typed as YYYY-MM-DD, for app versions that have no date picker.
         */
        fun isDate(input: KycItemInputMeta): Boolean {
            return input.type == KycInputTypeEnum.Date.value || !input.meta?.format.isNullOrEmpty()
        }

        /** [value] of a date input as the picker's yyyy-MM-dd; empty when it is not a date. */
        fun pickerDateOf(input: KycItemInputMeta, value: String?): String {
            return if (input.meta?.format.equals(ISO_DATE_FORMAT, ignoreCase = true)) {
                value.orEmpty()
            } else {
                DatePickerUtils.toPickerDate(value)
            }
        }

        /** [value] of a date input the way it is shown, dd-MM-yyyy; as it is when not a date. */
        fun displayOf(input: KycItemInputMeta, value: String): String {
            return DatePickerUtils.toDisplayDate(pickerDateOf(input, value)).ifEmpty { value }
        }
    }
}
