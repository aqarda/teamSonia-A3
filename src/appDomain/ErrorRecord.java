package appDomain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Holds everything the tracker knows about one unique error code: every log
 * file it appeared in, and the line number of each occurrence in that file.
 * <p>
 * One {@code ErrorRecord} is attached to each node of the tree. Files are kept
 * in the order they were first seen, and the line numbers for a file are kept
 * in the order they were read, so reports list them the way they happened.
 * </p>
 * <p>
 * The class is {@link Serializable} and declares a {@code serialVersionUID} so
 * the tree can be saved to {@code repository.ser} and restored on later runs.
 * </p>
 */
public class ErrorRecord implements Serializable
{
    /** Class version used by serialization to keep old repositories readable. */
    private static final long serialVersionUID = 1L;

    /** The error code this record belongs to, such as {@code ABC-1234}. */
    private final String errorCode;

    /** Log file name mapped to the line numbers where the code appears in it. */
    private final LinkedHashMap<String, ArrayList<Integer>> occurrences;

    /**
     * Creates an empty record for an error code.
     *
     * @param errorCode  the error code; must not be {@code null}
     * @throws NullPointerException if {@code errorCode} is {@code null}
     */
    public ErrorRecord( String errorCode ) throws NullPointerException
    {
        if( errorCode == null )
        {
            throw new NullPointerException( "The error code cannot be null." );
        }
        this.errorCode = errorCode;
        this.occurrences = new LinkedHashMap<String, ArrayList<Integer>>();
    }

    /**
     * Records one occurrence of this error code.
     *
     * @param fileName    the name of the log file; must not be {@code null}
     * @param lineNumber  the line number in that file, starting at 1
     * @throws NullPointerException     if {@code fileName} is {@code null}
     * @throws IllegalArgumentException if {@code lineNumber} is less than 1
     */
    public void addOccurrence( String fileName, int lineNumber ) throws NullPointerException, IllegalArgumentException
    {
        if( fileName == null )
        {
            throw new NullPointerException( "The file name cannot be null." );
        }
        if( lineNumber < 1 )
        {
            throw new IllegalArgumentException( "Line numbers start at 1: " + lineNumber );
        }

        ArrayList<Integer> lines = occurrences.get( fileName );
        if( lines == null )
        {
            lines = new ArrayList<Integer>();
            occurrences.put( fileName, lines );
        }
        lines.add( lineNumber );
    }

    /**
     * Returns the error code this record belongs to.
     *
     * @return the error code
     */
    public String getErrorCode()
    {
        return errorCode;
    }

    /**
     * Returns the names of the log files this code appeared in, in the order
     * the files were first processed. Each file name appears once.
     *
     * @return an unmodifiable list of file names
     */
    public List<String> getFileNames()
    {
        return Collections.unmodifiableList( new ArrayList<String>( occurrences.keySet() ) );
    }

    /**
     * Returns the line numbers where this code appears in one log file.
     *
     * @param fileName  the name of the log file
     * @return an unmodifiable list of line numbers in the order they were read,
     *         or an empty list if the code never appeared in that file
     */
    public List<Integer> getLineNumbers( String fileName )
    {
        ArrayList<Integer> lines = occurrences.get( fileName );
        if( lines == null )
        {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList( lines );
    }

    /**
     * Returns every file with its line numbers, in the order the files were
     * first processed. Useful for printing a full report line.
     *
     * @return an unmodifiable map of file name to line numbers
     */
    public Map<String, List<Integer>> getOccurrences()
    {
        LinkedHashMap<String, List<Integer>> copy = new LinkedHashMap<String, List<Integer>>();
        for( Map.Entry<String, ArrayList<Integer>> entry : occurrences.entrySet() )
        {
            copy.put( entry.getKey(), Collections.unmodifiableList( entry.getValue() ) );
        }
        return Collections.unmodifiableMap( copy );
    }

    /**
     * Returns the total number of times this code appeared across all files.
     *
     * @return the total occurrence count
     */
    public int getTotalCount()
    {
        int total = 0;
        for( ArrayList<Integer> lines : occurrences.values() )
        {
            total += lines.size();
        }
        return total;
    }

    @Override
    public String toString()
    {
        return errorCode + " -> " + occurrences + " (Frequency: " + getTotalCount() + ")";
    }
}
