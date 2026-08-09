package com.hackathon.Service;

import com.hackathon.Repository.EvaluationRepository;
import com.hackathon.Repository.ProjectRepository;
import com.hackathon.Repository.SettingsRepository;
import com.hackathon.dto.LeaderboardEntry;
import com.hackathon.entities.Evaluation;
import com.hackathon.entities.Project;
import com.hackathon.entities.Settings;
import com.hackathon.exception.ForbiddenOperationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeaderboardService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private EvaluationRepository evaluationRepository;

    @Autowired
    private SettingsRepository settingsRepository;

    /**
     * Calcule le classement. Si les resultats ne sont pas encore publies,
     * seuls ADMIN et JURY peuvent le consulter (isPrivileged = true).
     */
    @Transactional(readOnly = true)
    public List<LeaderboardEntry> getLeaderboard(boolean isPrivileged) {
        Settings settings = getSettings();
        if (!settings.isResultsPublished() && !isPrivileged) {
            throw new ForbiddenOperationException("Les resultats n'ont pas encore ete publies par l'administrateur");
        }

        List<Project> projects = projectRepository.findAll();

        List<LeaderboardEntry> entries = projects.stream()
                .map(project -> {
                    List<Evaluation> evaluations = evaluationRepository.findByProject(project);
                    double average = evaluations.stream()
                            .mapToDouble(Evaluation::getScore)
                            .average()
                            .orElse(0.0);
                    return new LeaderboardEntry(0, project.getTeam().getId(), project.getTeam().getName(),
                            project.getId(), project.getTitle(), Math.round(average * 100.0) / 100.0, evaluations.size());
                })
                .sorted(Comparator.comparingDouble(LeaderboardEntry::getAverageScore).reversed())
                .collect(Collectors.toList());

        // Attribution du rang apres tri
        for (int i = 0; i < entries.size(); i++) {
            entries.get(i).setRank(i + 1);
        }

        return entries;
    }

    public boolean arePublished() {
        return getSettings().isResultsPublished();
    }

    public void setPublished(boolean published) {
        Settings settings = getSettings();
        settings.setResultsPublished(published);
        settingsRepository.save(settings);
    }

    private Settings getSettings() {
        return settingsRepository.findById(1)
                .orElseGet(() -> settingsRepository.save(new Settings(1, false)));
    }
}
