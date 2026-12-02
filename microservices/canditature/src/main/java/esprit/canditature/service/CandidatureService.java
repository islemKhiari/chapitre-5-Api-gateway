package esprit.canditature.service;

import esprit.canditature.DTO.Candidate;
import esprit.canditature.DTO.CandidatureRequest;
import esprit.canditature.DTO.CandidatureResponse;
import esprit.canditature.DTO.JobResponse;
import esprit.canditature.FeignClient.CandidatClient;
import esprit.canditature.FeignClient.JobClient;
import esprit.canditature.entity.Candidature;
import esprit.canditature.exception.BadRequestException;
import esprit.canditature.exception.ConflictException;
import esprit.canditature.exception.ResourceNotFoundException;
import esprit.canditature.repository.CandidatureRepository;
import feign.FeignException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class CandidatureService implements ICandidatureService {

    private final CandidatureRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureService(CandidatureRepository repository,
                              CandidatClient candidatClient,
                              JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    @Override
    public List<Candidature> findAll(Long candidateId, Long jobId) {
        if (candidateId != null && jobId != null) return repository.findByCandidateIdAndJobId(candidateId, jobId);
        if (candidateId != null) return repository.findByCandidateId(candidateId);
        if (jobId != null) return repository.findByJobId(jobId);
        return repository.findAll();
    }

    @Override
    public CandidatureResponse findById(Long id) {
        Candidature c = getEntity(id);
        Candidate candidate = fetchCandidate(c.getCandidateId()); // appel Feign 1
        JobResponse job = fetchJob(c.getJobId());                  // appel Feign 2
        return new CandidatureResponse(c.getId(), c.getMotivation(), c.getApplicationDate(), candidate, job);
    }

    @Override
    @Transactional
    public Candidature create(CandidatureRequest r) {
        if (r.candidateId() == null || r.jobId() == null)
            throw new BadRequestException("candidateId et jobId sont obligatoires");
        if (r.motivation() == null || r.motivation().isBlank())
            throw new BadRequestException("La motivation est obligatoire");

        // Règle 1 : le candidat doit exister -> 404
        fetchCandidate(r.candidateId());

        // Règle 2 : le job doit exister -> 404
        JobResponse job = fetchJob(r.jobId());

        // Règle 3 : le job doit être disponible -> 409
        if (!Boolean.TRUE.equals(job.available()))
            throw new ConflictException("Le job " + r.jobId() + " n'est pas disponible");

        // Règle 4 : une seule candidature par candidat et par job -> 409
        if (repository.existsByCandidateIdAndJobId(r.candidateId(), r.jobId()))
            throw new ConflictException("Le candidat " + r.candidateId() + " a déjà postulé au job " + r.jobId());

        // Règle 5 : date pas dans le futur -> 400
        checkDate(r.applicationDate());

        Candidature c = new Candidature(r.candidateId(), r.jobId(), r.motivation(), r.applicationDate());
        try {
            return repository.saveAndFlush(c);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Le candidat a déjà postulé à ce job");
        }
    }

    @Override
    @Transactional
    public Candidature update(Long id, CandidatureRequest r) {
        Candidature c = getEntity(id);
        if (r.motivation() != null) {
            if (r.motivation().isBlank()) throw new BadRequestException("La motivation ne peut pas être vide");
            c.setMotivation(r.motivation());
        }
        if (r.applicationDate() != null) {
            checkDate(r.applicationDate());
            c.setApplicationDate(r.applicationDate());
        }
        return repository.save(c);
    }

    @Override
    public void delete(Long id) {
        repository.delete(getEntity(id));
    }

    // ---------- méthodes privées ----------

    private Candidature getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidature " + id + " introuvable"));
    }

    private Candidate fetchCandidate(Long id) {
        try {
            Candidate c = candidatClient.findById(id);
            if (c == null) throw new ResourceNotFoundException("Candidat " + id + " introuvable");
            return c;
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Candidat " + id + " introuvable");
        }
    }

    private JobResponse fetchJob(Long id) {
        try {
            JobResponse j = jobClient.findById(id);
            if (j == null) throw new ResourceNotFoundException("Job " + id + " introuvable");
            return j;
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Job " + id + " introuvable");
        }
    }

    private void checkDate(LocalDate date) {
        if (date != null && date.isAfter(LocalDate.now()))
            throw new BadRequestException("applicationDate ne peut pas être dans le futur");
    }
}