package com.incidentcommander.analysis.infrastructure.detection.engine;

import com.incidentcommander.analysis.domain.model.DetectionContext;
import com.incidentcommander.common.enums.IncidentSeverity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Evaluates all registered {@link DetectionRule} instances against a
 * {@link DetectionContext} and returns the single highest-severity result.
 *
 * <p>Rules are evaluated in parallel (conceptually) and the result with the
 * numerically lowest ordinal in {@link IncidentSeverity} (P0 < P1 < P2 < P3)
 * is returned so that the most critical finding always surfaces.</p>
 */
@Service
public class RuleBasedDetectionEngine {

    private static final Logger log = LoggerFactory.getLogger(RuleBasedDetectionEngine.class);

    private final List<DetectionRule> rules;

    public RuleBasedDetectionEngine(List<DetectionRule> rules) {
        this.rules = List.copyOf(rules);
    }

    /**
     * Evaluates all rules and returns the most severe result, if any fired.
     *
     * @param context telemetry context for a service window
     * @return the highest-severity {@link DetectionResult}, or empty if no rule fired
     */
    public Optional<DetectionResult> evaluate(DetectionContext context) {
        return rules.stream()
                .map(rule -> safeEvaluate(rule, context))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .min(Comparator.comparingInt(r -> r.severity().ordinal()));
    }

    private Optional<DetectionResult> safeEvaluate(DetectionRule rule, DetectionContext context) {
        try {
            return rule.evaluate(context);
        } catch (Exception ex) {
            log.warn("Detection rule '{}' threw an exception for service '{}': {}",
                    rule.getName(), context.serviceName(), ex.getMessage(), ex);
            return Optional.empty();
        }
    }
}
