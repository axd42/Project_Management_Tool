package iscod.project_management_tool.controller;

import iscod.project_management_tool.dto.request.CreateProjectRequest;
import iscod.project_management_tool.dto.request.InviteMemberRequest;
import iscod.project_management_tool.dto.request.UpdateRoleRequest;
import iscod.project_management_tool.dto.response.MemberResponse;
import iscod.project_management_tool.dto.response.ProjectResponse;
import iscod.project_management_tool.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost"})
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // POST /api/projects -> creer un projet
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@RequestBody CreateProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(request));
    }

    // GET /api/projects -> liste tous les projets
    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    // GET /api/projects/user/{userId} -> projets d'un user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ProjectResponse>> getProjectsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(projectService.getProjectsByUser(userId));
    }

    // GET /api/projects/{id} -> un projet par id
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    // GET /api/projects/{id}/members -> membres d'un projet
    @GetMapping("/{id}/members")
    public ResponseEntity<List<MemberResponse>> getMembers(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getMembers(id));
    }

    // POST /api/projects/{id}/members -> inviter un membre
    @PostMapping("/{id}/members")
    public ResponseEntity<MemberResponse> inviteMember(@PathVariable Long id,
                                                        @RequestBody InviteMemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.inviteMember(id, request));
    }

    // PUT /api/projects/{id}/members/{userId} -> changer le role
    @PutMapping("/{id}/members/{userId}")
    public ResponseEntity<MemberResponse> updateMemberRole(@PathVariable Long id,
                                                            @PathVariable Long userId,
                                                            @RequestBody UpdateRoleRequest request) {
        return ResponseEntity.ok(projectService.updateMemberRole(id, userId, request));
    }
    
    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<Void> removeMember(@PathVariable Long id,
                                              @PathVariable Long userId,
                                              @RequestParam Long requestedByUserId) {
        projectService.removeMember(id, userId, requestedByUserId);
        return ResponseEntity.noContent().build();
    }
}
