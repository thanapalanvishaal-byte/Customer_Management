package com.cms.model;

import lombok.*;

import javax.persistence.*;

@Entity
@Table(name = "mobile_number")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MobileNumber {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false, length = 20)
    private String number;
}
