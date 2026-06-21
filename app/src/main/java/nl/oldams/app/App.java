package nl.oldams.app;

import com.beust.jcommander.JCommander;

import java.util.logging.Logger;

import static spark.Spark.*;

public class App {
    private static final Logger logger = Logger.getLogger(App.class.getCanonicalName());

    public static void main(String[] args) {
        CommandLineOptions options = new CommandLineOptions();
        new JCommander(options, args);

        logger.info("Options.debug = " + options.debug);
        logger.info("Options.servicePort = " + options.servicePort);

        port(options.servicePort);

        if (options.debug) {
            String projectDir = System.getProperty("user.dir").concat("/app");
            String staticDir = "/src/main/resources/public/";

            staticFiles.externalLocation(projectDir + staticDir);
        } else {
            staticFileLocation("/public");
        }

        get("/hello/", (req, res) -> "Hello World");
    }
}
