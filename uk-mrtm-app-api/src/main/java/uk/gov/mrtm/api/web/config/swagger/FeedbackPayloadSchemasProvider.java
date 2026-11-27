package uk.gov.mrtm.api.web.config.swagger;

import org.springframework.stereotype.Component;
import uk.gov.mrtm.api.feedback.domain.ServiceReviewFeedbackPayload;
import uk.gov.netz.api.swagger.SwaggerSchemasAbstractProvider;

@Component
public class FeedbackPayloadSchemasProvider extends SwaggerSchemasAbstractProvider {
    
    @Override
    public void afterPropertiesSet() {
    	addResolvedShemas(ServiceReviewFeedbackPayload.class.getSimpleName(), ServiceReviewFeedbackPayload.class);
    }
    
}
