package com.rocketpay.mandate.feature.kyc.presentation.ui.kyc.adapter

import com.rocketpay.mandate.R
import com.rocketpay.mandate.common.basemodule.common.presentation.adapter.RecyclerViewAdapter
import com.rocketpay.mandate.feature.kyc.domain.entities.KycItemInputMeta
import com.rocketpay.mandate.feature.kyc.presentation.ui.kyc.statemachine.KycEvent
import com.rocketpay.mandate.feature.kyc.presentation.ui.kyc.viewmodel.ItemDateInputVM
import com.rocketpay.mandate.feature.kyc.presentation.ui.kyc.viewmodel.ItemTextInputVM

internal class KycInputAdapter: RecyclerViewAdapter() {

    lateinit var itemClick: (KycEvent) -> Unit
    lateinit var onInputVerified: () -> Unit

    override fun getItemViewType(position: Int): Int {
        val input = list[position].any as KycItemInputMeta
        return when {
            ItemDateInputVM.isDate(input) -> R.layout.item_date_input_rp
            ItemTextInputVM.labelOf(input) != null -> R.layout.item_labelled_text_input_rp
            else -> R.layout.item_text_input_rp
        }
    }

    override fun getViewModel(position: Int): RecyclerViewItemViewModel {
        val input = list[position].any as KycItemInputMeta
        return if (ItemDateInputVM.isDate(input)) {
            ItemDateInputVM(input, itemClick, onInputVerified)
        } else {
            ItemTextInputVM(input, itemClick, onInputVerified)
        }
    }

    fun swapData(items: List<KycItemInputMeta>) {
        list.clear()
        list.addAll(items.map { RecyclerViewItem(it.type, it) })
        notifyDataSetChanged()
    }
}
