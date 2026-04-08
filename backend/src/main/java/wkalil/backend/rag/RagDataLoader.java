package wkalil.backend.rag;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RagDataLoader {

    private static final Logger logger = LoggerFactory.getLogger(RagDataLoader.class);

    private final VectorStore vectorStore;

    @Value("classpath:/rules/wkallil_regras_de_negocio.pdf")
    Resource ragFile;

    public RagDataLoader(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @PostConstruct
    public void loadPDF() {
        try {
            logger.info("Starting to load PDF file for RAG: {}", ragFile.getFilename());
            
            TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(ragFile);
            List<Document> docs = tikaDocumentReader.get();
            
            logger.info("Successfully read {} documents from PDF", docs.size());

            TextSplitter textSplitter = TokenTextSplitter.builder()
                    .withChunkSize(100)
                    .withMaxNumChunks(400)
                    .build();
            
            List<Document> chunks = textSplitter.split(docs);
            logger.info("Split documents into {} chunks", chunks.size());
            
            vectorStore.add(chunks);
            logger.info("Successfully loaded {} chunks into vector store", chunks.size());
            
        } catch (Exception e) {
            logger.error("Error loading RAG data from PDF file", e);
            // Log error but don't fail application startup
            // The application can still run without RAG data
        }
    }

}
