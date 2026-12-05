package com.trainbooking.mapper;

import com.trainbooking.dto.response.PaymentResponse;
import com.trainbooking.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(target = "paymentId", source = "id")
    @Mapping(target = "pnr", source = "booking.pnr")
    PaymentResponse toResponse(Payment payment);
}