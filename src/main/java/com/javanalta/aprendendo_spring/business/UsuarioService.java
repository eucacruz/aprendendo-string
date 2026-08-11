package com.javanalta.aprendendo_spring.business;

import com.javanalta.aprendendo_spring.infrastructure.entity.Usuario;
import com.javanalta.aprendendo_spring.infrastructure.exceptions.ConflictException;
import com.javanalta.aprendendo_spring.infrastructure.exceptions.ResourceNotFoundException;
import com.javanalta.aprendendo_spring.infrastructure.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor

public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public Usuario salvaUsuario(Usuario usuario) {
        try {
             emailExiste(usuario.getEmail());
             usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        return usuarioRepository.save(usuario);
    } catch (ConflictException e) {
            throw new ConflictException("Email ja cadastrado", e.getCause());
        }
    }

    public void emailExiste(String email) {
        try {
            boolean  existe = usuarioRepository.existsByEmail(email);
            if (existe) {
                throw new RuntimeException("Email ja cadastrado"+ email);
            }
        }catch (ConflictException e){
    throw  new RuntimeException("Email ja cadastrado"+ e.getCause());
        }
        }
    public boolean verificaEmailExistente(String email) {
        return usuarioRepository.existsByEmail(email);

    }
    public Usuario buscaUsuarioPorEmail(String email) {
        return usuarioRepository.findByEmail(email).orElseThrow(
                () -> new ResourceNotFoundException("Email não encontrado" + email));


    }
    public ResponseEntity<Object> deletaUsuarioPorEmail(String email) {
        usuarioRepository.deleteByEmail(email);
        return ResponseEntity.ok().build();
    }
}
