package com.bank.instruction;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.data.domain.*;
import jakarta.validation.Valid;
@RestController @RequestMapping("/api/instructions")
public class InstructionController {
 private final InstructionService service;
 private final AdapterClient adapter;
 public InstructionController(InstructionService service,AdapterClient adapter){this.service=service;this.adapter=adapter;}
 @PostMapping public ResponseEntity<Instruction> create(@Valid @RequestBody InstructionRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));}
 @GetMapping("/{id}") public Instruction get(@PathVariable long id){return service.get(id);}
 @GetMapping public Page<Instruction> list(@RequestParam(required=false) String customerId,Pageable pageable){return service.list(customerId,pageable);}
 @PatchMapping("/{id}/status") public Instruction status(@PathVariable long id,@RequestParam String value){return service.updateStatus(id,value);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable long id){service.delete(id);return ResponseEntity.noContent().build();}
 @PostMapping("/{id}/process") public String process(@PathVariable long id){service.get(id);return adapter.process(id);}
}
