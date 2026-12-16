package appDomain;

/**
 * Parses and stores the Tracker's command line arguments.
 */
public class CommandLineOptions
{
    /** The usage message. */
    public static final String USAGE = "Usage: java -jar Tracker.jar <input.txt> -pf|-pl|-po [-f<output.txt>]";

    /** The input file path. */
    private final String inputPath;

    /** The chosen report type. */
    private final ReportType reportType;

    /** The output file path, or null for the console. */
    private final String outputPath;

    /**
     * Creates the options.
     *
     * @param inputPath the input file path
     * @param reportType the report type
     * @param outputPath the output file path, or null
     */
    private CommandLineOptions(String inputPath, ReportType reportType, String outputPath)
    {
        this.inputPath = inputPath;
        this.reportType = reportType;
        this.outputPath = outputPath;
    }

    /**
     * Parses the command-line arguments.
     *
     * @param args the arguments passed to main
     * @return the parsed options
     * @throws IllegalArgumentException if the arguments are invalid
     */
    public static CommandLineOptions parse(String[] args) throws IllegalArgumentException
    {
        if (args == null || args.length < 2 || args.length > 3)
        {
            throw new IllegalArgumentException("Expected 2 or 3 arguments but received "
                    + (args == null ? 0 : args.length) + ".");
        }

        String inputPath = args[0].trim();
        if (inputPath.isEmpty() || inputPath.startsWith("-"))
        {
            throw new IllegalArgumentException("The first argument must be the input file path.");
        }

        ReportType reportType = ReportType.fromFlag(args[1].trim());

        String outputPath = null;
        if (args.length == 3)
        {
            String outputArg = args[2].trim();
            if (!outputArg.toLowerCase().startsWith("-f") || outputArg.length() <= 2)
            {
                throw new IllegalArgumentException("The optional third argument must be -f<output.txt>.");
            }
            outputPath = outputArg.substring(2);
        }

        return new CommandLineOptions(inputPath, reportType, outputPath);
    }

    /**
     * Returns the input file path.
     *
     * @return the input file path
     */
    public String getInputPath()
    {
        return inputPath;
    }

    /**
     * Returns the report type.
     *
     * @return the report type
     */
    public ReportType getReportType()
    {
        return reportType;
    }

    /**
     * Returns the output file path.
     *
     * @return the output file path, or null
     */
    public String getOutputPath()
    {
        return outputPath;
    }

    /**
     * Checks whether an output file was given.
     *
     * @return true if -f was used
     */
    public boolean hasOutputFile()
    {
        return outputPath != null;
    }
}