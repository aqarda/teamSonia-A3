package appDomain;

/**
 * The report options available from the command line.
 */
public enum ReportType
{
    /** In-order report with file names. */
    FILES("-pf"),

    /** Pre-order report with file names and line numbers. */
    LINES("-pl"),

    /** Post-order report with file names, line numbers and frequency. */
    FREQUENCY("-po");

    /** The command-line flag. */
    private final String flag;

    /**
     * Creates a report type.
     *
     * @param flag the command line flag
     */
    ReportType(String flag)
    {
        this.flag = flag;
    }

    /**
     * Returns the command line flag.
     *
     * @return the flag
     */
    public String getFlag()
    {
        return flag;
    }

    /**
     * Finds the report type for a flag.
     *
     * @param flag the flag typed by the user
     * @return the matching report type
     * @throws IllegalArgumentException if the flag is not valid
     */
    public static ReportType fromFlag(String flag) throws IllegalArgumentException
    {
        for (ReportType type : values())
        {
            if (type.flag.equalsIgnoreCase(flag))
            {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown report option: " + flag);
    }
}