package com.yidong.manager.controller;

import com.yidong.manager.dto.location.CreateLocationRequest;
import com.yidong.manager.dto.location.LocationResponse;
import com.yidong.manager.service.LocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;

    @GetMapping
    public ResponseEntity<List<LocationResponse>> getAllLocations() {
        return ResponseEntity.ok(locationService.findAll());
    }

    @GetMapping("/search")
    public ResponseEntity<List<LocationResponse>> searchLocations(@RequestParam String keyword) {
        return ResponseEntity.ok(locationService.search(keyword));
    }

    @GetMapping("/level/{level}")
    public ResponseEntity<List<LocationResponse>> getLocationsByLevel(@PathVariable String level) {
        return ResponseEntity.ok(locationService.findByLevel(level));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LocationResponse> getLocationById(@PathVariable Integer id) {
        return ResponseEntity.ok(locationService.findById(id));
    }

    @GetMapping("/{id}/children")
    public ResponseEntity<List<LocationResponse>> getChildren(@PathVariable Integer id) {
        return ResponseEntity.ok(locationService.findChildren(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<LocationResponse> createLocation(@Valid @RequestBody CreateLocationRequest request) {
        return ResponseEntity.ok(locationService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<LocationResponse> updateLocation(
            @PathVariable Integer id,
            @Valid @RequestBody CreateLocationRequest request) {
        return ResponseEntity.ok(locationService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> deleteLocation(@PathVariable Integer id) {
        locationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
