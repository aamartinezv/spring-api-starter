package com.codewithmosh.store.services;

import com.codewithmosh.store.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

//UserDetailsService is needed by DaoAuthenticationProvider, see IMG in config
@AllArgsConstructor
@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
         var user = userRepository.findByEmail(email).orElseThrow(
                () -> new UsernameNotFoundException("User not found"));

        //UserDetails is an interface and User is a pre-defined class that implements that interface (User is not the one in our entity)
        return new User(
                user.getEmail(),
                user.getPassword(),
                Collections.emptyList() //empty authorities
        );
    }
}
