package nl.oldams.app;

import com.beust.jcommander.Parameter;

/**
 * Created by viatsko on 04/09/16.
 */
public class CommandLineOptions {
    @Parameter(names = "--debug")
    boolean debug = true;

    @Parameter(names = {"--service-port"})
    Integer servicePort = 5000;
}
