package com.codecraft.bevtrace.platform.incident.interfaces.acl;

import com.codecraft.bevtrace.platform.incident.application.queryservices.IncidentRecordQueryService;
import com.codecraft.bevtrace.platform.incident.domain.model.aggregates.IncidentRecord;
import com.codecraft.bevtrace.platform.incident.domain.model.queries.GetAllIncidentRecordsQuery;
import com.codecraft.bevtrace.platform.incident.domain.model.queries.GetIncidentRecordByIdQuery;
import com.codecraft.bevtrace.platform.incident.domain.model.valueobjects.IncidentStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The only door other contexts use to ask the incident context about the incidents of a shipment.
 */
@Service
@Transactional(readOnly = true)
public class IncidentContextFacade {

    /**
     * Incident detected on a shipment.
     *
     * @param id         incident
     * @param logId      traceability log of the shipment
     * @param severity   MEDIUM, HIGH or CRITICAL
     * @param status     OPEN, ACKNOWLEDGED or RESOLVED
     * @param detectedAt moment of the detection
     */
    public record IncidentView(Long id, Long logId, String severity, String status, Instant detectedAt) {
    }

    private static final List<String> UNRESOLVED = List.of(IncidentStatus.OPEN.name(), IncidentStatus.ACKNOWLEDGED.name());

    private final IncidentRecordQueryService incidents;

    public IncidentContextFacade(IncidentRecordQueryService incidents) {
        this.incidents = incidents;
    }

    public Optional<IncidentView> incident(Long incidentId) {
        return incidents.handle(new GetIncidentRecordByIdQuery(incidentId)).map(IncidentContextFacade::view);
    }

    /**
     * Incidents not resolved yet, the most recent first.
     */
    public List<IncidentView> unresolvedIncidents() {
        var query = new GetAllIncidentRecordsQuery(Map.of("status", UNRESOLVED), "detectedAt", "desc", null);
        return incidents.handle(query).stream().map(IncidentContextFacade::view).toList();
    }

    /**
     * Incidents of a shipment, identified by its traceability log.
     */
    public List<IncidentView> incidentsOfLog(Long logId) {
        var query = new GetAllIncidentRecordsQuery(Map.of("logId", List.of(String.valueOf(logId))), null, null, null);
        return incidents.handle(query).stream().map(IncidentContextFacade::view).toList();
    }

    public boolean hasUnresolvedIncidents(Long logId) {
        return incidentsOfLog(logId).stream().anyMatch(incident -> UNRESOLVED.contains(incident.status()));
    }

    private static IncidentView view(IncidentRecord incident) {
        return new IncidentView(incident.getId(), incident.getLogId(), incident.getSeverity().name(),
                incident.getStatus().name(), incident.getDetectedAt());
    }
}
