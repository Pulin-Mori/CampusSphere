package io.github.pulinmori.campussphere.department.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.pulinmori.campussphere.department.dto.DepartmentRequest;
import io.github.pulinmori.campussphere.department.dto.DepartmentResponse;
import io.github.pulinmori.campussphere.department.service.DepartmentService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(
            DepartmentService departmentService
    ) {
        this.departmentService = departmentService;
    }

    // Create department
    @PostMapping
    public ResponseEntity<DepartmentResponse> createDepartment(
            @Valid @RequestBody DepartmentRequest request
    ) {

        DepartmentResponse response =
                departmentService.createDepartment(request);

        URI location = URI.create(
                "/api/v1/departments/" + response.id()
        );

        return ResponseEntity.created(location).body(response);
    }

    // Retrieve all departments
    @GetMapping
    public ResponseEntity<List<DepartmentResponse>>
            getAllDepartments() {

        return ResponseEntity.ok(
                departmentService.getAllDepartments()
        );
    }

    // Retrieve department by ID
    @GetMapping("/{id}")
    public ResponseEntity<DepartmentResponse> getDepartmentById(
            @PathVariable("id") Long id
    ) {

        return ResponseEntity.ok(
                departmentService.getDepartmentById(id)
        );
    }

    // Update department
    @PutMapping("/{id}")
    public ResponseEntity<DepartmentResponse> updateDepartment(
            @PathVariable("id") Long id,
            @Valid @RequestBody DepartmentRequest request
    ) {

        return ResponseEntity.ok(
                departmentService.updateDepartment(id, request)
        );
    }

    // Delete department
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartment(
            @PathVariable("id") Long id
    ) {

        departmentService.deleteDepartment(id);

        return ResponseEntity.noContent().build();
    }
}