package io.github.pulinmori.campussphere.department.dto;

import java.time.Instant;

import io.github.pulinmori.campussphere.department.entity.Department;

public record DepartmentResponse(

        Long id,
        String code,
        String name,
        Instant createdAt,
        Instant updatedAt

) {

    public static DepartmentResponse fromEntity(
            Department department
    ) {

        return new DepartmentResponse(
                department.getId(),
                department.getCode(),
                department.getName(),
                department.getCreatedAt(),
                department.getUpdatedAt()
        );
    }
}