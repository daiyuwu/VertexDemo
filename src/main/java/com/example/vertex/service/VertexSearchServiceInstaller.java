package com.example.vertex.service;

import com.google.cloud.discoveryengine.v1.SearchRequest;
import com.google.cloud.discoveryengine.v1.SearchRequest.ContentSearchSpec.SummarySpec;

public class VertexSearchServiceInstaller {

    static public void installPrompt(SummarySpec.Builder builder) {

        String prompt = "幫我將重要的內容左右加上星號，並且幫我改以無序清單的 html 格式";
//        String prompt = "請只整理與問題最相關的內容，使用繁體中文簡潔說明";
        SearchRequest.ContentSearchSpec.SummarySpec.ModelPromptSpec modelPromptSpec = SearchRequest
                .ContentSearchSpec
                .SummarySpec
                .ModelPromptSpec
                .newBuilder()
                .setPreamble(prompt)
                .build();

        builder.setModelPromptSpec(modelPromptSpec);
    }
}
