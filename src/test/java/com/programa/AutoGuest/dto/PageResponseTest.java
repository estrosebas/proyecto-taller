package com.programa.AutoGuest.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

class PageResponseTest {

    @Test
    void fromReturnsOneBasedPageNumber() {
        PageResponse<String> response = PageResponse.from(new PageImpl<>(
            List.of("item"),
            PageRequest.of(0, 1),
            2
        ));

        assertThat(response.page()).isEqualTo(1);
        assertThat(response.size()).isEqualTo(1);
        assertThat(response.totalElements()).isEqualTo(2);
        assertThat(response.totalPages()).isEqualTo(2);
    }
}
