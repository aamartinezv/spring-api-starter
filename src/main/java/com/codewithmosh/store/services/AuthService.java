package com.codewithmosh.store.services;

import com.codewithmosh.store.entities.User;
import com.codewithmosh.store.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthService {
    private final UserRepository userRepository;

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); //get the authentication object created in JwtAuthenticationFilter after validation ok
        Object principal = authentication.getPrincipal(); //Object because Principle can be a User Object or Email or ID of the authenticated user as we chose to store in our case, see JwtAuthenticationFilter
        Long userId = (Long)principal;
        return userRepository.findById(userId).orElseThrow();
    }
}
