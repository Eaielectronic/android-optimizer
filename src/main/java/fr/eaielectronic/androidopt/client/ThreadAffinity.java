package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.config.Config;
import fr.eaielectronic.androidopt.device.Device;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

final class ThreadAffinity {
    private ThreadAffinity() {}

    static void pinCurrentThread() {
        if (!Device.IS_ANDROID || !Config.active() || !Config.AFFINITY.get()) return;
        String mask = Device.chip().bigCoresMask();
        String tid = currentTid();
        if (tid != null && taskset(mask, tid)) {
            AndroidOptMod.LOGGER.info("Render thread {} pinned to cores 0x{}", tid, mask);
        } else {
            AndroidOptMod.LOGGER.info("Core pinning unavailable on this device");
        }
    }

    private static String currentTid() {
        try {
            String link = Files.readSymbolicLink(Path.of("/proc/thread-self")).toString();
            return link.substring(link.lastIndexOf('/') + 1);
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean taskset(String mask, String tid) {
        try {
            Process p = new ProcessBuilder("taskset", "-p", mask, tid).redirectErrorStream(true).start();
            if (!p.waitFor(500, TimeUnit.MILLISECONDS)) {
                p.destroyForcibly();
                return false;
            }
            return p.exitValue() == 0;
        } catch (Exception e) {
            return false;
        }
    }
}
