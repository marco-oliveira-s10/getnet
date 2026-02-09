package com.squirrelcode.getnet.dto;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PageResponseDTOTest {

    @Test
    void fromPage_mapsCorrectly() {
        List<String> content = List.of("item1", "item2", "item3");
        PageRequest pageable = PageRequest.of(0, 10);
        Page<String> page = new PageImpl<>(content, pageable, 3);

        PageResponseDTO<String> dto = PageResponseDTO.fromPage(page);

        assertThat(dto.content()).containsExactly("item1", "item2", "item3");
        assertThat(dto.page()).isEqualTo(0);
        assertThat(dto.size()).isEqualTo(10);
        assertThat(dto.totalElements()).isEqualTo(3);
        assertThat(dto.totalPages()).isEqualTo(1);
        assertThat(dto.last()).isTrue();
    }
}
