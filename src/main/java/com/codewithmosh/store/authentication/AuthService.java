package com.codewithmosh.store.authentication;

import com.codewithmosh.store.users.User;
import com.codewithmosh.store.users.UserPrincipal;
import com.codewithmosh.store.users.UserRepository;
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
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        return userRepository.findById(principal.id()).orElseThrow();
    }
}
