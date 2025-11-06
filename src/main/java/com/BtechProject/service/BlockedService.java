package com.BtechProject.service;


import com.BtechProject.model.BlockedIp;
import com.BtechProject.repo.BlockedIpRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BlockedService {
    @Autowired
    BlockedIpRepository blockedIpRepository;

    public List<BlockedIp> getAllIps() {
        System.out.println(blockedIpRepository.findAll());
       return blockedIpRepository.findAll();
    }
}
