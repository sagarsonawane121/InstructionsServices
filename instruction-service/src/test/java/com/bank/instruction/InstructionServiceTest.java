package com.bank.instruction;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import java.math.BigDecimal;
import java.util.Optional;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
@ExtendWith(MockitoExtension.class)
class InstructionServiceTest {
 @Mock InstructionRepository repository;
 @Mock KafkaTemplate<String,String> kafka;
 @InjectMocks InstructionService service;
 @Test void createsPendingInstruction() throws Exception {
  when(repository.save(any(Instruction.class))).thenAnswer(call->{Instruction entity=call.getArgument(0);var id=Instruction.class.getDeclaredField("id");id.setAccessible(true);id.set(entity,1L);return entity;});
  var result=service.create(new InstructionRequest("GC1001","ACCOUNT_CREATION",BigDecimal.valueOf(500)));
  assertEquals("PENDING",result.getStatus());
  verify(repository).save(any(Instruction.class));
 }
 @Test void missingInstructionThrows404(){
  when(repository.findById(99L)).thenReturn(Optional.empty());
  var ex=assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.get(99L));
  assertEquals(404,ex.getStatusCode().value());
 }
}
