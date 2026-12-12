package com.rocketpay.mandate.feature.mandate.data.mapper

import com.rocketpay.mandate.feature.mandate.data.entities.CreateMandateDto
import com.rocketpay.mandate.feature.mandate.data.entities.CustomerDto
import com.rocketpay.mandate.feature.mandate.data.entities.MandateScheduleData
import com.rocketpay.mandate.feature.mandate.data.entities.PaymentDetailsDto
import com.rocketpay.mandate.feature.mandate.domain.entities.CreateMandate
import com.udharpay.kernel.kernelcommon.mapper.Mapper

internal class CreateMandateMapper : Mapper<CreateMandate, CreateMandateDto> {
    override fun map(source: CreateMandate): CreateMandateDto {
        return CreateMandateDto(
            customer = CustomerDto(source.customerDetail.name, source.customerDetail.mobileNumber),
            mode = source.mode.newValue,
            description = source.description,
            meta = source.meta,
            schedule = MandateScheduleData(
                amount = source.amount,
                approvalAmount = source.amount,
                installmentCount = source.installments,
                frequency = source.frequency,
                startDate = source.startAt,
                items = null
            ),
            referenceId = source.referenceId,
            referenceType = source.referenceType
        )
    }
}
