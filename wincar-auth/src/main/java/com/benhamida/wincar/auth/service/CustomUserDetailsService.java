package com.benhamida.wincar.auth.service;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.benhamida.wincar.auth.clientApi.TransverseRestClient;
import com.benhamida.wincar.auth.model.Collaborateur;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final TransverseRestClient transverseRestClient;

    public CustomUserDetailsService(TransverseRestClient transverseRestClient) {
        this.transverseRestClient = transverseRestClient;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Collaborateur user = transverseRestClient.findCollaborateurByUsername(username);
        if (user == null || "Pas disponible".equals(user.getUsername())) {
            throw new UsernameNotFoundException("User not found: " + username);
        }

        return new User(user.getUsername(), user.getPassword(), List.of(new SimpleGrantedAuthority(user.getRole())));
    }
}

