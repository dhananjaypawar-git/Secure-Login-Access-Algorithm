package com.BtechProject.controller;


import com.BtechProject.AllowedUserDTO;
import com.BtechProject.service.InfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class adminController {
    @Autowired
    InfoService infoService;
//
//    // GET → For Allowed Users section
//    @GetMapping("/admin/allowed-users")
//    public List<AllowedUserDTO> getAllowedUsers() {
//         List<AllowedUserDTO> obj=infoService.getAllAllowedUsers();
//       return obj;
//    }



}
