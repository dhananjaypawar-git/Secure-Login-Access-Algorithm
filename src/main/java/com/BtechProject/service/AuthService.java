package com.BtechProject.service;

import com.BtechProject.controller.AuthController;
import com.BtechProject.model.UsernameAndPass;
import com.BtechProject.repo.UsernameAndPassRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;
import java.util.Optional;



@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsernameAndPassRepository repository;

    public Optional<UsernameAndPass> authenticate(String username, String password) {
        if (username == null || password == null) return Optional.empty();
        String uname = username.trim();
        String p = password; // don't trim password blindly if spaces are allowed in your app
        return repository.findByUsername(uname)
                .filter(user -> user.getPassword().equals(p));
    }

    public boolean matchUsernameAndPassword(String username, String password) {
        if (username == null || password == null) return false;
        String uname = username.trim();
        String p = password;
        boolean res = repository.findByUsername(uname)
                .map(user -> user.getPassword().equals(p))
                .orElse(false);

        // debug logs (ok for local debug only)
        System.out.println("matchUsernameAndPassword -> username: '" + uname + "', result: " + res);
        return res;
    }

    public void getUP() {
    }
}