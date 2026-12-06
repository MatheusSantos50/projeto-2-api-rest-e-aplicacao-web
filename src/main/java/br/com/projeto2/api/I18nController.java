package br.com.projeto2.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.MessageSource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/i18n")
@Tag(name = "Internacionalização", description = "Mensagens localizadas para a interface web.")
public class I18nController {

    private static final List<String> WEB_KEYS = List.of(
            "web.title", "web.subtitle", "web.language", "web.langPortuguese", "web.langEnglish",
            "web.loginTitle", "web.username", "web.password", "web.signIn", "web.loginHint",
            "web.logout", "web.welcome", "web.filters", "web.attackType", "web.protocol",
            "web.severity", "web.fromDate", "web.toDate", "web.apply", "web.clear",
            "web.records", "web.id", "web.timestamp", "web.source", "web.destination",
            "web.attack", "web.severityHeader", "web.action", "web.previous", "web.next",
            "web.pageSummary", "web.noRecords", "web.statistics", "web.attackTypeHeader",
            "web.totalHeader", "web.noStatistics", "web.reportTitle", "web.reportDescription",
            "web.generateReport", "web.reportStarting", "web.reportProcessing", "web.reportFailed",
            "web.downloadReport", "web.reportTimeout",
            "web.requestFailed", "web.loginRequired", "web.loginSuccess", "web.reportReady",
            "web.footer", "web.createRecordTitle", "web.editRecordTitle", "web.recordFormHint",
            "web.timestampRequired", "web.sourcePort", "web.destinationPort", "web.packetLength",
            "web.saveRecord", "web.cancelEdit", "web.operations", "web.editRecord", "web.deleteRecord",
            "web.confirmDelete", "web.recordCreated", "web.recordUpdated", "web.recordDeleted");

    private final MessageSource messageSource;

    public I18nController(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @GetMapping("/messages")
    @Operation(summary = "Listar mensagens no idioma indicado em Accept-Language")
    public Map<String, String> messages(Locale locale) {
        Map<String, String> messages = new LinkedHashMap<>();
        for (String key : WEB_KEYS) {
            messages.put(key, messageSource.getMessage(key, null, locale));
        }
        return messages;
    }
}
