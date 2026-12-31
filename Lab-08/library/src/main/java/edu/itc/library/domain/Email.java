package edu.itc.library.domain;

import jakarta.persistence.Embeddable;
import java.util.Objects;

@Embeddable
public record Email(String address) {
    public Email {
        Objects.requireNonNull(address, "address must not be null");
    }
}