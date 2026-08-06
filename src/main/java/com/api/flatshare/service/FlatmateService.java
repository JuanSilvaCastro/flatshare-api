package com.api.flatshare.service;

import com.api.flatshare.model.Expense;
import com.api.flatshare.model.Flatmate;
import com.api.flatshare.repository.ExpenseRepository;
import com.api.flatshare.repository.FlatmateRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FlatmateService {
    private final FlatmateRepository flatmateRepository;
    private final ExpenseRepository expenseRepository;

    public FlatmateService(FlatmateRepository flatmateRepository, ExpenseRepository expenseRepository){
        this.flatmateRepository = flatmateRepository;
        this.expenseRepository = expenseRepository;
    }

    public Flatmate registerFlatmate(String name) {
        if(flatmateRepository.existsByName(name)) {
            throw new IllegalArgumentException("Flatmate " + name + " already exists.");
        }

        Flatmate newFlatmate = new Flatmate(name, 0.0);
        return flatmateRepository.save(newFlatmate);
    }

    public List<Flatmate> getFlatmates(){
        return flatmateRepository.findAll();
    }

    public Flatmate linkSecondaryId(Long id, Long secondaryId) {
        if (flatmateRepository.existsBySecondaryId(secondaryId)) {
            throw new IllegalArgumentException("Your account is already linked, delete the flatmate first.");
        }

        Optional<Flatmate> flatmateOptional = flatmateRepository.findById(id);
        if (flatmateOptional.isEmpty()) {
            throw new IllegalArgumentException("Flatmate not found.");
        }

        Flatmate flatmate = flatmateOptional.get();
        flatmate.setSecondaryId(secondaryId);
        flatmateRepository.save(flatmate);

        return flatmate;
    }

    public Flatmate deleteFlatmate(Long id){
        Optional<Flatmate> flatmateOptional = flatmateRepository.findById(id);

        if (flatmateOptional.isEmpty()) {
            throw new IllegalArgumentException("Flatmate not found");
        }

        Flatmate flatmate = flatmateOptional.get();

        if (Math.abs(flatmate.getBalance()) > 0.01){
            throw new IllegalArgumentException("Balance must be 0.0 to delete");
        }
        flatmateRepository.delete(flatmate);
        return flatmate;
    }

    public Expense addExpense(Long id, Double amount, String description) {
        Optional<Flatmate> payerOpt = flatmateRepository.findById(id);

        if (payerOpt.isEmpty()) {
            throw new IllegalArgumentException("Link your account first.");
        }
        Flatmate payer = payerOpt.get();

        List<Flatmate> flatmates = flatmateRepository.findAll();
        if (flatmates.isEmpty()) {
            throw new IllegalArgumentException("Flat empty.");
        }

        double roundedAmount = Math.round(amount * 100.0) / 100.0;
        Expense newExpense = new Expense(roundedAmount, description, payer);
        expenseRepository.save(newExpense);

        double baseSplit = Math.round((roundedAmount / flatmates.size()) * 100.0) / 100.0;
        double payerSplit = Math.round((roundedAmount - (baseSplit * (flatmates.size() - 1))) * 100.0) / 100.0;

        for (Flatmate f : flatmates) {
            if (f.getId().equals(payer.getId())) {
                double newBalance = f.getBalance() - payerSplit + roundedAmount;
                f.setBalance(Math.round(newBalance * 100.0) / 100.0);
            } else {
                double newBalance = f.getBalance() - baseSplit;
                f.setBalance(Math.round(newBalance * 100.0) / 100.0);
            }
        }
        flatmateRepository.saveAll(flatmates);

        return newExpense;
    }

    public List<Flatmate> closeTab(){
        List<Flatmate> flatmates = flatmateRepository.findAll();
        if(flatmates.isEmpty()){
            throw new IllegalArgumentException("There is no flatmates.");
        }
        for(Flatmate f : flatmates){
            f.setBalance(0.0);
        }
        flatmateRepository.saveAll(flatmates);
        return flatmates;
    }

    public List<Map<String, Object>> calculateDebts() {
        List<Flatmate> flatmates = flatmateRepository.findAll();

        List<Flatmate> creditors = new ArrayList<>();
        List<Flatmate> debtors = new ArrayList<>();
        Map<String, Double> tempBalances = new HashMap<>();

        for (Flatmate f : flatmates) {
            tempBalances.put(f.getName(), f.getBalance());
            if (f.getBalance() > 0.01) creditors.add(f);
            else if (f.getBalance() < -0.01) debtors.add(f);
        }

        List<Map<String, Object>> transactions = new ArrayList<>();

        int c = 0, d = 0;
        while (c < creditors.size() && d < debtors.size()) {
            Flatmate creditor = creditors.get(c);
            Flatmate debtor = debtors.get(d);

            double credit = tempBalances.get(creditor.getName());
            double debt = Math.abs(tempBalances.get(debtor.getName()));

            double amountToPay = Math.round(Math.min(credit, debt) * 100.0) / 100.0;

            tempBalances.put(creditor.getName(), Math.round((credit - amountToPay) * 100.0) / 100.0);
            tempBalances.put(debtor.getName(), Math.round(-(debt - amountToPay) * 100.0) / 100.0);

            if (amountToPay > 0.01) {
                Map<String, Object> transaction = new HashMap<>();
                transaction.put("from", debtor.getName());
                transaction.put("to", creditor.getName());
                transaction.put("amount", amountToPay);

                transactions.add(transaction);
            }

            if (tempBalances.get(creditor.getName()) < 0.01) c++;
            if (Math.abs(tempBalances.get(debtor.getName())) < 0.01) d++;
        }

        return transactions;
    }

    public Flatmate payUser(Long payerId, Long payeeId, Double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount to pay must be greater than 0.");

        Flatmate payer = flatmateRepository.findById(payerId)
                .orElseThrow(() -> new IllegalArgumentException("Payer not found."));

        Flatmate payee = flatmateRepository.findById(payeeId)
                .orElseThrow(() -> new IllegalArgumentException("Flatmate not found."));

        if (payer.getId().equals(payee.getId())) {
            throw new IllegalArgumentException("You can not pay yourself.");
        }

        double roundedAmount = Math.round(amount * 100.0) / 100.0;
        payer.setBalance(Math.round((payer.getBalance() + roundedAmount) * 100.0) / 100.0);
        payee.setBalance(Math.round((payee.getBalance() - roundedAmount) * 100.0) / 100.0);

        flatmateRepository.saveAll(Arrays.asList(payer, payee));
        return payee;
    }

    public Flatmate getFlatmateBySecondaryId(Long secondaryId) {
        return flatmateRepository.findBySecondaryId(secondaryId)
                .orElseThrow(() -> new IllegalArgumentException("Flatmate not found"));
    }

    public Flatmate getFlatmateByName(String name) {
        return flatmateRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("Flatmate not found"));
    }
}
