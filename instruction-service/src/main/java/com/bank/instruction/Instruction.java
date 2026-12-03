package com.bank.instruction;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="instructions")
public class Instruction {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String customerId;
 @Column(nullable=false) private String type;
 @Column(nullable=false,precision=18,scale=2) private BigDecimal amount;
 @Column(nullable=false) private String status;
 private Instant createdAt;
 protected Instruction(){}
 public Instruction(String customerId,String type,BigDecimal amount){this.customerId=customerId;this.type=type;this.amount=amount;this.status="PENDING";this.createdAt=Instant.now();}
 public Long getId(){return id;}
 public String getCustomerId(){return customerId;}
 public String getType(){return type;}
 public BigDecimal getAmount(){return amount;}
 public String getStatus(){return status;}
 public Instant getCreatedAt(){return createdAt;}
 public void setStatus(String status){this.status=status;}
}
