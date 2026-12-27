package io.github.pulinmori.campussphere.department.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.pulinmori.campussphere.common.exception.DuplicateResourceException;
import io.github.pulinmori.campussphere.common.exception.ResourceNotFoundException;
import io.github.pulinmori.campussphere.department.dto.DepartmentRequest;
import io.github.pulinmori.campussphere.department.dto.DepartmentResponse;
import io.github.pulinmori.campussphere.department.entity.Department;
import io.github.pulinmori.campussphere.department.repository.DepartmentRepository;

@Service
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(
            DepartmentRepository departmentRepository
    ) {
        this.departmentRepository = departmentRepository;
    }

    // Create department
    @Transactional
    public DepartmentResponse createDepartment(
            DepartmentRequest request
    ) {

        if (departmentRepository.existsByCode(request.code())) {
            throw new DuplicateResourceException(
                    "Department code already exists: "
                            + request.code()
            );
        }

        Department department = new Department(
                request.code(),
                request.name()
        );

        Department savedDepartment =
                departmentRepository.saveAndFlush(department);

        return DepartmentResponse.fromEntity(savedDepartment);
    }

    // Retrieve all departments
    public List<DepartmentResponse> getAllDepartments() {

        return departmentRepository
                .findAll(Sort.by("code").ascending())
                .stream()
                .map(DepartmentResponse::fromEntity)
                .toList();
    }

    // Retrieve department by ID
    public DepartmentResponse getDepartmentById(Long id) {

        Department department = findDepartment(id);

        return DepartmentResponse.fromEntity(department);
    }

    // Update department
    @Transactional
    public DepartmentResponse updateDepartment(
            Long id,
            DepartmentRequest request
    ) {

        Department department = findDepartment(id);

        if (departmentRepository.existsByCodeAndIdNot(
                request.code(), id
        )) {

            throw new DuplicateResourceException(
                    "Department code already exists: "
                            + request.code()
            );
        }

        department.updateDetails(
                request.code(),
                request.name()
        );

        departmentRepository.flush();

        return DepartmentResponse.fromEntity(department);
    }

    // Delete department
    @Transactional
    public void deleteDepartment(Long id) {

        Department department = findDepartment(id);

        departmentRepository.delete(department);
    }

    // Reusable lookup method
    private Department findDepartment(Long id) {

        return departmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Department not found with ID: " + id
                        )
                );
    }
}