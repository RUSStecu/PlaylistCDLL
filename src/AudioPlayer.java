import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.File;
import java.io.IOException;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

// Mengelola pemutaran file audio di CLI menggunakan mpv/ffplay/mpg123 atau javax.sound.sampled.Clip
public class AudioPlayer {

    private Process activeProcess;
    private Path ipcSocketPath;
    private Clip activeClip;
    private long clipPausePositionMicros = 0;
    private boolean paused = false;
    private String currentFilePath = null;
    private String activeBackend = "None";
    private final boolean audioEnabled;

    public AudioPlayer() {
        this(true);
    }

    public AudioPlayer(boolean audioEnabled) {
        this.audioEnabled = audioEnabled;
        if (audioEnabled) {
            Runtime.getRuntime().addShutdownHook(new Thread(this::stop));
        }
    }

    public synchronized boolean play(String filePath) {
        stop();
        if (filePath == null || filePath.trim().isEmpty()) {
            return false;
        }

        File file = new File(filePath.trim());
        if (!file.exists() || !file.isFile()) {
            System.out.println("[Audio] File tidak ditemukan: " + filePath);
            return false;
        }

        currentFilePath = file.getAbsolutePath();
        paused = false;

        if (!audioEnabled) {
            activeBackend = "Mock";
            return true;
        }

        if (tryStartMpv(currentFilePath)) {
            return true;
        }
        if (tryStartExternalProcess("ffplay", new String[]{"ffplay", "-nodisp", "-autoexit", "-loglevel", "quiet", currentFilePath})) {
            return true;
        }
        if (currentFilePath.toLowerCase().endsWith(".mp3")
                && tryStartExternalProcess("mpg123", new String[]{"mpg123", "-q", currentFilePath})) {
            return true;
        }
        if (tryStartJavaClip(file)) {
            return true;
        }

        System.out.println("[Audio] Tidak ada player yang bisa memutar format file ini: " + file.getName());
        currentFilePath = null;
        activeBackend = "None";
        return false;
    }

    private boolean tryStartMpv(String absPath) {
        if (!isCommandAvailable("mpv")) {
            return false;
        }
        try {
            ipcSocketPath = Files.createTempFile("cdll-mpv-", ".sock");
            Files.deleteIfExists(ipcSocketPath);

            ProcessBuilder pb = new ProcessBuilder(
                    "mpv",
                    "--no-video",
                    "--really-quiet",
                    "--no-terminal",
                    "--input-ipc-server=" + ipcSocketPath.toAbsolutePath(),
                    absPath
            );
            pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);
            pb.redirectError(ProcessBuilder.Redirect.DISCARD);
            activeProcess = pb.start();
            activeBackend = "mpv";
            return true;
        } catch (IOException e) {
            cleanupIpcSocket();
            activeProcess = null;
            return false;
        }
    }

    private boolean tryStartExternalProcess(String name, String[] command) {
        if (!isCommandAvailable(name)) {
            return false;
        }
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);
            pb.redirectError(ProcessBuilder.Redirect.DISCARD);
            activeProcess = pb.start();
            activeBackend = name;
            return true;
        } catch (IOException e) {
            activeProcess = null;
            return false;
        }
    }

    private boolean tryStartJavaClip(File file) {
        try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(file)) {
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();
            activeClip = clip;
            clipPausePositionMicros = 0;
            activeBackend = "Java Clip";
            return true;
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            return false;
        }
    }

    public synchronized boolean pauseOrResume() {
        if (!isActive()) {
            System.out.println("[Audio] Tidak ada lagu yang sedang diputar.");
            return false;
        }

        if (!audioEnabled) {
            paused = !paused;
            return true;
        }

        if (activeClip != null) {
            if (!paused) {
                clipPausePositionMicros = activeClip.getMicrosecondPosition();
                activeClip.stop();
                paused = true;
            } else {
                activeClip.setMicrosecondPosition(clipPausePositionMicros);
                activeClip.start();
                paused = false;
            }
            return true;
        }

        if (activeProcess != null && activeProcess.isAlive()) {
            boolean targetPause = !paused;
            if (ipcSocketPath != null && waitForSocket(ipcSocketPath, 500)) {
                String json = "{\"command\": [\"set_property\", \"pause\", " + targetPause + "]}\n";
                if (sendMpvIpcCommand(ipcSocketPath, json)) {
                    paused = targetPause;
                    return true;
                }
            }
            if (toggleUnixProcessSignal(activeProcess, targetPause)) {
                paused = targetPause;
                return true;
            }
        }
        return false;
    }

    private boolean waitForSocket(Path socket, long timeoutMillis) {
        long deadline = System.currentTimeMillis() + timeoutMillis;
        while (System.currentTimeMillis() < deadline) {
            if (Files.exists(socket)) {
                return true;
            }
            try {
                Thread.sleep(25);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return Files.exists(socket);
    }

    private boolean sendMpvIpcCommand(Path socket, String commandJson) {
        try (SocketChannel channel = SocketChannel.open(UnixDomainSocketAddress.of(socket))) {
            ByteBuffer buffer = ByteBuffer.wrap(commandJson.getBytes(StandardCharsets.UTF_8));
            while (buffer.hasRemaining()) {
                channel.write(buffer);
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private boolean toggleUnixProcessSignal(Process process, boolean shouldPause) {
        try {
            String signal = shouldPause ? "-STOP" : "-CONT";
            Process p = new ProcessBuilder("kill", signal, String.valueOf(process.pid())).start();
            return p.waitFor(1, TimeUnit.SECONDS) && p.exitValue() == 0;
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return false;
        }
    }

    public synchronized void stop() {
        if (activeProcess != null) {
            if (activeProcess.isAlive()) {
                activeProcess.destroyForcibly();
                try {
                    activeProcess.waitFor(300, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            activeProcess = null;
        }
        cleanupIpcSocket();

        if (activeClip != null) {
            activeClip.stop();
            activeClip.close();
            activeClip = null;
        }

        clipPausePositionMicros = 0;
        paused = false;
        currentFilePath = null;
        activeBackend = "None";
    }

    private void cleanupIpcSocket() {
        if (ipcSocketPath != null) {
            try {
                Files.deleteIfExists(ipcSocketPath);
            } catch (IOException ignored) {
            }
            ipcSocketPath = null;
        }
    }

    public synchronized boolean isActive() {
        if (!audioEnabled) {
            return currentFilePath != null;
        }
        if (activeClip != null) {
            return paused || activeClip.isRunning();
        }
        return activeProcess != null && activeProcess.isAlive();
    }

    public synchronized boolean isPlaying() {
        return isActive() && !paused;
    }

    public synchronized boolean isPaused() {
        return isActive() && paused;
    }

    public synchronized String getCurrentFilePath() {
        return currentFilePath;
    }

    public synchronized String getBackendName() {
        return activeBackend;
    }

    public synchronized String getStatusLabel() {
        if (!isActive()) {
            return "Stopped";
        }
        return paused ? "Paused (" + activeBackend + ")" : "Playing (" + activeBackend + ")";
    }

    private boolean isCommandAvailable(String command) {
        String os = System.getProperty("os.name", "").toLowerCase();
        String checker = os.contains("win") ? "where" : "which";
        try {
            Process p = new ProcessBuilder(checker, command)
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            return p.waitFor(1, TimeUnit.SECONDS) && p.exitValue() == 0;
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return false;
        }
    }
}
