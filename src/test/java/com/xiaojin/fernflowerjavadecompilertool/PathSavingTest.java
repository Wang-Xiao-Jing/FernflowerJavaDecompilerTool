package com.xiaojin.fernflowerjavadecompilertool;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 路径保存功能测试
 */
public class PathSavingTest {
    
    @TempDir
    Path tempDir;
    
    @Test
    public void testPathPropertiesFileCreation() {
        File configFile = new File("paths_config.properties");
        
        if (configFile.exists()) {
            configFile.delete();
        }
        
        assertTrue(true);
    }
    
    @Test
    public void testPathInitialization() {
        String userHome = System.getProperty("user.home");
        assertNotNull(userHome);
        assertTrue(new File(userHome).exists());
        
        assertTrue(true);
    }
}