package com.ipia.assignment.DTO;

import com.ipia.assignment.Entity.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class PaymentRequest {
    @NotNull(message = "주문 ID는 필수입니다.")
    private Long orderId;

    private int price;
    @NotNull(message = "결제 수단은 필수입니다.")
    private PaymentMethod method;
}
