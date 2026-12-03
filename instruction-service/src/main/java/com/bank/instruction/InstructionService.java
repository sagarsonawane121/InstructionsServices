package com.bank.instruction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Service
public class InstructionService {
 private final InstructionRepository repository;
 private final KafkaTemplate<String,String> kafka;
 public InstructionService(InstructionRepository repository,KafkaTemplate<String,String> kafka){this.repository=repository;this.kafka=kafka;}
 @Transactional public Instruction create(InstructionRequest request){
  var saved=repository.save(new Instruction(request.customerId(),request.type(),request.amount()));
  // Demo event publishing; use a transactional outbox for production reliability.
  kafka.send("instructions.created",saved.getCustomerId(),saved.getId().toString());
  return saved;
 }
 @Transactional(readOnly=true) public Instruction get(long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Instruction not found"));}
 @Transactional(readOnly=true) public Page<Instruction> list(String customerId,Pageable pageable){return customerId==null?repository.findAll(pageable):repository.findByCustomerId(customerId,pageable);}
 @Transactional public Instruction updateStatus(long id,String status){
  if(!java.util.Set.of("PENDING","PROCESSING","COMPLETED","FAILED").contains(status))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid status");
  var i=get(id);i.setStatus(status);return i;
 }
 @Transactional public void delete(long id){if(!repository.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Instruction not found");repository.deleteById(id);}
}
