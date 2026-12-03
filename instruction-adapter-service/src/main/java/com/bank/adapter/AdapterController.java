package com.bank.adapter;

import org.springframework.web.bind.annotation.*;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
@RestController @RequestMapping("/api/adapter")
public class AdapterController {
 @PostMapping("/process/{id}") public String process(@PathVariable long id){return "Processing requested for instruction "+id;}
}
@Component class InstructionConsumer {
 @KafkaListener(topics="instructions.created",groupId="instruction-adapter")
 public void onCreated(String id){System.out.println("New instruction event received: "+id);}
}
