package com.api.flatshare.service;

import com.api.flatshare.model.Expense;
import com.api.flatshare.model.Flatmate;
import com.api.flatshare.repository.ExpenseRepository;
import com.api.flatshare.repository.FlatmateRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FlatmateService {
    private final FlatmateRepository flatmateRepository;
    private final ExpenseRepository expenseRepository;

    public FlatmateService(FlatmateRepository flatmateRepository, ExpenseRepository expenseRepository){
        this.flatmateRepository = flatmateRepository;
        this.expenseRepository = expenseRepository;
    }

    public String registerFlatmate(String name){
        if(flatmateRepository.existsByName(name))
            return "Flatmate "+name+" already exists. ";
        Flatmate newFlatmate = new Flatmate();
        newFlatmate.setName(name);
        flatmateRepository.save(newFlatmate);
        return "Flatmate "+name+" successfully created";
    }

    public String showResume(){
        List<Flatmate> flatmates= flatmateRepository.findAll();
        if(flatmates.isEmpty())
            return "Flatmate list empty.";

        StringBuilder result = new StringBuilder();
        result.append("Resume: \n");
        for (Flatmate f: flatmates){
            result.append(f.getName()+": ");
            Double balance = f.getBalance();
            if(balance > 0){
                result.append("+"+balance+" (has paid "+balance+"€)\n");
            }
            else if(balance < 0){
                result.append(balance+" (owes "+Math.abs(balance)+"€)\n");
            }
            else{
                result.append(balance+" (it's up to date)\n");
            }
        }

        return result.toString();
    }

    public String linkSecondaryId(String name, Long secondaryId) {
        Optional<Flatmate> flatmateOptional = flatmateRepository.findByName(name);

        if (flatmateRepository.existsBySecondaryId(secondaryId)) {
            return "Your account is already linked, delete the flatmate first.";
        }

        if (flatmateOptional.isEmpty()) {
            return "Flatmate not found.";
        }

        Flatmate flatmate = flatmateOptional.get();
        flatmate.setSecondaryId(secondaryId);

        flatmateRepository.save(flatmate);

        return "Account linked to " + name + ".";
    }

    public String deleteFlatmate(String name){
        Optional<Flatmate> flatmateOptional = flatmateRepository.findByName(name);

        if (flatmateOptional.isEmpty()) {
            return "Flatmate not found.";
        }

        Flatmate flatmate = flatmateOptional.get();
        flatmateRepository.delete(flatmate);
        return "Flatmate "+name+" deleted.";
    }

    public String addExpense(Long secondaryId, Double amount, String description) {

        Optional<Flatmate> payerOptional = flatmateRepository.findBySecondaryId(secondaryId);

        if (payerOptional.isEmpty()) {
            return "Link your account first.";
        }
        Flatmate payer = payerOptional.get();

        List<Flatmate> allFlatmates = flatmateRepository.findAll();
        if (allFlatmates.isEmpty()) {
            return "Flat empty.";
        }

        Expense newExpense = new Expense();
        newExpense.setAmount(amount);
        newExpense.setDescription(description);

        newExpense.setFlatmate(payer);

        expenseRepository.save(newExpense);

        double splitAmount = amount / allFlatmates.size();

        for (Flatmate f : allFlatmates) {
            f.setBalance(f.getBalance() - splitAmount);

            if (f.getId().equals(payer.getId())) {
                f.setBalance(f.getBalance() + amount);
            }
        }

        flatmateRepository.saveAll(allFlatmates);

        return String.format("Flatmate %s paid %.2f€ for: %s\nEach one pays: %.2f€",
                payer.getName(), amount, description, splitAmount);
    }
}
