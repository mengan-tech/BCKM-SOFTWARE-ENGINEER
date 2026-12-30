package edu.itc.library.domain;

public interface PaymentGateway {
    Receipt charge(Money amount, String token);
}