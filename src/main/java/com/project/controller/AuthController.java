package com.project.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.project.config.JwtProvider;
import com.project.model.User;
import com.project.repository.UserRepository;
import com.project.request.LoginRequest;
import com.project.response.AuthResponse;
import com.project.service.CustomeUserDetailsImp;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
private CustomeUserDetailsImp customeUserDetails;
    @PostMapping("/signup")
    public ResponseEntity<User> createUserHandler(@RequestBody User user){
        User isUserExist=userRepository.findByEmail(user.getEmail());
        if(isUserExist!=null){
            throw new RuntimeException("Email already exists with another account");
        }
        User createdUser=new User();
        createdUser.setPassword(passwordEncoder.encode(user.getPassword()));
        createdUser.setEmail(user.getEmail());
        createdUser.setFullName(user.getFullName());

        User savedUser=userRepository.save(createdUser);
        // line 47 -51 So in simple terms: you’re manually saying “this user is authenticated” and then issuing a JWT for that user
        Authentication authentication=new UsernamePasswordAuthenticationToken(user.getEmail(),user.getPassword());
        // Assume this user is authenticated” You are forcing Spring to believe user is logged in
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt=JwtProvider.generateToken(authentication);
        AuthResponse response=new AuthResponse();
        response.setMessage("signup successfully");
        response.setJwt(jwt);
        return new ResponseEntity<>(savedUser,HttpStatus.CREATED);
    }

    // create the login endpoint here  
    @PostMapping("/signin")
    public ResponseEntity<AuthResponse>signin(@RequestBody LoginRequest loginrequest){
        String username=loginrequest.getEmail();
        String password=loginrequest.getPassword();

        Authentication authentication=authenticate(username,password);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt=JwtProvider.generateToken(authentication);
        AuthResponse response=new AuthResponse();
        response.setMessage("signin successfully");
        response.setJwt(jwt);
        return new ResponseEntity<>(response,HttpStatus.CREATED);
    }
    private Authentication authenticate(String username,String password){
        UserDetails userDetails = customeUserDetails.loadUserByUsername(username);
        if(userDetails==null){
            throw new BadCredentialsException("invalid username");
        }
        if(!passwordEncoder.matches(password, userDetails.getPassword())){
            throw new BadCredentialsException("invalid password");
        }
        return new UsernamePasswordAuthenticationToken(
            userDetails,
            null,
            userDetails.getAuthorities()
    );
    }
}
