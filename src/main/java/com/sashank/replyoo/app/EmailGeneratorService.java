package com.sashank.replyoo.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;




import java.util.Map;

@Service
public class EmailGeneratorService {
//    @Autowired
    private final WebClient webclient;
    @Value("${gemini.api.url}")
    private String geminiApiUrl;
    @Value("${gemini.api.key}")
    private String geminiApiKey;

//    public EmailGeneratorService(WebClient.Builder webclientbuilder) {
//        this.webclient = webclientbuilder.build();
//    }
public EmailGeneratorService(WebClient.Builder webClientBuilder) {
    this.webclient = webClientBuilder.build();
}

    public String generateEmailReply(EmailRequest emailRequest){
        //we have to build the prompt first
        String prompt=buildPrompt(emailRequest);
        //then we have craft the request
        Map<String,Object> requestbody= Map.of(
                "contents",new Object[]{
                        Map.of("parts",new Object[]{
                                Map.of(
                                        "text",prompt
                                )
                                }

                        )
                }
        );
        //do request and get the response
//        String response=webclient.post().uri(geminiApiUrl+geminiApiKey).
//                header("Content-Type","application/json")
//                .bodyValue(requestbody)
//                .retrieve()
//                .bodyToMono(String.class)
//                .block();
        String response = webclient.post()
                .uri(geminiApiUrl)
                .header("Content-Type", "application/json")
                .header("X-goog-api-key", geminiApiKey)
                .bodyValue(requestbody)
                .retrieve()
                .bodyToMono(String.class)
                .block();



        //extract response and return
        return extractResponseContent(response);



    }

    private String extractResponseContent(String response) {
        try{
            ObjectMapper mapper=new ObjectMapper();
            JsonNode rootnode=mapper.readTree(response);
            return rootnode.path("candidates").get(0).path("content").path("parts")
                    .get(0).path("text").asText();
        }catch(Exception e){
            return "error processing request:"+e.getMessage();

        }
    }

    private String buildPrompt(EmailRequest emailRequest) {
        StringBuilder prompt=new StringBuilder();
        prompt.append("generate a professional email reply for the following email content . please dont generate a subject line");
        if(emailRequest.getTone()!=null && !emailRequest.getTone().isEmpty()){
            prompt.append("use a").append(emailRequest.getTone()).append("tone.");

        }prompt.append("\n Original email: \n").append(emailRequest.getEmailContent());

        return prompt.toString();
    }
}
