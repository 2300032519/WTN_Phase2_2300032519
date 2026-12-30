package com.wtn.marks;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "student-service")
public interface StudentClient {
    @GetMapping("/students/{id}")
    Object get(@PathVariable("id") Long id, @RequestHeader("Authorization") String token);
}
