package com.hms.chatbot.client;

import com.hms.chatbot.config.FeignClientInterceptor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

@FeignClient(
        name = "ProfileMS",
        configuration = FeignClientInterceptor.class
)
public interface ProfileClient {

    @GetMapping("/profile/doctor/getAll")
    List<Map<String, Object>> getAllDoctors();
}