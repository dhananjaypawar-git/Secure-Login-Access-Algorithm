package com.BtechProject.repo;


import com.BtechProject.model.Allowedips;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InfoRepo extends JpaRepository<Allowedips,Integer> {
}
