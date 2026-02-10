package com.xiaojin.fernflowerjavadecompilertool;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Fernflower反编译工具单元测试
 */
public class SimpleDecompilerTest {
    
    @TempDir
    Path tempDir;
    
    @Test
    public void testGetDefaultOptions() {
        Map<String, String> options = SimpleDecompiler.getDefaultOptions();
        assertNotNull(options);
        assertFalse(options.isEmpty());
        
        // 测试关键选项是否存在
        assertTrue(options.containsKey("rbr")); // 隐藏桥接方法
        assertTrue(options.containsKey("rsy")); // 隐藏synthetic属性
        assertTrue(options.containsKey("din")); // 反编译内部类
        assertTrue(options.containsKey("dgs")); // 反编译泛型签名
        
        // 测试选项值
        assertEquals("1", options.get("rbr"));
        assertEquals("0", options.get("rsy"));  // rsy默认值现在是0
        assertEquals("1", options.get("din"));
        assertEquals("0", options.get("dgs"));  // dgs默认值现在是0
    }
    
    @Test
    public void testDecompileWithNonExistentFile() {
        File nonExistentFile = new File("non_existent_file.class");
        File outputDir = tempDir.toFile();
        
        SimpleDecompiler.DecompileResult result = 
            SimpleDecompiler.decompile(nonExistentFile, outputDir);
        
        assertFalse(result.isSuccess());
        assertNotNull(result.getMessage());
        assertTrue(result.getMessage().contains("不存在"));
    }
    
    @Test
    public void testBatchDecompileWithEmptyList() {
        File outputDir = tempDir.toFile();
        
        SimpleDecompiler.BatchDecompileResult result = 
            SimpleDecompiler.batchDecompile(java.util.Collections.emptyList(), outputDir);
        
        assertEquals(0, result.getTotalCount());
        assertEquals(0, result.getSuccessCount());
        assertEquals(0, result.getFailureCount());
        assertEquals(0.0, result.getSuccessRate(), 0.001);
    }
    
    @Test
    public void testDecompileResultToString() {
        SimpleDecompiler.DecompileResult successResult = 
            new SimpleDecompiler.DecompileResult(true, "成功", "test.class", "/output");
        
        SimpleDecompiler.DecompileResult failureResult = 
            new SimpleDecompiler.DecompileResult(false, "失败原因");
        
        // 测试成功结果
        assertTrue(successResult.isSuccess());
        assertEquals("成功", successResult.getMessage());
        assertEquals("test.class", successResult.getFileName());
        assertEquals("/output", successResult.getOutputPath());
        assertTrue(successResult.toString().contains("true"));
        assertTrue(successResult.toString().contains("test.class"));
        
        // 测试失败结果
        assertFalse(failureResult.isSuccess());
        assertEquals("失败原因", failureResult.getMessage());
        assertNull(failureResult.getFileName());
        assertNull(failureResult.getOutputPath());
        assertTrue(failureResult.toString().contains("false"));
    }
    
    @Test
    public void testBatchDecompileResultToString() {
        java.util.List<SimpleDecompiler.DecompileResult> results = new java.util.ArrayList<>();
        results.add(new SimpleDecompiler.DecompileResult(true, "成功1"));
        results.add(new SimpleDecompiler.DecompileResult(false, "失败1"));
        results.add(new SimpleDecompiler.DecompileResult(true, "成功2"));
        
        SimpleDecompiler.BatchDecompileResult batchResult = 
            new SimpleDecompiler.BatchDecompileResult(results, 2, 1);
        
        assertEquals(3, batchResult.getTotalCount());
        assertEquals(2, batchResult.getSuccessCount());
        assertEquals(1, batchResult.getFailureCount());
        assertEquals(66.67, batchResult.getSuccessRate(), 0.01);
        assertEquals(results, batchResult.getResults());
        
        String resultString = batchResult.toString();
        assertTrue(resultString.contains("total=3"));
        assertTrue(resultString.contains("success=2"));
        assertTrue(resultString.contains("failure=1"));
        assertTrue(resultString.contains("rate=66.67%"));
    }
}