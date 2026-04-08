package wkalil.backend.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@Service
public class RagService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    @Value("classpath:promptTemplates/systemPrompt.st")
    private Resource systemPromptTemplate;

    @Value("classpath:promptTemplates/newSystemPrompt.st")
    private Resource newSystemPromptTemplate;

    public RagService(ChatClient chatClient, VectorStore vectorStore) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
    }

    public String answerQuestion(String auth, String question) {

        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(3)
                .similarityThreshold(0.5)
                .build();

        List<Document> similarDocs = vectorStore.similaritySearch(searchRequest);

        String similarContext = similarDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator()));


        String response = chatClient.prompt()
                .system(
                        promptSystemSpec -> promptSystemSpec.text(systemPromptTemplate)
                                .param("documents", similarContext)
                ).advisors(a -> a.param(CONVERSATION_ID, auth))
                .user(question)
                .call().content();

        return response;
    }
}
