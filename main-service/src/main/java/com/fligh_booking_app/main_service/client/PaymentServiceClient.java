package com.fligh_booking_app.main_service.client;

import com.fligh_booking_app.main_service.dto.PaymentRequestDto;
import com.fligh_booking_app.main_service.dto.PaymentResponse;
import com.fligh_booking_app.main_service.dto.RefundRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-service", url = "${payment.service.base-url}", fallback = PaymentServiceFallback.class)
public interface PaymentServiceClient {

    @PostMapping("/api/payments/process")
    PaymentResponse processPayment(@RequestBody PaymentRequestDto paymentRequestDto);

    @PostMapping("/api/payments/refund")
    PaymentResponse refund(@RequestBody RefundRequestDto requestDto);
}
