package com.api.flatshare.model;

import jakarta.persistence.*;

@Entity
public class Flatmate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = true)
    private Long secondaryId;

    @Column(unique = true)
    private String name;
    private Double balance = 0.0;

    protected Flatmate() {}

    public Flatmate(String name, Double balance){
        this.name= name;
        this.balance = balance;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Double getBalance() {return  balance;}
    public void setBalance(Double balance) {this.balance = balance;}
    public Long getSecondaryId() {return secondaryId;}
    public void setSecondaryId(Long secondaryId) { this.secondaryId = secondaryId;}
}