package edu.icet.service;

import edu.icet.dto.AuthResponse;
import edu.icet.dto.LoginRequestDto;
import edu.icet.dto.RegisterRequestDto;
import edu.icet.util.Role;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

public interface AuthService {
    AuthResponse register(RegisterRequestDto request);
    AuthResponse login(LoginRequestDto request);
    Role getRoleFromAuthorities(Collection<? extends GrantedAuthority> authorities);
}
