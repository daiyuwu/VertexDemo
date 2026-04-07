// =========================
// Controller
// =========================
package com.example.vertex.controller;

import com.example.vertex.service.VertexAnswerService;
import com.example.vertex.service.VertexAskService;
import com.example.vertex.service.VertexSearchService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final VertexSearchService searchService;
    private final VertexAskService askService;
    private final VertexAnswerService answerService;

    public SearchController(VertexSearchService searchService
            , VertexAskService askService
            , VertexAnswerService answerService) {
        this.searchService = searchService;
        this.askService = askService;
        this.answerService = answerService;
    }

    @GetMapping("/summary")
    public String searchSummary(@RequestParam String query) throws Exception {
//        return searchService.search(query);
//        return askService.search(query);
        return answerService.search(query);
    }
}