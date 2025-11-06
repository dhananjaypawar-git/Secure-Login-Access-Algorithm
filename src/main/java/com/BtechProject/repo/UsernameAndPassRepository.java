package com.BtechProject.repo;


import com.BtechProject.model.UsernameAndPass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsernameAndPassRepository extends JpaRepository<UsernameAndPass, Integer> {
    Optional<UsernameAndPass> findByUsername(String username);

}
