package uk.gov.mrtm.api.feedback.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import uk.gov.netz.api.common.validation.SpELExpression;
import uk.gov.netz.api.feedback.domain.FeedbackPayload;
import uk.gov.netz.api.feedback.domain.FeedbackRating;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SpELExpression(
	expression = "{(#satisfactionRate ne 'NOT_APPLICABLE_NOT_USED_YET') "
		+ "&& (#userRegistrationRate ne 'NOT_APPLICABLE_NOT_USED_YET')}",
	message = "feedback.service.review.rating.invalid")
public class ServiceReviewFeedbackPayload extends FeedbackPayload {

	private static final int VERSION = 1;

	@NotNull(message = "{feedback.rating.notempty}")
	private FeedbackRating satisfactionRate;

	@Size(max = 1200)
	private String satisfactionRateReason;

	@NotNull(message = "{feedback.rating.notempty}")
	private FeedbackRating userRegistrationRate;

	@Size(max = 1200)
	private String userRegistrationRateReason;

	@NotNull(message = "{feedback.rating.notempty}")
	private FeedbackRating onlineGuidanceRate;

	@Size(max = 1200)
	private String onlineGuidanceRateReason;

	@NotNull(message = "{feedback.rating.notempty}")
	private FeedbackRating creatingAccountRate;

	@Size(max = 1200)
	private String creatingAccountRateReason;

	@NotNull(message = "{feedback.rating.notempty}")
	private FeedbackRating onBoardingRate;

	@Size(max = 1200)
	private String onBoardingRateReason;

	@NotNull(message = "{feedback.rating.notempty}")
	private FeedbackRating tasksRate;

	@Size(max = 1200)
	private String tasksRateReason;

	@Size(max = 1200)
	private String improvementSuggestion;

	@JsonProperty(value = "version", access = JsonProperty.Access.READ_ONLY)
	public int getVersion() {
		return VERSION;
	}
}
