package com.codewithmosh.store.authentication;

import com.codewithmosh.store.users.UserPrincipal;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@AllArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);    //Pass the request to the next filter in the chain without creating an authentication object because it is unauthenticated, at this point spring security will kick in and the target endpoint is protected, spring will deny access, I CANNOT throw error at this point because a user with invalid token or no token wants to access a permitAll() endpoint like login, I must allow it!
            return;
        }

        String token = authHeader.replace("Bearer ", "");
        Jwt jwt = jwtService.parseToken(token);
        if (jwt == null || jwt.isExpired()) {
            filterChain.doFilter(request, response);
            return;
        }

        UserPrincipal principal = new UserPrincipal(jwt.getId(), jwt.getEmail(), jwt.getRole());
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                principal,
                null,   //when presenting an authenticated user, we must not show the pwd
                List.of(new SimpleGrantedAuthority("ROLE_" + principal.role().name()))
        );

        //Attaching some additional metadata about the request to the authenticated object
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        //SecurityContextHolder stores information about the current authenticated user, and we can get access to the current user
        SecurityContextHolder.getContext().setAuthentication(authentication);
        filterChain.doFilter(request, response);
    }
}
/*
🔄 The Complete Flow: From Request to Controller
Let's trace a request to a protected endpoint (e.g., GET /orders) that requires authentication.

Phase 1: The Arrival 📨
Client: Sends request GET /orders with header Authorization: Bearer xyz123.
Tomcat: Receives request, creates a Thread, and starts the Filter Chain.

Phase 2: Your Custom Filter (The Identification) 🆔
JwtAuthenticationFilter runs:
Extracts "xyz123".
Validates it with JwtService.
Extracts email "user@example.com".
Creates UsernamePasswordAuthenticationToken (Principal: "user@example.com", Authenticated: true).
CRITICAL STEP: SecurityContextHolder.getContext().setAuthentication(token); -> The user is now legally inside the system's memory for this thread.
Calls filterChain.doFilter(request, response); -> Passes the baton.

Phase 3: The "Passive" Filters 🏃
Spring Standard Filters run:
Filters like CorsFilter or ExceptionTranslationFilter run. They don't touch the authentication, they just pass the request along.

Phase 4: The Authorization Filter (The Guard) 👮
AuthorizationFilter runs (Last line of defense):
It looks at the URL: /orders.
It looks at your config: .anyRequest().authenticated().
It asks the SecurityContextHolder: "Do we have an authenticated user in the locker?"
Answer: "Yes, we have 'user@example.com'."
Decision: ACCESS GRANTED. ✅
Calls filterChain.doFilter.

Phase 5: The Controller (The Destination) 🎯
OrderController runs:
The getOrder() method executes.
If you need the user's email here, you can even ask SecurityContextHolder again!
Returns the JSON response.

Phase 6: Cleanup 🧹
Response sent: The response goes back up the chain.
Thread Cleared: Crucially, after the response is sent, Spring's SecurityContextPersistenceFilter
(or typically the container logic in stateless setups) ensures the ThreadLocal is cleared so user data doesn't leak to the next request processed by this thread.

*/
/*
When a request arrive with an API endpoint that needs authentication (see SecurityConfig),
We want to check if it has a valid JWT, if yes continue to the controller, if not stop it with error
*/
