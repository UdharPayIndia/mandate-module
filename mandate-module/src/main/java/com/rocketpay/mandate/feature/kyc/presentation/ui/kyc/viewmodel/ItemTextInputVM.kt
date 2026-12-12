package com.rocketpay.mandate.feature.kyc.presentation.ui.kyc.viewmodel

import com.rocketpay.mandate.common.resourcemanager.ResourceManager
import com.rocketpay.mandate.R
import android.text.InputType
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import com.rocketpay.mandate.common.basemodule.common.presentation.adapter.RecyclerViewAdapter
import com.rocketpay.mandate.common.basemodule.common.presentation.utils.DataValidator
import com.rocketpay.mandate.feature.kyc.domain.entities.KycItemInputMeta
import com.rocketpay.mandate.feature.kyc.presentation.ui.kyc.statemachine.KycEvent
import com.rocketpay.mandate.feature.kyc.presentation.ui.kyc.statemachine.KycStateMachine

internal class ItemTextInputVM(
    private val kycItemInputMeta: KycItemInputMeta,
    private val itemClick: (KycEvent) -> Unit,
    private val onInputVerified: () -> Unit
): RecyclerViewAdapter.RecyclerViewItemViewModel  {

    private val dataValidator = DataValidator()
    private val inputMeta = kycItemInputMeta.meta
    private var inputValue :String = ""

    // Named by a label above it (item_labelled_text_input): the hint inside is a placeholder.
    // Otherwise (item_text_input) the hint is the field's only name and floats to its border
    val inputLabel = ObservableField<String>(labelOf(kycItemInputMeta).orEmpty())
    val inputHint = ObservableField<String>(placeholderOf(kycItemInputMeta) ?: inputMeta?.hint)
    // A person's name is typed as written; everything else here is a document number
    val inputType = ObservableInt(
        InputType.TYPE_CLASS_TEXT or if (kycItemInputMeta.name == KycStateMachine.PAN_NAME_KEY) {
            InputType.TYPE_TEXT_FLAG_CAP_WORDS
        } else {
            InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
        }
    )
    // Starts empty, not null: the clear button is hidden while there is nothing to clear
    val inputText = ObservableField<String>("")
    val inputError = ObservableField<String>("")

    init {
        if(!kycItemInputMeta.value.isNullOrEmpty()){
            onTextChanged(kycItemInputMeta.value ?: "")
        }
    }

    fun onTextChanged(value: CharSequence) {
        inputValue = value.toString()
        kycItemInputMeta.value = inputValue
        inputText.set(inputValue)
        if (dataValidator.isValidInput(inputValue, inputMeta?.regex)) {
            inputError.set(null)
        } else {
            inputError.set(inputMeta?.error)
        }
        onInputVerified.invoke()
    }

    fun onClearClick(){
        onTextChanged("")
    }

    companion object {
        /** The name shown above the field, or null when the field has only its floating hint. */
        fun labelOf(input: KycItemInputMeta): String? {
            val title = input.meta?.title?.takeIf { it.isNotEmpty() }
            return title ?: input.meta?.hint?.takeIf { placeholderOf(input) != null }
        }

        // The PAN step's fields have their name above them and a short placeholder inside. The
        // server sends that name as the hint alone ("Enter PAN number"), with no title
        private fun placeholderOf(input: KycItemInputMeta): String? {
            if (!input.meta?.title.isNullOrEmpty() || input.meta?.hint.isNullOrEmpty()) return null
            return when (input.name) {
                KycStateMachine.PAN_KEY -> R.string.rp_pan_number_placeholder
                KycStateMachine.PAN_NAME_KEY -> R.string.rp_name
                else -> null
            }?.let { ResourceManager.getInstance().getString(it) }
        }
    }

}