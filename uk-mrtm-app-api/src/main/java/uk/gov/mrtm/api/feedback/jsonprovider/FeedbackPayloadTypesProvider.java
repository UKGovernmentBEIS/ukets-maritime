package uk.gov.mrtm.api.feedback.jsonprovider;

import com.fasterxml.jackson.databind.jsontype.NamedType;
import org.springframework.stereotype.Component;
import uk.gov.mrtm.api.feedback.domain.ServiceReviewFeedbackPayload;
import uk.gov.netz.api.common.config.jackson.JsonSubTypesProvider;

import java.util.List;

import static uk.gov.mrtm.api.feedback.domain.constants.MrtmFeedbackPayloadType.SERVICE_REVIEW_PAYLOAD;

@Component
public class FeedbackPayloadTypesProvider implements JsonSubTypesProvider {

	@Override
	public List<NamedType> getTypes() {
		return List.of(
				new NamedType(ServiceReviewFeedbackPayload.class, SERVICE_REVIEW_PAYLOAD)
		);
	}
}
