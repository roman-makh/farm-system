package com.farm;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.*;
@SpringBootTest @Transactional
class InitializationIntegrationTest {
    @Autowired DataSource dataSource;
    @Autowired JdbcTemplate jdbc;
    private void initialize() {
        var script = new ResourceDatabasePopulator(new ClassPathResource("schema.sql"));
        script.setSeparator("@@"); script.execute(dataSource);
    }
    private long count(String table) { return jdbc.queryForObject("select count(*) from " + table, Long.class); }
    @Test void freshDatabaseAndEmptyTablesNeverReseed() {
        jdbc.execute("create schema stage3_fresh_test"); jdbc.execute("set local search_path to stage3_fresh_test"); initialize();
        assertThat(count("land_plots")).isEqualTo(2); assertThat(count("crops")).isEqualTo(2);
        assertThat(count("plantings")).isEqualTo(1); assertThat(count("harvests")).isEqualTo(1);
        jdbc.update("update land_plots set name='Изменено пользователем' where id=-1"); initialize();
        assertThat(jdbc.queryForObject("select name from land_plots where id=-1", String.class)).isEqualTo("Изменено пользователем");
        jdbc.execute("delete from harvests"); jdbc.execute("delete from plantings"); jdbc.execute("delete from land_plots"); jdbc.execute("delete from crops");
        initialize(); initialize();
        for (String table : new String[]{"land_plots", "crops", "plantings", "harvests"}) assertThat(count(table)).isZero();
        assertThat(count("app_initialization")).isEqualTo(2);
    }
    @Test void upgradeDoesNotRestoreDeletedCatalogs() {
        jdbc.execute("create schema stage3_upgrade_test"); jdbc.execute("set local search_path to stage3_upgrade_test"); initialize();
        jdbc.execute("delete from harvests"); jdbc.execute("delete from plantings"); jdbc.execute("delete from land_plots"); jdbc.execute("delete from crops");
        jdbc.execute("drop table app_initialization"); jdbc.execute("drop table harvests"); jdbc.execute("drop table plantings");
        initialize();
        for (String table : new String[]{"land_plots", "crops", "plantings", "harvests"}) assertThat(count(table)).isZero();
    }
}
