package com.tardus.schedulerbackend.application;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

@RestController
@RequestMapping("/api/application-updates")
@CrossOrigin(origins = "http://localhost:5173")
public class ApplicationUpdatesController {
    
    @Autowired
    private ApplicationUpdateService updateService;
    
    @GetMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamUpdates(@RequestParam(required = false) Long userId,
                                   @RequestParam(required = false) String email) {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        
        // Register emitter based on userId or email
        if (userId != null) {
            updateService.registerEmitter(userId, emitter);
        } else if (email != null) {
            updateService.registerEmitter(email, emitter);
        }
        
        // Remove emitter on completion or timeout
        emitter.onCompletion(() -> {
            if (userId != null) updateService.removeEmitter(userId);
            if (email != null) updateService.removeEmitter(email);
        });
        
        emitter.onTimeout(() -> {
            if (userId != null) updateService.removeEmitter(userId);
            if (email != null) updateService.removeEmitter(email);
        });
        
        // Send initial connection message
        try {
            emitter.send(SseEmitter.event()
                    .name("connected")
                    .data("Connection established"));
        } catch (IOException e) {
            emitter.completeWithError(e);
        }
        
        return emitter;
    }
}

