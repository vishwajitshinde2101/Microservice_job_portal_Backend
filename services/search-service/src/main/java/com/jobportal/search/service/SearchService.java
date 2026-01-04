package com.jobportal.search.service;

import com.jobportal.search.dto.response.SearchResponse;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface SearchService {
    SearchResponse searchJobs(String query, Map<String, String> filters, int page, int size);
    SearchResponse searchCandidates(String query, Map<String, String> filters, int page, int size);
    List<String> autocomplete(String query);
    void reindexAll();
}
