package com.yidong.manager.controller;

import com.yidong.manager.dto.log.CreateLogRequest;
import com.yidong.manager.dto.log.LogSearchRequest;
import com.yidong.manager.dto.log.WorkLogResponse;
import com.yidong.manager.security.UserPrincipal;
import com.yidong.manager.service.WorkLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class WorkLogController {

    private final WorkLogService workLogService;

    @PostMapping
    public WorkLogResponse upsert(@AuthenticationPrincipal UserPrincipal principal,
                                  @Valid @RequestBody CreateLogRequest request) {
        return workLogService.createOrUpdate(principal.id(), request);
    }

    @GetMapping("/daily")
    public WorkLogResponse daily(@AuthenticationPrincipal UserPrincipal principal,
                                 @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return workLogService.getDaily(principal.id(), date);
    }

    @PostMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<WorkLogResponse> search(@Valid @RequestBody LogSearchRequest request) {
        return workLogService.search(request);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Page<WorkLogResponse> list(@RequestParam(required = false) Integer employeeId,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int size) {
        LogSearchRequest request = new LogSearchRequest(employeeId, null, dateFrom, dateTo, null, page, size);
        return workLogService.search(request);
    }

    @GetMapping("/mine")
    public Page<WorkLogResponse> myLogs(@AuthenticationPrincipal UserPrincipal principal,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "20") int size) {
        return workLogService.searchSelf(principal.id(), page, size);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public WorkLogResponse getById(@PathVariable Integer id) {
        return workLogService.getById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public WorkLogResponse update(@PathVariable Integer id, 
                                   @Valid @RequestBody CreateLogRequest request) {
        return workLogService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        workLogService.delete(id);
    }
}
