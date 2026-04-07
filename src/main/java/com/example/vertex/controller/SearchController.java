// =========================
// Controller
// =========================
package com.example.vertex.controller;

import com.example.vertex.service.VertexSearchService;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final VertexSearchService service;

    public SearchController(VertexSearchService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    public String searchSummary(@RequestParam String query) throws IOException {
        return service.searchSummary(query);
    }
}