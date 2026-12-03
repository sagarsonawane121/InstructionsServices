package com.bank.instruction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface InstructionRepository extends JpaRepository<Instruction,Long> {
 Page<Instruction> findByCustomerId(String customerId,Pageable pageable);
}
