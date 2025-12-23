package com.sashank.replyoo.app;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("api/email")
@CrossOrigin(origins = "*")
//@AllArgsConstructor
public class EmailGeneratorController {
//    @Autowired
    private final  EmailGeneratorService emailgeneratorservice;

    @PostMapping("/generate")
    public ResponseEntity<String> generateEmail(@RequestBody EmailRequest emailRequest){
        String response=emailgeneratorservice.generateEmailReply(emailRequest);
        return ResponseEntity.ok(response);

    }

    public EmailGeneratorController(EmailGeneratorService emailgeneratorservice) {
        this.emailgeneratorservice = emailgeneratorservice;
    }
}
