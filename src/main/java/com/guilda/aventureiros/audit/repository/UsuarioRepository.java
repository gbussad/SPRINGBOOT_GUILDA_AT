package com.guilda.aventureiros.audit.repository;

import com.guilda.aventureiros.audit.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    @Query("SELECT u FROM Usuario u LEFT JOIN FETCH u.roles r LEFT JOIN FETCH r.permissions WHERE u.id = :id")
    Optional<Usuario> findByIdComRolesEPermissions(Long id);

    List<Usuario> findByOrganizacaoId(Long organizacaoId);
}
