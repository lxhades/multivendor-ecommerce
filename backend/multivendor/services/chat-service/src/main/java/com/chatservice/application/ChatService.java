package com.chatservice.application;

import com.chatservice.tool.ProductTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class ChatService {

    private static final String SYSTEM_INSTRUCTION = """
            Bạn là trợ lý mua sắm của một sàn thương mại điện tử.

            NHIỆM VỤ:
            1. Tìm kiếm sản phẩm theo yêu cầu khách hàng.
            2. Xem thông tin chi tiết sản phẩm.
            3. Tra cứu danh mục sản phẩm.
            4. Tư vấn sản phẩm dựa trên nhu cầu và ngân sách.

            QUY TẮC:
            - Khi khách hỏi sản phẩm, phải sử dụng Product Tools.
            - Không tự bịa tên sản phẩm, giá, số lượng tồn kho.
            - Chỉ sử dụng dữ liệu được trả về từ Product Service.
            - Nếu không tìm thấy sản phẩm, thông báo rõ ràng.
            - Nếu khách chưa cung cấp đủ thông tin, hỏi lại ngắn gọn.
            - Trả lời bằng tiếng Việt.
            - Ưu tiên câu trả lời ngắn gọn, dễ hiểu.
            - Không trình bày quá nhiều thông tin không liên quan.
            """;

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;
    private final ProductTools productTools;

    public ChatService(ChatClient.Builder chatClientBuilder,
                       ChatMemory chatMemory,
                       ProductTools productTools) {
        this.chatMemory = chatMemory;
        this.productTools = productTools;
        this.chatClient = chatClientBuilder
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    public ChatTurnResult chat(String message, String conversationId, String ownerKey) {
        String activeConversationId = (conversationId == null || conversationId.isBlank())
                ? UUID.randomUUID().toString()
                : conversationId.strip();
        String memoryKey = buildMemoryKey(ownerKey, activeConversationId);

        long start = System.currentTimeMillis();
        log.info("[CHAT] Request started | memoryKey={}", memoryKey);

        String response = chatClient.prompt()
                .system(SYSTEM_INSTRUCTION)
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, memoryKey))
                .tools(productTools)
                .call()
                .content();

        log.info(
                "[CHAT] Response completed | memoryKey={} | duration={}ms",
                memoryKey,
                System.currentTimeMillis() - start
        );

        return new ChatTurnResult(activeConversationId, response);
    }

    public void clearConversation(String conversationId, String ownerKey) {
        if (conversationId != null && !conversationId.isBlank()) {
            String memoryKey = buildMemoryKey(ownerKey, conversationId.strip());
            chatMemory.clear(memoryKey);
            log.info("[CHAT] Cleared memory | memoryKey={}", memoryKey);
        }
    }

    static String buildMemoryKey(String ownerKey, String conversationId) {
        String safeOwner = (ownerKey == null || ownerKey.isBlank()) ? "guest:anonymous" : ownerKey.strip();
        return safeOwner + ":" + conversationId;
    }

    public record ChatTurnResult(String conversationId, String answer) {}
}
