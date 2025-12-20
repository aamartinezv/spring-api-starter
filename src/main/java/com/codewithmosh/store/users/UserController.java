package com.codewithmosh.store.users;

import com.codewithmosh.store.common.exceptions.ApiError;
import com.codewithmosh.store.common.exceptions.UserNotFoundException;
import com.codewithmosh.store.users.dto.ChangePasswordRequest;
import com.codewithmosh.store.users.dto.RegisterUserRequest;
import com.codewithmosh.store.users.dto.UpdateUserRequest;
import com.codewithmosh.store.users.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.*;

@RestController
@AllArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    // http://localhost:8080/users?sort=name,desc
    @GetMapping
    public List<UserResponse> getAllUsers(
            @RequestParam(required = false, name="sort", defaultValue = "id,asc") String sort) {
        String[] parts = sort.split(",");
        String sortBy = parts[0].trim();
        String direction = parts.length > 1 ? parts[1].trim() : "asc";

        //Field validation
        if (!Set.of("name", "email").contains(sortBy)) //contains(null) causes error
            sortBy = "id";

        //Direction validation
        if (!Set.of("asc", "desc").contains(direction))
            direction = "asc";

        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;

        return userRepository.findAll(Sort.by(dir, sortBy))
                .stream()
                .map(userMapper::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        User user = userRepository.findById(id).orElseThrow(UserNotFoundException::new);
        return ResponseEntity.ok(userMapper.toDto(user));
    }

    /*
    Note: If we send an invalid request body according to @Valid, this method will NOT get called
    (Caught in parameters only). Internally, Spring throw MethodArgumentNotValidException
    That is why we cannot handle the error inside this method to throw a meaningful message
    To solve this method, we need a separate exception handler in this controller.
    */
    @PostMapping
    public ResponseEntity<?> registerUser(
            @Valid @RequestBody RegisterUserRequest request,
            UriComponentsBuilder uriBuilder) {

        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body(
                    Map.of("email", "Email is already registered.")
            );
        }

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.USER);
        userRepository.save(user);
        //After it was created, Hibernate reads back the generated PK ID by MySQL and sets it on the user object

        UserResponse userResponse = userMapper.toDto(user);                        //what to return from server to client
        URI uri = uriBuilder.path("users/{id}").buildAndExpand(user.getId()).toUri();
        return ResponseEntity.created(uri).body(userResponse);                //created() needs URI location: see below important
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @RequestBody UpdateUserRequest request) {

        User user = userRepository.findById(id).orElseThrow(UserNotFoundException::new);

        userMapper.updateUser(request, user);
        userRepository.save(user);
        return ResponseEntity.ok(userMapper.toDto(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        var user = userRepository.findById(id).orElseThrow(UserNotFoundException::new);

        userRepository.delete(user);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/change-password")
    public ResponseEntity<ApiError> changePassword(
            @PathVariable Long id,
            @RequestBody ChangePasswordRequest request
            ) {
        var user = userRepository.findById(id).orElseThrow(UserNotFoundException::new);

        if (!user.getPassword().equals(request.getOldPassword()))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).
                    body(new ApiError(HttpStatus.BAD_REQUEST.value(),
                            "Old password is incorrect"));;                     //no factory method for unauthorized

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return ResponseEntity.badRequest().
                    body(new ApiError(HttpStatus.BAD_REQUEST.value(),
                            "Password confirmation does not match"));
        }

        user.setPassword(request.getNewPassword());
        userRepository.save(user);
        return ResponseEntity.noContent().build();
    }

}

/*
    return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    return new ResponseEntity<>(user, HttpStatus.OK);
    UserDto userDto = new UserDto(user.getId(), user.getName(), user.getEmail());

    ✅ What does ResponseEntity really do in Spring?

    ResponseEntity does NOT convert objects to JSON.
    The JSON conversion is actually done by HttpMessageConverters, mainly Jackson.

    So what does ResponseEntity do?
    ResponseEntity is basically a wrapper that lets you fully control:
    HTTP status (200, 404, 500…)
    HTTP headers
    HTTP body (your object)

    Example:
    return ResponseEntity
            .status(HttpStatus.OK)
            .header("X-Test", "123")
            .body(user);

    URI location:
    ------------

    Adds a Location header in the response (from server to the client_
    The Location header tells the client where the newly created resource can be accessed (its URI)
    This is a REST convention.

    HTTP spec (RFC 7231) says:
    When a new resource is created on the server, the response should include a Location
    header with the URI of the created resource.

    Example:

    Client: POST /users with new user info
    Server creates user with id = 42

    Response:

    HTTP/1.1 201 Created
    Location: http://localhost:8080/users/42
    Content-Type: application/json
    { "id": 42, "name": "Alice", "email": "alice@example.com" }


    Client now knows where to GET the newly created user. (GET http://localhost:8080/users/42)


*/