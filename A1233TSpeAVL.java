/*
   Tristan Spear / tristan_spear@my.cuesta.edu
   CIS 233       / Scovil
   Assignment 1
*/

package cis233.a1;

import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.ArrayList;

// AvlTree class
//
// CONSTRUCTION: with no initializer
//
// ******************PUBLIC OPERATIONS*********************
// void insert( x )       --> Insert x
// void remove( x )       --> Remove x (unimplemented)
// boolean contains( x )  --> Return true if x is present
// boolean remove( x )    --> Return true if x was present
// Comparable findMin( )  --> Return smallest item
// Comparable findMax( )  --> Return largest item
// boolean isEmpty( )     --> Return true if empty; else false
// void makeEmpty( )      --> Remove all items
// void printTree( )      --> Print tree in sorted order
// ******************ERRORS********************************
// Throws UnderflowException as appropriate

/**
 * Implements an AVL tree.
 * Note that all "matching" is based on the compareTo method.
 * @author Mark Allen Weiss & Tristan Spear
 */
public class A1233TSpeAVL<AnyType extends Comparable<? super AnyType>>
{
    /**
     * Construct the tree.
     */
    public A1233TSpeAVL( )
    {
        root = null;
    }

    /**
     * Calls printBalTree recursive method
     * @param b prints ascending order if 'true'
     *          prints in descending order if 'false'
     */
    public void printBalTree( Boolean b )
    {
        if( root == null )
            System.out.println("Tree is currently empty.");

        else
        printBalTree( root, b);
    }

    /**
     * Recursive printBalTree method
     * @param t current node
     * @param b prints ascending order if 'true'
     *          prints in descending order if 'false'
     */
    private void printBalTree( A1233TSpeAvlNode<AnyType> t, Boolean b )
    {
        if( t != null )
        {
            //Ascending
            if ( b ) {
                printBalTree(t.left, b);

                //Calls nodes' toString method
                System.out.println(t + " Status: " + (t.isActive ? "Active" : "Inactive"));
                System.out.println("    Left: " + t.left);
                System.out.println("    Right: " + t.right + "\n\n");

                printBalTree(t.right, b);
            }

            //Descending
            else
            {
                printBalTree(t.right, b);

                System.out.println(t + " Status: " + (t.isActive ? "Active" : "Inactive"));
                System.out.println("    Left: " + t.left);
                System.out.println("    Right: " + t.right + "\n\n");

                printBalTree(t.left, b);
            }
        }
    }

    /**
     * Prints contents and details of AVL tree to separate text file
     * @param b prints ascending order if 'true'
     *          prints in descending order if 'false'
     */
    public void writeBalTree( Boolean b )
    {
        try {
            // These objects are used to print to separate file
            FileOutputStream fileStream = new FileOutputStream("A1233TSpeAVLout.txt");
            PrintWriter outFS = new PrintWriter(fileStream);

            writeBalTree(root, b, outFS);
        }
        catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }

    }

    /**
     * Prints contents and details of AVL tree to separate text file
     * @param t current node
     * @param bool prints ascending if 'true
     *             prints descending if 'false'
     * @param outFS PrintWriter object used to print to separate file
     */
    private void writeBalTree( A1233TSpeAvlNode<AnyType> t, Boolean bool, PrintWriter outFS )
    {
        if (t != null) {
            //Ascending
            if ( bool ) {
                writeBalTree(t.left, bool, outFS);

                //Calls nodes' toString method
                outFS.println("     " + t + " Status: " + (t.isActive ? "Active" : "Inactive"));
                outFS.println("         Left: " + t.left);
                outFS.println("         Right: " + t.right + "\n\n");

                writeBalTree(t.right, bool, outFS);
            }

            //Descending
            else {
                writeBalTree(t.right, bool, outFS);

                outFS.println("     " + t + " Status: " + (t.isActive ? "Active" : "Inactive"));
                outFS.println("         Left: " + t.left);
                outFS.println("         Right: " + t.right + "\n\n");

                writeBalTree(t.left, bool, outFS);
            }
            
            outFS.flush();
        }
    }

    /**
     * Method that finds and returns all non deleted instances of a specified element
     * @param x The specified element
     * @return An ArrayList containing all active instances of x
     */
    public ArrayList<AnyType> findAll( AnyType x )
    {
        return findAll( x, root, new ArrayList<>() );
    }


    /**
     * Internal recursive method that find and returns all active instances of a specified element
     * @param x the specified element
     * @param t the current node being examined
     * @param output the ArrayList that will contain all the instances
     * @return the ArrayList with all instances
     */
    private ArrayList<AnyType> findAll( AnyType x, A1233TSpeAvlNode<AnyType> t, ArrayList<AnyType> output )
    {
        if ( t != null )
        {
            if ( (t.element.compareTo( x ) == 0) && t.isActive)
                output.add( t.element );

            // Search left and right subtrees
            findAll( x, t.left, output );
            findAll( x, t.right, output );
        }
        return output;
    }

    /**
     * Method that lazily deletes all instances of a user specified element
     * @param x the user specified element
     */
    public void removeAll( AnyType x )
    {
        removeAll( x, root );
    }

    /**
     * Internal recursive method to lazily delete all instances of a specified element
     * @param x the element to be lazily deleted
     * @param t the current node being traversed
     */
    private void removeAll( AnyType x, A1233TSpeAvlNode<AnyType> t )
    {
        if ( t != null )
        {
            int compareResult = x.compareTo( t.element );

            if ( compareResult < 0 )
                removeAll( x, t.left );
            else if ( compareResult > 0 )
                removeAll( x, t.right );

            // Node containing x is found
            else {
                if ( t.isActive )
                {
                    t.isActive = false;

                    // Continue removal in both left and right subtrees to handle duplicates
                    removeAll( x, t.left );
                    removeAll( x, t.right );
                }
            }
        }
    }

    /**
     * Method to find the mode of the AVL tree and its count
     * @return A1233TSpeModeResult that stores mode and count
     */
    public A1233TSpeModeResult findMode()
    {
        if( isEmpty() )
            return null;

        A1233TSpeModeResult result = new A1233TSpeModeResult();
        ArrayList<AnyType> visited  = new ArrayList<>();// Keep track of visited nodes

        findMode( result, root, visited );

        return result;
    }

    /**
     * Internal recursive find mode method
     * Uses Inorder traversal to make sure least greatest node is returned
     * @param result A1233TSpeModeResult object that stores mode and count
     * @param t the current node being visited
     * @param visited an ArrayList that tracks which elements have already been seen
     */
    private void findMode( A1233TSpeModeResult result, A1233TSpeAvlNode<AnyType> t, ArrayList<AnyType> visited)
    {
        if( t != null )
        {
            findMode( result, t.left, visited );

            // Check if current node is active and has not been visited
            if( t.isActive && !visited.contains(t.element))
            {
                // Use ArrayList size from findAll method to find
                // the number of occurrences for the current element
                int currCount = findAll(t.element).size();

                if( currCount > result.count() )
                {
                    result.count = currCount;
                    result.mode = t.element;
                }

                visited.add( t.element );
            }
            findMode( result, t.right, visited );
        }
    }

    private class A1233TSpeModeResult implements Result<AnyType>
    {
        A1233TSpeModeResult( )
        {
            mode = null;
            count = 0;
        }

        public AnyType mode()
        {
            return mode;
        }

        public int count()
        {
            return count;
        }

        private AnyType mode;
        private int count;
    }

    /**
     * @return author's name as a String
     */
    public static String author( )
    {
        return "Tristan Spear";
    }

    /**
     * Insert into the tree; duplicates are ignored.
     * @param x the item to insert.
     */
    public void insert( AnyType x )
    {
        root = insert( x, root );
    }

    /**
     * Remove from the tree. Nothing is done if x is not found.
     * @param x the item to remove.
     */
    private void remove( AnyType x )
    {
        remove( x, root );
    }


    /**
     * Internal method to remove from a subtree.
     * @param x the item to remove.
     * @param t the node that roots the subtree.
     * @return the new root of the subtree.
     */
    private A1233TSpeAvlNode<AnyType> remove( AnyType x, A1233TSpeAvlNode<AnyType> t )
    {
        if ( t == null )
            return t;

        int compareResult = x.compareTo( t.element );

        if ( compareResult < 0 )
            t.left = remove(x, t.left);
        else if (compareResult > 0)
            t.right = remove(x, t.right);

        // Node containing x is found
        else {

            // Mark node as deleted
            if ( t.isActive )
                t.isActive = false;

            // Continue removal in both left and right subtrees
            // to handle duplicates if node is already deleted
            else {
                t.left = remove(x, t.left);
                t.right = remove(x, t.right);
            }
        }
        return t;
    }

    /**
     * Find the smallest item in the tree.
     * @return smallest item or null if empty.
     */
    public AnyType findMin( )
    {
        if( isEmpty( ) )
            throw new UnderflowException( );
        return findMin( root ).element;
    }

    /**
     * Find the largest item in the tree.
     * @return the largest item of null if empty.
     */
    public AnyType findMax( )
    {
        if( isEmpty( ) )
            throw new UnderflowException( );
        return findMax( root ).element;
    }

    /**
     * Find an item in the tree.
     * @param x the item to search for.
     * @return true if x is found.
     */
    private boolean contains( AnyType x )
    {
        return contains( x, root );
    }

    /**
     * Make the tree logically empty.
     */
    public void makeEmpty( )
    {
        makeEmpty( root );
    }

    /**
     * Lazily deletes every node
     * @param t node parameter
     */
    private void makeEmpty( A1233TSpeAvlNode<AnyType> t )
    {
        if( t != null )
        {
            makeEmpty( t.left );

            t.isActive = false;

            makeEmpty( t.right );
        }
    }

    /**
     * Test if the tree is logically empty.
     * @return true if empty, false otherwise.
     */
    public boolean isEmpty( )
    {
        if( root == null )
            return true;

        // Check if tree has any active nodes
        return isEmpty( root );
    }

    /**
     * Recursive internal isEmpty method
     * @param t the node for the current recursive call
     * @return - true if no Active nodes are found
     *         - false once an Active node is found
     */
    private boolean isEmpty( A1233TSpeAvlNode t )
    {
        if (t == null) {
            return true;
        }

        // If an active node is found
        if (t.isActive) {
            return false;
        }

        // Search left and right subtrees until entire
        // tree is traversed or an active node is found
        return isEmpty(t.left) && isEmpty(t.right);
    }

    /**
     * Print the tree contents in sorted order.
     */
    public void printTree( )
    {
        if( isEmpty( ) )
            System.out.println( "Empty tree" );
        else
            printTree( root );
    }

    private static final int ALLOWED_IMBALANCE = 1;

    // Assume t is either balanced or within one of being balanced
    private A1233TSpeAvlNode<AnyType> balance( A1233TSpeAvlNode<AnyType> t )
    {
        if( t == null )
            return t;

        if( height( t.left ) - height( t.right ) > ALLOWED_IMBALANCE )
            if( height( t.left.left ) >= height( t.left.right ) )
                t = rotateWithLeftChild( t );
            else
                t = doubleWithLeftChild( t );
        else
        if( height( t.right ) - height( t.left ) > ALLOWED_IMBALANCE )
            if( height( t.right.right ) >= height( t.right.left ) )
                t = rotateWithRightChild( t );
            else
                t = doubleWithRightChild( t );

        t.height = Math.max( height( t.left ), height( t.right ) ) + 1;
        return t;
    }

    public void checkBalance( )
    {
        checkBalance( root );
    }

    private int checkBalance( A1233TSpeAvlNode<AnyType> t )
    {
        if( t == null )
            return -1;

        if( t != null )
        {
            int hl = checkBalance( t.left );
            int hr = checkBalance( t.right );
            if( Math.abs( height( t.left ) - height( t.right ) ) > 1 ||
                    height( t.left ) != hl || height( t.right ) != hr )
                System.out.println( "OOPS!!" );
        }

        return height( t );
    }


    /**
     * Internal method to insert into a subtree.
     * @param x the item to insert.
     * @param t the node that roots the subtree.
     * @return the new root of the subtree.
     */
    private A1233TSpeAvlNode<AnyType> insert( AnyType x, A1233TSpeAvlNode<AnyType> t )
    {
        if( t == null )
            return new A1233TSpeAvlNode<>( x, null, null );

        int compareResult = x.compareTo( t.element );

        if( compareResult < 0 )
            t.left = insert( x, t.left );

        //Duplicate keys are treated as greater-than
        else if( compareResult >= 0 )
            t.right = insert( x, t.right );

        return balance( t );
    }

    /**
     * Internal recursive method to find the smallest item in a subtree.
     * Uses inorder traversal to return the smallest active item.
     * @param t the node that roots the tree.
     * @return node containing the smallest item.
     */
    private A1233TSpeAvlNode<AnyType> findMin( A1233TSpeAvlNode<AnyType> t )
    {
            if ( t != null ) {
                A1233TSpeAvlNode<AnyType> temp;

                temp = findMin(t.left);

                if (temp != null)
                    return temp;

                // Min must be active
                if (t.isActive)
                    return t;

                // Check right subtree if left-most node has been lazily deleted
                return findMin(t.right);
            }

            return t;
    }

    /**
     * Internal recursive method to find the largest item in a subtree.
     * Uses inorder traversal to return the largest active item.
     * @param t the node that roots the tree.
     * @return node containing the largest item.
     */
    private A1233TSpeAvlNode<AnyType> findMax( A1233TSpeAvlNode<AnyType> t )
    {
        if ( t != null )
        {
            A1233TSpeAvlNode<AnyType> temp;

            temp = findMax(t.right);

            if (temp != null)
                return temp;

            // Max must be active
            if (t.isActive)
                return t;

            // Check left subtree if right-most node has been deleted
            return findMax(t.left);
        }

        return t;
    }

    /**
     * Internal method to find an item in a subtree.
     * @param x is item to search for.
     * @param t the node that roots the tree.
     * @return true if x is found in subtree.
     */
    private boolean contains( AnyType x, A1233TSpeAvlNode<AnyType> t )
    {
        if ( t == null )
            return false;

        int compareResult = x.compareTo( t.element );

        if (compareResult < 0)
            return contains( x, t.left );

        else if (compareResult > 0)
            return contains( x, t.right );

        // Found node with specified element
        else {

            // Node is active
            if ( t.isActive )
                return true;

            // Node is not active: search left and right subtrees for active duplicates
            else
                return contains( x, t.left ) || contains( x, t.right);
        }
    }

    /**
     * Internal method to print a subtree in sorted order.
     * @param t the node that roots the tree.
     */
    private void printTree( A1233TSpeAvlNode<AnyType> t )
    {
        if( t != null )
        {
            printTree( t.left );

            if( t.isActive )
            System.out.println( t.element );

            printTree( t.right );
        }
    }

    /**
     * Return the height of node t, or -1, if null.
     */
    private int height( A1233TSpeAvlNode<AnyType> t )
    {
        return t == null ? -1 : t.height;
    }

    /**
     * Rotate binary tree node with left child.
     * For AVL trees, this is a single rotation for case 1.
     * Update heights, then return new root.
     */
    private A1233TSpeAvlNode<AnyType> rotateWithLeftChild( A1233TSpeAvlNode<AnyType> k2 )
    {
        A1233TSpeAvlNode<AnyType> k1 = k2.left;
        k2.left = k1.right;
        k1.right = k2;
        k2.height = Math.max( height( k2.left ), height( k2.right ) ) + 1;
        k1.height = Math.max( height( k1.left ), k2.height ) + 1;
        return k1;
    }

    /**
     * Rotate binary tree node with right child.
     * For AVL trees, this is a single rotation for case 4.
     * Update heights, then return new root.
     */
    private A1233TSpeAvlNode<AnyType> rotateWithRightChild( A1233TSpeAvlNode<AnyType> k1 )
    {
        A1233TSpeAvlNode<AnyType> k2 = k1.right;
        k1.right = k2.left;
        k2.left = k1;
        k1.height = Math.max( height( k1.left ), height( k1.right ) ) + 1;
        k2.height = Math.max( height( k2.right ), k1.height ) + 1;
        return k2;
    }

    /**
     * Double rotate binary tree node: first left child
     * with its right child; then node k3 with new left child.
     * For AVL trees, this is a double rotation for case 2.
     * Update heights, then return new root.
     */
    private A1233TSpeAvlNode<AnyType> doubleWithLeftChild( A1233TSpeAvlNode<AnyType> k3 )
    {
        k3.left = rotateWithRightChild( k3.left );
        return rotateWithLeftChild( k3 );
    }

    /**
     * Double rotate binary tree node: first right child
     * with its left child; then node k1 with new right child.
     * For AVL trees, this is a double rotation for case 3.
     * Update heights, then return new root.
     */
    private A1233TSpeAvlNode<AnyType> doubleWithRightChild( A1233TSpeAvlNode<AnyType> k1 )
    {
        k1.right = rotateWithLeftChild( k1.right );
        return rotateWithRightChild( k1 );
    }

    private static class A1233TSpeAvlNode<AnyType>
    {
        // Constructors
        A1233TSpeAvlNode( AnyType theElement )
        {
            this( theElement, null, null );
        }

        A1233TSpeAvlNode( AnyType theElement, A1233TSpeAvlNode<AnyType> lt, A1233TSpeAvlNode<AnyType> rt )
        {
            element  = theElement;
            left     = lt;
            right    = rt;
            height   = 0;
            isActive = true;
        }

        AnyType           element;          // The data in the node
        A1233TSpeAvlNode<AnyType>  left;    // Left child
        A1233TSpeAvlNode<AnyType>  right;   // Right child
        int               height;           // Height
        Boolean           isActive;         // Active status (For lazy deletion)

        // toString method for output
        public String toString( )
        {
            return ("Data: " + element +
                    "   Height: " + height +
                    "   Balance: " + (getBalCondition()));
        }

        private int getBalCondition( )
        {
            int balanceCondition;

            if(right == null && left == null)
                balanceCondition = 0;
            else if (right == null)
                balanceCondition = -1 - left.height;
            else if (left == null)
                balanceCondition = right.height + 1;// Subtract -1
            else
                balanceCondition = right.height - left.height;

            return balanceCondition;
        }
    }

    /** The tree root. */
    private A1233TSpeAvlNode<AnyType> root;


    // Test program
    public static void main( String [ ] args ) {
    }
}