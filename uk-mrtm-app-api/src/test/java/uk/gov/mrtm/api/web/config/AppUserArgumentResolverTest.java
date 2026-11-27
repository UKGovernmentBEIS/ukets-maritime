package uk.gov.mrtm.api.web.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;

import uk.gov.netz.api.authorization.core.domain.AppUser;
import uk.gov.netz.api.security.AppSecurityComponentProvider;

@ExtendWith(MockitoExtension.class)
class AppUserArgumentResolverTest {

    @InjectMocks
    private AppUserArgumentResolver resolver;

    @Mock
    private AppSecurityComponentProvider appSecurityComponent;

    @Test
    void supportsParameter_onlyForAppUser() {
        MethodParameter appUserParam = mock(MethodParameter.class);
        when(appUserParam.getParameterType()).thenReturn((Class) AppUser.class);
        assertThat(resolver.supportsParameter(appUserParam)).isTrue();

        MethodParameter other = mock(MethodParameter.class);
        when(other.getParameterType()).thenReturn((Class) String.class);
        assertThat(resolver.supportsParameter(other)).isFalse();
    }

    @Test
    void resolveArgument_returnsAuthenticatedUser() {
        AppUser user = AppUser.builder().userId("u1").build();
        when(appSecurityComponent.getAuthenticatedUser()).thenReturn(user);

        AppUser result = resolver.resolveArgument(mock(MethodParameter.class), null, null, null);

        assertThat(result).isSameAs(user);
        verify(appSecurityComponent).getAuthenticatedUser();
    }
}
