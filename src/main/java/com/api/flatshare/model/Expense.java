package com.api.flatshare.model;

import jakarta.persistence.*;

@Entity
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;
    private Double amount;

    @ManyToOne
    @JoinColumn(name = "flatmate_id")
    private Flatmate flatmate;

    protected Expense() {
    }


    public Expense(Double amount, String description, Flatmate flatmate) {
        this.amount = amount;
        this.description = description;
        this.flatmate = flatmate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public Flatmate getFlatmate() { return flatmate; }
    public void setFlatmate(Flatmate flatmate) { this.flatmate = flatmate; }
}