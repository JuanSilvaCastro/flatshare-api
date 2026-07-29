package com.JuanSilva.flatshare.controller;


import com.JuanSilva.flatshare.model.Expense;
import com.JuanSilva.flatshare.repository.ExpenseRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseRepository repository;

    public ExpenseController(ExpenseRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List getAllExpenses() {
        return repository.findAll();
    }

    @PostMapping
    public Expense createExpense(@RequestBody Expense expense) {
        return repository.save(expense);
    }
}