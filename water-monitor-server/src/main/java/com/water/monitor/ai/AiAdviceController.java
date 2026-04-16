package com.water.monitor.ai;

import com.water.monitor.ai.dto.AiAdviceRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/ai")
public class AiAdviceController {

    private final AiAdviceService aiAdviceService;

    public AiAdviceController(AiAdviceService aiAdviceService) {
        this.aiAdviceService = aiAdviceService;
    }

    @GetMapping(value = "/advice/stream", produces = "text/event-stream")
    public SseEmitter stream(AiAdviceRequest req) {
        return aiAdviceService.streamAdvice(req);
    }
}
