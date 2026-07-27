package uk.lset.controller;

import jakarta.validation.Valid;
import net.logstash.logback.argument.StructuredArguments;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.lset.model.User;
import uk.lset.request.UserRequest;
import uk.lset.response.ProductResponse;
import uk.lset.response.UserResponse;
import uk.lset.service.UserService;

@RestController
public class UserController {

    @Autowired
    private UserService userService;

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @GetMapping("/user/{id}")
    public ResponseEntity<UserResponse> findById(@PathVariable("id") String id) {
        logger.info("Fetching user: {}", StructuredArguments.keyValue("id", id));
        return ResponseEntity.ok(UserResponse.from(userService.findById(id)));
    }

    @PostMapping(path = "/user/add", consumes = "application/json", produces = "application/json")
    public ResponseEntity<UserResponse> addUser(@Valid @RequestBody UserRequest userRequest) {
        User user = new User();
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());
        user.setAddress(userRequest.getAddress());
        logger.info("Creating user: {}", StructuredArguments.keyValue("email", userRequest.getEmail()));

        User saved = userService.addUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.from(saved));
    }

    @PutMapping(path = "/user/update", consumes = "application/json", produces = "application/json")
    public ResponseEntity<UserResponse> updateUser(@Valid @RequestBody UserRequest userRequest) {
        User user = userService.findById(userRequest.getId());
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());
        user.setAddress(userRequest.getAddress());
        logger.info("Updating user: {}", StructuredArguments.keyValue("id", userRequest.getId()));

        return ResponseEntity.ok(UserResponse.from(userService.updateUser(user)));
    }

    @GetMapping("/user/product/{id}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable String id) {
        return ResponseEntity.ok(userService.getProduct(id));
    }
}
