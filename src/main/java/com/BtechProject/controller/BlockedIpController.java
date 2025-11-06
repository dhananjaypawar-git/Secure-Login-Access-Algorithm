package com.BtechProject.controller;


import com.BtechProject.model.BlockedIp;
import com.BtechProject.service.BlockedService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class BlockedIpController {
    @Autowired
    BlockedService blockedService;


//    @GetMapping("/admin/blocked-users")
//    public List<BlockedIp> getAllIps(){
//       return blockedService.getAllIps();
//    }

}
