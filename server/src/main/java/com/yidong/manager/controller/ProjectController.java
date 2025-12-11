package com.yidong.manager.controller;

import com.yidong.manager.dto.project.ApproveProjectRequest;
import com.yidong.manager.dto.project.CreateProjectRequest;
import com.yidong.manager.dto.project.ProjectResponse;
import com.yidong.manager.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {
        return ResponseEntity.ok(projectService.findAll());
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ProjectResponse>> search(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(projectService.search(status, keyword, PageRequest.of(page, size)));
    }

    @GetMapping("/selection")
    public ResponseEntity<List<ProjectResponse>> searchForSelection(@RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(projectService.searchForSelection(keyword != null ? keyword : ""));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Integer id) {
        return ResponseEntity.ok(projectService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request,
            Authentication authentication) {
        Integer userId = (Integer) authentication.getPrincipal();
        return ResponseEntity.ok(projectService.create(request, userId));
    }

    @PostMapping("/request")
    @PreAuthorize("hasAnyAuthority('EMPLOYEE', 'ADMIN')")
    public ResponseEntity<ProjectResponse> requestProject(
            @Valid @RequestBody CreateProjectRequest request,
            Authentication authentication) {
        Integer userId = (Integer) authentication.getPrincipal();
        return ResponseEntity.ok(projectService.requestProject(request, userId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Integer id,
            @Valid @RequestBody CreateProjectRequest request) {
        return ResponseEntity.ok(projectService.update(id, request));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ProjectResponse> updateProjectStatus(
            @PathVariable Integer id,
            @RequestParam String status) {
        return ResponseEntity.ok(projectService.updateStatus(id, status));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ProjectResponse> approveProject(
            @PathVariable Integer id,
            @Valid @RequestBody ApproveProjectRequest request) {
        return ResponseEntity.ok(projectService.approve(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> deleteProject(@PathVariable Integer id) {
        projectService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
