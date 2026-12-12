package com.rocketpay.mandate.feature.mandate.domain.entities

import com.rocketpay.mandate.feature.mandate.data.entities.ClientMetaData
import com.rocketpay.mandate.feature.mandate.data.entities.VariableScheduleData

internal data class CreateMandate(
    val amount: Double,
    val mode: PaymentMethod,
    val installments: Int?,
    val variableScheduleData: List<VariableScheduleData>?,
    val description: String,
    val startAt: String,
    val customerDetail: CustomerDetail,
    val frequency: String,
    val referenceId: String?,
    val referenceType: String?,
    val meta: ClientMetaData?
)
