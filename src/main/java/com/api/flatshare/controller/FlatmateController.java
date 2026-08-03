package com.api.flatshare.controller;

import com.api.flatshare.model.Flatmate;
import com.api.flatshare.repository.FlatmateRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flatmates")
public class FlatmateController {

    private final FlatmateRepository repository;

    public FlatmateController(FlatmateRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Flatmate> getAllFlatmates() {
        return repository.findAll();
    }

    @PostMapping
    public Flatmate createFlatmate(@RequestBody Flatmate flatmate) {
        return repository.save(flatmate);
    }
}