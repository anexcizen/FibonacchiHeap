import java.util.*;

public class FibonacciHeap {

    public static class Node {
        public int key;
        public Node parent;
        public Node child;
        public Node left;
        public Node right;
        public int degree;
        public boolean marked;

        public Node(int key) {
            this.key = key;
            this.parent = null;
            this.child = null;
            this.left = this;
            this.right = this;
            this.degree = 0;
            this.marked = false;
        }

        @Override
        public String toString() {
            return "Node{key=" + key + "}";
        }
    }

    private Node minNode;
    private int size;
    private int operationCount;

    public FibonacciHeap() {
        this.minNode = null;
        this.size = 0;
        this.operationCount = 0;
    }

    public void insert(int key) {
        Node node = new Node(key);

        if (minNode == null) {
            minNode = node;
        } else {
            addToRootList(node);
            if (node.key < minNode.key) {
                minNode = node;
            }
        }

        size++;
        operationCount++;
    }

    public Node insertAndReturnNode(int key) {
        Node node = new Node(key);

        if (minNode == null) {
            minNode = node;
        } else {
            addToRootList(node);
            if (node.key < minNode.key) {
                minNode = node;
            }
        }

        size++;
        operationCount++;
        return node;
    }

    public Integer findMin() {
        if (minNode == null) return null;
        operationCount++;
        return minNode.key;
    }

    public Integer extractMin() {
        if (minNode == null) return null;

        Node z = minNode;

        if (z.child != null) {
            Node child = z.child;
            Node current = child;

            do {
                Node next = current.right;
                current.parent = null;
                current = next;
            } while (current != child);

            mergeRootList(child);
        }

        removeFromRootList(z);

        if (z == z.right) {
            minNode = null;
        } else {
            minNode = z.right;
            consolidate();
        }

        size--;
        operationCount++;
        return z.key;
    }

    public void delete(Node node) {
        if (node == null || minNode == null) return;

        // Уменьшаем ключ до минимального
        decreaseKey(node, Integer.MIN_VALUE + 1);
        // Извлекаем минимум
        extractMin();
        operationCount++;
    }

    public boolean search(int key) {
        if (minNode == null) return false;
        operationCount++;
        return searchRecursive(minNode, key);
    }

    private boolean searchRecursive(Node start, int key) {
        if (start == null) return false;

        Node current = start;
        do {
            operationCount++;
            if (current.key == key) return true;

            if (current.child != null && searchRecursive(current.child, key)) {
                return true;
            }

            current = current.right;
        } while (current != start);

        return false;
    }

    public void decreaseKey(Node node, int newKey) {
        if (node == null) return;
        if (newKey > node.key) return;

        node.key = newKey;
        Node parent = node.parent;

        if (parent != null && node.key < parent.key) {
            cut(node, parent);
            cascadingCut(parent);
        }
        operationCount++;

        if (minNode != null && node.key < minNode.key) {
            minNode = node;
        }
    }

    private void addToRootList(Node node) {
        if (minNode == null) {
            minNode = node;
            node.left = node;
            node.right = node;
            return;
        }

        node.left = minNode;
        node.right = minNode.right;
        minNode.right = node;
        node.right.left = node;
    }

    private void mergeRootList(Node node) {
        if (node == null) return;

        Node last = node.left;
        node.left = minNode;
        last.right = minNode.right;
        minNode.right = node;
        last.right.left = last;
    }

    private void removeFromRootList(Node node) {
        node.left.right = node.right;
        node.right.left = node.left;
        node.left = node;
        node.right = node;
    }

    private void removeFromChildList(Node parent, Node node) {
        if (parent.child == node) {
            if (node.right == node) {
                parent.child = null;
            } else {
                parent.child = node.right;
            }
        }

        node.left.right = node.right;
        node.right.left = node.left;
    }

    private void cut(Node node, Node parent) {
        removeFromChildList(parent, node);
        parent.degree--;
        addToRootList(node);
        node.parent = null;
        node.marked = false;
    }

    private void cascadingCut(Node node) {
        Node parent = node.parent;
        if (parent != null) {
            if (!node.marked) {
                node.marked = true;
            } else {
                cut(node, parent);
                cascadingCut(parent);
            }
        }
    }

    private void consolidate() {
        if (minNode == null) return;

        int maxDegree = (int) Math.floor(Math.log(size) / Math.log(2)) + 1;
        Node[] A = new Node[maxDegree + 1];

        List<Node> roots = new ArrayList<>();
        Node current = minNode;
        do {
            roots.add(current);
            current = current.right;
        } while (current != minNode);

        for (Node w : roots) {
            Node x = w;
            int d = x.degree;

            while (d < A.length && A[d] != null) {
                Node y = A[d];
                if (x.key > y.key) {
                    Node temp = x;
                    x = y;
                    y = temp;
                }
                link(y, x);
                A[d] = null;
                d++;
            }

            if (d < A.length) {
                A[d] = x;
            }
        }

        minNode = null;
        for (Node node : A) {
            if (node != null) {
                if (minNode == null || node.key < minNode.key) {
                    minNode = node;
                }
            }
        }
    }

    private void link(Node y, Node x) {
        removeFromRootList(y);

        y.parent = x;

        if (x.child == null) {
            x.child = y;
            y.left = y;
            y.right = y;
        } else {
            y.left = x.child;
            y.right = x.child.right;
            x.child.right = y;
            y.right.left = y;
        }

        x.degree++;
        y.marked = false;
        operationCount++;
    }

    public boolean isEmpty() {
        return minNode == null;
    }

    public int getSize() {
        return size;
    }

    public void resetOperationCount() {
        operationCount = 0;
    }

    public int getOperationCount() {
        return operationCount;
    }

    public double getAverageOperations() {
        if (size == 0) return 0;
        return (double) operationCount / size;
    }

    public void printStructure() {
        if (minNode == null) {
            System.out.println("Куча пуста");
            return;
        }

        System.out.println("Размер: " + size + ", Минимум: " + minNode.key);
        Node current = minNode;
        do {
            System.out.print("  " + current.key);
            current = current.right;
        } while (current != minNode);
        System.out.println();
    }
}