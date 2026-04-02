package com.tardus.schedulerbackend.application;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class ApplicationUpdateService {
    
    // Store SSE emitters per user
    private final ConcurrentMap<Long, SseEmitter> userEmitters = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, SseEmitter> emailEmitters = new ConcurrentHashMap<>();
    
    public void notifyApplicationUpdate(Long userId, String email, JobApplication application) {
        // Notify by userId
        if (userId != null) {
            SseEmitter emitter = userEmitters.get(userId);
            if (emitter != null) {
                try {
                    emitter.send(SseEmitter.event()
                            .name("application-update")
                            .data(application));
                } catch (IOException e) {
                    userEmitters.remove(userId);
                }
            }
        }
        
        // Notify by email
        if (email != null && !email.isEmpty()) {
            SseEmitter emitter = emailEmitters.get(email);
            if (emitter != null) {
                try {
                    emitter.send(SseEmitter.event()
                            .name("application-update")
                            .data(application));
                } catch (IOException e) {
                    emailEmitters.remove(email);
                }
            }
        }
    }
    
    public void registerEmitter(Long userId, SseEmitter emitter) {
        cleanupOldEmitters(userId);
        userEmitters.put(userId, emitter);
    }
    
    public void registerEmitter(String email, SseEmitter emitter) {
        cleanupOldEmitters(email);
        emailEmitters.put(email, emitter);
    }
    
    public void removeEmitter(Long userId) {
        userEmitters.remove(userId);
    }
    
    public void removeEmitter(String email) {
        emailEmitters.remove(email);
    }
    
    private void cleanupOldEmitters(Long userId) {
        SseEmitter old = userEmitters.remove(userId);
        if (old != null) {
            try {
                old.complete();
            } catch (Exception e) {
                // Ignore cleanup errors
            }
        }
    }
    
    private void cleanupOldEmitters(String email) {
        SseEmitter old = emailEmitters.remove(email);
        if (old != null) {
            try {
                old.complete();
            } catch (Exception e) {
                // Ignore cleanup errors
            }
        }
    }
}

