package com.dxvalley.crowdfunding.campaign.campaignCollaborator;

import com.dxvalley.crowdfunding.campaign.campaignCollaborator.dto.CollaborationReq;
import com.dxvalley.crowdfunding.campaign.campaignCollaborator.dto.CollaboratorResponse;
import com.dxvalley.crowdfunding.utils.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/collaborators")
@Tag(name = "Collaborators API.")
public class CollaboratorController {
    private final CollaboratorService collaboratorService;

    public CollaboratorController(CollaboratorService collaboratorService) {
        this.collaboratorService = collaboratorService;
    }

    @GetMapping({"/{id}"})
    public ResponseEntity<CollaboratorResponse> getCollaborator(@PathVariable Long id) {
        return ResponseEntity.ok(collaboratorService.getCollaboratorById(id));
    }

    @GetMapping({"/by-campaign/{campaignId}"})
    public ResponseEntity<List<CollaboratorResponse>> getUserCollaborators(@PathVariable Long campaignId) {
        return ResponseEntity.ok(collaboratorService.getCollaboratorByCampaignId(campaignId));
    }

    @PostMapping({"/invite"})
    public ResponseEntity<?> sendInvitation(@RequestBody @Valid CollaborationReq collaborationReq) {
        collaboratorService.sendInvitation(collaborationReq);
        return ApiResponse.success("Invitation sent successfully");
    }

    @PutMapping({"/{id}/respond-to-invitation"})
    public ResponseEntity<ApiResponse> acceptInvitation(@PathVariable Long id, @RequestParam boolean accepted) {
        return collaboratorService.respondToCollaborationInvitation(id, accepted);
    }

    @DeleteMapping({"/{id}"})
    public ResponseEntity<ApiResponse> deleteCollaborator(@PathVariable Long id) {
        return collaboratorService.deleteCollaborator(id);
    }

}
