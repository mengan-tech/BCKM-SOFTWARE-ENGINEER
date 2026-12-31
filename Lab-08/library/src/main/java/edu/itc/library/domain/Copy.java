package edu.itc.library.domain;

import jakarta.persistence.*;

@Entity
public class Copy {
    @Id
    private String barcode;

    private String shelf;

    @Enumerated(EnumType.STRING)
    private CopyStatus status = CopyStatus.AVAILABLE;

    protected Copy() {}

    public Copy(String barcode, String shelf) {
        this.barcode = barcode;
        this.shelf = shelf;
        this.status = CopyStatus.AVAILABLE;
    }

    public String barcode() {
        return barcode;
    }

    public String shelf() {
        return shelf;
    }

    public CopyStatus status() {
        return status;
    }

    public void markOnLoan() {
        this.status = CopyStatus.ON_LOAN;
    }

    public void markLost() {
        this.status = CopyStatus.LOST;
    }
}