package com.hms.chatbot.service;

import com.hms.chatbot.client.ProfileClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ProfileFeignService {

    private final ProfileClient profileClient;

    public ProfileFeignService(ProfileClient profileClient) {
        this.profileClient = profileClient;
    }

    public List<Map<String, Object>> getAllDoctors() {
        return profileClient.getAllDoctors();
    }
}