package io.github.untid.simwars2.domain.player;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BoonsTest {

    @Test
    void none_noTieneFury() {
        assertThat(Boons.NONE.fury()).isFalse();
    }

    @Test
    void fury_tieneFury() {
        assertThat(Boons.FURY.fury()).isTrue();
    }

    @Test
    void critChanceBonus_furyDaVeinticincoPorCiento() {
        assertThat(Boons.FURY.critChanceBonus()).isEqualTo(0.25);
    }

    @Test
    void critChanceBonus_sinFuryEsCero() {
        assertThat(Boons.NONE.critChanceBonus()).isEqualTo(0.0);
    }

    @Test
    void powerBonus_sinMightEsCero() {
        assertThat(Boons.NONE.powerBonus()).isEqualTo(0);
    }

    @Test
    void powerBonus_treintaPorStack() {
        assertThat(new Boons(false, 1).powerBonus()).isEqualTo(30);
    }

    @Test
    void powerBonus_conVeinticincoStacksSon750() {
        assertThat(new Boons(false, 25).powerBonus()).isEqualTo(750);
    }

    @Test
    void rechazaStacksDeMightFueraDeRango() {
        assertThatThrownBy(() -> new Boons(false, -1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Boons(false, 26))
                .isInstanceOf(IllegalArgumentException.class);
    }
}