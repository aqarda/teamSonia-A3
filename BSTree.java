package implementations;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.Objects;
import utilities.BSTreeADT;
import utilities.Iterator;

/**
 * A concrete Binary Search Tree (BST) implementation for use in CPRG 304
 * at SAIT.
 * <p>
 * This class implements {@link BSTreeADT} and provides full functionality
 * for all standard BST operations, including insertion, search, removal of
 * minimum and maximum nodes, and three styles of tree traversal via
 * iterators. Elements are ordered using the natural lexicographic ordering
 * of {@link String} via {@link String#compareTo(String)}.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code BSTree<E extends Comparable<? super E>>}), allowing any
 * {@link Comparable} type to be stored in the tree. Generic programming is
 * outside the scope of CPRG 304 and has therefore been omitted. All element
 * fields, parameters, and return types are fixed as {@link String} throughout
 * this class and its implementations.
 * </p>
 */
public class BSTree implements BSTreeADT, Serializable
{
    private static final long serialVersionUID = 1L;

    private BSTreeNode root;
    private int size;

    /** {@inheritDoc} */
    @Override
    public BSTreeNode getRoot()
    {
        return Objects.requireNonNull(root, "The tree is empty");
    }

    /** {@inheritDoc} */
    @Override
    public int getHeight()
    {
        if (root == null)
        {
            return 0;
        }

        ArrayDeque<BSTreeNode> level = new ArrayDeque<>();
        level.addLast(root);
        int height = 0;
        while (!level.isEmpty())
        {
            int nodesAtDepth = level.size();
            for (int i = 0; i < nodesAtDepth; i++)
            {
                BSTreeNode node = level.removeFirst();
                if (node.getLeft() != null)
                {
                    level.addLast(node.getLeft());
                }
                if (node.getRight() != null)
                {
                    level.addLast(node.getRight());
                }
            }
            height++;
        }
        return height;
    }

    /** {@inheritDoc} */
    @Override
    public int size()
    {
        return size;
    }

    /** {@inheritDoc} */
    @Override
    public boolean isEmpty()
    {
        return size == 0;
    }

    /** {@inheritDoc} */
    @Override
    public void clear()
    {
        root = null;
        size = 0;
    }

    /** {@inheritDoc} */
    @Override
    public boolean contains(String entry)
    {
        return search(entry) != null;
    }

    /** {@inheritDoc} */
    @Override
    public BSTreeNode search(String entry)
    {
        Objects.requireNonNull(entry, "entry");
        BSTreeNode node = root;
        while (node != null)
        {
            int comparison = entry.compareTo(node.getElement());
            if (comparison == 0)
            {
                return node;
            }
            node = comparison < 0 ? node.getLeft() : node.getRight();
        }
        return null;
    }

    /** {@inheritDoc} */
    @Override
    public boolean add(String newEntry)
    {
        Objects.requireNonNull(newEntry, "newEntry");
        BSTreeNode parent = null;
        BSTreeNode node = root;
        int comparison = 0;
        while (node != null)
        {
            comparison = newEntry.compareTo(node.getElement());
            if (comparison == 0)
            {
                return false;
            }
            parent = node;
            node = comparison < 0 ? node.getLeft() : node.getRight();
        }

        BSTreeNode newNode = new BSTreeNode(newEntry);
        if (parent == null)
        {
            root = newNode;
        }
        else if (comparison < 0)
        {
            parent.setLeft(newNode);
        }
        else
        {
            parent.setRight(newNode);
        }
        size++;
        return true;
    }

    /** {@inheritDoc} */
    @Override
    public BSTreeNode findMin()
    {
        BSTreeNode node = root;
        while (node != null && node.getLeft() != null)
        {
            node = node.getLeft();
        }
        return node;
    }

    /** {@inheritDoc} */
    @Override
    public BSTreeNode findMax()
    {
        BSTreeNode node = root;
        while (node != null && node.getRight() != null)
        {
            node = node.getRight();
        }
        return node;
    }

    /** {@inheritDoc} */
    @Override
    public BSTreeNode removeMin()
    {
        if (root == null)
        {
            return null;
        }

        BSTreeNode parent = null;
        BSTreeNode minimum = root;
        while (minimum.getLeft() != null)
        {
            parent = minimum;
            minimum = minimum.getLeft();
        }

        if (parent == null)
        {
            root = minimum.getRight();
        }
        else
        {
            parent.setLeft(minimum.getRight());
        }
        minimum.setRight(null);
        size--;
        return minimum;
    }

    /** {@inheritDoc} */
    @Override
    public BSTreeNode removeMax()
    {
        if (root == null)
        {
            return null;
        }

        BSTreeNode parent = null;
        BSTreeNode maximum = root;
        while (maximum.getRight() != null)
        {
            parent = maximum;
            maximum = maximum.getRight();
        }

        if (parent == null)
        {
            root = maximum.getLeft();
        }
        else
        {
            parent.setRight(maximum.getLeft());
        }
        maximum.setLeft(null);
        size--;
        return maximum;
    }

    /** {@inheritDoc} */
    @Override
    public Iterator inorderIterator()
    {
        return new InorderIterator(root);
    }

    /** {@inheritDoc} */
    @Override
    public Iterator preorderIterator()
    {
        return new PreorderIterator(root);
    }

    /** {@inheritDoc} */
    @Override
    public Iterator postorderIterator()
    {
        return new PostorderIterator(root);
    }
}
