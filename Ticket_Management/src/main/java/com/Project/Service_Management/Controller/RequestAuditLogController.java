package com.Project.Service_Management.Controller;

import com.Project.Service_Management.DTO.RequestAuditLogDto;
import com.Project.Service_Management.Entity.*;
import com.Project.Service_Management.Exception.ResourceNotFoundException;
import com.Project.Service_Management.Service.RequestAuditLogService;
import com.Project.Service_Management.Service.ServiceRequestService;
import com.Project.Service_Management.Service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@AllArgsConstructor
@RestController
@RequestMapping("api/request-audits")
public class RequestAuditLogController {
    private RequestAuditLogService requestAuditLogService;
    private ServiceRequestService serviceRequestService;
    private UserService userService;

    @GetMapping
    public List<RequestAuditLogDto> getAllAudits(){
         List<RequestAuditLog> logs=requestAuditLogService.findAll();
         return logs.stream().map(this::convertToDto).toList();
    }

    @GetMapping("{id}")
    public RequestAuditLogDto getAuditById(@PathVariable int id){
        RequestAuditLog log = requestAuditLogService.findById(id);
        if (log == null) {
            throw new IllegalArgumentException("Audit log not found with id: " + id);
        }
        return convertToDto(log);
    }

    @PostMapping()
    public RequestAuditLogDto createAuditLog(@RequestBody Map<String,Object> body)
    {
        String action=(String) body.get("action");
        String oldstatus=(String) body.get("oldstatus");
        String newstatus=(String) body.get("newstatus");
        int serviceId =(int)body.get("serviceid");
        int changedBy=(int)body.get("changedby");
        AuditActions auditAction=(action!=null)?AuditActions.valueOf(action.toUpperCase()):AuditActions.CREATED;
        Status olderstatus=(oldstatus!=null)?Status.valueOf(oldstatus.toUpperCase()):Status.OPEN;
        Status newerstatus=(newstatus!=null)?Status.valueOf(newstatus.toUpperCase()):Status.OPEN;
        RequestAuditLog requestAuditLog=new RequestAuditLog(auditAction,olderstatus,newerstatus,LocalDateTime.now(),serviceRequestService.findById(serviceId),userService.findById(changedBy));
        requestAuditLogService.createRequestAuditLog(requestAuditLog);
        return convertToDto(requestAuditLog);
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRequestAuditLog(@PathVariable int id) {
        if (!requestAuditLogService.existsById(id)) {
            throw new ResourceNotFoundException("Request audit log not found with id: " + id);
        }
        requestAuditLogService.deleteRequestAuditLog(id);
    }

    private RequestAuditLogDto convertToDto(RequestAuditLog requestAuditLog) {
        if (requestAuditLog == null) {
            return null;
        }

        RequestAuditLogDto dto = new RequestAuditLogDto();
        dto.setId(requestAuditLog.getId());
        dto.setAction(requestAuditLog.getAction());
        dto.setChangedAt(requestAuditLog.getChangedAt());
        dto.setNewStatus(requestAuditLog.getNewStatus());
        dto.setOldStatus(requestAuditLog.getOldStatus());
        
        if (requestAuditLog.getServiceRequest() != null) {
            dto.setServiceRequestTitle(requestAuditLog.getServiceRequest().getTitle());
        }
        
        if (requestAuditLog.getChangedBy() != null) {
            dto.setChangedByUserName(requestAuditLog.getChangedBy().getName());
        }
        
        return dto;
    }
}
