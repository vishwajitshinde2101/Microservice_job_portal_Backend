package com.jobportal/search.controller;

import com.jobportal.common.dto.ApiResponse;
import com.jobportal.search.dto.response.SearchResponse;
import com.jobportal.search.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "Search APIs")
public class SearchController {

    private final SearchService searchService;

    @GetMapping("/jobs")
    @Operation(summary = "Search jobs (PUBLIC)")
    public ResponseEntity<ApiResponse<SearchResponse>> searchJobs(
            @RequestParam(required = false) String q,
            @RequestParam Map<String, String> filters,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        SearchResponse response = searchService.searchJobs(q, filters, page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/candidates")
    @Operation(summary = "Search candidates (EMPLOYER)")
    public ResponseEntity<ApiResponse<SearchResponse>> searchCandidates(
            @RequestParam(required = false) String q,
            @RequestParam Map<String, String> filters,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        SearchResponse response = searchService.searchCandidates(q, filters, page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/autocomplete")
    @Operation(summary = "Autocomplete suggestions (PUBLIC)")
    public ResponseEntity<ApiResponse<List<String>>> autocomplete(@RequestParam String q) {
        List<String> response = searchService.autocomplete(q);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/reindex")
    @Operation(summary = "Trigger reindex (ADMIN)")
    public ResponseEntity<ApiResponse<Void>> reindex() {
        searchService.reindexAll();
        return ResponseEntity.ok(ApiResponse.success(null, "Reindex triggered"));
    }
}
