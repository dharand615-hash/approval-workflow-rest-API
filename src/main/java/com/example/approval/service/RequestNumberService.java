package com.example.approval.service;
import java.time.Year;
import java.time.ZoneOffset;
import java.util.UUID;
import org.springframework.stereotype.Service;
@Service
public class RequestNumberService {
 public String next(){return "REQ-"+Year.now(ZoneOffset.UTC).getValue()+"-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();}
}
