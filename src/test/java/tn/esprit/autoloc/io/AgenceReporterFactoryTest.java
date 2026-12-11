package tn.esprit.autoloc.io;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AgenceReporterFactoryTest {

    /** Simule un service dont chaque méthode choisit son type de rapport par annotation. */
    private static class Appelant {

        @ReportBehavior
        IAgenceReporter parDefaut() {
            return AgenceReporterFactory.createReport(this);
        }

        @ReportBehavior(type = ReportType.LOGGER)
        IAgenceReporter logger() {
            return AgenceReporterFactory.createReport(this);
        }

        @ReportBehavior(type = ReportType.HYBRID)
        IAgenceReporter hybride() {
            return AgenceReporterFactory.createReport(this);
        }

        IAgenceReporter sansAnnotation() {
            return AgenceReporterFactory.createReport(this);
        }
    }

    private final Appelant appelant = new Appelant();

    private String remplir(IAgenceReporter reporter) {
        reporter.putHeader("entete;");
        reporter.putTarif("tarif;");
        reporter.putEffectif("effectif;");
        return reporter.getString();
    }

    @Test
    void leTypeStringRetourneToutLeRapport() {
        IAgenceReporter reporter = appelant.parDefaut();

        assertThat(reporter).isInstanceOf(AgenceStringReporter.class);
        assertThat(remplir(reporter)).isEqualTo("entete;tarif;effectif;");
    }

    @Test
    void leTypeLoggerNeRetourneRien() {
        IAgenceReporter reporter = appelant.logger();

        assertThat(reporter).isInstanceOf(AgenceLoggerReporter.class);
        assertThat(remplir(reporter)).isEmpty();
    }

    @Test
    void leTypeHybrideJournaliseLEnteteEtRetourneLeReste() {
        IAgenceReporter reporter = appelant.hybride();

        assertThat(reporter).isInstanceOf(AgenceHybridReporter.class);
        assertThat(remplir(reporter)).isEqualTo("tarif;effectif;");
    }

    @Test
    void sansAnnotationLeRapportEstDeTypeString() {
        assertThat(appelant.sansAnnotation()).isInstanceOf(AgenceStringReporter.class);
    }
}
