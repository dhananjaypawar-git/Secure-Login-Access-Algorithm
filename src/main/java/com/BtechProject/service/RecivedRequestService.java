package com.BtechProject.service;

import com.BtechProject.model.RecivedRequest;
import com.BtechProject.repo.RecivedRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecivedRequestService {
    @Autowired
    RecivedRequestRepository recivedRequestRepository;

    public List<RecivedRequest> getAllRequests() {
        System.out.println(recivedRequestRepository.findAll());
        return recivedRequestRepository.findAll();
    }
}
