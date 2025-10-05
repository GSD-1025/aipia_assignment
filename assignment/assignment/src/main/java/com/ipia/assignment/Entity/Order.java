package com.ipia.assignment.Entity;

import com.ipia.assignment.Exception.InvalidOrderStatusException;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "ORDERS")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String content;

    private LocalDateTime orderDate;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    @OneToOne(mappedBy = "order", fetch = FetchType.LAZY)
    private Payment payment;


    public void cancel() {
        if (this.status == OrderStatus.PAID) {
            throw new InvalidOrderStatusException("지불이 완료된 주문은 취소할 수 없습니다.");
        }
        this.status = OrderStatus.CANCEL;
    }

    public void paid() {
        if (this.status == OrderStatus.PAID) {
            throw new InvalidOrderStatusException("이미 결제가 완료된 주문입니다.");
        }else if (this.status == OrderStatus.CANCEL) {
            throw new InvalidOrderStatusException("취소된 주문은 다시 결제할 수 없습니다.");
        }
        this.status = OrderStatus.PAID;
    }
}
