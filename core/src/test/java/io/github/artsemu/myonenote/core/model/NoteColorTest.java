package io.github.artsemu.myonenote.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class NoteColorTest {

    @Test
    void colorNamesAreTheOnesFromTheSpec() {
        List<String> names = Stream.of(NoteColor.values()).map(NoteColor::name).toList();

        assertEquals(List.of("RED", "ORANGE", "YELLOW", "LIME", "GREEN",
                "TEAL", "SKY", "BLUE", "PURPLE", "PINK"), names);
    }
}
