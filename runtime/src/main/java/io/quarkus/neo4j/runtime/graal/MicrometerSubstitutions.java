package io.quarkus.neo4j.runtime.graal;

import java.util.function.BooleanSupplier;

import org.neo4j.driver.Metrics;
import org.neo4j.driver.exceptions.ClientException;
import org.neo4j.driver.internal.metrics.DriverMetricsObservationProvider;
import org.neo4j.driver.internal.observation.DriverObservationProvider;

import com.oracle.svm.core.annotate.Alias;
import com.oracle.svm.core.annotate.Substitute;
import com.oracle.svm.core.annotate.TargetClass;

/**
 * Micrometer is an optional dependency of the Neo4j Java Driver. The driver brings its own substitution for creating the
 * metrics provider, but {@code InternalDriver#metrics()} refers to the Micrometer based one, too, which cannot be linked
 * at image build time without Micrometer.
 */
final class MicrometerSubstitutions {

    private MicrometerSubstitutions() {
    }

    static final class IsMicrometerAbsent implements BooleanSupplier {

        @Override
        public boolean getAsBoolean() {
            try {
                Class.forName("io.micrometer.core.instrument.Metrics", false, getClass().getClassLoader());
                return false;
            } catch (ClassNotFoundException e) {
                return true;
            }
        }
    }

    @TargetClass(className = "org.neo4j.driver.internal.InternalDriver", onlyWith = MicrometerSubstitutions.IsMicrometerAbsent.class)
    static final class Target_org_neo4j_driver_internal_InternalDriver {

        @Alias
        private DriverObservationProvider observationProvider;

        @Substitute
        public Metrics metrics() {
            if (observationProvider instanceof DriverMetricsObservationProvider) {
                return ((DriverMetricsObservationProvider) observationProvider).metrics();
            }
            throw new ClientException(
                    "Driver metrics are not enabled. You need to enable driver metrics in driver configuration in order to access them.");
        }
    }
}
