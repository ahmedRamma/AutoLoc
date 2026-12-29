package tn.esprit.autoloc.aspect;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
class LoggingAspectTest {

    @Autowired
    private IAgenceService agenceService;

    @Test
    void appelReussiPasseParLesAdvicesDeSucces(CapturedOutput output) {
        agenceService.create(new AgenceRequest("Agence AOP", "Tunis", null, null));
        agenceService.findAll();

        assertThat(output)
                .contains("[@Before] Début de AgenceServiceImpl.create - arguments : [AgenceRequest[nom=Agence AOP")
                .contains("[@AfterReturning] AgenceServiceImpl.create a retourné : AgenceResponse[")
                .contains("[@AfterReturning] AgenceServiceImpl.findAll a retourné : ")
                .contains("[@After] Fin de AgenceServiceImpl.create")
                .containsPattern("\\[@Around] AgenceServiceImpl.create exécutée en \\d+ ms")
                .doesNotContain("[@AfterThrowing] AgenceServiceImpl.create");
    }

    @Test
    void appelEnEchecPasseParAfterThrowingEtAfter(CapturedOutput output) {
        assertThatThrownBy(() -> agenceService.findById(-1L)).isInstanceOf(ResourceNotFoundException.class);

        assertThat(output)
                .contains("[@Before] Début de AgenceServiceImpl.findById - arguments : [-1]")
                .contains("[@AfterThrowing] AgenceServiceImpl.findById a levé ResourceNotFoundException")
                .contains("[@After] Fin de AgenceServiceImpl.findById")
                .containsPattern("\\[@Around] AgenceServiceImpl.findById exécutée en \\d+ ms")
                .doesNotContain("[@AfterReturning] AgenceServiceImpl.findById");
    }
}
