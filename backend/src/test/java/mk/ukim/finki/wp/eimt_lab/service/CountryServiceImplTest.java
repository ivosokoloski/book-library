package mk.ukim.finki.wp.eimt_lab.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import mk.ukim.finki.wp.eimt_lab.model.domain.Country;
import mk.ukim.finki.wp.eimt_lab.repository.CountryRepository;
import mk.ukim.finki.wp.eimt_lab.service.domain.impl.CountryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CountryServiceImplTest {
    @Mock
    private CountryRepository countryRepository;
    @InjectMocks
    private CountryServiceImpl countryService;

    @Test
    void updateChangesNameAndContinent() {
        Country existing = new Country("Old", "Old");
        when(countryRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(countryRepository.save(existing)).thenReturn(existing);

        Country updated = countryService.update(1L, new Country("Macedonia", "Europe")).orElseThrow();

        assertThat(updated.getName()).isEqualTo("Macedonia");
        assertThat(updated.getContinent()).isEqualTo("Europe");
    }

    @Test
    void deleteRemovesExistingCountry() {
        Country country = new Country("Macedonia", "Europe");
        when(countryRepository.findById(1L)).thenReturn(Optional.of(country));

        assertThat(countryService.deleteById(1L)).contains(country);
        verify(countryRepository).delete(country);
    }
}
