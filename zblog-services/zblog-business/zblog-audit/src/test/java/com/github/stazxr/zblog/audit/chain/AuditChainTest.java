package com.github.stazxr.zblog.audit.chain;

import com.github.stazxr.zblog.audit.config.properties.AuditPolicyProperties;
import com.github.stazxr.zblog.audit.config.properties.AuditProcessorProperties;
import com.github.stazxr.zblog.audit.enums.AuditDecision;
import com.github.stazxr.zblog.audit.model.AuditContext;
import com.github.stazxr.zblog.audit.model.AuditResult;
import com.github.stazxr.zblog.audit.model.ProcessorResult;
import com.github.stazxr.zblog.audit.processor.AuditProcessor;
import com.github.stazxr.zblog.audit.registry.ProcessorRegistry;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuditChainTest {
    private final ProcessorRegistry registry = mock(ProcessorRegistry.class);
    private final AuditChain chain = new AuditChain(registry);
    private final AuditPolicyProperties policy = new AuditPolicyProperties();
    private final AuditContext context = new AuditContext("original", null);

    private AuditProcessorProperties processor(String name, int order, AuditDecision decision, String text) {
        AuditProcessorProperties config = new AuditProcessorProperties();
        config.setOrder(order);
        config.setName(name);
        config.setEnabled(true);
        AuditProcessor processor = mock(AuditProcessor.class);
        ProcessorResult result = new ProcessorResult();
        result.setDecision(decision);
        result.setContent(text);
        when(processor.process(context)).thenReturn(result);
        when(registry.get(name)).thenReturn(processor);
        return config;
    }

    @Test
    void appliesChangesInOrderWithoutMutatingSharedPolicy() {
        context.setContent("original");
        policy.setProcessors(Collections.unmodifiableList(Arrays.asList(
                processor("unused", 3, AuditDecision.MANUAL, null),
                processor("reject", 2, AuditDecision.REJECT, null),
                processor("edit", 1, AuditDecision.MODIFY, "changed"))));
        AuditResult result = chain.execute(context, policy);
        assertEquals(AuditDecision.REJECT, result.getDecision());
        assertEquals("changed", context.getContent());
        assertEquals(2, result.getTraces().size());
        assertEquals("unused", policy.getProcessors().get(0).getName());
        verify(registry, never()).get("unused");
    }

    @Test
    void emptyReplacementGoesToManualReviewAndTraceAgrees() {
        context.setContent("original");
        policy.setProcessors(Collections.singletonList(processor("edit", 1, AuditDecision.MODIFY, " ")));
        AuditResult result = chain.execute(context, policy);
        assertEquals(AuditDecision.MANUAL, result.getDecision());
        assertEquals("MANUAL", result.getTraces().get(0).getStatus());
        assertEquals("original", context.getContent());
    }
}
