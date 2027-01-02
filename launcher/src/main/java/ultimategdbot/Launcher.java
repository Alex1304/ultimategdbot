package ultimategdbot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Launcher {

    public static void main(String[] args) throws IOException, InterruptedException {
        var argsList = Arrays.asList(args);
        if (argsList.contains("--help")) {
            System.out.println("Usage: ultimategdbot [--help] [--detached] [--batch-mode]");
            System.out.println("All flags are optional.");
            System.out.println("\t--help\t\t\tDisplays this help message and exits immediately.");
            System.out.println("\t--detached\t\tRuns the bot in the background and detaches the process from the " +
                    "current console window.");
            System.out.println("\t--batch-mode\t\tDo not prompt to press Enter to exit the program.");
            return;
        }
        var javaHome = Path.of(System.getProperty("java.home"));
        var mount = System.getenv("BOTRINO_MOUNT");
        var containerMode = mount != null && !mount.isBlank();
        var workingDir = containerMode ? Path.of(mount) : javaHome;
        var processBuilder = new ProcessBuilder();
        processBuilder.directory(workingDir.toFile());
        var command = processBuilder.command();
        command.add(javaHome.resolve(Path.of("bin", "java")).toString());
        var jvmArgsTxt = workingDir.resolve("jvmArgs.txt");
        List<String> jvmArgs;
        if (Files.exists(jvmArgsTxt) && !(jvmArgs = Files.lines(jvmArgsTxt)
                .filter(line -> !line.startsWith("#"))
                .toList()).isEmpty()) {
            command.addAll(jvmArgs);
        }

        command.add("-p");
        command.add(containerMode ? javaHome.resolve("modules").toString() : "modules");
        command.add("-cp");
        var classpathDir = containerMode ? javaHome.resolve("classpath") : Path.of("classpath");
        command.add("." + System.getProperty("path.separator") + classpathDir.resolve("*"));
        command.add("--add-modules=ALL-MODULE-PATH");
        command.add("-m");
        command.add("ultimategdbot/ultimategdbot.Main");
        System.out.println(String.join(" ", command));
        if (argsList.contains("--detached")) {
            var process = processBuilder.start();
            System.out.println("The bot has been started and is running in the background. PID: " + process.pid());
        } else {
            processBuilder.inheritIO().start().waitFor();
        }
        if (!argsList.contains("--batch-mode")) {
            System.out.println("Press Enter to exit...");
            new Scanner(System.in).nextLine();
        }
    }
}
