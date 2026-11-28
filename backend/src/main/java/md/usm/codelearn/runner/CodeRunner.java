package md.usm.codelearn.runner;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * Запускает код на Python и возвращает то, что он вывел.
 *
 * В режиме docker каждый запуск идёт в отдельном контейнере, который удаляется после выполнения:
 * без сети, с лимитами памяти/процессора/числа процессов, от непривилегированного пользователя
 * и с файловой системой только для чтения (кроме /tmp).
 *
 * Режим local запускает python3 прямо на машине - только для отладки, без всякой защиты.
 */
@Slf4j
@Component
public class CodeRunner {

    // запас времени на старт контейнера
    private static final int DOCKER_STARTUP_SECONDS = 3;

    private final String mode;
    private final Path workDir;
    private final String image;
    private final int timeoutSeconds;
    private final String memory;
    private final String cpus;
    private final int maxOutputBytes;
    private final Semaphore semaphore;

    public CodeRunner(@Value("${app.runner.mode}") String mode,
                      @Value("${app.runner.work-dir}") String workDir,
                      @Value("${app.runner.image}") String image,
                      @Value("${app.runner.timeout-seconds}") int timeoutSeconds,
                      @Value("${app.runner.memory}") String memory,
                      @Value("${app.runner.cpus}") String cpus,
                      @Value("${app.runner.max-parallel}") int maxParallel,
                      @Value("${app.runner.max-output-bytes}") int maxOutputBytes) {
        this.mode = mode;
        this.workDir = Path.of(workDir);
        this.image = image;
        this.timeoutSeconds = timeoutSeconds;
        this.memory = memory;
        this.cpus = cpus;
        this.maxOutputBytes = maxOutputBytes;
        this.semaphore = new Semaphore(maxParallel);

        if ("local".equals(mode)) {
            log.warn("Runner работает в режиме local: код запускается без изоляции, использовать только для отладки!");
        }
    }

    public RunResult run(String code, String input) {
        try {
            semaphore.acquire();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new RunResult("", "Проверка прервана", -1, false);
        }

        Path dir = null;
        try {
            Files.createDirectories(workDir);
            dir = Files.createTempDirectory(workDir, "run-");
            Path codeFile = dir.resolve("main.py");
            Path inputFile = dir.resolve("input.txt");
            Path outFile = dir.resolve("out.txt");
            Path errFile = dir.resolve("err.txt");
            Files.writeString(codeFile, code);
            Files.writeString(inputFile, input == null ? "" : input);
            // чтобы пользователь nobody в контейнере мог прочитать файлы
            Files.setPosixFilePermissions(dir, PosixFilePermissions.fromString("rwxr-xr-x"));
            Files.setPosixFilePermissions(codeFile, PosixFilePermissions.fromString("rw-r--r--"));

            String containerName = "run-" + UUID.randomUUID();
            boolean docker = "docker".equals(mode);

            ProcessBuilder pb = new ProcessBuilder(docker ? dockerCommand(dir, containerName) : List.of("python3", "main.py"));
            pb.directory(dir.toFile());
            pb.redirectInput(inputFile.toFile());
            pb.redirectOutput(outFile.toFile());
            pb.redirectError(errFile.toFile());

            Process process = pb.start();
            int waitSeconds = timeoutSeconds + (docker ? DOCKER_STARTUP_SECONDS : 0);
            boolean finished = process.waitFor(waitSeconds, TimeUnit.SECONDS);

            if (!finished) {
                if (docker) {
                    killContainer(containerName);
                }
                process.destroyForcibly();
                process.waitFor(2, TimeUnit.SECONDS);
                return new RunResult(readLimited(outFile), "Превышено время выполнения", -1, true);
            }

            // убираем из текста ошибки путь к временной папке, чтобы студент видел просто main.py
            String error = readLimited(errFile)
                    .replace(dir.toRealPath() + "/", "")
                    .replace(dir.toAbsolutePath() + "/", "")
                    .replace("/code/", "");
            return new RunResult(readLimited(outFile), error, process.exitValue(), false);
        } catch (IOException e) {
            log.error("Ошибка при запуске кода", e);
            return new RunResult("", "Не удалось запустить код", -1, false);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new RunResult("", "Проверка прервана", -1, false);
        } finally {
            deleteDir(dir);
            semaphore.release();
        }
    }

    private List<String> dockerCommand(Path dir, String containerName) {
        List<String> cmd = new ArrayList<>(List.of(
                "docker", "run", "--rm", "-i",
                "--name", containerName,
                "--network", "none",
                "--memory", memory,
                "--memory-swap", memory,
                "--cpus", cpus,
                "--pids-limit", "64",
                "--read-only",
                "--tmpfs", "/tmp:rw,size=16m",
                "--user", "65534:65534",
                "--cap-drop", "ALL",
                "--security-opt", "no-new-privileges",
                "-v", dir.toAbsolutePath() + "/main.py:/code/main.py:ro",
                "-w", "/tmp",
                image,
                "python3", "/code/main.py"
        ));
        return cmd;
    }

    private void killContainer(String name) {
        try {
            new ProcessBuilder("docker", "kill", name).start().waitFor(5, TimeUnit.SECONDS);
        } catch (IOException | InterruptedException e) {
            log.warn("Не удалось остановить контейнер {}", name);
        }
    }

    private String readLimited(Path file) throws IOException {
        if (!Files.exists(file)) {
            return "";
        }
        try (InputStream in = Files.newInputStream(file)) {
            byte[] bytes = in.readNBytes(maxOutputBytes);
            String text = new String(bytes, StandardCharsets.UTF_8);
            if (in.read() != -1) {
                text += "\n...(вывод обрезан)";
            }
            return text;
        }
    }

    private void deleteDir(Path dir) {
        if (dir == null) {
            return;
        }
        try (var files = Files.walk(dir)) {
            files.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        } catch (IOException e) {
            log.warn("Не удалось удалить временную папку {}", dir);
        }
    }
}
