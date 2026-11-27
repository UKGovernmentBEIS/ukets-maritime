package uk.gov.mrtm.api.workflow.request.flow.common.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.mrtm.api.account.domain.dto.MrtmDocumentTemplateAccountData;
import uk.gov.mrtm.api.common.domain.dto.AddressStateDTO;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.EmissionsMonitoringPlan;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.EmissionsMonitoringPlanContainer;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.operatordetails.EmpOperatorDetails;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.operatordetails.LimitedCompanyOrganisation;
import uk.gov.mrtm.api.workflow.request.flow.common.domain.DocumentTemplateEmpParamsSourceData;
import uk.gov.netz.api.documenttemplate.domain.templateparams.TemplateParams;
import uk.gov.netz.api.referencedata.domain.Country;
import uk.gov.netz.api.referencedata.service.CountryService;
import uk.gov.netz.api.workflow.request.core.domain.Request;
import uk.gov.netz.api.workflow.request.flow.common.service.notification.DocumentTemplateCommonParamsProvider;

@ExtendWith(MockitoExtension.class)
class DocumentTemplateEmpParamsProviderTest {

    @InjectMocks
    private DocumentTemplateEmpParamsProvider provider;

    @Mock
    private DocumentTemplateCommonParamsProvider<MrtmDocumentTemplateAccountData> commonParamsProvider;

    @Mock
    private CountryService countryService;

    @Test
    void constructTemplateParams_addsEmpParamsAndResolvedCountries() {
        EmissionsMonitoringPlanContainer empContainer = EmissionsMonitoringPlanContainer.builder()
            .emissionsMonitoringPlan(EmissionsMonitoringPlan.builder()
                .operatorDetails(EmpOperatorDetails.builder()
                    .contactAddress(AddressStateDTO.builder().country("GB").build())
                    .organisationStructure(LimitedCompanyOrganisation.builder()
                        .registeredAddress(AddressStateDTO.builder().country("FR").build())
                        .build())
                    .build())
                .build())
            .build();

        DocumentTemplateEmpParamsSourceData sourceData = DocumentTemplateEmpParamsSourceData.builder()
            .request(Request.builder().id("REQ").build())
            .signatory("sig")
            .accountData(MrtmDocumentTemplateAccountData.builder().build())
            .empContainer(empContainer)
            .consolidationNumber(2)
            .variationRequestInfoList(List.of())
            .empSubmissionDate(LocalDateTime.of(2024, 1, 1, 0, 0))
            .empEndDate(LocalDateTime.of(2025, 1, 1, 0, 0))
            .build();

        when(commonParamsProvider.constructCommonTemplateParams(any(), any(), any()))
            .thenReturn(TemplateParams.builder().build());
        when(countryService.getReferenceData()).thenReturn(List.of(
            Country.builder().code("GB").name("United Kingdom").build(),
            Country.builder().code("FR").name("France").build()
        ));

        TemplateParams result = provider.constructTemplateParams(sourceData);

        assertThat(result.getParams())
            .containsEntry("empContainer", empContainer)
            .containsEntry("consolidationNumber", 2)
            .containsEntry("contactCountry", "United Kingdom")
            .containsEntry("registeredCountry", "France")
            .containsEntry("empSubmissionDate", LocalDateTime.of(2024, 1, 1, 0, 0));
    }

    @Test
    void constructTemplateParams_whenCountryUnknown_usesEmptyString() {
        EmissionsMonitoringPlanContainer empContainer = EmissionsMonitoringPlanContainer.builder()
            .emissionsMonitoringPlan(EmissionsMonitoringPlan.builder()
                .operatorDetails(EmpOperatorDetails.builder()
                    .contactAddress(AddressStateDTO.builder().country("XX").build())
                    .organisationStructure(LimitedCompanyOrganisation.builder()
                        .registeredAddress(AddressStateDTO.builder().country("YY").build())
                        .build())
                    .build())
                .build())
            .build();

        when(commonParamsProvider.constructCommonTemplateParams(any(), any(), any()))
            .thenReturn(TemplateParams.builder().build());
        when(countryService.getReferenceData()).thenReturn(List.of());

        TemplateParams result = provider.constructTemplateParams(DocumentTemplateEmpParamsSourceData.builder()
            .request(Request.builder().build())
            .empContainer(empContainer)
            .build());

        assertThat(result.getParams())
            .containsEntry("contactCountry", "")
            .containsEntry("registeredCountry", "");
    }
}
