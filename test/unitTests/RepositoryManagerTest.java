package unitTests;

import static org.junit.Assert.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import appDomain.RepositoryManager;
import implementations.BSTree;
import utilities.Iterator;

/**
 * JUnit 4 test suite for the {@link RepositoryManager} class.
 * <p>
 * Checks that a tree can be saved to a file and restored from it with the
 * same elements and the same structure, that a missing or damaged file gives
 * an empty tree, and that two save and load cycles in a row keep the records
 * from the first cycle while adding the records from the second.
 * </p>
 * <p>
 * The tests use their own file, {@link #TEST_FILE}, so they never touch the
 * real {@code repository.ser}. The file is deleted before and after every
 * test.
 * </p>
 */
public class RepositoryManagerTest
{
    /** Name of the temporary repository file used only by these tests. */
    private static final String TEST_FILE = "testRepository.ser";

    /** Tree used by the tests, re-created before every test. */
    private BSTree tree;

    /**
     * Deletes any leftover test file and creates a new empty tree.
     */
    @Before
    public void setUp()
    {
        deleteTestFile();
        tree = new BSTree();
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
     * Adds 7 elements that form a balanced tree with root M.
     * Insertion order: M, F, T, C, I, P, W
     */
    private void populateTree()
    {
        tree.add( "M" );
        tree.add( "F" );
        tree.add( "T" );
        tree.add( "C" );
        tree.add( "I" );
        tree.add( "P" );
        tree.add( "W" );
    }

    /** Loading when the file does not exist returns a non-null tree. */
    @Test
    public void testLoadTree_fileMissing_returnsNonNullTree()
    {
        assertNotNull( RepositoryManager.loadTree( TEST_FILE ) );
    }

    /** Loading when the file does not exist returns an empty tree. */
    @Test
    public void testLoadTree_fileMissing_returnsEmptyTree()
    {
        BSTree loaded = RepositoryManager.loadTree( TEST_FILE );
        assertTrue( loaded.isEmpty() );
    }

    /** Saving a tree returns true and creates the file. */
    @Test
    public void testSaveTree_populatedTree_createsFile()
    {
        populateTree();
        assertTrue( RepositoryManager.saveTree( tree, TEST_FILE ) );
        assertTrue( new File( TEST_FILE ).exists() );
    }

    /** Saving an empty tree works, and loading it gives an empty tree. */
    @Test
    public void testSaveAndLoad_emptyTree_staysEmpty()
    {
        assertTrue( RepositoryManager.saveTree( tree, TEST_FILE ) );
        BSTree loaded = RepositoryManager.loadTree( TEST_FILE );
        assertTrue( loaded.isEmpty() );
    }

    /** The restored tree has the same size as the saved tree. */
    @Test
    public void testSaveAndLoad_populatedTree_sameSize()
    {
        populateTree();
        RepositoryManager.saveTree( tree, TEST_FILE );
        BSTree loaded = RepositoryManager.loadTree( TEST_FILE );
        assertEquals( 7, loaded.size() );
    }

    /** The restored tree contains every element of the saved tree. */
    @Test
    public void testSaveAndLoad_populatedTree_allElementsContained()
    {
        populateTree();
        RepositoryManager.saveTree( tree, TEST_FILE );
        BSTree loaded = RepositoryManager.loadTree( TEST_FILE );
        assertTrue( loaded.contains( "M" ) );
        assertTrue( loaded.contains( "F" ) );
        assertTrue( loaded.contains( "T" ) );
        assertTrue( loaded.contains( "C" ) );
        assertTrue( loaded.contains( "I" ) );
        assertTrue( loaded.contains( "P" ) );
        assertTrue( loaded.contains( "W" ) );
    }

    /** The restored tree keeps the same root and height. */
    @Test
    public void testSaveAndLoad_populatedTree_sameRootAndHeight()
    {
        populateTree();
        RepositoryManager.saveTree( tree, TEST_FILE );
        BSTree loaded = RepositoryManager.loadTree( TEST_FILE );
        assertEquals( "M", loaded.getRoot().getElement() );
        assertEquals( 3, loaded.getHeight() );
    }

    /**
     * The restored tree keeps the same shape, shown by an identical
     * pre-order traversal: M, F, C, I, T, P, W
     */
    @Test
    public void testSaveAndLoad_populatedTree_samePreorderSequence()
    {
        populateTree();
        RepositoryManager.saveTree( tree, TEST_FILE );
        BSTree loaded = RepositoryManager.loadTree( TEST_FILE );
        Iterator it = loaded.preorderIterator();
        assertEquals( "M", it.next() );
        assertEquals( "F", it.next() );
        assertEquals( "C", it.next() );
        assertEquals( "I", it.next() );
        assertEquals( "T", it.next() );
        assertEquals( "P", it.next() );
        assertEquals( "W", it.next() );
        assertFalse( it.hasNext() );
    }

    /**
     * Simulates two runs of the program. The first run saves M, F and T.
     * The second run loads that tree, adds C and W, and saves again.
     * Loading after the second run must give all five elements.
     */
    @Test
    public void testTwoConsecutiveRuns_secondRunKeepsFirstRunElements()
    {
        // First run
        tree.add( "M" );
        tree.add( "F" );
        tree.add( "T" );
        RepositoryManager.saveTree( tree, TEST_FILE );

        // Second run
        BSTree secondRun = RepositoryManager.loadTree( TEST_FILE );
        secondRun.add( "C" );
        secondRun.add( "W" );
        RepositoryManager.saveTree( secondRun, TEST_FILE );

        // Check what the second run left behind
        BSTree result = RepositoryManager.loadTree( TEST_FILE );
        assertEquals( 5, result.size() );
        assertTrue( result.contains( "M" ) );
        assertTrue( result.contains( "F" ) );
        assertTrue( result.contains( "T" ) );
        assertTrue( result.contains( "C" ) );
        assertTrue( result.contains( "W" ) );
        assertEquals( "M", result.getRoot().getElement() );
    }

    /** A damaged repository file gives an empty tree instead of crashing. */
    @Test
    public void testLoadTree_damagedFile_returnsEmptyTree() throws IOException
    {
        FileWriter writer = new FileWriter( TEST_FILE );
        writer.write( "this is not a saved tree" );
        writer.close();

        BSTree loaded = RepositoryManager.loadTree( TEST_FILE );
        assertNotNull( loaded );
        assertTrue( loaded.isEmpty() );
    }

    /** An empty repository file gives an empty tree instead of crashing. */
    @Test
    public void testLoadTree_emptyFile_returnsEmptyTree() throws IOException
    {
        new File( TEST_FILE ).createNewFile();

        BSTree loaded = RepositoryManager.loadTree( TEST_FILE );
        assertNotNull( loaded );
        assertTrue( loaded.isEmpty() );
    }

    /** Saving a null tree throws NullPointerException. */
    @Test( expected = NullPointerException.class )
    public void testSaveTree_nullTree_throwsNullPointerException()
    {
        RepositoryManager.saveTree( null, TEST_FILE );
    }
}
