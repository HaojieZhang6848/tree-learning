package me.zhj.ds.trees;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

// B+树实现
public class BpTree<T extends Comparable<T>> implements Iterable<T> {

    private final int order; // B+树的阶
    private BpTreeNode<T> root; // B+树的根节点
    private final HashMap<BpTreeNode<T>, BpTreeNode<T>> parents = new HashMap<>(); // 用于存储节点的父节点关系

    public BpTree(int order) {
        this.order = order;
        this.root = new BpTreeNode<>(order); // 初始化时创建根节点
    }

    static class BpTreeNode<T extends Comparable<T>> {
        private final List<T> keys; // 存储关键字
        private final List<BpTreeNode<T>> children; // 存储子节点
        private final int order; // 节点的阶
        private BpTreeNode<T> nextLeaf; // 当节点是叶子节点时，表示指向下一个叶子节点的指针
        private BpTreeNode<T> prevLeaf; // 当节点是叶子节点时，表示指向上一个叶子节点的指针

        public BpTreeNode(int order) {
            this.keys = new ArrayList<>();
            this.children = new ArrayList<>();
            this.order = order;
            this.nextLeaf = null;
            this.prevLeaf = null;
        }

        // 检查节点是否为叶子节点
        public boolean isLeaf() {
            return children.isEmpty();
        }

        // 检查节点是否已满
        public boolean isFull() {
            return keys.size() == order - 1; // 节点的键数达到阶数-1时为满
        }

        // 检查节点是否已溢出
        public boolean isOverflow() {
            return keys.size() > order - 1; // 节点的键数超过阶数-1时为溢出
        }

        @Override
        public String toString() {
            return keys.toString();
        }
    }

    private static class SplitResult<T extends Comparable<T>> {
        final T midElement;
        final BpTreeNode<T> leftNode;
        final BpTreeNode<T> rightNode;

        SplitResult(T midElement, BpTreeNode<T> leftNode, BpTreeNode<T> rightNode) {
            this.midElement = midElement;
            this.leftNode = leftNode;
            this.rightNode = rightNode;
        }
    }

    private static class SearchResult<T extends Comparable<T>> {
        final BpTreeNode<T> leafNode;
        final boolean foundInInternal;

        SearchResult(BpTreeNode<T> leafNode, boolean foundInInternal) {
            this.leafNode = leafNode;
            this.foundInInternal = foundInInternal;
        }
    }

    private static class BpTreeIterator<T extends Comparable<T>> implements Iterator<T> {
        private BpTreeNode<T> currentNode; // 当前节点
        private int currentIndex; // 当前节点中的索引

        public BpTreeIterator(BpTreeNode<T> root) {
            BpTreeNode<T> ptr = root;
            while (!ptr.isLeaf()) {
                ptr = ptr.children.get(0); // 找到最左边的叶子节点
            }
            this.currentNode = ptr;
            this.currentIndex = 0; // 从第一个键开始
        }

        @Override
        public boolean hasNext() {
            return currentNode != null && (currentIndex < currentNode.keys.size()
                    || (currentNode.nextLeaf != null && !currentNode.nextLeaf.keys.isEmpty()));
        }

        @Override
        public T next() {
            if (currentNode == null) {
                throw new IllegalStateException("No more elements to iterate.");
            }

            // 如果当前索引在当前节点的范围内，返回当前键
            if (currentIndex < currentNode.keys.size()) {
                return currentNode.keys.get(currentIndex++);
            }

            // 否则，移动到下一个叶子节点
            currentNode = currentNode.nextLeaf;
            currentIndex = 0; // 重置索引到第一个键
            if (currentNode != null && !currentNode.keys.isEmpty()) {
                return currentNode.keys.get(currentIndex++);
            }
            throw new IllegalStateException("No more elements to iterate.");
        }
    }

    public int getOrder() {
        return order;
    }

    public boolean isEmpty() {
        return root == null || root.keys.isEmpty(); // 如果根节点为空或没有键，则树为空
    }

    /**
     * 查找指定键值并返回其所在的叶子节点
     * 在查找过程中，如果在非叶子节点中找到目标键，则直接返回包含该键的特殊结果
     */
    private SearchResult<T> findLeafNode(T target) {
        BpTreeNode<T> ptr = root; // 从根节点开始查找

        // 找到对应的叶子节点
        while (!ptr.isLeaf()) {
            int nKeys = ptr.keys.size();
            boolean flag = false;
            for (int i = 0; i < nKeys; i++) {
                // 如果在非叶子节点里有，那么在叶子节点里肯定也有
                if (Objects.equals(target, ptr.keys.get(i))) {
                    return new SearchResult<>(ptr, true); // 在非叶子节点中找到
                }
                if (target.compareTo(ptr.keys.get(i)) < 0) {
                    // 本节点中第一个大于target的键
                    ptr = ptr.children.get(i);
                    flag = true; // 标记为找到子节点
                    break; // 跳出当前循环，进入下一个子节点
                }
            }
            if (!flag) {
                // 如果没有找到大于target的键，则用最后一个子节点继续查找
                ptr = ptr.children.get(nKeys); // 最后一个子节点
            }
        }

        return new SearchResult<>(ptr, false); // 返回叶子节点，标记未在非叶子节点中找到
    }

    public boolean contains(T target) {
        SearchResult<T> result = findLeafNode(target);
        
        // 如果在非叶子节点中找到，直接返回true
        if (result.foundInInternal) {
            return true;
        }
        
        // 否则在叶子节点中查找目标键
        return result.leafNode.keys.contains(target);
    }

    public void insert(T key) {
        if (this.contains(key)) {
            return; // 如果树中已经包含该键，则不进行插入
        }

        // 找到要插入的叶子节点
        SearchResult<T> result = findLeafNode(key);
        BpTreeNode<T> ptr = result.leafNode;

        // 当要插入的叶子节点没有满时，直接插入
        if (!ptr.isFull()) {
            // 叶子节点未满，可以直接插入的情况
            int nKeys = ptr.keys.size();
            for (int i = 0; i < nKeys; i++) {
                if (key.compareTo(ptr.keys.get(i)) < 0) {
                    ptr.keys.add(i, key);
                    return;
                }
            }
            ptr.keys.add(key);
            return;
        }

        // 如果要插入的叶子节点已满，则需要分裂
        while ((ptr.isLeaf() && ptr.isFull()) || (!ptr.isLeaf() && ptr.isOverflow())) {
            SplitResult<T> splitResult = splitNode(ptr, key);
            BpTreeNode<T> parent = parents.get(ptr);
            if (parent == null) {
                createNewRoot(splitResult);
                return;
            } else {
                insertIntoParent(parent, splitResult, ptr);
                ptr = parent; // 继续向上处理可能的分裂
            }
        }
    }

    private SplitResult<T> splitNode(BpTreeNode<T> node, T elemToInsert) {
        if (node.isLeaf()) {
            return splitLeafNode((BpTreeNode<T>) node, elemToInsert);
        } else {
            return splitInternalNode((BpTreeNode<T>) node);
        }
    }

    private SplitResult<T> splitLeafNode(BpTreeNode<T> node, T elemToInsert) {
        List<T> keys = new ArrayList<>(node.keys);
        keys.add(elemToInsert);
        keys.sort(T::compareTo);

        int mid = keys.size() / 2;
        BpTreeNode<T> leftNode = new BpTreeNode<>(node.order);
        BpTreeNode<T> rightNode = new BpTreeNode<>(node.order);

        // 分裂后的左半部分
        for (int i = 0; i < mid; i++) {
            leftNode.keys.add(keys.get(i));
        }

        // 分裂后的右半部分
        for (int i = mid; i < keys.size(); i++) {
            rightNode.keys.add(keys.get(i));
        }

        // 维护叶子节点的指针
        if (node.prevLeaf != null) {
            node.prevLeaf.nextLeaf = leftNode;
        }
        leftNode.nextLeaf = rightNode;
        rightNode.nextLeaf = node.nextLeaf;
        if (node.nextLeaf != null) {
            node.nextLeaf.prevLeaf = rightNode;
        }
        rightNode.prevLeaf = leftNode;
        leftNode.prevLeaf = node.prevLeaf;

        return new SplitResult<>(keys.get(mid), leftNode, rightNode);
    }

    private SplitResult<T> splitInternalNode(BpTreeNode<T> node) {
        // 内部节点的分裂逻辑
        int mid = node.keys.size() / 2;
        BpTreeNode<T> newLeft = new BpTreeNode<>(node.order);
        BpTreeNode<T> newRight = new BpTreeNode<>(node.order);

        // 分裂后的左半部分
        for (int i = 0; i < mid; i++) {
            newLeft.keys.add(node.keys.get(i));
            newLeft.children.add(node.children.get(i));
            updateParent(node.children.get(i), newLeft);
        }
        newLeft.children.add(node.children.get(mid));
        updateParent(node.children.get(mid), newLeft);

        // 分裂后的右半部分
        for (int i = mid + 1; i < node.keys.size(); i++) {
            newRight.keys.add(node.keys.get(i));
            newRight.children.add(node.children.get(i));
            updateParent(node.children.get(i), newRight);
        }
        newRight.children.add(node.children.get(node.keys.size()));
        updateParent(node.children.get(node.keys.size()), newRight);

        return new SplitResult<>(node.keys.get(mid), newLeft, newRight);
    }

    private void createNewRoot(SplitResult<T> splitResult) {
        BpTreeNode<T> newRoot = new BpTreeNode<>(order);
        newRoot.keys.add(splitResult.midElement);
        newRoot.children.add(splitResult.leftNode);
        newRoot.children.add(splitResult.rightNode);

        // 更新父节点关系
        updateParent(splitResult.leftNode, newRoot);
        updateParent(splitResult.rightNode, newRoot);
        root = newRoot; // 更新根节点
    }

    private void insertIntoParent(BpTreeNode<T> parent, SplitResult<T> splitResult, BpTreeNode<T> oldNode) {
        int insertIndex = findInsertIndex(parent, splitResult.midElement);
        parent.keys.add(insertIndex, splitResult.midElement);
        parent.children.set(insertIndex, splitResult.leftNode);
        parent.children.add(insertIndex + 1, splitResult.rightNode);

        // 更新父节点关系
        updateParent(splitResult.leftNode, parent);
        updateParent(splitResult.rightNode, parent);
        parents.remove(oldNode);
    }

    private int findInsertIndex(BpTreeNode<T> parent, T key) {
        int nKeys = parent.keys.size();
        for (int i = 0; i < nKeys; i++) {
            if (key.compareTo(parent.keys.get(i)) < 0) {
                return i; // 返回插入位置的索引
            }
        }
        return nKeys; // 如果所有键都小于key，则返回最后一个位置
    }

    private void updateParent(BpTreeNode<T> child, BpTreeNode<T> parent) {
        if (child != null) {
            parents.put(child, parent); // 更新子节点的父节点关系
        }
    }

    @Override
    public Iterator<T> iterator() {
        return new BpTreeIterator<>(root);
    }

    public BpTreeNode<T> firstLeaf() {
        BpTreeNode<T> ptr = root;
        while (ptr != null && !ptr.isLeaf()) {
            ptr = ptr.children.get(0); // 找到最左边的叶子节点
        }
        return ptr; // 返回最左边的叶子节点
    }

    /**
     * 打印B+树的结构
     */
    public void printTree() {
        if (root == null || root.keys.isEmpty()) {
            System.out.println("Empty B+ Tree");
            return;
        }
        System.out.println("B+ Tree Structure (Order: " + order + "):");
        printTreeHelper(root, "", true);
        
        // 打印叶子节点链表
        System.out.println("\nLeaf nodes linked list:");
        BpTreeNode<T> leaf = firstLeaf();
        while (leaf != null) {
            System.out.print(leaf.keys + " -> ");
            leaf = leaf.nextLeaf;
        }
        System.out.println("null");
    }

    /**
     * 递归辅助方法打印树结构
     */
    private void printTreeHelper(BpTreeNode<T> node, String prefix, boolean isLast) {
        if (node == null) return;

        System.out.println(prefix + (isLast ? "└── " : "├── ") + 
                          node.keys + (node.isLeaf() ? " (leaf)" : " (internal)"));

        if (!node.isLeaf()) {
            for (int i = 0; i < node.children.size(); i++) {
                boolean isLastChild = (i == node.children.size() - 1);
                printTreeHelper(node.children.get(i), 
                              prefix + (isLast ? "    " : "│   "), 
                              isLastChild);
            }
        }
    }
}
