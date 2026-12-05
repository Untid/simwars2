package io.github.untid.simwars2.domain.player;

import io.github.untid.simwars2.domain.stats.StatSheet;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class PlayerTest {

    private static final StatSheet STATS = new StatSheet(2556, 1961, 1186);

    @Test
    void of_creaUnPlayerSinBoons() {
        Player p = Player.of(STATS);
        assertThat(p.stats()).isEqualTo(STATS);
        assertThat(p.boons()).isEqualTo(Boons.NONE);
    }

    @Test
    void rechazaStatsNulas() {
        assertThatThrownBy(() -> new Player(null, Boons.NONE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaBoonsNulos() {
        assertThatThrownBy(() -> new Player(STATS, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void effectiveStats_sinBoons_sonLasMismas() {
        assertThat(Player.of(STATS).effectiveStats()).isEqualTo(STATS);
    }

    @Test
    void effectiveStats_conMight_sumaSoloPoder() {
        Player p = new Player(STATS, new Boons(false, 25));
        assertThat(p.effectiveStats()).isEqualTo(new StatSheet(3306, 1961, 1186));
    }

    @Test
    void effectiveStats_furyNoCambiaAtributos() {
        assertThat(new Player(STATS, Boons.FURY).effectiveStats()).isEqualTo(STATS);
    }
}