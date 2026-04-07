package com.example.vertex.service;

import ch.qos.logback.core.joran.spi.ActionException;
import com.google.cloud.discoveryengine.v1.*;
import com.google.protobuf.util.JsonFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class VertexAnswerService {

    private static final Logger logger = LoggerFactory.getLogger(VertexAnswerService.class);

    @Value("${vertex.project-id}")
    private String PROJECT_ID;
    private static final String LOCATION = "global";
    @Value("${vertex.engine-id}")
    private String ENGINE_ID;

    public String search(String query) throws ActionException {

        String servingConfigName = ServingConfigName.formatProjectLocationCollectionEngineServingConfigName(
                PROJECT_ID, LOCATION, "default_collection", ENGINE_ID, "default_search"
        );

        try {
            try (ConversationalSearchServiceClient client = ConversationalSearchServiceClient.create()) {
                // 1) 使用者輸入
                Query userQuery = Query.newBuilder()
                        .setText(query)
                        .build();
                // 2) （選擇性）系統指令
                AnswerQueryRequest.AnswerGenerationSpec.PromptSpec promptSpec = AnswerQueryRequest.AnswerGenerationSpec.PromptSpec.newBuilder()
                        .setPreamble("幫我將重要的內容左右加上星號，並且幫我改以無序清單的 html 格式")
                        .build();
                AnswerQueryRequest.AnswerGenerationSpec genSpec = AnswerQueryRequest.AnswerGenerationSpec.newBuilder()
                        .setPromptSpec(promptSpec)
                        .setIncludeCitations(true)    // 回傳 citation 中繼資料
                        .setIgnoreAdversarialQuery(false)    // 偵測惡意查詢，改為傳回備用訊息
                        .setIgnoreNonAnswerSeekingQuery(false)    // 略過非尋求答案的查詢
                        .build();
                // 4) 組合請求並呼叫
                AnswerQueryRequest request = AnswerQueryRequest.newBuilder()
                        .setServingConfig(servingConfigName)
                        .setQuery(userQuery)
                        .setAnswerGenerationSpec(genSpec)
                        .build();
                AnswerQueryResponse response = client.answerQuery(request);

                String responseJson = JsonFormat.printer()
                        .includingDefaultValueFields()
                        .preservingProtoFieldNames()
                        .print(response);
                logger.info("SummarySpec, Response : {}", responseJson);


                // 5) 取得生成答案
                String answerText = response.getAnswer().getAnswerText();

//				List<Answer.Citation> citations = response.getAnswer().getCitationsList();
//				rs.setCitations(citations);

//				List<Answer.Reference> references = response.getAnswer().getReferencesList();
//				List<SummaryReference> summaryReferences = new ArrayList<>();
//				references.forEach( reference -> {
//					summaryReferences.add(
//							new SummaryReference(
//									reference.getChunkInfo().getDocumentMetadata().getUri(),
//									reference.getChunkInfo().getDocumentMetadata().getTitle(),
//									reference.getChunkInfo().getContent())
//							);
//				});
//				rs.setReferences(summaryReferences);

                return answerText;
            }
        } catch (IOException e) {
            logger.error("[executeAnswerSearch] IOException during Discovery Engine search: {}", e.getMessage(), e);
            throw new ActionException();
        }
    }
}
