package com.guilda.aventureiros.audit.repository;

import com.guilda.aventureiros.audit.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RoleRepository extends JpaRepository<Role, Long> {

    List<Role> findByOrganizacaoId(Long organizacaoId);

    @Query("SELECT r FROM Role r LEFT JOIN FETCH r.permissions WHERE r.id = :id")
    java.util.Optional<Role> findByIdComPermissions(Long id);
}
