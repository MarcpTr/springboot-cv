package com.marcptr.cv.service;

import com.marcptr.cv.model.CustomUserDetails;
import com.marcptr.cv.model.User;
import com.marcptr.cv.model.enums.Role;
import com.marcptr.cv.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Servicio encargado de la gestión de usuarios.
 *
 * <p>
 * Responsabilidades principales:
 * <ul>
 * <li>Validaciones de negocio en el registro</li>
 * <li>Persistencia de usuarios</li>
 * <li>Integración con el sistema de autenticación de Spring</li>
 * </ul>
 *
 * <p>
 * Implementa {@link UserDetailsService} para permitir a Spring Security
 * cargar usuarios durante el proceso de autenticación.
 */
@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("username.notfound"));

        return new CustomUserDetails(user);
    }
}