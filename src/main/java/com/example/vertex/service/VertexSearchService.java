// =========================
// Service
// =========================
package com.example.vertex.service;

import com.google.cloud.discoveryengine.v1.*;
import com.google.protobuf.util.JsonFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class VertexSearchService {

    private static final Logger logger = LoggerFactory.getLogger(VertexSearchService.class);

    @Value("${vertex.project-id}")
    private String PROJECT_ID;
    private static final String LOCATION = "global";
    @Value("${vertex.engine-id}")
    private String ENGINE_ID;

    public String search(String query) throws IOException {

        // test--
        VertexSearchServiceInstaller installer = new VertexSearchServiceInstaller();
        // --test

//        String endpoint = LOCATION.equals("global")
//                ? "discoveryengine.googleapis.com:443"
//                : LOCATION + "-discoveryengine.googleapis.com:443";
//
//        SearchServiceSettings settings = SearchServiceSettings.newBuilder()
//                .setEndpoint(endpoint)
//                .build();

//        String servingConfig = String.format(
//                "projects/%s/locations/%s/collections/default_collection/engines/%s/servingConfigs/default_search",
//                PROJECT_ID, LOCATION, ENGINE_ID
//        );

        String servingConfig = ServingConfigName.formatProjectLocationCollectionEngineServingConfigName(
                PROJECT_ID, LOCATION, "default_collection", ENGINE_ID, "default_search"
        );

        try (SearchServiceClient client = SearchServiceClient.create()) {

            SearchRequest.ContentSearchSpec.SummarySpec.Builder summarySpecBuilder =
                    SearchRequest.ContentSearchSpec.SummarySpec.newBuilder()
                            .setSummaryResultCount(10)
                            .setIncludeCitations(true)
//                            .setUseSemanticChunks(true)
                            .setIgnoreNonSummarySeekingQuery(false)
                            .setIgnoreAdversarialQuery(false)
//                            .setIgnoreLowRelevantContent(true)
                    ;

            installer.installPrompt(summarySpecBuilder);

            SearchRequest.ContentSearchSpec.SummarySpec summarySpec = summarySpecBuilder.build();

            SearchRequest.ContentSearchSpec contentSearchSpec =
                    SearchRequest.ContentSearchSpec.newBuilder()
                            .setSummarySpec(summarySpec)
                            .build();

            SearchRequest request = SearchRequest.newBuilder()
                    .setServingConfig(servingConfig)
                    .setQuery(query)
                    .setPageSize(10)
                    .setContentSearchSpec(contentSearchSpec)
                    .build();

            SearchServiceClient.SearchPagedResponse searchPagedResponse = client.search(request);
            SearchResponse response = searchPagedResponse.getPage().getResponse();

            if (response.hasSummary()) {
                String responseJson = JsonFormat.printer()
                        .includingDefaultValueFields()
                        .preservingProtoFieldNames()
                        .print(response);
                logger.info("SummarySpec, Response : {}", responseJson);

                SearchResponse.Summary summary = response.getSummary();
                String summaryText = summary.getSummaryText();

                return summaryText;
            }

            return "No summary available";

        } catch (Exception e) {
            throw new RuntimeException("Vertex AI Search failed", e);
        }
    }
}