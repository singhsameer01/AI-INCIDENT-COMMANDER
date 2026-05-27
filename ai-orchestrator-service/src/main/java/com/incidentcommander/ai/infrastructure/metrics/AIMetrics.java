package com.incidentcommander.ai.infrastructure.metrics;

import io.micrometer.core.instrument.*;
import org.springframework.stereotype.Component;

@Component
public class AIMetrics {
    private final Timer analysisLatency;
    private final DistributionSummary confidenceScore;
    private final Counter inputTokens;
    private final Counter outputTokens;
    private final Timer ragRetrievalLatency;
    private final Counter toolCallsTotal;
    private final Timer toolCallLatency;

    public AIMetrics(MeterRegistry registry) {
        this.analysisLatency = Timer.builder("ai.analysis.latency")
                .description("End-to-end AI analysis pipeline latency")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);
        this.confidenceScore = DistributionSummary.builder("ai.analysis.confidence")
                .description("AI analysis confidence score distribution")
                .scale(100).maximumExpectedValue(100.0)
                .register(registry);
        this.inputTokens = Counter.builder("ai.tokens.input")
                .description("Total input tokens consumed").register(registry);
        this.outputTokens = Counter.builder("ai.tokens.output")
                .description("Total output tokens generated").register(registry);
        this.ragRetrievalLatency = Timer.builder("rag.retrieval.latency")
                .description("RAG knowledge base retrieval latency").register(registry);
        this.toolCallsTotal = Counter.builder("ai.tool.calls.total")
                .description("Total AI tool calls made").register(registry);
        this.toolCallLatency = Timer.builder("ai.tool.calls.latency")
                .description("AI tool call execution latency").register(registry);
    }

    public Timer getAnalysisLatency() { return analysisLatency; }
    public void recordConfidence(double score) { confidenceScore.record(score * 100); }
    public void addInputTokens(double count) { inputTokens.increment(count); }
    public void addOutputTokens(double count) { outputTokens.increment(count); }
    public Timer getRagLatency() { return ragRetrievalLatency; }
    public void toolCalled() { toolCallsTotal.increment(); }
    public Timer getToolLatency() { return toolCallLatency; }
}
