package io.github.pulinmori.campussphere.department.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.pulinmori.campussphere.department.entity.Department;

public interface DepartmentRepository
        extends JpaRepository<Department, Long> {

    Optional<Department> findByCode(String code);

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);
}