package com.BtechProject.controller;
import com.BtechProject.model.RecivedRequest;
import com.BtechProject.service.RecivedRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RecivedRequestController {

//    @Autowired
//    private RecivedRequestService service;
//
//    // GET all requests
//    @GetMapping("/admin/requests")
//    public List<RecivedRequest> getAll() {
//        return service.getAllRequests();
//    }
}
