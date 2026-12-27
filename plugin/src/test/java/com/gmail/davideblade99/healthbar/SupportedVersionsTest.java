package com.gmail.davideblade99.healthbar;

import com.gmail.davideblade99.healthbar.util.Utils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.gmail.davideblade99.healthbar.TestSupport.PAPER_VERSION_SUFFIX;
import static com.gmail.davideblade99.healthbar.TestSupport.SPIGOT_VERSION_SUFFIX;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the methods of {@link HealthBar} that read and check the supported Minecraft versions
 *
 * @since 2.0.10
 */
final class SupportedVersionsTest {

    /**
     * Versions listed in the file {@link HealthBar#SUPPORTED_VERSIONS_FILE} that defines the supported versions, in
     * the order of the file
     *
     * @since 2.0.10
     */
    private static final String[] SUPPORTED_VERSIONS = HealthBar.readSupportedVersions();

    /**
     * Checks that the versions listed in {@link HealthBar#SUPPORTED_VERSIONS_FILE} go from the oldest to the newest,
     * as {@link Utils#compareVersions} orders them
     *
     * @since 2.0.10
     */
    @Test
    @DisplayName("The listed versions go from the oldest to the newest")
    void listedVersionsAreInOrder() {
        for (int i = 1; i < SUPPORTED_VERSIONS.length; i++) {
            final int[] previous = Utils.parseVersion(SUPPORTED_VERSIONS[i - 1]);
            final int[] current = Utils.parseVersion(SUPPORTED_VERSIONS[i]);

            assertTrue(Utils.compareVersions(previous, current) < 0,
                    SUPPORTED_VERSIONS[i] + " is not after " + SUPPORTED_VERSIONS[i - 1]);
        }
    }

    /**
     * Checks that {@link HealthBar#isSupported} accepts every version listed in
     * {@link HealthBar#SUPPORTED_VERSIONS_FILE}
     *
     * @since 2.0.10
     */
    @Test
    @DisplayName("Every listed version is supported")
    void listedVersionsAreSupported() {
        for (String version : SUPPORTED_VERSIONS)
            assertTrue(HealthBar.isSupported(version + SPIGOT_VERSION_SUFFIX), version + " is not supported");
    }

    /**
     * Checks that {@link HealthBar#isSupported} accepts every version listed in
     * {@link HealthBar#SUPPORTED_VERSIONS_FILE} as Paper 26.1 and later write it, e.g., {@code 26.4.1.build.93-beta}
     *
     * @since 2.0.10
     */
    @Test
    @DisplayName("Every listed version is supported in the format of Paper 26.1 and later")
    void listedVersionsAreSupportedOnPaper() {
        for (String version : SUPPORTED_VERSIONS)
            assertTrue(HealthBar.isSupported(version + PAPER_VERSION_SUFFIX), version + " is not supported on Paper");
    }

    /**
     * Checks that {@link HealthBar#isSupported} rejects the first version listed in
     * {@link HealthBar#SUPPORTED_VERSIONS_FILE} with its last number lowered by one, e.g., {@code 1.17.0} for
     * {@code 1.17.1} or {@code 1.17} for {@code 1.18}
     *
     * @since 2.0.10
     */
    @Test
    @DisplayName("The version before the first listed one is not supported")
    void versionBeforeFirstListedIsNotSupported() {
        final String first = SUPPORTED_VERSIONS[0];
        final int lastDot = first.lastIndexOf('.');
        final String older = first.substring(0, lastDot + 1) + (Integer.parseInt(first.substring(lastDot + 1)) - 1);

        assertFalse(HealthBar.isSupported(older + SPIGOT_VERSION_SUFFIX), older + " is supported");
    }

    /**
     * Checks that {@link HealthBar#isSupported} accepts the next patch release of the last version listed in
     * {@link HealthBar#SUPPORTED_VERSIONS_FILE}, e.g., {@code 26.4.2} if the last listed version is {@code 26.4.1}, or
     * {@code 26.2.1} if it is {@code 26.2}
     *
     * @since 2.0.10
     */
    @Test
    @DisplayName("The next patch release of the last listed version is supported")
    void nextPatchOfLastListedIsSupported() {
        final int[] last = Utils.parseVersion(SUPPORTED_VERSIONS[SUPPORTED_VERSIONS.length - 1]);
        final int patch = last.length > 2 ? last[2] : 0;
        final String nextPatch = last[0] + "." + last[1] + "." + (patch + 1);

        assertTrue(HealthBar.isSupported(nextPatch + SPIGOT_VERSION_SUFFIX), nextPatch + " is not supported");
    }

    /**
     * Checks that {@link HealthBar#isSupported} rejects the next minor version after the last version listed in
     * {@link HealthBar#SUPPORTED_VERSIONS_FILE}, e.g., {@code 26.5} if the last listed version is {@code 26.4.1}
     *
     * @since 2.0.10
     */
    @Test
    @DisplayName("The next minor version after the last listed version is not supported")
    void nextMinorAfterLastListedIsNotSupported() {
        final int[] last = Utils.parseVersion(SUPPORTED_VERSIONS[SUPPORTED_VERSIONS.length - 1]);
        final String nextMinor = last[0] + "." + (last[1] + 1);

        assertFalse(HealthBar.isSupported(nextMinor + SPIGOT_VERSION_SUFFIX), nextMinor + " is supported");
    }
}
