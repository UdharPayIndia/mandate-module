package com.rocketpay.mandate.feature.mandate.data.entities

import androidx.annotation.Keep
import androidx.room.Ignore
import com.google.gson.annotations.SerializedName

@Keep
internal data class CreateMandateDto(
	@SerializedName("mode")
	val mode: String,

	@SerializedName("description")
	val description: String,

	@SerializedName("customer")
	val customer: CustomerDto,

	@SerializedName("reference_id")
	val referenceId: String?,

	@SerializedName("reference_type")
	val referenceType: String?,

	@SerializedName("schedule")
	val schedule: MandateScheduleData?,

	@SerializedName("client_meta")
	val meta: ClientMetaData?,

	@SerializedName("time_zone")
	val timeZone: String = "Asia/Kolkata"
)

@Keep
internal class MandateScheduleData(
	@SerializedName("amount")
	val amount: Double,

	@SerializedName("approval_amount")
	var approvalAmount: Double,

	@SerializedName("frequency")
	val frequency: String,

	@SerializedName("start_date")
	val startDate: String,

	@SerializedName("installment_count")
	val installmentCount: Int?,

	@SerializedName("items")
	val items: List<VariableScheduleData>? = null
): java.io.Serializable

@Keep
internal class VariableScheduleData(
	@SerializedName("due_date")
	var dueDate: String,

	@SerializedName("installment_amount")
	var installmentAmount: Double,

	@Ignore
	@SerializedName("installment_count")
	val installmentCount: Int? = null
): java.io.Serializable

@Keep
internal class ClientMetaData(
	@SerializedName("penalty_meta") val penaltyMetaDto: PenaltyMetaDto?,
)

@Keep
internal class MetaData(
	@SerializedName("charges") val charges: ChargeResponseDto?,
	@SerializedName("self_checkout") val selfCheckoutDto: SelfCheckoutDto?,
	@SerializedName("penalty_meta") val penaltyMetaDto: PenaltyMetaDto?,
	@SerializedName("sub_state_reason") val subStateReason: String?,
	@SerializedName("sub_state_timestamp") val subStateTimestamp: Long?
)

@Keep
internal class PenaltyMetaDto(
	@SerializedName("enabled") val isEnabled: Boolean?,
	@SerializedName("is_auto") val isAuto: Boolean?,
	@SerializedName("amount_in_rs") val amountInRs: Double?
)

@Keep
internal class SelfCheckoutDto(@SerializedName("QR") val qr: QrData?)

@Keep
internal class QrData(@SerializedName("auth_data") val authData: AuthData?)

@Keep
internal class AuthData(@SerializedName("qr_data") val qrData: String?)