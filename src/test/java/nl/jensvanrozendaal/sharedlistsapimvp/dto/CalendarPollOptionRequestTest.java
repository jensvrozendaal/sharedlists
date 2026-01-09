package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class CalendarPollOptionRequestTest {

    @Test
    void sets_and_gets_all_fields() {
        CalendarPollOptionRequest request = new CalendarPollOptionRequest();
        
        String text = "Option 1";
        Instant startDateTime = Instant.now();
        Instant endDateTime = Instant.now().plusSeconds(3600);

        request.setText(text);
        request.setStartDateTime(startDateTime);
        request.setEndDateTime(endDateTime);

        assertThat(request.getText()).isEqualTo(text);
        assertThat(request.getStartDateTime()).isEqualTo(startDateTime);
        assertThat(request.getEndDateTime()).isEqualTo(endDateTime);
    }
}
