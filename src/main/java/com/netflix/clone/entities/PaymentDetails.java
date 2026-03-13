package com.netflix.clone.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "payment_details")
public class PaymentDetails {

    @Id
    @GeneratedValue
    private int id;

    @Column(name = "upi")
    private String upi;


}
