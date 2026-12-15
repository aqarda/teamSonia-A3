package appDomain;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import implementations.BSTree;

/**
 * Saves and restores the error tracker's binary search tree so that error
 * records are kept across separate runs of the program.
 * <p>
 * The tree is stored in a binary file using Java object serialization. At
 * the start of each run the tracker calls {@link #loadTree(String)} to restore
 * the tree from the previous run, and after the log file has been processed
 * it calls {@link #saveTree(BSTree, String)} to write the updated tree back to
 * the same file.
 * </p>
 * <p>
 * For a tree to be saved, {@link BSTree}, its node class and every object
 * stored inside a node (such as the error record class) must implement
 * {@link java.io.Serializable} and declare a {@code serialVersionUID}.
 * </p>
 */
public class RepositoryManager
{
    /** Name of the binary file that holds the saved tree between runs. */
    public static final String REPOSITORY_FILE = "repository.ser";

    /**
     * Private constructor. This class only provides static methods and is
     * not meant to be instantiated.
     */
    private RepositoryManager()
    {
    }

    /**
     * Restores a tree from the given repository file.
     * <p>
     * If the file does not exist, which is normal on the first run, a new
     * empty tree is returned. If the file exists but cannot be read (for
     * example it is damaged, it does not hold a tree, or it was saved by an
     * older version of the classes), a message is printed and a new empty
     * tree is returned so the program can continue.
     * </p>
     *
     * @param fileName  the path and name of the repository file
     * @return the restored tree, or a new empty tree if the file does not
     *         exist or cannot be read
     */
    public static BSTree loadTree( String fileName )
    {
        File file = new File( fileName );
        if( !file.exists() )
        {
            return new BSTree();
        }

        ObjectInputStream input = null;
        try
        {
            input = new ObjectInputStream( new FileInputStream( file ) );
            return ( BSTree ) input.readObject();
        }
        catch( InvalidClassException e )
        {
            System.out.println( "The repository file " + fileName
                    + " was saved by a different version of the program. Starting with an empty tree." );
        }
        catch( ClassNotFoundException e )
        {
            System.out.println( "The repository file " + fileName
                    + " contains an unknown class. Starting with an empty tree." );
        }
        catch( ClassCastException e )
        {
            System.out.println( "The repository file " + fileName
                    + " does not contain a tree. Starting with an empty tree." );
        }
        catch( IOException e )
        {
            System.out.println( "The repository file " + fileName
                    + " is empty or damaged and could not be read. Starting with an empty tree." );
        }
        finally
        {
            closeInput( input );
        }
        return new BSTree();
    }

    /**
     * Saves the given tree to the given repository file, replacing any
     * earlier contents of that file.
     *
     * @param tree      the tree to save; must not be {@code null}
     * @param fileName  the path and name of the repository file
     * @return {@code true} if the tree was saved; {@code false} if an error
     *         occurred while writing the file
     * @throws NullPointerException if {@code tree} is {@code null}
     */
    public static boolean saveTree( BSTree tree, String fileName ) throws NullPointerException
    {
        if( tree == null )
        {
            throw new NullPointerException( "The tree to save cannot be null." );
        }

        ObjectOutputStream output = null;
        try
        {
            output = new ObjectOutputStream( new FileOutputStream( fileName ) );
            output.writeObject( tree );
            return true;
        }
        catch( IOException e )
        {
            System.out.println( "Could not save the repository file " + fileName
                    + ": " + e.getMessage() );
            return false;
        }
        finally
        {
            closeOutput( output );
        }
    }

    /**
     * Closes the given input stream if it is open, printing a message if an error
     * occurs while closing.
     *
     * @param input  the stream to close; may be {@code null}
     */
    private static void closeInput( ObjectInputStream input )
    {
        if( input != null )
        {
            try
            {
                input.close();
            }
            catch( IOException e )
            {
                System.out.println( "Could not close the repository file: " + e.getMessage() );
            }
        }
    }

    /**
     * Closes the given output stream if it is open, printing a message if an error
     * occurs while closing.
     *
     * @param output  the stream to close; may be {@code null}
     */
    private static void closeOutput( ObjectOutputStream output )
    {
        if( output != null )
        {
            try
            {
                output.close();
            }
            catch( IOException e )
            {
                System.out.println( "Could not close the repository file: " + e.getMessage() );
            }
        }
    }
}
