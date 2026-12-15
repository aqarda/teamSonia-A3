package implementations;

import java.io.Serializable;
import appDomain.ErrorRecord;

/**

 * A single node in a Binary Search Tree (BST), used as the building block

 * for BST implementations in CPRG 304 at SAIT.

 * <p>

 * Each node stores a {@link String} element and maintains references to its

 * left and right child nodes. The left child holds a value that is

 * lexicographically less than this node's element, and the right child holds

 * a value that is lexicographically greater, consistent with BST ordering

 * via {@link String#compareTo(String)}.

 * </p>

 *

 * <p><strong>Design Note – String-Specific Implementation:</strong><br>

 * This class is intentionally designed to store {@link String} elements only.

 * A fully reusable, type-safe design would use Java generics (e.g.,

 * {@code BSTreeNode<E extends Comparable<? super E>>}), allowing any

 * {@link Comparable} type to be stored in the node. Generic programming is

 * outside the scope of CPRG 304 and has therefore been omitted. All element

 * fields, parameters, and return types are fixed as {@link String} throughout

 * this class and its usages.

 * </p>

 */

public class BSTreeNode implements Serializable

{

    private static final long serialVersionUID = 1L;

    private final String element;

    private BSTreeNode left;

    private BSTreeNode right;

    /** The error record for this node's error code (file names and line numbers). */
    private ErrorRecord record;

    /**

     * Creates a node with no children.

     *

     * @param element the non-null value to store

     * @throws NullPointerException if the value is null

     */

    public BSTreeNode(String element)

    {

        this.element = java.util.Objects.requireNonNull(element, "element");

    }

    /** @return the value stored in this node */

    public String getElement()

    {

        return element;

    }

    /** @return the left child, or null if absent */

    public BSTreeNode getLeft()

    {

        return left;

    }

    /** @return the right child, or null if absent */

    public BSTreeNode getRight()

    {

        return right;

    }

    /** @param left the new left child, or null to clear it */

    void setLeft(BSTreeNode left)

    {

        this.left = left;

    }

    /** @param right the new right child, or null to clear it */

    void setRight(BSTreeNode right)

    {

        this.right = right;

    }


    /**
     * Returns the error record attached to this node.
     *
     * @return the record, or {@code null} if none has been attached
     */
    public ErrorRecord getRecord()
    {
        return record;
    }

    /**
     * Attaches an error record to this node.
     *
     * @param record  the record to attach
     */
    public void setRecord(ErrorRecord record)
    {
        this.record = record;
    }
}
