package com.gamehub.store.service.impl;

import com.gamehub.store.dto.*;
import com.gamehub.store.exception.ResourceNotFoundException;
import com.gamehub.store.model.RefreshToken;
import com.gamehub.store.model.Rol;
import com.gamehub.store.model.Usuario;
import com.gamehub.store.repository.UsuarioRepository;
import com.gamehub.store.service.IAuthService;
import com.gamehub.store.util.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * DELEGACION:
 *  - Delega la generación/validación de tokens a JwtUtils.
 *  - Delega la gestión de refresh tokens a RefreshTokenService.
 *  - Delega la autenticación de credenciales a AuthenticationManager (Spring Security).
 * Implementa IAuthService (contrato de interfaz).
 */
@Service
public class AuthService implements IAuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    /** DELEGACION: responsabilidad JWT delegada a JwtUtils. */
    private final JwtUtils jwtUtils;
    /** DELEGACION: ciclo de vida del refresh token delegado a RefreshTokenService. */
    private final RefreshTokenService refreshTokenService;

    @Autowired
    public AuthService(AuthenticationManager authenticationManager,
                       UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtils jwtUtils,
                       RefreshTokenService refreshTokenService) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.refreshTokenService = refreshTokenService;
    }

    @Override
    @Transactional
    public AuthResponseDTO login(LoginRequestDTO dto) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(auth);

        Usuario usuario = (Usuario) auth.getPrincipal();
        String accessToken = jwtUtils.generateToken(usuario);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(usuario);

        return new AuthResponseDTO(accessToken, refreshToken.getToken(),
                usuario.getEmail(), usuario.getNombre(), usuario.getRol().name());
    }

    @Override
    @Transactional
    public AuthResponseDTO register(RegisterDTO dto) {
        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("El email ya está registrado: " + dto.getEmail());
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(dto.getNombre());
        usuario.setEmail(dto.getEmail());
        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        usuario.setRol(Rol.USER);
        usuarioRepository.save(usuario);

        String accessToken = jwtUtils.generateToken(usuario);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(usuario);

        return new AuthResponseDTO(accessToken, refreshToken.getToken(),
                usuario.getEmail(), usuario.getNombre(), usuario.getRol().name());
    }

    @Override
    @Transactional
    public TokenRefreshResponseDTO refreshToken(String token) {
        RefreshToken refreshToken = refreshTokenService.findByToken(token);
        refreshTokenService.verifyExpiration(refreshToken);
        String newAccessToken = jwtUtils.generateToken(refreshToken.getUsuario());
        return new TokenRefreshResponseDTO(newAccessToken, token);
    }

    @Override
    @Transactional
    public void logout(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + email));
        refreshTokenService.deleteByUsuario(usuario);
        SecurityContextHolder.clearContext();
    }
}
