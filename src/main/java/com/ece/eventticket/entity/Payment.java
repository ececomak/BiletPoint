package com.ece.eventticket.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cardHolderName;

    private String maskedCardNumber;

    private BigDecimal amount;

    private LocalDateTime paymentDate;

    private String status;

    @OneToOne
    private Ticket ticket;
}