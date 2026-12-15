package appDomain;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import implementations.BSTree;
import implementations.BSTreeNode;

/**
 * Reads one log file and records every error code it finds in the tree.
 * <p>
 * The file is read line by line. The error code is the first token on the
 * line, in the form {@code XXX-1234} (any characters, a dash, then four
 * digits). The tree holds one node per unique error code. A code seen for the
 * first time gets a new node; a code already in the tree gets the new
 * occurrence added to its existing {@link ErrorRecord}. The file name and line
 * number of every occurrence are recorded, including repeats within a file and
 * repeats across files.
 * </p>
 */
public class LogFileReader
{
    /** An error code: no whitespace, ending in a dash and exactly four digits. */
    private static final String ERROR_CODE_PATTERN = "\\S+-\\d{4}";

    /**
     * Private constructor. This class only provides static methods and is
     * not meant to be instantiated.
     */
    private LogFileReader()
    {
    }

    /**
     * Reads a log file and adds every error code in it to the tree.
     * <p>
     * Blank lines are skipped, but still count toward line numbers so the
     * numbers match the file. A line whose first token is not a valid error
     * code is skipped and a warning is printed to the error stream.
     * </p>
     *
     * @param filePath  the path and name of the log file
     * @param tree      the tree to record the errors in; must not be {@code null}
     * @return the number of error codes recorded from the file
     * @throws NullPointerException if {@code filePath} or {@code tree} is {@code null}
     * @throws IOException          if the file does not exist or cannot be read
     */
    public static int readLog( String filePath, BSTree tree ) throws NullPointerException, IOException
    {
        if( filePath == null )
        {
            throw new NullPointerException( "The log file path cannot be null." );
        }
        if( tree == null )
        {
            throw new NullPointerException( "The tree cannot be null." );
        }

        // Only the file name is stored, so reports show "log1.txt" and not the full path.
        String fileName = new File( filePath ).getName();
        int recorded = 0;

        try( BufferedReader reader = new BufferedReader( new FileReader( filePath ) ) )
        {
            String line;
            int lineNumber = 0;
            while( ( line = reader.readLine() ) != null )
            {
                lineNumber++;

                String trimmed = line.trim();
                if( trimmed.isEmpty() )
                {
                    continue;
                }

                String code = trimmed.split( "\\s+" )[0];
                if( !code.matches( ERROR_CODE_PATTERN ) )
                {
                    System.err.println( "Skipping " + fileName + " line " + lineNumber
                            + ": \"" + code + "\" is not a valid error code." );
                    continue;
                }

                recordOccurrence( tree, code, fileName, lineNumber );
                recorded++;
            }
        }
        return recorded;
    }

    /**
     * Adds one occurrence of an error code to the tree, creating the node and
     * its record if the code has not been seen before.
     *
     * @param tree        the tree holding the error records
     * @param code        the error code
     * @param fileName    the name of the log file
     * @param lineNumber  the line number of the occurrence
     */
    private static void recordOccurrence( BSTree tree, String code, String fileName, int lineNumber )
    {
        BSTreeNode node = tree.search( code );
        if( node == null )
        {
            tree.add( code );
            node = tree.search( code );
        }

        ErrorRecord record = node.getRecord();
        if( record == null )
        {
            record = new ErrorRecord( code );
            node.setRecord( record );
        }
        record.addOccurrence( fileName, lineNumber );
    }
}
