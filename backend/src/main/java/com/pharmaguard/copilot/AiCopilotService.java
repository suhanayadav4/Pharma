package com.pharmaguard.copilot;

import com.pharmaguard.expiry.ExpiryRiskService;
import com.pharmaguard.inventory.InventoryBatchRepository;
import com.pharmaguard.pharmacy.PharmacyContextHolder;
import com.pharmaguard.truth.StockDiscrepancyRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * AI Copilot Service — integrates with Google Gemini API to answer operational queries.
 *
 * DESIGN CONSTRAINT: This service only READS data. It has NO write access to inventory,
 * prescriptions, or any operational tables. It records its own query audit log only.
 */
@Service
public class AiCopilotService {

    private final AiCopilotQueryRepository queryRepo;
    private final ExpiryRiskService expiryRiskService;
    private final InventoryBatchRepository batchRepo;
    private final StockDiscrepancyRepository discrepancyRepo;

    @Value("${pharmaguard.gemini.api-key:}")
    private String geminiApiKey;

    @Value("${pharmaguard.gemini.model:gemini-1.5-flash}")
    private String geminiModel;

    public AiCopilotService(AiCopilotQueryRepository queryRepo,
                             ExpiryRiskService expiryRiskService,
                             InventoryBatchRepository batchRepo,
                             StockDiscrepancyRepository discrepancyRepo) {
        this.queryRepo = queryRepo;
        this.expiryRiskService = expiryRiskService;
        this.batchRepo = batchRepo;
        this.discrepancyRepo = discrepancyRepo;
    }

    @Transactional
    public CopilotResponse processQuery(String queryText, String askedBy) {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        AiCopilotQuery record = new AiCopilotQuery();
        record.setPharmacyId(pharmacyId);
        record.setQueryText(queryText);
        record.setCreatedBy(askedBy);
        record.setCreatedAt(LocalDateTime.now());

        try {
            // Build context from live data
            String context = buildOperationalContext(pharmacyId);
            String response = callGeminiApi(queryText, context);

            record.setResponseText(response);
            record.setSuccess(true);
            record.setModelUsed(geminiModel);
            queryRepo.save(record);

            return new CopilotResponse(response, true, null);
        } catch (Exception e) {
            record.setSuccess(false);
            record.setErrorMessage(e.getMessage());
            queryRepo.save(record);
            return new CopilotResponse(null, false, "AI service error: " + e.getMessage());
        }
    }

    private String buildOperationalContext(UUID pharmacyId) {
        StringBuilder ctx = new StringBuilder();
        ctx.append("=== PharmaGuard 360 Operational Context ===\n\n");

        try {
            List<ExpiryRiskService.ExpiryAlert> expiryAlerts = expiryRiskService.getExpiryAlerts(90);
            long critical = expiryAlerts.stream().filter(a -> "CRITICAL".equals(a.getRiskTier())).count();
            long high = expiryAlerts.stream().filter(a -> "HIGH".equals(a.getRiskTier())).count();
            double totalExposure = expiryAlerts.stream().mapToDouble(ExpiryRiskService.ExpiryAlert::getFinancialExposure).sum();
            ctx.append("EXPIRY RISK:\n");
            ctx.append("  Critical batches (<30 days): ").append(critical).append("\n");
            ctx.append("  High risk batches (31-60 days): ").append(high).append("\n");
            ctx.append("  Total financial exposure: ₹").append(String.format("%.2f", totalExposure)).append("\n\n");
        } catch (Exception ignored) {}

        try {
            long unresolved = discrepancyRepo.countUnresolvedByPharmacyId(pharmacyId);
            ctx.append("INVENTORY DISCREPANCIES:\n");
            ctx.append("  Unresolved discrepancies: ").append(unresolved).append("\n\n");
        } catch (Exception ignored) {}

        try {
            if (pharmacyId != null) {
                long recalledBatches = batchRepo.findByPharmacyIdAndStatus(pharmacyId, "RECALLED").size()
                        + batchRepo.findByPharmacyIdAndStatus(pharmacyId, "QUARANTINED").size();
                ctx.append("RECALLED/QUARANTINED BATCHES: ").append(recalledBatches).append("\n\n");
            }
        } catch (Exception ignored) {}

        ctx.append("=== End of Context ===\n");
        return ctx.toString();
    }

    private String callGeminiApi(String userQuery, String context) throws Exception {
        if (geminiApiKey == null || geminiApiKey.isBlank()) {
            // Fallback: rule-based response when no API key is configured
            return generateRuleBasedResponse(userQuery, context);
        }

        String prompt = "You are PharmaGuard 360 AI Copilot, an intelligent assistant for pharmacy operations. "
                + "Answer the user's question based ONLY on the operational context provided. "
                + "Be concise and precise. Do not make up data.\n\n"
                + "OPERATIONAL CONTEXT:\n" + context + "\n\n"
                + "USER QUESTION: " + userQuery;

        String requestBody = "{\"contents\":[{\"parts\":[{\"text\":" + escapeJson(prompt) + "}]}]}";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/"
                        + geminiModel + ":generateContent?key=" + geminiApiKey))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Gemini API error: HTTP " + response.statusCode());
        }

        // Extract text from Gemini response JSON
        String body = response.body();
        int textStart = body.indexOf("\"text\":");
        if (textStart < 0) throw new RuntimeException("Unexpected Gemini response format");
        int quoteStart = body.indexOf("\"", textStart + 7);
        int quoteEnd = body.indexOf("\"", quoteStart + 1);
        // Handle escaped chars simply
        return body.substring(quoteStart + 1, quoteEnd).replace("\\n", "\n").replace("\\\"", "\"");
    }

    private String generateRuleBasedResponse(String query, String context) {
        String lower = query.toLowerCase();
        if (lower.contains("expir")) {
            return "Based on current inventory:\n" + extractSection(context, "EXPIRY RISK");
        } else if (lower.contains("recall") || lower.contains("quarantin")) {
            return "Based on current inventory:\n" + extractSection(context, "RECALLED");
        } else if (lower.contains("discrepanc") || lower.contains("stock count")) {
            return "Based on current stock counts:\n" + extractSection(context, "INVENTORY DISCREPANCIES");
        } else {
            return "Here is the current operational summary:\n\n" + context;
        }
    }

    private String extractSection(String context, String sectionKey) {
        int start = context.indexOf(sectionKey);
        if (start < 0) return "No data available for this query.";
        int end = context.indexOf("\n\n", start);
        return end > 0 ? context.substring(start, end) : context.substring(start);
    }

    private String escapeJson(String text) {
        return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }

    public List<AiCopilotQuery> getQueryHistory() {
        UUID pharmacyId = PharmacyContextHolder.getRequiredPharmacyId();
        return queryRepo.findByPharmacyIdOrderByCreatedAtDesc(pharmacyId);
    }

    public record CopilotResponse(String answer, boolean success, String errorMessage) {}
}
