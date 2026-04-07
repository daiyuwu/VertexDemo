package com.example.vertex.service;

import com.google.cloud.discoveryengine.v1.ConversationalSearchServiceClient;
import com.google.cloud.discoveryengine.v1.ConverseConversationRequest;
import com.google.cloud.discoveryengine.v1.ConverseConversationResponse;
import com.google.cloud.discoveryengine.v1.TextInput;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class VertexAskService {

    private static final Logger logger = LoggerFactory.getLogger(VertexAskService.class);

    @Value("${vertex.project-id}")
    private String PROJECT_ID;
    private static final String LOCATION = "global";
    @Value("${vertex.engine-id}")
    private String ENGINE_ID;

    public String search(String query) throws Exception {

//        String endpoint = LOCATION.equals("global")
//                ? "discoveryengine.googleapis.com:443"
//                : LOCATION + "-discoveryengine.googleapis.com:443";

//        AnswerServiceSettings settings = AnswerServiceSettings.newBuilder()
//                .setEndpoint(endpoint)
//                .build();

        String servingConfig = String.format(
                "projects/%s/locations/%s/collections/default_collection/dataStores/%s/servingConfigs/default_search",
                PROJECT_ID, LOCATION, "vertexcloudstoragedb_1775445522559"
        );

        // 單輪對話（不記憶）
        String conversationName = String.format(
                "projects/%s/locations/%s/collections/default_collection/dataStores/%s/conversations/-",
                PROJECT_ID, LOCATION, "vertexcloudstoragedb_1775445522559"
        );

        try (ConversationalSearchServiceClient client =
                     ConversationalSearchServiceClient.create()) {

            TextInput input = TextInput.newBuilder()
                    .setInput(query)
                    .build();

            ConverseConversationRequest request =
                    ConverseConversationRequest.newBuilder()
                            .setName(conversationName)
                            .setQuery(input)
                            .setServingConfig(servingConfig)
                            .build();

            ConverseConversationResponse response =
                    client.converseConversation(request);

            return response.getReply().getSummary().getSummaryText();
        }
    }
}
