package com.codewithmosh.store.config;

import com.codewithmosh.store.entities.Role;
import com.codewithmosh.store.filters.JwtAuthenticationFilter;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@AllArgsConstructor
public class SecurityConfig {

    private final UserDetailsService userDetailsService; //auto-injected with UserService Obj which was implemented in service package
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        //Hashing password alg
        return new BCryptPasswordEncoder(); //BCryptPasswordEncoder is an impl class of PasswordEncoder
    }

    //We have both PasswordEncoder and UserDetailService which was implemented using our UserService class, so we can create the Bean DaoAuthenticationProvider
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setPasswordEncoder(passwordEncoder());
        provider.setUserDetailsService(userDetailsService);
        return provider;
    }

    //See comments below
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        // Returns the AuthenticationManager Bean (obj) built by Spring,
        // which internally delegates to all registered AuthenticationProvider beans (like DaoAuthenticationProvider)
        // So we can use it in our Controller
        return config.getAuthenticationManager();
    }

    // Using stateless sessions (token-based authentication, e.g., JWT)
    // CSRF protection is disabled because it is only needed for stateful (cookie-based) sessions
    // Configure which endpoints are public and which require authentication
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.sessionManagement(c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(c -> c.disable())
                .authorizeHttpRequests(c -> c
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/carts/**").permitAll()
                        .requestMatchers("/admin/**").hasRole(Role.ADMIN.name()) //authenticated + Admin authorization
                        .requestMatchers(HttpMethod.POST, "/users").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/refresh").permitAll()
                        .requestMatchers(HttpMethod.POST, "/checkout/webhook").permitAll() //to be accessible by stripe to send its response after payment otherwise stripe has to log in which does not make sense!!!
                        .anyRequest().authenticated()) //anything else requires authentication but Spring Security doesn't care how you authenticate (by A session ID Used when the app is stateful. or JWT used when the app is stateless. but in our case, we specified STATELESS)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class) //SEE NOTES BELOW
                .exceptionHandling(c -> {
                    c.authenticationEntryPoint(
                            new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED));
                    c.accessDeniedHandler(((request, response, accessDeniedException) ->
                            response.setStatus(HttpStatus.FORBIDDEN.value())));
                });

        return http.build();
    }
}
/*
/error
......

Spring Boot Error Handling: The `/error` Endpoint
The `/error` endpoint is automatically created by Spring Boot's `BasicErrorController`.

Where it comes from: It's built into the `spring-boot-autoconfigure` dependency.
You do not define it in your controllers.

Why it's needed (and when it's used):

1. Catch-All Fallback: It is the final safety net for unhandled exceptions (e.g., `NullPointerException`, SQLIntegrityConstraintViolationException, ... layer errors).
2. The Process: When an exception is thrown that is not caught by an `@ExceptionHandler` (in a `@ControllerAdvice` e.g. GlobalExceptionHandler), the Servlet Container (like Tomcat) sees the crash and forwards the request to `/error`.
3. Security Issue: If `/error` is protected by `.anyRequest().authenticated()`, Spring Security checks the forwarded request and returns a 403 Forbidden (or 401), masking the true 500 or other error!!!
Why to `permitAll` it: You must add `.requestMatchers("/error").permitAll()` to your Security Chain to ensure that unhandled exceptions correctly return a 500 Internal Server Error status, rather than a misleading 403, which is critical for logging and monitoring.
 */
/*
✅ Why place JwtAuthenticationFilter before UsernamePasswordAuthenticationFilter?

Because in stateless JWT authentication, your filter must run early, before Spring’s built-in login filter, so that:

your JWT can authenticate the user

and the rest of the security chain sees the user as authenticated

without ever touching username/password login logic

Let’s break it down.

🔹 1. What UsernamePasswordAuthenticationFilter normally does

This built-in filter handles form login like:

POST /login
username=...
password=...


It reads the body, creates:

new UsernamePasswordAuthenticationToken(username, password)


and sends it to an AuthenticationManager to validate credentials.

But in your app:

You're not using form login.

You're using JWTs.

So this filter is irrelevant for your API.

But Spring still has it in the chain.

🔹 2. Why your JWT filter must run BEFORE it

Because:

✔ Your filter PRE-AUTHENTICATES the user

Before any other filter needs to know who the user is.

✔ Your filter sets the Authentication object in the SecurityContext

So later filters — especially AuthorizationFilter — will see a logged-in user.

✔ If it ran AFTER UsernamePasswordAuthenticationFilter

Spring would treat the request as unauthenticated and might:

trigger form login logic,

reject the request earlier,

or fail authorization before your JWT is even checked.

🔹 3. JWT authentication replaces login authentication

In stateless JWT systems:

No session

No stored login state

No form login

Only the JWT token authenticates every request

So your filter must intercept the request first, extract the token, validate it, and set:

SecurityContextHolder.getContext().setAuthentication(auth);


Once that is done:

All later filters treat the request as authenticated

UsernamePasswordAuthenticationFilter becomes irrelevant

Authorization decisions work cleanly

🔹 4. Visual chain

Putting your filter BEFORE:

[JwtAuthenticationFilter]   <-- you put it here
[UsernamePasswordAuthenticationFilter]
[AuthorizationFilter]
[Your Controller]


Correct order.
If it were AFTER, you'd get chaos:

user considered anonymous in some filters

unnecessary 403s

login filter triggering incorrectly

token never validated early enough

📌 Final Answer (simple)

We place JwtAuthenticationFilter before UsernamePasswordAuthenticationFilter because:

The JWT filter must authenticate the request BEFORE the rest of Spring Security runs.

Otherwise:

Spring sees the user as anonymous,

authorization fails,

and the JWT is never used correctly.
 */
/*
| Configuration                   | Token required? | Filter behavior                    | Access allowed?                          |
| ------------------------------- | --------------- | ---------------------------------- | ---------------------------------------- |
| `.permitAll()`                  | No              | Filter **runs but does not block** | Request allowed even if no/invalid token |
| `.anyRequest().authenticated()` | Yes             | Filter **must validate token**     | Request allowed **only if token valid**  |

For .authenticated(), you must set an authenticated Authentication object in
SecurityContextHolder for the request to pass.
see JwtAuthenticationFilter

Note:
.authenticated() doesn’t care what type of authentication is used. It just means the request must have a valid Authentication in the SecurityContext.
In many modern apps, yes, people use JWT tokens for stateless authentication, so .authenticated() effectively checks the JWT.

But it could also be:

Session-based (classic Spring Security login + session cookie)
Basic Auth (username/password in the Authorization header)
OAuth2 / OpenID Connect tokens
Any custom Authentication you define
⚡ Key point: .authenticated() is abstract — it only requires a valid Authentication.
JWT is just one common implementation.

 */
/*
1️⃣ What AuthenticationManager is

AuthenticationManager is the main interface Spring Security uses to authenticate users.
Your controller or authentication filter calls:

Authentication auth = authenticationManager.authenticate(
    new UsernamePasswordAuthenticationToken(email, password)
);

It doesn’t care about DaoAuthenticationProvider directly — it just knows “I have some providers under me, go check them.”

2️⃣ How it knows about your AuthenticationProvider

You defined:

@Bean
public AuthenticationProvider authenticationProvider() {
    DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
    provider.setPasswordEncoder(passwordEncoder());
    provider.setUserDetailsService(userDetailsService);
    return provider;
}

This bean is registered in the application context.
When Spring creates the default AuthenticationManager, it automatically finds all AuthenticationProvider beans in the context.
Internally, Spring uses ProviderManager (the default implementation of AuthenticationManager) and wires in all available providers:

AuthenticationManager (interface)
   └─ ProviderManager (implementation)
        ├─ DaoAuthenticationProvider  <- your bean
        └─ other providers if any

So when you call authenticate(), Spring delegates to all registered providers until one succeeds or all fail.

3️⃣ Why you use AuthenticationConfiguration
@Bean
public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
    return config.getAuthenticationManager();
}

AuthenticationConfiguration is provided by Spring.
config.getAuthenticationManager() returns the default AuthenticationManager built by Spring using all available AuthenticationProvider beans.
You don’t need to call authenticationProvider() manually — Spring already wires it automatically.
This bean is needed if you want to inject AuthenticationManager somewhere else (like your login controller)
 */
/*
    ALL ENDPOINTS ARE PUBLIC:

    http.sessionManagement(c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .csrf(c -> c.disable())
        .authorizeHttpRequests(c -> c.anyRequest().permitAll());

    '*' vs '**'

    * → matches one path segment only, does not cross /.
    Example: /carts/* matches /carts/1 but not /carts/1/items.

    ** → matches zero or more segments recursively, can cross /.
    Example: /carts/** matches /carts/1, /carts/1/items, /carts/123/details/summary, etc.

    Use ** when you want to allow or secure all nested paths under a base URL.
*/