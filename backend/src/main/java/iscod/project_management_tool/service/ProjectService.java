package iscod.project_management_tool.service;

import iscod.project_management_tool.dto.request.CreateProjectRequest;
import iscod.project_management_tool.dto.request.InviteMemberRequest;
import iscod.project_management_tool.dto.request.UpdateRoleRequest;
import iscod.project_management_tool.dto.response.MemberResponse;
import iscod.project_management_tool.dto.response.ProjectResponse;
import iscod.project_management_tool.exception.ForbiddenException;
import iscod.project_management_tool.exception.ResourceNotFoundException;
import iscod.project_management_tool.model.*;
import iscod.project_management_tool.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMemberRepository memberRepository;
    private final EmailService emailService;

    public ProjectService(ProjectRepository projectRepository,
            UserRepository userRepository,
            ProjectMemberRepository memberRepository,
            EmailService emailService) {
		this.projectRepository = projectRepository;
		this.userRepository    = userRepository;
		this.memberRepository  = memberRepository;
		this.emailService      = emailService;
    }

    // Creer un projet et automatiquement mettre le createur en ADMIN
    public ProjectResponse createProject(CreateProjectRequest request) {
        AppUser creator = userRepository.findById(request.getCreatedByUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouve"));

        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setStartingDate(LocalDate.parse(request.getStartingDate()));

        Project saved = projectRepository.save(project);

        // Le createur devient automatiquement ADMIN
        ProjectMember adminMember = new ProjectMember(saved, creator, Role.ADMIN);
        memberRepository.save(adminMember);

        return toResponse(saved);
    }

    // Inviter un membre par email (ADMIN seulement)
    public MemberResponse inviteMember(Long projectId, InviteMemberRequest request) {
        // Verifier que celui qui invite est bien ADMIN
        checkAdminRole(projectId, request.getRequestedByUserId());

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Projet non trouve"));

        AppUser userToInvite = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Aucun utilisateur avec cet email : " + request.getEmail()));

        // Verifier que l'utilisateur n'est pas deja membre
        if (memberRepository.existsByProjectIdAndUserId(projectId, userToInvite.getId())) {
            throw new IllegalArgumentException("Cet utilisateur est deja membre du projet");
        }

        Role role = Role.valueOf(request.getRole().toUpperCase());
        ProjectMember member = new ProjectMember(project, userToInvite, role);
        memberRepository.save(member);
        
        emailService.sendInvitation(
        	    userToInvite.getEmail(),
        	    userToInvite.getUsername(),
        	    project.getName(),
        	    role.name()
        );
        return new MemberResponse(
                userToInvite.getId(),
                userToInvite.getUsername(),
                userToInvite.getEmail(),
                role.name()
        );
    }

    // Changer le role d'un membre (ADMIN seulement)
    public MemberResponse updateMemberRole(Long projectId, Long userId, UpdateRoleRequest request) {
        // Verifier que celui qui change est bien ADMIN
        checkAdminRole(projectId, request.getRequestedByUserId());

        ProjectMemberId memberId = new ProjectMemberId(projectId, userId);
        ProjectMember member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Membre non trouve dans ce projet"));

        Role newRole = Role.valueOf(request.getRole().toUpperCase());
        member.setRole(newRole);
        memberRepository.save(member);

        return new MemberResponse(
                member.getUser().getId(),
                member.getUser().getUsername(),
                member.getUser().getEmail(),
                newRole.name()
        );
    }

    // Lister les membres d'un projet
    public List<MemberResponse> getMembers(Long projectId) {
        return memberRepository.findByProjectId(projectId)
                .stream()
                .map(m -> new MemberResponse(
                        m.getUser().getId(),
                        m.getUser().getUsername(),
                        m.getUser().getEmail(),
                        m.getRole().name()
                ))
                .collect(Collectors.toList());
    }

    // Recuperer tous les projets d'un user
    public List<ProjectResponse> getProjectsByUser(Long userId) {
        return memberRepository.findByUserId(userId)
                .stream()
                .map(m -> toResponse(m.getProject()))
                .collect(Collectors.toList());
    }

    // Recuperer tous les projets
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // Recuperer un projet par id
    public ProjectResponse getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projet non trouve : " + id));
        return toResponse(project);
    }

    // Verifier qu'un user est bien ADMIN sur un projet
    private void checkAdminRole(Long projectId, Long userId) {
        ProjectMember member = memberRepository.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ForbiddenException("Vous n'etes pas membre de ce projet"));
        if (member.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Seul un administrateur peut effectuer cette action");
        }
    }
    
    public void removeMember(Long projectId, Long userId, Long requestedByUserId) {
        checkAdminRole(projectId, requestedByUserId);

        ProjectMemberId memberId = new ProjectMemberId(projectId, userId);
        ProjectMember member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Membre non trouve"));

        memberRepository.delete(member);
    }

    private ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getStartingDate(),
                project.getCreatedAt()
        );
    }
}
