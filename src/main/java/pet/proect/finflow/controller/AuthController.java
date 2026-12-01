package pet.proect.finflow.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pet.proect.finflow.dto.AuthResponse;
import pet.proect.finflow.dto.LoginRequest;
import pet.proect.finflow.dto.RegisterRequest;
import pet.proect.finflow.dto.UserResponse;
import pet.proect.finflow.entity.User;
import pet.proect.finflow.service.AuthService;
import pet.proect.finflow.service.JwtService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService){
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @RequestBody RegisterRequest request
    ) {

        User user = authService.register(
                request.email(),
                request.password()
        );

        UserResponse response = new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request){
        User user = authService.login(
                request.email(),
                request.password()
        );
        String token = jwtService.generateToken(user);

        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole()

        );
        AuthResponse response = new AuthResponse(token, userResponse);

        return ResponseEntity
                .ok()
                .body(response);
    }
}
