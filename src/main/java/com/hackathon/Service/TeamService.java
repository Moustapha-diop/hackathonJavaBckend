package com.hackathon.Service;

import com.hackathon.Repository.TeamMemberRepository;
import com.hackathon.Repository.TeamRepository;
import com.hackathon.Repository.UserRepository;
import com.hackathon.dto.TeamMemberResponse;
import com.hackathon.dto.TeamRequest;
import com.hackathon.dto.TeamResponse;
import com.hackathon.entities.Team;
import com.hackathon.entities.TeamMember;
import com.hackathon.entities.User;
import com.hackathon.exception.BadRequestException;
import com.hackathon.exception.ForbiddenOperationException;
import com.hackathon.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TeamService {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TeamMemberRepository teamMemberRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Team createTeam(TeamRequest request, String username) {
        User user = getUser(username);

        if (teamMemberRepository.findByUser(user).isPresent()) {
            throw new BadRequestException("Vous faites deja partie d'une equipe");
        }
        if (teamRepository.existsByName(request.getName())) {
            throw new BadRequestException("Ce nom d'equipe existe deja");
        }

        Team team = new Team();
        team.setName(request.getName());
        team.setCreatedBy(user);
        team = teamRepository.save(team);

        TeamMember member = new TeamMember();
        member.setUser(user);
        member.setTeam(team);
        teamMemberRepository.save(member);

        return team;
    }

    @Transactional
    public Team joinTeam(Integer teamId, String username) {
        User user = getUser(username);
        Team team = getTeam(teamId);

        if (teamMemberRepository.findByUser(user).isPresent()) {
            throw new BadRequestException("Vous faites deja partie d'une equipe. Quittez-la avant d'en rejoindre une autre.");
        }

        TeamMember member = new TeamMember();
        member.setUser(user);
        member.setTeam(team);
        teamMemberRepository.save(member);

        return team;
    }

    @Transactional
    public void leaveTeam(Integer teamId, String username) {
        User user = getUser(username);
        Team team = getTeam(teamId);

        boolean isMember = teamMemberRepository.existsByUserAndTeam(user, team);
        if (!isMember) {
            throw new ForbiddenOperationException("Vous n'etes pas membre de cette equipe");
        }

        teamMemberRepository.deleteByUserAndTeam(user, team);
    }

    @Transactional(readOnly = true)
    public List<TeamResponse> getAllTeams() {
        return teamRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TeamResponse getTeamById(Integer teamId) {
        return toResponse(getTeam(teamId));
    }

    @Transactional(readOnly = true)
    public List<TeamMemberResponse> getTeamMembers(Integer teamId) {
        Team team = getTeam(teamId);
        return teamMemberRepository.findByTeam(team).stream()
                .map(m -> new TeamMemberResponse(m.getUser().getId(), m.getUser().getUsername(), m.getUser().getEmail()))
                .collect(Collectors.toList());
    }

    /**
     * Verifie que l'utilisateur courant appartient bien a l'equipe donnee.
     * Utilise par ProjectService pour restreindre la soumission/modification de projet.
     */
    @Transactional(readOnly = true)
    public boolean isMemberOfTeam(String username, Integer teamId) {
        User user = getUser(username);
        Team team = getTeam(teamId);
        return teamMemberRepository.existsByUserAndTeam(user, team);
    }

    @Transactional(readOnly = true)
    public Team getMyTeam(String username) {
        User user = getUser(username);
        TeamMember member = teamMemberRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Vous ne faites partie d'aucune equipe"));
        return member.getTeam();
    }

    public void deleteTeam(Integer teamId) {
        if (!teamRepository.existsById(teamId)) {
            throw new ResourceNotFoundException("Equipe introuvable : " + teamId);
        }
        teamRepository.deleteById(teamId);
    }

    public TeamResponse toResponse(Team team) {
        List<TeamMemberResponse> members = teamMemberRepository.findByTeam(team).stream()
                .map(m -> new TeamMemberResponse(m.getUser().getId(), m.getUser().getUsername(), m.getUser().getEmail()))
                .collect(Collectors.toList());
        return new TeamResponse(team.getId(), team.getName(), team.getCreatedBy().getUsername(), members, team.getProject() != null);
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + username));
    }

    private Team getTeam(Integer teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Equipe introuvable : " + teamId));
    }
}
