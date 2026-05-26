package com.gamehub.store.service;

import com.gamehub.store.dto.AuthResponseDTO;
import com.gamehub.store.dto.LoginRequestDTO;
import com.gamehub.store.dto.RegisterDTO;
import com.gamehub.store.dto.TokenRefreshResponseDTO;

/**
 * HERENCIA MULTIPLE VIA INTERFACES: define el contrato de autenticacion.
 * POLIMORFISMO: puede implementarse con JWT u OAuth2 sin cambiar los controllers.
 */
public interface IAuthService {
    AuthResponseDTO login(LoginRequestDTO dto);
    AuthResponseDTO register(RegisterDTO dto);
    TokenRefreshResponseDTO refreshToken(String refreshToken);
    void logout(String email);
}
