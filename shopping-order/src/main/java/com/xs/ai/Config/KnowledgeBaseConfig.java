package com.xs.ai.Config;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.util.List;

/**
 * 知识库初始化:启动时读取售后政策文档 → 分块 → 向量化入库(空库才执行,幂等)
 */
@Configuration
public class KnowledgeBaseConfig {

    @Bean
    public CommandLineRunner knowledgeBaseInit(VectorStore vectorStore,
                                               @Value("classpath:rag/shopping-policy.txt") Resource policyResource) {
        return args -> {
            // 幂等:已有数据则跳过(相似度搜索探测空库)
            List<Document> probe = vectorStore.similaritySearch(
                    SearchRequest.builder().query("政策").topK(1).build());
            if (!probe.isEmpty()) {
                System.out.println("[RAG] 知识库已有数据,跳过初始化");
                return;
            }
            TextReader textReader = new TextReader(policyResource);
            List<Document> documents = textReader.get();
            List<Document> chunks = new TokenTextSplitter().split(documents);
            vectorStore.add(chunks);
            System.out.println("[RAG] 知识库初始化完成:共 " + chunks.size() + " 个分块");
        };
    }
}
