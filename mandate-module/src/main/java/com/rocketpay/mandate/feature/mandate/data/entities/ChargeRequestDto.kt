package com.rocketpay.mandate.feature.mandate.data.entities

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
internal class ChargeRequestDto(
    @SerializedName("schedule") val schedule: MandateScheduleData,
    @SerializedName("mode") val mode: String,
    @SerializedName("reference_id") val referenceId: String? = null,
    @SerializedName("reference_type") val referenceType: String? = null
)