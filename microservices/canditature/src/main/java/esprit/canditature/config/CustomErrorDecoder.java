package esprit.canditature.config;

import esprit.canditature.exception.BadRequestException;
import esprit.canditature.exception.ConflictException;
import esprit.canditature.exception.ResourceNotFoundException;
import esprit.canditature.exception.ServiceUnavailableException;
import feign.Response;
import feign.codec.ErrorDecoder;

// Transforme les erreurs HTTP distantes en exceptions métier
public class CustomErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new ErrorDecoder.Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        // methodKey ressemble à "CandidatClient#findById(Long)"
        String service = methodKey.startsWith("CandidatClient") ? "Candidat"
                : methodKey.startsWith("JobClient") ? "Job" : "Ressource";
        String url = response.request().url();

        return switch (response.status()) {
            case 400 -> new BadRequestException("Requête refusée par " + service + " : " + url);
            case 404 -> new ResourceNotFoundException(service + " introuvable (" + url + ")");
            case 409 -> new ConflictException("Conflit signalé par " + service + " : " + url);
            case 500, 502, 503, 504 -> new ServiceUnavailableException(
                    "Le service " + service + " a rencontré une erreur (" + response.status() + ")");
            default -> defaultDecoder.decode(methodKey, response);
        };
    }
}