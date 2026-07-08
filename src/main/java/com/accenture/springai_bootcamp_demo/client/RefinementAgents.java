package com.accenture.springai_bootcamp_demo.client;

import com.accenture.springai_bootcamp_demo.entity.ChatMessage;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * A three-agent "generate -> critique -> revise" workflow, each agent being a
 * separate model call with its own system prompt:
 * <ol>
 *   <li><b>Draft agent</b>  - answers the user's question directly.</li>
 *   <li><b>Review agent</b> - critiques that draft, listing concrete problems.</li>
 *   <li><b>Revise agent</b> - rewrites the draft, addressing the critique.</li>
 * </ol>
 * Runs against the same local Ollama model as {@link OllamaChatClient}; the
 * three agents differ only in the instructions (system prompt) they are given.
 */
@Slf4j
@Component
public class RefinementAgents {

    private static final String DRAFT_SYSTEM = """
            You are a knowledgeable assistant. Answer the user's question as
            clearly and completely as you can. This is a first draft.
            """;

    private static final String REVIEW_SYSTEM = """
            You are a strict reviewer. You are given a question and a draft
            answer. List the concrete problems with the draft: factual mistakes,
            missing points, unclear wording, or anything that could be improved.
            Be specific and concise. Do NOT rewrite the answer yourself - only
            list what should be fixed. If the draft is already good, say so.
            """;

    private static final String REVISE_SYSTEM = """
            You are an expert editor. You are given the original question, a draft
            answer, and a reviewer's critique. Produce an improved final answer
            that addresses the critique. Return only the final answer, with no
            commentary about the changes you made.
            """;

    private final ChatClient chatClient;

    public RefinementAgents(ChatClient.Builder chatClientBuilder) {
        // No default system prompt here: each agent supplies its own per call.
        this.chatClient = chatClientBuilder.build();
    }

    /** Agent 1: produce the first-draft answer to the user's question. */
    public String draft(List<ChatMessage> history, String question) {
        List<Message> messages = OllamaMessages.toSpringMessages(history);
        messages.add(new SystemMessage(DRAFT_SYSTEM));
        messages.add(new UserMessage(question));
        return callAgent("draft", messages);
    }

    /** Agent 2: critique the draft. */
    public String review(String question, String draft) {
        String prompt = """
                Question:
                %s

                Draft answer:
                %s
                """.formatted(question, draft);
        return callAgent("review", List.of(
                new SystemMessage(REVIEW_SYSTEM),
                new UserMessage(prompt)));
    }

    /** Agent 3: rewrite the draft, addressing the critique. */
    public String revise(String question, String draft, String critique) {
        String prompt = """
                Question:
                %s

                Draft answer:
                %s

                Reviewer's critique:
                %s
                """.formatted(question, draft, critique);
        return callAgent("revise", List.of(
                new SystemMessage(REVISE_SYSTEM),
                new UserMessage(prompt)));
    }

    private String callAgent(String agentName, List<Message> messages) {
        try {
            log.info("Running '{}' agent", agentName);
            String reply = chatClient.prompt()
                    .messages(messages)
                    .call()
                    .content();
            if (!StringUtils.hasText(reply)) {
                throw new OllamaException("The '" + agentName + "' agent returned an empty response");
            }
            return reply.trim();
        } catch (OllamaException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            log.error("The '{}' agent failed", agentName, ex);
            throw new OllamaException("The '" + agentName + "' agent failed: " + ex.getMessage(), ex);
        }
    }
}
