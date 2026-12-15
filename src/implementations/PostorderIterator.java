package implementations;

import java.util.NoSuchElementException;
import utilities.Iterator;

/**
 * An iterator that visits the elements of a binary search tree in
 * <strong>post-order</strong> sequence (left subtree, right subtree, node).
 * <p>
 * Post-order traversal returns each node after its children, so the root of
 * the tree is always the last element returned.
 * </p>
 * <p>
 * As required by the {@link Iterator} interface, the constructor copies every
 * element of the tree into an internal array at the moment the iterator is
 * created. All later calls to {@link #hasNext()} and {@link #next()} read only
 * from this copy, so adding or removing nodes in the tree afterwards has no
 * effect on this iterator.
 * </p>
 */
public class PostorderIterator implements Iterator
{
    /** Copy of the tree's elements, stored in post-order sequence. */
    private String[] elements;

    /** Index of the next element to return from {@link #elements}. */
    private int position;

    /** Index of the next free slot, used only while the copy is being built. */
    private int fillIndex;

    /**
     * Creates a post-order iterator by copying all elements of the tree that
     * starts at the given root node.
     *
     * @param root  the root node of the tree to copy; may be {@code null},
     *              in which case the iterator has no elements
     */
    public PostorderIterator( BSTreeNode root )
    {
        elements = new String[countNodes( root )];
        fillIndex = 0;
        copyPostorder( root );
        position = 0;
    }

    /**
     * Counts the nodes in the subtree that starts at the given node.
     *
     * @param node  the root of the subtree to count; may be {@code null}
     * @return the number of nodes in the subtree; {@code 0} if the node is
     *         {@code null}
     */
    private int countNodes( BSTreeNode node )
    {
        if( node == null )
        {
            return 0;
        }
        return 1 + countNodes( node.getLeft() ) + countNodes( node.getRight() );
    }

    /**
     * Copies the elements of the subtree that starts at the given node into
     * {@link #elements}, visiting the left subtree, then the right subtree,
     * then the node.
     *
     * @param node  the root of the subtree to copy; may be {@code null}
     */
    private void copyPostorder( BSTreeNode node )
    {
        if( node == null )
        {
            return;
        }
        copyPostorder( node.getLeft() );
        copyPostorder( node.getRight() );
        elements[fillIndex] = node.getElement();
        fillIndex++;
    }

    /**
     * Returns {@code true} if there are elements left to visit.
     *
     * @return {@code true} if at least one more element remains;
     *         {@code false} otherwise
     */
    @Override
    public boolean hasNext()
    {
        return position < elements.length;
    }

    /**
     * Returns the next element in post-order sequence and moves the iterator
     * forward by one position.
     *
     * @return the next element in post-order sequence
     * @throws NoSuchElementException if there are no more elements
     */
    @Override
    public String next() throws NoSuchElementException
    {
        if( !hasNext() )
        {
            throw new NoSuchElementException( "No more elements in the post-order traversal." );
        }
        String element = elements[position];
        position++;
        return element;
    }
}
