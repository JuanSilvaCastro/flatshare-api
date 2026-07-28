package com.JuanSilva.flatshare.controller;

import com.juansilva.flatshare.model.Flatmate;
import com.JuanSilva.flatshare.repository.FlatmateRepository;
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
        return repository.findAll(); // Busca en la base de datos y devuelve la lista
    }

    @PostMapping
    public Flatmate createFlatmate(@RequestBody Flatmate flatmate) {
        return repository.save(flatmate); // Lo guarda en la BD
    }
}