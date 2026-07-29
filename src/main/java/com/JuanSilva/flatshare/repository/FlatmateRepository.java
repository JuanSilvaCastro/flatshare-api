package com.JuanSilva.flatshare.repository;

import com.JuanSilva.flatshare.model.Flatmate;
import org.springframework.data.jpa.repository.JpaRepository;


public interface FlatmateRepository extends JpaRepository<Flatmate, Long> {
}
