package dev.alnoer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);
    public static void main(String[] args) {
        LOGGER.info("hi");

        Scanner scanner = new Scanner(System.in);
        String str = scanner.hasNextLine() ? scanner.nextLine() : "";
        LOGGER.info(StringProcessor.reverse(str));
        scanner.close();

        try {
            String content = Files.readString(Path.of("src/main/resources/build-passport.properties"));
            LOGGER.info(content);
        } catch (IOException _) {

        }

        LOGGER.info("Finished");
    }
}
