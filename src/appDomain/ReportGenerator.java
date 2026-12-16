package appDomain;

import java.util.ArrayList;
import java.util.List;

import implementations.BSTree;
import implementations.BSTreeNode;
import utilities.Iterator;

/**
 * Builds the text of a Tracker report from the tree.
 */
public class ReportGenerator
{
    /**
     * Prevents creating objects of this class.
     */
    private ReportGenerator()
    {
    }

    /**
     * Builds the report for every error code in the tree.
     *
     * @param tree the tree of error codes
     * @param type the report type
     * @return the report text
     * @throws NullPointerException if tree or type is null
     */
    public static String generate(BSTree tree, ReportType type) throws NullPointerException
    {
        if (tree == null || type == null)
        {
            throw new NullPointerException("The tree and report type cannot be null.");
        }
        if (tree.isEmpty())
        {
            return "No error codes recorded." + System.lineSeparator();
        }

        Iterator iterator = switch (type)
        {
            case FILES -> tree.inorderIterator();
            case LINES -> tree.preorderIterator();
            case FREQUENCY -> tree.postorderIterator();
        };

        StringBuilder report = new StringBuilder();
        while (iterator.hasNext())
        {
            BSTreeNode node = tree.search(iterator.next());
            if (node != null && node.getRecord() != null)
            {
                report.append(formatLine(node.getRecord(), type)).append(System.lineSeparator());
            }
        }
        return report.toString();
    }

    /**
     * Formats one report line.
     *
     * @param record the error record
     * @param type the report type
     * @return the formatted line
     */
    public static String formatLine(ErrorRecord record, ReportType type)
    {
        String prefix = record.getErrorCode() + " -> ";
        return switch (type)
        {
            case FILES -> prefix + formatFileNames(record);
            case LINES -> prefix + formatLineNumbers(record);
            case FREQUENCY -> prefix + formatLineNumbers(record)
                    + " (Frequency: " + record.getTotalCount() + ")";
        };
    }

    /**
     * Formats the file names.
     *
     * @param record the error record
     * @return the formatted file names
     */
    private static String formatFileNames(ErrorRecord record)
    {
        return "[" + String.join(", ", record.getFileNames()) + "]";
    }

    /**
     * Formats files with line numbers.
     *
     * @param record the error record
     * @return the formatted files and line numbers
     */
    private static String formatLineNumbers(ErrorRecord record)
    {
        List<String> groups = new ArrayList<>();
        for (String fileName : record.getFileNames())
        {
            List<String> lines = new ArrayList<>();
            for (Integer lineNumber : record.getLineNumbers(fileName))
            {
                lines.add(String.valueOf(lineNumber));
            }
            groups.add("[" + fileName + ": " + String.join(", ", lines) + "]");
        }
        return String.join(" ", groups);
    }
}