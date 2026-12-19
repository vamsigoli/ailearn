package dev.vamsi.bcspring.ailearn;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.openai.OpenAiChatOptions;

//no need for service interface and implmentation seperation as modern spring boot apps use cglib instead of jdk proxies

@Service
class SupportAssistantService {

    private static final Logger log = LoggerFactory.getLogger(SupportAssistantService.class);


    private final ChatModel chatModel;

    //base chat model is injected into the service class by Spring Boot's dependency injection mechanism
    //due to the availability of open ai starter dependency in the pom.xml file
    SupportAssistantService(ChatModel chatModel, SimpleLoggerAdvisor simpleLoggerAdvisor) {
        this.chatModel = chatModel;
    }

    /*
    To override the model for this one call and to see what comes back besides the text, 
    wrap the messages in a Prompt together with ChatOptions and read the full ChatResponse. 
    Remember that the low-level API needs the options builder of the provider, so the code uses OpenAiChatOptions.builder().
     */
    String generateResponse(String query) {

        var userPromptTemplate = PromptTemplate.builder()
                  .template("Answer the following question with a short, well-structured explanation: {question}")
                  .variables(Map.of("question", query))
                  .build();

          var userMessage = userPromptTemplate.createMessage();

        var prompt = new Prompt(
                  List.of(new SystemMessage("""
                    You are a support agent for the Spring framework. 
                    Answer clearly and always include a link to the relevant official docs when one exists, never inventing URLs."""),
                     userMessage),
                  OpenAiChatOptions.builder().model("openai/gpt-oss-20b").temperature(0.0).build());

          var chatResponse = chatModel.call(prompt);
          log.info("Chat Response: {}", chatResponse);
          return chatResponse.getResult().getOutput().getText();
    }

    //Use prompt templates
    String generateResponseWithPromptTemplate(String query) {

        var userPromptTemplate = PromptTemplate.builder()
                  .template("Answer the following question with a short, well-structured explanation: {question}")
                  .variables(Map.of("question", query))
                  .build();

          var userMessage = userPromptTemplate.createMessage();

          return chatModel.call(new SystemMessage("""
            You are a support agent for the Spring framework. 
            Answer clearly and always include a link to the relevant official docs when one exists, never inventing URLs."""),
             userMessage);

    }
    
    //A plain string is always a user message. To give the assistant a persona, send a SystemMessage next to the UserMessage with the multi-message overload.
    String generateResponseWithSystemAndUserMessages(String query) {
        return chatModel.call(
            new SystemMessage("""
                You are a support agent for the Spring framework. 
            Answer clearly and always include a link to the relevant official docs when one exists, never inventing URLs."""),
                  new UserMessage(query));

    }


    //Plain string is always a user message.
    String generateResponsePlain(String query) {
        return chatModel.call(query);
    }
}