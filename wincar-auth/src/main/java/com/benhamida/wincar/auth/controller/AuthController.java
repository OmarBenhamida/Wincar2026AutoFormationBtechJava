package com.benhamida.wincar.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.benhamida.wincar.auth.clientApi.TransverseRestClient;
import com.benhamida.wincar.auth.entity.AuthResponse;
import com.benhamida.wincar.auth.entity.User;
import com.benhamida.wincar.auth.model.Collaborateur;
import com.benhamida.wincar.auth.repository.UserRepository;
import com.benhamida.wincar.auth.service.JwtService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
	private final TransverseRestClient transverseRestClient;
    private final JwtService jwtService;
    
    @PostMapping("/login")
    
   
    public ResponseEntity<AuthResponse> login(@RequestBody User request) {
    	
    	System.out.println("ENTREE");
    	
    	Collaborateur collab = transverseRestClient.findCollaborateurByUsername(request.getUsername());
 
    	 if (collab == null) {
    	        return ResponseEntity.status(404).body(null);
    	    }

        if (!encoder.matches(request.getPassword(), collab.getPassword())) {
            return ResponseEntity.status(401).build();
        }

        String token = jwtService.generateToken(collab);
        
        System.out.println(token);
        return ResponseEntity.ok(new AuthResponse(token));
        
        
    }


    

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody User user) {
        user.setPassword(encoder.encode(user.getPassword()));
        userRepository.save(user);
        return ResponseEntity.ok("User registered");
    }

    @GetMapping("/test")
    public ResponseEntity<String> securedEndpoint() {
        return ResponseEntity.ok("You are authenticated");
    }
}

