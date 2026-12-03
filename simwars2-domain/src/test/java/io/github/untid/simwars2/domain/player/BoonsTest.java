package io.github.untid.simwars2.domain.player;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BoonsTest {

    @Test
    void none_noTieneFury() {
        assertThat(Boons.NONE.fury()).isFalse();
    }

    @Test
    void fury_tieneFury() {
        assertThat(Boons.FURY.fury()).isTrue();
    }
}