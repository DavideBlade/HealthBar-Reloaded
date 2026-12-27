package com.gmail.davideblade99.healthbar;

import com.gmail.davideblade99.healthbar.util.Utils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static com.gmail.davideblade99.healthbar.TestSupport.PAPER_VERSION_SUFFIX;
import static com.gmail.davideblade99.healthbar.TestSupport.SPIGOT_VERSION_SUFFIX;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the methods of {@link HealthBar} that read and check the supported Minecraft versions of each platform
 *
 * @since 2.0.10
 */
final class SupportedVersionsTest {

    /**
     * Checks that, for each {@link Platform}, the versions listed in {@link HealthBar#SUPPORTED_VERSIONS_FILE} go from
     * the oldest to the newest, as {@link Utils#compareVersions} orders them
     *
     * @since 2.0.10
     */
    @ParameterizedTest(name = "{0}")
    @EnumSource(Platform.class)
    @DisplayName("The listed versions go from the oldest to the newest")
    void listedVersionsAreInOrder(final Platform platform) {
        final String[] supportedVersions = HealthBar.readSupportedVersions(platform);
        for (int i = 1; i < supportedVersions.length; i++) {
            final int[] previousVersion = Utils.parseVersion(supportedVersions[i - 1]);
            final int[] currentVersion = Utils.parseVersion(supportedVersions[i]);

            assertTrue(Utils.compareVersions(previousVersion, currentVersion) < 0,
                    supportedVersions[i] + " is not after " + supportedVersions[i - 1]);
        }
    }

    /**
     * Checks that, for each {@link Platform}, {@link HealthBar#isSupported} accepts every version listed in
     * {@link HealthBar#SUPPORTED_VERSIONS_FILE}
     *
     * @since 2.0.10
     */
    @ParameterizedTest(name = "{0}")
    @EnumSource(Platform.class)
    @DisplayName("Every listed version is supported")
    void listedVersionsAreSupported(final Platform platform) {
        final String[] supportedVersions = HealthBar.readSupportedVersions(platform);
        for (String version : supportedVersions)
            assertTrue(HealthBar.isSupported(platform, version + SPIGOT_VERSION_SUFFIX),
                    version + " is not supported");
    }

    /**
     * Checks that {@link HealthBar#isSupported} accepts every version listed for {@link Platform#PAPER} in
     * {@link HealthBar#SUPPORTED_VERSIONS_FILE} as Paper 26.1 and later write it, e.g., {@code 26.4.1.build.93-beta}
     *
     * @since 2.0.10
     */
    @Test
    @DisplayName("Every listed Paper version is supported in the format of Paper 26.1 and later")
    void listedVersionsAreSupportedOnPaper() {
        for (String version : HealthBar.readSupportedVersions(Platform.PAPER))
            assertTrue(HealthBar.isSupported(Platform.PAPER, version + PAPER_VERSION_SUFFIX),
                    version + " is not supported");
    }

    /**
     * Checks that, for each {@link Platform}, {@link HealthBar#isSupported} rejects the first version listed in
     * {@link HealthBar#SUPPORTED_VERSIONS_FILE} with its last number lowered by one, e.g., {@code 1.17.0} for
     * {@code 1.17.1} or {@code 1.17} for {@code 1.18}
     *
     * @since 2.0.10
     */
    @ParameterizedTest(name = "{0}")
    @EnumSource(Platform.class)
    @DisplayName("The version before the first listed one is not supported")
    void versionBeforeFirstListedIsNotSupported(final Platform platform) {
        final String[] supportedVersions = HealthBar.readSupportedVersions(platform);
        final String firstVersion = supportedVersions[0];
        final int lastDot = firstVersion.lastIndexOf('.');
        final String loweredVersion =
                firstVersion.substring(0, lastDot + 1) + (Integer.parseInt(firstVersion.substring(lastDot + 1)) - 1);

        assertFalse(HealthBar.isSupported(platform, loweredVersion + SPIGOT_VERSION_SUFFIX),
                loweredVersion + " is supported");
    }

    /**
     * Checks that, for each {@link Platform}, {@link HealthBar#isSupported} accepts the next patch release of the last
     * version listed in {@link HealthBar#SUPPORTED_VERSIONS_FILE}, e.g., {@code 26.4.2} if the last listed version is
     * {@code 26.4.1}, or {@code 26.2.1} if it is {@code 26.2}
     *
     * @since 2.0.10
     */
    @ParameterizedTest(name = "{0}")
    @EnumSource(Platform.class)
    @DisplayName("The next patch release of the last listed version is supported")
    void nextPatchOfLastListedIsSupported(final Platform platform) {
        final String[] supportedVersions = HealthBar.readSupportedVersions(platform);
        final int[] lastVersion = Utils.parseVersion(supportedVersions[supportedVersions.length - 1]);
        final int patch = lastVersion.length > 2 ? lastVersion[2] : 0;
        final String nextPatch = lastVersion[0] + "." + lastVersion[1] + "." + (patch + 1);

        assertTrue(HealthBar.isSupported(platform, nextPatch + SPIGOT_VERSION_SUFFIX),
                nextPatch + " is not supported");
    }

    /**
     * Checks that, for each {@link Platform}, {@link HealthBar#isSupported} rejects the next minor version after the
     * last version listed in {@link HealthBar#SUPPORTED_VERSIONS_FILE}, e.g., {@code 26.5} if the last listed version
     * is {@code 26.4.1}
     *
     * @since 2.0.10
     */
    @ParameterizedTest(name = "{0}")
    @EnumSource(Platform.class)
    @DisplayName("The next minor version after the last listed version is not supported")
    void nextMinorAfterLastListedIsNotSupported(final Platform platform) {
        final String[] supportedVersions = HealthBar.readSupportedVersions(platform);
        final int[] lastVersion = Utils.parseVersion(supportedVersions[supportedVersions.length - 1]);
        final String nextMinor = lastVersion[0] + "." + (lastVersion[1] + 1);

        assertFalse(HealthBar.isSupported(platform, nextMinor + SPIGOT_VERSION_SUFFIX), nextMinor + " is supported");
    }
}
