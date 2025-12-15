package com.codewithmosh.store.controllers;

import com.codewithmosh.store.config.JwtConfig;
import com.codewithmosh.store.dtos.JwtResponse;
import com.codewithmosh.store.dtos.LoginRequest;
import com.codewithmosh.store.dtos.UserDto;
import com.codewithmosh.store.entities.User;
import com.codewithmosh.store.mappers.UserMapper;
import com.codewithmosh.store.repositories.UserRepository;
import com.codewithmosh.store.services.Jwt;
import com.codewithmosh.store.services.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final JwtConfig jwtConfig;
    /*
        UsernamePasswordAuthenticationToken implements Authentication(I) and has 2 constructors.
        We use the 2 args constructor for unauthenticated or anonymous users (login) and
        We use the 3 args constructor for authenticated users which take additionally its roles if present (See JwtAuthenticationFilter)
    */
    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(               //dto
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response) { //It is not a Spring bean you create yourself, The Servlet container (Tomcat, Jetty, Undertow) creates it automatically for each HTTP request, Spring injects it into your controller method if you declare it as a parameter.

        Authentication unauthenticatedToken = new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword());
        authenticationManager.authenticate(unauthenticatedToken);

        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();
        Jwt accessToken = jwtService.generateAccessToken(user);
        Jwt refreshToken = jwtService.generateRefreshToken(user);

        //see img in services
        Cookie cookie = new Cookie("refreshToken", refreshToken.toString());
        cookie.setHttpOnly(true); //can no longer be access by JS
        cookie.setPath("/auth/refresh"); //See notes below important; Path defines which URLs the cookie is sent to by the browser to the backend server, "/" means the cookie is sent to every request on your domain (all paths/routes on the server), If you set a more specific path, e.g. "/auth", the browser will only send the cookie to URLs starting with /auth.
        cookie.setMaxAge(jwtConfig.getRefreshTokenExpiration()); //The cookie age refers to how long a cookie is valid before the browser automatically deletes it, If you don’t set Max-Age or Expires, the cookie becomes a session cookie, The browser only stores a cookie when it receives Set-Cookie from the server
        cookie.setSecure(true); //will only be sent over https connection
        response.addCookie(cookie);

        return ResponseEntity.ok(new JwtResponse(accessToken.toString())); // ResponseEntity only sets the body and status of the HTTP response, It cannot directly set cookies! we need low level access, so we use HttpServletResponse, low-level Servlet API to manipulate the raw response (headers, cookies, etc.)
    }

    @PostMapping("/refresh")
    public ResponseEntity<JwtResponse> refresh(@CookieValue(value = "refreshToken") String refreshToken) {

        Jwt jwt = jwtService.parseToken(refreshToken);
        if (jwt == null || jwt.isExpired())
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        User user = userRepository.findById(jwt.getUserId()).orElseThrow();
        Jwt accessToken = jwtService.generateAccessToken(user);
        return ResponseEntity.ok(new JwtResponse(accessToken.toString()));
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); //get the authentication object created in JwtAuthenticationFilter after validation ok
        Object principal = authentication.getPrincipal(); //Object because Principle can be a User Object or Email or ID of the authenticated user as we chose to store in our case, see JwtAuthenticationFilter
        Long userId = (Long)principal;

        User user = userRepository.findById(userId).orElseThrow();
        return ResponseEntity.ok(userMapper.toDto(user));
    }

    //BadCredentialsException is thrown automatically if the username or password are incorrect, it is pre-created, and caught by this annotation method
    //We are creating this exception handler because AuthenticationManager is sending 403 instead of 401 in case of invalid credentials, we need to return 401 instead
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Void> handleBadCredentialsException() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
/*
1️⃣ Login step

- User sends username + password to /login (POST).
- Server validates credentials and responds with:
- Access token (short-lived, e.g., 5–15 min)
- Refresh token (long-lived, e.g., 7 days)
- The refresh token is usually sent as a HttpOnly cookie, so the browser stores it automatically.

2️⃣ Access token expiration

- After some time, the access token expires.
- Instead of making the user log in again via POST /login with username and password in the request body,
the app can call the refresh endpoint to obtain a new access token.

3️⃣ Refresh token flow

- Browser automatically sends the cookie containing the refresh token in the request headers.
This only happens if the request URL matches the cookie’s Path and Domain (e.g., Path=/auth/refresh).
- Server validates the refresh token and issues a new access token.
- User continues using the app without re-entering username/password.

✅ Key benefits

Better security – access token is short-lived, so even if stolen it expires quickly.
No repeated login – users don’t have to type credentials all the time.
HttpOnly cookie – cannot be accessed by JavaScript, reducing XSS risk.
Central control – server can revoke refresh tokens anytime to log users out.
*/
/*
Cookie:
-------
How it works

1.Cookies are automatically stored by the browser when the server sends a Set-Cookie header in the
HTTP response. The browser then automatically includes those cookies in each HTTP requests to the same
domain, as long as the request matches the cookie’orders_order_items rules (such as Path, Domain, Secure, and SameSite).

Once the server sets a cookie in the browser, the browser automatically includes it in requests that
match the cookie’orders_order_items rules.
You don’t need to manually add it to headers like Authorization: Bearer <token>.

2.Path controls where it’orders_order_items sent

If you set: cookie.setPath("/auth/refresh");
→ The browser only sends this cookie when the request URL starts with /auth/refresh.
Requests to other endpoints (like /me, /carts) will not include this cookie.

3. Why this matters for refresh tokens

Refresh tokens are sensitive.
You only want them sent to the endpoint that handles token refreshing (/auth/refresh)
This reduces risk of the token being sent unnecessarily.

 */
/*
1. 🔑 What is the Authentication Object?
The Authentication interface is the single, core object in Spring Security that represents who the current principal is.
It is a generic container that stores all necessary information about a user'orders_order_items identity and their level of access.

A single Authentication object can represent two different things depending on the state of the request:

| **State**                 | **Purpose of the Authentication Object**                                                           | **Key Fields**                                                                                                 |
| ------------------------- | -------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------- |
| **BEFORE Authentication** | Used as an **input/request** object by the `AuthenticationManager` or an `AuthenticationProvider`. | Contains **raw credentials** (e.g., username/password, or unverified token).                                   |
| **AFTER Authentication**  | Used as a **result/proof** object stored in the `SecurityContext`.                                 | Contains the **verified identity**, **authorities (roles/permissions)**, and usually a **nullified password**. |

Key Properties of the Authentication Interface:
getPrincipal(): The verified identity (usually the actual UserDetails object, or the verified username).

getCredentials(): The proof of identity (the password or token). This is often cleared (set to null) after successful authentication for security.

getAuthorities(): A collection of GrantedAuthority objects, which represent the user'orders_order_items roles or permissions (e.g., ROLE_ADMIN, read_scope).

isAuthenticated(): A boolean flag that confirms whether the credentials have been verified. This is the ultimate check for access.

2. 🛡️ Role of UsernamePasswordAuthenticationToken
UsernamePasswordAuthenticationToken is the standard concrete implementation of the Authentication interface specifically designed
for username and password-based login (like form login or HTTP Basic).

It serves two distinct roles in the authentication flow:

Role A: The Unauthenticated Request Token (Input)
This is the object your application creates and passes to the AuthenticationManager.

How it'orders_order_items created:

Java

// 1. Client sends username and password.
String username = "user123";
String password = "password";

// 2. You create the UN-AUTHENTICATED token containing the raw input.
Authentication unauthenticatedToken =
    new UsernamePasswordAuthenticationToken(username, password);

// 3. This token is passed to the AuthenticationManager for verification.
In this initial state, the isAuthenticated() flag of this token is false. It is a simple data container holding the login request data.

Role B: The Authenticated Result Token (Output)
This is the object returned by the AuthenticationManager after successful verification.

How it'orders_order_items created:

The AuthenticationProvider (e.g., DaoAuthenticationProvider) receives the unauthenticated token.

It verifies the username against a database (via UserDetailsService) and checks the password.

If successful, it creates a new UsernamePasswordAuthenticationToken.

The new, authenticated token will look like this:

isAuthenticated(): true

getPrincipal(): Contains the fully loaded UserDetails object.

getCredentials(): Set to null (or a secure empty string).

getAuthorities(): Contains the user'orders_order_items roles/permissions loaded from the database.

This final, verified Authentication object is then stored in the SecurityContextHolder, making the user officially logged in for the rest of the request.

3. The Full Spring Security Flow (Where it Fits)
Here is how the token fits into the entire request lifecycle:

Filter Intercepts: An authentication filter (e.g., UsernamePasswordAuthenticationFilter or your custom token filter) intercepts the request.

Filter Creates Input: The filter extracts the username/password (or token string) and creates an unauthenticated UsernamePasswordAuthenticationToken (Role A).

Delegation: The filter calls authenticationManager.authenticate(unauthenticatedToken).

Verification: The AuthenticationManager finds the correct AuthenticationProvider to handle the UsernamePasswordAuthenticationToken. The provider checks the credentials.

Success: The provider returns a new, authenticated UsernamePasswordAuthenticationToken (Role B).

Context Storage: The filter takes the authenticated token and stores it:

Java

SecurityContextHolder.getContext().setAuthentication(authenticatedToken);
Access: Subsequent components, like the AuthorizationFilter and the controller, access the SecurityContextHolder to determine who the user is and what they are allowed to do.
*/
/*
This works but no need for it, we must use the AuthenticationManager, see the img in config package
    @RestController
    @RequestMapping("/auth")
    @AllArgsConstructor
    public class AuthController {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;

        @PostMapping("/login")
        public ResponseEntity<Void> login(@Valid @RequestBody LoginRequest request) {

            User user = userRepository.findByEmail(request.getEmail()).orElse(null);
            if (user == null)
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

            if (!passwordEncoder.matches(request.getPassword(), user.getPassword()))
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

            return ResponseEntity.ok().build();
        }
    }
*/