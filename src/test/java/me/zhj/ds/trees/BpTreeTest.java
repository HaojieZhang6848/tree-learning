package me.zhj.ds.trees;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class BpTreeTest {

    private BpTree<Integer> bpTree;

    @BeforeEach
    public void setUp() {
        // 创建阶数为3的B+树（每个节点最多2个键）
        bpTree = new BpTree<>(3);
    }

    // ===== 基础功能测试 =====

    @Test
    public void testInsertSingleElement() {
        bpTree.insert(10);
        assertTrue(bpTree.contains(10));
        assertFalse(bpTree.isEmpty());
    }

    @Test
    public void testInsertMultipleElements() {
        // 插入一些元素
        int[] elements = {10, 20, 5, 15, 25, 8, 12, 9};

        for (int elem : elements) {
            bpTree.insert(elem);
        }

        // 验证所有元素都存在
        for (int elem : elements) {
            assertTrue(bpTree.contains(elem), "元素 " + elem + " 应该存在于B+树中");
        }

        // 验证不存在的元素
        assertFalse(bpTree.contains(100));
        assertFalse(bpTree.contains(0));
    }

    @Test
    public void testInsertDuplicateElements() {
        bpTree.insert(10);
        bpTree.insert(10); // 重复插入
        assertTrue(bpTree.contains(10));
        
        // B+树中重复元素应该被忽略
        bpTree.insert(20);
        bpTree.insert(30);
        bpTree.insert(20); // 再次插入重复元素
        bpTree.insert(30); // 再次插入重复元素
        
        assertTrue(bpTree.contains(20));
        assertTrue(bpTree.contains(30));
    }

    @Test
    public void testEmptyTree() {
        assertTrue(bpTree.isEmpty());
        assertFalse(bpTree.contains(10));
    }

    @Test
    public void testOrderProperty() {
        assertEquals(3, bpTree.getOrder());
    }

    // ===== B+树特有的迭代器测试 =====

    @Test
    public void testIteratorEmptyTree() {
        Iterator<Integer> iterator = bpTree.iterator();
        assertFalse(iterator.hasNext(), "空树的迭代器应该没有元素");
    }

    @Test
    public void testIteratorSingleElement() {
        bpTree.insert(42);
        Iterator<Integer> iterator = bpTree.iterator();
        
        assertTrue(iterator.hasNext(), "单元素树的迭代器应该有元素");
        assertEquals(Integer.valueOf(42), iterator.next(), "应该返回插入的元素");
        assertFalse(iterator.hasNext(), "单元素遍历完后应该没有更多元素");
    }

    @Test
    public void testIteratorMultipleElements() {
        int[] elements = {30, 10, 50, 20, 40};
        for (int elem : elements) {
            bpTree.insert(elem);
        }

        List<Integer> iteratedElements = new ArrayList<>();
        for (Integer elem : bpTree) {
            iteratedElements.add(elem);
        }

        // B+树的迭代器应该按升序返回所有元素
        List<Integer> expectedElements = Arrays.asList(10, 20, 30, 40, 50);
        assertEquals(expectedElements, iteratedElements, "迭代器应该按升序返回所有元素");
    }

    @Test
    public void testIteratorLargeDataSet() {
        // 插入大量数据
        List<Integer> insertedElements = new ArrayList<>();
        Random random = new Random(42);
        
        for (int i = 0; i < 100; i++) {
            int value = random.nextInt(1000);
            if (!insertedElements.contains(value)) {
                bpTree.insert(value);
                insertedElements.add(value);
            }
        }

        // 使用迭代器遍历
        List<Integer> iteratedElements = new ArrayList<>();
        for (Integer elem : bpTree) {
            iteratedElements.add(elem);
        }

        // 排序期望结果
        Collections.sort(insertedElements);
        
        assertEquals(insertedElements, iteratedElements, 
            "迭代器应该按升序返回所有不重复的元素");
    }

    @Test
    public void testIteratorSequentialAccess() {
        // 测试迭代器的顺序访问特性（B+树的优势）
        int size = 1000;
        for (int i = 1; i <= size; i++) {
            bpTree.insert(i);
        }

        Iterator<Integer> iterator = bpTree.iterator();
        int expectedValue = 1;
        
        while (iterator.hasNext()) {
            assertEquals(Integer.valueOf(expectedValue), iterator.next(), 
                "迭代器应该按顺序返回元素 " + expectedValue);
            expectedValue++;
        }
        
        assertEquals(size + 1, expectedValue, "应该遍历所有元素");
    }

    @Test
    public void testIteratorWithSplitting() {
        // 测试在节点分裂后迭代器仍然正常工作
        for (int i = 1; i <= 20; i++) {
            bpTree.insert(i);
        }

        List<Integer> result = new ArrayList<>();
        for (Integer value : bpTree) {
            result.add(value);
        }

        // 验证结果是有序的
        for (int i = 0; i < result.size() - 1; i++) {
            assertTrue(result.get(i) < result.get(i + 1), 
                "迭代器返回的元素应该是有序的");
        }

        // 验证包含所有元素
        for (int i = 1; i <= 20; i++) {
            assertTrue(result.contains(i), "应该包含元素 " + i);
        }
    }

    @Test
    public void testIteratorExceptionHandling() {
        bpTree.insert(10);
        Iterator<Integer> iterator = bpTree.iterator();
        
        // 正常取出元素
        assertTrue(iterator.hasNext());
        assertEquals(Integer.valueOf(10), iterator.next());
        
        // 尝试取出更多元素应该抛出异常
        assertFalse(iterator.hasNext());
        assertThrows(IllegalStateException.class, iterator::next, 
            "在没有更多元素时调用next()应该抛出异常");
    }

    // ===== 大规模插入测试 =====

    @Test
    public void testLargeInsertions() {
        // 测试大量插入，这会触发多次分裂
        for (int i = 1; i <= 20; i++) {
            bpTree.insert(i);
        }

        // 验证所有元素都存在
        for (int i = 1; i <= 20; i++) {
            assertTrue(bpTree.contains(i), "元素 " + i + " 应该存在于B+树中");
        }

        // 验证迭代器功能
        List<Integer> result = new ArrayList<>();
        for (Integer value : bpTree) {
            result.add(value);
        }
        
        assertEquals(20, result.size(), "应该包含20个元素");
        for (int i = 0; i < 19; i++) {
            assertTrue(result.get(i) < result.get(i + 1), "元素应该是有序的");
        }
    }

    @Test
    public void testSequentialInsertions() {
        // 测试顺序插入大量数据
        int size = 100;
        for (int i = 1; i <= size; i++) {
            bpTree.insert(i);
            assertTrue(bpTree.contains(i), "顺序插入后元素 " + i + " 应该存在");
        }

        // 验证所有元素都存在
        for (int i = 1; i <= size; i++) {
            assertTrue(bpTree.contains(i), "元素 " + i + " 应该存在于B+树中");
        }

        // 验证不存在的元素
        assertFalse(bpTree.contains(0));
        assertFalse(bpTree.contains(size + 1));
        assertFalse(bpTree.contains(-1));

        // 验证迭代器的顺序遍历
        Iterator<Integer> iterator = bpTree.iterator();
        for (int i = 1; i <= size; i++) {
            assertTrue(iterator.hasNext(), "迭代器应该有下一个元素");
            assertEquals(Integer.valueOf(i), iterator.next(), "元素应该按顺序返回");
        }
        assertFalse(iterator.hasNext(), "遍历完成后不应该有更多元素");
    }

    @Test
    public void testReverseInsertions() {
        // 测试逆序插入大量数据
        int size = 100;
        for (int i = size; i >= 1; i--) {
            bpTree.insert(i);
            assertTrue(bpTree.contains(i), "逆序插入后元素 " + i + " 应该存在");
        }

        // 验证所有元素都存在
        for (int i = 1; i <= size; i++) {
            assertTrue(bpTree.contains(i), "元素 " + i + " 应该存在于B+树中");
        }

        // 验证迭代器仍然按升序返回元素
        List<Integer> result = new ArrayList<>();
        for (Integer value : bpTree) {
            result.add(value);
        }
        
        for (int i = 0; i < result.size() - 1; i++) {
            assertTrue(result.get(i) < result.get(i + 1), 
                "即使逆序插入，迭代器也应该按升序返回元素");
        }
    }

    @Test
    public void testRandomInsertions() {
        // 测试随机顺序插入
        Random random = new Random(42); // 使用固定种子确保可重现
        Set<Integer> insertedElements = new HashSet<>();
        int size = 200;

        // 生成随机数据并插入
        for (int i = 0; i < size; i++) {
            int value = random.nextInt(1000); // 0-999的随机数
            if (!insertedElements.contains(value)) {
                bpTree.insert(value);
                insertedElements.add(value);
                assertTrue(bpTree.contains(value), "随机插入后元素 " + value + " 应该存在");
            }
        }

        // 验证所有插入的元素都存在
        for (Integer element : insertedElements) {
            assertTrue(bpTree.contains(element), "元素 " + element + " 应该存在于B+树中");
        }

        // 验证迭代器返回有序的元素
        List<Integer> sortedInserted = new ArrayList<>(insertedElements);
        Collections.sort(sortedInserted);
        
        List<Integer> iteratorResult = new ArrayList<>();
        for (Integer value : bpTree) {
            iteratorResult.add(value);
        }
        
        assertEquals(sortedInserted, iteratorResult, 
            "迭代器应该返回有序的所有插入元素");

        System.out.println("随机插入测试完成，共插入 " + insertedElements.size() + " 个不同元素");
    }

    @Test
    public void testMixedInsertions() {
        // 测试混合插入模式
        Set<Integer> allElements = new HashSet<>();

        // 先插入一些顺序数据
        for (int i = 1; i <= 50; i++) {
            bpTree.insert(i);
            allElements.add(i);
        }

        // 再插入一些逆序数据
        for (int i = 100; i >= 51; i--) {
            bpTree.insert(i);
            allElements.add(i);
        }

        // 最后插入一些随机数据
        Random random = new Random(123);
        for (int i = 0; i < 50; i++) {
            int value = random.nextInt(500) + 101; // 101-600的随机数
            if (!allElements.contains(value)) {
                bpTree.insert(value);
                allElements.add(value);
            }
        }

        // 验证所有元素都存在
        for (Integer element : allElements) {
            assertTrue(bpTree.contains(element), "元素 " + element + " 应该存在于B+树中");
        }

        // 验证迭代器的有序性
        List<Integer> iteratorResult = new ArrayList<>();
        for (Integer value : bpTree) {
            iteratorResult.add(value);
        }
        
        for (int i = 0; i < iteratorResult.size() - 1; i++) {
            assertTrue(iteratorResult.get(i) < iteratorResult.get(i + 1), 
                "迭代器返回的元素应该是有序的");
        }

        System.out.println("混合插入测试完成，共插入 " + allElements.size() + " 个元素");
    }

    // ===== 性能测试 =====

    @Test
    public void testLargeScaleInsertions() {
        // 测试大规模插入（1000个元素）
        int size = 1000;
        long startTime = System.currentTimeMillis();

        for (int i = 1; i <= size; i++) {
            bpTree.insert(i);
        }

        long insertTime = System.currentTimeMillis() - startTime;

        // 验证所有元素都存在
        startTime = System.currentTimeMillis();
        for (int i = 1; i <= size; i++) {
            assertTrue(bpTree.contains(i), "元素 " + i + " 应该存在于B+树中");
        }
        long searchTime = System.currentTimeMillis() - startTime;

        // 测试迭代器性能
        startTime = System.currentTimeMillis();
        int count = 0;
        for (@SuppressWarnings("unused") Integer value : bpTree) {
            count++;
        }
        long iterateTime = System.currentTimeMillis() - startTime;
        
        assertEquals(size, count, "迭代器应该遍历所有元素");

        // 验证一些不存在的元素
        assertFalse(bpTree.contains(0));
        assertFalse(bpTree.contains(size + 1));
        assertFalse(bpTree.contains(-100));

        System.out.println("大规模插入测试完成（B+树）：");
        System.out.println("- 插入 " + size + " 个元素耗时: " + insertTime + "ms");
        System.out.println("- 查找 " + size + " 个元素耗时: " + searchTime + "ms");
        System.out.println("- 迭代遍历 " + size + " 个元素耗时: " + iterateTime + "ms");
    }

    @Test
    public void testDuplicateHandling() {
        // 测试重复元素的处理
        Set<Integer> uniqueElements = new HashSet<>();
        
        // 插入一些元素，包括重复的
        int[] elements = {5, 10, 5, 15, 10, 20, 5, 25, 15, 30};
        
        for (int elem : elements) {
            bpTree.insert(elem);
            uniqueElements.add(elem);
        }

        // 验证所有唯一元素都存在
        for (Integer element : uniqueElements) {
            assertTrue(bpTree.contains(element), "元素 " + element + " 应该存在于B+树中");
        }

        // 验证迭代器只返回唯一元素
        List<Integer> iteratorResult = new ArrayList<>();
        for (Integer value : bpTree) {
            iteratorResult.add(value);
        }
        
        assertEquals(uniqueElements.size(), iteratorResult.size(), 
            "迭代器应该只返回唯一元素");

        System.out.println("重复元素处理测试完成，唯一元素数量: " + uniqueElements.size());
    }

    @Test
    public void testDifferentOrders() {
        // 测试不同阶数的B+树
        int[] orders = {3, 4, 5, 10};
        int testSize = 50;

        for (int order : orders) {
            BpTree<Integer> testTree = new BpTree<>(order);
            
            // 插入测试数据
            for (int i = 1; i <= testSize; i++) {
                testTree.insert(i);
            }

            // 验证所有元素都存在
            for (int i = 1; i <= testSize; i++) {
                assertTrue(testTree.contains(i), 
                    "阶数为 " + order + " 的B+树中，元素 " + i + " 应该存在");
            }

            // 验证迭代器功能
            List<Integer> result = new ArrayList<>();
            for (Integer value : testTree) {
                result.add(value);
            }
            
            assertEquals(testSize, result.size(), "应该包含所有插入的元素");
            for (int i = 0; i < result.size() - 1; i++) {
                assertTrue(result.get(i) < result.get(i + 1), 
                    "迭代器返回的元素应该是有序的");
            }

            assertEquals(order, testTree.getOrder(), "B+树的阶数应该正确");
            assertFalse(testTree.isEmpty(), "插入数据后B+树不应该为空");
        }
    }

    @Test
    public void testEdgeCases() {
        // 测试边界情况
        
        // 测试插入Integer的边界值
        bpTree.insert(Integer.MAX_VALUE);
        bpTree.insert(Integer.MIN_VALUE);
        
        assertTrue(bpTree.contains(Integer.MAX_VALUE), "应该包含最大整数值");
        assertTrue(bpTree.contains(Integer.MIN_VALUE), "应该包含最小整数值");

        // 测试插入0
        bpTree.insert(0);
        assertTrue(bpTree.contains(0), "应该包含0");

        // 测试负数
        for (int i = -10; i < 0; i++) {
            bpTree.insert(i);
            assertTrue(bpTree.contains(i), "应该包含负数 " + i);
        }

        // 验证迭代器处理边界值
        List<Integer> result = new ArrayList<>();
        for (Integer value : bpTree) {
            result.add(value);
        }
        
        // 验证包含所有边界值
        assertTrue(result.contains(Integer.MIN_VALUE), "迭代器应该包含最小值");
        assertTrue(result.contains(Integer.MAX_VALUE), "迭代器应该包含最大值");
        assertTrue(result.contains(0), "迭代器应该包含0");
        
        // 验证顺序
        for (int i = 0; i < result.size() - 1; i++) {
            assertTrue(result.get(i) < result.get(i + 1), 
                "即使有边界值，迭代器也应该返回有序元素");
        }
    }

    // ===== B+树特有的范围查询测试（通过迭代器实现） =====

    @Test
    public void testRangeQueryWithIterator() {
        // 插入测试数据
        for (int i = 1; i <= 100; i++) {
            bpTree.insert(i);
        }

        // 模拟范围查询：找到所有在[25, 75]范围内的元素
        List<Integer> rangeResult = new ArrayList<>();
        for (Integer value : bpTree) {
            if (value >= 25 && value <= 75) {
                rangeResult.add(value);
            } else if (value > 75) {
                break; // B+树的迭代器是有序的，可以提前结束
            }
        }
        
        // 验证结果
        assertEquals(51, rangeResult.size(), "应该找到51个元素（25-75包含）");
        assertEquals(Integer.valueOf(25), rangeResult.get(0), "第一个元素应该是25");
        assertEquals(Integer.valueOf(75), rangeResult.get(50), "最后一个元素应该是75");
        
        // 验证所有元素都在范围内且有序
        for (int i = 0; i < rangeResult.size(); i++) {
            int expectedValue = 25 + i;
            assertEquals(Integer.valueOf(expectedValue), rangeResult.get(i), 
                "范围查询结果应该连续且有序");
        }
    }

    @Test
    public void testSequentialAccessPerformance() {
        // 测试B+树的顺序访问性能优势
        int size = 10000;
        
        // 插入数据
        long startTime = System.nanoTime();
        for (int i = 1; i <= size; i++) {
            bpTree.insert(i);
        }
        long insertTime = System.nanoTime() - startTime;
        
        // 测试迭代器的顺序访问性能
        startTime = System.nanoTime();
        int count = 0;
        for (@SuppressWarnings("unused") Integer value : bpTree) {
            count++;
            // 可以在这里进行一些操作来模拟实际使用
        }
        long iterateTime = System.nanoTime() - startTime;
        
        assertEquals(size, count, "应该遍历所有元素");
        
        // 与随机访问对比
        Random random = new Random(42);
        startTime = System.nanoTime();
        for (int i = 0; i < size; i++) {
            int randomValue = random.nextInt(size) + 1;
            bpTree.contains(randomValue);
        }
        long randomAccessTime = System.nanoTime() - startTime;
        
        System.out.println("B+树顺序访问性能测试：");
        System.out.printf("- 插入%d个元素: %.2fms%n", size, insertTime / 1_000_000.0);
        System.out.printf("- 顺序遍历%d个元素: %.2fms%n", size, iterateTime / 1_000_000.0);
        System.out.printf("- 随机访问%d次: %.2fms%n", size, randomAccessTime / 1_000_000.0);
        System.out.printf("- 顺序访问平均耗时: %.3fμs/元素%n", (iterateTime / 1000.0) / size);
        System.out.printf("- 随机访问平均耗时: %.3fμs/次%n", (randomAccessTime / 1000.0) / size);
    }

    // ===== 压力测试 =====

    @Test
    public void testMassiveInsertions() {
        // 测试超大规模插入，验证O(log n)复杂度
        System.out.println("\n=== B+树大规模插入性能测试 ===");
        
        int[] testSizes = {10000, 50000, 100000};
        
        for (int size : testSizes) {
            BpTree<Integer> testTree = new BpTree<>(10); // 使用更高的阶数来优化性能
            
            long startTime = System.nanoTime();
            
            // 顺序插入
            for (int i = 1; i <= size; i++) {
                testTree.insert(i);
            }
            
            long insertTime = System.nanoTime() - startTime;
            double insertTimeMs = insertTime / 1_000_000.0;
            
            // 验证一些关键元素
            assertTrue(testTree.contains(1), "应该包含第一个元素");
            assertTrue(testTree.contains(size / 2), "应该包含中间元素");
            assertTrue(testTree.contains(size), "应该包含最后一个元素");
            
            // 测试查找性能
            startTime = System.nanoTime();
            Random random = new Random(42);
            for (int i = 0; i < 1000; i++) {
                int searchValue = random.nextInt(size) + 1;
                assertTrue(testTree.contains(searchValue), "随机查找应该成功");
            }
            long searchTime = System.nanoTime() - startTime;
            double searchTimeMs = searchTime / 1_000_000.0;
            
            // 测试迭代器性能
            startTime = System.nanoTime();
            int count = 0;
            for (@SuppressWarnings("unused") Integer value : testTree) {
                count++;
            }
            long iterateTime = System.nanoTime() - startTime;
            double iterateTimeMs = iterateTime / 1_000_000.0;
            
            assertEquals(size, count, "迭代器应该遍历所有元素");
            
            System.out.printf("规模: %,7d | 插入: %8.2fms | 查找1000次: %6.2fms | 遍历: %8.2fms%n", 
                size, insertTimeMs, searchTimeMs, iterateTimeMs);
            System.out.printf("          | 平均插入: %.4fμs | 平均查找: %.4fμs | 平均遍历: %.4fns/元素%n", 
                (insertTime / 1000.0) / size, (searchTime / 1000.0) / 1000, 
                (double) iterateTime / size);
        }
    }

    @Test
    public void testMemoryEfficiency() {
        // 测试内存效率 - 插入大量数据后检查基本功能
        System.out.println("\n=== B+树内存效率测试 ===");
        
        int size = 100000; // 10万个元素
        BpTree<Integer> testTree = new BpTree<>(50); // 使用高阶数减少内存开销
        
        System.out.println("开始插入 " + String.format("%,d", size) + " 个元素...");
        
        long startTime = System.nanoTime();
        
        // 批量插入
        for (int i = 1; i <= size; i++) {
            testTree.insert(i);
            
            // 每1万个元素打印一次进度
            if (i % 10000 == 0) {
                long currentTime = System.nanoTime();
                double elapsedMs = (currentTime - startTime) / 1_000_000.0;
                System.out.printf("已插入 %,7d 个元素，耗时: %8.2fms%n", i, elapsedMs);
            }
        }
        
        long totalTime = System.nanoTime() - startTime;
        double totalTimeMs = totalTime / 1_000_000.0;
        
        System.out.printf("总插入时间: %.2fms (平均%.3fμs/次)%n", 
            totalTimeMs, (totalTime / 1000.0) / size);
        
        // 随机验证一些元素
        Random random = new Random(999);
        startTime = System.nanoTime();
        
        for (int i = 0; i < 1000; i++) {
            int searchValue = random.nextInt(size) + 1;
            assertTrue(testTree.contains(searchValue), "随机查找失败: " + searchValue);
        }
        
        long searchTime = System.nanoTime() - startTime;
        double searchTimeMs = searchTime / 1_000_000.0;
        
        System.out.printf("随机查找1000次耗时: %.2fms (平均%.3fμs/次)%n", 
            searchTimeMs, (searchTime / 1000.0) / 1000);
        
        // 测试完整遍历
        startTime = System.nanoTime();
        int iterateCount = 0;
        for (@SuppressWarnings("unused") Integer value : testTree) {
            iterateCount++;
        }
        long iterateTime = System.nanoTime() - startTime;
        double iterateTimeMs = iterateTime / 1_000_000.0;
        
        assertEquals(size, iterateCount, "应该遍历所有元素");
        System.out.printf("完整遍历%d个元素耗时: %.2fms (平均%.3fns/元素)%n", 
            size, iterateTimeMs, (double) iterateTime / size);
        
        // 验证边界元素
        assertTrue(testTree.contains(1), "应该包含最小元素");
        assertTrue(testTree.contains(size), "应该包含最大元素");
        assertTrue(testTree.contains(size / 2), "应该包含中间元素");
        
        System.out.println("B+树内存效率测试完成！");
    }

    @Test
    public void testStringElements() {
        // 测试字符串类型的B+树
        BpTree<String> stringTree = new BpTree<>(4);
        
        String[] words = {"apple", "banana", "cherry", "date", "elderberry", 
                         "fig", "grape", "honeydew", "kiwi", "lemon"};
        
        // 插入字符串
        for (String word : words) {
            stringTree.insert(word);
            assertTrue(stringTree.contains(word), "应该包含字符串: " + word);
        }
        
        // 验证迭代器按字典序返回
        List<String> result = new ArrayList<>();
        for (String word : stringTree) {
            result.add(word);
        }
        
        List<String> expected = Arrays.asList(words);
        Collections.sort(expected);
        assertEquals(expected, result, "字符串B+树的迭代器应该按字典序返回元素");
        
        // 测试不存在的元素
        assertFalse(stringTree.contains("orange"), "不应该包含未插入的字符串");
        assertFalse(stringTree.contains(""), "不应该包含空字符串");
        
        System.out.println("字符串B+树测试完成，元素按字典序: " + result);
    }
}
