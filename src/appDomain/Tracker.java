package appDomain;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

import implementations.BSTree;

/**
 * Runs the error-code Tracker from the command line.
 */
public class Tracker
{
    /**
     * Prevents creating objects of this class.
     */
    private Tracker()
    {
    }

    /**
     * Loads the tree, reads the log file, saves the tree and prints the report.
     *
     * @param args the input file, the report option and an optional -f output file
     */
    public static void main(String[] args)
    {
        CommandLineOptions options;
        try
        {
            options = CommandLineOptions.parse(args);
        }
        catch (IllegalArgumentException e)
        {
            System.err.println("Error: " + e.getMessage());
            System.err.println(CommandLineOptions.USAGE);
            return;
        }

        BSTree tree = RepositoryManager.loadTree(RepositoryManager.REPOSITORY_FILE);

        try
        {
            LogFileReader.readLog(options.getInputPath(), tree);
        }
        catch (IOException e)
        {
            System.err.println("Error: could not read the input file " + options.getInputPath()
                    + " (" + e.getMessage() + ")");
            return;
        }

        RepositoryManager.saveTree(tree, RepositoryManager.REPOSITORY_FILE);

        String report = ReportGenerator.generate(tree, options.getReportType());
        writeReport(report, options);
    }

    /**
     * Prints the report, or writes it to the -f file.
     *
     * @param report the report text
     * @param options the command-line options
     */
    private static void writeReport(String report, CommandLineOptions options)
    {
        if (!options.hasOutputFile())
        {
            System.out.print(report);
            return;
        }

        try
        {
            Path outputPath = Path.of(options.getOutputPath());
            Path parent = outputPath.toAbsolutePath().getParent();
            if (parent != null)
            {
                Files.createDirectories(parent);
            }
            Files.writeString(outputPath, report);
            System.out.println("Report written to " + outputPath.toAbsolutePath());
        }
        catch (IOException | InvalidPathException e)
        {
            System.err.println("Error: could not write the report to " + options.getOutputPath()
                    + " (" + e.getMessage() + ")");
            System.out.print(report);
        }
    }
}