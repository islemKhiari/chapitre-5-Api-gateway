package esprit.canditature.FeignClient;

import esprit.canditature.exception.ResourceNotFoundException;
import esprit.canditature.exception.ServiceUnavailableException;
import feign.FeignException;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class JobClientFallbackFactory implements FallbackFactory<JobClient> {

    @Override
    public JobClient create(Throwable cause) {
        return id -> {
            // Un job inexistant reste un 404 : ce n'est pas une panne
            if (cause instanceof ResourceNotFoundException e) throw e;
            if (cause instanceof FeignException.NotFound)
                throw new ResourceNotFoundException("Job " + id + " introuvable");

            // Job arrêté, absent d'Eureka ou trop lent -> réponse de secours
            System.out.println(">>> Fallback JOB activé : " + cause.getMessage());
            throw new ServiceUnavailableException(
                    "Le service JOB est momentanément indisponible. Réessayez plus tard.");
        };
    }
}