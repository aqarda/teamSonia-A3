package unitTests;

import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import appDomain.ErrorRecord;
import appDomain.LogFileReader;
import appDomain.RepositoryManager;
import implementations.BSTree;

/**
 * JUnit 4 tests that run the tracker's save and restore steps twice in a
 * row, using the real log files in the {@code res} folder.
 * <p>
 * Each test follows the same steps the tracker takes on every run: restore
 * the tree with {@link RepositoryManager#loadTree(String)}, read one log file
 * with {@link LogFileReader#readLog(String, BSTree)}, then save the tree with
 * {@link RepositoryManager#saveTree(BSTree, String)}. Run 1 reads
 * {@code log1.txt} and run 2 reads {@code log2.txt}. The tests check that the
 * second run keeps every record from the first run and adds the new ones.
 * </p>
 * <p>
 * The expected values were counted by hand from the log files. The tests use
 * their own file, {@link #TEST_FILE}, so the real {@code repository.ser} is
 * never touched. The file is deleted before and after every test.
 * </p>
 */
public class TwoRunPersistenceTest
{
    /** Name of the temporary repository file used only by these tests. */
    private static final String TEST_FILE = "testTwoRuns.ser";

    /** Path of the log file read in the first run. */
    private static final String FIRST_LOG = "res/log1.txt";

    /** Path of the log file read in the second run. */
    private static final String SECOND_LOG = "res/log2.txt";

    /**
     * Deletes any leftover test file so every test starts with no saved tree.
     */
    @Before
    public void setUp()
    {
        deleteTestFile();
    }

    /**
     * Deletes the test file so no test affects another.
     */
    @After
    public void tearDown()
    {
        deleteTestFile();
    }

    /**
     * Deletes the test file if it exists.
     */
    private void deleteTestFile()
    {
        File file = new File( TEST_FILE );
        if( file.exists() )
        {
            file.delete();
        }
    }

    /**
     * Performs one run of the tracker's storage steps: restore the tree, read
     * one log file into it, and save it again.
     *
     * @param logPath  the log file to read in this run
     * @throws IOException if the log file cannot be read
     */
    private void runOnce( String logPath ) throws IOException
    {
        BSTree tree = RepositoryManager.loadTree( TEST_FILE );
        LogFileReader.readLog( logPath, tree );
        assertTrue( RepositoryManager.saveTree( tree, TEST_FILE ) );
    }

    /**
     * Returns the record for an error code in the given tree.
     *
     * @param tree  the tree to search
     * @param code  the error code to look up
     * @return the record attached to the code's node
     */
    private ErrorRecord recordFor( BSTree tree, String code )
    {
        assertNotNull( "Missing error code " + code, tree.search( code ) );
        ErrorRecord record = tree.search( code ).getRecord();
        assertNotNull( "No record attached to " + code, record );
        return record;
    }

    /** The first run starts with no file, then saves the 8 codes in log1.txt. */
    @Test
    public void testFirstRun_noSavedFile_savesCodesFromFirstLog() throws IOException
    {
        runOnce( FIRST_LOG );

        assertTrue( new File( TEST_FILE ).exists() );
        BSTree saved = RepositoryManager.loadTree( TEST_FILE );
        assertEquals( 8, saved.size() );
        assertEquals( "[1, 8]", recordFor( saved, "QTR-4821" ).getLineNumbers( "log1.txt" ).toString() );
    }

    /** After both runs the tree holds the 8 old codes plus the 50 new ones. */
    @Test
    public void testTwoRuns_treeHoldsCodesFromBothLogs() throws IOException
    {
        runOnce( FIRST_LOG );
        runOnce( SECOND_LOG );

        BSTree result = RepositoryManager.loadTree( TEST_FILE );
        assertEquals( 58, result.size() );
    }

    /** A code found in both logs keeps its log1.txt lines and gains its log2.txt lines. */
    @Test
    public void testTwoRuns_repeatedCodeKeepsFirstRunLines() throws IOException
    {
        runOnce( FIRST_LOG );
        runOnce( SECOND_LOG );

        BSTree result = RepositoryManager.loadTree( TEST_FILE );
        ErrorRecord record = recordFor( result, "QTR-4821" );
        assertEquals( "[log1.txt, log2.txt]", record.getFileNames().toString() );
        assertEquals( "[1, 8]", record.getLineNumbers( "log1.txt" ).toString() );
        assertEquals( "[1, 9, 17, 25, 33, 41, 96]", record.getLineNumbers( "log2.txt" ).toString() );
        assertEquals( 9, record.getTotalCount() );
    }

    /** Repeated codes on back-to-back lines in the same file are all kept. */
    @Test
    public void testTwoRuns_backToBackRepeatsInOneFileAreKept() throws IOException
    {
        runOnce( FIRST_LOG );
        runOnce( SECOND_LOG );

        BSTree result = RepositoryManager.loadTree( TEST_FILE );
        ErrorRecord record = recordFor( result, "KXP-7752" );
        assertEquals( "[3]", record.getLineNumbers( "log1.txt" ).toString() );
        assertEquals( "[3, 11, 19, 27, 35, 98, 99]", record.getLineNumbers( "log2.txt" ).toString() );
        assertEquals( 8, record.getTotalCount() );
    }

    /** A code that first appears in the second run is added with only log2.txt. */
    @Test
    public void testTwoRuns_newCodeFromSecondRunIsAdded() throws IOException
    {
        runOnce( FIRST_LOG );
        runOnce( SECOND_LOG );

        BSTree result = RepositoryManager.loadTree( TEST_FILE );
        ErrorRecord record = recordFor( result, "JXA-9034" );
        assertEquals( "[log2.txt]", record.getFileNames().toString() );
        assertEquals( "[43]", record.getLineNumbers( "log2.txt" ).toString() );
        assertEquals( 1, record.getTotalCount() );
    }
}
