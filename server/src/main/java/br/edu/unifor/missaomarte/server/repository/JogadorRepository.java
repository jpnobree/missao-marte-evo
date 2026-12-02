package br.edu.unifor.missaomarte.server.repository;

import br.edu.unifor.missaomarte.server.entity.JogadorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface JogadorRepository extends JpaRepository<JogadorEntity, Long> {
    Optional<JogadorEntity> findByUsuarioIgnoreCase(String usuario);
    Optional<JogadorEntity> findByTokenAtual(String tokenAtual);
    boolean existsByUsuarioIgnoreCase(String usuario);
}