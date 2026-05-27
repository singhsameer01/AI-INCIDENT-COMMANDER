package com.incidentcommander.ai.infrastructure.health;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.ReactiveHealthIndicator;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component("aiModelHealth")
public class AIModelHealthIndicator implements ReactiveHealthIndicator {

    private final ChatModel chatModel;

    public AIModelHealthIndicator(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public Mono<Health> health() {
        return Mono.fromCallable(() -> {
            // Just check the model is instantiated (not a real API call to save costs)
            String modelName = chatModel.getClass().getSimpleName();
            return Health.up()
                    .withDetail("model", modelName)
                    .withDetail("status", "configured")
                    .build();
        }).onErrorResume(e -> Mono.just(
                Health.down().withDetail("error", e.getMessage()).build()
        ));
    }
}
