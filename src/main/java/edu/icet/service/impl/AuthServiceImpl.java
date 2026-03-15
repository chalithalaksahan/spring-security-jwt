package edu.icet.service.impl;

import edu.icet.dto.AuthResponse;
import edu.icet.dto.LoginRequestDto;
import edu.icet.dto.RegisterRequestDto;
import edu.icet.entity.UserEntity;
import edu.icet.repository.UserRepository;
import edu.icet.service.AuthService;
import edu.icet.service.CustomUserDetailsService;
import edu.icet.service.JwtService;
import edu.icet.util.Role;
import io.jsonwebtoken.security.Password;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    @Override
    public AuthResponse register(RegisterRequestDto request) {
        if(userRepository.existsByUsername(request.getUsername()))
            throw  new IllegalArgumentException("Username already taken");
        if (userRepository.existsByEmail(request.getEmail()))
            throw  new IllegalArgumentException("Email already registered");

        Role role;

        if (request.getRole()!= null){
            role = Role.valueOf(request.getRole());
        }else {
            role = Role.ROLE_USER;
        }

        UserEntity entity = new UserEntity();

        entity.setUsername(request.getUsername());
        entity.setEmail(request.getEmail());
        entity.setPassword(passwordEncoder.encode(request.getPassword()));
        entity.setRole(role);
        entity.setEnabled(true);
        userRepository.save(entity);

        UserDetails details = userDetailsService.loadUserByUsername(entity.getUsername());
        String token = jwtService.generateToken(details);
        return  new AuthResponse(token,entity.getUsername(),role);
    }

    @Override
    public AuthResponse login(LoginRequestDto request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        UserDetails details = userDetailsService.loadUserByUsername(request.getUsername());
        String token = jwtService.generateToken(details);
        Role role = getRoleFromAuthorities(details.getAuthorities());
        return new AuthResponse(token, request.getUsername(),role);
    }

    @Override
    public Role getRoleFromAuthorities(Collection<? extends GrantedAuthority> authorities) {
        return authorities.stream()
                .findFirst()
                .map(a->Role.valueOf(a.getAuthority()))
                .orElse(Role.ROLE_USER);
    }
}
