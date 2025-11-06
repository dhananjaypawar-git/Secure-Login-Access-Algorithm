package com.BtechProject.service;

import com.BtechProject.AllowedUserDTO;
import com.BtechProject.model.Allowedips;
import com.BtechProject.repo.InfoRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class InfoService {
    @Autowired
    InfoRepo repo;


    // Fetch all allowed users
    public List<AllowedUserDTO> getAllAllowedUsers() {
        return repo.findAll().stream()
                .map(user -> new AllowedUserDTO(
                        user.getUsername(),
                        List.of(
                                user.getIp1() != null && !user.getIp1().isBlank() ? user.getIp1() : "NULL",
                                user.getIp2() != null && !user.getIp2().isBlank() ? user.getIp2() : "NULL",
                                user.getIp3() != null && !user.getIp3().isBlank() ? user.getIp3() : "NULL"
                        )
                ))
                .collect(Collectors.toList());
    }


//    public List<Allowedips> getUser(int id) {
//        return repo.findAllById(id);
//    }
}
